package com.alqursan.mkcards.ui.addcards

// جدول آخر الدفعات — يسار أعلى الشاشة
// مطابق: mkcards/ui_flet/views/hotspot_add_cards/recent_batches_table.py :: _RecentBatchesTable
//   build          -> العنوان + التحميل + التصفية حسب الراوتر المحدد
//   _build_content -> الجدول: الدفعة/الخطة/التاريخ/العدد/الحالة + شارة الدفعة المستعجلة
//   _pagination    -> صفحات الجدول (10 صفوف في الأصل)
//   _select_batch  -> اختيار الدفعة لدمجها مع قسم التسجيل

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alqursan.mkcards.i18n.MkStrings
import com.alqursan.mkcards.ui.components.SectionHeader
import com.alqursan.mkcards.ui.theme.MkColors

private const val ROWS_PER_PAGE = 10

@Composable
fun RecentBatchesTable(
    title: String,                       // hotspot_recent_prints_title
    batches: List<MkBatch>,
    selectedBatchId: String?,
    onSelectBatch: (MkBatch) -> Unit,
    loading: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(title, hint = null)
        Spacer(Modifier.height(8.dp))

        if (loading) {
            Text(MkStrings.loadingData, style = MaterialTheme.typography.bodySmall)
            return@Column
        }
        if (batches.isEmpty()) {
            // batches_empty / dashboard_no_recent_batches
            Text(
                MkStrings.batchesEmpty,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 16.dp),
            )
            return@Column
        }

        // الجدول الأفقي قابل للسحب كما في الأصل
        Column(
            modifier = Modifier.horizontalScroll(rememberScrollState()).fillMaxWidth(),
        ) {
            BatchHeaderRow()
            batches.take(ROWS_PER_PAGE).forEach { b ->
                BatchRow(
                    batch = b,
                    selected = b.id == selectedBatchId,
                    onClick = { onSelectBatch(b) },
                )
            }
        }

        // _pagination: أزرار الصفحات (مبسّطة هنا — الصفحة الواحدة تكفي للمجموعة الأولى)
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        ) {
            OutlinedButton(onClick = {}) { Text("«") }
            Spacer(Modifier.width(6.dp))
            OutlinedButton(onClick = {}) { Text("1") }
            Spacer(Modifier.width(6.dp))
            OutlinedButton(onClick = {}) { Text("»") }
        }
    }
}

@Composable
private fun BatchHeaderRow() {
    Row(modifier = Modifier.padding(vertical = 6.dp)) {
        listOf(
            MkStrings.hotspotTableBatch,
            MkStrings.hotspotTablePlan,
            MkStrings.hotspotTableDate,
            MkStrings.hotspotTableCount,
            MkStrings.advancedBatchStatus,
        ).forEach {
            Text(
                it,
                fontSize = 13.sp,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(110.dp),
            )
        }
    }
}

@Composable
private fun BatchRow(batch: MkBatch, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
        else MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
    ) {
        Row(modifier = Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.width(110.dp)) {
                if (batch.isUrgent) {
                    // شارة الدفعة المستعجلة (list_urgent_batch_ids) — لونها من ثوابت الأصل
                    androidx.compose.foundation.layout.Box(
                        Modifier
                            .width(8.dp)
                            .height(8.dp)
                            .background(MkColors.BadgePink, RoundedCornerShape(4.dp)),
                    )
                    Spacer(Modifier.width(4.dp))
                }
                Text(batch.batchNumber ?: batch.id, fontSize = 13.sp)
            }
            Text(batch.planName, fontSize = 13.sp, modifier = Modifier.width(110.dp))
            Text(batch.createdAt ?: "—", fontSize = 13.sp, modifier = Modifier.width(110.dp))
            Text(batch.count.toString(), fontSize = 13.sp, modifier = Modifier.width(110.dp))
            Text(batch.status ?: "—", fontSize = 13.sp, modifier = Modifier.width(110.dp))
        }
    }
}
