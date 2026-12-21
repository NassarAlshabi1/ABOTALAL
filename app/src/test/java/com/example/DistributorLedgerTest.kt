package com.example

import com.example.data.local.LedgerEntryEntity
import com.example.domain.distributor.DistributorLedger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class DistributorLedgerTest {

    private fun entry(type: String, amount: Int, cards: Int = 0) = LedgerEntryEntity(
        id = "$type-$amount-$cards",
        distributorId = "d1",
        type = type,
        amount = amount,
        cardCount = cards,
        idempotencyKey = "k-$type-$amount-$cards",
        createdAtEpochMs = 0L,
    )

    @Test
    fun balance_openingPlusCustodyMinusCollectionExpenseIncentive() {
        val summary = DistributorLedger.summarize(
            listOf(
                entry("OPENING", 100),
                entry("CUSTODY", 500, cards = 50),
                entry("COLLECTION", 300),
                entry("EXPENSE", 40),
                entry("INCENTIVE", 25),
            )
        )
        assertEquals(235, summary.owed)
        assertEquals(50, summary.custodyCards)
        assertEquals(300, summary.collected)
    }

    @Test
    fun balance_creditIsNegativeNeverClamped() {
        val summary = DistributorLedger.summarize(
            listOf(entry("CUSTODY", 100), entry("COLLECTION", 150))
        )
        assertEquals(-50, summary.owed)
    }

    @Test
    fun validate_rejectsNegativeZeroAndMisplacedCardCount() {
        assertNotNull(
            DistributorLedger.validateEntry(DistributorLedger.EntryType.CUSTODY, -1, 0)
        )
        assertNotNull(
            DistributorLedger.validateEntry(DistributorLedger.EntryType.COLLECTION, 0, 0)
        )
        assertNotNull(
            DistributorLedger.validateEntry(DistributorLedger.EntryType.EXPENSE, 10, 5)
        )
        assertNull(
            DistributorLedger.validateEntry(DistributorLedger.EntryType.CUSTODY, 500, 50)
        )
        assertNull(
            DistributorLedger.validateEntry(DistributorLedger.EntryType.OPENING, 0, 0)
        )
    }
}
