package com.alqursan.mkcards.ui.sync

// مطابق: mkcards/ui_flet/dialogs/local_router_sync.py
// «تقدم مرئي للحفظ المحلي بعد دخول الراوتر — المتصل ينفذ كل العمل، وهذه الواجهة
// لا تنفذ عمليات DB/مصادقة/راوتر/ملفات».
// المثبت من البايت كود:
//   __init__: عرض 460، زر المتابعة بارتفاع 48، حالة البداية t('preparing') —
//   مفتاح fallback غير موجود في الكتالوج فتعرضه t() كاسم المفتاح نفسه.
//   _STAGE_KEYS: preparing/checking/preserving/updating/finishing → local_router_sync_stage_*
//   _REASON_KEYS: conflict/storage/busy/account → local_router_sync_reason_* فقط؛
//   «رسائل الاستثناءات لا تُعرض أبداً».
//   update_stage: العدّاد local_router_sync_counter «{done}/{total}» + progress.
//   finish_success: local_router_sync_success + success_hint.
//   finish_deferred: الحساب المطلوب (local_router_sync_account_required/title/hint)
//     أو local_router_sync_failed + deferred_hint.

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alqursan.mkcards.i18n.MkStrings

/** رموز المراحل القصيرة المثبتة (_STAGE_KEYS) مع مفتاحها الكامل */
enum class LocalRouterSyncStage(val token: String, val key: String?) {
    PREPARING("preparing", "local_router_sync_stage_preparing"),
    CHECKING("checking", "local_router_sync_stage_checking"),
    PRESERVING("preserving", "local_router_sync_stage_preserving"),
    UPDATING("updating", "local_router_sync_stage_updating"),
    FINISHING("finishing", "local_router_sync_stage_finishing"),
}

/** الأسباب المؤجلة المحصورة (_REASON_KEYS) — لا رسائل استثناءات أبداً */
enum class LocalRouterSyncReason(val token: String, val key: String) {
    CONFLICT("conflict", "local_router_sync_reason_conflict"),
    STORAGE("storage", "local_router_sync_reason_storage"),
    BUSY("busy", "local_router_sync_reason_busy"),
    ACCOUNT("account", "local_router_sync_reason_account"),
}

/** حالة الحوار: preparing → stage/counter → success | deferred(reason) → continue */
data class LocalRouterSyncUiState(
    val stage: LocalRouterSyncStage? = null,
    val stageTextOverride: String? = null,   // مفتاح كامل مرر مباشرة (values path)
    val done: Int = 0,
    val total: Int = 0,
    val progress: Float? = null,
    val resultText: String = "",
    val reasonText: String = "",
    val finished: Boolean = false,
    val succeeded: Boolean = false,
    val closed: Boolean = false,
)

/**
 * LocalRouterSyncDialog — حوار التقدم/النتيجة الواحد؛ زر «متابعة» يستدعي
 * استدعاء المالك مرة واحدة (Continue calls the owner's callback once).
 */
@Composable
fun LocalRouterSyncDialog(
    isRtl: Boolean,
    state: LocalRouterSyncUiState,
    onContinue: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { /* حوار انتظاري: الإغلاق فقط من زر المتابعة/المالك */ },
        title = { Text(MkStrings.localRouterSyncTitle, fontSize = 14.sp) },
        text = {
            Column(Modifier.width(460.dp).padding(top = 4.dp)) {
                // نص المرحلة: t('preparing') في البداية (سلوك fallback الحقيقي)،
                // ثم local_router_sync_stage_* من update_stage
                val stageText = when {
                    state.stageTextOverride != null -> state.stageTextOverride
                    state.stage != null -> tByKey(state.stage!!.key ?: "preparing")
                    else -> "preparing"   // t('preparing') — fallback المثبت
                }
                Text(stageText, fontSize = 14.sp, textAlign = TextAlign.End)
                Spacer(Modifier.height(8.dp))
                // شريط التقدم local_router_sync_progress
                if (state.progress != null) {
                    LinearProgressIndicator(
                        progress = { state.progress!!.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(8.dp))
                // العدّاد local_router_sync_counter «{done}/{total}»
                Text(
                    MkStrings.localRouterSyncCounter
                        .replace("{done}", state.done.toString())
                        .replace("{total}", state.total.toString()),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                if (state.resultText.isNotEmpty()) {
                    Text(state.resultText, fontSize = 13.sp)
                }
                if (state.reasonText.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(state.reasonText, fontSize = 13.sp, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onContinue,
                enabled = state.finished,
                modifier = Modifier.height(48.dp),
            ) { Text(MkStrings.localRouterSyncContinue, fontSize = 13.sp) }
        },
        dismissButton = {},
    )
}

/** ترجمة مفتاح عبر طبقة MkStrings — بنفس fallback الأصل: اسم المفتاح عند غيابه */
private fun tByKey(key: String): String = when (key) {
    "local_router_sync_stage_preparing" -> MkStrings.localRouterSyncStagePreparing
    "local_router_sync_stage_checking" -> MkStrings.localRouterSyncStageChecking
    "local_router_sync_stage_preserving" -> MkStrings.localRouterSyncStagePreserving
    "local_router_sync_stage_updating" -> MkStrings.localRouterSyncStageUpdating
    "local_router_sync_stage_finishing" -> MkStrings.localRouterSyncStageFinishing
    "local_router_sync_reason_conflict" -> MkStrings.localRouterSyncReasonConflict
    "local_router_sync_reason_storage" -> MkStrings.localRouterSyncReasonStorage
    "local_router_sync_reason_busy" -> MkStrings.localRouterSyncReasonBusy
    "local_router_sync_reason_account" -> MkStrings.localRouterSyncReasonAccount
    else -> key   // fallback المثبت: t() تُرجع المفتاح نفسه عند غيابه من الكتالوج
}

/**
 * شاشة النتيجة عند التعطيل بسبَب الحساب — finish_deferred('account'):
 * local_router_sync_account_required + account_title + account_hint.
 * الحالات الأخرى: local_router_sync_failed + deferred_hint.
 */
@Composable
fun LocalRouterSyncDeferredPanel(reason: LocalRouterSyncReason, isArabic: Boolean) {
    Column(Modifier.padding(12.dp)) {
        if (reason == LocalRouterSyncReason.ACCOUNT) {
            Text(MkStrings.localRouterSyncAccountRequired, fontSize = 14.sp)
            Spacer(Modifier.height(6.dp))
            Text(MkStrings.localRouterSyncAccountTitle, fontSize = 13.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(MkStrings.localRouterSyncAccountHint, fontSize = 12.sp)
        } else {
            Text(MkStrings.localRouterSyncFailed, fontSize = 14.sp)
            Spacer(Modifier.height(6.dp))
            Text(MkStrings.localRouterSyncDeferredHint, fontSize = 12.sp)
        }
    }
}
