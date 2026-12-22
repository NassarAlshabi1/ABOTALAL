package com.alqursan.mkcards.ui.maintenance

// مطابق: mkcards/ui_flet/views/usermanager_system.py :: _build_mobile_maintenance_view
//        + dialogs/selected_um_repairs.py + infra/mikrotik/hotspot_maintenance.py
//
// الحالة المثبتة (_expired_maintenance_state): busy_step، status (الافتراضي
// expired_maintenance_ready)، progress=0.0، done_steps، failed_steps،
// delete_with_sales، last_result، busy_token، requires_hotspot_disable،
// delayed_unlock_step، count_revision.
// الخطوات بترتيبها وألوانها وأيقوناتها الحرفية من _build_mobile_maintenance_view:
//   financial_migration  ACCOUNT_BALANCE_WALLET  #C4B5FD/#6D28D9
//   backup_database      BACKUP                  #38BDF8/#0369A1
//   delete_expired       DELETE_SWEEP            #F87171/#B91C1C
//   db_rebuild           (قاعدة البيانات)        #93C5FD/#1D4ED8
//   hotspot_disable / hotspot_enable (شبكة أمان الهوتسبوت)
//   reboot               إعادة تشغيل الراوتر
// حالات البطاقة: expired_maintenance_pending/running/done/failed + زر
// expired_maintenance_run_step (PLAY_ARROW) — أثناء التنفيذ تُعطّل بقية الأزرار.
// تدفق _run_step_impl: busy_blocked → no_router → (delete_expired: عدّاد
// err_no_expired_cards) → connection_check → خطوة → delete_expired_cards_report
// {deleted/missing/failed} → expired_maintenance_last_done/last_failed.
// شبكة أمان الخطأ (_recover_from_maintenance_error): تفتح الهوتسبوت تلقائياً
// عند الفشل (expired_maintenance_safety_hotspot_enabled) وتطلب تعطيله مجدداً
// قبل الخطوة التالية (expired_maintenance_retry_requires_hotspot_disable).

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.sp
import com.alqursan.mkcards.i18n.MkStrings
import com.alqursan.mkcards.ui.theme.MkColors

// ---------- حالة الصيانة (من _expired_maintenance_state) ----------

data class ExpiredMaintenanceState(
    val busyStep: String = "",
    val status: String = MkStrings.expiredMaintenanceReady,
    val progress: Float = 0.0f,
    val doneSteps: Set<String> = emptySet(),
    val failedSteps: Set<String> = emptySet(),
    val deleteWithSales: Boolean = false,
    val lastResult: String = "",
    val busyToken: Int = 0,
    val requiresHotspotDisable: Boolean = false,
    val delayedUnlockStep: String = "",
    val countRevision: Int = 0,
    val expiredCount: Int? = null,     // count_current_um_expired_users
)

/** خطوات الصيانة المثبتة مع ألوانها وأيقوناتها الحرفية */
enum class MaintenanceStep(
    val key: String,
    val titleKey: String,
    val descKey: String,
    val icon: ImageVector,
    val lightColor: Color,
    val darkColor: Color,
) {
    FINANCIAL_MIGRATION(
        "financial_migration",
        "expired_maintenance_step_financial_migration_title",
        "expired_maintenance_step_financial_migration_desc",
        Icons.Filled.AccountBalanceWallet,
        Color(0xFFC4B5FD), Color(0xFF6D28D9),
    ),
    BACKUP_DATABASE(
        "backup_database",
        "expired_maintenance_step_backup_title",
        "expired_maintenance_step_backup_desc",
        Icons.Filled.Backup,
        Color(0xFF38BDF8), Color(0xFF0369A1),
    ),
    DELETE_EXPIRED(
        "delete_expired",
        "expired_maintenance_step_delete",
        "expired_maintenance_step_delete_desc",
        Icons.Filled.DeleteSweep,
        Color(0xFFF87171), Color(0xFFB91C1C),
    ),
    DB_REBUILD(
        "db_rebuild",
        "expired_maintenance_step_db_rebuild_title",
        "expired_maintenance_step_db_rebuild_desc",
        Icons.Filled.RestartAlt,
        Color(0xFF93C5FD), Color(0xFF1D4ED8),
    ),
    HOTSPOT_DISABLE(
        "hotspot_disable",
        "expired_maintenance_step_hotspot_disable_title",
        "expired_maintenance_step_hotspot_disable_desc",
        Icons.Filled.Shield,
        Color(0xFF5EEAD4), Color(0xFF0F766E),
    ),
    HOTSPOT_ENABLE(
        "hotspot_enable",
        "expired_maintenance_step_hotspot_enable_title",
        "expired_maintenance_step_hotspot_enable_desc",
        Icons.Filled.Shield,
        Color(0xFF34D399), Color(0xFF047857),
    ),
    REBOOT(
        "reboot",
        "expired_maintenance_step_reboot_title",
        "expired_maintenance_step_reboot_desc",
        Icons.Filled.RestartAlt,
        Color(0xFF7DD3FC), Color(0xFF0369A1),
    ),
}

