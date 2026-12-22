package com.example.data.local

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.text.SimpleDateFormat
import java.util.Locale
import com.example.core.security.CryptoManager

/**
 * v8 → v9: encrypt card secrets at rest + scope cache/batches by router.
 *
 * For every affected table the migration rebuilds it with:
 *  - a `routerKey` column (stable host+port+username identity). Existing
 *    rows only recorded the host, so they get a clearly-marked legacy key
 *    ([RouterIdentity.legacyKey]) — preserved, queryable via `*Legacy*`
 *    DAO methods, never merged into a real router and never deleted.
 *  - composite primary keys where the old single-column key collided across
 *    routers (cached users/profiles).
 *  - card passwords and cardsJson encrypted with AES-GCM (enc:v2, AAD bound
 *    to the column) via the injected [encryptor] — in production
 *    CryptoManager.encryptCardSecret, which needs no Context. v8 values are
 *    known plaintext, so encryption is unconditional (a password that
 *    literally starts with "enc:v2:" still round-trips).
 *  - `generated_batches.createdAtEpochMs` parsed from the stored date
 *    string (0 when unparseable) for real chronological ordering, plus
 *    routerKey indexes.
 *
 * Atomicity: Room runs migrations inside a transaction, so if encryption
 * fails (Keystore unavailable) the whole migration rolls back and the
 * database stays at v8 with data intact — the app fails closed instead of
 * storing plaintext or losing rows. No secret value is ever logged.
 */
internal object DatabaseMigration8To9 {

