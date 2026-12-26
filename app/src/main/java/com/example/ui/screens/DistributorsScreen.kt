package com.example.ui.screens
import com.example.ui.components.capped
import com.example.ui.components.FieldLimits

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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import android.content.Intent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.produceState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.DistributorEntity
import com.example.data.local.DistributorKind
import com.example.core.common.AppDispatchers
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.data.local.DistributorProfilePriceEntity
import com.example.data.local.GeneratedBatchSummary
import com.example.feature.print.SpreadsheetExport
import com.example.data.local.LedgerEntryEntity
import com.example.domain.distributor.DistributorLedger
import com.example.ui.components.AppFeedback
import com.example.ui.components.CardSection
import com.example.ui.components.CardStepHeader
import com.example.ui.components.CardSummaryItem
import com.example.ui.components.CardSummaryStrip
import com.example.ui.components.CardWarningBanner
import com.example.ui.components.designsystem.StatusChip
import com.example.ui.theme.Brand
import com.example.ui.theme.Spacing
import com.example.ui.theme.netCraftColors
import com.example.ui.viewmodel.MikroTikViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.io.File
import java.io.FileOutputStream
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
    val summaryRows by viewModel.distributorSummaries.collectAsStateWithLifecycle()
    val profilePrices by viewModel.distributorProfilePrices
        .collectAsStateWithLifecycle()
    val batchHistory by viewModel.batchHistory.collectAsStateWithLifecycle()
    val cardOutbox by viewModel.cardOutbox.collectAsStateWithLifecycle()
    // Batch -> local outbox state, for each custody entry's movement
    // indicator. No server state exists to show; this is device truth.
    val batchOutboxStates = remember(cardOutbox) {
        cardOutbox.associate { it.batchId to it.state }
    }
    val umProfiles by viewModel.userManagerProfiles.collectAsStateWithLifecycle()
    val hotspotProfiles by viewModel.hotspotProfiles.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val saving by viewModel.ledgerSaving.collectAsStateWithLifecycle()
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var showAddDistributor by rememberSaveable { mutableStateOf(false) }
    var entryFor by remember { mutableStateOf<DistributorEntity?>(null) }
    var archiveFor by remember { mutableStateOf<DistributorEntity?>(null) }
    var reverseFor by remember { mutableStateOf<LedgerEntryEntity?>(null) }
    var correctFor by remember { mutableStateOf<LedgerEntryEntity?>(null) }
    var statementFor by remember { mutableStateOf<DistributorEntity?>(null) }
    var priceFor by remember { mutableStateOf<DistributorEntity?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var typeFilterName by rememberSaveable { mutableStateOf<String?>(null) }
    var balanceFilter by rememberSaveable { mutableStateOf<String?>(null) }
    val ledgerFilter = DistributorLedger.LedgerFilter(
        query = searchQuery,
        typeName = typeFilterName,
        balance = balanceFilter,
    )
    // Grocery points of sale share this ledger; the tab separates
    // lists, totals, export and labels so shop custody never mixes
    // into distributor totals.
    var kindTab by rememberSaveable { mutableStateOf(DistributorKind.DISTRIBUTOR) }
    val isGrocery = kindTab == DistributorKind.GROCERY
    val kindDistributors = distributors.filter { it.kind == kindTab }
    val kindArchived = archived.filter { it.kind == kindTab }

    val exportScope = rememberCoroutineScope()
    var exporting by remember { mutableStateOf(false) }
    fun exportStatement(
        targets: List<DistributorEntity>,
        fileLabel: String,
    ) {
        if (exporting) return
        exporting = true
        exportScope.launch {
            try {
                // Entries load on demand for the export scope only;
                // list state carries SQL summaries, not the ledger.
                val entries = viewModel.loadLedgerEntries(targets.map { it.id })
                if (entries.isEmpty()) {
                    // A header-only XLSX looks like a real empty statement.
                    AppFeedback.error("لا قيود للتصدير في هذا النطاق؛ لم يُنشأ ملف", long = true)
                    return@launch
                }
                // Rows + zip + write off the main thread; write to a
                // unique temp name and only then clear older exports,
                // so a failure keeps the previous file instead of
                // deleting it first and leaving a partial.
                val file = withContext(AppDispatchers.io) {
                    val rows = DistributorLedger.exportRows(targets, entries) { ms ->
                        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(ms))
                    }
                    // Must stay under a file_paths.xml root (exports/) or
                    // FileProvider throws and every export fails; also
                    // inside the repository cache-cleanup scope.
                    val dir = File(context.cacheDir, "exports/distributor")
                    dir.mkdirs()
                    val base = SpreadsheetExport.sanitizeFileNamePart(fileLabel, "ledger")
                    val temp = File(dir, "$base-${System.currentTimeMillis()}.tmp.xlsx")
                    try {
                        FileOutputStream(temp).use { out ->
                            out.write(SpreadsheetExport.xlsx(rows, "دفتر الموزعين"))
                        }
                    } catch (e: Exception) {
                        temp.delete()
                        throw e
                    }
                    val target = File(dir, "$base.xlsx")
                    // Plaintext money exports must not accumulate.
                    dir.listFiles()?.forEach { if (it != temp) it.delete() }
                    if (!temp.renameTo(target)) {
                        temp.copyTo(target, overwrite = true)
                        temp.delete()
                    }
                    target
                }
                val uri = FileProvider.getUriForFile(
                    context, "${context.packageName}.fileprovider", file,
                )
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = SpreadsheetExport.XLSX_MIME_TYPE
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(
                    Intent.createChooser(intent, "مشاركة كشف دفتر الموزعين")
                )
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                AppFeedback.error(
                    "تعذر تصدير الكشف: ${e.message ?: "خطأ غير معروف"}",
                    long = true,
                )
            } finally {
                exporting = false
            }
        }
    }

    // Balances/totals come from SQL aggregation; entries load only
    // for the expanded distributor, a statement, or an export.
    val pricesByDistributor = remember(profilePrices) {
        profilePrices.groupBy { it.distributorId }
    }
    val summariesByDistributor = remember(summaryRows) {
        summaryRows.associate { row ->
            row.distributorId to DistributorLedger.summarizeRow(row)
        }
    }
    val entryCountsByDistributor = remember(summaryRows) {
        summaryRows.associate { it.distributorId to it.entryCount }
    }

    fun summaryOf(distributor: DistributorEntity) =
        summariesByDistributor[distributor.id] ?: DistributorLedger.summarize(emptyList())

    // Entry-level filter matching resolved in SQL (type / free text),
    // refreshed when the filter or the ledger changes.
    var typeMatchIds by remember { mutableStateOf<Set<String>?>(null) }
    var queryMatchIds by remember { mutableStateOf<Set<String>?>(null) }
    LaunchedEffect(ledgerFilter, summaryRows) {
        val (typeIds, queryIds) =
            viewModel.matchingLedgerDistributorIds(ledgerFilter)
        typeMatchIds = typeIds
        queryMatchIds = queryIds
    }
    fun matchesLedgerFilter(distributor: DistributorEntity): Boolean =
        DistributorLedger.matchesFilter(
            distributor.name,
            distributor.phone,
            summaryOf(distributor).owed,
            typeMatch = typeMatchIds?.contains(distributor.id) ?: true,
            queryMatch = queryMatchIds?.contains(distributor.id) ?: true,
            filter = ledgerFilter,
        )

    // Entries for the one expanded distributor only.
    val expandedEntriesState = produceState(
        initialValue = emptyList<LedgerEntryEntity>(),
        selectedId,
        summaryRows,
    ) {
        value = selectedId?.let { viewModel.loadDistributorEntries(it) }
            ?: emptyList()
    }
    fun entriesOf(distributor: DistributorEntity): List<LedgerEntryEntity> =
        if (selectedId == distributor.id) {
            expandedEntriesState.value
        } else {
            emptyList()
        }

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
                                if (isGrocery) "البقالات — نقاط بيع الكروت" else "الموزعون والمحاسبة",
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
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        FilterChip(
                            selected = !isGrocery,
                            onClick = { kindTab = DistributorKind.DISTRIBUTOR },
                            label = { Text("الموزعون (${distributors.count { it.kind != DistributorKind.GROCERY }})") },
                        )
                        FilterChip(
                            selected = isGrocery,
                            onClick = { kindTab = DistributorKind.GROCERY },
                            label = { Text("البقالات — نقاط البيع (${distributors.count { it.kind == DistributorKind.GROCERY }})") },
                        )
                    }
                }
                item {
                    val totals = DistributorLedger.totals(kindDistributors.map(::summaryOf))
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        CardSummaryStrip(
                            listOf(
                                CardSummaryItem(if (isGrocery) "بقالات" else "موزعون", kindDistributors.size.toString()),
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
                    ) { Text(if (isGrocery) "إضافة بقالة (نقطة بيع)" else "إضافة موزع") }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it.capped(FieldLimits.SEARCH) },
                            label = { Text("بحث بالاسم أو الهاتف أو الملاحظة أو الباقة أو الدفعة") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            FilterChip(
                                selected = typeFilterName == null,
                                onClick = { typeFilterName = null },
                                label = { Text("كل الأنواع") },
                            )
                            FilterChip(
                                selected = typeFilterName == "CUSTODY",
                                onClick = { typeFilterName = "CUSTODY" },
                                label = { Text("عهدة") },
                            )
                            FilterChip(
                                selected = typeFilterName == "COLLECTION",
                                onClick = { typeFilterName = "COLLECTION" },
                                label = { Text("تحصيل") },
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            FilterChip(
                                selected = typeFilterName == "EXPENSE",
                                onClick = { typeFilterName = "EXPENSE" },
                                label = { Text("مصروف") },
                            )
                            FilterChip(
                                selected = typeFilterName == "INCENTIVE",
                                onClick = { typeFilterName = "INCENTIVE" },
                                label = { Text("حافز") },
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            FilterChip(
                                selected = balanceFilter == null,
                                onClick = { balanceFilter = null },
                                label = { Text("كل الأرصدة") },
                            )
                            FilterChip(
                                selected = balanceFilter == "OWED",
                                onClick = { balanceFilter = "OWED" },
                                label = { Text("عليهم") },
                            )
                            FilterChip(
                                selected = balanceFilter == "CREDIT",
                                onClick = { balanceFilter = "CREDIT" },
                                label = { Text("لهم") },
                            )
                            FilterChip(
                                selected = balanceFilter == "ZERO",
                                onClick = { balanceFilter = "ZERO" },
                                label = { Text("صفر") },
                            )
                        }
                        OutlinedButton(
                            enabled = !exporting &&
                                (kindDistributors + kindArchived).any {
                                    (entryCountsByDistributor[it.id] ?: 0) > 0
                                },
                            onClick = {
                                val visible = (kindDistributors + kindArchived)
                                    .filter { matchesLedgerFilter(it) }
                                exportStatement(visible, "distributor-ledger")
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(if (isGrocery) "تصدير كشف البقالات المفلترة Excel (يشمل المؤرشفة المطابقة)" else "تصدير كشف المفلترين Excel (يشمل المؤرشفين المطابقين)") }
                    }
                }
                if (kindDistributors.isEmpty()) {
                    item {
                        CardSection {
                            Text(
                                if (isGrocery) {
                                    "لا بقالات بعد. أضف أول بقالة كنقطة بيع مع موقعها ورصيدها " +
                                        "الافتتاحي إن وجد، ثم سلّمها عهدة كروت من دفعة مولدة " +
                                        "وسجّل تحصيلك منها؛ رصيدها المستحق يظهر هنا."
                                } else {
                                    "لا موزعين بعد. أضف أول موزع مع رصيده الافتتاحي إن وجد، " +
                                        "ثم سجّل عهد الكروت والتحصيل والمصاريف والحوافز كقيود."
                                },
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
                val visibleDistributors = kindDistributors.filter { distributor ->
                    matchesLedgerFilter(distributor)
                }
                if (kindDistributors.isNotEmpty() && visibleDistributors.isEmpty()) {
                    item {
                        CardSection {
                            Text(
                                "لا مطابق للفلتر الحالي من أصل ${kindDistributors.size} " +
                                    (if (isGrocery) "بقالة" else "موزع") +
                                    "؛ البيانات موجودة والفلتر يخفيها.",
                                color = colors.textSecondary,
                            )
                            TextButton(onClick = {
                                searchQuery = ""
                                typeFilterName = null
                                balanceFilter = null
                            }) { Text("مسح الفلاتر") }
                        }
                    }
                }
                items(
                    visibleDistributors,
                    key = { it.id },
                ) { distributor ->
                    DistributorCard(
                        distributor = distributor,
                        entries = DistributorLedger.filterEntries(
                            distributor.name, distributor.phone,
                            entriesOf(distributor),
                            ledgerFilter,
                        ),
                        prices = pricesByDistributor[distributor.id].orEmpty(),
                        summary = summaryOf(distributor),
                        batchOutboxStates = batchOutboxStates,
                        reversedEntryIds = DistributorLedger.reversedEntryIds(
                            entriesOf(distributor),
                        ),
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
                        onStatement = { statementFor = distributor },
                        onPrices = { priceFor = distributor },
                        onDeletePrice = { price ->
                            viewModel.deleteDistributorProfilePrice(
                                price.distributorId, price.mode,
                                price.profileName,
                            ) { error ->
                                if (error == null) {
                                    AppFeedback.success("حُذف سعر الباقة")
                                } else {
                                    AppFeedback.error(error, long = true)
                                }
                            }
                        },
                    )
                }
                if (kindArchived.isNotEmpty()) {
                    item {
                        val totals = DistributorLedger.totals(kindArchived.map(::summaryOf))
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            Text(
                                "المؤرشفون (${kindArchived.size}) — أرصدتهم محفوظة ولا تُحذف",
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
                    items(
                        kindArchived.filter { distributor ->
                            matchesLedgerFilter(distributor)
                        },
                        key = { "archived-${it.id}" },
                    ) { distributor ->
                        DistributorCard(
                            distributor = distributor,
                            entries = DistributorLedger.filterEntries(
                                distributor.name, distributor.phone,
                                entriesOf(distributor),
                                ledgerFilter,
                            ),
                            prices = pricesByDistributor[distributor.id].orEmpty(),
                            summary = summaryOf(distributor),
                            batchOutboxStates = batchOutboxStates,
                            reversedEntryIds = DistributorLedger.reversedEntryIds(
                                entriesOf(distributor),
                            ),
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
                                        AppFeedback.success(if (distributor.kind == DistributorKind.GROCERY) "استُعيدت البقالة من الأرشيف" else "استُعيد الموزع من الأرشيف")
                                    } else AppFeedback.error(error, long = true)
                                }
                            },
                            onReverse = { reverseFor = it },
                            onCorrect = { correctFor = it },
                            onStatement = { statementFor = distributor },
                            onPrices = null,
                            // Archived: prices are read-only like entry
                            // creation; correction/reversal stay allowed
                            // for ledger integrity (declared at archive).
                            onDeletePrice = null,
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
            isGrocery = isGrocery,
            existing = (kindDistributors + kindArchived).map {
                DistributorLedger.ExistingParty(
                    kind = it.kind, name = it.name, phone = it.phone,
                    archived = it.archived,
                )
            },
            onDismiss = { showAddDistributor = false },
            onConfirm = { name, phone, location, openingMinor, openingIsCredit, key ->
                viewModel.addDistributor(
                    name, phone, openingMinor, openingIsCredit, key,
                    kind = kindTab, location = location,
                ) { error ->
                    if (error == null) {
                        showAddDistributor = false
                        AppFeedback.success(if (isGrocery) "أُضيفت البقالة كنقطة بيع" else "أُضيف الموزع")
                    } else AppFeedback.error(error, long = true)
                }
            },
        )
    }

    entryFor?.let { distributor ->
        AddLedgerEntryDialog(
            distributor = distributor,
            saving = saving,
            batches = batchHistory,
            prices = pricesByDistributor[distributor.id].orEmpty(),
            onDismiss = { entryFor = null },
            onConfirm = { type, amountMinor, cards, note, key,
                batchId, profileName, mode ->
                viewModel.addDistributorEntry(
                    distributor.id, type, amountMinor, cards, note, key,
                    batchId = batchId, profileName = profileName, mode = mode,
                ) { error ->
                    if (error == null) {
                        entryFor = null
                        AppFeedback.success("سُجّل القيد")
                    } else AppFeedback.error(error, long = true)
                }
            },
        )
    }

    statementFor?.let { distributor ->
        val entriesState = produceState(
            initialValue = emptyList<LedgerEntryEntity>(),
            distributor.id,
            summaryRows,
        ) {
            value = viewModel.loadDistributorEntries(distributor.id)
        }
        val entries = entriesState.value
        val lines = DistributorLedger.statement(entries)
        AlertDialog(
            onDismissRequest = { statementFor = null },
            title = {
                Text(
                    "كشف حساب: ${distributor.name}",
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    Text(
                        balanceText(summaryOf(distributor).owed) +
                            " — ${entries.size} قيداً بترتيب زمني مع الرصيد الجاري",
                        fontWeight = FontWeight.Bold,
                    )
                    if (lines.isEmpty()) {
                        Text("لا قيود بعد لهذا الموزع.")
                    }
                    lines.forEach { line ->
                        val entry = line.entry
                        val date = SimpleDateFormat(
                            "yyyy-MM-dd HH:mm", Locale.US,
                        ).format(Date(entry.createdAtEpochMs))
                        Text(
                            "$date — ${DistributorLedger.labelAr(entry.type)}: " +
                                DistributorLedger.formatMinor(entry.amount) +
                                " (أثره ${DistributorLedger.formatMinor(line.signedMinor)}، " +
                                "الرصيد ${DistributorLedger.formatMinor(line.balanceAfterMinor)})" +
                                if (entry.cardCount > 0) {
                                    " — ${entry.cardCount} كرت"
                                } else {
                                    ""
                                } +
                                if (entry.profileName.isNotBlank()) {
                                    " — باقة ${entry.profileName}"
                                } else {
                                    ""
                                } +
                                if (entry.batchId.isNotBlank()) {
                                    " — دفعة ${entry.batchId}"
                                } else {
                                    ""
                                } +
                                if (entry.note.isNotBlank()) {
                                    " — ${entry.note}"
                                } else {
                                    ""
                                },
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !exporting && entries.isNotEmpty(),
                    onClick = {
                        exportStatement(
                            listOf(distributor),
                            "statement-${distributor.name}",
                        )
                    },
                ) { Text(if (exporting) "جارٍ التصدير…" else "تصدير Excel") }
            },
            dismissButton = {
                TextButton(onClick = { statementFor = null }) {
                    Text("إغلاق")
                }
            },
        )
    }

    priceFor?.let { distributor ->
        DistributorPriceDialog(
            distributor = distributor,
            saving = saving,
            umProfileNames = umProfiles.map { it.name },
            hotspotProfileNames = hotspotProfiles.map { it.name },
            onDismiss = { priceFor = null },
            onConfirm = { mode, profileName, priceMinor ->
                viewModel.setDistributorProfilePrice(
                    distributor.id, mode, profileName, priceMinor,
                ) { error ->
                    if (error == null) {
                        priceFor = null
                        AppFeedback.success("حُفظ سعر الباقة للموزع")
                    } else {
                        AppFeedback.error(error, long = true)
                    }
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
                        "المؤرشفين ويمكن استعادته. لا تُسجَّل له قيود جديدة وهو مؤرشف، لكن تصحيح أو عكس قيد قديم يبقى ممكناً لسلامة الحساب."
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
    prices: List<DistributorProfilePriceEntity> = emptyList(),
    summary: DistributorLedger.Summary,
    expanded: Boolean,
    saving: Boolean,
    onToggle: () -> Unit,
    onNewEntry: (() -> Unit)?,
    onArchive: (() -> Unit)?,
    onRestore: (() -> Unit)?,
    onReverse: (LedgerEntryEntity) -> Unit,
    onCorrect: (LedgerEntryEntity) -> Unit,
    onStatement: () -> Unit = {},
    onPrices: (() -> Unit)? = null,
    onDeletePrice: ((DistributorProfilePriceEntity) -> Unit)? = null,
    batchOutboxStates: Map<String, String> = emptyMap(),
    reversedEntryIds: Set<String> = emptySet(),
) {
    val colors = netCraftColors()
    var showAll by rememberSaveable(distributor.id) { mutableStateOf(false) }
    var priceToDelete by remember { mutableStateOf<DistributorProfilePriceEntity?>(null) }
    // Reversal truth comes from ALL of this distributor's entries, not the
    // filtered view: a filter hiding the reversal must not resurrect the
    // cancelled entry's indicator or its correct/reverse actions.
    val reversedIds = reversedEntryIds
    CardSection(
        modifier = Modifier.clickable(
            role = androidx.compose.ui.semantics.Role.Button,
            onClickLabel = if (expanded) "طي التفاصيل" else "توسيع التفاصيل",
        ) { onToggle() }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    distributor.name,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                )
                if (distributor.phone.isNotBlank()) {
                    Text(
                        distributor.phone,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    )
                }
                if (distributor.location.isNotBlank()) {
                    Text(
                        "الموقع: ${distributor.location}",
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    )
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
            OutlinedButton(onClick = onStatement) { Text("كشف حساب") }
            onPrices?.let {
                OutlinedButton(onClick = it, enabled = !saving) {
                    Text("سعر باقة")
                }
            }
        }
        if (expanded && prices.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(
                    "أسعار الباقات لهذا الموزع (للكرت):",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodySmall,
                )
                prices.forEach { price ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        Text(
                            "${if (price.mode == "HOTSPOT") "Hotspot" else "User Manager"} — " +
                                "${price.profileName}: " +
                                DistributorLedger.formatMinor(price.priceMinor),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f),
                        )
                        if (onDeletePrice != null) {
                            TextButton(
                                onClick = { priceToDelete = price },
                                enabled = !saving,
                            ) { Text("حذف السعر") }
                        }
                    }
                }
            }
        }
        priceToDelete?.let { price ->
            AlertDialog(
                onDismissRequest = { priceToDelete = null },
                title = { Text("حذف السعر؟", fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "سيُحذف سعر «${price.profileName}» (${DistributorLedger.formatMinor(price.priceMinor)}) " +
                            "للموزع ${distributor.name}. القيود السابقة لا تتغير، لكن حساب العهدة الجديدة بهذه الباقة سيتوقف حتى تُدخل سعراً."
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { priceToDelete = null; onDeletePrice?.invoke(price) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.errorSolid,
                            contentColor = androidx.compose.ui.graphics.Color.White
                        )
                    ) { Text("نعم، احذف السعر") }
                },
                dismissButton = {
                    TextButton(onClick = { priceToDelete = null }) { Text("إلغاء") }
                }
            )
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
                val movement = DistributorLedger.movementState(
                    storedType = entry.type,
                    isReversed = isReversed,
                    linkedBatchId = entry.batchId,
                    linkedBatchOutboxState = batchOutboxStates[entry.batchId],
                )
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    StatusChip(
                        text = movement.labelAr,
                        containerColor = when (movement) {
                            DistributorLedger.MovementState.BATCH_DONE ->
                                netCraftColors().successContainer
                            DistributorLedger.MovementState.BATCH_FAILED,
                            DistributorLedger.MovementState.REVERSED ->
                                netCraftColors().errorContainer
                            DistributorLedger.MovementState.BATCH_PENDING ->
                                netCraftColors().warningContainer
                            else -> netCraftColors().infoContainer
                        },
                        contentColor = when (movement) {
                            DistributorLedger.MovementState.BATCH_DONE ->
                                netCraftColors().onSuccessContainer
                            DistributorLedger.MovementState.BATCH_FAILED,
                            DistributorLedger.MovementState.REVERSED ->
                                netCraftColors().onErrorContainer
                            DistributorLedger.MovementState.BATCH_PENDING ->
                                netCraftColors().onWarningContainer
                            else -> netCraftColors().onInfoContainer
                        },
                    )
                    Text(
                        "${DistributorLedger.labelAr(entry.type)}: " +
                            DistributorLedger.formatMinor(entry.amount) +
                            (if (entry.cardCount > 0) " (${entry.cardCount} كرت)" else "") +
                            (if (isReversed) " — معكوس" else "") +
                            " — $date" +
                            (if (entry.profileName.isNotBlank()) {
                                " — باقة ${entry.profileName}"
                            } else {
                                ""
                            }) +
                            (if (entry.batchId.isNotBlank()) {
                                " — دفعة ${entry.batchId}"
                            } else {
                                ""
                            }) +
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
    isGrocery: Boolean = false,
    existing: List<DistributorLedger.ExistingParty> = emptyList(),
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Long, Boolean, String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }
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
    // Duplicate warning (same kind, same normalized phone or name):
    // adding anyway splits one party's balance across two accounts,
    // so it takes an explicit second tap. Branches/shared phones
    // stay possible — warning, never a block.
    var duplicateConfirmed by rememberSaveable { mutableStateOf(false) }
    val duplicate = DistributorLedger.findDuplicate(
        existing,
        kind = if (isGrocery) DistributorKind.GROCERY else DistributorKind.DISTRIBUTOR,
        name = name,
        phone = phone,
    )
    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(if (isGrocery) "إضافة بقالة (نقطة بيع)" else "إضافة موزع", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                CardStepHeader(
                    1,
                    if (isGrocery) "بيانات البقالة" else "بيانات الموزع",
                    if (isGrocery) {
                        "نقطة بيع كروت: سلّمها عهدة من دفعة مولدة وسجّل تحصيلك منها، " +
                            "ورصيدها المستحق يُحسب من القيود. الرصيد الافتتاحي دين سابق إن وجد."
                    } else {
                        "الرصيد الافتتاحي دين أو مستحق سابق إن وجد، ويُحفظ مع الموزع بعملية واحدة"
                    },
                )
                OutlinedTextField(
                    name, { name = it; duplicateConfirmed = false },
                    label = { Text(if (isGrocery) "اسم البقالة" else "الاسم") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    phone, { phone = it; duplicateConfirmed = false },
                    label = { Text("الهاتف (اختياري)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                )
                if (isGrocery) {
                    OutlinedTextField(
                        location, { location = it },
                        label = { Text("الموقع / الحي (اختياري)") },
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                    )
                }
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
                duplicate?.let { (party, match) ->
                    CardWarningBanner(
                        (if (match == DistributorLedger.DuplicateMatch.PHONE) {
                            "يوجد ${if (isGrocery) "بقالة" else "موزع"} بنفس رقم الهاتف: "
                        } else {
                            "يوجد ${if (isGrocery) "بقالة" else "موزع"} بنفس الاسم: "
                        }) + party.name +
                            (if (party.archived) " (مؤرشف)" else "") +
                            ". الإضافة رغم ذلك تقسم الرصيد والعهد على حسابين؛ " +
                            "إن كان فرعاً أو هاتفاً مشتركاً اضغط حفظ مرة أخرى للتأكيد."
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && parsed.minorUnits != null && !saving,
                onClick = {
                    if (duplicate != null && !duplicateConfirmed) {
                        duplicateConfirmed = true
                    } else {
                        onConfirm(
                            name, phone, location, parsed.minorUnits ?: 0L,
                            openingIsCredit, idempotencyKey,
                        )
                    }
                },
            ) {
                Text(
                    when {
                        saving -> "جارٍ الحفظ…"
                        duplicate != null && !duplicateConfirmed -> "حفظ رغم التكرار؟"
                        else -> "حفظ"
                    }
                )
            }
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
    batches: List<GeneratedBatchSummary> = emptyList(),
    prices: List<DistributorProfilePriceEntity> = emptyList(),
    onDismiss: () -> Unit,
    onConfirm: (
        DistributorLedger.EntryType, Long, Long, String, String,
        String, String, String,
    ) -> Unit,
) {
    var typeName by rememberSaveable {
        mutableStateOf(DistributorLedger.EntryType.CUSTODY.name)
    }
    val type = DistributorLedger.typeOf(typeName) ?: DistributorLedger.EntryType.CUSTODY
    var amount by rememberSaveable { mutableStateOf("") }
    // True while amount is machine-filled from count x profile price.
    // Any manual amount edit turns it off permanently for this form:
    // choosing a batch or editing the count must never silently
    // overwrite a hand-typed custody amount.
    var amountAuto by rememberSaveable { mutableStateOf(true) }
    var cards by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    // One idempotency key per form opening: double taps insert once.
    val idempotencyKey = rememberSaveable { "entry:${UUID.randomUUID()}" }
    var selectedBatchId by rememberSaveable { mutableStateOf("") }
    var batchMenuExpanded by remember { mutableStateOf(false) }
    val selectedBatch = batches.firstOrNull { it.batchId == selectedBatchId }
    val batchPrice = selectedBatch?.let { batch ->
        prices.firstOrNull {
            it.mode == batch.mode && it.profileName == batch.profileName
        }
    }
    val parsed = DistributorLedger.parseAmountMinor(amount)
    val cardsValue = DistributorLedger.parseCardCount(cards)
    // Card count only applies to custody; a count typed there must not
    // trap the form after switching type (field hidden, error invisible).
    val effectiveCards = if (type == DistributorLedger.EntryType.CUSTODY) cardsValue else 0L
    val cardsError = if (type == DistributorLedger.EntryType.CUSTODY && cardsValue == null) {
        "عدد الكروت أرقام صحيحة فقط، بحد أقصى ${DistributorLedger.MAX_CARD_COUNT}"
    } else null
    val error = parsed.errorAr ?: cardsError ?: parsed.minorUnits?.let { minor ->
        DistributorLedger.validateEntry(type, minor, effectiveCards ?: 0L)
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
                    amount, { amount = it; amountAuto = false },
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
                        cards, { newCards ->
                            cards = newCards
                            // Keep an auto amount in sync with the count;
                            // a manual amount is never recalculated over.
                            if (amountAuto) {
                                val price = batchPrice
                                val count = DistributorLedger
                                    .parseCardCount(newCards)
                                    ?.takeIf { it > 0 }
                                val total = if (price != null && count != null) {
                                    DistributorLedger.custodyAmountMinor(
                                        count, price.priceMinor,
                                    )
                                } else {
                                    null
                                }
                                if (total != null) {
                                    amount = DistributorLedger.formatMinor(total)
                                }
                            }
                        },
                        label = { Text("عدد الكروت المسلمة (اختياري)") },
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        isError = cardsError != null,
                        supportingText = cardsError?.let { e -> { Text(e) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    // Optional custody-to-batch link: choosing a batch
                    // fills card count from the batch and, when this
                    // distributor has a price for its profile, the amount
                    // (still editable before saving).
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = { batchMenuExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                selectedBatch?.let { batch ->
                                    "دفعة مرتبطة: ${batch.batchId} — " +
                                        "${batch.profileName} " +
                                        "(${if (batch.mode == "HOTSPOT") "Hotspot" else "User Manager"})" +
                                        " — ${batch.count} كرت"
                                } ?: "ربط العهدة بدفعة مولدة (اختياري)"
                            )
                        }
                        DropdownMenu(
                            expanded = batchMenuExpanded,
                            onDismissRequest = { batchMenuExpanded = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("بدون ربط بدفعة") },
                                onClick = {
                                    selectedBatchId = ""
                                    batchMenuExpanded = false
                                },
                            )
                            batches.take(30).forEach { batch ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "${batch.date} — ${batch.profileName} " +
                                                "(${if (batch.mode == "HOTSPOT") "Hotspot" else "UM"})" +
                                                " — ${batch.count} كرت — ${batch.batchId}"
                                        )
                                    },
                                    onClick = {
                                        selectedBatchId = batch.batchId
                                        batchMenuExpanded = false
                                        if (cards.isBlank()) {
                                            cards = batch.count.toString()
                                        }
                                        val price = prices.firstOrNull {
                                            it.mode == batch.mode &&
                                                it.profileName == batch.profileName
                                        }
                                        val count = DistributorLedger
                                            .parseCardCount(cards)
                                            ?.takeIf { it > 0 }
                                            ?: batch.count.toLong()
                                        val total = price?.let {
                                            DistributorLedger.custodyAmountMinor(
                                                count, it.priceMinor,
                                            )
                                        }
                                        if (total != null && amountAuto) {
                                            amount = DistributorLedger
                                                .formatMinor(total)
                                        }
                                    },
                                )
                            }
                            if (batches.size > 30) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "تُعرض أحدث 30 دفعة من ${batches.size}؛ " +
                                                "الأقدم لا تُربط من هنا — أدخل العدد والمبلغ يدوياً"
                                        )
                                    },
                                    onClick = { batchMenuExpanded = false },
                                    enabled = false,
                                )
                            }
                        }
                    }
                    selectedBatch?.let { batch ->
                        Text(
                            if (batchPrice != null) {
                                "سعر هذه الباقة للموزع: " +
                                    DistributorLedger.formatMinor(
                                        batchPrice.priceMinor
                                    ) +
                                    if (amountAuto) {
                                        " للكرت؛ المبلغ محسوب تلقائياً من العدد " +
                                            "ويتحدث معه، وتعديله يدوياً يوقفه."
                                    } else {
                                        " للكرت؛ المبلغ الحالي يدوي ولن يُستبدل " +
                                            "تلقائياً عند تغيير العدد أو الدفعة."
                                    }
                            } else {
                                "لا سعر محفوظ لهذا الموزع لباقة " +
                                    "${batch.profileName}؛ أدخل المبلغ يدوياً " +
                                    "أو احفظ سعراً من بطاقة الموزع."
                            },
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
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
                enabled = error == null && !saving && amount.isNotBlank(),
                onClick = {
                    onConfirm(
                        type, parsed.minorUnits ?: 0L, effectiveCards ?: 0L,
                        note, idempotencyKey,
                        if (type == DistributorLedger.EntryType.CUSTODY) {
                            selectedBatch?.batchId ?: ""
                        } else {
                            ""
                        },
                        if (type == DistributorLedger.EntryType.CUSTODY) {
                            selectedBatch?.profileName ?: ""
                        } else {
                            ""
                        },
                        if (type == DistributorLedger.EntryType.CUSTODY) {
                            selectedBatch?.mode ?: ""
                        } else {
                            ""
                        },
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
                    label = { Text("المبلغ الصحيح (اكتب 0 صراحة للإلغاء)") },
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
                        supportingText = if (cardsValue == null) ({ Text("أدخل عدداً صحيحاً غير سالب") }) else null,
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
                enabled = error == null && !saving && amount.isNotBlank(),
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

@Composable
private fun DistributorPriceDialog(
    distributor: DistributorEntity,
    saving: Boolean,
    umProfileNames: List<String>,
    hotspotProfileNames: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Long) -> Unit,
) {
    var mode by rememberSaveable { mutableStateOf("USER_MANAGER") }
    var profileName by rememberSaveable { mutableStateOf("") }
    var price by rememberSaveable { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }
    val parsed = DistributorLedger.parseAmountMinor(price)
    val profileNames = if (mode == "HOTSPOT") {
        hotspotProfileNames
    } else {
        umProfileNames
    }
    val error = parsed.errorAr ?: parsed.minorUnits?.let { minor ->
        DistributorLedger.validateProfilePrice(mode, profileName, minor)
    }
    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = {
            Text(
                "سعر باقة للموزع: ${distributor.name}",
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                Text(
                    "سعر الكرت الواحد لهذا الموزع في باقة محددة؛ يُستخدم " +
                        "لحساب مبلغ العهدة عند ربطها بدفعة من الباقة نفسها.",
                    style = MaterialTheme.typography.bodySmall,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    FilterChip(
                        selected = mode == "USER_MANAGER",
                        onClick = { mode = "USER_MANAGER"; profileName = "" },
                        label = { Text("User Manager") },
                    )
                    FilterChip(
                        selected = mode == "HOTSPOT",
                        onClick = { mode = "HOTSPOT"; profileName = "" },
                        label = { Text("Hotspot") },
                    )
                }
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            profileName.ifBlank {
                                if (profileNames.isEmpty()) {
                                    "لا باقات محملة لهذا النوع؛ حدّث البيانات"
                                } else {
                                    "اختر الباقة"
                                }
                            }
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        profileNames.forEach { name ->
                            DropdownMenuItem(
                                text = { Text(name) },
                                onClick = {
                                    profileName = name
                                    menuExpanded = false
                                },
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = profileName,
                    onValueChange = { profileName = it },
                    label = { Text("اسم الباقة (أو اكتبه يدوياً)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("سعر الكرت للموزع (مثل 7.50)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    isError = price.isNotEmpty() && parsed.errorAr != null,
                    supportingText = if (price.isNotEmpty()) {
                        parsed.errorAr?.let { e -> { Text(e) } }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                )
                error?.let {
                    if (price.isNotEmpty() && profileName.isNotBlank()) {
                        CardWarningBanner(it)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = error == null && !saving,
                onClick = {
                    onConfirm(mode, profileName.trim(), parsed.minorUnits ?: 0L)
                },
            ) { Text(if (saving) "جارٍ الحفظ…" else "حفظ السعر") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) {
                Text("إلغاء")
            }
        },
    )
}
