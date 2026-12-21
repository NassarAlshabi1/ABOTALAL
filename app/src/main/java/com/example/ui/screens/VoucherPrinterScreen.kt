package com.example.ui.screens



import com.example.ui.components.AppFeedback
import com.example.ui.components.ParallelBatchProgressBar
import com.example.ui.components.ParallelSessionSelector
import java.util.Locale
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Path as AndroidPath
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.Paint as AndroidPaint
import android.graphics.Rect as AndroidRect
import android.graphics.RectF as AndroidRectF
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.HotspotUser
import com.example.data.model.UserManagerUser
import com.example.feature.print.CardPrintLayout
import com.example.domain.cards.CredentialStrength
import com.example.feature.print.VoucherBackgroundStore
import com.example.feature.print.VoucherHtmlPdfExporter
import com.example.feature.print.VoucherHtmlPrinter
import com.example.feature.print.VoucherHtmlTemplate
import com.example.domain.cards.VoucherPrintPolicy
import com.example.feature.print.VoucherHtmlWebViews
import com.example.feature.print.VoucherRenderer
import com.example.ui.viewmodel.MikroTikViewModel
import com.example.ui.theme.Brand
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.UUID
import kotlin.math.roundToInt

// Prevent accidental multi-thousand-card generations that would freeze the UI
// and saturate the router. The preview is additionally capped below.
private const val MAX_VOUCHERS_PER_BATCH = 500
private const val MAX_PREVIEW_VOUCHERS = 120

enum class VoucherMode {
    HOTSPOT,
    USER_MANAGER
}

enum class CardDesignTheme {
    CLASSIC_BLUE,
    ROYAL_GOLD,
    SHINY_PURPLE,
    MINIMAL_WHITE,
    CUSTOM_IMAGE
}

// Model representing cards to be generated and printed
data class TempVoucher(
    val username: String,
    val password: String,
    val profile: String,
    val securityCode: String,
    val bindOnFirstLogin: Boolean
)

/** Generation inputs the on-screen preview list was built from. */
private data class VoucherPreviewParams(
    val mode: VoucherMode,
    val profile: String,
    val quantity: Int,
    val prefix: String,
    val sequential: Boolean,
    val usernameLength: Int,
    val startSeqNum: Int,
    val passwordMode: VoucherPasswordMode,
    val numericPasswordLength: Int
)

/**
 * Immutable snapshot of one voucher batch, frozen when the operator presses
 * send: mode/profile/price/quantity/prefix/naming, the exact previewed
 * credentials, and the print template (styles, layout, renderer). Sync and
 * sending read only this snapshot, controls stay locked while it exists,
 * and print/export of the batch use its profile/price/template — changing
 * controls afterwards cannot relabel or reprice the sent batch (audit
 * G03/H3). Starting a new batch is the explicit way to unlock.
 */
