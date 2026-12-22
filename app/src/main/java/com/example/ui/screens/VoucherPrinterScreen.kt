package com.example.ui.screens

import com.example.core.common.AppDispatchers
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.capped
import com.example.ui.components.FieldLimits
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing



import com.example.ui.components.AppFeedback
import com.example.ui.components.ParallelBatchProgressBar
import com.example.ui.components.ParallelSessionSelector
import com.example.ui.components.SecretTextField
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
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.data.local.GeneratedBatchEntity
import com.example.data.local.RouterConnection
import com.example.data.local.RouterIdentity
import com.example.data.local.fromCards
import com.example.data.local.toCards
import com.example.data.model.HotspotProfile
import com.example.data.model.HotspotUser
import com.example.data.model.UserManagerProfile
import com.example.data.model.UserManagerUser
import com.example.domain.cards.CardCreationOptions
import com.example.domain.cards.CardImport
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

/** Enum state survives rotation/process death by name, never by ordinal. */
private inline fun <reified T : Enum<T>> enumSaver(): Saver<T, String> =
    Saver(save = { it.name }, restore = { name -> enumValues<T>().firstOrNull { it.name == name } })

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
    val suffix: String,
    val sequential: Boolean,
    val usernameLength: Int,
    val usernameKind: CardCreationOptions.CharSetKind,
    val excludedChars: Set<Char>,
    val startSeqNum: Int,
    val passwordPattern: CardCreationOptions.PasswordPattern,
    val passwordLength: Int,
    val passwordKind: CardCreationOptions.CharSetKind,
    val fixedPassword: String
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
    val suffix: String = "",
    val sequential: Boolean,
    val usernameLength: Int,
    val startSeqNum: Int,
    val passwordPattern: CardCreationOptions.PasswordPattern =
        CardCreationOptions.PasswordPattern.SAME_AS_USERNAME,
    val vouchers: List<TempVoucher>,
    val posName: String = "",
    val showPosOnCard: Boolean = false,
    val registration: CardCreationOptions.BatchRegistration =
        CardCreationOptions.BatchRegistration.NEW,
    val existingBatchId: String? = null,
    val existingBatchLabel: String = "",
    val note: String = "",
    val comment: String = "",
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
    val hotspotProfiles by viewModel.hotspotProfiles.collectAsStateWithLifecycle()
    val userManagerProfiles by viewModel.userManagerProfiles.collectAsStateWithLifecycle()
    val parallelSessions by viewModel.parallelVoucherSessions.collectAsStateWithLifecycle()
    val batchProgress by viewModel.batchProgress.collectAsStateWithLifecycle()
    val savedConnections by viewModel.savedConnections.collectAsStateWithLifecycle()
    val currentConnection by viewModel.currentConnection.collectAsStateWithLifecycle()
    val isConnectingRouter by viewModel.isConnecting.collectAsStateWithLifecycle()
    val routerConnectionError by viewModel.connectionError.collectAsStateWithLifecycle()
    val batchHistory by viewModel.batchHistory.collectAsStateWithLifecycle()

    // 2. Settings States
    var selectedMode by rememberSaveable(stateSaver = enumSaver()) { mutableStateOf(initialMode) }
    var selectedProfile by rememberSaveable { mutableStateOf("") }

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
    var generationTypeSeq by rememberSaveable { mutableStateOf(false) } // true = sequential numbers, false = random
    var usernameLength by rememberSaveable { mutableStateOf(CredentialStrength.VOUCHER_DEFAULT_USERNAME_LENGTH) }
    var usernameKind by rememberSaveable(stateSaver = enumSaver()) {
        mutableStateOf(CardCreationOptions.CharSetKind.READABLE_UPPER_DIGITS)
    }
    var prefixText by rememberSaveable { mutableStateOf("A") }
    var suffixText by rememberSaveable { mutableStateOf("") }
    var excludedCharInput by rememberSaveable { mutableStateOf("") }
    var qtyToGenerate by rememberSaveable { mutableStateOf(10) }
    var pageCountInput by rememberSaveable { mutableStateOf("") }
    var startSeqNum by rememberSaveable { mutableStateOf(1001) }
    var sequenceStartInput by rememberSaveable { mutableStateOf("1001") }
    var sequenceEndInput by rememberSaveable { mutableStateOf("") }
    // Password patterns: same as username / random (length + charset) /
    // one fixed password for the batch (explicitly weak, always confirms).
    var passwordPattern by rememberSaveable(stateSaver = enumSaver()) {
        mutableStateOf(CardCreationOptions.PasswordPattern.SAME_AS_USERNAME)
    }
    var passwordLength by rememberSaveable { mutableStateOf(6) }
    var passwordKind by rememberSaveable(stateSaver = enumSaver()) {
        mutableStateOf(CardCreationOptions.CharSetKind.READABLE_UPPER_DIGITS)
    }
    var fixedPasswordInput by remember { mutableStateOf("") }

    // Searchable package/router options + add dialogs.
    var optionsSearchQuery by rememberSaveable { mutableStateOf("") }
    var pendingRouterSwitch by remember { mutableStateOf<RouterConnection?>(null) }
    var showAddRouterDialog by remember { mutableStateOf(false) }
    var newRouterNameInput by rememberSaveable { mutableStateOf("") }
    var newRouterHostInput by rememberSaveable { mutableStateOf("") }
    var newRouterPortInput by rememberSaveable { mutableStateOf("8729") }
    var newRouterUserInput by rememberSaveable { mutableStateOf("") }
    var newRouterPasswordInput by remember { mutableStateOf("") }
    var newRouterUseSsl by rememberSaveable { mutableStateOf(true) }
    var newRouterRememberPassword by rememberSaveable { mutableStateOf(true) }
    var showAddProfileDialog by remember { mutableStateOf(false) }
    var newProfileNameInput by rememberSaveable { mutableStateOf("") }
    var newProfilePriceInput by rememberSaveable { mutableStateOf("") }
    var newProfileSharedInput by rememberSaveable { mutableStateOf("1") }
    var newProfileRateInput by rememberSaveable { mutableStateOf("") }

    // Point of sale: options persist in the shared template prefs (same
    // key the User Manager dialog reads), shown on the card on request.
    val posPrefs = remember {
        context.getSharedPreferences("card_templates_prefs", Context.MODE_PRIVATE)
    }
    var posList by remember {
        mutableStateOf(
            listOf(CardCreationOptions.NO_POS_LABEL) +
                CardCreationOptions.decodePosOptions(
                    posPrefs.getString("pos_options", null)
                )
        )
    }
    var selectedPos by rememberSaveable { mutableStateOf(CardCreationOptions.NO_POS_LABEL) }
    var showPosOnCard by rememberSaveable { mutableStateOf(false) }
    var showAddPosDialog by remember { mutableStateOf(false) }
    var newPosInput by remember { mutableStateOf("") }

    // Batch registration: new record or join an existing batch + note.
    var batchRegistration by remember {
        mutableStateOf(CardCreationOptions.BatchRegistration.NEW)
    }
    var existingBatchId by remember { mutableStateOf<String?>(null) }
    var existingBatchLabel by rememberSaveable { mutableStateOf("") }
    var batchNoteInput by rememberSaveable { mutableStateOf("") }
    var batchTablePage by remember { mutableIntStateOf(1) }
    var selectedBatchId by remember { mutableStateOf<String?>(null) }

    // Excel/CSV import through the existing CardImport engine.
    var importFileResult by remember { mutableStateOf<CardImport.Result?>(null) }
    var importFileIdentity by remember { mutableStateOf("") }
    // Set when prefix input was cut at the length cap, so the field can
    // explain the truncation instead of silently swallowing characters.
    var prefixTruncated by remember { mutableStateOf(false) }
    // MAC Bind is not implemented: permanently off, switch disabled and
    // labelled as such below. Never wire this to true without the feature.
    val bindMacOnFirstLogin = false

    // 3. Design Canvas Customizations
    var designTheme by rememberSaveable(stateSaver = enumSaver()) { mutableStateOf(CardDesignTheme.CLASSIC_BLUE) }
    var customImageBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // HTML stage: renderer choice (HTML default, Canvas fallback), the
    // persisted background image and its overlay shade. All three survive
    // closing the app via VoucherBackgroundStore preferences/filesDir.
    val backgroundStore = remember { VoucherBackgroundStore(context) }
    var voucherRenderer by rememberSaveable(stateSaver = enumSaver()) { mutableStateOf(backgroundStore.renderer()) }
    var bgOverlay by rememberSaveable { mutableStateOf(backgroundStore.overlayOpacity()) }
    var bgState by remember { mutableStateOf(VoucherBackgroundStore.State.NONE) }
    var bgDataUri by remember { mutableStateOf<String?>(null) }
    var importingBg by remember { mutableStateOf(false) }

    // PDF export (HTML path): progress, cancellation and the result dialog.
    var exportProgress by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var exportResult by remember { mutableStateOf<VoucherHtmlPdfExporter.Result?>(null) }
    var exportJob by remember { mutableStateOf<Job?>(null) }

    // Coordinates percentages (0.0f to 1.0f) representing placement on visual voucher
    var usernameX by rememberSaveable { mutableStateOf(0.5f) }
    var usernameY by rememberSaveable { mutableStateOf(0.35f) }
    var passwordX by rememberSaveable { mutableStateOf(0.5f) }
    var passwordY by rememberSaveable { mutableStateOf(0.55f) }
    var detailsX by rememberSaveable { mutableStateOf(0.5f) }
    var detailsY by rememberSaveable { mutableStateOf(0.80f) }

    // Sizes & Colors
    var usernameFontSize by rememberSaveable { mutableStateOf(14) }
    var passwordFontSize by rememberSaveable { mutableStateOf(12) }
    var detailsFontSize by rememberSaveable { mutableStateOf(10) }
    // Stored as ARGB Int: Color itself is not saveable, Int survives rotation.
    var textDesignColorArgb by rememberSaveable { mutableStateOf(0xFFFFFFFF.toInt()) }
    val textDesignColor = Color(textDesignColorArgb)

    // 4. Print Sheets Configuration
    var columnsCount by rememberSaveable { mutableStateOf(3) }
    var limitPerPage by rememberSaveable { mutableStateOf(12) }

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
        textColorArgb = textDesignColorArgb,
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
        textColor = argbToHex(textDesignColorArgb),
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
    // Point of sale frozen with the batch; live selection only pre-send.
    val effectivePosName = sentSnapshot?.posName ?: selectedPos
    val effectiveShowPos = sentSnapshot?.showPosOnCard ?: showPosOnCard

    /** Display copy carrying the POS in the details line; router data stays clean. */
    fun withPosDetails(voucher: TempVoucher): TempVoucher =
        voucher.copy(
            profile = CardCreationOptions.profileDetailsText(
                voucher.profile, effectivePosName, effectiveShowPos
            )
        )

    fun htmlCards(vouchers: List<TempVoucher>): List<VoucherHtmlTemplate.Card> =
        vouchers.map { voucher ->
            VoucherHtmlTemplate.Card(
                username = voucher.username,
                password = voucher.password,
                // No invented profile: a blank profile stays blank and
                // the card is excluded from print/export below. Price comes
                // from the frozen batch snapshot, not the live selection.
                profile = CardCreationOptions.profileDetailsText(
                    voucher.profile, effectivePosName, effectiveShowPos
                ),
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
            customImageBitmap = withContext(AppDispatchers.io) { backgroundStore.loadBitmap() }
            bgDataUri = withContext(AppDispatchers.io) { backgroundStore.loadDataUri() }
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
                val result = withContext(AppDispatchers.io) {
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
        val allowedChars = CardCreationOptions.pool(
            params.usernameKind, params.excludedChars
        )
        val passwordChars = CardCreationOptions.pool(
            params.passwordKind, params.excludedChars
        )
        val used = occupied.toMutableSet()
        val result = ArrayList<TempVoucher>(params.quantity)
        var nextSequence = params.startSeqNum
        repeat(params.quantity) {
            val userStr = if (params.sequential) {
                var candidate: String
                var attempts = 0
                do {
                    candidate = "${params.prefix}${nextSequence++}${params.suffix}"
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
                    candidate = "${params.prefix}$randomSeq${params.suffix}"
                    attempts++
                } while (candidate in used && attempts < 100)
                // Practically unreachable; guarantees uniqueness even if the
                // random space is exhausted.
                if (candidate in used) {
                    candidate =
                        "${params.prefix}${UUID.randomUUID().toString().take(8)}${params.suffix}"
                }
                candidate
            }
            used.add(userStr)
            // Password per explicit pattern: same as username, random
            // (operator length + charset, SecureRandom), or one fixed
            // password for the whole batch (explicitly weak, confirmed).
            val passStr = when (params.passwordPattern) {
                CardCreationOptions.PasswordPattern.SAME_AS_USERNAME -> userStr
                CardCreationOptions.PasswordPattern.RANDOM ->
                    (1..params.passwordLength)
                        .map {
                            passwordChars[secureRandom.nextInt(passwordChars.length)]
                        }
                        .joinToString("")
                CardCreationOptions.PasswordPattern.FIXED -> params.fixedPassword
                CardCreationOptions.PasswordPattern.EMPTY -> ""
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

    fun excludedCharsNow(): Set<Char> =
        CardCreationOptions.normalizeDigits(excludedCharInput).toSet()

    fun currentPreviewParams(): VoucherPreviewParams = VoucherPreviewParams(
        mode = selectedMode,
        profile = selectedProfile,
        quantity = qtyToGenerate.coerceIn(0, MAX_VOUCHERS_PER_BATCH),
        prefix = CardCreationOptions.normalizeDigits(prefixText),
        suffix = CardCreationOptions.normalizeDigits(suffixText),
        sequential = generationTypeSeq,
        usernameLength = usernameLength,
        usernameKind = usernameKind,
        excludedChars = excludedCharsNow(),
        startSeqNum = startSeqNum,
        passwordPattern = passwordPattern,
        passwordLength = passwordLength,
        passwordKind = passwordKind,
        fixedPassword = fixedPasswordInput
    )

    /** Domain assessment of the current generation controls. */
    fun currentAssessment(): CardCreationOptions.Assessment {
        val params = currentPreviewParams()
        return CardCreationOptions.assess(
            CardCreationOptions.Spec(
                sequential = params.sequential,
                usernameCoreLength = params.usernameLength,
                usernamePool = CardCreationOptions.pool(
                    params.usernameKind, params.excludedChars
                ),
                passwordPattern = params.passwordPattern,
                passwordLength = params.passwordLength,
                passwordPool = CardCreationOptions.pool(
                    params.passwordKind, params.excludedChars
                )
            )
        )
    }

    /** Error when registering into an existing batch is not yet valid. */
    fun registrationError(): String? {
        if (batchRegistration != CardCreationOptions.BatchRegistration.EXISTING) {
            return null
        }
        return if (selectedMode == VoucherMode.USER_MANAGER) {
            val existing = batchHistory.firstOrNull { it.batchId == existingBatchId }
            when {
                existing == null ->
                    "اختر الدفعة الموجودة التي ستُسجَّل فيها الكروت أولاً"
                existing.profileName != selectedProfile ->
                    "الدفعة الموجودة المختارة لباقة \"${existing.profileName}\" " +
                        "لا لباقة \"$selectedProfile\"؛ اختر دفعة من الباقة " +
                        "نفسها أو سجّل دفعة جديدة"
                else -> null
            }
        } else {
            // Hotspot has no local batch registry; the existing batch is
            // identified by its label in every card comment.
            if (existingBatchLabel.isBlank()) {
                "أدخل اسم أو رقم الدفعة الموجودة لتسجيل كروت Hotspot فيها"
            } else {
                null
            }
        }
    }

    /** Card comment freezing registration + POS + note for this submission. */
    fun submissionComment(): String = CardCreationOptions.batchComment(
        registration = batchRegistration,
        existingBatchRef = if (selectedMode == VoucherMode.USER_MANAGER) {
            existingBatchId.orEmpty()
        } else {
            existingBatchLabel.trim()
        },
        posName = selectedPos,
        showPosOnCard = showPosOnCard,
        note = batchNoteInput
    )

    // Two-way pages<->cards and sequence start/end/count synchronisation.
    fun syncPagesFromQty() {
        pageCountInput = if (qtyToGenerate > 0) {
            CardCreationOptions.pagesForCards(qtyToGenerate, limitPerPage)
                .toString()
        } else {
            ""
        }
    }

    fun syncSequenceEndFromQty() {
        if (!generationTypeSeq) return
        sequenceEndInput = CardCreationOptions.sequenceEnd(
            startSeqNum.toLong(), qtyToGenerate.toLong()
        )?.toString().orEmpty()
    }

    fun onQtyInput(raw: String) {
        qtyToGenerate = (CardCreationOptions.parseNonNegativeInt(raw) ?: 0)
            .coerceIn(0, MAX_VOUCHERS_PER_BATCH)
        syncPagesFromQty()
        syncSequenceEndFromQty()
    }

    fun onPageCountInput(raw: String) {
        pageCountInput = CardCreationOptions.normalizeDigits(raw)
            .filter { it.isDigit() }
        val pages = CardCreationOptions.parseNonNegativeInt(pageCountInput)
        if (pages != null && pages > 0) {
            qtyToGenerate = CardCreationOptions.cardsForPages(pages, limitPerPage)
                .coerceAtMost(MAX_VOUCHERS_PER_BATCH)
            syncSequenceEndFromQty()
        }
    }

    fun onSequenceStartInput(raw: String) {
        sequenceStartInput = CardCreationOptions.normalizeDigits(raw)
            .filter { it.isDigit() }
        startSeqNum = CardCreationOptions.parseNonNegativeInt(sequenceStartInput) ?: 0
        syncSequenceEndFromQty()
    }

    fun onSequenceEndInput(raw: String) {
        sequenceEndInput = CardCreationOptions.normalizeDigits(raw)
            .filter { it.isDigit() }
        val end = CardCreationOptions.parseNonNegativeInt(sequenceEndInput)
        if (end != null && startSeqNum >= 1) {
            val count = CardCreationOptions.sequenceCount(
                startSeqNum.toLong(), end.toLong()
            )
            if (count != null && count <= MAX_VOUCHERS_PER_BATCH.toLong()) {
                qtyToGenerate = count.toInt()
                syncPagesFromQty()
            }
        }
    }

    // Regenerate the preview list from current inputs and record the exact
    // parameters it was built from, so send can verify identity.
    fun regeneratePreview(occupied: Set<String> = occupiedUsernames(selectedMode)) {
        val params = currentPreviewParams()
        generatedVouchersList.clear()
        generatedVouchersList.addAll(buildVoucherBatch(params, occupied))
        previewParams = params
    }

    LaunchedEffect(limitPerPage) {
        if (!controlsLocked) syncPagesFromQty()
    }

    LaunchedEffect(
        selectedMode, selectedProfile, qtyToGenerate, prefixText, suffixText,
        usernameLength, usernameKind, excludedCharInput, generationTypeSeq,
        startSeqNum, passwordPattern, passwordLength, passwordKind,
        fixedPasswordInput, previewNonce
    ) {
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

    /**
     * Persist the batch record for created cards (UM and Hotspot alike):
     * a fresh record, or merged into the existing batch of the SAME mode
     * (printed-at and creation time preserved). Cards are AES-GCM
     * encrypted at rest in generated_batches; the mode column keeps the
     * two registries apart for reprint and drift checks.
     */
    fun saveBatchRecord(
        snapshot: VoucherBatchSnapshot,
        succeeded: List<TempVoucher>,
        journalId: String,
    ) {
        if (succeeded.isEmpty()) return
        val connection = viewModel.currentConnection.value ?: return
        val created = succeeded.map { voucher ->
            UserManagerUser(
                username = voucher.username,
                password = voucher.password,
                profile = voucher.profile,
                comment = snapshot.comment
            )
        }
        val existing = if (
            snapshot.registration == CardCreationOptions.BatchRegistration.EXISTING
        ) {
            batchHistory.firstOrNull {
                it.batchId == snapshot.existingBatchId &&
                    it.mode == snapshot.mode.name
            }
        } else {
            null
        }
        if (existing != null) {
            val existingCards = runCatching { existing.toCards() }.getOrNull()
            if (existingCards == null) {
                AppFeedback.error(
                    "تعذر قراءة كروت الدفعة الموجودة ${existing.batchId} من " +
                        "التخزين المحلي؛ أُنشئت الكروت على الراوتر ولم يُدمج " +
                        "السجل حتى لا تُفقد كروته القديمة.",
                    long = true
                )
                return
            }
            val merged = CardCreationOptions.mergeByKey(existingCards, created) {
                it.username
            }
            viewModel.saveGeneratedBatch(
                existing.copy(
                    count = merged.size,
                    cardsJson = GeneratedBatchEntity.fromCards(
                        batchId = existing.batchId,
                        routerKey = existing.routerKey,
                        date = existing.date,
                        profileName = existing.profileName,
                        pricePerCard = existing.pricePerCard,
                        prefix = existing.prefix,
                        routerHost = existing.routerHost,
                        cards = merged,
                        createdAtEpochMs = existing.createdAtEpochMs
                    ).cardsJson
                )
            )
        } else {
            viewModel.saveGeneratedBatch(
                GeneratedBatchEntity.fromCards(
                    batchId = journalId,
                    routerKey = RouterIdentity.of(connection),
                    date = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US)
                        .format(Date()),
                    profileName = snapshot.profile,
                    pricePerCard = snapshot.price,
                    prefix = snapshot.prefix,
                    routerHost = connection.host,
                    cards = created,
                    mode = snapshot.mode.name
                )
            )
        }
    }

    // Excel/CSV import: existing CardImport engine + preview, then the
    // same sync, journal/outbox creation and registration as generation.
    fun startFileImport(
        accepted: List<CardImport.ImportedCard>,
        identity: String,
    ) {
        if (controlsLocked) return
        if (accepted.size > MAX_VOUCHERS_PER_BATCH) {
            AppFeedback.info(
                "الحد الأقصى $MAX_VOUCHERS_PER_BATCH كرت في الدفعة هنا؛ " +
                    "قسّم الملف أو استورده من شاشة User Manager.",
                long = true
            )
            return
        }
        val otherProfiles = accepted.map { it.profile }.distinct()
            .filter { it != selectedProfile }
        if (otherProfiles.isNotEmpty()) {
            AppFeedback.error(
                "الملف يحمل كروتاً لباقات أخرى (${otherProfiles.joinToString("، ")}) " +
                    "غير الباقة المختارة \"$selectedProfile\"؛ اختر باقة الملف " +
                    "أو قسّمه. لم يُنشأ أي كرت.",
                long = true
            )
            return
        }
        registrationError()?.let {
            AppFeedback.info(it, long = true)
            return
        }
        if (!viewModel.isConnected.value) {
            AppFeedback.info("اتصل بالراوتر أولاً قبل الاستيراد.", long = true)
            return
        }
        val comment = submissionComment()
        val imported = accepted.map { card ->
            TempVoucher(
                username = card.username,
                password = card.password,
                profile = card.profile,
                securityCode = "",
                bindOnFirstLogin = false
            )
        }
        val snapshot = VoucherBatchSnapshot(
            mode = selectedMode,
            profile = selectedProfile,
            price = selectedProfilePrice,
            quantity = imported.size,
            prefix = "IMP",
            sequential = false,
            usernameLength = 0,
            startSeqNum = 0,
            vouchers = imported,
            posName = selectedPos,
            showPosOnCard = showPosOnCard,
            registration = batchRegistration,
            existingBatchId = existingBatchId,
            existingBatchLabel = existingBatchLabel,
            note = batchNoteInput,
            comment = comment,
            htmlStyle = htmlStyle,
            voucherStyle = voucherStyle,
            columns = columnsCount,
            limitPerPage = limitPerPage,
            renderer = voucherRenderer
        )
        sentSnapshot = snapshot
        pushedToRouter = false
        isGeneratingAndAdding = true
        syncStatusText = "جاري مزامنة كروت الراوتر قبل الاستيراد..."
        scope.launch {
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
                AppFeedback.error(
                    syncError ?: "تعذرت مزامنة كروت الراوتر. لم يُستورد أي كرت."
                )
                return@launch
            }
            val occupied = occupiedUsernames(snapshot.mode)
            val collisions = snapshot.vouchers.filter { it.username in occupied }
            if (collisions.isNotEmpty()) {
                isGeneratingAndAdding = false
                sentSnapshot = null
                syncStatusText = null
                previewNonce++
                AppFeedback.error(
                    "أسماء موجودة أصلاً على الراوتر عند المزامنة الطازجة: " +
                        collisions.take(10).joinToString("، ") { it.username } +
                        ". لم يُستورد أي كرت.",
                    long = true
                )
                return@launch
            }
            val journalId = identity.ifBlank { CardImport.newImportBatchName() }
            fun finishImport(printableNames: Set<String>, errorMessage: String?) {
                val succeeded = snapshot.vouchers
                    .filter { it.username in printableNames }
                generatedVouchersList.clear()
                generatedVouchersList.addAll(succeeded)
                isGeneratingAndAdding = false
                syncStatusText = null
                if (succeeded.isNotEmpty()) {
                    pushedToRouter = true
                    saveBatchRecord(snapshot, succeeded, journalId)
                    viewModel.writeActivityLog(
                        "استيراد كروت من ملف",
                        "تم استيراد ${succeeded.size} كرت لباقة ${snapshot.profile}."
                    )
                } else {
                    sentSnapshot = null
                    pushedToRouter = false
                    previewNonce++
                }
                when {
                    errorMessage == null -> AppFeedback.success(
                        "تم استيراد ${succeeded.size} كرت بنجاح."
                    )
                    succeeded.isNotEmpty() ->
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
                            comment = snapshot.comment
                        )
                    },
                    batchName = journalId,
                    onSuccess = { created ->
                        finishImport(created.map { it.name }.toSet(), null)
                    },
                    onError = { err, created ->
                        finishImport(created.map { it.name }.toSet(), err)
                    }
                )
            } else {
                viewModel.batchAddUserManagerUsers(
                    users = snapshot.vouchers.map { voucher ->
                        UserManagerUser(
                            username = voucher.username,
                            password = voucher.password,
                            profile = voucher.profile,
                            downloadLimit = "unlimited",
                            comment = snapshot.comment
                        )
                    },
                    batchName = journalId,
                    onSuccess = { created ->
                        finishImport(created.map { it.username }.toSet(), null)
                    },
                    onError = { err, created ->
                        finishImport(created.map { it.username }.toSet(), err)
                    }
                )
            }
        }
    }

    val importFilePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = withContext(AppDispatchers.io) {
                runCatching {
                    val bytes = context.contentResolver.openInputStream(uri)?.use {
                        CardImport.readLimited(it)
                    } ?: error("تعذّرت قراءة الملف")
                    CardImport.parseAuto(
                        bytes = bytes,
                        existingUsernames = occupiedUsernames(selectedMode),
                        defaultProfile = selectedProfile,
                        knownProfiles = if (selectedMode == VoucherMode.HOTSPOT) {
                            viewModel.hotspotProfiles.value.map { it.name }.toSet()
                        } else {
                            viewModel.userManagerProfiles.value.map { it.name }.toSet()
                        },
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
        if (!params.prefix.matches(Regex("^[A-Za-z0-9_-]*$")) ||
            !params.suffix.matches(Regex("^[A-Za-z0-9_-]*$"))
        ) {
            AppFeedback.info("البادئة واللاحقة يجب أن تكونا أحرفاً إنجليزية أو أرقاماً أو - أو _ فقط.", long = true)
            return
        }
        if (params.prefix.length > VoucherPrinterPolicy.MAX_PREFIX_LENGTH ||
            params.suffix.length > VoucherPrinterPolicy.MAX_PREFIX_LENGTH
        ) {
            AppFeedback.info(
                "البادئة أو اللاحقة أطول من الحد الأقصى (${VoucherPrinterPolicy.MAX_PREFIX_LENGTH} حرفاً)؛ قصّرها أولاً.",
                long = true
            )
            return
        }
        if (!params.sequential && CardCreationOptions.pool(
                params.usernameKind, params.excludedChars
            ).isEmpty()
        ) {
            AppFeedback.info("لا توجد محارف متاحة لاسم المستخدم بعد الاستبعاد.", long = true)
            return
        }
        if (params.passwordPattern == CardCreationOptions.PasswordPattern.FIXED) {
            CardCreationOptions.validateFixedPassword(params.fixedPassword)?.let {
                AppFeedback.info(it, long = true)
                return
            }
        }
        if (params.passwordPattern == CardCreationOptions.PasswordPattern.RANDOM) {
            if (params.passwordLength !in 4..30) {
                AppFeedback.info("طول كلمة السر العشوائية يجب أن يكون من 4 إلى 30 حرفاً.", long = true)
                return
            }
            if (CardCreationOptions.pool(
                    params.passwordKind, params.excludedChars
                ).isEmpty()
            ) {
                AppFeedback.info("لا توجد محارف متاحة لكلمة السر بعد الاستبعاد.", long = true)
                return
            }
        }
        registrationError()?.let {
            AppFeedback.info(it, long = true)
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
            // Domain gate: sequential/fixed/empty/short configurations
            // confirm explicitly; a fixed password is weak by definition.
            currentAssessment().warningAr()?.let { warning ->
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
            suffix = params.suffix,
            sequential = params.sequential,
            usernameLength = params.usernameLength,
            startSeqNum = params.startSeqNum,
            passwordPattern = params.passwordPattern,
            vouchers = generatedVouchersList.toList(),
            posName = selectedPos,
            showPosOnCard = showPosOnCard,
            registration = batchRegistration,
            existingBatchId = existingBatchId,
            existingBatchLabel = existingBatchLabel,
            note = batchNoteInput,
            comment = submissionComment(),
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
                    saveBatchRecord(snapshot, succeededVouchers, journalId)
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
                            comment = "توليد تلقائي بالجملة | ${snapshot.comment}"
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
                            downloadLimit = "unlimited",
                            comment = snapshot.comment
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


    // Searchable option dropdown with an optional add button (package /
    // router / point of sale / existing batch selectors).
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
                label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            if (showSearch) OutlinedTextField(
                value = query,
                onValueChange = { query = it.capped(FieldLimits.SEARCH) },
                enabled = !controlsLocked,
                singleLine = true,
                placeholder = { Text("ابحث…") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                modifier = Modifier.semantics { contentDescription = "ابحث" }.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { expanded = true },
                        enabled = !controlsLocked,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            value.ifBlank { "—" },
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Filled.UnfoldMore, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = expanded && !controlsLocked,
                        onDismissRequest = { expanded = false }
                    ) {
                        if (filtered.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("لا نتائج مطابقة للبحث") },
                                enabled = false,
                                onClick = {}
                            )
                        } else {
                            filtered.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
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
                    OutlinedButton(
                        onClick = onAdd,
                        enabled = !controlsLocked,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = addDescription)
                    }
                }
            }
        }
    }

    /** Character-set / letter-case selector chips. */
    @Composable
    fun CharsetChips(
        label: String,
        selected: CardCreationOptions.CharSetKind,
        onSelect: (CardCreationOptions.CharSetKind) -> Unit,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                CardCreationOptions.CharSetKind.entries.forEach { kind ->
                    val isSelected = selected == kind
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) Brand.accent
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable(enabled = !controlsLocked) { onSelect(kind) }
                            .padding(horizontal = Spacing.md, vertical = 6.dp)
                    ) {
                        Text(
                            kind.labelAr,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    // Batch registration section: new record or join an existing batch,
    // plus the operator note. PDF export stays in the print step below.
    @Composable
    fun RegistrationSection() {
        Card(
            shape = RoundedCornerShape(Radii.xl),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "تسجيل الدفعة",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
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
                    Text("دفعة جديدة", style = MaterialTheme.typography.bodySmall)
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
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (batchRegistration ==
                    CardCreationOptions.BatchRegistration.EXISTING
                ) {
                    if (selectedMode == VoucherMode.USER_MANAGER) {
                        if (batchHistory.isEmpty()) {
                            Text(
                                "لا دفعات User Manager مسجلة على هذا الراوتر بعد؛ " +
                                    "سجّل دفعة جديدة أولاً.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            val options = batchHistory.map { batch ->
                                "${batch.batchId} • ${batch.profileName} • " +
                                    "${batch.count} كرت • ${batch.date}"
                            }
                            val selectedLabel = batchHistory
                                .firstOrNull { it.batchId == existingBatchId }
                                ?.let { batch ->
                                    "${batch.batchId} • ${batch.profileName} • " +
                                        "${batch.count} كرت • ${batch.date}"
                                }.orEmpty()
                            OptionDropdown(
                                label = "الدفعة الموجودة (يُختار معها باقة الدفعة نفسها)",
                                value = selectedLabel,
                                options = options,
                                onSelect = { label ->
                                    val batch = batchHistory.firstOrNull {
                                        label.startsWith(it.batchId + " •")
                                    }
                                    if (batch != null) {
                                        existingBatchId = batch.batchId
                                        selectedProfile = batch.profileName
                                        selectedBatchId = batch.batchId
                                    }
                                }
                            )
                        }
                    } else {
                        OutlinedTextField(
                            value = existingBatchLabel,
                            onValueChange = { existingBatchLabel = it },
                            enabled = !controlsLocked,
                            singleLine = true,
                            label = { Text("اسم أو رقم الدفعة الموجودة") },
                            supportingText = {
                                Text(
                                    "كروت Hotspot تُسجَّل بتعليق كل كرت على " +
                                        "الراوتر وسجل النشاط؛ لا سجل دفعات محلياً لها"
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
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
                    label = { Text("ملاحظة الدفعة (اختيارية)") },
                    supportingText = {
                        Text("تُحفظ مع التسجيل ونقطة البيع في تعليق كل كرت")
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "تصدير PDF متاح في خطوة الطباعة بعد إنشاء الكروت على الراوتر.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
        horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        // Main Screen Header inside Grid span 12
        item(span = { GridItemSpan(12) }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.padding(top = Spacing.sm)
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
                        Spacer(modifier = Modifier.height(Spacing.xs))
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
          Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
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
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(Radii.md))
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
                    shape = RoundedCornerShape(Radii.sm),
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
                    shape = RoundedCornerShape(Radii.sm),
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
                shape = RoundedCornerShape(Radii.xl),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.md), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = VoucherPrinterPolicy.STEP_TITLES[0] + " (خيارات الباقة والراوتر)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )


                    // Searchable package + router options: one field filters
                    // the profile chips and the saved-router list.
                    OutlinedTextField(
                        value = optionsSearchQuery,
                        onValueChange = { optionsSearchQuery = it.capped(FieldLimits.SEARCH) },
                        enabled = !controlsLocked,
                        singleLine = true,
                        placeholder = { Text("ابحث في الباقات والراوترات…") },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.semantics { contentDescription = "ابحث في الباقات والراوترات" }.fillMaxWidth()
                    )
                    Text(
                        text = "الراوتر الحالي: " + (
                            currentConnection?.let {
                                "${it.name} (${it.host}:${it.port})"
                            } ?: "غير متصل"
                        ) + if (isConnectingRouter) " — جارٍ الاتصال…" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (routerConnectionError != null) {
                        Text(
                            routerConnectionError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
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
                            val target = savedConnections.firstOrNull {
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

                    // Profile Picker
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("اختر بروفايل الخدمة المعتمد:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            OutlinedButton(
                                onClick = { showAddProfileDialog = true },
                                enabled = !controlsLocked,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "إضافة باقة")
                                Spacer(modifier = Modifier.width(Spacing.xs))
                                Text("إضافة باقة", fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(Spacing.xs))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            val allProfiles = if (selectedMode == VoucherMode.HOTSPOT) hotspotProfiles.map { it.name } else userManagerProfiles.map { it.name }
                            val activeList = CardCreationOptions.filterByQuery(
                                allProfiles, optionsSearchQuery
                            )
                            if (allProfiles.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Color(0xFFDDE3EA), RoundedCornerShape(Radii.sm))
                                        .padding(Spacing.md)
                                ) {
                                    Text("لا توجد باقات متوفرة على الراوتر! أنشئ باقة أولاً؛ لن تُولّد كروت بباقة افتراضية.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            } else if (activeList.isEmpty()) {
                                Text(
                                    "لا باقة مطابقة للبحث.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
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
                                            .padding(horizontal = Spacing.md, vertical = 6.dp)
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

                    // Point of sale + show-on-card (both modes).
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
                            .clickable(enabled = !controlsLocked) {
                                showPosOnCard = !showPosOnCard
                            }
                            .padding(vertical = Spacing.xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = showPosOnCard,
                            enabled = !controlsLocked,
                            onCheckedChange = { showPosOnCard = it }
                        )
                        Text(
                            "إظهار نقطة البيع على الكرت",
                            style = MaterialTheme.typography.bodyMedium
                        )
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
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        OutlinedTextField(
                            value = if (qtyToGenerate == 0) "" else qtyToGenerate.toString(),
                            onValueChange = { raw -> onQtyInput(raw) },
                            supportingText = {
                                Text("الحد الأقصى $MAX_VOUCHERS_PER_BATCH كرت في الدفعة")
                            },
                            enabled = !controlsLocked,
                            label = { Text("عدد الكروت") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )

                        // Pages <-> cards two-way sync (limitPerPage per page).
                        OutlinedTextField(
                            value = pageCountInput,
                            onValueChange = { raw -> onPageCountInput(raw) },
                            supportingText = {
                                Text("متزامن مع الكروت ($limitPerPage بالصفحة)")
                            },
                            enabled = !controlsLocked,
                            label = { Text("عدد الصفحات") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        OutlinedTextField(
                            value = prefixText,
                            onValueChange = { raw ->
                                val limited = VoucherPrinterPolicy.limitPrefixInput(
                                    CardCreationOptions.normalizeDigits(raw)
                                )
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

                        OutlinedTextField(
                            value = suffixText,
                            onValueChange = { raw ->
                                suffixText = VoucherPrinterPolicy.limitPrefixInput(
                                    CardCreationOptions.normalizeDigits(raw)
                                ).value
                            },
                            enabled = !controlsLocked,
                            label = { Text("لاحقة الكارت (Suffix)") },
                            supportingText = {
                                Text("الحد الأقصى ${VoucherPrinterPolicy.MAX_PREFIX_LENGTH} حرفاً")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Numeric Mode Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.0f)) {
                            Text("وضع التسمية والأرقام:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = !generationTypeSeq, onClick = { generationTypeSeq = false }, enabled = !controlsLocked)
                                Text("رموز عشوائية", style = MaterialTheme.typography.bodySmall)
                                Spacer(modifier = Modifier.width(Spacing.md))
                                RadioButton(selected = generationTypeSeq, onClick = { generationTypeSeq = true }, enabled = !controlsLocked)
                                Text("تسلسلي متتالي (أرقام بداية/نهاية)", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    // Conditional Sequential properties: editable start and
                    // end (Arabic digits normalised), synced with quantity.
                    AnimatedVisibility(visible = generationTypeSeq) {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            OutlinedTextField(
                                value = sequenceStartInput,
                                onValueChange = { onSequenceStartInput(it) },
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
                                value = sequenceEndInput,
                                onValueChange = { onSequenceEndInput(it) },
                                enabled = !controlsLocked,
                                label = { Text("رقم النهاية التسلسلي") },
                                supportingText = {
                                    if (qtyToGenerate < 1) {
                                        Text("أدخل عدد كروت 1 أو أكثر")
                                    } else {
                                        Text("كتابة النهاية تحسب العدد")
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1.0f)
                            )
                        }
                        Text(
                            text = "النهاية اسمية دون تخطي الأسماء المشغولة على " +
                                "الراوتر؛ عند وجود أسماء مشغولة داخل النطاق تتجاوز " +
                                "النهاية الفعلية الرقم المدخل.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        }
                    }

                    // Conditional Random properties: length + charset/case.
                    AnimatedVisibility(visible = !generationTypeSeq) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("طول اسم المستخدم العشوائي:", style = MaterialTheme.typography.bodySmall)
                                Slider(
                                    value = usernameLength.toFloat(),
                                    onValueChange = { usernameLength = it.toInt() },
                                    valueRange = 4f..20f,
                                    steps = 15,
                                    enabled = !controlsLocked,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 6.dp)
                                )
                                Text("$usernameLength أحرف", fontWeight = FontWeight.Bold)
                            }
                            CharsetChips(
                                label = "مجموعة محارف اسم المستخدم:",
                                selected = usernameKind,
                                onSelect = { usernameKind = it }
                            )
                        }
                    }

                    // Excluded characters (username + password pools).
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = excludedCharInput,
                            onValueChange = {
                                excludedCharInput =
                                    CardCreationOptions.normalizeDigits(it)
                            },
                            enabled = !controlsLocked,
                            singleLine = true,
                            label = { Text("استبعاد محارف") },
                            supportingText = {
                                Text("مثال: 0O1Il — تُستبعد من الاسم وكلمة السر")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                excludedCharInput = CredentialStrength
                                    .withSimilarExcluded(excludedCharsNow())
                                    .joinToString("")
                            },
                            enabled = !controlsLocked,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "استبعاد المتشابهات (${CredentialStrength.SIMILAR_CHARS})",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Password pattern: same as username / random (length +
                    // charset) / one fixed password (explicitly weak).
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        Text(
                            "كلمة المرور:",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = passwordPattern ==
                                    CardCreationOptions.PasswordPattern.SAME_AS_USERNAME,
                                onClick = {
                                    passwordPattern =
                                        CardCreationOptions.PasswordPattern.SAME_AS_USERNAME
                                },
                                enabled = !controlsLocked
                            )
                            Column {
                                Text(
                                    "مماثلة لاسم المستخدم",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "رمز دخول موحد (User = Pass)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = passwordPattern ==
                                    CardCreationOptions.PasswordPattern.RANDOM,
                                onClick = {
                                    passwordPattern =
                                        CardCreationOptions.PasswordPattern.RANDOM
                                },
                                enabled = !controlsLocked
                            )
                            Column {
                                Text(
                                    "عشوائية لكل كرت",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "طول ومجموعة محارف من اختيارك (SecureRandom)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        AnimatedVisibility(
                            visible = passwordPattern ==
                                CardCreationOptions.PasswordPattern.RANDOM
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "طول كلمة السر:",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Slider(
                                        value = passwordLength.toFloat(),
                                        onValueChange = {
                                            passwordLength = it.toInt()
                                        },
                                        valueRange = 4f..16f,
                                        steps = 11,
                                        enabled = !controlsLocked,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 6.dp)
                                    )
                                    Text(
                                        "$passwordLength أحرف",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                CharsetChips(
                                    label = "مجموعة محارف كلمة السر:",
                                    selected = passwordKind,
                                    onSelect = { passwordKind = it }
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = passwordPattern ==
                                    CardCreationOptions.PasswordPattern.FIXED,
                                onClick = {
                                    passwordPattern =
                                        CardCreationOptions.PasswordPattern.FIXED
                                },
                                enabled = !controlsLocked
                            )
                            Column {
                                Text(
                                    "ثابتة لكل الكروت",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "ضعيفة صراحة: من يعرفها يجرّبها على كل الأسماء",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Brand.onWarningContainer
                                )
                            }
                        }
                        AnimatedVisibility(
                            visible = passwordPattern ==
                                CardCreationOptions.PasswordPattern.FIXED
                        ) {
                            SecretTextField(value = fixedPasswordInput, onValueChange = { fixedPasswordInput = it }, label = "كلمة السر الثابتة لكل الكروت", supportingText = "0 بت إضافية من كلمة المرور؛ سيُطلب تأكيد صريح يسمّي الخطر قبل الإنشاء", enabled = !controlsLocked, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                        }
                    }

                    // Credential strength (domain): sequential and fixed
                    // configurations are named weak here and again in the
                    // confirmation dialog before creation.
                    val credentialAssessment = currentAssessment()
                    val weakCredential = credentialAssessment.requiresConfirmation()
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (weakCredential) {
                            Color(0xFFFFFBEB)
                        } else {
                            Color(0xFFF0FDF4)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (weakCredential) {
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
                                (credentialAssessment.warningAr()
                                    ?.let { " $it" } ?: ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (weakCredential) {
                                Brand.onWarningContainer
                            } else {
                                Brand.onSuccessContainer
                            },
                            modifier = Modifier.padding(Spacing.md)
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
                shape = RoundedCornerShape(Radii.xl),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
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
                            Spacer(modifier = Modifier.width(Spacing.sm))
                            Text("جاري معالجة الصورة وحفظها...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Filled.CloudUpload, contentDescription = null)
                            Spacer(modifier = Modifier.width(Spacing.sm))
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
                                Spacer(modifier = Modifier.width(Spacing.sm))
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
                            Spacer(modifier = Modifier.width(Spacing.sm))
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
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        Text("المعاينة والتصميم المباشر (تعديل دقة وموضع الخطوط):", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Box(
                            modifier = Modifier
                                .background(
                                    if (pushedToRouter) Color(0xFFF0FDF4)
                                    else Color(0xFFFFFBEB),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = Spacing.xs)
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
                            when (passwordPattern) {
                                CardCreationOptions.PasswordPattern
                                    .SAME_AS_USERNAME -> "NETCRAFT-101"
                                CardCreationOptions.PasswordPattern.RANDOM ->
                                    "•".repeat(passwordLength.coerceIn(1, 30))
                                CardCreationOptions.PasswordPattern.FIXED ->
                                    "••••••"
                                CardCreationOptions.PasswordPattern.EMPTY -> ""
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
                        val livePreviewBitmap = remember(
                            previewSample, effectiveVoucherStyle,
                            effectivePosName, effectiveShowPos
                        ) {
                            VoucherPrintRenderer.renderCardBitmap(
                                withPosDetails(previewSample), effectiveVoucherStyle
                            )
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
                            Column(modifier = Modifier.padding(Spacing.md)) {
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
                            visible = passwordPattern !=
                                CardCreationOptions.PasswordPattern.SAME_AS_USERNAME ||
                                generatedVouchersList.any {
                                    VoucherHtmlTemplate.shouldShowPassword(
                                        it.username, it.password
                                    )
                                }
                        ) {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
                                Column(modifier = Modifier.padding(Spacing.md)) {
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
                            Column(modifier = Modifier.padding(Spacing.md)) {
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
                                        .clickable(enabled = !controlsLocked) { textDesignColorArgb = c.toArgb() }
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
                shape = RoundedCornerShape(Radii.xl),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                    Text(
                        text = VoucherPrinterPolicy.STEP_TITLES[3] + " (تخطيط صفحة الطباعة وتقسيم الأعمدة)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.md)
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
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        OutlinedTextField(
                            value = pageCountInput,
                            onValueChange = { onPageCountInput(it) },
                            enabled = !controlsLocked,
                            singleLine = true,
                            label = { Text("عدد الصفحات") },
                            supportingText = {
                                Text("متزامن مع عدد الكروت باتجاهين")
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = if (qtyToGenerate == 0) "" else qtyToGenerate.toString(),
                            onValueChange = { onQtyInput(it) },
                            enabled = !controlsLocked,
                            singleLine = true,
                            label = { Text("عدد الكروت") },
                            supportingText = {
                                Text("الحد الأقصى $MAX_VOUCHERS_PER_BATCH")
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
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
                            .padding(Spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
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
                shape = RoundedCornerShape(Radii.xl),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.padding(bottom = Spacing.lg)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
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
                                .padding(horizontal = 10.dp, vertical = Spacing.xs)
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
                                shape = RoundedCornerShape(Radii.sm),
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
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xl)) {
                            pages.forEachIndexed { p, pageVouchers ->
                              key(p) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Color(0xFFDDE3EA), RoundedCornerShape(16.dp))
                                        .background(Brand.surfaceSubtle)
                                        .padding(Spacing.lg),
                                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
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

                                    val pageBitmap = remember(
                                        pageVouchers, effectiveColumns,
                                        effectiveLimitPerPage, effectiveVoucherStyle,
                                        effectivePosName, effectiveShowPos
                                    ) {
                                        VoucherPrintRenderer.renderPageBitmap(
                                            vouchers = pageVouchers.map {
                                                withPosDetails(it)
                                            },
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


        // Batch registration (new/existing + note).
        item(span = { GridItemSpan(12) }) {
            RegistrationSection()
        }

        // Recent User Manager batches: paginated table; selecting a row
        // registers the next cards into it and adopts its profile. There
        // is no navigation callback into batch management from this
        // screen, so selection links registration instead of navigating.
        item(span = { GridItemSpan(12) }) {
            Card(
                shape = RoundedCornerShape(Radii.xl),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "آخر دفعات User Manager",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (selectedMode != VoucherMode.USER_MANAGER) {
                        Text(
                            "سجل الدفعات المحلي خاص بـUser Manager؛ كروت Hotspot " +
                                "تُسجَّل بتعليق الكرت على الراوتر وسجل النشاط.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else if (batchHistory.isEmpty()) {
                        Text(
                            "لا دفعات مسجلة على هذا الراوتر بعد.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val pageInfo = CardCreationOptions.paginate(
                            batchHistory.size, batchTablePage, 5
                        )
                        CardCreationOptions.pageSlice(
                            batchHistory, pageInfo.page, 5
                        ).forEach { batch ->
                            val isSelectedBatch = selectedBatchId == batch.batchId
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                                    .copy(alpha = 0.4f),
                                border = BorderStroke(
                                    if (isSelectedBatch) 2.dp else 1.dp,
                                    if (isSelectedBatch) Brand.accent
                                    else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !controlsLocked) {
                                        selectedBatchId =
                                            if (isSelectedBatch) null else batch.batchId
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                                ) {
                                    Text(
                                        "${batch.batchId} • ${batch.count} كرت • " +
                                            "${batch.profileName} • ${batch.date}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (isSelectedBatch) {
                                        val batchCards = remember(batch.batchId) {
                                            runCatching { batch.toCards() }
                                                .getOrDefault(emptyList())
                                        }
                                        val parsedComment = CardCreationOptions
                                            .parseBatchComment(
                                                batchCards.firstOrNull()?.comment
                                                    .orEmpty()
                                            )
                                        Text(
                                            text = (parsedComment.posName?.let {
                                                "نقطة البيع: $it • "
                                            } ?: "") +
                                                (parsedComment.note?.let {
                                                    "ملاحظة: $it • "
                                                } ?: "") +
                                                if (batchCards.isNotEmpty()) {
                                                    "الكروت: " + batchCards.take(20)
                                                        .joinToString("، ") {
                                                            it.username
                                                        } +
                                                        if (batchCards.size > 20) {
                                                            " و${batchCards.size - 20} أخرى"
                                                        } else {
                                                            ""
                                                        }
                                                } else {
                                                    "لا كروت مقروءة في سجل هذه الدفعة"
                                                },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme
                                                .onSurfaceVariant
                                        )
                                        TextButton(
                                            onClick = {
                                                batchRegistration =
                                                    CardCreationOptions
                                                        .BatchRegistration.EXISTING
                                                existingBatchId = batch.batchId
                                                selectedProfile = batch.profileName
                                                AppFeedback.info(
                                                    "ستُسجَّل الكروت القادمة في " +
                                                        "الدفعة ${batch.batchId} " +
                                                        "وباقتها ${batch.profileName}",
                                                    long = true
                                                )
                                            },
                                            enabled = !controlsLocked
                                        ) {
                                            Text(
                                                "تسجيل الكروت القادمة في هذه الدفعة",
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (batchHistory.size > 5) {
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
                                    Text("السابق")
                                }
                                Text(
                                    "صفحة ${pageInfo.page} من ${pageInfo.pageCount} " +
                                        "(${batchHistory.size} دفعة)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                TextButton(
                                    onClick = {
                                        batchTablePage = (pageInfo.page + 1)
                                            .coerceAtMost(pageInfo.pageCount)
                                    },
                                    enabled = pageInfo.page < pageInfo.pageCount &&
                                        !controlsLocked
                                ) {
                                    Text("التالي")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Excel/CSV import tab-equivalent section: existing CardImport
        // engine + preview, then the same creation/registration path.
        item(span = { GridItemSpan(12) }) {
            Card(
                shape = RoundedCornerShape(Radii.xl),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "استيراد Excel أو CSV",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "يُقرأ الملف بمحرك الاستيراد القائم وتظهر معاينة " +
                            "بالمقبول والمرفوض والاعتماد الضعيف قبل أي إنشاء؛ " +
                            "الصفوف بلا باقة تأخذ الباقة المختارة أعلاه، ثم " +
                            "تُزامَن الكروت ويُفحص التصادم وتُسجَّل الدفعة " +
                            "كالتوليد تماماً (الحد $MAX_VOUCHERS_PER_BATCH كرت هنا).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = {
                            if (selectedProfile.isBlank()) {
                                AppFeedback.info(
                                    "اختر باقة أولاً؛ الصفوف بلا باقة في " +
                                        "الملف تأخذ اختيارك الصريح",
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
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.TableChart, contentDescription = null)
                        Spacer(modifier = Modifier.width(Spacing.sm))
                        Text(
                            "اختيار ملف Excel أو CSV للاستيراد",
                            fontWeight = FontWeight.Bold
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
                    .padding(vertical = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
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
                        Spacer(modifier = Modifier.width(Spacing.md))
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
                        Spacer(modifier = Modifier.width(Spacing.sm))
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
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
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
                                vouchers = printable.map { withPosDetails(it) },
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
                    Spacer(modifier = Modifier.width(Spacing.sm))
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
                        Spacer(modifier = Modifier.width(Spacing.sm))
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
            Spacer(modifier = Modifier.height(48.dp))
        }
    }

    // --- Add point of sale (persisted, shared with User Manager) ---
    if (showAddPosDialog) {
        AlertDialog(
            onDismissRequest = { showAddPosDialog = false },
            title = { Text("إضافة نقطة بيع جديدة", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newPosInput,
                    onValueChange = { newPosInput = it.capped(FieldLimits.NAME) },
                    enabled = !controlsLocked,
                    singleLine = true,
                    label = { Text("اسم نقطة البيع أو المتجر") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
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
                            posPrefs.edit()
                                .putString(
                                    "pos_options",
                                    CardCreationOptions.encodePosOptions(posList)
                                )
                                .apply()
                            selectedPos = newPosInput.trim()
                            newPosInput = ""
                            showAddPosDialog = false
                        }
                    }
                ) {
                    Text("إضافة")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddPosDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // --- Add package for the current mode ---
    if (showAddProfileDialog) {
        AlertDialog(
            onDismissRequest = { showAddProfileDialog = false },
            title = {
                Text(
                    if (selectedMode == VoucherMode.HOTSPOT) {
                        "إضافة باقة Hotspot جديدة"
                    } else {
                        "إضافة باقة User Manager جديدة"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newProfileNameInput,
                        onValueChange = { newProfileNameInput = it.capped(FieldLimits.NAME) },
                        enabled = !controlsLocked,
                        singleLine = true,
                        label = { Text("اسم الباقة") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    if (selectedMode == VoucherMode.USER_MANAGER) {
                        OutlinedTextField(
                            value = newProfilePriceInput,
                            onValueChange = {
                                newProfilePriceInput = CardCreationOptions
                                    .normalizeDigits(it)
                                    .filter { ch -> ch.isDigit() }
                            },
                            enabled = !controlsLocked,
                            singleLine = true,
                            label = { Text("السعر") },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    } else {
                        OutlinedTextField(
                            value = newProfileSharedInput,
                            onValueChange = {
                                newProfileSharedInput = CardCreationOptions
                                    .normalizeDigits(it)
                                    .filter { ch -> ch.isDigit() }
                            },
                            enabled = !controlsLocked,
                            singleLine = true,
                            label = { Text("عدد المستخدمين المشتركين") },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = newProfileRateInput,
                            onValueChange = { newProfileRateInput = it },
                            enabled = !controlsLocked,
                            singleLine = true,
                            label = { Text("حد السرعة (اختياري، مثال 2M/2M)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !controlsLocked && newProfileNameInput.isNotBlank(),
                    onClick = {
                        val profName = newProfileNameInput.trim()
                        val existingNames = if (
                            selectedMode == VoucherMode.HOTSPOT
                        ) {
                            hotspotProfiles.map { it.name }
                        } else {
                            userManagerProfiles.map { it.name }
                        }
                        if (profName in existingNames) {
                            AppFeedback.info(
                                "الباقة \"$profName\" موجودة أصلاً على الراوتر",
                                long = true
                            )
                            return@Button
                        }
                        if (selectedMode == VoucherMode.HOTSPOT) {
                            viewModel.addHotspotProfile(
                                HotspotProfile(
                                    name = profName,
                                    sharedUsers = newProfileSharedInput
                                        .ifBlank { "1" },
                                    rateLimit = newProfileRateInput.trim()
                                        .ifBlank { "unlimited" }
                                ),
                                onSuccess = {
                                    selectedProfile = profName
                                    newProfileNameInput = ""
                                    showAddProfileDialog = false
                                    AppFeedback.success("تمت إضافة الباقة $profName")
                                },
                                onError = { err -> AppFeedback.error(err, long = true) }
                            )
                        } else {
                            viewModel.addUserManagerProfile(
                                profile = UserManagerProfile(
                                    name = profName,
                                    validity = "30d",
                                    price = CardCreationOptions
                                        .parseNonNegativeInt(newProfilePriceInput)
                                        ?: 0,
                                    sharedUsers = 1
                                ),
                                onSuccess = {
                                    selectedProfile = profName
                                    newProfileNameInput = ""
                                    showAddProfileDialog = false
                                    AppFeedback.success("تمت إضافة الباقة $profName")
                                },
                                onError = { err -> AppFeedback.error(err, long = true) }
                            )
                        }
                    }
                ) {
                    Text("حفظ الباقة")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddProfileDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // --- Confirm router switch ---
    pendingRouterSwitch?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingRouterSwitch = null },
            title = { Text("تبديل الراوتر", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "الاتصال بـ \"${target.name}\" (${target.host}:${target.port})؟ " +
                        "ستُعاد مزامنة الباقات والكروت من الراوتر الجديد، " +
                        "ولن يُنشأ أي كرت أثناء التبديل."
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
                    }
                ) {
                    Text("اتصال", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRouterSwitch = null }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // --- Add router (connect + save through the existing flow) ---
    if (showAddRouterDialog) {
        AlertDialog(
            onDismissRequest = { showAddRouterDialog = false },
            title = { Text("إضافة راوتر", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newRouterNameInput,
                        onValueChange = { newRouterNameInput = it.capped(FieldLimits.NAME) },
                        enabled = !controlsLocked,
                        singleLine = true,
                        label = { Text("اسم الراوتر") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = newRouterHostInput,
                        onValueChange = { newRouterHostInput = it.capped(FieldLimits.HOST) },
                        enabled = !controlsLocked,
                        singleLine = true,
                        label = { Text("العنوان (IP أو نطاق)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = newRouterPortInput,
                        onValueChange = {
                            newRouterPortInput = CardCreationOptions
                                .normalizeDigits(it)
                                .filter { ch -> ch.isDigit() }
                        },
                        enabled = !controlsLocked,
                        singleLine = true,
                        label = { Text("المنفذ") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = newRouterUserInput,
                        onValueChange = { newRouterUserInput = it.capped(FieldLimits.USERNAME) },
                        enabled = !controlsLocked,
                        singleLine = true,
                        label = { Text("اسم مستخدم الراوتر") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    SecretTextField(value = newRouterPasswordInput, onValueChange = { newRouterPasswordInput = it }, label = "كلمة مرور الراوتر", enabled = !controlsLocked, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = newRouterUseSsl,
                            onCheckedChange = { newRouterUseSsl = it },
                            enabled = !controlsLocked
                        )
                        Text("اتصال آمن SSL", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.width(Spacing.sm))
                        Checkbox(
                            checked = newRouterRememberPassword,
                            onCheckedChange = { newRouterRememberPassword = it },
                            enabled = !controlsLocked
                        )
                        Text("حفظ كلمة المرور", style = MaterialTheme.typography.bodySmall)
                    }
                    if (routerConnectionError != null) {
                        Text(
                            routerConnectionError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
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
                            AppFeedback.info(
                                "أدخل منفذاً صحيحاً من 1 إلى 65535", long = true
                            )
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
                    }
                ) {
                    Text("اتصال وحفظ", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddRouterDialog = false }) {
                    Text("إلغاء")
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
                startFileImport(accepted, importFileIdentity)
            }
        )
    }
}
