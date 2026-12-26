package com.example.domain.cards

import com.example.core.common.AppDispatchers

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.selects.onTimeout
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * Bounded-parallel voucher creation over a small pool of RouterOS API
 * sessions (RouterOS v6 only; the session adapter owns the wire commands).
 *
 * Design invariants — the reasons this engine exists instead of a plain
 * `async` per card:
 *
 *  * **One worker = one session.** Each worker coroutine owns exactly one
 *    [ParallelVoucherSession] for the whole batch (login once, reuse, close
 *    at the end). A session is never shared between workers, so the binary
 *    API's request/response pairing can never interleave.
 *  * **Backpressure.** Work is handed out through a [Channel] whose capacity
 *    is `2 × workers`; the producer suspends instead of materialising an
 *    unbounded queue of coroutines. (The card list itself is already in
 *    memory — it is capped at 5000 by the UI — the channel bounds the
 *    *additional* in-flight state.)
 *  * **Names are reserved before dispatch.** Duplicate usernames inside the
 *    batch, names already on the router (pre-fetched once by the caller),
 *    and unknown profiles are settled locally with no router write, so two
 *    workers can never race to create the same card.
 *  * **Add, then link.** User Manager cards are created first (phase 1) and
 *    profile-linked second (phase 2), exactly like the previous serial
 *    path — no unverified combined v6 command is invented. The `.id` map is
 *    fetched at most once between phases, and only for cards whose `add`
 *    reply carried no id.
 *  * **Trap ≠ transient.** A router `!trap` refusal is final for that card
 *    (retrying a duplicate/invalid card cannot succeed). A transport failure
 *    (EOF/timeout/reset) has *unknown* execution, so before any retry the
 *    engine opens a fresh session and reconciles by username: if the card
 *    is already there with the same password it is adopted, never
 *    re-created; only a proven-absent card is retried, at most
 *    [ParallelBatchConfig.maxTransientRetries] times.
 *  * **Cancellation is physical.** Cancelling the calling coroutine aborts
 *    every pool session (closing its socket unblocks the worker stuck in a
 *    blocking read), joins the workers, and settles every unsettled card:
 *    started-but-unfinished cards are marked failed-with-unknown-state,
 *    unstarted cards failed-not-sent. Only PROFILE_LINKED cards are ever
 *    printable, cancelled or not.
 *  * **Every dispatched card is settled.** Each phase tracks `sent`,
 *    `started` and `recorded` separately and, in a `finally`, settles every
 *    index that was handed to the channel (or never reached it) but never
 *    recorded an outcome for that phase — including items still buffered
 *    in the channel when every worker died or exited, and items left
 *    buffered by cancellation. `onOutcome` therefore fires for every card,
 *    so the journal can never silently lag the batch result. The failure
 *    message distinguishes "never started / never sent to the router"
 *    (safe to create on resume) from "started, outcome unknown" (must be
 *    reconciled before any re-write).
 *
 * The engine is transport-agnostic and Android-free so it can be unit
 * tested (and benchmarked) against slow fake sessions.
 */

enum class ParallelCardStatus { PENDING, CREATED, PROFILE_LINKED, FAILED }

data class ParallelCard(
    val username: String,
    val password: String,
    val profile: String
) {
    // Never let a card password reach a log via toString().
    override fun toString(): String =
        "ParallelCard(username=$username, password=***, profile=$profile)"
}

data class ParallelCardOutcome(
    val index: Int,
    val card: ParallelCard,
    val status: ParallelCardStatus,
    val error: String = "",
    /** Router `.id` when known (add reply, prefetch, or reconciliation). */
    val routerId: String? = null,
    /** Number of router write attempts made for this card. */
    val attempts: Int = 0
) {
    val printable: Boolean
        get() = status == ParallelCardStatus.PROFILE_LINKED && card.profile.isNotBlank()
}

/** A user that already exists on the router, from the caller's one prefetch. */
data class ExistingVoucherUser(
    val routerId: String?,
    /** Currently usable profile (`actual-profile` on v6 UM), if reported. */
    val profile: String?,
    /** Password as reported by the router; null when the router hides it. */
    val password: String?
)

/** The router refused the command (`!trap`): final, never retried. */
class VoucherTrapException(message: String) : Exception(message)

/**
 * Transport failure (EOF, timeout, reset, dead session). [unknownExecution]
 * is true when the command may already have been applied by RouterOS, which
 * forces reconciliation before any retry.
 */
class VoucherTransientException(
    message: String,
    val unknownExecution: Boolean = true
) : Exception(message)

/**
 * One RouterOS API session owned by one worker. All calls are blocking and
 * are made on the engine's IO dispatcher. Implementations must map router
 * refusals to [VoucherTrapException] and transport problems to
 * [VoucherTransientException]; anything else is treated as a final failure
 * for that card.
 */
