package com.alqursan.mkcards.ui.designs

// شاشة تصاميم الكروت + المعاينة الحية
// مطابق: mkcards/ui_flet/views/card_designs.py :: _build_card_designs_loaded_view
//   build_preview -> بناء معاينة الكرت اعتماداً على القيم الحالية داخل design
//     - عناصر نصية قابلة للسحب (_text_el) + باركود قابل للسحب (_on_drag_qr)
//     - _preview_sample: بيانات معاينة ثابتة (username/password/serial/qr)
//   _calculate_a4_autofit_local -> ملاءمة A4 تلقائية
//   _sync_linked_plan_dropdowns -> ربط الباقة بالقالب
//   _design_picker + _DesignSelectionField -> اختيار التصميم من القائمة
//   شريط الإعدادات: الأبعاد (card_width_mm/card_height_mm) والخانات (rows/cols) والحواف

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alqursan.mkcards.i18n.MkStrings
import com.alqursan.mkcards.ui.addcards.DesignElements
import com.alqursan.mkcards.ui.theme.MkColors
import kotlin.math.roundToInt

/** عنصر نص في المعاينة — مطابق _text_el (سحب لتغيير الموضع) */
@Composable
private fun DraggableText(
    text: String,
    offset: androidx.compose.ui.unit.IntOffset,
    fontSize: Int,
    onOffsetChange: (androidx.compose.ui.unit.IntOffset) -> Unit,
) {
    Box(
        modifier = Modifier
            .padding(start = offset.x.dp, top = offset.y.dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = { /* _on_drag_end: حفظ الموضع في التصميم */ },
                ) { change, drag ->
                    change.consume()
                    onOffsetChange(
                        androidx.compose.ui.unit.IntOffset(
                            (offset.x + drag.x.roundToInt()).coerceAtLeast(0),
                            (offset.y + drag.y.roundToInt()).coerceAtLeast(0),
                        )
                    )
                }
            },
    ) {
        Text(text, fontSize = fontSize.sp, color = Color.Black, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
    }
}

/**
 * معاينة التصميم الحية — build_preview
 * العينة الثابتة من _preview_sample: username=100001 / password=PASS001 / serial=100001
 */
@Composable
fun CardDesignPreview(
    designName: String,
    cardWidthMm: Int,
    cardHeightMm: Int,
    modifier: Modifier = Modifier,
) {
    var usernameOffset by remember { mutableStateOf(IntOffset(12, 18)) }
    var passwordOffset by remember { mutableStateOf(IntOffset(12, 36)) }
    var qrOffset by remember { mutableStateOf(IntOffset(150, 18)) }

    Column(modifier = modifier.fillMaxSize().padding(12.dp)) {
        Text(designName, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        // لوحة المعاينة — أبعاد الكرت بالمليمتر كما في إعدادات القالب
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height((cardHeightMm * 2.2f).dp)
                .background(MkColors.White, RoundedCornerShape(8.dp))
                .border(1.dp, MkColors.OutlineLight, RoundedCornerShape(8.dp))
                .onGloballyPositioned { /* _estimate_preview_host_size */ },
        ) {
            Column(Modifier.fillMaxSize()) {
                DraggableText(
                    text = "100001", // _preview_sample username
                    offset = usernameOffset,
                    fontSize = 16,
                    onOffsetChange = { usernameOffset = it },
                )
                DraggableText(
                    text = "PASS001", // _preview_sample password
                    offset = passwordOffset,
                    fontSize = 14,
                    onOffsetChange = { passwordOffset = it },
                )
            }
            // الباركود — _on_drag_qr
            Box(
                modifier = Modifier
                    .padding(start = qrOffset.x.dp, top = qrOffset.y.dp)
                    .width(44.dp)
                    .height(44.dp)
                    .background(Color.Black, RoundedCornerShape(2.dp))
                    .pointerInput(Unit) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            qrOffset = IntOffset(
                                (qrOffset.x + drag.x.roundToInt()).coerceAtLeast(0),
                                (qrOffset.y + drag.y.roundToInt()).coerceAtLeast(0),
                            )
                        }
                    },
            )
        }

        Spacer(Modifier.height(12.dp))

        // إعدادات القالب — card_width_mm / card_height_mm / auto fit A4
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = cardWidthMm.toString(),
                onValueChange = { },
                label = { Text(MkStrings.cardWidthMmLabel()) },
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = cardHeightMm.toString(),
                onValueChange = { },
                label = { Text(MkStrings.cardHeightMmLabel()) },
                modifier = Modifier.weight(1f),
            )
            OutlinedButton(onClick = { /* _calculate_a4_autofit_local */ }, modifier = Modifier.height(56.dp)) {
                Text(MkStrings.a4AutoFit)
            }
        }
    }
}

@Composable
private fun cardWidthMmLabel(): String = MkStrings.cardWidthMm

@Composable
private fun cardHeightMmLabel(): String = MkStrings.cardHeightMm

