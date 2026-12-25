package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.DistributorEntity
import com.example.data.local.LedgerEntryEntity
import com.example.data.local.LedgerWriteResult
import com.example.domain.distributor.DistributorLedger
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Room-level regression tests for the distributor ledger writes: atomic
 * distributor+opening creation, idempotency, orphan/archived refusal, and
 * append-only reversal/correction. These run the real DAO against an
 * in-memory Room database, so the guarded INSERT and @Transaction
 * behaviour are exercised exactly as on device.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DistributorDaoTest {

    private lateinit var db: AppDatabase
    private val dao get() = db.distributorDao()

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() = db.close()

    private fun distributor(id: String = "d1", archived: Boolean = false) =
        DistributorEntity(
            id = id, name = "موزع $id", createdAtEpochMs = 1L, archived = archived,
        )

    private fun entry(
        id: String,
        distributorId: String = "d1",
        type: String = "CUSTODY",
        amount: Long = 50_000,
        cards: Long = 50,
        key: String = "k-$id",
    ) = LedgerEntryEntity(
        id = id, distributorId = distributorId, type = type, amount = amount,
        cardCount = cards, idempotencyKey = key, createdAtEpochMs = 2L,
    )

    @Test
    fun create_distributorAndOpeningLandTogether() = runBlocking {
        val opening = entry(id = "o1", type = "OPENING", amount = 10_000, cards = 0, key = "opening:d1")
        assertEquals(
            LedgerWriteResult.CREATED,
            dao.createDistributor(distributor(), opening),
        )
        assertEquals(1, dao.observeDistributors().first().size)
        val summary = DistributorLedger.summarize(dao.entriesOf("d1"))
        assertEquals(10_000L, summary.owed)
    }

    @Test
    fun create_openingCreditIsRepresentable() = runBlocking {
        val opening = entry(
            id = "o1", type = "OPENING_CREDIT", amount = 20_000, cards = 0, key = "opening:d1",
        )
        assertEquals(
            LedgerWriteResult.CREATED,
            dao.createDistributor(distributor(), opening),
        )
        assertEquals(-20_000L, DistributorLedger.summarize(dao.entriesOf("d1")).owed)
    }

    @Test
    fun create_repeatSubmissionDoesNotDuplicate() = runBlocking {
        val opening = entry(id = "o1", type = "OPENING", amount = 10_000, cards = 0, key = "opening:d1")
        assertEquals(LedgerWriteResult.CREATED, dao.createDistributor(distributor(), opening))
        // Same deterministic id (double tap / retry): refused, nothing added.
        assertEquals(
            LedgerWriteResult.DUPLICATE,
            dao.createDistributor(distributor(), opening.copy(id = "o2")),
        )
        assertEquals(1, dao.observeDistributors().first().size)
        assertEquals(1, dao.entriesOf("d1").size)
    }

    @Test
    fun create_openingKeyConflictRollsBackDistributorToo() = runBlocking {
        // Pre-existing entry squatting on the opening key. Since Room
        // v18 the FK refuses a true orphan, so the squatter belongs to
        // another real distributor; the key conflict is what matters.
        dao.createDistributor(distributor(id = "ghost"), null)
        dao.insertEntry(
            entry(id = "orphan", distributorId = "ghost", key = "opening:d1")
        )
        try {
            dao.createDistributor(
                distributor(),
                entry(id = "o1", type = "OPENING", amount = 10_000, cards = 0, key = "opening:d1"),
            )
            fail("conflicting opening key must abort the whole creation")
        } catch (expected: IllegalStateException) {
            // transaction rolled back
        }
        assertEquals(
            "distributor must not survive a failed opening entry",
            0, dao.distributorCount("d1"),
        )
    }

    @Test
    fun addEntry_orphanAndArchivedAreRefused() = runBlocking {
        assertEquals(
            LedgerWriteResult.DISTRIBUTOR_MISSING_OR_ARCHIVED,
            dao.addEntry(entry(id = "e1", distributorId = "ghost")),
        )
        dao.createDistributor(distributor(archived = true), null)
        assertEquals(
            LedgerWriteResult.DISTRIBUTOR_MISSING_OR_ARCHIVED,
            dao.addEntry(entry(id = "e2")),
        )
        assertTrue(dao.entriesOf("d1").isEmpty())
        // After restoring, entries work again.
        dao.unarchiveDistributor("d1")
        assertEquals(LedgerWriteResult.CREATED, dao.addEntry(entry(id = "e3")))
    }

    @Test
    fun addEntry_sameIdempotencyKeyInsertsOnce() = runBlocking {
        dao.createDistributor(distributor(), null)
        assertEquals(LedgerWriteResult.CREATED, dao.addEntry(entry(id = "e1", key = "same")))
        assertEquals(
            LedgerWriteResult.DUPLICATE,
            dao.addEntry(entry(id = "e2", key = "same")),
        )
        assertEquals(1, dao.entriesOf("d1").size)
    }

    @Test
    fun reverse_cancelsOnceAndRefusesSecondReversal() = runBlocking {
        dao.createDistributor(distributor(), null)
        dao.addEntry(entry(id = "e1"))
        assertEquals(
            LedgerWriteResult.CREATED,
            dao.reverseEntry("e1", "r1", "عكس", 3L),
        )
        assertEquals(0L, DistributorLedger.summarize(dao.entriesOf("d1")).owed)
        assertEquals(
            LedgerWriteResult.ALREADY_REVERSED,
            dao.reverseEntry("e1", "r2", "عكس ثانٍ", 4L),
        )
        assertEquals(
            LedgerWriteResult.NOT_REVERSIBLE,
            dao.reverseEntry("r1", "r3", "عكس العكس", 5L),
        )
        assertEquals(
            LedgerWriteResult.ENTRY_NOT_FOUND,
            dao.reverseEntry("missing", "r4", "", 6L),
        )
        assertEquals(2, dao.entriesOf("d1").size) // history kept, nothing deleted
    }

    @Test
    fun correct_replacesAmountAndCardsAtomically() = runBlocking {
        dao.createDistributor(distributor(), null)
        dao.addEntry(entry(id = "e1", amount = 50_000, cards = 50))
        assertEquals(
            LedgerWriteResult.CREATED,
            dao.correctEntry(
                entryId = "e1", reversalId = "r1", correctedId = "c1",
                correctedAmountMinor = 30_000, correctedCardCount = 30,
                note = "تصحيح", correctionKey = "correction:1", createdAtEpochMs = 3L,
            ),
        )
        val summary = DistributorLedger.summarize(dao.entriesOf("d1"))
        assertEquals(30_000L, summary.owed)
        assertEquals(30L, summary.custodyCards)
        // The corrected entry itself can later be corrected again.
        assertEquals(
            LedgerWriteResult.CREATED,
            dao.correctEntry(
                entryId = "c1", reversalId = "r2", correctedId = "c2",
                correctedAmountMinor = 0, correctedCardCount = 0,
                note = "إلغاء", correctionKey = "correction:2", createdAtEpochMs = 4L,
            ),
        )
        assertEquals(0L, DistributorLedger.summarize(dao.entriesOf("d1")).owed)
    }

    @Test
    fun correct_duplicateCorrectionKeyWritesNothing() = runBlocking {
        dao.createDistributor(distributor(), null)
        dao.addEntry(entry(id = "e1"))
        dao.addEntry(entry(id = "e2", type = "COLLECTION", amount = 1_000, cards = 0, key = "taken"))
        assertEquals(
            LedgerWriteResult.DUPLICATE,
            dao.correctEntry(
                entryId = "e1", reversalId = "r1", correctedId = "c1",
                correctedAmountMinor = 30_000, correctedCardCount = 30,
                note = "", correctionKey = "taken", createdAtEpochMs = 3L,
            ),
        )
        // No reversal was written either: the original still stands.
        assertEquals(2, dao.entriesOf("d1").size)
        assertEquals(
            LedgerWriteResult.CREATED,
            dao.reverseEntry("e1", "r9", "عكس", 4L),
        )
    }

    @Test
    fun archive_keepsBalanceVisibleAndRestorable() = runBlocking {
        dao.createDistributor(
            distributor(),
            entry(id = "o1", type = "OPENING", amount = 10_000, cards = 0, key = "opening:d1"),
        )
        assertEquals(1, dao.archiveDistributor("d1"))
        assertTrue(dao.observeDistributors().first().isEmpty())
        val archived = dao.observeArchivedDistributors().first()
        assertEquals(1, archived.size)
        assertEquals(
            "archiving must not hide the debt",
            10_000L,
            DistributorLedger.summarize(dao.entriesOf("d1")).owed,
        )
        // Reversal/correction still work while archived.
        assertEquals(LedgerWriteResult.CREATED, dao.reverseEntry("o1", "r1", "عكس", 3L))
        assertEquals(1, dao.unarchiveDistributor("d1"))
        assertEquals(1, dao.observeDistributors().first().size)
    }
}
