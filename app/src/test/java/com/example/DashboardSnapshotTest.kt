package com.example

import com.example.domain.operations.DashboardActivityFact
import com.example.domain.operations.DashboardBatchFact
import com.example.domain.operations.DashboardConnectionStatus
import com.example.domain.operations.DashboardLedgerFact
import com.example.domain.operations.DashboardPager
import com.example.domain.operations.DashboardRefreshPolicy
import com.example.domain.operations.DashboardSnapshotBuilder
import com.example.domain.operations.DashboardSnapshotInput
import com.example.domain.operations.DashboardUmCardFact
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DashboardSnapshotTest {

    private val now = 1_800_000_000_000L
    private val day = 24L * 60 * 60 * 1000

    private fun connectedInput() = DashboardSnapshotInput(
        connected = true,
        hasCurrentRouter = true,
        umCards = listOf(
            DashboardUmCardFact(active = true, confirmedExpired = false, profile = "10M"),
            DashboardUmCardFact(active = true, confirmedExpired = true, profile = "10M"),
            DashboardUmCardFact(active = false, confirmedExpired = false, profile = "20M"),
        ),
        hotspotCardsDisabled = listOf(false, false, true),
        profilePrices = mapOf("10M" to 100, "20M" to 200),
        profilesCount = 4,
        activeSessions = 2,
        batches = listOf(
            DashboardBatchFact(count = 10, pricePerCard = 100, createdAtEpochMs = now - day),
            DashboardBatchFact(count = 7, pricePerCard = 100, createdAtEpochMs = now - 40 * day),
        ),
        distributors = 3,
        ledger = listOf(
            DashboardLedgerFact("COLLECTION", 50_000),
            DashboardLedgerFact("COLLECTION", 25_000),
            DashboardLedgerFact("REVERSAL_COLLECTION", 5_000),
            DashboardLedgerFact("CUSTODY", 999_999),
        ),
        pendingOperations = 1,
        conflicts = 2,
        cpuPercent = 42,
        memoryUsedPercent = 61,
        lastSyncAtEpochMs = now - 60_000,
        lastRefreshAtEpochMs = now - 10_000,
        activities = listOf(
            DashboardActivityFact(now - 3_000, "أقدم", ""),
            DashboardActivityFact(now - 1_000, "الأحدث", ""),
            DashboardActivityFact(now - 2_000, "أوسط", ""),
        ),
        nowEpochMs = now,
    )

    @Test
    fun `connected snapshot derives cards remaining active and sales from real facts`() {
        val s = DashboardSnapshotBuilder.build(connectedInput())
        assertEquals(DashboardConnectionStatus.CONNECTED, s.status)
        assertEquals(6, s.totalCards)
        assertEquals(3, s.umCards)
        assertEquals(3, s.hotspotCards)
        // Remaining = 1 usable UM + 2 enabled hotspot; expired/disabled excluded.
        assertEquals(3, s.remainingCards)
        assertEquals(2, s.activeUmCards)
        assertEquals(1, s.expiredCards)
        assertEquals(2, s.activeSessions)
        // 100 + 100 + 200, all profiles priced.
        assertEquals(400L, s.cardsAccountValue)
        assertEquals(0, s.unpricedCards)
        // Collections net of reversal; custody is not a sale.
        assertEquals(70_000L, s.salesCollectedMinor)
        // Only the batch inside 30 days counts toward the generated footer.
        assertEquals(10, s.generatedCardsLast30Days)
        assertEquals(2, s.batches)
        assertEquals(4, s.profiles)
        assertEquals(now - 10_000, s.lastUpdateAtEpochMs)
        assertEquals(now - 60_000, s.lastSyncAtEpochMs)
        assertEquals(listOf("الأحدث", "أوسط", "أقدم"), s.recentActivities.map { it.action })
        assertEquals(3, s.totalActivities)
    }

    @Test
    fun `disconnected snapshot reports unavailable instead of invented zeroes`() {
        val s = DashboardSnapshotBuilder.build(
            connectedInput().copy(
                connected = false,
                hasCurrentRouter = false,
                umCards = emptyList(),
                hotspotCardsDisabled = emptyList(),
                ledger = emptyList(),
                lastSyncAtEpochMs = 0,
                lastRefreshAtEpochMs = 0,
            ),
        )
        assertEquals(DashboardConnectionStatus.DISCONNECTED, s.status)
        assertNull(s.totalCards)
        assertNull(s.remainingCards)
        assertNull(s.activeSessions)
        assertNull(s.cardsAccountValue)
        assertNull(s.salesCollectedMinor)
        assertNull(s.generatedCardsLast30Days)
        assertNull(s.batches)
        assertNull(s.profiles)
        assertNull(s.cpuPercent)
        assertNull(s.lastUpdateAtEpochMs)
        // Local facts stay real while disconnected.
        assertEquals(3, s.distributors)
        assertEquals(1, s.pendingOperations)
    }

    @Test
    fun `unpriced card makes account value unavailable and is counted`() {
        val s = DashboardSnapshotBuilder.build(
            connectedInput().copy(profilePrices = mapOf("10M" to 100)),
        )
        assertNull(s.cardsAccountValue)
        assertEquals(1, s.unpricedCards)
    }

    @Test
    fun `connected with genuinely no cards is a real zero not unavailable`() {
        val s = DashboardSnapshotBuilder.build(
            connectedInput().copy(
                umCards = emptyList(),
                hotspotCardsDisabled = emptyList(),
                activeSessions = 0,
            ),
        )
        assertEquals(0, s.totalCards)
        assertEquals(0, s.remainingCards)
        assertEquals(0L, s.cardsAccountValue)
    }

    @Test
    fun `recent activities are newest first and limited`() {
        val many = (1..9).map { DashboardActivityFact(now - it * 1_000L, "a$it", "") }
        val s = DashboardSnapshotBuilder.build(
            connectedInput().copy(activities = many, recentActivityLimit = 5),
        )
        assertEquals(listOf("a1", "a2", "a3", "a4", "a5"), s.recentActivities.map { it.action })
        assertEquals(9, s.totalActivities)
    }

    @Test
    fun `pager slices clamps and survives shrinking lists`() {
        val items = (1..12).toList()
        val first = DashboardPager.page(items, requestedPage = 0, pageSize = 5)
        assertEquals(listOf(1, 2, 3, 4, 5), first.items)
        assertEquals(3, first.pageCount)
        assertFalse(first.hasPrevious)
        assertTrue(first.hasNext)

        val last = DashboardPager.page(items, requestedPage = 99, pageSize = 5)
        assertEquals(2, last.page)
        assertEquals(listOf(11, 12), last.items)
        assertTrue(last.hasPrevious)
        assertFalse(last.hasNext)

        // List shrank under a remembered page: clamp, never strand or crash.
        val shrunk = DashboardPager.page(listOf(1, 2), requestedPage = 2, pageSize = 5)
        assertEquals(0, shrunk.page)
        assertEquals(listOf(1, 2), shrunk.items)

        val empty = DashboardPager.page(emptyList<Int>(), requestedPage = 3, pageSize = 5)
        assertEquals(0, empty.page)
        assertEquals(1, empty.pageCount)
        assertTrue(empty.items.isEmpty())
        assertFalse(empty.hasNext)

        val negative = DashboardPager.page(items, requestedPage = -4, pageSize = 0)
        assertEquals(0, negative.page)
        assertEquals(1, negative.items.size)
    }

    @Test
    fun `auto refresh is long interval foreground connected and never overlaps`() {
        val interval = DashboardRefreshPolicy.AUTO_REFRESH_INTERVAL_MS
        assertTrue(interval >= 5L * 60 * 1000)
        assertTrue(
            DashboardRefreshPolicy.shouldAutoRefresh(
                connected = true, alreadyRefreshing = false,
                foreground = true, elapsedSinceLastRefreshMs = interval,
            ),
        )
        assertFalse(
            DashboardRefreshPolicy.shouldAutoRefresh(
                connected = true, alreadyRefreshing = false,
                foreground = true, elapsedSinceLastRefreshMs = interval - 1,
            ),
        )
        assertFalse(
            DashboardRefreshPolicy.shouldAutoRefresh(
                connected = false, alreadyRefreshing = false,
                foreground = true, elapsedSinceLastRefreshMs = interval * 2,
            ),
        )
        assertFalse(
            DashboardRefreshPolicy.shouldAutoRefresh(
                connected = true, alreadyRefreshing = true,
                foreground = true, elapsedSinceLastRefreshMs = interval * 2,
            ),
        )
        assertFalse(
            DashboardRefreshPolicy.shouldAutoRefresh(
                connected = true, alreadyRefreshing = false,
                foreground = false, elapsedSinceLastRefreshMs = interval * 2,
            ),
        )
    }
}
