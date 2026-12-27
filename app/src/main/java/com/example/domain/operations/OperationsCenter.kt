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
        return percentOf(used, total)
    }

    fun ratioPercent(part: Long, total: Long): Int? {
        if (total <= 0L || part < 0L) return null
        return percentOf(part.coerceAtMost(total), total)
    }

    // BigInteger: part * 100 overflows Long when a router (or a hostile
    // simulator) reports totals near Long.MAX_VALUE.
    private fun percentOf(part: Long, total: Long): Int =
        (java.math.BigInteger.valueOf(part) * java.math.BigInteger.valueOf(100L) /
            java.math.BigInteger.valueOf(total)).toInt().coerceIn(0, 100)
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

// ---------------------------------------------------------------------------
// Safe failure reporting
// ---------------------------------------------------------------------------

/**
 * Bounded, operator-safe failure reasons. Raw exception / RouterOS trap text
 * is never shown: it can embed host names, user names or credentials and it
 * is not actionable in Arabic. Every failure surface in the sync and
 * maintenance screens maps its raw string through [SafeFailure] and shows
 * only one of these fixed reasons plus its fixed next step.
 */
enum class SafeFailureReason(val labelAr: String, val actionAr: String) {
    NOT_CONNECTED("غير متصل بالراوتر", "اتصل بالراوتر ثم أعد المحاولة"),
    AUTH_FAILED("رفض الراوتر بيانات الدخول", "تحقق من اسم المستخدم وكلمة المرور وصلاحيات API"),
    TIMEOUT("انتهت مهلة انتظار رد الراوتر", "الراوتر مشغول غالباً؛ انتظر قليلاً ثم أعد المحاولة مرة واحدة"),
    UNREACHABLE("تعذّر الوصول إلى الراوتر عبر الشبكة", "تحقق من العنوان والمنفذ والشبكة المحلية"),
    ROUTER_REJECTED("رفض الراوتر تنفيذ الطلب", "تحقق أن الخدمة مفعّلة على RouterOS v6 وأن البيانات ما زالت موجودة"),
    PERMISSION_DENIED("صلاحيات الحساب لا تكفي لهذا الإجراء", "استخدم حساباً بصلاحية كتابة على User Manager"),
    BUSY("عملية أخرى جارية حالياً", "انتظر انتهاء العملية الحالية ثم أعد المحاولة"),
    STORAGE_FULL("مساحة التخزين غير كافية", "حرّر مساحة على الراوتر أو الهاتف ثم أعد المحاولة"),
    CANCELLED("أُلغيت العملية قبل اكتمالها", "يمكنك إعادة المحاولة متى شئت"),
    UNKNOWN("حدث خطأ غير متوقع", "أعد المحاولة مرة واحدة، وإن تكرر فافحص اتصال الراوتر وصحته"),
}

object SafeFailure {
    /**
     * Classifies a raw error string into a bounded reason. The raw text is
     * only inspected for keywords; it is never returned or embedded.
     */
    fun classify(raw: String?): SafeFailureReason {
        val text = raw?.lowercase().orEmpty()
        if (text.isBlank()) return SafeFailureReason.UNKNOWN
        return when {
            containsAny(text, "cancel", "أُلغي", "الغيت", "ألغيت") ->
                SafeFailureReason.CANCELLED
            containsAny(
                text, "غير متصل", "not connected", "no session", "session closed",
                "connection closed", "انقطع الاتصال",
            ) -> SafeFailureReason.NOT_CONNECTED
            containsAny(
                text, "invalid user name or password", "login failure",
                "authentication", "بيانات الدخول", "كلمة المرور غير",
            ) -> SafeFailureReason.AUTH_FAILED
            containsAny(
                text, "not enough permissions", "permission denied",
                "صلاحيات", "لا تكفي",
            ) -> SafeFailureReason.PERMISSION_DENIED
            containsAny(
                text, "timed out", "timeout", "مهلة", "انتهت مهلة",
            ) -> SafeFailureReason.TIMEOUT
            containsAny(
                text, "no route", "unreachable", "connection refused",
                "network is unreachable", "تعذّر الوصول", "تعذر الوصول",
            ) -> SafeFailureReason.UNREACHABLE
            containsAny(
                text, "عملية كروت جارية", "عملية أخرى", "already running", "in progress",
            ) -> SafeFailureReason.BUSY
            containsAny(
                text, "no space", "not enough space", "disk full",
                "مساحة", "التخزين ممتلئ",
            ) -> SafeFailureReason.STORAGE_FULL
            containsAny(
                text, "!trap", "no such item", "failure:", "رفض الراوتر",
                "غير موجود", "already exists",
            ) -> SafeFailureReason.ROUTER_REJECTED
            else -> SafeFailureReason.UNKNOWN
        }
    }

