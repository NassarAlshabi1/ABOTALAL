package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.RouterBackupFile
import com.example.domain.operations.HealthLevel
import com.example.domain.operations.SyncOutcome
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

    val pendingCount = incompleteJournals.size +
        outbox.count { it.state != "DONE" && it.state != "CANCELLED" }
    val expiredCount = umUsers.count { it.isConfirmedExpired }
    val lastSyncAt = maxOf(syncState.lastSuccessAtEpochMs, viewModel.lastOperationsSyncAt())

    fun reloadBackups() {
        if (backupsLoading) return
        backupsLoading = true
        backupsError = null
        viewModel.fetchRouterBackups(
            onSuccess = { backups = it; backupsLoading = false },
            onError = { backupsError = it; backupsLoading = false },
        )
    }

    LaunchedEffect(connection?.host, connection?.port, connection?.username) {
        reloadBackups()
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
                                        Brand.errorContainer
                                    } else Brand.successContainer,
                                    contentColor = if (connection == null) {
                                        Brand.onErrorContainer
                                    } else Brand.onSuccessContainer,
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
                        Text(
                            "المعالج ${stats?.cpuUsage?.let { "$it٪" } ?: "غير مقروء"} • " +
                                "آخر مزامنة ناجحة: ${formatOperationsTime(lastSyncAt)}",
                            fontFamily = CairoFontFamily,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                        )
                        if (pendingCount > 0 || expiredCount > 0 || syncState.conflicts.isNotEmpty()) {
                            AlertLine(
                                "$pendingCount عملية معلقة • $expiredCount كرت منتهٍ مؤكد • " +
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
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                            modifier = Modifier.fillMaxWidth(),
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
                            modifier = Modifier.fillMaxWidth(),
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
                                color = Brand.primary,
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
                                    viewModel.syncOperations(selectedScope) { final ->
                                        message = final.messageAr
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = connection != null,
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
                                    if (result.success) "${result.count}" else result.message,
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
                            title = "فحص صحة الراوتر",
                            subtitle = "معالج وذاكرة وتخزين وجدول اتصالات وحرارة إن توفرت، قراءة فقط",
                            trailing = {
                                health?.let {
                                    StatusChip(
                                        text = it.health.level.labelAr,
                                        containerColor = when (it.health.level) {
                                            HealthLevel.GOOD -> Brand.successContainer
                                            HealthLevel.CRITICAL -> Brand.errorContainer
                                            else -> Brand.warningContainer
                                        },
                                        contentColor = when (it.health.level) {
                                            HealthLevel.GOOD -> Brand.onSuccessContainer
                                            HealthLevel.CRITICAL -> Brand.onErrorContainer
                                            else -> Brand.onWarningContainer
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
                                        onError = { healthBusy = false; message = it },
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = connection != null && !healthBusy && !syncState.running,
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
                            enabled = maintenanceBusy == null && connection != null,
                        ) {
                            maintenanceBusy = "router-backup"
                            viewModel.createRouterBackup(
                                onSuccess = {
                                    maintenanceBusy = null
                                    message = "أُنشئت النسخة الاحتياطية: $it"
                                    reloadBackups()
                                },
                                onError = { maintenanceBusy = null; message = it },
                            )
                        }
                        MaintenanceButton(
                            icon = Icons.Filled.Backup,
                            title = "نسخ قاعدة User Manager على الراوتر",
                            busy = maintenanceBusy == "um-backup",
                            enabled = maintenanceBusy == null && connection != null,
                        ) {
                            maintenanceBusy = "um-backup"
                            viewModel.backupUserManagerDatabase(
                                onSuccess = {
                                    maintenanceBusy = null
                                    message = "أُنشئت نسخة User Manager: $it"
                                },
                                onError = { maintenanceBusy = null; message = it },
                            )
                        }
                        MaintenanceButton(
                            icon = Icons.Filled.CleaningServices,
                            title = "حذف الكروت المنتهية المؤكدة ($expiredCount)",
                            busy = maintenanceBusy == "expired",
                            enabled = maintenanceBusy == null && connection != null && expiredCount > 0,
                        ) {
                            pendingAction = PendingMaintenance.Expired(expiredCount)
                        }
                        MaintenanceButton(
                            icon = Icons.Filled.Group,
                            title = "تنظيف جلسات User Manager العالقة",
                            busy = maintenanceBusy == "sessions",
                            enabled = maintenanceBusy == null && connection != null,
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
                                enabled = !backupsLoading,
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
                                "لا نسخة إعدادات محفوظة على الراوتر حالياً.",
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
                        Icon(Icons.Filled.Backup, contentDescription = null, tint = Brand.primary)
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
                            enabled = maintenanceBusy == null,
                            modifier = Modifier.size(Spacing.touchTarget),
                        ) {
                            Icon(Icons.Filled.Restore, contentDescription = "استعادة ${backup.name}")
                        }
                        IconButton(
                            onClick = { pendingAction = PendingMaintenance.DeleteBackup(backup.name) },
                            enabled = maintenanceBusy == null,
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

    pendingAction?.let { action ->
        AlertDialog(
            onDismissRequest = { if (maintenanceBusy == null) pendingAction = null },
            icon = {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = Brand.warning)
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
                                        message = "حُذف $it كرت منتهٍ مؤكد"
                                    },
                                    onError = { maintenanceBusy = null; message = it },
                                )
                            }
                            PendingMaintenance.StaleSessions -> {
                                maintenanceBusy = "sessions"
                                viewModel.cleanStaleUserManagerSessions(
                                    onSuccess = {
                                        maintenanceBusy = null
                                        message = "نُظّفت $it جلسة عالقة"
                                    },
                                    onError = { maintenanceBusy = null; message = it },
                                )
                            }
                            PendingMaintenance.LocalCleanup -> {
                                maintenanceBusy = "local"
                                viewModel.runLocalMaintenanceNow {
                                    maintenanceBusy = null
                                    message = it
                                }
                            }
                            is PendingMaintenance.Restore -> {
                                maintenanceBusy = "restore"
                                viewModel.restoreRouterBackup(
                                    confirmed.fileName,
                                    onSuccess = { maintenanceBusy = null; message = it },
                                    onError = { maintenanceBusy = null; message = it },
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
                                    onError = { maintenanceBusy = null; message = it },
                                )
                            }
                        }
                    },
                    enabled = maintenanceBusy == null,
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.error),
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
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.primary),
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
            "سيُحذف $count كرت أكّد RouterOS انتهاء باقته بعد استخدامه. " +
                "الكروت المعطلة يدوياً لا تُحذف بهذا الإجراء. هل أنت متأكد؟"
    }

    data object StaleSessions : PendingMaintenance {
        override val titleAr = "تنظيف الجلسات العالقة"
        override val bodyAr =
            "ستُغلق جلسات User Manager التي يقرر الراوتر أنها عالقة. " +
                "الكروت نفسها لا تُحذف. هل أنت متأكد؟"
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
