package com.example.ui.screens
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing

import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ExitToApp

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.GeneratedBatchEntity
import com.example.data.local.RouterIdentity
import com.example.data.local.fromCards
import com.example.data.local.toCards
import com.example.data.model.UserManagerProfile
import com.example.data.model.UserManagerSession
import com.example.data.model.UserManagerUser
import com.example.data.repository.RouterInputValidation
import com.example.ui.theme.CairoFontFamily
import com.example.ui.viewmodel.MikroTikViewModel
import com.example.feature.print.CardPrintAndExportHelper
import com.example.ui.components.RefreshableListContainer
import com.example.ui.theme.Brand
import com.example.ui.theme.netCraftColors
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random

data class UserManagerMenuItem(
    val id: Int,
    val title: String,
    val icon: ImageVector,
    val gradientColors: List<Color>,
    val iconTint: Color = Brand.primary
)

data class GeneratedBatchRecord(
    val batchId: String,
    val date: String,
    val profileName: String,
    val count: Int,
    val pricePerCard: Int,
    val prefix: String,
    /** The exact cards created for this batch, in generation order. Printing/PDF/Excel use only these. */
    val cards: List<UserManagerUser> = emptyList(),
    /** First print time (epoch ms); 0 = never printed. Reprint needs
     *  explicit confirmation: cards may already be sold (B24). */
    val printedAtEpochMs: Long = 0L,
    /** True when a credential edit left this record possibly stale
     *  (ambiguous write): reprint/export needs explicit verification
     *  confirmation, never silent stale credentials. */
    val credentialsStale: Boolean = false,
    /** CardBatchMode name (USER_MANAGER / HOTSPOT). */
    val mode: String = "USER_MANAGER"
)

/**
 * Returns exactly the cards that belong to [batch] — never every card that merely
 * shares the same profile. Falls back to a prefix match (capped at the batch count)
 * only for records created before cards were tracked.
 */
fun GeneratedBatchRecord.resolveCards(routerUsers: List<UserManagerUser>): List<UserManagerUser> {
    if (cards.isNotEmpty()) {
        // Reconcile the frozen record with live router state: a card whose
        // password changed since the batch was recorded must print/export
        // the CURRENT credential, not the frozen one. A frozen username
        // absent from a non-empty live list was renamed/deleted — printing
        // it would sell a credential that does not log in, so it is
        // excluded (credentialDrift names it for the warning gate). With
        // no live list (not synced yet) the frozen record is all we have.
        if (routerUsers.isEmpty()) return cards
        val liveByName = routerUsers.associateBy { it.username }
        return cards.mapNotNull { frozen ->
            val live = liveByName[frozen.username] ?: return@mapNotNull null
            frozen.copy(
                password = live.password,
                profile = live.profile.ifBlank { frozen.profile },
                active = live.active,
            )
        }
    }
    if (prefix.isBlank()) return emptyList()
    return routerUsers
        .filter { it.username.startsWith(prefix) && (profileName.isBlank() || it.profile == profileName) }
        .take(count.coerceAtLeast(0))
}

/**
 * Usernames in this batch whose frozen credential no longer matches the
 * live router list (password changed, or card renamed/deleted). Empty
 * when there is no live list to compare against. Print/export gates on
 * this (plus [GeneratedBatchRecord.credentialsStale]) so stale paper is
 * never produced silently.
 */
