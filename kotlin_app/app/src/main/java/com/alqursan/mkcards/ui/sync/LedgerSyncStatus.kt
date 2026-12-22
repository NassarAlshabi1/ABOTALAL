package com.alqursan.mkcards.ui.sync

// مطابق: mkcards/ui_flet/views/ledger_sync_status.py + views/movement_sync_indicator.py
//        + controller/pages/owner_ledger_sync.py + controller/pages/owner_distributor_sync.py
//
// اللافتة المشتركة «Shared, customer-facing status for durable financial synchronization»:
//   - _SyncStatusBanner يبقي تقدم الخلفية محصوراً في الصف المُحمَّل حالياً
//   - preserve_ledger_sync_details يحمل حالة كشف التفاصيل _sync_details بين إعادة البناء
//   - _guarded_sync_action يفوض نية واجهة واحدة دون تغيير عملية المزامنة الجارية
// حالة المزامنة owner_ledger_sync_status المثبتة (حقول القاموس من co_consts):
//   mode: cloud | local | unavailable — can_sync — local_mode — pending — conflicts
//   sync_error — session — recovery_status — last_synced_at — last_error
// الزناد التلقائي (_schedule_owner_ledger_sync): reconnect / foreground / entitlement
// مؤشر الحركات received_movement_sync_state (أولوية القراءة المثبتة):
//   _pending_local (tag_pending_local) → status: failed/pending → _portal_snapshot.role
//   → _sync.local_mode → synced → unknown — رمز أسهم واحد لكل الحالات (18 فونت)
// ألوان SYNC_PENDING: dark #A16207 / light #FBBF24

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowRightAlt
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alqursan.mkcards.i18n.MkStrings
import com.alqursan.mkcards.ui.theme.MkColors

// ---------- حالة المزامنة (owner_ledger_sync_status) ----------

enum class LedgerSyncMode(val raw: String) {
    CLOUD("cloud"),
    LOCAL("local"),
    UNAVAILABLE("unavailable"),
}

/**
 * قاموس الحالة المُرجع من owner_ledger_sync_status — الحقول المثبتة من البايت كود.
 * وضعية الدمج _merge_owner_distributor_sync_status: can_sync = portal_can_sync &&
 * غير local_mode؛ يحفظ portal_pending/portal_conflicts/custody_pending دائماً.
 */
data class LedgerSyncStatus(
    val mode: LedgerSyncMode = LedgerSyncMode.UNAVAILABLE,
    val canSync: Boolean = false,
    val localMode: Boolean = false,
    val pending: Int = 0,
    val conflicts: Int = 0,
    val portalPending: Int = 0,
    val portalConflicts: Int = 0,
    val custodyPending: Int = 0,
    val custodyStatusUnavailable: Boolean = false,
    val syncError: String? = null,
    val session: String? = null,
    val recoveryStatus: String? = null,
    val lastSyncedAt: String? = null,
    val lastError: String? = null,
    val busy: Boolean = false,
)

/** حالات مؤشر الحركة المثبتة في received_movement_sync_state */
enum class MovementSyncState {
    SYNCED,      // synced
    PENDING,     // pending — بانتظار الإرسال
    FAILED,      // failed
    LOCAL,       // local_mode — محفوظ محلياً
    PENDING_LOCAL, // _pending_local / tag_pending_local
    UNKNOWN,     // unknown — الافتراضي
}

/** بناء الحالة بنفس ترتيب الأولوية المثبت في received_movement_sync_state */
fun receivedMovementSyncState(row: MovementRow): MovementSyncState {
    if (row.pendingLocal || row.tag == "tag_pending_local") return MovementSyncState.PENDING_LOCAL
    when (row.status) {
        "failed" -> return MovementSyncState.FAILED
        "pending" -> return MovementSyncState.PENDING
    }
    if (row.syncLocalMode) return MovementSyncState.LOCAL
    if (row.synced) return MovementSyncState.SYNCED
    return MovementSyncState.UNKNOWN
}

