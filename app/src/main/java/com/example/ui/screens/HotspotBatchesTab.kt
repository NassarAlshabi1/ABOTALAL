package com.example.ui.screens
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.cards.BatchDrift
import com.example.feature.print.CardPrintAndExportHelper
import com.example.ui.components.AppFeedback
import com.example.ui.theme.CairoFontFamily
import com.example.ui.viewmodel.MikroTikViewModel

/**
 * Local Hotspot batch registry (generated_batches, mode=HOTSPOT, cards
 * AES-GCM encrypted at rest): reprint/export with drift checks against
 * the live Hotspot user list. A batch already printed, drifted, or
 * stale-marked needs a second explicit click after the warning names
 * the drift — stale paper is never produced silently, and printing
 * always uses the live credential, not the frozen one.
 */
@Composable
fun HotspotBatchesTab(
    viewModel: MikroTikViewModel,
    profileFilter: String? = null,
    onClearProfileFilter: () -> Unit = {},
) {
    val context = LocalContext.current
    val batchHistory by viewModel.batchHistory.collectAsStateWithLifecycle()
    val hotspotUsers by viewModel.hotspotUsers.collectAsStateWithLifecycle()
    val staleBatchIds by viewModel.staleBatchIds
        .collectAsStateWithLifecycle(initialValue = emptySet())
    var confirmedBatchId by remember { mutableStateOf<String?>(null) }
    var deleteBatchId by remember { mutableStateOf<String?>(null) }

    val batches = remember(batchHistory, profileFilter) {
        batchHistory.filter { batch ->
            batch.mode == "HOTSPOT" &&
                (profileFilter == null || batch.profileName == profileFilter)
        }
    }
    val live = remember(hotspotUsers) {
        hotspotUsers.map { user ->
            BatchDrift.LiveCard(
                name = user.name,
                password = user.password,
                profile = user.profile,
                disabled = user.disabled,
            )
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(
                    "دفعات Hotspot المحفوظة محلياً (مشفرة)",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    "إعادة الطباعة تستخدم اعتماد الراوتر الحالي وتستبعد " +
                        "الكروت المفقودة؛ أي انحراف يُسمّى قبل الطباعة.",
                    fontFamily = CairoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (profileFilter != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        Text(
                            "مفلترة بالباقة: $profileFilter",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                        )
                        TextButton(onClick = onClearProfileFilter) {
                            Text("إلغاء الفلتر")
                        }
                    }
                }
            }
        }
        if (batches.isEmpty()) {
            item {
                Text(
                    if (profileFilter != null) {
                        "لا دفعات Hotspot محفوظة لهذه الباقة على هذا الراوتر."
                    } else {
                        "لا دفعات Hotspot محفوظة بعد على هذا الراوتر؛ " +
                            "الدفعات المولدة من الآن تُسجَّل هنا تلقائياً."
                    },
                    fontFamily = CairoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(batches, key = { it.batchId }) { batch ->
            // Cards load on demand for the visible batch only;
            // history summaries never decrypt the whole registry.
            val frozenState = produceState<Result<List<com.example.data.model.UserManagerUser>>?>(
                initialValue = null,
                batch.batchId,
            ) {
                value = viewModel.loadBatchCards(batch.batchId)
            }
            val frozen = frozenState.value
            val drift = remember(frozen, live) {
                frozen?.getOrNull()?.let { BatchDrift.compare(it, live) }
            }
            val stale = batch.batchId in staleBatchIds
            // No live list = no comparison happened; reprinting frozen
            // credentials then needs the same explicit confirmation.
            val needsConfirm = batch.printedAtEpochMs > 0L || stale ||
                drift?.hasDrift == true || drift?.compared != true
            Card(
                shape = RoundedCornerShape(Radii.md),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = CardDefaults.outlinedCardBorder(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(Spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        "دفعة ${batch.batchId}",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        "الباقة: ${batch.profileName} • العدد: ${batch.count} كرت" +
                            " • السعر: ${batch.pricePerCard} • ${batch.date}" +
                            if (batch.printedAtEpochMs > 0L) {
                                " • طُبعت سابقاً"
                            } else {
                                " • لم تُطبع بعد"
                            },
                        fontFamily = CairoFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    when {
                        frozen?.isFailure == true -> Text(
                            "تعذر قراءة كروت هذه الدفعة من التخزين المحلي؛ " +
                                "لن تُطبع أو تُصدَّر.",
                            fontFamily = CairoFontFamily,
                            color = MaterialTheme.colorScheme.error,
                        )
                        drift != null -> Text(
                            drift.summaryAr() +
                                if (stale) {
                                    " وسجلها موسوم قديماً غير مؤكد."
                                } else {
                                    ""
                                },
                            fontFamily = CairoFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (drift.hasDrift || stale) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                    if (needsConfirm && confirmedBatchId == batch.batchId) {
                        Text(
                            "تحقق من الراوتر ثم اضغط مجدداً للتنفيذ " +
                                "باعتماد الراوتر الحالي.",
                            fontFamily = CairoFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        Button(
                            enabled = frozen?.isSuccess == true,
                            onClick = {
                                if (needsConfirm &&
                                    confirmedBatchId != batch.batchId
                                ) {
                                    confirmedBatchId = batch.batchId
                                    AppFeedback.warning(
                                        "هذه الدفعة طُبعت سابقاً أو انحرفت عن الراوتر " +
                                            "أو لا قائمة حية للمقارنة (زامن أولاً)؛ راجع التحذير ثم " +
                                            "اضغط طباعة مجدداً للتأكيد.",
                                        long = true,
                                    )
                                    return@Button
                                }
                                val cards = BatchDrift.printable(
                                    frozen?.getOrNull().orEmpty(), live,
                                )
                                if (cards.isEmpty()) {
                                    AppFeedback.error(
                                        "لا كروت فعلية لهذه الدفعة على الراوتر",
                                        long = true,
                                    )
                                    return@Button
                                }
                                val templateName = context
                                    .getSharedPreferences(
                                        "card_templates_prefs",
                                        android.content.Context.MODE_PRIVATE,
                                    )
                                    .getString("${batch.profileName}_template", "")
                                    .orEmpty()
                                if (templateName.isBlank() ||
                                    templateName !in CardPrintAndExportHelper
                                        .getTemplatesList(context)
                                ) {
                                    AppFeedback.error(
                                        "الباقة ${batch.profileName} غير " +
                                            "مرتبطة بقالب طباعة محفوظ",
                                        long = true,
                                    )
                                    return@Button
                                }
                                try {
                                    val printStarted = CardPrintAndExportHelper
                                        .printVoucherBatchDirectly(
                                            context = context,
                                            batch = GeneratedBatchRecord(
                                                batchId = batch.batchId,
                                                date = batch.date,
                                                profileName = batch.profileName,
                                                count = cards.size,
                                                pricePerCard = batch.pricePerCard,
                                                prefix = batch.prefix,
                                                cards = cards,
                                                mode = batch.mode,
                                            ),
                                            users = cards,
                                            config = CardPrintAndExportHelper
                                                .loadTemplateConfig(
                                                    context, templateName,
                                                ),
                                            onOutcome = { completed ->
                                                if (completed) {
                                                    viewModel.markBatchPrinted(batch.batchId)
                                                    if (stale) {
                                                        viewModel.clearStaleBatch(batch.batchId)
                                                    }
                                                } else {
                                                    AppFeedback.error(
                                                        "لم تكتمل الطباعة (إلغاء أو فشل)؛ " +
                                                            "لم تُوسم الدفعة كمطبوعة.",
                                                        long = true,
                                                    )
                                                }
                                            },
                                        )
                                    confirmedBatchId = null
                                    if (printStarted) {
                                        AppFeedback.success(
                                            "تم تسليم ${cards.size} كرت إلى " +
                                                "نظام الطباعة؛ أكمل من نافذة الطباعة."
                                        )
                                    }
                                } catch (e: Exception) {
                                    AppFeedback.error(
                                        "تعذر بدء الطباعة: ${e.message ?: "خطأ غير معروف"}",
                                        long = true,
                                    )
                                }
                            },
                        ) { Text("إعادة طباعة") }
                        OutlinedButton(
                            enabled = frozen?.isSuccess == true,
                            onClick = {
                                if (needsConfirm &&
                                    confirmedBatchId != batch.batchId
                                ) {
                                    confirmedBatchId = batch.batchId
                                    AppFeedback.warning(
                                        "هذه الدفعة طُبعت سابقاً أو انحرفت عن الراوتر " +
                                            "أو لا قائمة حية للمقارنة (زامن أولاً)؛ راجع التحذير ثم " +
                                            "اضغط تصدير مجدداً للتأكيد.",
                                        long = true,
                                    )
                                    return@OutlinedButton
                                }
                                val cards = BatchDrift.printable(
                                    frozen?.getOrNull().orEmpty(), live,
                                )
                                if (cards.isEmpty()) {
                                    AppFeedback.error(
                                        "لا كروت فعلية لهذه الدفعة على الراوتر",
                                        long = true,
                                    )
                                    return@OutlinedButton
                                }
                                CardPrintAndExportHelper.exportBatchToXlsx(
                                    context = context,
                                    batch = GeneratedBatchRecord(
                                        batchId = batch.batchId,
                                        date = batch.date,
                                        profileName = batch.profileName,
                                        count = cards.size,
                                        pricePerCard = batch.pricePerCard,
                                        prefix = batch.prefix,
                                        cards = cards,
                                        mode = batch.mode,
                                    ),
                                    users = cards,
                                )
                                confirmedBatchId = null
                            },
                        ) { Text("Excel") }
                        OutlinedButton(
                            onClick = { deleteBatchId = batch.batchId },
                        ) { Text("حذف السجل") }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(110.dp)) }
    }

    deleteBatchId?.let { batchId ->
        AlertDialog(
            onDismissRequest = { deleteBatchId = null },
            title = { Text("حذف سجل الدفعة؟", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "يُحذف السجل المحلي فقط؛ كروت الراوتر لا تتأثر، " +
                        "لكن إعادة طباعة هذه الدفعة من التطبيق لن تعود ممكنة."
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.deleteGeneratedBatch(batchId)
                    deleteBatchId = null
                }) { Text("حذف السجل") }
            },
            dismissButton = {
                TextButton(onClick = { deleteBatchId = null }) {
                    Text("إلغاء")
                }
            },
        )
    }
}
