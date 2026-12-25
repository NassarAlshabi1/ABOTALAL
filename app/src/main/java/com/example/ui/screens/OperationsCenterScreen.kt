package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.RouterBackupFile
import com.example.domain.operations.HealthLevel
import com.example.domain.operations.LocalSyncHeadline
import com.example.domain.operations.LocalSyncOverview
import com.example.domain.operations.OperationDisplayState
import com.example.domain.operations.OperationQueue
import com.example.domain.operations.OperationRecord
import com.example.domain.operations.OperationStates
import com.example.domain.operations.SafeFailure
import com.example.domain.operations.SyncBannerLevel
import com.example.domain.operations.SyncBannerPolicy
import com.example.domain.operations.SyncOutcome
import com.example.domain.operations.SyncPlan
import com.example.domain.operations.SyncRetryPolicy
import com.example.domain.operations.SyncScope
import com.example.ui.components.designsystem.AppCard
import com.example.ui.components.designsystem.PrimaryButton
import com.example.ui.components.designsystem.SectionHeader
import com.example.ui.components.designsystem.StatusChip
import com.example.ui.theme.Brand
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.Spacing
import com.example.ui.theme.netCraftColors
import com.example.ui.viewmodel.MikroTikViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Operations center: home-style summary, sequential full/partial sync,
 * read-only router health and confirmed maintenance.
 *
 * Independent screen written for this app over its existing engine. It
 * does not claim cloud sync: router data is read from the connected
 * RouterOS v6 device, local batches are compared read-only, and scheduled
 * background work is local cleanup only (never a silent router login).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperationsCenterScreen(
    viewModel: MikroTikViewModel,
    onBack: () -> Unit = {},
) {
    val colors = netCraftColors()
    val connection by viewModel.currentConnection.collectAsStateWithLifecycle()
    val stats by viewModel.routerStats.collectAsStateWithLifecycle()
    val umUsers by viewModel.userManagerUsers.collectAsStateWithLifecycle()
    val hotspotUsers by viewModel.hotspotUsers.collectAsStateWithLifecycle()
    val umProfiles by viewModel.userManagerProfiles.collectAsStateWithLifecycle()
    val hotspotProfiles by viewModel.hotspotProfiles.collectAsStateWithLifecycle()
    val activeHotspot by viewModel.activeHotspot.collectAsStateWithLifecycle()
    val batches by viewModel.batchHistory.collectAsStateWithLifecycle()
    val distributors by viewModel.distributors.collectAsStateWithLifecycle()
    val distributorEntryCount by viewModel.distributorEntryCount.collectAsStateWithLifecycle()
    val expiredArchive by viewModel.expiredArchiveSummary.collectAsStateWithLifecycle()
    val incompleteJournals by viewModel.incompleteBatchJournals.collectAsStateWithLifecycle()
    val outbox by viewModel.cardOutbox.collectAsStateWithLifecycle()
    val syncState by viewModel.operationsSyncState.collectAsStateWithLifecycle()
    val health by viewModel.routerHealth.collectAsStateWithLifecycle()
    val maintenanceSettings by viewModel.localMaintenanceSettings.collectAsStateWithLifecycle()

    var selectedScope by remember { mutableStateOf(SyncScope.FULL) }
    var healthBusy by remember { mutableStateOf(false) }
    var maintenanceBusy by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var backups by remember { mutableStateOf<List<RouterBackupFile>>(emptyList()) }
    var backupsLoading by remember { mutableStateOf(false) }
    var backupsError by remember { mutableStateOf<String?>(null) }
    var pendingAction by remember { mutableStateOf<PendingMaintenance?>(null) }
    var showSyncDialog by remember { mutableStateOf(false) }
    var showQueueDialog by rememberSaveable { mutableStateOf(false) }
    var queuePage by rememberSaveable { mutableStateOf(0) }
    var cancelTarget by remember { mutableStateOf<OperationRecord?>(null) }
    var cancelBusy by remember { mutableStateOf(false) }
    // One manual follow-up per sync chain; survives rotation so the
    // single retry cannot be re-armed by recreating the screen.
    var syncRetryUsed by rememberSaveable { mutableStateOf(false) }

    // One operation = one row even though it lives in both the outbox and
    // the batch journal; states come only from those existing local records.
    val operationRecords = OperationStates.merge(
        outbox = outbox.map {
            OperationRecord(
                batchId = it.batchId, outboxState = it.state,
                attempts = it.attempts, lastError = it.lastError,
                updatedAtEpochMs = it.updatedAt,
                operationId = it.operationId, createdAtEpochMs = it.createdAt,
            )
        },
        journals = incompleteJournals.map {
            OperationRecord(
                batchId = it.batchId, journalState = it.state,
                updatedAtEpochMs = it.updatedAt,
                createdAtEpochMs = it.createdAt,
            )
        },
    )
    val operationSummary = OperationStates.summarize(operationRecords)
    val syncOverview = LocalSyncOverview.of(operationRecords, distributorEntryCount)
    val queue = OperationQueue.page(operationRecords, queuePage)
    val pendingCount = operationSummary.needsAttention
    val expiredCount = umUsers.count { it.isConfirmedExpired }
    val lastSyncAt = maxOf(syncState.lastSuccessAtEpochMs, viewModel.lastOperationsSyncAt())

    fun reloadBackups() {
        if (backupsLoading) return
        backupsLoading = true
        backupsError = null
        viewModel.fetchRouterBackups(
            onSuccess = { backups = it; backupsLoading = false },
            onError = { backupsError = SafeFailure.messageAr(it); backupsLoading = false },
        )
    }

    LaunchedEffect(connection?.host, connection?.port, connection?.username) {
        // Never show (or act on) the previous router's backup list.
        backups = emptyList()
        backupsError = null
        if (connection != null) reloadBackups()
    }

    LaunchedEffect(syncState.running) {
        if (syncState.running) showSyncDialog = true
    }

    Scaffold(
        containerColor = colors.screenBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "المزامنة والصيانة",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(Spacing.touchTarget)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.cardBg,
                    titleContentColor = colors.textPrimary,
                    navigationIconContentColor = colors.textPrimary,
                ),
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = Spacing.lg),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                top = Spacing.lg, bottom = Spacing.xl,
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            item {
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(Spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(Spacing.md),
                    ) {
                        SectionHeader(
                            title = "لوحة التشغيل",
                            subtitle = connection?.let {
                                "${it.name} • ${it.host}:${it.port}" +
                                    if (it.useSsl) " • API-SSL" else " • API"
                            } ?: "غير متصل",
                            trailing = {
                                StatusChip(
                                    text = if (connection == null) "غير متصل" else "متصل",
                                    containerColor = if (connection == null) {
                                        netCraftColors().errorContainer
                                    } else netCraftColors().successContainer,
                                    contentColor = if (connection == null) {
                                        netCraftColors().onErrorContainer
                                    } else netCraftColors().onSuccessContainer,
                                )
                            },
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            SummaryMetric("كروت UM", umUsers.size, Modifier.weight(1f))
                            SummaryMetric("كروت Hotspot", hotspotUsers.size, Modifier.weight(1f))
                            SummaryMetric(
                                "الباقات",
                                umProfiles.size + hotspotProfiles.size,
                                Modifier.weight(1f),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            SummaryMetric("الدفعات", batches.size, Modifier.weight(1f))
                            SummaryMetric("الموزعون", distributors.size, Modifier.weight(1f))
                            SummaryMetric("جلسات نشطة", activeHotspot.size, Modifier.weight(1f))
                        }
                        if (expiredArchive.count > 0) {
                            Text(
                                "أرشيف الكروت المنتهية المحلي: ${expiredArchive.count} كرت • " +
                                    "قيمتها المسجلة ${expiredArchive.totalValue} (محلي فقط، قبل حذفها من الراوتر)",
                                fontFamily = CairoFontFamily,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary,
                            )
                        }
                        Text(
                            "المعالج ${stats?.cpuUsage?.let { "$it٪" } ?: "غير مقروء"} • " +
                                "آخر مزامنة ناجحة: ${formatOperationsTime(lastSyncAt)}",
                            fontFamily = CairoFontFamily,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                        )
                        if (pendingCount > 0 || expiredCount > 0 || syncState.conflicts.isNotEmpty()) {
                            AlertLine(
                                "$pendingCount عملية تحتاج متابعة • $expiredCount كرت منتهٍ مؤكد • " +
                                    "${syncState.conflicts.size} تعارض للمراجعة",
                            )
                        }
                    }
                }
            }

            item {
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(Spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(Spacing.md),
                    ) {
                        SectionHeader(
                            title = "المزامنة مع الراوتر",
                            subtitle = "قراءة متسلسلة بجلسة واحدة خفيفة على راوتر ضعيف، " +
                                "دون مزامنة سحابية ودون إعادة كتابة الدفعات المحلية",
                        )
                        SyncStatusBanner(
                            banner = SyncBannerPolicy.banner(
                                connected = connection != null,
                                outcome = syncState.outcome,
                                currentSection = syncState.currentSection,
                                completedSections = syncState.completedSections,
                                totalSections = syncState.totalSections,
                                conflicts = syncState.conflicts.size,
                                pendingOperations = pendingCount,
                                lastSuccessAtEpochMs = lastSyncAt,
                                nowEpochMs = System.currentTimeMillis(),
                            ),
                            running = syncState.running,
                            lastSyncText = formatOperationsTime(lastSyncAt),
                            overview = syncOverview,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                        ) {
                            SyncScope.entries.take(3).forEach { scope ->
                                FilterChip(
                                    selected = selectedScope == scope,
                                    onClick = { if (!syncState.running) selectedScope = scope },
                                    label = { Text(scope.labelAr, fontFamily = CairoFontFamily) },
                                    modifier = Modifier.heightIn(min = Spacing.touchTarget),
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                        ) {
                            SyncScope.entries.drop(3).forEach { scope ->
                                FilterChip(
                                    selected = selectedScope == scope,
                                    onClick = { if (!syncState.running) selectedScope = scope },
                                    label = { Text(scope.labelAr, fontFamily = CairoFontFamily) },
                                    modifier = Modifier.heightIn(min = Spacing.touchTarget),
                                )
                            }
                        }
                        if (syncState.running) {
                            LinearProgressIndicator(
                                progress = { syncState.progress },
                                modifier = Modifier.fillMaxWidth(),
                                color = netCraftColors().primary,
                            )
                            Text(
                                syncState.currentSection?.let { "جارٍ قراءة ${it.labelAr}…" }
                                    ?: syncState.messageAr,
                                fontFamily = CairoFontFamily,
                                color = colors.textSecondary,
                            )
                            OutlinedButton(
                                onClick = { viewModel.cancelOperationsSync() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = Spacing.touchTarget),
                            ) {
                                Text("إلغاء بعد انتهاء القراءة الحالية", fontFamily = CairoFontFamily)
                            }
                        } else {
                            PrimaryButton(
                                text = "بدء ${selectedScope.labelAr}",
                                onClick = {
                                    // A deliberate fresh start begins a new
                                    // chain with its own single follow-up.
                                    syncRetryUsed = false
                                    viewModel.syncOperations(selectedScope) { final ->
                                        message = final.messageAr
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                // One router job at a time on a weak box:
                                // no sync while maintenance/health is busy.
                                enabled = connection != null &&
                                    maintenanceBusy == null && !healthBusy,
                            )
                        }
                        if (syncState.outcome != SyncOutcome.IDLE) {
                            Text(
                                "النتيجة: ${syncState.outcome.labelAr} • " +
                                    "${syncState.completedSections}/${syncState.totalSections} أقسام",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = when (syncState.outcome) {
                                    SyncOutcome.SUCCESS -> colors.success
                                    SyncOutcome.PARTIAL, SyncOutcome.CANCELLED -> colors.warning
                                    SyncOutcome.FAILED -> colors.error
                                    else -> colors.textPrimary
                                },
                            )
                            if (syncState.messageAr.isNotBlank()) {
                                Text(
                                    syncState.messageAr,
                                    fontFamily = CairoFontFamily,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                        if (syncState.outcome != SyncOutcome.IDLE) {
                            OutlinedButton(
                                onClick = { showSyncDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = Spacing.touchTarget),
                            ) {
                                Text(
                                    if (syncState.running) "عرض تقدم المزامنة"
                                    else "عرض تفاصيل آخر مزامنة",
                                    fontFamily = CairoFontFamily,
                                )
                            }
                        }
                        syncState.results.forEach { result ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                            ) {
                                Icon(
                                    if (result.success) Icons.Filled.CheckCircle else Icons.Filled.Error,
                                    contentDescription = null,
                                    tint = if (result.success) colors.success else colors.error,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    result.section.labelAr,
                                    fontFamily = CairoFontFamily,
                                    modifier = Modifier.weight(1f),
                                    color = colors.textPrimary,
                                )
                                Text(
                                    if (result.success) "${result.count} عنصراً"
                                    else SafeFailure.classify(result.message).labelAr,
                                    fontFamily = CairoFontFamily,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                        if (syncState.conflicts.isNotEmpty()) {
                            HorizontalDivider(color = colors.divider)
                            Text(
                                "تعارضات تحتاج مراجعتك، ولم تُغيّر المزامنة أي طرف:",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = colors.warning,
                            )
                        }
                    }
                }
            }

            items(syncState.conflicts.take(50), key = { "${it.batchId}:${it.username}:${it.type}" }) { conflict ->
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(Spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        Icon(
                            Icons.Filled.Warning,
                            contentDescription = null,
                            tint = colors.warning,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${conflict.username} • ${conflict.type.labelAr}",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                            )
                            Text(
                                conflict.detailAr,
                                fontFamily = CairoFontFamily,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            }
            if (syncState.conflicts.size > 50) {
                item {
                    Text(
                        "وتوجد ${syncState.conflicts.size - 50} تعارضات إضافية في نتيجة المزامنة.",
                        fontFamily = CairoFontFamily,
                        color = colors.textSecondary,
                    )
                }
            }


            item {
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(Spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(Spacing.md),
                    ) {
                        SectionHeader(
                            title = "حالات العمليات المحلية",
                            subtitle = "من سجلات الدفعات المعلقة الموجودة على الهاتف فقط؛ " +
                                "لا تُخترع حالة من الخادم ولا تُعرض رسائل خطأ خام",
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            SummaryMetric("معلقة", operationSummary.pending, Modifier.weight(1f))
                            SummaryMetric("جارية/غير مكتملة", operationSummary.running, Modifier.weight(1f))
                            SummaryMetric("فاشلة/مراجعة", operationSummary.failed, Modifier.weight(1f))
                            SummaryMetric("منجزة", operationSummary.done, Modifier.weight(1f))
                        }
                        if (operationSummary.cancelled > 0) {
                            Text(
                                "ملغاة: ${operationSummary.cancelled} عملية (يبقى سجلها للاستئناف اليدوي)",
                                fontFamily = CairoFontFamily,
                                color = colors.textSecondary,
                            )
                        }
                        if (operationRecords.isEmpty()) {
                            Text(
                                "لا عمليات كروت محلية مسجلة حالياً.",
                                fontFamily = CairoFontFamily,
                                color = colors.textSecondary,
                            )
                        }
                        OutlinedButton(
                            onClick = { queuePage = 0; showQueueDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = Spacing.touchTarget),
                        ) {
                            Text(
                                "طابور العمليات المعلقة (${queue.total})",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            items(
                operationRecords.take(20),
                key = { "op:${it.batchId}" },
            ) { record ->
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(Spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        Icon(
                            when (record.displayState) {
                                OperationDisplayState.DONE -> Icons.Filled.CheckCircle
                                OperationDisplayState.FAILED -> Icons.Filled.Error
                                OperationDisplayState.RUNNING -> Icons.Filled.Sync
                                else -> Icons.Filled.History
                            },
                            contentDescription = null,
                            tint = when (record.displayState) {
                                OperationDisplayState.DONE -> colors.success
                                OperationDisplayState.FAILED -> colors.error
                                OperationDisplayState.RUNNING -> Brand.primary
                                else -> colors.warning
                            },
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "دفعة ${record.batchId.take(8)} • ${record.displayState.labelAr}",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                            )
                            Text(
                                "محاولات: ${record.attempts} • آخر تحديث: " +
                                    formatOperationsTime(record.updatedAtEpochMs),
                                fontFamily = CairoFontFamily,
                                color = colors.textSecondary,
                            )
                            record.safeFailureAr?.let { reason ->
                                Text(
                                    reason,
                                    fontFamily = CairoFontFamily,
                                    color = colors.error,
                                )
                            }
                        }
                        StatusChip(
                            text = record.displayState.labelAr,
                            containerColor = when (record.displayState) {
                                OperationDisplayState.DONE -> netCraftColors().successContainer
                                OperationDisplayState.FAILED -> netCraftColors().errorContainer
                                else -> netCraftColors().warningContainer
                            },
                            contentColor = when (record.displayState) {
                                OperationDisplayState.DONE -> netCraftColors().onSuccessContainer
                                OperationDisplayState.FAILED -> netCraftColors().onErrorContainer
                                else -> netCraftColors().onWarningContainer
                            },
                        )
                    }
                }
            }
            if (operationRecords.size > 20) {
                item {
                    Text(
                        "وتوجد ${operationRecords.size - 20} عملية إضافية في السجلات المحلية.",
                        fontFamily = CairoFontFamily,
                        color = colors.textSecondary,
                    )
                }
            }

            item {
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(Spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(Spacing.md),
                    ) {
                        SectionHeader(
                            title = "فحص صحة الراوتر",
                            subtitle = "معالج وذاكرة وتخزين وجدول اتصالات وحرارة إن توفرت، قراءة فقط",
                            trailing = {
                                health?.let {
                                    StatusChip(
                                        text = it.health.level.labelAr,
                                        containerColor = when (it.health.level) {
                                            HealthLevel.GOOD -> netCraftColors().successContainer
                                            HealthLevel.CRITICAL -> netCraftColors().errorContainer
                                            else -> netCraftColors().warningContainer
                                        },
                                        contentColor = when (it.health.level) {
                                            HealthLevel.GOOD -> netCraftColors().onSuccessContainer
                                            HealthLevel.CRITICAL -> netCraftColors().onErrorContainer
                                            else -> netCraftColors().onWarningContainer
                                        },
                                    )
                                }
                            },
                        )
                        PrimaryButton(
                            text = if (healthBusy) "جارٍ الفحص…" else "فحص الصحة الآن",
                            onClick = {
                                if (!healthBusy) {
                                    healthBusy = true
                                    viewModel.fetchRouterHealth(
                                        onSuccess = { healthBusy = false },
                                        onError = { healthBusy = false; message = SafeFailure.messageAr(it) },
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = connection != null && !healthBusy && maintenanceBusy == null && !syncState.running,
                        )
                        health?.let { snapshot ->
                            Text(
                                "${snapshot.boardName} • RouterOS ${snapshot.version} • " +
                                    "تشغيل ${snapshot.uptime} • فُحص ${formatOperationsTime(snapshot.checkedAtEpochMs)}",
                                fontFamily = CairoFontFamily,
                                color = colors.textSecondary,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                SummaryMetric(
                                    "المعالج",
                                    snapshot.input.cpuPercent?.let { "$it٪" } ?: "—",
                                    Modifier.weight(1f),
                                )
                                SummaryMetric(
                                    "الذاكرة",
                                    snapshot.input.memoryUsedPercent?.let { "$it٪" } ?: "—",
                                    Modifier.weight(1f),
                                )
                                SummaryMetric(
                                    "التخزين",
                                    snapshot.input.storageUsedPercent?.let { "$it٪" } ?: "—",
                                    Modifier.weight(1f),
                                )
                                SummaryMetric(
                                    "الاتصالات",
                                    snapshot.input.connectionTablePercent?.let { "$it٪" } ?: "—",
                                    Modifier.weight(1f),
                                )
                            }
                            snapshot.health.findingsAr.forEach { finding ->
                                Text(
                                    "• $finding",
                                    fontFamily = CairoFontFamily,
                                    color = colors.textPrimary,
                                )
                            }
                        }
                    }
                }
            }

            item {
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(Spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(Spacing.md),
                    ) {
                        SectionHeader(
                            title = "الصيانة والنسخ الاحتياطي",
                            subtitle = "كل إجراء مدمر يحتاج تأكيداً صريحاً، ولا تُحذف إلا الكروت المنتهية المؤكدة",
                        )
                        MaintenanceButton(
                            icon = Icons.Filled.Backup,
                            title = "إنشاء نسخة إعدادات الراوتر",
                            busy = maintenanceBusy == "router-backup",
                            enabled = maintenanceBusy == null && !healthBusy && connection != null && !syncState.running,
                        ) {
                            maintenanceBusy = "router-backup"
                            viewModel.createRouterBackup(
                                onSuccess = {
                                    maintenanceBusy = null
                                    message = "أُنشئت النسخة الاحتياطية وحُفظت على الراوتر: ${SafeFailure.safeBackupName(it)}"
                                    reloadBackups()
                                },
                                onError = { maintenanceBusy = null; message = SafeFailure.messageAr(it) },
                            )
                        }
                        MaintenanceButton(
                            icon = Icons.Filled.Backup,
                            title = "نسخ قاعدة User Manager على الراوتر",
                            busy = maintenanceBusy == "um-backup",
                            enabled = maintenanceBusy == null && !healthBusy && connection != null && !syncState.running,
                        ) {
                            maintenanceBusy = "um-backup"
                            viewModel.backupUserManagerDatabase(
                                onSuccess = {
                                    maintenanceBusy = null
                                    message = "أُنشئت نسخة User Manager وحُفظت على الراوتر: ${SafeFailure.safeBackupName(it)}"
                                },
                                onError = { maintenanceBusy = null; message = SafeFailure.messageAr(it) },
                            )
                        }
                        MaintenanceButton(
                            icon = Icons.Filled.CleaningServices,
                            title = "حذف الكروت المنتهية المؤكدة ($expiredCount)",
                            busy = maintenanceBusy == "expired",
                            enabled = maintenanceBusy == null && !healthBusy && connection != null && expiredCount > 0 && !syncState.running,
                        ) {
                            pendingAction = PendingMaintenance.Expired(expiredCount)
                        }
                        MaintenanceButton(
                            icon = Icons.Filled.Group,
                            title = "إغلاق كل جلسات User Manager وحذف سجلات الاستخدام",
                            busy = maintenanceBusy == "sessions",
                            enabled = maintenanceBusy == null && !healthBusy && connection != null && !syncState.running,
                        ) {
                            pendingAction = PendingMaintenance.StaleSessions
                        }
                        MaintenanceButton(
                            icon = Icons.Filled.History,
                            title = "تنظيف السجلات والملفات المؤقتة محلياً",
                            busy = maintenanceBusy == "local",
                            enabled = maintenanceBusy == null,
                        ) {
                            pendingAction = PendingMaintenance.LocalCleanup
                        }

                        Text(
                            "حذف بنطاق تاريخ غير مفعّل: RouterOS v6 لا يمنح التطبيق تاريخ انتهاء " +
                                "موثقاً لكل كرت، فلا يُحذف إلا المنتهي المؤكد من الراوتر بعد مزامنة حديثة. " +
                                "تفعيل النطاق يحتاج تحققاً على راوتر حقيقي وقراراً منفصلاً.",
                            fontFamily = CairoFontFamily,
                            color = colors.textSecondary,
                        )

                        HorizontalDivider(color = colors.divider)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "صيانة محلية مجدولة",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                )
                                Text(
                                    "تنظيف محلي فقط في الخلفية؛ لا دخول صامتاً إلى الراوتر ولا حذف لعمليات معلقة. " +
                                        "آخر تشغيل: ${formatOperationsTime(maintenanceSettings.lastRunAtEpochMs)}",
                                    fontFamily = CairoFontFamily,
                                    color = colors.textSecondary,
                                )
                            }
                            Switch(
                                checked = maintenanceSettings.enabled,
                                onCheckedChange = { enabled ->
                                    viewModel.setLocalMaintenanceSchedule(
                                        enabled, maintenanceSettings.intervalDays,
                                    )
                                },
                                modifier = Modifier.heightIn(min = Spacing.touchTarget),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            listOf(1, 7, 14, 30).forEach { days ->
                                FilterChip(
                                    selected = maintenanceSettings.intervalDays == days,
                                    onClick = {
                                        viewModel.setLocalMaintenanceSchedule(
                                            maintenanceSettings.enabled, days,
                                        )
                                    },
                                    label = {
                                        Text(
                                            if (days == 1) "يومياً" else "كل $days يوماً",
                                            fontFamily = CairoFontFamily,
                                        )
                                    },
                                    modifier = Modifier.heightIn(min = Spacing.touchTarget),
                                )
                            }
                        }

                        HorizontalDivider(color = colors.divider)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                "نسخ الإعدادات على الراوتر",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                            )
                            TextButton(
                                onClick = { reloadBackups() },
                                enabled = !backupsLoading && connection != null,
                                modifier = Modifier.heightIn(min = Spacing.touchTarget),
                            ) {
                                Text("تحديث القائمة", fontFamily = CairoFontFamily)
                            }
                        }
                        when {
                            backupsLoading -> Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp))
                                Text("جارٍ قراءة النسخ…", fontFamily = CairoFontFamily)
                            }
                            backupsError != null -> Text(
                                backupsError.orEmpty(),
                                fontFamily = CairoFontFamily,
                                color = colors.error,
                            )
                            backups.isEmpty() -> Text(
                                if (connection == null) {
                                    "اتصل بالراوتر أولاً لقراءة نسخ الإعدادات المحفوظة عليه."
                                } else {
                                    "لا نسخة إعدادات محفوظة على الراوتر حالياً."
                                },
                                fontFamily = CairoFontFamily,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            }

            items(backups, key = { it.name }) { backup ->
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(Spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        Icon(Icons.Filled.Backup, contentDescription = null, tint = netCraftColors().primary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                backup.name,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                            )
                            Text(
                                "${formatBackupFileSize(backup.sizeBytes)} • ${backup.time}",
                                fontFamily = CairoFontFamily,
                                color = colors.textSecondary,
                            )
                        }
                        IconButton(
                            onClick = { pendingAction = PendingMaintenance.Restore(backup.name) },
                            enabled = maintenanceBusy == null && !healthBusy && connection != null && !backupsLoading,
                            modifier = Modifier.size(Spacing.touchTarget),
                        ) {
                            Icon(Icons.Filled.Restore, contentDescription = "استعادة ${backup.name}")
                        }
                        IconButton(
                            onClick = { pendingAction = PendingMaintenance.DeleteBackup(backup.name) },
                            enabled = maintenanceBusy == null && !healthBusy && connection != null && !backupsLoading,
                            modifier = Modifier.size(Spacing.touchTarget),
                        ) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "حذف ${backup.name}",
                                tint = colors.error,
                            )
                        }
                    }
                }
            }
        }
    }


    if (showSyncDialog && syncState.scope != null) {
        val plannedSections = SyncPlan.sections(syncState.scope!!)
        AlertDialog(
            // Hiding the dialog never cancels the sync; cancelling is the
            // explicit button below (cooperative, after the current read).
            onDismissRequest = { showSyncDialog = false },
            icon = {
                if (syncState.running) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                } else {
                    Icon(
                        when (syncState.outcome) {
                            SyncOutcome.SUCCESS -> Icons.Filled.CheckCircle
                            SyncOutcome.FAILED -> Icons.Filled.Error
                            else -> Icons.Filled.Warning
                        },
                        contentDescription = null,
                        tint = when (syncState.outcome) {
                            SyncOutcome.SUCCESS -> colors.success
                            SyncOutcome.FAILED -> colors.error
                            else -> colors.warning
                        },
                    )
                }
            },
            title = {
                Text(
                    if (syncState.running) "تقدم ${syncState.scope!!.labelAr}"
                    else "نتيجة ${syncState.scope!!.labelAr}: ${syncState.outcome.labelAr}",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    if (syncState.running) {
                        LinearProgressIndicator(
                            progress = { syncState.progress },
                            modifier = Modifier.fillMaxWidth(),
                            color = netCraftColors().primary,
                        )
                    }
                    Text(
                        "اكتمل ${syncState.completedSections} من ${syncState.totalSections} مراحل" +
                            " (${(syncState.progress * 100).toInt()}٪)" +
                            if (syncState.failedSections > 0) {
                                " • فشل ${syncState.failedSections}"
                            } else {
                                ""
                            } +
                            if (syncState.running) {
                                val remaining = (syncState.totalSections -
                                    syncState.results.size).coerceAtLeast(0)
                                " • متبقٍ $remaining"
                            } else {
                                ""
                            } +
                            if (syncState.conflicts.isNotEmpty()) {
                                " • ${syncState.conflicts.size} تعارض للمراجعة"
                            } else {
                                ""
                            },
                        fontFamily = CairoFontFamily,
                        color = colors.textSecondary,
                    )
                    plannedSections.forEachIndexed { index, section ->
                        val result = syncState.results.firstOrNull { it.section == section }
                        val isCurrent = syncState.running && syncState.currentSection == section
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                        ) {
                            when {
                                result?.success == true -> Icon(
                                    Icons.Filled.CheckCircle, contentDescription = null,
                                    tint = colors.success, modifier = Modifier.size(20.dp),
                                )
                                result != null -> Icon(
                                    Icons.Filled.Error, contentDescription = null,
                                    tint = colors.error, modifier = Modifier.size(20.dp),
                                )
                                isCurrent -> CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp), strokeWidth = 2.dp,
                                )
                                else -> Icon(
                                    Icons.Filled.History, contentDescription = null,
                                    tint = colors.textSecondary, modifier = Modifier.size(20.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "المرحلة ${index + 1} من ${plannedSections.size}: " +
                                        section.labelAr,
                                    fontFamily = CairoFontFamily,
                                    color = colors.textPrimary,
                                )
                                Text(
                                    when {
                                        result?.success == true -> "اكتمل: ${result.count} عنصراً"
                                        result != null -> SafeFailure.messageAr(result.message)
                                        isCurrent -> "جارٍ القراءة الآن بجلسة واحدة…"
                                        syncState.running -> "بانتظار دوره بالتسلسل"
                                        else -> "لم يُقرأ في هذه المحاولة"
                                    },
                                    fontFamily = CairoFontFamily,
                                    color = if (result != null && !result.success) {
                                        colors.error
                                    } else {
                                        colors.textSecondary
                                    },
                                )
                            }
                        }
                    }
                    if (!syncState.running && syncState.messageAr.isNotBlank()) {
                        Text(
                            syncState.messageAr,
                            fontFamily = CairoFontFamily,
                            color = colors.textSecondary,
                        )
                    }
                    if (SyncRetryPolicy.canRetryOnce(
                            outcome = syncState.outcome,
                            running = syncState.running,
                            connected = connection != null,
                            alreadyRetried = syncRetryUsed,
                        )
                    ) {
                        OutlinedButton(
                            onClick = {
                                // Exactly one follow-up for this chain;
                                // the flag is set before starting so a
                                // second tap or rotation cannot re-arm it.
                                syncRetryUsed = true
                                viewModel.syncOperations(syncState.scope!!) { final ->
                                    message = final.messageAr
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = Spacing.touchTarget),
                        ) {
                            Text(
                                "متابعة المزامنة مرة واحدة",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            "محاولة متابعة واحدة فقط لهذه السلسلة؛ إن لم تكتمل فراجع " +
                                "الاتصال وصحة الراوتر قبل مزامنة جديدة.",
                            fontFamily = CairoFontFamily,
                            color = colors.textSecondary,
                        )
                    } else if (!syncState.running && syncRetryUsed &&
                        syncState.outcome != SyncOutcome.SUCCESS &&
                        syncState.outcome != SyncOutcome.IDLE
                    ) {
                        Text(
                            "استُخدمت متابعة هذه السلسلة؛ ابدأ مزامنة جديدة يدوياً " +
                                "بعد فحص الاتصال إن لزم.",
                            fontFamily = CairoFontFamily,
                            color = colors.textSecondary,
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showSyncDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.primary, contentColor = Color.White),
                    modifier = Modifier.heightIn(min = Spacing.touchTarget),
                ) {
                    Text(
                        if (syncState.running) "إخفاء ومتابعة بالخلفية" else "إغلاق",
                        fontFamily = CairoFontFamily,
                    )
                }
            },
            dismissButton = {
                if (syncState.running) {
                    TextButton(
                        onClick = { viewModel.cancelOperationsSync() },
                        modifier = Modifier.heightIn(min = Spacing.touchTarget),
                    ) {
                        Text("إلغاء المزامنة", fontFamily = CairoFontFamily)
                    }
                }
            },
        )
    }

    if (showQueueDialog) {
        AlertDialog(
            onDismissRequest = { if (!cancelBusy) showQueueDialog = false },
            icon = {
                Icon(Icons.Filled.History, contentDescription = null, tint = netCraftColors().primary)
            },
            title = {
                Text(
                    "طابور العمليات المعلقة",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Text(
                        "عمليات محلية لم تُؤكَّد اكتمالها على الراوتر بعد، الأقدم أولاً. " +
                            "لا مزامنة سحابية هنا؛ الإكمال يكون بالاتصال بالراوتر نفسه.",
                        fontFamily = CairoFontFamily,
                        color = colors.textSecondary,
                    )
                    if (queue.rows.isEmpty()) {
                        Text(
                            "الطابور فارغ؛ لا عمليات معلقة أو فاشلة حالياً.",
                            fontFamily = CairoFontFamily,
                            color = colors.textPrimary,
                        )
                    } else {
                        Text(
                            "عرض ${queue.firstPosition}–${queue.lastPosition} من " +
                                "${queue.total} • صفحة ${queue.pageIndex + 1} من ${queue.pageCount}",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                        )
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 420.dp),
                            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                        ) {
                            items(queue.rows, key = { "queue:${it.batchId}" }) { record ->
                                val position = queue.firstPosition +
                                    queue.rows.indexOf(record)
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement =
                                            Arrangement.spacedBy(Spacing.sm),
                                    ) {
                                        Text(
                                            "$position. دفعة ${record.batchId.take(8)}",
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.textPrimary,
                                            modifier = Modifier.weight(1f),
                                        )
                                        StatusChip(
                                            text = record.displayState.labelAr,
                                            containerColor = when (record.displayState) {
                                                OperationDisplayState.FAILED ->
                                                    netCraftColors().errorContainer
                                                else -> netCraftColors().warningContainer
                                            },
                                            contentColor = when (record.displayState) {
                                                OperationDisplayState.FAILED ->
                                                    netCraftColors().onErrorContainer
                                                else -> netCraftColors().onWarningContainer
                                            },
                                        )
                                    }
                                    Text(
                                        "محاولات: ${record.attempts} • آخر تحديث: " +
                                            formatOperationsTime(record.updatedAtEpochMs),
                                        fontFamily = CairoFontFamily,
                                        color = colors.textSecondary,
                                    )
                                    record.safeFailureAr?.let { reason ->
                                        Text(
                                            reason,
                                            fontFamily = CairoFontFamily,
                                            color = colors.error,
                                        )
                                    }
                                    if (OperationQueue.canCancel(record)) {
                                        TextButton(
                                            onClick = { cancelTarget = record },
                                            enabled = !cancelBusy,
                                            modifier = Modifier
                                                .heightIn(min = Spacing.touchTarget),
                                        ) {
                                            Text(
                                                "إلغاء هذه الحركة غير المؤكدة",
                                                fontFamily = CairoFontFamily,
                                                color = colors.error,
                                            )
                                        }
                                    } else if (record.displayState ==
                                        OperationDisplayState.RUNNING
                                    ) {
                                        Text(
                                            "سجل مقطوع بلا عملية انتظار؛ يُستأنف أو " +
                                                "يُسوّى يدوياً ولا يُلغى من هنا حتى لا " +
                                                "تضيع كروت قد تكون على الراوتر.",
                                            fontFamily = CairoFontFamily,
                                            color = colors.textSecondary,
                                        )
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextButton(
                                onClick = { queuePage = queue.pageIndex - 1 },
                                enabled = queue.pageIndex > 0 && !cancelBusy,
                                modifier = Modifier.heightIn(min = Spacing.touchTarget),
                            ) { Text("السابق", fontFamily = CairoFontFamily) }
                            Text(
                                "${queue.pageIndex + 1} / ${queue.pageCount}",
                                fontFamily = CairoFontFamily,
                                color = colors.textSecondary,
                            )
                            TextButton(
                                onClick = { queuePage = queue.pageIndex + 1 },
                                enabled = queue.pageIndex < queue.pageCount - 1 &&
                                    !cancelBusy,
                                modifier = Modifier.heightIn(min = Spacing.touchTarget),
                            ) { Text("التالي", fontFamily = CairoFontFamily) }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showQueueDialog = false },
                    enabled = !cancelBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.primary, contentColor = Color.White),
                    modifier = Modifier.heightIn(min = Spacing.touchTarget),
                ) {
                    Text("إغلاق", fontFamily = CairoFontFamily)
                }
            },
        )
    }

    cancelTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { if (!cancelBusy) cancelTarget = null },
            icon = {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = netCraftColors().warning)
            },
            title = {
                Text(
                    "إلغاء حركة غير مؤكدة",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    "سيتوقف الاستئناف التلقائي لدفعة ${target.batchId.take(8)} " +
                        "وإيقاظها في الخلفية. سجل الدفعة يبقى محفوظاً للاستئناف " +
                        "أو التسوية اليدوية، وأي كروت أُنشئت فعلاً على الراوتر " +
                        "لن تُحذف بهذا الإلغاء. هل أنت متأكد؟",
                    fontFamily = CairoFontFamily,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val operationId = target.operationId
                        if (operationId == null) {
                            cancelTarget = null
                            message = "هذه العملية لا تقبل الإلغاء من الطابور."
                        } else {
                            cancelBusy = true
                            viewModel.cancelPendingOperation(operationId) { error ->
                                cancelBusy = false
                                cancelTarget = null
                                message = error
                                    ?: "أُلغيت الحركة غير المؤكدة وتوقف استئنافها " +
                                    "التلقائي؛ سجل الدفعة محفوظ."
                            }
                        }
                    },
                    enabled = !cancelBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.error, contentColor = Color.White),
                    modifier = Modifier.heightIn(min = Spacing.touchTarget),
                ) {
                    Text(
                        if (cancelBusy) "جارٍ الإلغاء…" else "نعم، ألغِ الحركة",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { cancelTarget = null },
                    enabled = !cancelBusy,
                    modifier = Modifier.heightIn(min = Spacing.touchTarget),
                ) {
                    Text("تراجع", fontFamily = CairoFontFamily)
                }
            },
        )
    }

    pendingAction?.let { action ->
        AlertDialog(
            onDismissRequest = { if (maintenanceBusy == null) pendingAction = null },
            icon = {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = netCraftColors().warning)
            },
            title = {
                Text(action.titleAr, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
            },
            text = { Text(action.bodyAr, fontFamily = CairoFontFamily) },
            confirmButton = {
                Button(
                    onClick = {
                        val confirmed = action
                        pendingAction = null
                        when (confirmed) {
                            is PendingMaintenance.Expired -> {
                                maintenanceBusy = "expired"
                                viewModel.cleanExpiredUserManagerUsers(
                                    onSuccess = {
                                        maintenanceBusy = null
                                        message = "حُذف $it كرت منتهٍ مؤكد. لم تُحذف كروت معطلة يدوياً."
                                    },
                                    onError = { raw ->
                                        maintenanceBusy = null
                                        val partial = SafeFailure.partialCountHint(raw)
                                        message = (partial?.let {
                                            "حُذف ${it.first} من ${it.second} كرت منتهٍ مؤكد قبل التوقف. "
                                        } ?: "") + SafeFailure.messageAr(raw)
                                    },
                                )
                            }
                            PendingMaintenance.StaleSessions -> {
                                maintenanceBusy = "sessions"
                                viewModel.cleanStaleUserManagerSessions(
                                    onSuccess = {
                                        maintenanceBusy = null
                                        message = "أُغلقت $it جلسة وحُذفت سجلات الاستخدام"
                                    },
                                    onError = { maintenanceBusy = null; message = SafeFailure.messageAr(it) },
                                )
                            }
                            PendingMaintenance.LocalCleanup -> {
                                maintenanceBusy = "local"
                                viewModel.runLocalMaintenanceNow {
                                    maintenanceBusy = null
                                    message = it.ifBlank { "اكتمل التنظيف المحلي." }
                                }
                            }
                            is PendingMaintenance.Restore -> {
                                maintenanceBusy = "restore"
                                viewModel.restoreRouterBackup(
                                    confirmed.fileName,
                                    onSuccess = { maintenanceBusy = null; message = "بدأت استعادة النسخة؛ سيعيد الراوتر تشغيل نفسه وينقطع الاتصال مؤقتاً." },
                                    onError = { maintenanceBusy = null; message = SafeFailure.messageAr(it) },
                                )
                            }
                            is PendingMaintenance.DeleteBackup -> {
                                maintenanceBusy = "delete-backup"
                                viewModel.deleteRouterBackup(
                                    confirmed.fileName,
                                    onSuccess = {
                                        maintenanceBusy = null
                                        message = "حُذفت النسخة الاحتياطية ${confirmed.fileName}"
                                        reloadBackups()
                                    },
                                    onError = { maintenanceBusy = null; message = SafeFailure.messageAr(it) },
                                )
                            }
                        }
                    },
                    enabled = maintenanceBusy == null,
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.error, contentColor = Color.White),
                    modifier = Modifier.heightIn(min = Spacing.touchTarget),
                ) {
                    Text("نعم، نفّذ", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingAction = null },
                    enabled = maintenanceBusy == null,
                    modifier = Modifier.heightIn(min = Spacing.touchTarget),
                ) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            },
        )
    }

    message?.let { text ->
        AlertDialog(
            onDismissRequest = { message = null },
            title = {
                Text("نتيجة العملية", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
            },
            text = { Text(text, fontFamily = CairoFontFamily) },
            confirmButton = {
                Button(
                    onClick = { message = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.primary, contentColor = Color.White),
                    modifier = Modifier.heightIn(min = Spacing.touchTarget),
                ) {
                    Text("حسناً", fontFamily = CairoFontFamily)
                }
            },
        )
    }
}

