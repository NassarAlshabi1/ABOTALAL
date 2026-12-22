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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.i18n.MkStrings
import com.example.ui.theme.CairoFontFamily
import com.example.ui.viewmodel.MikroTikViewModel
import java.text.NumberFormat
import java.util.Locale

private data class LivePlanAccounting(
    val plan: String,
    val price: Int,
    val totalCards: Int,
    val usedCards: Int,
    val unusedCards: Int,
    val expiredCards: Int,
    val estimatedSales: Long,
    val inventoryValue: Long
)

/**
 * شاشة «الحسابات المالية» — مربوطة فعلياً ببيانات اليوزرمانجر والدفعات المحفوظة في Room.
 * تحسب المبيعات التقديرية وقيمة المخزون وتوزيع الباقات بناءً على استراتيجية الاحتساب:
 *   0 = عند أول استخدام (الكروت المستخدمة/المنتهية فقط)
 *   1 = عند الإنشاء (كل الكروت المُولَّدة/الموجودة)
 */
@Composable
fun AccountingScreen(
    viewModel: MikroTikViewModel,
    onBack: () -> Unit
) {
    val umUsers by viewModel.userManagerUsers.collectAsStateWithLifecycle()
    val umProfiles by viewModel.userManagerProfiles.collectAsStateWithLifecycle()
    val hotspotUsers by viewModel.hotspotUsers.collectAsStateWithLifecycle()
    val batchHistory by viewModel.batchHistory.collectAsStateWithLifecycle()

    // 0 = عند أول استخدام، 1 = عند الإنشاء
    var strategy by remember { mutableIntStateOf(0) }
    val numFmt = remember { NumberFormat.getNumberInstance(Locale.US) }

    val rows = remember(umUsers, umProfiles, batchHistory, strategy) {
        val priceByProfile = mutableMapOf<String, Int>()
        umProfiles.forEach { priceByProfile[it.name] = it.price }
        batchHistory.forEach { batch ->
            if (!priceByProfile.containsKey(batch.profileName) || (priceByProfile[batch.profileName] ?: 0) == 0) {
                priceByProfile[batch.profileName] = batch.pricePerCard
            }
        }

        val allProfileNames = (umProfiles.map { it.name } + umUsers.map { it.profile })
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()

        allProfileNames.map { name ->
            val cards = umUsers.filter { it.profile == name }
            val price = priceByProfile[name] ?: 0
            val expired = cards.count { it.isConfirmedExpired }
            val used = cards.count { it.uptimeUsed.isNotBlank() && it.uptimeUsed != "0s" }
            val unused = (cards.size - used).coerceAtLeast(0)
            val salesCount = if (strategy == 0) used else cards.size
            val estimatedSales = salesCount.toLong() * price.toLong()
            val inventoryValue = unused.toLong() * price.toLong()
            LivePlanAccounting(
                plan = name,
                price = price,
                totalCards = cards.size,
                usedCards = used,
                unusedCards = unused,
                expiredCards = expired,
                estimatedSales = estimatedSales,
                inventoryValue = inventoryValue
            )
        }
    }

    val totalEstimatedSales = remember(rows) { rows.sumOf { it.estimatedSales } }
    val totalInventoryValue = remember(rows) { rows.sumOf { it.inventoryValue } }
    val totalBatchCards = remember(batchHistory) { batchHistory.sumOf { it.count } }
    val totalBatchValue = remember(batchHistory) {
        batchHistory.sumOf { it.count.toLong() * it.pricePerCard.toLong() }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
        ) {
            OpsScreenHeader(title = MkStrings.navAccounting, onBack = onBack)
            Spacer(Modifier.height(4.dp))

            Text(
                text = MkStrings.hotspotAccountingSubtitle,
                fontFamily = CairoFontFamily,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OpsStatCard(
                    label = MkStrings.hotspotAccountingEstimatedSales,
                    value = numFmt.format(totalEstimatedSales),
                    icon = Icons.Outlined.Paid,
                    modifier = Modifier.weight(1f)
                )
                OpsStatCard(
                    label = MkStrings.hotspotAccountingInventoryValue,
                    value = numFmt.format(totalInventoryValue),
                    icon = Icons.Outlined.AccountBalanceWallet,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OpsStatCard(
                    label = "قيمة الدفعات المحفوظة",
                    value = numFmt.format(totalBatchValue),
                    icon = Icons.Outlined.TrendingUp,
                    modifier = Modifier.weight(1f)
                )
                OpsStatCard(
                    label = "كروت الدفعات / هوتسبوت",
                    value = "$totalBatchCards / ${hotspotUsers.size}",
                    icon = Icons.Outlined.Savings,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(14.dp))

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

            OpsSectionCard(title = MkStrings.hotspotAccountingDetailsTitle) {
                Text(
                    text = MkStrings.hotspotAccountingDetailsSubtitle
                        .replace("{count}", rows.size.toString()),
                    fontFamily = CairoFontFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                if (rows.isEmpty()) {
                    Text(
                        text = "لا توجد باقات أو كروت يوزرمانجر مزامَنة بعد. اتصل بالراوتر وحدّث البيانات.",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(MkStrings.hotspotAccountingColPlan, fontFamily = CairoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(2f))
                        Text(MkStrings.hotspotAccountingTotalCards, fontFamily = CairoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                        Text(MkStrings.hotspotAccountingUsedCards, fontFamily = CairoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                        Text(MkStrings.hotspotAccountingExpiredCards, fontFamily = CairoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(6.dp))
                    rows.forEach { p ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {
                            Column(modifier = Modifier.weight(2f)) {
                                Text(p.plan, fontFamily = CairoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    "السعر: ${numFmt.format(p.price)} • المبيعات: ${numFmt.format(p.estimatedSales)}",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(p.totalCards.toString(), fontFamily = CairoFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                            Text(p.usedCards.toString(), fontFamily = CairoFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                            Text(p.expiredCards.toString(), fontFamily = CairoFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