interface ParallelVoucherSession {
    /** Connect + login. Throws on failure; the engine closes the session. */
    fun open()

    /** Creates the card; returns its router `.id` when the reply carries one. */
    fun add(card: ParallelCard): String?

    /** Links the profile (User Manager). No-op for hotspot-style adds. */
    fun assignProfile(card: ParallelCard, routerId: String?)

    /** Reconciliation lookup by username; null when proven absent. */
    fun findUser(username: String): ExistingVoucherUser?

    /** One bulk username → `.id` read for the whole batch. */
    fun fetchUserIds(): Map<String, String>

    /** Immediate socket teardown; unblocks a worker stuck in a read. */
    fun abort()

    /** Clean close; wipes any saved credentials. Idempotent. */
    fun close()
}

data class ParallelBatchConfig(
    /** Pool size. Conservative default: small RouterOS boxes serialise a
     *  lot internally, and every session is a full API login. */
    val sessionCount: Int = DEFAULT_SESSIONS,
    /** Retries after a transient failure, each preceded by reconciliation. */
    val maxTransientRetries: Int = 1,
    /** Fresh logins a single worker may open to replace dead sessions. */
    val maxSessionReplacementsPerWorker: Int = 3,
    /** False when `add` already carries the profile (hotspot users). */
    val requiresProfileAssignment: Boolean = true,
    val retryDelayMs: Long = 250
) {
    val effectiveSessionCount: Int get() = sessionCount.coerceIn(MIN_SESSIONS, MAX_SESSIONS)
    val effectiveRetries: Int get() = maxTransientRetries.coerceIn(0, 2)
    val effectiveReplacements: Int get() = maxSessionReplacementsPerWorker.coerceIn(0, 5)

    companion object {
        const val MIN_SESSIONS = 1
        const val MAX_SESSIONS = 8
        // Weak-router default (owner hardware is small): 2 pool sessions plus
        // the main session. Faster hardware can raise it to 8 in the UI;
        // a previously saved preference is left untouched.
        const val DEFAULT_SESSIONS = 2
    }
}

enum class ParallelBatchPhase { ADDING, ASSIGNING, DONE }

data class ParallelBatchProgress(
    val total: Int,
    val linked: Int,
    val failed: Int,
    val createdAwaitingProfile: Int,
    val sessionsActive: Int,
    val phase: ParallelBatchPhase
) {
    val settled: Int get() = linked + failed
    val fraction: Float get() = if (total == 0) 1f else settled.toFloat() / total
}

data class ParallelBatchResult(
    val outcomes: List<ParallelCardOutcome>,
    val sessionsRequested: Int,
    val sessionsOpened: Int,
    /** Login failures of pool sessions that never opened (degraded pool). */
    val sessionOpenFailures: List<String>,
    val cancelled: Boolean
) {
    val printable: List<ParallelCardOutcome> get() = outcomes.filter { it.printable }
    val complete: Boolean get() = !cancelled && outcomes.all { it.printable }
}

