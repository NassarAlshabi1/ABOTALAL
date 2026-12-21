package com.example.domain.operations

/**
 * Pure operations-center policy: sync scopes, batch/router conflicts,
 * router-health thresholds, home alerts and local-maintenance scheduling.
 *
 * Independent implementation written for this app. It deliberately has no
 * Android, Room or RouterOS dependency so every rule can be regression
 * tested without a device or a weak router in the loop.
 */

enum class SyncScope(val labelAr: String) {
    FULL("مزامنة شاملة"),
    CARDS("الكروت فقط"),
    PROFILES("الباقات فقط"),
    SESSIONS("الجلسات فقط"),
    SYSTEM("النظام فقط"),
}

enum class SyncSection(val labelAr: String) {
    UM_PROFILES("باقات User Manager"),
    UM_CARDS("كروت User Manager"),
    HOTSPOT_PROFILES("باقات Hotspot"),
    HOTSPOT_CARDS("كروت Hotspot"),
    ACTIVE_SESSIONS("الجلسات النشطة"),
    SYSTEM("موارد النظام والواجهات"),
    LOCAL_BATCHES("مطابقة الدفعات المحلية"),
}

object SyncPlan {
    /** Sequential sections for [scope]; one router session, never parallel. */
    fun sections(scope: SyncScope): List<SyncSection> = when (scope) {
        SyncScope.FULL -> listOf(
            SyncSection.UM_PROFILES,
            SyncSection.UM_CARDS,
            SyncSection.HOTSPOT_PROFILES,
            SyncSection.HOTSPOT_CARDS,
            SyncSection.ACTIVE_SESSIONS,
            SyncSection.SYSTEM,
            SyncSection.LOCAL_BATCHES,
        )
        SyncScope.CARDS -> listOf(
            SyncSection.UM_CARDS,
            SyncSection.HOTSPOT_CARDS,
            SyncSection.LOCAL_BATCHES,
        )
        SyncScope.PROFILES -> listOf(
            SyncSection.UM_PROFILES,
            SyncSection.HOTSPOT_PROFILES,
        )
        SyncScope.SESSIONS -> listOf(SyncSection.ACTIVE_SESSIONS)
        SyncScope.SYSTEM -> listOf(SyncSection.SYSTEM)
    }

    fun fraction(completed: Int, total: Int): Float =
        if (total <= 0) 0f else (completed.coerceIn(0, total).toFloat() / total)

    /** A sync is only "successful" when every planned section was read. */
    fun outcome(completed: Int, failed: Int, total: Int, cancelled: Boolean): SyncOutcome = when {
        cancelled -> SyncOutcome.CANCELLED
        failed > 0 && completed > 0 -> SyncOutcome.PARTIAL
        failed > 0 -> SyncOutcome.FAILED
        completed >= total && total > 0 -> SyncOutcome.SUCCESS
        else -> SyncOutcome.PARTIAL
    }
}

enum class SyncOutcome(val labelAr: String) {
    IDLE("لم تُزامن بعد"),
    RUNNING("جارية"),
    SUCCESS("اكتملت"),
    PARTIAL("اكتملت جزئياً"),
    FAILED("فشلت"),
    CANCELLED("أُلغيت"),
}

data class SyncSectionResult(
    val section: SyncSection,
    val success: Boolean,
    val count: Int = 0,
    val message: String = "",
)

enum class SyncConflictType(val labelAr: String) {
    MISSING_ON_ROUTER("غير موجود على الراوتر"),
    PROFILE_MISMATCH("باقة مختلفة على الراوتر"),
    DUPLICATE_LOCAL("مكرر في السجلات المحلية"),
    STALE_BATCH("دفعة موسومة قديمة الاعتماد"),
}

data class SyncConflict(
    val type: SyncConflictType,
    val username: String,
    val batchId: String,
    val detailAr: String,
)

/** One card as frozen in a local generated-batch record. No password here:
 *  conflict reporting must never need or expose a credential. */
data class LocalBatchCard(
    val batchId: String,
    val username: String,
    val profile: String,
)

