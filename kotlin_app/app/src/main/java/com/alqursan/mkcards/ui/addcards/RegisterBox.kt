package com.alqursan.mkcards.ui.addcards

// قسم التسجيل + إجراءات فتح/طباعة PDF — القسم الثاني في العمود الأيمن
// مطابق: mkcards/ui_flet/views/hotspot_add_cards/register_box.py :: _RegisterBox
//   _build_record_rows          -> صفّا التسجيل (دفعة جديدة / دفعة سابقة برقم)
//   _build_note_and_actions_row -> ملاحظة + فتح مجلد الإخراج + تصدير PDF
//   _open_output_dir / _render_selected_pdf
// ملاحظة: في الأصل لا يوجد عنوان قسم مستقل هنا؛ الصفوف تُبنى مباشرة.

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alqursan.mkcards.i18n.MkStrings

enum class RecordMode { NEW_BATCH, EXISTING_BATCH }

@Composable
fun RegisterBox(
    recordMode: RecordMode,
    onRecordModeChange: (RecordMode) -> Unit,
    existingBatchId: String,
    onExistingBatchIdChange: (String) -> Unit,
    note: String,
    onNoteChange: (String) -> Unit,
    onOpenOutputDir: () -> Unit,
    onRenderPdf: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Spacer(Modifier.height(4.dp))

        // صفّا التسجيل — _build_new_record_row / _build_existing_record_row
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = recordMode == RecordMode.NEW_BATCH,
                onClick = { onRecordModeChange(RecordMode.NEW_BATCH) },
            )
            Text(MkStrings.hotspotRecordNewBatch, style = MaterialTheme.typography.bodyMedium)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = recordMode == RecordMode.EXISTING_BATCH,
                onClick = { onRecordModeChange(RecordMode.EXISTING_BATCH) },
            )
            Text(MkStrings.hotspotRecordExistingBatch, style = MaterialTheme.typography.bodyMedium)
        }
        if (recordMode == RecordMode.EXISTING_BATCH) {
            OutlinedTextField(
                value = existingBatchId,
                onValueChange = onExistingBatchIdChange,
                label = { Text(MkStrings.hotspotTableBatch) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            )
        }

        // الملاحظة — _build_note_row (hotspot_note)
        OutlinedTextField(
            value = note,
            onValueChange = onNoteChange,
            label = { Text(MkStrings.hotspotNote) },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )

        // الإجراءات — _build_actions_row (hotspot_open_output_dir + render_pdf)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 8.dp)) {
            OutlinedButton(onClick = onOpenOutputDir, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.FolderOpen, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(MkStrings.hotspotOpenOutputDir)
            }
            OutlinedButton(onClick = onRenderPdf, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(MkStrings.renderPdf)
            }
        }
    }
}