    /** Fixed Arabic sentence for a raw error; never contains the raw text. */
    fun messageAr(raw: String?): String {
        val reason = classify(raw)
        return "${reason.labelAr}. ${reason.actionAr}."
    }

    /**
     * Extracts only the two bounded counts from this app's own partial-cleanup
     * wording ("نُظّف X من Y …") so a partial result can still be reported
     * with numbers while the raw suffix stays hidden. Null otherwise.
     */
    fun partialCountHint(raw: String?): Pair<Int, Int>? {
        val match = PARTIAL_COUNT_REGEX.find(raw.orEmpty()) ?: return null
        val done = match.groupValues[1].toIntOrNull() ?: return null
        val total = match.groupValues[2].toIntOrNull() ?: return null
        if (total <= 0 || done < 0 || done > total) return null
        return done to total
    }

    /**
     * A backup file name returned by the router is shown only when it is a
     * plain file name; anything else collapses to a generic label so router
     * text cannot inject arbitrary content into the report.
     */
    fun safeBackupName(raw: String?): String {
        val name = raw?.trim().orEmpty()
        return if (BACKUP_NAME_REGEX.matches(name)) name else "نسخة محفوظة على الراوتر"
    }

    private fun containsAny(text: String, vararg needles: String): Boolean =
        needles.any { text.contains(it) }

    private val PARTIAL_COUNT_REGEX = Regex("""نُظّف\s+(\d{1,7})\s+من\s+(\d{1,7})""")
    private val BACKUP_NAME_REGEX = Regex("""[A-Za-z0-9][A-Za-z0-9._-]{0,79}""")
}

// ---------------------------------------------------------------------------
// Operation states from existing local records (outbox + batch journals)
// ---------------------------------------------------------------------------

enum class OperationDisplayState(val labelAr: String) {
    PENDING("معلقة"),
    RUNNING("جارية/غير مكتملة"),
    FAILED("فاشلة/تحتاج مراجعة"),
    DONE("منجزة"),
    CANCELLED("ملغاة"),
}

/** One local card operation merged from its outbox row and/or journal. */
data class OperationRecord(
    val batchId: String,
    val outboxState: String? = null,
    val journalState: String? = null,
    val attempts: Int = 0,
    val lastError: String = "",
    val updatedAtEpochMs: Long = 0L,
    /** Outbox idempotency key; null for a journal-only (interrupted) row. */
    val operationId: String? = null,
    /** First recorded locally; queue order is FIFO on this, never on edits. */
    val createdAtEpochMs: Long = 0L,
) {
    val displayState: OperationDisplayState
        get() = OperationStates.displayState(outboxState, journalState)

    /** Bounded reason for a failed operation; raw lastError is never shown. */
    val safeFailureAr: String?
        get() = if (displayState == OperationDisplayState.FAILED && lastError.isNotBlank()) {
            SafeFailure.messageAr(lastError)
        } else {
            null
        }
}

