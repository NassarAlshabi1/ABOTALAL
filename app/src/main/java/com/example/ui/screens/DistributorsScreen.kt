package com.example.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.DistributorEntity
import com.example.data.local.LedgerEntryEntity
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
 *
 * Money is Long minor units (100 = 1.00) in the app's pricing currency;
 * amounts are typed as plain decimals (fractions and Arabic digits are
 * accepted, anything else is rejected with an explanation, never silently
 * rewritten). Totals never net creditors against debtors, and archived
 * distributors stay visible in their own section with their balances.
 */
@Composable
fun DistributorsScreen(viewModel: MikroTikViewModel, onBack: () -> Unit) {
    val colors = netCraftColors()
    val distributors by viewModel.distributors.collectAsStateWithLifecycle()
    val archived by viewModel.archivedDistributors.collectAsStateWithLifecycle()
    val allEntries by viewModel.distributorEntries.collectAsStateWithLifecycle()
    val saving by viewModel.ledgerSaving.collectAsStateWithLifecycle()
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var showAddDistributor by rememberSaveable { mutableStateOf(false) }
    var entryFor by remember { mutableStateOf<DistributorEntity?>(null) }
    var archiveFor by remember { mutableStateOf<DistributorEntity?>(null) }
    var reverseFor by remember { mutableStateOf<LedgerEntryEntity?>(null) }
    var correctFor by remember { mutableStateOf<LedgerEntryEntity?>(null) }

    fun summaryOf(distributor: DistributorEntity) = DistributorLedger.summarize(
        allEntries.filter { it.distributorId == distributor.id }
    )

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
                    val totals = DistributorLedger.totals(distributors.map(::summaryOf))
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        CardSummaryStrip(
                            listOf(
                                CardSummaryItem("موزعون", distributors.size.toString()),
                                CardSummaryItem(
                                    "المستحق عليهم",
                                    DistributorLedger.formatMinor(totals.owedByDistributors),
                                ),
                                CardSummaryItem(
                                    "المستحق لهم",
                                    DistributorLedger.formatMinor(totals.owedToDistributors),
                                ),
                            )
                        )
                        if (totals.unknownEntries > 0) {
                            CardWarningBanner(
                                "${totals.unknownEntries} قيداً بنوع غير معروف لا يدخل في " +
                                    "الإجمالي؛ راجع قيود الموزعين قبل الاعتماد على الرصيد."
                            )
                        }
                    }
                }
                item {
                    Button(
                        onClick = { showAddDistributor = true },
                        enabled = !saving,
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
                    DistributorCard(
                        distributor = distributor,
                        entries = allEntries.filter { it.distributorId == distributor.id },
                        summary = summaryOf(distributor),
                        expanded = selectedId == distributor.id,
                        saving = saving,
                        onToggle = {
                            selectedId =
                                if (selectedId == distributor.id) null else distributor.id
                        },
                        onNewEntry = { entryFor = distributor },
                        onArchive = { archiveFor = distributor },
                        onRestore = null,
                        onReverse = { reverseFor = it },
                        onCorrect = { correctFor = it },
                    )
                }
                if (archived.isNotEmpty()) {
                    item {
                        val totals = DistributorLedger.totals(archived.map(::summaryOf))
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            Text(
                                "المؤرشفون (${archived.size}) — أرصدتهم محفوظة ولا تُحذف",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                            )
                            CardSummaryStrip(
                                listOf(
                                    CardSummaryItem(
                                        "عليهم (مؤرشف)",
                                        DistributorLedger.formatMinor(
                                            totals.owedByDistributors
                                        ),
                                    ),
                                    CardSummaryItem(
                                        "لهم (مؤرشف)",
                                        DistributorLedger.formatMinor(
                                            totals.owedToDistributors
                                        ),
                                    ),
                                )
                            )
                        }
                    }
                    items(archived, key = { "archived-${it.id}" }) { distributor ->
                        DistributorCard(
                            distributor = distributor,
                            entries = allEntries.filter {
                                it.distributorId == distributor.id
                            },
                            summary = summaryOf(distributor),
                            expanded = selectedId == distributor.id,
                            saving = saving,
                            onToggle = {
                                selectedId =
                                    if (selectedId == distributor.id) null
                                    else distributor.id
                            },
                            onNewEntry = null,
                            onArchive = null,
                            onRestore = {
                                viewModel.unarchiveDistributor(distributor.id) { error ->
                                    if (error == null) {
                                        AppFeedback.success("استُعيد الموزع من الأرشيف")
                                    } else AppFeedback.error(error, long = true)
                                }
                            },
                            onReverse = { reverseFor = it },
                            onCorrect = { correctFor = it },
                        )
                    }
                }
                item { Spacer(Modifier.height(Spacing.xl)) }
            }
        }
    }

    if (showAddDistributor) {
        AddDistributorDialog(
            saving = saving,
            onDismiss = { showAddDistributor = false },
            onConfirm = { name, phone, openingMinor, openingIsCredit, key ->
                viewModel.addDistributor(name, phone, openingMinor, openingIsCredit, key) { error ->
                    if (error == null) {
                        showAddDistributor = false
                        AppFeedback.success("أُضيف الموزع")
                    } else AppFeedback.error(error, long = true)
                }
            },
        )
    }

    entryFor?.let { distributor ->
        AddLedgerEntryDialog(
            distributor = distributor,
            saving = saving,
            onDismiss = { entryFor = null },
            onConfirm = { type, amountMinor, cards, note, key ->
                viewModel.addDistributorEntry(
                    distributor.id, type, amountMinor, cards, note, key,
                ) { error ->
                    if (error == null) {
                        entryFor = null
                        AppFeedback.success("سُجّل القيد")
                    } else AppFeedback.error(error, long = true)
                }
            },
        )
    }

    archiveFor?.let { distributor ->
        val summary = summaryOf(distributor)
        AlertDialog(
            onDismissRequest = { archiveFor = null },
            title = { Text("أرشفة ${distributor.name}؟", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    balanceText(summary.owed) +
                        "\nالأرشفة لا تحذف شيئاً: يبقى الموزع وقيوده ورصيده في قسم " +
                        "المؤرشفين ويمكن استعادته، لكن لا تُسجَّل له قيود جديدة وهو مؤرشف."
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !saving,
                    onClick = {
                        viewModel.archiveDistributor(distributor.id) { error ->
                            if (error == null) {
                                archiveFor = null
                                AppFeedback.success("أُرشف الموزع، ورصيده محفوظ في المؤرشفين")
                            } else AppFeedback.error(error, long = true)
                        }
                    },
                ) { Text("أرشفة") }
            },
            dismissButton = {
                TextButton(onClick = { archiveFor = null }) { Text("إلغاء") }
            },
        )
    }

    reverseFor?.let { entry ->
        AlertDialog(
            onDismissRequest = { reverseFor = null },
            title = { Text("عكس هذا القيد؟", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "${DistributorLedger.labelAr(entry.type)}: " +
                        DistributorLedger.formatMinor(entry.amount) +
                        "\nيُسجَّل قيد عكس يلغي أثره ويبقى الأصل في السجل للتدقيق؛ " +
                        "لا يُحذف أي قيد."
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !saving,
                    onClick = {
                        viewModel.reverseDistributorEntry(entry.id) { error ->
                            if (error == null) {
                                reverseFor = null
                                AppFeedback.success("عُكس القيد")
                            } else AppFeedback.error(error, long = true)
                        }
                    },
                ) { Text("عكس القيد") }
            },
            dismissButton = {
                TextButton(onClick = { reverseFor = null }) { Text("إلغاء") }
            },
        )
    }

    correctFor?.let { entry ->
        CorrectEntryDialog(
            entry = entry,
            saving = saving,
            onDismiss = { correctFor = null },
            onConfirm = { amountMinor, cards, note, key ->
                viewModel.correctDistributorEntry(entry.id, amountMinor, cards, note, key) { error ->
                    if (error == null) {
                        correctFor = null
                        AppFeedback.success("صُحّح القيد")
                    } else AppFeedback.error(error, long = true)
                }
            },
        )
    }
}

