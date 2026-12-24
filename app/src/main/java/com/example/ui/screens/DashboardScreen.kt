package com.example.ui.screens

import com.example.core.common.AppDispatchers
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing

import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.Article


import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.model.RouterBackupFile
import com.example.R
import com.example.ui.components.AppFeedback
import com.example.ui.components.LiveLineChart
import com.example.ui.components.LtrText
import com.example.ui.components.RefreshableListContainer
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.netCraftColors
import com.example.domain.operations.DashboardRefreshPolicy
import com.example.domain.operations.NeighborNetwatchPolicy
import com.example.domain.operations.RouterTemperaturePolicy
import com.example.domain.operations.TemperatureLevel
import com.example.domain.settings.SettingsCenterLogic
import android.content.Intent
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import com.example.ui.viewmodel.MikroTikViewModel
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    viewModel: MikroTikViewModel,
    navigateToTab: (Int) -> Unit,
    onOpenBatch: (mode: String, profileName: String) -> Unit = { _, _ -> },
) {
    val stats by viewModel.routerStats.collectAsStateWithLifecycle()
    val conn by viewModel.currentConnection.collectAsStateWithLifecycle()
    val profiles by viewModel.userManagerProfiles.collectAsStateWithLifecycle()
    val batchHistory by viewModel.batchHistory.collectAsStateWithLifecycle()
    val distributors by viewModel.distributors.collectAsStateWithLifecycle()
    val operationsSyncState by viewModel.operationsSyncState.collectAsStateWithLifecycle()
    val isConnected by viewModel.isConnected.collectAsStateWithLifecycle()
    val routerVersionSecurityWarning by viewModel.routerVersionSecurityWarning
        .collectAsStateWithLifecycle()
    val interfaces by viewModel.interfaces.collectAsStateWithLifecycle()
    val neighbors by viewModel.neighbors.collectAsStateWithLifecycle()
    val neighborsUpdatedAt by viewModel.neighborsUpdatedAtEpochMs
        .collectAsStateWithLifecycle()
    var neighborsLoading by remember { mutableStateOf(false) }
    val routerHealth by viewModel.routerHealth.collectAsStateWithLifecycle()
    var temperatureLoading by remember { mutableStateOf(false) }
    // Temperature comes only from a real health reading; until one exists
    // the assessment stays UNKNOWN instead of showing a fabricated value.
    var temperatureTick by remember { mutableStateOf(0L) }
    val temperature = remember(routerHealth, isConnected, temperatureTick) {
        RouterTemperaturePolicy.assess(
            celsius = routerHealth?.input?.temperatureCelsius,
            checkedAtEpochMs = routerHealth?.checkedAtEpochMs ?: 0L,
            nowEpochMs = System.currentTimeMillis(),
            connected = isConnected,
        )
    }
    var lastRefreshAtEpochMs by remember { mutableStateOf(0L) }

    // Home snapshot: combined and built in the ViewModel on
    // AppDispatchers.default (see MikroTikViewModel.dashboardSnapshot);
    // this screen renders one immutable snapshot, no list mapping here.
    val snapshot by viewModel.dashboardSnapshot.collectAsStateWithLifecycle()

    val coroutineScope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }

    // Semantic theme tokens — replaces the old hardcoded isDarkMode colors.
    val appColors = netCraftColors()
    val screenBg = appColors.screenBg
    val cardBg = appColors.cardBg
    val cardBorderColor = appColors.cardBorder
    val textPrimary = appColors.textPrimary
    val textSecondary = appColors.textSecondary

    // Dialog states for services
    var showCardsDesignDialog by remember { mutableStateOf(false) }
    var showActiveUsersDialog by remember { mutableStateOf(false) }
    var showFinancialReportDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    // Backup operation locks live outside the dialog: declared inside
    // it, closing and reopening forgot an in-flight create/restore/
    // delete and allowed a second concurrent operation on the router.
    var backupCreating by rememberSaveable { mutableStateOf(false) }
    var backupBusy by rememberSaveable { mutableStateOf(false) }
    var showRecentActivitiesDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showPrintingSystemDialog by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    // Results go through AppFeedback (visible wherever the user has
    // scrolled, auto-expiring) instead of a text slot inside the top
    // wallet card, where messages from lower sections were invisible
    // and never expired. Auto-refresh stays silent on success so it
    // does not pop a snackbar every interval unprompted; its failures
    // still surface.
    fun doRefresh(announce: Boolean = true) {
        if (isRefreshing) return
        isRefreshing = true
        viewModel.refreshAllData { error ->
            isRefreshing = false
            if (error == null) {
                lastRefreshAtEpochMs = System.currentTimeMillis()
                viewModel.markDashboardRefreshed()
                if (announce) AppFeedback.success("تم تحديث البيانات بنجاح")
            } else {
                AppFeedback.error("تعذر تحديث البيانات: $error")
            }
        }
    }

    // Conservative auto-refresh for a weak router: no polling. Manual/pull
    // refresh stays primary; this only re-reads once per long interval while
    // the screen is RESUMED and connected. repeatOnLifecycle cancels the
    // wait entirely in the background, so nothing fires off-screen.
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentDoRefresh by rememberUpdatedState { doRefresh(announce = false) }
    val currentConnected by rememberUpdatedState(isConnected)
    val currentRefreshing by rememberUpdatedState(isRefreshing)
    val currentLastRefreshAt by rememberUpdatedState(lastRefreshAtEpochMs)
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                delay(DashboardRefreshPolicy.AUTO_REFRESH_INTERVAL_MS)
                val elapsed = if (currentLastRefreshAt > 0L) {
                    System.currentTimeMillis() - currentLastRefreshAt
                } else {
                    DashboardRefreshPolicy.AUTO_REFRESH_INTERVAL_MS
                }
                if (DashboardRefreshPolicy.shouldAutoRefresh(
                        connected = currentConnected,
                        alreadyRefreshing = currentRefreshing,
                        foreground = true,
                        elapsedSinceLastRefreshMs = elapsed,
                    )
                ) {
                    currentDoRefresh()
                }
            }
        }
    }

    // ── Live metric history (sampled from the stats ticker) ──
    // Collected only while RESUMED; every sample is appended (equal
    // consecutive values included) so CPU/memory share one time axis,
    // and a missing memory total never blocks the CPU series.
    val cpuHistory = remember { mutableStateListOf<Int>() }
    val memHistory = remember { mutableStateListOf<Int>() }
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            // Re-assess temperature staleness once a minute while visible.
            launch {
                while (true) {
                    delay(60_000)
                    temperatureTick = System.currentTimeMillis()
                }
            }
            viewModel.routerStats.collect { s ->
                val cpu = s?.cpuUsage ?: return@collect
                cpuHistory.add(cpu)
                if (cpuHistory.size > 40) cpuHistory.removeAt(0)
                val total = s.totalMemoryBytes
                if (total > 0) {
                    val memPct = (((total - s.freeMemoryBytes) * 100) / total).toInt()
                    memHistory.add(memPct)
                    if (memHistory.size > 40) memHistory.removeAt(0)
                }
            }
        }
    }

    RefreshableListContainer(
        isRefreshing = isRefreshing,
        onRefresh = { doRefresh() },
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg),
    ) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Spacing.screen),
        contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // تنبيه إصدار RouterOS الأمني: يظهر فقط عند اتصال قائم بإصدار v6
        // دون الحد، من الإصدار المقروء عند تسجيل الدخول — بلا استطلاع
        // إضافي، وغير حاجب لاستخدام التطبيق.
        routerVersionSecurityWarning?.let { warning ->
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Radii.md),
                    color = appColors.warningContainer,
                    border = BorderStroke(
                        1.dp,
                        appColors.onWarningContainer.copy(alpha = 0.35f),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(Spacing.md),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        Icon(
                            Icons.Filled.Warning,
                            contentDescription = null,
                            tint = appColors.onWarningContainer,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = warning,
                            fontFamily = CairoFontFamily,
                            fontSize = 13.sp,
                            color = appColors.onWarningContainer,
                        )
                    }
                }
            }
        }

        // 1. بطاقة المحفظة والراوتر: هوية الراوتر وحالته ومالياته
        // الحقيقية من اللقطة وكبسولات حالته، في سطح واحد متدرج من الثيم.
        // الغائب يبقى «غير متاح»؛ لا قيمة مخترعة ولا قراءة إضافية.
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation = 3.dp, shape = RoundedCornerShape(Radii.xl)),
                shape = RoundedCornerShape(Radii.xl),
                color = appColors.primarySolid,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(appColors.headerGradient))
                        .padding(Spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = appColors.textOnPrimary.copy(alpha = 0.16f),
                            modifier = Modifier.size(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Router,
                                    contentDescription = null,
                                    tint = appColors.textOnPrimary,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = conn?.name?.ifBlank { null }
                                    ?: conn?.host?.ifBlank { null }
                                    ?: DASHBOARD_UNAVAILABLE,
                                fontFamily = CairoFontFamily,
                                color = appColors.textOnPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            LtrText(
                                text = conn?.let { "${it.host}:${it.port}" }
                                    ?: DASHBOARD_UNAVAILABLE,
                                fontFamily = CairoFontFamily,
                                color = appColors.textOnPrimary.copy(alpha = 0.88f),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Surface(
                                shape = RoundedCornerShape(Radii.pill),
                                color = appColors.textOnPrimary.copy(alpha = 0.16f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = Spacing.sm,
                                        vertical = Spacing.xs,
                                    ),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isConnected) appColors.successContainer
                                                else appColors.errorContainer,
                                            ),
                                    )
                                    Text(
                                        text = if (isConnected) "متصل بالراوتر"
                                        else "غير متصل بالراوتر",
                                        fontFamily = CairoFontFamily,
                                        color = appColors.textOnPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = appColors.textOnPrimary.copy(alpha = 0.16f),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { doRefresh() },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                RefreshSpinIcon(
                                    spinning = isRefreshing,
                                    tint = appColors.textOnPrimary,
                                )
                            }
                        }
                    }

                    if (isRefreshing) {
                        Text(
                            text = "جارٍ تحديث البيانات…",
                            fontFamily = CairoFontFamily,
                            color = appColors.textOnPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(Radii.md),
                            color = appColors.textOnPrimary.copy(alpha = 0.14f),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(Radii.md))
                                .clickable { showFinancialReportDialog = true },
                        ) {
                            Column(
                                modifier = Modifier.padding(Spacing.md),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "المحصّل من الموزعين",
                                    fontFamily = CairoFontFamily,
                                    color = appColors.textOnPrimary.copy(alpha = 0.88f),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = dashboardMoneyText(snapshot.salesCollectedMinor)
                                        .let {
                                            if (it == DASHBOARD_UNAVAILABLE) it
                                            else "$it ريال"
                                        },
                                    fontFamily = CairoFontFamily,
                                    color = appColors.textOnPrimary,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(Radii.md),
                            color = appColors.textOnPrimary.copy(alpha = 0.14f),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(Radii.md))
                                .clickable { showFinancialReportDialog = true },
                        ) {
                            Column(
                                modifier = Modifier.padding(Spacing.md),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "قيمة الكروت الحالية",
                                    fontFamily = CairoFontFamily,
                                    color = appColors.textOnPrimary.copy(alpha = 0.88f),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = dashboardWholeAmountText(
                                        snapshot.cardsAccountValue,
                                    ).let {
                                        if (it == DASHBOARD_UNAVAILABLE) it
                                        else "$it ريال"
                                    },
                                    fontFamily = CairoFontFamily,
                                    color = appColors.textOnPrimary,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (snapshot.unpricedCards > 0) {
                                    Text(
                                        text = "${snapshot.unpricedCards} كرت بلا سعر باقة معروف",
                                        fontFamily = CairoFontFamily,
                                        color = appColors.textOnPrimary.copy(alpha = 0.88f),
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        RouterDetailPill(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Outlined.Schedule,
                            label = "مدة التشغيل",
                            value = stats?.uptime?.ifEmpty { "-" } ?: "-",
                        )
                        RouterDetailPill(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Outlined.Settings,
                            label = "إصدار الراوتر",
                            value = stats?.version?.ifEmpty { "-" } ?: "-",
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        RouterDetailPill(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Outlined.Memory,
                            label = "المعالج",
                            value = snapshot.cpuPercent?.let { "$it%" }
                                ?: DASHBOARD_UNAVAILABLE,
                        )
                        RouterDetailPill(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Outlined.DeviceThermostat,
                            label = "الحرارة",
                            value = temperature.celsius?.let {
                                RouterTemperaturePolicy.formatCelsius(it)
                            } ?: "غير مقروءة",
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        RouterDetailPill(
                            modifier = Modifier.weight(1f),
                            icon = Icons.AutoMirrored.Outlined.FormatListBulleted,
                            label = "الذاكرة",
                            value = run {
                                val total = stats?.totalMemoryBytes
                                val free = stats?.freeMemoryBytes
                                if (total != null && free != null && total > 0L) {
                                    val usedMb = ((total - free).coerceAtLeast(0L)) / 1048576f
                                    "%.1f / %.1f MB".format(usedMb, total / 1048576f)
                                } else {
                                    DASHBOARD_UNAVAILABLE
                                }
                            },
                            hasProgressBar = snapshot.memoryUsedPercent != null,
                            progressFraction = (snapshot.memoryUsedPercent ?: 0) / 100f,
                        )
                        RouterDetailPill(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Outlined.Group,
                            label = "المستخدمون النشطون",
                            value = dashboardCountText(snapshot.activeSessions),
                        )
                    }
                }
            }
        }

        // 2. شريط الإحصاءات الحالي كما هو، من اللقطة المحسوبة مسبقاً.
        item {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                DashboardSectionTitle(
                    title = "نظرة عامة",
                    subtitle = "المبيعات والكروت والمتصلون وحالة آخر تحديث",
                )
                DashboardStatsStrip(
                    snapshot = snapshot,
                    onSalesClick = { showFinancialReportDialog = true },
                    onCardsClick = { navigateToTab(2) },
                    onRemainingClick = { navigateToTab(2) },
                    onActiveClick = { showActiveUsersDialog = true },
                )
            }
        }

        // 3. إجراءات سريعة أربعة بألوان دلالية تعمل فاتحاً وداكناً.
        item {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                DashboardSectionTitle(
                    title = "إجراءات سريعة",
                    subtitle = "أكثر ما تحتاجه كل يوم، بضغطة واحدة",
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    ServiceCard(
                        modifier = Modifier.weight(1f),
                        title = "إنشاء كروت",
                        icon = Icons.Filled.AddCircle,
                        backgroundColor = appColors.primaryContainer,
                        contentColor = appColors.onPrimaryContainer,
                        onClick = { navigateToTab(2) },
                    )
                    ServiceCard(
                        modifier = Modifier.weight(1f),
                        title = "إدارة واستيراد الكروت",
                        icon = Icons.Filled.UploadFile,
                        backgroundColor = appColors.successContainer,
                        contentColor = appColors.onSuccessContainer,
                        onClick = { navigateToTab(2) },
                    )
                    ServiceCard(
                        modifier = Modifier.weight(1f),
                        title = "طباعة وتصاميم",
                        icon = Icons.Filled.Print,
                        backgroundColor = appColors.warningContainer,
                        contentColor = appColors.onWarningContainer,
                        onClick = { navigateToTab(5) },
                    )
                    ServiceCard(
                        modifier = Modifier.weight(1f),
                        title = "صيانة ونسخ",
                        icon = Icons.Filled.Build,
                        backgroundColor = appColors.infoContainer,
                        contentColor = appColors.onInfoContainer,
                        onClick = { navigateToTab(8) },
                    )
                }
            }
        }

        // 4. التشغيل والمزامنة. التنبيهات لا تظهر إلا عند وجود سبب حقيقي
        // (حرارة غير طبيعية/معلق/منتهٍ/تعارض)، وقراءة الحرارة اليدوية
        // متاحة دائماً سواء ظهر التنبيه أم لا.
        item {
            val temperatureAbnormal = temperature.level == TemperatureLevel.WATCH ||
                temperature.level == TemperatureLevel.NEEDS_COOLING ||
                temperature.level == TemperatureLevel.STALE
            val hasAlerts = dashboardHasAlerts(
                pendingOperations = snapshot.pendingOperations,
                expiredCards = snapshot.expiredCards,
                conflicts = snapshot.conflicts,
                temperatureLevel = temperature.level,
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Radii.lg),
                color = cardBg,
                border = BorderStroke(1.dp, cardBorderColor),
                shadowElevation = 1.dp,
            ) {
                Column(
                    modifier = Modifier.padding(Spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "التشغيل والمزامنة",
                                fontFamily = CairoFontFamily,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "آخر مزامنة ناجحة: " +
                                    dashboardTimestampText(snapshot.lastSyncAtEpochMs),
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                color = textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(Radii.sm),
                            color = appColors.primarySolid,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(Radii.sm))
                                .clickable { navigateToTab(8) },
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = Spacing.md,
                                    vertical = 10.dp,
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    Icons.Filled.Sync,
                                    contentDescription = null,
                                    tint = appColors.textOnPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "المزامنة والصيانة",
                                    fontFamily = CairoFontFamily,
                                    color = appColors.textOnPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        StatCardItem(
                            modifier = Modifier.weight(1f),
                            title = "الدفعات",
                            icon = Icons.Filled.Layers,
                            iconTint = appColors.onInfoContainer,
                            iconBackground = appColors.infoContainer,
                            value = dashboardCountText(snapshot.batches),
                            footer = "سجل محلي لهذا الراوتر",
                            onClick = { navigateToTab(2) },
                        )
                        StatCardItem(
                            modifier = Modifier.weight(1f),
                            title = "الموزعون",
                            icon = Icons.Filled.People,
                            iconTint = appColors.onSuccessContainer,
                            iconBackground = appColors.successContainer,
                            value = dashboardCountText(snapshot.distributors),
                            footer = "دفتر محلي",
                            onClick = { navigateToTab(2) },
                        )
                        StatCardItem(
                            modifier = Modifier.weight(1f),
                            title = "الباقات",
                            icon = Icons.Filled.Category,
                            iconTint = appColors.onWarningContainer,
                            iconBackground = appColors.warningContainer,
                            value = dashboardCountText(snapshot.profiles),
                            footer = "UM + Hotspot",
                            onClick = { navigateToTab(8) },
                        )
                    }

                    if (hasAlerts) {
                        val alertBg = if (temperature.needsCooling ||
                            snapshot.conflicts > 0
                        ) {
                            appColors.errorContainer
                        } else {
                            appColors.warningContainer
                        }
                        val alertFg = if (temperature.needsCooling ||
                            snapshot.conflicts > 0
                        ) {
                            appColors.onErrorContainer
                        } else {
                            appColors.onWarningContainer
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(Radii.md),
                            color = alertBg,
                            border = BorderStroke(1.dp, alertFg.copy(alpha = 0.35f)),
                        ) {
                            Column(
                                modifier = Modifier.padding(Spacing.md),
                                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                                ) {
                                    Icon(
                                        Icons.Filled.Warning,
                                        contentDescription = null,
                                        tint = alertFg,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = "يحتاج انتباهك",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = alertFg,
                                    )
                                }
                                if (snapshot.pendingOperations > 0 ||
                                    (snapshot.expiredCards ?: 0) > 0 ||
                                    snapshot.conflicts > 0
                                ) {
                                    Text(
                                        text = "${snapshot.pendingOperations} عملية معلقة • " +
                                            "${dashboardCountText(snapshot.expiredCards)} كرت منتهٍ مؤكد • " +
                                            "${snapshot.conflicts} تعارض للمراجعة",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = alertFg,
                                    )
                                }
                                if (temperatureAbnormal) {
                                    Text(
                                        text = temperature.messageAr,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 13.sp,
                                        color = alertFg,
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        if (!temperatureLoading && isConnected) {
                                            temperatureLoading = true
                                            viewModel.fetchRouterHealth(
                                                onSuccess = { temperatureLoading = false },
                                                onError = { error ->
                                                    temperatureLoading = false
                                                    AppFeedback.error(error)
                                                },
                                            )
                                        }
                                    },
                                    enabled = !temperatureLoading && isConnected,
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text(
                                        text = if (temperatureLoading) {
                                            "جارٍ قراءة الحرارة…"
                                        } else {
                                            "قراءة الحرارة الآن (يدوياً)"
                                        },
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                        ) {
                            Icon(
                                Icons.Outlined.DeviceThermostat,
                                contentDescription = null,
                                tint = appColors.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = temperature.messageAr,
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                color = textSecondary,
                                modifier = Modifier.weight(1f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            OutlinedButton(
                                onClick = {
                                    if (!temperatureLoading && isConnected) {
                                        temperatureLoading = true
                                        viewModel.fetchRouterHealth(
                                            onSuccess = { temperatureLoading = false },
                                            onError = { error ->
                                                temperatureLoading = false
                                                AppFeedback.error(error)
                                            },
                                        )
                                    }
                                },
                                enabled = !temperatureLoading && isConnected,
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(
                                    text = if (temperatureLoading) {
                                        "جارٍ القراءة…"
                                    } else {
                                        "قراءة الحرارة"
                                    },
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3.55 أحدث الدفعات (UM + Hotspot) مع انتقال لإدارة مفلترة
        item {
            RecentBatchesPanel(
                batches = batchHistory.take(5),
                onOpenBatch = onOpenBatch,
            )
        }

        // 3.7 الأنشطة الحديثة من اللقطة (الأحدث أولاً، بلا فرز أثناء العرض)
        item {
            RecentActivitiesPanel(
                activities = snapshot.recentActivities,
                totalActivities = snapshot.totalActivities,
                onOpenAll = { showRecentActivitiesDialog = true },
            )
        }

        // 3.6 واجهات الراوتر مرقّمة، والجيران حقيقيون بقراءة مقيدة عند
        // التحديث اليدوي فقط (لا استطلاع تلقائي على راوتر ضعيف).
        item {
            RouterNeighborsPanel(
                interfaces = if (isConnected) interfaces else null,
                neighbors = if (isConnected) neighbors else null,
                onOpenTools = { navigateToTab(6) },
                neighborsLoading = neighborsLoading,
                neighborsUpdatedAtEpochMs = neighborsUpdatedAt,
                onRefreshNeighbors = {
                    if (!neighborsLoading) {
                        neighborsLoading = true
                        viewModel.fetchNeighbors(
                            onSuccess = { count ->
                                neighborsLoading = false
                                AppFeedback.success(
                                    "قُرئت بيانات $count جهازاً مجاوراً من الراوتر"
                                )
                            },
                            onError = { error ->
                                neighborsLoading = false
                                AppFeedback.error(error)
                            },
                        )
                    }
                },
                onAddNetwatch = { host, onSuccess, onError ->
                    viewModel.addNetwatch(
                        host = host,
                        intervalSeconds = NeighborNetwatchPolicy.DEFAULT_INTERVAL_SECONDS,
                        timeoutSeconds = NeighborNetwatchPolicy.DEFAULT_TIMEOUT_SECONDS,
                        comment = NeighborNetwatchPolicy.COMMENT,
                        onSuccess = onSuccess,
                        onError = onError,
                    )
                },
            )
        }

        // 3.58 فحص كرت قراءة فقط (UM + Hotspot)
        item {
            CardCheckPanel(
                onCheck = { name, onResult, onError ->
                    viewModel.checkCard(
                        username = name,
                        onSuccess = { onResult(it.summaryAr()) },
                        onError = onError,
                    )
                },
            )
        }

        // المراقبة الحية أخيراً: مخططات المعالج والذاكرة من العيّنات الحالية
        // نفسها (لا استطلاع إضافي أُضيف هنا).
        item {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                DashboardSectionTitle(
                    title = "المراقبة الحية",
                    subtitle = "المعالج والذاكرة كما تُقرأ حالياً من الراوتر",
                )
                LiveMetricCard(
                    title = stringResource(R.string.cpu_live_chart_title),
                    currentLabel = snapshot.cpuPercent?.let {
                        stringResource(R.string.cpu_current_value, it)
                    } ?: DASHBOARD_UNAVAILABLE,
                    values = cpuHistory,
                    lineColor = appColors.chartLinePrimary,
                    fillColor = appColors.chartLinePrimary,
                    gridColor = appColors.chartGrid,
                    labelColor = textSecondary,
                )
                LiveMetricCard(
                    title = stringResource(R.string.memory_live_chart_title),
                    currentLabel = snapshot.memoryUsedPercent?.let {
                        stringResource(R.string.memory_current_value, it)
                    } ?: DASHBOARD_UNAVAILABLE,
                    values = memHistory,
                    lineColor = appColors.chartLineSecondary,
                    fillColor = appColors.chartLineSecondary,
                    gridColor = appColors.chartGrid,
                    labelColor = textSecondary,
                )
            }
        }


        // 4. شريط نظام الطباعة NetCraft
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation = 3.dp, shape = RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showPrintingSystemDialog = true },
                shape = RoundedCornerShape(16.dp),
                color = appColors.warningBanner,
                border = appColors.warningBannerBorder
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = Spacing.md),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // اليمين: مكبر الصوت مع النص
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = appColors.warningChipBg,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Campaign,
                                    contentDescription = null,
                                    tint = appColors.warningChipIcon,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Text(
                            text = stringResource(R.string.printing_system_banner_title),
                            fontFamily = CairoFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                    }

                    // اليسار: زر عرض بني برتقالي
                    Surface(
                        shape = RoundedCornerShape(Radii.sm),
                        color = appColors.warningSolid,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(Radii.sm))
                            .clickable { showPrintingSystemDialog = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = Spacing.md, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = stringResource(R.string.action_view),
                                tint = appColors.textOnPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.action_view),
                                fontFamily = CairoFontFamily,
                                color = appColors.textOnPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 5. عنوان قسم الخدمات
        item {
            DashboardSectionTitle(
                title = "الخدمات",
                subtitle = "أنظمة الكروت والحسابات والنسخ والدعم",
            )
        }

        // 6. شبكة أزرار الخدمات
        // الصف الأول من الخدمات: نظام يوزر مانجر | نظام الهوتسبوت
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // نظام يوزر مانجر (يمين - أزرق فاتح)
                ServiceCard(
                    modifier = Modifier.weight(1f),
                    title = "نظام يوزر مانجر",
                    icon = Icons.Filled.People,
                    backgroundColor = appColors.infoContainer,
                    contentColor = appColors.onInfoContainer,
                    onClick = { navigateToTab(2) }
                )

                // نظام الهوتسبوت (وسط - تركواز فاتح)
                ServiceCard(
                    modifier = Modifier.weight(1f),
                    title = "نظام الهوتسبوت",
                    icon = Icons.Filled.Wifi,
                    backgroundColor = appColors.primaryContainer,
                    contentColor = appColors.onPrimaryContainer,
                    onClick = { navigateToTab(1) }
                )

            }
        }

        // الصف الثاني من الخدمات: تصاميم الكروت | الاكتف والهوتسبوت | الحسابات المالية
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // تصاميم الكروت (يمين)
                ServiceCard(
                    modifier = Modifier.weight(1f),
                    title = "تصاميم الكروت",
                    icon = Icons.Filled.Palette,
                    backgroundColor = appColors.accentContainer,
                    contentColor = appColors.onAccentContainer,
                    hasBorder = true,
                    onClick = { navigateToTab(5) }
                )

                // الاكتف والهوتسبوت (وسط)
                ServiceCard(
                    modifier = Modifier.weight(1f),
                    title = "الاكتف والهوتسبوت",
                    icon = Icons.Filled.WifiTethering,
                    backgroundColor = appColors.warningContainer,
                    contentColor = appColors.onWarningContainer,
                    hasBorder = true,
                    onClick = { showActiveUsersDialog = true }
                )

                // الحسابات المالية (يسار)
                ServiceCard(
                    modifier = Modifier.weight(1f),
                    title = "الحسابات المالية",
                    icon = Icons.Filled.AccountBalanceWallet,
                    backgroundColor = appColors.successContainer,
                    contentColor = appColors.onSuccessContainer,
                    hasBorder = true,
                    onClick = { showFinancialReportDialog = true }
                )
            }
        }

        // الصف الثالث من الخدمات: الملف الشخصي | النسخ الاحتياطية | الأنشطة الحديثة
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // الملف الشخصي (يمين)
                ServiceCard(
                    modifier = Modifier.weight(1f),
                    title = "الملف الشخصي",
                    icon = Icons.Filled.Person,
                    backgroundColor = appColors.infoContainer,
                    contentColor = appColors.onInfoContainer,
                    hasBorder = true,
                    onClick = { showProfileDialog = true }
                )

                // النسخ الاحتياطية (وسط - بيج فاتح)
                ServiceCard(
                    modifier = Modifier.weight(1f),
                    title = "النسخ الاحتياطية",
                    icon = Icons.Filled.Save,
                    backgroundColor = appColors.warningContainer,
                    contentColor = appColors.onWarningContainer,
                    onClick = { showBackupDialog = true }
                )

                // الأنشطة الحديثة (يسار - تركواز مائي فاتح)
                ServiceCard(
                    modifier = Modifier.weight(1f),
                    title = "الأنشطة الحديثة",
                    icon = Icons.Filled.History,
                    backgroundColor = appColors.accentContainer,
                    contentColor = appColors.onAccentContainer,
                    onClick = { showRecentActivitiesDialog = true }
                )
            }
        }

        item {
            WideServiceCard(
                modifier = Modifier.fillMaxWidth(),
                title = "مركز الإعدادات",
                icon = Icons.Filled.Settings,
                backgroundColor = appColors.primaryContainer,
                contentColor = appColors.onPrimaryContainer,
                onClick = { navigateToTab(9) }
            )
        }

        // الصف الرابع من الخدمات: الإرشاد والمساعدة | حول التطبيق (عنصران عريضان)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // الإرشاد والمساعدة (يمين - أخضر فاتح ناعم)
                WideServiceCard(
                    modifier = Modifier.weight(1f),
                    title = "الإرشاد والمساعدة",
                    icon = Icons.Filled.HeadsetMic,
                    backgroundColor = appColors.successContainer,
                    contentColor = appColors.onSuccessContainer,
                    onClick = { showSupportDialog = true }
                )

                // حول التطبيق (يسار - أزرق فاتح ناعم)
                WideServiceCard(
                    modifier = Modifier.weight(1f),
                    title = "حول التطبيق",
                    icon = Icons.Filled.Info,
                    backgroundColor = appColors.infoContainer,
                    contentColor = appColors.onInfoContainer,
                    onClick = { showAboutDialog = true }
                )
            }
        }

        // ==========================================
        // 5. قسم الأدوات (Tools Section)
        // ==========================================
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.xs, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    Text(
                        text = "الأدوات",
                        fontFamily = CairoFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = textPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(Radii.xs),
                        color = appColors.primarySolid
                    ) {
                        Text(
                            text = "جديد",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = appColors.textOnPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                TextButton(onClick = { navigateToTab(6) }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(
                        text = "فتح قسم الأدوات (38+)",
                        fontFamily = CairoFontFamily,
                        color = appColors.accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(Spacing.xs))
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = appColors.accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Featured Port & Telegram Banners
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.cardBg),
                elevation = CardDefaults.cardElevation(3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { navigateToTab(6) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
Brush.horizontalGradient(appColors.headerGradient)
                        )
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = appColors.textOnPrimary.copy(alpha = 0.2f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Filled.SettingsEthernet,
                                    contentDescription = null,
                                    tint = appColors.textOnPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "عرض المنافذ واستهلاك الإنترنت",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = appColors.textOnPrimary
                            )
                            Text(
                                text = "مراقبة استهلاك وحجم بيانات كل منفذ والتحكم الفوري",
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                color = appColors.textOnPrimary.copy(alpha = 0.88f)
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "دخول",
                        tint = appColors.textOnPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

    }
    } // RefreshableListContainer

    // --- Dialogs ---
    if (showPrintingSystemDialog) {
        AlertDialog(
            onDismissRequest = { showPrintingSystemDialog = false },
            title = { Text("نظام الطباعة NetCraft", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "يتيح نظام الطباعة NetCraft تصميم وطباعة كروت الهوتسبوت ويوزر مانجر بتنسيقات متعددة وقوالب جاهزة لمقاس A4، مع تصدير PDF. لا توجد طباعة حرارية مباشرة في التطبيق.",
                    fontFamily = CairoFontFamily
                )
            },
            confirmButton = {
                Button(
                    onClick = { showPrintingSystemDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = appColors.primarySolid, contentColor = appColors.textOnPrimary)
                ) {
                    Text("حسناً", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    if (showCardsDesignDialog) {
        AlertDialog(
            onDismissRequest = { showCardsDesignDialog = false },
            title = { Text("تصاميم الكروت", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Text("نماذج كروت الهوتسبوت جاهزة للطباعة والمزامنة مع الراوتر.", fontFamily = CairoFontFamily)
            },
            confirmButton = {
                Button(
                    onClick = { showCardsDesignDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = appColors.primarySolid, contentColor = appColors.textOnPrimary)
                ) {
                    Text("إغلاق", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    if (showActiveUsersDialog) {
        AlertDialog(
            onDismissRequest = { showActiveUsersDialog = false },
            title = { Text("المستخدمون النشطون (Active)", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Text("المتصلون النشطون الآن: ${dashboardCountText(snapshot.activeSessions)} مستخدم.", fontFamily = CairoFontFamily)
            },
            confirmButton = {
                Button(
                    onClick = { showActiveUsersDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = appColors.primarySolid, contentColor = appColors.textOnPrimary)
                ) {
                    Text("حسناً", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    if (showFinancialReportDialog) {
        AlertDialog(
            onDismissRequest = { showFinancialReportDialog = false },
            title = { Text("الحسابات المالية", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Text(
                        "قيمة الكروت الحالية حسب أسعار الباقات: " +
                            dashboardWholeAmountText(snapshot.cardsAccountValue)
                                .let { if (it == DASHBOARD_UNAVAILABLE) it else "$it ريال" } +
                            if (snapshot.unpricedCards > 0) {
                                " (${snapshot.unpricedCards} كرت بلا سعر باقة معروف)"
                            } else "",
                        fontFamily = CairoFontFamily,
                    )
                    Text(
                        "المبيعات المحصّلة من الموزعين: " +
                            dashboardMoneyText(snapshot.salesCollectedMinor)
                                .let { if (it == DASHBOARD_UNAVAILABLE) it else "$it ريال" },
                        fontFamily = CairoFontFamily,
                    )
                    Text("عدد كروت User Manager: ${dashboardCountText(snapshot.umCards)}", fontFamily = CairoFontFamily)
                    Text("قيمة الكروت تقديرية حسب أسعار الباقات، والمحصّل من دفتر الموزعين المحلي فقط.", fontFamily = CairoFontFamily, fontSize = 11.sp, color = textSecondary)
                }
            },
            confirmButton = {
                Button(
                    onClick = { showFinancialReportDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = appColors.primarySolid, contentColor = appColors.textOnPrimary)
                ) {
                    Text("حسناً", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    if (showProfileDialog) {
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text("الملف الشخصي", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("المستخدم: ${conn?.username ?: "-"}", fontFamily = CairoFontFamily)
                    Text("الراوتر: ${conn?.name ?: "-"}", fontFamily = CairoFontFamily)
                    Text("العنوان: ${conn?.let { "${it.host}:${it.port}" } ?: "-"}", fontFamily = CairoFontFamily)
                    Text("الصلاحية يحددها حسابك على الراوتر نفسه؛ التطبيق لا يعرض صلاحية غير مقروءة منه.", fontFamily = CairoFontFamily, fontSize = 11.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = { showProfileDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = appColors.primarySolid, contentColor = appColors.textOnPrimary)
                ) {
                    Text("حسناً", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    if (showBackupDialog) {
        var backups by remember { mutableStateOf<List<RouterBackupFile>>(emptyList()) }
        var isLoadingList by remember { mutableStateOf(true) }
        // Creating/busy locks are hoisted above the dialog (see
        // backupCreating) so reopening cannot forget a running operation.
        var listError by remember { mutableStateOf<String?>(null) }
        var pendingRestoreFile by remember { mutableStateOf<String?>(null) }
        var pendingDeleteFile by remember { mutableStateOf<String?>(null) }
        fun reloadBackups() {
            isLoadingList = true
            listError = null
            viewModel.fetchRouterBackups(
                onSuccess = { list -> backups = list; isLoadingList = false },
                onError = { err -> listError = err; isLoadingList = false }
            )
        }

        // Fetch the real list from the router the moment the dialog opens, instead
        // of showing a static placeholder — this is the actual fix for "backups" on
        // the dashboard: it used to just be inert text with a Close button.
        LaunchedEffect(showBackupDialog) { reloadBackups() }

        AlertDialog(
            onDismissRequest = {
                if (!backupCreating && !backupBusy) showBackupDialog = false
            },
            title = { Text("النسخ الاحتياطية لإعدادات الراوتر", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "نسخة احتياطية كاملة لإعدادات الراوتر (System Backup) — تُحفظ على الراوتر نفسه ويمكن استعادتها منه في أي وقت.",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = textSecondary
                    )

                    Text(
                        "تنزيل ملف النسخة الاحتياطية إلى الهاتف أُزيل مع إزالة FTP غير المشفّر من التطبيق. " +
                            "النسخ الاحتياطية على الراوتر نفسه باقية (إنشاء واستعادة وحذف من هنا)، " +
                            "وكذلك نسخ MikroTik Cloud إن فعّلتها.",
                        fontFamily = CairoFontFamily,
                        fontSize = 11.sp,
                        color = appColors.warning
                    )

                    Button(
                        onClick = {
                            backupCreating = true
                            viewModel.createRouterBackup(
                                onSuccess = { name ->
                                    backupCreating = false
                                    feedbackMessage = "تم إنشاء نسخة احتياطية جديدة: $name"
                                    reloadBackups()
                                },
                                onError = { err ->
                                    backupCreating = false
                                    feedbackMessage = "فشل إنشاء النسخة الاحتياطية: $err"
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !backupCreating && !backupBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = appColors.primarySolid, contentColor = appColors.textOnPrimary)
                    ) {
                        if (backupCreating) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = appColors.textOnPrimary, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("أخذ نسخة احتياطية جديدة الآن", fontFamily = CairoFontFamily)
                        }
                    }

                    HorizontalDivider()

                    Text(
                        "النسخ المحفوظة على الراوتر:",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = textPrimary
                    )

                    when {
                        isLoadingList -> Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.md),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                        }
                        listError != null -> Text(
                            listError ?: "",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = appColors.error
                        )
                        backups.isEmpty() -> Text(
                            "لا توجد نسخ احتياطية محفوظة على الراوتر حالياً.",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = textSecondary
                        )
                        else -> LazyColumn(
                            modifier = Modifier.heightIn(max = 220.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(backups) { file ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(appColors.surfaceSubtle, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = Spacing.sm),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            file.name,
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = textPrimary
                                        )
                                        Text(
                                            "${formatBackupFileSize(file.sizeBytes)} • ${file.time}",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 11.sp,
                                            color = textSecondary
                                        )
                                    }
                                    IconButton(onClick = { pendingRestoreFile = file.name }, enabled = !backupBusy && !backupCreating) {
                                        Icon(Icons.Filled.Restore, contentDescription = "استعادة", tint = appColors.primary)
                                    }
                                    IconButton(onClick = { pendingDeleteFile = file.name }, enabled = !backupBusy && !backupCreating) {
                                        Icon(Icons.Filled.Delete, contentDescription = "حذف", tint = appColors.error)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showBackupDialog = false },
                    enabled = !backupCreating && !backupBusy,
                ) {
                    Text("إغلاق", fontFamily = CairoFontFamily)
                }
            }
        )

        // Restoring overwrites the router's entire current configuration and makes
        // it reboot immediately — a second explicit confirmation before sending it.
        pendingRestoreFile?.let { fileName ->
            AlertDialog(
                onDismissRequest = { pendingRestoreFile = null },
                title = { Text("تأكيد الاستعادة", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, color = appColors.error) },
                text = {
                    Text(
                        "استعادة '$fileName' ستستبدل كل إعدادات الراوتر الحالية بالإعدادات المحفوظة في هذه النسخة، وسيُعيد الراوتر تشغيل نفسه فورًا. هل أنت متأكد؟",
                        fontFamily = CairoFontFamily
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val name = fileName
                            pendingRestoreFile = null
                            backupBusy = true
                            viewModel.restoreRouterBackup(
                                name,
                                onSuccess = { msg -> backupBusy = false; feedbackMessage = msg; showBackupDialog = false },
                                onError = { err -> backupBusy = false; feedbackMessage = err }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = appColors.errorSolid, contentColor = appColors.textOnPrimary)
                    ) {
                        Text("نعم، استعادة الآن", fontFamily = CairoFontFamily)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingRestoreFile = null }) {
                        Text("إلغاء", fontFamily = CairoFontFamily)
                    }
                }
            )
        }

        pendingDeleteFile?.let { fileName ->
            AlertDialog(
                onDismissRequest = { pendingDeleteFile = null },
                title = { Text("حذف النسخة الاحتياطية", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
                text = {
                    Text("هل تريد حذف '$fileName' نهائيًا من الراوتر؟ لا يمكن التراجع عن هذا الإجراء.", fontFamily = CairoFontFamily)
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val name = fileName
                            pendingDeleteFile = null
                            backupBusy = true
                            viewModel.deleteRouterBackup(
                                name,
                                onSuccess = { backupBusy = false; feedbackMessage = "تم حذف النسخة الاحتياطية '$name'"; reloadBackups() },
                                onError = { err -> backupBusy = false; feedbackMessage = err }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = appColors.errorSolid, contentColor = appColors.textOnPrimary)
                    ) {
                        Text("حذف", fontFamily = CairoFontFamily)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingDeleteFile = null }) {
                        Text("إلغاء", fontFamily = CairoFontFamily)
                    }
                }
            )
        }
    }

    // Feedback dialog for backup create/restore/delete results (and any future
    // async action on this screen that needs to surface a result to the user).
    feedbackMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { feedbackMessage = null },
            title = { Text("تنبيه النظام", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = { Text(msg, fontFamily = CairoFontFamily) },
            confirmButton = {
                Button(
                    onClick = { feedbackMessage = null },
                    colors = ButtonDefaults.buttonColors(containerColor = appColors.primarySolid, contentColor = appColors.textOnPrimary)
                ) {
                    Text("حسناً", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    if (showRecentActivitiesDialog) {
        AlertDialog(
            onDismissRequest = { showRecentActivitiesDialog = false },
            title = { Text("الأنشطة الحديثة", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Text(
                        "عدد السجلات المحفوظة: ${snapshot.totalActivities} عملية. الأحدث:",
                        fontFamily = CairoFontFamily,
                    )
                    if (snapshot.recentActivities.isEmpty()) {
                        Text("لا أنشطة مسجلة بعد.", fontFamily = CairoFontFamily)
                    } else {
                        snapshot.recentActivities.forEach { activity ->
                            Text(
                                "• ${activity.action} — " +
                                    dashboardTimestampText(activity.timestampEpochMs),
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showRecentActivitiesDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = appColors.primarySolid, contentColor = appColors.textOnPrimary)
                ) {
                    Text("إغلاق", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    if (showSupportDialog) {
        val context = LocalContext.current
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            title = {
                Text(
                    "الإرشاد والمساعدة والدعم الفني",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    Text(
                        "برمجة وتطوير: ${SettingsCenterLogic.DEVELOPER_NAME}",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                    )
                    SettingsCenterLogic.supportLines().forEach { line ->
                        Text(line, fontFamily = CairoFontFamily, fontSize = 13.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        Button(
                            onClick = {
                                try {
                                    context.startActivity(
                                        Intent(
                                            Intent.ACTION_DIAL,
                                            SettingsCenterLogic.telLink().toUri(),
                                        ),
                                    )
                                } catch (e: Exception) {
                                    showSupportDialog = false
                                    AppFeedback.error("تعذر فتح لوحة الاتصال")
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = appColors.primarySolid, contentColor = appColors.textOnPrimary,
                            ),
                        ) {
                            Icon(
                                Icons.Filled.Call,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("اتصال بالدعم", fontFamily = CairoFontFamily)
                        }
                        OutlinedButton(
                            onClick = {
                                try {
                                    context.startActivity(
                                        Intent(
                                            Intent.ACTION_VIEW,
                                            SettingsCenterLogic.whatsAppLink().toUri(),
                                        ),
                                    )
                                } catch (e: Exception) {
                                    showSupportDialog = false
                                    AppFeedback.error("تعذر فتح واتساب على هذا الجهاز")
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                        ) {
                            Icon(
                                Icons.Filled.Chat,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("واتساب", fontFamily = CairoFontFamily)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showSupportDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = appColors.primarySolid, contentColor = appColors.textOnPrimary),
                ) {
                    Text("حسناً", fontFamily = CairoFontFamily)
                }
            },
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = {
                Text(
                    "حول التطبيق",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    Text(
                        "نظام NetCraft",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                    )
                    SettingsCenterLogic.aboutLines(
                        BuildConfig.VERSION_NAME,
                        BuildConfig.VERSION_CODE.toLong(),
                    ).forEach { line ->
                        Text(line, fontFamily = CairoFontFamily, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAboutDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = appColors.primarySolid, contentColor = appColors.textOnPrimary),
                ) {
                    Text("حسناً", fontFamily = CairoFontFamily)
                }
            },
        )
    }
}

// -------------------------------------------------------------
// مكونات واجهة المستخدم المخصصة المطابقة لقطة الشاشة
// -------------------------------------------------------------


/**
 * Refresh icon whose infinite rotation exists only while [spinning]:
 * creating rememberInfiniteTransition unconditionally at the screen root
 * scheduled animation frames forever, even when idle.
 */
@Composable
private fun RefreshSpinIcon(spinning: Boolean, tint: androidx.compose.ui.graphics.Color) {
    if (!spinning) {
        Icon(
            imageVector = Icons.Filled.Refresh,
            contentDescription = "تحديث بيانات الراوتر",
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
        return
    }
    val transition = rememberInfiniteTransition(label = "refresh_rotation")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "refresh_spin",
    )
    Icon(
        imageVector = Icons.Filled.Refresh,
        contentDescription = "جارٍ تحديث بيانات الراوتر",
        tint = tint,
        modifier = Modifier.size(22.dp).rotate(rotation),
    )
}
