package com.example.ui.screens.ops

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Paid
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.MkStrings
import com.example.ui.theme.CairoFontFamily

/**
 * شاشة «الحسابات المالية» (حسابات الهوتسبوت) — منقولة من استخراج MKCards v2.0.1
 * (المصدر: views.accounting + views.hotspot_accounting + كتالوج i18n).
 * ملخص مالي تقديري: المبيعات/الربح التقديري/العمولة/قيمة المخزون + توزيع الباقات.
 */

// بيانات معاينة محلية — تُستبدل ببيانات الراوتر عند الربط
private data class OpsPlanAccounting(
    val plan: String,
    val cards: Int,
    val used: Int,
    val unused: Int,
    val expired: Int,
    val sales: String,
    val profit: String
)

private val previewPlans = listOf(
    OpsPlanAccounting("باقة يومية 5G", 120, 88, 24, 8, "1,200,000", "640,000"),
    OpsPlanAccounting("باقة أسبوعية 20G", 60, 31, 21, 8, "1,550,000", "830,000"),
    OpsPlanAccounting("باقة شهرية 80G", 40, 12, 25, 3, "2,400,000", "1,320,000")
)

@Composable
fun AccountingScreen(onBack: () -> Unit) {
    // طريقة احتساب المبيعات: عند أول استخدام / عند الإنشاء
    var strategy by remember { mutableStateOf(0) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
        ) {
            OpsScreenHeader(title = MkStrings.navAccounting, onBack = onBack)
            OpsPreviewBanner()
            Spacer(Modifier.height(12.dp))

            Text(
                text = MkStrings.hotspotAccountingSubtitle,
                fontFamily = CairoFontFamily,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))

            // البطاقات الإحصائية
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OpsStatCard(MkStrings.hotspotAccountingEstimatedSales, "5,150,000", Icons.Outlined.Paid, Modifier.weight(1f))
                OpsStatCard(MkStrings.hotspotAccountingEstimatedProfit, "2,790,000", Icons.Outlined.TrendingUp, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OpsStatCard(MkStrings.hotspotAccountingCommission, "185,000", Icons.Outlined.Savings, Modifier.weight(1f))
                OpsStatCard(MkStrings.hotspotAccountingInventoryValue, "980,000", Icons.Outlined.AccountBalanceWallet, Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))

            // طريقة احتساب المبيعات
            OpsSectionCard(title = MkStrings.hotspotAccountingStrategyTitle) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = strategy == 0,
                        onClick = { strategy = 0 },
                        label = { Text(MkStrings.hotspotAccountingStrategyFirstUse, fontFamily = CairoFontFamily, fontSize = 12.sp) }
                    )
                    FilterChip(
                        selected = strategy == 1,
                        onClick = { strategy = 1 },
                        label = { Text(MkStrings.hotspotAccountingStrategyGeneration, fontFamily = CairoFontFamily, fontSize = 12.sp) }
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = MkStrings.hotspotAccountingStrategyNote,
                    fontFamily = CairoFontFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(14.dp))

            // توزيع الباقات
            OpsSectionCard(title = MkStrings.hotspotAccountingDetailsTitle) {
                Text(
                    text = MkStrings.hotspotAccountingDetailsSubtitle
                        .replace("{count}", previewPlans.size.toString()),
                    fontFamily = CairoFontFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                // رأس الجدول
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(MkStrings.hotspotAccountingColPlan, fontFamily = CairoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(2f))
                    Text(MkStrings.hotspotAccountingTotalCards, fontFamily = CairoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    Text(MkStrings.hotspotAccountingUsedCards, fontFamily = CairoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    Text(MkStrings.hotspotAccountingExpiredCards, fontFamily = CairoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                previewPlans.forEach { p ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Column(modifier = Modifier.weight(2f)) {
                            Text(p.plan, fontFamily = CairoFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                "${MkStrings.hotspotAccountingEstimatedProfit}: ${p.profit}",
                                fontFamily = CairoFontFamily,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(p.cards.toString(), fontFamily = CairoFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                        Text(p.used.toString(), fontFamily = CairoFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                        Text(p.expired.toString(), fontFamily = CairoFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