data class OperationStateSummary(
    val pending: Int = 0,
    val running: Int = 0,
    val failed: Int = 0,
    val done: Int = 0,
    val cancelled: Int = 0,
) {
    val total: Int get() = pending + running + failed + done + cancelled
    val needsAttention: Int get() = pending + running + failed
}

object OperationStates {
    /**
     * Precedence is deliberate and conservative: a recorded failure always
     * surfaces for review even if a journal also exists; completion requires
     * an explicit DONE/COMPLETED marker; an outbox row waiting for a session
     * is pending (never "running" — background work does not authenticate);
     * a lone in-progress journal is an interrupted run; an unknown state is
     * treated as needing review rather than silently healthy.
     */
    fun displayState(outboxState: String?, journalState: String?): OperationDisplayState =
        when {
            outboxState == "FAILED_NEEDS_USER" -> OperationDisplayState.FAILED
            outboxState == "DONE" || journalState == "COMPLETED" ->
                OperationDisplayState.DONE
            outboxState == "CANCELLED" -> OperationDisplayState.CANCELLED
            outboxState == "PENDING" || outboxState == "WAITING_SESSION" ->
                OperationDisplayState.PENDING
            journalState == "IN_PROGRESS" -> OperationDisplayState.RUNNING
            outboxState != null || journalState != null -> OperationDisplayState.FAILED
            else -> OperationDisplayState.PENDING
        }

    /**
     * Merges outbox rows and journals by batchId so one operation is counted
     * exactly once even though it is stored in both tables.
     */
    fun merge(
        outbox: List<OperationRecord>,
        journals: List<OperationRecord>,
    ): List<OperationRecord> {
        val byBatch = LinkedHashMap<String, OperationRecord>()
        for (row in outbox) byBatch[row.batchId] = row
        for (journal in journals) {
            val existing = byBatch[journal.batchId]
            byBatch[journal.batchId] = if (existing == null) {
                journal
            } else {
                existing.copy(
                    journalState = journal.journalState,
                    updatedAtEpochMs = maxOf(existing.updatedAtEpochMs, journal.updatedAtEpochMs),
                    createdAtEpochMs = listOf(
                        existing.createdAtEpochMs, journal.createdAtEpochMs,
                    ).filter { it > 0L }.minOrNull() ?: 0L,
                )
            }
        }
        return byBatch.values.sortedByDescending { it.updatedAtEpochMs }
    }

    fun summarize(records: List<OperationRecord>): OperationStateSummary {
        var pending = 0
        var running = 0
        var failed = 0
        var done = 0
        var cancelled = 0
        for (record in records) {
            when (record.displayState) {
                OperationDisplayState.PENDING -> pending++
                OperationDisplayState.RUNNING -> running++
                OperationDisplayState.FAILED -> failed++
                OperationDisplayState.DONE -> done++
                OperationDisplayState.CANCELLED -> cancelled++
            }
        }
        return OperationStateSummary(pending, running, failed, done, cancelled)
    }
}

// ---------------------------------------------------------------------------
// Local sync overview (banner counters), pending queue and one-shot retry
// ---------------------------------------------------------------------------

/**
 * Headline state of everything this device still owes the router, in the
 * operator's own four words. Priority is deliberate: a failure needing
 * review outranks mere pending work, pending outranks done, and with
 * nothing outstanding the honest state is "local only" — this app has no
 * cloud sync, so local records are never dressed up as server-confirmed.
 */
enum class LocalSyncHeadline(val labelAr: String) {
    LOCAL_ONLY("محلي فقط"),
    PENDING("معلق"),
    FAILED("فاشل يحتاج مراجعة"),
    DONE("منجز"),
}

/**
 * Counters behind the sync banner. [localEntries] counts device-only
 * ledger entries (distributor movements with no server behind them);
 * the other three come from merged card-operation records, so one batch
 * stored in both outbox and journal is still counted exactly once.
 * Cancelled operations stay local for manual reconciliation and are
 * reported separately instead of inflating any of the four counters.
 */
