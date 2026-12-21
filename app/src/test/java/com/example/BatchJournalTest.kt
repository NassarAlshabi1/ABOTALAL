package com.example

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.BatchCardFilter
import com.example.data.local.JournalCard
import com.example.data.local.JournalCardStatus
import com.example.data.local.decodeJournalCards
import com.example.data.local.encodeJournalCards
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** P0: only created + profile-linked cards are printable; journal round-trips;
 *  the v7→v8 migration creates the journal/maintenance tables. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BatchJournalTest {

    private fun card(name: String, status: JournalCardStatus, profile: String = "p1", error: String = "") =
        JournalCard(username = name, password = "pw-$name", profile = profile, status = status, error = error)

    @Test
    fun `only profile-linked cards are printable`() {
        val cards = listOf(
            card("ok1", JournalCardStatus.PROFILE_LINKED),
            card("created-unlinked", JournalCardStatus.CREATED),
            card("failed", JournalCardStatus.FAILED, error = "already have user"),
            card("pending", JournalCardStatus.PENDING),
            card("linked-no-profile", JournalCardStatus.PROFILE_LINKED, profile = "")
        )
        assertEquals(listOf("ok1"), BatchCardFilter.printable(cards).map { it.username })
        assertEquals(4, BatchCardFilter.failed(cards).size)
        val summary = BatchCardFilter.failureSummary(cards)
        assertTrue(summary.contains("created-unlinked"))
        assertTrue(summary.contains("already have user"))
        assertTrue(summary.contains("لن تُطبع"))
    }

    @Test
    fun `journal cards encode and decode round trip`() {
        val cards = listOf(
            card("a", JournalCardStatus.PROFILE_LINKED),
            card("b", JournalCardStatus.FAILED, error = "trap: no such profile")
        )
        val decoded = decodeJournalCards(encodeJournalCards(cards))
        assertEquals(cards, decoded)
        // Corrupt journal JSON is a named failure, never an empty batch (B17).
        try {
            decodeJournalCards("not json")
            org.junit.Assert.fail("corrupt journal must throw")
        } catch (e: IllegalStateException) {
            assertTrue(e.message!!.contains("تالفة"))
        }
    }

    @Test
    fun `migration 7 to 8 creates journal and maintenance tables`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val configuration = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(null)
            .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                override fun onCreate(db: SupportSQLiteDatabase) {}
                override fun onUpgrade(db: SupportSQLiteDatabase, old: Int, new: Int) {}
            })
            .build()
        val db = FrameworkSQLiteOpenHelperFactory().create(configuration).writableDatabase
        AppDatabase.MIGRATION_7_8.migrate(db)
        val tables = mutableSetOf<String>()
        db.query("SELECT name FROM sqlite_master WHERE type='table'").use { cursor ->
            while (cursor.moveToNext()) tables.add(cursor.getString(0))
        }
        assertTrue("batch_journal missing: $tables", "batch_journal" in tables)
        assertTrue("maintenance_state missing: $tables", "maintenance_state" in tables)
        // Idempotent: running it again must not throw (IF NOT EXISTS).
        AppDatabase.MIGRATION_7_8.migrate(db)
        db.close()
    }

    @Test
    fun `migration 9 to 10 adds journal mode with user manager default`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val configuration = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(null)
            .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                override fun onCreate(db: SupportSQLiteDatabase) {}
                override fun onUpgrade(db: SupportSQLiteDatabase, old: Int, new: Int) {}
            })
            .build()
        val db = FrameworkSQLiteOpenHelperFactory().create(configuration).writableDatabase
        // Minimal v9-shaped journal table (no mode column yet).
        db.execSQL(
            "CREATE TABLE `batch_journal` (`batchId` TEXT NOT NULL, " +
                "`state` TEXT NOT NULL DEFAULT 'IN_PROGRESS', PRIMARY KEY(`batchId`))"
        )
        db.execSQL("INSERT INTO `batch_journal` (`batchId`) VALUES ('BATCH-legacy')")
        AppDatabase.MIGRATION_9_10.migrate(db)
        db.query("SELECT `mode` FROM `batch_journal` WHERE `batchId` = 'BATCH-legacy'").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("USER_MANAGER", cursor.getString(0))
        }
        db.close()
    }

    @Test
    fun `empty password profile linked card is printable username only`() {
        val cards = listOf(
            JournalCard(
                username = "empty-pw", password = "", profile = "p1",
                status = JournalCardStatus.PROFILE_LINKED
            ),
            JournalCard(
                username = "space-pw", password = " ", profile = "p1",
                status = JournalCardStatus.PROFILE_LINKED
            ),
            JournalCard(
                username = "empty-unlinked", password = "", profile = "p1",
                status = JournalCardStatus.CREATED
            )
        )
        // Accepted + profile-linked prints even with no password; a
        // whitespace-only password and an unlinked card never do.
        assertEquals(
            listOf("empty-pw"),
            BatchCardFilter.printable(cards).map { it.username }
        )
        // Journal round-trip preserves the empty password exactly (resume
        // must not invent one), through the encrypted-at-rest JSON shape.
        val decoded = decodeJournalCards(encodeJournalCards(cards))
        assertEquals(cards, decoded)
        assertEquals("", decoded[0].password)
        assertEquals("", decoded[0].toUser().password)
    }
}
