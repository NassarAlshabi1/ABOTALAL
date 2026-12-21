package com.alqursan.mkcards.ui.addcards

// معاينة الكرت — يسار أسفل الشاشة
// مطابق: mkcards/ui_flet/views/hotspot_add_cards/template_preview.py :: _TemplatePreview
//   _build_design_preview        -> عناصر التصميم (اسم المستخدم/السر/نقطة البيع/الرقم التسلسلي/
//                                   رقم الدفعة/تاريخ الطبعة/الباركود) + جدول المعلومات
//   _build_default_table_preview -> القالب الافتراضي: اسم الدخول/الوقت/السعر + سطر التواصل
//   _make_qr_bytes               -> باركود معاينة أسود على أبيض
//   _plan_context                -> سياق الباقة (الوقت/الصلاحية/التحميل/السعر/العمولة)

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alqursan.mkcards.i18n.MkStrings
import com.alqursan.mkcards.ui.components.SectionHeader
import com.alqursan.mkcards.ui.theme.MkColors

/** عناصر التصميم القابلة للسحب — نفس أسماء design_el_* في الأصل */
data class DesignElements(
    val showUsername: Boolean = true,
    val showPassword: Boolean = true,
    val showUsernamePassword: Boolean = false, // design_el_username_password
    val showSalePoint: Boolean = false,
    val showSerialNumber: Boolean = false,
    val showBatchNumber: Boolean = false,
    val showPrintDate: Boolean = false,
    val showQr: Boolean = false,
    val showLoginUrl: Boolean = false,
    val showInfoTable: Boolean = true,
)

@Composable
fun TemplatePreview(
    plan: MkPlan?,
    designName: String,               // Default_Design افتراضياً
    elements: DesignElements,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(MkStrings.hotspotTemplateTitle, hint = null)
        Spacer(Modifier.height(8.dp))

        Surface(
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            color = MkColors.White,
            modifier = Modifier.fillMaxWidth().aspectRatio(1.586f), // نسبة A4 لاندسكيب للكرت
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(10.dp),
            ) {
                Text(
                    designName,
                    fontSize = 11.sp,
                    color = MkColors.Gray,
                    modifier = Modifier.align(Alignment.Start),
                )
                Spacer(Modifier.height(6.dp))

                if (elements.showQr) {
                    // _make_qr_bytes: مربع أسود على أبيض كبديل بصري للباركود في المعاينة
                    androidx.compose.foundation.layout.Box(
                        Modifier
                            .height(34.dp)
                            .aspectRatio(1f)
                            .background(Color.Black, RoundedCornerShape(2.dp)),
                    )
                    Spacer(Modifier.height(6.dp))
                }

                if (elements.showUsernamePassword || (elements.showUsername && elements.showPassword)) {
                    Text("100001 / PASS001", fontSize = 14.sp,
                        fontWeight = FontWeight.Bold, color = Color.Black)
                    Spacer(Modifier.height(6.dp))
                } else {
                    if (elements.showUsername)
                        Text("100001", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    if (elements.showPassword)
                        Text("PASS001", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                }
                if (elements.showSerialNumber) Text("100001", fontSize = 11.sp, color = Color.Black)
                if (elements.showBatchNumber) Text("#0001", fontSize = 11.sp, color = Color.Black)
                if (elements.showPrintDate) Text("2024/01/01", fontSize = 11.sp, color = Color.Black)
                if (elements.showSalePoint) Text(MkStrings.designElSalePoint, fontSize = 11.sp, color = Color.Black)
                if (elements.showLoginUrl) Text("http://192.168.88.1/login", fontSize = 10.sp, color = MkColors.Blue)

                Spacer(Modifier.height(8.dp))

                if (elements.showInfoTable) {
                    InfoTable(plan)
                } else {
                    DefaultTablePreview(plan)
                }
            }
        }
    }
}

/** جدول المعلومات — add_info_table: الوقت/الصلاحية/التحميل + السعر */
@Composable
private fun InfoTable(plan: MkPlan?) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .background(Color(0xFFF2F5F8), RoundedCornerShape(6.dp))
            .padding(6.dp),
    ) {
        InfoRow(MkStrings.planTimeHm, plan?.timeHours?.let { "$it س" } ?: "—")
        InfoRow(MkStrings.planValidity, plan?.validityDays?.let { "$it ي" } ?: "—")
        InfoRow(MkStrings.hotspotLimitsDownloadValue, plan?.downloadGb?.let { "${MkFormat.number(it)} ج" } ?: "—")
        InfoRow(MkStrings.planSalePrice, plan?.price?.let { MkFormat.number(it) } ?: "—")
    }
}

/** القالب الافتراضي — _build_default_table_preview (اسم الدخول + السعر/الوقت + التواصل) */
@Composable
private fun DefaultTablePreview(plan: MkPlan?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        InfoRow(MkStrings.hotspotTemplateUsername, "100001")
        InfoRow(MkStrings.hotspotTemplateTime, plan?.timeHours?.let { "$it" } ?: MkStrings.hotspotTemplateValueDemo)
        InfoRow(MkStrings.hotspotTemplatePrice, plan?.price?.let { MkFormat.number(it) } ?: MkStrings.hotspotTemplateValueDemo)
        Text(
            MkStrings.hotspotTemplateSupport + " : 770168083",
            fontSize = 10.sp, color = MkColors.Gray,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp)) {
        Text(label, fontSize = 11.sp, color = MkColors.Gray, modifier = Modifier.weight(1f))
        Text(value, fontSize = 11.sp, color = Color.Black, modifier = Modifier.weight(1f))
    }
}
