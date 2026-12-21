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
    val matchPasswordWithUsername: Boolean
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
    val matchPasswordWithUsername: Boolean,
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
    var matchPasswordWithUsername by remember { mutableStateOf(true) }
    var bindMacOnFirstLogin by remember { mutableStateOf(false) }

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
            // Independent password: 6 alphanumeric (30 bits), not the old
            // 5 digits (16.6 bits) (audit G08).
            val passStr = if (params.matchPasswordWithUsername) userStr else {
                (1..CredentialStrength.SEPARATE_PASSWORD_LENGTH)
                    .map { allowedChars[secureRandom.nextInt(allowedChars.length)] }
                    .joinToString("")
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
        matchPasswordWithUsername = matchPasswordWithUsername
    )

    // Regenerate the preview list from current inputs and record the exact
    // parameters it was built from, so send can verify identity.
    fun regeneratePreview(occupied: Set<String> = occupiedUsernames(selectedMode)) {
        val params = currentPreviewParams()
        generatedVouchersList.clear()
        generatedVouchersList.addAll(buildVoucherBatch(params, occupied))
        previewParams = params
    }

    LaunchedEffect(selectedMode, selectedProfile, qtyToGenerate, prefixText, usernameLength, generationTypeSeq, startSeqNum, matchPasswordWithUsername, bindMacOnFirstLogin, previewNonce) {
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
            CredentialStrength.assessVoucher(
                sequential = params.sequential,
                usernameLength = params.usernameLength,
                matchPasswordWithUsername = params.matchPasswordWithUsername
            ).warningAr()?.let { warning ->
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
            matchPasswordWithUsername = params.matchPasswordWithUsername,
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

        // Left interactive control panels (X, Y and layouts parameters)
        item(span = { GridItemSpan(12) }) {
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
                        text = "1. خيارات التوليد ونظام الحسابات",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF001E2F)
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
                            onValueChange = { prefixText = it },
                            enabled = !controlsLocked,
                            label = { Text("بادئة الكارت (Prefix)") },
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = if (startSeqNum == 0) "" else startSeqNum.toString(),
                                onValueChange = { startSeqNum = it.toIntOrNull() ?: 0 },
                                enabled = !controlsLocked,
                                label = { Text("رقم البداية التسلسلي") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1.0f)
                            )
                            OutlinedTextField(
                                value = (startSeqNum + qtyToGenerate - 1).toString(),
                                onValueChange = {},
                                enabled = false,
                                label = { Text("رقم النهاية التلقائي") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1.0f)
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("توليد كلمة مرور مطابقة لاسم المستخدم", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                if (matchPasswordWithUsername) {
                                    "رمز دخول موحد (User = Pass) لتسهيل وتسريع تسجيل الدخول"
                                } else {
                                    "كلمة سر منفصلة ${CredentialStrength.SEPARATE_PASSWORD_LENGTH} أحرف وأرقام عشوائية لكل كرت"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = matchPasswordWithUsername,
                            onCheckedChange = { matchPasswordWithUsername = it },
                            enabled = !controlsLocked,
                            colors = SwitchDefaults.colors(checkedTrackColor = Brand.success)
                        )
                    }

                    // Credential strength (audit G01/G02): sequential naming
                    // is named as predictable/zero-entropy here and again in
                    // the confirmation dialog before creation.
                    val credentialAssessment = CredentialStrength.assessVoucher(
                        sequential = generationTypeSeq,
                        usernameLength = usernameLength,
                        matchPasswordWithUsername = matchPasswordWithUsername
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
                                (credentialAssessment.warningAr()?.let { " $it" } ?: ""),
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
                        text = "2. قالب الكارت والتصميم المرئي",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF001E2F)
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
                    Text("المعاينة والتصميم المباشر (تعديل دقة وموضع الخطوط):", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    val previewSample = generatedVouchersList.firstOrNull()
                        ?: TempVoucher(
                            "NETCRAFT-101",
                            if (matchPasswordWithUsername) "NETCRAFT-101" else "K7M4Q9",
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
                            visible = !matchPasswordWithUsername ||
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
                        text = "3. تخطيط صفحة الطباعة وتقسيم الأعمدة",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF001E2F)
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

        // Floating Action/Command Panel inside list
        item(span = { GridItemSpan(12) }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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

        // Section 4: Live Sheet Print Preview (معاينة صفحات الطباعة المتكاملة)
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
                                text = "٤. معاينة صفحات الطباعة المتكاملة",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF001E2F)
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFE2F1FF), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "معاينة حية ذكية للطباعة",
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

        item(span = { GridItemSpan(12) }) {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun PrintVoucherCardItem(
    voucher: TempVoucher,
    theme: CardDesignTheme,
    customImageBitmap: Bitmap?,
    selectedProfilePrice: Int,
    usernameX: Float,
    usernameY: Float,
    passwordX: Float,
    passwordY: Float,
    detailsX: Float,
    detailsY: Float,
    usernameFontSize: Int,
    passwordFontSize: Int,
    detailsFontSize: Int,
    textDesignColor: Color,
    selectedProfile: String
) {
    val style = VoucherCardStyle(
        theme = theme,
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
        profilePrice = selectedProfilePrice
        // No match-password flag in the style: both renderers derive the
        // password line from each card's actual credential (audit B04).
    )
    val bitmap = remember(voucher, style) {
        VoucherPrintRenderer.renderCardBitmap(voucher, style)
    }
    Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
fun PresetDesignItem(
    title: String,
    isSelected: Boolean,
    brush: Brush,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(width = 110.dp, height = 70.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(brush)
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) Color(0xFF60A5FA) else Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(enabled = enabled) { onClick() }
            .padding(8.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (title == "الناصع الأبيض") Color.Black else Color.White,
            modifier = Modifier
                .background(
                    if (title == "الناصع الأبيض") Color.White.copy(alpha = 0.8f) else Color.Black.copy(
                        alpha = 0.4f
                    ), RoundedCornerShape(4.dp)
                )
                .padding(horizontal = 4.dp, vertical = 2.dp)
        )
    }
}


/* =========================================================================
   ONE RENDERER FOR PREVIEW + PRINT (P1 item 13)

   VoucherPrintRenderer draws a voucher card / sheet in PostScript points.
   The live preview, the sheet preview and the system-print job all call it
   with the same VoucherCardStyle and the same CardPrintLayout sheet, so
   preview and print cannot diverge. Text sizes are fixed points derived
   from the size sliders; printer DPI and device font scale never enter
   the geometry (the old dpi/160 factor inflated text x1.875 at 300dpi
   and x3.75 at 600dpi until it clipped).
   ========================================================================= */

/** Immutable style snapshot shared by preview and print. */
data class VoucherCardStyle(
    val theme: CardDesignTheme,
    val customBg: Bitmap?,
    val xUser: Float,
    val yUser: Float,
    val xPass: Float,
    val yPass: Float,
    val xDetails: Float,
    val yDetails: Float,
    val sizeUser: Int,
    val sizePass: Int,
    val sizeDetails: Int,
    val textColorArgb: Int,
    val profileName: String,
    val profilePrice: Int,
    /** Background-image dimming, same value HTML uses (B23/P-07). */
    val bgOverlayOpacity: Float = 0.35f
    // No match-password flag: the password line is derived per card from
    // the actual credential (audit B04).
)

object VoucherPrintRenderer {

    /** Gradient stops per theme — the same colours preview and print use. */
    /** Shared with the HTML style mapper so both renderers use identical colours. */
    fun gradientColors(theme: CardDesignTheme): IntArray = when (theme) {
        CardDesignTheme.CLASSIC_BLUE ->
            intArrayOf(0xFF0F2027.toInt(), 0xFF203A43.toInt(), 0xFF2C5364.toInt())
        CardDesignTheme.ROYAL_GOLD ->
            intArrayOf(0xFF141414.toInt(), 0xFF332010.toInt(), 0xFF141414.toInt())
        CardDesignTheme.SHINY_PURPLE ->
            intArrayOf(0xFF3F2B96.toInt(), 0xFFA8C0FF.toInt())
        CardDesignTheme.MINIMAL_WHITE ->
            intArrayOf(0xFFE2E8F0.toInt(), 0xFFF8FAFC.toInt())
        CardDesignTheme.CUSTOM_IMAGE ->
            intArrayOf(AndroidColor.DKGRAY, AndroidColor.GRAY)
    }

    /**
     * Draw one card inside [rect] (points). Fractional anchors and point
     * text sizes come from [style]; identical for bitmap preview and print.
     */
    fun drawCard(
        canvas: AndroidCanvas,
        rect: AndroidRectF,
        voucher: TempVoucher,
        style: VoucherCardStyle
    ) {
        val radius = minOf(10f, rect.height() * 0.09f)
        val saveCount = canvas.save()
        try {
            val clipPath = AndroidPath().apply {
                addRoundRect(rect, radius, radius, AndroidPath.Direction.CW)
            }
            canvas.clipPath(clipPath)

            val customBg = style.customBg
            if (style.theme == CardDesignTheme.CUSTOM_IMAGE && customBg != null) {
                // Centre-crop the custom image to the card aspect, exactly
                // as the preview bitmap shows it.
                val targetRatio = rect.width() / rect.height()
                val sourceRatio = customBg.width.toFloat() / customBg.height.toFloat()
                val srcRect = if (sourceRatio > targetRatio) {
                    val croppedWidth = (customBg.height * targetRatio).roundToInt()
                    val left = (customBg.width - croppedWidth) / 2
                    AndroidRect(left, 0, left + croppedWidth, customBg.height)
                } else {
                    val croppedHeight = (customBg.width / targetRatio).roundToInt()
                    val top = (customBg.height - croppedHeight) / 2
                    AndroidRect(0, top, customBg.width, top + croppedHeight)
                }
                canvas.drawBitmap(
                    customBg, srcRect, rect,
                    AndroidPaint().apply { isAntiAlias = true; isFilterBitmap = true }
                )
                canvas.drawRect(
                    rect,
                    AndroidPaint().apply {
                        color = VoucherPrintPolicy.overlayShadeArgb(style.bgOverlayOpacity)
                    }
                )
            } else {
                val bgPaint = AndroidPaint().apply {
                    isAntiAlias = true
                    shader = LinearGradient(
                        rect.left, rect.top, rect.right, rect.bottom,
                        gradientColors(style.theme), null, Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(rect, bgPaint)
            }

            val minimal = style.theme == CardDesignTheme.MINIMAL_WHITE
            fun textPaint(sizePt: Float, color: Int, monospace: Boolean = false) =
                AndroidPaint().apply {
                    isAntiAlias = true
                    textAlign = AndroidPaint.Align.CENTER
                    textSize = CardPrintLayout.printTextSizePt(sizePt)
                    this.color = color
                    isFakeBoldText = true
                    if (monospace) typeface = Typeface.MONOSPACE
                }

            // Centre-anchored text shrinks to the width available around
            // its anchor instead of being clipped at a card edge (long
            // prefix/profile names, off-centre anchors).
            fun availableWidth(anchorX: Float): Float =
                (2f * minOf(anchorX - rect.left, rect.right - anchorX) - 8f)
                    .coerceAtLeast(1f)

            fun fit(paint: AndroidPaint, text: String, anchorX: Float) {
                val maxW = availableWidth(anchorX)
                val measured = paint.measureText(text)
                if (measured > maxW) {
                    paint.textSize = (paint.textSize * maxW / measured)
                        .coerceAtLeast(VoucherHtmlTemplate.MIN_CREDENTIAL_FONT_PT)
                }
            }

            // A credential is never clipped: shrink to the minimum
            // readable size, then wrap onto two lines — the same rule as
            // the HTML template (audit B04). Longer than that is excluded
            // upstream by partitionPrintable.
            fun drawCredential(
                paint: AndroidPaint,
                text: String,
                anchorX: Float,
                anchorY: Float
            ) {
                fit(paint, text, anchorX)
                if (paint.measureText(text) <= availableWidth(anchorX)) {
                    canvas.drawText(
                        text, anchorX,
                        VoucherPrintPolicy.centredBaselineY(
                            anchorY, paint.fontMetrics.ascent, paint.fontMetrics.descent
                        ),
                        paint
                    )
                } else {
                    val mid = (text.length + 1) / 2
                    val lineHeight = paint.textSize * 1.15f
                    canvas.drawText(
                        text.substring(0, mid), anchorX,
                        anchorY - lineHeight / 2f - paint.fontMetrics.ascent, paint
                    )
                    canvas.drawText(
                        text.substring(mid), anchorX,
                        anchorY + lineHeight / 2f - paint.fontMetrics.ascent, paint
                    )
                }
            }

            val centerX = rect.left + rect.width() / 2f
            // Brand header
            val brandPaint = textPaint(
                10f,
                if (minimal) AndroidColor.BLACK else AndroidColor.WHITE
            )
            val brandTop = rect.top + rect.height() * 0.08f
            canvas.drawText(
                "شبكة NetCraft", centerX,
                brandTop - brandPaint.fontMetrics.ascent, brandPaint
            )

            // Username
            val inkArgb = VoucherPrintPolicy.readableInkArgb(
                style.textColorArgb, gradientColors(style.theme),
                hasBackgroundImage = style.theme == CardDesignTheme.CUSTOM_IMAGE && customBg != null
            )
            val userPaint = textPaint(style.sizeUser * 0.7f, inkArgb, monospace = true)
            val uX = rect.left + rect.width() * style.xUser
            val uY = rect.top + rect.height() * style.yUser
            drawCredential(userPaint, "U: ${voucher.username}", uX, uY)

            // Password: derived from the actual credential, never a UI
            // flag — a differing password always prints, an empty or
            // username-equal one never does (audit B04).
            if (VoucherHtmlTemplate.shouldShowPassword(
                    voucher.username, voucher.password
                )
            ) {
                val passPaint = textPaint(style.sizePass * 0.7f, inkArgb, monospace = true)
                val pX = rect.left + rect.width() * style.xPass
                val pY = rect.top + rect.height() * style.yPass
                drawCredential(passPaint, "P: ${voucher.password}", pX, pY)
            }

            // Profile + price, one currency source for every renderer.
            val detailsPaint = textPaint(
                style.sizeDetails * 0.7f,
                if (minimal) AndroidColor.DKGRAY else AndroidColor.WHITE
            )
            // No invented profile fallback (audit B03): blank stays blank
            // here and such cards are excluded from print/export upstream.
            val profile = voucher.profile
            val detailsText =
                "باقة: $profile | السعر: ${CardPrintLayout.formatPrice(style.profilePrice)}"
            val dX = rect.left + rect.width() * style.xDetails
            val dY = rect.top + rect.height() * style.yDetails
            fit(detailsPaint, detailsText, rect.left + rect.width() * style.xDetails)
            canvas.drawText(
                detailsText, dX,
                VoucherPrintPolicy.centredBaselineY(
                    dY, detailsPaint.fontMetrics.ascent, detailsPaint.fontMetrics.descent
                ),
                detailsPaint
            )
        } finally {
            canvas.restoreToCount(saveCount)
        }

        // Border last, unclipped.
        val borderPaint = AndroidPaint().apply {
            isAntiAlias = true
            // `this.` matters: the VoucherCardStyle parameter shadows Paint.style
            this.style = AndroidPaint.Style.STROKE
            strokeWidth = 0.75f
            this.color = if (style.theme == CardDesignTheme.MINIMAL_WHITE) {
                0x33000000
            } else {
                0x26FFFFFF
            }
        }
        canvas.drawRoundRect(rect, radius, radius, borderPaint)
    }

    /** Draw one sheet page; [layout] places every card. */
    fun drawPage(
        canvas: AndroidCanvas,
        vouchers: List<TempVoucher>,
        pageIndex: Int,
        layout: CardPrintLayout.Layout,
        style: VoucherCardStyle
    ) {
        val startIndex = pageIndex * layout.cardsPerPage
        if (startIndex >= vouchers.size || pageIndex < 0) return
        val endIndex = minOf(startIndex + layout.cardsPerPage, vouchers.size)
        val saveCount = canvas.save()
        try {
            if (canvas.width > 0 && canvas.height > 0) {
                canvas.scale(
                    canvas.width / layout.pageWidthPt,
                    canvas.height / layout.pageHeightPt
                )
            }
            for (slot in 0 until endIndex - startIndex) {
                val r = layout.cardRect(slot)
                drawCard(
                    canvas,
                    AndroidRectF(r.left, r.top, r.right, r.bottom),
                    vouchers[startIndex + slot],
                    style
                )
            }
        } finally {
            canvas.restoreToCount(saveCount)
        }
    }

    /** Single-card preview bitmap, drawn by [drawCard] at print proportions. */
    fun renderCardBitmap(
        voucher: TempVoucher,
        style: VoucherCardStyle,
        widthPx: Int = 900
    ): Bitmap {
        val heightPx = (widthPx / CardPrintLayout.VOUCHER_CARD_ASPECT).toInt().coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bitmap)
        // Reference card size in points at 3 columns on A4; scale to pixels
        // so text point sizes keep their printed proportion to the card.
        val reference = CardPrintLayout.computeVoucherSheet(columns = 3, cardsPerPageLimit = 12)
        canvas.scale(widthPx / reference.cardWidthPt, heightPx / reference.cardHeightPt)
        drawCard(
            canvas,
            AndroidRectF(0f, 0f, reference.cardWidthPt, reference.cardHeightPt),
            voucher,
            style
        )
        return bitmap
    }

    /** Whole-sheet A4 preview bitmap, drawn by [drawPage]. */
    fun renderPageBitmap(
        vouchers: List<TempVoucher>,
        columns: Int,
        cardsPerPageLimit: Int,
        style: VoucherCardStyle,
        scale: Float = 1.5f
    ): Bitmap {
        val layout = CardPrintLayout.computeVoucherSheet(columns, cardsPerPageLimit)
        val bitmap = Bitmap.createBitmap(
            (layout.pageWidthPt * scale).toInt().coerceAtLeast(1),
            (layout.pageHeightPt * scale).toInt().coerceAtLeast(1),
            Bitmap.Config.ARGB_8888
        )
        val canvas = AndroidCanvas(bitmap)
        canvas.drawColor(AndroidColor.WHITE)
        // drawPage scales layout points onto the canvas size, which already
        // includes `scale` pixels per point.
        drawPage(canvas, vouchers, 0, layout, style)
        return bitmap
    }
}

class VoucherPDFPrinter(
    private val context: Context,
    private val vouchers: List<TempVoucher>,
    private val style: VoucherCardStyle,
    private val cols: Int,
    private val cardsPerPage: Int
) {
    fun startPrintFlow() {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager == null) {
            AppFeedback.info("خدمة الطباعة غير متوفرة في هذا الجهاز!", long = true)
            return
        }
        if (vouchers.isEmpty()) {
            AppFeedback.info("لا توجد كروت مستهدفة للطباعة!", long = true)
            return
        }

        val printAdapter = object : PrintDocumentAdapter() {
            private var mPdfDocument: PrintedPdfDocument? = null
            private var layout: CardPrintLayout.Layout =
                CardPrintLayout.computeVoucherSheet(cols, cardsPerPage)
            private var mTotalPages = layout.pageCount(vouchers.size)

            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                mPdfDocument?.close()
                mPdfDocument = PrintedPdfDocument(context, newAttributes)
                // Resolve the sheet from the printer's media size and
                // minimum margins. Resolution/DPI is deliberately ignored:
                // the print canvas is in points, so text and geometry are
                // identical at 150/300/600 dpi.
                val media = newAttributes.mediaSize
                val margins = newAttributes.minMargins
                layout = if (media != null) {
                    CardPrintLayout.computeVoucherSheet(
                        columns = cols,
                        cardsPerPageLimit = cardsPerPage,
                        pageWidthPt = CardPrintLayout.milsToPt(
                            media.widthMils - (margins?.leftMils ?: 0) - (margins?.rightMils ?: 0)
                        ),
                        pageHeightPt = CardPrintLayout.milsToPt(
                            media.heightMils - (margins?.topMils ?: 0) - (margins?.bottomMils ?: 0)
                        )
                    )
                } else {
                    CardPrintLayout.computeVoucherSheet(cols, cardsPerPage)
                }
                mTotalPages = layout.pageCount(vouchers.size)

                val info = PrintDocumentInfo.Builder("NetCraft_Vouchers.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(mTotalPages)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                val pdfDocument = mPdfDocument
                if (pdfDocument == null) {
                    callback.onWriteFailed("تعذر إنشاء ملف الطباعة.")
                    return
                }
                try {
                    val requested = pages.filter { it.getStart() <= it.getEnd() }
                        .flatMap { r -> (r.getStart()..minOf(r.getEnd(), mTotalPages - 1)).toList() }
                        .filter { it in 0 until mTotalPages }
                        .distinct()
                        .sorted()
                        .ifEmpty { (0 until mTotalPages).toList() }

                    for (pageNumber in requested) {
                        if (cancellationSignal?.isCanceled == true) {
                            callback.onWriteCancelled()
                            return
                        }
                        val page = pdfDocument.startPage(pageNumber)
                        VoucherPrintRenderer.drawPage(
                            page.canvas, vouchers, pageNumber, layout, style
                        )
                        pdfDocument.finishPage(page)
                    }

                    FileOutputStream(destination.fileDescriptor).use { out ->
                        pdfDocument.writeTo(out)
                    }
                    callback.onWriteFinished(
                        requested.map { PageRange(it, it) }.toTypedArray()
                    )
                } catch (e: Exception) {
                    callback.onWriteFailed(e.localizedMessage)
                } finally {
                    pdfDocument.close()
                    mPdfDocument = null
                }
            }
        }

        // Request A4 with zero minimum margins so the printable area matches
        // the previewed sheet as closely as the printer allows.
        val attributes = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setMinMargins(PrintAttributes.Margins(0, 0, 0, 0))
            .build()
        printManager.print("NetCraft Cards", printAdapter, attributes)
    }
}

/** ARGB int -> "#RRGGBB" for the HTML template's validated colour variables. */
private fun argbToHex(argb: Int): String =
    String.format(Locale.US, "#%06X", argb and 0xFFFFFF)

/**
 * Non-interactive HTML preview (single card or A4 sheet) in the hardened
 * WebView: JavaScript disabled, only the asset font is served. Reloads
 * only when the generated document actually changes.
 */
@Composable
private fun VoucherHtmlPreview(html: String, modifier: Modifier = Modifier) {
    var webViewRef by remember { mutableStateOf<android.webkit.WebView?>(null) }
    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
            webViewRef = null
        }
    }
    AndroidView(
        factory = { ctx ->
            VoucherHtmlWebViews.create(ctx).also { webView ->
                webViewRef = webView
                webView.tag = html
                VoucherHtmlWebViews.loadHtml(webView, html)
            }
        },
        update = { webView ->
            if (webView.tag != html) {
                webView.tag = html
                VoucherHtmlWebViews.loadHtml(webView, html)
            }
        },
        modifier = modifier
    )
}