/** صف حركة كما تقرأه read_owner_movement_sync_states (id + الإثباتات المشتركة) */
data class MovementRow(
    val id: String,
    val pendingLocal: Boolean = false,
    val tag: String = "",
    val status: String = "",
    val syncLocalMode: Boolean = false,
    val synced: Boolean = false,
)

/**
 * لافتة حالة المزامنة المالية — build_ledger_sync_status.
 * النصوص الثنائية المضمّنة (_tr) حرفية؛ الرسائل حسب sync_error/recovery_status.
 */
@Composable
fun LedgerSyncStatusBanner(
    status: LedgerSyncStatus,
    isArabic: Boolean,
    onSync: () -> Unit,
    onOpenReview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var detailsOpen by remember { mutableStateOf(false) }   // _sync_details (preserve_ledger_sync_details)

    val headline: String = when {
        status.mode == LedgerSyncMode.LOCAL || status.localMode ->
            tr(isArabic, "محفوظ على هذا الجهاز", "Saved on this device")
        status.pending > 0 || status.conflicts > 0 ->
            tr(isArabic, "لم تكتمل المزامنة", "Synchronization did not complete")
        status.recoveryStatus != null ->
            tr(isArabic, "تحتاج الحسابات إلى استكمال الاستعادة", "Account recovery is incomplete")
        status.syncError != null -> syncErrorMessage(isArabic, status.syncError)
        else -> tr(isArabic, "محفوظ على هذا الجهاز", "Saved on this device")
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (status.canSync && status.pending == 0 && status.conflicts == 0)
            MkColors.Green.copy(alpha = 0.14f)
        else
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.24f),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val icon = when {
                    status.busy -> Icons.Filled.HourglassTop
                    status.syncError != null -> Icons.Filled.ErrorOutline
                    else -> Icons.Filled.CloudSync
                }
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(headline, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    // العدّاد: «N حركة بانتظار الإرسال» / «N حركة تحتاج مراجعة» (نص مضمّن)
                    if (status.pending > 0) {
                        Text(
                            "${status.pending} " + tr(isArabic, "حركة بانتظار الإرسال", "entries waiting to send"),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (status.conflicts > 0) {
                        Text(
                            "${status.conflicts} " + tr(isArabic, "حركة تحتاج مراجعة", "entries need review"),
                            fontSize = 11.sp,
                            color = MkColors.AmberDark,
                        )
                    }
                }
                // زر المزامنة — sync_owner_accounting/sync_owner_ledgers (can_sync = !_portal_busy)
                // التسمية المضمّنة الحرفية من _tr(ctrl, 'مزامنة الآن', 'Synchronize now')
                Button(
                    onClick = onSync,
                    enabled = status.canSync && !status.busy,
                    modifier = Modifier.height(44.dp),
                ) { Text(tr(isArabic, "مزامنة الآن", "Synchronize now"), fontSize = 12.sp) }
            }
            // كشف التفاصيل — toggle_details يحفظ حالته بين إعادة البناء (_sync_details)
            TextButton(onClick = { detailsOpen = !detailsOpen }) {
                Text(tr(isArabic, "التفاصيل", "Details"), fontSize = 11.sp)
            }
            if (detailsOpen) {
                Column(Modifier.padding(start = 8.dp)) {
                    if (status.lastSyncedAt != null) {
                        // التسمية المضمّنة: «تمت مزامنة هذا الجهاز» / This device has synchronized
                        Text(
                            tr(isArabic, "تمت مزامنة هذا الجهاز", "This device has synchronized") + ": " + status.lastSyncedAt,
                            fontSize = 11.sp,
                        )
                    }
                    if (status.custodyStatusUnavailable) {
                        Text(tr(isArabic, "حالة العهد غير متاحة", "Custody status unavailable"), fontSize = 11.sp)
                    }
                    TextButton(onClick = onOpenReview) {
                        Text(
                            tr(isArabic, "مراجعة الربط وتهيئة المزامنة", "Review account links and synchronization"),
                            fontSize = 11.sp,
                        )
                    }
                }
            }
        }
    }
}

