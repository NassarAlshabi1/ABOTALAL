package com.example.ui.screens

import com.example.core.common.AppDispatchers
import com.example.ui.components.capped
import com.example.ui.components.FieldLimits
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing

import androidx.core.content.edit


import com.example.ui.components.AppFeedback
import com.example.ui.components.ParallelBatchProgressBar
import com.example.ui.components.ParallelSessionSelector
import java.util.Locale
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.UserManagerProfile
import com.example.data.model.UserManagerUser
import com.example.ui.theme.CairoFontFamily
import com.example.ui.viewmodel.MikroTikViewModel
import com.example.feature.print.CardPrintAndExportHelper
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.data.local.RouterConnection
import com.example.domain.cards.CardCreationOptions
import com.example.domain.cards.CardImport
import com.example.domain.cards.CredentialStrength
import com.example.domain.cards.SampleCardPreview
import com.example.domain.cards.SequentialExtensionSpec
import com.example.ui.components.LiveCardPreview
import com.example.ui.components.SecretTextField
import com.example.ui.viewmodel.DesignsViewModel
import com.example.core.routeros.toAsciiDigits
import com.example.ui.theme.netCraftColors
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

/**
 * Immutable snapshot of one batch submission, captured at send time.
 * Callbacks and the saved record are built from this — never from live UI
 * state — so changing controls while the router is answering cannot alter
 * what gets recorded/printed for the batch that was actually sent.
 */
private data class BatchSubmissionSnapshot(
    val profileName: String,
    val pricePerCard: Int,
    val prefix: String,
    val posName: String,
    val showPosOnCard: Boolean,
    val templateName: String,
    val users: List<UserManagerUser>,
    val registration: CardCreationOptions.BatchRegistration =
        CardCreationOptions.BatchRegistration.NEW,
    val existingBatchId: String? = null,
    val note: String = ""
)

