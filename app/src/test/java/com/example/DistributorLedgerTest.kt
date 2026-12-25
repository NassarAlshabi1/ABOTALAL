package com.example

import com.example.data.local.DistributorEntity
import com.example.data.local.LedgerEntryEntity
import com.example.domain.distributor.DistributorLedger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class DistributorLedgerTest {

    private fun entry(
        type: String,
        amount: Long,
        cards: Long = 0,
        id: String = "$type-$amount-$cards",
        key: String = "k-$id",
    ) = LedgerEntryEntity(
        id = id,
        distributorId = "d1",
        type = type,
        amount = amount,
        cardCount = cards,
        idempotencyKey = key,
        createdAtEpochMs = 0L,
    )

    // ---- balances (minor units: 100 = 1.00) ----

    @Test
    fun balance_openingPlusCustodyMinusCollectionExpenseIncentive() {
        val summary = DistributorLedger.summarize(
            listOf(
                entry("OPENING", 10_000),
                entry("CUSTODY", 50_000, cards = 50),
                entry("COLLECTION", 30_000),
                entry("EXPENSE", 4_000),
                entry("INCENTIVE", 2_500),
            )
        )
        assertEquals(23_500L, summary.owed)
        assertEquals(50L, summary.custodyCards)
        assertEquals(30_000L, summary.collected)
    }

    @Test
    fun balance_creditIsNegativeNeverClamped() {
        val summary = DistributorLedger.summarize(
            listOf(entry("CUSTODY", 10_000), entry("COLLECTION", 15_000))
        )
        assertEquals(-5_000L, summary.owed)
    }

    @Test
    fun balance_openingCreditCountsAgainstDebt() {
        val summary = DistributorLedger.summarize(
            listOf(
                entry("OPENING_CREDIT", 20_000),
                entry("CUSTODY", 50_000, cards = 10),
            )
        )
        assertEquals(20_000L, summary.openingCredit)
        assertEquals(30_000L, summary.owed)
    }

    @Test
    fun balance_fractionalAmountsAreExact() {
        // 10.50 custody - 0.25 collection = 10.25, no float drift.
        val summary = DistributorLedger.summarize(
            listOf(entry("CUSTODY", 1_050), entry("COLLECTION", 25))
        )
        assertEquals(1_025L, summary.owed)
        assertEquals("10.25", DistributorLedger.formatMinor(summary.owed))
    }

    @Test
    fun balance_overflowThrowsInsteadOfWrapping() {
        try {
            DistributorLedger.summarize(
                listOf(
                    entry("CUSTODY", Long.MAX_VALUE - 10, id = "a"),
                    entry("CUSTODY", 100, id = "b"),
                )
            )
            fail("overflowing sum must throw, not wrap to a negative balance")
        } catch (expected: ArithmeticException) {
            // exact arithmetic refused the corrupt total
        }
    }

    @Test
    fun balance_unknownTypeIsCountedNotSilentlyDropped() {
        val summary = DistributorLedger.summarize(
            listOf(entry("CUSTODY", 1_000), entry("FUTURE_TYPE", 999_999))
        )
        assertEquals(1_000L, summary.owed)
        assertEquals(1, summary.unknownEntries)
    }

    @Test
    fun totals_neverNetCreditorsAgainstDebtors() {
        val debtor = DistributorLedger.summarize(listOf(entry("CUSTODY", 50_000)))
        val creditor = DistributorLedger.summarize(listOf(entry("COLLECTION", 20_000)))
        val settled = DistributorLedger.summarize(emptyList())
        val totals = DistributorLedger.totals(listOf(debtor, creditor, settled))
        assertEquals(50_000L, totals.owedByDistributors)
        assertEquals(20_000L, totals.owedToDistributors)
        assertEquals(30_000L, totals.net)
    }

    // ---- reversal / correction accounting ----

    @Test
    fun reversal_cancelsOriginalBucketAndCards() {
        val original = entry("CUSTODY", 50_000, cards = 50, id = "e1")
        val reversal = DistributorLedger.reversalEntryFor(original, "r1", 1L, "عكس")
        assertEquals("REVERSAL_CUSTODY", reversal.type)
        assertEquals("reversal:e1", reversal.idempotencyKey)
        val summary = DistributorLedger.summarize(listOf(original, reversal))
        assertEquals(0L, summary.owed)
        assertEquals(0L, summary.custodyAmount)
        assertEquals(0L, summary.custodyCards)
        assertEquals(0L, summary.collected) // not disguised as a collection
    }

    @Test
    fun reversal_secondReversalAndReversingAReversalAreRefused() {
        val original = entry("COLLECTION", 5_000, id = "e1")
        val reversal = DistributorLedger.reversalEntryFor(original, "r1", 1L, "")
        val entries = listOf(original, reversal)
        assertNotNull(DistributorLedger.reversalError(original, entries))
        assertNotNull(DistributorLedger.reversalError(reversal, entries))
        assertEquals(setOf("e1"), DistributorLedger.reversedEntryIds(entries))
        assertNull(DistributorLedger.reversalError(original, listOf(original)))
    }

    @Test
    fun label_reversalAndUnknownTypes() {
        assertEquals("عكس: عهدة كروت", DistributorLedger.labelAr("REVERSAL_CUSTODY"))
        assertEquals("رصيد افتتاحي له", DistributorLedger.labelAr("OPENING_CREDIT"))
        assertEquals("WHATEVER", DistributorLedger.labelAr("WHATEVER"))
    }

    // ---- validation ----

    @Test
    fun validate_rejectsNegativeZeroMisplacedCardsAndHugeAmounts() {
        assertNotNull(
            DistributorLedger.validateEntry(DistributorLedger.EntryType.CUSTODY, -1, 0)
        )
        assertNotNull(
            DistributorLedger.validateEntry(DistributorLedger.EntryType.COLLECTION, 0, 0)
        )
        assertNotNull(
            DistributorLedger.validateEntry(DistributorLedger.EntryType.EXPENSE, 1_000, 5)
        )
        assertNotNull(
            DistributorLedger.validateEntry(
                DistributorLedger.EntryType.CUSTODY,
                DistributorLedger.MAX_ENTRY_MINOR + 1, 0,
            )
        )
        assertNotNull(
            DistributorLedger.validateEntry(
                DistributorLedger.EntryType.CUSTODY, 1_000,
                DistributorLedger.MAX_CARD_COUNT + 1,
            )
        )
        assertNull(
            DistributorLedger.validateEntry(DistributorLedger.EntryType.CUSTODY, 50_000, 50)
        )
        assertNull(
            DistributorLedger.validateEntry(DistributorLedger.EntryType.OPENING, 0, 0)
        )
        assertNull(
            DistributorLedger.validateEntry(
                DistributorLedger.EntryType.OPENING_CREDIT, 0, 0,
            )
        )
    }

    // ---- amount parsing: never distort silently ----

    @Test
    fun parse_acceptsFractionsAndAllDigitSets() {
        fun minor(raw: String) = DistributorLedger.parseAmountMinor(raw).minorUnits
        assertEquals(1_050L, minor("10.5"))
        assertEquals(1_050L, minor("10.50"))
        assertEquals(1_050L, minor("10,50"))
        assertEquals(1_050L, minor("١٠٫٥٠")) // Arabic-Indic + Arabic decimal sep
        assertEquals(1_050L, minor("۱۰٫۵۰")) // Eastern Arabic digits
        assertEquals(50_000L, minor("٥٠٠"))
        assertEquals(50L, minor("0.5"))
        assertEquals(50L, minor(".5"))
        assertEquals(0L, minor("0"))
        assertEquals(0L, minor("٠٫٠٠"))
        assertEquals(123_456L, minor("1٬234.56")) // Arabic thousands separator
        assertEquals(123_456L, minor("1 234.56"))
        assertEquals(
            DistributorLedger.MAX_ENTRY_MINOR,
            minor("999999999999.99"),
        )
    }

    @Test
    fun parse_rejectsDistortingOrAmbiguousInputWithExplanation() {
        val rejected = listOf(
            "-500", "+500", "−500", // signs: direction comes from entry type
            "10.555", "1,000", // >2 fraction digits / ambiguous thousands
            "10.", "1.2.3", "10,5.5", "abc", "10a", "١٠x",
            "", "   ", ".", "1٬", "٬100", "10.5٬0",
            "9999999999999", // above per-entry cap
            "99999999999999999999999999", // would overflow Long if multiplied
            "10%", "1e3",
        )
        for (raw in rejected) {
            val parsed = DistributorLedger.parseAmountMinor(raw)
            assertNull("'$raw' must be rejected, not distorted", parsed.minorUnits)
            assertTrue(
                "'$raw' must explain the rejection",
                !parsed.errorAr.isNullOrBlank(),
            )
        }
    }

    @Test
    fun parse_oldDigitStrippingCasesNoLongerDistort() {
        // Regression: the old UI filtered non-digits, turning 10.5 into 105,
        // -500 into 500 and ٥٠٠ into 0.
        assertEquals(1_050L, DistributorLedger.parseAmountMinor("10.5").minorUnits)
        assertNull(DistributorLedger.parseAmountMinor("-500").minorUnits)
        assertEquals(50_000L, DistributorLedger.parseAmountMinor("٥٠٠").minorUnits)
    }

    @Test
    fun parseCardCount_acceptsArabicDigitsRejectsJunk() {
        assertEquals(50L, DistributorLedger.parseCardCount("٥٠"))
        assertEquals(50L, DistributorLedger.parseCardCount("50"))
        assertEquals(0L, DistributorLedger.parseCardCount(""))
        assertNull(DistributorLedger.parseCardCount("-5"))
        assertNull(DistributorLedger.parseCardCount("5.5"))
        assertNull(DistributorLedger.parseCardCount("خمسة"))
        assertNull(DistributorLedger.parseCardCount("99999999"))
    }

    @Test
    fun formatMinor_roundTripsThroughParser() {
        assertEquals("10.5", DistributorLedger.formatMinor(1_050))
        assertEquals("10", DistributorLedger.formatMinor(1_000))
        assertEquals("0.05", DistributorLedger.formatMinor(5))
        assertEquals("0", DistributorLedger.formatMinor(0))
        assertEquals("-50", DistributorLedger.formatMinor(-5_000))
        for (minor in listOf(0L, 5L, 50L, 1_050L, 123_456L, 99_999_999_999_999L)) {
            assertEquals(
                minor,
                DistributorLedger.parseAmountMinor(
                    DistributorLedger.formatMinor(minor)
                ).minorUnits,
            )
        }
    }

    // ---- statement / filter / export / pricing ----

    @Test
    fun statement_runningBalanceChronologicalWithReversal() {
        val custody = entry("CUSTODY", 10_000, cards = 10, id = "e1")
            .copy(createdAtEpochMs = 100, batchId = "B1",
                profileName = "p1", mode = "USER_MANAGER")
        val collection = entry("COLLECTION", 4_000, id = "e2")
            .copy(createdAtEpochMs = 200)
        val reversal = DistributorLedger.reversalEntryFor(
            custody, "e3", 300, "عكس",
        )
        // Reversal keeps the batch link for audit.
        assertEquals("B1", reversal.batchId)
        assertEquals("p1", reversal.profileName)
        val lines = DistributorLedger.statement(
            listOf(collection, reversal, custody)
        )
        assertEquals(listOf("e1", "e2", "e3"), lines.map { it.entry.id })
        assertEquals(
            listOf(10_000L, 6_000L, -4_000L),
            lines.map { it.balanceAfterMinor },
        )
    }

    @Test
    fun filter_queryTypeAndBalance() {
        val entries = listOf(
            entry("CUSTODY", 10_000, id = "e1")
                .copy(note = "دفعة رمضان", profileName = "p1"),
            entry("COLLECTION", 4_000, id = "e2"),
        )
        assertTrue(
            DistributorLedger.matchesFilter(
                "أحمد", "0555", 6_000, entries,
                DistributorLedger.LedgerFilter(query = "رمضان"),
            )
        )
        assertTrue(
            DistributorLedger.matchesFilter(
                "أحمد", "0555", 6_000, entries,
                DistributorLedger.LedgerFilter(
                    typeName = "CUSTODY", balance = "OWED",
                ),
            )
        )
        assertEquals(
            false,
            DistributorLedger.matchesFilter(
                "أحمد", "0555", 6_000, entries,
                DistributorLedger.LedgerFilter(balance = "CREDIT"),
            ),
        )
        assertEquals(
            listOf("e1"),
            DistributorLedger.filterEntries(
                "أحمد", "0555", entries,
                DistributorLedger.LedgerFilter(typeName = "CUSTODY"),
            ).map { it.id },
        )
    }

    @Test
    fun exportRows_headerStatementAndOrphansVisible() {
        val distributor = DistributorEntity(
            id = "d1", name = "أحمد", phone = "0555", createdAtEpochMs = 1,
        )
        val entries = listOf(
            entry("CUSTODY", 10_000, cards = 10, id = "e1")
                .copy(createdAtEpochMs = 100, batchId = "B1",
                    profileName = "p1", mode = "HOTSPOT"),
            entry("COLLECTION", 4_000, id = "e2")
                .copy(distributorId = "gone", createdAtEpochMs = 200),
        )
        val rows = DistributorLedger.exportRows(
            listOf(distributor), entries,
        ) { ms -> "t$ms" }
        assertEquals(3, rows.size)
        assertEquals("الموزع", rows[0][0])
        assertEquals("أحمد", rows[1][0])
        assertEquals("100", rows[1][4])
        assertEquals("B1", rows[1][9])
        assertTrue(rows[2][0].contains("gone"))
    }

    @Test
    fun profilePrice_validationAndCustodyAmount() {
        assertNull(
            DistributorLedger.validateProfilePrice(
                "HOTSPOT", "hs1", 750,
            )
        )
        assertNotNull(
            DistributorLedger.validateProfilePrice("OTHER", "hs1", 750)
        )
        assertNotNull(
            DistributorLedger.validateProfilePrice("HOTSPOT", "", 750)
        )
        assertNotNull(
            DistributorLedger.validateProfilePrice("HOTSPOT", "hs1", 0)
        )
        assertEquals(
            7_500L,
            DistributorLedger.custodyAmountMinor(10, 750),
        )
        assertNull(DistributorLedger.custodyAmountMinor(0, 750))
        assertNull(
            DistributorLedger.custodyAmountMinor(
                Long.MAX_VALUE, Long.MAX_VALUE,
            )
        )
    }

    @Test
    fun `duplicate detection normalizes phone variants and name`() {
        val existing = listOf(
            DistributorLedger.ExistingParty(
                kind = "GROCERY", name = "بقالة النور",
                phone = "+967 777 123 456", archived = false,
            ),
            DistributorLedger.ExistingParty(
                kind = "DISTRIBUTOR", name = "أحمد",
                phone = "777123456", archived = true,
            ),
        )
        // Same grocery, Arabic digits + separators -> phone match.
        val byPhone = DistributorLedger.findDuplicate(
            existing, "GROCERY", "اسم آخر", "٧٧٧-١٢٣-٤٥٦",
        )
        assertEquals(
            DistributorLedger.DuplicateMatch.PHONE, byPhone?.second,
        )
        // 00967 prefix form matches too.
        assertEquals(
            DistributorLedger.DuplicateMatch.PHONE,
            DistributorLedger.findDuplicate(
                existing, "GROCERY", "x", "00967777123456",
            )?.second,
        )
        // Same name, different phone -> name match.
        assertEquals(
            DistributorLedger.DuplicateMatch.NAME,
            DistributorLedger.findDuplicate(
                existing, "GROCERY", "  بقالة   النور ", "711000000",
            )?.second,
        )
        // Other kind never matches: distributor أحمد shares the phone
        // digits but a new grocery with a new name is not its duplicate
        // beyond the grocery phone match above.
        assertNull(
            DistributorLedger.findDuplicate(
                existing, "GROCERY", "بقالة جديدة", "733000000",
            )
        )
        // Empty phone/name never match.
        assertNull(
            DistributorLedger.findDuplicate(existing, "GROCERY", "", "")
        )
    }
}