/** رسالة sync_error المثبتة من build_ledger_sync_status (نصوص مضمّنة حرفياً) */
private fun syncErrorMessage(isArabic: Boolean, syncError: String): String {
    // session → «تحتاج الحسابات إلى استكمال الاستعادة» محفوظة أعلاه؛ هنا الفئات المثبتة
    return when {
        syncError.contains("login") || syncError.contains("session") -> tr(
            isArabic,
            "لم تكتمل المزامنة: يلزم تجديد تسجيل الدخول ثم المزامنة.",
            "Synchronization did not complete. Sign in again, then synchronize.",
        )
        syncError.contains("entitlement") || syncError.contains("activation") -> tr(
            isArabic,
            "لم تكتمل المزامنة: راجع تفعيل التخزين السحابي وصلاحية الاشتراك.",
            "Synchronization did not complete. Check cloud storage activation and subscription access.",
        )
        syncError.contains("confirm") -> tr(
            isArabic,
            "لم تكتمل المزامنة: تعذر اعتماد بيانات الحساب. الحركات محفوظة وتحتاج مراجعة.",
            "Synchronization did not complete. Account data could not be confirmed. Saved entries need review.",
        )
        syncError.contains("unavailable") -> tr(
            isArabic,
            "تعذر الاتصال بخدمة المزامنة. الحركات محفوظة؛ أعد المحاولة عند توفر الاتصال.",
            "Could not reach the synchronization service. Entries are saved; retry when it is available.",
        )
        else -> tr(
            isArabic,
            "لم تكتمل المزامنة. الحركات محفوظة؛ أعد المحاولة وراجع حالة الحساب إذا استمر التعذر.",
            "Synchronization did not complete. Entries are saved; retry and review account access if it persists.",
        )
    }
}

private fun tr(isArabic: Boolean, ar: String, en: String): String = if (isArabic) ar else en

/**
 * مؤشر مزامنة الحركة — build_movement_sync_indicator:
 * «Use the same recyclable-arrows glyph for every synchronization state» + 18 فونت.
 */
