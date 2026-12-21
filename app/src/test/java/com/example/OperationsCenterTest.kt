package com.example

import com.example.domain.operations.HealthLevel
import com.example.domain.operations.HomeOperationsSummary
import com.example.domain.operations.LocalBatchCard
import com.example.domain.operations.LocalMaintenanceSchedule
import com.example.domain.operations.RouterHealthInput
import com.example.domain.operations.RouterHealthPolicy
import com.example.domain.operations.SyncConflictType
import com.example.domain.operations.SyncConflicts
import com.example.domain.operations.SyncOutcome
import com.example.domain.operations.SyncPlan
import com.example.domain.operations.SyncScope
import com.example.domain.operations.SyncSection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OperationsCenterTest {

    @Test
    fun `full sync is sequential and covers cards profiles sessions system batches`() {
        assertEquals(
            listOf(
                SyncSection.UM_PROFILES, SyncSection.UM_CARDS,
                SyncSection.HOTSPOT_PROFILES, SyncSection.HOTSPOT_CARDS,
                SyncSection.ACTIVE_SESSIONS, SyncSection.SYSTEM,
                SyncSection.LOCAL_BATCHES,
            ),
            SyncPlan.sections(SyncScope.FULL),
        )
        assertEquals(
            listOf(SyncSection.ACTIVE_SESSIONS),
            SyncPlan.sections(SyncScope.SESSIONS),
        )
    }

    @Test
    fun `partial sync never reports success`() {
        assertEquals(SyncOutcome.SUCCESS, SyncPlan.outcome(7, 0, 7, false))
        assertEquals(SyncOutcome.PARTIAL, SyncPlan.outcome(6, 1, 7, false))
        assertEquals(SyncOutcome.FAILED, SyncPlan.outcome(0, 2, 7, false))
        assertEquals(SyncOutcome.CANCELLED, SyncPlan.outcome(3, 0, 7, true))
        assertEquals(0.5f, SyncPlan.fraction(2, 4), 0.001f)
    }

    @Test
    fun `conflicts report missing mismatch duplicate and stale without passwords`() {
        val conflicts = SyncConflicts.detect(
            localCards = listOf(
                LocalBatchCard("b1", "ok", "10M"),
                LocalBatchCard("b1", "gone", "10M"),
                LocalBatchCard("b2", "moved", "10M"),
                LocalBatchCard("b3", "ok", "10M"),
                LocalBatchCard("b4", "changed", "10M"),
            ),
            routerProfilesByUsername = mapOf(
                "ok" to "10M", "moved" to "20M", "changed" to "10M",
            ),
            staleBatchIds = setOf("b4"),
        )
        assertEquals(
            listOf(
                SyncConflictType.MISSING_ON_ROUTER,
                SyncConflictType.PROFILE_MISMATCH,
                SyncConflictType.DUPLICATE_LOCAL,
                SyncConflictType.STALE_BATCH,
            ),
            conflicts.map { it.type },
        )
    }

    @Test
    fun `health thresholds are conservative and missing readings are not invented`() {
        val critical = RouterHealthPolicy.assess(
            RouterHealthInput(
                cpuPercent = 95, memoryUsedPercent = 50,
                storageUsedPercent = 50, connectionTablePercent = 72,
                backupCount = 1,
            ),
        )
        assertEquals(HealthLevel.CRITICAL, critical.level)
        assertTrue(critical.findingsAr.any { it.contains("جدول تتبع الاتصالات مرتفع") })

        val unknown = RouterHealthPolicy.assess(RouterHealthInput())
        assertEquals(HealthLevel.UNKNOWN, unknown.level)
        assertTrue(unknown.findingsAr.any { it.contains("لم يُقرأ") })

        assertEquals(75, RouterHealthPolicy.usedPercent(100, 25))
        assertNull(RouterHealthPolicy.usedPercent(0, 0))
        assertEquals(70, RouterHealthPolicy.ratioPercent(70, 100))
    }

    @Test
    fun `home alerts surface pending expired conflicts and missing sync`() {
        val summary = HomeOperationsSummary(
            umCards = 10, hotspotCards = 2, profiles = 3, batches = 4,
            distributors = 1, activeSessions = 5, pendingOperations = 2,
            expiredCards = 3, conflicts = 1, lastSyncAtEpochMs = 0,
        )
        assertEquals(4, summary.alertsAr.size)
    }

    @Test
    fun `local maintenance schedule is bounded and due only when enabled`() {
        val day = 24L * 60 * 60 * 1000
        assertEquals(1, LocalMaintenanceSchedule.normalizedIntervalDays(0))
        assertEquals(30, LocalMaintenanceSchedule.normalizedIntervalDays(90))
        assertTrue(LocalMaintenanceSchedule.isDue(true, 0, 7, 100))
        assertFalse(LocalMaintenanceSchedule.isDue(false, 0, 7, 100))
        assertFalse(LocalMaintenanceSchedule.isDue(true, 1000, 7, 1000 + 6 * day))
        assertTrue(LocalMaintenanceSchedule.isDue(true, 1000, 7, 1000 + 7 * day))
        assertEquals(1000L, LocalMaintenanceSchedule.retentionCutoff(1000 + 90 * day, 90))
    }
}