class ParallelVoucherEngine(
    private val dispatcher: CoroutineDispatcher = AppDispatchers.io
) {

    /**
     * Runs one batch to completion (or cancellation).
     *
     * @param existingUsers users already on the router intersecting this
     *   batch, from the caller's single prefetch. In a fresh batch they are
     *   duplicates and fail locally; with [resumeExisting] they are adopted
     *   (same password + profile ⇒ linked with no write; same password,
     *   missing profile ⇒ link only) so an interrupted batch can be resumed
     *   without ever creating a second copy.
     * @param knownProfiles profiles that exist on the router (one prefetch).
     *   Empty means "caller could not verify" and disables the local check;
     *   the router's own trap remains the backstop.
     * @param onOutcome called (concurrently, from worker threads) on every
     *   per-card state change; the caller serialises journal writes.
     * @param onProgress called concurrently; the caller throttles UI updates.
     *
     * Cancellation does not throw out of this call: it aborts the pool,
     * settles every card, and returns a result with
     * [ParallelBatchResult.cancelled] set to the *same* coroutine, which
     * must then persist the final journal state inside a NonCancellable
     * block (further suspension points in a cancelled coroutine throw, and
     * awaiting a cancelled Deferred discards the result).
     */
    suspend fun run(
        cards: List<ParallelCard>,
        config: ParallelBatchConfig = ParallelBatchConfig(),
        existingUsers: Map<String, ExistingVoucherUser> = emptyMap(),
        knownProfiles: Set<String> = emptySet(),
        resumeExisting: Boolean = false,
        sessionFactory: () -> ParallelVoucherSession,
        onOutcome: suspend (ParallelCardOutcome) -> Unit = {},
        onProgress: (ParallelBatchProgress) -> Unit = {}
    ): ParallelBatchResult {
        val state = RunState(cards, config, onOutcome, onProgress)
        var cancelled = false
        try {
            supervisorScope {
                val work = async {
                    state.execute(existingUsers, knownProfiles, resumeExisting, sessionFactory)
                }
                try {
                    work.await()
                } catch (e: CancellationException) {
                    cancelled = true
                    // Physical teardown first: closing the sockets is what
                    // unblocks workers parked in blocking API reads.
                    state.abortAllSessions()
                    withContext(NonCancellable) {
                        work.join()
                        // Settling calls the caller's journal sink, which
                        // must still run even though this scope is cancelled.
                        state.settleUnfinishedAfterCancel()
                    }
                }
            }
        } catch (e: CancellationException) {
            // supervisorScope rethrows cancellation on exit even though the
            // cleanup above already settled every card; swallow it here so
            // the caller still receives the cancelled result. (If this
            // coroutine's parent is gone for good, the caller's own
            // NonCancellable finalisation is what persists the journal.)
            cancelled = true
            state.abortAllSessions()
            withContext(NonCancellable) { state.settleUnfinishedAfterCancel() }
        }
        state.closeAllSessions()
        state.emitProgress(ParallelBatchPhase.DONE)
        return ParallelBatchResult(
            outcomes = state.outcomesSnapshot(),
            sessionsRequested = state.sessionsRequested,
            sessionsOpened = state.sessionsOpened,
            sessionOpenFailures = state.sessionOpenFailures.toList(),
            cancelled = cancelled
        )
    }

    private inner class Worker(var session: ParallelVoucherSession?) {
        var replacementsUsed: Int = 0
    }

    private inner class RunState(
        private val cards: List<ParallelCard>,
        private val config: ParallelBatchConfig,
        private val onOutcome: suspend (ParallelCardOutcome) -> Unit,
        private val onProgress: (ParallelBatchProgress) -> Unit
    ) {
        private val outcomes = arrayOfNulls<ParallelCardOutcome>(cards.size)
        /** Indices a worker actually picked up and began acting on. */
        private val started = ConcurrentHashMap.newKeySet<Int>()
        /**
         * Indices for which [record] was called at least once. Tracked
         * separately from [started]: a card can be started but never
         * recorded (worker died / cancelled mid-action), and a card can be
         * recorded without ever starting (settled locally). A card may be
         * recorded more than once across phases (CREATED, then linked), so
         * per-phase settlement uses its own recorded set — see [runPhase].
         */
        private val recorded = ConcurrentHashMap.newKeySet<Int>()
        /** Recorded-set of the phase currently running, if any. Phases are
         *  sequential within a run, so one slot is enough. */
        @Volatile private var activePhaseRecorded: MutableSet<Int>? = null
        private val allSessions = ConcurrentHashMap.newKeySet<ParallelVoucherSession>()
        private val linkedCount = AtomicInteger(0)
        private val failedCount = AtomicInteger(0)
        private val createdCount = AtomicInteger(0)
        private val activeSessions = AtomicInteger(0)

        @Volatile private var phase: ParallelBatchPhase = ParallelBatchPhase.ADDING
        var sessionsRequested: Int = 0
            private set
        var sessionsOpened: Int = 0
            private set
        val sessionOpenFailures = mutableListOf<String>()

        fun outcomesSnapshot(): List<ParallelCardOutcome> = outcomes.mapIndexed { index, outcome ->
            outcome ?: ParallelCardOutcome(
                index, cards[index], ParallelCardStatus.FAILED, "لم يكتمل إنشاء الكرت"
            )
        }

        fun abortAllSessions() {
            allSessions.forEach { runCatching { it.abort() } }
        }

        fun closeAllSessions() {
            allSessions.forEach { runCatching { it.close() } }
            activeSessions.set(0)
        }

        fun emitProgress(newPhase: ParallelBatchPhase? = null) {
            if (newPhase != null) phase = newPhase
            onProgress(
                ParallelBatchProgress(
                    total = cards.size,
                    linked = linkedCount.get(),
                    failed = failedCount.get(),
                    createdAwaitingProfile = createdCount.get(),
                    sessionsActive = activeSessions.get(),
                    phase = phase
                )
            )
        }

        private suspend fun record(outcome: ParallelCardOutcome) {
            val previous = outcomes[outcome.index]
            outcomes[outcome.index] = outcome
            // Mark recorded before delivering: if the caller's sink throws
            // or is cancelled mid-delivery, phase settlement must not
            // overwrite this outcome with a synthetic failure.
            recorded += outcome.index
            activePhaseRecorded?.add(outcome.index)
            when (previous?.status) {
                ParallelCardStatus.PROFILE_LINKED -> linkedCount.decrementAndGet()
                ParallelCardStatus.FAILED -> failedCount.decrementAndGet()
                ParallelCardStatus.CREATED -> createdCount.decrementAndGet()
                else -> Unit
            }
            when (outcome.status) {
                ParallelCardStatus.PROFILE_LINKED -> linkedCount.incrementAndGet()
                ParallelCardStatus.FAILED -> failedCount.incrementAndGet()
                ParallelCardStatus.CREATED -> createdCount.incrementAndGet()
                ParallelCardStatus.PENDING -> Unit
            }
            onOutcome(outcome)
            emitProgress()
        }

        suspend fun settleUnfinishedAfterCancel() {
            for (index in cards.indices) {
                val current = outcomes[index]
                // Already recorded with a final status (including cards the
                // interrupted phase settled in its own finally): leave the
                // recorded outcome — and its single onOutcome — untouched.
                if (index in recorded && current != null &&
                    current.status != ParallelCardStatus.PENDING
                ) {
                    if (current.status == ParallelCardStatus.CREATED) {
                        record(
                            current.copy(
                                status = ParallelCardStatus.FAILED,
                                error = "أُلغيت الدفعة بعد إنشاء الكرت وقبل ربط الباقة؛ " +
                                    "الكرت موجود على الراوتر غير مربوط ولن يُطبع — " +
                                    "استأنف الدفعة من سجلها لربطه دون تكرار"
                            )
                        )
                    }
                    continue
                }
                record(
                    ParallelCardOutcome(
                        index = index,
                        card = cards[index],
                        status = ParallelCardStatus.FAILED,
                        error = if (index in started) {
                            "أُلغيت الدفعة أثناء إرسال الكرت؛ حالة الراوتر غير مؤكدة — " +
                                "تحقق أو استأنف من سجل الدفعة قبل إعادة الإنشاء حتى لا يتكرر"
                        } else {
                            "لم يُرسل الكرت بسبب إلغاء الدفعة"
                        },
                        attempts = current?.attempts ?: 0
                    )
                )
            }
        }

        suspend fun execute(
            existingUsers: Map<String, ExistingVoucherUser>,
            knownProfiles: Set<String>,
            resumeExisting: Boolean,
            sessionFactory: () -> ParallelVoucherSession
        ) {
            // ---- Reserve names and settle everything decidable locally ----
            val reserved = HashSet<String>(cards.size)
            val toAdd = mutableListOf<Int>()
            val toAssignOnly = mutableListOf<Int>()
            for ((index, card) in cards.withIndex()) {
                val existing = existingUsers[card.username]
                when {
                    card.username.isBlank() -> record(failed(index, "اسم مستخدم فارغ؛ لم يُرسل الكرت"))
                    card.profile.isBlank() -> record(failed(index, "لا باقة مختارة؛ لم يُرسل الكرت"))
                    !reserved.add(card.username) -> record(
                        failed(index, "اسم مكرر داخل الدفعة؛ حُجز الاسم لكرت سابق ولم يُرسل هذا الكرت")
                    )
                    existing != null && !resumeExisting -> record(
                        failed(index, "الاسم موجود مسبقاً على الراوتر؛ لم يُنشأ كرت مكرر ولن يُطبع")
                    )
                    existing != null && existing.password != null &&
                        existing.password != card.password -> record(
                        failed(
                            index,
                            "الاسم موجود على الراوتر بكلمة مرور مختلفة؛ لن يُطبع ولن يُستبدل"
                        )
                    )
                    existing != null && existing.profile == card.profile -> record(
                        ParallelCardOutcome(
                            index, card, ParallelCardStatus.PROFILE_LINKED,
                            routerId = existing.routerId
                        )
                    )
                    knownProfiles.isNotEmpty() && card.profile !in knownProfiles -> record(
                        failed(index, "الباقة «${card.profile}» غير موجودة على الراوتر؛ لم يُرسل الكرت")
                    )
                    existing != null -> {
                        // Resume: card is on the router, only the link is missing.
                        record(
                            ParallelCardOutcome(
                                index, card, ParallelCardStatus.CREATED,
                                routerId = existing.routerId
                            )
                        )
                        toAssignOnly += index
                    }
                    else -> toAdd += index
                }
            }
            emitProgress(ParallelBatchPhase.ADDING)
            if (toAdd.isEmpty() && toAssignOnly.isEmpty()) return

            // ---- Open the pool (login once per session, in parallel) ----
            val workCount = toAdd.size + toAssignOnly.size
            sessionsRequested = minOf(config.effectiveSessionCount, workCount)
            val workers = openPool(sessionsRequested, sessionFactory)
            sessionsOpened = workers.count { it.session != null }
            if (sessionsOpened == 0) {
                val reason = sessionOpenFailures.firstOrNull()
                    ?: "تعذر فتح أي جلسة API لإنشاء الكروت"
                for (index in toAdd + toAssignOnly) {
                    val current = outcomes[index]
                    record(
                        ParallelCardOutcome(
                            index, cards[index], ParallelCardStatus.FAILED,
                            error = "تعذر فتح جلسة إنشاء: $reason",
                            routerId = current?.routerId,
                            attempts = current?.attempts ?: 0
                        )
                    )
                }
                return
            }

            // ---- Phase 1: create ----
            if (toAdd.isNotEmpty()) {
                runPhase(workers, toAdd) { worker, index -> addWithRetry(worker, index, sessionFactory) }
            }

            // ---- Phase 2: link profiles ----
            if (config.requiresProfileAssignment) {
                emitProgress(ParallelBatchPhase.ASSIGNING)
                val created = cards.indices.filter {
                    outcomes[it]?.status == ParallelCardStatus.CREATED
                }
                if (created.isNotEmpty()) {
                    resolveMissingIds(workers, created)
                    runPhase(workers, created) { worker, index ->
                        assignWithRetry(worker, index, sessionFactory)
                    }
                }
            }
        }

        private fun failed(index: Int, error: String) = ParallelCardOutcome(
            index, cards[index], ParallelCardStatus.FAILED, error
        )

        private suspend fun openPool(
            count: Int,
            sessionFactory: () -> ParallelVoucherSession
        ): List<Worker> = coroutineScope {
            (0 until count).map {
                async(dispatcher) {
                    val session = try {
                        sessionFactory()
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        synchronized(sessionOpenFailures) {
                            sessionOpenFailures += e.message ?: "تعذر إنشاء جلسة"
                        }
                        return@async Worker(null)
                    }
                    // Register BEFORE the blocking login so cancellation can
                    // abort this exact socket mid-handshake.
                    allSessions += session
                    try {
                        session.open()
                        activeSessions.incrementAndGet()
                        Worker(session)
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        // User cancellation is not a session failure.
                        runCatching { session.close() }
                        throw e
                    } catch (e: Exception) {
                        synchronized(sessionOpenFailures) {
                            sessionOpenFailures += e.message ?: "فشل تسجيل دخول جلسة الإنشاء"
                        }
                        runCatching { session.close() }
                        Worker(null)
                    }
                }
            }.awaitAll()
        }

        /**
         * Hands [indices] to the live workers through a bounded channel.
         * A worker whose session died for good exits instead of consuming
         * (and failing) cards healthy workers could still create; if every
         * worker dies, the producer stops instead of blocking forever.
         *
         * Settlement guarantee: `sent` (accepted by the channel), `started`
         * (picked up by a worker in this phase) and `phaseRecorded`
         * (outcome recorded in this phase) are tracked separately, and the
         * `finally` settles **every** index not recorded in this phase —
         * never-sent, sent-but-still-buffered when all workers died or
         * exited, buffered at cancellation, and started-but-unrecorded.
         * Settling only `index !in sent` (the old behaviour) silently
         * dropped buffered items: no `record()`, no `onOutcome`, journal
         * left PENDING while the batch result reported a generic failure.
         *
         * The `finally` runs after [coroutineScope] has joined producer and
         * workers (structured concurrency waits for children on every exit
         * path, including cancellation once the aborted sockets unblock
         * them), so no worker can record concurrently with settlement.
         * Settlement itself runs in [NonCancellable] because the caller's
         * journal sink must still be delivered when this phase was cancelled.
         */
        @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
        private suspend fun runPhase(
            workers: List<Worker>,
            indices: List<Int>,
            action: suspend (Worker, Int) -> Unit
        ) {
            val liveWorkers = workers.filter { it.session != null }
            val channel = Channel<Int>(capacity = maxOf(1, liveWorkers.size * 2))
            val alive = AtomicInteger(liveWorkers.size)
            val sent = ConcurrentHashMap.newKeySet<Int>()
            val phaseStarted = ConcurrentHashMap.newKeySet<Int>()
            val phaseRecorded = ConcurrentHashMap.newKeySet<Int>()
            activePhaseRecorded = phaseRecorded
            var cancelledPhase = false
            try {
                coroutineScope {
                    val producer = launch {
                        try {
                            for (index in indices) {
                                var delivered = false
                                while (!delivered) {
                                    if (alive.get() == 0) break
                                    delivered = select {
                                        channel.onSend(index) { true }
                                        onTimeout(50) { false }
                                    }
                                }
                                if (!delivered) break
                                sent += index
                            }
                        } finally {
                            channel.close()
                        }
                    }
                    val jobs = liveWorkers.map { worker ->
                        async(dispatcher) {
                            try {
                                for (index in channel) {
                                    // Buffered items reach a cancelled worker
                                    // without suspending; without this check
                                    // it would keep creating cards after the
                                    // user cancelled. An item consumed here
                                    // but rejected by ensureActive was never
                                    // started, and settlement says so.
                                    currentCoroutineContext().ensureActive()
                                    phaseStarted += index
                                    started += index
                                    action(worker, index)
                                    if (worker.session == null) break
                                }
                            } finally {
                                alive.decrementAndGet()
                            }
                        }
                    }
                    producer.join()
                    jobs.joinAll()
                }
            } catch (e: CancellationException) {
                // Preserve cancellation semantics: settle in the finally,
                // then let it propagate so the caller still aborts sessions
                // and runs settleUnfinishedAfterCancel for cards outside
                // this phase (which skips everything recorded here).
                cancelledPhase = true
                throw e
            } finally {
                try {
                    withContext(NonCancellable) {
                        settlePhaseRemainder(
                            indices, sent, phaseStarted, phaseRecorded, cancelledPhase
                        )
                    }
                } finally {
                    activePhaseRecorded = null
                }
            }
        }

        /**
         * Records a FAILED outcome (hence an `onOutcome`) for every phase
         * index that recorded nothing in this phase. The message keeps the
         * three states apart so resume never re-writes a card whose router
         * state is unknown without reconciliation first:
         * started-but-unrecorded ⇒ outcome unknown; sent/buffered or
         * never-sent but unstarted ⇒ nothing reached the router in this
         * phase; CREATED-but-unstarted in the assign phase ⇒ the card
         * exists unlinked and only the link is missing.
         */
        private suspend fun settlePhaseRemainder(
            indices: List<Int>,
            sent: Set<Int>,
            phaseStarted: Set<Int>,
            phaseRecorded: Set<Int>,
            cancelledPhase: Boolean
        ) {
            val reason = if (cancelledPhase) {
                "أُلغيت الدفعة"
            } else {
                "توقفت كل جلسات الإنشاء"
            }
            for (index in indices) {
                if (index in phaseRecorded) continue
                val current = outcomes[index]
                // Defensive: a final status can only have been recorded in
                // this phase (phase indices enter as null or CREATED).
                if (current?.status == ParallelCardStatus.PROFILE_LINKED ||
                    current?.status == ParallelCardStatus.FAILED
                ) {
                    continue
                }
                val error = when {
                    current?.status == ParallelCardStatus.CREATED &&
                        index in phaseStarted ->
                        "$reason بعد بدء ربط الباقة ولم تُعرف نتيجة الربط؛ " +
                            "الكرت موجود على الراوتر وقد يكون مربوطاً فعلاً ولن يُطبع — " +
                            "تحقق أو استأنف من سجل الدفعة قبل أي إعادة حتى لا يتكرر الربط"
                    current?.status == ParallelCardStatus.CREATED ->
                        "$reason قبل بدء ربط الباقة؛ لم يبدأ ربط الباقة والكرت موجود " +
                            "على الراوتر غير مربوط ولن يُطبع — استأنف الدفعة من سجلها " +
                            "لربطه دون تكرار"
                    index in phaseStarted ->
                        "$reason أثناء إرسال الكرت ولم تُعرف نتيجته؛ حالة الراوتر " +
                            "غير مؤكدة — تحقق أو استأنف من سجل الدفعة قبل إعادة " +
                            "الإنشاء حتى لا يتكرر الكرت"
                    index in sent ->
                        "$reason وبقي الكرت في قائمة الانتظار؛ لم يبدأ إرساله " +
                            "ولم يُرسل إلى الراوتر، فيمكن إنشاؤه عند الاستئناف دون مصالحة"
                    else ->
                        "$reason قبل الوصول إلى هذا الكرت؛ لم يبدأ إرساله " +
                            "ولم يُرسل إلى الراوتر، فيمكن إنشاؤه عند الاستئناف دون مصالحة"
                }
                // One card's journal-sink failure must not starve the rest
                // of their settlement; the outcome is already stored before
                // onOutcome is invoked, so the batch result stays truthful.
                try {
                    record(
                        ParallelCardOutcome(
                            index, cards[index], ParallelCardStatus.FAILED,
                            error = error,
                            routerId = current?.routerId,
                            attempts = current?.attempts ?: 0
                        )
                    )
                } catch (_: Exception) {
                    // Continue settling the remaining indices.
                }
            }
        }

        /** One bulk `.id` read, only when some created card lacks an id. */
        private suspend fun resolveMissingIds(workers: List<Worker>, created: List<Int>) {
            if (created.all { outcomes[it]?.routerId != null }) return
            val session = workers.firstOrNull { it.session != null }?.session ?: return
            val ids = withContext(dispatcher) {
                runCatching { session.fetchUserIds() }.getOrDefault(emptyMap())
            }
            // A failed bulk read is not fatal: assign falls back to the
            // username in numbers=, exactly like the serial path did.
            for (index in created) {
                val current = outcomes[index] ?: continue
                val id = ids[cards[index].username]
                if (current.routerId == null && id != null) {
                    record(current.copy(routerId = id))
                }
            }
        }

        /**
         * Replaces a dead session with a fresh login. Returns false when the
         * worker is done for good (replacement budget spent or login keeps
         * failing) — it then exits and leaves work to healthier workers.
         */
        private fun replaceSession(
            worker: Worker,
            sessionFactory: () -> ParallelVoucherSession
        ): Boolean {
            worker.session?.let { dead ->
                runCatching { dead.abort() }
                runCatching { dead.close() }
                activeSessions.decrementAndGet()
            }
            worker.session = null
            if (worker.replacementsUsed >= config.effectiveReplacements) return false
            worker.replacementsUsed++
            val fresh = runCatching { sessionFactory() }.getOrNull() ?: return false
            allSessions += fresh
            return try {
                fresh.open()
                worker.session = fresh
                activeSessions.incrementAndGet()
                true
            } catch (_: Exception) {
                runCatching { fresh.close() }
                false
            }
        }

        private suspend fun addWithRetry(
            worker: Worker,
            index: Int,
            sessionFactory: () -> ParallelVoucherSession
        ) {
            val card = cards[index]
            var attempts = 0
            while (true) {
                currentCoroutineContext().ensureActive()
                val session = worker.session
                if (session == null) {
                    record(failed(index, "لا جلسة إنشاء متاحة؛ لم يُرسل الكرت").copy(attempts = attempts))
                    return
                }
                attempts++
                try {
                    val routerId = session.add(card)
                    record(
                        ParallelCardOutcome(
                            index, card,
                            if (config.requiresProfileAssignment) {
                                ParallelCardStatus.CREATED
                            } else {
                                ParallelCardStatus.PROFILE_LINKED
                            },
                            routerId = routerId, attempts = attempts
                        )
                    )
                    return
                } catch (e: VoucherTrapException) {
                    // Router refused (duplicate, invalid profile, ...): final.
                    record(failed(index, e.message ?: "رفض الراوتر إنشاء الكرت").copy(attempts = attempts))
                    return
                } catch (e: VoucherTransientException) {
                    if (attempts > config.effectiveRetries) {
                        record(
                            failed(
                                index,
                                "انقطع الاتصال أثناء إنشاء الكرت (${e.message ?: "خطأ شبكي"})؛ " +
                                    "قد يكون الكرت أُنشئ على الراوتر — تحقق أو استأنف من سجل " +
                                    "الدفعة قبل إعادة الإنشاء حتى لا يتكرر"
                            ).copy(attempts = attempts)
                        )
                        // Session is presumed dead; replace it for the next
                        // card or retire this worker.
                        replaceSession(worker, sessionFactory)
                        return
                    }
                    if (!replaceSession(worker, sessionFactory)) {
                        record(
                            failed(
                                index,
                                "انقطع الاتصال أثناء إنشاء الكرت وتعذر فتح جلسة بديلة؛ " +
                                    "حالة الكرت على الراوتر غير مؤكدة — تحقق قبل إعادة الإنشاء"
                            ).copy(attempts = attempts)
                        )
                        return
                    }
                    // Reconcile BEFORE any re-add: unknown execution must
                    // never become a duplicate.
                    val found = try {
                        // Capture the session first: findUser returning
                        // null means "not on the router", a valid
                        // reconcile answer, not a missing session.
                        val reconcileSession = worker.session
                            ?: throw IllegalStateException("لا جلسة متاحة للمصالحة")
                        reconcileSession.findUser(card.username)
                    } catch (reconcileError: Exception) {
                        record(
                            failed(
                                index,
                                "انقطع الاتصال أثناء إنشاء الكرت وتعذرت المصالحة " +
                                    "(${reconcileError.message ?: "خطأ شبكي"})؛ لم تُعَد المحاولة " +
                                    "حتى لا يتكرر الكرت — تحقق من الراوتر"
                            ).copy(attempts = attempts)
                        )
                        return
                    }
                    when {
                        found == null -> {
                            // Proven absent: the one safe retry.
                            if (config.retryDelayMs > 0) delay(config.retryDelayMs)
                        }
                        found.password != null && found.password != card.password -> {
                            record(
                                failed(
                                    index,
                                    "الاسم موجود على الراوتر بكلمة مرور مختلفة؛ لن يُطبع"
                                ).copy(attempts = attempts)
                            )
                            return
                        }
                        found.profile == card.profile &&
                            config.requiresProfileAssignment -> {
                            record(
                                ParallelCardOutcome(
                                    index, card, ParallelCardStatus.PROFILE_LINKED,
                                    routerId = found.routerId, attempts = attempts
                                )
                            )
                            return
                        }
                        else -> {
                            record(
                                ParallelCardOutcome(
                                    index, card,
                                    if (config.requiresProfileAssignment) {
                                        ParallelCardStatus.CREATED
                                    } else {
                                        ParallelCardStatus.PROFILE_LINKED
                                    },
                                    routerId = found.routerId, attempts = attempts
                                )
                            )
                            return
                        }
                    }
                } catch (e: Exception) {
                    record(
                        failed(index, e.message ?: "فشل إنشاء الكرت على الراوتر")
                            .copy(attempts = attempts)
                    )
                    return
                }
            }
        }

        private suspend fun assignWithRetry(
            worker: Worker,
            index: Int,
            sessionFactory: () -> ParallelVoucherSession
        ) {
            val card = cards[index]
            var routerId = outcomes[index]?.routerId
            var attempts = outcomes[index]?.attempts ?: 0
            while (true) {
                currentCoroutineContext().ensureActive()
                val session = worker.session
                if (session == null) {
                    record(
                        ParallelCardOutcome(
                            index, card, ParallelCardStatus.FAILED,
                            error = "أُنشئ الكرت لكن لا جلسة متاحة لربط الباقة؛ لن يُطبع — " +
                                "استأنف الدفعة من سجلها لربطه دون تكرار",
                            routerId = routerId, attempts = attempts
                        )
                    )
                    return
                }
                attempts++
                try {
                    session.assignProfile(card, routerId)
                    record(
                        ParallelCardOutcome(
                            index, card, ParallelCardStatus.PROFILE_LINKED,
                            routerId = routerId, attempts = attempts
                        )
                    )
                    return
                } catch (e: VoucherTrapException) {
                    record(
                        ParallelCardOutcome(
                            index, card, ParallelCardStatus.FAILED,
                            error = "أُنشئ لكن فشل ربط الباقة: ${e.message ?: "رفض الراوتر الربط"}",
                            routerId = routerId, attempts = attempts
                        )
                    )
                    return
                } catch (e: VoucherTransientException) {
                    if (attempts > (outcomes[index]?.attempts ?: 0) + config.effectiveRetries) {
                        record(
                            ParallelCardOutcome(
                                index, card, ParallelCardStatus.FAILED,
                                error = "انقطع الاتصال أثناء ربط الباقة (${e.message ?: "خطأ شبكي"})؛ " +
                                    "قد يكون الربط تم — تحقق أو استأنف من سجل الدفعة، ولن يُطبع الكرت الآن",
                                routerId = routerId, attempts = attempts
                            )
                        )
                        replaceSession(worker, sessionFactory)
                        return
                    }
                    if (!replaceSession(worker, sessionFactory)) {
                        record(
                            ParallelCardOutcome(
                                index, card, ParallelCardStatus.FAILED,
                                error = "أُنشئ الكرت وانقطع الاتصال أثناء ربط الباقة وتعذر فتح " +
                                    "جلسة بديلة؛ لن يُطبع — استأنف من سجل الدفعة",
                                routerId = routerId, attempts = attempts
                            )
                        )
                        return
                    }
                    // Reconcile: re-activating a profile that already stuck
                    // could double-assign, so check before retrying.
                    val found = try {
                        // Capture the session first: findUser returning
                        // null means "not on the router", a valid
                        // reconcile answer, not a missing session.
                        val reconcileSession = worker.session
                            ?: throw IllegalStateException("لا جلسة متاحة للمصالحة")
                        reconcileSession.findUser(card.username)
                    } catch (reconcileError: Exception) {
                        record(
                            ParallelCardOutcome(
                                index, card, ParallelCardStatus.FAILED,
                                error = "انقطع الاتصال أثناء ربط الباقة وتعذرت المصالحة " +
                                    "(${reconcileError.message ?: "خطأ شبكي"})؛ لن يُطبع الكرت — " +
                                    "استأنف من سجل الدفعة",
                                routerId = routerId, attempts = attempts
                            )
                        )
                        return
                    }
                    when {
                        found == null -> {
                            record(
                                ParallelCardOutcome(
                                    index, card, ParallelCardStatus.FAILED,
                                    error = "أُنشئ الكرت ثم اختفى من الراوتر قبل ربط الباقة؛ لن يُطبع",
                                    routerId = routerId, attempts = attempts
                                )
                            )
                            return
                        }
                        found.profile == card.profile -> {
                            record(
                                ParallelCardOutcome(
                                    index, card, ParallelCardStatus.PROFILE_LINKED,
                                    routerId = found.routerId ?: routerId, attempts = attempts
                                )
                            )
                            return
                        }
                        else -> {
                            routerId = found.routerId ?: routerId
                            if (config.retryDelayMs > 0) delay(config.retryDelayMs)
                        }
                    }
                } catch (e: Exception) {
                    record(
                        ParallelCardOutcome(
                            index, card, ParallelCardStatus.FAILED,
                            error = "أُنشئ لكن فشل ربط الباقة: ${e.message ?: "خطأ غير معروف"}",
                            routerId = routerId, attempts = attempts
                        )
                    )
                    return
                }
            }
        }
    }
}