object SyncConflicts {
    /**
     * Compares frozen local batch cards with the router's current UM cards
     * ([routerProfilesByUsername]). Read-only: a conflict is reported for
     * the operator to resolve; sync never rewrites or deletes either side,
     * so it cannot duplicate a card or resurrect a deleted one.
     */
    fun detect(
        localCards: List<LocalBatchCard>,
        routerProfilesByUsername: Map<String, String>,
        staleBatchIds: Set<String> = emptySet(),
        limit: Int = 200,
    ): List<SyncConflict> {
        val conflicts = mutableListOf<SyncConflict>()
        val seen = mutableSetOf<String>()
        for (card in localCards) {
            val username = card.username.trim()
            if (username.isEmpty()) continue
            if (!seen.add(username)) {
                conflicts += SyncConflict(
                    SyncConflictType.DUPLICATE_LOCAL, username, card.batchId,
                    "يظهر في أكثر من سجل دفعة محلي؛ راجعه قبل إعادة الطباعة",
                )
                continue
            }
            if (card.batchId in staleBatchIds) {
                conflicts += SyncConflict(
                    SyncConflictType.STALE_BATCH, username, card.batchId,
                    "اعتماد الدفعة تغيّر بعد حفظها؛ تحقق من الراوتر قبل الطباعة",
                )
                continue
            }
            val routerProfile = routerProfilesByUsername[username]
            when {
                routerProfile == null -> conflicts += SyncConflict(
                    SyncConflictType.MISSING_ON_ROUTER, username, card.batchId,
                    "محفوظ محلياً وغير موجود الآن على الراوتر",
                )
                card.profile.isNotBlank() && routerProfile.isNotBlank() &&
                    card.profile != routerProfile -> conflicts += SyncConflict(
                    SyncConflictType.PROFILE_MISMATCH, username, card.batchId,
                    "محلياً على باقة ${card.profile} وعلى الراوتر على باقة $routerProfile",
                )
            }
            if (conflicts.size >= limit.coerceAtLeast(1)) break
        }
        return conflicts.take(limit.coerceAtLeast(1))
    }
}

enum class HealthLevel(val labelAr: String) {
    UNKNOWN("غير مقروء"),
    GOOD("سليم"),
    WATCH("يحتاج متابعة"),
    CRITICAL("حرج"),
}

data class RouterHealthInput(
    val cpuPercent: Int? = null,
    val memoryUsedPercent: Int? = null,
    val storageUsedPercent: Int? = null,
    val connectionTablePercent: Int? = null,
    val temperatureCelsius: Double? = null,
    val expiredCards: Int = 0,
    val pendingOperations: Int = 0,
    val backupCount: Int? = null,
)

data class RouterHealth(
    val level: HealthLevel,
    val findingsAr: List<String>,
)

object RouterHealthPolicy {
    /**
     * Conservative thresholds for a weak router. Missing readings stay
     * UNKNOWN findings instead of being invented as healthy zeroes.
     */
    fun assess(input: RouterHealthInput): RouterHealth {
        val findings = mutableListOf<String>()
        var level = HealthLevel.GOOD
        fun raise(next: HealthLevel) {
            if (next.ordinal > level.ordinal) level = next
        }
        fun percent(name: String, value: Int?, watch: Int, critical: Int) {
            when {
                value == null -> {
                    findings += "$name: لم يُقرأ من الراوتر"
                    raise(HealthLevel.WATCH)
                }
                value >= critical -> {
                    findings += "$name مرتفع جداً: $value٪"
                    raise(HealthLevel.CRITICAL)
                }
                value >= watch -> {
                    findings += "$name مرتفع: $value٪"
                    raise(HealthLevel.WATCH)
                }
                else -> findings += "$name ضمن الحد الآمن: $value٪"
            }
        }
        percent("المعالج", input.cpuPercent, watch = 75, critical = 90)
        percent("الذاكرة", input.memoryUsedPercent, watch = 80, critical = 92)
        percent("تخزين الراوتر", input.storageUsedPercent, watch = 80, critical = 92)
        percent("جدول تتبع الاتصالات", input.connectionTablePercent, watch = 70, critical = 90)
        when (val temp = input.temperatureCelsius) {
            null -> findings += "الحرارة: غير متاحة على هذا الطراز أو لم تُقرأ"
            else -> if (temp >= 75.0) {
                findings += "الحرارة مرتفعة: ${temp.toInt()}°"
                raise(HealthLevel.CRITICAL)
            } else if (temp >= 65.0) {
                findings += "الحرارة تحتاج متابعة: ${temp.toInt()}°"
                raise(HealthLevel.WATCH)
            } else {
                findings += "الحرارة ضمن الحد الآمن: ${temp.toInt()}°"
            }
        }
        if (input.expiredCards > 0) {
            findings += "كروت منتهية مؤكدة بانتظار الصيانة: ${input.expiredCards}"
            raise(HealthLevel.WATCH)
        }
        if (input.pendingOperations > 0) {
            findings += "عمليات معلقة لم تكتمل: ${input.pendingOperations}"
            raise(HealthLevel.WATCH)
        }
        when (input.backupCount) {
            null -> findings += "النسخ الاحتياطية: لم تُقرأ قائمتها"
            0 -> {
                findings += "لا نسخة احتياطية محفوظة على الراوتر"
                raise(HealthLevel.WATCH)
            }
            else -> findings += "نسخ احتياطية على الراوتر: ${input.backupCount}"
        }
        val anyReading = listOf(
            input.cpuPercent, input.memoryUsedPercent,
            input.storageUsedPercent, input.connectionTablePercent,
        ).any { it != null }
        return RouterHealth(if (anyReading) level else HealthLevel.UNKNOWN, findings)
    }

