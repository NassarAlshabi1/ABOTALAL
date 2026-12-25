package com.example.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.TypeConverters
import com.example.data.model.UserManagerUser
import org.json.JSONArray
import org.json.JSONObject

/** Per-card state inside a batch journal. Only [PROFILE_LINKED] cards may be
 *  printed/sold: a card that was created but never linked to a profile, or
 *  that failed creation, must never reach paper. */
enum class JournalCardStatus { PENDING, CREATED, PROFILE_LINKED, FAILED }

/** Which router menu a journal batch belongs to; resume must never guess. */
enum class CardBatchMode { USER_MANAGER, HOTSPOT }

data class JournalCard(
    val username: String,
    val password: String,
    val profile: String,
    val status: JournalCardStatus = JournalCardStatus.PENDING,
    val error: String = ""
) {
    // An intentionally empty password is a real credential shape (User
    // Manager card that logs in with the username only); it prints as
    // «بدون كلمة مرور». What must never print is an uncreated/unlinked
    // card, or one with no username/profile. A whitespace-only password
    // is neither empty nor usable, so it stays unprintable.
    val printable: Boolean get() = status == JournalCardStatus.PROFILE_LINKED &&
        username.isNotBlank() && profile.isNotBlank() &&
        (password.isEmpty() || password.isNotBlank())
    // Never let a card password reach a log via toString().
    override fun toString(): String =
        "JournalCard(username=$username, password=***, profile=$profile, status=$status, error=$error)"
    fun toUser(): UserManagerUser = UserManagerUser(
        username = username, password = password, profile = profile,
        active = true, uptimeUsed = "0s", downloadLimit = "unlimited"
    )
}

/** Pure filtering logic (unit-tested): printable = created AND profile-linked. */
object BatchCardFilter {
    fun printable(cards: List<JournalCard>): List<JournalCard> = cards.filter { it.printable }
    fun failed(cards: List<JournalCard>): List<JournalCard> = cards.filter { !it.printable }

    /** Arabic failure summary naming each failed card and its reason (capped). */
    fun failureSummary(cards: List<JournalCard>, cap: Int = 20): String {
        val bad = failed(cards)
        if (bad.isEmpty()) return ""
        val listed = bad.take(cap).joinToString("؛ ") { card ->
            val reason = card.error.ifBlank {
                when (card.status) {
                    JournalCardStatus.CREATED -> "أُنشئ دون ربط باقة"
                    JournalCardStatus.PENDING -> "لم يكتمل إنشاؤه"
                    else -> "فشل الإنشاء"
                }
            }
            "${card.username}: $reason"
        }
        val more = if (bad.size > cap) "؛ و${bad.size - cap} كرتاً آخر" else ""
        return "الكروت الفاشلة (${bad.size}) لن تُطبع: $listed$more"
    }
}

/**
 * Serializes journal cards. The result is plaintext JSON in memory only;
 * [BatchJournalCardsConverter] stores it as AES-GCM ciphertext in Room.
 * Never log the returned value.
 */
fun encodeJournalCards(cards: List<JournalCard>): StoredCardsJson {
    val arr = JSONArray()
    cards.forEach { c ->
        arr.put(JSONObject().apply {
            put("username", c.username)
            put("password", c.password)
            put("profile", c.profile)
            put("status", c.status.name)
            put("error", c.error)
        })
    }
    return StoredCardsJson(arr.toString())
}

fun decodeJournalCards(json: StoredCardsJson): List<JournalCard> =
    decodeJournalCards(json.plain)

fun decodeJournalCards(json: String): List<JournalCard> = try {
    val arr = JSONArray(json)
    (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        JournalCard(
            username = o.optString("username"),
            password = o.optString("password"),
            profile = o.optString("profile"),
            status = runCatching {
                JournalCardStatus.valueOf(o.optString("status", "PENDING"))
            }.getOrDefault(JournalCardStatus.PENDING),
            error = o.optString("error")
        )
    }
} catch (e: Exception) {
    // B17: a corrupt journal must never look like an empty batch — cards
    // needing reconciliation would silently vanish. Fail named instead.
    throw IllegalStateException("بيانات جورنال الدفعة تالفة ولا يمكن قراءتها؛ لم تُخفَ أي كروت", e)
}

