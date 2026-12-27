package com.example.data.repository

import com.example.core.common.AppDispatchers
import com.example.core.common.runCatchingCancellable

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import com.example.data.local.ActivityLog
import com.example.data.local.ActivityLogDao
import com.example.data.local.RouterConnection
import com.example.data.local.*
import com.example.data.model.*
import com.example.core.security.CardSecretCryptoException
import com.example.core.telemetry.OperationTelemetry
import com.example.core.security.RouterOsTls
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.launch
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import com.example.core.routeros.MikroTikNativeApi
import com.example.core.routeros.RouterOsSupport
import com.example.core.routeros.RouterOsVoucherSession
import com.example.core.routeros.toExistingVoucherUser
import com.example.data.ai.AiDoctorDiagnostics
import com.example.data.ai.AiFix
import com.example.data.ai.AiFixGuard
import com.example.data.ai.RouterDiagnosticRedactor
import com.example.domain.cards.BatchCredentialChange
import com.example.domain.cards.ExistingVoucherUser
import com.example.domain.cards.ParallelBatchConfig
import com.example.domain.cards.ParallelBatchPhase
import com.example.domain.cards.ParallelBatchProgress
import com.example.domain.cards.ParallelCard
import com.example.domain.cards.ParallelCardStatus
import com.example.domain.cards.ParallelVoucherEngine
import com.example.domain.cards.CredentialStrength
import com.example.domain.cards.SequentialExtensionResult
import com.example.domain.cards.SequentialExtensionSpec
import com.example.domain.cards.replaceCollidingSequential
import com.example.domain.cards.CardOutboxState
import com.example.domain.operations.BackupStoragePolicy
import com.example.domain.operations.CardRepairCandidate
import com.example.domain.operations.CardRepairPolicy
import com.example.domain.operations.HotspotDisablePlan
import com.example.domain.operations.HotspotDisablePlanner
import com.example.domain.operations.HotspotServerRow
import com.example.domain.operations.InterfaceAddressRow
import com.example.domain.operations.LocalBatchCard
import com.example.domain.operations.LocalMaintenanceResult
import com.example.domain.operations.LocalMaintenanceSchedule
import com.example.domain.operations.OperationsSyncState
import com.example.domain.operations.RouterHealthInput
import com.example.domain.operations.RouterHealthPolicy
import com.example.domain.operations.RouterHealthSnapshot
import com.example.domain.operations.SyncConflict
import com.example.domain.operations.SyncConflicts
import com.example.domain.operations.SyncOutcome
import com.example.domain.operations.SyncPlan
import com.example.domain.operations.SyncScope
import com.example.domain.operations.SyncSection
import com.example.domain.operations.SyncSectionResult
import com.example.data.outbox.CardOutboxScheduler
import com.example.domain.tools.FirewallFetchOutcome
import com.example.domain.tools.FirewallSection
import com.example.domain.tools.FirewallViewerLogic


class MikroTikRepository(
    private val context: Context,
    private val activityLogDao: ActivityLogDao,
    private val cacheDao: com.example.data.local.CacheDao,
    private val batchJournalDao: BatchJournalDao? = null,
    private val generatedBatchDao: GeneratedBatchDao? = null,
    private val cardOutboxDao: CardOutboxDao? = null,
    private val credentialChangeJournalDao: CredentialChangeJournalDao? = null,
    private val batchCredentialStaleDao: BatchCredentialStaleDao? = null
) {
    private val repositoryScope = CoroutineScope(SupervisorJob() + AppDispatchers.io)

    companion object {
        /** How long the TLS fingerprint dialog waits before rejecting. */
        const val TLS_TRUST_TIMEOUT_SECONDS = 120L
    }

    // The saved port/SSL choice is used exactly as entered. We never silently
    // rewrite a web port to plain 8728: that would downgrade encryption
    // without the user knowing. A wrong port fails visibly instead.
    private fun nativeConnection(connection: RouterConnection): RouterConnection = connection

    // Current State Flow
    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()


    private val _currentConnection = MutableStateFlow<RouterConnection?>(null)
    val currentConnection: StateFlow<RouterConnection?> = _currentConnection.asStateFlow()

    // Advisory security notice for a v6 release below the security floor,
    // derived once from the version already read during login — no polling
    // and no extra request on the weak router. Null when not applicable.
    private val _routerVersionSecurityWarning = MutableStateFlow<String?>(null)
    val routerVersionSecurityWarning: StateFlow<String?> =
        _routerVersionSecurityWarning.asStateFlow()

    private val _routerStats = MutableStateFlow<RouterStats?>(null)
    val routerStats: StateFlow<RouterStats?> = _routerStats.asStateFlow()

    private val _hotspotUsers = MutableStateFlow<List<HotspotUser>>(emptyList())
    val hotspotUsers: StateFlow<List<HotspotUser>> = _hotspotUsers.asStateFlow()

    private val _activeHotspot = MutableStateFlow<List<HotspotActive>>(emptyList())
    val activeHotspot: StateFlow<List<HotspotActive>> = _activeHotspot.asStateFlow()

    private val _hotspotProfiles = MutableStateFlow<List<HotspotProfile>>(emptyList())
    val hotspotProfiles: StateFlow<List<HotspotProfile>> = _hotspotProfiles.asStateFlow()

    private val _userManagerUsers = MutableStateFlow<List<UserManagerUser>>(emptyList())
    val userManagerUsers: StateFlow<List<UserManagerUser>> = _userManagerUsers.asStateFlow()

    private val _userManagerProfiles = MutableStateFlow<List<UserManagerProfile>>(emptyList())
    val userManagerProfiles: StateFlow<List<UserManagerProfile>> = _userManagerProfiles.asStateFlow()

    private val _interfaces = MutableStateFlow<List<InterfaceStats>>(emptyList())
    val interfaces: StateFlow<List<InterfaceStats>> = _interfaces.asStateFlow()

    /** Discovered neighbours; null until a manual fetch succeeds (the
     *  dashboard must say "not loaded", never invent devices). */
    private val _neighbors =
        MutableStateFlow<List<com.example.domain.operations.DashboardNeighbor>?>(null)
    val neighbors: StateFlow<List<com.example.domain.operations.DashboardNeighbor>?> =
        _neighbors.asStateFlow()
    private val _neighborsUpdatedAtEpochMs = MutableStateFlow(0L)
    val neighborsUpdatedAtEpochMs: StateFlow<Long> =
        _neighborsUpdatedAtEpochMs.asStateFlow()

    private val _operationStatus = MutableStateFlow<String?>(null)
    val operationStatus: StateFlow<String?> = _operationStatus.asStateFlow()

    /**
     * Pre-v9 rows (legacy host-only router identity) awaiting manual
     * reconciliation: legacy User Manager cache rows + legacy generated
     * batches. Surfaced so they are never silently merged or dropped;
     * legacy batches themselves are listed via the ViewModel's
     * legacyBatchHistory. 0 until the first-access sweep has run.
     */
    private val _legacyReconciliationCount = MutableStateFlow(0)
    val legacyReconciliationCount: StateFlow<Int> = _legacyReconciliationCount.asStateFlow()

    /**
     * One pending TLS trust-on-first-use decision. [id] binds the UI answer
     * to exactly this prompt and [generation] to the connect/test attempt
     * that raised it, so a stale dialog can never approve a newer session.
     */
    data class TlsTrustPrompt(
        val id: Long,
        val generation: Long?,
        val request: RouterOsTls.TlsTrustRequest,
        val expiresAtEpochMs: Long
    )

    private val _tlsTrustRequest = MutableStateFlow<TlsTrustPrompt?>(null)
    val tlsTrustRequest: StateFlow<TlsTrustPrompt?> = _tlsTrustRequest.asStateFlow()

    private val tlsPromptLock = Any()
    private var tlsPromptSequence = 0L
    private var tlsPromptLatch: CountDownLatch? = null
    private var tlsPromptDecision = false

    /**
     * Answers the pending TLS prompt from the UI. Only the prompt with
     * [promptId] can be answered; anything else (stale dialog, double tap)
     * is ignored. Rejection — and the confirmer timeout — fail the
     * handshake closed; nothing is ever trusted silently.
     */
    fun respondTlsTrust(promptId: Long, accept: Boolean) {
        synchronized(tlsPromptLock) {
            if (_tlsTrustRequest.value?.id != promptId) return
            // First answer wins: clear the request atomically so a
            // second tap (reject then accept, or reverse) before the
            // handshake thread wakes cannot flip a trust decision.
            _tlsTrustRequest.value = null
            tlsPromptDecision = accept
            tlsPromptLatch?.countDown()
        }
    }

    /** Rejects any pending TLS prompt immediately (cancel/disconnect). */
    private fun rejectPendingTlsTrust() {
        synchronized(tlsPromptLock) {
            if (_tlsTrustRequest.value == null) return
            _tlsTrustRequest.value = null
            tlsPromptDecision = false
            tlsPromptLatch?.countDown()
        }
    }

    /**
     * Confirmer handed to [RouterOsTls.socketFactory]: blocks the handshake
     * (IO) thread — never the UI thread — until the user answers the dialog
     * bound to this attempt, the attempt is cancelled/superseded, or
     * [TLS_TRUST_TIMEOUT_SECONDS] elapse. Every non-approval path returns
     * false, which fails the handshake closed.
     */
    private fun tlsConfirmer(
        generation: Long?,
        isAttemptCurrent: () -> Boolean
    ): RouterOsTls.TlsPinConfirmer = RouterOsTls.TlsPinConfirmer { request ->
        if (!isAttemptCurrent()) return@TlsPinConfirmer false
        val latch = CountDownLatch(1)
        val prompt = synchronized(tlsPromptLock) {
            // One prompt at a time: a second concurrent handshake fails
            // closed instead of queueing a dialog for a stale attempt.
            if (_tlsTrustRequest.value != null) return@TlsPinConfirmer false
            val created = TlsTrustPrompt(
                id = ++tlsPromptSequence,
                generation = generation,
                request = request,
                expiresAtEpochMs = System.currentTimeMillis() +
                    TLS_TRUST_TIMEOUT_SECONDS * 1000L
            )
            tlsPromptLatch = latch
            tlsPromptDecision = false
            _tlsTrustRequest.value = created
            created
        }
        val answered = try {
            latch.await(TLS_TRUST_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
            false
        }
        val accepted = synchronized(tlsPromptLock) {
            if (_tlsTrustRequest.value?.id == prompt.id) _tlsTrustRequest.value = null
            if (tlsPromptLatch === latch) tlsPromptLatch = null
            answered && tlsPromptDecision
        }
        // Even an explicit approval is void if the attempt was cancelled or
        // superseded while the dialog was up.
        accepted && isAttemptCurrent()
    }

    private val _cloudInfo = MutableStateFlow(MikroTikCloudInfo())
    val cloudInfo: StateFlow<MikroTikCloudInfo> = _cloudInfo.asStateFlow()

    private val _cloudBackups = MutableStateFlow<List<MikroTikCloudBackup>>(emptyList())
    val cloudBackups: StateFlow<List<MikroTikCloudBackup>> = _cloudBackups.asStateFlow()

    // Native Socket API instance for port 8728. @Volatile because it's written
    // from connect/disconnect coroutines and read from many independent
    // repositoryScope.launch{} coroutines on the IO dispatcher pool — without
    // this, a coroutine could observe a stale/half-published reference after
    // disconnect() runs on a different thread (e.g. mid maintenance-wizard).
    @Volatile
    private var nativeApi: MikroTikNativeApi? = null

    // --- Session generation / single-flight connect / ticker lifecycle ---
    private val sessionGuard = SessionGuard()

    // Linearizes session publish/capture/cancel/disconnect: generation,
    // socket and connected state change as one step, so capture can
    // never return a new generation paired with the previous socket,
    // and a cancel either wins before publish (nothing publishes) or
    // arrives after it (live session, cancel is a no-op for it).
    private val sessionPublishLock = Any()

    @Volatile
    private var connectJob: Job? = null

    /** Socket of the login attempt currently in flight, so cancel/disconnect
     *  can close exactly that attempt's socket (never a newer session's). */
    @Volatile
    private var pendingApi: MikroTikNativeApi? = null

    private val testInFlight = AtomicBoolean(false)
    private val testAttempt = AtomicLong(0)

    @Volatile
    private var testJob: Job? = null

    @Volatile
    private var testApi: MikroTikNativeApi? = null

    // --- Parallel card batch (single batch at a time) ---
    // The main-session connect guard must not block the batch's own pool
    // logins, but two batches (or a batch racing a reconnect/test) would
    // interleave writes and journals, so exactly one batch may run and
    // connect/test refuse while it does. Disconnect cancels the batch,
    // which aborts every pool session socket.
    // ONE router-write owner across card batches and credential
    // edits: two booleans checked-then-CASed separately let a batch
    // and a credential edit both pass their cross-check in a race
    // (safe only while every entry was main-thread). Claim is a
    // single CAS on the owner name; release only by the owner.
    private val routerWriteOwner =
        java.util.concurrent.atomic.AtomicReference<String?>(null)

    private fun claimRouterWrite(owner: String): Boolean =
        routerWriteOwner.compareAndSet(null, owner)

    private fun releaseRouterWrite(owner: String) {
        routerWriteOwner.compareAndSet(owner, null)
    }

    private fun isBatchInFlight(): Boolean =
        routerWriteOwner.get() == "batch"

    private fun isCredentialInFlight(): Boolean =
        routerWriteOwner.get() == "credential"

    @Volatile
    private var batchJob: Job? = null

    /** Outbox operation of the running/last batch; user disconnect cancels it. */
    @Volatile
    private var activeOutboxOperationId: String? = null

    @Volatile
    private var outboxCancelledByUser = false

    private val _batchProgress = MutableStateFlow<ParallelBatchProgress?>(null)

    /** Throttled (~250 ms) progress of the running card batch, if any. */
    val batchProgress: StateFlow<ParallelBatchProgress?> = _batchProgress.asStateFlow()

    fun isCardBatchInFlight(): Boolean = isBatchInFlight()

    /**
     * Cancels the running card batch for real: the engine aborts every pool
     * session socket (unblocking workers parked in API reads), settles each
     * card, and the journal stays IN_PROGRESS so the batch can be resumed
     * from its record without duplicating cards. Returns false when no
     * batch is running.
     */
    fun cancelCardBatch(): Boolean {
        if (!isBatchInFlight()) return false
        val job = batchJob ?: return false
        job.cancel()
        return true
    }

    // --- Bulk credential change (passwords / username edges) ---
    // Exactly one credential edit at a time, and never overlapping a card
    // creation batch: both write the same UM user table, and interleaving
    // them would make fresh-name validation and journal outcomes lie.

    @Volatile
    private var credentialJob: Job? = null

    @Volatile
    private var credentialCancelRequested = false

    /** Live progress of a running bulk credential edit, if any. */
    data class CredentialChangeProgress(
        val operationId: String,
        val kindLabelAr: String,
        val done: Int,
        val total: Int,
    )

    private val _credentialChangeProgress =
        MutableStateFlow<CredentialChangeProgress?>(null)
    val credentialChangeProgress: StateFlow<CredentialChangeProgress?> =
        _credentialChangeProgress.asStateFlow()

    fun isCredentialChangeInFlight(): Boolean = isCredentialInFlight()

    /**
     * Requests a cooperative stop: the item currently being written
     * settles (applied/failed/unknown), remaining items are journaled
     * NOT_ATTEMPTED, and the operation stays resumable. A blocking socket
     * write is never interrupted mid-sentence. False when none is running.
     */
    fun cancelCredentialChange(): Boolean {
        if (!isCredentialInFlight()) return false
        credentialCancelRequested = true
        return true
    }

    // The ViewModel predates these DAOs; resolving through the AppDatabase
    // singleton (the same instance the ViewModel opened) keeps production
    // wired without a constructor change at every call site. Tests inject
    // explicit DAOs. Null means unavailable: credential edits then refuse
    // BEFORE any router write rather than running unjournaled.
    private val credentialJournalDao: CredentialChangeJournalDao? by lazy {
        credentialChangeJournalDao ?: runCatching {
            AppDatabase.getDatabase(context).credentialChangeJournalDao()
        }.getOrNull()
    }

    private val credentialStaleDao: BatchCredentialStaleDao? by lazy {
        batchCredentialStaleDao ?: runCatching {
            AppDatabase.getDatabase(context).batchCredentialStaleDao()
        }.getOrNull()
    }

    /** Incomplete credential edits (all routers), for the resume banner. */
    val incompleteCredentialChanges: Flow<List<CredentialChangeJournalEntity>> by lazy {
        credentialJournalDao?.incomplete() ?: flowOf(emptyList())
    }

    /** Batch ids whose frozen record may not match the router. */
    val staleBatchIds: Flow<Set<String>> by lazy {
        credentialStaleDao?.observeAll()?.map { rows ->
            rows.map { it.batchId }.toSet()
        } ?: flowOf(emptySet())
    }

    /** Clears a stale mark after the user explicitly verified the batch
     *  against the router (reprint confirmation). */
    fun clearStaleBatch(batchId: String) {
        repositoryScope.launch {
            runCatchingCancellable { credentialStaleDao?.deleteById(batchId) }
        }
    }

    private val isTickerRunning = AtomicBoolean(false)
    private val tickerLock = Any()
    private var tickerGeneration: Long = -1L

    @Volatile
    private var tickerJob: Job? = null

    private val startedActivities = AtomicInteger(0)
    private val appInForeground = AtomicBoolean(true)

    // The dashboard ticker only polls while the app is in the foreground and
    // a session is active; backgrounding stops it (battery, network, and the
    // socket lock it would otherwise keep taking every 3 seconds).
    private val lifecycleCallbacks = object : Application.ActivityLifecycleCallbacks {
        override fun onActivityStarted(activity: Activity) {
            if (startedActivities.incrementAndGet() == 1) {
                appInForeground.set(true)
                sessionGuard.activeGeneration()?.let { startRealtimeTicker(it) }
            }
        }

        override fun onActivityStopped(activity: Activity) {
            if (startedActivities.decrementAndGet() <= 0) {
                startedActivities.set(0)
                appInForeground.set(false)
                stopRealtimeTicker()
            }
        }

        override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
        override fun onActivityResumed(activity: Activity) {}
        override fun onActivityPaused(activity: Activity) {}
        override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
        override fun onActivityDestroyed(activity: Activity) {}
    }

    init {
        runCatching {
            (context.applicationContext as? Application)
                ?.registerActivityLifecycleCallbacks(lifecycleCallbacks)
        }
        // First-access sweep, once the database is open and before any
        // hydrate: rewrite any legacy plaintext card secrets as ciphertext.
        // fetchRealNativeData also awaits the same once-guard before
        // hydrating, so a fast login cannot race ahead of this.
        repositoryScope.launch {
            // Journal retention: finished batches older than 90 days go;
            // incomplete ones stay until reconciled (B17).
            runCatching {
                val cutoff =
                    System.currentTimeMillis() - 90L * 24 * 60 * 60 * 1000
                batchJournalDao?.pruneFinishedBefore(cutoff)
                cardOutboxDao?.pruneFinishedBefore(cutoff)
            }
            try {
                ensureLegacySecretsReencrypted()
            } catch (e: CardSecretCryptoException) {
                _operationStatus.value =
                    "تعذر فك تشفير بيانات الكروت المحفوظة؛ لم تُعرض بيانات ناقصة. ${e.message ?: ""}".trim()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                // Non-crypto sweep failures are retried before hydrate,
                // where they surface through the fetch error path.
            }
        }
    }

    private val legacyReencryptMutex = Mutex()

    @Volatile
    private var legacyReencryptDone = false

    /**
     * Runs [LegacyCardSecretReencryptor] exactly once (per repository
     * instance) and publishes the legacy reconciliation count. Throws
     * [CardSecretCryptoException] on decrypt failure — callers must surface
     * it, never proceed with an empty/partial cache. No-op when the batch
     * DAOs were not supplied (unit tests constructing a bare repository).
     */
    /** Public for ViewModel history flows: they must not emit (and
     *  thereby decrypt/display) legacy rows before the sweep ran. */
    suspend fun ensureLegacySecretsReencrypted() {
        if (legacyReencryptDone) return
        val journalDao = batchJournalDao ?: return
        val batchDao = generatedBatchDao ?: return
        legacyReencryptMutex.withLock {
            if (!legacyReencryptDone) {
                LegacyCardSecretReencryptor.reencryptAll(
                    cacheDao, batchDao, journalDao, credentialJournalDao,
                )
                val legacyCache = cacheDao.countLegacyUserManagerUsers(
                    RouterIdentity.LEGACY_LIKE_PATTERN
                )
                val legacyBatches =
                    batchDao.countLegacy(RouterIdentity.LEGACY_LIKE_PATTERN)
                _legacyReconciliationCount.value = legacyCache + legacyBatches
                legacyReencryptDone = true
            }
        }
    }

    /** Generation of the currently published session, for callers in other
     *  layers that need to drop stale results after logout/re-login. */
    fun currentSessionGeneration(): Long? = sessionGuard.activeGeneration()

    fun isSessionCurrent(generation: Long?): Boolean = sessionGuard.isActive(generation)

    fun isConnectInFlight(): Boolean = sessionGuard.hasConnectInFlight()

    /** Captures (generation, socket) of the active session at call time, so an
     *  operation queued before logout/re-login can never run on, or publish
     *  into, a newer session. Null when there is no active session. */
    private fun captureSession(): Pair<Long, MikroTikNativeApi>? =
        synchronized(sessionPublishLock) {
            val generation = sessionGuard.activeGeneration() ?: return null
            val api = nativeApi ?: return null
            if (sessionGuard.isActive(generation)) generation to api else null
        }

    /** Delivers a UI callback on Main only if its session is still current
     *  when the callback actually runs. */
    private fun deliverIfCurrent(generation: Long?, block: () -> Unit) {
        repositoryScope.launch(AppDispatchers.main) {
            if (sessionGuard.isActive(generation)) block()
        }
    }

    /** Thrown when an operation captured a session generation that has since
     *  been invalidated (logout / re-login). Caught by [launchSessionBound]
     *  and dropped silently: the operation must neither run on the new
     *  router nor publish into its state. */
    private class StaleSessionException : Exception("stale session generation")

    /** Fails the current operation if its captured generation is no longer
     *  the active session. Call before every write batch and before
     *  publishing state, so a queued operation can never act on, or leak
     *  into, a newer session. */
    private fun requireCurrent(generation: Long) {
        if (!sessionGuard.isActive(generation)) throw StaleSessionException()
    }

    /**
     * Launches [block] bound to a captured session [generation]: if the
     * generation is already stale when the coroutine starts, the block never
     * runs; a [StaleSessionException] from [requireCurrent] inside ends it
     * quietly. The block must use the API instance captured with the
     * generation, never re-read the live session fields.
     */
    private fun launchSessionBound(
        generation: Long,
        block: suspend CoroutineScope.() -> Unit
    ): Job = repositoryScope.launch {
        if (!sessionGuard.isActive(generation)) return@launch
        try {
            block()
        } catch (_: StaleSessionException) {
            // Session changed under this operation: drop it without touching
            // the new session's router, state, or callbacks.
        }
    }

    private fun closeApiAsync(api: MikroTikNativeApi?) {
        if (api == null) return
        // MikroTikNativeApi.close() takes the socket lock, which a blocking
        // login/command may hold until it returns or times out; never call it
        // on the caller's thread. The generation is already invalidated, so
        // whatever that blocking call eventually returns is discarded.
        repositoryScope.launch {
            try { api.close() } catch (_: Exception) {}
        }
    }

    /**
     * Immediate physical teardown of a cancelled attempt's socket:
     * [MikroTikNativeApi.abort] closes it without waiting for the socket
     * lock a blocking login/handshake holds, so cancellation completes now,
     * not when that call times out. Safe on any thread, repeatedly.
     */
    private fun abortApi(api: MikroTikNativeApi?) {
        if (api == null) return
        try { api.abort() } catch (_: Exception) {}
    }

    // RouterOS major version parsed by RouterOsSupport after login. This build
    // admits v6 only; 0 means detection has not succeeded yet.
    @Volatile
    private var rosMajor: Int = 0

    // Full version string reported by /system/resource/print. Used by the
    // support gate so an unsupported release cannot reach mutating screens.
    @Volatile
    private var routerVersion: String = ""

    /** RouterOS v6 is the only supported generation, so User Manager always
     *  lives under the legacy `/tool/user-manager` menu. Never probe or send a
     *  v7 `/user-manager` command on a v6 router. */
    private val umBase: String
        get() = "/tool/user-manager"

    private val umBases: List<String>
        get() = listOf(umBase)

    @Volatile
    private var cachedCustomer: Pair<String, String>? = null

    /** Returns the reported version string without publishing it: a stale
     *  attempt must not overwrite a newer session's version globals. The
     *  caller stores it only when it publishes its session. */
    private fun detectRouterOsVersion(api: MikroTikNativeApi, connection: RouterConnection): String {
        outboxCancelledByUser = false
        val operationId = OperationTelemetry.newOperationId()
        val startedAt = OperationTelemetry.elapsedRealtime()
        try {
            val res = api.execute("/system/resource/print").firstOrNull()
            val ver = res?.get("version") ?: ""
            val major = RouterOsSupport.parseVersion(ver)?.first ?: 0
            if (major > 0) {
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.VERSION_RESULT,
                    operation = OperationTelemetry.Operation.ROUTER_VERSION_DETECT,
                    operationId = operationId,
                    outcome = OperationTelemetry.Outcome.SUCCESS,
                    transport = OperationTelemetry.Transport.NATIVE_API,
                    durationMs = OperationTelemetry.elapsedRealtime() - startedAt,
                    routerOsMajor = major
                )
            } else {
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.VERSION_RESULT,
                    operation = OperationTelemetry.Operation.ROUTER_VERSION_DETECT,
                    operationId = operationId,
                    outcome = OperationTelemetry.Outcome.FAILURE,
                    errorClass = OperationTelemetry.ErrorClass.PARSE,
                    transport = OperationTelemetry.Transport.NATIVE_API,
                    durationMs = OperationTelemetry.elapsedRealtime() - startedAt
                )
            }
            return ver
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            OperationTelemetry.record(
                event = OperationTelemetry.Event.VERSION_RESULT,
                operation = OperationTelemetry.Operation.ROUTER_VERSION_DETECT,
                operationId = operationId,
                outcome = OperationTelemetry.Outcome.FAILURE,
                errorClass = OperationTelemetry.classify(e),
                transport = OperationTelemetry.Transport.NATIVE_API,
                durationMs = OperationTelemetry.elapsedRealtime() - startedAt
            )
            return ""
        }
    }

    private val lastIfaceCounters = java.util.concurrent.ConcurrentHashMap<String, Triple<Long, Long, Long>>()

    private fun speedFromDelta(name: String, rx: Long, tx: Long): Pair<Double, Double> {
        val now = System.currentTimeMillis()
        val prev = lastIfaceCounters.put(name, Triple(rx, tx, now)) ?: return 0.0 to 0.0
        val dtSec = (now - prev.third) / 1000.0
        if (dtSec <= 0) return 0.0 to 0.0
        val rxKbps = (rx - prev.first).coerceAtLeast(0) * 8.0 / dtSec / 1024.0
        val txKbps = (tx - prev.second).coerceAtLeast(0) * 8.0 / dtSec / 1024.0
        return rxKbps to txKbps
    }

    /**
     * Connects to a supported RouterOS v6 router over the native Binary API.
     *
     * Single-flight: returns false (and reports via [onError]) if another
     * connect/test attempt is already running, so two logins can never race
     * and overwrite each other's socket. The attempt carries a session
     * generation; [cancelConnectAttempt]/[disconnect] invalidate it, after
     * which its result and callbacks are dropped and its socket is closed.
     */
    fun connectToRouter(
        connection: RouterConnection,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ): Boolean {
        if (isBatchInFlight()) {
            repositoryScope.launch(AppDispatchers.main) {
                onError("دفعة كروت جارية حالياً؛ انتظر انتهاءها أو ألغها قبل إعادة الاتصال")
            }
            return false
        }
        if (testInFlight.get()) {
            repositoryScope.launch(AppDispatchers.main) {
                onError("اختبار اتصال جارٍ حالياً؛ انتظر انتهاءه ثم أعد المحاولة")
            }
            return false
        }
        val generation = sessionGuard.tryBeginConnect()
        if (generation == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError("محاولة اتصال جارية حالياً؛ انتظر انتهاءها أو ألغها أولاً")
            }
            return false
        }
        val operationId = OperationTelemetry.newOperationId()
        _operationStatus.value = "جاري الاتصال بـ ${connection.host}..."
        if (connection.host.isBlank()) {
            sessionGuard.finishConnect(generation)
            OperationTelemetry.record(
                event = OperationTelemetry.Event.CONNECTION_RESULT,
                operation = OperationTelemetry.Operation.ROUTER_CONNECT,
                operationId = operationId,
                outcome = OperationTelemetry.Outcome.FAILURE,
                errorClass = OperationTelemetry.ErrorClass.VALIDATION
            )
            repositoryScope.launch(AppDispatchers.main) {
                if (sessionGuard.isLatestGeneration(generation)) {
                    onError("عنوان الراوتر لا يمكن أن يكون فارغاً")
                }
            }
            return true
        }

        connectJob = repositoryScope.launch {
            try {
                when (val result = tryNativeConnect(connection, operationId, generation)) {
                    is NativeConnectResult.Success -> deliverIfCurrent(generation) { onSuccess() }
                    is NativeConnectResult.AuthError ->
                        if (sessionGuard.finishConnect(generation)) {
                            repositoryScope.launch(AppDispatchers.main) {
                                if (sessionGuard.isLatestGeneration(generation)) onError(result.message)
                            }
                        }
                    is NativeConnectResult.Unsupported ->
                        if (sessionGuard.finishConnect(generation)) {
                            repositoryScope.launch(AppDispatchers.main) {
                                if (sessionGuard.isLatestGeneration(generation)) onError(result.message)
                            }
                        }
                    is NativeConnectResult.Failure ->
                        if (sessionGuard.finishConnect(generation)) {
                            repositoryScope.launch(AppDispatchers.main) {
                                if (sessionGuard.isLatestGeneration(generation)) {
                                    onError(result.message.ifBlank { "تعذر الاتصال بالراوتر" })
                                }
                            }
                        }
                    // Cancelled/superseded: the UI already moved on; delivering
                    // success or error now would resurrect a dead attempt.
                    is NativeConnectResult.Cancelled -> Unit
                }
            } catch (e: CancellationException) {
                sessionGuard.finishConnect(generation)
                throw e
            } finally {
                if (connectJob === coroutineContext[Job]) connectJob = null
            }
        }
        return true
    }

    /**
     * Cancels the in-flight connect (and test) attempt for real: invalidates
     * its generation so no result/callback/state from it can ever publish,
     * cancels its Job, and closes its socket. Returns true if an attempt was
     * actually cancelled.
     *
     * The physical socket is closed immediately via the lock-free
     * [MikroTikNativeApi.abort], even while a blocking login/handshake holds
     * the socket lock, and any pending TLS trust prompt is rejected so its
     * dialog cannot approve this dead attempt later.
     */
    fun cancelConnectAttempt(): Boolean {
        val (generation, api) = synchronized(sessionPublishLock) {
            val gen = sessionGuard.cancelConnect()
            val pending = pendingApi
            pendingApi = null
            gen to pending
        }
        rejectPendingTlsTrust()
        if (generation != null) {
            val job = connectJob
            connectJob = null
            job?.cancel()
        }
        abortApi(api)
        val testCancelled = cancelTestAttempt()
        if (generation != null) {
            _operationStatus.value = "تم إلغاء محاولة الاتصال"
        }
        return generation != null || testCancelled
    }

    private fun cancelTestAttempt(): Boolean {
        if (!testInFlight.get()) return false
        testAttempt.incrementAndGet()
        rejectPendingTlsTrust()
        val job = testJob
        testJob = null
        job?.cancel()
        val api = testApi
        testApi = null
        abortApi(api)
        testInFlight.set(false)
        return true
    }

    private sealed class NativeConnectResult {
        data class Success(val api: MikroTikNativeApi) : NativeConnectResult()
        data class AuthError(val message: String) : NativeConnectResult()
        data class Failure(val message: String) : NativeConnectResult()
        data class Unsupported(val message: String) : NativeConnectResult()
        object Cancelled : NativeConnectResult()
    }

    private fun tryNativeConnect(
        connection: RouterConnection,
        operationId: String,
        generation: Long
    ): NativeConnectResult {
        val startedAt = OperationTelemetry.elapsedRealtime()
        val native = nativeConnection(connection)
        val port = native.port
        val sslEnabled = native.useSsl
        var api: MikroTikNativeApi? = null
        return try {
            val created = MikroTikNativeApi(
                host = native.host,
                port = port,
                connectTimeoutMs = 12000,
                commandTimeoutMs = 25000,
                useSsl = sslEnabled,
                sslSocketFactory = if (sslEnabled) {
                    RouterOsTls.socketFactory(
                        context, native.host, port,
                        tlsConfirmer(generation) { sessionGuard.isConnecting(generation) }
                    )
                } else {
                    null
                },
            )
            api = created
            pendingApi = created
            val (loginSuccess, loginMsg) = created.login(native.username, native.password)
            if (!sessionGuard.isConnecting(generation)) {
                // Cancelled/disconnected while login was blocking: close this
                // attempt's socket and publish nothing.
                try { created.close() } catch (_: Exception) {}
                return NativeConnectResult.Cancelled
            }
            if (loginSuccess) {
                // Detect the version BEFORE publishing the connection so an
                // unsupported router never appears as briefly connected.
                val detectedVersion = detectRouterOsVersion(created, native)
                if (!sessionGuard.isConnecting(generation)) {
                    try { created.close() } catch (_: Exception) {}
                    return NativeConnectResult.Cancelled
                }

                if (!RouterOsSupport.isSupported(detectedVersion)) {
                    val message = RouterOsSupport.unsupportedMessage(detectedVersion)
                    insertActivityLog("تسجيل الدخول", "تم رفض الاتصال: $message", native.host)
                    try { created.close() } catch (_: Exception) {}
                    return NativeConnectResult.Unsupported(message)
                }

                val previousApi = synchronized(sessionPublishLock) {
                    if (!sessionGuard.publish(generation)) {
                        try { created.close() } catch (_: Exception) {}
                        return NativeConnectResult.Cancelled
                    }
                    val previous = nativeApi
                    nativeApi = created
                    if (pendingApi === created) pendingApi = null
                    routerVersion = detectedVersion
                    _routerVersionSecurityWarning.value =
                        RouterOsSupport.securityWarning(detectedVersion)
                    rosMajor = RouterOsSupport.parseVersion(detectedVersion)?.first ?: 0
                    _currentConnection.value = native
                    _isConnected.value = true
                    previous
                }
                // Reconnecting over a live session must not leak its socket.
                if (previousApi != null && previousApi !== created) closeApiAsync(previousApi)

                insertActivityLog(
                    "تسجيل الدخول",
                    "تم الاتصال بنجاح بالراوتر عبر المنفذ $port" +
                        (if (rosMajor > 0) " (RouterOS v$rosMajor)" else ""),
                    native.host
                )

                // Fetch real initial data via native commands
                fetchRealNativeData(created, native, generation)
                startRealtimeTicker(generation)
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.CONNECTION_RESULT,
                    operation = OperationTelemetry.Operation.ROUTER_CONNECT,
                    operationId = operationId,
                    outcome = OperationTelemetry.Outcome.SUCCESS,
                    transport = if (sslEnabled) OperationTelemetry.Transport.NATIVE_API_SSL else OperationTelemetry.Transport.NATIVE_API,
                    durationMs = OperationTelemetry.elapsedRealtime() - startedAt,
                    routerOsMajor = rosMajor
                )
                NativeConnectResult.Success(created)
            } else {
                // The router answered and rejected the credentials — same credentials
                // would fail on any transport, so report directly.
                try { created.close() } catch (_: Exception) {}
                if (loginMsg.contains("كلمة المرور") || loginMsg.contains("المستخدم") ||
                    loginMsg.contains("not allowed", ignoreCase = true) ||
                    loginMsg.contains("invalid", ignoreCase = true)
                ) {
                    OperationTelemetry.record(
                        event = OperationTelemetry.Event.CONNECTION_RESULT,
                        operation = OperationTelemetry.Operation.ROUTER_CONNECT,
                        operationId = operationId,
                        outcome = OperationTelemetry.Outcome.FAILURE,
                        errorClass = OperationTelemetry.ErrorClass.AUTHENTICATION,
                        transport = if (sslEnabled) OperationTelemetry.Transport.NATIVE_API_SSL else OperationTelemetry.Transport.NATIVE_API,
                        durationMs = OperationTelemetry.elapsedRealtime() - startedAt
                    )
                    NativeConnectResult.AuthError(loginMsg.ifBlank { "خطأ في اسم المستخدم أو كلمة المرور" })
                } else {
                    OperationTelemetry.record(
                        event = OperationTelemetry.Event.CONNECTION_RESULT,
                        operation = OperationTelemetry.Operation.ROUTER_CONNECT,
                        operationId = operationId,
                        outcome = OperationTelemetry.Outcome.FAILURE,
                        errorClass = OperationTelemetry.ErrorClass.UNKNOWN,
                        transport = if (sslEnabled) OperationTelemetry.Transport.NATIVE_API_SSL else OperationTelemetry.Transport.NATIVE_API,
                        durationMs = OperationTelemetry.elapsedRealtime() - startedAt
                    )
                    val base = loginMsg.ifBlank { "فشل تسجيل الدخول عبر المنفذ $port" }
                    val hint = connectionFailureHint(base, sslEnabled, port)
                    NativeConnectResult.Failure(base + if (hint.isNotBlank()) "\n\n$hint" else "")
                }
            }
        } catch (e: CancellationException) {
            try { api?.close() } catch (_: Exception) {}
            throw e
        } catch (e: Exception) {
            if (!sessionGuard.isConnecting(generation)) {
                try { api?.close() } catch (_: Exception) {}
                return NativeConnectResult.Cancelled
            }
            val errorClass = OperationTelemetry.classify(e)
            OperationTelemetry.record(
                event = OperationTelemetry.Event.CONNECTION_RESULT,
                operation = OperationTelemetry.Operation.ROUTER_CONNECT,
                operationId = operationId,
                outcome = if (errorClass == OperationTelemetry.ErrorClass.TIMEOUT) OperationTelemetry.Outcome.TIMEOUT else OperationTelemetry.Outcome.FAILURE,
                errorClass = errorClass,
                transport = if (sslEnabled) OperationTelemetry.Transport.NATIVE_API_SSL else OperationTelemetry.Transport.NATIVE_API,
                durationMs = OperationTelemetry.elapsedRealtime() - startedAt
            )
            val base = "تعذر الاتصال بـ ${native.host}:$port عبر API. ${e.message ?: ""}".trim()
            val hint = connectionFailureHint(base, sslEnabled, port)
            NativeConnectResult.Failure(base + if (hint.isNotBlank()) "\n\n$hint" else "")
        } finally {
            if (pendingApi === api) pendingApi = null
        }
    }

    /**
     * Connection test that matches the real login path.
     *
     * A TCP socket probe alone is not proof that login will work: it ignores
     * credentials, RouterOS version and SSL. When credentials are supplied we
     * therefore perform a real RouterOS API login with the same SSL setting and
     * verify the detected version, so "test succeeded" means "login will work".
     */
    fun testConnection(
        host: String,
        port: Int,
        username: String,
        password: String,
        useSsl: Boolean,
        onResult: (Boolean, String) -> Unit
    ) {
        // Single-flight, and never alongside a real connect attempt or a
        // running card batch: extra logins racing the pool only confuse
        // the result (and a test login is not a batch session).
        if (isBatchInFlight()) {
            repositoryScope.launch(AppDispatchers.main) {
                onResult(false, "دفعة كروت جارية حالياً؛ انتظر انتهاءها أو ألغها قبل اختبار الاتصال")
            }
            return
        }
        if (sessionGuard.hasConnectInFlight() || !testInFlight.compareAndSet(false, true)) {
            repositoryScope.launch(AppDispatchers.main) {
                onResult(false, "محاولة اتصال أو اختبار جارية حالياً؛ انتظر انتهاءها أو ألغها أولاً")
            }
            return
        }
        val attempt = testAttempt.incrementAndGet()
        fun deliver(ok: Boolean, message: String) {
            repositoryScope.launch(AppDispatchers.main) {
                // A cancelled/superseded test must not pop a result dialog.
                if (testAttempt.get() == attempt) onResult(ok, message)
            }
        }
        testJob = repositoryScope.launch {
            val apiPort = port
            val apiUseSsl = useSsl
            var api: MikroTikNativeApi? = null
            try {
                val socketResult = MikroTikNativeApi.testSocket(host, apiPort)
                if (!socketResult.first) {
                    deliver(false, socketResult.second)
                    return@launch
                }
                if (username.isBlank()) {
                    deliver(
                        true,
                        socketResult.second +
                            "\n\nملاحظة: هذا اختبار وصول للمنفذ فقط. أدخل اسم المستخدم وكلمة المرور ليختبر التطبيق تسجيل الدخول الفعلي وإصدار RouterOS."
                    )
                    return@launch
                }
                val created = MikroTikNativeApi(
                    host = host,
                    port = apiPort,
                    connectTimeoutMs = 12000,
                    commandTimeoutMs = 25000,
                    useSsl = apiUseSsl,
                    sslSocketFactory = if (apiUseSsl) {
                        RouterOsTls.socketFactory(
                            context, host, apiPort,
                            tlsConfirmer(attempt) {
                                testInFlight.get() && testAttempt.get() == attempt
                            }
                        )
                    } else {
                        null
                    },
                )
                api = created
                testApi = created
                val (loginOk, loginMsg) = created.login(username, password)
                if (!loginOk) {
                    val hint = connectionFailureHint(loginMsg, apiUseSsl, apiPort)
                    deliver(
                        false,
                        "فشل اختبار تسجيل الدخول الفعلي:\n$loginMsg" +
                            if (hint.isNotBlank()) "\n\n$hint" else ""
                    )
                    return@launch
                }
                val version = try {
                    created.execute("/system/resource/print").firstOrNull()?.get("version").orEmpty()
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    ""
                }
                if (!RouterOsSupport.isSupported(version)) {
                    deliver(false, RouterOsSupport.unsupportedMessage(version))
                } else {
                    deliver(
                        true,
                        "✅ تم اختبار تسجيل الدخول الفعلي بنجاح.\n\n" +
                            "الراوتر: $host:$apiPort\n" +
                            "الإصدار: ${version.trim()}\n" +
                            "التشفير: ${if (apiUseSsl) "SSL" else "بدون SSL"}\n\n" +
                            "يمكنك الآن الضغط على «تسجيل الدخول»."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val hint = connectionFailureHint(e.localizedMessage.orEmpty(), apiUseSsl, apiPort)
                deliver(
                    false,
                    "تعذر اختبار تسجيل الدخول: ${e.localizedMessage ?: "خطأ غير معروف"}" +
                        if (hint.isNotBlank()) "\n\n$hint" else ""
                )
            } finally {
                try { api?.close() } catch (_: Exception) {}
                if (testApi === api) testApi = null
                if (testAttempt.get() == attempt) {
                    testInFlight.set(false)
                    if (testJob === coroutineContext[Job]) testJob = null
                }
            }
        }
    }

    /**
     * Actionable hint for the most common transport mistakes on custom API
     * ports: testing plain TCP while login uses SSL (or the opposite), or a
     * TCP port that is not a RouterOS API service at all.
     */
    private fun connectionFailureHint(message: String, useSsl: Boolean, port: Int): String {
        val lower = message.lowercase(Locale.ROOT)
        return when {
            lower.contains("لا تطابق الشهادة") || lower.contains("الشهادة المحفوظة") ||
                lower.contains("pin") -> {
                "💡 شهادة SSL التي يرسلها الراوتر تغيّرت. إذا كنت أنت من أعاد ضبط الراوتر أو جدّد شهادته، " +
                    "افتح «خيارات متقدمة» واضغط «مسح شهادة SSL المحفوظة» ثم أعد المحاولة."
            }
            lower.contains("ssl") || lower.contains("handshake") ||
                lower.contains("certificat") || lower.contains("pkix") ||
                lower.contains("trust anchor") -> {
                if (useSsl) {
                    "💡 فشل اتصال SSL. إذا كان المنفذ $port غير مشفر، أطفئ خيار «تشفير SSL» ثم أعد الاختبار."
                } else {
                    "💡 قد يتطلب المنفذ $port اتصال SSL. فعّل خيار «تشفير SSL» ثم أعد الاختبار."
                }
            }
            lower.contains("unexpected") || lower.contains("استجابة غير متوقعة") -> {
                "💡 المنفذ $port يقبل اتصال TCP لكنه لا يستجيب كخدمة RouterOS API. " +
                    "تأكد أنه المنفذ المحوَّل إلى API 8728 (أو 8729 مع SSL) وليس منفذ خدمة أخرى."
            }
            lower.contains("timed out") || lower.contains("timeout") ||
                lower.contains("eof") || lower.contains("reset") -> {
                "💡 قبل المنفذ $port اتصال TCP لكنه لم يرد كخدمة RouterOS API خلال المهلة. " +
                    "تأكد من صحة المنفذ المحوَّل إلى API، وجرّب تبديل خيار «تشفير SSL»."
            }
            else -> ""
        }
    }

    // Native data retrieval via Port 8728
    private fun fetchRealNativeData(
        api: MikroTikNativeApi,
        connection: RouterConnection,
        generation: Long,
        onComplete: ((String?) -> Unit)? = null
    ) {
        repositoryScope.launch {
            if (!sessionGuard.isActive(generation)) return@launch
            // Legacy plaintext sweep must finish before hydrating; a decrypt
            // failure aborts the fetch with a visible error (catch below)
            // instead of hydrating an empty/partial cache.
            ensureLegacySecretsReencrypted()
            hydrateCachedUsers(connection, generation)
            try {
                if (!sessionGuard.isActive(generation)) return@launch
                // 1. System Resource
                val resList = api.execute("/system/resource/print")
                val res = resList.firstOrNull() ?: emptyMap()
                val totalMem = res["total-memory"]?.toLongOrNull() ?: 0L
                val freeMem = res["free-memory"]?.toLongOrNull() ?: 0L
                val cpu = res["cpu-load"]?.toIntOrNull() ?: 0
                val uptime = res["uptime"] ?: "-"
                val version = res["version"] ?: "-"
                val board = res["board-name"] ?: "-"

                // 2. Hotspot User Profiles
                var hsProfList = confirmedRows(api, "/ip/hotspot/user/profile/print")
                if (hsProfList.isNullOrEmpty()) {
                    val fallback = confirmedRows(api, "/ip/hotspot/profile/print")
                    if (fallback != null) hsProfList = fallback
                }
                val hsProfiles = hsProfList?.map {
                    HotspotProfile(
                        name = it["name"] ?: "default",
                        sharedUsers = it["shared-users"] ?: "1",
                        rateLimit = it["rate-limit"]?.ifBlank { "unlimited" } ?: "unlimited",
                        keepaliveTimeout = it["keepalive-timeout"] ?: "2m"
                    )
                }
                if (!sessionGuard.isActive(generation)) return@launch
                if (hsProfiles != null) {
                    // Confirmed result (possibly empty): replace state+cache.
                    _hotspotProfiles.value = hsProfiles
                    cacheDao.replaceHotspotProfiles(
                        RouterIdentity.of(connection),
                        hsProfiles.map {
                        CachedHotspotProfile(
                            routerKey = RouterIdentity.of(connection),
                            name = it.name,
                            routerHost = connection.host,
                            sharedUsers = it.sharedUsers,
                            rateLimit = it.rateLimit,
                            keepaliveTimeout = it.keepaliveTimeout
                        )
                        }
                    )
                }

                // 3. Hotspot Users
                val hsUsers = confirmedRows(api, "/ip/hotspot/user/print")
                    ?.let { mapHotspotRows(it) }
                if (!sessionGuard.isActive(generation)) return@launch
                if (hsUsers != null) {
                    _hotspotUsers.value = hsUsers
                    cacheHotspotSnapshot(connection, hsUsers)
                }

                // 4. Active Hotspot
                val actList = confirmedRows(api, "/ip/hotspot/active/print")
                val activeHotspot = actList?.map {
                    HotspotActive(
                        id = it[".id"] ?: UUID.randomUUID().toString(),
                        user = it["user"] ?: "unknown",
                        address = it["address"] ?: "",
                        macAddress = it["mac-address"] ?: "",
                        uptime = it["uptime"] ?: "",
                        bytesIn = it["bytes-in"]?.toLongOrNull() ?: 0L,
                        bytesOut = it["bytes-out"]?.toLongOrNull() ?: 0L
                    )
                }
                if (!sessionGuard.isActive(generation)) return@launch
                if (activeHotspot != null) _activeHotspot.value = activeHotspot

                // 5. User Manager Profiles — always the v6 legacy menu.
                val umProfList = confirmedRows(api, "$umBase/profile/print")
                if (umProfList.isNullOrEmpty()) {
                    insertActivityLog("باقات اليوزر مانجر", api.lastError
                        ?: "الراوتر لم يرجع أي باقات — تأكد من وجود باقات في User Manager على الراوتر", connection.host)
                }
                val limitations = if (umProfList.isNullOrEmpty()) emptyMap()
                    else umReadProfileLimitations(api)

                val umProfiles = umProfList?.map { p ->
                    val name = p["name"] ?: p["name-for-users"] ?: "default"
                    val lim = limitations[name] ?: emptyMap()
                    val validity = p["validity"]?.takeIf { it.isNotBlank() } ?: ""
                    val priceVal = p["price"]?.toDoubleOrNull()?.toInt() ?: 0
                    val dlLimit = lim["download-limit"] ?: lim["transfer-limit"] ?: lim["rate-limit-rx"] ?: p["download-limit"] ?: "unlimited"
                    val upLimit = lim["uptime-limit"] ?: lim["uptime"] ?: p["uptime-limit"] ?: "unlimited"
                    UserManagerProfile(
                        name = name,
                        validity = validity,
                        price = priceVal,
                        downloadLimit = dlLimit,
                        uptimeLimit = upLimit,
                        templateName = linkedTemplateName(name),
                        sharedUsers = p["override-shared-users"]?.toIntOrNull() ?: 1
                    )
                }
                if (!sessionGuard.isActive(generation)) return@launch
                if (umProfiles != null) {
                    _userManagerProfiles.value = umProfiles
                    cacheDao.replaceUserManagerProfiles(
                        RouterIdentity.of(connection),
                        umProfiles.map {
                        CachedUserManagerProfile(
                            routerKey = RouterIdentity.of(connection),
                            name = it.name,
                            routerHost = connection.host,
                            validity = it.validity,
                            price = it.price,
                            sharedUsers = it.sharedUsers,
                            downloadLimit = it.downloadLimit,
                            uptimeLimit = it.uptimeLimit,
                            templateName = it.templateName
                        )
                        }
                    )
                }

                // 6. User Manager Users — same version-aware base selection
                val umList = confirmedRows(api, "$umBase/user/print")
                val umUsers = umList?.let { applyRouterExpiry(api, mapUserManagerRows(it)) }
                if (!sessionGuard.isActive(generation)) return@launch
                if (umUsers != null) {
                    _userManagerUsers.value = umUsers
                    cacheUserManagerSnapshot(connection, umUsers)
                }

                // 7. Interfaces
                if (!sessionGuard.isActive(generation)) return@launch
                val ifList = confirmedRows(api, "/interface/print")
                if (ifList != null) {
                    _interfaces.value = ifList.map {
                        val rx = it["rx-byte"]?.toLongOrNull() ?: 0L
                        val tx = it["tx-byte"]?.toLongOrNull() ?: 0L
                        val name = it["name"] ?: "ether1"
                        val (rs, ts) = speedFromDelta(name, rx, tx)
                        InterfaceStats(
                            name = name,
                            type = it["type"] ?: "ether",
                            rxByte = rx,
                            txByte = tx,
                            rxSpeedKbps = rs,
                            txSpeedKbps = ts,
                            running = it["running"] == "true",
                            disabled = it["disabled"] == "true"
                        )
                    }
                }

                if (!sessionGuard.isActive(generation)) return@launch
                _routerStats.value = RouterStats(
                    cpuUsage = cpu,
                    totalMemoryBytes = totalMem,
                    freeMemoryBytes = freeMem,
                    boardName = board,
                    version = version,
                    uptime = uptime,
                    activeHotspotUsers = activeHotspot?.size ?: _activeHotspot.value.size,
                    activeUserManagerUsers = umUsers?.size ?: _userManagerUsers.value.size,
                    totalInterfaces = _interfaces.value.size.coerceAtLeast(1)
                )

                // Persist stats and users to local Room database cache
                cacheDao.insertStats(
                    CachedRouterStats(
                        routerKey = RouterIdentity.of(connection),
                        routerHost = connection.host,
                        cpuUsage = cpu,
                        totalMemoryBytes = totalMem,
                        freeMemoryBytes = freeMem,
                        boardName = board,
                        version = version,
                        uptime = uptime,
                        activeHotspotUsers = activeHotspot?.size ?: _activeHotspot.value.size,
                        activeUserManagerUsers = umUsers?.size ?: _userManagerUsers.value.size,
                        totalInterfaces = _interfaces.value.size.coerceAtLeast(1),
                        lastSyncTime = System.currentTimeMillis()
                    )
                )

                onComplete?.let { callback -> deliverIfCurrent(generation) { callback(null) } }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.SYNC_RESULT,
                    operation = OperationTelemetry.Operation.ROUTER_DATA_SYNC,
                    outcome = OperationTelemetry.Outcome.FAILURE,
                    errorClass = OperationTelemetry.classify(e),
                    transport = OperationTelemetry.Transport.NATIVE_API,
                    minIntervalMs = 60_000
                )
                onComplete?.let { callback ->
                    val message = e.message ?: "تعذر تحديث بيانات الراوتر"
                    deliverIfCurrent(generation) { callback(message) }
                }
            }
        }
    }

    // ==========================================
    // LOCAL CARD CACHE (delta sync)
    // Synced/generated cards are persisted in Room. A later sync only writes
    // rows that are new or actually changed, and removes rows deleted on the
    // router, instead of rewriting the whole table every time.
    // ==========================================

    /**
     * Executes a read and distinguishes a confirmed empty result from a
     * failed read: returns the rows (possibly empty) only when the router
     * answered without error, and null on !trap/timeout/socket failure.
     * Callers must publish/cache a confirmed empty list (clearing stale
     * cards/profiles) but keep the old snapshot on null.
     */
    private fun confirmedRows(
        api: MikroTikNativeApi,
        command: String,
        vararg params: String
    ): List<Map<String, String>>? {
        val rows = api.execute(command, *params)
        return if (api.lastError == null) rows else null
    }

    private fun mapUserManagerRows(rows: List<Map<String, String>>): List<UserManagerUser> =
        mapUserManagerRows(rows, ::computeProfileExpired)

    private suspend fun cacheUserManagerSnapshot(
        connection: RouterConnection,
        users: List<UserManagerUser>
    ) {
        val routerKey = RouterIdentity.of(connection)
        if (users.isEmpty()) {
            // Confirmed empty on the router: stale cached cards must go.
            cacheDao.clearUserManagerUsers(routerKey)
            return
        }
        // A CardSecretCryptoException here (undecryptable cached row) must
        // propagate to the caller's error path: treating it as an empty
        // cache would re-insert everything and silently lose the failure.
        val cached = cacheDao.getUserManagerUsers(routerKey)
        val existing = cached.associateBy { it.username }
        val rows = users.map { toCachedUserManagerUser(it, connection) }
        val changed = rows.filter { existing[it.username] != it }
        if (changed.isNotEmpty()) cacheDao.insertUserManagerUsers(changed)
        val current = rows.map { it.username }.toSet()
        val removed = existing.keys.filter { it !in current }
        // Room/SQLite caps bound variables, so delete in chunks.
        removed.chunked(400).forEach { cacheDao.deleteUserManagerUsers(routerKey, it) }
    }

    private suspend fun cacheHotspotSnapshot(
        connection: RouterConnection,
        users: List<HotspotUser>
    ) {
        val routerKey = RouterIdentity.of(connection)
        if (users.isEmpty()) {
            cacheDao.clearHotspotUsers(routerKey)
            return
        }
        val cached = cacheDao.getHotspotUsers(routerKey)
        val existing = cached.associateBy { it.id }
        val rows = users.map { toCachedHotspotUser(it, connection) }
        val changed = rows.filter { existing[it.id] != it }
        if (changed.isNotEmpty()) cacheDao.insertHotspotUsers(changed)
        val current = rows.map { it.id }.toSet()
        val removed = existing.keys.filter { it !in current }
        removed.chunked(400).forEach { cacheDao.deleteHotspotUsers(routerKey, it) }
    }

    private suspend fun hydrateCachedUsers(connection: RouterConnection, generation: Long) {
        val routerKey = RouterIdentity.of(connection)
        try {
            if (_userManagerUsers.value.isEmpty()) {
                val cached = cacheDao.getUserManagerUsers(routerKey)
                if (cached.isNotEmpty() && sessionGuard.isActive(generation)) {
                    _userManagerUsers.value = cached.map {
                        UserManagerUser(
                            username = it.username,
                            password = it.password.plain,
                            profile = it.profile,
                            active = it.active,
                            uptimeUsed = it.uptimeUsed,
                            downloadLimit = it.downloadLimit,
                            profileExpired = it.profileExpired
                        )
                    }
                }
            }
            if (_hotspotUsers.value.isEmpty()) {
                val cached = cacheDao.getHotspotUsers(routerKey)
                if (cached.isNotEmpty() && sessionGuard.isActive(generation)) {
                    _hotspotUsers.value = cached.map {
                        HotspotUser(
                            id = it.id,
                            name = it.name,
                            password = it.password.plain,
                            profile = it.profile,
                            limitUptime = it.limitUptime,
                            comment = it.comment,
                            disabled = it.disabled,
                            bytesOut = it.bytesOut,
                            bytesIn = it.bytesIn
                        )
                    }
                }
            }
        } catch (e: CardSecretCryptoException) {
            // Undecryptable cache is an error to show, never an empty cache:
            // rethrow so the fetch error path reports it instead of
            // proceeding as if this router had no cached cards.
            _operationStatus.value =
                "تعذر فك تشفير كروت الراوتر المحفوظة؛ لم تُعرض بيانات ناقصة."
            throw e
        }
    }

    /**
     * Reads [command] with a `.proplist` so a weak router returns only the
     * fields the caller maps. A !trap (unknown property on this RouterOS
     * minor) falls back ONCE to the full print; a transport failure does
     * not — re-asking a struggling router would only add load, and the
     * caller must treat the state as unverified. Throws on failure.
     */
    private fun printWithProplist(
        api: MikroTikNativeApi,
        command: String,
        proplist: String,
    ): List<Map<String, String>> {
        val rows = api.execute(command, ".proplist=$proplist")
        val error = api.lastError ?: return rows
        if (!api.lastErrorWasTrap()) throw IOException(error)
        return api.executeStrict(command)
    }

    /** Fresh UM user rows (only mapped fields) or throws. */
    private fun fetchUmUserRowsFresh(api: MikroTikNativeApi): List<Map<String, String>> =
        printWithProplist(
            api, "$umBase/user/print",
            ".id,username,password,actual-profile,disabled,uptime-used,comment",
        )

    /**
     * Fresh UM profiles INCLUDING price, with limitation fields merged the
     * same way syncDatabase maps them, or throws. Generation must price
     * and validate the profile from this read, never from a stale list.
     */
    private fun fetchUmProfilesFresh(api: MikroTikNativeApi): List<UserManagerProfile> {
        val rows = printWithProplist(
            api, "$umBase/profile/print",
            ".id,name,name-for-users,price,validity,starts-at,override-shared-users",
        )
        val limitations = if (rows.isEmpty()) emptyMap()
            else umReadProfileLimitations(api)
        return rows.map { profile ->
            val name = profile["name"] ?: profile["name-for-users"] ?: "default"
            val lim = limitations[name] ?: emptyMap()
            UserManagerProfile(
                name = name,
                validity = profile["validity"]?.takeIf { it.isNotBlank() } ?: "",
                price = profile["price"]?.toDoubleOrNull()?.toInt() ?: 0,
                downloadLimit = lim["download-limit"] ?: lim["transfer-limit"]
                    ?: lim["rate-limit-rx"] ?: profile["download-limit"] ?: "unlimited",
                uptimeLimit = lim["uptime-limit"] ?: lim["uptime"]
                    ?: profile["uptime-limit"] ?: "unlimited",
                templateName = linkedTemplateName(name),
                sharedUsers = profile["override-shared-users"]?.toIntOrNull() ?: 1,
            )
        }
    }

    /** Persists a fresh profile snapshot (state + Room cache). */
    private suspend fun publishUmProfiles(
        connection: RouterConnection,
        profiles: List<UserManagerProfile>,
    ) {
        _userManagerProfiles.value = profiles
        cacheDao.replaceUserManagerProfiles(
            RouterIdentity.of(connection),
            profiles.map {
                CachedUserManagerProfile(
                    routerKey = RouterIdentity.of(connection),
                    name = it.name,
                    routerHost = connection.host,
                    validity = it.validity,
                    price = it.price,
                    sharedUsers = it.sharedUsers,
                    downloadLimit = it.downloadLimit,
                    uptimeLimit = it.uptimeLimit,
                    templateName = it.templateName,
                )
            },
        )
    }

    /** Fast sync used right before bulk generation/import and credential
     *  edits: fresh users AND (for UM) profiles+price, delta Room writes,
     *  no full-database delays. A failed read stops the caller outright —
     *  generating or validating against stale data burns names on
     *  predictable duplicates and prices batches from an old price. */
    fun syncVoucherCards(useUserManager: Boolean, onComplete: () -> Unit, onError: (String) -> Unit) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            val connection = capturedConnection
            if (api == null || connection == null) {
                deliverIfCurrent(generation) { onError("اتصل بالراوتر أولاً") }
                return@launchSessionBound
            }
            try {
                if (useUserManager) {
                    // Users and profiles+price from the SAME fresh read:
                    // the caller validates the chosen profile and prices
                    // the batch from these values, not a stale snapshot.
                    val users = mapUserManagerRows(fetchUmUserRowsFresh(api))
                    val profiles = fetchUmProfilesFresh(api)
                    requireCurrent(generation)
                    // Confirmed empty clears stale cards from state and cache.
                    _userManagerUsers.value = users
                    cacheUserManagerSnapshot(connection, users)
                    requireCurrent(generation)
                    publishUmProfiles(connection, profiles)
                } else {
                    val rows = printWithProplist(
                        api, "/ip/hotspot/user/print",
                        ".id,name,password,profile,comment,disabled,bytes-in,bytes-out",
                    )
                    val users = mapHotspotRows(rows)
                    requireCurrent(generation)
                    _hotspotUsers.value = users
                    cacheHotspotSnapshot(connection, users)
                }
                deliverIfCurrent(generation) { onComplete() }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                deliverIfCurrent(generation) { onError(e.message ?: "تعذرت مزامنة كروت الراوتر") }
            }
        }
    }

    // ==========================================
    // OPERATIONS CENTER: SYNC + HEALTH + LOCAL MAINTENANCE
    // Sequential reads on the one authenticated session. This is the safe
    // weak-router adaptation of a full/partial sync dashboard: no parallel
    // sessions, no cloud protocol, and a section that was not read can
    // never turn the whole run into a claimed success.
    // ==========================================

    private val _operationsSyncState = MutableStateFlow(OperationsSyncState())
    val operationsSyncState: StateFlow<OperationsSyncState> =
        _operationsSyncState.asStateFlow()

    private val _routerHealth = MutableStateFlow<RouterHealthSnapshot?>(null)
    val routerHealth: StateFlow<RouterHealthSnapshot?> = _routerHealth.asStateFlow()

    private val operationsSyncInFlight = AtomicBoolean(false)

    @Volatile
    private var operationsSyncJob: Job? = null

    @Volatile
    private var operationsSyncCancelRequested = false

    private class OperationsSectionException(
        message: String,
        val transportFailure: Boolean,
    ) : Exception(message)

    private fun operationsPrefs() =
        context.getSharedPreferences("operations_center", Context.MODE_PRIVATE)

    /**
     * Print-template link for a profile: single source of truth is
     * card_templates_prefs `"<profile>_template"` (what printing
     * actually reads). Profile read-back used to force
     * templateName = profile name, claiming a link that may not exist
     * and hiding the real one; now the field mirrors the prefs link,
     * or blank when unlinked/stale.
     */
    private fun linkedTemplateName(profileName: String): String {
        if (profileName.isBlank()) return ""
        val prefs = context.getSharedPreferences(
            "card_templates_prefs", Context.MODE_PRIVATE
        )
        val linked = prefs.getString("${profileName}_template", "")
            ?.trim().orEmpty()
        if (linked.isEmpty()) return ""
        val templates = prefs.getStringSet("all_templates_set", null).orEmpty()
        return if (linked in templates) linked else ""
    }

    /**
     * Persists the operator's template choice from the profile dialog
     * into the same prefs link printing reads (previously it lived
     * only in the in-memory object and never affected printing).
     * Returns the effective link: blank when cleared or when the typed
     * name is not a saved template. Profile rename moves the key.
     */
    private fun persistTemplateLink(
        profileName: String,
        templateName: String,
        oldProfileName: String? = null,
    ): String {
        val prefs = context.getSharedPreferences(
            "card_templates_prefs", Context.MODE_PRIVATE
        )
        val templates = prefs.getStringSet("all_templates_set", null).orEmpty()
        val effective = templateName.trim().takeIf { it in templates } ?: ""
        val editor = prefs.edit()
        if (oldProfileName != null && oldProfileName != profileName) {
            editor.remove("${oldProfileName}_template")
        }
        if (effective.isEmpty()) {
            editor.remove("${profileName}_template")
        } else {
            editor.putString("${profileName}_template", effective)
        }
        editor.apply()
        return effective
    }

    private fun operationsRouterPrefsKey(routerKey: String, suffix: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(routerKey.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        return "$suffix:$digest"
    }

    fun lastOperationsSyncAt(connection: RouterConnection?): Long {
        if (connection == null) return 0L
        val routerKey = runCatching { RouterIdentity.of(connection) }.getOrNull()
            ?: return 0L
        return operationsPrefs().getLong(
            operationsRouterPrefsKey(routerKey, "last_sync_success"), 0L,
        )
    }

    fun isOperationsSyncRunning(): Boolean = operationsSyncInFlight.get()

    /**
     * Cooperative cancel: the blocking read already on the socket settles,
     * then no further section starts and nothing else is published. Reads
     * are never interrupted mid-sentence on a weak router.
     */
    fun cancelOperationsSync(): Boolean {
        if (!operationsSyncInFlight.get()) return false
        operationsSyncCancelRequested = true
        return true
    }

    private fun confirmedOperationsRows(
        api: MikroTikNativeApi,
        command: String,
        vararg params: String,
    ): List<Map<String, String>> {
        val rows = confirmedRows(api, command, *params)
            ?: throw OperationsSectionException(
                api.lastError ?: "لم يُرجع الراوتر نتيجة مؤكدة لـ$command",
                transportFailure = !api.lastErrorWasTrap(),
            )
        return rows
    }

    private fun operationsTransportFailure(api: MikroTikNativeApi, e: Exception): Boolean =
        e is OperationsSectionException && e.transportFailure ||
            e is IOException && !api.lastErrorWasTrap()

    /**
     * Full or partial sync. Sections run one at a time on the captured
     * session; a transport failure stops the run (protecting a struggling
     * router), while a section-level !trap is recorded and later sections
     * still get their chance. Local batches are only compared, never
     * rewritten, so sync cannot duplicate or resurrect cards.
     */
    fun syncOperations(
        scope: SyncScope,
        onComplete: (OperationsSyncState) -> Unit = {},
    ) {
        val session = captureSession()
        val connection = _currentConnection.value
        if (session == null || connection == null) {
            val failed = OperationsSyncState(
                scope = scope,
                outcome = SyncOutcome.FAILED,
                finishedAtEpochMs = System.currentTimeMillis(),
                lastSuccessAtEpochMs = lastOperationsSyncAt(connection),
                messageAr = "غير متصل بالراوتر؛ لم تبدأ المزامنة",
            )
            _operationsSyncState.value = failed
            repositoryScope.launch(AppDispatchers.main) { onComplete(failed) }
            return
        }
        if (isBatchInFlight() || isCredentialInFlight()) {
            val failed = _operationsSyncState.value.copy(
                scope = scope,
                outcome = SyncOutcome.FAILED,
                finishedAtEpochMs = System.currentTimeMillis(),
                messageAr = "عملية كروت جارية حالياً؛ انتظر انتهاءها قبل المزامنة",
            )
            _operationsSyncState.value = failed
            repositoryScope.launch(AppDispatchers.main) { onComplete(failed) }
            return
        }
        // Reset BEFORE claiming the run: a cancel pressed after the CAS
        // must survive, and one pressed while idle must not poison the
        // next run.
        operationsSyncCancelRequested = false
        if (!operationsSyncInFlight.compareAndSet(false, true)) {
            repositoryScope.launch(AppDispatchers.main) {
                onComplete(_operationsSyncState.value)
            }
            return
        }
        val (generation, api) = session
        val routerKey = runCatching { RouterIdentity.of(connection) }.getOrNull()
        if (routerKey == null) {
            operationsSyncInFlight.set(false)
            val failed = OperationsSyncState(
                scope = scope, outcome = SyncOutcome.FAILED,
                finishedAtEpochMs = System.currentTimeMillis(),
                messageAr = "هوية الراوتر غير صالحة؛ لم تبدأ المزامنة",
            )
            _operationsSyncState.value = failed
            repositoryScope.launch(AppDispatchers.main) { onComplete(failed) }
            return
        }
        val startedAt = System.currentTimeMillis()
        val previousLastSuccess = lastOperationsSyncAt(connection)
        _operationsSyncState.value = OperationsSyncState(
            scope = scope,
            outcome = SyncOutcome.RUNNING,
            startedAtEpochMs = startedAt,
            lastSuccessAtEpochMs = previousLastSuccess,
            messageAr = "جارية ${scope.labelAr} بجلسة واحدة…",
        )
        operationsSyncJob = launchSessionBound(generation) {
            val results = mutableListOf<SyncSectionResult>()
            var conflicts: List<SyncConflict> = emptyList()
            var cancelled = false
            try {
                for (section in SyncPlan.sections(scope)) {
                    if (operationsSyncCancelRequested || !isActive) {
                        cancelled = true
                        break
                    }
                    requireCurrent(generation)
                    _operationsSyncState.value = _operationsSyncState.value.copy(
                        currentSection = section,
                        results = results.toList(),
                        messageAr = "جارٍ قراءة ${section.labelAr}…",
                    )
                    try {
                        val count = when (section) {
                            SyncSection.UM_PROFILES -> {
                                val profiles = fetchUmProfilesFresh(api)
                                requireCurrent(generation)
                                publishUmProfiles(connection, profiles)
                                profiles.size
                            }
                            SyncSection.UM_CARDS -> {
                                val users = applyRouterExpiry(
                                    api, mapUserManagerRows(fetchUmUserRowsFresh(api)),
                                )
                                requireCurrent(generation)
                                _userManagerUsers.value = users
                                cacheUserManagerSnapshot(connection, users)
                                users.size
                            }
                            SyncSection.HOTSPOT_PROFILES -> {
                                var rows = confirmedRows(api, "/ip/hotspot/user/profile/print")
                                if (rows.isNullOrEmpty()) {
                                    val fallback = confirmedRows(api, "/ip/hotspot/profile/print")
                                    if (fallback != null) rows = fallback
                                }
                                val confirmed = rows ?: throw OperationsSectionException(
                                    api.lastError ?: "تعذرت قراءة باقات Hotspot",
                                    transportFailure = !api.lastErrorWasTrap(),
                                )
                                val profiles = confirmed.map {
                                    HotspotProfile(
                                        name = it["name"] ?: "default",
                                        sharedUsers = it["shared-users"] ?: "1",
                                        rateLimit = it["rate-limit"]?.ifBlank { "unlimited" } ?: "unlimited",
                                        keepaliveTimeout = it["keepalive-timeout"] ?: "2m",
                                    )
                                }
                                requireCurrent(generation)
                                _hotspotProfiles.value = profiles
                                cacheDao.replaceHotspotProfiles(
                                    routerKey,
                                    profiles.map {
                                        CachedHotspotProfile(
                                            routerKey = routerKey, name = it.name,
                                            routerHost = connection.host,
                                            sharedUsers = it.sharedUsers,
                                            rateLimit = it.rateLimit,
                                            keepaliveTimeout = it.keepaliveTimeout,
                                        )
                                    },
                                )
                                profiles.size
                            }
                            SyncSection.HOTSPOT_CARDS -> {
                                val rows = printWithProplist(
                                    api, "/ip/hotspot/user/print",
                                    ".id,name,password,profile,comment,disabled,bytes-in,bytes-out",
                                )
                                val users = mapHotspotRows(rows)
                                requireCurrent(generation)
                                _hotspotUsers.value = users
                                cacheHotspotSnapshot(connection, users)
                                users.size
                            }
                            SyncSection.ACTIVE_SESSIONS -> {
                                val hotspotRows = confirmedOperationsRows(
                                    api, "/ip/hotspot/active/print",
                                    ".proplist=.id,user,address,mac-address,uptime,bytes-in,bytes-out",
                                )
                                val active = hotspotRows.map {
                                    HotspotActive(
                                        id = it[".id"] ?: UUID.randomUUID().toString(),
                                        user = it["user"] ?: "unknown",
                                        address = it["address"] ?: "",
                                        macAddress = it["mac-address"] ?: "",
                                        uptime = it["uptime"] ?: "",
                                        bytesIn = it["bytes-in"]?.toLongOrNull() ?: 0L,
                                        bytesOut = it["bytes-out"]?.toLongOrNull() ?: 0L,
                                    )
                                }
                                // UM sessions are counted read-only; a trap on
                                // this optional menu must not erase the
                                // confirmed Hotspot sessions above.
                                val umCount = runCatching {
                                    api.executeStrict(
                                        "$umBase/session/print",
                                        ".proplist=.id,user,address,uptime",
                                    ).size
                                }.getOrElse { e ->
                                    if (!api.lastErrorWasTrap()) throw e
                                    0
                                }
                                requireCurrent(generation)
                                _activeHotspot.value = active
                                active.size + umCount
                            }
                            SyncSection.SYSTEM -> {
                                val resource = confirmedOperationsRows(
                                    api, "/system/resource/print",
                                ).firstOrNull() ?: throw OperationsSectionException(
                                    "لم يُرجع الراوتر بيانات الموارد", false,
                                )
                                val interfaces = confirmedOperationsRows(
                                    api, "/interface/print",
                                    ".proplist=.id,name,type,rx-byte,tx-byte,running,disabled",
                                ).map {
                                    val rx = it["rx-byte"]?.toLongOrNull() ?: 0L
                                    val tx = it["tx-byte"]?.toLongOrNull() ?: 0L
                                    val name = it["name"] ?: "ether1"
                                    val (rxSpeed, txSpeed) = speedFromDelta(name, rx, tx)
                                    InterfaceStats(
                                        name = name, type = it["type"] ?: "ether",
                                        rxByte = rx, txByte = tx,
                                        rxSpeedKbps = rxSpeed, txSpeedKbps = txSpeed,
                                        running = it["running"] == "true",
                                        disabled = it["disabled"] == "true",
                                    )
                                }
                                requireCurrent(generation)
                                _interfaces.value = interfaces
                                val totalMem = resource["total-memory"]?.toLongOrNull() ?: 0L
                                val freeMem = resource["free-memory"]?.toLongOrNull() ?: 0L
                                _routerStats.value = RouterStats(
                                    cpuUsage = resource["cpu-load"]?.toIntOrNull() ?: 0,
                                    totalMemoryBytes = totalMem,
                                    freeMemoryBytes = freeMem,
                                    boardName = resource["board-name"] ?: "-",
                                    version = resource["version"] ?: "-",
                                    uptime = resource["uptime"] ?: "-",
                                    activeHotspotUsers = _activeHotspot.value.size,
                                    activeUserManagerUsers =
                                        _userManagerUsers.value.count { it.active },
                                    totalInterfaces = interfaces.size.coerceAtLeast(1),
                                )
                                cacheDao.insertStats(
                                    CachedRouterStats(
                                        routerKey = routerKey, routerHost = connection.host,
                                        cpuUsage = resource["cpu-load"]?.toIntOrNull() ?: 0,
                                        totalMemoryBytes = totalMem,
                                        freeMemoryBytes = freeMem,
                                        boardName = resource["board-name"] ?: "-",
                                        version = resource["version"] ?: "-",
                                        uptime = resource["uptime"] ?: "-",
                                        activeHotspotUsers = _activeHotspot.value.size,
                                        activeUserManagerUsers =
                                            _userManagerUsers.value.count { it.active },
                                        totalInterfaces = interfaces.size.coerceAtLeast(1),
                                        lastSyncTime = System.currentTimeMillis(),
                                    ),
                                )
                                interfaces.size
                            }
                            SyncSection.LOCAL_BATCHES -> {
                                val dao = generatedBatchDao
                                    ?: throw OperationsSectionException(
                                        "سجل الدفعات المحلي غير متاح", false,
                                    )
                                val batches = dao.getForRouter(routerKey).first()
                                val localCards = batches.flatMap { batch ->
                                    batch.toCards().map { card ->
                                        LocalBatchCard(batch.batchId, card.username, card.profile)
                                    }
                                }
                                val stale = credentialStaleDao?.observeAll()?.first()
                                    ?.map { it.batchId }?.toSet().orEmpty()
                                conflicts = SyncConflicts.detect(
                                    localCards = localCards,
                                    routerProfilesByUsername = _userManagerUsers.value
                                        .associate { it.username to it.profile },
                                    staleBatchIds = stale,
                                )
                                batches.size
                            }
                        }
                        requireCurrent(generation)
                        results += SyncSectionResult(section, true, count)
                    } catch (e: CancellationException) {
                        cancelled = true
                        break
                    } catch (e: StaleSessionException) {
                        throw e
                    } catch (e: Exception) {
                        results += SyncSectionResult(
                            section, false,
                            message = e.message ?: "تعذرت قراءة ${section.labelAr}",
                        )
                        // A struggling transport gets no more sections;
                        // a section trap does not block the rest.
                        if (operationsTransportFailure(api, e)) break
                    }
                    _operationsSyncState.value = _operationsSyncState.value.copy(
                        results = results.toList(),
                        conflicts = conflicts,
                    )
                }
            } catch (_: StaleSessionException) {
                // Logout/re-login owns the state now; publish nothing.
                operationsSyncInFlight.set(false)
                return@launchSessionBound
            } finally {
                operationsSyncInFlight.set(false)
                if (operationsSyncJob === coroutineContext[Job]) operationsSyncJob = null
            }
            if (!sessionGuard.isActive(generation)) return@launchSessionBound
            val total = SyncPlan.sections(scope).size
            val outcome = SyncPlan.outcome(
                completed = results.count { it.success },
                failed = results.count { !it.success },
                total = total,
                cancelled = cancelled || operationsSyncCancelRequested,
            )
            val finishedAt = System.currentTimeMillis()
            // Card-freshness timestamp only moves when cards were read;
            // a sessions/system-only sync must not clear the stale badge
            // that guards expired-card deletion.
            val lastSuccess = if (
                outcome == SyncOutcome.SUCCESS &&
                (scope == SyncScope.FULL || scope == SyncScope.CARDS)
            ) {
                operationsPrefs().edit()
                    .putLong(
                        operationsRouterPrefsKey(routerKey, "last_sync_success"),
                        finishedAt,
                    )
                    .putString(
                        operationsRouterPrefsKey(routerKey, "last_sync_scope"),
                        scope.name,
                    )
                    .apply()
                finishedAt
            } else {
                previousLastSuccess
            }
            val finalState = OperationsSyncState(
                scope = scope,
                outcome = outcome,
                currentSection = null,
                results = results.toList(),
                conflicts = conflicts,
                startedAtEpochMs = startedAt,
                finishedAtEpochMs = finishedAt,
                lastSuccessAtEpochMs = lastSuccess,
                messageAr = when (outcome) {
                    SyncOutcome.SUCCESS ->
                        "اكتملت ${scope.labelAr}: ${results.sumOf { it.count }} عنصراً، " +
                            "و${conflicts.size} تعارض للمراجعة"
                    SyncOutcome.PARTIAL ->
                        "اكتملت المزامنة جزئياً: نجح ${results.count { it.success }} " +
                            "من $total أقسام؛ لم تُعلن ناجحة كاملة"
                    SyncOutcome.CANCELLED ->
                        "أُلغيت المزامنة بعد ${results.size} من $total أقسام"
                    else -> "فشلت المزامنة؛ بقيت البيانات السابقة كما هي"
                },
            )
            _operationsSyncState.value = finalState
            insertActivityLog(
                "مزامنة العمليات",
                "${scope.labelAr}: ${outcome.labelAr}، أقسام ناجحة " +
                    "${results.count { it.success }}/$total، تعارضات ${conflicts.size}",
                connection.host,
            )
            deliverIfCurrent(generation) { onComplete(finalState) }
        }
    }

    /**
     * Read-only router health check on the captured session: resources,
     * storage, connection-tracking table, optional temperature and backup
     * count. Optional menus that trap are reported as unread, never as
     * healthy zeroes.
     */
    fun fetchRouterHealth(
        onSuccess: (RouterHealthSnapshot) -> Unit,
        onError: (String) -> Unit,
    ) {
        val session = captureSession()
        val connection = _currentConnection.value
        if (session == null || connection == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
            return
        }
        val (generation, api) = session
        launchSessionBound(generation) {
            try {
                val resource = confirmedOperationsRows(
                    api, "/system/resource/print",
                ).firstOrNull() ?: throw IOException("لم يُرجع الراوتر بيانات الموارد")
                val totalMem = resource["total-memory"]?.toLongOrNull() ?: 0L
                val freeMem = resource["free-memory"]?.toLongOrNull() ?: 0L
                val totalStorage = resource["total-hdd-space"]?.toLongOrNull() ?: 0L
                val freeStorage = resource["free-hdd-space"]?.toLongOrNull() ?: 0L

                var connectionEntries: Long? = null
                var connectionMax: Long? = null
                runCatching {
                    val tracking = api.executeStrict(
                        "/ip/firewall/connection/tracking/print",
                        ".proplist=enabled,max-entries,total-entries",
                    ).firstOrNull()
                    connectionEntries = tracking?.get("total-entries")?.toLongOrNull()
                    connectionMax = tracking?.get("max-entries")?.toLongOrNull()
                }.onFailure { e ->
                    if (!api.lastErrorWasTrap()) throw e
                }
                if (connectionEntries == null) {
                    // Older v6 minors may not expose total-entries; counting
                    // the table itself is exact but heavier, so it is only
                    // a fallback and still one sequential read.
                    runCatching {
                        connectionEntries = api.executeStrict(
                            "/ip/firewall/connection/print", ".proplist=.id",
                        ).size.toLong()
                    }.onFailure { e ->
                        if (!api.lastErrorWasTrap()) throw e
                    }
                }

                var temperature: Double? = null
                runCatching {
                    val healthRows = api.executeStrict("/system/health/print")
                    temperature = healthRows.firstNotNullOfOrNull { row ->
                        row["temperature"]?.toDoubleOrNull()
                            ?: row["value"]?.toDoubleOrNull()?.takeIf {
                                row["name"]?.contains("temperature", true) == true
                            }
                    }
                }.onFailure { e ->
                    if (!api.lastErrorWasTrap()) throw e
                }

                var backupCount: Int? = null
                runCatching {
                    backupCount = api.executeStrict(
                        "/file/print", ".proplist=name",
                    ).count { (it["name"] ?: "").endsWith(".backup") }
                }.onFailure { e ->
                    if (!api.lastErrorWasTrap()) throw e
                }

                val pending = (batchJournalDao?.incomplete()?.first()?.size ?: 0) +
                    (cardOutboxDao?.pending()?.first()?.size ?: 0) +
                    (credentialJournalDao?.incomplete()?.first()?.size ?: 0)
                val input = RouterHealthInput(
                    cpuPercent = resource["cpu-load"]?.toIntOrNull(),
                    memoryUsedPercent = RouterHealthPolicy.usedPercent(totalMem, freeMem),
                    storageUsedPercent =
                        RouterHealthPolicy.usedPercent(totalStorage, freeStorage),
                    connectionTablePercent = if (
                        connectionEntries != null && connectionMax != null
                    ) {
                        RouterHealthPolicy.ratioPercent(connectionEntries, connectionMax)
                    } else null,
                    temperatureCelsius = temperature,
                    expiredCards = _userManagerUsers.value.count { it.isConfirmedExpired },
                    pendingOperations = pending,
                    backupCount = backupCount,
                )
                requireCurrent(generation)
                val snapshot = RouterHealthSnapshot(
                    input = input,
                    health = RouterHealthPolicy.assess(input),
                    checkedAtEpochMs = System.currentTimeMillis(),
                    boardName = resource["board-name"] ?: "",
                    version = resource["version"] ?: "",
                    uptime = resource["uptime"] ?: "",
                    totalMemoryBytes = totalMem,
                    freeMemoryBytes = freeMem,
                    totalStorageBytes = totalStorage,
                    freeStorageBytes = freeStorage,
                    connectionEntries = connectionEntries,
                    connectionMaxEntries = connectionMax,
                )
                _routerHealth.value = snapshot
                insertActivityLog(
                    "فحص صحة الراوتر",
                    "الحالة: ${snapshot.health.level.labelAr}، معالج " +
                        "${input.cpuPercent?.toString() ?: "غير مقروء"}٪، جدول اتصالات " +
                        "${input.connectionTablePercent?.toString() ?: "غير مقروء"}٪",
                    connection.host,
                )
                deliverIfCurrent(generation) { onSuccess(snapshot) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: StaleSessionException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) {
                    onError(e.message ?: "تعذر فحص صحة الراوتر")
                }
            }
        }
    }

    /**
     * Local-only maintenance: bounded activity logs, finished journals
     * past retention, and temporary credential export/preview cache.
     * Incomplete journals/outbox rows are never deleted here, and no
     * router command is sent, so this is safe to schedule in background.
     */
    suspend fun runLocalMaintenance(
        retentionDays: Int = 90,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): LocalMaintenanceResult {
        val cutoff = LocalMaintenanceSchedule.retentionCutoff(nowEpochMs, retentionDays)
        val prunedLogs = activityLogDao.pruneOlderThan(cutoff) +
            activityLogDao.pruneBeyondNewest(ActivityLogRetention.MAX_ROWS)
        val prunedJournals = batchJournalDao?.pruneFinishedBefore(cutoff) ?: 0
        val prunedCredential = credentialJournalDao?.pruneFinishedBefore(cutoff) ?: 0
        cardOutboxDao?.pruneFinishedBefore(cutoff)
        var deletedCache = 0
        listOf("exports", "previews", "voucher_export").forEach { dirName ->
            val dir = java.io.File(context.cacheDir, dirName)
            dir.listFiles()?.forEach { file ->
                if (file.isFile && file.delete()) deletedCache++
            }
        }
        val result = LocalMaintenanceResult(
            prunedLogs = prunedLogs,
            prunedFinishedJournals = prunedJournals,
            prunedCredentialJournals = prunedCredential,
            deletedCacheFiles = deletedCache,
            finishedAtEpochMs = nowEpochMs,
        )
        operationsPrefs().edit()
            .putLong("local_maintenance_last_run", nowEpochMs)
            .apply()
        return result
    }

    fun localMaintenanceLastRunAt(): Long =
        operationsPrefs().getLong("local_maintenance_last_run", 0L)

    // Synchronize Database flow matching Screenshot 5
    fun syncDatabase(
        onProgress: (current: Int, total: Int, stepName: String) -> Unit,
        onComplete: () -> Unit,
        onError: (String) -> Unit
    ) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val conn = capturedConnection
            val api: MikroTikNativeApi? = capturedApi
            // Cache rows are scoped by router identity: syncing without an
            // actual connection would write them under a blank/legacy key.
            if (api == null || conn == null || !_isConnected.value) {
                deliverIfCurrent(generation) { onError("غير متصل بالراوتر") }
                return@launchSessionBound
            }
            val host = conn.host
            try {

                // STEP 1: Sync UserManager Profiles & Users
                deliverIfCurrent(generation) { onProgress(0, 4, "جاري مزامنة باقات وكروت ومستخدمي اليوزر مانجر...") }

                if (api != null && _isConnected.value) {
                    // Fetch Profiles — v6 legacy menu only.
                    val umProfList = confirmedRows(api, "$umBase/profile/print")
                    if (umProfList.isNullOrEmpty()) {
                        insertActivityLog("باقات اليوزر مانجر", api.lastError
                            ?: "الراوتر لم يرجع أي باقات — تأكد من وجود باقات في User Manager على الراوتر",
                            capturedConnection?.host ?: "")
                    }
                    val limitations = if (umProfList.isNullOrEmpty()) emptyMap()
                        else umReadProfileLimitations(api)

                    if (umProfList != null) {
                        val umProfiles = umProfList.map { p ->
                            val name = p["name"] ?: p["name-for-users"] ?: "default"
                            val lim = limitations[name] ?: emptyMap()
                            UserManagerProfile(
                                name = name,
                                validity = p["validity"]?.takeIf { it.isNotBlank() } ?: "",
                                price = p["price"]?.toDoubleOrNull()?.toInt() ?: 0,
                                downloadLimit = lim["download-limit"] ?: lim["transfer-limit"] ?: lim["rate-limit-rx"] ?: p["download-limit"] ?: "unlimited",
                                uptimeLimit = lim["uptime-limit"] ?: lim["uptime"] ?: p["uptime-limit"] ?: "unlimited",
                                templateName = linkedTemplateName(name),
                                sharedUsers = p["override-shared-users"]?.toIntOrNull() ?: 1
                            )
                        }
                        requireCurrent(generation)
                        _userManagerProfiles.value = umProfiles
                        cacheDao.replaceUserManagerProfiles(
                            RouterIdentity.of(conn),
                            umProfiles.map {
                            CachedUserManagerProfile(
                                routerKey = RouterIdentity.of(conn),
                                name = it.name,
                                routerHost = host,
                                validity = it.validity,
                                price = it.price,
                                sharedUsers = it.sharedUsers,
                                downloadLimit = it.downloadLimit,
                                uptimeLimit = it.uptimeLimit,
                                templateName = it.templateName
                            )
                            }
                        )
                    }

                    // Fetch Users / Cards — version-aware base
                    val umList = confirmedRows(api, "$umBase/user/print")
                    if (umList != null) {
                        val umUsers = applyRouterExpiry(api, mapUserManagerRows(umList))
                        requireCurrent(generation)
                        _userManagerUsers.value = umUsers
                        cacheUserManagerSnapshot(conn, umUsers)
                    }
                }

                // STEP 2: Sync Hotspot Profiles & Users
                deliverIfCurrent(generation) { onProgress(1, 4, "جاري مزامنة باقات وكروت ومستخدمي الهوتسبوت...") }

                if (api != null && _isConnected.value) {
                    var hsProfList = confirmedRows(api, "/ip/hotspot/user/profile/print")
                    if (hsProfList.isNullOrEmpty()) {
                        val fallback = confirmedRows(api, "/ip/hotspot/profile/print")
                        if (fallback != null) hsProfList = fallback
                    }
                    if (hsProfList != null) {
                        val hsProfiles = hsProfList.map {
                            HotspotProfile(
                                name = it["name"] ?: "default",
                                sharedUsers = it["shared-users"] ?: "1",
                                rateLimit = it["rate-limit"]?.ifBlank { "unlimited" } ?: "unlimited",
                                keepaliveTimeout = it["keepalive-timeout"] ?: "2m"
                            )
                        }
                        requireCurrent(generation)
                        _hotspotProfiles.value = hsProfiles
                        cacheDao.replaceHotspotProfiles(
                            RouterIdentity.of(conn),
                            hsProfiles.map {
                            CachedHotspotProfile(
                                routerKey = RouterIdentity.of(conn),
                                name = it.name,
                                routerHost = host,
                                sharedUsers = it.sharedUsers,
                                rateLimit = it.rateLimit,
                                keepaliveTimeout = it.keepaliveTimeout
                            )
                            }
                        )
                    }

                    val hsRows = confirmedRows(api, "/ip/hotspot/user/print")
                    if (hsRows != null) {
                        val hsUsers = mapHotspotRows(hsRows)
                        requireCurrent(generation)
                        _hotspotUsers.value = hsUsers
                        cacheHotspotSnapshot(conn, hsUsers)
                    }

                    val actList = confirmedRows(api, "/ip/hotspot/active/print")
                    if (actList != null) {
                        requireCurrent(generation)
                        _activeHotspot.value = actList.map {
                            HotspotActive(
                                id = it[".id"] ?: UUID.randomUUID().toString(),
                                user = it["user"] ?: "unknown",
                                address = it["address"] ?: "",
                                macAddress = it["mac-address"] ?: "",
                                uptime = it["uptime"] ?: "",
                                bytesIn = it["bytes-in"]?.toLongOrNull() ?: 0L,
                                bytesOut = it["bytes-out"]?.toLongOrNull() ?: 0L
                            )
                        }
                    }
                }

                // STEP 3: Sync Router System Resources & Interfaces
                deliverIfCurrent(generation) { onProgress(2, 4, "جاري مزامنة موارد النظام والواجهات...") }

                if (api != null && _isConnected.value) {
                    val ifList = confirmedRows(api, "/interface/print")
                    if (ifList != null) {
                        requireCurrent(generation)
                        _interfaces.value = ifList.map {
                            val rx = it["rx-byte"]?.toLongOrNull() ?: 0L
                            val tx = it["tx-byte"]?.toLongOrNull() ?: 0L
                            val name = it["name"] ?: "ether1"
                            val (rs, ts) = speedFromDelta(name, rx, tx)
                            InterfaceStats(
                                name = name,
                                type = it["type"] ?: "ether",
                                rxByte = rx,
                                txByte = tx,
                                rxSpeedKbps = rs,
                                txSpeedKbps = ts,
                                running = it["running"] == "true",
                                disabled = it["disabled"] == "true"
                            )
                        }
                    }

                    val res = api.execute("/system/resource/print").firstOrNull()
                    if (res != null) {
                        val freeMem = (res["free-memory"]?.toLongOrNull() ?: 0L)
                        val totalMem = (res["total-memory"]?.toLongOrNull() ?: 0L)
                        val cpu = res["cpu-load"]?.toIntOrNull() ?: 0
                        val board = res["board-name"] ?: "-"
                        val ver = res["version"] ?: "-"
                        val up = res["uptime"] ?: "-"

                        requireCurrent(generation)
                        _routerStats.value = RouterStats(
                            cpuUsage = cpu,
                            totalMemoryBytes = totalMem,
                            freeMemoryBytes = freeMem,
                            boardName = board,
                            version = ver,
                            uptime = up,
                            activeHotspotUsers = _activeHotspot.value.size,
                            activeUserManagerUsers = _userManagerUsers.value.count { it.active },
                            totalInterfaces = _interfaces.value.size.coerceAtLeast(1)
                        )

                        cacheDao.insertStats(
                            CachedRouterStats(
                                routerKey = RouterIdentity.of(conn),
                                routerHost = host,
                                cpuUsage = cpu,
                                totalMemoryBytes = totalMem,
                                freeMemoryBytes = freeMem,
                                boardName = board,
                                version = ver,
                                uptime = up,
                                activeHotspotUsers = _activeHotspot.value.size,
                                activeUserManagerUsers = _userManagerUsers.value.count { it.active },
                                totalInterfaces = _interfaces.value.size.coerceAtLeast(1),
                                lastSyncTime = System.currentTimeMillis()
                            )
                        )
                    }
                }

                // STEP 4: Local Cache Finalization
                deliverIfCurrent(generation) { onProgress(3, 4, "جاري حفظ وتثبيت كافة البيانات محلياً...") }

                insertActivityLog("مزامنة قاعدة البيانات", "تمت مزامنة بيانات الراوتر والهوتسبوت واليوزر مانجر محلياً بنجاح", host)
                deliverIfCurrent(generation) {
                    onProgress(4, 4, "اكتملت المزامنة بنجاح تام!")
                    onComplete()
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                deliverIfCurrent(generation) { onError("خطأ أثناء المزامنة: ${e.localizedMessage}") }
            }
        }
    }

    /**
     * Logs out synchronously from the caller's point of view: the session
     * generation is invalidated and all router-scoped state is cleared
     * before this returns, so a login started immediately afterwards can
     * never be closed or overwritten by this logout. The physical socket
     * close runs on IO because MikroTikNativeApi.close() may wait for a
     * blocking command holding the socket lock; it closes only the captured
     * (old) socket object.
     *
     * When [expectedGeneration] is given and no longer matches, this is a
     * stale logout for an older session and does nothing.
     */
    fun disconnect(expectedGeneration: Long? = null): Boolean {
        // Atomic with publish/capture: invalidate, take exactly this
        // session's sockets and clear router state in one step, so a
        // reconnect publishing during the teardown below can never
        // have its socket taken or its state cleared by this logout.
        val capturedSockets = synchronized(sessionPublishLock) {
            if (sessionGuard.invalidate(expectedGeneration) == null &&
                expectedGeneration != null
            ) {
                return false
            }
            val api = nativeApi
            nativeApi = null
            val pending = pendingApi
            pendingApi = null
            cachedCustomer = null
            rosMajor = 0
            routerVersion = ""
            _routerVersionSecurityWarning.value = null
            _isConnected.value = false
            lastIfaceCounters.clear()
            _currentConnection.value = null
            _routerStats.value = null
            _hotspotUsers.value = emptyList()
            _activeHotspot.value = emptyList()
            _hotspotProfiles.value = emptyList()
            _userManagerUsers.value = emptyList()
            _userManagerProfiles.value = emptyList()
            _interfaces.value = emptyList()
            _neighbors.value = null
            _neighborsUpdatedAtEpochMs.value = 0L
            _cloudInfo.value = MikroTikCloudInfo()
            _cloudBackups.value = emptyList()
            api to pending
        }
        val (api, pending) = capturedSockets
        // A running batch belongs to this session: cancelling it aborts
        // every pool socket; its journal stays IN_PROGRESS for resume and
        // its callback is dropped by the invalidated generation.
        outboxCancelledByUser = true
        activeOutboxOperationId?.let { operationId ->
            runCatching { CardOutboxScheduler.cancel(context, operationId) }
            repositoryScope.launch {
                // CAS on waiting states: a completion landing first
                // must not be overwritten back to CANCELLED, and a
                // cancellation must not be overwritten back to waiting
                // by a stale worker write (all writers are CAS now).
                try {
                    cardOutboxDao?.cancelIfWaiting(
                        operationId,
                        "ألغيتَ الاتصال؛ تبقى الدفعة قابلة للاستئناف اليدوي دون تكرار",
                        System.currentTimeMillis()
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // Best-effort bookkeeping; journal stays resumable.
                }
            }
        }
        credentialCancelRequested = true
        credentialJob?.cancel()
        operationsSyncCancelRequested = true
        _routerHealth.value = null
        cancelCardBatch()
        stopRealtimeTicker()
        rejectPendingTlsTrust()
        val job = connectJob
        connectJob = null
        job?.cancel()
        cancelTestAttempt()
        // Abort (terminal) rather than async close: any operation still
        // holding this instance fails at once and can never reconnect with
        // saved credentials after logout.
        abortApi(api)
        // A still-connecting attempt is torn down physically right now.
        if (pending !== api) abortApi(pending)
        insertActivityLog("تسجيل الخروج", "تم فصل الاتصال بالراوتر", "")
        return true
    }

    /** Cancels every in-flight/queued repositoryScope coroutine (ticker, pending
     *  fetches, etc.) and closes the socket. Call from the owning ViewModel's
     *  onCleared() — repositoryScope's SupervisorJob has no other owner, so
     *  without this it would otherwise outlive the ViewModel if one were ever
     *  recreated within the same process (e.g. tests, or a future scoping
     *  change) instead of living exactly as long as the process. */
    fun shutdown() {
        val capturedSockets = synchronized(sessionPublishLock) {
            sessionGuard.invalidate()
            val api = nativeApi
            nativeApi = null
            val pending = pendingApi
            pendingApi = null
            _isConnected.value = false
            _currentConnection.value = null
            _routerVersionSecurityWarning.value = null
            api to pending
        }
        val (api, pending) = capturedSockets
        credentialCancelRequested = true
        credentialJob?.cancel()
        cancelCardBatch()
        rejectPendingTlsTrust()
        stopRealtimeTicker()
        runCatching {
            (context.applicationContext as? Application)
                ?.unregisterActivityLifecycleCallbacks(lifecycleCallbacks)
        }
        repositoryScope.cancel()
        // Close on a daemon thread: close() may wait on the socket lock held
        // by a blocking command, and onCleared() runs on the main thread.
        if (api != null || pending != null) {
            Thread {
                try { api?.close() } catch (_: Exception) {}
                if (pending !== api) abortApi(pending)
            }.apply { isDaemon = true }.start()
        }
    }

    // Insert an audit log in local Room database
    private fun insertActivityLog(action: String, details: String, routerHost: String) {
        repositoryScope.launch {
            activityLogDao.insertLog(ActivityLog(action = action, details = details, routerHost = routerHost))
        }
    }

    /**
     * Dashboard ticker bound to one session generation and to app foreground:
     * it stops on logout, on backgrounding, and when its generation is
     * superseded. The running flag is atomic and the Job is retained so it
     * can always be cancelled; CancellationException is never swallowed.
     */
    private fun startRealtimeTicker(generation: Long) {
        if (!appInForeground.get()) return
        if (!sessionGuard.isActive(generation)) return
        val session = captureSession()
        if (session == null || session.first != generation) return
        val capturedApi = session.second
        val capturedConnection = _currentConnection.value ?: return
        // Switching routers without disconnect: the old ticker is still
        // marked running until it notices its generation died, which
        // used to make this start fail CAS and leave stats frozen.
        // Restart explicitly when the generation differs.
        synchronized(tickerLock) {
            if (isTickerRunning.get() && tickerGeneration == generation) return
            tickerJob?.cancel()
            tickerGeneration = generation
            isTickerRunning.set(true)
            tickerJob = repositoryScope.launch {
            var counter = 0
            try {
                while (isActive && appInForeground.get() && sessionGuard.isActive(generation)) {
                    try {
                        if (sessionGuard.isActive(generation)) {
                            tickNativeDashboard(capturedApi, capturedConnection, counter, generation)
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        OperationTelemetry.record(
                            event = OperationTelemetry.Event.SYNC_RESULT,
                            operation = OperationTelemetry.Operation.DASHBOARD_REFRESH,
                            outcome = OperationTelemetry.Outcome.FAILURE,
                            errorClass = OperationTelemetry.classify(e),
                            transport = OperationTelemetry.Transport.NATIVE_API,
                            minIntervalMs = 60_000
                        )
                    }
                    counter++
                    delay(5000) // weak-router friendly: stats/heartbeat every 5s, foreground only
                }
            } finally {
                synchronized(tickerLock) {
                    if (tickerJob === coroutineContext[Job]) {
                        tickerJob = null
                        tickerGeneration = -1L
                        isTickerRunning.set(false)
                    }
                }
            }
            }
        }
    }

    private fun stopRealtimeTicker() {
        val job = synchronized(tickerLock) {
            val current = tickerJob
            tickerJob = null
            tickerGeneration = -1L
            isTickerRunning.set(false)
            current
        }
        job?.cancel()
    }

    private fun tickNativeDashboard(api: MikroTikNativeApi, connection: RouterConnection, counter: Int, generation: Long) {
        try {
            // Heartbeat + CPU / Resource update (Every 3 seconds)
            val resList = api.execute("/system/resource/print")
            if (!sessionGuard.isActive(generation)) return
            if (resList.isNotEmpty()) {
                val res = resList.first()
                val totalMem = res["total-memory"]?.toLongOrNull() ?: 0L
                val freeMem = res["free-memory"]?.toLongOrNull() ?: 0L
                val cpu = res["cpu-load"]?.toIntOrNull() ?: 0
                val uptime = res["uptime"] ?: "-"
                val version = res["version"] ?: "-"
                val board = res["board-name"] ?: "-"

                _routerStats.value = RouterStats(
                    cpuUsage = cpu,
                    totalMemoryBytes = totalMem,
                    freeMemoryBytes = freeMem,
                    boardName = board,
                    version = version,
                    uptime = uptime,
                    activeHotspotUsers = _activeHotspot.value.size,
                    activeUserManagerUsers = _userManagerUsers.value.count { it.active },
                    totalInterfaces = _interfaces.value.size.coerceAtLeast(1)
                )
            }

            // Every 9 seconds: Refresh active users & interfaces
            if (counter % 3 == 0) {
                if (!sessionGuard.isActive(generation)) return
                val actList = api.execute("/ip/hotspot/active/print")
                if (actList.isNotEmpty()) {
                    _activeHotspot.value = actList.map {
                        HotspotActive(
                            id = it[".id"] ?: UUID.randomUUID().toString(),
                            user = it["user"] ?: "unknown",
                            address = it["address"] ?: "",
                            macAddress = it["mac-address"] ?: "",
                            uptime = it["uptime"] ?: "",
                            bytesIn = it["bytes-in"]?.toLongOrNull() ?: 0L,
                            bytesOut = it["bytes-out"]?.toLongOrNull() ?: 0L
                        )
                    }
                }

                if (!sessionGuard.isActive(generation)) return
                val ifList = api.execute("/interface/print")
                if (ifList.isNotEmpty() && sessionGuard.isActive(generation)) {
                    _interfaces.value = ifList.map {
                        val ifName = it["name"] ?: "ether1"
                        val rx = it["rx-byte"]?.toLongOrNull() ?: 0L
                        val tx = it["tx-byte"]?.toLongOrNull() ?: 0L
                        val (rxSpd, txSpd) = speedFromDelta(ifName, rx, tx)
                        InterfaceStats(
                            name = ifName,
                            type = it["type"] ?: "ether",
                            rxByte = rx,
                            txByte = tx,
                            rxSpeedKbps = rxSpd,
                            txSpeedKbps = txSpd,
                            running = it["running"] == "true",
                            disabled = it["disabled"] == "true"
                        )
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            OperationTelemetry.record(
                event = OperationTelemetry.Event.SYNC_RESULT,
                operation = OperationTelemetry.Operation.DASHBOARD_REFRESH,
                outcome = OperationTelemetry.Outcome.FAILURE,
                errorClass = OperationTelemetry.classify(e),
                transport = OperationTelemetry.Transport.NATIVE_API,
                minIntervalMs = 60_000
            )
        }
    }

    private fun refreshNativeInterfaces(api: MikroTikNativeApi, generation: Long) {
        try {
            val rows = api.execute("/interface/print", ".proplist=name,type,running,disabled,rx-byte,tx-byte")
            if (!sessionGuard.isActive(generation)) return
            _interfaces.value = rows.map { row ->
                val name = row["name"].orEmpty()
                val rxBytes = row["rx-byte"]?.toLongOrNull() ?: 0L
                val txBytes = row["tx-byte"]?.toLongOrNull() ?: 0L
                val (rxSpeed, txSpeed) = speedFromDelta(name, rxBytes, txBytes)
                InterfaceStats(
                    name = name,
                    type = row["type"].orEmpty(),
                    rxByte = rxBytes,
                    txByte = txBytes,
                    rxSpeedKbps = rxSpeed,
                    txSpeedKbps = txSpeed,
                    running = row["running"]?.equals("true", ignoreCase = true) ?: true,
                    disabled = row["disabled"]?.equals("true", ignoreCase = true) ?: false
                )
            }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            OperationTelemetry.record(
                event = OperationTelemetry.Event.SYNC_RESULT,
                operation = OperationTelemetry.Operation.INTERFACES_SYNC,
                outcome = OperationTelemetry.Outcome.FAILURE,
                errorClass = OperationTelemetry.classify(e),
                transport = OperationTelemetry.Transport.NATIVE_API,
                minIntervalMs = 60_000
            )
        }
    }

    /* Hotspot CRUD Real Action Handlers. Each captures the session at call
     * time: a queued operation can never execute on, or publish into, a
     * session that replaced the one the user was looking at. */
    fun addHotspotUser(user: HotspotUser, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر")
            }
            return
        }
        val (generation, napi) = session
        // Cache write needs the actual connection identity, never a blank
        // host: capture it with the session and skip caching if it is gone.
        val connection = _currentConnection.value
        val host = connection?.host ?: ""
        repositoryScope.launch {
            try {
                val params = mutableMapOf("name" to user.name, "password" to user.password, "profile" to user.profile)
                if (user.limitUptime != "unlimited" && user.limitUptime.isNotBlank()) params["limit-uptime"] = user.limitUptime
                if (user.comment.isNotBlank()) params["comment"] = user.comment
                if (user.disabled) params["disabled"] = "yes"
                napi.executeStrict("/ip/hotspot/user/add", params)
                insertActivityLog("إضافة مستخدم هوتسبوت", "تم إضافة المستخدم '${user.name}' على الراوتر", host)
                if (sessionGuard.isActive(generation)) {
                    _hotspotUsers.update { it + user }
                    if (connection != null) {
                        cacheDao.insertHotspotUsers(listOf(toCachedHotspotUser(user, connection)))
                    }
                }
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) { onError("فشل الإضافة على الراوتر: ${e.message}") }
            }
        }
    }

    fun deleteHotspotUser(id: String, name: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر")
            }
            return
        }
        val (generation, napi) = session
        val host = _currentConnection.value?.host ?: ""
        repositoryScope.launch {
            try {
                napi.executeStrict("/ip/hotspot/user/remove", "=numbers=$id")
                if (sessionGuard.isActive(generation)) {
                    _hotspotUsers.update { it.filter { u -> u.id != id } }
                }
                insertActivityLog("حذف مستخدم هوتسبوت", "تم حذف المستخدم '$name' من الراوتر", host)
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) { onError("فشل الحذف على الراوتر: ${e.message}") }
            }
        }
    }

    fun removeActiveHotspotUser(id: String, username: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر")
            }
            return
        }
        val (generation, napi) = session
        val host = _currentConnection.value?.host ?: ""
        repositoryScope.launch {
            try {
                napi.executeStrict("/ip/hotspot/active/remove", "=numbers=$id")
                if (sessionGuard.isActive(generation)) {
                    _activeHotspot.update { it.filter { u -> u.id != id } }
                }
                insertActivityLog("فصل مستخدم", "تم فصل المستخدم النشط '$username' من الراوتر", host)
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) { onError("فشل الفصل على الراوتر: ${e.message}") }
            }
        }
    }

    // Add profile
    fun addHotspotProfile(profile: HotspotProfile, onSuccess: () -> Unit, onError: (String) -> Unit) {
        com.example.domain.cards.HotspotProfilePolicy.validate(
            profile.name, profile.sharedUsers,
            profile.rateLimit, profile.keepaliveTimeout,
        )?.let { error ->
            repositoryScope.launch(AppDispatchers.main) { onError(error) }
            return
        }
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر")
            }
            return
        }
        val (generation, napi) = session
        val host = _currentConnection.value?.host ?: ""
        repositoryScope.launch {
            try {
                val params = mutableMapOf("name" to profile.name)
                if (profile.rateLimit.isNotBlank() && profile.rateLimit != "unlimited") params["rate-limit"] = profile.rateLimit
                if (profile.sharedUsers.isNotBlank()) params["shared-users"] = profile.sharedUsers
                // Blank means no idle timeout (as in edit), not the
                // RouterOS default the omission would silently take.
                params["keepalive-timeout"] = profile.keepaliveTimeout.trim().ifEmpty { "none" }
                napi.executeStrict("/ip/hotspot/user/profile/add", params)
                insertActivityLog("إضافة بروفايل هوتسبوت", "تم إضافة البروفايل '${profile.name}' على الراوتر", host)
                if (sessionGuard.isActive(generation)) {
                    _hotspotProfiles.update {
                        it + profile.copy(
                            keepaliveTimeout = profile.keepaliveTimeout.trim().ifEmpty { "none" },
                            rateLimit = profile.rateLimit.trim().takeIf { r -> r.isNotEmpty() } ?: "unlimited",
                        )
                    }
                }
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) { onError("فشل إضافة البروفايل على الراوتر: ${e.message}") }
            }
        }
    }

    /** Fresh Hotspot profile rows (id + name) or throws. */
    private fun fetchHotspotProfileRowsFresh(
        api: MikroTikNativeApi,
    ): List<Map<String, String>> = printWithProplist(
        api, "/ip/hotspot/user/profile/print",
        ".id,name,shared-users,rate-limit,keepalive-timeout",
    )

    private suspend fun cacheHotspotProfiles(
        connection: RouterConnection,
        profiles: List<HotspotProfile>,
    ) {
        cacheDao.replaceHotspotProfiles(
            RouterIdentity.of(connection),
            profiles.map {
                CachedHotspotProfile(
                    routerKey = RouterIdentity.of(connection),
                    name = it.name,
                    routerHost = connection.host,
                    sharedUsers = it.sharedUsers,
                    rateLimit = it.rateLimit,
                    keepaliveTimeout = it.keepaliveTimeout,
                )
            },
        )
    }

    /**
     * Edits a Hotspot profile (rename included). Existence and rename
     * collisions are checked against a FRESH profile read before the
     * single `set` write; a trap surfaces as-is.
     */
    fun updateHotspotProfile(
        oldName: String,
        profile: HotspotProfile,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        com.example.domain.cards.HotspotProfilePolicy.validate(
            profile.name, profile.sharedUsers,
            profile.rateLimit, profile.keepaliveTimeout,
        )?.let { error ->
            repositoryScope.launch(AppDispatchers.main) { onError(error) }
            return
        }
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر")
            }
            return
        }
        val (generation, napi) = session
        val connection = _currentConnection.value
        repositoryScope.launch {
            try {
                val rows = fetchHotspotProfileRowsFresh(napi)
                val target = rows.firstOrNull { it["name"] == oldName }
                    ?: throw IOException(
                        "الباقة «$oldName» غير موجودة على الراوتر عند " +
                            "المزامنة الطازجة؛ لم يُكتب شيء"
                    )
                if (profile.name != oldName &&
                    rows.any { it["name"] == profile.name }
                ) {
                    throw IOException(
                        "توجد باقة باسم «${profile.name}» أصلاً على الراوتر؛ " +
                            "لم يُكتب شيء"
                    )
                }
                if (!sessionGuard.isActive(generation)) {
                    throw IOException("تغيّرت جلسة الاتصال قبل الكتابة؛ لم يُكتب شيء")
                }
                val params = mutableMapOf(
                    "numbers" to (target[".id"] ?: oldName),
                    "name" to profile.name.trim(),
                    "shared-users" to profile.sharedUsers.trim(),
                    // Empty clears the limit on RouterOS; "unlimited" is
                    // this app's display value, never a router value.
                    "rate-limit" to profile.rateLimit.trim()
                        .takeIf { it.isNotEmpty() && it != "unlimited" }
                        .orEmpty(),
                )
                // Blank must clear, not omit: omitting the parameter
                // left the old timeout on the router while the dialog
                // showed it cleared. RouterOS spells disabled as none
                // (the policy validator already accepts it).
                val normalizedKeepalive = profile.keepaliveTimeout.trim()
                    .ifEmpty { "none" }
                params["keepalive-timeout"] = normalizedKeepalive
                napi.executeStrict("/ip/hotspot/user/profile/set", params)
                insertActivityLog(
                    "تعديل بروفايل هوتسبوت",
                    "تم تعديل البروفايل '$oldName' إلى '${profile.name}' على الراوتر",
                    connection?.host ?: "",
                )
                if (sessionGuard.isActive(generation)) {
                    val normalizedProfile = profile.copy(
                        keepaliveTimeout = normalizedKeepalive,
                        rateLimit = profile.rateLimit.trim()
                            .takeIf { it.isNotEmpty() } ?: "unlimited",
                    )
                    val updated = _hotspotProfiles.value.map {
                        if (it.name == oldName) normalizedProfile else it
                    }
                    _hotspotProfiles.value = updated
                    if (connection != null) {
                        runCatchingCancellable { cacheHotspotProfiles(connection, updated) }
                    }
                }
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) {
                    onError("فشل تعديل البروفايل على الراوتر: ${e.message}")
                }
            }
        }
    }

    /**
     * Deletes a Hotspot profile. The built-in `default` is refused
     * locally; the linked-user count is re-read fresh (profile field
     * only) and named in any failure, because RouterOS may refuse
     * removing a profile still in use.
     */
    fun deleteHotspotProfile(
        name: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        if (com.example.domain.cards.HotspotProfilePolicy
                .isDefaultProfile(name)
        ) {
            repositoryScope.launch(AppDispatchers.main) {
                onError("الباقة «$name» افتراضية في RouterOS ولا يمكن حذفها")
            }
            return
        }
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر")
            }
            return
        }
        val (generation, napi) = session
        val connection = _currentConnection.value
        repositoryScope.launch {
            var linkedUsers = -1
            try {
                val rows = fetchHotspotProfileRowsFresh(napi)
                val target = rows.firstOrNull { it["name"] == name }
                    ?: throw IOException(
                        "الباقة «$name» غير موجودة على الراوتر عند " +
                            "المزامنة الطازجة؛ لم يُحذف شيء"
                    )
                linkedUsers = printWithProplist(
                    napi, "/ip/hotspot/user/print", ".id,profile",
                ).count { it["profile"] == name }
                if (!sessionGuard.isActive(generation)) {
                    throw IOException("تغيّرت جلسة الاتصال قبل الحذف؛ لم يُحذف شيء")
                }
                napi.executeStrict(
                    "/ip/hotspot/user/profile/remove",
                    mapOf("numbers" to (target[".id"] ?: name)),
                )
                insertActivityLog(
                    "حذف بروفايل هوتسبوت",
                    "تم حذف البروفايل '$name' من الراوتر " +
                        "(كان يرتبط به $linkedUsers مستخدم)",
                    connection?.host ?: "",
                )
                if (sessionGuard.isActive(generation)) {
                    val updated = _hotspotProfiles.value
                        .filter { it.name != name }
                    _hotspotProfiles.value = updated
                    if (connection != null) {
                        runCatchingCancellable { cacheHotspotProfiles(connection, updated) }
                    }
                }
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val linkedNote = if (linkedUsers > 0) {
                    " يرتبط بالباقة $linkedUsers مستخدم؛ انقلهم لباقة " +
                        "أخرى ثم أعد المحاولة."
                } else {
                    ""
                }
                deliverIfCurrent(generation) {
                    onError("فشل حذف البروفايل على الراوتر: ${e.message}$linkedNote")
                }
            }
        }
    }

    /**
     * Imports (re-reads) Hotspot profiles from the router, replacing
     * state + cache only on a confirmed non-empty read. A failed or
     * empty read keeps the previous list and says so.
     */
    fun importHotspotProfiles(
        onSuccess: (Int) -> Unit,
        onError: (String) -> Unit,
    ) {
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر")
            }
            return
        }
        val (generation, napi) = session
        val connection = _currentConnection.value
        repositoryScope.launch {
            try {
                val rows = fetchHotspotProfileRowsFresh(napi)
                if (rows.isEmpty()) {
                    throw IOException(
                        "الراوتر لم يرجع أي باقات Hotspot؛ أُبقيت القائمة " +
                            "الحالية كما هي"
                    )
                }
                val profiles = rows.map {
                    HotspotProfile(
                        name = it["name"] ?: "default",
                        sharedUsers = it["shared-users"] ?: "1",
                        rateLimit = it["rate-limit"]
                            ?.takeIf { rate -> rate.isNotBlank() }
                            ?: "unlimited",
                        keepaliveTimeout = it["keepalive-timeout"] ?: "2m",
                    )
                }
                requireCurrent(generation)
                _hotspotProfiles.value = profiles
                if (connection != null) {
                    runCatchingCancellable { cacheHotspotProfiles(connection, profiles) }
                }
                insertActivityLog(
                    "استيراد باقات هوتسبوت",
                    "تم استيراد ${profiles.size} باقة Hotspot من الراوتر مباشرة",
                    connection?.host ?: "",
                )
                deliverIfCurrent(generation) { onSuccess(profiles.size) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) {
                    onError("فشل استيراد باقات Hotspot: ${e.message}")
                }
            }
        }
    }

    // User Manager Operations
    // Runs a write on the legacy RouterOS v6 /tool/user-manager menu and
    // throws the router's real error.
    private fun umWrite(api: MikroTikNativeApi, action: String, params: Map<String, String>): List<Map<String, String>> =
        api.executeStrict("$umBase/$action", params)

    /** Reads v6 profile limitations through the profile -> limitation link table. */
    private fun umReadProfileLimitations(api: MikroTikNativeApi): Map<String, Map<String, String>> {
        // A !trap here means this RouterOS minor does not expose the
        // limitation menus as expected: limits stay unknown (empty map),
        // as before. A transport failure is NOT tolerated or retried —
        // the caller must treat the profile state as unverified.
        fun readToleratingTrap(command: String, proplist: String) =
            try {
                printWithProplist(api, command, proplist)
            } catch (e: IOException) {
                if (api.lastErrorWasTrap()) emptyList() else throw e
            }
        val limitationRows = readToleratingTrap(
            "/tool/user-manager/profile/limitation/print",
            "name,download-limit,transfer-limit,rate-limit-rx,uptime-limit,uptime",
        ).associateBy { it["name"] ?: "" }
        return readToleratingTrap(
            "/tool/user-manager/profile/profile-limitation/print",
            "profile,limitation",
        )
            .mapNotNull { link ->
                val profile = link["profile"] ?: return@mapNotNull null
                val limitation = link["limitation"] ?: return@mapNotNull null
                limitationRows[limitation]?.let { profile to it }
            }
            .toMap()
    }

    private fun isRouterOsDuration(value: String): Boolean =
        Regex("^(?:\\d+[smhdw])+$", RegexOption.IGNORE_CASE).matches(value.trim())

    /**
     * Resolves the real User Manager customer on the router (v6:
     * /tool/user-manager/customer/print), cached per full router identity
     * (host+port+username), never by host alone. Strict: a failed or empty
     * read throws instead of inventing "admin", so no card is ever written
     * under a guessed customer.
     */
    private fun umResolveCustomer(api: MikroTikNativeApi, routerKey: String): String {
        cachedCustomer?.let { (cachedKey, customer) ->
            if (cachedKey == routerKey) return customer
        }
        val list = api.executeStrict("$umBase/customer/print")
        val login = list.firstOrNull { it["login"] == "admin" }?.get("login")
            ?: list.firstOrNull()?.get("login")?.takeIf { it.isNotBlank() }
            ?: list.firstOrNull()?.get("name")?.takeIf { it.isNotBlank() }
            ?: throw IOException(
                "تعذر تحديد customer في User Manager على الراوتر؛ " +
                    "لم يُكتب أي كرت تحت customer مخمّن"
            )
        cachedCustomer = routerKey to login
        return login
    }

    private enum class UmFlavor { V6 }

    /** This build only admits RouterOS 6.x, so the legacy User Manager menu is
     *  the only valid flavor. No v7 probe or command is ever sent. */
    @Suppress("UNUSED_PARAMETER")
    private fun detectUmFlavor(api: MikroTikNativeApi): UmFlavor = UmFlavor.V6


    /** RouterOS v6 may encode an exhausted User Manager profile as an empty
     * actual-profile, "none", "-", or "unknown" depending on the v6 minor
     * release. All of these mean that the assigned profile is no longer active.
     */
    private fun isExpiredActualProfile(assigned: String?, actual: String?): Boolean {
        if (assigned.isNullOrBlank()) return false
        return actual.isNullOrBlank() || actual.trim().lowercase() in setOf("none", "-", "unknown")
    }

    /** Authoritative expiry signal from RouterOS: a user-profile entry in
     *  `used` state with no live entry for the same user. Works on v6 too and
     *  catches validity-expired cards whose `actual-profile` is still present. */
    private fun applyRouterExpiry(
        api: MikroTikNativeApi,
        users: List<UserManagerUser>
    ): List<UserManagerUser> {
        if (users.isEmpty()) return users
        val expired = fetchExpiredUmUsernames(api)
        if (expired.isEmpty()) return users
        return users.map { user ->
            if (user.username in expired) user.copy(profileExpired = true) else user
        }
    }

    private fun fetchExpiredUmUsernames(api: MikroTikNativeApi): Set<String> {
        for (base in umBases) {
            try {
                val rows = api.execute("$base/user-profile/print", ".proplist=user,state")
                if (rows.isEmpty()) continue
                val used = mutableSetOf<String>()
                val live = mutableSetOf<String>()
                rows.forEach { row ->
                    val user = row["user"]?.takeIf { it.isNotBlank() } ?: return@forEach
                    when (row["state"]?.trim()?.lowercase()) {
                        "running", "running-active", "waiting" -> live += user
                        "used" -> used += user
                    }
                }
                return used - live
            } catch (_: Exception) {}
        }
        return emptySet()
    }

    /** RouterOS v6 has no `profile` field on UM users: `actual-profile` is the
     * profile that is currently usable, and the router clears it when the card
     * is exhausted (the documented cleanup is `!actual-profile and
     * uptime-used>0s`). The v7 fallback remains only as defensive dead code
     * because this build never admits a v7 session. */
    private fun computeProfileExpired(assigned: String?, actual: String?, uptime: String?): Boolean {
        val actualMissing = actual.isNullOrBlank() ||
            actual.trim().lowercase() in setOf("none", "-", "unknown")
        if (!actualMissing) return false
        return if (rosMajor == 6 || umBase == "/tool/user-manager") {
            !uptime.isNullOrBlank() && uptime.trim() != "0s"
        } else {
            !assigned.isNullOrBlank()
        }
    }

    // executeStrict() never lets a raw SocketTimeoutException reach the caller —
    // MikroTikNativeApi.executeInternal() catches it, wraps it in a plain
    // IOException, and records an Arabic "انتهت مهلة..." message (or occasionally
    // echoes the underlying English "timed out"). Mutations are never replayed
    // after a timeout, so callers may need to verify router state. Detect
    // "likely still running on the router, not a real failure" by message
    // content instead of exception type.
    private fun isLikelyRouterTimeout(e: Exception?): Boolean =
        com.example.domain.cards.BatchCredentialChange
            .isAmbiguousTimeoutMessage(e?.message)

    // Adds one user-manager user through the RouterOS v6 legacy menu:
    // `/tool/user-manager/user/add customer= username= password=`.
    // Returns the flavor that succeeded; throws the router's meaningful error.
    private fun umAddUser(
        api: MikroTikNativeApi,
        username: String,
        password: String,
        customer: () -> String,
        extra: Map<String, String> = emptyMap()
    ): UmFlavor {
        api.executeStrict("/tool/user-manager/user/add", linkedMapOf(
            "customer" to customer(),
            "username" to username,
            "password" to password
        ) + extra)
        return UmFlavor.V6
    }

    // Attaches a profile to an existing user-manager user.
    // v6 only: /tool/user-manager/user/create-and-activate-profile
    // The v7 /user-manager path was removed; this gate makes that explicit.
    private fun umAssignProfile(
        api: MikroTikNativeApi,
        flavor: UmFlavor,
        username: String,
        userId: String?,
        profile: String,
        customer: () -> String
    ) {
        require(flavor == UmFlavor.V6) {
            "RouterOS v7 User Manager is not supported by this build"
        }
        api.executeStrict("/tool/user-manager/user/create-and-activate-profile", mapOf(
            "customer" to customer(),
            "numbers" to (userId ?: username),
            "profile" to profile
        ))
    }

    // Resolves a user-manager user's real .id on the router (numbers= accepts
    // .id reliably on both ROS v6 and v7, usernames not always).
    private fun umResolveUserId(api: MikroTikNativeApi, username: String): String? {
        for (base in umBases) {
            try {
                val list = api.execute("$base/user/print")
                val hit = list.firstOrNull {
                    it["name"] == username || it["username"] == username
                }
                if (hit != null) return hit[".id"]
            } catch (_: Exception) {}
        }
        return null
    }

    // Batched version of umResolveUserId for bulk operations: one $umBase/user/print
    // per candidate menu base for the WHOLE batch, instead of one print per
    // username. The per-username version makes an N-card bulk delete/toggle cost
    // O(N^2) router round-trips (each call re-fetching the entire user table) —
    // this costs the same O(N) round-trips regardless of batch size.
    private fun umResolveUserIds(api: MikroTikNativeApi, usernames: Collection<String>): Map<String, String> {
        val remaining = usernames.toMutableSet()
        val result = mutableMapOf<String, String>()
        for (base in umBases) {
            if (remaining.isEmpty()) break
            try {
                val list = api.execute("$base/user/print")
                list.forEach { row ->
                    val name = row["name"] ?: row["username"]
                    val id = row[".id"]
                    if (name != null && id != null && name in remaining) {
                        result[name] = id
                        remaining.remove(name)
                    }
                }
            } catch (_: Exception) {}
        }
        return result
    }

    fun addUserManagerUser(user: UserManagerUser, onSuccess: () -> Unit, onError: (String) -> Unit)  {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api == null) {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
                return@launchSessionBound
            }
            try {
                val customer by lazy {
                    umResolveCustomer(
                        api,
                        capturedConnection?.let { RouterIdentity.of(it) } ?: ""
                    )
                }
                val extra = mutableMapOf<String, String>()
                if (user.comment.isNotEmpty()) extra["comment"] = user.comment
                if (user.active) extra["disabled"] = "no"
                val flavor = umAddUser(
                    api = api,
                    username = user.username,
                    password = user.password,
                    customer = { customer },
                    extra = extra
                )
                if (user.profile.isNotEmpty()) {
                    if (flavor == UmFlavor.V6) {
                        // v6 accepts the username in numbers=; resolving .id would
                        // cost one extra /user/print per generated card.
                        try {
                            umAssignProfile(api, flavor, user.username, null, user.profile) { customer }
                        } catch (first: Exception) {
                            if (first is kotlinx.coroutines.CancellationException) throw first
                            val uid = umResolveUserId(api, user.username)
                                ?: throw first
                            umAssignProfile(api, flavor, user.username, uid, user.profile) { customer }
                        }
                    } else {
                        umAssignProfile(api, flavor, user.username, null, user.profile) { customer }
                    }
                }
                requireCurrent(generation)
                _userManagerUsers.update { it + user }
                // Only cache under a real connection identity; a blank host
                // would strand the card under a legacy/unassigned key.
                capturedConnection?.let { connection ->
                    cacheDao.insertUserManagerUsers(
                        listOf(toCachedUserManagerUser(user, connection))
                    )
                }
                insertActivityLog("يوزر مانجر", "تم إضافة مستخدم يوزر مانجر جديد '${user.username}' بالبروفايل '${user.profile}'", capturedConnection?.host ?: "")
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                deliverIfCurrent(generation) { onError(e.message ?: "فشل إضافة المستخدم على الراوتر") }
            }
        }
    }

    fun renewUserManagerUser(username: String, newProfile: String, resetUptime: Boolean = true, onSuccess: () -> Unit, onError: (String) -> Unit)  {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api == null) {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
                return@launchSessionBound
            }
            try {
                val uid = umResolveUserId(api, username) ?: username
                // ROS v6 activates/renews a card's profile through
                // create-and-activate-profile; v6 users have no writable `profile`.
                umWrite(api, "user/create-and-activate-profile", mapOf("numbers" to uid, "profile" to newProfile, "customer" to umResolveCustomer(api, capturedConnection?.let { RouterIdentity.of(it) } ?: "")))
                if (resetUptime) {
                    runCatching { umWrite(api, "user/reset-counters", mapOf("numbers" to uid)) }
                }
                requireCurrent(generation)
                _userManagerUsers.update { list ->
                    list.map {
                        if (it.username == username) it.copy(profile = newProfile, active = true, profileExpired = false, uptimeUsed = if (resetUptime) "0s" else it.uptimeUsed) else it
                    }
                }
                insertActivityLog("تجديد كرت", "تم تجديد الكرت '$username' بالباقة '$newProfile'", capturedConnection?.host ?: "")
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                deliverIfCurrent(generation) { onError(e.message ?: "فشل تجديد الكرت على الراوتر") }
            }
        }
    }

    /**
     * Bulk delete with the same guarantees as a bulk credential edit:
     * fresh router read, encrypted write-ahead journal BEFORE the first
     * write, sequential execution on the captured session only, a !trap
     * fails that card and continues, any ambiguous transport failure
     * (timeout/EOF/!fatal) or session change stops the batch with the
     * rest NOT_ATTEMPTED, and partial results name failed / unknown /
     * not-attempted cards and stay resumable from the journal (a card
     * already gone on resume counts as applied, never re-deleted).
     * Progress + cooperative cancel ride [credentialChangeProgress] /
     * [cancelCredentialChange], shared with credential edits because the
     * two must never overlap on the same UM table.
     */
    fun bulkDeleteUserManagerUsers(
        usernames: List<String>,
        onSuccess: (Int) -> Unit,
        onError: (String) -> Unit,
    ) {
        launchBulkUmOperation(
            action = com.example.domain.cards.BatchCredentialChange.BulkAction.DELETE,
            usernames = usernames,
            onSuccess = onSuccess,
            onError = onError,
        )
    }

    /** Bulk enable/disable; same journaled contract as [bulkDeleteUserManagerUsers]. */
    fun bulkToggleUserManagerUsers(
        usernames: List<String>,
        active: Boolean,
        onSuccess: (Int) -> Unit,
        onError: (String) -> Unit = {},
    ) {
        launchBulkUmOperation(
            action = if (active) {
                com.example.domain.cards.BatchCredentialChange.BulkAction.ENABLE
            } else {
                com.example.domain.cards.BatchCredentialChange.BulkAction.DISABLE
            },
            usernames = usernames,
            onSuccess = onSuccess,
            onError = onError,
        )
    }

    private fun launchBulkUmOperation(
        action: com.example.domain.cards.BatchCredentialChange.BulkAction,
        usernames: List<String>,
        onSuccess: (Int) -> Unit,
        onError: (String) -> Unit,
    ) {
        com.example.domain.cards.BatchCredentialChange
            .validateBulkUsernames(usernames)?.let { error ->
                repositoryScope.launch(AppDispatchers.main) { onError(error) }
                return
            }
        launchCredentialChange(
            kind = when (action) {
                com.example.domain.cards.BatchCredentialChange.BulkAction.DELETE ->
                    CredentialChangeKind.DELETE
                com.example.domain.cards.BatchCredentialChange.BulkAction.ENABLE ->
                    CredentialChangeKind.ENABLE
                com.example.domain.cards.BatchCredentialChange.BulkAction.DISABLE ->
                    CredentialChangeKind.DISABLE
            },
            initialItems = usernames.map {
                com.example.domain.cards.BatchCredentialChange.ItemOutcome(oldName = it)
            },
            resumeOperationId = null,
            onSuccess = onSuccess,
            onError = onError,
        )
    }

    /**
     * Bulk password change for existing UM cards. The plan is re-validated
     * against a FRESH router read, journaled (new passwords encrypted)
     * before the first write, then executed sequentially on the captured
     * session. A !trap fails that card and continues; any ambiguous
     * transport failure (timeout/EOF/!fatal) or a session change stops
     * the batch with the rest NOT_ATTEMPTED. Partial results name every
     * card that did not apply and stay resumable from the journal without
     * regenerating passwords or re-applying successes.
     */
    fun bulkChangeUserManagerPasswords(
        changes: List<com.example.domain.cards.BatchCredentialChange.PasswordChange>,
        onSuccess: (Int) -> Unit,
        onError: (String) -> Unit
    ) {
        com.example.domain.cards.BatchCredentialChange
            .validatePasswordChanges(changes)?.let { error ->
                repositoryScope.launch(AppDispatchers.main) { onError(error) }
                return
            }
        launchCredentialChange(
            kind = CredentialChangeKind.PASSWORD,
            initialItems = changes.map {
                com.example.domain.cards.BatchCredentialChange.ItemOutcome(
                    oldName = it.username, newPassword = it.newPassword,
                )
            },
            resumeOperationId = null,
            onSuccess = onSuccess,
            onError = onError,
        )
    }

    /**
     * Bulk username-edge rename (prefix/suffix add/remove). Same journal /
     * fresh-validation / stop-on-ambiguity contract as
     * [bulkChangeUserManagerPasswords]; additionally the rename order is
     * recomputed against fresh names so chains execute safely and cyclic
     * or colliding plans are refused before any write. Renaming a
     * logged-in card can drop its session — the UI warns first.
     */
    fun bulkRenameUserManagerUsers(
        renames: List<com.example.domain.cards.BatchCredentialChange.Rename>,
        onSuccess: (Int) -> Unit,
        onError: (String) -> Unit
    ) {
        com.example.domain.cards.BatchCredentialChange
            .validateRenames(renames)?.let { error ->
                repositoryScope.launch(AppDispatchers.main) { onError(error) }
                return
            }
        launchCredentialChange(
            kind = CredentialChangeKind.RENAME,
            initialItems = renames.map {
                com.example.domain.cards.BatchCredentialChange.ItemOutcome(
                    oldName = it.oldName, newName = it.newName,
                )
            },
            resumeOperationId = null,
            onSuccess = onSuccess,
            onError = onError,
        )
    }

    /**
     * Resumes an incomplete credential edit from its encrypted journal on
     * the SAME router identity. Already-applied items are never rewritten;
     * unknown password items re-apply the SAME journaled password
     * (idempotent), unknown renames reconcile against fresh names first
     * (already-renamed counts as applied without a write).
     */
    fun resumeCredentialChange(
        operationId: String,
        onSuccess: (Int) -> Unit,
        onError: (String) -> Unit
    ) {
        launchCredentialChange(
            kind = null,
            initialItems = emptyList(),
            resumeOperationId = operationId,
            onSuccess = onSuccess,
            onError = onError,
        )
    }

    private fun launchCredentialChange(
        kind: CredentialChangeKind?,
        initialItems: List<com.example.domain.cards.BatchCredentialChange.ItemOutcome>,
        resumeOperationId: String?,
        onSuccess: (Int) -> Unit,
        onError: (String) -> Unit,
    ) {
        fun deliverError(message: String) {
            repositoryScope.launch(AppDispatchers.main) { onError(message) }
        }
        if (isBatchInFlight()) {
            deliverError(
                "دفعة إنشاء كروت جارية حالياً؛ انتظر انتهاءها أو ألغها أولاً " +
                    "حتى لا تتداخل الكتابات على جدول الكروت نفسه"
            )
            return
        }
        if (!claimRouterWrite("credential")) {
            deliverError("عملية جماعية مسجلة جارية حالياً؛ انتظر انتهاءها أو ألغها أولاً")
            return
        }
        val session = captureSession()
        val connection = _currentConnection.value
        if (session == null || connection == null) {
            releaseRouterWrite("credential")
            deliverError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر")
            return
        }
        val (generation, api) = session
        credentialCancelRequested = false
        val job = repositoryScope.launch {
            try {
                runCredentialChange(
                    kind = kind,
                    initialItems = initialItems,
                    resumeOperationId = resumeOperationId,
                    generation = generation,
                    api = api,
                    connection = connection,
                    onSuccess = onSuccess,
                    onError = onError,
                )
            } catch (e: CancellationException) {
                // runCredentialChange finalises its journal in
                // NonCancellable before rethrowing a disconnect-cancel.
                throw e
            } catch (e: Exception) {
                deliverError(e.message ?: "تعذرت عملية تغيير الاعتماد")
            } finally {
                releaseRouterWrite("credential")
                _credentialChangeProgress.value = null
                if (credentialJob === coroutineContext[Job]) credentialJob = null
            }
        }
        credentialJob = job
    }

    private suspend fun runCredentialChange(
        kind: CredentialChangeKind?,
        initialItems: List<com.example.domain.cards.BatchCredentialChange.ItemOutcome>,
        resumeOperationId: String?,
        generation: Long,
        api: MikroTikNativeApi,
        connection: RouterConnection,
        onSuccess: (Int) -> Unit,
        onError: (String) -> Unit,
    ) {
        val change = com.example.domain.cards.BatchCredentialChange
        fun deliverError(message: String) {
            repositoryScope.launch(AppDispatchers.main) { onError(message) }
        }
        val dao = credentialJournalDao
        if (dao == null) {
            deliverError(
                "سجل تغيير الاعتماد غير متاح محلياً؛ لم يُكتب أي كرت على " +
                    "الراوتر حتى لا تتغير كلمات مرور دون سجل قابل للاستئناف"
            )
            return
        }
        val routerKey = RouterIdentity.of(connection)

        // Resolve the journal + items (resume loads the encrypted record;
        // a new operation mints its id now but persists only after fresh
        // validation, still before the first router write).
        var journal: CredentialChangeJournalEntity
        var resolvedKind: CredentialChangeKind
        var items: MutableList<com.example.domain.cards.BatchCredentialChange.ItemOutcome>
        if (resumeOperationId != null) {
            val loaded = runCatchingCancellable { dao.byId(resumeOperationId) }.getOrNull()
            if (loaded == null) {
                deliverError("لم يُعثر على سجل عملية تغيير الاعتماد $resumeOperationId")
                return
            }
            if (loaded.state == "COMPLETED") {
                deliverError("عملية تغيير الاعتماد $resumeOperationId مكتملة أصلاً")
                return
            }
            if (loaded.routerKey != routerKey) {
                deliverError(
                    "عملية تغيير الاعتماد $resumeOperationId تخص راوتراً آخر؛ " +
                        "اتصل بذلك الراوتر لاستئنافها حتى لا تُكتب كروتها هنا"
                )
                return
            }
            resolvedKind = runCatching {
                CredentialChangeKind.valueOf(loaded.kind)
            }.getOrElse {
                deliverError("سجل عملية تغيير الاعتماد $resumeOperationId بنوع غير معروف؛ لم يُكتب أي كرت")
                return
            }
            journal = loaded.copy(
                state = "IN_PROGRESS",
                attempts = loaded.attempts + 1,
                updatedAt = System.currentTimeMillis(),
            )
            items = runCatching { loaded.items() }.getOrElse { e ->
                deliverError(e.message ?: "تعذر قراءة سجل تغيير الاعتماد")
                return
            }.map { item ->
                com.example.domain.cards.BatchCredentialChange.ItemOutcome(
                    oldName = item.oldName,
                    newName = item.newName,
                    newPassword = item.newPassword,
                    status = runCatching {
                        com.example.domain.cards.BatchCredentialChange
                            .ItemStatus.valueOf(item.status)
                    }.getOrDefault(
                        com.example.domain.cards.BatchCredentialChange.ItemStatus.PENDING
                    ),
                    error = item.error,
                )
            }.toMutableList()
            if (items.isEmpty()) {
                deliverError("سجل عملية تغيير الاعتماد $resumeOperationId لا يحوي كروتاً")
                return
            }
        } else {
            resolvedKind = kind ?: CredentialChangeKind.PASSWORD
            items = initialItems.toMutableList()
            journal = CredentialChangeJournalEntity(
                operationId = "CRED-${UUID.randomUUID()}",
                routerKey = routerKey,
                routerHost = connection.host,
                kind = resolvedKind.name,
                state = "IN_PROGRESS",
                attempts = 1,
            )
        }
        val kindLabelAr = when (resolvedKind) {
            CredentialChangeKind.PASSWORD -> "تغيير كلمات مرور دفعة"
            CredentialChangeKind.RENAME -> "حواف أسماء دفعة"
            CredentialChangeKind.DELETE -> "حذف جماعي"
            CredentialChangeKind.ENABLE -> "تفعيل جماعي"
            CredentialChangeKind.DISABLE -> "تعطيل جماعي"
        }
        // Bulk delete/enable/disable share this journal, guard, progress
        // and cancel path; only their reconcile/write/finalise differ.
        if (resolvedKind == CredentialChangeKind.DELETE ||
            resolvedKind == CredentialChangeKind.ENABLE ||
            resolvedKind == CredentialChangeKind.DISABLE
        ) {
            runBulkUmOperation(
                kind = resolvedKind,
                kindLabelAr = kindLabelAr,
                initialJournal = journal,
                initialItems = items,
                isResume = resumeOperationId != null,
                generation = generation,
                api = api,
                connection = connection,
                onSuccess = onSuccess,
                onError = onError,
            )
            return
        }
        _credentialChangeProgress.value = CredentialChangeProgress(
            operationId = journal.operationId,
            kindLabelAr = kindLabelAr,
            done = items.count {
                it.status == com.example.domain.cards.BatchCredentialChange.ItemStatus.APPLIED
            },
            total = items.size,
        )

        suspend fun persistJournal(state: String, lastError: String = ""): Boolean {
            journal = journal.copy(
                state = state,
                lastError = lastError,
                updatedAt = System.currentTimeMillis(),
                itemsJson = encodeCredentialChangeItems(items.map { item ->
                    CredentialChangeItem(
                        oldName = item.oldName,
                        newName = item.newName,
                        newPassword = item.newPassword,
                        status = item.status.name,
                        error = item.error,
                    )
                }),
            )
            return runCatchingCancellable { dao.upsert(journal) }.isSuccess
        }

        // 1) Fresh router read before any write. Names, ids and the rename
        // field all come from THIS read, never a stale local list.
        val freshRows = try {
            fetchUmUserRowsFresh(api)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            deliverError(
                "تعذر التحقق من كروت الراوتر قبل $kindLabelAr: " +
                    "${e.message ?: "خطأ غير معروف"}؛ لم يُكتب أي كرت"
            )
            return
        }
        if (!sessionGuard.isActive(generation)) {
            deliverError(
                "تغيّرت جلسة الاتصال أثناء التحقق قبل $kindLabelAr؛ لم يُكتب أي كرت"
            )
            return
        }
        val freshUsers = mapUserManagerRows(freshRows)
        _userManagerUsers.value = freshUsers
        runCatchingCancellable { cacheUserManagerSnapshot(connection, freshUsers) }
        val freshNames = freshRows.mapNotNull {
            (it["username"] ?: it["name"])?.takeIf { name -> name.isNotBlank() }
        }.toSet()
        val idsByName = freshRows.mapNotNull { row ->
            val name = row["username"] ?: row["name"]
            val id = row[".id"]
            if (name != null && id != null) name to id else null
        }.toMap()
        // RouterOS v6 UM user property is `username`: the v6 export shows
        // `add customer=... username=...`, creation here already writes
        // username=, and the API rename example is
        // `/tool/user-manager/user/set =.id=... =username=<new>`. Verify
        // against the fresh row keys before writing; only a router that
        // reports `name` and never `username` gets `name`.
        val renameField = when {
            freshRows.any { it.containsKey("username") } -> "username"
            freshRows.any { it.containsKey("name") } -> "name"
            else -> "username"
        }

        // 2) Reconcile / re-validate against the fresh names.
        val isResume = resumeOperationId != null
        when (resolvedKind) {
            CredentialChangeKind.PASSWORD -> {
                items = items.map { item ->
                    when {
                        item.status == com.example.domain.cards.BatchCredentialChange.ItemStatus.APPLIED -> item
                        item.oldName !in freshNames -> item.copy(
                            status = com.example.domain.cards.BatchCredentialChange.ItemStatus.FAILED,
                            error = "غير موجود على الراوتر عند المزامنة الطازجة",
                        )
                        // Resume re-applies the SAME journaled password:
                        // idempotent whether or not the lost reply applied.
                        else -> item.copy(status = com.example.domain.cards.BatchCredentialChange.ItemStatus.PENDING, error = "")
                    }
                }.toMutableList()
            }
            CredentialChangeKind.RENAME -> {
                if (!isResume) {
                    val missing = items.filter { it.oldName !in freshNames }
                    if (missing.isNotEmpty()) {
                        deliverError(
                            "$kindLabelAr: كروت غير موجودة على الراوتر عند " +
                                "المزامنة الطازجة: " +
                                missing.joinToString("، ") { it.oldName } +
                                "؛ لم يُكتب أي كرت، حدّث القائمة ثم أعد الخطة"
                        )
                        return
                    }
                    val ordered = change.orderRenamesSafely(
                        items.map {
                            com.example.domain.cards.BatchCredentialChange.Rename(
                                it.oldName, it.newName,
                            )
                        },
                        freshNames,
                    )
                    if (ordered == null) {
                        val staying = freshNames - items.map { it.oldName }.toSet()
                        val colliding = items.filter { it.newName in staying }
                        deliverError(
                            if (colliding.isNotEmpty()) {
                                "$kindLabelAr: الأسماء الجديدة موجودة أصلاً على " +
                                    "الراوتر عند المزامنة الطازجة: " +
                                    colliding.joinToString("، ") {
                                        "${it.oldName} ← ${it.newName}"
                                    } + "؛ لم يُكتب أي كرت"
                            } else {
                                "$kindLabelAr: خطة إعادة التسمية دورية أو " +
                                    "متصادمة عند المزامنة الطازجة؛ لم يُكتب أي كرت"
                            }
                        )
                        return
                    }
                    val byOld = items.associateBy { it.oldName }
                    items = ordered.mapNotNull { byOld[it.oldName] }.toMutableList()
                } else {
                    items = items.map { item ->
                        if (item.status == com.example.domain.cards.BatchCredentialChange.ItemStatus.APPLIED) return@map item
                        val oldExists = item.oldName in freshNames
                        val newExists = item.newName in freshNames
                        when {
                            oldExists && !newExists ->
                                item.copy(status = com.example.domain.cards.BatchCredentialChange.ItemStatus.PENDING, error = "")
                            !oldExists && newExists -> item.copy(
                                status = com.example.domain.cards.BatchCredentialChange.ItemStatus.APPLIED,
                                error = "",
                            )
                            oldExists && newExists -> item.copy(
                                status = com.example.domain.cards.BatchCredentialChange.ItemStatus.FAILED,
                                error = "الاسم القديم والجديد موجودان معاً على " +
                                    "الراوتر؛ لم يُستبدل أي كرت",
                            )
                            else -> item.copy(
                                status = com.example.domain.cards.BatchCredentialChange.ItemStatus.FAILED,
                                error = "الاسم القديم والجديد غير موجودين على الراوتر",
                            )
                        }
                    }.toMutableList()
                    val pending = items.filter { it.status == com.example.domain.cards.BatchCredentialChange.ItemStatus.PENDING }
                    if (pending.isNotEmpty()) {
                        val ordered = change.orderRenamesSafely(
                            pending.map {
                                com.example.domain.cards.BatchCredentialChange.Rename(
                                    it.oldName, it.newName,
                                )
                            },
                            freshNames,
                        )
                        if (ordered == null) {
                            items = items.map { item ->
                                if (item.status == com.example.domain.cards.BatchCredentialChange.ItemStatus.PENDING) {
                                    item.copy(
                                        status = com.example.domain.cards.BatchCredentialChange.ItemStatus.FAILED,
                                        error = "خطة الاستئناف دورية أو متصادمة " +
                                            "عند المزامنة الطازجة",
                                    )
                                } else item
                            }.toMutableList()
                        } else {
                            val byOld = items.associateBy { it.oldName }
                            val settled = items.filter {
                                it.status != com.example.domain.cards.BatchCredentialChange.ItemStatus.PENDING
                            }
                            items = (settled + ordered.mapNotNull {
                                byOld[it.oldName]
                            }).toMutableList()
                        }
                    }
                }
            }
            // Bulk kinds are diverted to runBulkUmOperation above and
            // never reach this credential-only reconcile.
            CredentialChangeKind.DELETE,
            CredentialChangeKind.ENABLE,
            CredentialChangeKind.DISABLE ->
                error("bulk kind $resolvedKind reached credential reconcile")
        }

        // 3) Write-ahead journal BEFORE the first router write. If it
        // cannot be persisted, nothing is written: changed passwords
        // without a journal are exactly the unrecoverable case.
        if (!persistJournal("IN_PROGRESS")) {
            deliverError(
                "تعذر حفظ سجل $kindLabelAr محلياً؛ لم يُكتب أي كرت على " +
                    "الراوتر. تحقق من مساحة التخزين ثم أعد المحاولة"
            )
            return
        }

        // 4) Sequential execution on the captured session only.
        var journalWriteFailed = false
        var lastPersistMs = System.currentTimeMillis()
        var stopReason: String? = null
        var cancelled = false
        fun markRemainingNotAttempted(fromIndex: Int, reason: String) {
            for (i in fromIndex until items.size) {
                if (items[i].status == com.example.domain.cards.BatchCredentialChange.ItemStatus.PENDING) {
                    items[i] = items[i].copy(
                        status = com.example.domain.cards.BatchCredentialChange.ItemStatus.NOT_ATTEMPTED, error = reason,
                    )
                }
            }
        }
        var index = 0
        while (index < items.size) {
            val item = items[index]
            if (item.status != com.example.domain.cards.BatchCredentialChange.ItemStatus.PENDING) {
                index++
                continue
            }
            if (credentialCancelRequested) {
                stopReason = "أُلغيت العملية قبل إكمالها"
                markRemainingNotAttempted(index, "أُلغيت قبل المحاولة")
                break
            }
            if (!sessionGuard.isActive(generation)) {
                stopReason = "تغيّرت جلسة الاتصال أثناء العملية"
                markRemainingNotAttempted(index, "تغيّرت الجلسة قبل المحاولة")
                break
            }
            try {
                when (resolvedKind) {
                    CredentialChangeKind.PASSWORD -> umWrite(
                        api, "user/set",
                        mapOf(
                            "numbers" to (idsByName[item.oldName] ?: item.oldName),
                            "password" to item.newPassword,
                        ),
                    )
                    CredentialChangeKind.RENAME -> umWrite(
                        api, "user/set",
                        mapOf(
                            "numbers" to (idsByName[item.oldName] ?: item.oldName),
                            renameField to item.newName,
                        ),
                    )
                    // Bulk kinds execute in runBulkUmOperation only.
                    CredentialChangeKind.DELETE,
                    CredentialChangeKind.ENABLE,
                    CredentialChangeKind.DISABLE ->
                        error("bulk kind $resolvedKind reached credential write")
                }
                items[index] = item.copy(status = com.example.domain.cards.BatchCredentialChange.ItemStatus.APPLIED, error = "")
            } catch (e: CancellationException) {
                // Disconnect cancelled us around a blocking write: its
                // outcome is unknown, never a confirmed failure.
                items[index] = item.copy(
                    status = com.example.domain.cards.BatchCredentialChange.ItemStatus.UNKNOWN,
                    error = "انقطعت الجلسة أثناء الكتابة؛ قد تكون طُبّقت",
                )
                markRemainingNotAttempted(index + 1, "انقطعت الجلسة قبل المحاولة")
                stopReason = "انقطعت جلسة الاتصال أثناء العملية"
                cancelled = true
                break
            } catch (e: Exception) {
                val status = change.classifyWriteFailure(api.lastErrorWasTrap())
                items[index] = item.copy(
                    status = status,
                    error = (e.message ?: "خطأ غير معروف").take(200),
                )
                if (status == com.example.domain.cards.BatchCredentialChange.ItemStatus.UNKNOWN) {
                    // Ambiguous: RouterOS may have applied it. Stop —
                    // pressing a weak router further would under-count
                    // reality and risk compounding the divergence.
                    markRemainingNotAttempted(
                        index + 1, "أُوقفت العملية بعد نتيجة غامضة",
                    )
                    stopReason = "أُوقفت العملية بعد مهلة/انقطاع غامض التنفيذ"
                    break
                }
                // Confirmed !trap: this card failed, the rest may proceed.
            }
            _credentialChangeProgress.value = CredentialChangeProgress(
                operationId = journal.operationId,
                kindLabelAr = kindLabelAr,
                done = items.count {
                    it.status == com.example.domain.cards.BatchCredentialChange.ItemStatus.APPLIED ||
                        it.status == com.example.domain.cards.BatchCredentialChange.ItemStatus.FAILED
                },
                total = items.size,
            )
            val now = System.currentTimeMillis()
            if (now - lastPersistMs >= 250) {
                lastPersistMs = now
                if (!persistJournal("IN_PROGRESS")) journalWriteFailed = true
            }
            index++
        }

        // 5) Finalise even when cancelled/session-changed: journal, batch
        // records, stale marks and an honest named result.
        withContext(NonCancellable) {
            val applied = items.filter { it.status == com.example.domain.cards.BatchCredentialChange.ItemStatus.APPLIED }
            val complete = applied.size == items.size
            val summary = change.resultSummaryAr(
                kindLabelAr, items, journal.operationId,
            )
            val journalOk = persistJournal(
                if (complete) "COMPLETED" else "PARTIAL",
                lastError = if (complete) "" else summary.take(500),
            )
            // Reflect applied items in state (only into the same session)
            // and in the old router's cache (keyed by router identity, so
            // it stays truthful even after a session change).
            val appliedByOld = applied.associateBy { it.oldName }
            fun applyTo(user: UserManagerUser): UserManagerUser {
                val hit = appliedByOld[user.username] ?: return user
                return when (resolvedKind) {
                    CredentialChangeKind.PASSWORD ->
                        user.copy(password = hit.newPassword)
                    CredentialChangeKind.RENAME ->
                        user.copy(username = hit.newName)
                    // Bulk kinds never reach this credential-only path.
                    else -> user
                }
            }
            if (sessionGuard.isActive(generation)) {
                _userManagerUsers.update { list -> list.map(::applyTo) }
            }
            runCatchingCancellable {
                cacheUserManagerSnapshot(connection, freshUsers.map(::applyTo))
            }
            val recordNote = runCatchingCancellable {
                reconcileGeneratedBatchRecords(
                    routerKey = routerKey,
                    kind = resolvedKind,
                    items = items,
                    operationId = journal.operationId,
                )
            }.getOrElse {
                " تحذير: تعذر تحديث سجل الدفعات المحلي بعد تغيير الاعتماد؛ " +
                    "تحقق من الكروت على الراوتر قبل إعادة طباعة أي دفعة."
            }
            insertActivityLog(
                kindLabelAr,
                "طُبّقت على ${applied.size} من ${items.size} كرت " +
                    "(${journal.operationId})" +
                    (stopReason?.let { " — $it" } ?: ""),
                connection.host,
            )
            val headline = stopReason?.let { "$it. " } ?: ""
            val journalNote = if (!journalOk || journalWriteFailed) {
                " تحذير: تعذر تحديث سجل العملية محلياً أثناء التنفيذ؛ " +
                    "تحقق من الكروت على الراوتر قبل أي محاولة جديدة."
            } else ""
            // The result must reach the user even if the session changed
            // (it is feedback about the old operation, clearly labelled);
            // no router state is published into the new session above.
            repositoryScope.launch(AppDispatchers.main) {
                if (complete) onSuccess(applied.size)
                else onError(headline + summary + recordNote + journalNote)
            }
            if (cancelled) throw CancellationException("credential change cancelled")
        }
    }

    /**
     * Executes one journaled bulk delete/enable/disable. Called only from
     * [runCredentialChange] after the shared guard/session/journal load, so
     * exactly one journaled UM operation runs at a time on one session.
     */
    private suspend fun runBulkUmOperation(
        kind: CredentialChangeKind,
        kindLabelAr: String,
        initialJournal: CredentialChangeJournalEntity,
        initialItems: List<com.example.domain.cards.BatchCredentialChange.ItemOutcome>,
        isResume: Boolean,
        generation: Long,
        api: MikroTikNativeApi,
        connection: RouterConnection,
        onSuccess: (Int) -> Unit,
        onError: (String) -> Unit,
    ) {
        val change = com.example.domain.cards.BatchCredentialChange
        val action = when (kind) {
            CredentialChangeKind.DELETE -> BatchCredentialChange.BulkAction.DELETE
            CredentialChangeKind.ENABLE -> BatchCredentialChange.BulkAction.ENABLE
            CredentialChangeKind.DISABLE -> BatchCredentialChange.BulkAction.DISABLE
            else -> error("runBulkUmOperation called with $kind")
        }
        fun deliverError(message: String) {
            repositoryScope.launch(AppDispatchers.main) { onError(message) }
        }
        val dao = credentialJournalDao
        if (dao == null) {
            deliverError(
                "سجل العمليات الجماعية غير متاح محلياً؛ لم يُكتب أي كرت على " +
                    "الراوتر حتى لا تُنفَّذ عملية جماعية دون سجل قابل للاستئناف"
            )
            return
        }
        val routerKey = RouterIdentity.of(connection)
        var journal = initialJournal
        var items = initialItems.toMutableList()

        suspend fun persistJournal(state: String, lastError: String = ""): Boolean {
            journal = journal.copy(
                state = state,
                lastError = lastError,
                updatedAt = System.currentTimeMillis(),
                itemsJson = encodeCredentialChangeItems(items.map { item ->
                    CredentialChangeItem(
                        oldName = item.oldName,
                        status = item.status.name,
                        error = item.error,
                    )
                }),
            )
            return runCatchingCancellable { dao.upsert(journal) }.isSuccess
        }
        fun publishProgress() {
            _credentialChangeProgress.value = CredentialChangeProgress(
                operationId = journal.operationId,
                kindLabelAr = kindLabelAr,
                done = items.count {
                    it.status == BatchCredentialChange.ItemStatus.APPLIED ||
                        it.status == BatchCredentialChange.ItemStatus.FAILED
                },
                total = items.size,
            )
        }
        publishProgress()

        // 1) Fresh router read before any write; ids and disabled flags
        // come from THIS read, never a stale local list.
        val freshRows = try {
            fetchUmUserRowsFresh(api)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            deliverError(
                "تعذر التحقق من كروت الراوتر قبل $kindLabelAr: " +
                    "${e.message ?: "خطأ غير معروف"}؛ لم يُكتب أي كرت"
            )
            return
        }
        if (!sessionGuard.isActive(generation)) {
            deliverError(
                "تغيّرت جلسة الاتصال أثناء التحقق قبل $kindLabelAr؛ لم يُكتب أي كرت"
            )
            return
        }
        val freshDisabledByName = freshRows.mapNotNull { row ->
            val name = (row["username"] ?: row["name"])
                ?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            name to isDisabledValue(row["disabled"])
        }.toMap()
        val idsByName = freshRows.mapNotNull { row ->
            val name = row["username"] ?: row["name"]
            val id = row[".id"]
            if (name != null && id != null) name to id else null
        }.toMap()
        // Fresh rows carry actual-profile only; keep the assigned profile
        // from the current list where the fresh read has none, so
        // publishing the reconciled list cannot blank expired cards.
        val currentByName = _userManagerUsers.value.associateBy { it.username }
        val freshUsers = mapUserManagerRows(freshRows).map { user ->
            if (user.profile.isBlank()) {
                user.copy(profile = currentByName[user.username]?.profile ?: "")
            } else {
                user
            }
        }

        // 2) Reconcile against the fresh read (pure domain logic).
        items = change.reconcileBulkItems(
            action = action,
            items = items,
            freshDisabledByName = freshDisabledByName,
            isResume = isResume,
        ).toMutableList()
        publishProgress()

        // 3) Write-ahead journal BEFORE the first router write.
        if (!persistJournal("IN_PROGRESS")) {
            deliverError(
                "تعذر حفظ سجل $kindLabelAr محلياً؛ لم يُكتب أي كرت على " +
                    "الراوتر. تحقق من مساحة التخزين ثم أعد المحاولة"
            )
            return
        }

        // 4) Sequential execution on the captured session only.
        var journalWriteFailed = false
        var lastPersistMs = System.currentTimeMillis()
        var stopReason: String? = null
        var cancelled = false
        fun markRemainingNotAttempted(fromIndex: Int, reason: String) {
            for (i in fromIndex until items.size) {
                if (items[i].status == BatchCredentialChange.ItemStatus.PENDING) {
                    items[i] = items[i].copy(
                        status = BatchCredentialChange.ItemStatus.NOT_ATTEMPTED, error = reason,
                    )
                }
            }
        }
        var index = 0
        while (index < items.size) {
            val item = items[index]
            if (item.status != BatchCredentialChange.ItemStatus.PENDING) {
                index++
                continue
            }
            if (credentialCancelRequested) {
                stopReason = "أُلغيت العملية قبل إكمالها"
                markRemainingNotAttempted(index, "أُلغيت قبل المحاولة")
                break
            }
            if (!sessionGuard.isActive(generation)) {
                stopReason = "تغيّرت جلسة الاتصال أثناء العملية"
                markRemainingNotAttempted(index, "تغيّرت الجلسة قبل المحاولة")
                break
            }
            try {
                val numbers = idsByName[item.oldName] ?: item.oldName
                when (action) {
                    BatchCredentialChange.BulkAction.DELETE ->
                        umWrite(api, "user/remove", mapOf("numbers" to numbers))
                    BatchCredentialChange.BulkAction.ENABLE -> umWrite(
                        api, "user/set",
                        mapOf("numbers" to numbers, "disabled" to "no"),
                    )
                    BatchCredentialChange.BulkAction.DISABLE -> umWrite(
                        api, "user/set",
                        mapOf("numbers" to numbers, "disabled" to "yes"),
                    )
                }
                items[index] = item.copy(
                    status = BatchCredentialChange.ItemStatus.APPLIED, error = "",
                )
            } catch (e: CancellationException) {
                items[index] = item.copy(
                    status = BatchCredentialChange.ItemStatus.UNKNOWN,
                    error = "انقطعت الجلسة أثناء الكتابة؛ قد تكون طُبّقت",
                )
                markRemainingNotAttempted(index + 1, "انقطعت الجلسة قبل المحاولة")
                stopReason = "انقطعت جلسة الاتصال أثناء العملية"
                cancelled = true
                break
            } catch (e: Exception) {
                val status = change.classifyWriteFailure(api.lastErrorWasTrap())
                items[index] = item.copy(
                    status = status,
                    error = (e.message ?: "خطأ غير معروف").take(200),
                )
                if (status == BatchCredentialChange.ItemStatus.UNKNOWN) {
                    // Ambiguous: RouterOS may have applied it. Stop and
                    // name the rest NOT_ATTEMPTED instead of pressing a
                    // weak router and under-counting reality.
                    markRemainingNotAttempted(
                        index + 1, "أُوقفت العملية بعد نتيجة غامضة",
                    )
                    stopReason = "أُوقفت العملية بعد مهلة/انقطاع غامض التنفيذ"
                    break
                }
                // Confirmed !trap: this card failed, the rest may proceed.
            }
            publishProgress()
            val now = System.currentTimeMillis()
            if (now - lastPersistMs >= 250) {
                lastPersistMs = now
                if (!persistJournal("IN_PROGRESS")) journalWriteFailed = true
            }
            index++
        }

        // 5) Finalise even when cancelled/session-changed.
        withContext(NonCancellable) {
            val applied = items.filter { it.status == BatchCredentialChange.ItemStatus.APPLIED }
            val complete = applied.size == items.size
            val summary = change.resultSummaryAr(
                kindLabelAr, items, journal.operationId,
            )
            val journalOk = persistJournal(
                if (complete) "COMPLETED" else "PARTIAL",
                lastError = if (complete) "" else summary.take(500),
            )
            val appliedNames = applied.map { it.oldName }.toSet()
            val reconciledUsers = freshUsers.mapNotNull { user ->
                if (user.username !in appliedNames) {
                    user
                } else when (action) {
                    BatchCredentialChange.BulkAction.DELETE -> null
                    BatchCredentialChange.BulkAction.ENABLE -> user.copy(active = true)
                    BatchCredentialChange.BulkAction.DISABLE -> user.copy(active = false)
                }
            }
            if (sessionGuard.isActive(generation)) {
                _userManagerUsers.value = reconciledUsers
            }
            runCatchingCancellable { cacheUserManagerSnapshot(connection, reconciledUsers) }
            val recordNote = runCatchingCancellable {
                reconcileBulkBatchRecords(
                    routerKey = routerKey,
                    action = action,
                    items = items,
                    operationId = journal.operationId,
                )
            }.getOrElse {
                " تحذير: تعذر تحديث سجل الدفعات المحلي بعد $kindLabelAr؛ " +
                    "تحقق من الكروت على الراوتر قبل إعادة طباعة أي دفعة."
            }
            insertActivityLog(
                kindLabelAr,
                "طُبّقت على ${applied.size} من ${items.size} كرت " +
                    "(${journal.operationId})" +
                    (stopReason?.let { " — $it" } ?: ""),
                connection.host,
            )
            val headline = stopReason?.let { "$it. " } ?: ""
            val journalNote = if (!journalOk || journalWriteFailed) {
                " تحذير: تعذر تحديث سجل العملية محلياً أثناء التنفيذ؛ " +
                    "تحقق من الكروت على الراوتر قبل أي محاولة جديدة."
            } else ""
            repositoryScope.launch(AppDispatchers.main) {
                if (complete) onSuccess(applied.size)
                else onError(headline + summary + recordNote + journalNote)
            }
            if (cancelled) throw CancellationException("bulk UM operation cancelled")
        }
    }

    /**
     * Brings generated-batch records in line with a bulk delete/toggle:
     * confirmed deletes leave the frozen record (count follows), confirmed
     * toggles update the frozen active flag, and unknown items mark their
     * batches stale so reprint/export demands explicit verification.
     */
    private suspend fun reconcileBulkBatchRecords(
        routerKey: String,
        action: com.example.domain.cards.BatchCredentialChange.BulkAction,
        items: List<com.example.domain.cards.BatchCredentialChange.ItemOutcome>,
        operationId: String,
    ): String {
        val change = com.example.domain.cards.BatchCredentialChange
        val batchDao = generatedBatchDao
            ?: return " تحذير: سجل الدفعات غير متاح لتحديثه بعد العملية؛" +
                " تحقق من الكروت على الراوتر قبل إعادة طباعة أي دفعة."
        val appliedNames = items
            .filter { it.status == BatchCredentialChange.ItemStatus.APPLIED }
            .map { it.oldName }.toSet()
        val unknownNames = items
            .filter { it.status == BatchCredentialChange.ItemStatus.UNKNOWN }
            .map { it.oldName }.toSet()
        if (appliedNames.isEmpty() && unknownNames.isEmpty()) return ""
        // UM operations must never rewrite a Hotspot batch record that
        // happens to share a card name.
        val batches = batchDao.getForRouter(routerKey).first()
            .filter { it.mode != CardBatchMode.HOTSPOT.name }
        var recordsUpdated = 0
        var staleMarked = 0
        for (batch in batches) {
            val cards = runCatching { batch.toCards() }.getOrNull() ?: continue
            val appliedHits = cards.filter { it.username in appliedNames }
            if (appliedHits.isNotEmpty()) {
                val newCards = cards.mapNotNull { card ->
                    if (card.username !in appliedNames) {
                        card
                    } else when (action) {
                        BatchCredentialChange.BulkAction.DELETE -> null
                        BatchCredentialChange.BulkAction.ENABLE -> card.copy(active = true)
                        BatchCredentialChange.BulkAction.DISABLE -> card.copy(active = false)
                    }
                }
                batchDao.update(
                    batch.copy(
                        count = newCards.size,
                        cardsJson = StoredCardsJson(encodeBatchCardsJson(newCards)),
                    )
                )
                recordsUpdated++
            }
            val unknownHits = cards.filter { it.username in unknownNames }
            if (unknownHits.isNotEmpty()) {
                credentialStaleDao?.upsert(
                    BatchCredentialStaleEntity(
                        batchId = batch.batchId,
                        routerKey = routerKey,
                        reason = "op:$operationId names:" +
                            unknownHits.joinToString(",") { it.username },
                    )
                )
                staleMarked++
            }
        }
        return buildString {
            if (recordsUpdated > 0) {
                append(" حُدّث سجل $recordsUpdated دفعة بنتيجة العملية.")
            }
            if (staleMarked > 0) {
                append(
                    " وُسمت $staleMarked دفعة بأن سجلها قديم غير مؤكد؛ " +
                        "لن تُطبع أو تُصدَّر إلا بعد تأكيد تحقق صريح."
                )
            }
        }
    }

    /**
     * Brings generated-batch records in line with a credential edit:
     * confirmed items rewrite the frozen cards (so reprint/export show the
     * NEW credential, printed-at preserved); unknown items mark their
     * batches stale so reprint/export demands explicit verification
     * instead of silently printing possibly-old credentials. Returns an
     * Arabic note for the result message (empty when nothing to warn).
     */
    private suspend fun reconcileGeneratedBatchRecords(
        routerKey: String,
        kind: CredentialChangeKind,
        items: List<com.example.domain.cards.BatchCredentialChange.ItemOutcome>,
        operationId: String,
    ): String {
        val change = com.example.domain.cards.BatchCredentialChange
        val batchDao = generatedBatchDao
            ?: return " تحذير: سجل الدفعات غير متاح لتحديثه بعد تغيير الاعتماد؛" +
                " تحقق من الكروت على الراوتر قبل إعادة طباعة أي دفعة."
        val applied = items.filter { it.status == com.example.domain.cards.BatchCredentialChange.ItemStatus.APPLIED }
        val unknown = items.filter { it.status == com.example.domain.cards.BatchCredentialChange.ItemStatus.UNKNOWN }
        if (applied.isEmpty() && unknown.isEmpty()) return ""
        val batches = batchDao.getForRouter(routerKey).first()
            .filter { it.mode != CardBatchMode.HOTSPOT.name }
        val staleDao = credentialStaleDao
        val existingStale = staleDao?.forRouter(routerKey)
            ?.associateBy { it.batchId } ?: emptyMap()
        var staleMarked = 0
        var recordsUpdated = 0
        for (batch in batches) {
            val cards = runCatching { batch.toCards() }.getOrNull() ?: continue
            val appliedHits = applied.filter { hit ->
                cards.any { it.username == hit.oldName }
            }
            val unknownHits = unknown.filter { hit ->
                cards.any {
                    it.username == hit.oldName ||
                        (kind == CredentialChangeKind.RENAME &&
                            it.username == hit.newName)
                }
            }
            if (appliedHits.isNotEmpty()) {
                val byOld = appliedHits.associateBy { it.oldName }
                val newCards = cards.map { card ->
                    val hit = byOld[card.username] ?: return@map card
                    when (kind) {
                        CredentialChangeKind.PASSWORD ->
                            card.copy(password = hit.newPassword)
                        CredentialChangeKind.RENAME ->
                            card.copy(username = hit.newName)
                        // Bulk kinds reconcile via reconcileBulkBatchRecords.
                        else -> card
                    }
                }
                batchDao.update(
                    batch.copy(
                        cardsJson = StoredCardsJson(encodeBatchCardsJson(newCards)),
                    )
                )
                recordsUpdated++
            }
            if (unknownHits.isNotEmpty()) {
                staleDao?.upsert(
                    BatchCredentialStaleEntity(
                        batchId = batch.batchId,
                        routerKey = routerKey,
                        reason = "op:$operationId names:" +
                            unknownHits.joinToString(",") { it.oldName },
                    )
                )
                staleMarked++
            } else if (appliedHits.isNotEmpty()) {
                // Clear a stale mark only when every name it was raised
                // for is now confirmed applied; a mark from another
                // operation on other cards of this batch must survive.
                val stale = existingStale[batch.batchId]
                val staleNames = stale?.reason
                    ?.substringAfter("names:", "")
                    ?.split(",")
                    ?.filter { it.isNotBlank() }
                    ?.toSet()
                    .orEmpty()
                if (stale != null && staleNames.isNotEmpty() &&
                    staleNames.all { name -> applied.any { it.oldName == name } }
                ) {
                    staleDao?.deleteById(batch.batchId)
                }
            }
        }
        return buildString {
            if (recordsUpdated > 0) {
                append(
                    " حُدّث سجل $recordsUpdated دفعة بالاعتماد الجديد، " +
                        "فإعادة طباعتها تطبع الجديد لا القديم."
                )
            }
            if (staleMarked > 0) {
                append(
                    " وُسمت $staleMarked دفعة بأن سجلها قديم غير مؤكد؛ " +
                        "لن تُطبع أو تُصدَّر إلا بعد تأكيد تحقق صريح."
                )
            }
        }
    }

    /** Same card JSON shape GeneratedBatchEntity.fromCards writes. */
    private fun encodeBatchCardsJson(cards: List<UserManagerUser>): String {
        val arr = JSONArray()
        cards.forEach { user ->
            arr.put(JSONObject().apply {
                put("username", user.username)
                put("password", user.password)
                put("profile", user.profile)
                put("comment", user.comment)
                put("active", user.active)
                put("uptimeUsed", user.uptimeUsed)
                put("serialNumber", user.serialNumber)
            })
        }
        return arr.toString()
    }

    fun deleteUserManagerUser(username: String, onSuccess: () -> Unit, onError: (String) -> Unit)  {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api == null) {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
                return@launchSessionBound
            }
            try {
                umWrite(api, "user/remove", mapOf("numbers" to (umResolveUserId(api, username) ?: username)))
                requireCurrent(generation)
                _userManagerUsers.update { it.filter { u -> u.username != username } }
                insertActivityLog("يوزر مانجر", "تم حذف مستخدم '${username}' من نظام اليوزر مانجر", capturedConnection?.host ?: "")
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                deliverIfCurrent(generation) { onError(e.message ?: "فشل حذف المستخدم على الراوتر") }
            }
        }
    }

    fun addUserManagerProfile(profile: UserManagerProfile, onSuccess: () -> Unit, onError: (String) -> Unit)  {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api == null) {
                deliverIfCurrent(generation) { onError(umRequiresNativeApiMessage()) }
                return@launchSessionBound
            }
            try {
                if (detectUmFlavor(api) == UmFlavor.V6) {
                    // ROS v6 stores validity/price on the profile, while usage quotas
                    // are separate limitations linked through profile-limitation.
                    if (profile.validity.isNotBlank() && !isRouterOsDuration(profile.validity)) {
                        throw IllegalArgumentException("الصلاحية يجب أن تكون بصيغة RouterOS مثل 10d أو 4w2d")
                    }
                    if (profile.uptimeLimit.isNotBlank() && profile.uptimeLimit != "unlimited" &&
                        !isRouterOsDuration(profile.uptimeLimit)) {
                        throw IllegalArgumentException("حد الوقت يجب أن يكون بصيغة RouterOS مثل 1h أو 4w2d")
                    }
                    val profParams = mutableMapOf(
                        "name" to profile.name,
                        "name-for-users" to profile.name,
                        "override-shared-users" to profile.sharedUsers.toString(),
                        "price" to profile.price.toString()
                    )
                    // Always sent: blank is the clear request, omitting
                    // it left the router default/old value while the
                    // app claimed «غير مضبوطة». If v6 rejects blank,
                    // the write fails explicitly instead of lying.
                    profParams["validity"] = profile.validity.trim()
                    umWrite(api, "profile/add", profParams)

                    val limParams = mutableMapOf("name" to "${profile.name}-lim")
                    if (profile.uptimeLimit.isNotBlank() && profile.uptimeLimit != "unlimited") {
                        limParams["uptime-limit"] = profile.uptimeLimit.trim()
                    }
                    if (profile.downloadLimit.isNotBlank() && profile.downloadLimit != "unlimited") {
                        limParams["download-limit"] = profile.downloadLimit.trim()
                    }
                    // Both limitation and profile-limitation are nested under /profile
                    // on ROS v6 (matches the profile/profile-limitation/print path used
                    // for reading above) — NOT top-level /tool/user-manager/limitation.
                    umWrite(api, "profile/limitation/add", limParams)

                    // Link profile <-> limitation using profile=/limitation= fields
                    // (NOT limitations[name] — that form does not exist in RouterOS).
                    umWrite(api, "profile/profile-limitation/add", mapOf(
                        "profile" to profile.name,
                        "limitation" to "${profile.name}-lim"
                    ))
                } else {
                    // Defensive fallback; unreachable while the v6 gate holds.
                    val params = mutableMapOf("name" to profile.name)
                    if (profile.validity.isNotEmpty()) params["validity"] = profile.validity
                    if (profile.price > 0) params["price"] = profile.price.toString()
                    if (profile.sharedUsers > 1) params["override-shared-users"] = profile.sharedUsers.toString()
                    umWrite(api, "profile/add", params)
                }
                val effectiveTemplate = persistTemplateLink(
                    profile.name, profile.templateName
                )
                val list = _userManagerProfiles.value.toMutableList()
                list.removeAll { it.name == profile.name }
                list.add(profile.copy(templateName = effectiveTemplate))
                requireCurrent(generation)
                _userManagerProfiles.value = list
                insertActivityLog("يوزر مانجر بروفايل", "تم إضافة باقة يوزر مانجر جديدة '${profile.name}' على الراوتر", capturedConnection?.host ?: "")
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                deliverIfCurrent(generation) { onError(e.message ?: "فشل إضافة الباقة على الراوتر") }
            }
        }
    }

    fun updateUserManagerProfile(oldName: String, updatedProfile: UserManagerProfile, onSuccess: () -> Unit, onError: (String) -> Unit)  {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api == null) {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
                return@launchSessionBound
            }
            try {
                var matchedBase: String? = null
                val pid = run {
                    var id: String? = null
                    try {
                        id = api.execute("/tool/user-manager/profile/print")
                            .firstOrNull { it["name"] == oldName }?.get(".id")
                        if (id != null) matchedBase = "/tool/user-manager"
                    } catch (_: Exception) {}
                    id ?: oldName
                }
                // Fall back to the connection-detected base if the profile lookup above
                // didn't find a match on either menu (e.g. renaming right after creation).
                val isV6 = (matchedBase ?: "/tool/user-manager") == "/tool/user-manager"
                if (isV6) {
                    // ROS v6 stores profile validity/price on the profile and usage quotas
                    // on a separate limitation linked through profile-limitation.
                    if (updatedProfile.validity.isNotBlank() && !isRouterOsDuration(updatedProfile.validity)) {
                        throw IllegalArgumentException("الصلاحية يجب أن تكون بصيغة RouterOS مثل 10d أو 4w2d")
                    }
                    if (updatedProfile.uptimeLimit.isNotBlank() && updatedProfile.uptimeLimit != "unlimited" &&
                        !isRouterOsDuration(updatedProfile.uptimeLimit)) {
                        throw IllegalArgumentException("حد الوقت يجب أن يكون بصيغة RouterOS مثل 1h أو 4w2d")
                    }
                    val profileParams = mutableMapOf(
                        "numbers" to pid,
                        "name" to updatedProfile.name,
                        "name-for-users" to updatedProfile.name,
                        "override-shared-users" to updatedProfile.sharedUsers.toString(),
                        "price" to updatedProfile.price.toString()
                    )
                    // Always sent (blank = clear request); see add path.
                    profileParams["validity"] = updatedProfile.validity.trim()
                    umWrite(api, "profile/set", profileParams)
                    val links = api.execute("/tool/user-manager/profile/profile-limitation/print")
                    val link = links.firstOrNull { it["profile"] == oldName || it["profile"] == updatedProfile.name }
                    val limitations = mutableMapOf(
                        "uptime-limit" to if (updatedProfile.uptimeLimit.isBlank() || updatedProfile.uptimeLimit == "unlimited") "0s" else updatedProfile.uptimeLimit.trim(),
                        "download-limit" to if (updatedProfile.downloadLimit.isBlank() || updatedProfile.downloadLimit == "unlimited") "0B" else updatedProfile.downloadLimit.trim()
                    )
                    if (link != null) {
                        val limId = link["limitation"]
                        val limitationRow = limId?.let { lim ->
                            api.execute("/tool/user-manager/profile/limitation/print").firstOrNull { it["name"] == lim }
                        }
                        if (limitationRow != null && limId != null && limitations.isNotEmpty()) {
                            umWrite(api, "profile/limitation/set", limitations + mapOf("numbers" to (limitationRow[".id"] ?: limId)))
                        }
                        if (link["profile"] != updatedProfile.name) {
                            umWrite(api, "profile/profile-limitation/set", mapOf("numbers" to (link[".id"] ?: ""), "profile" to updatedProfile.name))
                        }
                    } else if ((updatedProfile.uptimeLimit.isNotBlank() && updatedProfile.uptimeLimit != "unlimited") ||
                        (updatedProfile.downloadLimit.isNotBlank() && updatedProfile.downloadLimit != "unlimited")) {
                        val limName = "${updatedProfile.name}-lim"
                        umWrite(api, "profile/limitation/add", limitations + mapOf("name" to limName))
                        umWrite(api, "profile/profile-limitation/add", mapOf("profile" to updatedProfile.name, "limitation" to limName))
                    }
                } else {
                    // Defensive fallback; unreachable while the v6 gate holds.
                    val params = mutableMapOf("numbers" to pid, "name" to updatedProfile.name)
                    if (updatedProfile.validity.isNotEmpty()) params["validity"] = updatedProfile.validity
                    if (updatedProfile.price > 0) params["price"] = updatedProfile.price.toString()
                    if (updatedProfile.sharedUsers > 1) params["override-shared-users"] = updatedProfile.sharedUsers.toString()
                    umWrite(api, "profile/set", params)
                }
                val effectiveTemplate = persistTemplateLink(
                    updatedProfile.name, updatedProfile.templateName,
                    oldProfileName = oldName,
                )
                requireCurrent(generation)
                _userManagerProfiles.update { list ->
                    list.map {
                        if (it.name == oldName) {
                            updatedProfile.copy(templateName = effectiveTemplate)
                        } else {
                            it
                        }
                    }
                }
                insertActivityLog("يوزر مانجر بروفايل", "تم تحديث باقة يوزر مانجر '${updatedProfile.name}'", capturedConnection?.host ?: "")
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                deliverIfCurrent(generation) { onError(e.message ?: "فشل تحديث الباقة على الراوتر") }
            }
        }
    }

    /**
     * Deletes a UM profile plus its v6 limitation link/limitation.
     * Cleanup is staged and declared: if reading or removing the link
     * or limitation fails, the profile itself is NOT deleted and the
     * error names the failed cleanup step (no silent orphans); if the
     * profile removal fails after cleanup succeeded, the error says
     * cleanup already happened so the operator can verify in WinBox.
     */
    fun deleteUserManagerProfile(profileName: String, onSuccess: () -> Unit, onError: (String) -> Unit)  {
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api == null) {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
                return@launchSessionBound
            }
            var cleanupDone = false
            try {
                val profileRows = printWithProplist(
                    api, "/tool/user-manager/profile/print", ".id,name",
                )
                val pid = profileRows
                    .firstOrNull { it["name"] == profileName }?.get(".id")
                    ?: throw IOException(
                        "الباقة «$profileName» غير موجودة على الراوتر عند " +
                            "المزامنة الطازجة؛ لم يُحذف شيء"
                    )
                // On ROS v6 the profile's limitation + profile-limitation
                // link are separate objects — remove them first, and
                // abort the whole delete if cleanup cannot be confirmed.
                if (detectUmFlavor(api) == UmFlavor.V6) {
                    val link = try {
                        printWithProplist(
                            api,
                            "/tool/user-manager/profile/profile-limitation/print",
                            ".id,profile,limitation",
                        ).firstOrNull { it["profile"] == profileName }
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                        throw IOException(
                            "فشل تنظيف باقة «$profileName»: تعذر قراءة رابط " +
                                "القيود (${e.message})؛ لم تُحذف الباقة",
                            e,
                        )
                    }
                    if (link != null) {
                        try {
                            umWrite(
                                api, "profile/profile-limitation/remove",
                                mapOf("numbers" to (link[".id"] ?: "")),
                            )
                        } catch (e: Exception) {
                            if (e is kotlinx.coroutines.CancellationException) throw e
                            throw IOException(
                                "فشل تنظيف باقة «$profileName»: تعذر حذف " +
                                    "رابط القيود (${e.message})؛ لم تُحذف الباقة",
                                e,
                            )
                        }
                        val limName = link["limitation"]
                        val limId = limName?.let { lim ->
                            try {
                                printWithProplist(
                                    api,
                                    "/tool/user-manager/profile/limitation/print",
                                    ".id,name",
                                ).firstOrNull { it["name"] == lim }?.get(".id")
                            } catch (e: Exception) {
                                if (e is kotlinx.coroutines.CancellationException) throw e
                                throw IOException(
                                    "فشل تنظيف باقة «$profileName»: حُذف رابط " +
                                        "القيود لكن تعذر قراءة قيد «$lim» " +
                                        "(${e.message})؛ لم تُحذف الباقة، " +
                                        "تحقق من القيود في WinBox",
                                    e,
                                )
                            }
                        }
                        if (limId != null) {
                            try {
                                umWrite(
                                    api, "profile/limitation/remove",
                                    mapOf("numbers" to limId),
                                )
                            } catch (e: Exception) {
                                if (e is kotlinx.coroutines.CancellationException) throw e
                                throw IOException(
                                    "فشل تنظيف باقة «$profileName»: حُذف رابط " +
                                        "القيود لكن تعذر حذف القيد «$limName» " +
                                        "(${e.message})؛ لم تُحذف الباقة، " +
                                        "تحقق من القيود في WinBox",
                                    e,
                                )
                            }
                        }
                    }
                    cleanupDone = true
                }
                try {
                    umWrite(api, "profile/remove", mapOf("numbers" to pid))
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    throw IOException(
                        if (cleanupDone) {
                            "نُظّفت قيود باقة «$profileName» لكن فشل حذف " +
                                "الباقة نفسها (${e.message})؛ الباقة ما تزال " +
                                "على الراوتر دون قيودها، تحقق في WinBox"
                        } else {
                            "فشل حذف باقة «$profileName»: ${e.message}"
                        },
                        e,
                    )
                }
                requireCurrent(generation)
                _userManagerProfiles.update { it.filter { p -> p.name != profileName } }
                insertActivityLog("يوزر مانجر بروفايل", "تم حذف باقة يوزر مانجر '${profileName}'", capturedConnection?.host ?: "")
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) { onError(e.message ?: "فشل حذف الباقة على الراوتر") }
            }
        }
    }

    fun importUserManagerProfiles(onSuccess: (Int) -> Unit, onError: (String) -> Unit) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            val conn = capturedConnection
            val host = conn?.host ?: ""

            if (api != null && _isConnected.value) {
                try {
                    val umProfList = confirmedRows(api, "$umBase/profile/print")
                    if (umProfList.isNullOrEmpty()) {
                        insertActivityLog("باقات اليوزر مانجر", api.lastError
                            ?: "الراوتر لم يرجع أي باقات — تأكد من وجود باقات في User Manager على الراوتر",
                            capturedConnection?.host ?: "")
                    }
                    val limitations = if (umProfList.isNullOrEmpty()) emptyMap()
                        else umReadProfileLimitations(api)

                    if (umProfList != null) {
                        val fetchedProfiles = umProfList.map { p ->
                            val name = p["name"] ?: p["name-for-users"] ?: "default"
                            val lim = limitations[name] ?: emptyMap()
                            UserManagerProfile(
                                name = name,
                                validity = p["validity"]?.takeIf { it.isNotBlank() } ?: "",
                                price = p["price"]?.toDoubleOrNull()?.toInt() ?: 0,
                                downloadLimit = lim["download-limit"] ?: lim["transfer-limit"] ?: lim["rate-limit-rx"] ?: p["download-limit"] ?: "unlimited",
                                uptimeLimit = lim["uptime-limit"] ?: lim["uptime"] ?: p["uptime-limit"] ?: "unlimited",
                                templateName = linkedTemplateName(name),
                                sharedUsers = p["override-shared-users"]?.toIntOrNull() ?: 1
                            )
                        }
                        requireCurrent(generation)
                        _userManagerProfiles.value = fetchedProfiles
                        if (conn != null) cacheDao.replaceUserManagerProfiles(
                            RouterIdentity.of(conn),
                            fetchedProfiles.map {
                            CachedUserManagerProfile(
                                routerKey = RouterIdentity.of(conn),
                                name = it.name,
                                routerHost = host,
                                validity = it.validity,
                                price = it.price,
                                sharedUsers = it.sharedUsers,
                                downloadLimit = it.downloadLimit,
                                uptimeLimit = it.uptimeLimit,
                                templateName = it.templateName
                            )
                            }
                        )
                        insertActivityLog("استيراد باقات", "تم استيراد ${fetchedProfiles.size} باقة يوزرمانجر من الراوتر مباشرة", host)
                        deliverIfCurrent(generation) { onSuccess(fetchedProfiles.size) }
                        return@launchSessionBound
                    }
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    OperationTelemetry.record(
                        event = OperationTelemetry.Event.SYNC_RESULT,
                        operation = OperationTelemetry.Operation.USER_MANAGER_PROFILES_SYNC,
                        outcome = OperationTelemetry.Outcome.PARTIAL,
                        errorClass = OperationTelemetry.classify(e),
                        transport = OperationTelemetry.Transport.NATIVE_API,
                        routerOsMajor = rosMajor,
                        minIntervalMs = 60_000
                    )
                }
            }

            // Router returned no profiles — report honestly; never fabricate built-ins
            if (api == null || !_isConnected.value) {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر") }
            } else {
                insertActivityLog("استيراد باقات", "الراوتر لم يرجع أي باقات يوزرمانجر", host)
                deliverIfCurrent(generation) { onError("الراوتر لم يرجع أي باقات — أنشئ الباقات في User Manager على الراوتر أولاً") }
            }
        }
    }

    /**
     * Adds exactly [users] (1..N) to User Manager through the bounded
     * parallel pool and reports back the cards the router actually
     * accepted AND profile-linked. [onSuccess] fires only when every
     * requested card is printable; otherwise [onError] receives the real
     * reasons together with the printable subset. Failed/unlinked cards
     * are never returned for print/sale.
     */
    fun batchAddUserManagerUsers(
        users: List<UserManagerUser>,
        batchName: String,
        onSuccess: (List<UserManagerUser>) -> Unit,
        onError: (String, List<UserManagerUser>) -> Unit,
        sessionCount: Int = ParallelBatchConfig.DEFAULT_SESSIONS,
        extensionSpec: SequentialExtensionSpec? = null
    ) {
        launchParallelCardBatch(
            initialCards = users.map { ParallelCard(it.username, it.password, it.profile) },
            mode = CardBatchMode.USER_MANAGER,
            batchName = batchName,
            sessionCount = sessionCount,
            resumeJournal = null,
            extensionSpec = extensionSpec,
            onSuccess = onSuccess,
            onError = onError
        )
    }

    /**
     * Hotspot counterpart of [batchAddUserManagerUsers] (voucher printer):
     * same pool, same journal, same printable-only rule. The hotspot
     * profile rides on `user/add`, so a created card is immediately usable.
     */
    fun batchAddHotspotUsers(
        users: List<HotspotUser>,
        batchName: String,
        onSuccess: (List<HotspotUser>) -> Unit,
        onError: (String, List<HotspotUser>) -> Unit,
        sessionCount: Int = ParallelBatchConfig.DEFAULT_SESSIONS
    ) {
        val byName = users.associateBy { it.name }
        launchParallelCardBatch(
            initialCards = users.map { ParallelCard(it.name, it.password, it.profile) },
            mode = CardBatchMode.HOTSPOT,
            batchName = batchName,
            sessionCount = sessionCount,
            resumeJournal = null,
            onSuccess = { printable ->
                onSuccess(printable.mapNotNull { byName[it.username] })
            },
            onError = { message, printable ->
                onError(message, printable.mapNotNull { byName[it.username] })
            }
        )
    }

    /**
     * Resumes/reconciles an interrupted batch from its journal without
     * duplicating cards: the router state is re-read once, cards already
     * present with the same password are adopted (linked ones need no
     * write, unlinked ones get only the profile link), missing cards are
     * created, and a name owned by a different password is refused.
     * Refuses journals from another router identity and legacy voucher
     * journals whose menu (hotspot vs User Manager) is unknowable.
     */
    fun resumeBatchJournal(
        batchId: String,
        onSuccess: (List<UserManagerUser>) -> Unit,
        onError: (String, List<UserManagerUser>) -> Unit,
        sessionCount: Int = ParallelBatchConfig.DEFAULT_SESSIONS
    ) {
        val dao = batchJournalDao
        if (dao == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError("سجل الدفعات غير متاح في هذه الجلسة", emptyList())
            }
            return
        }
        repositoryScope.launch {
            val journal = runCatchingCancellable { dao.byId(batchId) }.getOrNull()
            if (journal == null) {
                launch(AppDispatchers.main) {
                    onError("لم يُعثر على سجل الدفعة $batchId", emptyList())
                }
                return@launch
            }
            if (journal.state != "IN_PROGRESS") {
                launch(AppDispatchers.main) {
                    onError("الدفعة $batchId منتهية أصلاً (${journal.state})", emptyList())
                }
                return@launch
            }
            // Legacy voucher journals (pre-parallel) did not record their
            // menu; guessing hotspot vs User Manager could write to the
            // wrong menu, so those stay manual-reconciliation only.
            val legacyVoucher = journal.batchId.startsWith("VOUCHER-") &&
                !journal.batchId.startsWith("VOUCHER-HS-") &&
                !journal.batchId.startsWith("VOUCHER-UM-")
            val mode = runCatching { CardBatchMode.valueOf(journal.mode) }.getOrNull()
            if (legacyVoucher || mode == null) {
                launch(AppDispatchers.main) {
                    onError(
                        "سجل الدفعة $batchId من إصدار سابق لا يحدد نوع الكروت (هوتسبوت أم " +
                            "User Manager)؛ صالِح كروته يدوياً من قائمة الكروت ثم أخفِ السجل",
                        emptyList()
                    )
                }
                return@launch
            }
            val cards = journal.cards().map {
                ParallelCard(it.username, it.password, it.profile)
            }
            if (cards.isEmpty()) {
                launch(AppDispatchers.main) {
                    onError("سجل الدفعة $batchId لا يحوي كروتاً قابلة للاستئناف", emptyList())
                }
                return@launch
            }
            launchParallelCardBatch(
                initialCards = cards,
                mode = mode,
                batchName = journal.batchId,
                sessionCount = sessionCount,
                resumeJournal = journal,
                onSuccess = onSuccess,
                onError = onError
            )
        }
    }

    /** One prefetch: existing users intersecting the batch + live profiles. */
    private data class BatchPrefetch(
        val existing: Map<String, ExistingVoucherUser>,
        val profiles: Set<String>,
        val customer: String,
        val allExistingNames: Set<String> = emptySet()
    )

    /**
     * Reads the router state the batch needs exactly once on the main
     * session — existing users (duplicate prevention / resume adoption),
     * live profiles, and the User Manager customer — instead of querying
     * per card. Throws before any router write when the state cannot be
     * verified; a batch that cannot prove it will not duplicate must not
     * start writing.
     */
    private fun prefetchBatchState(
        api: MikroTikNativeApi,
        mode: CardBatchMode,
        usernames: Set<String>,
        connection: RouterConnection
    ): BatchPrefetch = when (mode) {
        CardBatchMode.USER_MANAGER -> {
            val profiles = printWithProplist(
                api, "/tool/user-manager/profile/print", "name",
            )
                .mapNotNull { it["name"]?.takeIf { name -> name.isNotBlank() } }
                .toSet()
            if (profiles.isEmpty()) {
                throw IOException(
                    "الراوتر لم يرجع أي باقات User Manager؛ تأكد من تثبيت حزمة " +
                        "user-manager وإنشاء باقة أولاً. لم يُنشأ أي كرت"
                )
            }
            val userRows = printWithProplist(
                api, "/tool/user-manager/user/print",
                ".id,username,password,actual-profile",
            )
            val existing = userRows
                .mapNotNull { row ->
                    val name = row["name"] ?: row["username"]
                    if (name != null && name in usernames) {
                        name to row.toExistingVoucherUser(mode)
                    } else {
                        null
                    }
                }.toMap()
            BatchPrefetch(
                existing, profiles,
                umResolveCustomer(api, RouterIdentity.of(connection)),
                allExistingNames = userRows
                    .mapNotNull { it["name"] ?: it["username"] }
                    .filter { it.isNotBlank() }.toSet()
            )
        }
        CardBatchMode.HOTSPOT -> {
            val profiles = printWithProplist(
                api, "/ip/hotspot/user/profile/print", "name",
            )
                .mapNotNull { it["name"]?.takeIf { name -> name.isNotBlank() } }
                .toSet()
            if (profiles.isEmpty()) {
                throw IOException(
                    "الراوتر لم يرجع أي باقات هوتسبوت؛ أنشئ باقة أولاً. لم يُنشأ أي كرت"
                )
            }
            val userRows = printWithProplist(
                api, "/ip/hotspot/user/print", ".id,name,password,profile",
            )
            val existing = userRows
                .mapNotNull { row ->
                    val name = row["name"]
                    if (name != null && name in usernames) {
                        name to row.toExistingVoucherUser(mode)
                    } else {
                        null
                    }
                }.toMap()
            BatchPrefetch(
                existing, profiles, customer = "",
                allExistingNames = userRows
                    .mapNotNull { it["name"] }
                    .filter { it.isNotBlank() }.toSet()
            )
        }
    }

    /**
     * Shared parallel batch runner for User Manager, hotspot and resume.
     *
     * Order of operations is safety-critical:
     *  1. validate + single-batch guard + capture session generation;
     *  2. one prefetch on the main session (no writes yet);
     *  3. write-ahead journal IN_PROGRESS (failure aborts before writes);
     *  4. pool of [sessionCount] fresh logins on the same transport,
     *     workers create then link, journal/progress throttled;
     *  5. final journal state persisted in NonCancellable — COMPLETED /
     *     PARTIAL, or back to IN_PROGRESS when cancelled so the batch can
     *     be resumed from its journal without duplicates.
     */
    private fun launchParallelCardBatch(
        initialCards: List<ParallelCard>,
        mode: CardBatchMode,
        batchName: String,
        sessionCount: Int,
        resumeJournal: BatchJournalEntity?,
        onSuccess: (List<UserManagerUser>) -> Unit,
        onError: (String, List<UserManagerUser>) -> Unit,
        extensionSpec: SequentialExtensionSpec? = null
    ) {
        // Reassigned only by sequential extension after the prefetch
        // (same count/order/indices), before the journal is written.
        var cards = initialCards
        fun deliverError(message: String) {
            repositoryScope.launch(AppDispatchers.main) { onError(message, emptyList()) }
        }
        // Pre-write validation: a card with no profile would be created and
        // orphaned unlinked, and a duplicated username would print twice
        // for one router card. Reject the whole batch before any write
        // Resume journals are held to the same rule: a duplicated name
        // could otherwise print one router card twice.
        val validationError = when {
            cards.isEmpty() -> "لم يتم إدخال عدد صالح للكروت"
            cards.any { it.username.isBlank() } ->
                "يوجد كرت بلا اسم مستخدم؛ لم يُنشأ أي كرت"
            cards.any { it.profile.isBlank() } ->
                "يوجد كرت بلا باقة مختارة؛ لم يُنشأ أي كرت"
            // An empty password is a deliberate User Manager credential
            // (username-only login, confirmed as 0-bit before creation and
            // printed as «بدون كلمة مرور»); hotspot cards keep requiring
            // one. A whitespace-only password is neither and is refused
            // in both modes instead of being trimmed into a different one.
            cards.any { it.password.isNotEmpty() && it.password.isBlank() } ->
                "يوجد كرت كلمة مروره مسافات فقط؛ لم يُنشأ أي كرت"
            mode == CardBatchMode.HOTSPOT && cards.any { it.password.isEmpty() } ->
                "يوجد كرت هوتسبوت بلا كلمة مرور؛ لن يُنشأ أو يُطبع باعتماد مخترع"
            cards.distinctBy { it.username }.size != cards.size ->
                "أسماء الكروت مكررة داخل الدفعة أو سجلها؛ لم يُنشأ أي كرت ولن يُطبع اعتماد مرتين"
            else -> null
        }
        if (validationError != null) {
            deliverError(validationError)
            return
        }
        if (isCredentialInFlight()) {
            deliverError(
                "عملية تغيير اعتماد دفعة جارية حالياً؛ انتظر انتهاءها أو ألغها " +
                    "أولاً حتى لا تتداخل الكتابات على جدول الكروت نفسه"
            )
            return
        }
        if (!claimRouterWrite("batch")) {
            deliverError("دفعة كروت جارية حالياً؛ انتظر انتهاءها أو ألغها أولاً")
            return
        }
        val session = captureSession()
        val connection = _currentConnection.value
        if (session == null || connection == null ||
            !sessionGuard.isActive(session.first)
        ) {
            releaseRouterWrite("batch")
            deliverError("غير متصل بالراوتر")
            return
        }
        val (generation, mainApi) = session
        if (resumeJournal != null &&
            resumeJournal.routerKey != RouterIdentity.of(connection)
        ) {
            releaseRouterWrite("batch")
            deliverError(
                "سجل الدفعة ${resumeJournal.batchId} يخص راوتراً آخر؛ " +
                    "اتصل بذلك الراوتر لاستئنافه حتى لا تُكتب كروته هنا"
            )
            return
        }

        val operationId = OperationTelemetry.newOperationId()
        val startedAt = OperationTelemetry.elapsedRealtime()
        _batchProgress.value = ParallelBatchProgress(
            total = cards.size, linked = 0, failed = 0,
            createdAwaitingProfile = 0, sessionsActive = 0,
            phase = ParallelBatchPhase.ADDING
        )

        val job = repositoryScope.launch(start = kotlinx.coroutines.CoroutineStart.LAZY) {
            // Journal state mirrors engine outcomes; guarded by its own
            // lock because workers report concurrently.
            val priorByName = resumeJournal?.cards()
                ?.associateBy { it.username } ?: emptyMap()
            val journalCards = cards.map { card ->
                val prior = priorByName[card.username]
                JournalCard(
                    username = card.username,
                    password = card.password,
                    profile = card.profile,
                    status = prior?.status ?: JournalCardStatus.PENDING,
                    error = prior?.error ?: ""
                )
            }.toTypedArray()
            val journalLock = Any()
            val journalMutex = Mutex()
            val lastJournalWriteMs = AtomicLong(0)
            val journalWriteFailed = AtomicBoolean(false)
            val journalIntervalMs = if (cards.size > 1000) 1000L else 250L
            val journalCreatedAt = resumeJournal?.createdAt ?: System.currentTimeMillis()

            suspend fun persistJournal(
                state: String, force: Boolean = false,
                enqueueOutbox: Boolean = false
            ): Boolean {
                val dao = batchJournalDao ?: return false
                val now = System.currentTimeMillis()
                if (!force && now - lastJournalWriteMs.get() < journalIntervalMs) return true
                return journalMutex.withLock {
                    // Re-check under the lock: another worker may have just
                    // written while this one waited.
                    val lockedNow = System.currentTimeMillis()
                    if (!force && lockedNow - lastJournalWriteMs.get() < journalIntervalMs) {
                        return@withLock true
                    }
                    val snapshot = synchronized(journalLock) { journalCards.toList() }
                    val journalEntity = BatchJournalEntity(
                        batchId = batchName,
                        routerKey = RouterIdentity.of(connection),
                        routerHost = connection.host,
                        profileName = resumeJournal?.profileName
                            ?: cards.firstOrNull()?.profile ?: "",
                        mode = mode.name,
                        state = state,
                        createdAt = journalCreatedAt,
                        updatedAt = System.currentTimeMillis(),
                        cardsJson = encodeJournalCards(snapshot)
                    )
                    val ok = runCatchingCancellable {
                        val outboxDao = cardOutboxDao
                        if (outboxDao == null) {
                            dao.upsert(journalEntity)
                        } else {
                            // Outbox pattern: journal + pending-operation row
                            // in ONE Room transaction. The operationId is
                            // minted once per batch and reused across every
                            // retry/resume (local idempotency key); no router
                            // or card credential is stored in the outbox.
                            val existing = outboxDao.byBatchId(batchName)
                            val operationId = existing?.operationId
                                ?: UUID.randomUUID().toString()
                            activeOutboxOperationId = operationId
                            val outboxState = when {
                                outboxCancelledByUser &&
                                    state == "IN_PROGRESS" -> CardOutboxState.CANCELLED
                                state == "COMPLETED" -> CardOutboxState.DONE
                                state == "PARTIAL" -> CardOutboxState.FAILED_NEEDS_USER
                                else -> CardOutboxState.PENDING
                            }
                            outboxDao.upsertJournalAndOutbox(
                                journalEntity,
                                CardOutboxEntity(
                                    operationId = operationId,
                                    batchId = batchName,
                                    routerKey = RouterIdentity.of(connection),
                                    state = outboxState.name,
                                    attempts = existing?.attempts ?: 0,
                                    lastError = when (outboxState) {
                                        CardOutboxState.PENDING ->
                                            "بانتظار إكمال الدفعة على الراوتر نفسه دون تكرار"
                                        CardOutboxState.FAILED_NEEDS_USER ->
                                            "انتهت الدفعة جزئياً؛ راجع الكروت الفاشلة يدوياً"
                                        CardOutboxState.CANCELLED ->
                                            "ألغيتَ الاتصال؛ الاستئناف اليدوي متاح دون تكرار"
                                        else -> ""
                                    },
                                    createdAt = existing?.createdAt
                                        ?: System.currentTimeMillis(),
                                    updatedAt = System.currentTimeMillis()
                                )
                            )
                            // Wake-up worker only once the batch is no longer
                            // running in-process: cancelled/incomplete batches
                            // get a KEEP unique worker; completed ones don't.
                            if (enqueueOutbox && state == "IN_PROGRESS" &&
                                !outboxCancelledByUser
                            ) {
                                runCatching {
                                    CardOutboxScheduler.enqueue(context, operationId)
                                }
                            }
                        }
                    }.isSuccess
                    if (ok) lastJournalWriteMs.set(System.currentTimeMillis())
                    else journalWriteFailed.set(true)
                    ok
                }
            }

            fun printableUsers(): List<UserManagerUser> {
                // By index, never by name set: journalCards[i] is the outcome
                // of cards[i], so a duplicated name can never pull a failed
                // twin into the printable list.
                val okIndices = synchronized(journalLock) {
                    journalCards.indices.filter { index ->
                        journalCards[index].printable &&
                            // Empty-password printing is a User Manager
                            // shape only; a hotspot journal card without
                            // a password never reaches paper.
                            (mode == CardBatchMode.USER_MANAGER ||
                                journalCards[index].password.isNotEmpty())
                    }
                }
                return okIndices.map { index ->
                    val card = cards[index]
                    UserManagerUser(
                        username = card.username, password = card.password,
                        profile = card.profile, active = true,
                        uptimeUsed = "0s", downloadLimit = "unlimited"
                    )
                }
            }

            fun recordTelemetry(outcome: OperationTelemetry.Outcome, affected: Int) {
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.USER_MANAGER_BATCH_RESULT,
                    operation = OperationTelemetry.Operation.USER_MANAGER_BATCH,
                    operationId = operationId,
                    outcome = outcome,
                    errorClass = if (outcome == OperationTelemetry.Outcome.SUCCESS) {
                        null
                    } else {
                        OperationTelemetry.ErrorClass.ROUTER_REJECTED
                    },
                    transport = if (connection.useSsl) {
                        OperationTelemetry.Transport.NATIVE_API_SSL
                    } else {
                        OperationTelemetry.Transport.NATIVE_API
                    },
                    requestedCount = cards.size,
                    affectedCount = affected,
                    routerOsMajor = rosMajor,
                    durationMs = OperationTelemetry.elapsedRealtime() - startedAt
                )
            }

            try {
                // 0) Resume safety: re-read the journal after the batch guard
                // and session capture. If it completed, changed, or vanished
                // since the caller read it, refuse instead of acting on a
                // stale snapshot.
                if (resumeJournal != null) {
                    val fresh = batchJournalDao?.let {
                        runCatchingCancellable { it.byId(resumeJournal.batchId) }.getOrNull()
                    }
                    if (fresh == null || fresh.state != "IN_PROGRESS" ||
                        fresh.updatedAt != resumeJournal.updatedAt ||
                        fresh.routerKey != resumeJournal.routerKey ||
                        fresh.cards() != resumeJournal.cards()
                    ) {
                        recordTelemetry(OperationTelemetry.Outcome.FAILURE, 0)
                        deliverIfCurrent(generation) {
                            onError(
                                "تغيّرت حالة سجل الدفعة ${resumeJournal.batchId} منذ قراءته " +
                                    "(اكتمل أو عُدّل أو حُذف)؛ لم يُستأنف ولم يُكتب أي كرت. " +
                                    "حدّث قائمة الدفعات غير المكتملة ثم حاول مجدداً",
                                emptyList()
                            )
                        }
                        return@launch
                    }
                }
                // 1) One prefetch on the main session; no writes yet.
                val prefetch = try {
                    prefetchBatchState(mainApi, mode, cards.map { it.username }.toSet(), connection)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    recordTelemetry(OperationTelemetry.Outcome.FAILURE, 0)
                    deliverIfCurrent(generation) {
                        onError(
                            "تعذر التحقق من حالة الراوتر قبل الإنشاء: " +
                                "${e.message ?: "خطأ غير معروف"}؛ لم يُنشأ أي كرت",
                            emptyList()
                        )
                    }
                    return@launch
                }
                val missingProfiles = cards.map { it.profile }.toSet() - prefetch.profiles
                if (missingProfiles.isNotEmpty()) {
                    recordTelemetry(OperationTelemetry.Outcome.FAILURE, 0)
                    deliverIfCurrent(generation) {
                        onError(
                            "الباقة غير موجودة على الراوتر: " +
                                missingProfiles.joinToString("، ") +
                                "؛ لم يُنشأ أي كرت",
                            emptyList()
                        )
                    }
                    return@launch
                }

                // 1b) Sequential extension race closure: a name created
                // on the router between the UI's fresh sync and this
                // prefetch (another operator/device) is replaced in
                // place with the next free sequential name, so the
                // requested count completes and no unused card is ever
                // recreated. Only with an explicit spec and never on
                // resume; failure here is before journal and writes.
                if (extensionSpec != null && resumeJournal == null) {
                    when (val extended = replaceCollidingSequential(
                        cards = cards,
                        existingNames = prefetch.allExistingNames,
                        spec = extensionSpec,
                        maxNameLength = CredentialStrength.UM_MAX_NAME_LENGTH
                    )) {
                        is SequentialExtensionResult.Failure -> {
                            recordTelemetry(OperationTelemetry.Outcome.FAILURE, 0)
                            deliverIfCurrent(generation) {
                                onError(extended.reasonAr, emptyList())
                            }
                            return@launch
                        }
                        is SequentialExtensionResult.Success -> {
                            if (extended.replacedCount > 0) {
                                cards = extended.cards
                                synchronized(journalLock) {
                                    extended.cards.forEachIndexed { index, card ->
                                        val prior = journalCards[index]
                                        if (prior.username != card.username) {
                                            journalCards[index] = JournalCard(
                                                username = card.username,
                                                password = card.password,
                                                profile = card.profile,
                                                status = JournalCardStatus.PENDING,
                                                error = ""
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2) Write-ahead journal before the first router write.
                if (!persistJournal("IN_PROGRESS", force = true)) {
                    recordTelemetry(OperationTelemetry.Outcome.FAILURE, 0)
                    deliverIfCurrent(generation) {
                        onError(
                            "تعذر حفظ سجل الدفعة محلياً؛ لم يُنشأ أي كرت على الراوتر. " +
                                "تحقق من مساحة التخزين ثم أعد المحاولة.",
                            emptyList()
                        )
                    }
                    return@launch
                }

                // 3) Pool sessions inherit the main transport exactly. The
                // TLS confirmer refuses: the pin was confirmed once for the
                // main session, so pool handshakes accept the pinned cert
                // and fail closed on a changed one — never a prompt per
                // session, never silent trust of a new certificate.
                val sslFactory = if (connection.useSsl) {
                    RouterOsTls.socketFactory(
                        context, connection.host, connection.port,
                        RouterOsTls.TlsPinConfirmer { false }
                    )
                } else {
                    null
                }
                val progressLock = Any()
                var lastProgressMs = 0L
                var lastProgressPercent = -1
                val result = ParallelVoucherEngine().run(
                    cards = cards,
                    config = ParallelBatchConfig(
                        sessionCount = sessionCount,
                        requiresProfileAssignment = mode == CardBatchMode.USER_MANAGER
                    ),
                    existingUsers = prefetch.existing.filterKeys { name ->
                        cards.any { it.username == name }
                    },
                    knownProfiles = prefetch.profiles,
                    resumeExisting = resumeJournal != null,
                    sessionFactory = {
                        RouterOsVoucherSession(
                            connection = connection,
                            mode = mode,
                            customer = prefetch.customer,
                            sslSocketFactory = sslFactory
                        )
                    },
                    onOutcome = { outcome ->
                        synchronized(journalLock) {
                            journalCards[outcome.index] = JournalCard(
                                username = outcome.card.username,
                                password = outcome.card.password,
                                profile = outcome.card.profile,
                                status = when (outcome.status) {
                                    ParallelCardStatus.PENDING -> JournalCardStatus.PENDING
                                    ParallelCardStatus.CREATED -> JournalCardStatus.CREATED
                                    ParallelCardStatus.PROFILE_LINKED ->
                                        JournalCardStatus.PROFILE_LINKED
                                    ParallelCardStatus.FAILED -> JournalCardStatus.FAILED
                                },
                                error = outcome.error
                            )
                        }
                        persistJournal("IN_PROGRESS")
                    },
                    onProgress = { progress ->
                        val now = System.currentTimeMillis()
                        val percent = (progress.fraction * 100).toInt()
                        synchronized(progressLock) {
                            if (progress.phase == ParallelBatchPhase.DONE ||
                                now - lastProgressMs >= 250 ||
                                percent != lastProgressPercent &&
                                now - lastProgressMs >= 100
                            ) {
                                lastProgressMs = now
                                lastProgressPercent = percent
                                _batchProgress.value = progress
                            }
                        }
                    }
                )

                // 4) Finalise even when cancelled: journal + honest result.
                withContext(NonCancellable) {
                    val printable = printableUsers()
                    val complete = result.complete
                    val finalState = when {
                        complete -> "COMPLETED"
                        // Cancelled batches stay resumable from the journal.
                        result.cancelled -> "IN_PROGRESS"
                        else -> "PARTIAL"
                    }
                    val journalOk = persistJournal(finalState, force = true, enqueueOutbox = true)
                    if (sessionGuard.isActive(generation)) {
                        reflectBatchInState(mode, cards, journalCards, connection)
                    }
                    insertActivityLog(
                        if (resumeJournal != null) "استئناف دفعة كروت" else "توليد دفعة كروت",
                        "دفعة ($batchName): جاهز للطباعة ${printable.size} من " +
                            "${cards.size} كرت عبر ${result.sessionsOpened} جلسة" +
                            if (result.cancelled) " (أُلغيت، قابلة للاستئناف)" else "",
                        connection.host
                    )
                    recordTelemetry(
                        when {
                            complete -> OperationTelemetry.Outcome.SUCCESS
                            printable.isNotEmpty() -> OperationTelemetry.Outcome.PARTIAL
                            else -> OperationTelemetry.Outcome.FAILURE
                        },
                        printable.size
                    )
                    val degradedNote = if (result.sessionOpenFailures.isNotEmpty()) {
                        " تنبيه: تعذر فتح ${result.sessionOpenFailures.size} من " +
                            "${result.sessionsRequested} جلسات إنشاء " +
                            "(${result.sessionOpenFailures.first()}) فعملت الدفعة بجلسات أقل."
                    } else {
                        ""
                    }
                    val journalNote = if (!journalOk || journalWriteFailed.get()) {
                        " تحذير: تعذر تحديث سجل الدفعة محلياً أثناء الإنشاء؛ " +
                            "تحقق من الكروت على الراوتر قبل أي إعادة إنشاء."
                    } else {
                        ""
                    }
                    deliverIfCurrent(generation) {
                        if (complete) {
                            onSuccess(printable)
                        } else {
                            val headline = if (result.cancelled) {
                                "أُلغيت الدفعة. جاهز للطباعة ${printable.size} من " +
                                    "${cards.size}، وبقية الكروت قابلة للاستئناف من " +
                                    "سجل الدفعات غير المكتملة دون تكرار. "
                            } else {
                                "جاهز للطباعة ${printable.size} من ${cards.size}. "
                            }
                            onError(
                                headline + BatchCardFilter.failureSummary(
                                    synchronized(journalLock) { journalCards.toList() }
                                ) + degradedNote + journalNote,
                                printable
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                // Cancellation before the engine started (prefetch/journal):
                // no pool writes happened yet, but the journal — if already
                // written — must stay IN_PROGRESS for resume. The engine
                // itself returns cancelled results instead of throwing.
                withContext(NonCancellable) {
                    persistJournal("IN_PROGRESS", force = true, enqueueOutbox = true)
                    recordTelemetry(OperationTelemetry.Outcome.FAILURE, 0)
                    deliverIfCurrent(generation) {
                        onError(
                            "أُلغيت الدفعة قبل اكتمالها؛ لم تُطبع كروت غير مؤكدة، " +
                                "ويمكن استئنافها من سجل الدفعات غير المكتملة إن ظهرت فيه",
                            printableUsers()
                        )
                    }
                }
            } catch (e: Exception) {
                withContext(NonCancellable) {
                    val printable = printableUsers()
                    persistJournal("PARTIAL", force = true)
                    recordTelemetry(
                        if (printable.isNotEmpty()) {
                            OperationTelemetry.Outcome.PARTIAL
                        } else {
                            OperationTelemetry.Outcome.FAILURE
                        },
                        printable.size
                    )
                    deliverIfCurrent(generation) {
                        onError(
                            (e.message ?: "خطأ في إضافة الكروت") + " " +
                                BatchCardFilter.failureSummary(
                                    synchronized(journalLock) { journalCards.toList() }
                                ),
                            printable
                        )
                    }
                }
            } finally {
                releaseRouterWrite("batch")
                if (batchJob === coroutineContext[Job]) batchJob = null
            }
        }
        batchJob = job
        job.start()
    }

    /** Reflects router reality (created cards exist even if unlinked). */
    private suspend fun reflectBatchInState(
        mode: CardBatchMode,
        cards: List<ParallelCard>,
        journalCards: Array<JournalCard>,
        connection: RouterConnection
    ) {
        val onRouterNames = journalCards.filter {
            it.status == JournalCardStatus.PROFILE_LINKED ||
                it.status == JournalCardStatus.CREATED ||
                it.error.startsWith("أُنشئ")
        }.map { it.username }.toSet()
        if (onRouterNames.isEmpty()) return
        val onRouter = cards.filter { it.username in onRouterNames }
        when (mode) {
            CardBatchMode.USER_MANAGER -> {
                val users = onRouter.map { card ->
                    UserManagerUser(
                        username = card.username, password = card.password,
                        profile = card.profile, active = true,
                        uptimeUsed = "0s", downloadLimit = "unlimited"
                    )
                }
                _userManagerUsers.update { current ->
                    users + current.filter { it.username !in onRouterNames }
                }
            }
            CardBatchMode.HOTSPOT -> {
                val users = onRouter.map { card ->
                    HotspotUser(
                        name = card.username, password = card.password,
                        profile = card.profile, comment = "توليد تلقائي بالجملة"
                    )
                }
                _hotspotUsers.update { current ->
                    users + current.filter { it.name !in onRouterNames }
                }
                runCatchingCancellable {
                    cacheDao.insertHotspotUsers(
                        users.map { toCachedHotspotUser(it, connection) }
                    )
                }
            }
        }
    }

    fun cleanExpiredUserManagerUsers(onSuccess: (Int) -> Unit, onError: (String) -> Unit = {})  {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api == null) {
                deliverIfCurrent(generation) { onError("غير متصل بالراوتر، لا يمكن تنظيف الكروت المنتهية") }
                return@launchSessionBound
            }
            // Do not treat disabled=true as expiry: administrators may disable valid
            // cards intentionally. Delete only cards whose profile expiry is reported
            // by RouterOS and which have been used at least once.
            // Fresh read immediately before deleting: a card renewed
            // after the last sync must not be deleted from a stale list.
            val freshUsers = try {
                applyRouterExpiry(api, mapUserManagerRows(fetchUmUserRowsFresh(api)))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) {
                    onError("تعذرت إعادة قراءة الكروت قبل الحذف، فلم يُحذف شيء: ${e.message ?: "خطأ"}")
                }
                return@launchSessionBound
            }
            requireCurrent(generation)
            _userManagerUsers.value = freshUsers
            val toRemove = freshUsers.filter { it.isConfirmedExpired }.map { it.username }
            var removed = 0
            val succeeded = mutableSetOf<String>()
            var firstErr: String? = null
            val idsByUsername = umResolveUserIds(api, toRemove)
            toRemove.forEach { u ->
                try {
                    umWrite(api, "user/remove", mapOf("numbers" to (idsByUsername[u] ?: u)))
                    removed++
                    succeeded.add(u)
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    if (firstErr == null) firstErr = e.message
                }
            }
            if (removed > 0) {
                requireCurrent(generation)
                _userManagerUsers.update { it.filter { u -> u.username !in succeeded } }
            }
            insertActivityLog("صيانة الكروت", "تم فحص وصيانة الكروت المنتهية وتنظيف $removed كرت منتهي", capturedConnection?.host ?: "")
            deliverIfCurrent(generation) {
                if (firstErr == null) onSuccess(removed)
                else onError("نُظّف $removed من ${toRemove.size} كرت منتهي. خطأ: $firstErr")
            }
        }
    }

    fun toggleUserManagerUser(username: String, onSuccess: () -> Unit, onError: (String) -> Unit = {})  {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api == null) {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
                return@launchSessionBound
            }
            val current = _userManagerUsers.value.find { it.username == username }
            if (current == null) {
                deliverIfCurrent(generation) { onError("المستخدم '$username' غير موجود") }
                return@launchSessionBound
            }
            val newActive = !current.active
            try {
                umWrite(api, "user/set", mapOf("numbers" to (umResolveUserId(api, username) ?: username), "disabled" to if (newActive) "no" else "yes"))
                requireCurrent(generation)
                _userManagerUsers.update { list ->
                    list.map { if (it.username == username) it.copy(active = newActive) else it }
                }
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                deliverIfCurrent(generation) { onError(e.message ?: "فشل تغيير حالة المستخدم على الراوتر") }
            }
        }
    }

    /**
     * Storage gate run before any router-side backup is written. Reads the
     * free/total flash figures and the largest existing same-kind backup
     * (two proplist-bounded sequential reads, safe on a weak v6 box) and
     * throws a recognisable storage-block error when space is low or simply
     * unreadable. [skipStorageCheck] is set only after the operator confirms
     * skipping the check in its dialog; the backup itself is still attempted
     * and a router refusal still fails honestly.
     */
    private fun requireStorageForBackup(
        api: MikroTikNativeApi,
        backupSuffix: String,
        skipStorageCheck: Boolean,
    ) {
        if (skipStorageCheck) return
        val resource = api.executeStrict(
            "/system/resource/print",
            ".proplist=free-hdd-space,total-hdd-space",
        ).firstOrNull()
        val largestExisting = api.executeStrict("/file/print", ".proplist=name,size")
            .filter { (it["name"] ?: "").endsWith(backupSuffix, ignoreCase = true) }
            .mapNotNull { it["size"]?.trim()?.toLongOrNull() }
            .maxOrNull()
        val assessment = BackupStoragePolicy.assess(
            freeBytes = resource?.get("free-hdd-space")?.trim()?.toLongOrNull(),
            totalBytes = resource?.get("total-hdd-space")?.trim()?.toLongOrNull(),
            largestExistingBackupBytes = largestExisting,
        )
        if (!assessment.mayProceedWithoutConfirmation) {
            throw IOException(
                BackupStoragePolicy.STORAGE_BLOCK_PREFIX + " " + assessment.reasonAr +
                    ". حرّر مساحة على الراوتر، أو أكّد تخطي فحص التخزين والمحاولة رغم ذلك.",
            )
        }
    }

    fun backupUserManagerDatabase(
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit = {},
        skipStorageCheck: Boolean = false,
    )  {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val filename = "userman-backup-${System.currentTimeMillis()}.umb"
            val api: MikroTikNativeApi? = capturedApi
            if (api == null) {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
                return@launchSessionBound
            }
            try {
                requireStorageForBackup(api, ".umb", skipStorageCheck)
                umWrite(api, "database/save", mapOf("name" to filename.removeSuffix(".umb")))
                insertActivityLog("نسخ احتياطي", "تم إنشاء نسخة احتياطية لقاعدة بيانات اليوزر مانجر باسم $filename", capturedConnection?.host ?: "")
                deliverIfCurrent(generation) { onSuccess(filename) }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                insertActivityLog("نسخ احتياطي", "فشل النسخ الاحتياطي: ${e.message}", capturedConnection?.host ?: "")
                deliverIfCurrent(generation) { onError(e.message ?: "فشل النسخ الاحتياطي على الراوتر") }
            }
        }
    }

    // ==========================================
    // USER MANAGER SESSIONS ($umBase/session/*)
    // ==========================================

    /** Live user-manager sessions from `$umBase/session/print` (v6 only). */
    fun fetchUserManagerSessions(onSuccess: (List<UserManagerSession>) -> Unit, onError: (String) -> Unit) {
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError(umRequiresNativeApiMessage()) }
            return
        }
        val (generation, api) = session
        repositoryScope.launch {
            try {
                var sessions: List<Map<String, String>> = emptyList()
                var lastErr: Exception? = null
                for (base in umBases) {
                    try {
                        sessions = api.executeStrict("$base/session/print")
                        break
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                        lastErr = e
                    }
                }
                // A successful empty print means "no live sessions right now";
                // a thrown command is a real router/protocol error and must be
                // surfaced instead of showing a fake empty list.
                if (sessions.isEmpty() && lastErr != null) {
                    throw lastErr
                }
                val mapped = sessions.mapIndexed { idx, s ->
                    UserManagerSession(
                        id = s[".id"] ?: idx.toString(),
                        user = s["user"] ?: s["name"] ?: s["username"] ?: "unknown",
                        address = s["address"] ?: s["user-address"] ?: "",
                        uptime = s["uptime"] ?: "0s",
                        bytesIn = s["bytes-in"]?.toLongOrNull() ?: 0L,
                        bytesOut = s["bytes-out"]?.toLongOrNull() ?: 0L,
                        started = s["started"] ?: ""
                    )
                }
                deliverIfCurrent(generation) { onSuccess(mapped) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) { onError(e.message ?: "فشل جلب جلسات اليوزر مانجر") }
            }
        }
    }

    /**
     * Disconnects a user-manager user's LIVE session via the v6
     * `session/close-session` command (the card itself is not deleted).
     */
    fun disconnectUserManagerUser(username: String, sessionId: String? = null, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError(umRequiresNativeApiMessage()) }
            return
        }
        val (generation, api) = session
        val host = _currentConnection.value?.host ?: ""
        repositoryScope.launch {
            try {
                // Find the user's live session on the router
                var resolvedSessionId: String? = null
                for (base in umBases) {
                    try {
                        val list = api.executeStrict("$base/session/print")
                        val hit = if (sessionId != null) {
                            // Exact session the user tapped, verified it
                            // still belongs to that username.
                            list.firstOrNull {
                                it[".id"] == sessionId &&
                                    (it["user"] == username || it["name"] == username || it["username"] == username)
                            }
                        } else {
                            list.firstOrNull {
                                it["user"] == username || it["name"] == username || it["username"] == username
                            }
                        }
                        if (hit != null) {
                            resolvedSessionId = hit[".id"]
                            break
                        }
                    } catch (_: Exception) {}
                }
                val sessionId = resolvedSessionId
                if (sessionId == null) {
                    deliverIfCurrent(generation) {
                        onError("لا توجد جلسة نشطة للمستخدم '$username' على الراوتر حالياً")
                    }
                    return@launch
                }
                umWrite(api, "session/close-session", mapOf("numbers" to sessionId))
                insertActivityLog("قطع جلسة", "تم قطع الجلسة النشطة للمستخدم '$username' من الراوتر", host)
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) { onError(e.message ?: "فشل قطع الجلسة على الراوتر") }
            }
        }
    }

    private fun umRequiresNativeApiMessage(): String =
        "عمليات User Manager تتطلب اتصال RouterOS v6 عبر منفذ API الأصلي (8728 أو 8729). " +
        "أعد الاتصال بمنفذ الـ API ثم أعد المحاولة."

    /** Generic variant of the native-API requirement message for tool operations. */
    private fun requiresNativeApiMessage(): String =
        "هذه العملية تتطلب اتصال RouterOS v6 عبر منفذ API الأصلي (8728 أو 8729). " +
        "أعد الاتصال بمنفذ الـ API ثم أعد المحاولة."

    // ==========================================
    // QUICK SERVICES STATE (real router reads)
    // ==========================================

    /** Reads the REAL router state for the quick-services switches:
     *  - freeHotspot: every hotspot server row is disabled (open network), and
     *  - antiShare: the ABO_TALAL_ANTI_SHARE mangle rule exists. */
    fun fetchQuickServicesState(
        onResult: (freeHotspotEnabled: Boolean, antiShareEnabled: Boolean) -> Unit,
        onError: (String) -> Unit
    ) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api == null) {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
                return@launchSessionBound
            }
            try {
                val servers = api.execute("/ip/hotspot/print")
                val freeEnabled = servers.isNotEmpty() && servers.all { isDisabledValue(it["disabled"]) }
                val rules = api.execute("/ip/firewall/mangle/print")
                val antiShare = rules.any { it["comment"]?.contains("ABO_TALAL_ANTI_SHARE") == true }
                deliverIfCurrent(generation) { onResult(freeEnabled, antiShare) }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                deliverIfCurrent(generation) { onError(e.message ?: "تعذر قراءة حالة الخدمات من الراوتر") }
            }
        }
    }

    // ==========================================
    // ROUTER LOGS (/log/print)
    // ==========================================

    /** Reads the router's own log buffer via /log/print. */
    fun fetchRouterLogs(onSuccess: (List<RouterLogEntry>) -> Unit, onError: (String) -> Unit) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api == null) {
                deliverIfCurrent(generation) { onError("غير متصل بالراوتر — سجلات الراوتر تتطلب منفذ API") }
                return@launchSessionBound
            }
            try {
                val rows = api.execute("/log/print")
                if (rows.isEmpty() && api.lastError != null) {
                    throw java.io.IOException(api.lastError)
                }
                val logs = rows.mapIndexed { idx, r ->
                    RouterLogEntry(
                        id = r[".id"] ?: idx.toString(),
                        time = r["time"] ?: "",
                        topics = r["topics"] ?: "",
                        message = r["message"] ?: ""
                    )
                }
                deliverIfCurrent(generation) { onSuccess(logs) }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                deliverIfCurrent(generation) { onError(e.message ?: "فشل جلب سجلات الراوتر") }
            }
        }
    }

    // ==========================================
    // HOTSPOT IP BINDINGS (/ip/hotspot/ip-binding)
    // ==========================================

    /** Adds a REAL hotspot IP binding (blocked / bypassed / regular) on the
     *  router. MAC/IP/type are validated here as well as in the UI, so a
     *  malformed bypass can never reach the router. */
    fun addHotspotIpBinding(
        macAddress: String,
        address: String,
        type: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val normalizedMac = RouterInputValidation.normalizeMacAddress(macAddress)
        val cleanAddress = address.trim()
        val validationError = when {
            !RouterInputValidation.isValidMacAddress(macAddress) ->
                "عنوان MAC غير صالح؛ أدخله بصيغة AA:BB:CC:11:22:33"
            cleanAddress.isNotEmpty() && !RouterInputValidation.isValidIpv4Address(cleanAddress) ->
                "عنوان IP غير صالح؛ أدخل عنوان IPv4 صحيحاً أو اتركه فارغاً"
            type !in setOf("blocked", "bypassed", "regular") ->
                "نوع قيد IP Binding غير معروف: $type"
            else -> null
        }
        if (validationError != null) {
            repositoryScope.launch(AppDispatchers.main) { onError(validationError) }
            return
        }
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر")
            }
            return
        }
        val (generation, api) = session
        val host = _currentConnection.value?.host ?: ""
        repositoryScope.launch {
            try {
                val params = mutableMapOf(
                    "mac-address" to normalizedMac,
                    "type" to type
                )
                if (cleanAddress.isNotEmpty()) params["address"] = cleanAddress
                api.executeStrict("/ip/hotspot/ip-binding/add", params)
                insertActivityLog(
                    "IP Binding",
                    "تمت إضافة قيد ${if (type == "blocked") "حظر" else if (type == "bypassed") "تجاوز" else "عادي"} للجهاز $normalizedMac على الراوتر",
                    host
                )
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) { onError(e.message ?: "فشل إضافة القيد على الراوتر") }
            }
        }
    }

    // ==========================================
    // ROUTER-SIDE SEARCH (query words ?key~value)
    // ==========================================

    /** Searches user-manager users ON THE ROUTER with `?`-query words
     *  (`?name~x`, `?username~x`, `?profile~x`, `?comment~x`) so huge card
     *  databases don't have to be synced to the phone first. */
    /**
     * Read-only card check in BOTH menus with exact-name queries and
     * restricted proplists that exclude passwords. Nothing is written,
     * no state list is replaced, and a failed read is an error — never
     * reported as "card not found".
     */
    fun checkCard(
        username: String,
        onSuccess: (com.example.domain.cards.CardCheck.Result) -> Unit,
        onError: (String) -> Unit,
    ) {
        val name = username.trim()
        val nameError = com.example.core.routeros.RouterOsInputValidation
            .searchQueryError(name)
            ?: if (name.any { it.isWhitespace() }) {
                "اسم الكرت لا يقبل مسافة"
            } else {
                null
            }
        if (nameError != null) {
            repositoryScope.launch(AppDispatchers.main) { onError(nameError) }
            return
        }
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر")
            }
            return
        }
        val (generation, api) = session
        launchSessionBound(generation) {
            try {
                // UM: v6 query property is `username`; only a trap (unknown
                // property on another minor) falls back to `name`.
                var umRows = confirmedRows(
                    api, "$umBase/user/print",
                    "?username=$name",
                    ".proplist=.id,username,actual-profile,profile,disabled,uptime-used,comment",
                )
                if (umRows == null && api.lastErrorWasTrap()) {
                    umRows = confirmedRows(
                        api, "$umBase/user/print",
                        "?name=$name",
                        ".proplist=.id,name,actual-profile,profile,disabled,uptime-used,comment",
                    )
                }
                val umRow = umRows?.firstOrNull {
                    (it["username"] ?: it["name"]) == name
                } ?: if (umRows == null) {
                    throw IOException(
                        "تعذر قراءة User Manager للفحص: " +
                            (api.lastError ?: "خطأ غير معروف")
                    )
                } else {
                    null
                }
                val hotspotRows = confirmedRows(
                    api, "/ip/hotspot/user/print",
                    "?name=$name",
                    ".proplist=.id,name,profile,disabled,limit-uptime,uptime,bytes-in,bytes-out,comment",
                ) ?: throw IOException(
                    "تعذر قراءة Hotspot للفحص: " +
                        (api.lastError ?: "خطأ غير معروف")
                )
                val hotspotRow = hotspotRows.firstOrNull { it["name"] == name }
                // Live sessions only when the card exists; a failed active
                // read leaves the count unknown instead of failing the
                // whole check or inventing zero.
                val activeRows = if (hotspotRow == null) {
                    null
                } else {
                    confirmedRows(
                        api, "/ip/hotspot/active/print",
                        "?user=$name",
                        ".proplist=.id,user,address,uptime",
                    )?.filter { it["user"] == name }
                }
                requireCurrent(generation)
                val result = com.example.domain.cards.CardCheck.Result(
                    name = name,
                    findings = listOf(
                        com.example.domain.cards.CardCheck
                            .fromUmRow(name, umRow),
                        com.example.domain.cards.CardCheck
                            .fromHotspotRow(name, hotspotRow, activeRows),
                    ),
                    checkedAtEpochMs = System.currentTimeMillis(),
                )
                deliverIfCurrent(generation) { onSuccess(result) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) {
                    onError(e.message ?: "تعذر فحص الكرت على الراوتر")
                }
            }
        }
    }

    /**
     * Manual-only neighbours read (weak-router conservative: never part
     * of auto-refresh). Restricted proplist, real rows only; a failed
     * read keeps the previous data and reports the error.
     */
    fun fetchNeighbors(
        onSuccess: (Int) -> Unit = {},
        onError: (String) -> Unit = {},
    ) {
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر")
            }
            return
        }
        val (generation, api) = session
        launchSessionBound(generation) {
            try {
                val rows = printWithProplist(
                    api, "/ip/neighbor/print",
                    "identity,address,interface,mac-address,platform,version",
                )
                requireCurrent(generation)
                val neighbors = rows.map { row ->
                    com.example.domain.operations.DashboardNeighbor(
                        identity = row["identity"] ?: "",
                        address = row["address"] ?: "",
                        interfaceName = row["interface"] ?: "",
                        macAddress = row["mac-address"] ?: "",
                        platform = listOf(
                            row["platform"] ?: "",
                            row["version"] ?: "",
                        ).filter { it.isNotBlank() }.joinToString(" "),
                    )
                }
                _neighbors.value = neighbors
                _neighborsUpdatedAtEpochMs.value = System.currentTimeMillis()
                deliverIfCurrent(generation) { onSuccess(neighbors.size) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) {
                    onError(
                        "تعذر قراءة الأجهزة المجاورة: " +
                            (e.message ?: "خطأ غير معروف")
                    )
                }
            }
        }
    }

    fun searchUserManagerUsers(
        query: String,
        field: String,
        onSuccess: (List<UserManagerUser>) -> Unit,
        onError: (String) -> Unit
    ) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api == null) {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
                return@launchSessionBound
            }
            val q = query.trim()
            val queryError = com.example.core.routeros.RouterOsInputValidation.searchQueryError(q)
            if (queryError != null) {
                deliverIfCurrent(generation) { onError(queryError) }
                return@launchSessionBound
            }
            try {
                val props: List<String> = when (field) {
                    "الباقة" -> listOf("profile")
                    "الرقم التسلسلي" -> listOf("comment")
                    else -> listOf("name", "username") // v7 uses name, v6 uses username
                }
                var rows: List<Map<String, String>> = emptyList()
                for (base in umBases) {
                    for (prop in props) {
                        rows = api.execute("$base/user/print", "?$prop~$q")
                        if (rows.isNotEmpty()) break
                    }
                    if (rows.isNotEmpty()) break
                }
                val users = mapUserManagerRows(rows)
                deliverIfCurrent(generation) { onSuccess(users) }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                deliverIfCurrent(generation) { onError(e.message ?: "فشل البحث على الراوتر") }
            }
        }
    }

    // Router Control: Reboot / Shutdown. These act only on the session that
    // was active when the user confirmed; they never silently reconnect a
    // stale session to send a destructive command.
    fun rebootRouter(onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError("تعذر الاتصال بالراوتر عبر API؛ أعد الاتصال ثم حاول مجددًا")
            }
            return
        }
        val (generation, api) = session
        val host = _currentConnection.value?.host ?: ""
        repositoryScope.launch {
            val ok = api.reboot()
            if (ok) {
                insertActivityLog("إعادة تشغيل", "تم إرسال أمر إعادة التشغيل عبر المنفذ ${api.port}", host)
                disconnect(generation)
                // The command completed; report it even though the session
                // it ran on has now been torn down.
                repositoryScope.launch(AppDispatchers.main) {
                    onSuccess("تم إرسال أمر إعادة تشغيل الراوتر بنجاح!")
                }
            } else {
                insertActivityLog("إعادة تشغيل", "فشل إرسال أمر إعادة التشغيل عبر المنفذ ${api.port}", host)
                deliverIfCurrent(generation) { onError("فشل إرسال أمر إعادة التشغيل إلى الراوتر") }
            }
        }
    }

    fun shutdownRouter(onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError("تعذر الاتصال بالراوتر عبر API؛ أعد الاتصال ثم حاول مجددًا")
            }
            return
        }
        val (generation, api) = session
        val host = _currentConnection.value?.host ?: ""
        repositoryScope.launch {
            val ok = api.shutdown()
            if (ok) {
                insertActivityLog("إيقاف تشغيل", "تم إرسال أمر إيقاف تشغيل الراوتر", host)
                disconnect(generation)
                repositoryScope.launch(AppDispatchers.main) {
                    onSuccess("تم إرسال أمر إيقاف تشغيل الراوتر بنجاح!")
                }
            } else {
                insertActivityLog("إيقاف تشغيل", "فشل إرسال أمر إيقاف التشغيل للراوتر", host)
                deliverIfCurrent(generation) { onError("فشل إرسال أمر إيقاف التشغيل إلى الراوتر") }
            }
        }
    }

    fun refreshData(onComplete: (String?) -> Unit = {}) {
        val session = captureSession()
        val conn = _currentConnection.value
        if (session == null || conn == null) {
            val message = if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر"
            repositoryScope.launch(AppDispatchers.main) { onComplete(message) }
            return
        }
        val (generation, api) = session
        fetchRealNativeData(api, conn, generation, onComplete)
    }

    // ==========================================
    // ROUTER CONFIGURATION BACKUPS (/system/backup/*, /file/*)
    // Full system config backups, distinct from the User Manager database
    // backup above and from the MikroTik Cloud backup feature (CloudScreen).
    // ==========================================

    fun probeAiDoctorRouter(onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            val connection = capturedConnection
            if (api == null || connection == null) {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) requiresNativeApiMessage() else "اتصل بالراوتر أولاً من شاشة تسجيل الدخول") }
                return@launchSessionBound
            }
            try {
                val resource = api.executeStrict("/system/resource/print").firstOrNull()
                    ?: throw IOException("لم يُرجع الراوتر بيانات الموارد")
                deliverIfCurrent(generation) {
                    onSuccess("${connection.host}:${connection.port} — RouterOS ${resource["version"] ?: "غير معروف"}")
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                deliverIfCurrent(generation) { onError(e.message ?: "فشل اختبار الاتصال بالراوتر") }
            }
        }
    }

    /** Applies a user-approved subset of AI-suggested fixes. Always creates a
     *  safety backup first, validates every command against [AiFixGuard]'s
     *  allowlist, and stops at the first failure. */
    fun applyAiFixes(fixes: List<AiFix>, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            val host = capturedConnection?.host ?: ""
            if (api == null) {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر") }
                return@launchSessionBound
            }
            val plan = try {
                AiFixGuard.buildSafePlan(fixes)
            } catch (e: IllegalArgumentException) {
                deliverIfCurrent(generation) { onError(e.message ?: "خطة الإصلاح غير صالحة.") }
                return@launchSessionBound
            }
            val backupName = "netcraft-ai-${System.currentTimeMillis() / 1000}"
            try {
                api.executeStrict("/system/backup/save", mapOf("name" to backupName))
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                insertActivityLog("إصلاح AI", "أُوقف الإصلاح: تعذر إنشاء نسخة احتياطية (${e.message})", host)
                deliverIfCurrent(generation) {
                    onError("تعذر إنشاء نسخة احتياطية قبل الإصلاح؛ لم يُنفذ أي أمر. ${e.message.orEmpty()}".trim())
                }
                return@launchSessionBound
            }
            var applied = 0
            for (command in plan) {
                try {
                    api.executeStrict(command.path, command.params)
                    applied++
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    insertActivityLog(
                        "إصلاح AI",
                        "توقف بعد $applied من ${plan.size} أمر عند ${command.path}: ${e.message}",
                        host
                    )
                    deliverIfCurrent(generation) {
                        onError("توقف التنفيذ بعد $applied من ${plan.size} أمر (${command.path}). النسخة الاحتياطية: $backupName.backup. ${e.message.orEmpty()}".trim())
                    }
                    return@launchSessionBound
                }
            }
            insertActivityLog("إصلاح AI", "تم تطبيق $applied أمرًا بعد إنشاء النسخة الاحتياطية $backupName.backup", host)
            deliverIfCurrent(generation) {
                onSuccess("تم إنشاء نسخة احتياطية ($backupName.backup) وتطبيق $applied أمرًا بنجاح.")
            }
        }
    }

    /** Read-only diagnostics. Script sources, scheduler commands, credentials,
     *  and private keys are never requested from the router. */
    fun collectAiDoctorData(selectedSections: Set<String>, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            val connection = capturedConnection
            if (api == null || connection == null) {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) requiresNativeApiMessage() else "اتصل بالراوتر أولاً من شاشة تسجيل الدخول") }
                return@launchSessionBound
            }
            if (selectedSections.isEmpty()) {
                deliverIfCurrent(generation) { onError("اختر قسمًا واحدًا على الأقل للفحص") }
                return@launchSessionBound
            }
            try {
                val resource = api.executeStrict("/system/resource/print").firstOrNull()
                    ?: throw IOException("تعذر قراءة بيانات الراوتر؛ لم يتم إرسال أي تحليل")
                val version = resource["version"].orEmpty()
                val selectedGroups = if ("all" in selectedSections) {
                    setOf("network", "queues", "firewall", "hotspot", "performance", "scripts", "security", "wireless", "routing", "ipv6", "usermanager")
                } else selectedSections
                val baseSpecs = listOf(
                    AiDoctorDiagnostics.ReadSpec("network", "interfaces", "/interface/print", ".id,name,type,running,disabled,mtu,actual-mtu"),
                    AiDoctorDiagnostics.ReadSpec("network", "addresses", "/ip/address/print", ".id,address,network,interface,disabled"),
                    AiDoctorDiagnostics.ReadSpec("network", "dns", "/ip/dns/print", "servers,allow-remote-requests,cache-size,cache-used"),
                    AiDoctorDiagnostics.ReadSpec("network", "dhcp_servers", "/ip/dhcp-server/print", ".id,name,interface,address-pool,lease-time,disabled"),
                    AiDoctorDiagnostics.ReadSpec("network", "dhcp_leases", "/ip/dhcp-server/lease/print", ".id,server,address,mac-address,status,expires-after", limit = 60),
                    AiDoctorDiagnostics.ReadSpec("queues", "simple_queues", "/queue/simple/print", ".id,name,target,max-limit,limit-at,queue,disabled", limit = 150),
                    AiDoctorDiagnostics.ReadSpec("queues", "queue_tree", "/queue/tree/print", ".id,name,parent,packet-mark,max-limit,limit-at,disabled", limit = 150),
                    AiDoctorDiagnostics.ReadSpec("queues", "queue_types", "/queue/type/print", ".id,name,kind,pcq-rate,pcq-limit,pcq-total-limit", limit = 80),
                    AiDoctorDiagnostics.ReadSpec("firewall", "filter", "/ip/firewall/filter/print", ".id,chain,action,protocol,src-address,dst-address,in-interface,out-interface,connection-state,disabled,packets,bytes", limit = 200),
                    AiDoctorDiagnostics.ReadSpec("firewall", "nat", "/ip/firewall/nat/print", ".id,chain,action,protocol,src-address,dst-address,in-interface,out-interface,to-addresses,to-ports,disabled,packets,bytes", limit = 160),
                    AiDoctorDiagnostics.ReadSpec("firewall", "mangle", "/ip/firewall/mangle/print", ".id,chain,action,protocol,connection-mark,packet-mark,new-connection-mark,new-packet-mark,src-address,dst-address,disabled,packets,bytes", limit = 200),
                    AiDoctorDiagnostics.ReadSpec("hotspot", "hotspot_servers", "/ip/hotspot/print", ".id,name,interface,address-pool,profile,disabled", limit = 80),
                    AiDoctorDiagnostics.ReadSpec("hotspot", "hotspot_active", "/ip/hotspot/active/print", ".id,user,address,mac-address,uptime,bytes-in,bytes-out"),
                    AiDoctorDiagnostics.ReadSpec("performance", "established_connections", "/ip/firewall/connection/print", ".id,protocol,tcp-state,src-address,dst-address,reply-src-address,reply-dst-address,timeout,orig-packets,orig-bytes,reply-bytes", "?tcp-state=established", 60),
                    AiDoctorDiagnostics.ReadSpec("scripts", "scripts", "/system/script/print", ".id,name,owner,policy,run-count,last-started,disabled"),
                    AiDoctorDiagnostics.ReadSpec("scripts", "scheduler", "/system/scheduler/print", ".id,name,start-date,start-time,interval,disabled,run-count"),
                    AiDoctorDiagnostics.ReadSpec("scripts", "error_logs", "/log/print", ".id,time,topics,message", "?topics~error", 80)
                )
                val specs = baseSpecs + AiDoctorDiagnostics.additionalReadSpecs(version, selectedGroups)
                val output = JSONObject()
                output.put("router", JSONObject()
                    .put("host", connection.host)
                    .put("routeros_version", version.ifBlank { "unknown" })
                    .put("routeros_major", AiDoctorDiagnostics.majorVersion(version) ?: JSONObject.NULL)
                    .put("board", resource["board-name"] ?: "unknown")
                    .put("uptime", resource["uptime"] ?: "unknown")
                    .put("cpu_load_percent", resource["cpu-load"] ?: "unknown")
                    .put("free_memory", resource["free-memory"] ?: "unknown")
                    .put("total_memory", resource["total-memory"] ?: "unknown"))
                val errors = JSONArray()
                val collectedRows = mutableMapOf<String, List<Map<String, String>>>()
                val truncatedKeys = mutableSetOf<String>()
                for (spec in specs.filter { it.group in selectedGroups }) {
                    try {
                        val params = buildList {
                            add(".proplist=${spec.properties}")
                            if (spec.query.isNotBlank()) add(spec.query)
                        }
                        val fetchedRows = api.executeStrict(spec.path, *params.toTypedArray())
                        if (fetchedRows.size > spec.limit) truncatedKeys += spec.key
                        val rows = fetchedRows.take(spec.limit)
                        collectedRows[spec.key] = rows
                        val safeRows = JSONArray()
                        rows.forEach { row ->
                            val safeRow = JSONObject()
                            row.forEach { (key, raw) ->
                                val lower = key.lowercase()
                                val privateField = listOf("password", "passphrase", "secret", "private", "community", "token", "source", "on-event", "certificate", "key")
                                    .any(lower::contains)
                                if (!privateField) {
                                    val safeValue = RouterDiagnosticRedactor.redactAndLimit(raw, 500)
                                    safeRow.put(key, safeValue)
                                }
                            }
                            safeRows.put(safeRow)
                        }
                        output.put(spec.key, safeRows)
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                        errors.put("${spec.path}: ${e.message?.take(160) ?: e.javaClass.simpleName}")
                    }
                }
                output.put("collection_errors", errors)
                output.put("collection_truncated", JSONArray().apply { truncatedKeys.forEach(::put) })
                output.put("heuristic_findings", JSONArray().apply {
                    AiDoctorDiagnostics.securityFindings(collectedRows, truncatedKeys).forEach { finding ->
                        put(JSONObject()
                            .put("severity", finding.severity)
                            .put("category", finding.category)
                            .put("title", finding.title)
                            .put("evidence", finding.evidence)
                            .put("recommendation", finding.recommendation))
                    }
                })
                if ("wireless" in selectedGroups && AiDoctorDiagnostics.majorVersion(version) != 6) {
                    output.put("compatibility_note", "لم يُكتشف إصدار RouterOS v6 مدعوم؛ لم تُجرّب مسارات Wi-Fi لتجنب أوامر غير متوافقة.")
                }
                if ("usermanager" in selectedGroups && AiDoctorDiagnostics.majorVersion(version) != 6) {
                    output.put("usermanager_compatibility_note", "لم يُكتشف إصدار RouterOS v6 مدعوم؛ لم تُقرأ بيانات User Manager لتجنب استخدام مسار غير متوافق.")
                }
                output.put("privacy_note", "Read-only RouterOS data. Wi-Fi passphrases and SNMP community names are not requested; credential fields, script source, scheduler commands, and private keys are excluded or redacted.")
                val snapshot = output.toString()
                if (snapshot.length > 100_000) throw IOException("تقرير الفحص كبير جدًا؛ اختر أقسامًا أقل ثم أعد المحاولة")
                deliverIfCurrent(generation) { onSuccess(snapshot) }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                deliverIfCurrent(generation) { onError(e.message ?: "تعذر جمع بيانات فعلية من الراوتر") }
            }
        }
    }

    /** Lists the router's own local system backups: real /file/print rows whose
     *  name ends in ".backup" (what /system/backup/save produces). */
    fun fetchRouterBackups(onSuccess: (List<RouterBackupFile>) -> Unit, onError: (String) -> Unit) {
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر")
            }
            return
        }
        val (generation, api) = session
        repositoryScope.launch {
            try {
                val files = api.executeStrict("/file/print")
                    .filter { (it["name"] ?: "").endsWith(".backup") }
                    .map {
                        RouterBackupFile(
                            name = it["name"] ?: "",
                            sizeBytes = it["size"]?.toLongOrNull() ?: 0L,
                            time = it["creation-time"] ?: ""
                        )
                    }
                    .sortedByDescending { it.time }
                deliverIfCurrent(generation) { onSuccess(files) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) { onError(e.message ?: "فشل جلب قائمة النسخ الاحتياطية من الراوتر") }
            }
        }
    }

    /** Creates a new local system backup on the router via /system/backup/save,
     *  after the same storage gate as the User Manager backup. */
    fun createRouterBackup(
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit,
        skipStorageCheck: Boolean = false,
    ) {
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر")
            }
            return
        }
        val (generation, api) = session
        val host = _currentConnection.value?.host ?: ""
        repositoryScope.launch {
            val name = "netcraft-${System.currentTimeMillis() / 1000}"
            try {
                requireStorageForBackup(api, ".backup", skipStorageCheck)
                api.executeStrict("/system/backup/save", mapOf("name" to name))
                insertActivityLog("نسخ احتياطي", "تم إنشاء نسخة احتياطية جديدة لإعدادات الراوتر: $name.backup", host)
                deliverIfCurrent(generation) { onSuccess("$name.backup") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                insertActivityLog("نسخ احتياطي", "فشل إنشاء النسخة الاحتياطية: ${e.message}", host)
                deliverIfCurrent(generation) { onError(e.message ?: "فشل إنشاء النسخة الاحتياطية على الراوتر") }
            }
        }
    }

    /** Permanently deletes one of the router's own local backup files. */
    fun deleteRouterBackup(fileName: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر")
            }
            return
        }
        val (generation, api) = session
        val host = _currentConnection.value?.host ?: ""
        repositoryScope.launch {
            try {
                if (!fileName.endsWith(".backup", ignoreCase = true) || !fileName.matches(Regex("[A-Za-z0-9._ -]+"))) {
                    throw IOException("اسم ملف النسخة غير صالح")
                }
                val id = api.executeStrict("/file/print").firstOrNull { it["name"] == fileName }?.get(".id")
                    ?: throw java.io.IOException("الملف '$fileName' غير موجود على الراوتر")
                api.executeStrict("/file/remove", mapOf("numbers" to id))
                insertActivityLog("نسخ احتياطي", "تم حذف النسخة الاحتياطية: $fileName", host)
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) { onError(e.message ?: "فشل حذف النسخة الاحتياطية") }
            }
        }
    }

    /** Restores the router's configuration from one of its own local backup files
     *  via /system/backup/load. This makes the router reload its config and
     *  reboot — mirrors rebootRouter()'s resilient handling of the connection
     *  dropping before a reply arrives, since the router goes down mid-command. */
    fun restoreRouterBackup(fileName: String, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر")
            }
            return
        }
        val (generation, api) = session
        val host = _currentConnection.value?.host ?: ""
        repositoryScope.launch {
            // Only a drop AFTER the load command was sent can mean the
            // router is rebooting into restored settings. A drop during
            // the existence check means nothing was restored.
            var loadSent = false
            try {
                if (!fileName.endsWith(".backup", ignoreCase = true) || !fileName.matches(Regex("[A-Za-z0-9._ -]+"))) {
                    throw IOException("اسم ملف النسخة غير صالح")
                }
                val exists = api.executeStrict("/file/print").any { it["name"] == fileName }
                if (!exists) throw IOException("الملف '$fileName' غير موجود على الراوتر")
                loadSent = true
                api.executeStrict("/system/backup/load", mapOf("name" to fileName))
                insertActivityLog("استعادة نسخة احتياطية", "تم إرسال أمر استعادة النسخة الاحتياطية '$fileName' — الراوتر سيعيد تشغيل نفسه بالإعدادات المستعادة", host)
                disconnect(generation)
                repositoryScope.launch(AppDispatchers.main) { onSuccess("تم إرسال أمر الاستعادة بنجاح — الراوتر سيعيد تشغيل نفسه الآن بالإعدادات المستعادة") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = (e.message ?: "").lowercase()
                if (loadSent && (msg.contains("reset") || msg.contains("econnreset") || msg.contains("closed") || msg.contains("broken pipe"))) {
                    // Ambiguous: the command was sent but no reply came.
                    // Never claim success; tell the user to verify first.
                    insertActivityLog("استعادة نسخة احتياطية", "انقطع الاتصال أثناء إرسال أمر الاستعادة؛ النتيجة غير مؤكدة وتحتاج تحققاً بعد عودة الراوتر", host)
                    disconnect(generation)
                    repositoryScope.launch(AppDispatchers.main) {
                        onError("انقطع الاتصال أثناء إرسال أمر الاستعادة، فالنتيجة غير مؤكدة. انتظر عودة الراوتر وتحقّق هل طُبّقت الإعدادات المستعادة قبل أي إعادة محاولة")
                    }
                } else {
                    insertActivityLog("استعادة نسخة احتياطية", "فشل إرسال أمر الاستعادة: ${e.message}", host)
                    deliverIfCurrent(generation) { onError(e.message ?: "فشل استعادة النسخة الاحتياطية على الراوتر") }
                }
            }
        }
    }

    // ==========================================
    // EXPIRED-CARDS MAINTENANCE WIZARD (9 manual steps, mirrors the reference
    // "MkCards" flow): each step below is called independently by the UI, in
    // order, and only moves the router/local state that step actually promises.
    // ==========================================

    private val expiredCardArchiveDao by lazy { AppDatabase.getDatabase(context).expiredCardArchiveDao() }

    /** Step 1 — local-only: archives the cards currently matching the expired/
     *  disabled criterion into the local "financial accounts" table, keyed by
     *  router+username so re-running updates the same rows instead of
     *  duplicating them. Makes no router call at all. */
    fun archiveExpiredCardsLocally(onSuccess: (Int) -> Unit, onError: (String) -> Unit) {
        repositoryScope.launch {
            val connection = _currentConnection.value
            val host = connection?.host ?: ""
            try {
                if (connection == null) {
                    launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
                    return@launch
                }
                val routerKey = RouterIdentity.of(connection)
                val expired = _userManagerUsers.value.filter { it.isConfirmedExpired }
                if (expired.isNotEmpty()) {
                    val priceByProfile = _userManagerProfiles.value.associate { it.name to it.price }
                    val now = System.currentTimeMillis()
                    val entries = expired.map { u ->
                        ExpiredCardArchiveEntry(
                            id = "$routerKey|${u.username}",
                            routerKey = routerKey,
                            routerHost = host,
                            username = u.username,
                            profile = u.profile,
                            price = priceByProfile[u.profile] ?: 0,
                            archivedAt = now
                        )
                    }
                    expiredCardArchiveDao.upsertAll(entries)
                }
                insertActivityLog("صيانة الكروت", "تم ترحيل ${expired.size} كرت منتهي إلى الحسابات المالية محليًا", host)
                launch(AppDispatchers.main) { onSuccess(expired.size) }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                launch(AppDispatchers.main) { onError(e.message ?: "فشل الترحيل المحلي للحسابات المالية") }
            }
        }
    }

    /** Step 2 — disables the enabled Hotspot servers only under a proven
     *  safe plan ([HotspotDisablePlanner]): connection tracking must identify
     *  exactly one management source address, that address must hold no live
     *  Hotspot session, must not arrive on a Hotspot interface per ARP, and
     *  must lie outside every subnet of the interfaces being disabled. Any
     *  ambiguity refuses the step with no writes at all, so maintenance can
     *  never cut the admin link it is running over. After disabling, the
     *  servers are re-read and must all read back disabled while the API
     *  still answers; a failed verification rolls back every attempted
     *  disable and reports any server left disabled. Returns the .ids that
     *  were actually flipped so step 8 restores exactly those. */
    fun disableHotspotForMaintenance(
        onSuccess: (List<String>) -> Unit,
        onError: (String, List<String>) -> Unit
    ) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر", emptyList()) }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            val host = capturedConnection?.host ?: ""
            if (api == null) {
                deliverIfCurrent(generation) {
                    onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر", emptyList())
                }
                return@launchSessionBound
            }
            val attemptedIds = mutableListOf<String>()
            try {
                fun hotspotRows(): List<HotspotServerRow> = api.executeStrict(
                    "/ip/hotspot/print", ".proplist=.id,name,interface,disabled",
                ).map { row ->
                    HotspotServerRow(
                        id = row[".id"],
                        name = row["name"],
                        interfaceName = row["interface"],
                        disabled = isDisabledValue(row["disabled"]),
                    )
                }

                val servers = hotspotRows()
                if (servers.none { !it.disabled }) {
                    insertActivityLog("صيانة الكروت", "لا خوادم Hotspot عاملة لتعطيلها قبل صيانة الكروت المنتهية", host)
                    deliverIfCurrent(generation) { onSuccess(emptyList()) }
                    return@launchSessionBound
                }

                // Evidence reads, sequential and proplist/query bounded for a
                // weak router: who is talking to this API endpoint, whether
                // that source is a Hotspot client, which interface ARP places
                // it on, and which subnets the Hotspot interfaces serve.
                val apiPort = capturedConnection?.port ?: api.port
                val managementSources = api.executeStrict(
                    "/ip/firewall/connection/print",
                    ".proplist=protocol,tcp-state,src-address,dst-address",
                    "?dst-address=$host:$apiPort",
                    "?protocol=tcp",
                ).filter { row ->
                    val state = row["tcp-state"]?.trim()?.lowercase()
                    state == null || state == "established"
                }.mapNotNull { row ->
                    row["src-address"]?.substringBeforeLast(':')?.trim()
                        ?.takeIf { it.isNotEmpty() }
                }.distinct()

                val sourceForQueries = managementSources.singleOrNull()
                val activeAddresses = if (sourceForQueries == null) {
                    emptyList()
                } else {
                    api.executeStrict(
                        "/ip/hotspot/active/print",
                        ".proplist=address,server",
                        "?address=$sourceForQueries",
                    ).mapNotNull { it["address"] }
                }
                val arpInterfaces = if (sourceForQueries == null) {
                    emptyList()
                } else {
                    api.executeStrict(
                        "/ip/arp/print",
                        ".proplist=address,interface,complete,disabled",
                        "?address=$sourceForQueries",
                    ).filter { row ->
                        !isDisabledValue(row["disabled"]) &&
                            row["complete"]?.trim()?.lowercase() !in setOf("false", "no")
                    }.mapNotNull { it["interface"] }
                }
                val interfaceAddresses = api.executeStrict(
                    "/ip/address/print", ".proplist=address,interface,disabled",
                ).map { row ->
                    InterfaceAddressRow(
                        interfaceName = row["interface"],
                        cidr = row["address"],
                        disabled = isDisabledValue(row["disabled"]),
                    )
                }

                when (val plan = HotspotDisablePlanner.plan(
                    servers = servers,
                    managementSourceIps = managementSources,
                    hotspotActiveAddresses = activeAddresses,
                    arpInterfaceNames = arpInterfaces,
                    interfaceAddresses = interfaceAddresses,
                )) {
                    is HotspotDisablePlan.Refused -> {
                        insertActivityLog("صيانة الكروت", "رُفض تعطيل Hotspot حمايةً لاتصال الإدارة: ${plan.reasonAr}", host)
                        deliverIfCurrent(generation) { onError(plan.reasonAr, emptyList()) }
                        return@launchSessionBound
                    }
                    is HotspotDisablePlan.Ready -> {
                        plan.serverIds.forEach { id ->
                            // Add before the write: a timeout may occur after
                            // RouterOS applied it, and rollback must cover it.
                            attemptedIds.add(id)
                            api.executeStrict("/ip/hotspot/set", mapOf("numbers" to id, "disabled" to "yes"))
                        }
                        // Post-execution verification: every planned server
                        // reads back disabled AND the management API still
                        // answers a light read afterwards.
                        val unverified = HotspotDisablePlanner.unverifiedAfterDisable(
                            plan.serverIds, hotspotRows(),
                        )
                        if (unverified.isNotEmpty()) {
                            throw IOException(
                                "لم يتحقق تعطيل خوادم Hotspot التالية بعد التنفيذ: " +
                                    unverified.joinToString(),
                            )
                        }
                        api.executeStrict("/system/resource/print", ".proplist=version")
                            .firstOrNull()
                            ?: throw IOException("تعذّر التحقق من بقاء اتصال الإدارة بعد تعطيل Hotspot")
                        insertActivityLog(
                            "صيانة الكروت",
                            "تم تعطيل ${plan.serverIds.size} سيرفر هوتسبوت مؤقتًا بعد إثبات استقلال اتصال الإدارة والتحقق بعد التنفيذ",
                            host,
                        )
                        deliverIfCurrent(generation) { onSuccess(attemptedIds.toList()) }
                    }
                }
            } catch (e: Exception) {
                val stillDisabled = mutableListOf<String>()
                attemptedIds.asReversed().forEach { id ->
                    try {
                        api.executeStrict("/ip/hotspot/set", mapOf("numbers" to id, "disabled" to "no"))
                    } catch (e: Exception) {
                        // Rollback must run to completion even under
                        // cancellation: a skipped server stays disabled.
                        stillDisabled.add(id)
                    }
                }
                val rollbackNote = when {
                    attemptedIds.isEmpty() -> ""
                    stillDisabled.isEmpty() -> " تم التراجع عن التعطيلات الجزئية."
                    else -> " تعذر إعادة تفعيل بعض الخوادم؛ معرّفاتها: ${stillDisabled.joinToString()}"
                }
                insertActivityLog("صيانة الكروت", "فشل تعطيل Hotspot: ${e.message}.$rollbackNote", host)
                deliverIfCurrent(generation) { onError((e.message ?: "فشل تعطيل الهوتسبوت") + rollbackNote, stillDisabled) }
            }
        }
    }

    /**
     * Repairs specifically confirmed cards: re-enables exactly the named
     * User Manager cards that fresh router evidence still shows disabled
     * with a valid (non-exhausted) profile. The confirmation list is the
     * outer bound — cards that became active, expired, or vanished since
     * confirmation are skipped and counted, never substituted. Writes are
     * sequential and capped for a weak router, then verified by re-reading
     * the named cards; only verified repairs update local state.
     */
    fun repairSelectedCards(
        confirmedUsernames: List<String>,
        onSuccess: (repaired: Int, skipped: Int) -> Unit,
        onError: (String) -> Unit,
    ) {
        val confirmed = confirmedUsernames.map { it.trim() }
            .filter { it.isNotEmpty() }.distinct()
        if (confirmed.isEmpty()) {
            repositoryScope.launch(AppDispatchers.main) {
                onError("لم تُحدد أي كروت للإصلاح")
            }
            return
        }
        if (confirmed.size > CardRepairPolicy.MAX_CARDS_PER_RUN) {
            repositoryScope.launch(AppDispatchers.main) {
                onError(
                    "الحد الأقصى لإصلاح دفعة واحدة هو " +
                        "${CardRepairPolicy.MAX_CARDS_PER_RUN} كرت؛ قسّم التحديد ثم أعد المحاولة",
                )
            }
            return
        }
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر")
            }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            val host = capturedConnection?.host ?: ""
            if (api == null) {
                deliverIfCurrent(generation) {
                    onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر")
                }
                return@launchSessionBound
            }
            try {
                // Fresh evidence first: never repair from a stale local list.
                val freshRows = api.executeStrict(
                    "$umBase/user/print",
                    ".proplist=.id,name,disabled,profile,actual-profile,uptime-used",
                )
                val freshUsers = applyRouterExpiry(api, mapUserManagerRows(freshRows))
                val selection = CardRepairPolicy.select(
                    confirmedUsernames = confirmed,
                    freshCandidates = freshUsers.map { user ->
                        CardRepairCandidate(
                            username = user.username,
                            active = user.active,
                            profileExpired = user.profileExpired,
                        )
                    },
                )
                if (selection.repairable.isEmpty()) {
                    throw IOException(
                        "لا كرت من المحددة قابل للإصلاح الآن؛ " +
                            "قد تكون مفعّلة أصلاً أو منتهية الباقة أو غير موجودة",
                    )
                }
                val idsByName = freshRows.mapNotNull { row ->
                    val name = row["name"]?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    val id = row[".id"]?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    name to id
                }.toMap()

                val attempted = mutableListOf<String>()
                var firstWriteError: String? = null
                selection.repairable.forEach { username ->
                    val id = idsByName[username]
                    if (id == null) {
                        if (firstWriteError == null) {
                            firstWriteError = "كرت محدد بلا معرّف مقروء من الراوتر"
                        }
                        return@forEach
                    }
                    try {
                        umWrite(api, "user/set", mapOf("numbers" to id, "disabled" to "no"))
                        attempted.add(username)
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                        if (firstWriteError == null) firstWriteError = e.message
                    }
                }

                // Verify by re-reading: a write the router accepted but did
                // not apply must not be reported as repaired.
                val afterRows = api.executeStrict(
                    "$umBase/user/print", ".proplist=.id,name,disabled",
                )
                val verified = attempted.filter { username ->
                    afterRows.any { row ->
                        row["name"] == username && !isDisabledValue(row["disabled"])
                    }
                }.toSet()
                if (verified.isNotEmpty()) {
                    requireCurrent(generation)
                    _userManagerUsers.update { list ->
                        list.map { user ->
                            if (user.username in verified) user.copy(active = true) else user
                        }
                    }
                }
                val failed = selection.repairable.size - verified.size
                insertActivityLog(
                    "صيانة الكروت",
                    "إصلاح كروت محددة: أُعيد تفعيل ${verified.size} كرت، " +
                        "تُخطي ${selection.skipped.size}، فشل $failed",
                    host,
                )
                deliverIfCurrent(generation) {
                    if (failed == 0) {
                        onSuccess(verified.size, selection.skipped.size)
                    } else {
                        onError(
                            "أُصلح ${verified.size} من ${selection.repairable.size} كرت محدد " +
                                "وتُخطي ${selection.skipped.size}؛ تعذّر إصلاح الباقي" +
                                (firstWriteError?.let { ": $it" } ?: " أو لم يتحقق تفعيله"),
                        )
                    }
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                insertActivityLog("صيانة الكروت", "فشل إصلاح كروت محددة: ${e.message}", host)
                deliverIfCurrent(generation) {
                    onError(e.message ?: "فشل إصلاح الكروت المحددة")
                }
            }
        }
    }

    /** Step 5 — v6 follows the supplied maintenance sequence and purges sessions
     *  and logs only after the wizard's separate destructive-action confirmation.
     *  The fallback branch is defensive only and unreachable under the v6 gate. */
    fun cleanStaleUserManagerSessions(onSuccess: (Int) -> Unit, onError: (String) -> Unit) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            val host = capturedConnection?.host ?: ""
            if (api == null) {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
                return@launchSessionBound
            }
            try {
                var removed = 0
                if (detectUmFlavor(api) == UmFlavor.V6) {
                    // Follow the established RouterOS v6 maintenance sequence, but
                    // the UI requires a separate confirmation because this closes
                    // every User Manager session and deletes its usage log.
                    val sessions = api.executeStrict("/tool/user-manager/session/print")
                    sessions.forEach { session ->
                        val id = session[".id"] ?: throw java.io.IOException("جلسة بلا معرّف؛ أُوقف التنظيف لتجنب حذف غير مكتمل")
                        api.executeStrict("/tool/user-manager/session/close-session", mapOf("numbers" to id))
                    }
                    sessions.forEach { session ->
                        val id = session[".id"] ?: throw java.io.IOException("جلسة بلا معرّف؛ أُوقف التنظيف لتجنب حذف غير مكتمل")
                        api.executeStrict("/tool/user-manager/session/remove", mapOf("numbers" to id))
                        removed++
                    }
                    val logs = api.executeStrict("/tool/user-manager/log/print")
                    logs.forEach { log ->
                        val id = log[".id"] ?: throw java.io.IOException("سجل استخدام بلا معرّف؛ أُوقف حذف السجلات")
                        api.executeStrict("/tool/user-manager/log/remove", mapOf("numbers" to id))
                    }
                    insertActivityLog("صيانة الكروت", "تم إغلاق وحذف $removed جلسة User Manager ومسح سجلات الاستخدام على RouterOS v6", host)
                    deliverIfCurrent(generation) { onSuccess(removed) }
                } else {
                    // Defensive fallback; unreachable while the v6 gate holds.
                    // Restrict it to sessions for users that no longer exist;
                    // never close live user sessions or purge the usage log.
                    var routerUsers: List<Map<String, String>> = emptyList()
                    var userReadSucceeded = false
                    var userReadError: Exception? = null
                    for (base in umBases) {
                        try {
                            routerUsers = api.executeStrict("$base/user/print")
                            userReadSucceeded = true
                            break
                        } catch (e: Exception) {
                            if (e is kotlinx.coroutines.CancellationException) throw e
                            userReadError = e
                        }
                    }
                    if (!userReadSucceeded) throw userReadError ?: java.io.IOException("تعذر قراءة مستخدمي User Manager")
                    val sessions = api.executeStrict("$umBase/session/print")
                    val knownUsers = routerUsers.mapNotNull { it["name"] ?: it["username"] }.toSet()
                    if (sessions.isNotEmpty() && knownUsers.isEmpty()) {
                        throw java.io.IOException("تعذر التحقق من أسماء المستخدمين؛ لم تُحذف أي جلسة احتياطًا")
                    }
                    val orphaned = sessions.filter { session ->
                        val username = session["user"] ?: session["username"] ?: session["name"]
                        username != null && username !in knownUsers
                    }
                    var firstError: String? = null
                    orphaned.forEach { session ->
                        val id = session[".id"] ?: return@forEach
                        try {
                            umWrite(api, "session/remove", mapOf("numbers" to id))
                            removed++
                        } catch (e: Exception) {
                            if (e is kotlinx.coroutines.CancellationException) throw e
                            if (firstError == null) firstError = e.message
                        }
                    }
                    insertActivityLog("صيانة الكروت", "تم حذف $removed جلسة User Manager يتيمة فقط؛ لم تُغلق جلسات المستخدمين ولم تُحذف سجلات الاستخدام", host)
                    deliverIfCurrent(generation) {
                        if (firstError == null) onSuccess(removed)
                        else onError("حُذفت $removed جلسة يتيمة، وتعذر حذف بعض الجلسات: $firstError")
                    }
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                deliverIfCurrent(generation) { onError(e.message ?: "فشل تنظيف سجلات User Manager") }
            }
        }
    }

    /** Step 6 — on v6, first runs the real, documented router-side command
     *  `/tool/user-manager/database/rebuild`, which compacts/rebuilds the
     *  User Manager database on the router itself (MikroTik recommends
     *  running it after deleting unused users and clearing logs — exactly
     *  the order steps 4→5→6 already follow). That command can take a while
     *  and the router may not answer while it runs, so a read timeout here
     *  is treated as "sent and still running," not a failure. Either way,
     *  this then re-syncs the app's own local cache of the User Manager
     *  profiles+users database (StateFlow + Room) from the router's current
     *  (post-deletion) state. Runs inline (not via the fire-and-forget
     *  refreshData()/fetchRealNativeData()) so onSuccess only fires once the
     *  resync has actually finished. */
    fun rebuildUserManagerLocalDatabase(onSuccess: () -> Unit, onError: (String) -> Unit) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            val conn = capturedConnection
            if (api == null || conn == null) {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
                return@launchSessionBound
            }
            var rebuildNote = ""
            var rebuildFailure: String? = null
            val flavor = detectUmFlavor(api)
            if (flavor == UmFlavor.V6) {
                try {
                    api.executeStrict("/tool/user-manager/database/rebuild")
                    rebuildNote = " وتمت إعادة بناء قاعدة البيانات على الراوتر (database/rebuild)"
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    if (isLikelyRouterTimeout(e)) {
                        rebuildNote = " — أُرسل أمر إعادة البناء database/rebuild للراوتر (قد يستغرق دون رد فوري)"
                    } else {
                        rebuildFailure = "تعذّرت إعادة بناء قاعدة User Manager على الراوتر: ${e.message}"
                    }
                }
                val rebuildMessage = rebuildFailure
                if (rebuildMessage != null) {
                    val message = rebuildMessage
                    deliverIfCurrent(generation) { onError(message) }
                    return@launchSessionBound
                }
                // Match the v6 maintenance script's settling window before the
                // next destructive database operation is enabled in the wizard.
                delay(20_000)
            }
            try {
                val umProfList = confirmedRows(api, "$umBase/profile/print")
                    ?: throw IOException(api.lastError ?: "تعذرت قراءة باقات User Manager من الراوتر")
                val limitations = if (umProfList.isEmpty()) emptyMap()
                    else umReadProfileLimitations(api)
                val umProfiles = umProfList.map { p ->
                    val name = p["name"] ?: p["name-for-users"] ?: "default"
                    val lim = limitations[name] ?: emptyMap()
                    UserManagerProfile(
                        name = name,
                        validity = p["validity"]?.takeIf { it.isNotBlank() } ?: "",
                        price = p["price"]?.toDoubleOrNull()?.toInt() ?: 0,
                        downloadLimit = lim["download-limit"] ?: lim["transfer-limit"] ?: lim["rate-limit-rx"] ?: p["download-limit"] ?: "unlimited",
                        uptimeLimit = lim["uptime-limit"] ?: lim["uptime"] ?: p["uptime-limit"] ?: "unlimited",
                        templateName = linkedTemplateName(name),
                        sharedUsers = p["override-shared-users"]?.toIntOrNull() ?: 1
                    )
                }
                requireCurrent(generation)
                _userManagerProfiles.value = umProfiles
                cacheDao.replaceUserManagerProfiles(
                    RouterIdentity.of(conn),
                    umProfiles.map {
                        CachedUserManagerProfile(
                            routerKey = RouterIdentity.of(conn),
                            name = it.name, routerHost = conn.host, validity = it.validity, price = it.price,
                            sharedUsers = it.sharedUsers, downloadLimit = it.downloadLimit,
                            uptimeLimit = it.uptimeLimit, templateName = it.templateName
                        )
                    }
                )

                val umList = confirmedRows(api, "$umBase/user/print")
                    ?: throw IOException(api.lastError ?: "تعذرت قراءة كروت User Manager من الراوتر")
                val umUsers = applyRouterExpiry(api, mapUserManagerRows(umList))
                requireCurrent(generation)
                _userManagerUsers.value = umUsers
                cacheUserManagerSnapshot(conn, umUsers)

                insertActivityLog("صيانة الكروت", "تمت إعادة بناء قاعدة بيانات User Manager المحلية من الراوتر (${umUsers.size} مستخدم، ${umProfiles.size} باقة)$rebuildNote", conn.host)
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                deliverIfCurrent(generation) { onError(e.message ?: "فشل إعادة بناء قاعدة User Manager") }
            }
        }
    }

    /** Step 7 — on v6, first runs the real, documented router-side command
     *  `/tool/user-manager/database/rebuild-log` (confirmed from the same
     *  verified production maintenance script as step 6's database/rebuild;
     *  same tolerant handling since it can run for a while without
     *  responding). Then rebuilds the local user-manager *sessions* store by
     *  re-reading $umBase/session/print (reflects the cleanup step 5 just did
     *  on the router). Distinct from step 6, which rebuilds the profiles/users
     *  cache. */
    fun rebuildUserManagerLocalRecords(onSuccess: (Int) -> Unit, onError: (String) -> Unit) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError(if (_isConnected.value) umRequiresNativeApiMessage() else "غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            var rebuildLogNote = ""
            var rebuildLogFailure: String? = null
            if (api != null && detectUmFlavor(api) == UmFlavor.V6) {
                try {
                    api.executeStrict("/tool/user-manager/database/rebuild-log")
                    rebuildLogNote = " وتمت إعادة بناء سجل الاستخدام على الراوتر (database/rebuild-log)"
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    if (isLikelyRouterTimeout(e)) {
                        rebuildLogNote = " — أُرسل أمر إعادة بناء السجل database/rebuild-log للراوتر (قد يستغرق دون رد فوري)"
                    } else {
                        rebuildLogFailure = "تعذّرت إعادة بناء سجل User Manager على الراوتر: ${e.message}"
                    }
                }
                val rebuildLogMessage = rebuildLogFailure
                if (rebuildLogMessage != null) {
                    val message = rebuildLogMessage
                    deliverIfCurrent(generation) { onError(message) }
                    return@launchSessionBound
                }
                delay(20_000)
            }
            fetchUserManagerSessions(
                onSuccess = { sessions ->
                    insertActivityLog("صيانة الكروت", "تمت إعادة بناء مخزن سجلات User Manager المحلي (${sessions.size} جلسة)$rebuildLogNote", capturedConnection?.host ?: "")
                    onSuccess(sessions.size)
                },
                onError = onError
            )
        }
    }

    /** Step 8 — re-enables exactly the hotspot servers step 2 disabled. */
    fun restoreHotspotAfterMaintenance(disabledServerIds: List<String>, onSuccess: () -> Unit, onError: (String) -> Unit) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            val host = capturedConnection?.host ?: ""
            if (api == null) {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر") }
                return@launchSessionBound
            }
            try {
                disabledServerIds.forEach { id ->
                    api.executeStrict("/ip/hotspot/set", mapOf("numbers" to id, "disabled" to "no"))
                }
                insertActivityLog("صيانة الكروت", "تمت إعادة تفعيل ${disabledServerIds.size} سيرفر هوتسبوت بعد التنظيف", host)
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                deliverIfCurrent(generation) { onError(e.message ?: "فشل إعادة تفعيل الهوتسبوت") }
            }
        }
    }

    /** Step 9 — re-enables and verifies the Hotspot servers disabled by this
     *  wizard, waits briefly, then sends the final router reboot. */
    fun verifyHotspotAndRebootRouter(
        disabledServerIds: List<String>,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            val host = capturedConnection?.host ?: ""
            if (api == null) {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر") }
                return@launchSessionBound
            }
            try {
                val targetIds = disabledServerIds.toSet()
                if (targetIds.isNotEmpty()) {
                    val before = api.executeStrict("/ip/hotspot/print")
                    before.filter { row -> row[".id"]?.let(targetIds::contains) == true && isDisabledValue(row["disabled"]) }
                        .forEach { server ->
                            val id = server[".id"] ?: return@forEach
                            api.executeStrict("/ip/hotspot/set", mapOf("numbers" to id, "disabled" to "no"))
                        }
                    val after = api.executeStrict("/ip/hotspot/print")
                    val foundIds = after.mapNotNull { it[".id"] }.toSet()
                    val missingIds = targetIds - foundIds
                    if (missingIds.isNotEmpty()) {
                        throw java.io.IOException(
                            "تعذر العثور على خوادم Hotspot التي عطّلها المعالج؛ أُوقف reboot: ${missingIds.joinToString()}"
                        )
                    }
                    val stillDisabled = after.filter { row -> row[".id"]?.let(targetIds::contains) == true && isDisabledValue(row["disabled"]) }
                    if (stillDisabled.isNotEmpty()) {
                        throw java.io.IOException(
                            "لم تُفعّل خوادم Hotspot التالية؛ أُوقف reboot: ${stillDisabled.mapNotNull { it[".id"] }.joinToString()}"
                        )
                    }
                }
                insertActivityLog("صيانة الكروت", "تم التحقق من إعادة تفعيل خوادم Hotspot التي عطّلها المعالج قبل إعادة التشغيل", host)
                delay(5_000)
                deliverIfCurrent(generation) {
                    rebootRouter(
                        onSuccess = { onSuccess("تمت إعادة تفعيل Hotspot والتحقق منها، ثم أُرسل أمر إعادة التشغيل. $it") },
                        onError = onError
                    )
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                insertActivityLog("صيانة الكروت", "أُوقف reboot لأن إعادة تفعيل Hotspot أو التحقق منها فشل: ${e.message}", host)
                deliverIfCurrent(generation) { onError("لن يُعاد تشغيل الراوتر قبل استعادة Hotspot والتحقق منه: ${e.message}") }
            }
        }
    }

    /* =========================================
       TOOLS & SERVICES REPOSITORY EXTENSIONS
       ========================================= */

    fun setHtmlDirectory(dirName: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api != null) {
                try {
                    com.example.core.routeros.RouterOsInputValidation.htmlDirectoryError(dirName)
                        ?.let { throw java.io.IOException(it) }
                    val profiles = api.execute("/ip/hotspot/profile/print")
                    val firstId = profiles.firstOrNull()?.get(".id")
                        ?: throw java.io.IOException("الراوتر لم يرجع أي بروفايل هوتسبوت لتطبيق المجلد عليه")
                    api.executeStrict("/ip/hotspot/profile/set", "=numbers=$firstId", "=html-directory=$dirName")
                    insertActivityLog("تغيير مجلد الهوتسبوت", "تم ضبط مجلد صفحة تسجيل الدخول إلى: $dirName", capturedConnection?.host ?: "")
                    deliverIfCurrent(generation) { onSuccess() }
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    deliverIfCurrent(generation) { onError("فشل تطبيق مجلد الهوتسبوت: ${e.message}") }
                }
            } else {
                deliverIfCurrent(generation) { onError("غير متصل بالراوتر حالياً") }
            }
        }
    }

    fun toggleFreeHotspot(enableFree: Boolean, onSuccess: () -> Unit, onError: (String) -> Unit) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api != null) {
                try {
                    val servers = api.execute("/ip/hotspot/print")
                    for (srv in servers) {
                        val srvId = srv[".id"] ?: continue
                        api.executeStrict("/ip/hotspot/set", "=numbers=$srvId", "=disabled=${if (enableFree) "yes" else "no"}")
                    }
                    val statusText = if (enableFree) "تم فتح الشبكة مجاناً بنجاح" else "تم إعادة تشغيل نظام كروت الهوتسبوت"
                    insertActivityLog("حالة الهوتسبوت", statusText, capturedConnection?.host ?: "")
                    deliverIfCurrent(generation) { onSuccess() }
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    deliverIfCurrent(generation) { onError("فشل تغيير حالة السيرفر: ${e.message}") }
                }
            } else {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر") }
            }
        }
    }

    fun toggleTtlBypass(blockSharing: Boolean, onSuccess: () -> Unit, onError: (String) -> Unit) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api != null) {
                try {
                    val rules = api.execute("/ip/firewall/mangle/print")
                    val existing = rules.find { it["comment"]?.contains("ABO_TALAL_ANTI_SHARE") == true }
                    if (blockSharing) {
                        if (existing == null) {
                            api.executeStrict(
                                "/ip/firewall/mangle/add",
                                "=chain=postrouting",
                                "=action=change-ttl",
                                "=new-ttl=set:1",
                                "=passthrough=yes",
                                "=comment=ABO_TALAL_ANTI_SHARE"
                            )
                        }
                    } else {
                        if (existing != null) {
                            val ruleId = existing[".id"] ?: ""
                            if (ruleId.isNotBlank()) {
                                api.executeStrict("/ip/firewall/mangle/remove", "=numbers=$ruleId")
                            }
                        }
                    }
                    insertActivityLog("مشاركة الإنترنت", if (blockSharing) "تفعيل TTL=1" else "تعطيل TTL=1", capturedConnection?.host ?: "")
                    deliverIfCurrent(generation) { onSuccess() }
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    deliverIfCurrent(generation) { onError("فشل تعديل قاعدة المانجل: ${e.message}") }
                }
            } else {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر") }
            }
        }
    }

    fun toggleInterface(interfaceName: String, enable: Boolean, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر")
            }
            return
        }
        val (generation, api) = session
        repositoryScope.launch {
            try {
                api.executeStrict("/interface/set", "=numbers=$interfaceName", "=disabled=${if (enable) "no" else "yes"}")
                refreshNativeInterfaces(api, generation)
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) { onError("تعذر تعديل المنفذ: ${e.message}") }
            }
        }
    }

    fun resetInterfaceCounters(interfaceName: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر")
            }
            return
        }
        val (generation, api) = session
        repositoryScope.launch {
            try {
                api.executeStrict("/interface/reset-counters", "=numbers=$interfaceName")
                refreshNativeInterfaces(api, generation)
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) { onError("فشل تصفير العدادات: ${e.message}") }
            }
        }
    }

    /**
     * Installs a Telegram notification plan: one script + one scheduler
     * per enabled event, narrow policy "read,test" on both (a scheduler
     * may not run a script whose policy exceeds its own), removal of the
     * known NetCraft entries for disabled events, then a verification
     * re-read. Only the plan's known names are ever created/removed.
     * A mid-plan failure reports the step and that earlier steps may
     * already be applied — never a blanket success.
     */
    fun installTelegramPlan(
        plan: com.example.data.telegram.TelegramBotLogic.InstallPlan,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val namePattern = Regex("[A-Za-z0-9_-]{1,64}")
        val knownScripts = com.example.data.telegram.TelegramBotLogic.TelegramEvent.entries.map { it.scriptName }.toSet()
        val knownSchedulers = com.example.data.telegram.TelegramBotLogic.TelegramEvent.entries.map { it.schedulerName }.toSet()
        val valid = plan.scripts.all { it.name in knownScripts && it.source.isNotBlank() } &&
            plan.schedulers.all {
                it.name in knownSchedulers && it.onEvent in knownScripts &&
                    it.startTime.matches(Regex("startup|\\d{2}:\\d{2}:\\d{2}")) &&
                    it.interval.matches(Regex("\\d+[smhd]"))
            } &&
            plan.removeScriptNames.all { it in knownScripts } &&
            plan.removeSchedulerNames.all { it in knownSchedulers } &&
            plan.scripts.all { namePattern.matches(it.name) }
        if (!valid) {
            repositoryScope.launch(AppDispatchers.main) {
                onError("خطة إشعارات Telegram غير صالحة؛ لم يُكتب شيء على الراوتر")
            }
            return
        }
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api == null) {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر") }
                return@launchSessionBound
            }
            var step = "قراءة السكربتات والمجدولات الحالية"
            try {
                val policy = com.example.data.telegram.TelegramBotLogic.SCRIPT_POLICY
                fun scriptRows() = api.executeStrict(
                    "/system/script/print", ".proplist=.id,name,policy,disabled"
                )
                fun schedulerRows() = api.executeStrict(
                    "/system/scheduler/print",
                    ".proplist=.id,name,start-time,interval,on-event,policy,disabled"
                )
                // 1) Remove schedulers of disabled events first so they
                //    cannot fire a script that is about to disappear.
                step = "إزالة مجدولات الأحداث المعطّلة"
                val schedulersBefore = schedulerRows()
                for (name in plan.removeSchedulerNames) {
                    schedulersBefore.find { it["name"] == name }?.get(".id")?.let { id ->
                        api.executeStrict("/system/scheduler/remove", "=numbers=$id")
                    }
                }
                // 2) Upsert scripts (policy narrowed on update too).
                step = "كتابة سكربتات الأحداث"
                val scriptsBefore = scriptRows()
                for (script in plan.scripts) {
                    val existing = scriptsBefore.find { it["name"] == script.name }
                    if (existing != null) {
                        api.executeStrict(
                            "/system/script/set",
                            "=numbers=${existing[".id"] ?: script.name}",
                            "=policy=$policy",
                            "=disabled=no",
                            "=source=${script.source}"
                        )
                    } else {
                        api.executeStrict(
                            "/system/script/add",
                            "=name=${script.name}",
                            "=policy=$policy",
                            "=source=${script.source}"
                        )
                    }
                }
                // 3) Upsert schedulers.
                step = "كتابة مجدولات الأحداث"
                val schedulersNow = schedulerRows()
                for (scheduler in plan.schedulers) {
                    val existing = schedulersNow.find { it["name"] == scheduler.name }
                    if (existing != null) {
                        api.executeStrict(
                            "/system/scheduler/set",
                            "=numbers=${existing[".id"] ?: scheduler.name}",
                            "=start-time=${scheduler.startTime}",
                            "=interval=${scheduler.interval}",
                            "=on-event=${scheduler.onEvent}",
                            "=policy=$policy",
                            "=disabled=no"
                        )
                    } else {
                        api.executeStrict(
                            "/system/scheduler/add",
                            "=name=${scheduler.name}",
                            "=start-time=${scheduler.startTime}",
                            "=interval=${scheduler.interval}",
                            "=on-event=${scheduler.onEvent}",
                            "=policy=$policy"
                        )
                    }
                }
                // 4) Remove scripts of disabled events.
                step = "إزالة سكربتات الأحداث المعطّلة"
                val scriptsNow = scriptRows()
                for (name in plan.removeScriptNames) {
                    scriptsNow.find { it["name"] == name }?.get(".id")?.let { id ->
                        api.executeStrict("/system/script/remove", "=numbers=$id")
                    }
                }
                // 5) Verify by re-reading: every planned script/scheduler
                //    present, enabled, narrow policy; removed names gone.
                step = "التحقق بعد الكتابة"
                val finalScripts = scriptRows()
                val finalSchedulers = schedulerRows()
                fun isDisabled(row: Map<String, String>) =
                    row["disabled"]?.trim()?.lowercase() in setOf("true", "yes", "on", "1")
                for (script in plan.scripts) {
                    val row = finalScripts.find { it["name"] == script.name }
                        ?: throw IOException("لم يظهر السكربت ${script.name} بعد الكتابة")
                    if (isDisabled(row)) throw IOException("السكربت ${script.name} معطّل بعد الكتابة")
                    val rowPolicy = row["policy"].orEmpty()
                    if (rowPolicy.isNotBlank() && rowPolicy.split(",").map { it.trim() }.toSet() != setOf("read", "test")) {
                        throw IOException("صلاحية السكربت ${script.name} ليست read,test كما طُلبت: $rowPolicy")
                    }
                }
                for (scheduler in plan.schedulers) {
                    val row = finalSchedulers.find { it["name"] == scheduler.name }
                        ?: throw IOException("لم يظهر المجدول ${scheduler.name} بعد الكتابة")
                    if (isDisabled(row)) throw IOException("المجدول ${scheduler.name} معطّل بعد الكتابة")
                }
                for (name in plan.removeSchedulerNames) {
                    if (finalSchedulers.any { it["name"] == name }) {
                        throw IOException("المجدول $name ما زال موجوداً بعد الإزالة")
                    }
                }
                for (name in plan.removeScriptNames) {
                    if (finalScripts.any { it["name"] == name }) {
                        throw IOException("السكربت $name ما زال موجوداً بعد الإزالة")
                    }
                }
                insertActivityLog(
                    "تيليجرام",
                    "تثبيت إشعارات تيليجرام على الراوتر: " +
                        if (plan.events.isEmpty()) "إزالة كل الأحداث"
                        else plan.events.joinToString("، ") { it.arabicLabel },
                    capturedConnection?.host ?: ""
                )
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) {
                    onError("تعذر إكمال تثبيت إشعارات Telegram عند خطوة «$step»: ${e.message}. قد تكون خطوات سابقة طُبّقت؛ راجع System > Scripts/Scheduler على الراوتر ثم أعد التثبيت.")
                }
            }
        }
    }

    fun executePing(target: String, count: Int = 4, onResult: (String) -> Unit) {
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onResult("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        launchSessionBound(generation) {
            val cleanTarget = target.trim()
            val api: MikroTikNativeApi? = capturedApi
            if (api != null) {
                try {
                    com.example.core.routeros.RouterOsInputValidation.pingTargetError(cleanTarget, count)
                        ?.let { throw java.io.IOException(it) }
                    val res = api.executeStrict("/ping", "=address=$cleanTarget", "=count=$count")
                    // Only fields the router actually returned; no
                    // invented size/TTL/time defaults.
                    val output = com.example.domain.tools.RouterToolsLogic
                        .formatPingRows(cleanTarget, res)
                    deliverIfCurrent(generation) { onResult(output) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    deliverIfCurrent(generation) { onResult("خطأ أثناء تنفيذ Ping: ${e.message}") }
                }
            } else {
                deliverIfCurrent(generation) { onResult("غير متصل بالراوتر") }
            }
        }
    }

    /**
     * Bounded traceroute via the documented RouterOS v6 command
     * /tool/traceroute: one round (count=1), max-hops capped, short
     * per-hop timeout, no reverse DNS. Without count the tool repeats
     * forever, so count is always sent.
     */
    fun executeTraceroute(target: String, onResult: (String) -> Unit) {
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onResult("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        launchSessionBound(generation) {
            val cleanTarget = target.trim()
            val api: MikroTikNativeApi? = capturedApi
            if (api != null) {
                try {
                    com.example.core.routeros.RouterOsInputValidation.pingTargetError(cleanTarget, 1)
                        ?.let { throw java.io.IOException(it) }
                    val logic = com.example.domain.tools.RouterToolsLogic
                    val res = api.executeStrict(
                        "/tool/traceroute",
                        "=address=$cleanTarget",
                        "=count=1",
                        "=max-hops=${logic.TRACEROUTE_MAX_HOPS}",
                        "=timeout=${logic.TRACEROUTE_TIMEOUT}",
                        "=use-dns=no"
                    )
                    deliverIfCurrent(generation) {
                        onResult(logic.formatTracerouteRows(cleanTarget, res))
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    deliverIfCurrent(generation) { onResult("خطأ أثناء تنفيذ Traceroute: ${e.message}") }
                }
            } else {
                deliverIfCurrent(generation) { onResult("غير متصل بالراوتر") }
            }
        }
    }

    // ------------------------------------------------------------------
    // Netwatch (monitor-only entries: no up/down scripts are ever set)
    // and Hotspot IP-binding deletion. Every write re-resolves the entry
    // by .id + host/MAC first and verifies by re-reading afterwards.
    // ------------------------------------------------------------------

    private fun netwatchRows(api: MikroTikNativeApi): List<Map<String, String>> =
        printWithProplist(
            api, "/tool/netwatch/print",
            com.example.domain.tools.RouterToolsLogic.sections.getValue("netwatch").proplist
        )

    fun addNetwatch(
        host: String,
        intervalSeconds: Int,
        timeoutSeconds: Int,
        comment: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val cleanHost = host.trim()
        val cleanComment = comment.trim()
        com.example.domain.tools.RouterToolsLogic
            .netwatchError(cleanHost, intervalSeconds, timeoutSeconds, cleanComment)
            ?.let { error ->
                repositoryScope.launch(AppDispatchers.main) { onError(error) }
                return
            }
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val routerHost = _currentConnection.value?.host ?: ""
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api == null) {
                deliverIfCurrent(generation) { onError("غير متصل بالراوتر") }
                return@launchSessionBound
            }
            try {
                if (netwatchRows(api).any { it["host"] == cleanHost }) {
                    throw IOException("يوجد قيد Netwatch للمضيف $cleanHost أصلاً؛ لم يُضف قيد مكرر")
                }
                val params = mutableMapOf(
                    "host" to cleanHost,
                    "interval" to "${intervalSeconds}s",
                    "timeout" to "${timeoutSeconds}s",
                    "disabled" to "no"
                )
                if (cleanComment.isNotEmpty()) params["comment"] = cleanComment
                // Deliberately no up-script/down-script: monitor only.
                api.executeStrict("/tool/netwatch/add", params)
                val created = netwatchRows(api).find { it["host"] == cleanHost }
                    ?: throw IOException("لم يظهر قيد Netwatch للمضيف $cleanHost بعد الإضافة؛ تحقق من الراوتر")
                if (isDisabledValue(created["disabled"])) {
                    throw IOException("أُضيف قيد Netwatch للمضيف $cleanHost لكنه معطّل على الراوتر")
                }
                insertActivityLog("Netwatch", "إضافة مراقبة Netwatch للمضيف $cleanHost كل ${intervalSeconds} ثانية", routerHost)
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) { onError(e.message ?: "فشل إضافة قيد Netwatch") }
            }
        }
    }

    fun setNetwatchDisabled(
        id: String,
        host: String,
        disabled: Boolean,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) = mutateNetwatch(id, host, onSuccess, onError) { api, row ->
        api.executeStrict(
            "/tool/netwatch/set",
            "=numbers=${row[".id"]}",
            "=disabled=${if (disabled) "yes" else "no"}"
        )
        val after = netwatchRows(api).find { it[".id"] == row[".id"] && it["host"] == host }
            ?: throw IOException("اختفى قيد Netwatch للمضيف $host أثناء التعديل")
        if (isDisabledValue(after["disabled"]) != disabled) {
            throw IOException("لم تتغير حالة قيد Netwatch للمضيف $host كما طُلب")
        }
        if (disabled) "تعطيل مراقبة Netwatch للمضيف $host" else "تفعيل مراقبة Netwatch للمضيف $host"
    }

    fun deleteNetwatch(
        id: String,
        host: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) = mutateNetwatch(id, host, onSuccess, onError) { api, row ->
        api.executeStrict("/tool/netwatch/remove", "=numbers=${row[".id"]}")
        if (netwatchRows(api).any { it[".id"] == row[".id"] }) {
            throw IOException("قيد Netwatch للمضيف $host ما زال موجوداً بعد الحذف")
        }
        "حذف مراقبة Netwatch للمضيف $host"
    }

    private fun mutateNetwatch(
        id: String,
        host: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
        action: (MikroTikNativeApi, Map<String, String>) -> String
    ) {
        if (!com.example.domain.tools.RouterToolsLogic.isRouterOsId(id) || host.isBlank()) {
            repositoryScope.launch(AppDispatchers.main) {
                onError("معرف قيد Netwatch غير صالح؛ حدّث القائمة وحاول من جديد")
            }
            return
        }
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val routerHost = _currentConnection.value?.host ?: ""
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api == null) {
                deliverIfCurrent(generation) { onError("غير متصل بالراوتر") }
                return@launchSessionBound
            }
            try {
                // Re-resolve by .id AND host: a stale list must never
                // mutate a different entry that reused the position.
                val row = netwatchRows(api).find { it[".id"] == id && it["host"] == host }
                    ?: throw IOException("قيد Netwatch للمضيف $host لم يعد موجوداً بنفس المعرف؛ لم يُعدّل شيء. حدّث القائمة.")
                val logLine = action(api, row)
                insertActivityLog("Netwatch", logLine, routerHost)
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) { onError(e.message ?: "فشل تعديل قيد Netwatch") }
            }
        }
    }

    fun deleteIpBinding(
        id: String,
        macAddress: String,
        address: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!com.example.domain.tools.RouterToolsLogic.isRouterOsId(id)) {
            repositoryScope.launch(AppDispatchers.main) {
                onError("معرف قيد IP Binding غير صالح؛ حدّث القائمة وحاول من جديد")
            }
            return
        }
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val routerHost = _currentConnection.value?.host ?: ""
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api == null) {
                deliverIfCurrent(generation) { onError("غير متصل بالراوتر") }
                return@launchSessionBound
            }
            try {
                val proplist = com.example.domain.tools.RouterToolsLogic
                    .sections.getValue("ip_bindings").proplist
                fun rows() = printWithProplist(api, "/ip/hotspot/ip-binding/print", proplist)
                val row = rows().find {
                    it[".id"] == id &&
                        (macAddress.isBlank() || it["mac-address"]?.equals(macAddress, ignoreCase = true) == true) &&
                        (address.isBlank() || it["address"] == address)
                } ?: throw IOException("قيد IP Binding لم يعد موجوداً بنفس المعرف والبيانات؛ لم يُحذف شيء. حدّث القائمة.")
                api.executeStrict("/ip/hotspot/ip-binding/remove", "=numbers=${row[".id"]}")
                if (rows().any { it[".id"] == row[".id"] }) {
                    throw IOException("قيد IP Binding ما زال موجوداً بعد الحذف")
                }
                insertActivityLog(
                    "IP Binding",
                    "حذف قيد IP Binding للجهاز ${row["mac-address"] ?: macAddress} (${row["type"] ?: ""})",
                    routerHost
                )
                deliverIfCurrent(generation) { onSuccess() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) { onError(e.message ?: "فشل حذف قيد IP Binding") }
            }
        }
    }

    fun fetchGenericSectionData(
        categoryKey: String,
        onSuccess: (GenericSectionResult) -> Unit,
        onError: (String) -> Unit
    ) {
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) {
                onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر")
            }
            return
        }
        val (generation, api) = session
        repositoryScope.launch {
            try {
                val logic = com.example.domain.tools.RouterToolsLogic
                val spec = logic.sections[categoryKey]
                if (spec == null) {
                    deliverIfCurrent(generation) {
                        onError(
                            if (categoryKey == "torch") {
                                "Torch أداة مراقبة تفاعلية مستمرة لا يمكن عرضها كقائمة — استخدم WinBox لتشغيلها مباشرة على الراوتر"
                            } else {
                                "قسم غير معروف أو أُزيل من التطبيق: $categoryKey"
                            }
                        )
                    }
                    return@launch
                }
                // .proplist first so a weak router returns only displayed
                // fields; a !trap (unknown property on this v6 minor)
                // falls back once to the full print inside printWithProplist.
                val resList = printWithProplist(api, spec.command, spec.proplist)
                val capped = logic.capRows(resList, spec.rowLimit)
                val fieldSpec = sectionFieldSpecs[categoryKey] ?: SectionFieldSpec()
                val genericList = capped.rows.mapIndexed { idx, map ->
                    val title = fieldSpec.titleKeys.firstNotNullOfOrNull { map[it] }
                        ?: "عنصر #${idx + 1}"
                    val sub = fieldSpec.subtitleKeys.firstNotNullOfOrNull { map[it] } ?: ""
                    val disabled = isDisabledValue(map["disabled"])
                    // No invented "active" badge for rows without a
                    // disabled/status field (files, log lines, ...).
                    val status = map["status"]
                        ?: if (map.containsKey("disabled")) {
                            if (disabled) "معطّل" else "مفعّل"
                        } else ""
                    RouterGenericItem(
                        id = map[".id"] ?: idx.toString(),
                        title = title,
                        subtitle = sub,
                        status = status,
                        extra = map["comment"] ?: "",
                        isEnabled = !disabled,
                        // Never surface credential fields in generic lists.
                        rawProperties = map.filterKeys { key ->
                            val k = key.lowercase()
                            listOf("secret", "password", "passphrase", "psk",
                                "private", "community", "token", "auth", "key")
                                .none { k.contains(it) }
                        }
                    )
                }
                deliverIfCurrent(generation) {
                    onSuccess(
                        GenericSectionResult(
                            items = genericList,
                            totalRows = capped.totalRows,
                            truncated = capped.truncated,
                            rowLimit = capped.rowLimit
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deliverIfCurrent(generation) {
                    onError("خطأ أثناء قراءة البيانات من الراوتر: ${e.message}")
                }
            }
        }
    }

    /**
     * Reads ONE Firewall viewer section on the captured session,
     * read-only (`print` with a restricted `.proplist`, no new
     * connection, no write ever). The caller loads sections
     * sequentially on demand so a weak router is never asked for
     * everything at once. A section whose menu/package is absent
     * fails alone with the router's own reason; a session change
     * mid-read discards the result instead of publishing another
     * router's rules. Cancellation is rethrown: the blocking socket
     * read itself ends on reply/timeout, and its result is then
     * discarded by the cancelled caller.
     */
    suspend fun fetchFirewallSection(
        section: FirewallSection,
    ): FirewallFetchOutcome {
        val session = captureSession()
            ?: return FirewallFetchOutcome.Failed(
                if (_isConnected.value) requiresNativeApiMessage()
                else "غير متصل بالراوتر"
            )
        val (generation, api) = session
        return try {
            withContext(AppDispatchers.io) {
                if (!sessionGuard.isActive(generation)) {
                    return@withContext FirewallFetchOutcome.StaleSession
                }
                val rows = if (section == FirewallSection.CONNECTION_TRACKING) {
                    readConnectionTrackingRows(api)
                } else {
                    printWithProplist(api, section.command, section.proplist)
                }
                if (!sessionGuard.isActive(generation)) {
                    FirewallFetchOutcome.StaleSession
                } else {
                    FirewallFetchOutcome.Loaded(
                        FirewallViewerLogic.mapRows(section, rows)
                    )
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: StaleSessionException) {
            FirewallFetchOutcome.StaleSession
        } catch (e: Exception) {
            FirewallFetchOutcome.Failed(
                "تعذر قراءة قسم ${section.titleAr}: ${e.message ?: "خطأ غير معروف من الراوتر"}"
            )
        }
    }

    /**
     * Connection-tracking settings plus the current connection count
     * only — never the full connection table, which can hold thousands
     * of rows on a weak router. Older v6 minors may not expose every
     * timeout field (or `total-entries`): a !trap retries once with a
     * smaller proplist, and a missing count falls back to counting
     * `.id` rows only, discarding them immediately.
     */
    private fun readConnectionTrackingRows(
        api: MikroTikNativeApi,
    ): List<Map<String, String>> {
        val section = FirewallSection.CONNECTION_TRACKING
        val row = try {
            api.executeStrict(section.command, ".proplist=${section.proplist}")
        } catch (e: IOException) {
            if (!api.lastErrorWasTrap()) throw e
            try {
                api.executeStrict(
                    section.command,
                    ".proplist=enabled,loose-tcp-tracking,max-entries,total-entries",
                )
            } catch (retry: IOException) {
                if (!api.lastErrorWasTrap()) throw retry
                api.executeStrict(
                    section.command,
                    ".proplist=enabled,max-entries",
                )
            }
        }.firstOrNull() ?: throw IOException(
            "لم يُرجع الراوتر إعدادات تتبّع الاتصالات؛ الحالة غير معروفة"
        )
        if (!row["total-entries"].isNullOrBlank()) return listOf(row)
        val counted = try {
            api.executeStrict(
                "/ip/firewall/connection/print", ".proplist=.id",
            ).size
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            // Named reason: the settings row is still valid without a
            // count; the UI says the count is unavailable instead of
            // inventing zero or failing the whole section.
            return listOf(row)
        }
        return listOf(row + ("connection-count" to counted.toString()))
    }

    // Precise per-section display mapping: which RouterOS fields label each row.
    private data class SectionFieldSpec(
        val titleKeys: List<String> = listOf("name", "address", "chain", "src-address", "host", "message"),
        val subtitleKeys: List<String> = listOf("interface", "mac-address", "action", "target", "time", "type")
    )

    private val sectionFieldSpecs = mapOf(
        "dhcp_server" to SectionFieldSpec(listOf("name", "interface"), listOf("interface", "lease-time", "address-pool")),
        "ip_addresses" to SectionFieldSpec(listOf("address", "network"), listOf("interface", "network")),
        "dhcp_leases" to SectionFieldSpec(listOf("address", "host-name"), listOf("mac-address", "host-name", "status")),
        "dhcp_relay" to SectionFieldSpec(listOf("name", "interface"), listOf("interface", "dhcp-server", "local-address")),
        "nat" to SectionFieldSpec(listOf("chain", "action"), listOf("action", "src-address", "dst-address", "out-interface")),
        "dns" to SectionFieldSpec(listOf("name", "address"), listOf("address", "type", "ttl")),
        "blocked_sites" to SectionFieldSpec(listOf("name", "address"), listOf("address", "type", "regexp", "comment")),
        "address_lists" to SectionFieldSpec(listOf("list", "address"), listOf("address", "comment")),
        "firewall_filter" to SectionFieldSpec(listOf("chain", "action"), listOf("action", "src-address", "dst-address", "protocol")),
        "arp" to SectionFieldSpec(listOf("address", "mac-address"), listOf("mac-address", "interface", "status")),
        "mangle" to SectionFieldSpec(listOf("chain", "action"), listOf("action", "src-address", "dst-address", "protocol")),
        "connections" to SectionFieldSpec(listOf("src-address", "dst-address"), listOf("dst-address", "protocol", "tcp-state")),
        "queues" to SectionFieldSpec(listOf("name", "target"), listOf("target", "max-limit", "rate")),
        "neighbors" to SectionFieldSpec(listOf("identity", "address"), listOf("interface", "mac-address", "platform", "version")),
        "resources" to SectionFieldSpec(listOf("version", "board-name"), listOf("board-name", "uptime", "cpu-load")),
        "routerboard" to SectionFieldSpec(listOf("model", "serial-number"), listOf("serial-number", "firmware-type", "current-firmware")),
        "health" to SectionFieldSpec(listOf("name", "value"), listOf("value", "type")),
        "logs" to SectionFieldSpec(listOf("message", "topics"), listOf("time", "topics")),
        "users" to SectionFieldSpec(listOf("name", "group"), listOf("group", "last-logged-in")),
        "backup" to SectionFieldSpec(listOf("name", "type"), listOf("type", "size", "creation-time")),
        "fetch" to SectionFieldSpec(listOf("name", "type"), listOf("type", "size", "creation-time")),
        "layer7" to SectionFieldSpec(listOf("name", "regexp"), listOf("regexp", "comment")),
        "bandwidth_test" to SectionFieldSpec(listOf("enabled", "max-session-count"), listOf("max-session-count", "authenticate", "allocate-udp-ports-from")),
        "sniffer" to SectionFieldSpec(listOf("filter-interface", "filter-ip-address"), listOf("filter-interface", "memory-limit", "file-name")),
        "torch" to SectionFieldSpec(listOf("name", "trigger"), listOf("trigger", "threshold", "chain", "timeout")),
        "netwatch" to SectionFieldSpec(listOf("host", "name"), listOf("interval", "timeout", "status", "comment")),
        "ip_bindings" to SectionFieldSpec(listOf("mac-address", "address"), listOf("address", "type", "server")),
        "graphing" to SectionFieldSpec(listOf("interface", "allow-address"), listOf("allow-address", "store-on-disk", "comment")),
        "graphing_interface" to SectionFieldSpec(listOf("interface", "allow-address"), listOf("allow-address", "store-on-disk", "comment")),
        "email" to SectionFieldSpec(listOf("server", "from"), listOf("from", "port", "user")),
        "sms" to SectionFieldSpec(listOf("port", "number"), listOf("channel", "allowed-number"))
    )

    // ==========================================
    // 🌐 MIKROTIK CLOUD MANAGEMENT (/ip/cloud)
    // ==========================================

    fun fetchCloudData(onSuccess: (MikroTikCloudInfo) -> Unit = {}, onError: (String) -> Unit = {}) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api != null) {
                try {
                    // Strict: a trap must surface, not render as healthy cloud.
                    val cloudResults = api.executeStrict("/ip/cloud/print")
                    val info = cloudResults.firstOrNull()
                        ?: throw java.io.IOException("لم يُعد الراوتر بيانات الكلاود؛ الحالة غير معروفة")
                    val ddns = com.example.core.routeros.RouterOsValues.parseBoolean(info["ddns-enabled"]) ?: false
                    val updateTime = com.example.core.routeros.RouterOsValues.parseBoolean(info["update-time"]) ?: false
                    val publicIp = info["public-address"] ?: info["public-ip"] ?: ""
                    val publicIp6 = info["public-address-ipv6"] ?: ""
                    val dnsName = info["dns-name"] ?: ""
                    val status = info["status"] ?: ""
                    val warning = info["warning"] ?: ""

                    val parsed = MikroTikCloudInfo(
                        ddnsEnabled = ddns,
                        updateTime = updateTime,
                        publicAddress = publicIp,
                        publicAddressIpv6 = publicIp6,
                        dnsName = dnsName,
                        status = status,
                        warning = warning
                    )
                    requireCurrent(generation)
                    _cloudInfo.value = parsed

                    try {
                        val backupList = api.executeStrict("/system/backup/cloud/print")
                        requireCurrent(generation)
                        _cloudBackups.value = backupList.mapIndexed { idx, b ->
                            MikroTikCloudBackup(
                                // Identity is the backup name; the positional
                                // number is re-resolved at delete time so a
                                // changed list cannot delete a different slot.
                                id = b["name"] ?: "cloud-backup-$idx",
                                name = b["name"] ?: "cloud-backup-$idx",
                                size = b["size"] ?: "",
                                downloadStatus = b["status"] ?: "ok",
                                time = b["date"] ?: "",
                                encrypted = com.example.core.routeros.RouterOsValues.parseBoolean(b["encrypted"])
                            )
                        }
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                        // The backup list is best-effort beside the cloud info
                        // above, but a failed fetch must not leave a previous
                        // fetch's (or previous router's) list on screen as if
                        // it were current. deliverIfCurrent also keeps a stale
                        // generation's failure from clearing the new session.
                        deliverIfCurrent(generation) { _cloudBackups.value = emptyList() }
                    }

                    deliverIfCurrent(generation) { onSuccess(parsed) }
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    deliverIfCurrent(generation) { onError(e.localizedMessage ?: "فشل جلب بيانات الكلاود") }
                }
            } else {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر") }
            }
        }
    }

    fun forceUpdateCloud(onSuccess: () -> Unit, onError: (String) -> Unit) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api != null) {
                try {
                    api.executeStrict("/ip/cloud/force-update")
                    fetchCloudData()
                    insertActivityLog("تحديث الكلاود", "تم إرسال أمر التحديث الفوري لكلاود مايكروتك", capturedConnection?.host ?: "")
                    deliverIfCurrent(generation) { onSuccess() }
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    deliverIfCurrent(generation) { onError(e.localizedMessage ?: "فشل تحديث الكلاود") }
                }
            } else {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر") }
            }
        }
    }

    fun setCloudDdns(enabled: Boolean, onSuccess: () -> Unit, onError: (String) -> Unit) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api != null) {
                try {
                    api.executeStrict("/ip/cloud/set", mapOf("ddns-enabled" to if (enabled) "yes" else "no"))
                    requireCurrent(generation)
                    _cloudInfo.update { it.copy(ddnsEnabled = enabled) }
                    insertActivityLog("إعدادات الكلاود", "تم ${if (enabled) "تفعيل" else "تعطيل"} الـ DDNS السحابي", capturedConnection?.host ?: "")
                    deliverIfCurrent(generation) { onSuccess() }
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    deliverIfCurrent(generation) { onError(e.localizedMessage ?: "فشل حفظ إعدادات الكلاود") }
                }
            } else {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر") }
            }
        }
    }

    fun setCloudUpdateTime(enabled: Boolean, onSuccess: () -> Unit, onError: (String) -> Unit) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api != null) {
                try {
                    api.executeStrict("/ip/cloud/set", mapOf("update-time" to if (enabled) "yes" else "no"))
                    requireCurrent(generation)
                    _cloudInfo.update { it.copy(updateTime = enabled) }
                    deliverIfCurrent(generation) { onSuccess() }
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    deliverIfCurrent(generation) { onError(e.localizedMessage ?: "فشل ضبط مزامنة الوقت") }
                }
            } else {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر") }
            }
        }
    }

    fun uploadCloudBackup(name: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        // A cloud backup without a password is not password-encrypted:
        // refuse here too, not only in the dialog, so no caller can
        // upload an unprotected full configuration by omission.
        com.example.domain.cloud.CloudBackupPolicy.uploadError(name, password)?.let { error ->
            repositoryScope.launch(AppDispatchers.main) { onError(error) }
            return
        }
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api != null) {
                try {
                    val params = mutableMapOf("action" to "create-and-upload")
                    if (name.isNotBlank()) params["name"] = name.trim()
                    params["password"] = password // required above; never trim a password
                    // v6 exposes exactly one cloud slot. Re-uploading without
                    // replace= fails once that slot is occupied, so reuse the
                    // existing slot explicitly instead of surfacing a false error.
                    val existing = runCatching { api.execute("/system/backup/cloud/print") }.getOrNull()
                        ?.firstOrNull()?.get("name")?.takeIf { it.isNotBlank() }
                    if (existing != null) params["replace"] = existing
                    api.executeStrict("/system/backup/cloud/upload-file", params)
                    fetchCloudData()
                    insertActivityLog("نسخ سحابي", "تم رفع نسخة احتياطية جديدة إلى سحابة مايكروتك", capturedConnection?.host ?: "")
                    deliverIfCurrent(generation) { onSuccess() }
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    deliverIfCurrent(generation) { onError(e.localizedMessage ?: "فشل رفع النسخة السحابية") }
                }
            } else {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر") }
            }
        }
    }

    fun removeCloudBackup(backupId: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        // Capture the session at acceptance time: a queued operation must
        // never run on, or publish into, a later login's router.
        val session = captureSession()
        if (session == null) {
            repositoryScope.launch(AppDispatchers.main) { onError("غير متصل بالراوتر") }
            return
        }
        val (generation, capturedApi) = session
        val capturedConnection = _currentConnection.value
        launchSessionBound(generation) {
            val api: MikroTikNativeApi? = capturedApi
            if (api != null) {
                try {
                    // Re-resolve the positional number from the backup name
                    // right before deleting; a stale index could remove a
                    // different backup if the list changed since display.
                    val current = api.executeStrict("/system/backup/cloud/print")
                    val index = current.indexOfFirst { it["name"] == backupId }
                    if (index < 0) throw java.io.IOException("النسخة السحابية «$backupId» لم تعد موجودة؛ لم يُحذف شيء")
                    api.executeStrict("/system/backup/cloud/remove-file", mapOf("number" to index.toString()))
                    fetchCloudData()
                    deliverIfCurrent(generation) { onSuccess() }
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    deliverIfCurrent(generation) { onError(e.localizedMessage ?: "فشل حذف النسخة السحابية") }
                }
            } else {
                deliverIfCurrent(generation) { onError(if (_isConnected.value) requiresNativeApiMessage() else "غير متصل بالراوتر") }
            }
        }
    }
}
