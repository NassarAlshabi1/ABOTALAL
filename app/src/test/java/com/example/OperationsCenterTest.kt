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
import com.example.domain.operations.ExpiredCardCandidate
import com.example.domain.operations.ExpiredDeleteScope
import com.example.domain.operations.MaintenanceGate
import com.example.domain.operations.MaintenanceReport
import com.example.domain.operations.MaintenanceStepId
import com.example.domain.operations.MaintenanceStepState
import com.example.domain.operations.MaintenanceWizardPolicy
import com.example.domain.operations.OperationDisplayState
import com.example.domain.operations.OperationRecord
import com.example.domain.operations.OperationStates
import com.example.domain.operations.SafeFailure
import com.example.domain.operations.SafeFailureReason
import com.example.domain.operations.SyncBannerLevel
import com.example.domain.operations.SyncBannerPolicy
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

    @Test
    fun `safe failure reasons are bounded and never echo raw text`() {
        val raw = "!trap: failure: invalid user name or password for admin@10.0.0.1 secret123"
        assertEquals(SafeFailureReason.AUTH_FAILED, SafeFailure.classify(raw))
        val shown = SafeFailure.messageAr(raw)
        assertFalse(shown.contains("secret123"))
        assertFalse(shown.contains("10.0.0.1"))
        assertFalse(shown.contains("!trap"))
        assertEquals(
            SafeFailureReason.NOT_CONNECTED,
            SafeFailure.classify("غير متصل بالراوتر"),
        )
        assertEquals(
            SafeFailureReason.TIMEOUT,
            SafeFailure.classify("Socket timed out"),
        )
        assertEquals(
            SafeFailureReason.BUSY,
            SafeFailure.classify("عملية كروت جارية حالياً؛ انتظر انتهاءها"),
        )
        assertEquals(SafeFailureReason.UNKNOWN, SafeFailure.classify(null))
        assertEquals(SafeFailureReason.UNKNOWN, SafeFailure.classify("???"))
        // Partial counts survive, the raw suffix does not.
        assertEquals(3 to 10, SafeFailure.partialCountHint("نُظّف 3 من 10 كرت. خطأ: boom"))
        assertNull(SafeFailure.partialCountHint("نُظّف 30 من 10"))
        assertNull(SafeFailure.partialCountHint("some other error"))
        assertEquals("um-backup-2026.backup", SafeFailure.safeBackupName("um-backup-2026.backup"))
        assertFalse(SafeFailure.safeBackupName("../../etc/passwd").contains("/"))
        assertFalse(SafeFailure.safeBackupName("name with spaces; rm").contains("rm"))
    }

    @Test
    fun `operation states merge outbox and journal without double counting`() {
        val merged = OperationStates.merge(
            outbox = listOf(
                OperationRecord("b1", outboxState = "PENDING", attempts = 1, updatedAtEpochMs = 10),
                OperationRecord("b2", outboxState = "FAILED_NEEDS_USER", lastError = "!trap secret", updatedAtEpochMs = 20),
                OperationRecord("b3", outboxState = "DONE", updatedAtEpochMs = 30),
                OperationRecord("b4", outboxState = "WAITING_SESSION", updatedAtEpochMs = 40),
                OperationRecord("b5", outboxState = "CANCELLED", updatedAtEpochMs = 50),
            ),
            journals = listOf(
                OperationRecord("b1", journalState = "IN_PROGRESS", updatedAtEpochMs = 11),
                OperationRecord("legacy", journalState = "IN_PROGRESS", updatedAtEpochMs = 60),
            ),
        )
        assertEquals(6, merged.size)
        val summary = OperationStates.summarize(merged)
        assertEquals(2, summary.pending)
        assertEquals(1, summary.running)
        assertEquals(1, summary.failed)
        assertEquals(1, summary.done)
        assertEquals(1, summary.cancelled)
        assertEquals(4, summary.needsAttention)
        // Failure wins over a journal; unknown states need review, not silence.
        assertEquals(
            OperationDisplayState.FAILED,
            OperationStates.displayState("FAILED_NEEDS_USER", "IN_PROGRESS"),
        )
        assertEquals(
            OperationDisplayState.FAILED,
            OperationStates.displayState("SOME_FUTURE_STATE", null),
        )
        val failed = merged.first { it.batchId == "b2" }
        assertFalse(failed.safeFailureAr.orEmpty().contains("secret"))
    }

    @Test
    fun `sync banner reflects offline running partial stale and clean states`() {
        val now = 100L * 24 * 60 * 60 * 1000
        val offline = SyncBannerPolicy.banner(
            connected = false, outcome = SyncOutcome.IDLE, currentSection = null,
            completedSections = 0, totalSections = 0, conflicts = 0,
            pendingOperations = 0, lastSuccessAtEpochMs = 0, nowEpochMs = now,
        )
        assertEquals(SyncBannerLevel.OFFLINE, offline.level)
        assertTrue(offline.stale)

        val running = SyncBannerPolicy.banner(
            connected = true, outcome = SyncOutcome.RUNNING,
            currentSection = SyncSection.UM_CARDS,
            completedSections = 1, totalSections = 7, conflicts = 0,
            pendingOperations = 0, lastSuccessAtEpochMs = now, nowEpochMs = now,
        )
        assertEquals(SyncBannerLevel.RUNNING, running.level)
        assertTrue(running.detailAr.contains("1 من 7"))

        val partial = SyncBannerPolicy.banner(
            connected = true, outcome = SyncOutcome.PARTIAL, currentSection = null,
            completedSections = 5, totalSections = 7, conflicts = 0,
            pendingOperations = 0, lastSuccessAtEpochMs = now, nowEpochMs = now,
        )
        assertEquals(SyncBannerLevel.WARNING, partial.level)

        val cleanButStale = SyncBannerPolicy.banner(
            connected = true, outcome = SyncOutcome.SUCCESS, currentSection = null,
            completedSections = 7, totalSections = 7, conflicts = 0,
            pendingOperations = 0,
            lastSuccessAtEpochMs = now - SyncBannerPolicy.STALE_AFTER_MS - 1,
            nowEpochMs = now,
        )
        assertTrue(cleanButStale.stale)
        assertEquals(SyncBannerLevel.OK, cleanButStale.level)

        val successWithConflicts = SyncBannerPolicy.banner(
            connected = true, outcome = SyncOutcome.SUCCESS, currentSection = null,
            completedSections = 7, totalSections = 7, conflicts = 2,
            pendingOperations = 1, lastSuccessAtEpochMs = now, nowEpochMs = now,
        )
        assertEquals(SyncBannerLevel.WARNING, successWithConflicts.level)
    }

    private fun wizardStates(
        vararg done: MaintenanceStepId,
        failed: MaintenanceStepId? = null,
    ): List<MaintenanceStepState> = MaintenanceStepId.entries.map { step ->
        when {
            step == failed -> MaintenanceStepState.FAILED
            step in done -> MaintenanceStepState.DONE
            else -> MaintenanceStepState.PENDING
        }
    }

    @Test
    fun `maintenance gate enforces order busy connection backup and verification`() {
        val none = wizardStates()
        // Out of order is blocked; first step needs a connection; busy blocks all.
        assertTrue(
            MaintenanceWizardPolicy.gate(
                MaintenanceStepId.DELETE_EXPIRED, none,
                busy = false, connected = true,
                expiredConfirmedCount = 5, disabledHotspotCount = 0,
            ) is MaintenanceGate.Blocked,
        )
        assertTrue(
            MaintenanceWizardPolicy.gate(
                MaintenanceStepId.ARCHIVE_LOCAL, none,
                busy = false, connected = false,
                expiredConfirmedCount = 5, disabledHotspotCount = 0,
            ) is MaintenanceGate.Blocked,
        )
        assertTrue(
            MaintenanceWizardPolicy.gate(
                MaintenanceStepId.ARCHIVE_LOCAL, none,
                busy = true, connected = true,
                expiredConfirmedCount = 5, disabledHotspotCount = 0,
            ) is MaintenanceGate.Blocked,
        )
        assertEquals(
            MaintenanceGate.Allowed,
            MaintenanceWizardPolicy.gate(
                MaintenanceStepId.ARCHIVE_LOCAL, none,
                busy = false, connected = true,
                expiredConfirmedCount = 0, disabledHotspotCount = 0,
            ),
        )
        // Delete: backup done in this run AND a confirmed expired count > 0.
        val beforeDelete = wizardStates(
            MaintenanceStepId.ARCHIVE_LOCAL,
            MaintenanceStepId.DISABLE_HOTSPOT,
            MaintenanceStepId.BACKUP_UM,
        )
        assertEquals(
            MaintenanceGate.Allowed,
            MaintenanceWizardPolicy.gate(
                MaintenanceStepId.DELETE_EXPIRED, beforeDelete,
                busy = false, connected = true,
                expiredConfirmedCount = 5, disabledHotspotCount = 1,
            ),
        )
        assertTrue(
            MaintenanceWizardPolicy.gate(
                MaintenanceStepId.DELETE_EXPIRED, beforeDelete,
                busy = false, connected = true,
                expiredConfirmedCount = 0, disabledHotspotCount = 1,
            ) is MaintenanceGate.Blocked,
        )
        val backupFailed = wizardStates(
            MaintenanceStepId.ARCHIVE_LOCAL,
            MaintenanceStepId.DISABLE_HOTSPOT,
            failed = MaintenanceStepId.BACKUP_UM,
        )
        assertTrue(
            MaintenanceWizardPolicy.gate(
                MaintenanceStepId.DELETE_EXPIRED, backupFailed,
                busy = false, connected = true,
                expiredConfirmedCount = 5, disabledHotspotCount = 1,
            ) is MaintenanceGate.Blocked,
        )
        // A failed step is retried in place, never skipped.
        assertEquals(
            MaintenanceGate.Allowed,
            MaintenanceWizardPolicy.gate(
                MaintenanceStepId.BACKUP_UM, backupFailed,
                busy = false, connected = true,
                expiredConfirmedCount = 5, disabledHotspotCount = 1,
            ),
        )
        // Hotspot recovery is always available while servers are down.
        assertEquals(
            MaintenanceGate.Allowed,
            MaintenanceWizardPolicy.gate(
                MaintenanceStepId.RESTORE_HOTSPOT, backupFailed,
                busy = false, connected = true,
                expiredConfirmedCount = 5, disabledHotspotCount = 2,
            ),
        )
        // Reboot blocked while wizard-disabled Hotspot is unrestored.
        val beforeReboot = wizardStates(
            *MaintenanceStepId.entries
                .filter { it != MaintenanceStepId.REBOOT && it != MaintenanceStepId.RESTORE_HOTSPOT }
                .toTypedArray(),
        )
        assertTrue(
            MaintenanceWizardPolicy.gate(
                MaintenanceStepId.REBOOT, beforeReboot,
                busy = false, connected = true,
                expiredConfirmedCount = 0, disabledHotspotCount = 1,
            ) is MaintenanceGate.Blocked,
        )
        // Every step requires explicit confirmation.
        assertTrue(MaintenanceStepId.entries.all { it.requiresConfirmation })
    }

    @Test
    fun `date range delete never includes cards without verified expiry time`() {
        val candidates = listOf(
            ExpiredCardCandidate("confirmed-no-date", confirmedExpired = true),
            ExpiredCardCandidate("confirmed-in-range", true, verifiedExpiryEpochMs = 1500),
            ExpiredCardCandidate("confirmed-out-range", true, verifiedExpiryEpochMs = 5000),
            ExpiredCardCandidate("not-confirmed", false, verifiedExpiryEpochMs = 1500),
        )
        assertEquals(
            listOf("confirmed-in-range"),
            ExpiredDeleteScope.dateRangeEligible(candidates, 1000, 2000).map { it.username },
        )
        assertTrue(ExpiredDeleteScope.dateRangeEligible(candidates, 2000, 1000).isEmpty())
        // Today's v6 data has no verified timestamps: eligible set is empty.
        assertTrue(
            ExpiredDeleteScope.dateRangeEligible(
                listOf(ExpiredCardCandidate("a", confirmedExpired = true)), 0, Long.MAX_VALUE,
            ).isEmpty(),
        )
    }

    @Test
    fun `maintenance report carries counts and a safe backup name only`() {
        val report = MaintenanceReport(
            archivedLocally = 12,
            hotspotDisabled = 1,
            backupName = "um-2026.backup",
            expiredDeleted = 12,
            sessionsPurged = 40,
            recordsRefreshed = 3,
            hotspotRestored = 1,
            rebootRequested = true,
            stepsDone = 9,
            stepsFailed = 0,
        )
        val text = report.linesAr.joinToString("\n")
        assertTrue(text.contains("9 من 9"))
        assertTrue(text.contains("12"))
        assertTrue(text.contains("um-2026.backup"))
        val hostile = MaintenanceReport(backupName = "x; rm -rf /", stepsDone = 1)
        assertFalse(hostile.linesAr.joinToString("\n").contains("rm -rf"))
    }
}