/**
 * Batch create/import dialog.
 *
 * Persistence contract is explicit single-batch operations ([onInsertBatch],
 * [onDeleteBatch]) — there is intentionally no whole-list update callback:
 * diffing a possibly-stale list against Room used to delete newer batches
 * that were merely absent from the stale copy. [batchRecords] must already
 * be filtered to the current router; [legacyBatchRecords] (pre-v9, host-only
 * identity) are shown separately and can only be deleted, not printed.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UserManagerBatchFullDialog(
    viewModel: MikroTikViewModel,
    batchSummaries: List<GeneratedBatchRecord>,
    legacyBatchRecords: List<GeneratedBatchRecord> = emptyList(),
    onInsertBatch: (GeneratedBatchRecord) -> Unit,
    onDeleteBatch: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = netCraftColors()
    val context = LocalContext.current
    val designsViewModel: DesignsViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = DesignsViewModel.Factory(context)
    )
    val savedDesigns by designsViewModel.designs.collectAsStateWithLifecycle()
    val sharedPrefs = remember { context.getSharedPreferences("card_templates_prefs", Context.MODE_PRIVATE) }
    val userManagerProfiles by viewModel.userManagerProfiles.collectAsStateWithLifecycle()
    val userManagerUsers by viewModel.userManagerUsers.collectAsStateWithLifecycle()
    val liveCardsByName = remember(userManagerUsers) {
        com.example.domain.cards.BatchDrift.fromUserManager(userManagerUsers)
            .associateBy { it.name }
    }
    val parallelSessions by viewModel.parallelVoucherSessions.collectAsStateWithLifecycle()
    val batchProgress by viewModel.batchProgress.collectAsStateWithLifecycle()
    val savedConnections by viewModel.savedConnections.collectAsStateWithLifecycle()
    val currentConnection by viewModel.currentConnection.collectAsStateWithLifecycle()
    val isConnectingRouter by viewModel.isConnecting.collectAsStateWithLifecycle()
    val routerConnectionError by viewModel.connectionError.collectAsStateWithLifecycle()

    // Sending state is declared before any effect/control that must respect
    // it. While a batch is being sent (create or import), every control that
    // could change the submission or the saved record is locked.
    var pendingReprintBatch by remember { mutableStateOf<GeneratedBatchRecord?>(null) }
    var reprintConfirmedId by remember { mutableStateOf<String?>(null) }
    var pendingCredentialWarningBatch by remember {
        mutableStateOf<GeneratedBatchRecord?>(null)
    }
    var credentialWarningConfirmedId by remember { mutableStateOf<String?>(null) }
    val dialogScope = rememberCoroutineScope()
    var isGenerating by remember { mutableStateOf(false) }
    var isImporting by remember { mutableStateOf(false) }
    val controlsLocked = isGenerating || isImporting

    // Top Tabs: 0 -> إنشاء دفعة (Create Batch), 1 -> استيراد دفعة (Import Batch)
    var selectedTopTab by rememberSaveable { mutableIntStateOf(0) }

    // Section 1: خيارات الباقة
    var selectedProfileName by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(userManagerProfiles) {
        val names = userManagerProfiles.map { it.name }
        if (!controlsLocked && names.isNotEmpty() && selectedProfileName !in names) {
            selectedProfileName = names.first()
        }
    }
    var profileDropdownExpanded by remember { mutableStateOf(false) }
    // One search field filters both the package list and the saved-router
    // list in the package-options section.
    var optionsSearchQuery by remember { mutableStateOf("") }
    var pendingRouterSwitch by remember { mutableStateOf<RouterConnection?>(null) }
    var showAddRouterDialog by remember { mutableStateOf(false) }
    var newRouterNameInput by remember { mutableStateOf("") }
    var newRouterHostInput by remember { mutableStateOf("") }
    var newRouterPortInput by remember { mutableStateOf("8729") }
    var newRouterUserInput by remember { mutableStateOf("") }
    var newRouterPasswordInput by remember { mutableStateOf("") }
    var newRouterUseSsl by remember { mutableStateOf(true) }
    var newRouterRememberPassword by remember { mutableStateOf(true) }
    var showAddProfileDialog by remember { mutableStateOf(false) }
    var newProfileNameInput by remember { mutableStateOf("") }
    var newProfilePriceInput by remember { mutableStateOf("") }

    // POS / نقطة البيع. Options persist in the shared template prefs (same
    // key the voucher screen reads) so both creation paths offer one list.
    var posList by remember {
        mutableStateOf(
            listOf(CardCreationOptions.NO_POS_LABEL) +
                CardCreationOptions.decodePosOptions(
                    sharedPrefs.getString("pos_options", null)
                )
        )
    }
    var selectedPos by remember { mutableStateOf(CardCreationOptions.NO_POS_LABEL) }
    var posSearchQuery by remember { mutableStateOf("") }
    var posDropdownExpanded by remember { mutableStateOf(false) }
    var showAddPosDialog by remember { mutableStateOf(false) }
    var newPosInput by remember { mutableStateOf("") }
    var showPosOnCard by remember { mutableStateOf(false) }

    // Template Binding
    var linkedTemplateName by remember {
        mutableStateOf(sharedPrefs.getString("${selectedProfileName}_template", "") ?: "")
    }
    var showLinkTemplateDialog by remember { mutableStateOf(false) }

    // Section 2: مواصفات الكروت
    // Password patterns: empty / same as username / random (preset or
    // custom length+charset) / one fixed password for the whole batch.
    // The fixed pattern is explicitly weak and always confirms (domain).
    val customPasswordCardType = "كلمة سر عشوائية مخصصة"
    val fixedPasswordCardType = "كلمة سر ثابتة"
    val cardTypeOptions = listOf(
        CredentialStrength.UM_CARD_TYPE_EMPTY,
        CredentialStrength.UM_CARD_TYPE_SAME_AS_USERNAME,
        CredentialStrength.UM_CARD_TYPE_SEPARATE,
        CredentialStrength.UM_CARD_TYPE_COMBINED,
        CredentialStrength.UM_CARD_TYPE_FOUR_DIGIT,
        customPasswordCardType,
        fixedPasswordCardType
    )
    var customPasswordLengthInput by rememberSaveable { mutableStateOf("8") }
    var customPasswordKind by remember {
        mutableStateOf(CardCreationOptions.CharSetKind.READABLE_UPPER_DIGITS)
    }
    var customPasswordKindExpanded by remember { mutableStateOf(false) }
    var fixedPasswordInput by remember { mutableStateOf("") }
    // Strong default (audit G02): combined independent password, not empty.
    var selectedCardType by rememberSaveable { mutableStateOf(CredentialStrength.UM_DEFAULT_CARD_TYPE) }
    var cardTypeDropdownExpanded by remember { mutableStateOf(false) }

    val namePatternOptions = listOf(
        "ارقام فقط", "احرف وارقام", "احرف صغيرة فقط", "احرف كبيرة فقط",
        CardCreationOptions.UM_NAME_PATTERN_MIXED
    )
    // Naming: random core (default) or a sequential start..end range.
    var sequentialNaming by rememberSaveable { mutableStateOf(false) }
    var sequenceStartInput by rememberSaveable { mutableStateOf("1001") }
    var sequenceEndInput by rememberSaveable { mutableStateOf("") }
    // Strong default (audit G02): alphanumeric 9 (45 bits), not digits 9.
    var selectedNamePattern by rememberSaveable { mutableStateOf(CredentialStrength.UM_DEFAULT_NAME_PATTERN) }
    var namePatternDropdownExpanded by remember { mutableStateOf(false) }
    var nameLengthInput by rememberSaveable { mutableStateOf(CredentialStrength.UM_DEFAULT_NAME_LENGTH.toString()) }

    // Page count is derived from the selected saved design; only cardCountInput is user-editable.
    val linkedDesign = savedDesigns.firstOrNull { it.name == linkedTemplateName }
    // Same clamps the PDF renderer applies, so the displayed page count equals the printed one.
    // Key sanitized exactly like CardPrintAndExportHelper.prefKey() so names with
    // spaces/dots read the same template the renderer writes.
    val templatePrefKey = linkedTemplateName.trim().replace(Regex("[^A-Za-z0-9_-]"), "_")
    val templateCols = (linkedDesign?.columns
        ?: sharedPrefs.getInt("${templatePrefKey}_columns", 3))
        .coerceIn(1, CardPrintAndExportHelper.MAX_COLUMNS)
    val templateRows = (linkedDesign?.rows
        ?: sharedPrefs.getInt("${templatePrefKey}_rows", 17))
        .coerceIn(1, CardPrintAndExportHelper.MAX_ROWS)
    val cardsPerPage = templateCols * templateRows
    var cardCountInput by rememberSaveable { mutableStateOf("1") }
    // Editable page count, kept in sync with the card count both ways:
    // typing pages fills whole pages, typing cards recomputes pages.
    var pageCountInput by rememberSaveable { mutableStateOf("") }
    // Accurate sheet count from the full template config (fixed-size cards
    // can fit fewer per A4 sheet than columns*rows); grid estimate only
    // when no saved design/template is linked.
    val pageCountConfig = remember(linkedDesign, linkedTemplateName) {
        linkedDesign?.let { CardPrintAndExportHelper.designToTemplateConfig(it) }
            ?: linkedTemplateName.takeIf {
                it.isNotBlank() && it in CardPrintAndExportHelper.getTemplatesList(context)
            }?.let { CardPrintAndExportHelper.loadTemplateConfig(context, it) }
    }
    val pageCountDisplay = cardCountInput.toAsciiDigits().toIntOrNull()
        ?.takeIf { it > 0 }
        ?.let { count ->
            (pageCountConfig?.let { CardPrintAndExportHelper.pageCountFor(count, it) }
                ?: CardPrintAndExportHelper.pageCountFor(count, templateCols, templateRows)
            ).toString()
        }
        .orEmpty()
    var cardPrefixInput by rememberSaveable { mutableStateOf("") }
    var cardSuffixInput by rememberSaveable { mutableStateOf("") }

    var excludeCharEnabled by rememberSaveable { mutableStateOf(false) }
    var excludedCharInput by rememberSaveable { mutableStateOf("0") }

    // UI Feedback & Dialogs
    var successNotification by remember { mutableStateOf<String?>(null) }
    // Partial failure: accepted cards are previewable immediately (like a
    // full success) while the banner names the failed cards and reasons.
    var partialNotification by remember { mutableStateOf<String?>(null) }
    var previewBatchForPrint by remember { mutableStateOf<GeneratedBatchRecord?>(null) }
    var previewBatchUsers by remember { mutableStateOf<List<UserManagerUser>>(emptyList()) }
    // Template/POS frozen in the submission snapshot of the newest batch:
    // its print button must use these, never the currently selected
    // profile's template (audit H2).
    var previewBatchTemplateName by remember { mutableStateOf("") }
    var previewBatchShowPosOnCard by remember { mutableStateOf(false) }
    var previewBatchPosName by remember { mutableStateOf("") }
    // Explicit risk confirmation (weak credential and/or no print template)
    // pending for "create" or "import"; nothing is sent until confirmed.
    var pendingRiskAction by remember { mutableStateOf<String?>(null) }
    var pendingRiskMessage by remember { mutableStateOf("") }
    var showInAppPrintPreview by remember { mutableStateOf(false) }
    // Deleting a batch record is permanent (it's the only local record linking
    // these cards/price/profile together for exports and financial tracking) —
    // require confirmation instead of deleting on the first tap.
    var pendingDeleteBatch by remember { mutableStateOf<GeneratedBatchRecord?>(null) }

    // Batch registration: open a new record or join an existing batch,
    // with an operator note. Shared by create, text import and file import.
    var batchRegistration by remember {
        mutableStateOf(CardCreationOptions.BatchRegistration.NEW)
    }
    var existingBatchId by remember { mutableStateOf<String?>(null) }
    var batchNoteInput by remember { mutableStateOf("") }
    // Recent-batches table: pagination + row selection.
    var batchTablePage by remember { mutableIntStateOf(1) }
    var selectedBatchId by remember { mutableStateOf<String?>(null) }
    // History records arrive as summaries (cards not loaded). One
    // batch's cards are loaded on demand (selected / merge target /
    // print-export action) and cached singly, so the whole history's
    // plaintext is never decrypted or retained.
    var loadedBatchCards by remember {
        mutableStateOf<Pair<String, List<UserManagerUser>>?>(null)
    }
    val batchRecords = batchSummaries.map { record ->
        val loaded = loadedBatchCards?.takeIf { it.first == record.batchId }
        if (loaded == null) {
            record
        } else {
            record.copy(cards = loaded.second, cardsLoaded = true)
        }
    }
    fun loadBatchCards(batchId: String) {
        if (loadedBatchCards?.first == batchId) return
        dialogScope.launch {
            viewModel.loadBatchCards(batchId)
                .onSuccess { cards -> loadedBatchCards = batchId to cards }
                .onFailure { e ->
                    AppFeedback.error(
                        "تعذر قراءة كروت الدفعة $batchId من التخزين المحلي؛ " +
                            "لن تُطبع أو تُدمج. ${e.message ?: ""}".trim(),
                        long = true,
                    )
                }
        }
    }
    LaunchedEffect(selectedBatchId, existingBatchId) {
        selectedBatchId?.let { loadBatchCards(it) }
        existingBatchId?.let { loadBatchCards(it) }
    }
    var templateSearchQuery by remember { mutableStateOf("") }

    // Import Batch State
    var importRawText by rememberSaveable { mutableStateOf("") }
    // Excel/CSV file import through the existing CardImport engine.
    var importFileResult by remember { mutableStateOf<CardImport.Result?>(null) }
    var importFileIdentity by remember { mutableStateOf("") }
    var pendingFileImport by remember {
        mutableStateOf<Pair<List<CardImport.ImportedCard>, String>?>(null)
    }

    // Update template link when profile changes
    LaunchedEffect(selectedProfileName) {
        if (!controlsLocked) {
            linkedTemplateName = sharedPrefs.getString("${selectedProfileName}_template", "") ?: ""
        }
    }


    // ---- Shared creation-option helpers (domain: CardCreationOptions) ----

    fun excludedCharsNow(): Set<Char> =
        if (excludeCharEnabled) excludedCharInput.toAsciiDigits().toSet()
        else emptySet()

    fun passwordPatternFor(cardType: String): CardCreationOptions.PasswordPattern =
        when (cardType) {
            CredentialStrength.UM_CARD_TYPE_EMPTY ->
                CardCreationOptions.PasswordPattern.EMPTY
            CredentialStrength.UM_CARD_TYPE_SAME_AS_USERNAME ->
                CardCreationOptions.PasswordPattern.SAME_AS_USERNAME
            fixedPasswordCardType -> CardCreationOptions.PasswordPattern.FIXED
            else -> CardCreationOptions.PasswordPattern.RANDOM
        }

    fun passwordPoolFor(cardType: String, excluded: Set<Char>): String =
        if (cardType == customPasswordCardType) {
            CardCreationOptions.pool(customPasswordKind, excluded)
        } else {
            CredentialStrength.umPasswordPool(cardType, excluded)
        }

    fun passwordLengthFor(cardType: String): Int =
        if (cardType == customPasswordCardType) {
            CardCreationOptions.parseNonNegativeInt(customPasswordLengthInput) ?: 0
        } else {
            CredentialStrength.umPasswordLength(cardType)
        }

    /** Domain assessment of the current controls, or null on bad lengths. */
    fun currentAssessment(): CardCreationOptions.Assessment? {
        val excluded = excludedCharsNow()
        val coreLength = if (sequentialNaming) {
            0
        } else {
            val len = CardCreationOptions.parseNonNegativeInt(nameLengthInput)
                ?: return null
            (len - cardPrefixInput.toAsciiDigits().length -
                cardSuffixInput.toAsciiDigits().length).coerceAtLeast(0)
        }
        return CardCreationOptions.assess(
            CardCreationOptions.Spec(
                sequential = sequentialNaming,
                usernameCoreLength = coreLength,
                usernamePool = cardCodeCharacterPool(selectedNamePattern, excluded),
                passwordPattern = passwordPatternFor(selectedCardType),
                passwordLength = passwordLengthFor(selectedCardType),
                passwordPool = passwordPoolFor(selectedCardType, excluded),
            )
        )
    }

    /** Error when registering into an existing batch is not yet valid. */
    fun registrationError(): String? {
        if (batchRegistration != CardCreationOptions.BatchRegistration.EXISTING) {
            return null
        }
        val existing = batchRecords.firstOrNull { it.batchId == existingBatchId }
            ?: return "اختر الدفعة الموجودة التي ستُسجَّل فيها الكروت أولاً"
        if (!existing.cardsLoaded) {
            // Merging into an unloaded record would drop its old
            // cards from the saved record; wait for the load.
            return "جارٍ تحميل كروت الدفعة الموجودة من التخزين المحلي؛ انتظر لحظة ثم أعد المحاولة"
        }
        if (existing.profileName != selectedProfileName) {
            return "الدفعة الموجودة المختارة لباقة \"${existing.profileName}\" " +
                "لا لباقة \"$selectedProfileName\"؛ اختر دفعة من الباقة نفسها " +
                "أو سجّل دفعة جديدة حتى لا تختلط الباقات في سجل واحد"
        }
        return null
    }

    /** Card comment freezing registration + POS + note for this submission. */
    fun submissionComment(): String = CardCreationOptions.batchComment(
        registration = batchRegistration,
        existingBatchRef = existingBatchId.orEmpty(),
        posName = selectedPos,
        showPosOnCard = showPosOnCard,
        note = batchNoteInput,
    )

    /**
     * Record to persist for [created]: a fresh record for a new batch, or
     * the existing record with the created cards merged in (never
     * duplicated) when registering into an existing batch.
     */
    fun recordForRegistration(
        created: List<UserManagerUser>,
        snapshot: BatchSubmissionSnapshot,
        newBatchId: String,
        date: String,
    ): GeneratedBatchRecord {
        val existing = if (
            snapshot.registration == CardCreationOptions.BatchRegistration.EXISTING
        ) {
            batchRecords.firstOrNull { it.batchId == snapshot.existingBatchId }
        } else {
            null
        }
        return if (existing != null) {
            val merged = CardCreationOptions.mergeByKey(existing.cards, created) {
                it.username
            }
            existing.copy(count = merged.size, cards = merged)
        } else {
            GeneratedBatchRecord(
                batchId = newBatchId,
                date = date,
                profileName = snapshot.profileName,
                count = created.size,
                pricePerCard = snapshot.pricePerCard,
                prefix = snapshot.prefix,
                cards = created
            )
        }
    }

    // Two-way pages<->cards and sequence start/end/count synchronisation.
    // Arabic digits are normalised as the operator types.
    fun syncSequenceEndFromCount() {
        if (!sequentialNaming) return
        val start = CardCreationOptions.parseNonNegativeInt(sequenceStartInput)
        val count = CardCreationOptions.parseNonNegativeInt(cardCountInput)
        sequenceEndInput = if (start != null && count != null) {
            CardCreationOptions.sequenceEnd(start.toLong(), count.toLong())
                ?.toString().orEmpty()
        } else {
            ""
        }
    }

    fun syncPagesFromCount() {
        val count = CardCreationOptions.parseNonNegativeInt(cardCountInput)
        pageCountInput = if (count != null && count > 0) {
            CardCreationOptions.pagesForCards(count, cardsPerPage).toString()
        } else {
            ""
        }
    }

    fun onCardCountInput(raw: String) {
        cardCountInput = CardCreationOptions.normalizeDigits(raw)
            .filter { it.isDigit() }
        syncPagesFromCount()
        syncSequenceEndFromCount()
    }

    fun onPageCountInput(raw: String) {
        pageCountInput = CardCreationOptions.normalizeDigits(raw)
            .filter { it.isDigit() }
        val pages = CardCreationOptions.parseNonNegativeInt(pageCountInput)
        if (pages != null && pages > 0) {
            val cards = CardCreationOptions.cardsForPages(pages, cardsPerPage)
                .coerceAtMost(5000)
            cardCountInput = cards.toString()
            syncSequenceEndFromCount()
        }
    }

    fun onSequenceStartInput(raw: String) {
        sequenceStartInput = CardCreationOptions.normalizeDigits(raw)
            .filter { it.isDigit() }
        syncSequenceEndFromCount()
    }

    fun onSequenceEndInput(raw: String) {
        sequenceEndInput = CardCreationOptions.normalizeDigits(raw)
            .filter { it.isDigit() }
        val start = CardCreationOptions.parseNonNegativeInt(sequenceStartInput)
        val end = CardCreationOptions.parseNonNegativeInt(sequenceEndInput)
        if (start != null && end != null) {
            val count = CardCreationOptions.sequenceCount(
                start.toLong(), end.toLong()
            )
            if (count != null && count <= 5000L) {
                cardCountInput = count.toString()
                syncPagesFromCount()
            }
        }
    }

    // Excel/CSV file import: the existing CardImport engine parses and
    // validates (preview dialog confirms weak/large), then the cards go
    // through the same sync + journal/outbox batch path as every creation.
    fun executeFileImport(
        accepted: List<CardImport.ImportedCard>,
        identity: String,
        confirmedTemplateRisk: Boolean,
    ) {
        if (controlsLocked) return
        val otherProfiles = accepted.map { it.profile }.distinct()
            .filter { it != selectedProfileName }
        if (otherProfiles.isNotEmpty()) {
            AppFeedback.error(
                "الملف يحمل كروتاً لباقات أخرى (${otherProfiles.joinToString("، ")}) " +
                    "غير الباقة المختارة \"$selectedProfileName\"؛ اختر باقة الملف " +
                    "أو قسّم الملف حتى يبقى سجل الدفعة لباقة واحدة. لم يُنشأ أي كرت.",
                long = true
            )
            return
        }
        registrationError()?.let {
            AppFeedback.info(it, long = true)
            return
        }
        if (!confirmedTemplateRisk &&
            CredentialStrength.requiresTemplateConfirmation(linkedTemplateName)
        ) {
            pendingFileImport = accepted to identity
            pendingRiskMessage =
                "الباقة \"$selectedProfileName\" غير مرتبطة بقالب طباعة: " +
                    "ستُستورد الكروت إلى الراوتر بلا قالب، ولن تُطبع هذه " +
                    "الدفعة إلا بعد ربط قالب بباقة الدفعة نفسها."
            pendingRiskAction = "fileImport"
            return
        }
        val profileName = selectedProfileName
        val posName = selectedPos
        val showPos = showPosOnCard
        val templateName = linkedTemplateName
        val comment = submissionComment()
        val users = accepted.map { card ->
            UserManagerUser(
                username = card.username,
                password = card.password,
                profile = card.profile,
                active = true,
                uptimeUsed = "0s",
                downloadLimit = "unlimited",
                comment = listOf(card.comment, comment)
                    .filter { it.isNotBlank() }
                    .joinToString(" | ")
            )
        }
        isImporting = true
        viewModel.syncVoucherCards(
            useUserManager = true,
            onComplete = {
                val freshProfile = viewModel.userManagerProfiles.value
                    .firstOrNull { it.name == profileName }
                if (freshProfile == null) {
                    isImporting = false
                    AppFeedback.error(
                        "الباقة \"$profileName\" لم تعد موجودة بعد المزامنة؛ " +
                            "لم يُستورد أي كرت.",
                        long = true
                    )
                    return@syncVoucherCards
                }
                val existingNames = viewModel.userManagerUsers.value
                    .map { it.username }.toSet()
                val colliding = users.filter { it.username in existingNames }
                if (colliding.isNotEmpty()) {
                    isImporting = false
                    AppFeedback.error(
                        "أسماء موجودة أصلاً على الراوتر عند المزامنة الطازجة: " +
                            colliding.take(10).joinToString("، ") { it.username } +
                            ". لم يُستورد أي كرت.",
                        long = true
                    )
                    return@syncVoucherCards
                }
                val recordId = "IMPORT-${UUID.randomUUID()}"
                val snapshot = BatchSubmissionSnapshot(
                    profileName = profileName,
                    pricePerCard = freshProfile.price,
                    prefix = "IMP",
                    posName = posName,
                    showPosOnCard = showPos,
                    templateName = templateName,
                    users = users,
                    registration = batchRegistration,
                    existingBatchId = existingBatchId,
                    note = batchNoteInput
                )
                viewModel.batchAddUserManagerUsers(
                    users = snapshot.users,
                    batchName = identity.ifBlank { CardImport.newImportBatchName() },
                    onSuccess = { created ->
                        val record = recordForRegistration(
                            created, snapshot, recordId,
                            SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US)
                                .format(Date())
                        )
                        onInsertBatch(record)
                        selectedTopTab = 0
                        partialNotification = null
                        successNotification =
                            "تم استيراد ${created.size} كرت من الملف وإضافتها للراوتر بنجاح!"
                        previewBatchForPrint = record
                        previewBatchUsers = created
                        previewBatchTemplateName = snapshot.templateName
                        previewBatchShowPosOnCard = snapshot.showPosOnCard
                        previewBatchPosName = snapshot.posName
                        isImporting = false
                    },
                    onError = { err, created ->
                        isImporting = false
                        if (created.isNotEmpty()) {
                            val record = recordForRegistration(
                                created, snapshot, recordId,
                                SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US)
                                    .format(Date())
                            )
                            onInsertBatch(record)
                            previewBatchForPrint = record
                            previewBatchUsers = created
                            previewBatchTemplateName = snapshot.templateName
                            previewBatchShowPosOnCard = snapshot.showPosOnCard
                            previewBatchPosName = snapshot.posName
                        }
                        selectedTopTab = 0
                        successNotification = null
                        partialNotification =
                            "اكتمل استيراد الملف جزئياً: جاهز للطباعة " +
                                "${created.size} من ${snapshot.users.size}. $err"
                        AppFeedback.error("خطأ أثناء الاستيراد: $err", long = true)
                    }
                )
            },
            onError = { err ->
                isImporting = false
                AppFeedback.error(
                    "فشلت مزامنة User Manager قبل الاستيراد؛ لم يُستورد أي كرت " +
                        "على بيانات قديمة. $err",
                    long = true
                )
            }
        )
    }

    val importFilePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        dialogScope.launch {
            val result = withContext(AppDispatchers.io) {
                runCatching {
                    val bytes = context.contentResolver.openInputStream(uri)?.use {
                        CardImport.readLimited(it)
                    } ?: error("تعذّرت قراءة الملف")
                    CardImport.parseAuto(
                        bytes = bytes,
                        existingUsernames = viewModel.userManagerUsers.value
                            .map { it.username }.toSet(),
                        defaultProfile = selectedProfileName,
                        knownProfiles = viewModel.userManagerProfiles.value
                            .map { it.name }.toSet(),
                    )
                }.getOrElse {
                    CardImport.Result(
                        emptyList(), emptyList(),
                        it.message ?: "تعذّرت قراءة الملف"
                    )
                }
            }
            importFileIdentity = CardImport.newImportBatchName()
            importFileResult = result
        }
    }

    LaunchedEffect(cardsPerPage) {
        if (!controlsLocked) syncPagesFromCount()
    }

    // Create/import entry points. Both validate first, then require an
    // explicit confirmation naming the risk when the credential is weak
    // or the profile has no linked print template (audit G02/H2); the
    // confirmation dialog re-invokes with confirmedRisks = true. While
    // sending, controlsLocked freezes every input and the submission
    // snapshot (profile/price/prefix/template/POS/users) is the only
    // source callbacks and printing read.
    fun startCreateBatch(confirmedRisks: Boolean) {
        if (controlsLocked) return
        if (selectedProfileName.isBlank() || userManagerProfiles.none { it.name == selectedProfileName }) {
            AppFeedback.info("يرجى اختيار باقة User Manager موجودة أولاً", long = true)
            return
        }
        // Arabic digits are accepted everywhere and normalised (domain).
        val sequenceStart = if (sequentialNaming) {
            CardCreationOptions.parseNonNegativeInt(sequenceStartInput)
        } else {
            null
        }
        val sequenceEnd = if (sequentialNaming) {
            CardCreationOptions.parseNonNegativeInt(sequenceEndInput)
        } else {
            null
        }
        val count = if (sequentialNaming && sequenceStart != null &&
            sequenceEnd != null
        ) {
            // The typed range is authoritative; the count field mirrors it.
            CardCreationOptions.sequenceCount(
                sequenceStart.toLong(), sequenceEnd.toLong()
            )?.takeIf { it <= 5000L }?.toInt()
        } else {
            CardCreationOptions.parseNonNegativeInt(cardCountInput)
        }
        if (count == null || count !in 1..5000) {
            AppFeedback.info("أدخل عددًا صحيحًا من 1 إلى 5000 كرت", long = true)
            return
        }
        if (sequentialNaming && (sequenceStart == null || sequenceStart < 1)) {
            AppFeedback.info("رقم بداية التسلسل يجب أن يكون 1 أو أكبر", long = true)
            return
        }
        val len = if (sequentialNaming) {
            // Sequential name length is prefix + number + suffix.
            cardPrefixInput.toAsciiDigits().length +
                (sequenceEnd ?: ((sequenceStart ?: 1) + count - 1)).toString().length +
                cardSuffixInput.toAsciiDigits().length
        } else {
            CardCreationOptions.parseNonNegativeInt(nameLengthInput)
        }
        if (len == null || len !in CredentialStrength.UM_MIN_NAME_LENGTH..CredentialStrength.UM_MAX_NAME_LENGTH) {
            AppFeedback.info("طول اسم المستخدم يجب أن يكون من ${CredentialStrength.UM_MIN_NAME_LENGTH} إلى ${CredentialStrength.UM_MAX_NAME_LENGTH} حرفًا", long = true)
            return
        }
        val cleanPrefix = cardPrefixInput.toAsciiDigits()
        val cleanSuffix = cardSuffixInput.toAsciiDigits()
        if (!cleanPrefix.matches(Regex("^[A-Za-z0-9_-]*$")) ||
            !cleanSuffix.matches(Regex("^[A-Za-z0-9_-]*$"))
        ) {
            AppFeedback.info("البادئة واللاحقة يجب أن تكونا أحرفاً إنجليزية أو أرقاماً أو - أو _ فقط، بلا مسافات", long = true)
            return
        }
        if (!sequentialNaming &&
            !CredentialStrength.isValidUmNameShape(len, cleanPrefix.length, cleanSuffix.length)
        ) {
            AppFeedback.info("البادئة واللاحقة يجب أن تتركا مساحة لحرفين عشوائيين على الأقل ضمن الطول المحدد", long = true)
            return
        }
        if (selectedCardType == fixedPasswordCardType) {
            CardCreationOptions.validateFixedPassword(fixedPasswordInput)?.let {
                AppFeedback.info(it, long = true)
                return
            }
        }
        if (selectedCardType == customPasswordCardType &&
            passwordLengthFor(selectedCardType) !in 4..30
        ) {
            AppFeedback.info("طول كلمة السر العشوائية يجب أن يكون من 4 إلى 30 حرفاً", long = true)
            return
        }
        registrationError()?.let {
            AppFeedback.info(it, long = true)
            return
        }
        // Freeze every input the sync continuation will use; controls lock
        // while syncing/sending, and callbacks read only these values.
        val requestedCount: Int = count
        val nameLength: Int = len
        val profileName = selectedProfileName
        val namePattern = selectedNamePattern
        val cardType = selectedCardType
        val templateName = linkedTemplateName
        val posName = selectedPos
        val showPos = showPosOnCard
        val sequential = sequentialNaming
        val seqStart: Long = sequenceStart?.toLong() ?: 0L
        val fixedPassword = fixedPasswordInput
        val customPasswordLength = passwordLengthFor(cardType)
        val frozenPasswordPool = passwordPoolFor(cardType, excludedCharsNow())
        val registration = batchRegistration
        val existingId = existingBatchId
        val note = batchNoteInput
        val comment = submissionComment()
        val excluded = excludedCharsNow()
        val allowedChars = cardCodeCharacterPool(namePattern, excluded)
        if (!sequential && allowedChars.isEmpty()) {
            AppFeedback.info("لا توجد أحرف متاحة بعد تطبيق الاستثناءات", long = true)
            return
        }
        if (passwordPatternFor(cardType) ==
            CardCreationOptions.PasswordPattern.RANDOM &&
            passwordPoolFor(cardType, excluded).isEmpty()
        ) {
            AppFeedback.info("لا توجد أحرف متاحة لكلمة السر بعد تطبيق الاستثناءات", long = true)
            return
        }
        // Explicit confirmation for a weak credential (an empty password
        // always confirms: it contributes 0 bits) and/or creating without
        // a print template (audit G02/H2): name the risk, send nothing yet.
        if (!confirmedRisks) {
            val risks = mutableListOf<String>()
            // Domain assessment covers every pattern: sequential names add
            // 0 bits, a fixed password is explicitly weak and always
            // confirms, and the password floor keeps a short random
            // password (e.g. 4 digits) weak under a long printed username.
            currentAssessment()
                ?.warningAr(
                    passwordFloorBits = CredentialStrength.MIN_RECOMMENDED_BITS
                )
                ?.let { risks += it }
            if (CredentialStrength.requiresTemplateConfirmation(templateName)) {
                risks += "الباقة \"$profileName\" غير مرتبطة بقالب طباعة: ستُنشأ الكروت على الراوتر بلا قالب، ولن تُطبع هذه الدفعة إلا بعد ربط قالب بباقة الدفعة نفسها (لن يُستخدم قالب باقة أخرى ولا قالب افتراضي صامت)."
            }
            if (risks.isNotEmpty()) {
                pendingRiskMessage = risks.joinToString("\n\n")
                pendingRiskAction = "create"
                return
            }
        }

        // Fresh read before generating any name: usernames are chosen
        // against the router's current User Manager users, never against
        // a stale local list. A failed sync stops creation outright —
        // generating on old data would burn names on predictable
        // duplicates and partial failures.
        isGenerating = true
        viewModel.syncVoucherCards(
            useUserManager = true,
            onComplete = {
              // Generating up to 5000 credentials is CPU work: never on the
              // main thread (it froze the dialog). Snapshot state writes
              // and AppFeedback's channel are thread-safe; router writes
              // go through the repository's own scope.
              dialogScope.launch(AppDispatchers.default) {
                // The repository publishes fresh users AND profiles+price
                // before completing; read the flow values, not the
                // composition snapshot, and price from the fresh profile.
                val freshProfile = viewModel.userManagerProfiles.value
                    .firstOrNull { it.name == profileName }
                if (freshProfile == null) {
                    isGenerating = false
                    AppFeedback.error(
                        "الباقة \"$profileName\" لم تعد موجودة بعد المزامنة؛ لم يُنشأ أي كرت.",
                        long = true
                    )
                    return@launch
                }
                val freshPrice = freshProfile.price
                val coreLength = if (sequential) {
                    0
                } else {
                    nameLength - cleanPrefix.length - cleanSuffix.length
                }
                val usedUsernames = viewModel.userManagerUsers.value
                    .mapTo(mutableSetOf()) { it.username }
                val alreadyUsedCodes = usedUsernames.count { username ->
                    username.startsWith(cleanPrefix) && username.endsWith(cleanSuffix) &&
                        username.length == cleanPrefix.length + coreLength + cleanSuffix.length &&
                        username.substring(
                            cleanPrefix.length,
                            username.length - cleanSuffix.length.coerceAtMost(username.length)
                        ).all { it in allowedChars }
                }
                if (!sequential && !CredentialStrength.hasEnoughUmCombinations(
                        poolSize = allowedChars.length,
                        coreLength = coreLength,
                        alreadyUsed = alreadyUsedCodes,
                        count = requestedCount
                    )
                ) {
                    isGenerating = false
                    AppFeedback.info(
                        "عدد التركيبات المتاحة لا يكفي لإنشاء $requestedCount اسمًا فريدًا. زد طول الاسم أو غيّر نمطه.",
                        long = true
                    )
                    return@launch
                }

                // Build exactly the requested number of unique usernames.
                // Sequential names skip numbers already on the router, so
                // the actual end can pass the nominal typed end; nothing
                // already sold is ever recreated.
                val uniqueUsernames = usedUsernames
                // One password builder for the generation loop and for
                // sequential-extension replacements in the repository,
                // so a replacement card follows the operator's scheme.
                fun passwordForName(uname: String): String = when (cardType) {
                    CredentialStrength.UM_CARD_TYPE_EMPTY -> ""
                    CredentialStrength.UM_CARD_TYPE_SAME_AS_USERNAME -> uname
                    fixedPasswordCardType -> fixedPassword
                    customPasswordCardType -> generateRandomFromPool(
                        frozenPasswordPool,
                        customPasswordLength
                    )
                    CredentialStrength.UM_CARD_TYPE_FOUR_DIGIT ->
                        // SecureRandom digits; leading zeros kept.
                        generateRandomFromPool(
                            CredentialStrength.umPasswordPool(cardType, excluded),
                            CredentialStrength.FOUR_DIGIT_PASSWORD_LENGTH
                        )
                    CredentialStrength.UM_CARD_TYPE_COMBINED ->
                        generateRandomAlphaNumeric(CredentialStrength.COMBINED_PASSWORD_LENGTH, excluded)
                    else ->
                        generateRandomAlphaNumeric(CredentialStrength.SEPARATE_PASSWORD_LENGTH, excluded)
                }
                val generatedUsers = ArrayList<UserManagerUser>(requestedCount)
                var attempts = 0
                val maxAttempts = requestedCount * 100 + usedUsernames.size
                var nextSequence = seqStart
                while (generatedUsers.size < requestedCount && attempts < maxAttempts) {
                    attempts++
                    val uname = if (sequential) {
                        "$cleanPrefix${nextSequence++}$cleanSuffix"
                    } else {
                        generateCardCode(
                            prefix = cleanPrefix,
                            suffix = cleanSuffix,
                            length = nameLength,
                            pattern = namePattern,
                            excludedChars = excluded
                        )
                    }
                    if (!uniqueUsernames.add(uname)) continue
                    val pwd = passwordForName(uname)
                    generatedUsers.add(
                        UserManagerUser(
                            username = uname,
                            password = pwd,
                            profile = profileName,
                            active = true,
                            uptimeUsed = "0s",
                            downloadLimit = "unlimited",
                            comment = comment
                        )
                    )
                }
                if (generatedUsers.size != requestedCount) {
                    isGenerating = false
                    AppFeedback.error("تعذر إنشاء $requestedCount اسمًا فريدًا؛ زد طول الاسم أو غيّر نمطه.")
                    return@launch
                }
                // Sequential extension over numbers already on the
                // router (unused cards): name how many were skipped
                // and the actual range delivered, so the operator
                // knows the end moved past the nominal typed end.
                fun sequenceNoteFor(created: List<UserManagerUser>): String {
                    if (!sequential || created.size != requestedCount) return ""
                    val numbers = created.mapNotNull { user ->
                        user.username.removePrefix(cleanPrefix)
                            .removeSuffix(cleanSuffix).toLongOrNull()
                    }
                    if (numbers.size != created.size) return ""
                    val skipped = ((numbers.max() - seqStart + 1) -
                        created.size).coerceAtLeast(0L)
                    return if (skipped > 0) {
                        " تُخطّي $skipped رقم موجود على الراوتر (كروت لم تُستخدم) " +
                            "ومُدّ التسلسل لتعويضه؛ النطاق الفعلي " +
                            "${created.first().username} إلى ${created.last().username}."
                    } else {
                        ""
                    }
                }

                val batchCode = "BATCH-${UUID.randomUUID()}"
                val snapshot = BatchSubmissionSnapshot(
                    profileName = profileName,
                    pricePerCard = freshPrice,
                    prefix = cleanPrefix,
                    posName = posName,
                    showPosOnCard = showPos,
                    templateName = templateName,
                    users = generatedUsers.toList(),
                    registration = registration,
                    existingBatchId = existingId,
                    note = note
                )

                // Send to router via ViewModel
                viewModel.batchAddUserManagerUsers(
                    users = snapshot.users,
                    batchName = batchCode,
                    extensionSpec = if (sequential) {
                        SequentialExtensionSpec(
                            prefix = cleanPrefix,
                            suffix = cleanSuffix,
                            nextCandidate = nextSequence,
                            passwordFor = ::passwordForName
                        )
                    } else {
                        null
                    },
                    onSuccess = { created ->
                        val newRecord = recordForRegistration(
                            created, snapshot, batchCode,
                            SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US)
                                .format(Date())
                        )
                        onInsertBatch(newRecord)
                        isGenerating = false
                        partialNotification = null
                        successNotification =
                            "تم توليد وإضافة ${created.size} كرت بنجاح في راوتر المايكروتيك!" +
                                sequenceNoteFor(created) +
                                if (snapshot.registration ==
                                    CardCreationOptions.BatchRegistration.EXISTING
                                ) {
                                    " وسُجّلت في الدفعة الموجودة ${newRecord.batchId}."
                                } else {
                                    ""
                                }
                        previewBatchForPrint = newRecord
                        previewBatchUsers = created
                        previewBatchTemplateName = snapshot.templateName
                        previewBatchShowPosOnCard = snapshot.showPosOnCard
                        previewBatchPosName = snapshot.posName
                    },
                    onError = { err, created ->
                        isGenerating = false
                        // Partial failure: the accepted cards get the same
                        // immediate preview as a full success, and the
                        // banner names the failed cards with their reasons
                        // (the repository error already lists them).
                        if (created.isNotEmpty()) {
                            val partialRecord = recordForRegistration(
                                created, snapshot, batchCode,
                                SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US)
                                    .format(Date())
                            )
                            onInsertBatch(partialRecord)
                            previewBatchForPrint = partialRecord
                            previewBatchUsers = created
                            previewBatchTemplateName = snapshot.templateName
                            previewBatchShowPosOnCard = snapshot.showPosOnCard
                            previewBatchPosName = snapshot.posName
                        } else {
                            previewBatchForPrint = null
                            previewBatchUsers = emptyList()
                        }
                        successNotification = null
                        partialNotification =
                            "اكتملت الدفعة جزئياً: جاهز للطباعة ${created.size} من ${snapshot.users.size}. $err"
                        AppFeedback.error("خطأ في التوليد: $err", long = true)
                    }
                )
              }
            },
            onError = { err ->
                isGenerating = false
                AppFeedback.error(
                    "فشلت مزامنة مستخدمي User Manager قبل التوليد؛ لم تُولَّد أسماء " +
                        "على بيانات قديمة ولم يُنشأ أي كرت. $err",
                    long = true
                )
            }
        )
    }

    fun startImportBatch(confirmedRisks: Boolean) {
        if (controlsLocked) return
        if (selectedProfileName.isBlank() ||
            userManagerProfiles.none { it.name == selectedProfileName }
        ) {
            AppFeedback.info("يرجى اختيار باقة User Manager موجودة أولاً", long = true)
            return
        }

        val parsed = parseImportedBatchUsersDetailed(importRawText)
        if (parsed.users.isEmpty()) {
            AppFeedback.info("يرجى إدخال بيانات الكروت أولاً")
            return
        }
        if (parsed.users.size > 5000) {
            AppFeedback.info("الحد الأقصى 5000 كرت في الدفعة الواحدة؛ قسّم الاستيراد على دفعات", long = true)
            return
        }
        if (parsed.invalidLines.isNotEmpty()) {
            AppFeedback.error(
                "أسطر غير صالحة لن تُستورد: " +
                    parsed.invalidLines.take(10).joinToString("؛ ") +
                    if (parsed.invalidLines.size > 10) {
                        "؛ و${parsed.invalidLines.size - 10} سطراً آخر"
                    } else {
                        ""
                    } +
                    ". صحّح النص ثم أعد المحاولة؛ لم يُنشأ أي كرت.",
                long = true
            )
            return
        }
        if (parsed.duplicateUsernames.isNotEmpty()) {
            AppFeedback.error(
                "أسماء مكررة داخل النص: " +
                    parsed.duplicateUsernames.take(10).joinToString("، ") +
                    "؛ لم يُنشأ أي كرت حتى لا يُطبع اعتماد مرتين.",
                long = true
            )
            return
        }

        registrationError()?.let {
            AppFeedback.info(it, long = true)
            return
        }
        // Freeze every input the sync continuation will use.
        val profileName = selectedProfileName
        val posName = selectedPos
        val showPos = showPosOnCard
        val templateName = linkedTemplateName
        val comment = submissionComment()
        val users = parsed.users.map { (u, p) ->
            UserManagerUser(
                username = u,
                password = p,
                profile = profileName,
                active = true,
                uptimeUsed = "0s",
                downloadLimit = "unlimited",
                comment = comment
            )
        }

        if (!confirmedRisks) {
            val risks = mutableListOf<String>()
            // A bare username line is NEVER silently user=password: it
            // imports as an intentionally EMPTY password, named here.
            if (parsed.bareUsernames.isNotEmpty()) {
                risks += "${parsed.bareUsernames.size} سطراً بلا كلمة مرور " +
                    "(${parsed.bareUsernames.take(5).joinToString("، ")}): " +
                    "ستُنشأ كروتها بكلمة مرور فارغة وتُطبع مع " +
                    "«${CredentialStrength.EMPTY_PASSWORD_DISPLAY}»، لا بكلمة " +
                    "تساوي الاسم. إن أردت كلمة لكل كرت اكتبها بعد فاصلة."
            }
            val emptyCount = users.count { it.password.isEmpty() }
            if (emptyCount > parsed.bareUsernames.size) {
                risks += "يوجد ${emptyCount - parsed.bareUsernames.size} كرتاً " +
                    "مستورداً بكلمة مرور فارغة صريحة (0 بت): اسم المستخدم " +
                    "وحده هو السر، ومن يعرفه يدخل بلا كلمة مرور."
            }
            val sameCount = users.count {
                it.password.isNotEmpty() && it.password == it.username
            }
            if (sameCount > 0) {
                risks += "$sameCount كرتاً كلمة مروره تساوي اسم المستخدم " +
                    "المطبوع، فلا تضيف أي حماية فوق الاسم."
            }
            val shortCount = users.count {
                it.password.isNotEmpty() && it.password != it.username &&
                    it.password.length < 6
            }
            if (shortCount > 0) {
                risks += "$shortCount كرتاً كلمة مروره أقصر من 6 أحرف" +
                    " (منها أرقام من 4 خانات ~13.3 بت): قابلة للتخمين " +
                    "بمحاولات متكررة لمن يعرف اسم الكرت."
            }
            if (CredentialStrength.requiresTemplateConfirmation(templateName)) {
                risks += "الباقة \"$profileName\" غير مرتبطة بقالب طباعة: ستُستورد الكروت إلى الراوتر بلا قالب، ولن تُطبع هذه الدفعة إلا بعد ربط قالب بباقة الدفعة نفسها (لن يُستخدم قالب باقة أخرى ولا قالب افتراضي صامت)."
            }
            if (risks.isNotEmpty()) {
                pendingRiskMessage = risks.joinToString("\n\n")
                pendingRiskAction = "import"
                return
            }
        }

        // Fresh sync before writing: profile existence, price and name
        // collisions all come from the router now, not a stale list. A
        // failed sync or a collision stops the import with named cards.
        isImporting = true
        viewModel.syncVoucherCards(
            useUserManager = true,
            onComplete = {
                val freshProfile = viewModel.userManagerProfiles.value
                    .firstOrNull { it.name == profileName }
                if (freshProfile == null) {
                    isImporting = false
                    AppFeedback.error(
                        "الباقة \"$profileName\" لم تعد موجودة بعد المزامنة؛ لم يُستورد أي كرت.",
                        long = true
                    )
                    return@syncVoucherCards
                }
                val existingNames = viewModel.userManagerUsers.value
                    .map { it.username }.toSet()
                val colliding = users.filter { it.username in existingNames }
                if (colliding.isNotEmpty()) {
                    isImporting = false
                    AppFeedback.error(
                        "أسماء موجودة أصلاً على الراوتر عند المزامنة الطازجة: " +
                            colliding.take(10).joinToString("، ") { it.username } +
                            if (colliding.size > 10) {
                                "؛ و${colliding.size - 10} كرتاً آخر"
                            } else {
                                ""
                            } +
                            ". لم يُستورد أي كرت؛ احذف المتصادمة من النص أو من الراوتر ثم أعد المحاولة.",
                        long = true
                    )
                    return@syncVoucherCards
                }
                val batchId = "IMPORT-${UUID.randomUUID()}"
                val snapshot = BatchSubmissionSnapshot(
                    profileName = profileName,
                    pricePerCard = freshProfile.price,
                    prefix = "IMP",
                    posName = posName,
                    showPosOnCard = showPos,
                    templateName = templateName,
                    users = users.toList(),
                    registration = batchRegistration,
                    existingBatchId = existingBatchId,
                    note = batchNoteInput
                )
                viewModel.batchAddUserManagerUsers(
                    users = snapshot.users,
                    batchName = batchId,
                    onSuccess = { created ->
                        val record = recordForRegistration(
                            created, snapshot, batchId,
                            SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US)
                                .format(Date())
                        )
                        onInsertBatch(record)
                        importRawText = ""
                        selectedTopTab = 0
                        partialNotification = null
                        successNotification = "تم استيراد ${created.size} كرت وإضافتها للراوتر بنجاح!"
                        previewBatchForPrint = record
                        previewBatchUsers = created
                        previewBatchTemplateName = snapshot.templateName
                        previewBatchShowPosOnCard = snapshot.showPosOnCard
                        previewBatchPosName = snapshot.posName
                        isImporting = false
                    },
                    onError = { err, created ->
                        isImporting = false
                        // Partial failure gets the same immediate preview/banner
                        // treatment as creation (accepted cards + named failures).
                        if (created.isNotEmpty()) {
                            val partialRecord = recordForRegistration(
                                created, snapshot, batchId,
                                SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US)
                                    .format(Date())
                            )
                            onInsertBatch(partialRecord)
                            previewBatchForPrint = partialRecord
                            previewBatchUsers = created
                            previewBatchTemplateName = snapshot.templateName
                            previewBatchShowPosOnCard = snapshot.showPosOnCard
                            previewBatchPosName = snapshot.posName
                        } else {
                            previewBatchForPrint = null
                            previewBatchUsers = emptyList()
                        }
                        selectedTopTab = 0
                        successNotification = null
                        partialNotification =
                            "اكتمل الاستيراد جزئياً: جاهز للطباعة ${created.size} من ${snapshot.users.size}. $err"
                        AppFeedback.error("خطأ أثناء الاستيراد: $err", long = true)
                    }
                )
            },
            onError = { err ->
                isImporting = false
                AppFeedback.error(
                    "فشلت مزامنة User Manager قبل الاستيراد؛ لم يُستورد أي كرت " +
                        "على بيانات قديمة. $err",
                    long = true
                )
            }
        )
    }

    /**
     * True when print/export must stop for an explicit stale-credential
     * verification: the batch record is marked stale, or its frozen cards
     * drifted from the live router list. Confirming once per batch lets
     * the next click proceed with live-reconciled credentials.
     */
    fun credentialGate(batch: GeneratedBatchRecord): Boolean {
        if (!batch.cardsLoaded) {
            // Drift cannot be judged without the frozen cards: load
            // them first, then the next press runs the real gate.
            loadBatchCards(batch.batchId)
            AppFeedback.info(
                "جارٍ تحميل كروت الدفعة ${batch.batchId} لفحص الانحراف؛ اضغط مجدداً بعد لحظة",
                long = true,
            )
            return true
        }
        val drift = batch.batchDrift(liveCardsByName)
        if (!batch.credentialsStale && !drift.hasDrift) return false
        if (credentialWarningConfirmedId == batch.batchId) return false
        pendingCredentialWarningBatch = batch
        return true
    }

    /**
     * PDF of the newest created cards, with the template and point of sale
     * frozen at submission. Same stale/reprint gates as print.
     */
    fun exportNewestBatchPdf() {
        val batch = previewBatchForPrint ?: return
        if (previewBatchUsers.isEmpty()) return
        if (credentialGate(batch)) return
        if (batch.printedAtEpochMs > 0 && reprintConfirmedId != batch.batchId) {
            pendingReprintBatch = batch
            return
        }
        val batchTemplateName = CredentialStrength.resolveBatchPrintTemplate(
            frozenTemplateName = previewBatchTemplateName,
            batchProfileTemplateName =
                sharedPrefs.getString("${batch.profileName}_template", "")
        )
        val printDesign = savedDesigns.firstOrNull { it.name == batchTemplateName }
        if (batchTemplateName.isEmpty() || printDesign == null) {
            AppFeedback.warning(
                "دفعة الباقة \"${batch.profileName}\" بلا قالب طباعة مرتبط؛ " +
                    "اربط قالباً بهذه الباقة أولاً ثم صدّر PDF.",
                long = true
            )
            return
        }
        CardPrintAndExportHelper.saveDesignAsTemplate(context, printDesign)
        val templateCfg =
            CardPrintAndExportHelper.loadTemplateConfig(context, batchTemplateName)
        val posText = CardCreationOptions.posDisplayName(
            previewBatchPosName, previewBatchShowPosOnCard
        )
        CardPrintAndExportHelper.saveBatchAsPdf(
            context = context,
            batch = batch,
            users = previewBatchUsers,
            config = templateCfg.copy(
                posConfig = templateCfg.posConfig.copy(
                    visible = posText != null,
                    titleText = posText ?: templateCfg.posConfig.titleText
                )
            ),
            onComplete = {}
        )
    }


    // Searchable option dropdown with an optional add button, shared by the
    // package / router / point-of-sale / existing-batch selectors.
    @Composable
    fun OptionDropdown(
        label: String,
        value: String,
        options: List<String>,
        onSelect: (String) -> Unit,
        onAdd: (() -> Unit)? = null,
        addDescription: String = "",
        showSearch: Boolean = true,
    ) {
        var expanded by remember { mutableStateOf(false) }
        var query by remember { mutableStateOf("") }
        val filtered = CardCreationOptions.filterByQuery(options, query)
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(
                text = label,
                fontFamily = CairoFontFamily,
                fontSize = 12.sp,
                color = colors.textSecondary,
                fontWeight = FontWeight.Medium
            )
            if (showSearch) OutlinedTextField(
                value = query,
                onValueChange = { query = it.capped(FieldLimits.SEARCH) },
                enabled = !controlsLocked,
                singleLine = true,
                placeholder = {
                    Text("ابحث…", fontFamily = CairoFontFamily, fontSize = 12.sp)
                },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null)
                },
                modifier = Modifier.semantics { contentDescription = "ابحث" }.fillMaxWidth(),
                shape = RoundedCornerShape(Radii.sm)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(Radii.sm),
                        color = netCraftColors().cardBg,
                        border = BorderStroke(1.dp, colors.borderStrong),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable(enabled = !controlsLocked, role = androidx.compose.ui.semantics.Role.Button) { expanded = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = Spacing.md),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = value.ifBlank { "—" },
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Filled.UnfoldMore,
                                contentDescription = null,
                                tint = colors.textMuted
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = expanded && !controlsLocked,
                        onDismissRequest = { expanded = false }
                    ) {
                        if (filtered.isEmpty()) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "لا نتائج مطابقة للبحث",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 12.sp
                                    )
                                },
                                enabled = false,
                                onClick = {}
                            )
                        } else {
                            filtered.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(option, fontFamily = CairoFontFamily)
                                    },
                                    onClick = {
                                        onSelect(option)
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                if (onAdd != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = netCraftColors().cardBg,
                        border = BorderStroke(1.dp, colors.primary),
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(enabled = !controlsLocked, role = androidx.compose.ui.semantics.Role.Button) { onAdd() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = addDescription,
                                tint = colors.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Batch registration section: new record or join an existing batch,
    // plus the operator note. Used by both tabs so create and import
    // register identically; PDF export lives on the success banner and
    // the recent-batches table.
    @Composable
    fun RegistrationSection() {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = colors.cardBg, contentColor = colors.textPrimary),
            border = BorderStroke(1.dp, colors.cardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AppRegistration,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "تسجيل الدفعة",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colors.textPrimary
                    )
                }
                HorizontalDivider(color = colors.surfaceSubtle)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = batchRegistration ==
                            CardCreationOptions.BatchRegistration.NEW,
                        onClick = {
                            batchRegistration =
                                CardCreationOptions.BatchRegistration.NEW
                        },
                        enabled = !controlsLocked
                    )
                    Text(
                        "دفعة جديدة",
                        fontFamily = CairoFontFamily,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.width(Spacing.md))
                    RadioButton(
                        selected = batchRegistration ==
                            CardCreationOptions.BatchRegistration.EXISTING,
                        onClick = {
                            batchRegistration =
                                CardCreationOptions.BatchRegistration.EXISTING
                        },
                        enabled = !controlsLocked
                    )
                    Text(
                        "إضافة إلى دفعة موجودة",
                        fontFamily = CairoFontFamily,
                        fontSize = 13.sp
                    )
                }
                if (batchRegistration ==
                    CardCreationOptions.BatchRegistration.EXISTING
                ) {
                    val existingOptions = batchRecords.map { batch ->
                        "${batch.batchId} • ${batch.profileName} • " +
                            "${batch.count} كرت • ${batch.date}"
                    }
                    val selectedLabel = batchRecords
                        .firstOrNull { it.batchId == existingBatchId }
                        ?.let { batch ->
                            "${batch.batchId} • ${batch.profileName} • " +
                                "${batch.count} كرت • ${batch.date}"
                        }.orEmpty()
                    if (batchRecords.isEmpty()) {
                        Text(
                            "لا دفعات مسجلة على هذا الراوتر بعد؛ سجّل دفعة جديدة أولاً.",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = colors.textMuted
                        )
                    } else {
                        OptionDropdown(
                            label = "الدفعة الموجودة (يُختار معها باقة الدفعة نفسها)",
                            value = selectedLabel,
                            options = existingOptions,
                            onSelect = { label ->
                                val batch = batchRecords.firstOrNull {
                                    label.startsWith(it.batchId + " •")
                                }
                                if (batch != null) {
                                    existingBatchId = batch.batchId
                                    selectedProfileName = batch.profileName
                                    selectedBatchId = batch.batchId
                                }
                            }
                        )
                    }
                }
                OutlinedTextField(
                    value = batchNoteInput,
                    onValueChange = {
                        batchNoteInput = it.take(
                            CardCreationOptions.MAX_NOTE_LENGTH
                        )
                    },
                    enabled = !controlsLocked,
                    singleLine = true,
                    label = { Text("ملاحظة الدفعة (اختيارية)", fontFamily = CairoFontFamily) },
                    supportingText = {
                        Text(
                            "تُحفظ مع التسجيل ونقطة البيع في تعليق كل كرت على " +
                                "الراوتر وفي سجل الدفعة المحلي",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Radii.sm)
                )
                Text(
                    "بعد الإنشاء أو الاستيراد يمكنك تصدير PDF من إشعار النجاح " +
                        "أو من جدول آخر الدفعات.",
                    fontFamily = CairoFontFamily,
                    fontSize = 11.sp,
                    color = colors.textMuted
                )
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Dialog(
            onDismissRequest = { if (!controlsLocked) onDismiss() },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.cardBgAlt),
                color = colors.cardBgAlt
            ) {
                Scaffold(
                    topBar = {
                        // Top Luxury Header with NetCraft TK Branding
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(4.dp),
                            color = colors.cardBg
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Right: Back Button & Badge
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(Radii.sm),
                                            color = colors.cardBorder,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(RoundedCornerShape(Radii.sm))
                                                .clickable(enabled = !controlsLocked, role = androidx.compose.ui.semantics.Role.Button) { onDismiss() }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                    contentDescription = "الرجوع",
                                                    tint = colors.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }

                                        Text(
                                            text = "إضافة وتوليد كروت يوزرمانجر",
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = colors.primary
                                        )
                                    }

                                    // Left: System Brand Badge
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = colors.infoContainer
                                    ) {
                                        Text(
                                            text = "NetCraft",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = colors.accent,
                                            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                                        )
                                    }
                                }

                                // Top Tabs Bar: [إنشاء دفعة | استيراد دفعة] - Matching Screenshot
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(colors.cardBg)
                                        .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    // Tab 1: إنشاء دفعة
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clickable(enabled = !controlsLocked, role = androidx.compose.ui.semantics.Role.Button) { selectedTopTab = 0 }
                                            .padding(vertical = Spacing.sm)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.AddCard,
                                                contentDescription = null,
                                                tint = if (selectedTopTab == 0) colors.primary else colors.textMuted,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = "إنشاء دفعة",
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = if (selectedTopTab == 0) colors.primary else colors.textMuted
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(3.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(
                                                    if (selectedTopTab == 0) colors.primary else Color.Transparent
                                                )
                                        )
                                    }

                                    // Tab 2: استيراد دفعة
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clickable(enabled = !controlsLocked, role = androidx.compose.ui.semantics.Role.Button) { selectedTopTab = 1 }
                                            .padding(vertical = Spacing.sm)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.UploadFile,
                                                contentDescription = null,
                                                tint = if (selectedTopTab == 1) colors.primary else colors.textMuted,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = "استيراد دفعة",
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = if (selectedTopTab == 1) colors.primary else colors.textMuted
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(3.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(
                                                    if (selectedTopTab == 1) colors.primary else Color.Transparent
                                                )
                                        )
                                    }
                                }
                                HorizontalDivider(color = colors.cardBorder, thickness = 1.dp)
                            }
                        }
                    },
                    containerColor = colors.surfaceSubtle
                ) { innerPadding ->
                    if (selectedTopTab == 0) {
                        // --- TAB 1: إنشاء دفعة (Create Batch UI strictly matching Screenshots) ---
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .padding(horizontal = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item {
                                Spacer(modifier = Modifier.height(6.dp))
                            }

                            // Success Notification Banner
                            if (successNotification != null) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.successContainer,
                                        border = BorderStroke(1.dp, Color(0xFF86EFAC)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(Spacing.md),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = null,
                                                    tint = colors.success,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Text(
                                                    text = successNotification.orEmpty(),
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = colors.onSuccessContainer
                                                )
                                            }
                                            if (previewBatchForPrint != null && previewBatchUsers.isNotEmpty()) {
                                                TextButton(
                                                    onClick = { showInAppPrintPreview = true },
                                                    enabled = !controlsLocked,
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                ) {
                                                    Icon(Icons.Filled.Print, contentDescription = null, tint = colors.onSuccessContainer)
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("معاينة وطباعة", fontFamily = CairoFontFamily, color = colors.onSuccessContainer)
                                                }
                                                TextButton(
                                                    onClick = { exportNewestBatchPdf() },
                                                    enabled = !controlsLocked,
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                ) {
                                                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = colors.onSuccessContainer)
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("تصدير PDF", fontFamily = CairoFontFamily, color = colors.onSuccessContainer)
                                                }
                                            }
                                            IconButton(
                                                onClick = { successNotification = null },
                                                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                            ) {
                                                Icon(Icons.Filled.Close, contentDescription = "إغلاق إشعار النجاح", tint = colors.onSuccessContainer, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            // Partial-failure banner: accepted cards are
                            // previewable now; failed names/reasons listed.
                            if (partialNotification != null) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.warningContainer,
                                        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(Spacing.md),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.WarningAmber,
                                                    contentDescription = null,
                                                    tint = colors.warning,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Text(
                                                    text = partialNotification.orEmpty(),
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = colors.onWarningContainer
                                                )
                                            }
                                            if (previewBatchForPrint != null && previewBatchUsers.isNotEmpty()) {
                                                TextButton(
                                                    onClick = { showInAppPrintPreview = true },
                                                    enabled = !controlsLocked,
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                ) {
                                                    Icon(Icons.Filled.Print, contentDescription = null, tint = colors.onWarningContainer)
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("معاينة وطباعة", fontFamily = CairoFontFamily, color = colors.onWarningContainer)
                                                }
                                                TextButton(
                                                    onClick = { exportNewestBatchPdf() },
                                                    enabled = !controlsLocked,
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                ) {
                                                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = colors.onWarningContainer)
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("تصدير PDF", fontFamily = CairoFontFamily, color = colors.onWarningContainer)
                                                }
                                            }
                                            IconButton(
                                                onClick = { partialNotification = null },
                                                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                            ) {
                                                Icon(Icons.Filled.Close, contentDescription = "إغلاق إشعار الفشل الجزئي", tint = colors.onWarningContainer, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            // 1. خيارات الباقة Container Card (Matching Screenshot 1)
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = colors.cardBg, contentColor = colors.textPrimary),
                                    border = BorderStroke(1.dp, colors.cardBorder),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(Spacing.md)
                                    ) {
                                        // Card Header: خيارات الباقة
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Tune,
                                                    contentDescription = null,
                                                    tint = colors.accent,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = "خيارات الباقة والراوتر",
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = colors.textPrimary
                                                )
                                            }
                                        }

                                        HorizontalDivider(color = colors.surfaceSubtle)

                                        // Searchable package + router options: one
                                        // field filters both lists below.
                                        OutlinedTextField(
                                            value = optionsSearchQuery,
                                            onValueChange = { optionsSearchQuery = it.capped(FieldLimits.SEARCH) },
                                            enabled = !controlsLocked,
                                            singleLine = true,
                                            placeholder = {
                                                Text(
                                                    "ابحث في الباقات والراوترات…",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 12.sp
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Filled.Search,
                                                    contentDescription = null
                                                )
                                            },
                                            modifier = Modifier.semantics { contentDescription = "ابحث في الباقات والراوترات" }.fillMaxWidth(),
                                            shape = RoundedCornerShape(Radii.sm)
                                        )

                                        Text(
                                            text = "الراوتر الحالي: " + (
                                                currentConnection?.let {
                                                    "${it.name} (${it.host}:${it.port})"
                                                } ?: "غير متصل"
                                            ) + if (isConnectingRouter) {
                                                " — جارٍ الاتصال…"
                                            } else {
                                                ""
                                            },
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = colors.textSecondary,
                                            fontWeight = FontWeight.Medium
                                        )
                                        if (routerConnectionError != null) {
                                            Text(
                                                text = routerConnectionError.orEmpty(),
                                                fontFamily = CairoFontFamily,
                                                fontSize = 11.sp,
                                                color = colors.error
                                            )
                                        }
                                        OptionDropdown(
                                            label = "تبديل الراوتر (راوترات محفوظة)",
                                            value = currentConnection?.let {
                                                "${it.name} (${it.host}:${it.port})"
                                            }.orEmpty(),
                                            options = CardCreationOptions.filterByQuery(
                                                savedConnections.map {
                                                    "${it.name} (${it.host}:${it.port})"
                                                },
                                                optionsSearchQuery
                                            ),
                                            onSelect = { label ->
                                                val target = savedConnections
                                                    .firstOrNull {
                                                        "${it.name} (${it.host}:${it.port})" == label
                                                    }
                                                if (target != null &&
                                                    target.host != currentConnection?.host
                                                ) {
                                                    pendingRouterSwitch = target
                                                }
                                            },
                                            onAdd = { showAddRouterDialog = true },
                                            addDescription = "إضافة راوتر",
                                            showSearch = false
                                        )


                                        // باقات اليوزارمنجر (Selector with EQ Icon & '+' button)
                                        Text(
                                            text = "باقات اليوزارمنجر",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = colors.textSecondary,
                                            fontWeight = FontWeight.Medium
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                        ) {
                                            // EQ Icon Box
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = colors.surfaceSubtle,
                                                modifier = Modifier.size(44.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Equalizer,
                                                        contentDescription = null,
                                                        tint = colors.primary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }

                                            // Dropdown Button
                                            Box(modifier = Modifier.weight(1f)) {
                                                Surface(
                                                    shape = RoundedCornerShape(Radii.sm),
                                                    color = netCraftColors().cardBg,
                                                    border = BorderStroke(1.dp, colors.borderStrong),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(48.dp)
                                                        .clickable(enabled = !controlsLocked, role = androidx.compose.ui.semantics.Role.Button) { profileDropdownExpanded = true }
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .padding(horizontal = Spacing.md),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = selectedProfileName,
                                                            fontFamily = CairoFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 13.sp,
                                                            color = colors.textPrimary
                                                        )
                                                        Icon(
                                                            imageVector = Icons.Filled.UnfoldMore,
                                                            contentDescription = null,
                                                            tint = colors.textMuted
                                                        )
                                                    }
                                                }

                                                DropdownMenu(
                                                    expanded = profileDropdownExpanded && !controlsLocked,
                                                    onDismissRequest = { profileDropdownExpanded = false }
                                                ) {
                                                    if (userManagerProfiles.isEmpty()) {
                                                        DropdownMenuItem(
                                                            text = { Text("لا توجد باقات على الراوتر — أنشئ باقة في User Manager", fontFamily = CairoFontFamily, fontSize = 12.sp) },
                                                            enabled = false,
                                                            onClick = {}
                                                        )
                                                    } else {
                                                        val visibleProfiles =
                                                            userManagerProfiles.filter { prof ->
                                                                CardCreationOptions
                                                                    .filterByQuery(
                                                                        listOf(prof.name),
                                                                        optionsSearchQuery
                                                                    ).isNotEmpty()
                                                            }
                                                        if (visibleProfiles.isEmpty()) {
                                                            DropdownMenuItem(
                                                                text = { Text("لا باقة مطابقة للبحث", fontFamily = CairoFontFamily, fontSize = 12.sp) },
                                                                enabled = false,
                                                                onClick = {}
                                                            )
                                                        }
                                                        visibleProfiles.forEach { prof ->
                                                            DropdownMenuItem(
                                                                text = { Text(prof.name, fontFamily = CairoFontFamily) },
                                                                onClick = {
                                                                    selectedProfileName = prof.name
                                                                    profileDropdownExpanded = false
                                                                }
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            // Add New Profile '+' Button
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = netCraftColors().cardBg,
                                                border = BorderStroke(1.dp, colors.primary),
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clickable(enabled = !controlsLocked, role = androidx.compose.ui.semantics.Role.Button) { showAddProfileDialog = true }
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Add,
                                                        contentDescription = "إضافة باقة",
                                                        tint = colors.primary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }

                                        // قالب الطباعة Field
                                        Text(
                                            text = "قالب الطباعة",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = colors.textSecondary,
                                            fontWeight = FontWeight.Medium
                                        )

                                        Surface(
                                            shape = RoundedCornerShape(Radii.sm),
                                            color = colors.surfaceSubtle,
                                            border = BorderStroke(1.dp, colors.cardBorder),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .clickable(enabled = !controlsLocked, role = androidx.compose.ui.semantics.Role.Button) { showLinkTemplateDialog = true }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = Spacing.md),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = linkedTemplateName.ifEmpty { "-" },
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (linkedTemplateName.isNotEmpty()) colors.primary else colors.textMuted
                                                )
                                                Text(
                                                    text = "تغيير القالب",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 11.sp,
                                                    color = colors.accent,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        // نقطة البيع (POS Selector)
                                        OutlinedTextField(
                                            value = posSearchQuery,
                                            onValueChange = { posSearchQuery = it.capped(FieldLimits.SEARCH) },
                                            enabled = !controlsLocked,
                                            singleLine = true,
                                            placeholder = {
                                                Text(
                                                    "ابحث في نقاط البيع…",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 12.sp
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Filled.Search,
                                                    contentDescription = null
                                                )
                                            },
                                            modifier = Modifier.semantics { contentDescription = "ابحث في نقاط البيع" }.fillMaxWidth(),
                                            shape = RoundedCornerShape(Radii.sm)
                                        )
                                        Text(
                                            text = "نقطة البيع",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = colors.textSecondary,
                                            fontWeight = FontWeight.Medium
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                        ) {
                                            // Store Icon Box
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = colors.surfaceSubtle,
                                                modifier = Modifier.size(44.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Storefront,
                                                        contentDescription = null,
                                                        tint = colors.primary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }

                                            // Dropdown Button
                                            Box(modifier = Modifier.weight(1f)) {
                                                Surface(
                                                    shape = RoundedCornerShape(Radii.sm),
                                                    color = netCraftColors().cardBg,
                                                    border = BorderStroke(1.dp, colors.borderStrong),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(48.dp)
                                                        .clickable(enabled = !controlsLocked, role = androidx.compose.ui.semantics.Role.Button) { posDropdownExpanded = true }
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .padding(horizontal = Spacing.md),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = selectedPos,
                                                            fontFamily = CairoFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 13.sp,
                                                            color = colors.textPrimary
                                                        )
                                                        Icon(
                                                            imageVector = Icons.Filled.UnfoldMore,
                                                            contentDescription = null,
                                                            tint = colors.textMuted
                                                        )
                                                    }
                                                }

                                                DropdownMenu(
                                                    expanded = posDropdownExpanded && !controlsLocked,
                                                    onDismissRequest = { posDropdownExpanded = false }
                                                ) {
                                                    CardCreationOptions.filterByQuery(
                                                        posList, posSearchQuery
                                                    ).forEach { pos ->
                                                        DropdownMenuItem(
                                                            text = { Text(pos, fontFamily = CairoFontFamily) },
                                                            onClick = {
                                                                selectedPos = pos
                                                                posDropdownExpanded = false
                                                            }
                                                        )
                                                    }
                                                }
                                            }

                                            // Add New POS '+' Button
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = netCraftColors().cardBg,
                                                border = BorderStroke(1.dp, colors.primary),
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clickable(enabled = !controlsLocked, role = androidx.compose.ui.semantics.Role.Button) { showAddPosDialog = true }
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Add,
                                                        contentDescription = "إضافة نقطة بيع",
                                                        tint = colors.primary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }

                                        // Checkbox: إظهار نقطة البيع على الكرت
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(enabled = !controlsLocked, role = androidx.compose.ui.semantics.Role.Button) { showPosOnCard = !showPosOnCard }
                                                .padding(vertical = Spacing.xs),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Text(
                                                text = "إظهار نقطة البيع على الكرت",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = colors.textSecondary
                                            )
                                            Spacer(modifier = Modifier.width(Spacing.sm))
                                            Checkbox(
                                                checked = showPosOnCard,
                                                enabled = !controlsLocked,
                                                onCheckedChange = { showPosOnCard = it },
                                                colors = CheckboxDefaults.colors(checkedColor = colors.primary)
                                            )
                                        }
                                    }
                                }
                            }

                            // 2. مواصفات الكرت والتوليد Container Card (Matching Screenshot 1 & 2)
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = colors.cardBg, contentColor = colors.textPrimary),
                                    border = BorderStroke(1.dp, colors.cardBorder),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(Spacing.md)
                                    ) {
                                        // صنف الكرت (Card Password Type)
                                        Text(
                                            text = "صنف الكرت",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = colors.textSecondary,
                                            fontWeight = FontWeight.Medium
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                        ) {
                                            // Password Key Icon Box
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = colors.surfaceSubtle,
                                                modifier = Modifier.size(44.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Password,
                                                        contentDescription = null,
                                                        tint = colors.primary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }

                                            // Dropdown Button
                                            Box(modifier = Modifier.weight(1f)) {
                                                Surface(
                                                    shape = RoundedCornerShape(Radii.sm),
                                                    color = netCraftColors().cardBg,
                                                    border = BorderStroke(1.dp, colors.borderStrong),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(48.dp)
                                                        .clickable(enabled = !controlsLocked, role = androidx.compose.ui.semantics.Role.Button) { cardTypeDropdownExpanded = true }
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .padding(horizontal = Spacing.md),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = selectedCardType,
                                                            fontFamily = CairoFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 13.sp,
                                                            color = colors.textPrimary
                                                        )
                                                        Icon(
                                                            imageVector = Icons.Filled.UnfoldMore,
                                                            contentDescription = null,
                                                            tint = colors.textMuted
                                                        )
                                                    }
                                                }

                                                DropdownMenu(
                                                    expanded = cardTypeDropdownExpanded && !controlsLocked,
                                                    onDismissRequest = { cardTypeDropdownExpanded = false }
                                                ) {
                                                    cardTypeOptions.forEach { type ->
                                                        DropdownMenuItem(
                                                            text = { Text(type, fontFamily = CairoFontFamily) },
                                                            onClick = {
                                                                selectedCardType = type
                                                                cardTypeDropdownExpanded = false
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }


                                        // Custom random password: length + charset/case.
                                        if (selectedCardType == customPasswordCardType) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Column(modifier = Modifier.weight(0.4f)) {
                                                    Text(
                                                        "طول كلمة السر",
                                                        fontFamily = CairoFontFamily,
                                                        fontSize = 12.sp,
                                                        color = colors.textSecondary,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                    Spacer(modifier = Modifier.height(Spacing.xs))
                                                    OutlinedTextField(
                                                        value = customPasswordLengthInput,
                                                        onValueChange = {
                                                            customPasswordLengthInput =
                                                                CardCreationOptions
                                                                    .normalizeDigits(it)
                                                                    .filter { ch -> ch.isDigit() }
                                                        },
                                                        enabled = !controlsLocked,
                                                        singleLine = true,
                                                        keyboardOptions = KeyboardOptions(
                                                            keyboardType = KeyboardType.Number
                                                        ),
                                                        modifier = Modifier.fillMaxWidth(),
                                                        shape = RoundedCornerShape(Radii.sm)
                                                    )
                                                }
                                                Column(modifier = Modifier.weight(0.6f)) {
                                                    OptionDropdown(
                                                        label = "مجموعة محارف كلمة السر",
                                                        value = customPasswordKind.labelAr,
                                                        options = CardCreationOptions
                                                            .CharSetKind.entries
                                                            .map { it.labelAr },
                                                        onSelect = { label ->
                                                            customPasswordKind =
                                                                CardCreationOptions
                                                                    .CharSetKind.entries
                                                                    .first { it.labelAr == label }
                                                        },
                                                        showSearch = false
                                                    )
                                                }
                                            }
                                        }

                                        // Fixed password: one secret for the batch,
                                        // explicitly weak, always confirmed.
                                        if (selectedCardType == fixedPasswordCardType) {
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                                            ) {
                                                SecretTextField(value = fixedPasswordInput, onValueChange = { fixedPasswordInput = it }, label = "كلمة السر الثابتة لكل الكروت", enabled = !controlsLocked, modifier = Modifier.fillMaxWidth())
                                                Text(
                                                    "تنبيه: كلمة ثابتة واحدة ضعيفة صراحة " +
                                                        "(0 بت إضافية)؛ من يعرفها يستطيع " +
                                                        "تجربتها على كل أسماء الدفعة، " +
                                                        "وسيُطلب تأكيد صريح قبل الإنشاء.",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 11.sp,
                                                    color = colors.onWarningContainer
                                                )
                                            }
                                        }

                                        // Naming mode: random core or sequential range.
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                "طريقة التسمية:",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 12.sp,
                                                color = colors.textSecondary,
                                                fontWeight = FontWeight.Medium
                                            )
                                            RadioButton(
                                                selected = !sequentialNaming,
                                                onClick = { sequentialNaming = false },
                                                enabled = !controlsLocked
                                            )
                                            Text(
                                                "عشوائية",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 13.sp
                                            )
                                            RadioButton(
                                                selected = sequentialNaming,
                                                onClick = {
                                                    sequentialNaming = true
                                                    syncSequenceEndFromCount()
                                                },
                                                enabled = !controlsLocked
                                            )
                                            Text(
                                                "تسلسلية",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 13.sp
                                            )
                                        }
                                        if (sequentialNaming) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                OutlinedTextField(
                                                    value = sequenceStartInput,
                                                    onValueChange = { onSequenceStartInput(it) },
                                                    enabled = !controlsLocked,
                                                    singleLine = true,
                                                    label = {
                                                        Text("رقم البداية", fontFamily = CairoFontFamily)
                                                    },
                                                    keyboardOptions = KeyboardOptions(
                                                        keyboardType = KeyboardType.Number
                                                    ),
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(Radii.sm)
                                                )
                                                OutlinedTextField(
                                                    value = sequenceEndInput,
                                                    onValueChange = { onSequenceEndInput(it) },
                                                    enabled = !controlsLocked,
                                                    singleLine = true,
                                                    label = {
                                                        Text("رقم النهاية", fontFamily = CairoFontFamily)
                                                    },
                                                    keyboardOptions = KeyboardOptions(
                                                        keyboardType = KeyboardType.Number
                                                    ),
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(Radii.sm)
                                                )
                                            }
                                            Text(
                                                "الاسم = بداية الكرت + الرقم + نهاية الكرت. " +
                                                    "الأرقام المشغولة على الراوتر تُتخطى، " +
                                                    "فقد تتجاوز النهاية الفعلية الرقم المدخل. " +
                                                    "الأسماء التسلسلية متوقعة (0 بت).",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 11.sp,
                                                color = colors.textMuted
                                            )
                                        }

                                        // نمط الاسم و عدد (Row with Name Pattern & Username Length)
                                        if (!sequentialNaming) Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            // نمط الاسم (Pattern Selector)
                                            Column(modifier = Modifier.weight(0.68f)) {
                                                Text(
                                                    text = "نمط الاسم",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 12.sp,
                                                    color = colors.textSecondary,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Spacer(modifier = Modifier.height(Spacing.xs))
                                                Box(modifier = Modifier.fillMaxWidth()) {
                                                    Surface(
                                                        shape = RoundedCornerShape(Radii.sm),
                                                        color = netCraftColors().cardBg,
                                                        border = BorderStroke(1.dp, colors.borderStrong),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(48.dp)
                                                            .clickable(enabled = !controlsLocked, role = androidx.compose.ui.semantics.Role.Button) { namePatternDropdownExpanded = true }
                                                    ) {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxSize()
                                                                .padding(horizontal = Spacing.md),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = selectedNamePattern,
                                                                fontFamily = CairoFontFamily,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 13.sp,
                                                                color = colors.textPrimary
                                                            )
                                                            Icon(
                                                                imageVector = Icons.Filled.ArrowDropDown,
                                                                contentDescription = null,
                                                                tint = colors.textMuted
                                                            )
                                                        }
                                                    }

                                                    DropdownMenu(
                                                        expanded = namePatternDropdownExpanded && !controlsLocked,
                                                        onDismissRequest = { namePatternDropdownExpanded = false }
                                                    ) {
                                                        namePatternOptions.forEach { pat ->
                                                            DropdownMenuItem(
                                                                text = { Text(pat, fontFamily = CairoFontFamily) },
                                                                onClick = {
                                                                    selectedNamePattern = pat
                                                                    namePatternDropdownExpanded = false
                                                                }
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            // عدد (Length)
                                            Column(modifier = Modifier.weight(0.32f)) {
                                                Text(
                                                    text = "عدد",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 12.sp,
                                                    color = colors.textSecondary,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Spacer(modifier = Modifier.height(Spacing.xs))
                                                OutlinedTextField(
                                                    value = nameLengthInput,
                                                    onValueChange = {
                                                        nameLengthInput = CardCreationOptions
                                                            .normalizeDigits(it)
                                                            .filter { ch -> ch.isDigit() }
                                                    },
                                                    enabled = !controlsLocked,
                                                    singleLine = true,
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(52.dp),
                                                    shape = RoundedCornerShape(Radii.sm),
                                                    textStyle = LocalTextStyle.current.copy(
                                                        fontFamily = CairoFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        textAlign = TextAlign.Center
                                                    )
                                                )
                                            }
                                        }

                                        // عدد الصفحات (Pages Count): editable, synced
                                        // with the card count in both directions.
                                        Text(
                                            text = "عدد الصفحات (متزامن مع عدد الكروت)",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = colors.textSecondary,
                                            fontWeight = FontWeight.Medium
                                        )
                                        OutlinedTextField(
                                            value = pageCountInput,
                                            onValueChange = { onPageCountInput(it) },
                                            enabled = !controlsLocked,
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(Radii.sm),
                                            placeholder = { Text("1 صفحة A4 ($cardsPerPage كرت)", fontFamily = CairoFontFamily, fontSize = 12.sp) },
                                            supportingText = {
                                                Text(
                                                    "كتابة الصفحات تملأ صفحات كاملة " +
                                                        "($cardsPerPage كرت بالصفحة)، وكتابة " +
                                                        "الكروت تعيد حساب الصفحات" +
                                                        if (pageCountDisplay.isNotBlank()) {
                                                            "؛ الصفحات الفعلية بقالب " +
                                                                "الطباعة: $pageCountDisplay"
                                                        } else {
                                                            ""
                                                        },
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        )

                                        // عدد الكروت (Cards Count)
                                        Text(
                                            text = "عدد الكروت",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = colors.textSecondary,
                                            fontWeight = FontWeight.Medium
                                        )
                                        OutlinedTextField(
                                            value = cardCountInput,
                                            onValueChange = { onCardCountInput(it) },
                                            enabled = !controlsLocked,
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.semantics { contentDescription = "مثلاً 51 أو 650" }.fillMaxWidth(),
                                            shape = RoundedCornerShape(Radii.sm),
                                            placeholder = { Text("مثلاً 51 أو 650", fontFamily = CairoFontFamily, fontSize = 12.sp) }
                                        )

                                        // نهاية الكرت (Suffix)
                                        Text(
                                            text = "نهاية الكرت",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = colors.textSecondary,
                                            fontWeight = FontWeight.Medium
                                        )
                                        OutlinedTextField(
                                            value = cardSuffixInput,
                                            onValueChange = {
                                                cardSuffixInput =
                                                    CardCreationOptions.normalizeDigits(it)
                                            },
                                            enabled = !controlsLocked,
                                            singleLine = true,
                                            modifier = Modifier.semantics { contentDescription = "نهاية اختيارية (مثلاً 99)" }.fillMaxWidth(),
                                            shape = RoundedCornerShape(Radii.sm),
                                            placeholder = { Text("نهاية اختيارية (مثلاً 99)", fontFamily = CairoFontFamily, fontSize = 12.sp) }
                                        )

                                        // بداية الكرت (Prefix)
                                        Text(
                                            text = "بداية الكرت",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = colors.textSecondary,
                                            fontWeight = FontWeight.Medium
                                        )
                                        OutlinedTextField(
                                            value = cardPrefixInput,
                                            onValueChange = {
                                                cardPrefixInput =
                                                    CardCreationOptions.normalizeDigits(it)
                                            },
                                            enabled = !controlsLocked,
                                            singleLine = true,
                                            modifier = Modifier.semantics { contentDescription = "بادئة اختيارية (مثلاً TK أو 77)" }.fillMaxWidth(),
                                            shape = RoundedCornerShape(Radii.sm),
                                            placeholder = { Text("بادئة اختيارية (مثلاً TK أو 77)", fontFamily = CairoFontFamily, fontSize = 12.sp) }
                                        )

                                        // استبعاد حرف/رقم (Exclude Ambiguous Characters)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(enabled = !controlsLocked, role = androidx.compose.ui.semantics.Role.Button) { excludeCharEnabled = !excludeCharEnabled }
                                                .padding(vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Text(
                                                text = "استبعاد حرف/رقم",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = colors.textSecondary
                                            )
                                            Spacer(modifier = Modifier.width(Spacing.sm))
                                            Checkbox(
                                                checked = excludeCharEnabled,
                                                enabled = !controlsLocked,
                                                onCheckedChange = { excludeCharEnabled = it },
                                                colors = CheckboxDefaults.colors(checkedColor = colors.primary)
                                            )
                                        }

                                        // One tap: exclude every look-alike
                                        // (0 O 1 I l) from name + password.
                                        val similarActive = excludeCharEnabled &&
                                            CredentialStrength.similarExcluded(
                                                excludedCharInput.toAsciiDigits().toSet()
                                            )
                                        OutlinedButton(
                                            onClick = {
                                                excludeCharEnabled = true
                                                excludedCharInput =
                                                    CredentialStrength.withSimilarExcluded(
                                                        excludedCharInput.toAsciiDigits().toSet()
                                                    ).joinToString("")
                                            },
                                            enabled = !controlsLocked,
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(Radii.sm),
                                            border = BorderStroke(
                                                1.dp,
                                                if (similarActive) colors.success else colors.accent
                                            )
                                        ) {
                                            if (similarActive) {
                                                Icon(
                                                    Icons.Filled.CheckCircle,
                                                    contentDescription = null,
                                                    tint = colors.success,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                            }
                                            Text(
                                                text = "استبعاد المتشابهات (${CredentialStrength.SIMILAR_CHARS})",
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = if (similarActive) colors.success else colors.accent
                                            )
                                        }

                                        if (excludeCharEnabled) {
                                            OutlinedTextField(
                                                value = excludedCharInput,
                                                onValueChange = { excludedCharInput = it.capped(FieldLimits.PREFIX) },
                                            enabled = !controlsLocked,
                                                singleLine = true,
                                                placeholder = { Text("أحرف مستبعدة (مثال: 0O1Il)", fontFamily = CairoFontFamily, fontSize = 12.sp) },
                                                modifier = Modifier.semantics { contentDescription = "أحرف مستبعدة (مثال: 0O1Il)" }.fillMaxWidth(),
                                                shape = RoundedCornerShape(Radii.sm)
                                            )
                                        }
                                    }
                                }
                            }

                            // Credential strength (audit G02): live entropy estimate;
                            // weak configurations require explicit confirmation.
                            item {
                                val assessment = currentAssessment()
                                // Password-alone weakness counts too: a
                                // 4-digit or fixed password is weak even
                                // when a long username lifts the total.
                                val weak = assessment?.requiresConfirmation(
                                    passwordFloorBits =
                                        CredentialStrength.MIN_RECOMMENDED_BITS
                                ) == true
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (weak) colors.cardBgAlt else netCraftColors().successContainer,
                                    border = BorderStroke(
                                        1.dp,
                                        if (weak) Color(0xFFFDE68A) else Color(0xFFBBF7D0)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(Spacing.md),
                                        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                                    ) {
                                        Text(
                                            text = if (assessment == null) {
                                                "قوة الاعتماد: أدخل طولاً صحيحاً لحسابها"
                                            } else {
                                                "قوة الاعتماد التقديرية: ~" +
                                                    String.format(Locale.US, "%.1f", assessment.totalBits) +
                                                    " بت (الموصى به " +
                                                    String.format(Locale.US, "%.0f", CredentialStrength.MIN_RECOMMENDED_BITS) +
                                                    " بت على الأقل)"
                                            },
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = if (weak) colors.onWarningContainer else colors.onSuccessContainer
                                        )
                                        Text(
                                            text = when (selectedCardType) {
                                                fixedPasswordCardType ->
                                                    "كلمة سر ثابتة واحدة لكل الدفعة: ضعيفة صراحة (0 بت إضافية)؛ من يعرفها يجرّبها على كل الأسماء."
                                                customPasswordCardType ->
                                                    "كلمة سر عشوائية مخصصة: ${passwordLengthFor(selectedCardType)} محرفاً من مجموعة «${customPasswordKind.labelAr}»."
                                                CredentialStrength.UM_CARD_TYPE_SEPARATE ->
                                                    "كلمة سر منفصلة: ${CredentialStrength.SEPARATE_PASSWORD_LENGTH} أحرف وأرقام عشوائية."
                                                CredentialStrength.UM_CARD_TYPE_COMBINED ->
                                                    "كلمة سر مدمجة مستقلة: ${CredentialStrength.COMBINED_PASSWORD_LENGTH} أحرف وأرقام عشوائية."
                                                CredentialStrength.UM_CARD_TYPE_FOUR_DIGIT ->
                                                    "كلمة سر رقم عشوائي من 4 أرقام (0000–9999، أصفار بادئة مسموحة) — ~13.3 بت فقط، وطول الاسم المطبوع لا يحميها؛ سيُطلب تأكيد صريح."
                                                CredentialStrength.UM_CARD_TYPE_SAME_AS_USERNAME ->
                                                    "كلمة السر تساوي اسم المستخدم؛ قوة الاسم هي قوة الاعتماد كاملة."
                                                else ->
                                                    "كلمة المرور فارغة (0 بت)؛ اسم المستخدم وحده هو السر وسيُطبع مع «${CredentialStrength.EMPTY_PASSWORD_DISPLAY}»."
                                            } + if (weak) {
                                                " سيُطلب تأكيد صريح يسمّي الخطر قبل الإنشاء."
                                            } else {
                                                ""
                                            },
                                            fontFamily = CairoFontFamily,
                                            fontSize = 11.sp,
                                            color = if (weak) colors.onWarningContainer else netCraftColors().success
                                        )
                                    }
                                }
                            }

                            // Live shape-only preview: updates with every
                            // spec change, never a real credential.
                            item {
                                val baseSample = SampleCardPreview.sample(
                                    prefix = cardPrefixInput.trim(),
                                    suffix = cardSuffixInput.trim(),
                                    totalLength = nameLengthInput.toAsciiDigits().toIntOrNull()
                                        ?: CredentialStrength.UM_DEFAULT_NAME_LENGTH,
                                    namePattern = selectedNamePattern,
                                    cardType = selectedCardType,
                                )
                                val sample = when {
                                    sequentialNaming -> SampleCardPreview.Sample(
                                        username = cardPrefixInput.trim() +
                                            (CardCreationOptions.parseNonNegativeInt(
                                                sequenceStartInput
                                            )?.toString() ?: "1001") +
                                            cardSuffixInput.trim(),
                                        passwordDisplay = when (selectedCardType) {
                                            CredentialStrength.UM_CARD_TYPE_EMPTY -> ""
                                            CredentialStrength.UM_CARD_TYPE_SAME_AS_USERNAME ->
                                                cardPrefixInput.trim() +
                                                    (CardCreationOptions
                                                        .parseNonNegativeInt(
                                                            sequenceStartInput
                                                        )?.toString() ?: "1001") +
                                                    cardSuffixInput.trim()
                                            fixedPasswordCardType -> "••••••"
                                            customPasswordCardType ->
                                                "•".repeat(
                                                    passwordLengthFor(selectedCardType)
                                                        .coerceIn(1, 30)
                                                )
                                            else -> baseSample.passwordDisplay
                                        }
                                    )
                                    selectedCardType == fixedPasswordCardType ->
                                        baseSample.copy(passwordDisplay = "••••••")
                                    selectedCardType == customPasswordCardType ->
                                        baseSample.copy(
                                            passwordDisplay = "•".repeat(
                                                passwordLengthFor(selectedCardType)
                                                    .coerceIn(1, 30)
                                            )
                                        )
                                    else -> baseSample
                                }
                                LiveCardPreview(
                                    username = sample.username,
                                    password = sample.passwordDisplay,
                                    profile = selectedProfileName,
                                    previewOnly = true,
                                )
                            }

                            // Batch registration (new/existing + note).
                            item {
                                RegistrationSection()
                            }

                            // Parallel creation sessions + live progress/cancel.
                            item {
                                ParallelSessionSelector(
                                    sessions = parallelSessions,
                                    enabled = !controlsLocked,
                                    onSessionsChange = { viewModel.setParallelVoucherSessions(it) }
                                )
                            }
                            if (controlsLocked) {
                                item {
                                    ParallelBatchProgressBar(
                                        progress = batchProgress,
                                        onCancel = { viewModel.cancelCardBatch() }
                                    )
                                }
                            }

                            // 3. Main Action Button: [ [+] اضافة ] (Matching Screenshots)
                            item {
                                Button(
                                    onClick = { startCreateBatch(confirmedRisks = false) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .shadow(elevation = 2.dp, shape = RoundedCornerShape(12.dp)),
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid, contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    enabled = !controlsLocked
                                ) {
                                    if (isGenerating) {
                                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(Spacing.sm))
                                        Text("جاري توليد الكروت في الراوتر...", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, color = Color.White)
                                    } else {
                                        Icon(imageVector = Icons.Filled.AddCard, contentDescription = null, tint = Color.White)
                                        Spacer(modifier = Modifier.width(Spacing.sm))
                                        Text("اضافة +", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                                    }
                                }
                            }

                            // 4. قالب الطباعة Status Card (Matching Screenshot 2)
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = colors.cardBg, contentColor = colors.textPrimary),
                                    border = BorderStroke(1.dp, colors.cardBorder),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        // Header
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Visibility,
                                                    contentDescription = null,
                                                    tint = colors.accent,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = "قالب الطباعة",
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = colors.textPrimary
                                                )
                                            }
                                        }

                                        HorizontalDivider(color = colors.surfaceSubtle)

                                        if (linkedTemplateName.isEmpty() || linkedTemplateName == "-") {
                                            // Warning Banner matching screenshot
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.WarningAmber,
                                                    contentDescription = null,
                                                    tint = colors.warning,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Text(
                                                    text = "الباقة \"$selectedProfileName\" غير مرتبطة بقالب طباعة. الإنشاء بلا قالب يتطلب تأكيداً صريحاً، ولن تُطبع الدفعة إلا بعد ربط قالب بباقة الدفعة نفسها.",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 12.sp,
                                                    color = colors.textMuted,
                                                    lineHeight = 18.sp
                                                )
                                            }

                                            OutlinedButton(
                                                onClick = { showLinkTemplateDialog = true },
                                                enabled = !controlsLocked,
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(Radii.sm),
                                                border = BorderStroke(1.dp, colors.accent)
                                            ) {
                                                Text("ربط الباقة الآن", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, color = colors.accent)
                                            }
                                        } else {
                                            // Linked Template Active Status
                                            Surface(
                                                shape = RoundedCornerShape(Radii.sm),
                                                color = colors.cardBgAlt,
                                                border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                                    ) {
                                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = colors.success, modifier = Modifier.size(20.dp))
                                                        Column {
                                                            Text(
                                                                text = "قالب الطباعة المرتبط: $linkedTemplateName",
                                                                fontFamily = CairoFontFamily,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 12.sp,
                                                                color = colors.onSuccessContainer
                                                            )
                                                            Text(
                                                                text = "$templateCols أعمدة × $templateRows صفوف ($cardsPerPage كرت في الورقة)",
                                                                fontFamily = CairoFontFamily,
                                                                fontSize = 11.sp,
                                                                color = colors.success
                                                            )
                                                        }
                                                    }

                                                    TextButton(onClick = { showLinkTemplateDialog = true }, enabled = !controlsLocked) {
                                                        Text("تغيير", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, color = colors.primary)
                                                    }
                                                }
                                            }
                                        }
                                        // Template preview: the linked design rendered
                                        // by the same card renderer as print, with
                                        // illustrative data only (not a created card).
                                        val previewDesign = linkedDesign
                                        if (previewDesign != null) {
                                            val templateBitmap = remember(
                                                previewDesign.name
                                            ) {
                                                runCatching {
                                                    CardPrintAndExportHelper
                                                        .renderDesignPreviewBitmap(
                                                            context, previewDesign
                                                        )
                                                }.getOrNull()
                                            }
                                            if (templateBitmap != null) {
                                                Text(
                                                    "معاينة القالب المرتبط (بيانات توضيحية، " +
                                                        "ليست كرتاً منشأ):",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 11.sp,
                                                    color = colors.textMuted
                                                )
                                                Image(
                                                    bitmap = templateBitmap.asImageBitmap(),
                                                    contentDescription = "معاينة قالب الطباعة",
                                                    contentScale = ContentScale.FillWidth,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(Radii.sm))
                                                        .border(
                                                            1.dp, colors.cardBorder,
                                                            RoundedCornerShape(Radii.sm)
                                                        )
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // 5. آخر دفعات يوزارمنجر Table Card (Matching Screenshot 2)
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = colors.cardBg, contentColor = colors.textPrimary),
                                    border = BorderStroke(1.dp, colors.cardBorder),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        // Header
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.History,
                                                    contentDescription = null,
                                                    tint = colors.accent,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = "آخر دفعات يوزارمنجر",
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = colors.textPrimary
                                                )
                                            }

                                            Text(
                                                text = "${batchRecords.size} دفعات",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 11.sp,
                                                color = colors.textMuted
                                            )
                                        }

                                        // Table Header (Matching Screenshot: الحالة | الباقة | التاريخ | العدد | الدفعة)
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = colors.primarySolid,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = Spacing.sm, vertical = Spacing.sm),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(text = "الدفعة", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(0.2f), textAlign = TextAlign.Center)
                                                Text(text = "العدد", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(0.15f), textAlign = TextAlign.Center)
                                                Text(text = "التاريخ", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(0.28f), textAlign = TextAlign.Center)
                                                Text(text = "الباقة", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(0.22f), textAlign = TextAlign.Center)
                                                Text(text = "الحالة", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(0.15f), textAlign = TextAlign.Center)
                                            }
                                        }

                                        // Table Rows
                                        if (batchRecords.isEmpty()) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(20.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("لا توجد دفعات مسجلة حالياً", fontFamily = CairoFontFamily, color = colors.textMuted, fontSize = 12.sp)
                                            }
                                        } else {
                                            val pageInfo = CardCreationOptions.paginate(
                                                batchRecords.size, batchTablePage, 5
                                            )
                                            CardCreationOptions.pageSlice(
                                                batchRecords, pageInfo.page, 5
                                            ).forEach { batch ->
                                                val isSelectedBatch =
                                                    selectedBatchId == batch.batchId
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = colors.surfaceSubtle,
                                                    border = BorderStroke(
                                                        if (isSelectedBatch) 2.dp else 1.dp,
                                                        if (isSelectedBatch) {
                                                            colors.primary
                                                        } else {
                                                            colors.cardBorder
                                                        }
                                                    ),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable(enabled = !controlsLocked, role = androidx.compose.ui.semantics.Role.Button) {
                                                            selectedBatchId =
                                                                if (isSelectedBatch) {
                                                                    null
                                                                } else {
                                                                    batch.batchId
                                                                }
                                                        }
                                                ) {
                                                    Column(modifier = Modifier.padding(Spacing.sm)) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(text = batch.batchId, fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary, modifier = Modifier.weight(0.2f), textAlign = TextAlign.Center)
                                                            Text(text = "${batch.count}", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.accent, modifier = Modifier.weight(0.15f), textAlign = TextAlign.Center)
                                                            Text(text = batch.date.substringBefore(" "), fontFamily = CairoFontFamily, fontSize = 11.sp, color = colors.textMuted, modifier = Modifier.weight(0.28f), textAlign = TextAlign.Center)
                                                            Text(text = batch.profileName, fontFamily = CairoFontFamily, fontSize = 11.sp, color = colors.textSecondary, modifier = Modifier.weight(0.22f), textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                            Surface(
                                                                shape = RoundedCornerShape(4.dp),
                                                                color = colors.successContainer,
                                                                modifier = Modifier.weight(0.15f)
                                                            ) {
                                                                Text(text = "جاهز", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.onSuccessContainer, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 2.dp))
                                                            }
                                                        }

                                                        if (batch.credentialsStale ||
                                                            (batch.cardsLoaded &&
                                                                batch.batchDrift(liveCardsByName).hasDrift)
                                                        ) {
                                                            Text(
                                                                text = "⚠️ اعتماد هذه الدفعة تغيّر أو غير مؤكد؛ الطباعة/التصدير يحتاج تأكيد تحقق وسيستخدم اعتماد الراوتر الحالي لا السجل القديم",
                                                                fontFamily = CairoFontFamily,
                                                                fontSize = 11.sp,
                                                                color = colors.onWarningContainer
                                                            )
                                                        }

                                                        if (isSelectedBatch) {
                                                            val parsedComment =
                                                                CardCreationOptions
                                                                    .parseBatchComment(
                                                                        batch.cards
                                                                            .firstOrNull()
                                                                            ?.comment
                                                                            .orEmpty()
                                                                    )
                                                            Column(
                                                                verticalArrangement =
                                                                    Arrangement.spacedBy(Spacing.xs)
                                                            ) {
                                                                Text(
                                                                    text = "دفعة مختارة: " +
                                                                        "${batch.count} كرت • " +
                                                                        "باقة ${batch.profileName} • " +
                                                                        "${batch.date}" +
                                                                        (parsedComment.posName
                                                                            ?.let {
                                                                                " • نقطة البيع: $it"
                                                                            } ?: "") +
                                                                        (parsedComment.note
                                                                            ?.let {
                                                                                " • ملاحظة: $it"
                                                                            } ?: ""),
                                                                    fontFamily = CairoFontFamily,
                                                                    fontSize = 11.sp,
                                                                    color = colors.textPrimary
                                                                )
                                                                if (batch.cards.isNotEmpty()) {
                                                                    Text(
                                                                        text = "الكروت: " +
                                                                            batch.cards
                                                                                .take(20)
                                                                                .joinToString("، ") {
                                                                                    it.username
                                                                                } +
                                                                            if (batch.cards.size > 20) {
                                                                                " و${batch.cards.size - 20} أخرى"
                                                                            } else {
                                                                                ""
                                                                            },
                                                                        fontFamily = CairoFontFamily,
                                                                        fontSize = 11.sp,
                                                                        color = colors.textMuted
                                                                    )
                                                                }
                                                                TextButton(
                                                                    onClick = {
                                                                        batchRegistration =
                                                                            CardCreationOptions
                                                                                .BatchRegistration
                                                                                .EXISTING
                                                                        existingBatchId =
                                                                            batch.batchId
                                                                        selectedProfileName =
                                                                            batch.profileName
                                                                        AppFeedback.info(
                                                                            "ستُسجَّل الكروت القادمة في الدفعة ${batch.batchId} وباقتها ${batch.profileName}",
                                                                            long = true
                                                                        )
                                                                    },
                                                                    enabled = !controlsLocked
                                                                ) {
                                                                    Text(
                                                                        "تسجيل الكروت القادمة في هذه الدفعة",
                                                                        fontFamily = CairoFontFamily,
                                                                        fontSize = 11.sp,
                                                                        fontWeight = FontWeight.Bold,
                                                                        color = colors.primary
                                                                    )
                                                                }
                                                            }
                                                        }

                                                        Spacer(modifier = Modifier.height(6.dp))

                                                        // Action Row for each batch
                                                        FlowRow(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.End,
                                                            verticalArrangement = Arrangement.Center
                                                        ) {
                                                            // 1. In-App Print Preview & Direct Print
                                                            TextButton(
                                                                onClick = {
                                                                    if (credentialGate(batch)) return@TextButton
                                                                    if (batch.printedAtEpochMs > 0 && reprintConfirmedId != batch.batchId) {
                                                                        pendingReprintBatch = batch
                                                                        return@TextButton
                                                                    }
                                                                    // Get users for this batch
                                                                    val usersForBatch = batch.resolveCards(userManagerUsers)
                                                                    if (usersForBatch.isEmpty()) {
                                                                        AppFeedback.info("لا توجد كروت فعلية لهذه الدفعة في بيانات الراوتر", long = true)
                                                                        return@TextButton
                                                                    }
                                                                    // The batch prints with the template linked to ITS
                                                                    // profile, not whichever profile is selected now.
                                                                    val batchTemplateName = sharedPrefs.getString("${batch.profileName}_template", "") ?: ""
                                                                    val printDesign = savedDesigns.firstOrNull { it.name == batchTemplateName }
                                                                    if (printDesign == null) {
                                                                        AppFeedback.info("باقة هذه الدفعة (${batch.profileName}) غير مرتبطة بتصميم محفوظ؛ اربطها من شاشة تصاميم الكروت أولًا", long = true)
                                                                        return@TextButton
                                                                    }
                                                                    CardPrintAndExportHelper.saveDesignAsTemplate(context, printDesign)
                                                                    val templateCfg = CardPrintAndExportHelper.loadTemplateConfig(context, batchTemplateName)
                                                                    val parsedBatchComment = CardCreationOptions.parseBatchComment(
                                                                        batch.cards.firstOrNull()?.comment.orEmpty()
                                                                    )
                                                                    val posTextForBatch = when {
                                                                        parsedBatchComment.posName != null ->
                                                                            parsedBatchComment.posName.takeIf {
                                                                                parsedBatchComment.showPosOnCard
                                                                            }
                                                                        else -> CardCreationOptions.posDisplayName(
                                                                            selectedPos, showPosOnCard
                                                                        )
                                                                    }
                                                                    CardPrintAndExportHelper.printVoucherBatchDirectly(
                                                                        context = context,
                                                                        batch = batch,
                                                                        users = usersForBatch,
                                                                        config = templateCfg.copy(
                                                                            posConfig = templateCfg.posConfig.copy(
                                                                                visible = posTextForBatch != null,
                                                                                titleText = posTextForBatch
                                                                                    ?: templateCfg.posConfig.titleText
                                                                            )
                                                                        ),
                                                                        onOutcome = { completed ->
                                                                            if (completed) {
                                                                                viewModel.markBatchPrinted(batch.batchId)
                                                                                if (batch.credentialsStale) {
                                                                                    viewModel.clearStaleBatch(batch.batchId)
                                                                                }
                                                                            } else {
                                                                                AppFeedback.error(
                                                                                    "لم تكتمل الطباعة (إلغاء أو فشل)؛ لم تُوسم الدفعة كمطبوعة.",
                                                                                    long = true,
                                                                                )
                                                                            }
                                                                        }
                                                                    )
                                                                    reprintConfirmedId = null
                                                                    credentialWarningConfirmedId = null
                                                                },
                                                                enabled = !controlsLocked,
                                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                            ) {
                                                                Icon(Icons.Filled.Print, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
                                                                Spacer(modifier = Modifier.width(Spacing.xs))
                                                                Text("معاينة وطباعة", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.primary)
                                                            }

                                                            // 2. Export to PDF
                                                            TextButton(
                                                                onClick = {
                                                                    if (credentialGate(batch)) return@TextButton
                                                                    if (batch.printedAtEpochMs > 0 && reprintConfirmedId != batch.batchId) {
                                                                        pendingReprintBatch = batch
                                                                        return@TextButton
                                                                    }
                                                                    val usersForBatch = batch.resolveCards(userManagerUsers)
                                                                    if (usersForBatch.isEmpty()) {
                                                                        AppFeedback.info("لا توجد كروت فعلية لهذه الدفعة في بيانات الراوتر", long = true)
                                                                        return@TextButton
                                                                    }
                                                                    // The batch prints with the template linked to ITS
                                                                    // profile, not whichever profile is selected now.
                                                                    val batchTemplateName = sharedPrefs.getString("${batch.profileName}_template", "") ?: ""
                                                                    val printDesign = savedDesigns.firstOrNull { it.name == batchTemplateName }
                                                                    if (printDesign == null) {
                                                                        AppFeedback.info("باقة هذه الدفعة (${batch.profileName}) غير مرتبطة بتصميم محفوظ؛ اربطها من شاشة تصاميم الكروت أولًا", long = true)
                                                                        return@TextButton
                                                                    }
                                                                    CardPrintAndExportHelper.saveDesignAsTemplate(context, printDesign)
                                                                    val templateCfg = CardPrintAndExportHelper.loadTemplateConfig(context, batchTemplateName)
                                                                    val parsedBatchComment = CardCreationOptions.parseBatchComment(
                                                                        batch.cards.firstOrNull()?.comment.orEmpty()
                                                                    )
                                                                    val posTextForBatch = when {
                                                                        parsedBatchComment.posName != null ->
                                                                            parsedBatchComment.posName.takeIf {
                                                                                parsedBatchComment.showPosOnCard
                                                                            }
                                                                        else -> CardCreationOptions.posDisplayName(
                                                                            selectedPos, showPosOnCard
                                                                        )
                                                                    }
                                                                    CardPrintAndExportHelper.saveBatchAsPdf(
                                                                        context = context,
                                                                        batch = batch,
                                                                        users = usersForBatch,
                                                                        config = templateCfg.copy(
                                                                            posConfig = templateCfg.posConfig.copy(
                                                                                visible = posTextForBatch != null,
                                                                                titleText = posTextForBatch
                                                                                    ?: templateCfg.posConfig.titleText
                                                                            )
                                                                        ),
                                                                        onComplete = {}
                                                                    )
                                                                },
                                                                enabled = !controlsLocked,
                                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                            ) {
                                                                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = colors.error, modifier = Modifier.size(16.dp))
                                                                Spacer(modifier = Modifier.width(Spacing.xs))
                                                                Text("تصدير PDF", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.error)
                                                            }

                                                            // 3. Export to real Excel (.xlsx)
                                                            TextButton(
                                                                onClick = {
                                                                    if (credentialGate(batch)) return@TextButton
                                                                    val usersForBatch = batch.resolveCards(userManagerUsers)
                                                                    if (usersForBatch.isEmpty()) {
                                                                        AppFeedback.info("لا توجد كروت فعلية لهذه الدفعة في بيانات الراوتر", long = true)
                                                                        return@TextButton
                                                                    }
                                                                    CardPrintAndExportHelper.exportBatchToXlsx(
                                                                        context = context,
                                                                        batch = batch,
                                                                        users = usersForBatch,
                                                                        posName = CardCreationOptions.parseBatchComment(
                                                                            batch.cards.firstOrNull()?.comment.orEmpty()
                                                                        ).posName ?: selectedPos
                                                                    )
                                                                },
                                                                enabled = !controlsLocked,
                                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                            ) {
                                                                Icon(Icons.Filled.TableChart, contentDescription = null, tint = colors.success, modifier = Modifier.size(16.dp))
                                                                Spacer(modifier = Modifier.width(Spacing.xs))
                                                                Text("تصدير Excel", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.success)
                                                            }

                                                            // 4. Export to CSV (separate option)
                                                            TextButton(
                                                                onClick = {
                                                                    if (credentialGate(batch)) return@TextButton
                                                                    val usersForBatch = batch.resolveCards(userManagerUsers)
                                                                    if (usersForBatch.isEmpty()) {
                                                                        AppFeedback.info("لا توجد كروت فعلية لهذه الدفعة في بيانات الراوتر", long = true)
                                                                        return@TextButton
                                                                    }
                                                                    CardPrintAndExportHelper.exportBatchToExcel(
                                                                        context = context,
                                                                        batch = batch,
                                                                        users = usersForBatch,
                                                                        posName = CardCreationOptions.parseBatchComment(
                                                                            batch.cards.firstOrNull()?.comment.orEmpty()
                                                                        ).posName ?: selectedPos
                                                                    )
                                                                },
                                                                enabled = !controlsLocked,
                                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                            ) {
                                                                Icon(Icons.Filled.FileDownload, contentDescription = null, tint = colors.accent, modifier = Modifier.size(16.dp))
                                                                Spacer(modifier = Modifier.width(Spacing.xs))
                                                                Text("تصدير CSV", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.accent)
                                                            }

                                                            // 5. Delete Batch
                                                            IconButton(
                                                                onClick = { pendingDeleteBatch = batch },
                                                                enabled = !controlsLocked,
                                                                modifier = Modifier.size(48.dp)
                                                            ) {
                                                                Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف", tint = colors.error, modifier = Modifier.size(16.dp))
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Recent-batches pagination (5 rows per page).
                            if (batchRecords.size > 5) {
                                item {
                                    val pageInfo = CardCreationOptions.paginate(
                                        batchRecords.size, batchTablePage, 5
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TextButton(
                                            onClick = {
                                                batchTablePage =
                                                    (pageInfo.page - 1).coerceAtLeast(1)
                                            },
                                            enabled = pageInfo.page > 1 && !controlsLocked
                                        ) {
                                            Text("السابق", fontFamily = CairoFontFamily)
                                        }
                                        Text(
                                            "صفحة ${pageInfo.page} من ${pageInfo.pageCount} " +
                                                "(${batchRecords.size} دفعة)",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = colors.textMuted
                                        )
                                        TextButton(
                                            onClick = {
                                                batchTablePage = (pageInfo.page + 1)
                                                    .coerceAtMost(pageInfo.pageCount)
                                            },
                                            enabled = pageInfo.page < pageInfo.pageCount &&
                                                !controlsLocked
                                        ) {
                                            Text("التالي", fontFamily = CairoFontFamily)
                                        }
                                    }
                                }
                            }

                            // Legacy batches (pre-v9, host-only identity): shown
                            // separately, never merged into this router's
                            // history. Delete-only — printing them could put
                            // another router's cards on paper.
                            if (legacyBatchRecords.isNotEmpty()) {
                                item {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = colors.cardBgAlt),
                                        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                                        ) {
                                            Text(
                                                text = "دفعات قديمة بلا هوية راوتر مؤكدة (${legacyBatchRecords.size})",
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = colors.onWarningContainer
                                            )
                                            Text(
                                                text = "هذه الدفعات سُجّلت قبل ربط السجل بهوية الراوتر (المضيف فقط)، لذلك لا تُعرض ضمن دفعات الراوتر الحالي ولا يمكن طباعتها من هنا. راجعها واحذف ما لا يلزمك.",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 11.sp,
                                                color = colors.onWarningContainer,
                                                lineHeight = 16.sp
                                            )
                                            legacyBatchRecords.forEach { batch ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "${batch.batchId} • ${batch.profileName} • ${batch.count} • ${batch.date}",
                                                        fontFamily = CairoFontFamily,
                                                        fontSize = 11.sp,
                                                        color = colors.onWarningContainer,
                                                        modifier = Modifier.weight(1f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    IconButton(
                                                        onClick = { pendingDeleteBatch = batch },
                                                        enabled = !controlsLocked,
                                                        modifier = Modifier.size(48.dp)
                                                    ) {
                                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف دفعة قديمة", tint = colors.error, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                Spacer(modifier = Modifier.height(30.dp))
                            }
                        }
                    } else {
                        // --- TAB 2: استيراد دفعة (Import Batch UI) ---
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .padding(horizontal = Spacing.lg),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item {
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                            item {
                                // Package / router / POS for the import: the same
                                // searchable, addable options as creation.
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = colors.cardBg, contentColor = colors.textPrimary),
                                    border = BorderStroke(1.dp, colors.cardBorder)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            "خيارات الباقة والراوتر",
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = colors.textPrimary
                                        )
                                        OptionDropdown(
                                            label = "باقة الاستيراد",
                                            value = selectedProfileName,
                                            options = userManagerProfiles.map { it.name },
                                            onSelect = { selectedProfileName = it },
                                            onAdd = { showAddProfileDialog = true },
                                            addDescription = "إضافة باقة"
                                        )
                                        Text(
                                            text = "الراوتر الحالي: " + (
                                                currentConnection?.let {
                                                    "${it.name} (${it.host}:${it.port})"
                                                } ?: "غير متصل"
                                            ),
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = colors.textSecondary
                                        )
                                        OptionDropdown(
                                            label = "تبديل الراوتر (راوترات محفوظة)",
                                            value = currentConnection?.let {
                                                "${it.name} (${it.host}:${it.port})"
                                            }.orEmpty(),
                                            options = savedConnections.map {
                                                "${it.name} (${it.host}:${it.port})"
                                            },
                                            onSelect = { label ->
                                                val target = savedConnections
                                                    .firstOrNull {
                                                        "${it.name} (${it.host}:${it.port})" == label
                                                    }
                                                if (target != null &&
                                                    target.host != currentConnection?.host
                                                ) {
                                                    pendingRouterSwitch = target
                                                }
                                            },
                                            onAdd = { showAddRouterDialog = true },
                                            addDescription = "إضافة راوتر"
                                        )
                                        OptionDropdown(
                                            label = "نقطة البيع",
                                            value = selectedPos,
                                            options = posList,
                                            onSelect = { selectedPos = it },
                                            onAdd = { showAddPosDialog = true },
                                            addDescription = "إضافة نقطة بيع"
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(enabled = !controlsLocked, role = androidx.compose.ui.semantics.Role.Button) {
                                                    showPosOnCard = !showPosOnCard
                                                }
                                                .padding(vertical = Spacing.xs),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Text(
                                                text = "إظهار نقطة البيع على الكرت",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 13.sp,
                                                color = colors.textSecondary
                                            )
                                            Spacer(modifier = Modifier.width(Spacing.sm))
                                            Checkbox(
                                                checked = showPosOnCard,
                                                enabled = !controlsLocked,
                                                onCheckedChange = { showPosOnCard = it },
                                                colors = CheckboxDefaults.colors(
                                                    checkedColor = colors.primary
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                            item {
                                RegistrationSection()
                            }
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = colors.cardBg, contentColor = colors.textPrimary),
                                    border = BorderStroke(1.dp, colors.cardBorder)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(Spacing.lg),
                                        verticalArrangement = Arrangement.spacedBy(Spacing.md)
                                    ) {
                                        Text(
                                            text = "استيراد كروت من ملف أو نص",
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = colors.primary
                                        )
                                        Text(
                                            text = "الصق أسطر الكروت بصيغة: اسم_المستخدم,كلمة_المرور. السطر باسم فقط يعني كلمة مرور فارغة (بدون كلمة مرور) بعد تأكيد صريح، لا كلمة تساوي الاسم. قبل الإنشاء تُزامَن الباقات والكروت من الراوتر ويُفحص التصادم والضعف:",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = colors.textMuted
                                        )

                                        // Excel/CSV file through the existing
                                        // CardImport engine + preview dialog.
                                        OutlinedButton(
                                            onClick = {
                                                if (selectedProfileName.isBlank()) {
                                                    AppFeedback.info(
                                                        "اختر باقة الاستيراد أولاً؛ " +
                                                            "الصفوف بلا باقة في الملف " +
                                                            "تأخذ اختيارك الصريح",
                                                        long = true
                                                    )
                                                } else {
                                                    importFilePicker.launch(
                                                        arrayOf(
                                                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                                            "text/csv",
                                                            "text/plain",
                                                            "application/octet-stream"
                                                        )
                                                    )
                                                }
                                            },
                                            enabled = !controlsLocked,
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(Radii.sm),
                                            border = BorderStroke(1.dp, colors.success)
                                        ) {
                                            Icon(
                                                Icons.Filled.TableChart,
                                                contentDescription = null,
                                                tint = colors.success
                                            )
                                            Spacer(modifier = Modifier.width(Spacing.sm))
                                            Text(
                                                "اختيار ملف Excel أو CSV للاستيراد",
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.success
                                            )
                                        }
                                        Text(
                                            "أو الصق النص يدوياً:",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = colors.textMuted
                                        )

                                        OutlinedTextField(
                                            value = importRawText,
                                            onValueChange = { importRawText = it.capped(FieldLimits.IMPORT_TEXT) },
                                            enabled = !controlsLocked,
                                            modifier = Modifier.semantics { contentDescription = "نص استيراد الكروت" }
                                                .fillMaxWidth()
                                                .height(160.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            placeholder = {
                                                Text(
                                                    "TK1001,4829\nTK1002,9182\nTK1003,7712",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        )

                                        Button(
                                            onClick = { startImportBatch(confirmedRisks = false) },
                                            modifier = Modifier.fillMaxWidth(),
                                            enabled = !controlsLocked,
                                            colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid, contentColor = Color.White),
                                            shape = RoundedCornerShape(Radii.sm)
                                        ) {
                                            if (isImporting) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                                            else Icon(Icons.Filled.CloudUpload, contentDescription = null)
                                            Spacer(modifier = Modifier.width(Spacing.sm))
                                            Text(if (isImporting) "جارٍ استيراد الكروت..." else "استيراد وإضافة للراوتر الآن", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
                                        }
                                        if (isImporting) {
                                            ParallelBatchProgressBar(
                                                progress = batchProgress,
                                                onCancel = { viewModel.cancelCardBatch() }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DIALOG: Link Template Dialog (ربط الباقة بقالب الطباعة المحفوظ) ---
    if (showLinkTemplateDialog) {
        val availableTemplates = CardCreationOptions.filterByQuery(
            savedDesigns.map { it.name }.filter { it.isNotBlank() }.distinct(),
            templateSearchQuery
        )

        AlertDialog(
            onDismissRequest = { showLinkTemplateDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Icon(Icons.Filled.Palette, contentDescription = null, tint = colors.primary)
                    Text("ربط الباقة بقالب الطباعة", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = templateSearchQuery,
                        onValueChange = { templateSearchQuery = it.capped(FieldLimits.SEARCH) },
                        singleLine = true,
                        placeholder = {
                            Text("ابحث في القوالب…", fontFamily = CairoFontFamily, fontSize = 12.sp)
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null)
                        },
                        modifier = Modifier.semantics { contentDescription = "ابحث في القوالب" }.fillMaxWidth(),
                        shape = RoundedCornerShape(Radii.sm)
                    )
                    Text(
                        text = "اختر القالب الذي ترغب بربطه مع الباقة \"$selectedProfileName\":",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = colors.textMuted
                    )

                    if (availableTemplates.isEmpty()) {
                        Text(
                            text = "لا توجد تصاميم محفوظة. أنشئ قالبًا واحفظه أولًا من شاشة تصاميم الكروت.",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = colors.textMuted
                        )
                    } else {
                        availableTemplates.forEach { tmpl ->
                            val isSelected = linkedTemplateName == tmpl
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !controlsLocked, role = androidx.compose.ui.semantics.Role.Button) {
                                        savedDesigns.firstOrNull { it.name == tmpl }?.let { design ->
                                            CardPrintAndExportHelper.saveDesignAsTemplate(context, design)
                                        }
                                        linkedTemplateName = tmpl
                                        sharedPrefs.edit { putString("${selectedProfileName}_template", tmpl) }
                                        showLinkTemplateDialog = false
                                        AppFeedback.success("تم ربط الباقة $selectedProfileName بقالب التصميم $tmpl")
                                    },
                                shape = RoundedCornerShape(Radii.sm),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) colors.primary else colors.cardBorder
                                ),
                                colors = CardDefaults.cardColors(containerColor = if (isSelected) colors.cardBgAlt else colors.cardBg)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(Spacing.md),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(text = tmpl, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = colors.textPrimary)
                                        Text(text = "تصميم محفوظ في شاشة تصاميم الكروت", fontFamily = CairoFontFamily, fontSize = 11.sp, color = colors.textMuted)
                                    }
                                    if (isSelected) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = colors.success, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showLinkTemplateDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid, contentColor = Color.White)
                ) {
                    Text("تم", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // --- DIALOG: Add POS Dialog ---
    if (showAddPosDialog) {
        AlertDialog(
            onDismissRequest = { showAddPosDialog = false },
            title = { Text("إضافة نقطة بيع جديدة", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newPosInput,
                    onValueChange = { newPosInput = it.capped(FieldLimits.NAME) },
                    enabled = !controlsLocked,
                    label = { Text("اسم نقطة البيع أو المتجر", fontFamily = CairoFontFamily) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Radii.sm)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPosInput.isNotBlank()) {
                            posList = listOf(CardCreationOptions.NO_POS_LABEL) +
                                CardCreationOptions.withPosOption(
                                    posList.drop(1), newPosInput
                                )
                            sharedPrefs.edit {
                                putString(
                                    "pos_options",
                                    CardCreationOptions.encodePosOptions(posList)
                                )
                            }
                            selectedPos = newPosInput.trim()
                            newPosInput = ""
                            showAddPosDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid, contentColor = Color.White)
                ) {
                    Text("إضافة", fontFamily = CairoFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddPosDialog = false }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // --- DIALOG: Add Profile Dialog ---
    if (showAddProfileDialog) {
        AlertDialog(
            onDismissRequest = { showAddProfileDialog = false },
            title = { Text("إضافة باقة يوزرمانجر جديدة", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newProfileNameInput,
                        onValueChange = { newProfileNameInput = it.capped(FieldLimits.NAME) },
                    enabled = !controlsLocked,
                        label = { Text("اسم الباقة (مثلاً: باقة 2000 د.ع)", fontFamily = CairoFontFamily) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(Radii.sm)
                    )
                    OutlinedTextField(
                        value = newProfilePriceInput,
                        onValueChange = { raw ->
                            newProfilePriceInput = CardCreationOptions.normalizeDigits(raw)
                                .filter { it.isDigit() }.take(12)
                        },
                        isError = newProfilePriceInput.isNotBlank() &&
                            CardCreationOptions.parseNonNegativeInt(newProfilePriceInput) == null,
                        supportingText = if (newProfilePriceInput.isNotBlank() &&
                            CardCreationOptions.parseNonNegativeInt(newProfilePriceInput) == null
                        ) ({ Text("سعر غير صالح") }) else null,
                    enabled = !controlsLocked,
                        label = { Text("السعر (د.ع)", fontFamily = CairoFontFamily) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(Radii.sm)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newProfileNameInput.isNotBlank()) {
                            val profName = newProfileNameInput.trim()
                            if (userManagerProfiles.any { it.name == profName }) {
                                AppFeedback.info(
                                    "الباقة \"$profName\" موجودة أصلاً على الراوتر",
                                    long = true
                                )
                                return@Button
                            }
                            val price = CardCreationOptions
                                .parseNonNegativeInt(newProfilePriceInput) ?: 0
                            viewModel.addUserManagerProfile(
                                profile = UserManagerProfile(
                                    name = profName,
                                    validity = "30d",
                                    price = price,
                                    sharedUsers = 1
                                ),
                                onSuccess = {
                                    selectedProfileName = profName
                                    newProfileNameInput = ""
                                    showAddProfileDialog = false
                                },
                                onError = { errMsg ->
                                    AppFeedback.error("خطأ: $errMsg")
                                }
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid, contentColor = Color.White)
                ) {
                    Text("حفظ الباقة", fontFamily = CairoFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddProfileDialog = false }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // --- Explicit risk confirmation: weak credential and/or no print
    // template (audit G02/H2). Nothing was sent yet; confirming re-invokes
    // the same entry point, cancelling creates nothing. ---
    pendingRiskAction?.let { action ->
        AlertDialog(
            onDismissRequest = { pendingRiskAction = null },
            title = {
                Text(
                    "تأكيد قبل الإنشاء",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(pendingRiskMessage, fontFamily = CairoFontFamily)
            },
            confirmButton = {
                Button(
                    enabled = !controlsLocked,
                    onClick = {
                        pendingRiskAction = null
                        when (action) {
                            "import" -> startImportBatch(confirmedRisks = true)
                            "fileImport" -> pendingFileImport?.let { (accepted, identity) ->
                                pendingFileImport = null
                                executeFileImport(
                                    accepted, identity,
                                    confirmedTemplateRisk = true
                                )
                            }
                            else -> startCreateBatch(confirmedRisks = true)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.warningSolid, contentColor = Color.White)
                ) {
                    Text(
                        if (action == "create") "إنشاء رغم ذلك" else "استيراد رغم ذلك",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRiskAction = null }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // --- Confirm batch-record deletion (permanent local record, not just a toggle) ---
    pendingDeleteBatch?.let { batch ->
        AlertDialog(
            onDismissRequest = { pendingDeleteBatch = null },
            title = { Text("تأكيد حذف الدفعة", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "سيتم حذف سجل الدفعة '${batch.batchId}' نهائيًا من التطبيق (لا يحذف الكروت من الراوتر). لا يمكن التراجع عن هذا الإجراء. هل تريد المتابعة؟",
                    fontFamily = CairoFontFamily
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !controlsLocked,
                    onClick = {
                    onDeleteBatch(batch.batchId)
                    AppFeedback.success("تم حذف الدفعة ${batch.batchId}")
                    pendingDeleteBatch = null
                }) {
                    Text("حذف", color = colors.error, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteBatch = null }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    pendingCredentialWarningBatch?.let { batch ->
        val drift = batch.batchDrift(liveCardsByName)
        AlertDialog(
            onDismissRequest = { pendingCredentialWarningBatch = null },
            title = {
                Text(
                    "اعتماد الدفعة تغيّر أو غير مؤكد",
                    fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "سجل دفعة ${batch.batchId} قد لا يطابق الراوتر: " +
                        if (drift.hasDrift) {
                            drift.summaryAr(10)
                        } else {
                            "وُسم السجل قديماً بعد عملية اعتماد غير مؤكدة النتيجة"
                        } +
                        ". الطباعة/التصدير بالسجل القديم قد يبيع كروتاً لا تعمل. " +
                        "إن تحققت من الراوتر أكّد ثم اضغط الزر مجدداً؛ ستُستخدم " +
                        "اعتمادات الراوتر الحالية، والكروت المفقودة لن تُطبع.",
                    fontFamily = CairoFontFamily
                )
            },
            confirmButton = {
                Button(onClick = {
                    credentialWarningConfirmedId = batch.batchId
                    pendingCredentialWarningBatch = null
                }) { Text("تحققت، تابع بالاعتماد الحالي", fontFamily = CairoFontFamily) }
            },
            dismissButton = {
                TextButton(onClick = { pendingCredentialWarningBatch = null }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    pendingReprintBatch?.let { batch ->
        AlertDialog(
            onDismissRequest = { pendingReprintBatch = null },
            title = { Text("إعادة طباعة دفعة مطبوعة", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "هذه الدفعة طُبعت من قبل؛ كروتها قد تكون مباعة أو مستعملة، وإعادة طباعتها قد تبيع الاعتماد نفسه مرتين. " +
                        "إن كنت متأكداً أكّد ثم اضغط زر الطباعة/التصدير مجدداً.",
                    fontFamily = CairoFontFamily
                )
            },
            confirmButton = {
                Button(onClick = {
                    reprintConfirmedId = batch.batchId
                    pendingReprintBatch = null
                }) { Text("أؤكد إعادة الطباعة", fontFamily = CairoFontFamily) }
            },
            dismissButton = {
                TextButton(onClick = { pendingReprintBatch = null }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }


    // --- DIALOG: Confirm router switch ---
    pendingRouterSwitch?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingRouterSwitch = null },
            title = {
                Text(
                    "تبديل الراوتر",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "الاتصال بـ \"${target.name}\" (${target.host}:${target.port})؟ " +
                        "ستُعاد مزامنة الباقات والكروت والدفعات من الراوتر الجديد، " +
                        "ولن يُنشأ أي كرت أثناء التبديل.",
                    fontFamily = CairoFontFamily
                )
            },
            confirmButton = {
                Button(
                    enabled = !controlsLocked && !isConnectingRouter,
                    onClick = {
                        pendingRouterSwitch = null
                        viewModel.connectRouter(target) {
                            AppFeedback.success("تم الاتصال بالراوتر ${target.name}")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid, contentColor = Color.White)
                ) {
                    Text("اتصال", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRouterSwitch = null }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // --- DIALOG: Add router (connect + save through the existing flow) ---
    if (showAddRouterDialog) {
        AlertDialog(
            onDismissRequest = { showAddRouterDialog = false },
            title = {
                Text(
                    "إضافة راوتر",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newRouterNameInput,
                        onValueChange = { newRouterNameInput = it.capped(FieldLimits.NAME) },
                        enabled = !controlsLocked,
                        singleLine = true,
                        label = { Text("اسم الراوتر", fontFamily = CairoFontFamily) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(Radii.sm)
                    )
                    OutlinedTextField(
                        value = newRouterHostInput,
                        onValueChange = { newRouterHostInput = it.capped(FieldLimits.HOST) },
                        enabled = !controlsLocked,
                        singleLine = true,
                        label = { Text("العنوان (IP أو نطاق)", fontFamily = CairoFontFamily) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(Radii.sm)
                    )
                    OutlinedTextField(
                        value = newRouterPortInput,
                        onValueChange = {
                            newRouterPortInput = CardCreationOptions.normalizeDigits(it)
                                .filter { ch -> ch.isDigit() }
                        },
                        enabled = !controlsLocked,
                        singleLine = true,
                        label = { Text("المنفذ", fontFamily = CairoFontFamily) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(Radii.sm)
                    )
                    OutlinedTextField(
                        value = newRouterUserInput,
                        onValueChange = { newRouterUserInput = it.capped(FieldLimits.USERNAME) },
                        enabled = !controlsLocked,
                        singleLine = true,
                        label = { Text("اسم مستخدم الراوتر", fontFamily = CairoFontFamily) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(Radii.sm)
                    )
                    SecretTextField(value = newRouterPasswordInput, onValueChange = { newRouterPasswordInput = it }, label = "كلمة مرور الراوتر", enabled = !controlsLocked, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = newRouterUseSsl,
                            onCheckedChange = { newRouterUseSsl = it },
                            enabled = !controlsLocked
                        )
                        Text("اتصال آمن SSL", fontFamily = CairoFontFamily, fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(Spacing.sm))
                        Checkbox(
                            checked = newRouterRememberPassword,
                            onCheckedChange = { newRouterRememberPassword = it },
                            enabled = !controlsLocked
                        )
                        Text("حفظ كلمة المرور", fontFamily = CairoFontFamily, fontSize = 13.sp)
                    }
                    if (routerConnectionError != null) {
                        Text(
                            routerConnectionError.orEmpty(),
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            color = colors.error
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !controlsLocked && !isConnectingRouter &&
                        newRouterHostInput.isNotBlank() &&
                        newRouterUserInput.isNotBlank(),
                    onClick = {
                        val port = CardCreationOptions
                            .parseNonNegativeInt(newRouterPortInput)
                            ?.takeIf { it in 1..65535 }
                        if (port == null) {
                            AppFeedback.info("أدخل منفذاً صحيحاً من 1 إلى 65535", long = true)
                            return@Button
                        }
                        viewModel.connectManualRouter(
                            name = newRouterNameInput.trim(),
                            host = newRouterHostInput.trim(),
                            port = port,
                            username = newRouterUserInput.trim(),
                            password = newRouterPasswordInput,
                            useSsl = newRouterUseSsl,
                            rememberPassword = newRouterRememberPassword,
                            onSuccess = {
                                showAddRouterDialog = false
                                newRouterPasswordInput = ""
                                AppFeedback.success("تم الاتصال بالراوتر وحفظه")
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid, contentColor = Color.White)
                ) {
                    Text("اتصال وحفظ", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddRouterDialog = false }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // --- Excel/CSV import preview (existing CardImport dialog) ---
    importFileResult?.let { result ->
        CardImportPreviewDialog(
            result = result,
            batchIdentity = importFileIdentity,
            sessionCount = parallelSessions,
            onDismiss = { importFileResult = null },
            onConfirm = { accepted ->
                importFileResult = null
                executeFileImport(
                    accepted, importFileIdentity,
                    confirmedTemplateRisk = false
                )
            }
        )
    }

    // --- NATIVE PRINT PREVIEW TRIGGER ---
    if (showInAppPrintPreview && previewBatchForPrint != null) {
        LaunchedEffect(previewBatchForPrint, previewBatchTemplateName, showInAppPrintPreview) {
            val batch = previewBatchForPrint ?: return@LaunchedEffect
            // The newest batch prints with the template frozen at submission
            // (or, if it was created without one, the template linked to the
            // batch's own profile) — never the currently selected profile's
            // template and never a silent default (audit H2).
            val batchTemplateName = CredentialStrength.resolveBatchPrintTemplate(
                frozenTemplateName = previewBatchTemplateName,
                batchProfileTemplateName = sharedPrefs.getString("${batch.profileName}_template", "")
            )
            if (batchTemplateName.isEmpty()) {
                AppFeedback.warning(
                    "دفعة الباقة \"${batch.profileName}\" بلا قالب طباعة مرتبط؛ " +
                        "اربط قالباً بهذه الباقة أولاً ثم أعد الطباعة. " +
                        "لن تُطبع بقالب باقة أخرى أو بقالب افتراضي.",
                    long = true
                )
                showInAppPrintPreview = false
                return@LaunchedEffect
            }
            // Sync the saved design into the print template first so columns/rows match the design.
            savedDesigns.firstOrNull { it.name == batchTemplateName }?.let {
                CardPrintAndExportHelper.saveDesignAsTemplate(context, it)
            }
            val loadedCfg = CardPrintAndExportHelper.loadTemplateConfig(context, batchTemplateName)
            val posText = CardCreationOptions.posDisplayName(
                previewBatchPosName, previewBatchShowPosOnCard
            )
            val cfg = loadedCfg.copy(
                posConfig = loadedCfg.posConfig.copy(
                    visible = posText != null,
                    titleText = posText ?: loadedCfg.posConfig.titleText
                )
            )
            CardPrintAndExportHelper.printVoucherBatchDirectly(
                context = context,
                batch = batch,
                users = previewBatchUsers,
                config = cfg,
                onOutcome = { completed ->
                    if (completed) {
                        viewModel.markBatchPrinted(batch.batchId)
                    } else {
                        AppFeedback.error(
                            "لم تكتمل الطباعة (إلغاء أو فشل)؛ لم تُوسم الدفعة كمطبوعة.",
                            long = true,
                        )
                    }
                }
            )
            showInAppPrintPreview = false
        }
    }
}