private fun balanceText(owedMinor: Long): String = when {
    owedMinor > 0 -> "عليه ${DistributorLedger.formatMinor(owedMinor)}"
    owedMinor < 0 -> "له ${DistributorLedger.formatMinor(-owedMinor)}"
    else -> "رصيده صفر"
}

@Composable
private fun DistributorCard(
    distributor: DistributorEntity,
    entries: List<LedgerEntryEntity>,
    summary: DistributorLedger.Summary,
    expanded: Boolean,
    saving: Boolean,
    onToggle: () -> Unit,
    onNewEntry: (() -> Unit)?,
    onArchive: (() -> Unit)?,
    onRestore: (() -> Unit)?,
    onReverse: (LedgerEntryEntity) -> Unit,
    onCorrect: (LedgerEntryEntity) -> Unit,
) {
    val colors = netCraftColors()
    var showAll by rememberSaveable(distributor.id) { mutableStateOf(false) }
    val reversedIds = remember(entries) { DistributorLedger.reversedEntryIds(entries) }
    CardSection(modifier = Modifier.clickable { onToggle() }) {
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
                balanceText(summary.owed),
                fontWeight = FontWeight.Bold,
                color = if (summary.owed > 0) colors.error else colors.success,
            )
        }
        CardSummaryStrip(
            listOf(
                CardSummaryItem(
                    "عهدة",
                    DistributorLedger.formatMinor(summary.custodyAmount),
                ),
                CardSummaryItem("كروت عهدة", summary.custodyCards.toString()),
                CardSummaryItem(
                    "محصّل",
                    DistributorLedger.formatMinor(summary.collected),
                ),
                CardSummaryItem(
                    "مصاريف",
                    DistributorLedger.formatMinor(summary.expenses),
                ),
                CardSummaryItem(
                    "حوافز",
                    DistributorLedger.formatMinor(summary.incentives),
                ),
            )
        )
        if (summary.unknownEntries > 0) {
            CardWarningBanner(
                "${summary.unknownEntries} قيداً بنوع غير معروف لا يدخل في الرصيد أعلاه."
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            onNewEntry?.let {
                Button(onClick = it, enabled = !saving) { Text("قيد جديد") }
            }
            onArchive?.let {
                OutlinedButton(onClick = it, enabled = !saving) { Text("أرشفة") }
            }
            onRestore?.let {
                OutlinedButton(onClick = it, enabled = !saving) { Text("استعادة") }
            }
        }
        if (expanded) {
            if (entries.isEmpty()) {
                Text("لا قيود بعد", color = colors.textSecondary)
            }
            val visible = if (showAll) entries else entries.take(30)
            visible.forEach { entry ->
                val date = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
                    .format(Date(entry.createdAtEpochMs))
                val isReversal = DistributorLedger.isReversalType(entry.type)
                val isReversed = entry.id in reversedIds
                Column {
                    Text(
                        "${DistributorLedger.labelAr(entry.type)}: " +
                            DistributorLedger.formatMinor(entry.amount) +
                            (if (entry.cardCount > 0) " (${entry.cardCount} كرت)" else "") +
                            (if (isReversed) " — معكوس" else "") +
                            " — $date" +
                            (if (entry.note.isNotBlank()) " — ${entry.note}" else ""),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                    if (!isReversal && !isReversed && entry.amount > 0) {
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            TextButton(
                                onClick = { onCorrect(entry) },
                                enabled = !saving,
                            ) { Text("تصحيح") }
                            TextButton(
                                onClick = { onReverse(entry) },
                                enabled = !saving,
                            ) { Text("عكس") }
                        }
                    }
                }
            }
            if (entries.size > 30) {
                TextButton(onClick = { showAll = !showAll }) {
                    Text(
                        if (showAll) "عرض أحدث 30 قيداً فقط"
                        else "عرض كل القيود (${entries.size})"
                    )
                }
            }
        }
    }
}