fun GeneratedBatchRecord.credentialDrift(routerUsers: List<UserManagerUser>): List<String> {
    if (cards.isEmpty() || routerUsers.isEmpty()) return emptyList()
    val liveByName = routerUsers.associateBy { it.username }
    return cards.filter { frozen ->
        val live = liveByName[frozen.username]
        live == null || live.password != frozen.password
    }.map { it.username }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserManagerScreen(
    viewModel: MikroTikViewModel,
    onBack: () -> Unit = {},
    /** Profile filter from dashboard batch navigation: opens card
     *  management filtered by this profile, then is consumed. */
    initialCardProfileFilter: String? = null,
    onCardFilterConsumed: () -> Unit = {},
) {
    val colors = netCraftColors()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val conn by viewModel.currentConnection.collectAsStateWithLifecycle()
    val isConnected by viewModel.isConnected.collectAsStateWithLifecycle()
    val userManagerUsers by viewModel.userManagerUsers.collectAsStateWithLifecycle()
    val userManagerProfiles by viewModel.userManagerProfiles.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current

    // Dialog & Screen states
    var showAddCardsDialog by remember { mutableStateOf(false) }
    var showManageCardsDialog by remember { mutableStateOf(false) }
    var pendingCardProfileFilter by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(initialCardProfileFilter) {
        if (initialCardProfileFilter != null) {
            pendingCardProfileFilter = initialCardProfileFilter
            showManageCardsDialog = true
            onCardFilterConsumed()
        }
    }

    var showManageProfilesDialog by remember { mutableStateOf(false) }
    var showBatchReportsDialog by remember { mutableStateOf(false) }
    var showDeviceReportsDialog by remember { mutableStateOf(false) }
    var showIpBindingsDialog by remember { mutableStateOf(false) }
    var showAdvancedDialog by remember { mutableStateOf(false) }
    var showMaintenanceDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showAddServiceDialog by remember { mutableStateOf(false) }
    var showDistributorsDialog by remember { mutableStateOf(false) }

    var showPowerDialog by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    // Hoisted so closing/reopening a dialog cannot reset an in-flight guard
    // and allow the same destructive/creating operation twice.
    var isGeneratingBackup by remember { mutableStateOf(false) }
    var isPowerOperating by remember { mutableStateOf(false) }
    var printingBatchId by remember { mutableStateOf<String?>(null) }
    var journalDismissConfirmId by remember { mutableStateOf<String?>(null) }
    var resumingJournalId by remember { mutableStateOf<String?>(null) }
    val batchProgress by viewModel.batchProgress.collectAsStateWithLifecycle()

    // Batch records — persisted in Room (generated_batches) so history and
    // the exact created cards survive app restarts. batchHistory is already
    // filtered to the current router identity by the ViewModel;
    // legacyBatchHistory holds pre-v9 host-only rows, shown separately in
    // the dialog (delete-only) and never merged into this router's list.
    val batchHistory by viewModel.batchHistory.collectAsStateWithLifecycle()
    val legacyBatchHistory by viewModel.legacyBatchHistory.collectAsStateWithLifecycle()
    val legacyReconciliationCount by viewModel.legacyReconciliationCount.collectAsStateWithLifecycle()
    val incompleteJournals by viewModel.incompleteBatchJournals.collectAsStateWithLifecycle()
    val cardOutbox by viewModel.cardOutbox.collectAsStateWithLifecycle()
    val staleBatchIds by viewModel.staleBatchIds
        .collectAsStateWithLifecycle(initialValue = emptySet())
    val incompleteCredentialChanges by viewModel.incompleteCredentialChanges
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val credentialProgress by viewModel.credentialChangeProgress
        .collectAsStateWithLifecycle()
    var resumingCredentialId by remember { mutableStateOf<String?>(null) }
    var stalePrintConfirmedId by remember { mutableStateOf<String?>(null) }

    // toCards() throws on unreadable stored cards instead of returning an
    // empty list. A current-router batch that fails to parse is EXCLUDED
    // (an empty-cards record would fall back to prefix matching and could
    // print cards that are not part of the batch) and the failure is shown.
    // A legacy batch is kept with no cards so it can still be deleted from
    // the reconciliation section, where printing is already impossible.
    val batchMapping = remember(batchHistory, legacyBatchHistory, staleBatchIds) {
        var readError: String? = null
        fun mapRecords(
            entities: List<GeneratedBatchEntity>,
            keepUnreadable: Boolean
        ): List<GeneratedBatchRecord> = entities.mapNotNull { e ->
            val cards = try {
                e.toCards()
            } catch (ex: Exception) {
                readError = "تعذر قراءة كروت الدفعة ${e.batchId} من التخزين المحلي؛ " +
                    "لن تُطبع هذه الدفعة. ${ex.message ?: ""}".trim()
                if (!keepUnreadable) return@mapNotNull null
                emptyList()
            }
            GeneratedBatchRecord(
                batchId = e.batchId,
                date = e.date,
                profileName = e.profileName,
                count = e.count,
                pricePerCard = e.pricePerCard,
                prefix = e.prefix,
                cards = cards,
                printedAtEpochMs = e.printedAtEpochMs,
                credentialsStale = e.batchId in staleBatchIds,
                mode = e.mode
            )
        }
        Triple(
            mapRecords(
                batchHistory.filter { it.mode != "HOTSPOT" },
                keepUnreadable = false
            ),
            mapRecords(legacyBatchHistory, keepUnreadable = true),
            readError
        )
    }
    val batchRecords = batchMapping.first
    val legacyBatchRecords = batchMapping.second
    LaunchedEffect(batchMapping.third) {
        batchMapping.third?.let { feedbackMessage = it }
    }

    // 10 Cards strictly mapped to the screenshot
    val menuItems = remember(colors) {
        listOf(
            UserManagerMenuItem(
                id = 1,
                title = "إضافة كروت",
                icon = Icons.Filled.ConfirmationNumber,
                gradientColors = listOf(Color(0xFFD6EEF8), Color(0xFFB5DEF2)),
                iconTint = Color(0xFF175C9E)
            ),
            UserManagerMenuItem(
                id = 2,
                title = "إدارة الكروت",
                icon = Icons.Filled.Badge,
                gradientColors = listOf(Color(0xFFD5F3EE), Color(0xFFB6ECE3)),
                iconTint = Color(0xFF0D9488)
            ),
            UserManagerMenuItem(
                id = 3,
                title = "إدارة الباقات",
                icon = Icons.AutoMirrored.Filled.Assignment,
                gradientColors = listOf(Color(0xFFD6EFE5), Color(0xFFB6E3D1)),
                iconTint = Color(0xFF137547)
            ),
            UserManagerMenuItem(
                id = 4,
                title = "تقارير الدفعات",
                icon = Icons.Filled.AutoAwesome,
                gradientColors = listOf(Color(0xFFFDECDA), Color(0xFFFCDDC0)),
                iconTint = Color(0xFFEA580C)
            ),
            UserManagerMenuItem(
                id = 5,
                title = "تقارير الاجهزة",
                icon = Icons.Filled.Router,
                gradientColors = listOf(Color(0xFFDFE6F6), Color(0xFFC5D4F1)),
                iconTint = Color(0xFF4F46E5)
            ),
            UserManagerMenuItem(
                id = 6,
                title = "إضافة حظر IP Binding",
                icon = Icons.Filled.LinkOff,
                gradientColors = listOf(Color(0xFFFCE1E3), Color(0xFFF8C3C7)),
                iconTint = Color(0xFFE11D48)
            ),
            UserManagerMenuItem(
                id = 7,
                title = "متقدم",
                icon = Icons.Filled.Tune,
                gradientColors = listOf(Color(0xFFEBDDF4), Color(0xFFDCC2EF)),
                iconTint = Color(0xFF9333EA)
            ),
            UserManagerMenuItem(
                id = 8,
                title = "صيانة الكروت المنتهية",
                icon = Icons.Filled.Build,
                gradientColors = listOf(Color(0xFFD4EFEF), Color(0xFFB5E2E2)),
                iconTint = Color(0xFF0891B2)
            ),
            UserManagerMenuItem(
                id = 9,
                title = "النسخ الاحتياطية",
                icon = Icons.Filled.CloudDownload,
                gradientColors = listOf(Color(0xFFDCEEF8), Color(0xFFBEDFF2)),
                iconTint = Color(0xFF175C9E)
            ),
            UserManagerMenuItem(
                id = 11,
                title = "الموزعون والمحاسبة",
                icon = Icons.Filled.Groups,
                gradientColors = listOf(Color(0xFFFDE68A), Color(0xFFFCD34D)),
                iconTint = Color(0xFFB45309)
            ),
            UserManagerMenuItem(
                id = 10,
                title = "إضافة خدمة",
                icon = Icons.Filled.AddCircleOutline,
                gradientColors = listOf(colors.surfaceSubtle, colors.cardBorder),
                iconTint = colors.textSecondary
            )
        )
    }

    // Pull-to-refresh: re-syncs data from the router.
    var isPullRefreshing by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                // Top Header Bar matching the screenshot
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(elevation = 2.dp),
                    color = colors.cardBg
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.cardBg)
                            .statusBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Right Side: Back Arrow Button ➔ + Router connection status
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                            ) {
                                // Back Button
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = colors.cardBgAlt,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .clickable { onBack() }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "الرجوع",
                                            tint = colors.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                // Green Badge: متصل •
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isConnected) colors.successContainer else colors.surfaceSubtle
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(if (isConnected) colors.success else netCraftColors().textMuted)
                                        )
                                        Text(
                                            text = if (isConnected) "متصل" else "غير متصل",
                                            fontFamily = CairoFontFamily,
                                            color = if (isConnected) colors.success else colors.textMuted,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            // Center: نظام اليوزر مانجر
                            Text(
                                text = "نظام اليوزر مانجر",
                                fontFamily = CairoFontFamily,
                                color = colors.primary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )

                            // Left Side: 4 Action Buttons: [Power ⏻, Exit ➔, Dark Mode 🌙, Language 🌐]
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // 1. Power
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = colors.cardBgAlt,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .clickable { showPowerDialog = true }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.PowerSettingsNew,
                                            contentDescription = "طاقة الراوتر",
                                            tint = colors.error,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }

                                // 2. Logout
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = colors.cardBgAlt,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .clickable { showExitDialog = true }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                            contentDescription = "تسجيل الخروج",
                                            tint = colors.warningSolid,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                // 3. Theme Toggle
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = colors.cardBgAlt,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .clickable { viewModel.toggleDarkMode() }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isDarkMode) Icons.Filled.LightMode else Icons.Filled.NightlightRound,
                                            contentDescription = "الوضع الليلي",
                                            tint = if (isDarkMode) colors.warning else colors.textPrimary,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }

                                // 4. Language (not implemented — say so honestly)
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = colors.cardBgAlt,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .clickable {
                                            feedbackMessage = "تغيير لغة الواجهة غير متاح في هذا الإصدار؛ الواجهة بالعربية فقط حالياً."
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Language,
                                            contentDescription = "اللغة",
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = colors.cardBorder, thickness = 0.8.dp)
                    }
                }
            },
            containerColor = colors.surfaceSubtle
        ) { innerPadding ->
            RefreshableListContainer(
                isRefreshing = isPullRefreshing,
                onRefresh = {
                    if (!isPullRefreshing) {
                        isPullRefreshing = true
                        viewModel.refreshAllData { isPullRefreshing = false }
                    }
                },
                modifier = Modifier
                    .fillMaxSize(),
            ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (credentialProgress != null || incompleteCredentialChanges.isNotEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(Radii.md),
                            color = colors.cardBgAlt,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFED7AA)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                            ) {
                                Text(
                                    "عمليات جماعية مسجلة (اعتماد/حذف/تفعيل/تعطيل)",
                                    fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp, color = colors.onWarningContainer
                                )
                                credentialProgress?.let { progress ->
                                    Text(
                                        "${progress.kindLabelAr}: عولج ${progress.done} من ${progress.total} كرتاً (${progress.operationId})",
                                        fontFamily = CairoFontFamily, fontSize = 12.sp,
                                        color = colors.onWarningContainer
                                    )
                                    LinearProgressIndicator(
                                        progress = {
                                            if (progress.total == 0) 0f
                                            else progress.done.toFloat() / progress.total
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    TextButton(
                                        onClick = {
                                            viewModel.cancelCredentialChange()
                                        }
                                    ) {
                                        Text(
                                            "إيقاف بعد الكرت الحالي (تبقى قابلة للاستئناف)",
                                            fontFamily = CairoFontFamily, fontSize = 12.sp
                                        )
                                    }
                                }
                                incompleteCredentialChanges.forEach { journal ->
                                    val items = runCatching { journal.items() }
                                        .getOrElse {
                                            Text(
                                                "${journal.operationId} — بيانات هذه العملية تالفة؛ راجع كروت الراوتر يدوياً قبل أي طباعة.",
                                                fontFamily = CairoFontFamily, fontSize = 12.sp,
                                                color = colors.error
                                            )
                                            return@forEach
                                        }
                                    val applied = items.count { it.status == "APPLIED" }
                                    val kindLabel = when (journal.kind) {
                                        "RENAME" -> "حواف أسماء"
                                        "DELETE" -> "حذف جماعي"
                                        "ENABLE" -> "تفعيل جماعي"
                                        "DISABLE" -> "تعطيل جماعي"
                                        else -> "تغيير كلمات مرور"
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                        Text(
                                            "$kindLabel — طُبّق $applied من ${items.size} (${journal.operationId})" +
                                                if (journal.lastError.isNotBlank()) {
                                                    "\n${journal.lastError}"
                                                } else {
                                                    ""
                                                },
                                            fontFamily = CairoFontFamily, fontSize = 12.sp,
                                            color = colors.onWarningContainer
                                        )
                                        Text(
                                            "الاستئناف على الراوتر نفسه يعيد قراءة حالته أولاً ولا يعيد تطبيق الناجحين؛ سجل العملية محفوظ مشفراً محلياً.",
                                            fontFamily = CairoFontFamily, fontSize = 11.sp,
                                            color = colors.onWarningContainer
                                        )
                                        Button(
                                            onClick = {
                                                if (resumingCredentialId != null) return@Button
                                                resumingCredentialId = journal.operationId
                                                viewModel.resumeCredentialChange(
                                                    operationId = journal.operationId,
                                                    onSuccess = { count ->
                                                        resumingCredentialId = null
                                                        feedbackMessage =
                                                            "اكتمل استئناف $kindLabel على $count كرتاً."
                                                    },
                                                    onError = { err ->
                                                        resumingCredentialId = null
                                                        feedbackMessage = err
                                                    }
                                                )
                                            },
                                            enabled = resumingCredentialId == null &&
                                                credentialProgress == null && isConnected,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = colors.primarySolid
                                            )
                                        ) {
                                            Text(
                                                if (resumingCredentialId == journal.operationId) {
                                                    "جارٍ الاستئناف..."
                                                } else {
                                                    "استئناف دون إعادة الناجحين"
                                                },
                                                fontFamily = CairoFontFamily, fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (incompleteJournals.isNotEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(Radii.md),
                            color = colors.cardBgAlt,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFED7AA)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                            ) {
                                Text(
                                    "⚠️ دفعات كروت غير مكتملة (${incompleteJournals.size})",
                                    fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp, color = colors.onWarningContainer
                                )
                                Text(
                                    "توقف إنشاء هذه الدفعات قبل اكتماله (إغلاق التطبيق أو انقطاع أو إلغاء). " +
                                    "«استئناف» يعيد قراءة حالة الراوتر أولاً: الكرت الموجود بنفس كلمة المرور " +
                                    "يُعتمد ولا يُنشأ ثانية، وغير الموجود يُنشأ ويُربط. لا تُطبع كروت لم تُربط بباقة.",
                                    fontFamily = CairoFontFamily, fontSize = 12.sp, color = colors.onWarningContainer
                                )
                                incompleteJournals.forEach { journal ->
                                    val cards = runCatching { journal.cards() }.getOrElse {
                                        Text(
                                            "${journal.batchId} — بيانات هذه الدفعة تالفة ولا يمكن قراءتها؛ " +
                                                "راجع كروت الراوتر يدوياً قبل أي طباعة.",
                                            fontFamily = CairoFontFamily, fontSize = 12.sp,
                                            color = colors.error
                                        )
                                        return@forEach
                                    }
                                    val linked = cards.count { it.printable }
                                    val outboxOp = cardOutbox.firstOrNull {
                                        it.batchId == journal.batchId
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                        Text(
                                            "${journal.batchId} — باقة ${journal.profileName}: " +
                                                "مربوط $linked من ${cards.size}",
                                            fontFamily = CairoFontFamily, fontSize = 12.sp,
                                            color = colors.onWarningContainer
                                        )
                                        if (outboxOp != null) {
                                            Text(
                                                "حالة الإكمال التلقائي: " + when (outboxOp.state) {
                                                    "WAITING_SESSION" ->
                                                        "بانتظار اتصالك بالراوتر نفسه " +
                                                            "(محاولات ${outboxOp.attempts})"
                                                    "PENDING" ->
                                                        "معلقة وستُستأنف عند الاتصال " +
                                                            "بالراوتر نفسه (محاولات ${outboxOp.attempts})"
                                                    "FAILED_NEEDS_USER" ->
                                                        "تحتاج استئنافاً يدوياً منك"
                                                    "CANCELLED" -> "أُلغي الإكمال التلقائي بقطع الاتصال"
                                                    else -> outboxOp.state
                                                } + if (outboxOp.lastError.isNotBlank()) {
                                                    " — ${outboxOp.lastError}"
                                                } else {
                                                    ""
                                                },
                                                fontFamily = CairoFontFamily, fontSize = 11.sp,
                                                color = colors.onWarningContainer
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                            Button(
                                                onClick = {
                                                    if (resumingJournalId != null) return@Button
                                                    resumingJournalId = journal.batchId
                                                    fun savePrintable(
                                                        printable: List<UserManagerUser>
                                                    ) {
                                                        val connection = conn ?: return
                                                        if (printable.isEmpty()) return
                                                        viewModel.saveGeneratedBatch(
                                                            GeneratedBatchEntity.fromCards(
                                                                batchId = journal.batchId,
                                                                routerKey = RouterIdentity.of(connection),
                                                                date = SimpleDateFormat(
                                                                    "yyyy/MM/dd HH:mm", Locale.US
                                                                ).format(Date()),
                                                                profileName = journal.profileName,
                                                                pricePerCard = userManagerProfiles
                                                                    .firstOrNull {
                                                                        it.name == journal.profileName
                                                                    }?.price ?: 0,
                                                                prefix = "RESUME",
                                                                routerHost = connection.host,
                                                                cards = printable
                                                            )
                                                        )
                                                    }
                                                    viewModel.resumeBatchJournal(
                                                        batchId = journal.batchId,
                                                        onSuccess = { printable ->
                                                            resumingJournalId = null
                                                            savePrintable(printable)
                                                            feedbackMessage =
                                                                "اكتمل استئناف الدفعة: ${printable.size} كرت " +
                                                                    "جاهز للطباعة وحُفظ في سجل الدفعات."
                                                        },
                                                        onError = { err, printable ->
                                                            resumingJournalId = null
                                                            savePrintable(printable)
                                                            feedbackMessage = err
                                                        }
                                                    )
                                                },
                                                enabled = resumingJournalId == null && isConnected,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = colors.primarySolid
                                                )
                                            ) {
                                                Text(
                                                    if (resumingJournalId == journal.batchId) {
                                                        "جارٍ الاستئناف..."
                                                    } else {
                                                        "استئناف دون تكرار"
                                                    },
                                                    fontFamily = CairoFontFamily, fontSize = 12.sp
                                                )
                                            }
                                            TextButton(
                                                onClick = { journalDismissConfirmId = journal.batchId },
                                                enabled = resumingJournalId == null
                                            ) {
                                                Text("تمت المصالحة، إخفاء", fontFamily = CairoFontFamily, fontSize = 12.sp)
                                            }
                                        }
                                        if (resumingJournalId == journal.batchId) {
                                            com.example.ui.components.ParallelBatchProgressBar(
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
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    // Header Section: نظام اليوزر مانجر / إجراءات سريعة
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "نظام اليوزر مانجر",
                                fontFamily = CairoFontFamily,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "إجراءات سريعة",
                                fontFamily = CairoFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textMuted
                            )
                        }

                        // Summary pill
                        Surface(
                            shape = RoundedCornerShape(Radii.sm),
                            color = colors.infoContainer,
                            modifier = Modifier.padding(bottom = 2.dp)
                        ) {
                            Text(
                                text = "إجمالي الكروت: ${userManagerUsers.size}",
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = Spacing.xs)
                            )
                        }
                    }
                }

                // 2-Column Grid (10 cards)
                val rows = menuItems.chunked(2)
                items(rows) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        rowItems.forEach { item ->
                            UserManagerCard(
                                item = item,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    when (item.id) {
                                        1 -> showAddCardsDialog = true
                                        2 -> showManageCardsDialog = true
                                        3 -> showManageProfilesDialog = true
                                        4 -> showBatchReportsDialog = true
                                        5 -> showDeviceReportsDialog = true
                                        6 -> showIpBindingsDialog = true
                                        7 -> showAdvancedDialog = true
                                        8 -> showMaintenanceDialog = true
                                        9 -> showBackupDialog = true
                                        10 -> showAddServiceDialog = true
                                        11 -> showDistributorsDialog = true
                                    }
                                }
                            )
                        }
                        // If row has only 1 item, pad empty space
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(Spacing.xl))
                }
            }
            } // RefreshableListContainer
        }
    }

    // --- 1. Dialog: إضافة كروت (Generate & Batch Management Full Screen Dialog) ---
    if (showAddCardsDialog) {
        UserManagerBatchFullDialog(
            viewModel = viewModel,
            batchRecords = batchRecords,
            legacyBatchRecords = legacyBatchRecords,
            onInsertBatch = { rec ->
                // A batch record is scoped to the router it was created on:
                // without an actual connection there is no identity to save
                // it under, and a blank/legacy key would strand it.
                val connection = conn
                if (connection == null) {
                    feedbackMessage =
                        "غير متصل بالراوتر؛ لم يُحفظ سجل الدفعة محلياً."
                } else {
                    viewModel.saveGeneratedBatch(
                        GeneratedBatchEntity.fromCards(
                            batchId = rec.batchId,
                            routerKey = RouterIdentity.of(connection),
                            date = rec.date,
                            profileName = rec.profileName,
                            pricePerCard = rec.pricePerCard,
                            prefix = rec.prefix,
                            routerHost = connection.host,
                            cards = rec.cards
                        )
                    )
                }
            },
            onDeleteBatch = { batchId -> viewModel.deleteGeneratedBatch(batchId) },
            onDismiss = { showAddCardsDialog = false }
        )
    }

    // --- 2. Dialog: إدارة الكروت (Manage Cards) ---
    if (showManageCardsDialog) {
        Dialog(
            onDismissRequest = { showManageCardsDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            UserManagerCardsScreen(
                viewModel = viewModel,
                onBack = { showManageCardsDialog = false },
                initialProfileFilter = pendingCardProfileFilter,
            )
        }
    }

    // --- 2b. Dialog: الموزعون والمحاسبة (دفتر محلي) ---
    if (showDistributorsDialog) {
        Dialog(
            onDismissRequest = { showDistributorsDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            DistributorsScreen(
                viewModel = viewModel,
                onBack = { showDistributorsDialog = false }
            )
        }
    }

    // --- 3. Dialog: إدارة الباقات (Profiles Management Screen matching screenshots) ---
    if (showManageProfilesDialog) {
        UserManagerProfilesDialog(
            viewModel = viewModel,
            onDismiss = { showManageProfilesDialog = false }
        )
    }

    // --- 4. Dialog: تقارير الدفعات (Batch Reports) ---
    if (showBatchReportsDialog) {
        AlertDialog(
            onDismissRequest = { showBatchReportsDialog = false },
            title = {
                Text("تقارير دفعات الكروت", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    Text(
                        text = "سجل الدفعات المولدة والكميات الصادرة:",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = colors.textMuted
                    )
                    if (legacyReconciliationCount > 0) {
                        Text(
                            text = "يوجد $legacyReconciliationCount سجل قديم بلا هوية راوتر مؤكدة " +
                                "(دفعات/كروت محفوظة قبل ربط السجل بالراوتر) بانتظار المراجعة؛ " +
                                "الدفعات القديمة تظهر منفصلة في شاشة إضافة الكروت ولا تُدمج مع دفعات هذا الراوتر.",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            color = colors.onWarningContainer
                        )
                    }

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        items(batchRecords) { batch ->
                            Surface(
                                shape = RoundedCornerShape(Radii.sm),
                                color = colors.cardBgAlt,
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFED7AA)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(text = "دفعة: ${batch.batchId} (${batch.prefix})", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(text = "الباقة: ${batch.profileName} | العدد: ${batch.count} كرت", fontFamily = CairoFontFamily, fontSize = 11.sp, color = colors.textMuted)
                                        if (batch.credentialsStale ||
                                            batch.credentialDrift(userManagerUsers).isNotEmpty()
                                        ) {
                                            Text(
                                                text = "⚠️ اعتماد هذه الدفعة تغيّر أو غير مؤكد؛ الطباعة تحتاج تأكيد تحقق وستستخدم اعتماد الراوتر الحالي لا السجل القديم",
                                                fontFamily = CairoFontFamily, fontSize = 11.sp,
                                                color = colors.onWarningContainer
                                            )
                                        }
                                        Text(text = "التاريخ: ${batch.date}", fontFamily = CairoFontFamily, fontSize = 11.sp, color = colors.textMuted)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = colors.primary,
                                        modifier = Modifier.clickable(enabled = printingBatchId == null) {
                                            if (printingBatchId != null) return@clickable
                                            // Stale/drifted credentials never print
                                            // silently: first click warns and names
                                            // the drift, second click (after the
                                            // user verified on the router) prints
                                            // with live-reconciled credentials.
                                            val drift = batch.credentialDrift(userManagerUsers)
                                            if ((batch.credentialsStale || drift.isNotEmpty()) &&
                                                stalePrintConfirmedId != batch.batchId
                                            ) {
                                                stalePrintConfirmedId = batch.batchId
                                                feedbackMessage =
                                                    "تحذير: اعتماد دفعة ${batch.batchId} تغيّر منذ تسجيلها" +
                                                        if (drift.isNotEmpty()) {
                                                            " (كروت مختلفة/مفقودة: ${drift.take(10).joinToString("، ")})"
                                                        } else {
                                                            " وسجلها موسوم قديماً غير مؤكد"
                                                        } +
                                                        ". تحقق من الراوتر، ثم اضغط طباعة مجدداً للطباعة باعتماد الراوتر الحالي لا القديم."
                                                return@clickable
                                            }
                                            // REAL print: resolve the batch's actual cards and
                                            // send them to the printer — no fake "prepared file" message.
                                            val cardsToPrint = batch.resolveCards(userManagerUsers)
                                            if (cardsToPrint.isEmpty()) {
                                                feedbackMessage = "لا توجد كروت فعلية لهذه الدفعة في بيانات الراوتر"
                                            } else {
                                                val templateName = context
                                                    .getSharedPreferences("card_templates_prefs", android.content.Context.MODE_PRIVATE)
                                                    .getString("${batch.profileName}_template", "")
                                                    .orEmpty()
                                                if (templateName.isBlank() || templateName !in CardPrintAndExportHelper.getTemplatesList(context)) {
                                                    feedbackMessage = "الباقة ${batch.profileName} غير مرتبطة بقالب طباعة محفوظ"
                                                } else {
                                                    val printBatch = GeneratedBatchRecord(
                                                        batchId = batch.batchId,
                                                        date = batch.date,
                                                        profileName = batch.profileName,
                                                        count = cardsToPrint.size,
                                                        pricePerCard = batch.pricePerCard,
                                                        prefix = batch.prefix,
                                                        cards = cardsToPrint
                                                    )
                                                    printingBatchId = batch.batchId
                                                    try {
                                                        CardPrintAndExportHelper.printVoucherBatchDirectly(
                                                            context = context,
                                                            batch = printBatch,
                                                            users = cardsToPrint,
                                                            config = CardPrintAndExportHelper.loadTemplateConfig(context, templateName)
                                                        )
                                                        // Only after the handoff returns: the
                                                        // system print dialog owns the rest.
                                                        stalePrintConfirmedId = null
                                                        if (batch.credentialsStale) {
                                                            viewModel.clearStaleBatch(batch.batchId)
                                                        }
                                                        feedbackMessage = "تم تسليم ${cardsToPrint.size} كرت إلى نظام الطباعة؛ أكمل من نافذة الطباعة."
                                                    } catch (e: Exception) {
                                                        feedbackMessage = "تعذر بدء الطباعة: ${e.message ?: "خطأ غير معروف"}"
                                                    } finally {
                                                        printingBatchId = null
                                                    }
                                                }
                                            }
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Filled.Print, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(Spacing.xs))
                                            Text(
                                                if (printingBatchId == batch.batchId) "جارٍ التسليم..." else "طباعة",
                                                fontFamily = CairoFontFamily, color = Color.White, fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showBatchReportsDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid, contentColor = Color.White)
                ) {
                    Text("إغلاق", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // --- 5. Dialog: تقارير الاجهزة (Device Reports) ---
    if (showDeviceReportsDialog) {
        AlertDialog(
            onDismissRequest = { showDeviceReportsDialog = false },
            title = {
                Text("تقارير الأجهزة وجلسات المستخدمين", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "الجلسات النشطة المتصلة عبر اليوزر مانجر (من الراوتر مباشرة):",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = colors.textMuted
                    )

                    // Real live sessions from $umBase/session/print — refreshed on open
                    var liveSessions by remember { mutableStateOf<List<UserManagerSession>?>(null) }
                    var sessionsError by remember { mutableStateOf<String?>(null) }
                    var cutConfirmSession by remember { mutableStateOf<UserManagerSession?>(null) }
                    val cuttingSessionIds = remember { mutableStateListOf<String>() }
                    LaunchedEffect(Unit) {
                        viewModel.fetchUserManagerSessions(
                            onSuccess = { liveSessions = it },
                            onError = { sessionsError = it }
                        )
                    }

                    when {
                        sessionsError != null -> {
                            Text(
                                sessionsError ?: "",
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                color = colors.error
                            )
                        }
                        liveSessions == null -> {
                            Text("جاري تحميل الجلسات من الراوتر...", fontFamily = CairoFontFamily, fontSize = 12.sp, color = colors.textMuted)
                        }
                        liveSessions!!.isEmpty() -> {
                            Text("لا توجد أجهزة متصلة حالياً.", fontFamily = CairoFontFamily)
                        }
                        else -> {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                items(liveSessions!!) { session ->
                                    Surface(
                                        shape = RoundedCornerShape(Radii.sm),
                                        color = colors.surfaceSubtle,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(text = "المستخدم: ${session.user}", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text(
                                                    text = buildString {
                                                        append("المدة: ${session.uptime}")
                                                        if (session.address.isNotBlank()) append("  |  IP: ${session.address}")
                                                    },
                                                    fontFamily = CairoFontFamily, fontSize = 11.sp, color = colors.textMuted
                                                )
                                            }
                                            Button(
                                                onClick = {
                                                    if (session.id !in cuttingSessionIds) {
                                                        cutConfirmSession = session
                                                    }
                                                },
                                                enabled = session.id !in cuttingSessionIds,
                                                colors = ButtonDefaults.buttonColors(containerColor = colors.errorSolid, contentColor = Color.White),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    if (session.id in cuttingSessionIds) "جارٍ القطع" else "قطع",
                                                    fontFamily = CairoFontFamily, fontSize = 11.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Cut confirmation: ends the live session immediately.
                    cutConfirmSession?.let { session ->
                        val cutting = session.id in cuttingSessionIds
                        AlertDialog(
                            onDismissRequest = { if (!cutting) cutConfirmSession = null },
                            title = { Text("تأكيد قطع الجلسة", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
                            text = {
                                Text(
                                    "سيتم قطع جلسة '${session.user}' الحالية فوراً وسيحتاج الجهاز لتسجيل الدخول من جديد. الكرت نفسه لن يُحذف ولن يتغير رصيده.",
                                    fontFamily = CairoFontFamily
                                )
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        if (cutting) return@Button
                                        cuttingSessionIds.add(session.id)
                                        viewModel.disconnectUserManagerUser(
                                            username = session.user,
                                            sessionId = session.id.takeIf { it.startsWith("*") },
                                            onSuccess = {
                                                cuttingSessionIds.remove(session.id)
                                                cutConfirmSession = null
                                                feedbackMessage = "تم قطع جلسة المستخدم ${session.user}"
                                                liveSessions = liveSessions?.filter { it.id != session.id }
                                            },
                                            onError = { err ->
                                                cuttingSessionIds.remove(session.id)
                                                feedbackMessage = err
                                            }
                                        )
                                    },
                                    enabled = !cutting,
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.errorSolid, contentColor = Color.White)
                                ) {
                                    Text(if (cutting) "جارٍ القطع..." else "نعم، اقطع الجلسة", fontFamily = CairoFontFamily)
                                }
                            },
                            dismissButton = {
                                TextButton(
                                    onClick = { cutConfirmSession = null },
                                    enabled = !cutting
                                ) { Text("إلغاء", fontFamily = CairoFontFamily) }
                            }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showDeviceReportsDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid, contentColor = Color.White)
                ) {
                    Text("إغلاق", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // --- 6. Dialog: قائمة الحظر IP Bindings ---
    if (showIpBindingsDialog) {
        var bindingIp by remember { mutableStateOf("") }
        var bindingMac by remember { mutableStateOf("") }
        var bindingType by remember { mutableStateOf("blocked") } // blocked, bypassed, regular
        var bindingError by remember { mutableStateOf<String?>(null) }
        var isSubmittingBinding by remember { mutableStateOf(false) }
        var showBypassConfirm by remember { mutableStateOf(false) }

        fun submitBinding() {
            if (isSubmittingBinding) return
            val normalizedMac = RouterInputValidation.normalizeMacAddress(bindingMac)
            isSubmittingBinding = true
            bindingError = null
            // REAL router write: /ip/hotspot/ip-binding/add
            viewModel.addHotspotIpBinding(
                macAddress = normalizedMac,
                address = bindingIp.trim(),
                type = bindingType,
                onSuccess = {
                    isSubmittingBinding = false
                    showBypassConfirm = false
                    feedbackMessage = "تم إضافة قيد الـ IP Binding ($bindingType) للجهاز $normalizedMac على الراوتر"
                    showIpBindingsDialog = false
                },
                onError = { err ->
                    isSubmittingBinding = false
                    showBypassConfirm = false
                    bindingError = "فشل إضافة القيد: $err"
                }
            )
        }

        AlertDialog(
            onDismissRequest = { if (!isSubmittingBinding) showIpBindingsDialog = false },
            title = {
                Text("إضافة قيد IP Binding (حظر/تجاوز)", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "إضافة قيد جديد: عنوان MAC إلزامي وIP اختياري. القيود الموجودة تُعرض وتُحذف من أدوات الشبكة (IP Bindings) أو WinBox:",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = colors.textMuted
                    )

                    OutlinedTextField(
                        value = bindingMac,
                        onValueChange = { bindingMac = it; bindingError = null },
                        label = { Text("عنوان MAC الجهاز", fontFamily = CairoFontFamily) },
                        singleLine = true,
                        placeholder = { Text("AA:BB:CC:11:22:33") },
                        enabled = !isSubmittingBinding,
                        isError = bindingMac.isNotBlank() &&
                            !RouterInputValidation.isValidMacAddress(bindingMac),
                        supportingText = {
                            if (bindingMac.isNotBlank() &&
                                !RouterInputValidation.isValidMacAddress(bindingMac)
                            ) {
                                Text("صيغة MAC غير صحيحة (AA:BB:CC:11:22:33)", fontFamily = CairoFontFamily)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(Radii.sm)
                    )

                    OutlinedTextField(
                        value = bindingIp,
                        onValueChange = { bindingIp = it; bindingError = null },
                        label = { Text("عنوان IP (اختياري)", fontFamily = CairoFontFamily) },
                        singleLine = true,
                        placeholder = { Text("172.16.0.50") },
                        enabled = !isSubmittingBinding,
                        isError = bindingIp.isNotBlank() &&
                            !RouterInputValidation.isValidIpv4Address(bindingIp),
                        supportingText = {
                            if (bindingIp.isNotBlank() &&
                                !RouterInputValidation.isValidIpv4Address(bindingIp)
                            ) {
                                Text("عنوان IPv4 غير صحيح", fontFamily = CairoFontFamily)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(Radii.sm)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        FilterChip(
                            selected = bindingType == "blocked",
                            onClick = { bindingType = "blocked" },
                            enabled = !isSubmittingBinding,
                            label = { Text("حظر (Blocked)", fontFamily = CairoFontFamily) }
                        )
                        FilterChip(
                            selected = bindingType == "bypassed",
                            onClick = { bindingType = "bypassed" },
                            enabled = !isSubmittingBinding,
                            label = { Text("تجاوز (Bypassed)", fontFamily = CairoFontFamily) }
                        )
                    }

                    if (bindingType == "bypassed") {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colors.cardBgAlt,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "⚠️ التجاوز (Bypassed) يسمح لهذا الجهاز باستخدام الشبكة دون تسجيل دخول أو كرت، ودون حدود الباقة. لا تستخدمه إلا لجهاز تثق به تماماً.",
                                fontFamily = CairoFontFamily,
                                color = colors.error,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    bindingError?.let { error ->
                        Text(error, fontFamily = CairoFontFamily, color = colors.error, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isSubmittingBinding) return@Button
                        bindingError = when {
                            !RouterInputValidation.isValidMacAddress(bindingMac) ->
                                "أدخل عنوان MAC صحيحاً بصيغة AA:BB:CC:11:22:33"
                            bindingIp.isNotBlank() &&
                                !RouterInputValidation.isValidIpv4Address(bindingIp) ->
                                "أدخل عنوان IPv4 صحيحاً أو اتركه فارغاً"
                            else -> null
                        }
                        if (bindingError != null) return@Button
                        // Bypass opens the network without authentication:
                        // it always needs its own explicit confirmation.
                        if (bindingType == "bypassed") {
                            showBypassConfirm = true
                        } else {
                            submitBinding()
                        }
                    },
                    enabled = !isSubmittingBinding,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (bindingType == "bypassed") colors.error else colors.primary
                    )
                ) {
                    Text(
                        if (isSubmittingBinding) "جارٍ الإضافة..." else "إضافة القيد",
                        fontFamily = CairoFontFamily
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showIpBindingsDialog = false },
                    enabled = !isSubmittingBinding
                ) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )

        if (showBypassConfirm) {
            AlertDialog(
                onDismissRequest = { if (!isSubmittingBinding) showBypassConfirm = false },
                title = { Text("⚠️ تأكيد تجاوز تسجيل الدخول", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "الجهاز ${RouterInputValidation.normalizeMacAddress(bindingMac)}" +
                            (if (bindingIp.isNotBlank()) " (${bindingIp.trim()})" else "") +
                            " سيحصل على إنترنت مفتوح دون كرت ودون تسجيل دخول ودون حدود باقة، " +
                            "وسيبقى كذلك حتى تحذف هذا القيد من الراوتر. هل أنت متأكد؟",
                        fontFamily = CairoFontFamily
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { submitBinding() },
                        enabled = !isSubmittingBinding,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.errorSolid, contentColor = Color.White)
                    ) {
                        Text(
                            if (isSubmittingBinding) "جارٍ الإضافة..." else "أفهم الأثر، فعّل التجاوز",
                            fontFamily = CairoFontFamily
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showBypassConfirm = false },
                        enabled = !isSubmittingBinding
                    ) { Text("إلغاء", fontFamily = CairoFontFamily) }
                }
            )
        }
    }

    // --- 7. Dialog: متقدم (Advanced) — honest read-only info. RouterOS does not
    // expose the user-manager's internal RADIUS listener ports through the API
    // in a version-stable way, so instead of faking a "save" we tell the truth.
    if (showAdvancedDialog) {
        AlertDialog(
            onDismissRequest = { showAdvancedDialog = false },
            title = {
                Text("إعدادات اليوزر مانجر المتقدمة", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "إعدادات RADIUS الداخلية لليوزرمانجر (منافذ المصادقة والمحاسبة والمفتاح المشترك) لا يمكن تعديلها عبر تطبيق الهاتف لأن RouterOS لا يوفر أوامر API موحدة لها بين الإصدارات.",
                        fontFamily = CairoFontFamily,
                        fontSize = 13.sp
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.cardBgAlt,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "لتعديل هذه الإعدادات استخدم WinBox أو WebFig:\n\n• RouterOS v6: Tool ← User Manager ← Config",
                            fontFamily = CairoFontFamily,
                            color = colors.info,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAdvancedDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid, contentColor = Color.White)
                ) {
                    Text("فهمت", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // --- 8. Full-screen: صيانة الكروت المنتهية (9-step maintenance wizard,
    // mirrors the reference MkCards flow — replaces the old single-dialog
    // "clean now" tool with a step-by-step, individually-triggered sequence). ---
    if (showMaintenanceDialog) {
        Dialog(
            onDismissRequest = { showMaintenanceDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            UserManagerMaintenanceWizardScreen(
                viewModel = viewModel,
                onBack = { showMaintenanceDialog = false }
            )
        }
    }

    // --- 9. Dialog: النسخ الاحتياطية (Backups) ---
    if (showBackupDialog) {
        AlertDialog(
            onDismissRequest = { if (!isGeneratingBackup) showBackupDialog = false },
            title = {
                Text("النسخ الاحتياطية لليوزرمانجر", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "حفظ نسخة احتياطية من كروت وباقات وقواعد بيانات اليوزر مانجر لحمايتها:",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = colors.textMuted
                    )

                    Button(
                        onClick = {
                            if (isGeneratingBackup) return@Button
                            isGeneratingBackup = true
                            viewModel.backupUserManagerDatabase(
                                onSuccess = { filename ->
                                    isGeneratingBackup = false
                                    feedbackMessage = "تم إنشاء النسخة الاحتياطية: $filename"
                                },
                                onError = { err ->
                                    isGeneratingBackup = false
                                    feedbackMessage = "فشل النسخ الاحتياطي: $err"
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid, contentColor = Color.White),
                        enabled = !isGeneratingBackup
                    ) {
                        if (isGeneratingBackup) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White)
                        } else {
                            Icon(Icons.Filled.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("أخذ نسخة احتياطية جديدة الآن", fontFamily = CairoFontFamily)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showBackupDialog = false },
                    enabled = !isGeneratingBackup
                ) {
                    Text("إغلاق", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // --- 10. Dialog: إضافة خدمة — honest: no such capability exists, so
    // never claim a service was activated.
    if (showAddServiceDialog) {
        AlertDialog(
            onDismissRequest = { showAddServiceDialog = false },
            title = {
                Text("إضافة خدمة", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "إضافة أو تفعيل خدمة جديدة من التطبيق غير متاح في هذا الإصدار، ولن يتم تفعيل أي شيء على الراوتر من هنا.",
                        fontFamily = CairoFontFamily,
                        fontSize = 13.sp
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.cardBgAlt,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "لإدارة خدمات الراوتر استخدم WinBox أو WebFig: IP ← Services.",
                            fontFamily = CairoFontFamily,
                            color = colors.info,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAddServiceDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid, contentColor = Color.White)
                ) {
                    Text("فهمت", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // Power Dialog: reboot/shutdown are destructive and need an explicit
    // choice + confirmation of the effect; disabled while executing.
    if (showPowerDialog) {
        var powerAction by remember { mutableStateOf<String?>(null) } // "reboot" | "shutdown"
        AlertDialog(
            onDismissRequest = { if (!isPowerOperating) showPowerDialog = false },
            title = { Text("التحكم بطاقة الراوتر", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = when (powerAction) {
                            "reboot" -> "سيُعاد تشغيل الراوتر الآن: ستنقطع الشبكة عن كل العملاء مؤقتاً وستنتهي الجلسات الحالية."
                            "shutdown" -> "سيُطفأ الراوتر الآن: ستنقطع الشبكة نهائياً حتى يُشغَّل يدوياً من موقع الجهاز."
                            else -> "اختر الإجراء. كلاهما يقطع الشبكة عن العملاء فوراً."
                        },
                        fontFamily = CairoFontFamily
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        FilterChip(
                            selected = powerAction == "reboot",
                            onClick = { powerAction = "reboot" },
                            enabled = !isPowerOperating,
                            label = { Text("إعادة تشغيل", fontFamily = CairoFontFamily) }
                        )
                        FilterChip(
                            selected = powerAction == "shutdown",
                            onClick = { powerAction = "shutdown" },
                            enabled = !isPowerOperating,
                            label = { Text("إيقاف تشغيل", fontFamily = CairoFontFamily) }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isPowerOperating) return@Button
                        val action = powerAction ?: return@Button
                        isPowerOperating = true
                        val onDone = { message: String ->
                            isPowerOperating = false
                            showPowerDialog = false
                            feedbackMessage = message
                        }
                        if (action == "reboot") {
                            viewModel.rebootSystem(onSuccess = onDone, onError = onDone)
                        } else {
                            viewModel.shutdownSystem(onSuccess = onDone, onError = onDone)
                        }
                    },
                    enabled = powerAction != null && !isPowerOperating,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.errorSolid, contentColor = Color.White)
                ) {
                    Text(
                        when {
                            isPowerOperating -> "جارٍ التنفيذ..."
                            powerAction == "shutdown" -> "نعم، أطفئ الراوتر"
                            powerAction == "reboot" -> "نعم، أعد التشغيل"
                            else -> "اختر إجراءً أولاً"
                        },
                        fontFamily = CairoFontFamily
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showPowerDialog = false },
                    enabled = !isPowerOperating
                ) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // Exit Dialog
    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("تسجيل الخروج", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = { Text("هل تريد قطع الاتصال بالراوتر والعودة إلى شاشة الدخول؟", fontFamily = CairoFontFamily) },
            confirmButton = {
                Button(
                    onClick = {
                        showExitDialog = false
                        viewModel.logout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.warningSolid, contentColor = Color.White)
                ) {
                    Text("تسجيل الخروج", fontFamily = CairoFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // Journal dismiss confirmation: hiding deletes the reconciliation record.
    journalDismissConfirmId?.let { batchId ->
        AlertDialog(
            onDismissRequest = { journalDismissConfirmId = null },
            title = { Text("إخفاء سجل الدفعة غير المكتملة؟", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "سيُحذف سجل مصالحة الدفعة $batchId من التطبيق نهائياً. تأكد أولاً أنك تحققت من كروتها على الراوتر حتى لا تُنشأ مكررة.",
                    fontFamily = CairoFontFamily
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.dismissBatchJournal(batchId)
                        journalDismissConfirmId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.warningSolid, contentColor = Color.White)
                ) { Text("تمت المصالحة، إخفاء", fontFamily = CairoFontFamily) }
            },
            dismissButton = {
                TextButton(onClick = { journalDismissConfirmId = null }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // Feedback SnackBar/Dialog
    feedbackMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { feedbackMessage = null },
            title = { Text("تنبيه النظام", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = { Text(msg, fontFamily = CairoFontFamily) },
            confirmButton = {
                Button(
                    onClick = { feedbackMessage = null },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid, contentColor = Color.White)
                ) {
                    Text("حسناً", fontFamily = CairoFontFamily)
                }
            }
        )
    }
}

@Composable
fun UserManagerCard(
    item: UserManagerMenuItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = netCraftColors()
    Surface(
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 2.dp,
        modifier = modifier
            .heightIn(min = 118.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(colors = item.gradientColors))
                .padding(Spacing.md)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                // Top: Rounded Square Icon Box
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = item.iconTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Bottom: Title
                Text(
                    text = item.title,
                    fontFamily = CairoFontFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    // Pastel gradient cards keep fixed dark ink in both
                    // themes; only the semantic-gradient item follows theme.
                    color = if (item.id == 10) colors.textPrimary else Color(0xFF102A2E),
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
