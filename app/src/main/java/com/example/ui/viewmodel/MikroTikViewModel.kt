package com.example.ui.viewmodel

import com.example.core.common.AppDispatchers
import com.example.core.common.runCatchingCancellable

import android.app.Application
import android.content.Context
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.example.data.local.ActivityLog
import com.example.data.local.AppDatabase
import com.example.data.local.BatchJournalEntity
import com.example.data.local.CardOutboxEntity
import com.example.data.maintenance.LocalMaintenanceScheduler
import com.example.data.outbox.CardOutboxScheduler
import com.example.domain.operations.OperationsSyncState
import com.example.domain.operations.ShellTab
import com.example.domain.operations.RouterHealthSnapshot
import com.example.domain.operations.SyncScope
import com.example.domain.cards.CardOutboxPolicy
import com.example.domain.cards.CardOutboxState
import com.example.domain.cards.SequentialExtensionSpec
import com.example.data.local.GeneratedBatchEntity
import com.example.data.local.fromCards
import com.example.data.local.toCards
import com.example.data.local.MaintenanceStateEntity
import com.example.data.local.RouterConnection
import com.example.data.local.RouterIdentity
import com.example.data.model.HotspotProfile
import com.example.data.model.HotspotUser
import com.example.data.model.RouterBackupFile
import com.example.data.model.RouterLogEntry
import com.example.data.model.UserManagerProfile
import com.example.data.model.UserManagerSession
import com.example.data.model.UserManagerUser
import com.example.data.ai.AiFix
import com.example.data.repository.MikroTikRepository
import com.example.ui.components.AppFeedback
import com.example.core.security.CryptoManager
import com.example.core.telemetry.OperationTelemetry
import com.example.domain.tools.FirewallFetchOutcome
import com.example.domain.tools.FirewallLoadProgress
import com.example.domain.tools.FirewallSection
import com.example.domain.tools.FirewallSectionState
import com.example.domain.tools.FirewallViewerLogic
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MikroTikViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : AndroidViewModel(application) {

    /** Shell destination restored after process death (name, never ordinal). */
    val shellTab: StateFlow<ShellTab> =
        savedStateHandle.getStateFlow(KEY_SHELL_TAB, ShellTab.HOME.name)
            .map { ShellTab.fromName(it) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, ShellTab.HOME)

    fun setShellTab(tab: ShellTab) {
        savedStateHandle[KEY_SHELL_TAB] = tab.name
    }
    
    private val database = AppDatabase.getDatabase(application)
    private val routerDao = database.routerDao()
    private val logDao = database.activityLogDao()
    
    private val repository = MikroTikRepository(
        application, logDao, database.cacheDao(),
        database.batchJournalDao(), database.generatedBatchDao(),
        database.cardOutboxDao()
    )

    private val uiPreferences =
        application.getSharedPreferences("netcraft_ui_preferences", Context.MODE_PRIVATE)

    // Theme Mode (Default is Light mode) persisted across launches.
    private val _isDarkMode = MutableStateFlow(
        uiPreferences.getBoolean("dark_mode", false)
    )
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // ---- Local distributor ledger (v13; device-only, no portal/server) ----
    // Amounts are Long minor units (100 = 1.00); see DistributorLedger.
    val distributors: StateFlow<List<com.example.data.local.DistributorEntity>> =
        database.distributorDao().observeDistributors()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val archivedDistributors: StateFlow<List<com.example.data.local.DistributorEntity>> =
        database.distributorDao().observeArchivedDistributors()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    /** SQL-aggregated per-distributor buckets: the ledger is never
     *  pruned, so balances/totals must not load every entry. Entries
     *  load on demand for one distributor / one export. */
    val distributorSummaries:
        StateFlow<List<com.example.data.local.LedgerSummaryRow>> =
        database.distributorDao().observeSummaries()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val distributorEntryCount: StateFlow<Int> =
        database.distributorDao().observeEntryCount()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    suspend fun loadDistributorEntries(
        distributorId: String,
    ): List<com.example.data.local.LedgerEntryEntity> =
        withContext(AppDispatchers.io) {
            database.distributorDao().entriesOf(distributorId)
                .sortedByDescending { it.createdAtEpochMs }
        }

    suspend fun loadLedgerEntries(
        distributorIds: List<String>,
    ): List<com.example.data.local.LedgerEntryEntity> =
        if (distributorIds.isEmpty()) {
            emptyList()
        } else {
            withContext(AppDispatchers.io) {
                database.distributorDao()
                    .entriesForDistributors(distributorIds)
            }
        }

    /** (typeMatchIds, queryMatchIds) for list filtering, resolved in
     *  SQL instead of loading the whole ledger. Null part = inactive. */
    suspend fun matchingLedgerDistributorIds(
        filter: com.example.domain.distributor.DistributorLedger.LedgerFilter,
    ): Pair<Set<String>?, Set<String>?> = withContext(AppDispatchers.io) {
        val dao = database.distributorDao()
        val typeIds = filter.typeName?.let { typeName ->
            dao.matchingDistributorIdsByType(
                listOf(typeName, "REVERSAL_$typeName"),
            ).toSet()
        }
        val query = filter.query.trim()
        val queryIds = if (query.isBlank()) {
            null
        } else {
            val labelTypes =
                com.example.domain.distributor.DistributorLedger.EntryType.entries
                .filter { it.labelAr.contains(query) }
                .flatMap { listOf(it.name, "REVERSAL_${it.name}") }
                .ifEmpty { listOf("__no_such_type__") }
            dao.matchingDistributorIds(
                types = labelTypes,
                pattern = "%" + query
                    .replace("\\", "\\\\")
                    .replace("%", "\\%")
                    .replace("_", "\\_") + "%",
            ).toSet()
        }
        typeIds to queryIds
    }
    val distributorProfilePrices:
        StateFlow<List<com.example.data.local.DistributorProfilePriceEntity>> =
        database.distributorDao().observeProfilePrices()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** True while any ledger write is in flight; the UI disables save
     *  buttons on it, and the guard below refuses a second write anyway. */
    private val _ledgerSaving = MutableStateFlow(false)
    val ledgerSaving: StateFlow<Boolean> = _ledgerSaving.asStateFlow()

    private fun ledgerWrite(onDone: (String?) -> Unit, block: suspend () -> String?) {
        if (!_ledgerSaving.compareAndSet(false, true)) {
            onDone("جارٍ حفظ عملية سابقة، انتظر لحظة")
            return
        }
        viewModelScope.launch(AppDispatchers.io) {
            val error = try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.message ?: "تعذّر الحفظ"
            } finally {
                _ledgerSaving.value = false
            }
            launch(AppDispatchers.main) { onDone(error) }
        }
    }

    private fun ledgerResultError(
        result: com.example.data.local.LedgerWriteResult,
    ): String? = when (result) {
        com.example.data.local.LedgerWriteResult.CREATED -> null
        com.example.data.local.LedgerWriteResult.DUPLICATE ->
            "مسجل أصلاً ولم يُكرر"
        com.example.data.local.LedgerWriteResult.DISTRIBUTOR_MISSING_OR_ARCHIVED ->
            "الموزع غير موجود أو مؤرشف؛ استعده من المؤرشفين قبل تسجيل قيود جديدة"
        com.example.data.local.LedgerWriteResult.ENTRY_NOT_FOUND ->
            "القيد غير موجود"
        com.example.data.local.LedgerWriteResult.ALREADY_REVERSED ->
            "هذا القيد معكوس أصلاً"
        com.example.data.local.LedgerWriteResult.NOT_REVERSIBLE ->
            "هذا القيد لا يمكن عكسه أو تصحيحه"
    }

    /**
     * Creates a distributor plus its opening entry in one transaction.
     * [idempotencyKey] is generated once per form opening; the distributor
     * id is derived from it, so a double tap or retry after a lost callback
     * reports "already recorded" instead of creating a second distributor.
     * [openingIsCredit] records an opening balance the owner owes them.
     */
    fun addDistributor(
        name: String,
        phone: String,
        openingMinor: Long,
        openingIsCredit: Boolean,
        idempotencyKey: String,
        kind: String = com.example.data.local.DistributorKind.DISTRIBUTOR,
        location: String = "",
        onDone: (String?) -> Unit,
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            onDone(
                if (kind == com.example.data.local.DistributorKind.GROCERY) {
                    "أدخل اسم البقالة"
                } else {
                    "أدخل اسم الموزع"
                }
            )
            return
        }
        val openingType = if (openingIsCredit) {
            com.example.domain.distributor.DistributorLedger.EntryType.OPENING_CREDIT
        } else {
            com.example.domain.distributor.DistributorLedger.EntryType.OPENING
        }
        com.example.domain.distributor.DistributorLedger
            .validateEntry(openingType, openingMinor, 0)
            ?.let { onDone(it); return }
        ledgerWrite(onDone) {
            val id = java.util.UUID.nameUUIDFromBytes(
                idempotencyKey.toByteArray(Charsets.UTF_8)
            ).toString()
            val now = System.currentTimeMillis()
            val openingEntry = if (openingMinor > 0) {
                com.example.data.local.LedgerEntryEntity(
                    id = java.util.UUID.randomUUID().toString(),
                    distributorId = id, type = openingType.name,
                    amount = openingMinor,
                    idempotencyKey = "opening:$id",
                    createdAtEpochMs = now,
                )
            } else null
            ledgerResultError(
                database.distributorDao().createDistributor(
                    com.example.data.local.DistributorEntity(
                        id = id, name = cleanName, phone = phone.trim(),
                        createdAtEpochMs = now,
                        kind = if (kind == com.example.data.local.DistributorKind.GROCERY) {
                            com.example.data.local.DistributorKind.GROCERY
                        } else {
                            com.example.data.local.DistributorKind.DISTRIBUTOR
                        },
                        location = location.trim(),
                    ),
                    openingEntry,
                )
            )
        }
    }

    /**
     * Adds one ledger entry. [idempotencyKey] is generated once per form
     * opening by the UI, so a double tap/retry inserts a single entry;
     * entries for a missing or archived distributor are refused by the DAO.
     */
    fun addDistributorEntry(
        distributorId: String,
        type: com.example.domain.distributor.DistributorLedger.EntryType,
        amountMinor: Long,
        cardCount: Long,
        note: String,
        idempotencyKey: String,
        batchId: String = "",
        profileName: String = "",
        mode: String = "",
        onDone: (String?) -> Unit,
    ) {
        com.example.domain.distributor.DistributorLedger
            .validateEntry(type, amountMinor, cardCount)
            ?.let { onDone(it); return }
        if (batchId.isNotBlank() &&
            type != com.example.domain.distributor.DistributorLedger
                .EntryType.CUSTODY
        ) {
            onDone("ربط الدفعة يكون مع عهدة الكروت فقط"); return
        }
        ledgerWrite(onDone) {
            ledgerResultError(
                database.distributorDao().addEntry(
                    com.example.data.local.LedgerEntryEntity(
                        id = java.util.UUID.randomUUID().toString(),
                        distributorId = distributorId, type = type.name,
                        amount = amountMinor, cardCount = cardCount, note = note.trim(),
                        idempotencyKey = idempotencyKey,
                        createdAtEpochMs = System.currentTimeMillis(),
                        batchId = batchId.trim(),
                        profileName = profileName.trim(),
                        mode = mode.trim(),
                    )
                )
            )
        }
    }

    /** Sets one distributor's per-card price for one profile. */
    fun setDistributorProfilePrice(
        distributorId: String,
        mode: String,
        profileName: String,
        priceMinor: Long,
        onDone: (String?) -> Unit,
    ) {
        com.example.domain.distributor.DistributorLedger
            .validateProfilePrice(mode, profileName.trim(), priceMinor)
            ?.let { onDone(it); return }
        ledgerWrite(onDone) {
            val rowId = database.distributorDao().upsertProfilePriceGuarded(
                distributorId = distributorId,
                mode = mode,
                profileName = profileName.trim(),
                priceMinor = priceMinor,
                updatedAt = System.currentTimeMillis(),
            )
            if (rowId != -1L) null
            else "الموزع غير موجود أو مؤرشف؛ لم يُحفظ السعر"
        }
    }

    fun deleteDistributorProfilePrice(
        distributorId: String,
        mode: String,
        profileName: String,
        onDone: (String?) -> Unit,
    ) {
        ledgerWrite(onDone) {
            if (database.distributorDao().deleteProfilePrice(
                    distributorId, mode, profileName,
                ) == 1
            ) {
                null
            } else {
                "السعر غير موجود"
            }
        }
    }

    /** Cancels a wrong entry with an append-only reversal entry. */
    fun reverseDistributorEntry(entryId: String, onDone: (String?) -> Unit) {
        ledgerWrite(onDone) {
            ledgerResultError(
                database.distributorDao().reverseEntry(
                    entryId = entryId,
                    reversalId = java.util.UUID.randomUUID().toString(),
                    note = "عكس قيد خاطئ",
                    createdAtEpochMs = System.currentTimeMillis(),
                )
            )
        }
    }

    /**
     * Corrects a wrong entry atomically (reversal + corrected entry).
     * [correctedAmountMinor] of 0 removes the entry's effect entirely.
     * [idempotencyKey] is generated once per correction form opening.
     */
    fun correctDistributorEntry(
        entryId: String,
        correctedAmountMinor: Long,
        correctedCardCount: Long,
        note: String,
        idempotencyKey: String,
        onDone: (String?) -> Unit,
    ) {
        if (correctedAmountMinor < 0 || correctedCardCount < 0) {
            onDone("المبلغ وعدد الكروت لا يكونان سالبين"); return
        }
        ledgerWrite(onDone) {
            ledgerResultError(
                database.distributorDao().correctEntry(
                    entryId = entryId,
                    reversalId = java.util.UUID.randomUUID().toString(),
                    correctedId = java.util.UUID.randomUUID().toString(),
                    correctedAmountMinor = correctedAmountMinor,
                    correctedCardCount = correctedCardCount,
                    note = note.trim().ifEmpty { "تصحيح قيد" },
                    correctionKey = idempotencyKey,
                    createdAtEpochMs = System.currentTimeMillis(),
                )
            )
        }
    }

    fun archiveDistributor(id: String, onDone: (String?) -> Unit) {
        ledgerWrite(onDone) {
            if (database.distributorDao().archiveDistributor(id) == 1) null
            else "الموزع غير موجود"
        }
    }

    fun unarchiveDistributor(id: String, onDone: (String?) -> Unit) {
        ledgerWrite(onDone) {
            if (database.distributorDao().unarchiveDistributor(id) == 1) null
            else "الموزع غير موجود"
        }
    }

    fun toggleDarkMode() {
        val newValue = !_isDarkMode.value
        _isDarkMode.value = newValue
        uiPreferences.edit { putBoolean("dark_mode", newValue) }
    }

    /**
     * Parallel card-creation sessions (1..8, default 2). Each session is a
     * full RouterOS API login in addition to the main session; small
     * routers may not benefit beyond a few, so the default stays
     * conservative and the operator tunes it against their own hardware.
     */
    private val _parallelVoucherSessions = MutableStateFlow(
        uiPreferences.getInt(
            "parallel_voucher_sessions",
            com.example.domain.cards.ParallelBatchConfig.DEFAULT_SESSIONS
        ).coerceIn(
            com.example.domain.cards.ParallelBatchConfig.MIN_SESSIONS,
            com.example.domain.cards.ParallelBatchConfig.MAX_SESSIONS
        )
    )
    val parallelVoucherSessions: StateFlow<Int> = _parallelVoucherSessions.asStateFlow()

    fun setParallelVoucherSessions(count: Int) {
        val clamped = count.coerceIn(
            com.example.domain.cards.ParallelBatchConfig.MIN_SESSIONS,
            com.example.domain.cards.ParallelBatchConfig.MAX_SESSIONS
        )
        _parallelVoucherSessions.value = clamped
        uiPreferences.edit { putInt("parallel_voucher_sessions", clamped) }
    }

    /** Throttled progress of the running card batch (null before the first). */
    val batchProgress = repository.batchProgress

    fun isCardBatchInFlight(): Boolean = repository.isCardBatchInFlight()

    /** Cancels the running batch; its journal stays resumable. */
    fun cancelCardBatch(): Boolean = repository.cancelCardBatch()

    // Local saved router list (observed reactively) — passwords are stored encrypted
    // in Room and decrypted transparently for the UI. A password that cannot
    // be decrypted is an explicit corrupt state (passwordDecryptFailed),
    // never a silent blank indistinguishable from "no password saved".
    val savedConnections: StateFlow<List<RouterConnection>> = routerDao.getAllConnections()
        .map { list ->
            list.map { stored ->
                val decrypted = CryptoManager.decryptStrict(stored.password)
                stored.copy(password = decrypted.getOrDefault(""))
                    .also { it.passwordDecryptFailed = decrypted.isFailure }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Persisted batch history (real Room table, survives restarts), scoped
    // to the CURRENT router identity: switching routers swaps the whole
    // list via flatMapLatest (the previous router's collector is cancelled),
    // and no connection means no batches — never another router's history.
    @OptIn(ExperimentalCoroutinesApi::class)
    val batchHistory:
        StateFlow<List<com.example.data.local.GeneratedBatchSummary>> =
        repository.currentConnection
            .flatMapLatest { connection ->
                val routerKey = connection?.let {
                    runCatching { RouterIdentity.of(it) }.getOrNull()
                }
                if (routerKey == null) flowOf(emptyList())
                else flow {
                    // Never emit history before the legacy-plaintext
                    // sweep: a pre-v9 row must be re-encrypted before
                    // anything reads or displays it.
                    repository.ensureLegacySecretsReencrypted()
                    emitAll(
                        database.generatedBatchDao()
                            .getForRouterSummaries(routerKey)
                    )
                }
                    .catch { e ->
                        if (e is CancellationException) throw e
                        // e.g. undecryptable cardsJson: surface it, never
                        // present a silently-empty history as if no batches
                        // existed. Caught per-router (inside flatMapLatest)
                        // so switching routers resubscribes instead of the
                        // whole history flow completing dead.
                        AppFeedback.error(
                            "تعذر قراءة سجل دفعات هذا الراوتر من التخزين المحلي؛ " +
                                "لم تُحذف أي دفعة. ${e.message ?: ""}".trim()
                        )
                        emit(emptyList())
                    }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Pre-v9 batches (host-only identity): shown separately for manual
    // reconciliation, never merged into the current router's history.
    val legacyBatchHistory:
        StateFlow<List<com.example.data.local.GeneratedBatchSummary>> =
        flow {
            repository.ensureLegacySecretsReencrypted()
            emitAll(
                database.generatedBatchDao()
                    .getLegacySummaries(RouterIdentity.LEGACY_LIKE_PATTERN)
            )
        }
            .catch { e ->
                if (e is CancellationException) throw e
                AppFeedback.error(
                    "تعذر قراءة الدفعات القديمة من التخزين المحلي. ${e.message ?: ""}".trim()
                )
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Batches interrupted mid-creation (journal still IN_PROGRESS): surfaced
    // after relaunch so orphan router cards can be reconciled, not duplicated.
    val incompleteBatchJournals: StateFlow<List<BatchJournalEntity>> =
        database.batchJournalDao().incomplete()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Expired-card local archive for the current router: count and
     *  total value, displayed in Operations instead of write-only. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val expiredArchiveSummary:
        StateFlow<com.example.data.local.ExpiredArchiveSummary> =
        repository.currentConnection
            .flatMapLatest { connection ->
                val routerKey = connection?.let {
                    runCatching { RouterIdentity.of(it) }.getOrNull()
                }
                if (routerKey == null) {
                    flowOf(com.example.data.local.ExpiredArchiveSummary(0, 0))
                } else {
                    database.expiredCardArchiveDao().observeSummary(routerKey)
                }
            }
            .stateIn(
                viewModelScope, SharingStarted.WhileSubscribed(5000),
                com.example.data.local.ExpiredArchiveSummary(0, 0),
            )

    /** Records first print of a batch; later reprints warn (B24). */
    fun markBatchPrinted(batchId: String) {
        if (batchId.isBlank()) return
        viewModelScope.launch {
            database.generatedBatchDao().markPrinted(batchId, System.currentTimeMillis())
        }
    }

    /**
     * Loads ONE batch's exact cards on demand (print/export/drift/
     * merge). History flows carry summaries only, so card plaintext
     * is decrypted for the batch being acted on, never for the whole
     * history. Failure is explicit: callers must not print/merge on
     * an empty fallback.
     */
    suspend fun loadBatchCards(
        batchId: String,
    ): Result<List<UserManagerUser>> = try {
        val entity = withContext(AppDispatchers.io) {
            repository.ensureLegacySecretsReencrypted()
            database.generatedBatchDao().getById(batchId)
        } ?: return Result.failure(
            IllegalStateException("لم يُعثر على سجل الدفعة $batchId")
        )
        Result.success(
            withContext(AppDispatchers.default) { entity.toCards() }
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun dismissBatchJournal(batchId: String) {
        viewModelScope.launch {
            // One transaction: process death between the two deletes
            // must not leave an outbox row pointing at a gone journal.
            database.withTransaction {
                database.batchJournalDao().deleteById(batchId)
                database.cardOutboxDao().deleteByBatchId(batchId)
            }
        }
    }

    /**
     * Cancels one not-yet-confirmed pending operation from the queue:
     * stops auto-resume and background wake-ups, keeps the journal for
     * manual reconciliation/resume, and never deletes router cards.
     * Refused while a card batch is in flight (its outcome is not known
     * yet) and when the row already left the waiting states.
     * [onDone] receives null on success, else a fixed Arabic reason.
     */
    fun cancelPendingOperation(operationId: String, onDone: (String?) -> Unit) {
        if (operationId.isBlank()) {
            onDone("عملية غير معروفة؛ حدّث الطابور وحاول مجدداً")
            return
        }
        if (repository.isCardBatchInFlight()) {
            onDone("دفعة كروت جارية حالياً؛ انتظر نتيجتها قبل إلغاء أي عملية معلقة")
            return
        }
        viewModelScope.launch {
            val changed = runCatchingCancellable {
                database.cardOutboxDao().cancelIfWaiting(
                    operationId,
                    "ألغيت يدوياً من طابور العمليات؛ سجل الدفعة محفوظ للاستئناف اليدوي",
                    System.currentTimeMillis(),
                )
            }.getOrDefault(0)
            if (changed == 1) {
                CardOutboxScheduler.cancel(getApplication(), operationId)
                onDone(null)
            } else {
                onDone("تغيّرت حالة العملية قبل الإلغاء؛ حدّث الطابور وراجع حالتها الحالية")
            }
        }
    }

    /** Pending card-batch operations (outbox over the journal), for UI state. */
    val cardOutbox: StateFlow<List<CardOutboxEntity>> =
        database.cardOutboxDao().all()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val outboxResumeAttempted = mutableSetOf<String>()

    init {
        // Relaunch after a kill mid-batch: re-arm KEEP wake-ups for pending
        // operations (deduped by unique work name), then auto-resume below
        // fires when the user connects to the same router.
        viewModelScope.launch {
            database.cardOutboxDao().pending().collect { pending ->
                // Only PENDING: WAITING_SESSION already woke once; re-arming
                // it on every emission would loop wake-ups against the router.
                pending.filter { it.state == CardOutboxState.PENDING.name }
                    .forEach { op ->
                        CardOutboxScheduler.enqueue(getApplication(), op.operationId)
                    }
            }
        }
        viewModelScope.launch {
            kotlinx.coroutines.flow.combine(
                repository.currentConnection, database.cardOutboxDao().pending()
            ) { connection, pending -> connection to pending }
                .collect { (connection, pending) ->
                    if (connection == null || repository.isCardBatchInFlight()) {
                        return@collect
                    }
                    val routerKey = runCatching { RouterIdentity.of(connection) }
                        .getOrNull() ?: return@collect
                    val op = pending.firstOrNull {
                        CardOutboxPolicy.canResumeOn(it.routerKey, routerKey) &&
                            CardOutboxPolicy.shouldRetry(it.attempts) &&
                            it.operationId !in outboxResumeAttempted
                    } ?: return@collect
                    // One auto-resume attempt per operation per app session;
                    // the resume path re-reads the router before creating,
                    // so a card whose reply was lost is adopted, not doubled.
                    outboxResumeAttempted += op.operationId
                    val attempts = op.attempts + 1
                    val claimed = database.cardOutboxDao().updateStateIfIn(
                        op.operationId,
                        listOf(
                            CardOutboxState.PENDING.name,
                            CardOutboxState.WAITING_SESSION.name,
                        ),
                        CardOutboxState.PENDING.name, attempts,
                        "جارٍ استئناف الدفعة تلقائياً بعد الاتصال بالراوتر نفسه",
                        System.currentTimeMillis()
                    )
                    // Cancelled/completed between read and claim:
                    // never resume an operation the operator cancelled.
                    if (claimed == 0) return@collect
                    repository.resumeBatchJournal(
                        batchId = op.batchId,
                        onSuccess = { printable ->
                            if (printable.isNotEmpty()) {
                                val journalProfile = printable.first().profile
                                saveGeneratedBatch(
                                    GeneratedBatchEntity.fromCards(
                                        batchId = op.batchId,
                                        routerKey = routerKey,
                                        date = java.text.SimpleDateFormat(
                                            "yyyy/MM/dd HH:mm", java.util.Locale.US
                                        ).format(java.util.Date()),
                                        profileName = journalProfile,
                                        pricePerCard = userManagerProfiles.value
                                            .firstOrNull { it.name == journalProfile }
                                            ?.price ?: 0,
                                        prefix = "RESUME",
                                        routerHost = connection.host,
                                        cards = printable,
                                        mode = incompleteBatchJournals.value
                                            .firstOrNull { it.batchId == op.batchId }
                                            ?.mode ?: "USER_MANAGER"
                                    )
                                )
                            }
                            AppFeedback.success(
                                "اكتملت دفعة الكروت المعلقة تلقائياً: " +
                                    "${printable.size} كرت جاهز للطباعة دون تكرار"
                            )
                        },
                        onError = { err, _ ->
                            viewModelScope.launch {
                                val exhausted =
                                    !CardOutboxPolicy.shouldRetry(attempts)
                                database.cardOutboxDao().updateStateIfIn(
                                    op.operationId,
                                    listOf(
                                        CardOutboxState.PENDING.name,
                                        CardOutboxState.WAITING_SESSION.name,
                                    ),
                                    if (exhausted) {
                                        CardOutboxState.FAILED_NEEDS_USER.name
                                    } else {
                                        CardOutboxState.WAITING_SESSION.name
                                    },
                                    attempts, err, System.currentTimeMillis()
                                )
                            }
                        },
                        sessionCount = _parallelVoucherSessions.value
                    )
                }
        }
    }

    /** Write-ahead journal helpers for the voucher-printer creation path. */
    suspend fun upsertBatchJournal(journal: BatchJournalEntity) {
        database.batchJournalDao().upsert(journal)
    }

    suspend fun loadMaintenanceState(): MaintenanceStateEntity? =
        database.maintenanceStateDao().get()

    fun saveMaintenanceState(state: MaintenanceStateEntity) {
        viewModelScope.launch { database.maintenanceStateDao().upsert(state) }
    }

    fun clearMaintenanceState() {
        viewModelScope.launch { database.maintenanceStateDao().clear() }
    }

    // All logs
    val activityLogs = logDao.getAllLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI exposed states from repository
    val isConnected = repository.isConnected
    val routerVersionSecurityWarning = repository.routerVersionSecurityWarning
    val currentConnection = repository.currentConnection
    val routerStats = repository.routerStats
    val hotspotUsers = repository.hotspotUsers
    val activeHotspot = repository.activeHotspot
    val hotspotProfiles = repository.hotspotProfiles
    val userManagerUsers = repository.userManagerUsers
    val userManagerProfiles = repository.userManagerProfiles
    val interfaces = repository.interfaces
    val operationStatus = repository.operationStatus
    val cloudInfo = repository.cloudInfo
    val cloudBackups = repository.cloudBackups

    // Pending TLS trust-on-first-use prompt (LoginScreen dialog) and the
    // pre-v9 legacy reconciliation count.
    val tlsTrustRequest = repository.tlsTrustRequest
    val legacyReconciliationCount = repository.legacyReconciliationCount

    fun respondTlsTrust(promptId: Long, accept: Boolean) {
        repository.respondTlsTrust(promptId, accept)
    }

    // Local ViewModel UI States (Errors, active sub-tabs, filters)
    private val _connectionError = MutableStateFlow<String?>(null)
    val connectionError: StateFlow<String?> = _connectionError.asStateFlow()

    private val _isConnecting = MutableStateFlow(false)
    val isConnecting: StateFlow<Boolean> = _isConnecting.asStateFlow()

    fun clearConnectionError() {
        _connectionError.value = null
    }

    // Single-flight connect at the UI layer too (the repository guard is
    // authoritative): a second tap while connecting is ignored, and only
    // the current attempt may clear isConnecting or deliver success/error.
    private val connectLock = Any()
    private var connectAttempt = 0L

    private fun beginConnectAttempt(): Long? = synchronized(connectLock) {
        if (_isConnecting.value) {
            null
        } else {
            _isConnecting.value = true
            _connectionError.value = null
            ++connectAttempt
        }
    }

    private fun isCurrentConnectAttempt(attempt: Long): Boolean = synchronized(connectLock) {
        connectAttempt == attempt
    }

    private fun finishConnectAttempt(attempt: Long) {
        synchronized(connectLock) {
            if (connectAttempt == attempt) _isConnecting.value = false
        }
    }

    /**
     * Cancels the in-flight connect/test attempt for real: the repository
     * invalidates its generation, cancels its Job and closes its socket.
     * Any late result from that attempt is dropped here and there.
     */
    fun cancelConnectAttempt() {
        synchronized(connectLock) {
            connectAttempt++
            _isConnecting.value = false
        }
        _connectionError.value = null
        repository.cancelConnectAttempt()
    }

    // Connect to real saved router
    fun connectRouter(connection: RouterConnection, onSuccess: () -> Unit) {
        connectRouter(connection, connection.host, connection.port, true, onSuccess)
    }

    // Connect to a temporary target (such as the active VPN endpoint) while
    // preserving the saved router's original host and port in Room.
    fun connectRouter(connection: RouterConnection, targetHost: String, targetPort: Int, rememberPassword: Boolean = true, onSuccess: () -> Unit) {
        val attempt = beginConnectAttempt() ?: return
        repository.connectToRouter(
            connection = connection.copy(host = targetHost.trim(), port = targetPort),
            onSuccess = {
                if (!isCurrentConnectAttempt(attempt)) return@connectToRouter
                finishConnectAttempt(attempt)
                // Save/update connection timestamp in DB; with remember off
                // this overwrites any stored password with an empty one.
                persistEncryptedConnection(connection, rememberPassword)
                onSuccess()
            },
            onError = { errorMsg ->
                if (!isCurrentConnectAttempt(attempt)) return@connectToRouter
                finishConnectAttempt(attempt)
                _connectionError.value = errorMsg +
                    "\n\nالهدف: ${targetHost.trim()}:$targetPort" +
                    (if (connection.useSsl) " (SSL)" else "")
            }
        )
    }

    // Connect with manually input Router details
    fun connectManualRouter(name: String, host: String, port: Int, username: String, password: String, useSsl: Boolean, rememberPassword: Boolean = true, onSuccess: () -> Unit) {
        val attempt = beginConnectAttempt() ?: return
        val conn = RouterConnection(
            name = name.ifBlank { "راوتر جديد" },
            host = host.trim(),
            port = port,
            username = username.trim(),
            password = password,
            useSsl = useSsl
        )

        repository.connectToRouter(
            connection = conn,
            onSuccess = {
                if (!isCurrentConnectAttempt(attempt)) return@connectToRouter
                finishConnectAttempt(attempt)
                // Persist to local contacts list in SQLite; with remember
                // off the password is not stored and any previously stored
                // password for this router/user is cleared.
                persistEncryptedConnection(conn, rememberPassword)
                onSuccess()
            },
            onError = { error ->
                if (!isCurrentConnectAttempt(attempt)) return@connectToRouter
                finishConnectAttempt(attempt)
                _connectionError.value = error +
                    "\n\nالهدف: ${conn.host}:${conn.port}" +
                    (if (conn.useSsl) " (SSL)" else "")
            }
        )
    }

    /**
     * Logout is synchronous and generation-bound: the generation is captured
     * at call time and the repository invalidates/clears state before
     * returning (only the physical socket close runs on IO), so this logout
     * can never land late and close a newer session. Callers that captured a
     * generation earlier may pass it explicitly.
     */
    fun logout(expectedGeneration: Long? = repository.currentSessionGeneration()) {
        synchronized(connectLock) {
            connectAttempt++
            _isConnecting.value = false
        }
        _connectionError.value = null
        repository.disconnect(expectedGeneration)
    }

    // Delete router from database connection history
    fun deleteSavedConnection(connection: RouterConnection) {
        viewModelScope.launch {
            routerDao.deleteConnection(connection)
        }
    }

    // Clear log histories
    fun clearLogs() {
        viewModelScope.launch {
            logDao.clearAllLogs()
        }
    }

    // Write a manual activity log event from the user interface
    fun writeActivityLog(action: String, details: String) {
        viewModelScope.launch {
            logDao.insertLog(
                com.example.data.local.ActivityLog(
                    action = action,
                    details = details,
                    routerHost = currentConnection.value?.host.orEmpty()
                )
            )
        }
    }

    /* Hotspot Business Functions */
    fun addHotspotUser(user: HotspotUser, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.addHotspotUser(user, onSuccess, onError)
    }

    fun deleteHotspotUser(id: String, name: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.deleteHotspotUser(id, name, onSuccess, onError)
    }

    fun kickActiveUser(id: String, username: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.removeActiveHotspotUser(id, username, onSuccess, onError)
    }

    fun addHotspotProfile(profile: HotspotProfile, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.addHotspotProfile(profile, onSuccess, onError)
    }

    fun updateHotspotProfile(
        oldName: String,
        profile: HotspotProfile,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        repository.updateHotspotProfile(oldName, profile, onSuccess, onError)
    }

    fun deleteHotspotProfile(name: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.deleteHotspotProfile(name, onSuccess, onError)
    }

    fun importHotspotProfiles(onSuccess: (Int) -> Unit, onError: (String) -> Unit) {
        repository.importHotspotProfiles(onSuccess, onError)
    }

    /* User Manager Business Functions */
    fun addUserManagerUser(user: UserManagerUser, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.addUserManagerUser(user, onSuccess, onError)
    }

    fun deleteUserManagerUser(username: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.deleteUserManagerUser(username, onSuccess, onError)
    }

    fun renewUserManagerUser(username: String, newProfile: String, resetUptime: Boolean = true, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.renewUserManagerUser(username, newProfile, resetUptime, onSuccess, onError)
    }

    fun bulkDeleteUserManagerUsers(usernames: List<String>, onSuccess: (Int) -> Unit, onError: (String) -> Unit) {
        repository.bulkDeleteUserManagerUsers(usernames, onSuccess, onError)
    }

    fun bulkToggleUserManagerUsers(usernames: List<String>, active: Boolean, onSuccess: (Int) -> Unit, onError: (String) -> Unit = {}) {
        repository.bulkToggleUserManagerUsers(usernames, active, onSuccess, onError)
    }

    fun bulkChangeUserManagerPasswords(
        changes: List<com.example.domain.cards.BatchCredentialChange.PasswordChange>,
        onSuccess: (Int) -> Unit, onError: (String) -> Unit
    ) { repository.bulkChangeUserManagerPasswords(changes, onSuccess, onError) }

    fun bulkRenameUserManagerUsers(
        renames: List<com.example.domain.cards.BatchCredentialChange.Rename>,
        onSuccess: (Int) -> Unit, onError: (String) -> Unit
    ) { repository.bulkRenameUserManagerUsers(renames, onSuccess, onError) }

    fun addUserManagerProfile(profile: UserManagerProfile, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.addUserManagerProfile(profile, onSuccess, onError)
    }

    fun updateUserManagerProfile(oldName: String, profile: UserManagerProfile, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.updateUserManagerProfile(oldName, profile, onSuccess, onError)
    }

    fun deleteUserManagerProfile(profileName: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.deleteUserManagerProfile(profileName, onSuccess, onError)
    }

    fun importUserManagerProfiles(onSuccess: (Int) -> Unit, onError: (String) -> Unit) {
        repository.importUserManagerProfiles(onSuccess, onError)
    }

    fun batchAddUserManagerUsers(
        users: List<UserManagerUser>,
        batchName: String,
        onSuccess: (List<UserManagerUser>) -> Unit,
        onError: (String, List<UserManagerUser>) -> Unit,
        extensionSpec: SequentialExtensionSpec? = null
    ) {
        repository.batchAddUserManagerUsers(
            users, batchName, onSuccess, onError,
            sessionCount = _parallelVoucherSessions.value,
            extensionSpec = extensionSpec
        )
    }

    fun batchAddHotspotUsers(
        users: List<HotspotUser>,
        batchName: String,
        onSuccess: (List<HotspotUser>) -> Unit,
        onError: (String, List<HotspotUser>) -> Unit
    ) {
        repository.batchAddHotspotUsers(
            users, batchName, onSuccess, onError,
            sessionCount = _parallelVoucherSessions.value
        )
    }

    /** Resumes an interrupted batch from its journal without duplicates. */
    fun resumeBatchJournal(
        batchId: String,
        onSuccess: (List<UserManagerUser>) -> Unit,
        onError: (String, List<UserManagerUser>) -> Unit
    ) {
        repository.resumeBatchJournal(
            batchId, onSuccess, onError,
            sessionCount = _parallelVoucherSessions.value
        )
    }

    fun cleanExpiredUserManagerUsers(onSuccess: (Int) -> Unit, onError: (String) -> Unit = {}) {
        repository.cleanExpiredUserManagerUsers(onSuccess, onError)
    }

    fun toggleUserManagerUser(username: String, onSuccess: () -> Unit, onError: (String) -> Unit = {}) {
        repository.toggleUserManagerUser(username, onSuccess, onError)
    }

    fun backupUserManagerDatabase(onSuccess: (String) -> Unit, onError: (String) -> Unit = {}) {
        repository.backupUserManagerDatabase(onSuccess, onError)
    }

    /* Router configuration backups (full system config — distinct from the User
     * Manager database backup above and from the MikroTik Cloud backup feature) */
    fun fetchRouterBackups(onSuccess: (List<RouterBackupFile>) -> Unit, onError: (String) -> Unit) {
        repository.fetchRouterBackups(onSuccess, onError)
    }

    fun createRouterBackup(onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        repository.createRouterBackup(onSuccess, onError)
    }

    fun deleteRouterBackup(fileName: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.deleteRouterBackup(fileName, onSuccess, onError)
    }

    fun restoreRouterBackup(fileName: String, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        repository.restoreRouterBackup(fileName, onSuccess, onError)
    }

    fun probeAiDoctorRouter(onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        repository.probeAiDoctorRouter(onSuccess, onError)
    }

    fun collectAiDoctorData(selectedSections: Set<String>, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        repository.collectAiDoctorData(selectedSections, onSuccess, onError)
    }

    fun applyAiFixes(fixes: List<AiFix>, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        repository.applyAiFixes(fixes, onSuccess, onError)
    }

    /* Expired-cards maintenance wizard (9 manual steps) */
    fun archiveExpiredCardsLocally(onSuccess: (Int) -> Unit, onError: (String) -> Unit) {
        repository.archiveExpiredCardsLocally(onSuccess, onError)
    }

    fun disableHotspotForMaintenance(
        onSuccess: (List<String>) -> Unit,
        onError: (String, List<String>) -> Unit
    ) {
        repository.disableHotspotForMaintenance(onSuccess, onError)
    }

    fun cleanStaleUserManagerSessions(onSuccess: (Int) -> Unit, onError: (String) -> Unit) {
        repository.cleanStaleUserManagerSessions(onSuccess, onError)
    }

    fun rebuildUserManagerLocalDatabase(onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.rebuildUserManagerLocalDatabase(onSuccess, onError)
    }

    fun rebuildUserManagerLocalRecords(onSuccess: (Int) -> Unit, onError: (String) -> Unit) {
        repository.rebuildUserManagerLocalRecords(onSuccess, onError)
    }

    fun restoreHotspotAfterMaintenance(disabledServerIds: List<String>, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.restoreHotspotAfterMaintenance(disabledServerIds, onSuccess, onError)
    }

    fun verifyHotspotAndRebootRouter(
        disabledServerIds: List<String>,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        repository.verifyHotspotAndRebootRouter(disabledServerIds, onSuccess, onError)
    }

    /* User Manager live sessions */
    fun fetchUserManagerSessions(onSuccess: (List<UserManagerSession>) -> Unit, onError: (String) -> Unit) {
        repository.fetchUserManagerSessions(onSuccess, onError)
    }

    /* Cut a user's live session (session/remove) — does NOT delete the card */
    fun disconnectUserManagerUser(username: String, sessionId: String? = null, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.disconnectUserManagerUser(username, sessionId, onSuccess, onError)
    }

    /* Real router state for the quick-services switches */
    fun fetchQuickServicesState(
        onResult: (freeHotspotEnabled: Boolean, antiShareEnabled: Boolean) -> Unit,
        onError: (String) -> Unit
    ) {
        repository.fetchQuickServicesState(onResult, onError)
    }

    /* Router's own log buffer (/log/print) */
    fun fetchRouterLogs(onSuccess: (List<RouterLogEntry>) -> Unit, onError: (String) -> Unit) {
        repository.fetchRouterLogs(onSuccess, onError)
    }

    /* Add a real hotspot IP binding (blocked/bypassed/regular) */
    fun addHotspotIpBinding(
        macAddress: String,
        address: String,
        type: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        repository.addHotspotIpBinding(macAddress, address, type, onSuccess, onError)
    }

    /* Router-side user-manager search (?name~ / ?profile~ query words) */
    fun searchUserManagerUsers(
        query: String,
        field: String,
        onSuccess: (List<UserManagerUser>) -> Unit,
        onError: (String) -> Unit
    ) {
        repository.searchUserManagerUsers(query, field, onSuccess, onError)
    }
    /* Test Connection — authenticates like a real login when credentials exist */
    fun testConnection(
        host: String,
        port: Int,
        username: String,
        password: String,
        useSsl: Boolean,
        onResult: (Boolean, String) -> Unit
    ) {
        repository.testConnection(host, port, username, password, useSsl, onResult)
    }

    /* Operations center: full/partial sync, health, local maintenance */
    val operationsSyncState: StateFlow<OperationsSyncState> =
        repository.operationsSyncState
    val routerHealth: StateFlow<RouterHealthSnapshot?> = repository.routerHealth

    private val _localMaintenanceSettings =
        MutableStateFlow(LocalMaintenanceScheduler.settings(application))
    val localMaintenanceSettings: StateFlow<LocalMaintenanceScheduler.Settings> =
        _localMaintenanceSettings.asStateFlow()

    fun lastOperationsSyncAt(): Long =
        repository.lastOperationsSyncAt(currentConnection.value)

    // ---- Dashboard snapshot, built off the main thread ----
    // The home screen used to collect 19 flows at its root and map whole
    // user/batch/ledger lists inside remember{} on the UI thread. The
    // snapshot is now combined here and built on AppDispatchers.default;
    // the screen renders one immutable DashboardSnapshot.
    private val _dashboardLastRefreshAt = MutableStateFlow(0L)

    fun markDashboardRefreshed() {
        _dashboardLastRefreshAt.value = System.currentTimeMillis()
    }

    @Suppress("UNCHECKED_CAST")
    val dashboardSnapshot: StateFlow<com.example.domain.operations.DashboardSnapshot> = combine(
        isConnected, currentConnection, routerStats, userManagerUsers,
        hotspotUsers, userManagerProfiles, hotspotProfiles, activeHotspot,
        batchHistory, distributors, distributorSummaries,
        incompleteBatchJournals, cardOutbox, operationsSyncState,
        activityLogs, _dashboardLastRefreshAt,
    ) { v ->
        val connected = v[0] as Boolean
        val conn = v[1] as RouterConnection?
        val stats = v[2] as com.example.data.model.RouterStats?
        val umUsers = v[3] as List<UserManagerUser>
        val hsUsers = v[4] as List<HotspotUser>
        val umProfiles = v[5] as List<UserManagerProfile>
        val hsProfiles = v[6] as List<HotspotProfile>
        val active = v[7] as List<*>
        val batches = v[8] as List<com.example.data.local.GeneratedBatchSummary>
        val dists = v[9] as List<*>
        val entries = v[10] as List<com.example.data.local.LedgerSummaryRow>
        val journals = v[11] as List<BatchJournalEntity>
        val outbox = v[12] as List<CardOutboxEntity>
        val syncState = v[13] as OperationsSyncState
        val logs = v[14] as List<ActivityLog>
        val lastRefresh = v[15] as Long
        com.example.domain.operations.DashboardSnapshotBuilder.build(
            com.example.domain.operations.DashboardSnapshotInput(
                connected = connected,
                hasCurrentRouter = conn != null,
                umCards = umUsers.map {
                    com.example.domain.operations.DashboardUmCardFact(
                        it.active, it.isConfirmedExpired, it.profile,
                    )
                },
                hotspotCardsDisabled = hsUsers.map { it.disabled },
                profilePrices = umProfiles.associate { it.name to it.price },
                profilesCount = umProfiles.size + hsProfiles.size,
                activeSessions = active.size,
                batches = batches.map {
                    com.example.domain.operations.DashboardBatchFact(
                        it.count, it.pricePerCard, it.createdAtEpochMs,
                    )
                },
                distributors = dists.size,
                // One synthetic COLLECTION fact per distributor with
                // collections: builder sums net collected exactly as
                // per-entry facts did, without loading every entry.
                ledger = entries
                    .filter { it.collectionCount > 0 }
                    .map {
                        com.example.domain.operations.DashboardLedgerFact(
                            "COLLECTION", it.collected,
                        )
                    },
                pendingOperations = journals.size +
                    outbox.count { it.state != "DONE" && it.state != "CANCELLED" },
                conflicts = syncState.conflicts.size,
                cpuPercent = stats?.cpuUsage,
                memoryUsedPercent = stats?.let {
                    com.example.domain.operations.RouterHealthPolicy.usedPercent(
                        it.totalMemoryBytes, it.freeMemoryBytes,
                    )
                },
                lastSyncAtEpochMs = maxOf(
                    syncState.lastSuccessAtEpochMs,
                    repository.lastOperationsSyncAt(conn),
                ),
                lastRefreshAtEpochMs = lastRefresh,
                activities = logs.map {
                    com.example.domain.operations.DashboardActivityFact(
                        it.timestamp, it.action, it.details,
                    )
                },
                nowEpochMs = System.currentTimeMillis(),
            ),
        )
    }.flowOn(AppDispatchers.default)
        .stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5_000),
            com.example.domain.operations.DashboardSnapshotBuilder.build(
                com.example.domain.operations.DashboardSnapshotInput(
                    connected = false, hasCurrentRouter = false,
                ),
            ),
        )

    fun syncOperations(
        scope: SyncScope,
        onComplete: (OperationsSyncState) -> Unit = {},
    ) {
        repository.syncOperations(scope, onComplete)
    }

    fun cancelOperationsSync(): Boolean = repository.cancelOperationsSync()

    fun fetchRouterHealth(
        onSuccess: (RouterHealthSnapshot) -> Unit = {},
        onError: (String) -> Unit = {},
    ) {
        repository.fetchRouterHealth(onSuccess, onError)
    }

    fun runLocalMaintenanceNow(onDone: (String) -> Unit) {
        viewModelScope.launch(AppDispatchers.io) {
            val message = try {
                repository.runLocalMaintenance().messageAr
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                "تعذرت الصيانة المحلية: ${e.message ?: "خطأ غير معروف"}"
            }
            _localMaintenanceSettings.value =
                LocalMaintenanceScheduler.settings(getApplication())
            launch(AppDispatchers.main) { onDone(message) }
        }
    }

    fun setLocalMaintenanceSchedule(enabled: Boolean, intervalDays: Int) {
        _localMaintenanceSettings.value = LocalMaintenanceScheduler.apply(
            getApplication(), enabled, intervalDays,
        )
    }

    /* Sync Database */
    fun syncDatabase(
        onProgress: (Int, Int, String) -> Unit,
        onComplete: () -> Unit,
        onError: (String) -> Unit
    ) {
        repository.syncDatabase(onProgress, onComplete, onError)
    }

    /** Fast, card-only sync for the voucher generator (delta DB write). */
    fun syncVoucherCards(
        useUserManager: Boolean,
        onComplete: () -> Unit,
        onError: (String) -> Unit
    ) {
        repository.syncVoucherCards(useUserManager, onComplete, onError)
    }

    /* Save Router Connection without connecting — password stored encrypted */
    fun saveRouterConnection(
        connection: RouterConnection,
        rememberPassword: Boolean = true,
    ) {
        // Add-router path: a blank field means "not typed", not
        // "erase the saved password" — preserve it on identity match.
        // Explicit clear stays available via rememberPassword=false.
        persistEncryptedConnection(
            connection,
            rememberPassword,
            preserveExistingPasswordOnBlank = true,
        )
    }

    private fun persistEncryptedConnection(
        connection: RouterConnection,
        rememberPassword: Boolean = true,
        preserveExistingPasswordOnBlank: Boolean = false
    ) {
        viewModelScope.launch {
            // Saved-router reconnect passes the stored ciphertext back
            // through here: preserve a verifiably-valid ciphertext
            // verbatim instead of double-encrypting it. A typed
            // password that only looks like ciphertext (decrypt
            // fails) is encrypted as the plaintext it is.
            val incoming = passwordToPersist(rememberPassword, connection.password)
            val encryptedPassword = if (
                incoming.isNotBlank() &&
                com.example.core.security.CryptoManager.isEncrypted(incoming) &&
                com.example.core.security.CryptoManager.decryptStrict(incoming).isSuccess
            ) {
                incoming
            } else {
                CryptoManager.encrypt(incoming)
            }
            if (encryptedPassword == null) {
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.CRYPTO_RESULT,
                    operation = OperationTelemetry.Operation.CRYPTO_ENCRYPT,
                    outcome = OperationTelemetry.Outcome.FAILURE,
                    errorClass = OperationTelemetry.ErrorClass.CRYPTO
                )
                _connectionError.value = "تعذر حفظ الراوتر: لم يتوفر التشفير الآمن على هذا الجهاز؛ لم تُحفظ كلمة المرور."
                return@launch
            }
            val existing = routerDao.findConnection(
                host = connection.host.trim(),
                port = connection.port,
                username = connection.username.trim()
            )
            // Corrupt saved password guard: if the stored password cannot
            // be decrypted, the blank derived from that failure must not
            // erase it. Only an explicitly typed new password replaces it
            // (rememberPassword=false is an explicit clear and is allowed).
            if (rememberPassword && existing != null &&
                com.example.core.security.CorruptSecretGuard.refuseBlankOverwrite(
                    storedDecryptFailed = CryptoManager.decryptStrict(existing.password).isFailure,
                    incomingPlain = connection.password
                )
            ) {
                _connectionError.value =
                    "كلمة المرور المحفوظة لهذا الراوتر تالفة ولا يمكن فك تشفيرها؛ لم تُمحَ. أدخل كلمة مرور جديدة صراحةً لاستبدالها أو احذف الراوتر المحفوظ."
                return@launch
            }
            // Reuse the saved row instead of appending a duplicate on every login.
            // Keep a previously customized name when the caller only supplied the
            // generated "راوتر <host>" label.
            val finalName = when {
                existing == null -> connection.name
                connection.name.startsWith("راوتر ") -> existing.name
                else -> connection.name
            }
            val passwordToStore = if (
                preserveExistingPasswordOnBlank && rememberPassword &&
                connection.password.isBlank() && existing != null
            ) {
                // Identity matched and no new password was typed: keep
                // the stored ciphertext instead of encrypting blank
                // over a working saved password.
                existing.password
            } else {
                encryptedPassword
            }
            routerDao.insertConnection(
                connection.copy(
                    id = existing?.id ?: connection.id,
                    name = finalName,
                    password = passwordToStore,
                    lastConnected = System.currentTimeMillis()
                )
            )
        }
    }

    /* Persist / delete ONE generated batch record in Room. Failures are
     * surfaced to the user — callers must not announce success at click
     * time; the batchHistory flow only reflects rows that really landed. */
    fun saveGeneratedBatch(entity: GeneratedBatchEntity) {
        viewModelScope.launch {
            try {
                database.generatedBatchDao().insert(entity)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppFeedback.error(
                    "فشل حفظ سجل الدفعة محلياً؛ الكروت على الراوتر كما هي، " +
                        "لكن سجل الدفعة لم يُحفظ. ${e.message ?: ""}".trim()
                )
            }
        }
    }

    fun deleteGeneratedBatch(batchId: String) {
        viewModelScope.launch {
            try {
                database.generatedBatchDao().deleteById(batchId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppFeedback.error(
                    "فشل حذف سجل الدفعة؛ ما زال محفوظاً محلياً. ${e.message ?: ""}".trim()
                )
            }
        }
    }

    /* Router System Reboot and Shutdown Control */
    fun rebootSystem(onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        repository.rebootRouter(onSuccess, onError)
    }

    fun shutdownSystem(onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        repository.shutdownRouter(onSuccess, onError)
    }

    // Credential-change / stale-batch surface for UI (repository stays private)
    val credentialChangeProgress = repository.credentialChangeProgress
    val incompleteCredentialChanges = repository.incompleteCredentialChanges
    val staleBatchIds = repository.staleBatchIds

    fun cancelCredentialChange(): Boolean = repository.cancelCredentialChange()

    fun resumeCredentialChange(
        operationId: String,
        onSuccess: (Int) -> Unit,
        onError: (String) -> Unit,
    ) = repository.resumeCredentialChange(operationId, onSuccess, onError)

    fun clearStaleBatch(batchId: String) = repository.clearStaleBatch(batchId)

    fun backupUserManagerDatabase(
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit = {},
        skipStorageCheck: Boolean = false,
    ) = repository.backupUserManagerDatabase(onSuccess, onError, skipStorageCheck)

    fun repairSelectedCards(
        confirmedUsernames: List<String>,
        onSuccess: (repaired: Int, skipped: Int) -> Unit,
        onError: (String) -> Unit,
    ) = repository.repairSelectedCards(confirmedUsernames, onSuccess, onError)

    val neighbors = repository.neighbors
    val neighborsUpdatedAtEpochMs = repository.neighborsUpdatedAtEpochMs

    /** Manual-only neighbours fetch (never auto-polled). */
    fun fetchNeighbors(onSuccess: (Int) -> Unit = {}, onError: (String) -> Unit = {}) {
        repository.fetchNeighbors(onSuccess, onError)
    }

    /** Read-only UM + Hotspot card check; never writes or reads passwords. */
    fun checkCard(
        username: String,
        onSuccess: (com.example.domain.cards.CardCheck.Result) -> Unit,
        onError: (String) -> Unit,
    ) {
        repository.checkCard(username, onSuccess, onError)
    }

    fun refreshAllData(onComplete: (String?) -> Unit = {}) {
        repository.refreshData(onComplete)
    }

    /* Tools & Advanced Router Operations */
    fun setHtmlDirectory(dirName: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.setHtmlDirectory(dirName, onSuccess, onError)
    }

    fun toggleFreeHotspot(enableFree: Boolean, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.toggleFreeHotspot(enableFree, onSuccess, onError)
    }

    fun toggleTtlBypass(blockSharing: Boolean, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.toggleTtlBypass(blockSharing, onSuccess, onError)
    }

    fun toggleInterface(interfaceName: String, enable: Boolean, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.toggleInterface(interfaceName, enable, onSuccess, onError)
    }

    fun resetInterfaceCounters(interfaceName: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.resetInterfaceCounters(interfaceName, onSuccess, onError)
    }

    fun installTelegramPlan(
        plan: com.example.data.telegram.TelegramBotLogic.InstallPlan,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        repository.installTelegramPlan(plan, onSuccess, onError)
    }

    fun executePing(target: String, count: Int = 4, onResult: (String) -> Unit) {
        repository.executePing(target, count, onResult)
    }

    fun executeTraceroute(target: String, onResult: (String) -> Unit) {
        repository.executeTraceroute(target, onResult)
    }

    fun fetchGenericSectionData(
        categoryKey: String,
        onSuccess: (com.example.data.model.GenericSectionResult) -> Unit,
        onError: (String) -> Unit
    ) {
        repository.fetchGenericSectionData(categoryKey, onSuccess, onError)
    }

    // ---- Firewall viewer (read-only, on demand, sequential) ----
    // Sections load one at a time only when opened/refreshed, never by
    // polling and never in parallel: Shehab's router is weak. State is
    // keyed to the router session generation; a logout/re-login resets
    // it so one router's rules never show under another.
    private val _firewallSections =
        MutableStateFlow<Map<FirewallSection, FirewallSectionState>>(
            FirewallViewerLogic.sections.associateWith {
                FirewallSectionState.NotLoaded
            }
        )
    val firewallSections:
        StateFlow<Map<FirewallSection, FirewallSectionState>> =
        _firewallSections.asStateFlow()

    private val _firewallLoadProgress =
        MutableStateFlow<FirewallLoadProgress?>(null)
    val firewallLoadProgress: StateFlow<FirewallLoadProgress?> =
        _firewallLoadProgress.asStateFlow()

    private val firewallJobs = mutableMapOf<FirewallSection, Job>()
    private var firewallLoadAllJob: Job? = null
    private var firewallGeneration: Long? = null
    // True when load-all was stopped by leaving/resetting, so its
    // completion callback must not copy anything behind the user.
    private var firewallLoadAllDoneSuppressed = false
    // Monotonic run id: a cancelled load-all's finally/onDone must not
    // clear or report over a newer run started immediately after it.
    private var firewallLoadAllRun = 0

    private fun resetFirewallSections() {
        firewallLoadAllRun++
        firewallLoadAllDoneSuppressed = true
        firewallJobs.values.forEach { it.cancel() }
        firewallJobs.clear()
        firewallLoadAllJob?.cancel()
        firewallLoadAllJob = null
        _firewallLoadProgress.value = null
        _firewallSections.value = FirewallViewerLogic.sections.associateWith {
            FirewallSectionState.NotLoaded
        }
    }

    /**
     * Called when the Firewall screen is shown and whenever the
     * connection changes: a different session generation means the
     * loaded rules belong to another router and are dropped.
     */
    fun syncFirewallSession() {
        val generation = repository.currentSessionGeneration()
        if (generation != firewallGeneration) {
            firewallGeneration = generation
            resetFirewallSections()
        }
    }

    private fun setFirewallState(
        section: FirewallSection,
        state: FirewallSectionState,
    ) {
        _firewallSections.value = _firewallSections.value + (section to state)
    }

    private suspend fun loadFirewallSectionNow(section: FirewallSection) {
        val generation = repository.currentSessionGeneration()
        if (generation != firewallGeneration) {
            firewallGeneration = generation
            resetFirewallSections()
        }
        val previous = _firewallSections.value[section]?.dataOrNull
        setFirewallState(section, FirewallSectionState.Loading(previous))
        val outcome = repository.fetchFirewallSection(section)
        if (repository.currentSessionGeneration() != generation) {
            // Session switched under the read: drop everything rather
            // than publish the old router's rules in the new session.
            firewallGeneration = repository.currentSessionGeneration()
            resetFirewallSections()
            return
        }
        when (outcome) {
            is FirewallFetchOutcome.Loaded ->
                setFirewallState(section, FirewallSectionState.Loaded(outcome.data))
            is FirewallFetchOutcome.Failed ->
                setFirewallState(
                    section,
                    FirewallSectionState.Failed(outcome.message, previous),
                )
            FirewallFetchOutcome.StaleSession -> resetFirewallSections()
        }
    }

    /** Loads one section on demand; a loaded section reloads only forced. */
    fun loadFirewallSection(section: FirewallSection, force: Boolean = false) {
        if (firewallLoadAllJob?.isActive == true) return
        val current = _firewallSections.value[section]
        if (current is FirewallSectionState.Loading) return
        if (current is FirewallSectionState.Loaded && !force) return
        firewallJobs[section]?.cancel()
        firewallJobs[section] = viewModelScope.launch {
            try {
                loadFirewallSectionNow(section)
            } catch (e: CancellationException) {
                // Cancelled by leaving the screen or switching session:
                // restore the pre-load state, never a stuck spinner.
                val state = _firewallSections.value[section]
                if (state is FirewallSectionState.Loading) {
                    val previous = state.previous
                    setFirewallState(
                        section,
                        if (previous != null) {
                            FirewallSectionState.Loaded(previous)
                        } else {
                            FirewallSectionState.NotLoaded
                        },
                    )
                }
                throw e
            }
        }
    }

    /**
     * Loads every not-yet-loaded section strictly one after another
     * (for copy-everything), reporting real progress. [onDone] receives
     * true when the user cancelled before the queue finished; sections
     * already loaded stay loaded and copyable either way.
     */
    fun loadAllFirewallSections(onDone: (cancelled: Boolean) -> Unit) {
        if (firewallLoadAllJob?.isActive == true) return
        val queue = FirewallViewerLogic.sections.filter {
            _firewallSections.value[it] !is FirewallSectionState.Loaded
        }
        if (queue.isEmpty()) {
            onDone(false)
            return
        }
        firewallJobs.values.forEach { it.cancel() }
        firewallJobs.clear()
        firewallLoadAllDoneSuppressed = false
        val run = ++firewallLoadAllRun
        firewallLoadAllJob = viewModelScope.launch {
            var cancelled = false
            try {
                queue.forEachIndexed { index, section ->
                    ensureActive()
                    _firewallLoadProgress.value = FirewallLoadProgress(
                        completed = index,
                        total = queue.size,
                        currentTitleAr = section.titleAr,
                    )
                    loadFirewallSectionNow(section)
                }
                _firewallLoadProgress.value = FirewallLoadProgress(
                    completed = queue.size,
                    total = queue.size,
                    currentTitleAr = "",
                )
            } catch (e: CancellationException) {
                cancelled = true
                val loading = _firewallSections.value.filterValues {
                    it is FirewallSectionState.Loading
                }
                loading.forEach { (section, state) ->
                    val previous = (state as FirewallSectionState.Loading).previous
                    setFirewallState(
                        section,
                        if (previous != null) {
                            FirewallSectionState.Loaded(previous)
                        } else {
                            FirewallSectionState.NotLoaded
                        },
                    )
                }
            } finally {
                if (run == firewallLoadAllRun) {
                    _firewallLoadProgress.value = null
                    if (firewallLoadAllJob === coroutineContext[Job]) firewallLoadAllJob = null
                }
            }
            if (run == firewallLoadAllRun && !firewallLoadAllDoneSuppressed) onDone(cancelled)
        }
    }

    /** User pressed cancel during load-all: report it, keep loaded data. */
    fun cancelFirewallLoadAll() {
        firewallLoadAllJob?.cancel()
    }

    /**
     * Stops in-flight Firewall reads (leaving the screen). A blocking
     * socket read already sent ends on reply/timeout and its result is
     * discarded; no further section is requested.
     */
    fun cancelFirewallLoads() {
        firewallLoadAllRun++
        firewallLoadAllDoneSuppressed = true
        firewallLoadAllJob?.cancel()
        firewallJobs.values.forEach { it.cancel() }
        firewallJobs.clear()
    }

    fun addNetwatch(
        host: String, intervalSeconds: Int, timeoutSeconds: Int, comment: String,
        onSuccess: () -> Unit, onError: (String) -> Unit
    ) {
        repository.addNetwatch(host, intervalSeconds, timeoutSeconds, comment, onSuccess, onError)
    }

    fun setNetwatchDisabled(
        id: String, host: String, disabled: Boolean,
        onSuccess: () -> Unit, onError: (String) -> Unit
    ) {
        repository.setNetwatchDisabled(id, host, disabled, onSuccess, onError)
    }

    fun deleteNetwatch(id: String, host: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.deleteNetwatch(id, host, onSuccess, onError)
    }

    fun deleteIpBinding(
        id: String, macAddress: String, address: String,
        onSuccess: () -> Unit, onError: (String) -> Unit
    ) {
        repository.deleteIpBinding(id, macAddress, address, onSuccess, onError)
    }

    // Cloud Operations
    fun fetchCloudData(onSuccess: (com.example.data.model.MikroTikCloudInfo) -> Unit = {}, onError: (String) -> Unit = {}) {
        repository.fetchCloudData(onSuccess, onError)
    }

    fun forceUpdateCloud(onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.forceUpdateCloud(onSuccess, onError)
    }

    fun setCloudDdns(enabled: Boolean, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.setCloudDdns(enabled, onSuccess, onError)
    }

    fun setCloudUpdateTime(enabled: Boolean, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.setCloudUpdateTime(enabled, onSuccess, onError)
    }

    fun uploadCloudBackup(name: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.uploadCloudBackup(name, password, onSuccess, onError)
    }

    fun removeCloudBackup(backupId: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        repository.removeCloudBackup(backupId, onSuccess, onError)
    }

    // Ensures repositoryScope's SupervisorJob (ticker, pending fetches, etc.)
    // is cancelled and the socket closed when this ViewModel is torn down,
    // instead of relying solely on process death.
    override fun onCleared() {
        super.onCleared()
        repository.shutdown()
    }

    // Simple Factory pattern for ViewModel Initialization
    class Factory(private val application: Application) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            if (modelClass.isAssignableFrom(MikroTikViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return MikroTikViewModel(application, extras.createSavedStateHandle()) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    companion object {
        const val KEY_SHELL_TAB = "shell_tab"
    }
}

/**
 * The password value allowed into Room for a login: the real password only
 * when the user asked to remember it (it is then stored encrypted by
 * [CryptoManager]); otherwise empty, which also clears any password stored
 * for that router/user by an earlier remembered login.
 */
internal fun passwordToPersist(rememberPassword: Boolean, password: String): String =
    if (rememberPassword) password else ""