private sealed interface PendingMaintenance {
    val titleAr: String
    val bodyAr: String

    data class Expired(val count: Int) : PendingMaintenance {
        override val titleAr = "حذف الكروت المنتهية المؤكدة"
        override val bodyAr =
            "سيُحذف $count كرت أكّد RouterOS انتهاء باقته بعد استخدامه، كما ظهر في آخر مزامنة. " +
                "الكروت المعطلة يدوياً لا تُحذف بهذا الإجراء، ولا حذف بنطاق تاريخ بلا تاريخ انتهاء موثق. " +
                "إن شككت في حداثة البيانات فألغِ وزامن أولاً. هل أنت متأكد؟"
    }

    data object StaleSessions : PendingMaintenance {
        override val titleAr = "إغلاق كل الجلسات وحذف سجلات الاستخدام"
        override val bodyAr =
            "سيُغلق التطبيق كل جلسات User Manager الحالية — بما فيها مستخدمون " +
                "متصلون الآن — ثم يحذف كل سجلات الاستخدام. الكروت نفسها لا تُحذف، " +
                "لكن سجل الاستخدام لا يمكن استرجاعه. هل أنت متأكد؟"
    }

    data object LocalCleanup : PendingMaintenance {
        override val titleAr = "تنظيف محلي"
        override val bodyAr =
            "ستُحذف سجلات النشاط القديمة وسجلات العمليات المنتهية وملفات " +
                "التصدير والمعاينة المؤقتة على الهاتف. العمليات المعلقة لا تُمس."
    }

