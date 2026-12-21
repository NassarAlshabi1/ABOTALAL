package com.example.domain.operations

/**
 * Pure home-dashboard snapshot: every number the home screen shows is
 * derived here, once, from facts the app already holds — never inside a
 * composable body and never invented.
 *
 * Honesty rule: a value the app does not actually know is `null`
 * ("غير متاح" in the UI), not a fabricated zero. Router-derived counts are
 * null while disconnected (the repository clears those lists on logout, so
 * their size would be a fake zero), sales are null until a collection is
 * recorded in the local ledger, and the cards' account value is null while
 * any card's profile price is unknown.
 *
 * Independent implementation for this app; no Android, Room or RouterOS
 * dependency, so it is unit-testable without a device or a weak router.
 */

enum class DashboardConnectionStatus { CONNECTED, DISCONNECTED }

/** Minimal per-card facts; deliberately carries no username or password. */
data class DashboardUmCardFact(
    val active: Boolean,
    val confirmedExpired: Boolean,
    val profile: String,
)

data class DashboardBatchFact(
    val count: Int,
    val pricePerCard: Int,
    val createdAtEpochMs: Long,
)

/** One local distributor-ledger movement; [type] is the stored ledger type. */
data class DashboardLedgerFact(
    val type: String,
    val amountMinor: Long,
)

data class DashboardActivityFact(
    val timestampEpochMs: Long,
    val action: String,
    val details: String,
)

data class DashboardSnapshotInput(
    val connected: Boolean,
    val hasCurrentRouter: Boolean,
    val umCards: List<DashboardUmCardFact> = emptyList(),
    /** One entry per hotspot card: true when the card is disabled. */
    val hotspotCardsDisabled: List<Boolean> = emptyList(),
    val profilePrices: Map<String, Int> = emptyMap(),
    val profilesCount: Int = 0,
    val activeSessions: Int = 0,
    val batches: List<DashboardBatchFact> = emptyList(),
    val distributors: Int = 0,
    val ledger: List<DashboardLedgerFact> = emptyList(),
    val pendingOperations: Int = 0,
    val conflicts: Int = 0,
    val cpuPercent: Int? = null,
    val memoryUsedPercent: Int? = null,
    val lastSyncAtEpochMs: Long = 0L,
    val lastRefreshAtEpochMs: Long = 0L,
    val activities: List<DashboardActivityFact> = emptyList(),
    val nowEpochMs: Long = 0L,
    val recentActivityLimit: Int = DashboardSnapshotBuilder.DEFAULT_RECENT_ACTIVITIES,
)

data class DashboardSnapshot(
    val status: DashboardConnectionStatus,
    /** Collected from distributors (ledger COLLECTION net of reversals), minor units. */
    val salesCollectedMinor: Long?,
    val totalCards: Int?,
    val umCards: Int?,
    val hotspotCards: Int?,
    /** Cards still usable: active, not confirmed-expired UM + enabled hotspot. */
    val remainingCards: Int?,
    val activeUmCards: Int?,
    val expiredCards: Int?,
    val activeSessions: Int?,
    /** Sum of UM card prices; null while any card's profile price is unknown. */
    val cardsAccountValue: Long?,
    val unpricedCards: Int,
    /** Cards in local batches created in the last 30 days; null with no router. */
    val generatedCardsLast30Days: Int?,
    val batches: Int?,
    val distributors: Int,
    val profiles: Int?,
    val pendingOperations: Int,
    val conflicts: Int,
    val cpuPercent: Int?,
    val memoryUsedPercent: Int?,
    /** Latest of last successful sync / manual refresh; null if neither happened. */
    val lastUpdateAtEpochMs: Long?,
    val lastSyncAtEpochMs: Long?,
    val recentActivities: List<DashboardActivityFact>,
    val totalActivities: Int,
)

object DashboardSnapshotBuilder {
    const val DEFAULT_RECENT_ACTIVITIES = 5
    private const val DAY_MS = 24L * 60L * 60L * 1000L
    private const val GENERATED_WINDOW_DAYS = 30L

