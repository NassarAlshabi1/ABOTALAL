package com.example.ui.screens

import com.example.ui.theme.netCraftColors
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.capped
import com.example.ui.components.FieldLimits
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.data.local.ActivityLog
import com.example.data.local.JournalCardStatus
import com.example.data.model.RouterLogEntry
import com.example.ui.components.AppFeedback
import com.example.ui.components.RefreshableListContainer
import com.example.ui.theme.CairoFontFamily
import com.example.ui.viewmodel.MikroTikViewModel
import com.example.feature.print.CardPrintAndExportHelper
import com.example.core.security.DiagnosticBatchLine
import com.example.core.security.DiagnosticJournalLine
import com.example.core.security.DiagnosticLogLine
import com.example.core.security.DiagnosticReportBuilder
import com.example.core.security.DiagnosticReportInput
import com.example.core.security.DiagnosticTemplateLine
import com.example.ui.components.designsystem.EmptyState
import com.example.ui.components.designsystem.LoadingState
import com.example.ui.theme.Brand
import java.text.SimpleDateFormat
import java.util.*
import com.example.core.security.DiagnosticReportSanitizer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogScreen(
    viewModel: MikroTikViewModel,
    onBack: () -> Unit = {}
) {
    val logs by viewModel.activityLogs.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var showClearConfirm by remember { mutableStateOf(false) }

    // Tab: local activity log vs the router's own log buffer (/log/print)
    var selectedTab by remember { mutableStateOf(0) }
    var routerLogs by remember { mutableStateOf<List<RouterLogEntry>?>(null) }
    var routerLogsError by remember { mutableStateOf<String?>(null) }
    var routerLogsLoading by remember { mutableStateOf(false) }
    var routerTopicFilter by remember { mutableStateOf("الكل") }
    val allRouterTopics = remember(routerLogs) {
        (routerLogs ?: emptyList()).map { it.topics }.filter { it.isNotBlank() }.distinct()
    }
    val routerTopics = allRouterTopics.take(12)
    val isConnected by viewModel.isConnected.collectAsStateWithLifecycle()

    // --- Diagnostic report sharing (user-reviewed preview only) ---
    // The report is built on tap from current state, shown in full for
    // review, and leaves the device ONLY via the standard Android share
    // sheet or the clipboard, exactly as previewed. Host/username/password
    // and card credentials are never passed to the builder (counts only),
    // and DiagnosticReportSanitizer scrubs/masks the assembled text.
    val context = LocalContext.current
    val currentConnection by viewModel.currentConnection.collectAsStateWithLifecycle()
    val routerStats by viewModel.routerStats.collectAsStateWithLifecycle()
    val isConnecting by viewModel.isConnecting.collectAsStateWithLifecycle()
    val connectionError by viewModel.connectionError.collectAsStateWithLifecycle()
    val operationStatus by viewModel.operationStatus.collectAsStateWithLifecycle()
    val incompleteJournals by viewModel.incompleteBatchJournals.collectAsStateWithLifecycle()
    val batchHistory by viewModel.batchHistory.collectAsStateWithLifecycle()
    val legacyBatchHistory by viewModel.legacyBatchHistory.collectAsStateWithLifecycle()
    val parallelSessions by viewModel.parallelVoucherSessions.collectAsStateWithLifecycle()
    var diagnosticReport by remember { mutableStateOf<String?>(null) }

    fun openDiagnosticPreview() {
        val sdf = SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.getDefault())
        fun fmt(timestamp: Long) = sdf.format(Date(timestamp))
        val templates = runCatching {
            CardPrintAndExportHelper.getTemplatesList(context).map { name ->
                val config = CardPrintAndExportHelper.loadTemplateConfig(context, name)
                DiagnosticTemplateLine(
                    name = name,
                    columns = config.columns,
                    rows = config.rows,
                    cardWidthMm = config.cardWidthMm,
                    cardHeightMm = config.cardHeightMm,
                    orientation = config.pageOrientation,
                    autoFitA4 = config.autoFitA4,
                    backgroundEnabled = config.backgroundEnabled,
                    borderEnabled = config.borderEnabled
                )
            }
        }.getOrDefault(emptyList())
        diagnosticReport = DiagnosticReportBuilder.build(
            DiagnosticReportInput(
                generatedAtText = fmt(System.currentTimeMillis()),
                appVersionName = BuildConfig.VERSION_NAME,
                appVersionCode = BuildConfig.VERSION_CODE.toLong(),
                androidRelease = Build.VERSION.RELEASE ?: "غير معروف",
                androidSdk = Build.VERSION.SDK_INT,
                deviceText = "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
                connected = isConnected,
                connecting = isConnecting,
                connectionTypeText = if (isConnected || isConnecting) {
                    currentConnection?.let { connection ->
                        if (connection.useSsl) {
                            "RouterOS API عبر TLS (المنفذ ${connection.port})"
                        } else {
                            "RouterOS API دون TLS (المنفذ ${connection.port})"
                        }
                    }
                } else {
                    null
                },
                routerOsVersion = routerStats?.version,
                boardName = routerStats?.boardName,
                routerUptime = routerStats?.uptime,
                cpuUsagePercent = routerStats?.cpuUsage,
                freeMemoryBytes = routerStats?.freeMemoryBytes,
                totalMemoryBytes = routerStats?.totalMemoryBytes,
                lastOperationStatus = operationStatus,
                lastConnectionError = connectionError,
                recentOperations = logs.map { log ->
                    DiagnosticLogLine(fmt(log.timestamp), log.action, log.details)
                },
                incompleteJournals = incompleteJournals.map { journal ->
                    // Counts only — card usernames/passwords never enter
                    // the report input.
                    val cards = runCatching { journal.cards() }
                        .getOrDefault(emptyList())
                    DiagnosticJournalLine(
                        state = journal.state,
                        mode = journal.mode,
                        profileName = journal.profileName,
                        createdAtText = fmt(journal.createdAt),
                        total = cards.size,
                        pending = cards.count {
                            it.status == JournalCardStatus.PENDING
                        },
                        created = cards.count {
                            it.status == JournalCardStatus.CREATED
                        },
                        profileLinked = cards.count {
                            it.status == JournalCardStatus.PROFILE_LINKED
                        },
                        failed = cards.count {
                            it.status == JournalCardStatus.FAILED
                        },
                        failureReasons = cards.map { it.error }
                            .filter { it.isNotBlank() }
                            .distinct()
                            .take(3)
                    )
                },
                recentBatches = batchHistory.map { batch ->
                    DiagnosticBatchLine(batch.date, batch.profileName, batch.count)
                },
                legacyBatchCount = legacyBatchHistory.size,
                parallelVoucherSessions = parallelSessions,
                templates = templates
            )
        )
    }

    // Pull-to-refresh state: refreshes whatever tab is active.
    var isPullRefreshing by remember { mutableStateOf(false) }
    fun pullRefresh() {
        if (isPullRefreshing) return
        if (selectedTab == 1 && isConnected) {
            isPullRefreshing = true
            viewModel.fetchRouterLogs(
                onSuccess = { routerLogs = it; isPullRefreshing = false },
                onError = { routerLogsError = it; routerLogs = null; isPullRefreshing = false }
            )
        } else {
            isPullRefreshing = true
            viewModel.refreshAllData { isPullRefreshing = false }
        }
    }

    fun loadRouterLogs() {
        routerLogsLoading = true
        routerLogsError = null
        viewModel.fetchRouterLogs(
            onSuccess = { routerLogs = it; routerLogsLoading = false },
            onError = { routerLogsError = it; routerLogsLoading = false; routerLogs = null }
        )
    }

    LaunchedEffect(selectedTab, isConnected) {
        if (selectedTab == 1 && routerLogs == null && isConnected && !routerLogsLoading) {
            loadRouterLogs()
        }
    }

    val filteredLogs = remember(logs, searchQuery) {
        logs.filter {
            it.action.contains(searchQuery, ignoreCase = true) ||
                    it.details.contains(searchQuery, ignoreCase = true)
        }
    }
    val filteredRouterLogs = remember(routerLogs, routerTopicFilter, searchQuery) {
        (routerLogs ?: emptyList()).filter { entry ->
            (routerTopicFilter == "الكل" || entry.topics == routerTopicFilter) &&
                (searchQuery.isBlank() || entry.message.contains(searchQuery, ignoreCase = true) ||
                    entry.topics.contains(searchQuery, ignoreCase = true))
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 4.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(netCraftColors().headerGradient)
                            )
                            .statusBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.15f),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable(role = androidx.compose.ui.semantics.Role.Button) { onBack() }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "الرجوع للرئيسية",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Column {
                                    Text(
                                        text = "سجلات النظام والأنشطة",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "تتبع السجلات وتفاصيل العمليات",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }

                            if (logs.isNotEmpty()) {
                                TooltipBox(
                                    positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                                    tooltip = {
                                        PlainTooltip {
                                            Text("مسح كل السجلات المحلية", fontFamily = CairoFontFamily, fontSize = 12.sp)
                                        }
                                    },
                                    state = rememberTooltipState()
                                ) {
                                    IconButton(
                                        onClick = { showClearConfirm = true },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteSweep,
                                            contentDescription = "مسح السجلات",
                                            tint = Color(0xFFFCA5A5)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { padding ->
            RefreshableListContainer(
                isRefreshing = isPullRefreshing,
                onRefresh = { pullRefresh() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                // Tab selector: local activity log | router log buffer (M3 segmented buttons)
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.xl, vertical = Spacing.xs)
                ) {
                    listOf("سجل العمليات", "سجلات الراوتر").forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            shape = SegmentedButtonDefaults.itemShape(idx, 2),
                            label = { Text(label, fontFamily = CairoFontFamily, fontSize = 12.sp) }
                        )
                    }
                }

                // Diagnostic report: opens a full preview for review first;
                // sharing/copying happens only from that preview.
                OutlinedButton(
                    onClick = { openDiagnosticPreview() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.xl, vertical = Spacing.xs),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Filled.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(Spacing.sm))
                    Text(
                        "مشاركة التشخيص",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it.capped(FieldLimits.SEARCH) },
                    placeholder = {
                        Text(
                            if (selectedTab == 0) "ابحث في سجل العمليات والتحكم..."
                            else "ابحث في سجلات الراوتر..."
                        )
                    },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    supportingText = if (searchQuery.isNotBlank()) {
                        {
                            Text(
                                "بحث واحد يفلتر التبويبين: العمليات " +
                                    "${filteredLogs.size} من ${logs.size}، " +
                                    "الراوتر ${filteredRouterLogs.size} من " +
                                    "${routerLogs?.size?.toString() ?: "—"}"
                            )
                        }
                    } else {
                        null
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = Spacing.xl, end = Spacing.xl, bottom = Spacing.lg),
                    shape = RoundedCornerShape(12.dp)
                )

                if (selectedTab == 1) {
                    // Router log buffer section
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Spacing.xl),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (routerLogs != null) {
                                "${filteredRouterLogs.size} من ${routerLogs?.size ?: 0} سجل من الراوتر" +
                                    if (searchQuery.isNotBlank() || routerTopicFilter != "الكل") {
                                        " بعد الفلترة"
                                    } else {
                                        ""
                                    }
                            } else {
                                "سجلات الراوتر (/log)"
                            },
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = netCraftColors().textMuted
                        )
                        TextButton(
                            onClick = { loadRouterLogs() },
                            enabled = isConnected && !routerLogsLoading
                        ) {
                            Icon(
                                Icons.Filled.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (routerLogsLoading) netCraftColors().textMuted else netCraftColors().primary
                            )
                            Spacer(modifier = Modifier.width(Spacing.xs))
                            Text(
                                if (routerLogsLoading) "جاري التحميل..." else "تحديث",
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                color = if (routerLogsLoading) netCraftColors().textMuted else netCraftColors().primary
                            )
                        }
                    }

                    // Topic filter chips (error / system / info / ... as reported by the router)
                    if (routerTopics.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Spacing.xl, vertical = Spacing.xs)
                        ) {
                            items(listOf("الكل") + routerTopics) { topic ->
                                FilterChip(
                                    selected = routerTopicFilter == topic,
                                    onClick = { routerTopicFilter = topic },
                                    label = { Text(topic, fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    if (allRouterTopics.size > routerTopics.size) {
                        Text(
                            text = "تُعرض أول ${routerTopics.size} من ${allRouterTopics.size} موضوعاً؛ بقية المواضيع تظهر في البحث النصي.",
                            fontFamily = CairoFontFamily, fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = Spacing.xl),
                        )
                    }

                    when {
                        routerLogsError != null -> {
                            Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                                    modifier = Modifier.padding(Spacing.xl)
                                ) {
                                    Icon(
                                        Icons.Outlined.CloudOff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
                                        modifier = Modifier.size(56.dp)
                                    )
                                    Text(
                                        routerLogsError ?: "",
                                        fontFamily = CairoFontFamily,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = netCraftColors().textMuted,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                        routerLogs == null && routerLogsLoading -> {
                            LoadingState(modifier = Modifier.fillMaxSize().weight(1f))
                        }
                        filteredRouterLogs.isEmpty() -> {
                            EmptyState(
                                message = when { !isConnected -> "غير متصل بالراوتر؛ اتصل أولاً لقراءة سجلاته"; searchQuery.isBlank() -> "لا سجلات من الراوتر بعد"; else -> "لا توجد سجلات من الراوتر تطابق البحث" },
                                modifier = Modifier.fillMaxSize().weight(1f)
                            )
                        }
                        else -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .weight(1f)
                                    .padding(horizontal = Spacing.xl),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(filteredRouterLogs) { entry ->
                                    RouterLogItemCard(entry)
                                }
                                item { Spacer(modifier = Modifier.height(100.dp)) }
                            }
                        }
                    }
                } else if (filteredLogs.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                            modifier = Modifier.padding(Spacing.xl)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
                                modifier = Modifier.size(64.dp)
                            )
                            Text(
                                text = if (searchQuery.isBlank()) "لا عمليات مسجلة بعد" else "لا توجد عمليات تطابق البحث الخاص بك",
                                style = MaterialTheme.typography.bodyLarge,
                                color = netCraftColors().textMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f)
                            .padding(horizontal = Spacing.xl),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredLogs) { log ->
                            LogItemCard(log)
                        }
                        item { Spacer(modifier = Modifier.height(100.dp)) }
                    }
                }
            }

            // Diagnostic report preview: the EXACT text below is what
            // «مشاركة» sends to the Android share sheet and «نسخ» copies.
            // Nothing is sent automatically.
            diagnosticReport?.let { report ->
                Dialog(
                    onDismissRequest = { diagnosticReport = null },
                    properties = DialogProperties(usePlatformDefaultWidth = false)
                ) {
                    CompositionLocalProvider(
                        LocalLayoutDirection provides LayoutDirection.Rtl
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding()
                                    .navigationBarsPadding()
                                    .padding(20.dp)
                            ) {
                                Text(
                                    text = "معاينة تقرير التشخيص",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.height(Spacing.xs))
                                Text(
                                    text = "راجع النص كاملاً قبل أي مشاركة. " +
                                        "أُخفيت الأسرار وقُنّعت العناوين تلقائياً، " +
                                        "ولن يُرسل شيء إلا باختيارك «مشاركة» أو «نسخ».",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                        .copy(alpha = 0.65f)
                                )
                                Spacer(modifier = Modifier.height(Spacing.md))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    border = CardDefaults.outlinedCardBorder(),
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                ) {
                                    SelectionContainer {
                                        Text(
                                            text = report,
                                            fontSize = 13.sp,
                                            lineHeight = 20.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier
                                                .verticalScroll(rememberScrollState())
                                                .padding(14.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = {
                                            try {
                                                val shareIntent =
                                                    Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(
                                                            Intent.EXTRA_SUBJECT,
                                                            "تقرير تشخيص NetCraft"
                                                        )
                                                        putExtra(
                                                            Intent.EXTRA_TEXT,
                                                            report
                                                        )
                                                    }
                                                context.startActivity(
                                                    Intent.createChooser(
                                                        shareIntent,
                                                        "مشاركة تقرير التشخيص"
                                                    )
                                                )
                                            } catch (e: Exception) {
                                                AppFeedback.error(
                                                    "تعذر فتح قائمة المشاركة على هذا الجهاز"
                                                )
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Share,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "مشاركة",
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val clipboard = context.getSystemService(
                                                Context.CLIPBOARD_SERVICE
                                            ) as ClipboardManager
                                            clipboard.setPrimaryClip(
                                                ClipData.newPlainText(
                                                    "تقرير تشخيص NetCraft",
                                                    report
                                                )
                                            )
                                            AppFeedback.success("تم نسخ تقرير التشخيص")
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.ContentCopy,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "نسخ",
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    TextButton(
                                        onClick = { diagnosticReport = null }
                                    ) {
                                        Text(
                                            "إغلاق",
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Clear Log confirmation dialog
            if (showClearConfirm) {
                AlertDialog(
                    onDismissRequest = { showClearConfirm = false },
                    title = {
                        Text(
                            text = "حذف وتفريغ السجل",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    text = {
                        Text(
                            text = "هل أنت متأكد من مسح جميع سجلات العمليات والتحكم من ذاكرة الهاتف تماماً؟ لا يمكن التراجع عن هذا الإجراء.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.clearLogs()
                                showClearConfirm = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = netCraftColors().errorSolid, contentColor = Color.White)
                        ) {
                            Text("نعم، امسح السجل", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showClearConfirm = false }) {
                            Text("تراجع", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                )
            }
            } // RefreshableListContainer
        }
    }
}

/** One row of the router's own log buffer — time, topics and the raw message. */
@Composable
fun RouterLogItemCard(entry: RouterLogEntry) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Radii.md),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(
                        color = when {
                            entry.topics.contains("error", ignoreCase = true) -> MaterialTheme.colorScheme.error
                            entry.topics.contains("warning", ignoreCase = true) -> Brand.warning
                            entry.topics.contains("critical", ignoreCase = true) -> Brand.error
                            else -> MaterialTheme.colorScheme.secondary
                        },
                        shape = CircleShape
                    )
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = entry.topics.ifBlank { "log" },
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = entry.time,
                        style = MaterialTheme.typography.labelSmall,
                        color = netCraftColors().textMuted
                    )
                }
                Spacer(modifier = Modifier.height(Spacing.xs))
                Text(
                    text = entry.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun LogItemCard(log: ActivityLog) {
    val sdf = remember { SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.getDefault()) }
    val dateTimeStr = remember(log.timestamp) { sdf.format(Date(log.timestamp)) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Radii.md),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier.padding(Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(
                        color = when (log.action) {
                            "إضافة مستخدم هوتسبوت", "إضافة بروفايل", "يوزر مانجر" -> MaterialTheme.colorScheme.tertiary
                            "حذف مستخدم هوتسبوت", "قطع اتصال مستخدم هوتسبوت" -> MaterialTheme.colorScheme.error
                            "تسجيل الدخول", "تسجيل الخروج" -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.secondary
                        },
                        shape = CircleShape
                    )
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = log.action,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = dateTimeStr,
                        style = MaterialTheme.typography.labelSmall,
                        color = netCraftColors().textMuted
                    )
                }
                Spacer(modifier = Modifier.height(Spacing.xs))
                Text(
                    text = log.details,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (log.routerHost.isNotBlank()) {
                    Text(
                        text = "عنوان الراوتر: ${log.routerHost}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = Spacing.xs)
                    )
                }
            }
        }
    }
}