/**
 * Write-ahead journal for one card batch: inserted BEFORE the first router
 * write and updated as each card progresses, so killing the app mid-batch
 * leaves a reconcilable record instead of orphan cards on the router.
 * state: IN_PROGRESS while running; COMPLETED/PARTIAL when finished.
 * Incomplete (IN_PROGRESS) rows are surfaced on next launch.
 */
@Entity(
    tableName = "batch_journal",
    indices = [
        Index(value = ["routerKey", "state", "createdAt"]),
        Index(value = ["state", "createdAt"])
    ]
)
@TypeConverters(BatchJournalCardsConverter::class)
data class BatchJournalEntity(
    @PrimaryKey val batchId: String,
    /** Stable router identity (host+port+username); legacy key for pre-v9 rows. */
    val routerKey: String,
    val routerHost: String = "",
    val profileName: String = "",
    /** [CardBatchMode] name. Pre-v10 rows default to USER_MANAGER; legacy
     *  voucher journals whose mode is unknowable are refused auto-resume. */
    val mode: String = CardBatchMode.USER_MANAGER.name,
    val state: String = "IN_PROGRESS",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    /** Card JSON incl. passwords: ciphertext at rest, plaintext in memory. */
    val cardsJson: StoredCardsJson = StoredCardsJson.EMPTY
) {
    fun cards(): List<JournalCard> = decodeJournalCards(cardsJson)
    val isIncomplete: Boolean get() = state == "IN_PROGRESS"
}

@Dao
interface BatchJournalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(journal: BatchJournalEntity)

    /**
     * ALL incomplete journals regardless of router. This stays unfiltered on
     * purpose: an interrupted batch on another router must remain visible
     * for reconciliation, not disappear when the user switches routers.
     */
    @Query("SELECT * FROM batch_journal WHERE state = 'IN_PROGRESS' ORDER BY createdAt DESC")
    fun incomplete(): kotlinx.coroutines.flow.Flow<List<BatchJournalEntity>>

    @Query(
        "SELECT * FROM batch_journal WHERE state = 'IN_PROGRESS' AND routerKey = :routerKey " +
            "ORDER BY createdAt DESC"
    )
    fun incompleteForRouter(routerKey: String): kotlinx.coroutines.flow.Flow<List<BatchJournalEntity>>

    @Query(
        "SELECT * FROM batch_journal WHERE state = 'IN_PROGRESS' AND routerKey LIKE :legacyPattern " +
            "ORDER BY createdAt DESC"
    )
    fun incompleteLegacy(legacyPattern: String): kotlinx.coroutines.flow.Flow<List<BatchJournalEntity>>

    @Query("SELECT * FROM batch_journal WHERE batchId = :batchId")
    suspend fun byId(batchId: String): BatchJournalEntity?

    @Query("DELETE FROM batch_journal WHERE batchId = :batchId")
    suspend fun deleteById(batchId: String)

    /** Retention (B17): finished journals older than the cutoff are pruned;
     *  IN_PROGRESS rows are never auto-deleted — they need reconciliation. */
    @Query("DELETE FROM batch_journal WHERE state != 'IN_PROGRESS' AND updatedAt < :cutoffMs")
    suspend fun pruneFinishedBefore(cutoffMs: Long): Int

    /** Re-encryption sweep only (LegacyCardSecretReencryptor): legacy rows
     *  (not enc:v2:, non-blank) as raw stored strings. */
    @Query(
        "SELECT batchId, cardsJson AS storedSecret FROM batch_journal " +
            "WHERE cardsJson != '' AND cardsJson NOT LIKE 'enc:v2:%'"
    )
    suspend fun getLegacySecretsForReencryption(): List<LegacyBatchSecretRow>

    /** Compare-and-swap on the exact stored value read: 0 rows means a
     *  newer write won and must not be overwritten. updatedAt is left
     *  alone — re-encryption is not a journal state change. */
    @Query(
        "UPDATE batch_journal SET cardsJson = :newValue " +
            "WHERE batchId = :batchId AND cardsJson = :expectedOld"
    )
    suspend fun reencryptSecretCas(batchId: String, expectedOld: String, newValue: String): Int
}

/** Persisted maintenance-wizard state (single row, id=1) so leaving/killing
 *  the app after disabling Hotspot still shows the recovery path. */