data class LocalSyncOverview(
    val localEntries: Int = 0,
    val pending: Int = 0,
    val failed: Int = 0,
    val done: Int = 0,
    val cancelled: Int = 0,
) {
    val headline: LocalSyncHeadline
        get() = when {
            failed > 0 -> LocalSyncHeadline.FAILED
            pending > 0 -> LocalSyncHeadline.PENDING
            done > 0 -> LocalSyncHeadline.DONE
            else -> LocalSyncHeadline.LOCAL_ONLY
        }

    companion object {
        fun of(
            records: List<OperationRecord>,
            localLedgerEntries: Int,
        ): LocalSyncOverview {
            val summary = OperationStates.summarize(records)
            return LocalSyncOverview(
                localEntries = localLedgerEntries.coerceAtLeast(0),
                // An interrupted journal is unfinished work awaiting the
                // operator exactly like a pending outbox row.
                pending = summary.pending + summary.running,
                failed = summary.failed,
                done = summary.done,
                cancelled = summary.cancelled,
            )
        }
    }
}

/**
 * The pending-operations queue: everything not yet confirmed complete on
 * the router (pending, interrupted, failed), oldest first so the operator
 * works the backlog in the order it was created. Paging is pure and
 * clamped — a page request past the end (rows resolved while the dialog
 * is open) lands on the last real page instead of an empty one.
 */
object OperationQueue {
    const val PAGE_SIZE = 8

    data class Page(
        val rows: List<OperationRecord>,
        /** Zero-based, already clamped into range. */
        val pageIndex: Int,
        val pageCount: Int,
        val total: Int,
    ) {
        /** One-based position of the first row on this page; 0 when empty. */
        val firstPosition: Int
            get() = if (rows.isEmpty()) 0 else pageIndex * PAGE_SIZE + 1
        val lastPosition: Int
            get() = if (rows.isEmpty()) 0 else firstPosition + rows.size - 1
    }

    fun queued(records: List<OperationRecord>): List<OperationRecord> =
        records
            .filter {
                it.displayState == OperationDisplayState.PENDING ||
                    it.displayState == OperationDisplayState.RUNNING ||
                    it.displayState == OperationDisplayState.FAILED
            }
            .sortedWith(
                compareBy(
                    { it.createdAtEpochMs.takeIf { created -> created > 0L }
                        ?: it.updatedAtEpochMs },
                    { it.batchId },
                ),
            )

    fun page(records: List<OperationRecord>, requestedPage: Int): Page {
        val queue = queued(records)
        val pageCount = maxOf(1, (queue.size + PAGE_SIZE - 1) / PAGE_SIZE)
        val pageIndex = requestedPage.coerceIn(0, pageCount - 1)
        return Page(
            rows = queue.drop(pageIndex * PAGE_SIZE).take(PAGE_SIZE),
            pageIndex = pageIndex,
            pageCount = pageCount,
            total = queue.size,
        )
    }

    /**
     * Only an operation still waiting for its first confirmation may be
     * cancelled from the queue: an outbox row in PENDING/WAITING_SESSION.
     * A failed row must stay visible for review, a done row is history,
     * and a journal-only interrupted batch may already hold cards on the
     * router, so it is reconciled/resumed — never silently cancelled.
     * Cancelling stops auto-resume only; the journal is kept untouched.
     */
    fun canCancel(record: OperationRecord): Boolean =
        record.operationId != null &&
            (record.outboxState == "PENDING" || record.outboxState == "WAITING_SESSION")
}

/**
 * One manual follow-up after a sync that did not fully succeed — exactly
 * one, so a weak router is never hammered by repeated taps. A fresh sync
 * started deliberately from the main button begins a new chain.
 */
