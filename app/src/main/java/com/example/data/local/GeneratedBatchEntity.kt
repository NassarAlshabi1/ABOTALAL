package com.example.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.TypeConverters
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

/**
 * A persisted record of one generated card batch. Replaces the old session-only
 * in-memory list, so batch history (and the exact cards that were created) now
 * survives app restarts.
 *
 * Since v9: scoped by [routerKey] (host+port+username, see [RouterIdentity];
 * pre-v9 rows carry a legacy host-only key and are listed separately, never
 * mixed into a router's history), ordered by real creation time
 * [createdAtEpochMs] (the old `ORDER BY batchId` was UUID-random), and
 * [cardsJson] is AES-GCM ciphertext at rest via [GeneratedBatchCardsConverter]
 * (plaintext JSON only in memory; never log it).
 */
@Entity(
    tableName = "generated_batches",
    indices = [Index(value = ["routerKey", "createdAtEpochMs"])]
)
@TypeConverters(GeneratedBatchCardsConverter::class)
data class GeneratedBatchEntity(
    @PrimaryKey val batchId: String,
    val routerKey: String,
    val date: String,
    val createdAtEpochMs: Long,
    val profileName: String,
    val count: Int,
    val pricePerCard: Int,
    val prefix: String,
    val routerHost: String = "",
    /** JSON array of [{username,password,profile,comment}] — exact cards created. */
    val cardsJson: StoredCardsJson = StoredCardsJson.EMPTY,
    /** When this batch was first printed (epoch ms); 0 = never printed.
     *  Reprinting a printed batch requires explicit confirmation (B24):
     *  its cards may already be sold. */
    val printedAtEpochMs: Long = 0L,
    /** [CardBatchMode] name: which menu created these cards. Pre-v15 rows
     *  default to USER_MANAGER (Hotspot batches were not recorded then,
     *  so no legacy row can be a Hotspot batch). */
    val mode: String = CardBatchMode.USER_MANAGER.name
) {
    companion object
}

/** Batch metadata without cardsJson: list/history flows must not
 *  decrypt every batch's cards or retain their plaintext in memory.
 *  Cards load on demand for one batch via [GeneratedBatchDao.getById]. */
data class GeneratedBatchSummary(
    val batchId: String,
    val routerKey: String,
    val date: String,
    val createdAtEpochMs: Long,
    val profileName: String,
    val count: Int,
    val pricePerCard: Int,
    val prefix: String,
    val routerHost: String = "",
    val printedAtEpochMs: Long = 0L,
    val mode: String = CardBatchMode.USER_MANAGER.name,
)

@Dao
interface GeneratedBatchDao {
    /** Explicit insert/upsert of ONE batch. There is deliberately no
     *  "replace whole list" operation: absence from a stale UI list must
     *  never delete newer batches. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(batch: GeneratedBatchEntity)

    @Update
    suspend fun update(batch: GeneratedBatchEntity)

    @Query("UPDATE generated_batches SET printedAtEpochMs = :atMs WHERE batchId = :batchId AND printedAtEpochMs = 0")
    suspend fun markPrinted(batchId: String, atMs: Long): Int

    /** One router's batches, newest first (real chronological order). */
    @Query(
        "SELECT * FROM generated_batches WHERE routerKey = :routerKey " +
            "ORDER BY createdAtEpochMs DESC, batchId DESC"
    )
    fun getForRouter(routerKey: String): Flow<List<GeneratedBatchEntity>>

    /** Pre-v9 batches with host-only identity, newest first. Surface these
     *  separately for reconciliation; do not merge or auto-delete. */
    @Query(
        "SELECT * FROM generated_batches WHERE routerKey LIKE :legacyPattern " +
            "ORDER BY createdAtEpochMs DESC, batchId DESC"
    )
    fun getLegacy(legacyPattern: String): Flow<List<GeneratedBatchEntity>>

    @Query(
        "SELECT batchId, routerKey, date, createdAtEpochMs, profileName, " +
            "count, pricePerCard, prefix, routerHost, printedAtEpochMs, mode " +
            "FROM generated_batches WHERE routerKey = :routerKey " +
            "ORDER BY createdAtEpochMs DESC, batchId DESC"
    )
    fun getForRouterSummaries(
        routerKey: String,
    ): Flow<List<GeneratedBatchSummary>>

