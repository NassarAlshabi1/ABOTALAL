package com.example

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Exercises AppDatabase's real (non-destructive) Migration objects directly
 * against a bare SupportSQLiteDatabase, catching regressions like a dropped
 * "IF NOT EXISTS", a typo'd column, or a migration that silently fails to
 * create its table — any of which would otherwise only surface as silent
 * data loss/corruption on a real device upgrade, never caught by the rest of
 * the test suite (which always builds a fresh version-5 database).
 *
 * MIGRATION_3_4/4_5 are purely additive (CREATE TABLE IF NOT EXISTS, no
 * transforms of existing tables); MIGRATION_5_6 rebuilds two existing tables
 * to change a column's type, so its test seeds pre-migration rows itself
 * before calling migrate(). Testing migrate() directly — instead of going
 * through Room's full open/upgrade path — exportSchema is on and
 * room.schemaLocation points at app/schemas, but no schema JSON baseline
 * is committed yet, so MigrationTestHelper cannot validate against one;
 * the first CI compile that generates app/schemas/.../13.json should
 * commit it and add a helper-based test. Until then these direct tests
 * assert the exact table/column/index shape Room will validate.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppDatabaseMigrationTest {

    private fun newInMemoryDb(context: Context): SupportSQLiteDatabase {
        val configuration = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(null) // in-memory — no file on disk, isolated per test
            .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                override fun onCreate(db: SupportSQLiteDatabase) {}
                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            })
            .build()
        return FrameworkSQLiteOpenHelperFactory().create(configuration).writableDatabase
    }

    private fun tableExists(db: SupportSQLiteDatabase, table: String): Boolean {
        db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='$table'").use { c ->
            return c.moveToFirst()
        }
    }

    @Test
    fun `migration 3 to 4 creates generated_batches without touching existing data`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = newInMemoryDb(context)
        // A pre-existing table that must survive an additive migration untouched.
        db.execSQL("CREATE TABLE IF NOT EXISTS router_connections (host TEXT PRIMARY KEY)")
        db.execSQL("INSERT INTO router_connections (host) VALUES ('192.168.88.1')")

        AppDatabase.MIGRATION_3_4.migrate(db)

        assertTrue("generated_batches table must exist after migration 3->4", tableExists(db, "generated_batches"))
        db.query("SELECT COUNT(*) FROM router_connections").use { c ->
            c.moveToFirst()
            assertEquals("pre-existing cached router data must survive the migration", 1, c.getInt(0))
        }
        db.close()
    }

    @Test
    fun `migration 4 to 5 creates expired_card_archive with expected columns`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = newInMemoryDb(context)

        AppDatabase.MIGRATION_4_5.migrate(db)

        assertTrue("expired_card_archive table must exist after migration 4->5", tableExists(db, "expired_card_archive"))
        val columns = mutableSetOf<String>()
        db.query("PRAGMA table_info(expired_card_archive)").use { c ->
            val nameIdx = c.getColumnIndex("name")
            while (c.moveToNext()) columns.add(c.getString(nameIdx))
        }
        assertEquals(setOf("id", "routerHost", "username", "profile", "price", "archivedAt"), columns)
        db.close()
    }

    @Test
    fun `migration 4 to 5 is idempotent and safe to run twice`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = newInMemoryDb(context)

        AppDatabase.MIGRATION_4_5.migrate(db)
        AppDatabase.MIGRATION_4_5.migrate(db) // must not throw — relies on IF NOT EXISTS

        assertTrue(tableExists(db, "expired_card_archive"))
        db.close()
    }

    @Test
    fun `migration 5 to 6 converts price columns from REAL to INTEGER without losing rows`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = newInMemoryDb(context)
        // Recreate the pre-migration (v5) schema for the two affected tables and
        // seed real-looking rows, including one fractional legacy price to prove
        // the defensive ROUND() doesn't drop/crash on it.
        db.execSQL(
            """
            CREATE TABLE `cached_usermanager_profiles` (
                `name` TEXT NOT NULL, `routerHost` TEXT NOT NULL, `validity` TEXT NOT NULL DEFAULT '30d',
                `price` REAL NOT NULL DEFAULT 0.0, `sharedUsers` INTEGER NOT NULL DEFAULT 1,
                `downloadLimit` TEXT NOT NULL DEFAULT 'unlimited', `uptimeLimit` TEXT NOT NULL DEFAULT 'unlimited',
                `templateName` TEXT NOT NULL DEFAULT '', PRIMARY KEY(`name`)
            )
            """.trimIndent()
        )
        db.execSQL("INSERT INTO cached_usermanager_profiles (name, routerHost, price) VALUES ('باقة 1000', '192.168.88.1', 1000.0)")
        db.execSQL("INSERT INTO cached_usermanager_profiles (name, routerHost, price) VALUES ('legacy-fraction', '192.168.88.1', 10.5)")
        db.execSQL(
            """
            CREATE TABLE `expired_card_archive` (
                `id` TEXT NOT NULL, `routerHost` TEXT NOT NULL, `username` TEXT NOT NULL,
                `profile` TEXT NOT NULL, `price` REAL NOT NULL DEFAULT 0.0, `archivedAt` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        db.execSQL("INSERT INTO expired_card_archive (id, routerHost, username, profile, price, archivedAt) VALUES ('h|u1', '192.168.88.1', 'u1', 'باقة 1000', 1000.0, 1000)")

        AppDatabase.MIGRATION_5_6.migrate(db)

        db.query("SELECT price FROM cached_usermanager_profiles WHERE name = 'باقة 1000'").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals(1000, c.getInt(0))
        }
        db.query("SELECT price FROM cached_usermanager_profiles WHERE name = 'legacy-fraction'").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("fractional legacy price must round, not be dropped", 11, c.getInt(0))
        }
        db.query("SELECT COUNT(*) FROM expired_card_archive").use { c ->
            c.moveToFirst()
            assertEquals("archived rows must survive the migration", 1, c.getInt(0))
        }
        db.query("SELECT price FROM expired_card_archive WHERE id = 'h|u1'").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals(1000, c.getInt(0))
        }
        db.close()
    }

    @Test
    fun `migration 6 to 7 adds profileExpired and preserves cached users`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = newInMemoryDb(context)
        db.execSQL(
            """
            CREATE TABLE `cached_usermanager_users` (
                `username` TEXT NOT NULL, `routerHost` TEXT NOT NULL, `password` TEXT NOT NULL DEFAULT '',
                `profile` TEXT NOT NULL DEFAULT 'default', `active` INTEGER NOT NULL DEFAULT 1,
                `uptimeUsed` TEXT NOT NULL DEFAULT '0s', `downloadLimit` TEXT NOT NULL DEFAULT 'unlimited',
                PRIMARY KEY(`username`)
            )
            """.trimIndent()
        )
        db.execSQL("INSERT INTO cached_usermanager_users (username, routerHost, uptimeUsed) VALUES ('123', '192.168.88.1', '1h')")

        AppDatabase.MIGRATION_6_7.migrate(db)

        db.query("SELECT profileExpired, uptimeUsed FROM cached_usermanager_users WHERE username = '123'").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("old cache rows default to not-expired", 0, c.getInt(0))
            assertEquals("available uptime survives", "1h", c.getString(1))
        }
        db.close()
    }

    @Test
    fun `migration 5 to 6 is safe to run on empty tables`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = newInMemoryDb(context)
        db.execSQL(
            """
            CREATE TABLE `cached_usermanager_profiles` (
                `name` TEXT NOT NULL, `routerHost` TEXT NOT NULL, `validity` TEXT NOT NULL DEFAULT '30d',
                `price` REAL NOT NULL DEFAULT 0.0, `sharedUsers` INTEGER NOT NULL DEFAULT 1,
                `downloadLimit` TEXT NOT NULL DEFAULT 'unlimited', `uptimeLimit` TEXT NOT NULL DEFAULT 'unlimited',
                `templateName` TEXT NOT NULL DEFAULT '', PRIMARY KEY(`name`)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE `expired_card_archive` (
                `id` TEXT NOT NULL, `routerHost` TEXT NOT NULL, `username` TEXT NOT NULL,
                `profile` TEXT NOT NULL, `price` REAL NOT NULL DEFAULT 0.0, `archivedAt` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )

        AppDatabase.MIGRATION_5_6.migrate(db) // must not throw on empty source tables

        assertTrue(tableExists(db, "cached_usermanager_profiles"))
        assertTrue(tableExists(db, "expired_card_archive"))
        db.close()
    }

    @Test
    fun `migration 12 to 13 creates distributor ledger with unique idempotency`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = newInMemoryDb(context)
        db.execSQL("CREATE TABLE IF NOT EXISTS router_connections (host TEXT PRIMARY KEY)")
        db.execSQL("INSERT INTO router_connections (host) VALUES ('192.168.88.1')")

        AppDatabase.MIGRATION_12_13.migrate(db)

        assertTrue(tableExists(db, "distributors"))
        assertTrue(tableExists(db, "distributor_ledger_entries"))
        db.execSQL(
            "INSERT INTO distributor_ledger_entries " +
                "(id, distributorId, type, amount, idempotencyKey, createdAtEpochMs) " +
                "VALUES ('e1', 'd1', 'CUSTODY', 500, 'k1', 1)"
        )
        // Same idempotency key must be refused by the unique index.
        var refused = false
        try {
            db.execSQL(
                "INSERT INTO distributor_ledger_entries " +
                    "(id, distributorId, type, amount, idempotencyKey, createdAtEpochMs) " +
                    "VALUES ('e2', 'd1', 'CUSTODY', 500, 'k1', 2)"
            )
        } catch (e: Exception) {
            refused = true
        }
        assertTrue("duplicate idempotency key must be refused", refused)
        db.query("SELECT COUNT(*) FROM router_connections").use { c ->
            c.moveToFirst()
            assertEquals(1, c.getInt(0))
        }
        db.close()
    }

    @Test
    fun `migration 12 to 13 is idempotent and matches entity shape exactly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = newInMemoryDb(context)

        AppDatabase.MIGRATION_12_13.migrate(db)
        AppDatabase.MIGRATION_12_13.migrate(db) // IF NOT EXISTS: must not throw

        fun columns(table: String): Map<String, Pair<String, Int>> {
            val result = mutableMapOf<String, Pair<String, Int>>()
            db.query("PRAGMA table_info($table)").use { c ->
                val nameIdx = c.getColumnIndex("name")
                val typeIdx = c.getColumnIndex("type")
                val notNullIdx = c.getColumnIndex("notnull")
                while (c.moveToNext()) {
                    result[c.getString(nameIdx)] =
                        c.getString(typeIdx) to c.getInt(notNullIdx)
                }
            }
            return result
        }

        // Column name -> (declared type, notnull). Amounts/cardCount are
        // INTEGER in SQLite whether Kotlin sees Int or Long, so the Long
        // minor-unit change needs no table rebuild.
        assertEquals(
            mapOf(
                "id" to ("TEXT" to 1), "name" to ("TEXT" to 1),
                "phone" to ("TEXT" to 1), "note" to ("TEXT" to 1),
                "createdAtEpochMs" to ("INTEGER" to 1),
                "archived" to ("INTEGER" to 1),
            ),
            columns("distributors"),
        )
        assertEquals(
            mapOf(
                "id" to ("TEXT" to 1), "distributorId" to ("TEXT" to 1),
                "type" to ("TEXT" to 1), "amount" to ("INTEGER" to 1),
                "cardCount" to ("INTEGER" to 1), "note" to ("TEXT" to 1),
                "idempotencyKey" to ("TEXT" to 1),
                "createdAtEpochMs" to ("INTEGER" to 1),
            ),
            columns("distributor_ledger_entries"),
        )

        // Both indexes exist, and the idempotency one is unique.
        val indexes = mutableMapOf<String, Int>()
        db.query("PRAGMA index_list(distributor_ledger_entries)").use { c ->
            val nameIdx = c.getColumnIndex("name")
            val uniqueIdx = c.getColumnIndex("unique")
            while (c.moveToNext()) indexes[c.getString(nameIdx)] = c.getInt(uniqueIdx)
        }
        assertEquals(
            1,
            indexes["index_distributor_ledger_entries_idempotencyKey"],
        )
        assertEquals(
            0,
            indexes["index_distributor_ledger_entries_distributorId_createdAtEpochMs"],
        )

        // Defaults: a minimal insert gets phone/note/archived/cardCount.
        db.execSQL(
            "INSERT INTO distributors (id, name, createdAtEpochMs) " +
                "VALUES ('d1', 'موزع', 1)"
        )
        db.execSQL(
            "INSERT INTO distributor_ledger_entries " +
                "(id, distributorId, type, amount, idempotencyKey, createdAtEpochMs) " +
                "VALUES ('e1', 'd1', 'OPENING_CREDIT', 1050, 'opening:d1', 1)"
        )
        db.query(
            "SELECT archived, (SELECT cardCount FROM distributor_ledger_entries " +
                "WHERE id = 'e1') FROM distributors WHERE id = 'd1'"
        ).use { c ->
            assertTrue(c.moveToFirst())
            assertEquals(0, c.getInt(0))
            assertEquals(0, c.getInt(1))
        }
        db.close()
    }

    @Test
    fun `migration 13 to 14 creates credential journal and stale marks`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = newInMemoryDb(context)
        db.execSQL("CREATE TABLE IF NOT EXISTS router_connections (host TEXT PRIMARY KEY)")
        db.execSQL("INSERT INTO router_connections (host) VALUES ('192.168.88.1')")
        // v13 ledger amounts are whole units; v14 reads minor units.
        db.execSQL(
            "CREATE TABLE distributor_ledger_entries " +
                "(id TEXT PRIMARY KEY, amount INTEGER NOT NULL)"
        )
        db.execSQL("INSERT INTO distributor_ledger_entries (id, amount) VALUES ('e1', 500)")

        AppDatabase.MIGRATION_13_14.migrate(db)
        // Idempotent: additive IF NOT EXISTS only.
        AppDatabase.MIGRATION_13_14.migrate(db)

        assertTrue(tableExists(db, "credential_change_journal"))
        assertTrue(tableExists(db, "batch_credential_stale"))
        db.execSQL(
            "INSERT INTO credential_change_journal " +
                "(operationId, routerKey, kind, state, createdAt, updatedAt, itemsJson) " +
                "VALUES ('CRED-1', 'rk', 'PASSWORD', 'PARTIAL', 1, 2, 'enc:v2:x')"
        )
        db.query(
            "SELECT state, attempts FROM credential_change_journal " +
                "WHERE operationId = 'CRED-1'"
        ).use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("PARTIAL", c.getString(0))
            assertEquals(0, c.getInt(1))
        }
        db.query("SELECT COUNT(*) FROM router_connections").use { c ->
            c.moveToFirst()
            assertEquals(1, c.getInt(0))
        }
        // Converted exactly once despite the repeated migrate() above.
        db.query("SELECT amount FROM distributor_ledger_entries WHERE id = 'e1'").use { c ->
            c.moveToFirst()
            assertEquals(50000, c.getInt(0))
        }
        db.close()
    }

    @Test
    fun `migration 14 to 15 adds batch mode defaulting to user manager`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = newInMemoryDb(context)
        db.execSQL(
            "CREATE TABLE generated_batches (" +
                "batchId TEXT NOT NULL PRIMARY KEY, routerKey TEXT NOT NULL, " +
                "date TEXT NOT NULL, createdAtEpochMs INTEGER NOT NULL, " +
                "profileName TEXT NOT NULL, count INTEGER NOT NULL, " +
                "pricePerCard INTEGER NOT NULL, prefix TEXT NOT NULL, " +
                "routerHost TEXT NOT NULL DEFAULT '', " +
                "cardsJson TEXT NOT NULL DEFAULT '[]', " +
                "printedAtEpochMs INTEGER NOT NULL DEFAULT 0)"
        )
        db.execSQL(
            "INSERT INTO generated_batches " +
                "(batchId, routerKey, date, createdAtEpochMs, profileName, " +
                "count, pricePerCard, prefix) " +
                "VALUES ('b1', 'rk', '2026/01/01', 1, 'p1', 2, 100, 'c')"
        )
        AppDatabase.MIGRATION_14_15.migrate(db)
        db.query("SELECT mode FROM generated_batches WHERE batchId = 'b1'")
            .use { c ->
                assertTrue(c.moveToFirst())
                // Legacy rows can only be UM batches: Hotspot batches
                // were not recorded before v15.
                assertEquals("USER_MANAGER", c.getString(0))
            }
        db.execSQL(
            "INSERT INTO generated_batches " +
                "(batchId, routerKey, date, createdAtEpochMs, profileName, " +
                "count, pricePerCard, prefix, mode) " +
                "VALUES ('b2', 'rk', '2026/01/02', 2, 'hs1', 3, 0, 'h', 'HOTSPOT')"
        )
        db.query("SELECT mode FROM generated_batches WHERE batchId = 'b2'")
            .use { c ->
                assertTrue(c.moveToFirst())
                assertEquals("HOTSPOT", c.getString(0))
            }
        db.close()
    }

    @Test
    fun `migration 15 to 16 adds distributor prices and custody link`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = newInMemoryDb(context)
        db.execSQL(
            "CREATE TABLE distributor_ledger_entries (" +
                "id TEXT NOT NULL PRIMARY KEY, distributorId TEXT NOT NULL, " +
                "type TEXT NOT NULL, amount INTEGER NOT NULL, " +
                "cardCount INTEGER NOT NULL DEFAULT 0, " +
                "note TEXT NOT NULL DEFAULT '', " +
                "idempotencyKey TEXT NOT NULL, " +
                "createdAtEpochMs INTEGER NOT NULL)"
        )
        db.execSQL(
            "INSERT INTO distributor_ledger_entries " +
                "(id, distributorId, type, amount, idempotencyKey, createdAtEpochMs) " +
                "VALUES ('e1', 'd1', 'CUSTODY', 50000, 'k1', 1)"
        )
        AppDatabase.MIGRATION_15_16.migrate(db)
        assertTrue(tableExists(db, "distributor_profile_prices"))
        db.query(
            "SELECT amount, batchId, profileName, mode " +
                "FROM distributor_ledger_entries WHERE id = 'e1'"
        ).use { c ->
            assertTrue(c.moveToFirst())
            // Existing money is untouched; the link starts empty.
            assertEquals(50000, c.getInt(0))
            assertEquals("", c.getString(1))
            assertEquals("", c.getString(2))
            assertEquals("", c.getString(3))
        }
        db.execSQL(
            "INSERT INTO distributor_profile_prices " +
                "(distributorId, mode, profileName, priceMinor, updatedAtEpochMs) " +
                "VALUES ('d1', 'HOTSPOT', 'hs1', 750, 2)"
        )
        db.query(
            "SELECT priceMinor FROM distributor_profile_prices " +
                "WHERE distributorId = 'd1'"
        ).use { c ->
            assertTrue(c.moveToFirst())
            assertEquals(750, c.getInt(0))
        }
        db.close()
    }

    @Test
    fun `migration 16 to 17 adds grocery kind and location`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = newInMemoryDb(context)
        db.execSQL(
            "CREATE TABLE distributors (" +
                "id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, " +
                "phone TEXT NOT NULL DEFAULT '', note TEXT NOT NULL DEFAULT '', " +
                "createdAtEpochMs INTEGER NOT NULL, " +
                "archived INTEGER NOT NULL DEFAULT 0)"
        )
        db.execSQL(
            "INSERT INTO distributors (id, name, createdAtEpochMs) " +
                "VALUES ('d1', 'موزع قديم', 1)"
        )
        AppDatabase.MIGRATION_16_17.migrate(db)
        db.query(
            "SELECT kind, location FROM distributors WHERE id = 'd1'"
        ).use { c ->
            assertTrue(c.moveToFirst())
            // Legacy rows stay distributors with no location.
            assertEquals("DISTRIBUTOR", c.getString(0))
            assertEquals("", c.getString(1))
        }
        db.execSQL(
            "INSERT INTO distributors " +
                "(id, name, createdAtEpochMs, kind, location) " +
                "VALUES ('g1', 'بقالة النور', 2, 'GROCERY', 'حي السوق')"
        )
        db.query(
            "SELECT kind, location FROM distributors WHERE id = 'g1'"
        ).use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("GROCERY", c.getString(0))
            assertEquals("حي السوق", c.getString(1))
        }
        db.close()
    }

    @Test
    fun `migration 17 to 18 adds FK CHECK placeholder orphans and journal AAD`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = newInMemoryDb(context)
        db.execSQL(
            "CREATE TABLE distributors (id TEXT NOT NULL PRIMARY KEY, " +
                "name TEXT NOT NULL, phone TEXT NOT NULL DEFAULT '', " +
                "note TEXT NOT NULL DEFAULT '', " +
                "createdAtEpochMs INTEGER NOT NULL, " +
                "archived INTEGER NOT NULL DEFAULT 0, " +
                "kind TEXT NOT NULL DEFAULT 'DISTRIBUTOR', " +
                "location TEXT NOT NULL DEFAULT '')"
        )
        db.execSQL(
            "CREATE TABLE distributor_ledger_entries (id TEXT NOT NULL PRIMARY KEY, " +
                "distributorId TEXT NOT NULL, type TEXT NOT NULL, " +
                "amount INTEGER NOT NULL, cardCount INTEGER NOT NULL DEFAULT 0, " +
                "note TEXT NOT NULL DEFAULT '', idempotencyKey TEXT NOT NULL, " +
                "createdAtEpochMs INTEGER NOT NULL, " +
                "batchId TEXT NOT NULL DEFAULT '', " +
                "profileName TEXT NOT NULL DEFAULT '', " +
                "mode TEXT NOT NULL DEFAULT '')"
        )
        db.execSQL(
            "CREATE TABLE distributor_profile_prices (distributorId TEXT NOT NULL, " +
                "mode TEXT NOT NULL, profileName TEXT NOT NULL, " +
                "priceMinor INTEGER NOT NULL, updatedAtEpochMs INTEGER NOT NULL, " +
                "PRIMARY KEY(distributorId, mode, profileName))"
        )
        db.execSQL(
            "CREATE TABLE credential_change_journal (operationId TEXT NOT NULL PRIMARY KEY, " +
                "itemsJson TEXT NOT NULL DEFAULT '')"
        )
        // Invalid kind normalizes; orphan entry/price keep their money
        // under an archived placeholder; negative amount clamps.
        db.execSQL(
            "INSERT INTO distributors (id, name, createdAtEpochMs, kind) " +
                "VALUES ('d1', 'shop', 1, 'WEIRD')"
        )
        db.execSQL(
            "INSERT INTO distributor_ledger_entries " +
                "(id, distributorId, type, amount, idempotencyKey, createdAtEpochMs) " +
                "VALUES ('e1', 'ghost', 'CUSTODY', -500, 'k1', 2)"
        )
        db.execSQL(
            "INSERT INTO distributor_profile_prices VALUES " +
                "('ghost2', 'USER_MANAGER', '1M', 100, 2)"
        )
        val plainItems = "[{\"oldName\":\"1001\"}]"
        // Keystore is unavailable under Robolectric; without a test key
        // encryptCardSecret fails closed before the migration even runs.
        installTestCryptoKey()
        val oldAadCipher = com.example.core.security.CryptoManager
            .encryptCardSecret(
                plainItems,
                com.example.data.local.CardSecretAad.BATCH_JOURNAL_CARDS,
            )
        db.execSQL(
            "INSERT INTO credential_change_journal (operationId, itemsJson) " +
                "VALUES ('op1', ?)",
            arrayOf(oldAadCipher),
        )

        AppDatabase.MIGRATION_17_18.migrate(db)

        db.query("SELECT kind FROM distributors WHERE id = 'd1'").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("DISTRIBUTOR", c.getString(0))
        }
        db.query(
            "SELECT archived FROM distributors WHERE id = 'ghost'"
        ).use { c ->
            assertTrue(c.moveToFirst())
            assertEquals(1, c.getInt(0))
        }
        db.query(
            "SELECT amount FROM distributor_ledger_entries WHERE id = 'e1'"
        ).use { c ->
            assertTrue(c.moveToFirst())
            assertEquals(0, c.getInt(0))
        }
        // FK landed on entries.
        db.query(
            "PRAGMA foreign_key_list(distributor_ledger_entries)"
        ).use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("distributors", c.getString(2))
        }
        // CHECK rejects an invalid kind now.
        var checkRejected = false
        try {
            db.execSQL(
                "INSERT INTO distributors (id, name, createdAtEpochMs, kind) " +
                    "VALUES ('d2', 'x', 3, 'WEIRD')"
            )
        } catch (_: Exception) {
            checkRejected = true
        }
        assertTrue(checkRejected)
        // Journal items now decrypt under their own AAD only.
        db.query(
            "SELECT itemsJson FROM credential_change_journal " +
                "WHERE operationId = 'op1'"
        ).use { c ->
            assertTrue(c.moveToFirst())
            val stored = c.getString(0)
            assertEquals(
                plainItems,
                com.example.core.security.CryptoManager.decryptCardSecret(
                    stored,
                    com.example.data.local.CardSecretAad
                        .CREDENTIAL_JOURNAL_ITEMS,
                ),
            )
        }
        db.close()
    }
}