    data class Restore(val fileName: String) : PendingMaintenance {
        override val titleAr = "استعادة نسخة الإعدادات"
        override val bodyAr =
            "استعادة $fileName ستستبدل إعدادات الراوتر الحالية وسيعيد الراوتر " +
                "تشغيل نفسه فوراً وينقطع المستخدمون. هل أنت متأكد؟"
    }

    data class DeleteBackup(val fileName: String) : PendingMaintenance {
        override val titleAr = "حذف نسخة احتياطية"
        override val bodyAr = "سيُحذف $fileName نهائياً من الراوتر ولا يمكن التراجع."
    }
}

@Composable
private fun SummaryMetric(label: String, value: Any, modifier: Modifier = Modifier) {
    val colors = netCraftColors()
    AppCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            Text(
                value.toString(),
                fontFamily = CairoFontFamily,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = colors.textPrimary,
            )
            Text(
                label,
                fontFamily = CairoFontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
        }
    }
}

@Composable
private fun AlertLine(text: String) {
    val colors = netCraftColors()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        Icon(Icons.Filled.Warning, contentDescription = null, tint = colors.warning)
        Text(text, fontFamily = CairoFontFamily, color = colors.textPrimary)
    }
}

@Composable
private fun MaintenanceButton(
    icon: ImageVector,
    title: String,
    busy: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled && !busy,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Spacing.touchTarget),
    ) {
        if (busy) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        } else {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(Spacing.sm))
        Text(title, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
    }
}