    fun usedPercent(total: Long, free: Long): Int? {
        if (total <= 0L || free < 0L) return null
        val used = (total - free).coerceIn(0L, total)
        return ((used * 100L) / total).toInt().coerceIn(0, 100)
    }

    fun ratioPercent(part: Long, total: Long): Int? {
        if (total <= 0L || part < 0L) return null
        return ((part.coerceAtMost(total) * 100L) / total).toInt().coerceIn(0, 100)
    }
}

data class HomeOperationsSummary(
    val umCards: Int,
    val hotspotCards: Int,
    val profiles: Int,
    val batches: Int,
    val distributors: Int,
    val activeSessions: Int,
    val pendingOperations: Int,
    val expiredCards: Int,
    val conflicts: Int,
    val lastSyncAtEpochMs: Long,
) {
    val alertsAr: List<String>
        get() = buildList {
            if (pendingOperations > 0) add("$pendingOperations عملية معلقة تحتاج إكمالاً أو مراجعة")
            if (expiredCards > 0) add("$expiredCards كرت منتهٍ مؤكد بانتظار الصيانة")
            if (conflicts > 0) add("$conflicts تعارض بين السجل المحلي والراوتر")
            if (lastSyncAtEpochMs <= 0L) add("لم تُسجل مزامنة ناجحة لهذا الراوتر بعد")
        }
}

object LocalMaintenanceSchedule {
    const val MIN_INTERVAL_DAYS = 1
    const val MAX_INTERVAL_DAYS = 30
    const val DEFAULT_INTERVAL_DAYS = 7
    private const val DAY_MS = 24L * 60L * 60L * 1000L

    fun normalizedIntervalDays(days: Int): Int =
        days.coerceIn(MIN_INTERVAL_DAYS, MAX_INTERVAL_DAYS)

    fun nextDueAt(lastRunAtEpochMs: Long, intervalDays: Int): Long =
        if (lastRunAtEpochMs <= 0L) 0L
        else lastRunAtEpochMs + normalizedIntervalDays(intervalDays) * DAY_MS

    fun isDue(
        enabled: Boolean,
        lastRunAtEpochMs: Long,
        intervalDays: Int,
        nowEpochMs: Long,
    ): Boolean = enabled && (lastRunAtEpochMs <= 0L ||
        nowEpochMs >= nextDueAt(lastRunAtEpochMs, intervalDays))

    /** Retention cutoff; incomplete journals are never pruned by age. */
    fun retentionCutoff(nowEpochMs: Long, retentionDays: Int): Long =
        nowEpochMs - retentionDays.coerceIn(7, 365) * DAY_MS
}

data class OperationsSyncState(
    val scope: SyncScope? = null,
    val outcome: SyncOutcome = SyncOutcome.IDLE,
    val currentSection: SyncSection? = null,
    val results: List<SyncSectionResult> = emptyList(),
    val conflicts: List<SyncConflict> = emptyList(),
    val startedAtEpochMs: Long = 0L,
    val finishedAtEpochMs: Long = 0L,
    val lastSuccessAtEpochMs: Long = 0L,
    val messageAr: String = "",
) {
    val totalSections: Int get() = scope?.let { SyncPlan.sections(it).size } ?: 0
    val completedSections: Int get() = results.count { it.success }
    val failedSections: Int get() = results.count { !it.success }
    val progress: Float get() = SyncPlan.fraction(results.size, totalSections)
    val running: Boolean get() = outcome == SyncOutcome.RUNNING
}

data class RouterHealthSnapshot(
    val input: RouterHealthInput,
    val health: RouterHealth,
    val checkedAtEpochMs: Long,
    val boardName: String = "",
    val version: String = "",
    val uptime: String = "",
    val totalMemoryBytes: Long = 0L,
    val freeMemoryBytes: Long = 0L,
    val totalStorageBytes: Long = 0L,
    val freeStorageBytes: Long = 0L,
    val connectionEntries: Long? = null,
    val connectionMaxEntries: Long? = null,
)

data class LocalMaintenanceResult(
    val prunedLogs: Int,
    val prunedFinishedJournals: Int,
    val prunedCredentialJournals: Int,
    val deletedCacheFiles: Int,
    val finishedAtEpochMs: Long,
) {
    val messageAr: String
        get() = "حُذف $prunedLogs سجل نشاط قديم، و$prunedFinishedJournals سجل دفعة منتهٍ، " +
            "و$prunedCredentialJournals سجل تعديل منتهٍ، و$deletedCacheFiles ملف تصدير/معاينة مؤقت. " +
            "لم تُمس العمليات المعلقة."
}
