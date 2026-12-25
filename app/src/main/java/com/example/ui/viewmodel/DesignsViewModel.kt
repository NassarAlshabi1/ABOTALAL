package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Design
import com.example.data.BackgroundType
import com.example.data.DesignDao
import com.example.data.DesignDatabase
import com.example.ui.screens.designs.defaultDesign
import com.example.core.telemetry.OperationTelemetry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/** Honest outcome of a design mutation, emitted only after the DAO call
 *  actually completes. UI should show success from this, not optimistically
 *  at click time. */
sealed interface DesignOperationFeedback {
    data class Saved(val designId: String) : DesignOperationFeedback
    data class Created(val designId: String) : DesignOperationFeedback
    data class Deleted(val designId: String) : DesignOperationFeedback
    data class Failed(val operation: String, val message: String) : DesignOperationFeedback
}

/**
 * Designs state with three race fixes over the previous version:
 *
 *  1. Selection is a single [flatMapLatest] pipeline over the selected id —
 *     choosing a design cancels the previous design's collector, so stale
 *     Room emissions can never overwrite the current selection or draft.
 *     (Previously every selectDesign() stacked a new permanent collector.)
 *  2. Database emissions never clear the draft. The draft is cleared only by
 *     an explicit selection change to a different design, or after a save
 *     of that draft succeeds. Editing while Room re-emits is safe.
 *  3. An empty design list stays empty. Deleting the last design no longer
 *     instantly recreates a default (which made "delete last" impossible);
 *     creation is explicit via [createNewDesign]. The UI must render an
 *     empty state with a create action.
 *
 * CancellationException is always rethrown, never recorded as a failure.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DesignsViewModel(
    private val designDao: DesignDao
) : ViewModel() {

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val db = DesignDatabase.getInstance(context)
            return DesignsViewModel(db.designDao()) as T
        }
    }

    private val _designs = MutableStateFlow<List<Design>>(emptyList())
    val designs: StateFlow<List<Design>> = _designs.asStateFlow()

    private val _selectedId = MutableStateFlow<String?>(null)
    val selectedId: StateFlow<String?> = _selectedId.asStateFlow()

    private val _selectedDesign = MutableStateFlow<Design?>(null)
    val selectedDesign: StateFlow<Design?> = _selectedDesign.asStateFlow()

    private val _draftDesign = MutableStateFlow<Design?>(null)
    val draftDesign: StateFlow<Design?> = _draftDesign.asStateFlow()

    /** True only until the first designs emission (initial load). */
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    /** True while a save/create/delete is in flight. */
    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    private val _feedback = MutableStateFlow<DesignOperationFeedback?>(null)
    val feedback: StateFlow<DesignOperationFeedback?> = _feedback.asStateFlow()

    private var loadJob: Job? = null
    private var selectionJob: Job? = null
    private var hasLoadedOnce = false

    init {
        loadDesigns()
        observeSelection()
    }

    /** (Re)starts the single designs collector; any previous one is cancelled. */
    fun loadDesigns() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (!hasLoadedOnce) _isLoading.update { true }
            try {
                designDao.getAllDesigns().collect { list ->
                    _designs.update { list }
                    hasLoadedOnce = true
                    _isLoading.update { false }
                    // Auto-select the first design only when nothing is
                    // selected AND no draft is being edited. An empty list
                    // is a legitimate state (last design deleted) — do not
                    // recreate a default here.
                    if (_selectedId.value == null && _draftDesign.value == null && list.isNotEmpty()) {
                        _selectedId.update { list.first().id }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _isLoading.update { false }
                recordDesignFailure(OperationTelemetry.Operation.DESIGN_LOAD, e)
                _feedback.update {
                    DesignOperationFeedback.Failed("load", "تعذر تحميل التصاميم")
                }
            }
        }
    }

    private fun observeSelection() {
        selectionJob?.cancel()
        selectionJob = viewModelScope.launch {
            _selectedId
                .flatMapLatest { id ->
                    if (id == null) flowOf<Design?>(null)
                    else designDao.getDesignById(id)
                }
                .catch { e ->
                    if (e is CancellationException) throw e
                    recordDesignFailure(OperationTelemetry.Operation.DESIGN_SELECT, e)
                    _feedback.update {
                        DesignOperationFeedback.Failed("select", "تعذر تحميل التصميم المحدد")
                    }
                    emit(null)
                }
                .collect { design ->
                    // Deliberately does NOT touch _draftDesign: a Room
                    // re-emission must never wipe in-progress edits.
                    _selectedDesign.update { design }
                }
        }
    }

    /**
     * Explicit selection change. Selecting a *different* design discards the
     * draft (it belonged to the previous design); re-selecting the same id
     * keeps the draft. The previous design's collector is cancelled by
     * flatMapLatest.
     */
    fun selectDesign(designId: String) {
        if (_selectedId.value == designId) return
        _draftDesign.update { null }
        _selectedId.update { designId }
    }

    /**
     * Atomically reserves the mutation slot BEFORE launching: two rapid
     * calls (double tap, save+delete) can no longer both pass a stale
     * "not mutating" check and run concurrently — the second is refused
     * with honest feedback. The slot is released when the job completes
     * (including cancellation), never left stuck.
     */
    private fun launchMutation(
        operation: String,
        failureMessage: String,
        telemetryOperation: OperationTelemetry.Operation,
        block: suspend () -> DesignOperationFeedback,
    ) {
        if (!_isMutating.compareAndSet(false, true)) {
            _feedback.update {
                DesignOperationFeedback.Failed(operation, "توجد عملية تصميم جارية؛ انتظر اكتمالها")
            }
            return
        }
        val job = viewModelScope.launch {
            try {
                // Execute first, publish after: block() must never run inside
                // StateFlow.update's CAS loop, which may re-invoke its lambda
                // when a concurrent feedback update (e.g. a refused mutation)
                // lands while block() is suspended — that would repeat the
                // DAO write.
                val result = block()
                _feedback.update { result }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                recordDesignFailure(telemetryOperation, e)
                _feedback.update { DesignOperationFeedback.Failed(operation, failureMessage) }
            }
        }
        job.invokeOnCompletion { _isMutating.update { false } }
    }

    fun saveDesign(design: Design) {
        launchMutation(
            operation = "save",
            failureMessage = "تعذر حفظ التصميم؛ لم تُفقد تعديلاتك",
            telemetryOperation = OperationTelemetry.Operation.DESIGN_SAVE,
        ) {
            // Update, never insert: every save targets a design that
            // already exists (creation inserts explicitly). REPLACE
            // here resurrected a design deleted while a background
            // copy/download was still in flight.
            val updatedRows = designDao.updateDesign(design)
            if (updatedRows == 0) {
                return@launchMutation DesignOperationFeedback.Failed(
                    "save",
                    "حُذف هذا التصميم؛ لم يُحفظ شيء ولم يعد إلى القائمة",
                )
            }
            // Only after the write succeeds: reflect selection and clear
            // the draft if it was this design's draft. On failure the
            // draft is kept so the user can retry.
            if (_draftDesign.value?.id == design.id) {
                _draftDesign.update { null }
            }
            if (_selectedId.value != design.id) {
                _selectedId.update { design.id }
            } else {
                _selectedDesign.update { design }
            }
            DesignOperationFeedback.Saved(design.id)
        }
    }

    /**
     * Background-only save: writes just the background columns of the
     * saved row. Unsaved draft edits stay unsaved (only the draft's own
     * background fields follow, so preview matches), selection never
     * moves, and a design deleted meanwhile reports failure instead of
     * being resurrected by a whole-snapshot write.
     */
    fun saveBackground(
        designId: String,
        bgOn: Boolean,
        bgUrl: String?,
        bgType: BackgroundType,
    ) {
        launchMutation(
            operation = "save",
            failureMessage = "تعذر حفظ الخلفية؛ لم تُفقد تعديلاتك",
            telemetryOperation = OperationTelemetry.Operation.DESIGN_SAVE,
        ) {
            val updatedRows = designDao.updateBackground(
                designId, bgOn, bgUrl, bgType
            )
            if (updatedRows == 0) {
                return@launchMutation DesignOperationFeedback.Failed(
                    "save",
                    "حُذف هذا التصميم؛ لم تُحفظ الخلفية ولم يعد إلى القائمة",
                )
            }
            if (_draftDesign.value?.id == designId) {
                _draftDesign.update { draft ->
                    draft?.copy(bgOn = bgOn, bgUrl = bgUrl, bgType = bgType)
                }
            }
            if (_selectedDesign.value?.id == designId) {
                _selectedDesign.update { selected ->
                    selected?.copy(bgOn = bgOn, bgUrl = bgUrl, bgType = bgType)
                }
            }
            DesignOperationFeedback.Saved(designId)
        }
    }

    fun deleteDesign(designId: String) {
        launchMutation(
            operation = "delete",
            failureMessage = "تعذر حذف التصميم",
            telemetryOperation = OperationTelemetry.Operation.DESIGN_DELETE,
        ) {
            designDao.deleteDesignById(designId)
            val wasSelected = _selectedId.value == designId
            if (_draftDesign.value?.id == designId) {
                _draftDesign.update { null }
            }
            if (wasSelected) {
                _selectedDesign.update { null }
                // Move to the next remaining design if any and no draft
                // is being edited; otherwise stay unselected. If this
                // was the last design, the list honestly stays empty —
                // no default is recreated.
                val next = if (_draftDesign.value == null) {
                    _designs.value.firstOrNull { it.id != designId }
                } else null
                _selectedId.update { next?.id }
            }
            DesignOperationFeedback.Deleted(designId)
        }
    }

    fun createNewDesign(name: String? = null) {
        launchMutation(
            operation = "create",
            failureMessage = "تعذر إنشاء تصميم جديد",
            telemetryOperation = OperationTelemetry.Operation.DESIGN_CREATE,
        ) {
            val count = designDao.getDesignCount()
            val newDesign = defaultDesign(
                id = UUID.randomUUID().toString(),
                name = name ?: "تصميم_${count + 1}"
            )
            designDao.insertDesign(newDesign)
            _draftDesign.update { null }
            _selectedId.update { newDesign.id }
            _selectedDesign.update { newDesign }
            DesignOperationFeedback.Created(newDesign.id)
        }
    }

    fun updateDraft(design: Design) {
        _draftDesign.update { design }
    }

    fun discardDraft() {
        _draftDesign.update { null }
    }

    fun clearFeedback() {
        _feedback.update { null }
    }

    fun getActiveDesign(): Design? = _draftDesign.value ?: _selectedDesign.value

    private fun recordDesignFailure(operation: OperationTelemetry.Operation, error: Throwable) {
        OperationTelemetry.record(
            event = OperationTelemetry.Event.SYNC_RESULT,
            operation = operation,
            outcome = OperationTelemetry.Outcome.FAILURE,
            errorClass = OperationTelemetry.classify(error)
        )
    }
}