    fun build(input: DashboardSnapshotInput): DashboardSnapshot {
        val connected = input.connected

        var activeUm = 0
        var expired = 0
        var remainingUm = 0
        var accountValue = 0L
        var unpriced = 0
        if (connected) {
            for (card in input.umCards) {
                if (card.active) activeUm++
                if (card.confirmedExpired) expired++
                if (card.active && !card.confirmedExpired) remainingUm++
                val price = input.profilePrices[card.profile]
                if (price == null) unpriced++ else accountValue += price.toLong()
            }
        }
        val remainingHotspot = if (connected) input.hotspotCardsDisabled.count { !it } else 0

        // Sales = money actually collected from distributors, net of
        // reversals. No collection recorded yet means "not available",
        // never a presented zero.
        var collections = 0
        var salesMinor = 0L
        for (entry in input.ledger) {
            when (entry.type) {
                "COLLECTION" -> {
                    collections++
                    salesMinor += entry.amountMinor
                }
                "REVERSAL_COLLECTION" -> {
                    collections++
                    salesMinor -= entry.amountMinor
                }
            }
        }

        val windowStart = input.nowEpochMs - GENERATED_WINDOW_DAYS * DAY_MS
        val generated30 = if (!input.hasCurrentRouter) null else input.batches
            .filter { it.createdAtEpochMs >= windowStart && it.createdAtEpochMs <= input.nowEpochMs }
            .sumOf { it.count.coerceAtLeast(0) }

        val lastSync = input.lastSyncAtEpochMs.takeIf { it > 0L }
        val lastRefresh = input.lastRefreshAtEpochMs.takeIf { it > 0L }

        return DashboardSnapshot(
            status = if (connected) DashboardConnectionStatus.CONNECTED
            else DashboardConnectionStatus.DISCONNECTED,
            salesCollectedMinor = if (collections > 0) salesMinor else null,
            totalCards = if (connected) input.umCards.size + input.hotspotCardsDisabled.size else null,
            umCards = if (connected) input.umCards.size else null,
            hotspotCards = if (connected) input.hotspotCardsDisabled.size else null,
            remainingCards = if (connected) remainingUm + remainingHotspot else null,
            activeUmCards = if (connected) activeUm else null,
            expiredCards = if (connected) expired else null,
            activeSessions = if (connected) input.activeSessions.coerceAtLeast(0) else null,
            cardsAccountValue = if (connected && unpriced == 0) accountValue else null,
            unpricedCards = if (connected) unpriced else 0,
            generatedCardsLast30Days = generated30,
            batches = if (input.hasCurrentRouter) input.batches.size else null,
            distributors = input.distributors.coerceAtLeast(0),
            profiles = if (connected) input.profilesCount.coerceAtLeast(0) else null,
            pendingOperations = input.pendingOperations.coerceAtLeast(0),
            conflicts = input.conflicts.coerceAtLeast(0),
            cpuPercent = if (connected) input.cpuPercent?.coerceIn(0, 100) else null,
            memoryUsedPercent = if (connected) input.memoryUsedPercent?.coerceIn(0, 100) else null,
            lastUpdateAtEpochMs = listOfNotNull(lastSync, lastRefresh).maxOrNull(),
            lastSyncAtEpochMs = lastSync,
            recentActivities = input.activities
                .sortedByDescending { it.timestampEpochMs }
                .take(input.recentActivityLimit.coerceIn(0, 50)),
            totalActivities = input.activities.size,
        )
    }
}

/** One discovered neighbour as a router would report it; all fields optional. */
data class DashboardNeighbor(
    val identity: String = "",
    val address: String = "",
    val interfaceName: String = "",
    val macAddress: String = "",
    val platform: String = "",
)

data class DashboardPage<T>(
    val items: List<T>,
    /** Zero-based, always clamped into range. */
    val page: Int,
    val pageCount: Int,
    val total: Int,
) {
    val hasPrevious: Boolean get() = page > 0
    val hasNext: Boolean get() = page < pageCount - 1
}

object DashboardPager {
    const val DEFAULT_PAGE_SIZE = 5
    const val MAX_PAGE_SIZE = 50

    /**
     * Clamps [requestedPage] so a shrinking list (router disconnect, sync
     * removing rows) can never strand the UI on a page that no longer
     * exists. An empty list is page 0 of 1 with no items.
     */
    fun <T> page(
        items: List<T>,
        requestedPage: Int,
        pageSize: Int = DEFAULT_PAGE_SIZE,
    ): DashboardPage<T> {
        val size = pageSize.coerceIn(1, MAX_PAGE_SIZE)
        val pageCount = if (items.isEmpty()) 1 else (items.size + size - 1) / size
        val page = requestedPage.coerceIn(0, pageCount - 1)
        val from = page * size
        val to = minOf(from + size, items.size)
        return DashboardPage(
            items = if (from >= items.size) emptyList() else items.subList(from, to),
            page = page,
            pageCount = pageCount,
            total = items.size,
        )
    }
}

/**
 * Conservative auto-refresh policy for a weak router: no polling loop.
 * The home screen refreshes manually (pull / button) and, at most, once
 * per long interval while it is in the foreground and connected. The UI
 * drives this from a lifecycle-bound effect, so backgrounding cancels the
 * wait entirely instead of merely skipping a tick.
 */
object DashboardRefreshPolicy {
    const val AUTO_REFRESH_INTERVAL_MS = 5L * 60L * 1000L

    fun shouldAutoRefresh(
        connected: Boolean,
        alreadyRefreshing: Boolean,
        foreground: Boolean,
        elapsedSinceLastRefreshMs: Long,
    ): Boolean = connected && foreground && !alreadyRefreshing &&
        elapsedSinceLastRefreshMs >= AUTO_REFRESH_INTERVAL_MS
}
