package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.DistributorEntity
import com.example.data.local.LedgerEntryEntity
import com.example.domain.distributor.DistributorLedger
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LedgerSummaryAggregateTest {

    @Test
    fun `sql aggregate equals in-memory summarize including reversals`() =
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                .allowMainThreadQueries()
                .build()
            val dao = db.distributorDao()
            dao.insertDistributor(
                DistributorEntity(
                    id = "d1", name = "distributor", createdAtEpochMs = 1L,
                )
            )
            fun entry(
                id: String, type: String, amount: Long, cards: Long = 0,
            ) = LedgerEntryEntity(
                id = id, distributorId = "d1", type = type,
                amount = amount, cardCount = cards,
                idempotencyKey = "k-$id", createdAtEpochMs = 2L,
            )
            listOf(
                entry("1", "OPENING", 10_000),
                entry("2", "CUSTODY", 5_000, cards = 50),
                entry("3", "COLLECTION", 3_000),
                entry("4", "REVERSAL_COLLECTION", 1_000),
                entry("5", "EXPENSE", 500),
                entry("6", "INCENTIVE", 250),
                entry("7", "OPENING_CREDIT", 700),
                entry("8", "REVERSAL_CUSTODY", 1_000, cards = 10),
                entry("9", "MYSTERY", 999),
            ).forEach { dao.insertEntry(it) }

            val row = dao.observeSummaries().first().single()
            val fromSql = DistributorLedger.summarizeRow(row)
            val fromMemory = DistributorLedger.summarize(dao.entriesOf("d1"))
            assertEquals(fromMemory, fromSql)
            assertEquals(2, row.collectionCount)
            assertEquals(9, row.entryCount)
            assertEquals(9, dao.observeEntryCount().first())
            assertEquals(
                listOf("d1"),
                dao.matchingDistributorIdsByType(
                    listOf("COLLECTION", "REVERSAL_COLLECTION"),
                ),
            )
            db.close()
        }
}
