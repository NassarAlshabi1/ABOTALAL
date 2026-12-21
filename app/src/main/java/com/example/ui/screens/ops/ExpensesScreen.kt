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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
 * شاشة «المصروفات» — منقولة من استخراج MKCards v2.0.1
 * (المصدر: views.expenses + كتالوج i18n: expense_*).
 * دفتر مصروفات: تصنيفات (كهرباء/إنترنت/إيجار/رواتب/معدات/صيانة/أخرى) + فلترة + إضافة حركة.
 * الحركات محلية للمعاينة؛ الربط مع قاعدة البيانات المحلية لاحقاً.
 */

private data class OpsExpense(
    val description: String,
    val category: String,
    val amount: String,
    val date: String,
    val payment: String
)

private val previewExpenses = listOf(
    OpsExpense("اشتراك إنترنت الشهرية", MkStrings.expenseCategoryInternet, "150,000", "2026-12-01", "نقدي"),
    OpsExpense("فاتورة كهرباء الموقع", MkStrings.expenseCategoryElectricity, "85,000", "2026-12-05", "محفظة"),
    OpsExpense("استبدال هوائي سكتر", MkStrings.expenseCategoryEquipment, "240,000", "2026-12-12", "نقدي")
)

@Composable
fun ExpensesScreen(onBack: () -> Unit) {
    var filter by remember { mutableStateOf(MkStrings.expenseCategoryAll) }
    var showDialog by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }

    val categories = listOf(
        MkStrings.expenseCategoryElectricity,
        MkStrings.expenseCategoryInternet,
        MkStrings.expenseCategoryRent,
        MkStrings.expenseCategorySalaries,
        MkStrings.expenseCategoryEquipment,
        MkStrings.expenseCategoryMaintenance,
        MkStrings.expenseCategoryOther
    )
    var expenses by remember { mutableStateOf(previewExpenses) }
    var desc by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf(categories.first()) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
        ) {
            OpsScreenHeader(title = MkStrings.navExpenses, onBack = onBack)
            OpsPreviewBanner()
            Spacer(Modifier.height(12.dp))

            // الفلترة
            Text(
                text = MkStrings.expenseFilters,
                fontFamily = CairoFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = filter == MkStrings.expenseCategoryAll,
                    onClick = { filter = MkStrings.expenseCategoryAll },
                    label = { Text(MkStrings.expenseCategoryAll, fontFamily = CairoFontFamily, fontSize = 12.sp) }
                )
                FilterChip(
                    selected = filter == MkStrings.expenseCategoryInternet,
                    onClick = { filter = MkStrings.expenseCategoryInternet },
                    label = { Text(MkStrings.expenseCategoryInternet, fontFamily = CairoFontFamily, fontSize = 12.sp) }
                )
                FilterChip(
                    selected = filter == MkStrings.expenseCategoryElectricity,
                    onClick = { filter = MkStrings.expenseCategoryElectricity },
                    label = { Text(MkStrings.expenseCategoryElectricity, fontFamily = CairoFontFamily, fontSize = 12.sp) }
                )
            }
            Spacer(Modifier.height(12.dp))

            val shown = if (filter == MkStrings.expenseCategoryAll) expenses
            else expenses.filter { it.category == filter }

            if (shown.isEmpty()) {
                Text(
                    text = MkStrings.expenseEmpty,
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                shown.forEach { e ->
                    OpsSectionCard(title = e.description) {
                        OpsInfoRow(MkStrings.expenseColCategory, e.category)
                        OpsInfoRow(MkStrings.expenseColAmount, e.amount)
                        OpsInfoRow(MkStrings.expenseColDate, e.date)
                        OpsInfoRow(MkStrings.expenseColPayment, e.payment)
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }

            feedback?.let {
                Text(
                    text = it,
                    fontFamily = CairoFontFamily,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(72.dp))
        }

        ExtendedFloatingActionButton(
            onClick = { showDialog = true },
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text(MkStrings.expenseAddEntry, fontFamily = CairoFontFamily) },
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.BottomStart)
                .padding(16.dp)
        )
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(MkStrings.expenseAddEntry, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text(MkStrings.expenseDescription, fontFamily = CairoFontFamily) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text(MkStrings.expenseAmount, fontFamily = CairoFontFamily) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text(MkStrings.expenseDate, fontFamily = CairoFontFamily) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        categories.take(4).forEach { c ->
                            FilterChip(
                                selected = newCategory == c,
                                onClick = { newCategory = c },
                                label = { Text(c, fontFamily = CairoFontFamily, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    expenses = listOf(OpsExpense(desc.ifBlank { "-" }, newCategory, amount.ifBlank { "0" }, date.ifBlank { "-" }, "-")) + expenses
                    feedback = MkStrings.expenseAdded
                    showDialog = false
                }) { Text(MkStrings.expenseApply, fontFamily = CairoFontFamily) }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(MkStrings.expenseClear, fontFamily = CairoFontFamily)
                }
            }
        )
    }
}
