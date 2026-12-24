package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.cards.ParallelBatchConfig
import com.example.domain.cards.ParallelBatchPhase
import com.example.domain.cards.ParallelBatchProgress
import com.example.ui.theme.CairoFontFamily

/**
 * Shared controls for parallel card creation: session-count selector
 * (1..8, locked while a batch runs) and throttled progress with a real
 * cancel button. Cancelling aborts the pool sessions; the batch journal
 * stays resumable, which the caption states honestly.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParallelSessionSelector(
    sessions: Int,
    enabled: Boolean,
    onSessionsChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "جلسات الإنشاء المتوازية: $sessions",
            fontFamily = CairoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            (ParallelBatchConfig.MIN_SESSIONS..ParallelBatchConfig.MAX_SESSIONS).forEach { count ->
                FilterChip(
                    selected = sessions == count,
                    onClick = { onSessionsChange(count) },
                    enabled = enabled,
                    label = { Text(count.toString(), fontFamily = CairoFontFamily) }
                )
            }
        }
        Text(
            text = "كل جلسة تسجيل دخول API إضافي يجهد معالج الراوتر. الافتراضي جلستان " +
                "مناسب للراوتر الضعيف؛ لا تزد عن ذلك إلا بعد قياس الحمل (/tool profile) " +
                "أثناء دفعة تجريبية صغيرة.",
            fontFamily = CairoFontFamily,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ParallelBatchProgressBar(
    progress: ParallelBatchProgress?,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (progress != null) {
            val phaseText = when (progress.phase) {
                ParallelBatchPhase.ADDING -> "إنشاء الكروت"
                ParallelBatchPhase.ASSIGNING -> "ربط الباقات"
                ParallelBatchPhase.DONE -> "اكتملت الدفعة"
            }
            Text(
                text = "$phaseText: عولج ${(progress.settled + progress.createdAwaitingProfile).coerceAtMost(progress.total)} من ${progress.total} " +
                    "(جاهز ${progress.linked}، فاشل ${progress.failed}" +
                    if (progress.createdAwaitingProfile > 0) {
                        "، بانتظار الربط ${progress.createdAwaitingProfile}"
                    } else {
                        ""
                    } +
                    ") — %${(progress.fraction * 100).toInt()}",
                fontFamily = CairoFontFamily,
                fontSize = 12.sp
            )
            LinearProgressIndicator(
                progress = { progress.fraction },
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (progress != null && progress.phase != ParallelBatchPhase.DONE) OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
            Text(
                "إلغاء الدفعة (تبقى قابلة للاستئناف من سجلها دون تكرار)",
                fontFamily = CairoFontFamily,
                fontSize = 12.sp
            )
        }
    }
}