    fun migration(encryptor: (plain: String, aad: String) -> String): Migration =
        object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) = migrate(db, encryptor)
        }

    fun migrate(db: SupportSQLiteDatabase, encryptor: (String, String) -> String) {
        rebuild(
            db, "cached_hotspot_users",
            createSql = """
                CREATE TABLE `cached_hotspot_users_new` (
                    `routerKey` TEXT NOT NULL, `id` TEXT NOT NULL, `routerHost` TEXT NOT NULL,
                    `name` TEXT NOT NULL, `password` TEXT NOT NULL, `profile` TEXT NOT NULL,
                    `limitUptime` TEXT NOT NULL, `comment` TEXT NOT NULL,
                    `disabled` INTEGER NOT NULL, `bytesOut` INTEGER NOT NULL, `bytesIn` INTEGER NOT NULL,
                    PRIMARY KEY(`routerKey`, `id`)
                )""",
            transform = { row ->
                row["routerKey"] = RouterIdentity.legacyKey(row.string("routerHost"))
                row.encryptColumn("password", CardSecretAad.CACHED_HOTSPOT_PASSWORD, encryptor)
            }
        )
        rebuild(
            db, "cached_usermanager_users",
            createSql = """
                CREATE TABLE `cached_usermanager_users_new` (
                    `routerKey` TEXT NOT NULL, `username` TEXT NOT NULL, `routerHost` TEXT NOT NULL,
                    `password` TEXT NOT NULL, `profile` TEXT NOT NULL, `active` INTEGER NOT NULL,
                    `uptimeUsed` TEXT NOT NULL, `downloadLimit` TEXT NOT NULL,
                    `profileExpired` INTEGER NOT NULL,
                    PRIMARY KEY(`routerKey`, `username`)
                )""",
            transform = { row ->
                row["routerKey"] = RouterIdentity.legacyKey(row.string("routerHost"))
                row.encryptColumn("password", CardSecretAad.CACHED_UM_PASSWORD, encryptor)
            }
        )
        rebuild(
            db, "cached_router_stats",
            createSql = """
                CREATE TABLE `cached_router_stats_new` (
                    `routerKey` TEXT NOT NULL, `routerHost` TEXT NOT NULL,
                    `cpuUsage` INTEGER NOT NULL, `totalMemoryBytes` INTEGER NOT NULL,
                    `freeMemoryBytes` INTEGER NOT NULL, `boardName` TEXT NOT NULL,
                    `version` TEXT NOT NULL, `uptime` TEXT NOT NULL,
                    `activeHotspotUsers` INTEGER NOT NULL, `activeUserManagerUsers` INTEGER NOT NULL,
                    `totalInterfaces` INTEGER NOT NULL, `totalSales` TEXT NOT NULL,
                    `generatedVouchers` INTEGER NOT NULL, `soldVouchers` INTEGER NOT NULL,
                    `remainingVouchers` INTEGER NOT NULL, `lastSyncTime` INTEGER NOT NULL,
                    PRIMARY KEY(`routerKey`)
                )""",
            transform = { row ->
                row["routerKey"] = RouterIdentity.legacyKey(row.string("routerHost"))
            }
        )
        rebuild(
            db, "cached_usermanager_profiles",
            createSql = """
                CREATE TABLE `cached_usermanager_profiles_new` (
                    `routerKey` TEXT NOT NULL, `name` TEXT NOT NULL, `routerHost` TEXT NOT NULL,
                    `validity` TEXT NOT NULL, `price` INTEGER NOT NULL, `sharedUsers` INTEGER NOT NULL,
                    `downloadLimit` TEXT NOT NULL, `uptimeLimit` TEXT NOT NULL, `templateName` TEXT NOT NULL,
                    PRIMARY KEY(`routerKey`, `name`)
                )""",
            transform = { row ->
                row["routerKey"] = RouterIdentity.legacyKey(row.string("routerHost"))
            }
        )
        rebuild(
            db, "cached_hotspot_profiles",
            createSql = """
                CREATE TABLE `cached_hotspot_profiles_new` (
                    `routerKey` TEXT NOT NULL, `name` TEXT NOT NULL, `routerHost` TEXT NOT NULL,
                    `sharedUsers` TEXT NOT NULL, `rateLimit` TEXT NOT NULL, `keepaliveTimeout` TEXT NOT NULL,
                    PRIMARY KEY(`routerKey`, `name`)
                )""",
            transform = { row ->
                row["routerKey"] = RouterIdentity.legacyKey(row.string("routerHost"))
            }
        )
        rebuild(
            db, "generated_batches",
            createSql = """
                CREATE TABLE `generated_batches_new` (
                    `batchId` TEXT NOT NULL, `routerKey` TEXT NOT NULL, `date` TEXT NOT NULL,
                    `createdAtEpochMs` INTEGER NOT NULL, `profileName` TEXT NOT NULL,
                    `count` INTEGER NOT NULL, `pricePerCard` INTEGER NOT NULL, `prefix` TEXT NOT NULL,
                    `routerHost` TEXT NOT NULL, `cardsJson` TEXT NOT NULL,
                    PRIMARY KEY(`batchId`)
                )""",
            transform = { row ->
                row["routerKey"] = RouterIdentity.legacyKey(row.string("routerHost"))
                row["createdAtEpochMs"] = parseBatchDate(row.string("date"))
                row.encryptCardsJson(CardSecretAad.GENERATED_BATCH_CARDS, encryptor)
            }
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_generated_batches_routerKey_createdAtEpochMs` " +
                "ON `generated_batches` (`routerKey`, `createdAtEpochMs`)"
        )
        rebuild(
            db, "batch_journal",
            createSql = """
                CREATE TABLE `batch_journal_new` (
                    `batchId` TEXT NOT NULL, `routerKey` TEXT NOT NULL, `routerHost` TEXT NOT NULL,
                    `profileName` TEXT NOT NULL, `state` TEXT NOT NULL,
                    `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `cardsJson` TEXT NOT NULL,
                    PRIMARY KEY(`batchId`)
                )""",
            transform = { row ->
                row["routerKey"] = RouterIdentity.legacyKey(row.string("routerHost"))
                row.encryptCardsJson(CardSecretAad.BATCH_JOURNAL_CARDS, encryptor)
            }
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_batch_journal_routerKey_state_createdAt` " +
                "ON `batch_journal` (`routerKey`, `state`, `createdAt`)"
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_batch_journal_state_createdAt` " +
                "ON `batch_journal` (`state`, `createdAt`)"
        )
        rebuild(
            db, "expired_card_archive",
            createSql = """
                CREATE TABLE `expired_card_archive_new` (
                    `id` TEXT NOT NULL, `routerKey` TEXT NOT NULL, `routerHost` TEXT NOT NULL,
                    `username` TEXT NOT NULL, `profile` TEXT NOT NULL,
                    `price` INTEGER NOT NULL, `archivedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )""",
            transform = { row ->
                row["routerKey"] = RouterIdentity.legacyKey(row.string("routerHost"))
            }
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_expired_card_archive_routerKey_archivedAt` " +
                "ON `expired_card_archive` (`routerKey`, `archivedAt`)"
        )
    }

    private fun MutableMap<String, Any?>.string(column: String): String =
        (this[column] as? String) ?: ""

    private fun MutableMap<String, Any?>.encryptColumn(
        column: String,
        aad: String,
        encryptor: (String, String) -> String
    ) {
        val plain = string(column)
        if (plain.isNotEmpty()) this[column] = encryptor(plain, aad)
    }

    private fun MutableMap<String, Any?>.encryptCardsJson(
        aad: String,
        encryptor: (String, String) -> String
    ) {
        val plain = string("cardsJson")
        // "[]"/blank carry no secret; normalize blank to "[]" and leave the
        // empty array readable (converter passes it through, next write encrypts).
        this["cardsJson"] = when {
            plain.isBlank() -> "[]"
            plain == "[]" -> "[]"
            else -> encryptor(plain, aad)
        }
    }

    private fun parseBatchDate(date: String): Long {
        for (pattern in listOf("yyyy/MM/dd HH:mm", "yyyy/MM/dd HH:mm:ss")) {
            try {
                val parsed = SimpleDateFormat(pattern, Locale.US)
                    .apply { isLenient = false }
                    .parse(date.trim())
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
                // try next pattern; unparseable legacy dates sort last (0)
            }
        }
        return 0L
    }

    /**
     * Streams rows one at a time into the new table (never loads a whole
     * table into memory: batch/journal tables can hold large encrypted
     * JSON on low-memory phones). Room's migration transaction makes the
     * create/copy/drop/rename atomic.
     */
    private fun rebuild(
        db: SupportSQLiteDatabase,
        table: String,
        createSql: String,
        transform: (MutableMap<String, Any?>) -> Unit
    ) {
        db.execSQL(createSql.trimIndent())
        val newTable = "${table}_new"
        db.query("SELECT * FROM `$table`").use { cursor ->
            val columns = cursor.columnNames.toList()
            while (cursor.moveToNext()) {
                val row = mutableMapOf<String, Any?>()
                columns.forEachIndexed { index, name ->
                    row[name] = when (cursor.getType(index)) {
                        Cursor.FIELD_TYPE_INTEGER -> cursor.getLong(index)
                        Cursor.FIELD_TYPE_FLOAT -> cursor.getDouble(index)
                        Cursor.FIELD_TYPE_BLOB -> cursor.getBlob(index)
                        Cursor.FIELD_TYPE_NULL -> null
                        else -> cursor.getString(index)
                    }
                }
                transform(row)
                val values = ContentValues()
                for ((column, value) in row) {
                    when (value) {
                        null -> values.putNull(column)
                        is String -> values.put(column, value)
                        is Long -> values.put(column, value)
                        is Int -> values.put(column, value)
                        is Double -> values.put(column, value)
                        is ByteArray -> values.put(column, value)
                        else -> values.put(column, value.toString())
                    }
                }
                val inserted = db.insert(newTable, SQLiteDatabase.CONFLICT_ABORT, values)
                check(inserted != -1L) { "Migration 8->9 failed copying table $table" }
            }
        }
        db.execSQL("DROP TABLE `$table`")
        db.execSQL("ALTER TABLE `$newTable` RENAME TO `$table`")
    }
}