@Composable
private fun AddDistributorDialog(
    saving: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Long, Boolean, String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var opening by rememberSaveable { mutableStateOf("") }
    var openingIsCredit by rememberSaveable { mutableStateOf(false) }
    // One idempotency key per form opening (survives rotation): a double
    // tap or retry creates one distributor, never two.
    val idempotencyKey = rememberSaveable { "distributor:${UUID.randomUUID()}" }
    val parsed = if (opening.isBlank()) {
        DistributorLedger.ParsedAmount(0L, null)
    } else {
        DistributorLedger.parseAmountMinor(opening)
    }
    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text("إضافة موزع", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                CardStepHeader(
                    1,
                    "بيانات الموزع",
                    "الرصيد الافتتاحي دين أو مستحق سابق إن وجد، ويُحفظ مع الموزع بعملية واحدة",
                )
                OutlinedTextField(
                    name, { name = it }, label = { Text("الاسم") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    phone, { phone = it }, label = { Text("الهاتف (اختياري)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    FilterChip(
                        selected = !openingIsCredit,
                        onClick = { openingIsCredit = false },
                        label = { Text("الافتتاحي عليه") },
                    )
                    FilterChip(
                        selected = openingIsCredit,
                        onClick = { openingIsCredit = true },
                        label = { Text("الافتتاحي له") },
                    )
                }
                OutlinedTextField(
                    opening, { opening = it },
                    label = { Text("رصيد افتتاحي (اختياري، يقبل الكسور مثل 10.50)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    isError = parsed.errorAr != null,
                    supportingText = parsed.errorAr?.let { error -> { Text(error) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && parsed.minorUnits != null && !saving,
                onClick = {
                    onConfirm(
                        name, phone, parsed.minorUnits ?: 0L,
                        openingIsCredit, idempotencyKey,
                    )
                },
            ) { Text(if (saving) "جارٍ الحفظ…" else "حفظ") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) { Text("إلغاء") }
        },
    )
}

@Composable
private fun AddLedgerEntryDialog(
    distributor: DistributorEntity,
    saving: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (DistributorLedger.EntryType, Long, Long, String, String) -> Unit,
) {
    var typeName by rememberSaveable {
        mutableStateOf(DistributorLedger.EntryType.CUSTODY.name)
    }
    val type = DistributorLedger.typeOf(typeName) ?: DistributorLedger.EntryType.CUSTODY
    var amount by rememberSaveable { mutableStateOf("") }
    var cards by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    // One idempotency key per form opening: double taps insert once.
    val idempotencyKey = rememberSaveable { "entry:${UUID.randomUUID()}" }
    val parsed = DistributorLedger.parseAmountMinor(amount)
    val cardsValue = DistributorLedger.parseCardCount(cards)
    val cardsError = if (cardsValue == null) {
        "عدد الكروت أرقام صحيحة فقط، بحد أقصى ${DistributorLedger.MAX_CARD_COUNT}"
    } else null
    val error = parsed.errorAr ?: cardsError ?: parsed.minorUnits?.let { minor ->
        DistributorLedger.validateEntry(type, minor, cardsValue ?: 0L)
    }
    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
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
                            selected = type == t, onClick = { typeName = t.name },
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
                            selected = type == t, onClick = { typeName = t.name },
                            label = { Text(t.labelAr) },
                        )
                    }
                }
                OutlinedTextField(
                    amount, { amount = it },
                    label = { Text("المبلغ (يقبل الكسور والأرقام العربية، مثل ١٠٫٥٠)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    isError = amount.isNotEmpty() && parsed.errorAr != null,
                    supportingText = if (amount.isNotEmpty()) {
                        parsed.errorAr?.let { e -> { Text(e) } }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                if (type == DistributorLedger.EntryType.CUSTODY) {
                    OutlinedTextField(
                        cards, { cards = it },
                        label = { Text("عدد الكروت المسلمة (اختياري)") },
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        isError = cardsError != null,
                        supportingText = cardsError?.let { e -> { Text(e) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }
                OutlinedTextField(
                    note, { note = it }, label = { Text("ملاحظة (اختياري)") },
                    modifier = Modifier.fillMaxWidth(),
                )
                error?.let { if (amount.isNotEmpty()) CardWarningBanner(it) }
                Text(
                    "العهدة تزيد المستحق على الموزع؛ التحصيل والمصروف المعتمد والحافز ينقصونه. " +
                        "القيد الخاطئ يُصحَّح أو يُعكس لاحقاً ولا يُحذف.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = error == null && !saving,
                onClick = {
                    onConfirm(
                        type, parsed.minorUnits ?: 0L, cardsValue ?: 0L,
                        note, idempotencyKey,
                    )
                },
            ) { Text(if (saving) "جارٍ الحفظ…" else "تسجيل القيد") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) { Text("إلغاء") }
        },
    )
}

@Composable
private fun CorrectEntryDialog(
    entry: LedgerEntryEntity,
    saving: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Long, Long, String, String) -> Unit,
) {
    val baseType = DistributorLedger.baseTypeOf(entry.type)
    var amount by rememberSaveable(entry.id) {
        mutableStateOf(DistributorLedger.formatMinor(entry.amount))
    }
    var cards by rememberSaveable(entry.id) {
        mutableStateOf(if (entry.cardCount > 0) entry.cardCount.toString() else "")
    }
    var note by rememberSaveable(entry.id) { mutableStateOf("") }
    val idempotencyKey = rememberSaveable(entry.id) { "correction:${UUID.randomUUID()}" }
    val parsed = if (amount.isBlank()) {
        DistributorLedger.ParsedAmount(0L, null)
    } else {
        DistributorLedger.parseAmountMinor(amount)
    }
    val cardsValue = DistributorLedger.parseCardCount(cards)
    val error = when {
        parsed.errorAr != null -> parsed.errorAr
        cardsValue == null -> "عدد الكروت أرقام صحيحة فقط"
        else -> parsed.minorUnits?.let { minor ->
            if (minor == 0L) null
            else baseType?.let {
                DistributorLedger.validateEntry(it, minor, cardsValue ?: 0L)
            }
        }
    }
    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = {
            Text(
                "تصحيح: ${DistributorLedger.labelAr(entry.type)}",
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                Text(
                    "يُعكس القيد الخاطئ ويُسجَّل قيد صحيح مكانه بعملية واحدة، " +
                        "ويبقى الأصل في السجل. مبلغ صفر يعني إلغاء القيد نهائياً."
                )
                OutlinedTextField(
                    amount, { amount = it },
                    label = { Text("المبلغ الصحيح (صفر للإلغاء)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    isError = parsed.errorAr != null,
                    supportingText = parsed.errorAr?.let { e -> { Text(e) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                if (baseType == DistributorLedger.EntryType.CUSTODY) {
                    OutlinedTextField(
                        cards, { cards = it },
                        label = { Text("عدد الكروت الصحيح") },
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        isError = cardsValue == null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }
                OutlinedTextField(
                    note, { note = it }, label = { Text("سبب التصحيح (اختياري)") },
                    modifier = Modifier.fillMaxWidth(),
                )
                error?.let { CardWarningBanner(it) }
            }
        },
        confirmButton = {
            TextButton(
                enabled = error == null && !saving,
                onClick = {
                    onConfirm(
                        parsed.minorUnits ?: 0L, cardsValue ?: 0L, note, idempotencyKey,
                    )
                },
            ) { Text(if (saving) "جارٍ الحفظ…" else "تصحيح القيد") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) { Text("إلغاء") }
        },
    )
}