@Composable
fun MovementSyncIndicator(state: MovementSyncState, isArabic: Boolean, modifier: Modifier = Modifier) {
    val tint = when (state) {
        MovementSyncState.SYNCED -> MkColors.Green
        MovementSyncState.FAILED -> MkColors.DeleteRed
        MovementSyncState.PENDING, MovementSyncState.PENDING_LOCAL, MovementSyncState.LOCAL ->
            Color(0xFFA16207)   // SYNC_PENDING_DARK
        MovementSyncState.UNKNOWN -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val desc = when (state) {
        MovementSyncState.SYNCED -> if (isArabic) "مُزامنة" else "synced"
        MovementSyncState.FAILED -> if (isArabic) "فشلت" else "failed"
        MovementSyncState.PENDING_LOCAL, MovementSyncState.PENDING ->
            if (isArabic) "بانتظار الإرسال" else "waiting to send"
        MovementSyncState.LOCAL -> if (isArabic) "محفوظة محلياً" else "saved locally"
        MovementSyncState.UNKNOWN -> "unknown"
    }
    Icon(
        Icons.Filled.ArrowRightAlt,
        contentDescription = desc,
        tint = tint,
        modifier = modifier.size(18.dp),
    )
}

/**
 * حوار مراجعة الربط وتهيئة المزامنة — _show_owner_reconciliation_review.
 * النصوص المضمّنة الحرفية + الإحصاءات من review (handed_over_distributors /
 * independent_distributors / independent_groceries / original_operations /
 * replacement_records) + تدفق: جارٍ المراجعة → تهيئة → تم/لم تكتمل.
 */
@Composable
fun LedgerReconciliationReviewDialog(
    isArabic: Boolean,
    handedOverDistributors: Int,
    independentDistributors: Int,
    independentGroceries: Int,
    originalOperations: Int,
    replacementRecords: Int,
    busy: Boolean,
    result: ReviewResult?,
    onApply: () -> Unit,
    onClose: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(tr(isArabic, "مراجعة الربط وتهيئة المزامنة", "Review account links and synchronization"), fontSize = 16.sp) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    tr(
                        isArabic,
                        "يبقى تاريخ الحسابات المرتبطة محفوظًا على هذا الجهاز. تُحفظ طلبات الإرسال السابقة للمراجعة، وتُجهّز الحسابات المستقلة للإرسال.",
                        "Linked account history stays on this device. Earlier requests remain in review history, and independent accounts are prepared for synchronization.",
                    ),
                    fontSize = 12.sp,
                )
                Spacer(Modifier.height(12.dp))
                if (busy) {
                    Text(tr(isArabic, "جارٍ مراجعة الربط…", "Reviewing account links…"), fontSize = 12.sp)
                } else {
                    ReconciliationLine(
                        tr(isArabic, "حسابات موزعين مرتبطة يبقى تاريخها محليًا: ", "Linked distributor accounts whose history remains local: "),
                        "$handedOverDistributors",
                    )
                    ReconciliationLine(
                        tr(isArabic, "الحسابات المستقلة: ", "Independent accounts: "),
                        "$independentDistributors " + tr(isArabic, "موزع، ", "distributors, ") + "$independentGroceries " + tr(isArabic, "بقالة", "shops"),
                    )
                    ReconciliationLine(
                        tr(isArabic, "طلبات سابقة ستُحفظ للمراجعة: ", "Earlier requests retained for review: "),
                        "$originalOperations",
                    )
                    ReconciliationLine(
                        tr(isArabic, "عناصر الحسابات المستقلة: ", "Independent account records: "),
                        "$replacementRecords",
                    )
                    Text(
                        tr(isArabic, "راجع النتيجة ثم أكد تهيئة سجل الإرسال.", "Review the result, then confirm preparing the queue."),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    when (result) {
                        ReviewResult.APPLIED -> Text(
                            tr(
                                isArabic,
                                "تمت تهيئة سجل الإرسال. راجع حالة المزامنة بعد إغلاق المراجعة.",
                                "The queue is prepared. Review synchronization status after closing this review.",
                            ),
                            fontSize = 12.sp,
                            color = MkColors.Green,
                        )
                        ReviewResult.FAILED_APPLY -> Text(
                            tr(
                                isArabic,
                                "لم تكتمل التهيئة. الحركات محفوظة؛ أغلق المراجعة ثم أعد فتحها للتحقق من الحالة الحالية.",
                                "Preparation did not complete. Entries are saved; close and reopen the review to check the current state.",
                            ),
                            fontSize = 12.sp,
                            color = MkColors.DeleteRed,
                        )
                        ReviewResult.FAILED_REVIEW -> Text(
                            tr(
                                isArabic,
                                "تعذر إكمال المراجعة. الحركات محفوظة؛ أعد المراجعة عند توفر الاتصال.",
                                "The review could not finish. Entries are saved; retry when connected.",
                            ),
                            fontSize = 12.sp,
                            color = MkColors.DeleteRed,
                        )
                        ReviewResult.NONE, null -> {}
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onApply,
                enabled = !busy,
                modifier = Modifier.height(48.dp),
            ) {
                Text(
                    when (result) {
                        ReviewResult.APPLIED -> tr(isArabic, "إغلاق", "Close")
                        else -> tr(isArabic, "تهيئة المزامنة", "Prepare synchronization")
                    },
                    fontSize = 12.sp,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onClose) { Text(tr(isArabic, "إغلاق", "Close"), fontSize = 12.sp) }
        },
    )
}

enum class ReviewResult { NONE, APPLIED, FAILED_APPLY, FAILED_REVIEW }

@Composable
private fun ReconciliationLine(label: String, value: String) {
    Row(Modifier.padding(vertical = 3.dp)) {
        Text(label, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

/**
 * حوار إلغاء حركة غير معتمدة — _confirm_conflict_dismissal:
 * «إلغاء الحركة غير المعتمدة؟ — تبقى الحركة محفوظة في سجل المراجعة ولن تُرسل مجددًا.
 * لا يتغير أي قيد معتمد.» (ledger-conflict-confirm)
 */
@Composable
fun LedgerConflictDismissalDialog(
    isArabic: Boolean,
    itemLabel: String,
    busy: Boolean,
    failure: String?,
    onConfirm: () -> Unit,
    onBack: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onBack,
        title = { Text(tr(isArabic, "إلغاء الحركة غير المعتمدة؟", "Cancel this unconfirmed entry?"), fontSize = 16.sp) },
        text = {
            Column {
                Text(itemLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text(
                    tr(
                        isArabic,
                        "تبقى الحركة محفوظة في سجل المراجعة ولن تُرسل مجددًا. لا يتغير أي قيد معتمد.",
                        "The entry remains in the review history and will not be sent again. Confirmed entries remain unchanged.",
                    ),
                    fontSize = 12.sp,
                )
                if (failure != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(failure, fontSize = 11.sp, color = MkColors.DeleteRed)
                }
            }
        },
        confirmButton = {
            Button(onClick = onConfirm, enabled = !busy) {
                Text(tr(isArabic, "إلغاء الحركة غير المعتمدة", "Cancel unconfirmed entry"), fontSize = 12.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onBack) { Text(tr(isArabic, "رجوع", "Back"), fontSize = 12.sp) }
        },
    )
}

/**
 * حوار حالة إرسال الحركات — _queue_dialog: ترقيم صفحات (من X من Y) بحجم 50،
 * حالات: تحتاج مراجعة قبل اعتمادها / محفوظة على هذا الجهاز وبانتظار الإرسال.
 */
@Composable
fun LedgerQueueDialog(
    isArabic: Boolean,
    items: List<QueueItem>,
    pageIndex: Int,
    onPageChanged: (Int) -> Unit,
    onDismissConflict: (QueueItem) -> Unit,
    onClose: () -> Unit,
) {
    val page = pageIndex + 1
    val totalPages = maxOf(1, (items.size + 49) / 50)   // 50 لكل صفحة (ثابت 50)
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(tr(isArabic, "حالة إرسال الحركات", "Entry synchronization"), fontSize = 16.sp) },
        text = {
            Column {
                val item = items.getOrNull(pageIndex)
                if (item == null) {
                    Text(tr(isArabic, "لا عناصر", "No items"), fontSize = 12.sp)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(item.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (item.needsReview) tr(isArabic, "تحتاج مراجعة قبل اعتمادها", "Needs review before confirmation")
                                else tr(isArabic, "محفوظة على هذا الجهاز وبانتظار الإرسال", "Saved on this device and waiting to send"),
                                fontSize = 11.sp,
                                color = if (item.needsReview) MkColors.AmberDark else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (item.needsReview) {
                            TextButton(onClick = { onDismissConflict(item) }) {
                                Text(tr(isArabic, "إلغاء الحركة غير المعتمدة", "Cancel unconfirmed entry"), fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { if (page > 1) onPageChanged(pageIndex - 1) }, enabled = page > 1) {
                    Text(tr(isArabic, "السابق", "Previous"), fontSize = 11.sp)
                }
                Text("${tr(isArabic, "من ", "of ")} $page $totalPages".replaceFirstChar { it }, fontSize = 11.sp)
                TextButton(onClick = { if (page < totalPages) onPageChanged(pageIndex + 1) }, enabled = page < totalPages) {
                    Text(tr(isArabic, "التالي", "Next"), fontSize = 11.sp)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onClose) { Text(tr(isArabic, "إغلاق", "Close"), fontSize = 12.sp) }
        },
    )
}

data class QueueItem(
    val operationId: String,
    val label: String,
    val needsReview: Boolean,
)
