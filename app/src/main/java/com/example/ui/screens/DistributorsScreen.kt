package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.DistributorEntity
import com.example.domain.distributor.DistributorLedger
import com.example.ui.components.AppFeedback
import com.example.ui.components.CardSection
import com.example.ui.components.CardStepHeader
import com.example.ui.components.CardSummaryItem
import com.example.ui.components.CardSummaryStrip
import com.example.ui.components.CardWarningBanner
import com.example.ui.theme.Spacing
import com.example.ui.theme.netCraftColors
import com.example.ui.viewmodel.MikroTikViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Local distributor ledger: custody, collections, expenses, incentives.
 * Device-only by design — no portal account or sync exists yet, and the
 * screen says so instead of implying a server backs these records.
 */
@Composable
fun DistributorsScreen(viewModel: MikroTikViewModel, onBack: () -> Unit) {
    val colors = netCraftColors()
    val distributors by viewModel.distributors.collectAsStateWithLifecycle()
    val allEntries by viewModel.distributorEntries.collectAsStateWithLifecycle()
    var selected by remember { mutableStateOf<DistributorEntity?>(null) }
    var showAddDistributor by remember { mutableStateOf(false) }
    var entryFor by remember { mutableStateOf<DistributorEntity?>(null) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(containerColor = colors.screenBg) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                "الموزعون والمحاسبة",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                            )
                            Text(
                                "دفتر محلي على هذا الجهاز فقط — لا بوابة ولا مزامنة خادم بعد",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                        TextButton(onClick = onBack) { Text("رجوع") }
                    }
                }
                item {
                    val totalOwed = distributors.sumOf { d ->
                        DistributorLedger.summarize(
                            allEntries.filter { it.distributorId == d.id }
                        ).owed
                    }
                    CardSummaryStrip(
                        listOf(
                            CardSummaryItem("موزعون", distributors.size.toString()),
                            CardSummaryItem("إجمالي المستحق عليهم", totalOwed.toString()),
                            CardSummaryItem("قيود", allEntries.size.toString()),
                        )
                    )
                }
                item {
                    Button(
                        onClick = { showAddDistributor = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("إضافة موزع") }
                }
                if (distributors.isEmpty()) {
                    item {
                        CardSection {
                            Text(
                                "لا موزعين بعد. أضف أول موزع مع رصيده الافتتاحي إن وجد، " +
                                    "ثم سجّل عهد الكروت والتحصيل والمصاريف والحوافز كقيود.",
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
                items(distributors, key = { it.id }) { distributor ->
                    val entries = allEntries.filter { it.distributorId == distributor.id }
                    val summary = DistributorLedger.summarize(entries)
                    CardSection(
                        modifier = Modifier.clickable {
                            selected = if (selected?.id == distributor.id) null else distributor
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text(
                                    distributor.name,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                )
                                if (distributor.phone.isNotBlank()) {
                                    Text(distributor.phone, color = colors.textSecondary)
                                }
                            }
                            Text(
                                if (summary.owed >= 0) "عليه ${summary.owed}"
                                else "له ${-summary.owed}",
                                fontWeight = FontWeight.Bold,
                                color = if (summary.owed > 0) colors.error else colors.success,
                            )
                        }
                        CardSummaryStrip(
                            listOf(
                                CardSummaryItem("عهدة", summary.custodyAmount.toString()),
                                CardSummaryItem("كروت عهدة", summary.custodyCards.toString()),
                                CardSummaryItem("محصّل", summary.collected.toString()),
                                CardSummaryItem("مصاريف", summary.expenses.toString()),
                                CardSummaryItem("حوافز", summary.incentives.toString()),
                            )
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            Button(onClick = { entryFor = distributor }) { Text("قيد جديد") }
                            OutlinedButton(
                                onClick = { viewModel.archiveDistributor(distributor.id) }
                            ) { Text("أرشفة") }
                        }
                        if (selected?.id == distributor.id) {
                            if (entries.isEmpty()) {
                                Text("لا قيود بعد", color = colors.textSecondary)
                            }
                            entries.take(30).forEach { entry ->
                                val type = DistributorLedger.typeOf(entry.type)
                                val date = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
                                    .format(Date(entry.createdAtEpochMs))
                                Text(
                                    "${type?.labelAr ?: entry.type}: ${entry.amount}" +
                                        (if (entry.cardCount > 0) " (${entry.cardCount} كرت)" else "") +
                                        " — $date" +
                                        (if (entry.note.isNotBlank()) " — ${entry.note}" else ""),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(Spacing.xl)) }
            }
        }
    }

    if (showAddDistributor) {
        AddDistributorDialog(
            onDismiss = { showAddDistributor = false },
            onConfirm = { name, phone, opening ->
                viewModel.addDistributor(name, phone, opening) { error ->
                    if (error == null) {
                        showAddDistributor = false
                        AppFeedback.success("أُضيف الموزع")
                    } else AppFeedback.error(error)
                }
            },
        )
    }

    entryFor?.let { distributor ->
        AddLedgerEntryDialog(
            distributor = distributor,
            onDismiss = { entryFor = null },
            onConfirm = { type, amount, cards, note, key ->
                viewModel.addDistributorEntry(
                    distributor.id, type, amount, cards, note, key,
                ) { error ->
                    if (error == null) {
                        entryFor = null
                        AppFeedback.success("سُجّل القيد")
                    } else AppFeedback.error(error, long = true)
                }
            },
        )
    }
}

@Composable
private fun AddDistributorDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Int) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var opening by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة موزع", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                CardStepHeader(1, "بيانات الموزع", "الرصيد الافتتاحي هو دين سابق إن وجد")
                OutlinedTextField(name, { name = it }, label = { Text("الاسم") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(phone, { phone = it }, label = { Text("الهاتف (اختياري)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(opening, { opening = it.filter(Char::isDigit) },
                    label = { Text("رصيد افتتاحي عليه (اختياري)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = { onConfirm(name, phone, opening.toIntOrNull() ?: 0) },
            ) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
    )
}

@Composable
private fun AddLedgerEntryDialog(
    distributor: DistributorEntity,
    onDismiss: () -> Unit,
    onConfirm: (DistributorLedger.EntryType, Int, Int, String, String) -> Unit,
) {
    var type by remember { mutableStateOf(DistributorLedger.EntryType.CUSTODY) }
    var amount by remember { mutableStateOf("") }
    var cards by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    // One idempotency key per form opening: double taps insert once.
    val idempotencyKey = remember { "entry:${UUID.randomUUID()}" }
    val amountInt = amount.toIntOrNull() ?: 0
    val cardsInt = cards.toIntOrNull() ?: 0
    val error = DistributorLedger.validateEntry(type, amountInt, cardsInt)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("قيد جديد — ${distributor.name}", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                CardStepHeader(1, "نوع القيد والمبلغ", "الاتجاه من النوع، والمبلغ دائماً موجب")
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    listOf(
                        DistributorLedger.EntryType.CUSTODY,
                        DistributorLedger.EntryType.COLLECTION,
                    ).forEach { t ->
                        FilterChip(
                            selected = type == t, onClick = { type = t },
                            label = { Text(t.labelAr) },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    listOf(
                        DistributorLedger.EntryType.EXPENSE,
                        DistributorLedger.EntryType.INCENTIVE,
                    ).forEach { t ->
                        FilterChip(
                            selected = type == t, onClick = { type = t },
                            label = { Text(t.labelAr) },
                        )
                    }
                }
                OutlinedTextField(amount, { amount = it.filter(Char::isDigit) },
                    label = { Text("المبلغ (وحدات كاملة)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                if (type == DistributorLedger.EntryType.CUSTODY) {
                    OutlinedTextField(cards, { cards = it.filter(Char::isDigit) },
                        label = { Text("عدد الكروت المسلمة (اختياري)") },
                        singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                OutlinedTextField(note, { note = it }, label = { Text("ملاحظة (اختياري)") },
                    modifier = Modifier.fillMaxWidth())
                error?.let { if (amount.isNotEmpty()) CardWarningBanner(it) }
                Text(
                    "العهدة تزيد المستحق على الموزع؛ التحصيل والمصروف المعتمد والحافز ينقصونه.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = error == null,
                onClick = { onConfirm(type, amountInt, cardsInt, note, idempotencyKey) },
            ) { Text("تسجيل القيد") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
    )
}
