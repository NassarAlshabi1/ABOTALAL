package com.example

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import com.example.data.local.AppDatabase
import com.example.data.local.BatchJournalEntity
import com.example.data.local.CardOutboxEntity
import com.example.data.local.RouterIdentity
import com.example.data.local.StoredCardsJson
import com.example.data.outbox.CardOutboxScheduler
import com.example.domain.cards.CardOutboxPolicy
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CardOutboxTest {

    @Test
    fun `auto-resume attempts are bounded`() {
        assertTrue(CardOutboxPolicy.shouldRetry(0))
        assertTrue(CardOutboxPolicy.shouldRetry(4))
        assertFalse(CardOutboxPolicy.shouldRetry(5))
    }

    @Test
    fun `resume only on the same router identity`() {
        val key = RouterIdentity.key("192.168.1.1", 8729, "admin")
        assertTrue(CardOutboxPolicy.canResumeOn(key, key))
        assertFalse(
            CardOutboxPolicy.canResumeOn(
                key, RouterIdentity.key("192.168.1.1", 8729, "other")
            )
        )
        assertFalse(CardOutboxPolicy.canResumeOn(key, null))
    }

    @Test
    fun `journal and outbox land in one transaction`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val operationId = UUID.randomUUID().toString()
        val journal = BatchJournalEntity(
            batchId = "BATCH-1", routerKey = "rk1:test", state = "IN_PROGRESS",
            cardsJson = StoredCardsJson.EMPTY
        )
        val outbox = CardOutboxEntity(
            operationId = operationId, batchId = "BATCH-1", routerKey = "rk1:test"
        )
        db.cardOutboxDao().upsertJournalAndOutbox(journal, outbox)
        assertNotNull(db.batchJournalDao().byId("BATCH-1"))
        assertEquals(operationId, db.cardOutboxDao().byBatchId("BATCH-1")?.operationId)

        // Atomicity: if the outbox write aborts, the journal must not remain.
        db.openHelper.writableDatabase.execSQL(
            "CREATE TRIGGER fail_outbox BEFORE INSERT ON card_outbox " +
                "WHEN NEW.batchId = 'BATCH-2' " +
                "BEGIN SELECT RAISE(ABORT, 'forced'); END"
        )
        try {
            db.cardOutboxDao().upsertJournalAndOutbox(
                journal.copy(batchId = "BATCH-2"),
                outbox.copy(
                    operationId = UUID.randomUUID().toString(), batchId = "BATCH-2"
                )
            )
            fail("forced outbox failure must throw")
        } catch (_: Exception) {
            // expected
        }
        assertNull(db.batchJournalDao().byId("BATCH-2"))
        db.close()
    }

    @Test
    fun `migration 11 to 12 creates outbox and backfills incomplete journals`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val configuration = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(null)
            .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                override fun onCreate(db: SupportSQLiteDatabase) {}
                override fun onUpgrade(db: SupportSQLiteDatabase, old: Int, new: Int) {}
            })
            .build()
        val db = FrameworkSQLiteOpenHelperFactory().create(configuration).writableDatabase
        db.execSQL(
            "CREATE TABLE `batch_journal` (`batchId` TEXT NOT NULL, " +
                "`routerKey` TEXT NOT NULL, `state` TEXT NOT NULL, " +
                "`createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, " +
                "PRIMARY KEY(`batchId`))"
        )
        db.execSQL(
            "INSERT INTO `batch_journal` VALUES ('BATCH-open','rk1:x','IN_PROGRESS',1,2)"
        )
        db.execSQL(
            "INSERT INTO `batch_journal` VALUES ('BATCH-done','rk1:x','COMPLETED',1,2)"
        )
        AppDatabase.MIGRATION_11_12.migrate(db)
        db.query("SELECT batchId, operationId, state FROM card_outbox").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("BATCH-open", cursor.getString(0))
            // Backfilled operationId is a real UUID.
            UUID.fromString(cursor.getString(1))
            assertEquals("PENDING", cursor.getString(2))
            assertFalse(cursor.moveToNext())
        }
        db.close()
    }

    @Test
    fun `enqueueUniqueWork KEEP collapses duplicate enqueues`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        val operationId = UUID.randomUUID().toString()
        CardOutboxScheduler.enqueue(context, operationId)
        CardOutboxScheduler.enqueue(context, operationId)
        CardOutboxScheduler.enqueue(context, operationId)
        val infos = WorkManager.getInstance(context)
            .getWorkInfosForUniqueWork(CardOutboxPolicy.uniqueWorkName(operationId))
            .get()
        assertEquals(1, infos.size)
    }

    @Test
    fun `cancelIfWaiting cancels only waiting rows and keeps the journal`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val journal = BatchJournalEntity(
            batchId = "BATCH-CANCEL", routerKey = "rk1:test",
            state = "IN_PROGRESS", cardsJson = StoredCardsJson.EMPTY,
        )
        db.cardOutboxDao().upsertJournalAndOutbox(
            journal,
            CardOutboxEntity(
                operationId = "op-waiting", batchId = "BATCH-CANCEL",
                routerKey = "rk1:test", state = "WAITING_SESSION",
            ),
        )
        assertEquals(
            1,
            db.cardOutboxDao().cancelIfWaiting("op-waiting", "ألغيت يدوياً", 123L),
        )
        assertEquals("CANCELLED", db.cardOutboxDao().byOperationId("op-waiting")?.state)
        // Journal survives for manual reconciliation/resume.
        assertNotNull(db.batchJournalDao().byId("BATCH-CANCEL"))
        // A second cancel, or cancelling a finished row, changes nothing.
        assertEquals(
            0,
            db.cardOutboxDao().cancelIfWaiting("op-waiting", "مجدداً", 124L),
        )
        db.cardOutboxDao().upsertOutbox(
            CardOutboxEntity(
                operationId = "op-done", batchId = "BATCH-DONE",
                routerKey = "rk1:test", state = "DONE",
            ),
        )
        assertEquals(0, db.cardOutboxDao().cancelIfWaiting("op-done", "x", 125L))
        assertEquals("DONE", db.cardOutboxDao().byOperationId("op-done")?.state)
        db.close()
    }

    @Test
    fun `updateStateIfIn never resurrects cancelled or done rows`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val waiting = listOf("PENDING", "WAITING_SESSION")
        db.cardOutboxDao().upsertOutbox(
            CardOutboxEntity(
                operationId = "op-cas", batchId = "BATCH-CAS",
                routerKey = "rk1:test", state = "PENDING",
            ),
        )
        // Claim from a waiting state works.
        assertEquals(
            1,
            db.cardOutboxDao().updateStateIfIn(
                "op-cas", waiting, "WAITING_SESSION", 1, "waiting", 10L,
            ),
        )
        // Operator cancels; a stale worker write must not resurrect it.
        assertEquals(
            1, db.cardOutboxDao().cancelIfWaiting("op-cas", "cancel", 11L),
        )
        assertEquals(
            0,
            db.cardOutboxDao().updateStateIfIn(
                "op-cas", waiting, "WAITING_SESSION", 1, "stale", 12L,
            ),
        )
        assertEquals(
            "CANCELLED", db.cardOutboxDao().byOperationId("op-cas")?.state,
        )
        // Done rows are equally immune to a late error write.
        db.cardOutboxDao().upsertOutbox(
            CardOutboxEntity(
                operationId = "op-done2", batchId = "BATCH-DONE2",
                routerKey = "rk1:test", state = "DONE",
            ),
        )
        assertEquals(
            0,
            db.cardOutboxDao().updateStateIfIn(
                "op-done2", waiting, "WAITING_SESSION", 2, "late", 13L,
            ),
        )
        assertEquals(
            "DONE", db.cardOutboxDao().byOperationId("op-done2")?.state,
        )
        db.close()
    }
}
