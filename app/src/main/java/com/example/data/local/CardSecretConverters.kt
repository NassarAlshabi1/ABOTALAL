package com.example.data.local

import androidx.room.TypeConverter
import com.example.core.security.CryptoManager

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
 *  - Writing throws [com.example.core.security.CardSecretCryptoException] if the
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
    const val CREDENTIAL_JOURNAL_ITEMS = "credential_change_journal.itemsJson"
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

class CredentialJournalItemsConverter {
    @TypeConverter
    fun toStorage(value: StoredCardsJson): String =
        CryptoManager.encryptCardSecret(value.plain, CardSecretAad.CREDENTIAL_JOURNAL_ITEMS)

    @TypeConverter
    fun fromStorage(stored: String): StoredCardsJson =
        StoredCardsJson(CryptoManager.decryptCardSecret(stored, CardSecretAad.CREDENTIAL_JOURNAL_ITEMS))
}

/** Raw stored-secret row projections for the re-encryption sweep. The
 *  secret column is read as the stored String (no converter), so legacy
 *  plaintext / v1 values are distinguishable from current v2 ciphertext.
 *  Never log [storedSecret]. */
data class LegacyHotspotSecretRow(val routerKey: String, val id: String, val storedSecret: String)
data class LegacyUserManagerSecretRow(val routerKey: String, val username: String, val storedSecret: String)
data class LegacyBatchSecretRow(val batchId: String, val storedSecret: String)
data class LegacyCredentialSecretRow(val operationId: String, val storedSecret: String)

/** One row that could not be re-encrypted. [rowId] names the row (never the
 *  secret value) so the failure is actionable instead of silent. */
data class LegacyReencryptFailure(val table: String, val rowId: String, val reason: String)

data class LegacyReencryptReport(
    val reencrypted: Int,
    /** Rows whose stored value changed under us (a newer write won); the
     *  sweep left them untouched instead of overwriting with stale data. */
    val skippedChanged: Int,
    val failures: List<LegacyReencryptFailure>,
)

/**
 * First-access re-encryption for legacy card secrets that reached the
 * database without the v8→v9 migration (plaintext, or v1 ciphertext without
 * column AAD). Covers rows written by older code paths sharing the DB.
 *
 * B10/B16 contract (the previous version rewrote EVERY row through
 * REPLACE inserts, so a concurrent newer write could be silently rolled
 * back, and one bad row aborted the sweep midway):
 *  - Only legacy rows are selected (stored value not `enc:v2:` and not
 *    blank); current rows are never read or rewritten.
 *  - Each row is updated with a compare-and-swap on the exact stored value
 *    that was read (`UPDATE ... SET secret=:new WHERE pk AND secret=:old`),
 *    touching only the secret column. If a newer write landed first, the
 *    CAS matches 0 rows and the newer value wins — no lost update, and
 *    other columns are never rolled back.
 *  - A failing row (undecryptable v1, Keystore unavailable) does not stop
 *    the rest; failures are collected, named by table+row id, and thrown
 *    together at the end (fail closed — callers must surface them).
 *
 * AAD note: ciphertext is bound to its COLUMN ([CardSecretAad]), not to the
 * individual row. Row-bound AAD is not achievable with Room TypeConverters
 * (the converter sees only the value, never the row key), so binding to the
 * row would require a storage-format/schema redesign and a migration that
 * re-encrypts every row — deliberately not done here; the CAS above is the
 * lost-update fix, and column AAD still stops cross-table/column copying.
 */
object LegacyCardSecretReencryptor {

    suspend fun reencryptAll(
        cacheDao: CacheDao,
        generatedBatchDao: GeneratedBatchDao,
        batchJournalDao: BatchJournalDao,
        credentialChangeJournalDao: CredentialChangeJournalDao? = null,
    ): LegacyReencryptReport {
        var reencrypted = 0
        var skippedChanged = 0
        val failures = mutableListOf<LegacyReencryptFailure>()

        suspend fun <T> sweep(
            table: String,
            aad: String,
            rows: List<T>,
            rowId: (T) -> String,
            stored: (T) -> String,
            casUpdate: suspend (T, String) -> Int,
        ) {
            for (row in rows) {
                try {
                    val old = stored(row)
                    // Decrypt with the old format (plaintext passes through,
                    // v1 has no AAD), re-encrypt as v2 bound to the column.
                    val plain = CryptoManager.decryptCardSecret(old, aad)
                    val newValue = CryptoManager.encryptCardSecret(plain, aad)
                    if (casUpdate(row, newValue) == 1) reencrypted++ else skippedChanged++
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    failures += LegacyReencryptFailure(
                        table = table,
                        rowId = rowId(row),
                        reason = e.message ?: e.javaClass.simpleName,
                    )
                }
            }
        }

        sweep(
            table = "cached_hotspot_users",
            aad = CardSecretAad.CACHED_HOTSPOT_PASSWORD,
            rows = cacheDao.getLegacyHotspotSecretsForReencryption(),
            rowId = { "${it.routerKey}/${it.id}" },
            stored = { it.storedSecret },
        ) { row, newValue ->
            cacheDao.reencryptHotspotSecretCas(row.routerKey, row.id, row.storedSecret, newValue)
        }
        sweep(
            table = "cached_usermanager_users",
            aad = CardSecretAad.CACHED_UM_PASSWORD,
            rows = cacheDao.getLegacyUserManagerSecretsForReencryption(),
            rowId = { "${it.routerKey}/${it.username}" },
            stored = { it.storedSecret },
        ) { row, newValue ->
            cacheDao.reencryptUserManagerSecretCas(row.routerKey, row.username, row.storedSecret, newValue)
        }
        sweep(
            table = "generated_batches",
            aad = CardSecretAad.GENERATED_BATCH_CARDS,
            rows = generatedBatchDao.getLegacySecretsForReencryption(),
            rowId = { it.batchId },
            stored = { it.storedSecret },
        ) { row, newValue ->
            generatedBatchDao.reencryptSecretCas(row.batchId, row.storedSecret, newValue)
        }
        sweep(
            table = "batch_journal",
            aad = CardSecretAad.BATCH_JOURNAL_CARDS,
            rows = batchJournalDao.getLegacySecretsForReencryption(),
            rowId = { it.batchId },
            stored = { it.storedSecret },
        ) { row, newValue ->
            batchJournalDao.reencryptSecretCas(row.batchId, row.storedSecret, newValue)
        }

        if (credentialChangeJournalDao != null) {
            sweep(
                table = "credential_change_journal",
                aad = CardSecretAad.CREDENTIAL_JOURNAL_ITEMS,
                rows = credentialChangeJournalDao
                    .getLegacySecretsForReencryption(),
                rowId = { it.operationId },
                stored = { it.storedSecret },
            ) { row, newValue ->
                credentialChangeJournalDao.reencryptSecretCas(
                    row.operationId, row.storedSecret, newValue,
                )
            }
        }

        val report = LegacyReencryptReport(reencrypted, skippedChanged, failures)
        if (failures.isNotEmpty()) {
            throw com.example.core.security.CardSecretCryptoException(
                "تعذر إعادة تشفير ${failures.size} صفاً قديماً (أُعيد تشفير $reencrypted، " +
                    "وتُرك $skippedChanged لتغيّره أثناء العمل): " +
                    failures.joinToString("؛ ") { "${it.table}/${it.rowId}: ${it.reason}" }
            )
        }
        return report
    }
}
