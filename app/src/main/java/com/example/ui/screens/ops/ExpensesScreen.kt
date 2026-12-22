package com.example.ui.screens.ops

import android.content.Context
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import com.example.i18n.MkStrings
import com.example.ui.components.AppFeedback
import com.example.ui.theme.CairoFontFamily
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private const val EXPENSES_PREFS = "netcraft_expenses_prefs"
private const val EXPENSES_KEY = "entries_json"

private data class OpsExpense(
    val id: String,
    val description: String,
    val category: String,
    val amount: Double,
    val date: String,
    val payment: String
)

private fun loadExpenses(context: Context): List<OpsExpense> {
    val raw = context.getSharedPreferences(EXPENSES_PREFS, Context.MODE_PRIVATE)
        .getString(EXPENSES_KEY, null) ?: return emptyList()
    return try {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    OpsExpense(
                        id = o.optString("id", UUID.randomUUID().toString()),
                        description = o.optString("description", "-"),
                        category = o.optString("category", MkStrings.expenseCategoryOther),
                        amount = o.optDouble("amount", 0.0),
                        date = o.optString("date", "-"),
                        payment = o.optString("payment", "نقدي")
                    )
                )
            }
        }
    } catch (_: Throwable) {
        emptyList()
    }
}

private fun saveExpenses(context: Context, list: List<OpsExpense>) {
    val arr = JSONArray()
    list.forEach { e ->
        arr.put(
            JSONObject()
                .put("id", e.id)
                .put("description", e.description)
                .put("category", e.category)
                .put("amount", e.amount)
                .put("date", e.date)
                .put("payment", e.payment)
        )
    }
    context.getSharedPreferences(EXPENSES_PREFS, Context.MODE_PRIVATE)
        .edit { putString(EXPENSES_KEY, arr.toString()) }
}

/**
 * شاشة «المصروفات» — دفتر مصروفات محفوظ محلياً على الجهاز (SharedPreferences/JSON)
 * بدون الحاجة لتعديل مخطط Room أو فقدان البيانات عند الخروج.
 */
@Composable
fun ExpensesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val numFmt = remember { NumberFormat.getNumberInstance(Locale.US) }
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }

    val categories = remember {
        listOf(
            MkStrings.expenseCategoryElectricity,
            MkStrings.expenseCategoryInternet,
            MkStrings.expenseCategoryRent,
            MkStrings.expenseCategorySalaries,
            MkStrings.expenseCategoryEquipment,
            MkStrings.expenseCategoryMaintenance,
            MkStrings.expenseCategoryOther
        )
    }

    var filter by remember { mutableStateOf(MkStrings.expenseCategoryAll) }
    var showDialog by remember { mutableStateOf(false) }
    var expenses by remember { mutableStateOf(loadExpenses(context)) }

    var desc by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(today) }
    var payment by remember { mutableStateOf("نقدي") }
    var newCategory by remember { mutableStateOf(categories.first()) }

    val shown = remember(expenses, filter) {
        if (filter == MkStrings.expenseCategoryAll) expenses
        else expenses.filter { it.category == filter }
    }
    val totalShown = remember(shown) { shown.sumOf { it.amount } }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
        ) {
            OpsScreenHeader(title = MkStrings.navExpenses, onBack = onBack)
            Spacer(Modifier.height(6.dp))

            OpsStatCard(
                label = "إجمالي المصروفات المعروضة (${shown.size})",
                value = numFmt.format(totalShown),
                icon = Icons.Outlined.ReceiptLong,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            Text(
                text = MkStrings.expenseFilters,
                fontFamily = CairoFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                (listOf(MkStrings.expenseCategoryAll) + categories).forEach { cat ->
                    FilterChip(
                        selected = filter == cat,
                        onClick = { filter = cat },
                        label = { Text(cat, fontFamily = CairoFontFamily, fontSize = 12.sp) }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            if (shown.isEmpty()) {
                OpsSectionCard(title = MkStrings.expenseEmpty) {
                    Text(
                        text = "اضغط زر «${MkStrings.expenseAddEntry}» لتسجيل أول مصروف — يتم حفظه تلقائياً على الجهاز.",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                shown.forEach { e ->
                    OpsSectionCard(title = e.description) {
                        OpsInfoRow(MkStrings.expenseColCategory, e.category)
                        OpsInfoRow(MkStrings.expenseColAmount, numFmt.format(e.amount))
                        OpsInfoRow(MkStrings.expenseColDate, e.date)
                        OpsInfoRow(MkStrings.expenseColPayment, e.payment)
                        Row(
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            IconButton(onClick = {
                                val updated = expenses.filterNot { it.id == e.id }
                                expenses = updated
                                saveExpenses(context, updated)
                                AppFeedback.info("تم حذف المصروف")
                            }) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = "حذف",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }

            Spacer(Modifier.height(80.dp))
        }

        ExtendedFloatingActionButton(
            onClick = {
                desc = ""
                amount = ""
                date = today
                payment = "نقدي"
                newCategory = categories.first()
                showDialog = true
            },
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text(MkStrings.expenseAddEntry, fontFamily = CairoFontFamily) },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        )
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(MkStrings.expenseAddEntry, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text(MkStrings.expenseDescription, fontFamily = CairoFontFamily) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text(MkStrings.expenseAmount, fontFamily = CairoFontFamily) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text(MkStrings.expenseDate, fontFamily = CairoFontFamily) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = payment,
                        onValueChange = { payment = it },
                        label = { Text(MkStrings.expenseColPayment, fontFamily = CairoFontFamily) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        categories.forEach { c ->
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
                    val parsedAmount = amount.replace(",", "").trim().toDoubleOrNull() ?: 0.0
                    if (desc.isBlank()) {
                        AppFeedback.error("أدخل وصف المصروف")
                        return@TextButton
                    }
                    val entry = OpsExpense(
                        id = UUID.randomUUID().toString(),
                        description = desc.trim(),
                        category = newCategory,
                        amount = parsedAmount,
                        date = date.ifBlank { today },
                        payment = payment.ifBlank { "نقدي" }
                    )
                    val updated = listOf(entry) + expenses
                    expenses = updated
                    saveExpenses(context, updated)
                    AppFeedback.success(MkStrings.expenseAdded)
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