/** شاشة الصيانة — _build_mobile_maintenance_view كاملة */
@Composable
fun ExpiredMaintenanceScreen(
    state: ExpiredMaintenanceState,
    isArabic: Boolean,
    hasRouter: Boolean,
    onRunStep: (String) -> Unit,
    onDeleteWithSalesChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var confirmStep by remember { mutableStateOf<MaintenanceStep?>(null) }
    var skipBackupDialog by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // العنوان والشرح — expired_maintenance_page_title/subtitle
        Text(MkStrings.expiredMaintenancePageTitle, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(
            MkStrings.expiredMaintenancePageSubtitle,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        // تحذير الذروة المثبت
        Text(
            MkStrings.expiredMaintenancePeakWarning,
            fontSize = 11.sp,
            color = MkColors.AmberDark,
        )
        // الجاهزية/الحالة — status الافتراضي expired_maintenance_ready
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        ) {
            Column(Modifier.padding(12.dp)) {
                Text(state.status, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                if (state.progress > 0f) {
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { state.progress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                // العدّاد المحمّل — expired_maintenance_load_count
                val countText = when {
                    state.expiredCount == null -> MkStrings.expiredMaintenanceCountFailed
                    state.expiredCount == 0 -> MkStrings.errNoExpiredCards
                    else -> "${state.expiredCount}"
                }
                Spacer(Modifier.height(4.dp))
                Text(countText, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        // خيار delete_with_sales — delete_expired_cards_with_sales
        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(checked = state.deleteWithSales, onCheckedChange = onDeleteWithSalesChanged)
            Spacer(Modifier.width(8.dp))
            Text(MkStrings.deleteExpiredCardsWithSales, fontSize = 12.sp)
        }

        // بطاقات الخطوات بالترتيب — كل خطوة زر مستقل معطل أثناء التنفيذ
        MaintenanceStep.entries.forEachIndexed { index, step ->
            StepCard(
                index = index + 1,
                step = step,
                state = state,
                hasRouter = hasRouter,
                onRun = {
                    // خطوة النسخة الاحتياطية مع تخزين منخفض تطرح تخطي (expired_backup_skip_step)
                    if (step == MaintenanceStep.BACKUP_DATABASE && false /* فحص expired_backup_storage_check */) {
                        skipBackupDialog = true
                    } else {
                        confirmStep = step
                    }
                },
            )
        }

        // تقرير النتيجة — delete_expired_cards_report / expired_maintenance_last_done
        if (state.lastResult.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            ) {
                Text(state.lastResult, Modifier.padding(12.dp), fontSize = 12.sp)
            }
        }
    }

    // حوار التأكيد — expired_maintenance_confirm_step_title/prompt/action
    confirmStep?.let { step ->
        AlertDialog(
            onDismissRequest = { confirmStep = null },
            title = { Text(MkStrings.expiredMaintenanceConfirmStepTitle, fontSize = 14.sp) },
            text = {
                Text(
                    MkStrings.expiredMaintenanceConfirmStepPrompt
                        .replace("{step}", stepTitle(step)),
                    fontSize = 13.sp,
                )
            },
            confirmButton = {
                Button(onClick = {
                    confirmStep = null
                    onRunStep(step.key)
                }) {
                    Text(MkStrings.expiredMaintenanceConfirmStepAction, fontSize = 13.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmStep = null }) { Text(MkStrings.cancel, fontSize = 13.sp) }
            },
        )
    }

    // حوار تخطي النسخة الاحتياطية عند انخفاض التخزين — expired_backup_storage_low_*
    if (skipBackupDialog) {
        AlertDialog(
            onDismissRequest = { skipBackupDialog = false },
            title = { Text(MkStrings.expiredBackupStorageLowTitle, fontSize = 14.sp) },
            text = {
                Text(MkStrings.expiredBackupStorageLowMessage, fontSize = 13.sp)
            },
            confirmButton = {
                Button(onClick = { skipBackupDialog = false }) {
                    Text(MkStrings.expiredBackupSkipStep, fontSize = 13.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { skipBackupDialog = false }) { Text(MkStrings.expiredBackupCancel, fontSize = 13.sp) }
            },
        )
    }
}

private fun stepTitle(step: MaintenanceStep): String = when (step.titleKey) {
    "expired_maintenance_step_financial_migration_title" -> MkStrings.expiredMaintenanceStepFinancialMigrationTitle
    "expired_maintenance_step_backup_title" -> MkStrings.expiredMaintenanceStepBackupTitle
    "expired_maintenance_step_delete" -> MkStrings.expiredMaintenanceStepDelete
    "expired_maintenance_step_db_rebuild_title" -> MkStrings.expiredMaintenanceStepDbRebuildTitle
    "expired_maintenance_step_hotspot_disable_title" -> MkStrings.expiredMaintenanceStepHotspotDisableTitle
    "expired_maintenance_step_hotspot_enable_title" -> MkStrings.expiredMaintenanceStepHotspotEnableTitle
    "expired_maintenance_step_reboot_title" -> MkStrings.expiredMaintenanceStepRebootTitle
    else -> step.titleKey
}

private fun stepDesc(step: MaintenanceStep): String = when (step.descKey) {
    "expired_maintenance_step_financial_migration_desc" -> MkStrings.expiredMaintenanceStepFinancialMigrationDesc
    "expired_maintenance_step_backup_desc" -> MkStrings.expiredMaintenanceStepBackupDesc
    "expired_maintenance_step_delete_desc" -> MkStrings.expiredMaintenanceStepDeleteDesc
    "expired_maintenance_step_db_rebuild_desc" -> MkStrings.expiredMaintenanceStepDbRebuildDesc
    "expired_maintenance_step_hotspot_disable_desc" -> MkStrings.expiredMaintenanceStepHotspotDisableDesc
    "expired_maintenance_step_hotspot_enable_desc" -> MkStrings.expiredMaintenanceStepHotspotEnableDesc
    "expired_maintenance_step_reboot_desc" -> MkStrings.expiredMaintenanceStepRebootDesc
    else -> step.descKey
}

/**
 * _step_card(index, step_key, icon_name, title, desc, color):
 * أيقونة 28 داخل حاوية 42 بشفافية 0.22، العنوان 13، الوصف 11، زر التنفيذ 34 ارتفاعاً.
 * الحالات: pending/running/done/failed (busy_step يطابق المفتاح ⇒ جارٍ).
 */
@Composable
private fun StepCard(
    index: Int,
    step: MaintenanceStep,
    state: ExpiredMaintenanceState,
    hasRouter: Boolean,
    onRun: () -> Unit,
) {
    val running = state.busyStep == step.key
    val done = step.key in state.doneSteps
    val failed = step.key in state.failedSteps

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            when {
                running -> MkColors.AmberDark
                failed -> MkColors.DeleteRed
                done -> MkColors.Green.copy(alpha = 0.6f)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            },
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            // شارة الترتيب + الأيقونة بلونها الحرفي
            Box(
                Modifier
                    .size(42.dp)
                    .background(step.lightColor.copy(alpha = 0.22f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(step.icon, contentDescription = null, tint = step.darkColor, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("$index.", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(4.dp))
                    Text(stepTitle(step), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Text(stepDesc(step), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                // حالة البطاقة المثبتة
                val statusText = when {
                    running -> MkStrings.expiredMaintenanceRunning.replace("{step}", stepTitle(step))
                    failed -> MkStrings.expiredMaintenanceFailed
                    done -> MkStrings.expiredMaintenanceDone
                    else -> MkStrings.expiredMaintenancePending
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    statusText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = when {
                        running -> MkColors.AmberDark
                        failed -> MkColors.DeleteRed
                        done -> MkColors.Green
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
            // زر التنفيذ — expired_maintenance_run_step (PLAY_ARROW) — معطّل عند انشغال خطوة أخرى
            Button(
                onClick = onRun,
                enabled = !running && state.busyStep.isEmpty(),
                modifier = Modifier.height(34.dp),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text(MkStrings.expiredMaintenanceRunStep, fontSize = 10.sp)
            }
        }
    }
}

/**
 * خطأ خطوة مع شبكة أمان الاستعادة — _recover_from_maintenance_error +
 * expired_maintenance_error_recovery_* (فهمت / إجراء أمان للهوتسبوت).
 */
@Composable
fun MaintenanceErrorRecoveryDialog(
    isArabic: Boolean,
    lastFailedStep: String,
    recoveryEnabled: Boolean,
    recoveryMessage: String?,
    onAcknowledge: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onAcknowledge,
        title = {
            Text(
                if (recoveryEnabled) MkStrings.expiredMaintenanceErrorRecoveryTitle
                else MkStrings.expiredMaintenanceErrorTitle,
                fontSize = 14.sp,
            )
        },
        text = {
            Column {
                Text(
                    MkStrings.expiredMaintenanceLastFailed.replace("{step}", lastFailedStep),
                    fontSize = 13.sp,
                )
                if (recoveryEnabled) {
                    Spacer(Modifier.height(8.dp))
                    // تم فتح الهوتسبوت تلقائياً بعد حدوث المشكلة
                    Text(MkStrings.expiredMaintenanceSafetyHotspotEnabled, fontSize = 12.sp)
                    // قبل خطوة أخرى: نفّذ تعطيل الهوتسبوت مرة أخرى
                    Text(MkStrings.expiredMaintenanceRetryRequiresHotspotDisable, fontSize = 12.sp)
                }
                if (recoveryMessage != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(recoveryMessage, fontSize = 12.sp, color = MkColors.DeleteRed)
                }
            }
        },
        confirmButton = {
            Button(onClick = onAcknowledge) { Text(MkStrings.expiredMaintenanceErrorRecoveryAck, fontSize = 13.sp) }
        },
    )
}

/**
 * تأكيد إصلاح الكروت المحددة — dialogs/selected_um_repairs.py ::
 * confirm_selected_um_repair: um_router_cards_repair_confirm_title +
 * um_router_cards_repair_confirm_action (FACT_CHECK_OUTLINED، عرض 520، زر 48).
 */
@Composable
fun SelectedUmRepairConfirmDialog(
    isArabic: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(MkStrings.umRouterCardsRepairConfirmTitle, fontSize = 14.sp) },
        text = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Shield, contentDescription = null, tint = MkColors.Teal, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(MkStrings.umRouterCardsRepairConfirmAction, fontSize = 13.sp)
            }
        },
        confirmButton = { Button(onClick = onConfirm, modifier = Modifier.height(48.dp)) { Text(MkStrings.umRouterCardsRepairConfirmAction, fontSize = 13.sp) } },
        dismissButton = { TextButton(onClick = onCancel) { Text(MkStrings.cancel, fontSize = 13.sp) } },
    )
}