private fun formatOperationsTime(epochMs: Long): String =
    if (epochMs <= 0L) "لا يوجد"
    else SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(epochMs))

@Composable
private fun SyncStatusBanner(
    banner: com.example.domain.operations.SyncBanner,
    running: Boolean,
    lastSyncText: String,
    overview: LocalSyncOverview,
) {
    val colors = netCraftColors()
    val (container, content) = when (banner.level) {
        SyncBannerLevel.OK -> netCraftColors().successContainer to netCraftColors().onSuccessContainer
        SyncBannerLevel.ERROR, SyncBannerLevel.OFFLINE ->
            netCraftColors().errorContainer to netCraftColors().onErrorContainer
        SyncBannerLevel.WARNING -> netCraftColors().warningContainer to netCraftColors().onWarningContainer
        SyncBannerLevel.RUNNING, SyncBannerLevel.IDLE ->
            netCraftColors().infoContainer to netCraftColors().onInfoContainer
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .background(container)
            .padding(Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        if (running) {
            PulsingDot(color = content)
        } else {
            Icon(
                when (banner.level) {
                    SyncBannerLevel.OK -> Icons.Filled.CheckCircle
                    SyncBannerLevel.ERROR, SyncBannerLevel.OFFLINE -> Icons.Filled.Error
                    SyncBannerLevel.WARNING -> Icons.Filled.Warning
                    else -> Icons.Filled.Sync
                },
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(22.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                banner.titleAr,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                color = content,
            )
            Text(
                banner.detailAr,
                fontFamily = CairoFontFamily,
                color = content,
            )
            Text(
                "آخر مزامنة ناجحة: $lastSyncText" +
                    if (banner.stale) " (قديمة؛ زامن قبل أي حذف)" else "",
                fontFamily = CairoFontFamily,
                color = content,
            )
            Text(
                "حالة السجلات المحلية: ${overview.headline.labelAr}",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                color = content,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                StatusChip(
                    text = "محلي ${overview.localEntries}",
                    containerColor = netCraftColors().infoContainer,
                    contentColor = netCraftColors().onInfoContainer,
                )
                StatusChip(
                    text = "معلق ${overview.pending}",
                    containerColor = netCraftColors().warningContainer,
                    contentColor = netCraftColors().onWarningContainer,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                StatusChip(
                    text = "فاشل ${overview.failed}",
                    containerColor = netCraftColors().errorContainer,
                    contentColor = netCraftColors().onErrorContainer,
                )
                StatusChip(
                    text = "منجز ${overview.done}",
                    containerColor = netCraftColors().successContainer,
                    contentColor = netCraftColors().onSuccessContainer,
                )
                if (overview.cancelled > 0) {
                    StatusChip(
                        text = "ملغى ${overview.cancelled}",
                        containerColor = netCraftColors().infoContainer,
                        contentColor = netCraftColors().onInfoContainer,
                    )
                }
            }
            if (overview.headline == LocalSyncHeadline.LOCAL_ONLY) {
                Text(
                    "قيود الموزعين على هذا الجهاز فقط؛ لا خادم يؤكدها.",
                    fontFamily = CairoFontFamily,
                    color = content,
                )
            }
        }
        if (running) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp,
                color = content,
            )
        }
    }
}

/** Lightweight motion indicator; one small alpha animation, no polling. */
@Composable
private fun PulsingDot(color: Color) {
    val transition = rememberInfiniteTransition(label = "syncPulse")
    val alpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "syncPulseAlpha",
    )
    Box(
        modifier = Modifier
            .size(14.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha)),
    )
}