    @Query(
        "SELECT batchId, routerKey, date, createdAtEpochMs, profileName, " +
            "count, pricePerCard, prefix, routerHost, printedAtEpochMs, mode " +
            "FROM generated_batches WHERE routerKey LIKE :legacyPattern " +
            "ORDER BY createdAtEpochMs DESC, batchId DESC"
    )
    fun getLegacySummaries(
        legacyPattern: String,
    ): Flow<List<GeneratedBatchSummary>>

    @Query(
        "SELECT COUNT(*) FROM generated_batches " +
            "WHERE routerKey LIKE :legacyPattern"
    )
    suspend fun countLegacy(legacyPattern: String): Int

    @Query("SELECT * FROM generated_batches WHERE batchId = :batchId")
    suspend fun getById(batchId: String): GeneratedBatchEntity?

    /** Explicit delete of ONE batch by id (user-confirmed in UI). */
    @Query("DELETE FROM generated_batches WHERE batchId = :batchId")
    suspend fun deleteById(batchId: String)

    /** Re-encryption sweep only (LegacyCardSecretReencryptor): legacy rows
     *  (not enc:v2:, non-blank) as raw stored strings. */
    @Query(
        "SELECT batchId, cardsJson AS storedSecret FROM generated_batches " +
            "WHERE cardsJson != '' AND cardsJson NOT LIKE 'enc:v2:%'"
    )
    suspend fun getLegacySecretsForReencryption(): List<LegacyBatchSecretRow>

    /** Compare-and-swap on the exact stored value read: 0 rows means a
     *  newer write won and must not be overwritten. */
    @Query(
        "UPDATE generated_batches SET cardsJson = :newValue " +
            "WHERE batchId = :batchId AND cardsJson = :expectedOld"
    )
    suspend fun reencryptSecretCas(batchId: String, expectedOld: String, newValue: String): Int
}

/** Serializes the exact cards of a batch into the entity's cardsJson column. */
fun GeneratedBatchEntity.Companion.fromCards(
    batchId: String,
    routerKey: String,
    date: String,
    profileName: String,
    pricePerCard: Int,
    prefix: String,
    routerHost: String,
    cards: List<com.example.data.model.UserManagerUser>,
    createdAtEpochMs: Long = System.currentTimeMillis(),
    mode: String = CardBatchMode.USER_MANAGER.name,
    printedAtEpochMs: Long = 0L
): GeneratedBatchEntity {
    val arr = JSONArray()
    cards.forEach { u ->
        arr.put(JSONObject().apply {
            put("username", u.username)
            put("password", u.password)
            put("profile", u.profile)
            put("comment", u.comment)
            put("active", u.active)
            put("uptimeUsed", u.uptimeUsed)
            put("serialNumber", u.serialNumber)
        })
    }
    return GeneratedBatchEntity(
        batchId = batchId,
        routerKey = routerKey,
        date = date,
        createdAtEpochMs = createdAtEpochMs,
        profileName = profileName,
        count = cards.size,
        pricePerCard = pricePerCard,
        prefix = prefix,
        routerHost = routerHost,
        cardsJson = StoredCardsJson(arr.toString()),
        printedAtEpochMs = printedAtEpochMs,
        mode = mode
    )
}

/**
 * Parses cardsJson back into models.
 *
 * Throws on corruption instead of returning an empty list: an empty result
 * used to trigger prefix-matching fallbacks that can print cards which are
 * not part of this batch. Callers must surface the error and must not print.
 * The exception message contains no card data.
 */
fun GeneratedBatchEntity.toCards(): List<com.example.data.model.UserManagerUser> {
    val arr = try {
        JSONArray(cardsJson.plain)
    } catch (e: Exception) {
        throw IllegalStateException("Stored cards for batch $batchId are unreadable", e)
    }
    return (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        com.example.data.model.UserManagerUser(
            username = o.optString("username"),
            password = o.optString("password"),
            profile = o.optString("profile", "default"),
            active = o.optBoolean("active", true),
            uptimeUsed = o.optString("uptimeUsed", "0s"),
            serialNumber = o.optString("serialNumber", "-"),
            comment = o.optString("comment", "")
        )
    }
}