@Entity(tableName = "maintenance_state")
data class MaintenanceStateEntity(
    @PrimaryKey val id: Int = 1,
    val routerHost: String = "",
    /** Comma-separated WizardStepStatus names, index-aligned with the 9 steps. */
    val statusesCsv: String = "",
    /** Comma-separated Hotspot server .ids the wizard disabled. */
    val disabledHotspotIdsCsv: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface MaintenanceStateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(state: MaintenanceStateEntity)

    @Query("SELECT * FROM maintenance_state WHERE id = 1")
    suspend fun get(): MaintenanceStateEntity?

    @Query("DELETE FROM maintenance_state WHERE id = 1")
    suspend fun clear()
}

// ---------------------------------------------------------------------
// Credential-change journal (batch password change / username-edge rename)
// ---------------------------------------------------------------------

/** Which journaled bulk UM operation a [CredentialChangeJournalEntity]
 *  records. DELETE/ENABLE/DISABLE carry no credential (oldName only);
 *  the kind column is TEXT, so new kinds need no schema migration. */
enum class CredentialChangeKind { PASSWORD, RENAME, DELETE, ENABLE, DISABLE }

/**
 * One item of a credential-change journal. [newPassword] is the NEW
 * credential for PASSWORD items (empty for RENAME): it must survive an
 * app kill mid-batch, so it lives only inside the AES-GCM-encrypted
 * [CredentialChangeJournalEntity.itemsJson] at rest, exactly like batch
 * journal cards. Never log an item; toString redacts the password.
 */
data class CredentialChangeItem(
    val oldName: String,
    val newName: String = "",
    val newPassword: String = "",
    /** [com.example.domain.cards.BatchCredentialChange.ItemStatus] name. */
    val status: String = "PENDING",
    val error: String = "",
) {
    override fun toString(): String =
        "CredentialChangeItem(oldName=$oldName, newName=$newName, " +
            "newPassword=***, status=$status, error=$error)"
}

/** Serializes credential-change items; plaintext JSON in memory only,
 *  ciphertext in Room via [BatchJournalCardsConverter]. Never log it. */
fun encodeCredentialChangeItems(items: List<CredentialChangeItem>): StoredCardsJson {
    val arr = JSONArray()
    items.forEach { item ->
        arr.put(JSONObject().apply {
            put("oldName", item.oldName)
            put("newName", item.newName)
            put("newPassword", item.newPassword)
            put("status", item.status)
            put("error", item.error)
        })
    }
    return StoredCardsJson(arr.toString())
}

fun decodeCredentialChangeItems(json: StoredCardsJson): List<CredentialChangeItem> = try {
    val arr = JSONArray(json.plain)
    (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        CredentialChangeItem(
            oldName = o.optString("oldName"),
            newName = o.optString("newName"),
            newPassword = o.optString("newPassword"),
            status = o.optString("status", "PENDING"),
            error = o.optString("error"),
        )
    }
} catch (e: Exception) {
    // A corrupt credential journal must never look like "nothing pending":
    // changed passwords would silently vanish. Fail named instead.
    throw IllegalStateException(
        "بيانات سجل تغيير الاعتماد تالفة ولا يمكن قراءتها؛ لم تُخفَ أي عملية", e
    )
}

/**
 * Write-ahead journal + outbox bookkeeping for ONE bulk credential edit,
 * inserted BEFORE the first router write and updated as items settle, so
 * killing the app mid-batch leaves the exact new credentials and per-card
 * outcomes reconcilable instead of unknown changed passwords.
 *
 * Deliberately NOT layered on `card_outbox`: that table's pending rows are
 * auto-resumed as card CREATION batches, and a credential edit resumed as
 * creation would write the wrong thing. This row carries its own
 * state/attempts instead. Background work never authenticates from it;
 * resume is manual, on the same router identity, through the repository.
 *
 * state: IN_PROGRESS while running; COMPLETED when every item applied;
 * PARTIAL otherwise (failed/unknown/not-attempted remain resumable).
 */