object SyncRetryPolicy {
    fun canRetryOnce(
        outcome: SyncOutcome,
        running: Boolean,
        connected: Boolean,
        alreadyRetried: Boolean,
    ): Boolean = connected && !running && !alreadyRetried &&
        (outcome == SyncOutcome.FAILED ||
            outcome == SyncOutcome.PARTIAL ||
            outcome == SyncOutcome.CANCELLED)
}

// ---------------------------------------------------------------------------
// Sync status banner
// ---------------------------------------------------------------------------

enum class SyncBannerLevel { OFFLINE, RUNNING, OK, WARNING, ERROR, IDLE }

data class SyncBanner(
    val level: SyncBannerLevel,
    val titleAr: String,
    val detailAr: String,
    val stale: Boolean,
)

object SyncBannerPolicy {
    /** A successful sync older than this is flagged stale, not hidden. */
    const val STALE_AFTER_MS = 24L * 60L * 60L * 1000L

    fun banner(
        connected: Boolean,
        outcome: SyncOutcome,
        currentSection: SyncSection?,
        completedSections: Int,
        totalSections: Int,
        conflicts: Int,
        pendingOperations: Int,
        lastSuccessAtEpochMs: Long,
        nowEpochMs: Long,
    ): SyncBanner {
        val stale = lastSuccessAtEpochMs <= 0L ||
            nowEpochMs - lastSuccessAtEpochMs > STALE_AFTER_MS
        if (!connected && outcome != SyncOutcome.RUNNING) {
            return SyncBanner(
                SyncBannerLevel.OFFLINE,
                "غير متصل بالراوتر",
                if (lastSuccessAtEpochMs > 0L) {
                    "البيانات المعروضة من آخر مزامنة ناجحة محفوظة محلياً"
                } else {
                    "لا مزامنة ناجحة محفوظة لهذا الراوتر بعد"
                },
                stale,
            )
        }
        return when (outcome) {
            SyncOutcome.RUNNING -> SyncBanner(
                SyncBannerLevel.RUNNING,
                "المزامنة جارية الآن",
                (currentSection?.let { "جارٍ قراءة ${it.labelAr}" }
                    ?: "جارٍ التحضير") +
                    " • اكتمل $completedSections من $totalSections أقسام",
                stale = false,
            )
            SyncOutcome.SUCCESS -> SyncBanner(
                if (conflicts > 0 || pendingOperations > 0) {
                    SyncBannerLevel.WARNING
                } else {
                    SyncBannerLevel.OK
                },
                "آخر مزامنة اكتملت بنجاح",
                buildString {
                    append("اكتمل $completedSections من $totalSections أقسام")
                    if (conflicts > 0) append(" • $conflicts تعارض للمراجعة")
                    if (pendingOperations > 0) append(" • $pendingOperations عملية معلقة")
                    if (stale) append(" • مرّ أكثر من يوم على آخر نجاح")
                },
                stale,
            )
            SyncOutcome.PARTIAL -> SyncBanner(
                SyncBannerLevel.WARNING,
                "آخر مزامنة اكتملت جزئياً فقط",
                "نجح $completedSections من $totalSections أقسام؛ لا تُعدّ البيانات مكتملة",
                stale,
            )
            SyncOutcome.FAILED -> SyncBanner(
                SyncBannerLevel.ERROR,
                "فشلت آخر مزامنة",
                "بقيت البيانات السابقة كما هي؛ أعد المحاولة بعد فحص الاتصال",
                stale,
            )
            SyncOutcome.CANCELLED -> SyncBanner(
                SyncBannerLevel.WARNING,
                "أُلغيت آخر مزامنة",
                "اكتمل $completedSections من $totalSections أقسام قبل الإلغاء",
                stale,
            )
            SyncOutcome.IDLE -> SyncBanner(
                SyncBannerLevel.IDLE,
                if (lastSuccessAtEpochMs > 0L) "لم تبدأ مزامنة في هذه الجلسة" else "لم تُزامن بعد",
                if (stale && lastSuccessAtEpochMs > 0L) {
                    "آخر مزامنة ناجحة أقدم من يوم؛ يُنصح بالمزامنة قبل أي حذف"
                } else if (lastSuccessAtEpochMs <= 0L) {
                    "زامن أولاً قبل الاعتماد على أعداد الكروت المنتهية"
                } else {
                    "البيانات المحلية حديثة نسبياً"
                },
                stale,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Expired-card maintenance wizard policy + report
// ---------------------------------------------------------------------------

enum class MaintenanceStepState { PENDING, RUNNING, DONE, FAILED }

enum class MaintenanceStepId(
    val requiresConnection: Boolean,
    val destructive: Boolean,
) {
    // Archiving is local work, but it is keyed to the connected router's
    // identity in the repository, so it still needs a live connection.
    ARCHIVE_LOCAL(requiresConnection = true, destructive = false),
    DISABLE_HOTSPOT(requiresConnection = true, destructive = false),
    BACKUP_UM(requiresConnection = true, destructive = false),
    DELETE_EXPIRED(requiresConnection = true, destructive = true),
    PURGE_SESSIONS(requiresConnection = true, destructive = true),
    REBUILD_DATABASE(requiresConnection = true, destructive = false),
    REBUILD_LOG(requiresConnection = true, destructive = false),
    RESTORE_HOTSPOT(requiresConnection = true, destructive = false),
    REBOOT(requiresConnection = true, destructive = true),
    ;

    /** Every step is confirmed explicitly; destructive ones doubly so in UI. */
    val requiresConfirmation: Boolean get() = true
}

sealed interface MaintenanceGate {
    data object Allowed : MaintenanceGate
    data class Blocked(val reasonAr: String) : MaintenanceGate
}

object MaintenanceWizardPolicy {
    val steps: List<MaintenanceStepId> = MaintenanceStepId.entries

    /**
     * Sequential, busy-safe gating. Rules that protect a weak RouterOS v6
     * box and the operator's data:
     * - one step at a time, strictly in order (a failed step is retried, not
     *   skipped), except hotspot recovery after a failure;
     * - every step needs a live connection (archiving is keyed to the router identity);
     * - expired-card deletion needs a completed backup step in this run and
     *   at least one router-confirmed expired card — never delete blind;
     * - reboot is blocked while hotspot servers the wizard disabled have not
     *   been restored/verified first.
     */
    fun gate(
        step: MaintenanceStepId,
        states: List<MaintenanceStepState>,
        busy: Boolean,
        connected: Boolean,
        expiredConfirmedCount: Int,
        disabledHotspotCount: Int,
    ): MaintenanceGate {
        if (busy) return MaintenanceGate.Blocked("خطوة أخرى جارية؛ انتظر انتهاءها")
        if (step.requiresConnection && !connected) {
            return MaintenanceGate.Blocked("غير متصل بالراوتر؛ هذه الخطوة تحتاج اتصالاً حياً")
        }
        val index = step.ordinal
        // Hotspot recovery is always allowed while servers the wizard
        // disabled are still down: the operator must never be trapped in
        // order-gating with the service off (failure, zero expired, exit).
        val isRecovery = step == MaintenanceStepId.RESTORE_HOTSPOT &&
            disabledHotspotCount > 0 &&
            states.getOrNull(index) != MaintenanceStepState.DONE
        if (!isRecovery) {
            val firstUnfinished = states.indexOfFirst { it != MaintenanceStepState.DONE }
            if (firstUnfinished != -1 && index != firstUnfinished) {
                return MaintenanceGate.Blocked("نفّذ الخطوات بالترتيب؛ الخطوة الحالية هي ${firstUnfinished + 1}")
            }
            if (states.getOrNull(index) == MaintenanceStepState.DONE) {
                return MaintenanceGate.Blocked("هذه الخطوة منجزة في هذه الجلسة")
            }
        }
        when (step) {
            MaintenanceStepId.DELETE_EXPIRED -> {
                if (states.getOrNull(MaintenanceStepId.BACKUP_UM.ordinal) !=
                    MaintenanceStepState.DONE
                ) {
                    return MaintenanceGate.Blocked("لا حذف قبل إتمام خطوة النسخة الاحتياطية")
                }
                if (expiredConfirmedCount <= 0) {
                    return MaintenanceGate.Blocked(
                        "لا كروت منتهية مؤكدة من الراوتر حالياً؛ زامن أولاً وتحقق",
                    )
                }
            }
            MaintenanceStepId.REBOOT -> {
                if (disabledHotspotCount > 0 &&
                    states.getOrNull(MaintenanceStepId.RESTORE_HOTSPOT.ordinal) !=
                    MaintenanceStepState.DONE
                ) {
                    return MaintenanceGate.Blocked(
                        "أعد تفعيل خوادم Hotspot التي عطّلها المعالج وتحقق منها قبل إعادة التشغيل",
                    )
                }
            }
            else -> Unit
        }
        return MaintenanceGate.Allowed
    }
}

/**
 * Date-range deletion guard. RouterOS v6 UM rows read by this app carry no
 * verified expiry timestamp (expiry is the actual-profile signal), so a card
 * may enter a date-range delete set only when BOTH hold: expiry is
 * router-confirmed AND a verified timestamp falls inside the range. With
 * today's data the eligible set is therefore always empty — by design, not
 * by omission — until a timestamp source is verified on a real router.
 */
data class ExpiredCardCandidate(
    val username: String,
    val confirmedExpired: Boolean,
    val verifiedExpiryEpochMs: Long? = null,
)

object ExpiredDeleteScope {
    fun dateRangeEligible(
        candidates: List<ExpiredCardCandidate>,
        fromEpochMs: Long,
        toEpochMs: Long,
    ): List<ExpiredCardCandidate> {
        if (fromEpochMs > toEpochMs) return emptyList()
        return candidates.filter { candidate ->
            val at = candidate.verifiedExpiryEpochMs
            candidate.confirmedExpired && at != null && at in fromEpochMs..toEpochMs
        }
    }
}

/** Counted result report for one maintenance run; numbers only, no raw text. */
data class MaintenanceReport(
    val archivedLocally: Int? = null,
    val hotspotDisabled: Int? = null,
    val backupName: String? = null,
    val expiredDeleted: Int? = null,
    val sessionsPurged: Int? = null,
    val recordsRefreshed: Int? = null,
    val hotspotRestored: Int? = null,
    val rebootRequested: Boolean = false,
    val stepsDone: Int = 0,
    val stepsFailed: Int = 0,
    val stepsTotal: Int = MaintenanceStepId.entries.size,
) {
    val linesAr: List<String>
        get() = buildList {
            add("خطوات منجزة: $stepsDone من $stepsTotal" +
                if (stepsFailed > 0) " • فاشلة: $stepsFailed" else "")
            archivedLocally?.let { add("رُحّل محلياً إلى الحسابات: $it كرت منتهٍ") }
            hotspotDisabled?.let { add("عُطّلت خوادم Hotspot مؤقتاً: $it") }
            backupName?.let { add("النسخة الاحتياطية المحفوظة: ${SafeFailure.safeBackupName(it)}") }
            expiredDeleted?.let { add("حُذفت كروت منتهية مؤكدة: $it") }
            sessionsPurged?.let { add("نُظّفت جلسات/سجلات User Manager: $it") }
            recordsRefreshed?.let { add("حُدّثت سجلات جلسات محلية: $it") }
            hotspotRestored?.let { add("أُعيد تفعيل خوادم Hotspot: $it") }
            if (rebootRequested) add("طُلبت إعادة تشغيل الراوتر بعد التحقق من Hotspot")
        }
}
