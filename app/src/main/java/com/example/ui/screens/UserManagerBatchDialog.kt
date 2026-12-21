package com.example.ui.screens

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
import com.example.domain.cards.BatchCredentialChange
import com.example.domain.cards.CredentialStrength
import com.example.domain.cards.SampleCardPreview
import com.example.ui.components.LiveCardPreview
import com.example.ui.viewmodel.DesignsViewModel
import com.example.core.routeros.toAsciiDigits
import com.example.ui.theme.Brand
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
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
    val users: List<UserManagerUser>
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
    batchRecords: List<GeneratedBatchRecord>,
    legacyBatchRecords: List<GeneratedBatchRecord> = emptyList(),
    onInsertBatch: (GeneratedBatchRecord) -> Unit,
    onDeleteBatch: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val designsViewModel: DesignsViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = DesignsViewModel.Factory(context)
    )
    val savedDesigns by designsViewModel.designs.collectAsStateWithLifecycle()
    val sharedPrefs = remember { context.getSharedPreferences("card_templates_prefs", Context.MODE_PRIVATE) }
    val userManagerProfiles by viewModel.userManagerProfiles.collectAsStateWithLifecycle()
    val userManagerUsers by viewModel.userManagerUsers.collectAsStateWithLifecycle()
    val parallelSessions by viewModel.parallelVoucherSessions.collectAsStateWithLifecycle()
    val batchProgress by viewModel.batchProgress.collectAsStateWithLifecycle()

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
    var showAddProfileDialog by remember { mutableStateOf(false) }
    var newProfileNameInput by remember { mutableStateOf("") }
    var newProfilePriceInput by remember { mutableStateOf("") }

    // POS / نقطة البيع
    var posList by remember {
        mutableStateOf(
            listOf("بدون نقطة بيع")
        )
    }
    var selectedPos by remember { mutableStateOf("بدون نقطة بيع") }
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
    val cardTypeOptions = listOf(
        CredentialStrength.UM_CARD_TYPE_EMPTY,
        CredentialStrength.UM_CARD_TYPE_SAME_AS_USERNAME,
        CredentialStrength.UM_CARD_TYPE_SEPARATE,
        CredentialStrength.UM_CARD_TYPE_COMBINED,
        CredentialStrength.UM_CARD_TYPE_FOUR_DIGIT
    )
    // Strong default (audit G02): combined independent password, not empty.
    var selectedCardType by rememberSaveable { mutableStateOf(CredentialStrength.UM_DEFAULT_CARD_TYPE) }
    var cardTypeDropdownExpanded by remember { mutableStateOf(false) }

    val namePatternOptions = listOf("ارقام فقط", "احرف وارقام", "احرف صغيرة فقط", "احرف كبيرة فقط")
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
    // Explicit risk confirmation (weak credential and/or no print template)
    // pending for "create" or "import"; nothing is sent until confirmed.
    var pendingRiskAction by remember { mutableStateOf<String?>(null) }
    var pendingRiskMessage by remember { mutableStateOf("") }
    var showInAppPrintPreview by remember { mutableStateOf(false) }
    // Deleting a batch record is permanent (it's the only local record linking
    // these cards/price/profile together for exports and financial tracking) —
    // require confirmation instead of deleting on the first tap.
    var pendingDeleteBatch by remember { mutableStateOf<GeneratedBatchRecord?>(null) }

    // Import Batch State
    var importRawText by remember { mutableStateOf("") }

    // Update template link when profile changes
    LaunchedEffect(selectedProfileName) {
        if (!controlsLocked) {
            linkedTemplateName = sharedPrefs.getString("${selectedProfileName}_template", "") ?: ""
        }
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
        val count = cardCountInput.toAsciiDigits().toIntOrNull()
        if (count == null || count !in 1..5000) {
            AppFeedback.info("أدخل عددًا صحيحًا من 1 إلى 5000 كرت", long = true)
            return
        }
        val len = nameLengthInput.toAsciiDigits().toIntOrNull()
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
        if (!CredentialStrength.isValidUmNameShape(len, cleanPrefix.length, cleanSuffix.length)) {
            AppFeedback.info("البادئة واللاحقة يجب أن تتركا مساحة لحرفين عشوائيين على الأقل ضمن الطول المحدد", long = true)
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
        val excluded = if (excludeCharEnabled) excludedCharInput.toAsciiDigits().toSet() else emptySet()
        val allowedChars = cardCodeCharacterPool(namePattern, excluded)
        if (allowedChars.isEmpty()) {
            AppFeedback.info("لا توجد أحرف متاحة بعد تطبيق الاستثناءات", long = true)
            return
        }
        if (CredentialStrength.umPasswordLength(cardType) > 0 &&
            CredentialStrength.umPasswordPool(cardType, excluded).isEmpty()
        ) {
            AppFeedback.info("لا توجد أحرف متاحة لكلمة السر بعد تطبيق الاستثناءات", long = true)
            return
        }
        // Explicit confirmation for a weak credential (an empty password
        // always confirms: it contributes 0 bits) and/or creating without
        // a print template (audit G02/H2): name the risk, send nothing yet.
        if (!confirmedRisks) {
            val risks = mutableListOf<String>()
            val assessment = CredentialStrength.assessUm(
                pattern = namePattern,
                totalLength = len,
                prefixLength = cleanPrefix.length,
                suffixLength = cleanSuffix.length,
                cardType = cardType,
                excludedChars = excluded
            )
            assessment.warningAr()?.let { risks += it }
            // A 4-digit (or otherwise short) password stays weak even when
            // a long random username lifts the combined total: the name is
            // printed and known, so it must not hide the password's bits.
            if (assessment.warningAr() == null) {
                BatchCredentialChange.generationPasswordWarningAr(
                    cardType, excluded,
                )?.let { risks += it }
            }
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
              dialogScope.launch(Dispatchers.Default) {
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
                val coreLength = nameLength - cleanPrefix.length - cleanSuffix.length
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
                if (!CredentialStrength.hasEnoughUmCombinations(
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
                val uniqueUsernames = usedUsernames
                val generatedUsers = ArrayList<UserManagerUser>(requestedCount)
                var attempts = 0
                val maxAttempts = requestedCount * 100
                while (generatedUsers.size < requestedCount && attempts < maxAttempts) {
                    attempts++
                    val uname = generateCardCode(
                        prefix = cleanPrefix,
                        suffix = cleanSuffix,
                        length = nameLength,
                        pattern = namePattern,
                        excludedChars = excluded
                    )
                    if (!uniqueUsernames.add(uname)) continue
                    val pwd = when (cardType) {
                        CredentialStrength.UM_CARD_TYPE_EMPTY -> ""
                        CredentialStrength.UM_CARD_TYPE_SAME_AS_USERNAME -> uname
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
                    generatedUsers.add(
                        UserManagerUser(
                            username = uname,
                            password = pwd,
                            profile = profileName,
                            active = true,
                            uptimeUsed = "0s",
                            downloadLimit = "unlimited"
                        )
                    )
                }
                if (generatedUsers.size != requestedCount) {
                    isGenerating = false
                    AppFeedback.error("تعذر إنشاء $requestedCount اسمًا فريدًا؛ زد طول الاسم أو غيّر نمطه.")
                    return@launch
                }

                val batchCode = "BATCH-${UUID.randomUUID()}"
                val snapshot = BatchSubmissionSnapshot(
                    profileName = profileName,
                    pricePerCard = freshPrice,
                    prefix = cleanPrefix,
                    posName = posName,
                    showPosOnCard = showPos,
                    templateName = templateName,
                    users = generatedUsers.toList()
                )

                // Send to router via ViewModel
                viewModel.batchAddUserManagerUsers(
                    users = snapshot.users,
                    batchName = batchCode,
                    onSuccess = { created ->
                        val newRecord = GeneratedBatchRecord(
                            batchId = batchCode,
                            date = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date()),
                            profileName = snapshot.profileName,
                            count = created.size,
                            pricePerCard = snapshot.pricePerCard,
                            prefix = snapshot.prefix,
                            cards = created
                        )
                        onInsertBatch(newRecord)
                        isGenerating = false
                        partialNotification = null
                        successNotification = "تم توليد وإضافة ${created.size} كرت بنجاح في راوتر المايكروتيك!"
                        previewBatchForPrint = newRecord
                        previewBatchUsers = created
                        previewBatchTemplateName = snapshot.templateName
                        previewBatchShowPosOnCard = snapshot.showPosOnCard
                    },
                    onError = { err, created ->
                        isGenerating = false
                        // Partial failure: the accepted cards get the same
                        // immediate preview as a full success, and the
                        // banner names the failed cards with their reasons
                        // (the repository error already lists them).
                        if (created.isNotEmpty()) {
                            val partialRecord = GeneratedBatchRecord(
                                batchId = batchCode,
                                date = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date()),
                                profileName = snapshot.profileName,
                                count = created.size,
                                pricePerCard = snapshot.pricePerCard,
                                prefix = snapshot.prefix,
                                cards = created
                            )
                            onInsertBatch(partialRecord)
                            previewBatchForPrint = partialRecord
                            previewBatchUsers = created
                            previewBatchTemplateName = snapshot.templateName
                            previewBatchShowPosOnCard = snapshot.showPosOnCard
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

        // Freeze every input the sync continuation will use.
        val profileName = selectedProfileName
        val posName = selectedPos
        val showPos = showPosOnCard
        val templateName = linkedTemplateName
        val users = parsed.users.map { (u, p) ->
            UserManagerUser(
                username = u,
                password = p,
                profile = profileName,
                active = true,
                uptimeUsed = "0s",
                downloadLimit = "unlimited"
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
                    users = users.toList()
                )
                viewModel.batchAddUserManagerUsers(
                    users = snapshot.users,
                    batchName = batchId,
                    onSuccess = { created ->
                        val record = GeneratedBatchRecord(
                            batchId = batchId,
                            date = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault()).format(Date()),
                            profileName = snapshot.profileName,
                            count = created.size,
                            pricePerCard = snapshot.pricePerCard,
                            prefix = snapshot.prefix,
                            cards = created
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
                        isImporting = false
                    },
                    onError = { err, created ->
                        isImporting = false
                        // Partial failure gets the same immediate preview/banner
                        // treatment as creation (accepted cards + named failures).
                        if (created.isNotEmpty()) {
                            val partialRecord = GeneratedBatchRecord(
                                batchId = batchId,
                                date = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault()).format(Date()),
                                profileName = snapshot.profileName,
                                count = created.size,
                                pricePerCard = snapshot.pricePerCard,
                                prefix = snapshot.prefix,
                                cards = created
                            )
                            onInsertBatch(partialRecord)
                            previewBatchForPrint = partialRecord
                            previewBatchUsers = created
                            previewBatchTemplateName = snapshot.templateName
                            previewBatchShowPosOnCard = snapshot.showPosOnCard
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
        val drift = batch.credentialDrift(userManagerUsers)
        if (!batch.credentialsStale && drift.isEmpty()) return false
        if (credentialWarningConfirmedId == batch.batchId) return false
        pendingCredentialWarningBatch = batch
        return true
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Dialog(
            onDismissRequest = { if (!controlsLocked) onDismiss() },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF0F4F8)),
                color = Color(0xFFF0F4F8)
            ) {
                Scaffold(
                    topBar = {
                        // Top Luxury Header with NetCraft TK Branding
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(4.dp),
                            color = Color.White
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
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Brand.border,
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable(enabled = !controlsLocked) { onDismiss() }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                    contentDescription = "الرجوع",
                                                    tint = Brand.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }

                                        Text(
                                            text = "إضافة وتوليد كروت يوزرمانجر",
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = Brand.primary
                                        )
                                    }

                                    // Left: System Brand Badge
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Brand.infoContainer
                                    ) {
                                        Text(
                                            text = "NetCraft",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Brand.accent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                // Top Tabs Bar: [إنشاء دفعة | استيراد دفعة] - Matching Screenshot
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color.White)
                                        .padding(horizontal = 16.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    // Tab 1: إنشاء دفعة
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable(enabled = !controlsLocked) { selectedTopTab = 0 }
                                            .padding(vertical = 8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.AddCard,
                                                contentDescription = null,
                                                tint = if (selectedTopTab == 0) Brand.primary else Color(0xFF94A3B8),
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = "إنشاء دفعة",
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = if (selectedTopTab == 0) Brand.primary else Color(0xFF94A3B8)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(3.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(
                                                    if (selectedTopTab == 0) Brand.primary else Color.Transparent
                                                )
                                        )
                                    }

                                    // Tab 2: استيراد دفعة
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable(enabled = !controlsLocked) { selectedTopTab = 1 }
                                            .padding(vertical = 8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.UploadFile,
                                                contentDescription = null,
                                                tint = if (selectedTopTab == 1) Brand.primary else Color(0xFF94A3B8),
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = "استيراد دفعة",
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = if (selectedTopTab == 1) Brand.primary else Color(0xFF94A3B8)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(3.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(
                                                    if (selectedTopTab == 1) Brand.primary else Color.Transparent
                                                )
                                        )
                                    }
                                }
                                HorizontalDivider(color = Brand.border, thickness = 1.dp)
                            }
                        }
                    },
                    containerColor = Brand.surfaceSubtle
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
                                        color = Brand.successContainer,
                                        border = BorderStroke(1.dp, Color(0xFF86EFAC)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = null,
                                                    tint = Color(0xFF15803D),
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Text(
                                                    text = successNotification!!,
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Brand.onSuccessContainer
                                                )
                                            }
                                            if (previewBatchForPrint != null && previewBatchUsers.isNotEmpty()) {
                                                TextButton(
                                                    onClick = { showInAppPrintPreview = true },
                                                    enabled = !controlsLocked,
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                ) {
                                                    Icon(Icons.Filled.Print, contentDescription = null, tint = Brand.onSuccessContainer)
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("معاينة وطباعة", fontFamily = CairoFontFamily, color = Brand.onSuccessContainer)
                                                }
                                            }
                                            IconButton(
                                                onClick = { successNotification = null },
                                                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                            ) {
                                                Icon(Icons.Filled.Close, contentDescription = "إغلاق إشعار النجاح", tint = Brand.onSuccessContainer, modifier = Modifier.size(16.dp))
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
                                        color = Brand.warningContainer,
                                        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.WarningAmber,
                                                    contentDescription = null,
                                                    tint = Brand.warning,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Text(
                                                    text = partialNotification!!,
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Brand.onWarningContainer
                                                )
                                            }
                                            if (previewBatchForPrint != null && previewBatchUsers.isNotEmpty()) {
                                                TextButton(
                                                    onClick = { showInAppPrintPreview = true },
                                                    enabled = !controlsLocked,
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                ) {
                                                    Icon(Icons.Filled.Print, contentDescription = null, tint = Brand.onWarningContainer)
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("معاينة وطباعة", fontFamily = CairoFontFamily, color = Brand.onWarningContainer)
                                                }
                                            }
                                            IconButton(
                                                onClick = { partialNotification = null },
                                                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                            ) {
                                                Icon(Icons.Filled.Close, contentDescription = "إغلاق إشعار الفشل الجزئي", tint = Brand.onWarningContainer, modifier = Modifier.size(16.dp))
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
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, Brand.border),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                                    tint = Brand.accent,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = "خيارات الباقة",
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = Brand.textPrimary
                                                )
                                            }
                                        }

                                        HorizontalDivider(color = Brand.surfaceSubtle)

                                        // باقات اليوزارمنجر (Selector with EQ Icon & '+' button)
                                        Text(
                                            text = "باقات اليوزارمنجر",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = Brand.textSecondary,
                                            fontWeight = FontWeight.Medium
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            // EQ Icon Box
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Brand.surfaceSubtle,
                                                modifier = Modifier.size(44.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Equalizer,
                                                        contentDescription = null,
                                                        tint = Brand.primary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }

                                            // Dropdown Button
                                            Box(modifier = Modifier.weight(1f)) {
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = Color.White,
                                                    border = BorderStroke(1.dp, Brand.borderStrong),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(46.dp)
                                                        .clickable(enabled = !controlsLocked) { profileDropdownExpanded = true }
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .padding(horizontal = 12.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = selectedProfileName,
                                                            fontFamily = CairoFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 13.sp,
                                                            color = Brand.textPrimary
                                                        )
                                                        Icon(
                                                            imageVector = Icons.Filled.UnfoldMore,
                                                            contentDescription = null,
                                                            tint = Brand.textMuted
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
                                                        userManagerProfiles.forEach { prof ->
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
                                                color = Color.White,
                                                border = BorderStroke(1.dp, Brand.primary),
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clickable(enabled = !controlsLocked) { showAddProfileDialog = true }
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Add,
                                                        contentDescription = "إضافة باقة",
                                                        tint = Brand.primary,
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
                                            color = Brand.textSecondary,
                                            fontWeight = FontWeight.Medium
                                        )

                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Brand.surfaceSubtle,
                                            border = BorderStroke(1.dp, Brand.border),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(46.dp)
                                                .clickable(enabled = !controlsLocked) { showLinkTemplateDialog = true }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = linkedTemplateName.ifEmpty { "-" },
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (linkedTemplateName.isNotEmpty()) Brand.primary else Color(0xFF94A3B8)
                                                )
                                                Text(
                                                    text = "تغيير القالب",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 11.sp,
                                                    color = Brand.accent,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        // نقطة البيع (POS Selector)
                                        Text(
                                            text = "نقطة البيع",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = Brand.textSecondary,
                                            fontWeight = FontWeight.Medium
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            // Store Icon Box
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Brand.surfaceSubtle,
                                                modifier = Modifier.size(44.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Storefront,
                                                        contentDescription = null,
                                                        tint = Brand.primary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }

                                            // Dropdown Button
                                            Box(modifier = Modifier.weight(1f)) {
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = Color.White,
                                                    border = BorderStroke(1.dp, Brand.borderStrong),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(46.dp)
                                                        .clickable(enabled = !controlsLocked) { posDropdownExpanded = true }
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .padding(horizontal = 12.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = selectedPos,
                                                            fontFamily = CairoFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 13.sp,
                                                            color = Brand.textPrimary
                                                        )
                                                        Icon(
                                                            imageVector = Icons.Filled.UnfoldMore,
                                                            contentDescription = null,
                                                            tint = Brand.textMuted
                                                        )
                                                    }
                                                }

                                                DropdownMenu(
                                                    expanded = posDropdownExpanded && !controlsLocked,
                                                    onDismissRequest = { posDropdownExpanded = false }
                                                ) {
                                                    posList.forEach { pos ->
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
                                                color = Color.White,
                                                border = BorderStroke(1.dp, Brand.primary),
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clickable(enabled = !controlsLocked) { showAddPosDialog = true }
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Add,
                                                        contentDescription = "إضافة نقطة بيع",
                                                        tint = Brand.primary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }

                                        // Checkbox: إظهار نقطة البيع على الكرت
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(enabled = !controlsLocked) { showPosOnCard = !showPosOnCard }
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Text(
                                                text = "إظهار نقطة البيع على الكرت",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFF334155)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Checkbox(
                                                checked = showPosOnCard,
                                                enabled = !controlsLocked,
                                                onCheckedChange = { showPosOnCard = it },
                                                colors = CheckboxDefaults.colors(checkedColor = Brand.primary)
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
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, Brand.border),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        // صنف الكرت (Card Password Type)
                                        Text(
                                            text = "صنف الكرت",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = Brand.textSecondary,
                                            fontWeight = FontWeight.Medium
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            // Password Key Icon Box
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Brand.surfaceSubtle,
                                                modifier = Modifier.size(44.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Password,
                                                        contentDescription = null,
                                                        tint = Brand.primary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }

                                            // Dropdown Button
                                            Box(modifier = Modifier.weight(1f)) {
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = Color.White,
                                                    border = BorderStroke(1.dp, Brand.borderStrong),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(46.dp)
                                                        .clickable(enabled = !controlsLocked) { cardTypeDropdownExpanded = true }
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .padding(horizontal = 12.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = selectedCardType,
                                                            fontFamily = CairoFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 13.sp,
                                                            color = Brand.textPrimary
                                                        )
                                                        Icon(
                                                            imageVector = Icons.Filled.UnfoldMore,
                                                            contentDescription = null,
                                                            tint = Brand.textMuted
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

                                        // نمط الاسم و عدد (Row with Name Pattern & Username Length)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            // نمط الاسم (Pattern Selector)
                                            Column(modifier = Modifier.weight(0.68f)) {
                                                Text(
                                                    text = "نمط الاسم",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 12.sp,
                                                    color = Brand.textSecondary,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Box(modifier = Modifier.fillMaxWidth()) {
                                                    Surface(
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = Color.White,
                                                        border = BorderStroke(1.dp, Brand.borderStrong),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(46.dp)
                                                            .clickable(enabled = !controlsLocked) { namePatternDropdownExpanded = true }
                                                    ) {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxSize()
                                                                .padding(horizontal = 12.dp),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = selectedNamePattern,
                                                                fontFamily = CairoFontFamily,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 13.sp,
                                                                color = Brand.textPrimary
                                                            )
                                                            Icon(
                                                                imageVector = Icons.Filled.ArrowDropDown,
                                                                contentDescription = null,
                                                                tint = Brand.textMuted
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
                                                    color = Brand.textSecondary,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                OutlinedTextField(
                                                    value = nameLengthInput,
                                                    onValueChange = { nameLengthInput = it },
                                                    enabled = !controlsLocked,
                                                    singleLine = true,
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(52.dp),
                                                    shape = RoundedCornerShape(10.dp),
                                                    textStyle = LocalTextStyle.current.copy(
                                                        fontFamily = CairoFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        textAlign = TextAlign.Center
                                                    )
                                                )
                                            }
                                        }

                                        // عدد الصفحات (Pages Count)
                                        Text(
                                            text = "عدد الصفحات (محسوب من عدد الكروت)",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = Brand.textSecondary,
                                            fontWeight = FontWeight.Medium
                                        )
                                        OutlinedTextField(
                                            value = pageCountDisplay,
                                            onValueChange = {},
                                            readOnly = true,
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp),
                                            placeholder = { Text("1 صفحة A4 ($cardsPerPage كرت)", fontFamily = CairoFontFamily, fontSize = 12.sp) }
                                        )

                                        // عدد الكروت (Cards Count)
                                        Text(
                                            text = "عدد الكروت",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = Brand.textSecondary,
                                            fontWeight = FontWeight.Medium
                                        )
                                        OutlinedTextField(
                                            value = cardCountInput,
                                            onValueChange = { cardCountInput = it },
                                            enabled = !controlsLocked,
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp),
                                            placeholder = { Text("مثلاً 51 أو 650", fontFamily = CairoFontFamily, fontSize = 12.sp) }
                                        )

                                        // نهاية الكرت (Suffix)
                                        Text(
                                            text = "نهاية الكرت",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = Brand.textSecondary,
                                            fontWeight = FontWeight.Medium
                                        )
                                        OutlinedTextField(
                                            value = cardSuffixInput,
                                            onValueChange = { cardSuffixInput = it },
                                            enabled = !controlsLocked,
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp),
                                            placeholder = { Text("نهاية اختيارية (مثلاً 99)", fontFamily = CairoFontFamily, fontSize = 12.sp) }
                                        )

                                        // بداية الكرت (Prefix)
                                        Text(
                                            text = "بداية الكرت",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = Brand.textSecondary,
                                            fontWeight = FontWeight.Medium
                                        )
                                        OutlinedTextField(
                                            value = cardPrefixInput,
                                            onValueChange = { cardPrefixInput = it },
                                            enabled = !controlsLocked,
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp),
                                            placeholder = { Text("بادئة اختيارية (مثلاً TK أو 77)", fontFamily = CairoFontFamily, fontSize = 12.sp) }
                                        )

                                        // استبعاد حرف/رقم (Exclude Ambiguous Characters)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(enabled = !controlsLocked) { excludeCharEnabled = !excludeCharEnabled }
                                                .padding(vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Text(
                                                text = "استبعاد حرف/رقم",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFF334155)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Checkbox(
                                                checked = excludeCharEnabled,
                                                enabled = !controlsLocked,
                                                onCheckedChange = { excludeCharEnabled = it },
                                                colors = CheckboxDefaults.colors(checkedColor = Brand.primary)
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
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(
                                                1.dp,
                                                if (similarActive) Brand.success else Brand.accent
                                            )
                                        ) {
                                            if (similarActive) {
                                                Icon(
                                                    Icons.Filled.CheckCircle,
                                                    contentDescription = null,
                                                    tint = Brand.success,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                            }
                                            Text(
                                                text = "استبعاد المتشابهات (${CredentialStrength.SIMILAR_CHARS})",
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = if (similarActive) Brand.success else Brand.accent
                                            )
                                        }

                                        if (excludeCharEnabled) {
                                            OutlinedTextField(
                                                value = excludedCharInput,
                                                onValueChange = { excludedCharInput = it },
                                            enabled = !controlsLocked,
                                                singleLine = true,
                                                placeholder = { Text("أحرف مستبعدة (مثال: 0O1Il)", fontFamily = CairoFontFamily, fontSize = 12.sp) },
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Credential strength (audit G02): live entropy estimate;
                            // weak configurations require explicit confirmation.
                            item {
                                val parsedLength = nameLengthInput.toAsciiDigits().toIntOrNull()
                                val assessment = parsedLength?.let { len ->
                                    CredentialStrength.assessUm(
                                        pattern = selectedNamePattern,
                                        totalLength = len,
                                        prefixLength = cardPrefixInput.toAsciiDigits().length,
                                        suffixLength = cardSuffixInput.toAsciiDigits().length,
                                        cardType = selectedCardType,
                                        excludedChars = if (excludeCharEnabled) {
                                            excludedCharInput.toAsciiDigits().toSet()
                                        } else {
                                            emptySet()
                                        }
                                    )
                                }
                                // Password-alone weakness counts too: a
                                // 4-digit password is weak even when a
                                // long username lifts the combined total.
                                val passwordWeak = BatchCredentialChange
                                    .generationPasswordRequiresConfirmation(
                                        selectedCardType,
                                        if (excludeCharEnabled) {
                                            excludedCharInput.toAsciiDigits().toSet()
                                        } else {
                                            emptySet()
                                        }
                                    )
                                val weak = assessment?.requiresConfirmation == true ||
                                    passwordWeak
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (weak) Color(0xFFFFFBEB) else Color(0xFFF0FDF4),
                                    border = BorderStroke(
                                        1.dp,
                                        if (weak) Color(0xFFFDE68A) else Color(0xFFBBF7D0)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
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
                                            color = if (weak) Brand.onWarningContainer else Brand.onSuccessContainer
                                        )
                                        Text(
                                            text = when (selectedCardType) {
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
                                            color = if (weak) Brand.onWarningContainer else Color(0xFF15803D)
                                        )
                                    }
                                }
                            }

                            // Live shape-only preview: updates with every
                            // spec change, never a real credential.
                            item {
                                val sample = SampleCardPreview.sample(
                                    prefix = cardPrefixInput.trim(),
                                    suffix = cardSuffixInput.trim(),
                                    totalLength = nameLengthInput.toAsciiDigits().toIntOrNull()
                                        ?: CredentialStrength.UM_DEFAULT_NAME_LENGTH,
                                    namePattern = selectedNamePattern,
                                    cardType = selectedCardType,
                                )
                                LiveCardPreview(
                                    username = sample.username,
                                    password = sample.passwordDisplay,
                                    profile = selectedProfileName,
                                    previewOnly = true,
                                )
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
                                    colors = ButtonDefaults.buttonColors(containerColor = Brand.primary),
                                    shape = RoundedCornerShape(12.dp),
                                    enabled = !controlsLocked
                                ) {
                                    if (isGenerating) {
                                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("جاري توليد الكروت في الراوتر...", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, color = Color.White)
                                    } else {
                                        Icon(imageVector = Icons.Filled.AddCard, contentDescription = null, tint = Color.White)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("اضافة +", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                                    }
                                }
                            }

                            // 4. قالب الطباعة Status Card (Matching Screenshot 2)
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, Brand.border),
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
                                                    tint = Brand.accent,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = "قالب الطباعة",
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = Brand.textPrimary
                                                )
                                            }
                                        }

                                        HorizontalDivider(color = Brand.surfaceSubtle)

                                        if (linkedTemplateName.isEmpty() || linkedTemplateName == "-") {
                                            // Warning Banner matching screenshot
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.WarningAmber,
                                                    contentDescription = null,
                                                    tint = Brand.warning,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Text(
                                                    text = "الباقة \"$selectedProfileName\" غير مرتبطة بقالب طباعة. الإنشاء بلا قالب يتطلب تأكيداً صريحاً، ولن تُطبع الدفعة إلا بعد ربط قالب بباقة الدفعة نفسها.",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 12.sp,
                                                    color = Brand.textMuted,
                                                    lineHeight = 18.sp
                                                )
                                            }

                                            OutlinedButton(
                                                onClick = { showLinkTemplateDialog = true },
                                                enabled = !controlsLocked,
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, Brand.accent)
                                            ) {
                                                Text("ربط الباقة الآن", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, color = Brand.accent)
                                            }
                                        } else {
                                            // Linked Template Active Status
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = Color(0xFFF0FDF4),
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
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Brand.success, modifier = Modifier.size(20.dp))
                                                        Column {
                                                            Text(
                                                                text = "قالب الطباعة المرتبط: $linkedTemplateName",
                                                                fontFamily = CairoFontFamily,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 12.sp,
                                                                color = Brand.onSuccessContainer
                                                            )
                                                            Text(
                                                                text = "$templateCols أعمدة × $templateRows صفوف ($cardsPerPage كرت في الورقة)",
                                                                fontFamily = CairoFontFamily,
                                                                fontSize = 11.sp,
                                                                color = Color(0xFF15803D)
                                                            )
                                                        }
                                                    }

                                                    TextButton(onClick = { showLinkTemplateDialog = true }, enabled = !controlsLocked) {
                                                        Text("تغيير", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, color = Brand.primary)
                                                    }
                                                }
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
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, Brand.border),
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
                                                    tint = Brand.accent,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = "آخر دفعات يوزارمنجر",
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = Brand.textPrimary
                                                )
                                            }

                                            Text(
                                                text = "${batchRecords.size} دفعات",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 11.sp,
                                                color = Brand.textMuted
                                            )
                                        }

                                        // Table Header (Matching Screenshot: الحالة | الباقة | التاريخ | العدد | الدفعة)
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Brand.primary,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp, vertical = 8.dp),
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
                                                Text("لا توجد دفعات مسجلة حالياً", fontFamily = CairoFontFamily, color = Color(0xFF94A3B8), fontSize = 12.sp)
                                            }
                                        } else {
                                            batchRecords.forEach { batch ->
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = Brand.surfaceSubtle,
                                                    border = BorderStroke(1.dp, Brand.border),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(modifier = Modifier.padding(8.dp)) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(text = batch.batchId, fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Brand.textPrimary, modifier = Modifier.weight(0.2f), textAlign = TextAlign.Center)
                                                            Text(text = "${batch.count}", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Brand.accent, modifier = Modifier.weight(0.15f), textAlign = TextAlign.Center)
                                                            Text(text = batch.date.substringBefore(" "), fontFamily = CairoFontFamily, fontSize = 10.sp, color = Brand.textMuted, modifier = Modifier.weight(0.28f), textAlign = TextAlign.Center)
                                                            Text(text = batch.profileName, fontFamily = CairoFontFamily, fontSize = 10.sp, color = Color(0xFF334155), modifier = Modifier.weight(0.22f), textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                            Surface(
                                                                shape = RoundedCornerShape(4.dp),
                                                                color = Brand.successContainer,
                                                                modifier = Modifier.weight(0.15f)
                                                            ) {
                                                                Text(text = "جاهز", fontFamily = CairoFontFamily, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Brand.onSuccessContainer, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 2.dp))
                                                            }
                                                        }

                                                        if (batch.credentialsStale ||
                                                            batch.credentialDrift(userManagerUsers).isNotEmpty()
                                                        ) {
                                                            Text(
                                                                text = "⚠️ اعتماد هذه الدفعة تغيّر أو غير مؤكد؛ الطباعة/التصدير يحتاج تأكيد تحقق وسيستخدم اعتماد الراوتر الحالي لا السجل القديم",
                                                                fontFamily = CairoFontFamily,
                                                                fontSize = 11.sp,
                                                                color = Brand.onWarningContainer
                                                            )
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
                                                                    CardPrintAndExportHelper.printVoucherBatchDirectly(
                                                                        context = context,
                                                                        batch = batch,
                                                                        users = usersForBatch,
                                                                        config = templateCfg.copy(posConfig = templateCfg.posConfig.copy(visible = templateCfg.posConfig.visible && showPosOnCard))
                                                                    )
                                                                    viewModel.markBatchPrinted(batch.batchId)
                                                                    reprintConfirmedId = null
                                                                    credentialWarningConfirmedId = null
                                                                    if (batch.credentialsStale) {
                                                                        viewModel.repository.clearStaleBatch(batch.batchId)
                                                                    }
                                                                },
                                                                enabled = !controlsLocked,
                                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                            ) {
                                                                Icon(Icons.Filled.Print, contentDescription = null, tint = Brand.primary, modifier = Modifier.size(16.dp))
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Text("معاينة وطباعة", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Brand.primary)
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
                                                                    CardPrintAndExportHelper.saveBatchAsPdf(
                                                                        context = context,
                                                                        batch = batch,
                                                                        users = usersForBatch,
                                                                        config = templateCfg.copy(posConfig = templateCfg.posConfig.copy(visible = templateCfg.posConfig.visible && showPosOnCard)),
                                                                        onComplete = {}
                                                                    )
                                                                },
                                                                enabled = !controlsLocked,
                                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                            ) {
                                                                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = Brand.error, modifier = Modifier.size(16.dp))
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Text("تصدير PDF", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Brand.error)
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
                                                                        posName = selectedPos
                                                                    )
                                                                },
                                                                enabled = !controlsLocked,
                                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                            ) {
                                                                Icon(Icons.Filled.TableChart, contentDescription = null, tint = Brand.success, modifier = Modifier.size(16.dp))
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Text("تصدير Excel", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Brand.success)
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
                                                                        posName = selectedPos
                                                                    )
                                                                },
                                                                enabled = !controlsLocked,
                                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                            ) {
                                                                Icon(Icons.Filled.FileDownload, contentDescription = null, tint = Brand.accent, modifier = Modifier.size(16.dp))
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Text("تصدير CSV", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Brand.accent)
                                                            }

                                                            // 5. Delete Batch
                                                            IconButton(
                                                                onClick = { pendingDeleteBatch = batch },
                                                                enabled = !controlsLocked,
                                                                modifier = Modifier.size(28.dp)
                                                            ) {
                                                                Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف", tint = Brand.error, modifier = Modifier.size(16.dp))
                                                            }
                                                        }
                                                    }
                                                }
                                            }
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
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                                        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "دفعات قديمة بلا هوية راوتر مؤكدة (${legacyBatchRecords.size})",
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = Brand.onWarningContainer
                                            )
                                            Text(
                                                text = "هذه الدفعات سُجّلت قبل ربط السجل بهوية الراوتر (المضيف فقط)، لذلك لا تُعرض ضمن دفعات الراوتر الحالي ولا يمكن طباعتها من هنا. راجعها واحذف ما لا يلزمك.",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 11.sp,
                                                color = Color(0xFF78350F),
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
                                                        color = Color(0xFF451A03),
                                                        modifier = Modifier.weight(1f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    IconButton(
                                                        onClick = { pendingDeleteBatch = batch },
                                                        enabled = !controlsLocked,
                                                        modifier = Modifier.size(28.dp)
                                                    ) {
                                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف دفعة قديمة", tint = Brand.error, modifier = Modifier.size(16.dp))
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
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item {
                                Spacer(modifier = Modifier.height(10.dp))
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, Brand.border)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = "استيراد كروت من ملف أو نص",
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = Brand.primary
                                        )
                                        Text(
                                            text = "الصق أسطر الكروت بصيغة: اسم_المستخدم,كلمة_المرور. السطر باسم فقط يعني كلمة مرور فارغة (بدون كلمة مرور) بعد تأكيد صريح، لا كلمة تساوي الاسم. قبل الإنشاء تُزامَن الباقات والكروت من الراوتر ويُفحص التصادم والضعف:",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = Brand.textMuted
                                        )

                                        OutlinedTextField(
                                            value = importRawText,
                                            onValueChange = { importRawText = it },
                                            enabled = !controlsLocked,
                                            modifier = Modifier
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
                                            colors = ButtonDefaults.buttonColors(containerColor = Brand.primary),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            if (isImporting) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                                            else Icon(Icons.Filled.CloudUpload, contentDescription = null)
                                            Spacer(modifier = Modifier.width(8.dp))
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
        val availableTemplates = savedDesigns.map { it.name }.filter { it.isNotBlank() }.distinct()

        AlertDialog(
            onDismissRequest = { showLinkTemplateDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Palette, contentDescription = null, tint = Brand.primary)
                    Text("ربط الباقة بقالب الطباعة", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "اختر القالب الذي ترغب بربطه مع الباقة \"$selectedProfileName\":",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = Brand.textMuted
                    )

                    if (availableTemplates.isEmpty()) {
                        Text(
                            text = "لا توجد تصاميم محفوظة. أنشئ قالبًا واحفظه أولًا من شاشة تصاميم الكروت.",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = Brand.textMuted
                        )
                    } else {
                        availableTemplates.forEach { tmpl ->
                            val isSelected = linkedTemplateName == tmpl
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !controlsLocked) {
                                        savedDesigns.firstOrNull { it.name == tmpl }?.let { design ->
                                            CardPrintAndExportHelper.saveDesignAsTemplate(context, design)
                                        }
                                        linkedTemplateName = tmpl
                                        sharedPrefs.edit { putString("${selectedProfileName}_template", tmpl) }
                                        showLinkTemplateDialog = false
                                        AppFeedback.success("تم ربط الباقة $selectedProfileName بقالب التصميم $tmpl")
                                    },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) Brand.primary else Brand.border
                                ),
                                colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFFF0FDF4) else Color.White)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(text = tmpl, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Brand.textPrimary)
                                        Text(text = "تصميم محفوظ في شاشة تصاميم الكروت", fontFamily = CairoFontFamily, fontSize = 10.sp, color = Brand.textMuted)
                                    }
                                    if (isSelected) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Brand.success, modifier = Modifier.size(20.dp))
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
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.primary)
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
                    onValueChange = { newPosInput = it },
                    enabled = !controlsLocked,
                    label = { Text("اسم نقطة البيع أو المتجر", fontFamily = CairoFontFamily) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPosInput.isNotBlank()) {
                            posList = posList + newPosInput.trim()
                            selectedPos = newPosInput.trim()
                            newPosInput = ""
                            showAddPosDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.primary)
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
                        onValueChange = { newProfileNameInput = it },
                    enabled = !controlsLocked,
                        label = { Text("اسم الباقة (مثلاً: باقة 2000 د.ع)", fontFamily = CairoFontFamily) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = newProfilePriceInput,
                        onValueChange = { newProfilePriceInput = it },
                    enabled = !controlsLocked,
                        label = { Text("السعر (د.ع)", fontFamily = CairoFontFamily) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newProfileNameInput.isNotBlank()) {
                            val profName = newProfileNameInput.trim()
                            val price = newProfilePriceInput.toIntOrNull() ?: 0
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
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.primary)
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
                        if (action == "import") {
                            startImportBatch(confirmedRisks = true)
                        } else {
                            startCreateBatch(confirmedRisks = true)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.warning)
                ) {
                    Text(
                        if (action == "import") "استيراد رغم ذلك" else "إنشاء رغم ذلك",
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
                    Text("حذف", color = Brand.error, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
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
        val drift = batch.credentialDrift(userManagerUsers)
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
                        if (drift.isNotEmpty()) {
                            "كروت مختلفة أو مفقودة من قائمة الراوتر الحالية: " +
                                drift.take(10).joinToString("، ") +
                                if (drift.size > 10) "؛ و${drift.size - 10} كرتاً آخر" else ""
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

    // --- NATIVE PRINT PREVIEW TRIGGER ---
    if (showInAppPrintPreview && previewBatchForPrint != null) {
        LaunchedEffect(previewBatchForPrint, previewBatchTemplateName, showInAppPrintPreview) {
            val batch = previewBatchForPrint!!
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
            val cfg = loadedCfg.copy(
                posConfig = loadedCfg.posConfig.copy(
                    visible = loadedCfg.posConfig.visible && previewBatchShowPosOnCard
                )
            )
            CardPrintAndExportHelper.printVoucherBatchDirectly(
                context = context,
                batch = batch,
                users = previewBatchUsers,
                config = cfg
            )
            viewModel.markBatchPrinted(batch.batchId)
            showInAppPrintPreview = false
        }
    }
}

// -------------------------------------------------------------
// Generator Helpers — card codes use a cryptographically secure
// SecureRandom so voucher credentials cannot be predicted.
// -------------------------------------------------------------
private val secureRandom = java.security.SecureRandom()

private fun cardCodeCharacterPool(pattern: String, excludedChars: Set<Char>): String =
    CredentialStrength.umUsernamePool(pattern, excludedChars)

private fun generateCardCode(
    prefix: String,
    suffix: String,
    length: Int,
    pattern: String,
    excludedChars: Set<Char>
): String {
    val cleanPrefix = prefix.toAsciiDigits()
    val cleanSuffix = suffix.toAsciiDigits()
    val allowedLength = (length - cleanPrefix.length - cleanSuffix.length)
        .coerceAtLeast(CredentialStrength.UM_MIN_CORE_LENGTH)
    val pool = cardCodeCharacterPool(pattern, excludedChars)
    require(pool.isNotEmpty()) { "No available username characters" }
    val core = (1..allowedLength).map { pool[secureRandom.nextInt(pool.length)] }.joinToString("")
    return "$cleanPrefix$core$cleanSuffix"
}

private fun generateRandomAlphaNumeric(length: Int, excludedChars: Set<Char>): String =
    generateRandomFromPool(
        CredentialStrength.ALPHANUMERIC_POOL.filter { it !in excludedChars },
        length
    )

/** Uniform SecureRandom string over [pool]; leading zeros are kept. */
internal fun generateRandomFromPool(pool: String, length: Int): String {
    require(pool.isNotEmpty()) { "No available password characters" }
    require(length > 0) { "Password length must be positive" }
    return (1..length).map { pool[secureRandom.nextInt(pool.length)] }.joinToString("")
}

/** Detailed result of parsing pasted import rows. */
internal data class ImportedBatchParse(
    val users: List<Pair<String, String>>,
    /** Lines with a username but no password field: imported as EMPTY
     *  password only after explicit confirmation, never user=password. */
    val bareUsernames: List<String>,
    val duplicateUsernames: List<String>,
    /** Named invalid lines (username + reason), never silently dropped. */
    val invalidLines: List<String>,
)

/**
 * Parses imported batch rows (`username,password`).
 *
 * RouterOS v6 exports User Manager rows as username,password. Accept
 * comma/semicolon/tab separators, tolerate a UTF-8 BOM and quoted values,
 * and split only once so passwords may contain spaces.
 *
 * Empty-password contract: an explicit separator with a blank password
 * field (`username,`), our own export marker «بدون كلمة مرور», AND a bare
 * username with no separator all mean an intentionally empty password.
 * The bare form used to silently become user=password; it is now reported
 * in [ImportedBatchParse.bareUsernames] so the UI confirms it explicitly.
 * Duplicates and invalid lines are named, never silently dropped.
 */
internal fun parseImportedBatchUsersDetailed(rawText: String): ImportedBatchParse {
    val users = mutableListOf<Pair<String, String>>()
    val bare = mutableListOf<String>()
    val duplicates = mutableListOf<String>()
    val invalid = mutableListOf<String>()
    val seen = mutableSetOf<String>()
    rawText.lineSequence().forEach { rawLine ->
        val line = rawLine.trim().removePrefix("\uFEFF")
        if (line.isBlank() || line.startsWith("#")) return@forEach
        val hasSeparator = line.any { it == ',' || it == ';' || it == '\t' }
        val fields = if (hasSeparator) {
            line.split(Regex("[,;\\t]"), limit = 2)
        } else {
            line.split(Regex("\\s+"), limit = 2)
        }
        val username = fields.getOrNull(0)?.trim()?.trim('"', '\'').orEmpty()
        if (username.isBlank() || username.equals("username", ignoreCase = true)) {
            return@forEach
        }
        val rawPassword = fields.getOrNull(1)?.trim()?.trim('"', '\'')
        val isBare = !hasSeparator && rawPassword.isNullOrEmpty()
        val password = when {
            rawPassword == CredentialStrength.EMPTY_PASSWORD_DISPLAY ||
                rawPassword == "بدون كلمة سر" -> ""
            rawPassword.isNullOrEmpty() -> ""
            else -> rawPassword
        }
        when {
            username.any { it.isWhitespace() || it.isISOControl() } ->
                invalid += "$username: اسم المستخدم يحتوي مسافة أو حرف تحكم"
            username.length > 64 ->
                invalid += "$username: اسم المستخدم أطول من 64 حرفاً"
            password.length > 64 ->
                invalid += "$username: كلمة المرور أطول من 64 حرفاً"
            password.any { it.isISOControl() } ->
                invalid += "$username: كلمة المرور تحتوي حرف تحكم"
            password.isNotEmpty() && password.isBlank() ->
                invalid += "$username: كلمة المرور مسافات فقط"
            !seen.add(username) -> duplicates += username
            else -> {
                users += username to password
                if (isBare) bare += username
            }
        }
    }
    return ImportedBatchParse(users, bare, duplicates, invalid)
}

internal fun parseImportedBatchUsers(rawText: String): List<Pair<String, String>> =
    parseImportedBatchUsersDetailed(rawText).users