private data class VoucherBatchSnapshot(
    val mode: VoucherMode,
    val profile: String,
    val price: Int,
    val quantity: Int,
    val prefix: String,
    val sequential: Boolean,
    val usernameLength: Int,
    val startSeqNum: Int,
    val passwordMode: VoucherPasswordMode,
    val numericPasswordLength: Int,
    val vouchers: List<TempVoucher>,
    val htmlStyle: VoucherHtmlTemplate.Style,
    val voucherStyle: VoucherCardStyle,
    val columns: Int,
    val limitPerPage: Int,
    val renderer: VoucherRenderer
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoucherPrinterScreen(
    viewModel: MikroTikViewModel,
    initialMode: VoucherMode = VoucherMode.HOTSPOT
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // 1. Service Profiles State
    val hotspotProfiles by viewModel.hotspotProfiles.collectAsState()
    val userManagerProfiles by viewModel.userManagerProfiles.collectAsState()
    val parallelSessions by viewModel.parallelVoucherSessions.collectAsState()
    val batchProgress by viewModel.batchProgress.collectAsState()

    // 2. Settings States
    var selectedMode by remember { mutableStateOf(initialMode) }
    var selectedProfile by remember { mutableStateOf("") }

    // Batch submission state. While a snapshot exists (syncing, sending, or
    // sent and awaiting print) every generation/design control is locked;
    // only print/export and "new batch" stay available.
    var isGeneratingAndAdding by remember { mutableStateOf(false) }
    var pushedToRouter by remember { mutableStateOf(false) }
    var sentSnapshot by remember { mutableStateOf<VoucherBatchSnapshot?>(null) }
    val controlsLocked = isGeneratingAndAdding || sentSnapshot != null
    // Explicit weak-credential confirmation text (audit G01/G02), if pending.
    var pendingWeakConfirmation by remember { mutableStateOf<String?>(null) }
    // Bumped to regenerate the preview list after a batch is cleared.
    var previewNonce by remember { mutableIntStateOf(0) }
    var previewParams by remember { mutableStateOf<VoucherPreviewParams?>(null) }

    // Real price of the selected profile (UM only carries a price; hotspot
    // profiles have none). Replaces the previously hard-coded "١٠٠٠ د.ع".
    val selectedProfilePrice by remember(selectedProfile, selectedMode, userManagerProfiles) {
        mutableStateOf(
            if (selectedMode == VoucherMode.USER_MANAGER)
                userManagerProfiles.firstOrNull { it.name == selectedProfile }?.price ?: 0
            else 0
        )
    }

    // Initialize default profile (only when the selection is empty or no longer
    // valid — never clobber the operator's choice on every router sync).
    LaunchedEffect(selectedMode, hotspotProfiles, userManagerProfiles) {
        if (controlsLocked) return@LaunchedEffect
        val validProfiles = if (selectedMode == VoucherMode.HOTSPOT) hotspotProfiles.map { it.name } else userManagerProfiles.map { it.name }
        if (selectedProfile.isEmpty() || selectedProfile !in validProfiles) {
            if (selectedMode == VoucherMode.HOTSPOT && hotspotProfiles.isNotEmpty()) {
                selectedProfile = hotspotProfiles.first().name
            } else if (selectedMode == VoucherMode.USER_MANAGER && userManagerProfiles.isNotEmpty()) {
                selectedProfile = userManagerProfiles.first().name
            }
        }
    }

    // Numbering & Length parameters. Defaults are strong and random
    // (audit G01/G02): sequential naming is an explicit opt-in that
    // requires a risk confirmation before creation.
    var generationTypeSeq by remember { mutableStateOf(false) } // true = sequential numbers, false = random
    var usernameLength by remember { mutableStateOf(CredentialStrength.VOUCHER_DEFAULT_USERNAME_LENGTH) }
    var prefixText by remember { mutableStateOf("A") }
    var qtyToGenerate by remember { mutableStateOf(10) }
    var startSeqNum by remember { mutableStateOf(1001) }
    var passwordMode by remember { mutableStateOf(VoucherPasswordMode.MATCH_USERNAME) }
    var numericPasswordLength by remember { mutableStateOf(6) }
    // Set when prefix input was cut at the length cap, so the field can
    // explain the truncation instead of silently swallowing characters.
    var prefixTruncated by remember { mutableStateOf(false) }
    // MAC Bind is not implemented: permanently off, switch disabled and
    // labelled as such below. Never wire this to true without the feature.
    val bindMacOnFirstLogin = false

    // 3. Design Canvas Customizations
    var designTheme by remember { mutableStateOf(CardDesignTheme.CLASSIC_BLUE) }
    var customImageBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // HTML stage: renderer choice (HTML default, Canvas fallback), the
    // persisted background image and its overlay shade. All three survive
    // closing the app via VoucherBackgroundStore preferences/filesDir.
    val backgroundStore = remember { VoucherBackgroundStore(context) }
    var voucherRenderer by remember { mutableStateOf(backgroundStore.renderer()) }
    var bgOverlay by remember { mutableStateOf(backgroundStore.overlayOpacity()) }
    var bgState by remember { mutableStateOf(VoucherBackgroundStore.State.NONE) }
    var bgDataUri by remember { mutableStateOf<String?>(null) }
    var importingBg by remember { mutableStateOf(false) }

    // PDF export (HTML path): progress, cancellation and the result dialog.
    var exportProgress by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var exportResult by remember { mutableStateOf<VoucherHtmlPdfExporter.Result?>(null) }
    var exportJob by remember { mutableStateOf<Job?>(null) }

    // Coordinates percentages (0.0f to 1.0f) representing placement on visual voucher
    var usernameX by remember { mutableStateOf(0.5f) }
    var usernameY by remember { mutableStateOf(0.35f) }
    var passwordX by remember { mutableStateOf(0.5f) }
    var passwordY by remember { mutableStateOf(0.55f) }
    var detailsX by remember { mutableStateOf(0.5f) }
    var detailsY by remember { mutableStateOf(0.80f) }

    // Sizes & Colors
    var usernameFontSize by remember { mutableStateOf(14) }
    var passwordFontSize by remember { mutableStateOf(12) }
    var detailsFontSize by remember { mutableStateOf(10) }
    var textDesignColor by remember { mutableStateOf(Color(0xFFFFFFFF)) }

    // 4. Print Sheets Configuration
    var columnsCount by remember { mutableStateOf(3) }
    var limitPerPage by remember { mutableStateOf(12) }

    // One style snapshot for preview + print: both render through
    // VoucherPrintRenderer with this exact data, so they cannot diverge.
    val voucherStyle = VoucherCardStyle(
        theme = designTheme,
        customBg = customImageBitmap,
        xUser = usernameX,
        yUser = usernameY,
        xPass = passwordX,
        yPass = passwordY,
        xDetails = detailsX,
        yDetails = detailsY,
        sizeUser = usernameFontSize,
        sizePass = passwordFontSize,
        sizeDetails = detailsFontSize,
        textColorArgb = textDesignColor.toArgb(),
        profileName = selectedProfile,
        profilePrice = selectedProfilePrice,
        bgOverlayOpacity = bgOverlay
        // No match-password flag in the style: both renderers derive the
        // password line from each card's actual credential (audit B04).
    )

    // HTML snapshot of the same style: identical positions/sizes/colours,
    // so HTML preview/print/PDF and the Canvas fallback show the same card.
    // Font sizes use the Canvas renderer's slider x 0.7 point rule.
    val htmlStyle = VoucherHtmlTemplate.Style(
        brand = "شبكة NetCraft",
        gradientColors = VoucherPrintRenderer.gradientColors(designTheme)
            .map { argbToHex(it) },
        textColor = argbToHex(textDesignColor.toArgb()),
        brandColor = if (designTheme == CardDesignTheme.MINIMAL_WHITE) "#000000" else "#FFFFFF",
        detailsColor = if (designTheme == CardDesignTheme.MINIMAL_WHITE) "#444444" else "#FFFFFF",
        columns = columnsCount,
        cardsPerPage = limitPerPage,
        xUser = usernameX,
        yUser = usernameY,
        xPass = passwordX,
        yPass = passwordY,
        xDetails = detailsX,
        yDetails = detailsY,
        sizeUserPt = usernameFontSize * 0.7f,
        sizePassPt = passwordFontSize * 0.7f,
        sizeDetailsPt = detailsFontSize * 0.7f,
        backgroundDataUri = if (designTheme == CardDesignTheme.CUSTOM_IMAGE) bgDataUri else null,
        overlayOpacity = bgOverlay
    )

    // While a batch snapshot exists, preview/print/export render with the
    // frozen template, layout, renderer and price from send time; live
    // control values only take over again for the next batch.
    val effectiveHtmlStyle = sentSnapshot?.htmlStyle ?: htmlStyle
    val effectiveVoucherStyle = sentSnapshot?.voucherStyle ?: voucherStyle
    val effectivePrice = sentSnapshot?.price ?: selectedProfilePrice
    val effectiveColumns = sentSnapshot?.columns ?: columnsCount
    val effectiveLimitPerPage = sentSnapshot?.limitPerPage ?: limitPerPage
    val effectiveRenderer = sentSnapshot?.renderer ?: voucherRenderer

    fun htmlCards(vouchers: List<TempVoucher>): List<VoucherHtmlTemplate.Card> =
        vouchers.map { voucher ->
            VoucherHtmlTemplate.Card(
                username = voucher.username,
                password = voucher.password,
                // No invented profile: a blank profile stays blank and
                // the card is excluded from print/export below. Price comes
                // from the frozen batch snapshot, not the live selection.
                profile = voucher.profile,
                priceText = CardPrintLayout.formatPrice(effectivePrice)
            )
        }

    // Print/export gate (audit B03/B04): a card whose password or profile
    // is unknown (blank), or whose credential cannot fit whole, never
    // enters the print/export list with an invented substitute. It is
    // excluded and the reason is shown to the operator.
    fun partitionPrintable(
        vouchers: List<TempVoucher>
    ): Pair<List<TempVoucher>, List<Pair<TempVoucher, String>>> {
        val printable = mutableListOf<TempVoucher>()
        val excluded = mutableListOf<Pair<TempVoucher, String>>()
        for (voucher in vouchers) {
            val reason = VoucherHtmlTemplate.unprintableReason(
                htmlCards(listOf(voucher)).first(), effectiveHtmlStyle
            )
            if (reason == null) printable += voucher else excluded += voucher to reason
        }
        return printable to excluded
    }

    fun excludedSummary(excluded: List<Pair<TempVoucher, String>>): String =
        excluded.groupingBy { it.second }.eachCount().entries
            .joinToString("؛ ") { (reason, count) -> "$count كرت: $reason" }

    // Reload the persisted background into UI state (bitmap for Canvas,
    // capped data URI for HTML). Missing/corrupt falls back to gradient.
    suspend fun refreshBackground() {
        val state = backgroundStore.state()
        bgState = state
        if (state == VoucherBackgroundStore.State.READY) {
            customImageBitmap = withContext(Dispatchers.IO) { backgroundStore.loadBitmap() }
            bgDataUri = withContext(Dispatchers.IO) { backgroundStore.loadDataUri() }
        } else {
            customImageBitmap = null
            bgDataUri = null
        }
    }

    // Restore the saved template background on entry.
    LaunchedEffect(Unit) {
        refreshBackground()
        when (bgState) {
            VoucherBackgroundStore.State.READY -> designTheme = CardDesignTheme.CUSTOM_IMAGE
            VoucherBackgroundStore.State.MISSING_OR_CORRUPT -> AppFeedback.warning(
                "صورة خلفية القالب المحفوظة مفقودة أو تالفة؛ عاد التصميم إلى التدرّج. " +
                    "استورد الصورة من جديد لاستعادتها.",
                long = true
            )
            VoucherBackgroundStore.State.NONE -> Unit
        }
    }

    // Modern Photo Picker: no broad storage permission, image-only.
    // Import validates type/size/dimensions, applies EXIF orientation,
    // strips EXIF/GPS by re-encoding, and stores an optimised copy in
    // filesDir (durable) — see VoucherBackgroundStore.
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            importingBg = true
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    backgroundStore.importFrom(uri)
                }
                importingBg = false
                when (result) {
                    is VoucherBackgroundStore.ImportResult.Success -> {
                        refreshBackground()
                        designTheme = CardDesignTheme.CUSTOM_IMAGE
                        AppFeedback.success(
                            "تم استيراد صورة الخلفية وحفظها في تخزين التطبيق الدائم " +
                                "(${result.imported.widthPx}×${result.imported.heightPx}، " +
                                "${result.imported.storedBytes / 1024}KB) " +
                                "بعد إزالة بيانات EXIF/الموقع.",
                            long = true
                        )
                    }
                    is VoucherBackgroundStore.ImportResult.Rejected ->
                        AppFeedback.error(result.messageAr, long = true)
                }
            }
        }
    }

    // 5. Execution State Pool (isGeneratingAndAdding/pushedToRouter/
    // sentSnapshot are declared with the settings state above).
    val generatedVouchersList = remember { mutableStateListOf<TempVoucher>() }
    var generationProgress by remember { mutableStateOf(0f) }
    var syncStatusText by remember { mutableStateOf<String?>(null) }

    // Re-trigger visual placeholder generation for live preview.
    // NOTE: the credentials generated here are the REAL ones sent to the router
    // when the user confirms, so they come from a cryptographically secure
    // SecureRandom — not kotlin.random.
    val secureRandom = remember { java.security.SecureRandom() }

    // Usernames already present on the router (synced into local state). Both
    // the preview and the final batch skip these names, so bulk generation can
    // never create a duplicate User Manager card or Hotspot user.
    // Reads the live StateFlow values (not a composition snapshot) so cards
    // that were just synced from the router are always part of the comparison.
    fun occupiedUsernames(mode: VoucherMode): Set<String> = when (mode) {
        VoucherMode.HOTSPOT -> viewModel.hotspotUsers.value.map { it.name }
        VoucherMode.USER_MANAGER -> viewModel.userManagerUsers.value.map { it.username }
    }.filter { it.isNotBlank() }.toSet()

    // Builds a batch purely from explicit parameters (preview inputs or the
    // frozen snapshot), never from live control state, so what is previewed
    // is exactly what a later send submits (audit G03/G19).
    fun buildVoucherBatch(
        params: VoucherPreviewParams,
        occupied: Set<String>
    ): List<TempVoucher> {
        val allowedChars = CredentialStrength.ALPHANUMERIC_POOL
        val used = occupied.toMutableSet()
        val result = ArrayList<TempVoucher>(params.quantity)
        var nextSequence = params.startSeqNum
        repeat(params.quantity) {
            val userStr = if (params.sequential) {
                var candidate: String
                var attempts = 0
                do {
                    candidate = "${params.prefix}${nextSequence++}"
                    attempts++
                } while (candidate in used && attempts < 100_000)
                candidate
            } else {
                var candidate: String
                var attempts = 0
                do {
                    val randomSeq = (1..params.usernameLength)
                        .map { allowedChars[secureRandom.nextInt(allowedChars.length)] }
                        .joinToString("")
                    candidate = "${params.prefix}$randomSeq"
                    attempts++
                } while (candidate in used && attempts < 100)
                // Practically unreachable; guarantees uniqueness even if the
                // random space is exhausted.
                if (candidate in used) {
                    candidate = "${params.prefix}${UUID.randomUUID().toString().take(8)}"
                }
                candidate
            }
            used.add(userStr)
            // Password per explicit mode: matching, separate alphanumeric
            // (6 chars, 30 bits; audit G08), or separate numeric-only
            // (4/6/8 digits, SecureRandom, leading zeros kept).
            val passStr = when (params.passwordMode) {
                VoucherPasswordMode.MATCH_USERNAME -> userStr
                VoucherPasswordMode.SEPARATE_ALPHANUMERIC ->
                    (1..CredentialStrength.SEPARATE_PASSWORD_LENGTH)
                        .map { allowedChars[secureRandom.nextInt(allowedChars.length)] }
                        .joinToString("")
                VoucherPasswordMode.SEPARATE_NUMERIC ->
                    VoucherPrinterPolicy.generateNumericPassword(
                        params.numericPasswordLength, secureRandom
                    )
            }
            result.add(
                TempVoucher(
                    username = userStr,
                    password = passStr,
                    // Blank until a real profile is chosen; never an
                    // invented "default" profile (audit B03).
                    profile = params.profile,
                    securityCode = UUID.randomUUID().toString().take(4).uppercase(),
                    bindOnFirstLogin = bindMacOnFirstLogin
                )
            )
        }
        return result
    }

    fun currentPreviewParams(): VoucherPreviewParams = VoucherPreviewParams(
        mode = selectedMode,
        profile = selectedProfile,
        quantity = qtyToGenerate.coerceIn(0, MAX_VOUCHERS_PER_BATCH),
        prefix = prefixText,
        sequential = generationTypeSeq,
        usernameLength = usernameLength,
        startSeqNum = startSeqNum,
        passwordMode = passwordMode,
        numericPasswordLength = numericPasswordLength
    )

    // Regenerate the preview list from current inputs and record the exact
    // parameters it was built from, so send can verify identity.
    fun regeneratePreview(occupied: Set<String> = occupiedUsernames(selectedMode)) {
        val params = currentPreviewParams()
        generatedVouchersList.clear()
        generatedVouchersList.addAll(buildVoucherBatch(params, occupied))
        previewParams = params
    }

    LaunchedEffect(selectedMode, selectedProfile, qtyToGenerate, prefixText, usernameLength, generationTypeSeq, startSeqNum, passwordMode, numericPasswordLength, previewNonce) {
        // Never regenerate the on-screen list while a batch snapshot exists
        // (syncing/sending/sent): the previewed credentials are the sent
        // ones, later reduced to the succeeded-only printable set.
        if (controlsLocked) return@LaunchedEffect
        pushedToRouter = false
        regeneratePreview()
    }

    // Send entry point. Validates, requires explicit confirmation for a
    // weak/sequential credential (audit G01/G02), freezes the full batch
    // snapshot including the exact previewed credentials, then syncs and
    // sends only that snapshot. If sync reveals collisions, nothing is
    // sent: preview codes are regenerated, shown, and the operator must
    // press send again — codes are never silently substituted (G03/G19).
    fun startSend(confirmedWeak: Boolean) {
        if (controlsLocked) return
        val params = currentPreviewParams()
        val validProfiles = if (params.mode == VoucherMode.HOTSPOT) {
            viewModel.hotspotProfiles.value.map { it.name }
        } else {
            viewModel.userManagerProfiles.value.map { it.name }
        }
        if (params.profile.isBlank() || params.profile !in validProfiles) {
            AppFeedback.info("اختر باقة موجودة على الراوتر أولاً؛ لن تُنشأ كروت بباقة افتراضية.", long = true)
            return
        }
        if (qtyToGenerate !in 1..MAX_VOUCHERS_PER_BATCH) {
            AppFeedback.info("أدخل عدداً من 1 إلى $MAX_VOUCHERS_PER_BATCH كرت.", long = true)
            return
        }
        if (!params.prefix.matches(Regex("^[A-Za-z0-9_-]*$"))) {
            AppFeedback.info("البادئة يجب أن تكون أحرفاً إنجليزية أو أرقاماً أو - أو _ فقط.", long = true)
            return
        }
        if (params.prefix.length > VoucherPrinterPolicy.MAX_PREFIX_LENGTH) {
            AppFeedback.info(
                "البادئة أطول من الحد الأقصى (${VoucherPrinterPolicy.MAX_PREFIX_LENGTH} حرفاً)؛ قصّرها أولاً.",
                long = true
            )
            return
        }
        if (params.sequential &&
            !VoucherPrinterPolicy.isValidSequenceStart(params.startSeqNum, params.quantity)
        ) {
            AppFeedback.info(
                "رقم البداية التسلسلي يجب أن يكون 1 أو أكبر وألا تتجاوز نهاية التسلسل الحد الأقصى للأرقام.",
                long = true
            )
            return
        }
        if (!viewModel.isConnected.value) {
            AppFeedback.info("اتصل بالراوتر أولاً قبل توليد الكروت.", long = true)
            return
        }
        // The previewed credentials are the sent ones. If inputs changed
        // faster than the preview effect, regenerate, show the new codes,
        // and require a fresh press instead of sending unseen codes.
        if (previewParams != params || generatedVouchersList.size != params.quantity) {
            regeneratePreview()
            AppFeedback.info(
                "أُعيد توليد أكواد المعاينة لتطابق الإعدادات الحالية؛ " +
                    "راجع الأكواد المعروضة ثم اضغط الإرسال مجدداً. لم يُرسل شيء بعد.",
                long = true
            )
            return
        }
        if (!confirmedWeak) {
            VoucherPrinterPolicy.weakWarningAr(
                assessment = VoucherPrinterPolicy.assess(
                    sequential = params.sequential,
                    usernameLength = params.usernameLength,
                    passwordMode = params.passwordMode,
                    numericPasswordLength = params.numericPasswordLength
                ),
                passwordMode = params.passwordMode,
                numericPasswordLength = params.numericPasswordLength
            )?.let { warning ->
                pendingWeakConfirmation = warning
                return
            }
        }

        val snapshot = VoucherBatchSnapshot(
            mode = params.mode,
            profile = params.profile,
            price = selectedProfilePrice,
            quantity = params.quantity,
            prefix = params.prefix,
            sequential = params.sequential,
            usernameLength = params.usernameLength,
            startSeqNum = params.startSeqNum,
            passwordMode = params.passwordMode,
            numericPasswordLength = params.numericPasswordLength,
            vouchers = generatedVouchersList.toList(),
            htmlStyle = htmlStyle,
            voucherStyle = voucherStyle,
            columns = columnsCount,
            limitPerPage = limitPerPage,
            renderer = voucherRenderer
        )
        sentSnapshot = snapshot
        pushedToRouter = false
        isGeneratingAndAdding = true
        generationProgress = 0.0f
        syncStatusText = "جاري مزامنة كروت الراوتر..."

        scope.launch {
            // Always pull the current RouterOS cards first. Without this,
            // two operators (or two devices) could generate the same
            // usernames from a stale local cache.
            var syncError: String? = null
            val synced = withTimeoutOrNull(30_000L) {
                suspendCancellableCoroutine { continuation ->
                    viewModel.syncVoucherCards(
                        useUserManager = snapshot.mode == VoucherMode.USER_MANAGER,
                        onComplete = {
                            if (continuation.isActive) continuation.resume(true)
                        },
                        onError = { message ->
                            syncError = message
                            if (continuation.isActive) continuation.resume(false)
                        }
                    )
                }
            } ?: false

            if (!synced) {
                isGeneratingAndAdding = false
                sentSnapshot = null
                syncStatusText = null
                AppFeedback.error(syncError ?: "تعذرت مزامنة كروت الراوتر. لم يتم توليد أي كرت لتفادي التكرار.")
                return@launch
            }

            // Collision check against the freshly synced router state. On
            // any collision, send nothing: regenerate preview codes
            // excluding occupied names, show them, and require a new press.
            val occupied = occupiedUsernames(snapshot.mode)
            val collisions = snapshot.vouchers.count { it.username in occupied }
            val duplicates = snapshot.vouchers.size -
                snapshot.vouchers.map { it.username }.toSet().size
            if (collisions > 0 || duplicates > 0) {
                isGeneratingAndAdding = false
                sentSnapshot = null
                pushedToRouter = false
                syncStatusText = null
                regeneratePreview(occupied)
                AppFeedback.warning(
                    "ظهرت $collisions أسماء موجودة أصلاً على الراوتر" +
                        (if (duplicates > 0) " و$duplicates أسماء مكررة" else "") +
                        "؛ لم يُرسل شيء. أُعيد توليد أكواد معاينة جديدة معروضة الآن؛ " +
                        "راجعها ثم اضغط الإرسال مجدداً.",
                    long = true
                )
                return@launch
            }

            // Parallel pool creation (same engine/journal as the batch
            // dialog): the repository prefetches existing users + profiles
            // once, writes the journal before the first router write, and
            // returns ONLY the profile-linked cards. Failed cards leave the
            // printable list so they can never be sold.
            val journalId = if (snapshot.mode == VoucherMode.HOTSPOT) {
                "VOUCHER-HS-${UUID.randomUUID()}"
            } else {
                "VOUCHER-UM-${UUID.randomUUID()}"
            }
            syncStatusText = "جاري إنشاء الكروت بجلسات متوازية..."
            fun finishSend(printableNames: Set<String>, errorMessage: String?) {
                val succeededVouchers =
                    snapshot.vouchers.filter { it.username in printableNames }
                generatedVouchersList.clear()
                generatedVouchersList.addAll(succeededVouchers)
                isGeneratingAndAdding = false
                syncStatusText = null
                generationProgress =
                    if (snapshot.vouchers.isEmpty()) 0f
                    else succeededVouchers.size.toFloat() / snapshot.vouchers.size
                if (succeededVouchers.isNotEmpty()) {
                    pushedToRouter = true
                    viewModel.writeActivityLog(
                        "توليد كروت آلي",
                        "تمت إضافة ${succeededVouchers.size} كارت لبروفايل ${snapshot.profile}" +
                            if (errorMessage != null) {
                                " وفشل ${snapshot.vouchers.size - succeededVouchers.size} كارت."
                            } else {
                                "."
                            }
                    )
                } else {
                    // Nothing was created: unlock and show fresh preview codes.
                    sentSnapshot = null
                    pushedToRouter = false
                    previewNonce++
                }
                when {
                    errorMessage == null -> AppFeedback.success(
                        "تمت إضافة ${succeededVouchers.size} كرت بنجاح."
                    )
                    succeededVouchers.isNotEmpty() ->
                        AppFeedback.warning(errorMessage, long = true)
                    else -> AppFeedback.error(errorMessage, long = true)
                }
            }
            if (snapshot.mode == VoucherMode.HOTSPOT) {
                viewModel.batchAddHotspotUsers(
                    users = snapshot.vouchers.map { voucher ->
                        HotspotUser(
                            name = voucher.username,
                            password = voucher.password,
                            profile = voucher.profile,
                            comment = "توليد تلقائي بالجملة"
                        )
                    },
                    batchName = journalId,
                    onSuccess = { created ->
                        finishSend(created.map { it.name }.toSet(), null)
                    },
                    onError = { err, created ->
                        finishSend(created.map { it.name }.toSet(), err)
                    }
                )
            } else {
                viewModel.batchAddUserManagerUsers(
                    users = snapshot.vouchers.map { voucher ->
                        UserManagerUser(
                            username = voucher.username,
                            password = voucher.password,
                            profile = voucher.profile,
                            downloadLimit = "unlimited"
                        )
                    },
                    batchName = journalId,
                    onSuccess = { created ->
                        finishSend(created.map { it.username }.toSet(), null)
                    },
                    onError = { err, created ->
                        finishSend(created.map { it.username }.toSet(), err)
                    }
                )
            }
        }
    }

    // Explicit confirmation for a weak/sequential credential (audit
    // G01/G02): names the risk before anything is created.
    pendingWeakConfirmation?.let { warning ->
        AlertDialog(
            onDismissRequest = { pendingWeakConfirmation = null },
            title = { Text("تأكيد إعداد اعتماد ضعيف", fontWeight = FontWeight.Bold) },
            text = { Text(warning) },
            confirmButton = {
                Button(
                    onClick = {
                        pendingWeakConfirmation = null
                        startSend(confirmedWeak = true)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.warning)
                ) {
                    Text("إنشاء رغم ذلك", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingWeakConfirmation = null }) {
                    Text("إلغاء")
                }
            }
        )
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(12),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Main Screen Header inside Grid span 12
        item(span = { GridItemSpan(12) }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(Color(0xFFE2F1FF), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Print, contentDescription = null, tint = Brand.accent, modifier = Modifier.size(24.dp))
                            }
                            Text(
                                text = "ستوديو طباعة الكروت الاحترافي",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "أقوى نظام لتوليد كروت الشبكة بالجملة وتنسيقها واصدارها كملف PDF جاهز للطباعة الفورية",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Step headings 1..7 (VoucherPrinterPolicy.STEP_TITLES) label the
        // existing sections in order; controls/state are not reordered.
        item(span = { GridItemSpan(12) }) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = VoucherPrinterPolicy.STEP_TITLES[0],
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            // Mode Select Toggle Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = { selectedMode = VoucherMode.HOTSPOT },
                    enabled = !controlsLocked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedMode == VoucherMode.HOTSPOT) Brand.accent else Color.Transparent,
                        contentColor = if (selectedMode == VoucherMode.HOTSPOT) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Wifi, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("كروت الهوتسبوت (Hotspot Users)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                }

                Button(
                    onClick = { selectedMode = VoucherMode.USER_MANAGER },
                    enabled = !controlsLocked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedMode == VoucherMode.USER_MANAGER) Brand.accent else Color.Transparent,
                        contentColor = if (selectedMode == VoucherMode.USER_MANAGER) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.SupervisorAccount, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("كروت اليوزر مانجر (User Manager)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                }
            }
          }
        }

        // Split Layout: 12 Cols Grid
        // Grid span 12 on mobile, but internally we can align sections horizontally if needed.
        // Section 1: Generation Settings and Profiles
        item(span = { GridItemSpan(12) }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = VoucherPrinterPolicy.STEP_TITLES[0] + " (اختيار البروفايل)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Profile Picker
                    Column {
                        Text("اختر بروفايل الخدمة المعتمد:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            val activeList = if (selectedMode == VoucherMode.HOTSPOT) hotspotProfiles.map { it.name } else userManagerProfiles.map { it.name }
                            if (activeList.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Color(0xFFDDE3EA), RoundedCornerShape(10.dp))
                                        .padding(12.dp)
                                ) {
                                    Text("لا توجد باقات متوفرة على الراوتر! أنشئ باقة أولاً؛ لن تُولّد كروت بباقة افتراضية.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            } else {
                                activeList.forEach { profileName ->
                                    val isSelected = selectedProfile == profileName
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSelected) Color(0xFFE2F1FF) else Color(0xFFF1F3F5))
                                            .border(
                                                1.dp,
                                                if (isSelected) Brand.accent else Color(0xFFD2D5D8),
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable(enabled = !controlsLocked) { selectedProfile = profileName }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = profileName,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Brand.accent else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider()

                    Text(
                        text = VoucherPrinterPolicy.STEP_TITLES[1] +
                            " (العدد والبادئة والتسمية وكلمة المرور)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Horizontal Inputs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = if (qtyToGenerate == 0) "" else qtyToGenerate.toString(),
                            onValueChange = { raw ->
                                qtyToGenerate = (raw.toIntOrNull() ?: 0)
                                    .coerceIn(0, MAX_VOUCHERS_PER_BATCH)
                            },
                            supportingText = {
                                Text("الحد الأقصى $MAX_VOUCHERS_PER_BATCH كرت في الدفعة")
                            },
                            enabled = !controlsLocked,
                            label = { Text("عدد الكروت") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = prefixText,
                            onValueChange = { raw ->
                                val limited = VoucherPrinterPolicy.limitPrefixInput(raw)
                                prefixText = limited.value
                                prefixTruncated = limited.truncated
                            },
                            enabled = !controlsLocked,
                            label = { Text("بادئة الكارت (Prefix)") },
                            supportingText = {
                                Text(
                                    if (prefixTruncated) {
                                        "قُصّت البادئة إلى الحد الأقصى " +
                                            "${VoucherPrinterPolicy.MAX_PREFIX_LENGTH} حرفاً؛ " +
                                            "لا يمكن إدخال أكثر من ذلك."
                                    } else {
                                        "الحد الأقصى ${VoucherPrinterPolicy.MAX_PREFIX_LENGTH} حرفاً"
                                    }
                                )
                            },
                            isError = prefixTruncated,
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Numeric Mode Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.0f)) {
                            Text("وضع التسمية والأرقام:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = !generationTypeSeq, onClick = { generationTypeSeq = false }, enabled = !controlsLocked)
                                Text("رموز عشوائية", style = MaterialTheme.typography.bodySmall)
                                Spacer(modifier = Modifier.width(12.dp))
                                RadioButton(selected = generationTypeSeq, onClick = { generationTypeSeq = true }, enabled = !controlsLocked)
                                Text("تسلسلي متتالي (أرقام بداية/نهاية)", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    // Conditional Sequential properties
                    AnimatedVisibility(visible = generationTypeSeq) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = if (startSeqNum == 0) "" else startSeqNum.toString(),
                                onValueChange = {
                                    startSeqNum = (it.toIntOrNull() ?: 0).coerceAtLeast(0)
                                },
                                enabled = !controlsLocked,
                                label = { Text("رقم البداية التسلسلي") },
                                supportingText = {
                                    if (startSeqNum < 1) {
                                        Text("يجب أن تكون البداية 1 أو أكبر")
                                    }
                                },
                                isError = startSeqNum < 1,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1.0f)
                            )
                            OutlinedTextField(
                                // Nominal end only; "—" when quantity is 0
                                // or the start is invalid (never start-1).
                                value = VoucherPrinterPolicy.displayedSequenceEnd(
                                    startSeqNum, qtyToGenerate
                                )?.toString() ?: "—",
                                onValueChange = {},
                                enabled = false,
                                label = { Text("رقم النهاية الاسمي") },
                                supportingText = {
                                    if (qtyToGenerate < 1) {
                                        Text("أدخل عدد كروت 1 أو أكثر")
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1.0f)
                            )
                        }
                        Text(
                            text = "النهاية المعروضة اسمية دون تخطي الأسماء المشغولة على " +
                                "الراوتر؛ عند وجود أسماء مشغولة داخل النطاق تتجاوز " +
                                "النهاية الفعلية الرقم المعروض.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        }
                    }

                    // Conditional Random properties
                    AnimatedVisibility(visible = !generationTypeSeq) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("طول الرمز العشوائي:", style = MaterialTheme.typography.bodySmall)
                            Slider(
                                value = usernameLength.toFloat(),
                                onValueChange = { usernameLength = it.toInt() },
                                valueRange = CredentialStrength.MIN_CORE_LENGTH.toFloat()..12f,
                                steps = 5,
                                enabled = !controlsLocked,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            Text("$usernameLength أحرف", fontWeight = FontWeight.Bold)
                        }
                    }

                    // Password mode: explicit three-way choice — matching,
                    // separate alphanumeric (existing), or separate
                    // numeric-only with a selectable 4/6/8-digit length.
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "كلمة المرور:",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = passwordMode ==
                                    VoucherPasswordMode.MATCH_USERNAME,
                                onClick = {
                                    passwordMode = VoucherPasswordMode.MATCH_USERNAME
                                },
                                enabled = !controlsLocked
                            )
                            Column {
                                Text(
                                    "مطابقة لاسم المستخدم",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "رمز دخول موحد (User = Pass) لتسهيل وتسريع تسجيل الدخول",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = passwordMode ==
                                    VoucherPasswordMode.SEPARATE_ALPHANUMERIC,
                                onClick = {
                                    passwordMode =
                                        VoucherPasswordMode.SEPARATE_ALPHANUMERIC
                                },
                                enabled = !controlsLocked
                            )
                            Column {
                                Text(
                                    "منفصلة: أحرف وأرقام",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "كلمة سر منفصلة ${CredentialStrength.SEPARATE_PASSWORD_LENGTH} أحرف وأرقام عشوائية لكل كرت",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = passwordMode ==
                                    VoucherPasswordMode.SEPARATE_NUMERIC,
                                onClick = {
                                    passwordMode = VoucherPasswordMode.SEPARATE_NUMERIC
                                },
                                enabled = !controlsLocked
                            )
                            Column {
                                Text(
                                    "منفصلة: رقمية فقط",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "أرقام عشوائية فقط لكل كرت (SecureRandom)؛ " +
                                        "4 أرقام ~13 بت فقط فهي ضعيفة وحدها",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        AnimatedVisibility(
                            visible = passwordMode ==
                                VoucherPasswordMode.SEPARATE_NUMERIC
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    "طول كلمة المرور الرقمية:",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                VoucherPrinterPolicy.NUMERIC_PASSWORD_LENGTHS
                                    .forEach { length ->
                                        Button(
                                            onClick = { numericPasswordLength = length },
                                            enabled = !controlsLocked,
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor =
                                                    if (numericPasswordLength == length) {
                                                        Brand.accent
                                                    } else {
                                                        Brand.border
                                                    },
                                                contentColor =
                                                    if (numericPasswordLength == length) {
                                                        Color.White
                                                    } else {
                                                        Color.Black
                                                    }
                                            ),
                                            contentPadding = PaddingValues(
                                                horizontal = 10.dp, vertical = 4.dp
                                            ),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                "$length أرقام (~" +
                                                    String.format(
                                                        Locale.US, "%.0f",
                                                        VoucherPrinterPolicy
                                                            .numericPasswordBits(length)
                                                    ) + " بت)",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Credential strength (audit G01/G02): sequential naming
                    // is named as predictable/zero-entropy here and again in
                    // the confirmation dialog before creation.
                    val credentialAssessment = VoucherPrinterPolicy.assess(
                        sequential = generationTypeSeq,
                        usernameLength = usernameLength,
                        passwordMode = passwordMode,
                        numericPasswordLength = numericPasswordLength
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (credentialAssessment.requiresConfirmation) {
                            Color(0xFFFFFBEB)
                        } else {
                            Color(0xFFF0FDF4)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (credentialAssessment.requiresConfirmation) {
                                Color(0xFFFDE68A)
                            } else {
                                Color(0xFFBBF7D0)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "قوة الاعتماد التقديرية: ~" +
                                String.format(Locale.US, "%.1f", credentialAssessment.totalBits) +
                                " بت (الموصى به " +
                                String.format(Locale.US, "%.0f", CredentialStrength.MIN_RECOMMENDED_BITS) +
                                " بت على الأقل)." +
                                (VoucherPrinterPolicy.weakWarningAr(
                                    credentialAssessment, passwordMode,
                                    numericPasswordLength
                                )?.let { " $it" } ?: ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (credentialAssessment.requiresConfirmation) {
                                Brand.onWarningContainer
                            } else {
                                Brand.onSuccessContainer
                            },
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ربط وتثبيت أول مستخدم متصل (MAC Bind) — غير مفعّل بعد", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text("هذه الميزة غير منفذة حالياً ولن يُقفل الكرت على أي MAC. ستُفعّل في إصدار لاحق.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = false,
                            onCheckedChange = null,
                            enabled = false,
                            colors = SwitchDefaults.colors(checkedTrackColor = Brand.success)
                        )
                    }
                }
            }
        }

        // Section 2: Card Customization Studio
        item(span = { GridItemSpan(12) }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = VoucherPrinterPolicy.STEP_TITLES[2] + " (قالب الكارت والتصميم المرئي)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Presets
                    Text("اختر قالب خلفية الكارت المسبقة:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PresetDesignItem(
                            title = "الأزرق الكلاسيك",
                            isSelected = designTheme == CardDesignTheme.CLASSIC_BLUE,
                            brush = Brush.linearGradient(listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364))),
                            enabled = !controlsLocked,
                            onClick = { designTheme = CardDesignTheme.CLASSIC_BLUE }
                        )
                        PresetDesignItem(
                            title = "الذهبي الملكي",
                            isSelected = designTheme == CardDesignTheme.ROYAL_GOLD,
                            brush = Brush.linearGradient(listOf(Color(0xFF1F1C18), Color(0xFF8E0E00), Color(0xFF1F1C18))),
                            enabled = !controlsLocked,
                            onClick = { designTheme = CardDesignTheme.ROYAL_GOLD }
                        )
                        PresetDesignItem(
                            title = "البنفسجي اللامع",
                            isSelected = designTheme == CardDesignTheme.SHINY_PURPLE,
                            brush = Brush.linearGradient(listOf(Color(0xFF3F2B96), Color(0xFFA8C0FF))),
                            enabled = !controlsLocked,
                            onClick = { designTheme = CardDesignTheme.SHINY_PURPLE }
                        )
                        PresetDesignItem(
                            title = "الناصع الأبيض",
                            isSelected = designTheme == CardDesignTheme.MINIMAL_WHITE,
                            brush = Brush.linearGradient(listOf(Brand.border, Brand.surfaceSubtle)),
                            enabled = !controlsLocked,
                            onClick = { designTheme = CardDesignTheme.MINIMAL_WHITE }
                        )
                    }

                    // Import background image via the system Photo Picker
                    // (no broad storage permission). The optimised copy is
                    // stored durably in filesDir and restored on entry;
                    // cacheDir holds only a regenerable thumbnail.
                    Button(
                        onClick = {
                            imagePickerLauncher.launch(
                                androidx.activity.result.PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        },
                        enabled = !importingBg && !controlsLocked,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE2F1FF), contentColor = Brand.accent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (importingBg) {
                            CircularProgressIndicator(
                                color = Brand.accent, modifier = Modifier.size(20.dp), strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("جاري معالجة الصورة وحفظها...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Filled.CloudUpload, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (bgState == VoucherBackgroundStore.State.READY) {
                                    "استبدال صورة خلفية قالب الطباعة"
                                } else {
                                    "استيراد صورة خلفية لقالب الطباعة من الاستوديو"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (bgState == VoucherBackgroundStore.State.READY) {
                        // Saved image stays available after picking a preset:
                        // re-select it directly, no picker round-trip.
                        if (VoucherPrinterPolicy.canReselectSavedBackground(
                                savedBackgroundReady = true,
                                designTheme = designTheme
                            )
                        ) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        refreshBackground()
                                        if (bgState ==
                                            VoucherBackgroundStore.State.READY
                                        ) {
                                            designTheme =
                                                CardDesignTheme.CUSTOM_IMAGE
                                        }
                                    }
                                },
                                enabled = !controlsLocked && !importingBg,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Brand.accent,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.Image, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "استخدام صورة الخلفية المحفوظة",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Text(
                                text = "صورة الخلفية المحفوظة مستخدمة حالياً في التصميم.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Brand.success,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "صورة الخلفية محفوظة في تخزين التطبيق الدائم وتبقى بعد إغلاقه، " +
                                "وتظهر في المعاينة وPDF والطباعة. تُزال بيانات EXIF/الموقع عند الاستيراد.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Brand.success
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "تعتيم الخلفية لقراءة النص:",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.width(130.dp)
                            )
                            Slider(
                                enabled = !controlsLocked,
                                value = bgOverlay,
                                onValueChange = {
                                    bgOverlay = it
                                    backgroundStore.setOverlayOpacity(it)
                                },
                                valueRange = 0f..0.85f,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                String.format(Locale.US, "%.0f%%", bgOverlay * 100),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        OutlinedButton(
                            enabled = !controlsLocked,
                            onClick = {
                                backgroundStore.remove()
                                scope.launch { refreshBackground() }
                                if (designTheme == CardDesignTheme.CUSTOM_IMAGE) {
                                    designTheme = CardDesignTheme.CLASSIC_BLUE
                                }
                                AppFeedback.info("أُزيلت صورة الخلفية؛ عاد التصميم إلى التدرّج.")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("إزالة صورة الخلفية والعودة إلى التدرّج", fontWeight = FontWeight.Bold)
                        }
                    } else if (bgState == VoucherBackgroundStore.State.MISSING_OR_CORRUPT) {
                        Text(
                            text = "صورة الخلفية المحفوظة مفقودة أو تالفة؛ يُستخدم التدرّج حالياً. استورد الصورة من جديد.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    HorizontalDivider()

                    // LIVE CARD PREVIEW: rendered by the same
                    // VoucherPrintRenderer that prints, with the first real
                    // generated card (or a clearly-sample card before
                    // generation), so positions/sizes/colours are WYSIWYG.
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("المعاينة والتصميم المباشر (تعديل دقة وموضع الخطوط):", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Box(
                            modifier = Modifier
                                .background(
                                    if (pushedToRouter) Color(0xFFF0FDF4)
                                    else Color(0xFFFFFBEB),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                VoucherPrinterPolicy.previewBadge(pushedToRouter),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (pushedToRouter) Brand.success
                                else Brand.onWarningContainer
                            )
                        }
                    }
                    val previewSample = generatedVouchersList.firstOrNull()
                        ?: TempVoucher(
                            "NETCRAFT-101",
                            when (passwordMode) {
                                VoucherPasswordMode.MATCH_USERNAME -> "NETCRAFT-101"
                                VoucherPasswordMode.SEPARATE_ALPHANUMERIC -> "K7M4Q9"
                                VoucherPasswordMode.SEPARATE_NUMERIC ->
                                    "48392071".take(numericPasswordLength)
                            },
                            selectedProfile, "", false
                        )
                    // A credential too long to fit whole is refused with a
                    // visible reason instead of crashing the preview or
                    // printing clipped (audit B04).
                    val previewFitError = VoucherHtmlTemplate.credentialFitError(
                        htmlCards(listOf(previewSample)).first(), effectiveHtmlStyle
                    )
                    if (previewFitError != null) {
                        Text(
                            previewFitError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else if (effectiveRenderer == VoucherRenderer.HTML) {
                        // Same template/markup as sheet, print and PDF.
                        val singleHtml = remember(previewSample, effectiveHtmlStyle, effectivePrice) {
                            VoucherHtmlTemplate.renderSingleCard(
                                htmlCards(listOf(previewSample)).first(), effectiveHtmlStyle
                            )
                        }
                        VoucherHtmlPreview(
                            html = singleHtml,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(CardPrintLayout.VOUCHER_CARD_ASPECT)
                                .clip(RoundedCornerShape(16.dp))
                        )
                    } else {
                        val livePreviewBitmap = remember(previewSample, effectiveVoucherStyle) {
                            VoucherPrintRenderer.renderCardBitmap(previewSample, effectiveVoucherStyle)
                        }
                        Image(
                            bitmap = livePreviewBitmap.asImageBitmap(),
                            contentDescription = "معاينة الكرت كما سيُطبع",
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(CardPrintLayout.VOUCHER_CARD_ASPECT)
                                .clip(RoundedCornerShape(16.dp))
                        )
                    }
                    if (generatedVouchersList.isEmpty()) {
                        Text(
                            "المعاينة ببيانات توضيحية؛ بعد التوليد تظهر هنا الكروت الفعلية، وبعد الإرسال للراوتر تبقى الناجحة فقط قابلة للطباعة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Placement Offset controls
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("أزرار التحكم بوضع اسم المستخدم والرمز المالي:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("تعديل محاذاة اسم المستخدم (User):", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("أفقي X (يمين/يسار)", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(100.dp))
                                    Slider(enabled = !controlsLocked, value = usernameX, onValueChange = { usernameX = it }, valueRange = 0.1f..0.9f, modifier = Modifier.weight(1f))
                                    Text(String.format(Locale.US, "%.0f%%", usernameX*100), style = MaterialTheme.typography.labelSmall)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("رأسي Y (أعلى/أسفل)", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(100.dp))
                                    Slider(enabled = !controlsLocked, value = usernameY, onValueChange = { usernameY = it }, valueRange = 0.1f..0.9f, modifier = Modifier.weight(1f))
                                    Text(String.format(Locale.US, "%.0f%%", usernameY*100), style = MaterialTheme.typography.labelSmall)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("حجم الخط (Size)", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(100.dp))
                                    Slider(enabled = !controlsLocked, value = usernameFontSize.toFloat(), onValueChange = { usernameFontSize = it.toInt() }, valueRange = 8f..24f, modifier = Modifier.weight(1f))
                                    Text("$usernameFontSize sp", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        // Password Alignment: shown when separate passwords
                        // are being generated OR an actual card already
                        // carries a differing password that will print.
                        AnimatedVisibility(
                            visible = passwordMode != VoucherPasswordMode.MATCH_USERNAME ||
                                generatedVouchersList.any {
                                    VoucherHtmlTemplate.shouldShowPassword(
                                        it.username, it.password
                                    )
                                }
                        ) {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("تعديل محاذاة كلمة المرور (Password):", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("أفقي X (يمين/يسار)", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(100.dp))
                                        Slider(enabled = !controlsLocked, value = passwordX, onValueChange = { passwordX = it }, valueRange = 0.1f..0.9f, modifier = Modifier.weight(1f))
                                        Text(String.format(Locale.US, "%.0f%%", passwordX*100), style = MaterialTheme.typography.labelSmall)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("رأسي Y (أعلى/أسفل)", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(100.dp))
                                        Slider(enabled = !controlsLocked, value = passwordY, onValueChange = { passwordY = it }, valueRange = 0.1f..0.9f, modifier = Modifier.weight(1f))
                                        Text(String.format(Locale.US, "%.0f%%", passwordY*100), style = MaterialTheme.typography.labelSmall)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("حجم الخط (Size)", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(100.dp))
                                        Slider(enabled = !controlsLocked, value = passwordFontSize.toFloat(), onValueChange = { passwordFontSize = it.toInt() }, valueRange = 8f..24f, modifier = Modifier.weight(1f))
                                        Text("$passwordFontSize sp", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }

                        // Details Positioning
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("تعديل محاذاة نص الباقة والبيانات الإضافية:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("أفقي X", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(100.dp))
                                    Slider(enabled = !controlsLocked, value = detailsX, onValueChange = { detailsX = it }, valueRange = 0.1f..0.9f, modifier = Modifier.weight(1f))
                                    Text(String.format(Locale.US, "%.0f%%", detailsX*100), style = MaterialTheme.typography.labelSmall)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("رأسي Y", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(100.dp))
                                    Slider(enabled = !controlsLocked, value = detailsY, onValueChange = { detailsY = it }, valueRange = 0.1f..0.9f, modifier = Modifier.weight(1f))
                                    Text(String.format(Locale.US, "%.0f%%", detailsY*100), style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        // Color selection
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("لون نصوص البطاقة:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            listOf(Color.White, Color.Black, Color(0xFFFFD700), Color(0xFF00FFCC), Color(0xFFFF2A2A)).forEach { c ->
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .background(c, CircleShape)
                                        .border(
                                            2.dp,
                                            if (textDesignColor == c) Brand.accent else Color.Transparent,
                                            CircleShape
                                        )
                                        .clickable(enabled = !controlsLocked) { textDesignColor = c }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 3: PDF Print Sheet Arrangement Grid
        item(span = { GridItemSpan(12) }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = VoucherPrinterPolicy.STEP_TITLES[3] + " (تخطيط صفحة الطباعة وتقسيم الأعمدة)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1.0f)) {
                            Text("عدد الأعمدة في الصفحة (Columns):", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                                listOf(1, 2, 3, 4, 5).forEach { cols ->
                                    Button(
                                        onClick = { columnsCount = cols },
                                        enabled = !controlsLocked,
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (columnsCount == cols) Brand.accent else Brand.border,
                                            contentColor = if (columnsCount == cols) Color.White else Color.Black
                                        ),
                                        contentPadding = PaddingValues(0.dp),
                                        modifier = Modifier.weight(1f).height(38.dp)
                                    ) {
                                        Text("$cols أعمدة", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("الحد الأقصى للكروت في الصفحة الواحدة:", style = MaterialTheme.typography.bodyMedium)
                        Slider(
                            enabled = !controlsLocked,
                            value = limitPerPage.toFloat(),
                            onValueChange = { limitPerPage = it.toInt() },
                            valueRange = 4f..40f,
                            modifier = Modifier.weight(1f).padding(horizontal = 6.dp)
                        )
                        Text("$limitPerPage كرت", fontWeight = FontWeight.Bold)
                    }

                    // Display warning if columns and cards count is suboptimal
                    val requiredPages = CardPrintLayout.computeVoucherSheet(effectiveColumns, effectiveLimitPerPage)
                        .pageCount(sentSnapshot?.quantity ?: qtyToGenerate)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFE2F1FF), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = Brand.accent)
                        Text(
                            text = "تحليل كروكي: سوف يتم توليد ${sentSnapshot?.quantity ?: qtyToGenerate} بطاقة موزعة على $requiredPages صفحة طباعة (بمعدل $effectiveLimitPerPage كرت بالصفحة بتنسيق $effectiveColumns أعمدة متناسقة).",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF00497E)
                        )
                    }
                }
            }
        }

        // Step 5: live sheet preview. Placed before the send/print
        // panel so steps read 1..7 in order; all state it reads is
        // hoisted above the grid, so moving the card breaks nothing.
        // Before sending it is labelled preview-only (not created yet);
        // after sending it shows the succeeded-only printable set.
        item(span = { GridItemSpan(12) }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Visibility, contentDescription = null, tint = Brand.accent)
                            Text(
                                text = VoucherPrinterPolicy.STEP_TITLES[4] + " (صفحات الطباعة المتكاملة)",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(Color(0xFFE2F1FF), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                VoucherPrinterPolicy.previewBadge(pushedToRouter),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Brand.accent
                            )
                        }
                    }

                    Text(
                        text = "تعرض الواجهة أدناه تنسيق صفحات الطباعة الفعلي وكيفية توزع الكروت بالترتيب على صفحة الطباعة القياسية (A4). يمكنك ضبط الأعمدة والأعداد والمحاذاة من الأقسام المذكورة أعلاه لرؤية النتيجة فورياً قبل اصدار المستند للطباعة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider(color = Brand.border)

                    if (generatedVouchersList.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "لا توجد كروت مولدة للاستعراض حالياً! يرجى توليد كروت أولاً.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        }
                    } else if (effectiveRenderer == VoucherRenderer.HTML) {
                        // HTML sheet preview: first printed page only, from
                        // the same template as print/PDF (one WebView bounds
                        // memory; every page still prints/exports). Only
                        // printable cards appear — the preview is what
                        // will actually print.
                        val printableSheet =
                            partitionPrintable(generatedVouchersList.toList()).first
                        val totalPages = VoucherHtmlTemplate.pageCount(
                            printableSheet.size, effectiveLimitPerPage
                        )
                        Text(
                            "معاينة الصفحة الأولى من $totalPages بمحرك HTML " +
                                "(${printableSheet.size} كرت قابل للطباعة). " +
                                "تُطبع وتُصدَّر كل الصفحات عند التأكيد.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val sheetHtml = remember(
                            printableSheet, effectiveHtmlStyle, effectivePrice
                        ) {
                            VoucherHtmlTemplate.renderSheetPage(
                                htmlCards(printableSheet), effectiveHtmlStyle
                            )
                        }
                        VoucherHtmlPreview(
                            html = sheetHtml,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(
                                    CardPrintLayout.A4_WIDTH_PT / CardPrintLayout.A4_HEIGHT_PT
                                )
                                .border(1.dp, Color(0xFFDDE3EA))
                        )
                    } else {
                        val printableSheet =
                            partitionPrintable(generatedVouchersList.toList()).first
                        val previewVouchers = printableSheet.take(MAX_PREVIEW_VOUCHERS)
                        if (previewVouchers.size < printableSheet.size) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = "تتم معاينة أول ${previewVouchers.size} كرت فقط من أصل ${printableSheet.size} كرت قابل للطباعة لتفادي استهلاك الذاكرة. تُطبع كل الكروت القابلة للطباعة عند التأكيد.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        // Whole-sheet preview bitmaps from the same renderer
                        // and layout as the print job (A4, points): what is
                        // shown here is what prints, card for card.
                        val sheetLayout = CardPrintLayout.computeVoucherSheet(effectiveColumns, effectiveLimitPerPage)
                        val pages = previewVouchers.chunked(sheetLayout.cardsPerPage)
                        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                            pages.forEachIndexed { p, pageVouchers ->
                              key(p) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Color(0xFFDDE3EA), RoundedCornerShape(16.dp))
                                        .background(Brand.surfaceSubtle)
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "صفحة الطباعة المعاينة رقم ${p + 1} من ${pages.size}",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Brand.accent
                                        )
                                        Text(
                                            text = "(${pageVouchers.size} كرت بالصفحة)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Gray
                                        )
                                    }

                                    HorizontalDivider(color = Color(0xFFEDF2F7))

                                    val pageBitmap = remember(pageVouchers, effectiveColumns, effectiveLimitPerPage, effectiveVoucherStyle) {
                                        VoucherPrintRenderer.renderPageBitmap(
                                            vouchers = pageVouchers,
                                            columns = effectiveColumns,
                                            cardsPerPageLimit = effectiveLimitPerPage,
                                            style = effectiveVoucherStyle
                                        )
                                    }
                                    Image(
                                        bitmap = pageBitmap.asImageBitmap(),
                                        contentDescription = "معاينة صفحة الطباعة ${p + 1} كما ستُطبع",
                                        contentScale = ContentScale.FillBounds,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(
                                                CardPrintLayout.A4_WIDTH_PT / CardPrintLayout.A4_HEIGHT_PT
                                            )
                                            .border(1.dp, Color(0xFFDDE3EA))
                                    )
                                }
                              }
                            }
                        }
                    }
                }
            }
        }

        // Floating Action/Command Panel inside list
        item(span = { GridItemSpan(12) }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = VoucherPrinterPolicy.STEP_TITLES[5],
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "قبل التوليد تتم مزامنة كروت الراوتر ومقارنة الأسماء تلقائياً، لذلك لن يتم إنشاء كرت مكرر.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                ParallelSessionSelector(
                    sessions = parallelSessions,
                    enabled = !controlsLocked,
                    onSessionsChange = { viewModel.setParallelVoucherSessions(it) }
                )
                if (isGeneratingAndAdding) {
                    ParallelBatchProgressBar(
                        progress = batchProgress,
                        onCancel = { viewModel.cancelCardBatch() }
                    )
                }

                // Frozen batch: controls stay locked so the sent batch keeps
                // its profile/price/template/credentials; a new batch is an
                // explicit action that regenerates preview codes.
                sentSnapshot?.let { snapshot ->
                    Text(
                        text = "الدفعة مجمّدة كما أُرسلت: ${generatedVouchersList.size} كرت " +
                            "قابل للطباعة من أصل ${snapshot.quantity}، باقة " +
                            "\"${snapshot.profile}\"، والأكواد المعروضة هي المرسلة نفسها. " +
                            "الضوابط مقفلة حتى تبدأ دفعة جديدة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!isGeneratingAndAdding) {
                        OutlinedButton(
                            onClick = {
                                sentSnapshot = null
                                pushedToRouter = false
                                previewNonce++
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("بدء دفعة جديدة (فتح الضوابط وتوليد أكواد معاينة جديدة)")
                        }
                    }
                }

                // Generate and append to server button
                Button(
                    onClick = { startSend(confirmedWeak = false) },
                    enabled = !controlsLocked && generatedVouchersList.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.success, contentColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    if (isGeneratingAndAdding) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = batchProgress?.let {
                                "جاري إنشاء الكروت... ${it.settled} من ${it.total} (%${(it.fraction * 100).toInt()})"
                            } ?: syncStatusText
                                ?: "جاري الحفظ وإرسال الحسابات للسيرفر... (%${(generationProgress * 100).toInt()})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(Icons.Filled.CloudUpload, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("توليد وإضافة الكروت إلى السيرفر حياً", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }

                Text(
                    text = VoucherPrinterPolicy.STEP_TITLES[6],
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                // Renderer choice: HTML is the default for vouchers; the
                // Canvas renderer stays as a selectable fallback (no old
                // renderer is deleted). The choice persists across restarts.
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "محرك معاينة وطباعة القسائم:",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            enabled = !controlsLocked,
                            onClick = {
                                voucherRenderer = VoucherRenderer.HTML
                                backgroundStore.setRenderer(VoucherRenderer.HTML)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (voucherRenderer == VoucherRenderer.HTML) {
                                    Brand.accent
                                } else {
                                    Brand.border
                                },
                                contentColor = if (voucherRenderer == VoucherRenderer.HTML) {
                                    Color.White
                                } else {
                                    Color.Black
                                }
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("HTML (الافتراضي)", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            enabled = !controlsLocked,
                            onClick = {
                                voucherRenderer = VoucherRenderer.CANVAS
                                backgroundStore.setRenderer(VoucherRenderer.CANVAS)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (voucherRenderer == VoucherRenderer.CANVAS) {
                                    Brand.accent
                                } else {
                                    Brand.border
                                },
                                contentColor = if (voucherRenderer == VoucherRenderer.CANVAS) {
                                    Color.White
                                } else {
                                    Color.Black
                                }
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Canvas (احتياطي)", fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(
                        if (effectiveRenderer == VoucherRenderer.HTML) {
                            "قالب HTML واحد للمعاينة وPDF والطباعة بخط Cairo، دون JavaScript. " +
                                "الدفعات الكبيرة تُعالج أجزاءً متتابعة (حتى " +
                                "${VoucherHtmlTemplate.MAX_PAGES_PER_DOCUMENT} صفحات في الجزء) لحماية الذاكرة."
                        } else {
                            "المرسّم الحالي Canvas كما كان؛ يبقى احتياطاً حتى التحقق من HTML على جهاز وطابعة فعليين."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Excluded cards (unknown password/profile, credential too
                // long to fit whole) are named here and never reach print
                // or export with an invented substitute (audit B03/B04).
                val excludedForPrint = if (generatedVouchersList.isEmpty()) {
                    emptyList()
                } else {
                    partitionPrintable(generatedVouchersList.toList()).second
                }
                if (excludedForPrint.isNotEmpty()) {
                    Text(
                        "يُستبعد ${excludedForPrint.size} كرت من الطباعة والتصدير: " +
                            excludedSummary(excludedForPrint) + ".",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                // Print button: routed by the selected renderer. Both use a
                // snapshot of the succeeded-only, printable-only list + the
                // exact style the preview is showing (P0: failed cards were
                // already removed).
                Button(
                    onClick = {
                        val (printable, excluded) =
                            partitionPrintable(generatedVouchersList.toList())
                        if (!pushedToRouter) {
                            AppFeedback.warning("يجب توليد وإضافة الكروت إلى السيرفر أولاً قبل الطباعة.", long = true)
                        } else if (printable.isEmpty()) {
                            AppFeedback.error(
                                "لا يوجد كرت قابل للطباعة؛ استُبعدت كل الكروت: " +
                                    excludedSummary(excluded) + ".",
                                long = true
                            )
                        } else if (effectiveRenderer == VoucherRenderer.HTML) {
                            if (excluded.isNotEmpty()) {
                                AppFeedback.warning(
                                    "استُبعد ${excluded.size} كرت من الطباعة: " +
                                        excludedSummary(excluded) + ".",
                                    long = true
                                )
                            }
                            VoucherHtmlPrinter.print(
                                context = context,
                                cards = htmlCards(printable),
                                style = effectiveHtmlStyle,
                                jobName = "NetCraft Cards",
                                onNotice = { AppFeedback.info(it, long = true) },
                                onError = { AppFeedback.error(it, long = true) }
                            )
                        } else {
                            if (excluded.isNotEmpty()) {
                                AppFeedback.warning(
                                    "استُبعد ${excluded.size} كرت من الطباعة: " +
                                        excludedSummary(excluded) + ".",
                                    long = true
                                )
                            }
                            val printerHelper = VoucherPDFPrinter(
                                context = context,
                                vouchers = printable,
                                style = effectiveVoucherStyle,
                                cols = effectiveColumns,
                                cardsPerPage = effectiveLimitPerPage
                            )
                            printerHelper.startPrintFlow()
                        }
                    },
                    enabled = generatedVouchersList.isNotEmpty() && pushedToRouter && !isGeneratingAndAdding,
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.accent, contentColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Icon(Icons.Filled.Print, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("بدء عملية الطباعة وتصدير كملف PDF", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                // Direct PDF export to Downloads (HTML path): sequential
                // parts with progress/cancellation, unique file names, then
                // open/share. Canvas keeps the print dialog's save-as-PDF.
                if (effectiveRenderer == VoucherRenderer.HTML) {
                    OutlinedButton(
                        onClick = {
                            val (printable, excluded) =
                                partitionPrintable(generatedVouchersList.toList())
                            if (!pushedToRouter) {
                                AppFeedback.warning("يجب توليد وإضافة الكروت إلى السيرفر أولاً قبل التصدير.", long = true)
                            } else if (printable.isEmpty()) {
                                AppFeedback.error(
                                    "لا يوجد كرت قابل للتصدير؛ استُبعدت كل الكروت: " +
                                        excludedSummary(excluded) + ".",
                                    long = true
                                )
                            } else {
                                if (excluded.isNotEmpty()) {
                                    AppFeedback.warning(
                                        "استُبعد ${excluded.size} كرت من التصدير: " +
                                            excludedSummary(excluded) + ".",
                                        long = true
                                    )
                                }
                                val cardsSnapshot = htmlCards(printable)
                                val styleSnapshot = effectiveHtmlStyle
                                val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
                                    .format(Date())
                                exportProgress = 0 to 1
                                exportJob = scope.launch {
                                    val result = VoucherHtmlPdfExporter.export(
                                        context = context,
                                        cards = cardsSnapshot,
                                        style = styleSnapshot,
                                        baseName = "NetCraft_Vouchers_$stamp",
                                        onProgress = { done, total ->
                                            exportProgress = done to total
                                        }
                                    )
                                    exportProgress = null
                                    exportResult = result
                                }
                            }
                        },
                        enabled = generatedVouchersList.isNotEmpty() && pushedToRouter &&
                            !isGeneratingAndAdding && exportProgress == null,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(Icons.Filled.FileDownload, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("حفظ PDF في مجلد التنزيلات", fontWeight = FontWeight.Bold)
                    }
                }

                // Export progress + cancellation.
                exportProgress?.let { (done, total) ->
                    AlertDialog(
                        onDismissRequest = {},
                        title = { Text("تصدير PDF إلى التنزيلات") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    if (total > 1) {
                                        "يُصدَّر على أجزاء متتابعة لحماية الذاكرة: " +
                                            "اكتمل $done من $total جزء."
                                    } else {
                                        "جاري إنشاء ملف PDF..."
                                    }
                                )
                                if (total > 1) {
                                    LinearProgressIndicator(
                                        progress = { done.toFloat() / total.coerceAtLeast(1) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                } else {
                                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                }
                            }
                        },
                        confirmButton = {},
                        dismissButton = {
                            TextButton(onClick = { exportJob?.cancel() }) {
                                Text("إلغاء التصدير")
                            }
                        }
                    )
                }

                // Export result: open/share the saved part(s).
                exportResult?.let { result ->
                    val (title, message, uris) = when (result) {
                        is VoucherHtmlPdfExporter.Result.Success -> Triple(
                            "تم حفظ PDF في التنزيلات",
                            result.fileNames.joinToString("\n"),
                            result.uris
                        )
                        is VoucherHtmlPdfExporter.Result.Cancelled -> Triple(
                            "أُلغي التصدير",
                            if (result.fileNames.isEmpty()) {
                                "لم يُحفظ أي جزء."
                            } else {
                                "حُفظت الأجزاء المكتملة قبل الإلغاء:\n" +
                                    result.fileNames.joinToString("\n")
                            },
                            result.uris
                        )
                        is VoucherHtmlPdfExporter.Result.Failure -> Triple(
                            "فشل تصدير PDF",
                            result.messageAr + if (result.fileNames.isEmpty()) {
                                "\nيمكنك الحفظ من حوار الطباعة (حفظ كـ PDF) بدلاً من ذلك."
                            } else {
                                "\nالأجزاء المحفوظة قبل الفشل:\n" +
                                    result.fileNames.joinToString("\n")
                            },
                            result.uris
                        )
                    }
                    AlertDialog(
                        onDismissRequest = { exportResult = null },
                        title = { Text(title) },
                        text = { Text(message) },
                        confirmButton = {
                            if (uris.isNotEmpty()) {
                                TextButton(onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(uris.first(), "application/pdf")
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    runCatching {
                                        context.startActivity(
                                            Intent.createChooser(intent, "فتح ملف PDF")
                                        )
                                    }.onFailure {
                                        AppFeedback.error("تعذّر فتح ملف PDF؛ لا يوجد قارئ PDF مثبت.")
                                    }
                                }) { Text("فتح") }
                            }
                        },
                        dismissButton = {
                            Row {
                                if (uris.isNotEmpty()) {
                                    TextButton(onClick = {
                                        val intent = if (uris.size == 1) {
                                            Intent(Intent.ACTION_SEND).apply {
                                                type = "application/pdf"
                                                putExtra(Intent.EXTRA_STREAM, uris.first())
                                            }
                                        } else {
                                            Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                                                type = "application/pdf"
                                                putParcelableArrayListExtra(
                                                    Intent.EXTRA_STREAM, ArrayList(uris)
                                                )
                                            }
                                        }
                                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        runCatching {
                                            context.startActivity(
                                                Intent.createChooser(intent, "مشاركة ملف PDF")
                                            )
                                        }.onFailure {
                                            AppFeedback.error("تعذّرت مشاركة ملف PDF.")
                                        }
                                    }) { Text("مشاركة") }
                                }
                                TextButton(onClick = { exportResult = null }) {
                                    Text("إغلاق")
                                }
                            }
                        }
                    )
                }
            }
        }

        item(span = { GridItemSpan(12) }) {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
