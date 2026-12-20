package com.example.data.local

import androidx.room.TypeConverter
import com.example.util.CryptoManager

/**
 * At-rest encryption for card secrets in Room.
 *
 * Why wrapper types instead of a String→String converter: Room cannot tell
 * two String→String converter methods apart (which direction is which?), so
 * the entity field type itself must differ from the stored type. Entities
 * therefore hold [CardPassword]/[StoredCardsJson] (plaintext in memory,
 * redacted toString) and Room stores only `enc:v2:` AES-GCM ciphertext via
 * the entity-level converters below
 * (Room/KSP does not pick up @TypeConverters on a Kotlin property). No Context is needed — CryptoManager
 * talks to the Android Keystore directly — so converters and the v8→v9
 * migration share exactly the same code path.
 *
 * Fail-closed contract:
 *  - Writing throws [com.example.util.CardSecretCryptoException] if the
 *    Keystore key is unavailable; plaintext is never stored as a fallback.
 *  - Reading a prefixed value that fails to decrypt (wrong key/AAD,
 *    tampered) throws; it is never returned as plaintext or blanked.
 *  - Reading legacy plaintext (pre-v9 row that somehow bypassed migration)
 *    returns it so data still opens; [LegacyCardSecretReencryptor] rewrites
 *    such rows encrypted on first access. Values are never logged.
 */

/** A card password held in memory. Stored encrypted; see file doc. */
class CardPassword(val plain: String) {
    override fun equals(other: Any?): Boolean =
        other is CardPassword && plain == other.plain
    override fun hashCode(): Int = plain.hashCode()
    override fun toString(): String = "CardPassword(***)"
    companion object { val EMPTY = CardPassword("") }
}

/** JSON array of cards (contains passwords) held in memory. Stored encrypted. */
class StoredCardsJson(val plain: String) {
    override fun equals(other: Any?): Boolean =
        other is StoredCardsJson && plain == other.plain
    override fun hashCode(): Int = plain.hashCode()
    override fun toString(): String = "StoredCardsJson(***)"
    companion object { val EMPTY = StoredCardsJson("[]") }
}

/** AAD labels binding each ciphertext to its column. Changing one makes
 *  existing values undecryptable — treat as part of the storage format. */
object CardSecretAad {
    const val CACHED_HOTSPOT_PASSWORD = "cached_hotspot_users.password"
    const val CACHED_UM_PASSWORD = "cached_usermanager_users.password"
    const val GENERATED_BATCH_CARDS = "generated_batches.cardsJson"
    const val BATCH_JOURNAL_CARDS = "batch_journal.cardsJson"
}

class CachedHotspotPasswordConverter {
    @TypeConverter
    fun toStorage(value: CardPassword): String =
        CryptoManager.encryptCardSecret(value.plain, CardSecretAad.CACHED_HOTSPOT_PASSWORD)

    @TypeConverter
    fun fromStorage(stored: String): CardPassword =
        CardPassword(CryptoManager.decryptCardSecret(stored, CardSecretAad.CACHED_HOTSPOT_PASSWORD))
}

class CachedUserManagerPasswordConverter {
    @TypeConverter
    fun toStorage(value: CardPassword): String =
        CryptoManager.encryptCardSecret(value.plain, CardSecretAad.CACHED_UM_PASSWORD)

    @TypeConverter
    fun fromStorage(stored: String): CardPassword =
        CardPassword(CryptoManager.decryptCardSecret(stored, CardSecretAad.CACHED_UM_PASSWORD))
}

class GeneratedBatchCardsConverter {
    @TypeConverter
    fun toStorage(value: StoredCardsJson): String =
        CryptoManager.encryptCardSecret(value.plain, CardSecretAad.GENERATED_BATCH_CARDS)

    @TypeConverter
    fun fromStorage(stored: String): StoredCardsJson =
        StoredCardsJson(CryptoManager.decryptCardSecret(stored, CardSecretAad.GENERATED_BATCH_CARDS))
}

class BatchJournalCardsConverter {
    @TypeConverter
    fun toStorage(value: StoredCardsJson): String =
        CryptoManager.encryptCardSecret(value.plain, CardSecretAad.BATCH_JOURNAL_CARDS)

    @TypeConverter
    fun fromStorage(stored: String): StoredCardsJson =
        StoredCardsJson(CryptoManager.decryptCardSecret(stored, CardSecretAad.BATCH_JOURNAL_CARDS))
}

/**
 * First-access re-encryption for any legacy plaintext that reached the
 * database without the v8→v9 migration (e.g. a restored pre-v9 backup
 * opened by a build that then upgraded in place is already handled by the
 * migration; this covers rows written by older code paths sharing the DB).
 *
 * Reading through the DAOs decrypts/converts; writing the same entities back
 * stores ciphertext. Already-encrypted rows are simply re-encrypted with a
 * fresh IV, so this is idempotent. Call once after opening the database,
 * before hydrating UI state. Throws on decrypt failure (fail closed) —
 * callers must surface the error, not proceed with empty/partial data.
 */
object LegacyCardSecretReencryptor {
    suspend fun reencryptAll(
        cacheDao: CacheDao,
        generatedBatchDao: GeneratedBatchDao,
        batchJournalDao: BatchJournalDao
    ) {
        val hotspot = cacheDao.getAllHotspotUsersForReencryption()
        if (hotspot.isNotEmpty()) cacheDao.insertHotspotUsers(hotspot)
        val um = cacheDao.getAllUserManagerUsersForReencryption()
        if (um.isNotEmpty()) cacheDao.insertUserManagerUsers(um)
        generatedBatchDao.getAllForReencryption().forEach { generatedBatchDao.insert(it) }
        batchJournalDao.getAllForReencryption().forEach { batchJournalDao.upsert(it) }
    }
}
