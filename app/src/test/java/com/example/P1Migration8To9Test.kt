package com.example

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.DatabaseMigration8To9
import com.example.data.local.RouterIdentity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * P1: v8→v9 migration encrypts card secrets, adds legacy router identity
 * without losing/merging rows, parses batch creation time, and allows the
 * same username on two routers afterwards (composite keys).
 * A fake encryptor stands in for the Android Keystore (unavailable under
 * Robolectric); the real AES-GCM format is covered by
 * P1CardSecretAndIdentityTest.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class P1Migration8To9Test {

    private fun newDb(context: Context): SupportSQLiteDatabase {
        val configuration = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(null)
            .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                override fun onCreate(db: SupportSQLiteDatabase) {}
                override fun onUpgrade(db: SupportSQLiteDatabase, old: Int, new: Int) {}
            })
            .build()
        return FrameworkSQLiteOpenHelperFactory().create(configuration).writableDatabase
    }

    private fun seedV8(db: SupportSQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE cached_hotspot_users (
                id TEXT NOT NULL, routerHost TEXT NOT NULL, name TEXT NOT NULL,
                password TEXT NOT NULL, profile TEXT NOT NULL, limitUptime TEXT NOT NULL,
                comment TEXT NOT NULL, disabled INTEGER NOT NULL,
                bytesOut INTEGER NOT NULL, bytesIn INTEGER NOT NULL, PRIMARY KEY(id))"""
        )
        db.execSQL(
            "INSERT INTO cached_hotspot_users VALUES " +
                "('1','192.168.88.1','hs1','hs-secret','default','unlimited','',0,0,0)"
        )
        db.execSQL(
            """CREATE TABLE cached_usermanager_users (
                username TEXT NOT NULL, routerHost TEXT NOT NULL, password TEXT NOT NULL,
                profile TEXT NOT NULL, active INTEGER NOT NULL, uptimeUsed TEXT NOT NULL,
                downloadLimit TEXT NOT NULL, profileExpired INTEGER NOT NULL,
                PRIMARY KEY(username))"""
        )
        db.execSQL(
            "INSERT INTO cached_usermanager_users VALUES " +
                "('1001','192.168.88.1','card-secret','p1',1,'0s','unlimited',0)"
        )
        db.execSQL(
            """CREATE TABLE cached_router_stats (
                routerHost TEXT NOT NULL, cpuUsage INTEGER NOT NULL,
                totalMemoryBytes INTEGER NOT NULL, freeMemoryBytes INTEGER NOT NULL,
                boardName TEXT NOT NULL, version TEXT NOT NULL, uptime TEXT NOT NULL,
                activeHotspotUsers INTEGER NOT NULL, activeUserManagerUsers INTEGER NOT NULL,
                totalInterfaces INTEGER NOT NULL, totalSales TEXT NOT NULL,
                generatedVouchers INTEGER NOT NULL, soldVouchers INTEGER NOT NULL,
                remainingVouchers INTEGER NOT NULL, lastSyncTime INTEGER NOT NULL,
                PRIMARY KEY(routerHost))"""
        )
        db.execSQL(
            "INSERT INTO cached_router_stats VALUES " +
                "('192.168.88.1',10,100,50,'RB','6.49','1d',0,0,5,'-',0,0,0,123)"
        )
        db.execSQL(
            """CREATE TABLE cached_usermanager_profiles (
                name TEXT NOT NULL, routerHost TEXT NOT NULL, validity TEXT NOT NULL,
                price INTEGER NOT NULL, sharedUsers INTEGER NOT NULL,
                downloadLimit TEXT NOT NULL, uptimeLimit TEXT NOT NULL,
                templateName TEXT NOT NULL, PRIMARY KEY(name))"""
        )
        db.execSQL(
            "INSERT INTO cached_usermanager_profiles VALUES " +
                "('p1','192.168.88.1','30d',1000,1,'unlimited','unlimited','')"
        )
        db.execSQL(
            """CREATE TABLE cached_hotspot_profiles (
                name TEXT NOT NULL, routerHost TEXT NOT NULL, sharedUsers TEXT NOT NULL,
                rateLimit TEXT NOT NULL, keepaliveTimeout TEXT NOT NULL, PRIMARY KEY(name))"""
        )
        db.execSQL(
            "INSERT INTO cached_hotspot_profiles VALUES " +
                "('default','192.168.88.1','1','unlimited','2m')"
        )
        db.execSQL(
            """CREATE TABLE generated_batches (
                batchId TEXT NOT NULL, date TEXT NOT NULL, profileName TEXT NOT NULL,
                count INTEGER NOT NULL, pricePerCard INTEGER NOT NULL, prefix TEXT NOT NULL,
                routerHost TEXT NOT NULL DEFAULT '', cardsJson TEXT NOT NULL DEFAULT '[]',
                PRIMARY KEY(batchId))"""
        )
        db.execSQL(
            "INSERT INTO generated_batches VALUES " +
                "('BATCH-1','2026/01/02 03:04','p1',1,1000,'','192.168.88.1'," +
                "'[{\"username\":\"1001\",\"password\":\"card-secret\"}]')"
        )
        db.execSQL(
            "INSERT INTO generated_batches VALUES " +
                "('BATCH-2','not-a-date','p1',0,1000,'',''," + "'[]')"
        )
        db.execSQL(
            """CREATE TABLE batch_journal (
                batchId TEXT NOT NULL, routerHost TEXT NOT NULL DEFAULT '',
                profileName TEXT NOT NULL DEFAULT '', state TEXT NOT NULL DEFAULT 'IN_PROGRESS',
                createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL,
                cardsJson TEXT NOT NULL DEFAULT '[]', PRIMARY KEY(batchId))"""
        )
        db.execSQL(
            "INSERT INTO batch_journal VALUES " +
                "('BATCH-3','192.168.88.1','p1','IN_PROGRESS',100,200," +
                "'[{\"username\":\"1002\",\"password\":\"journal-secret\"}]')"
        )
        db.execSQL(
            """CREATE TABLE expired_card_archive (
                id TEXT NOT NULL, routerHost TEXT NOT NULL, username TEXT NOT NULL,
                profile TEXT NOT NULL, price INTEGER NOT NULL, archivedAt INTEGER NOT NULL,
                PRIMARY KEY(id))"""
        )
        db.execSQL(
            "INSERT INTO expired_card_archive VALUES " +
                "('192.168.88.1|1001','192.168.88.1','1001','p1',1000,999)"
        )
    }

    @Test
    fun `migration encrypts secrets, assigns legacy identity, preserves rows`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = newDb(context)
        seedV8(db)

        val encryptedWith = mutableListOf<String>()
        DatabaseMigration8To9.migrate(db) { plain, aad ->
            encryptedWith.add(aad)
            "enc:v2:fake:$plain" // test double; real format tested separately
        }

        fun single(sql: String): String {
            db.query(sql).use { c ->
                assertTrue("no row for: $sql", c.moveToFirst())
                return c.getString(0)
            }
        }

        // Secrets no longer plaintext at rest, AAD per column.
        assertEquals("enc:v2:fake:card-secret",
            single("SELECT password FROM cached_usermanager_users WHERE username='1001'"))
        assertEquals("enc:v2:fake:hs-secret",
            single("SELECT password FROM cached_hotspot_users WHERE id='1'"))
        assertTrue(single("SELECT cardsJson FROM generated_batches WHERE batchId='BATCH-1'")
            .startsWith("enc:v2:fake:"))
        assertTrue(single("SELECT cardsJson FROM batch_journal WHERE batchId='BATCH-3'")
            .startsWith("enc:v2:fake:"))
        assertEquals("[]", single("SELECT cardsJson FROM generated_batches WHERE batchId='BATCH-2'"))
        assertTrue(encryptedWith.contains("cached_usermanager_users.password"))
        assertTrue(encryptedWith.contains("generated_batches.cardsJson"))
        assertTrue(encryptedWith.contains("batch_journal.cardsJson"))

        // Legacy identity: preserved and marked, not merged into a real key.
        val legacy = RouterIdentity.legacyKey("192.168.88.1")
        assertEquals(legacy,
            single("SELECT routerKey FROM cached_usermanager_users WHERE username='1001'"))
        assertEquals(legacy,
            single("SELECT routerKey FROM generated_batches WHERE batchId='BATCH-1'"))
        assertEquals(RouterIdentity.LEGACY_UNASSIGNED,
            single("SELECT routerKey FROM generated_batches WHERE batchId='BATCH-2'"))
        assertFalse(RouterIdentity.isLegacy(
            RouterIdentity.key("192.168.88.1", 8729, "admin")))

        // Chronological order field parsed; unparseable sorts as 0.
        db.query("SELECT createdAtEpochMs FROM generated_batches WHERE batchId='BATCH-1'")
            .use { c -> assertTrue(c.moveToFirst()); assertTrue(c.getLong(0) > 0) }
        db.query("SELECT createdAtEpochMs FROM generated_batches WHERE batchId='BATCH-2'")
            .use { c -> assertTrue(c.moveToFirst()); assertEquals(0L, c.getLong(0)) }

        // No rows lost anywhere.
        for (table in listOf(
            "cached_hotspot_users", "cached_usermanager_users", "cached_router_stats",
            "cached_usermanager_profiles", "cached_hotspot_profiles",
            "batch_journal", "expired_card_archive"
        )) {
            assertEquals("$table row count", "1", single("SELECT COUNT(*) FROM $table"))
        }
        assertEquals("2", single("SELECT COUNT(*) FROM generated_batches"))

        // Same username can now exist on two routers (composite PK).
        val realKey = RouterIdentity.key("192.168.88.1", 8729, "admin")
        db.execSQL(
            "INSERT INTO cached_usermanager_users VALUES " +
                "('$realKey','1001','192.168.88.1','enc:v2:x','p1',1,'0s','unlimited',0)"
        )
        assertEquals("2", single("SELECT COUNT(*) FROM cached_usermanager_users"))

        // Indexes exist.
        val indexes = mutableSetOf<String>()
        db.query("SELECT name FROM sqlite_master WHERE type='index'").use { c ->
            while (c.moveToNext()) indexes.add(c.getString(0))
        }
        assertTrue("index_generated_batches_routerKey_createdAtEpochMs" in indexes)
        assertTrue("index_batch_journal_routerKey_state_createdAt" in indexes)
        db.close()
    }
}