@Entity(
    tableName = "credential_change_journal",
    indices = [
        Index(value = ["routerKey", "state", "createdAt"]),
        Index(value = ["state", "createdAt"]),
    ]
)
@TypeConverters(CredentialJournalItemsConverter::class)
data class CredentialChangeJournalEntity(
    @PrimaryKey val operationId: String,
    /** Stable router identity (host+port+username); resume only matches this. */
    val routerKey: String,
    val routerHost: String = "",
    /** [CredentialChangeKind] name. */
    val kind: String = CredentialChangeKind.PASSWORD.name,
    val state: String = "IN_PROGRESS",
    val attempts: Int = 0,
    val lastError: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    /** Item JSON incl. new passwords: ciphertext at rest, plaintext in memory. */
    val itemsJson: StoredCardsJson = StoredCardsJson.EMPTY,
) {
    fun items(): List<CredentialChangeItem> = decodeCredentialChangeItems(itemsJson)
    val isIncomplete: Boolean get() = state != "COMPLETED"
    override fun toString(): String =
        "CredentialChangeJournalEntity(operationId=$operationId, kind=$kind, " +
            "state=$state, attempts=$attempts, items=***)"
}

@Dao
interface CredentialChangeJournalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(journal: CredentialChangeJournalEntity)

    @Query("SELECT * FROM credential_change_journal WHERE operationId = :operationId")
    suspend fun byId(operationId: String): CredentialChangeJournalEntity?

    /** ALL incomplete credential edits regardless of router: an interrupted
     *  edit on another router must stay visible for reconciliation. */
    @Query(
        "SELECT * FROM credential_change_journal WHERE state != 'COMPLETED' " +
            "ORDER BY createdAt DESC"
    )
    fun incomplete(): kotlinx.coroutines.flow.Flow<List<CredentialChangeJournalEntity>>

    @Query(
        "SELECT * FROM credential_change_journal WHERE state != 'COMPLETED' " +
            "AND routerKey = :routerKey ORDER BY createdAt DESC"
    )
    suspend fun incompleteForRouter(routerKey: String): List<CredentialChangeJournalEntity>

    @Query("DELETE FROM credential_change_journal WHERE operationId = :operationId")
    suspend fun deleteById(operationId: String)

    /** Retention: finished journals older than the cutoff are pruned;
     *  incomplete rows are never auto-deleted — they need reconciliation. */
    @Query(
        "DELETE FROM credential_change_journal WHERE state = 'COMPLETED' " +
            "AND updatedAt < :cutoffMs"
    )
    suspend fun pruneFinishedBefore(cutoffMs: Long): Int

    @Query(
        "SELECT operationId, itemsJson AS storedSecret " +
            "FROM credential_change_journal " +
            "WHERE itemsJson != '' AND itemsJson NOT LIKE 'enc:v2:%'"
    )
    suspend fun getLegacySecretsForReencryption():
        List<LegacyCredentialSecretRow>

    @Query(
        "UPDATE credential_change_journal SET itemsJson = :newValue " +
            "WHERE operationId = :operationId AND itemsJson = :expectedOld"
    )
    suspend fun reencryptSecretCas(
        operationId: String,
        expectedOld: String,
        newValue: String,
    ): Int
}

/**
 * Marks a generated-batch record whose frozen cards may no longer match
 * the router (an ambiguous credential write, or a record update that
 * failed). Reprint/export of a marked batch requires an explicit
 * verification confirmation instead of silently printing stale
 * credentials. Cleared only by explicit user verification or when a
 * later confirmed update rewrites the record.
 */
@Entity(
    tableName = "batch_credential_stale",
    indices = [Index(value = ["routerKey", "markedAt"])]
)
data class BatchCredentialStaleEntity(
    @PrimaryKey val batchId: String,
    val routerKey: String,
    val markedAt: Long = System.currentTimeMillis(),
    val reason: String = "",
)

@Dao
interface BatchCredentialStaleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(stale: BatchCredentialStaleEntity)

    @Query("SELECT * FROM batch_credential_stale ORDER BY markedAt DESC")
    fun observeAll(): kotlinx.coroutines.flow.Flow<List<BatchCredentialStaleEntity>>

    @Query("SELECT * FROM batch_credential_stale WHERE routerKey = :routerKey")
    suspend fun forRouter(routerKey: String): List<BatchCredentialStaleEntity>

    @Query("DELETE FROM batch_credential_stale WHERE batchId = :batchId")
    suspend fun deleteById(batchId: String)
}
