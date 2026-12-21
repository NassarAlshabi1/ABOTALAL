package com.alqursan.mkcards.ui.addcards

// قسم خيارات الطباعة + إنشاء الدفعة — القسم الثالث في العمود الأيمن
// مطابق: mkcards/ui_flet/views/hotspot_add_cards/print_box.py :: _PrintBox
//   build                     -> طريقة الطباعة (افتراضية/متسلسلة/كرت واحد/استيراد) + زر اضافة +
//   _show_add_mode_dialog     -> اختيار طريقة إنشاء الدفعة (مايكروتك / محلي)
//   _run_flow._confirm_create_hotspot_batch -> حوار تأكيد إنشاء الدفعة (صفوف k/v)
//   _run_flow._run_hotspot_provision -> الاتصال ثم إضافة الكروت ثم إنهاء التفعيل
//   _build_create_request     -> تكوين الطلب من حالة النموذج

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alqursan.mkcards.i18n.MkStrings
import com.alqursan.mkcards.ui.components.KeyValueRow
import com.alqursan.mkcards.ui.components.MkModalDialog
import com.alqursan.mkcards.ui.components.SectionHeader

/** طرق الطباعة — حرفياً من build(): default/sequential/single/import */
enum class PrintMode(val label: String) {
    DEFAULT(MkStringsRefs.printDefault),
    SEQUENTIAL(MkStringsRefs.printSequential),
    SINGLE(MkStringsRefs.printSingle),
    IMPORT(MkStringsRefs.printImport),
}

/** وسيط للنصوص لأن const في enum لا يقبل استدعاءات كومبوزables */
object MkStringsRefs {
    const val printDefault = "طباعة افتراضية"
    const val printSequential = "طباعة بشكل متسلسل واحد تلو الاخر"
    const val printSingle = "طباعة كرت واحد"
    const val printImport = "طباعة سريعة اكثر من 5000 كرت عبر ملف استيراد"
}

/** مراحل التدفق — _run_flow._set_step */
enum class AddFlowStep {
    IDLE,                    // قبل البدء
    CREATING,                // batch_create_loading
    PROVISION_CONNECTING,    // provision_connecting
    PROVISION_ADDING,        // provision_adding  (تم إضافة {done}/{total})
    PROVISION_FINISHING,     // provision_finishing
    DONE,                    // msg_batch_created / advanced_batch_created
}

@Composable
fun PrintBox(
    mode: PrintMode,
    onModeChange: (PrintMode) -> Unit,
    flowStep: AddFlowStep,
    progressDone: Int,
    progressTotal: Int,
    onAdd: () -> Unit,                 // _on_add (يتحقق من حد نهاية الباقة أولاً)
    onOpenImportTab: () -> Unit,       // تبويب الاستيراد (excel_import)
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(MkStrings.hotspotPlanOptionsTitle, hint = null)
        Spacer(Modifier.height(8.dp))

        Text(MkStrings.usermanagerPrintModeLabel(), style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selected = mode == PrintMode.DEFAULT,
                onClick = { onModeChange(PrintMode.DEFAULT) },
                label = { Text(PrintMode.DEFAULT.label) })
            FilterChip(selected = mode == PrintMode.SEQUENTIAL,
                onClick = { onModeChange(PrintMode.SEQUENTIAL) },
                label = { Text(PrintMode.SEQUENTIAL.label) })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(top = 4.dp)) {
            FilterChip(selected = mode == PrintMode.SINGLE,
                onClick = { onModeChange(PrintMode.SINGLE) },
                label = { Text(PrintMode.SINGLE.label) })
            FilterChip(selected = mode == PrintMode.IMPORT,
                onClick = { onOpenImportTab() },
                label = { Text(PrintMode.IMPORT.label) })
        }

        // زر اضافة + — hotspot_add_btn
        Button(
            onClick = onAdd,
            enabled = flowStep == AddFlowStep.IDLE || flowStep == AddFlowStep.DONE,
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(48.dp),
        ) { Text(MkStrings.hotspotAddBtn, style = MaterialTheme.typography.titleMedium) }

        if (flowStep != AddFlowStep.IDLE) {
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Text(
                text = flowLabel(flowStep, progressDone, progressTotal),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun flowLabel(step: AddFlowStep, done: Int, total: Int): String = when (step) {
    AddFlowStep.IDLE -> ""
    AddFlowStep.CREATING -> MkStrings.batchCreateLoading
    AddFlowStep.PROVISION_CONNECTING -> MkStrings.provisionConnecting
    AddFlowStep.PROVISION_ADDING ->
        MkStrings.provisionAddCounter.replace("{done}", done.toString()).replace("{total}", total.toString())
    AddFlowStep.PROVISION_FINISHING -> MkStrings.provisionFinishing
    AddFlowStep.DONE -> MkStrings.msgBatchCreated
}

@Composable
private fun usermanagerPrintModeLabel(): String = MkLabels.printMode

/** تسميات محلية ثابتة — نصوص كانت تُعرض حرفياً في الأصل دون مفاتيح i18n */
object MkLabels {
    const val printMode = "طريقة الطباعة"
    const val codeStarts = "بداية الكود"
    const val codeEnds = "نهاية الكود"
    const val distributor = "الموزع"
    const val groceryAccount = "حساب البقالة"
}

/** حوار اختيار طريقة الإنشاء — _show_add_mode_dialog */
@Composable
fun AddModeDialog(
    onDismiss: () -> Unit,
    onPickMikrotik: () -> Unit,
    onPickLocalOnly: () -> Unit,
) {
    MkModalDialog(title = MkStrings.addModeTitle, onDismiss = onDismiss) {
        Column {
            Text(MkStrings.addModePrompt, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onPickMikrotik, modifier = Modifier.fillMaxWidth()) {
                Text(MkStrings.addModeMikrotik)
            }
            Button(onClick = onPickLocalOnly, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Text(MkStrings.addModeLocalOnly)
            }
        }
    }
}

/**
 * حوار تأكيد إنشاء الدفعة — _confirm_create_hotspot_batch
 * صفوف العرض حرفياً بنفس ترتيب الأصل (kv_row):
 * الباقة / بروفايل السيرفر / عدد الكروت / عدد الصفحات / بداية ونهاية الكرت /
 * طول الكود وبدايته ونهايته / السرعة / عدد المستخدمين / التحميل / الوقت / الصلاحية /
 * سعر البيع / كلمة مرور ثابتة / التفعيل التلقائي / تأكيد الموزع / تأكيد البقالة
 */
@Composable
fun ConfirmCreateBatchDialog(
    planName: String,
    serverProfile: String?,
    cardsCount: Int,
    pagesCount: Int?,
    cardStart: Int,
    cardEnd: Int,
    codeLength: Int,
    codeStartsWith: String?,
    codeEndsWith: String?,
    rateLimit: String?,
    sharedUsers: Int?,
    downloadValue: String?,
    timeValue: String?,
    validityValue: String?,
    salePrice: String?,
    fixedPassword: String?,
    autoProvision: Boolean,
    distributorName: String?,
    groceryAccountName: String?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    MkModalDialog(
        title = MkStrings.createBatchConfirmTitle,
        onDismiss = onDismiss,
        confirmText = MkStrings.createBatchConfirmAction,
        onConfirm = onConfirm,
    ) {
        Column {
            Text(MkStrings.createBatchConfirmPrompt, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            KeyValueRow(MkStrings.hotspotTablePlan, planName)
            if (serverProfile != null) KeyValueRow(MkStrings.usermanagerServerProfile, serverProfile)
            KeyValueRow(MkStrings.hotspotCardsCount, cardsCount.toString())
            if (pagesCount != null) KeyValueRow(MkStrings.hotspotPagesCount, pagesCount.toString())
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                KeyValueRow(MkStrings.hotspotCardStart, cardStart.toString())
                KeyValueRow(MkStrings.hotspotCardEnd, cardEnd.toString())
            }
            KeyValueRow(MkStrings.batchCodeLength, codeLength.toString())
            if (!codeStartsWith.isNullOrEmpty()) KeyValueRow(MkLabels.codeStarts, codeStartsWith)
            if (!codeEndsWith.isNullOrEmpty()) KeyValueRow(MkLabels.codeEnds, codeEndsWith)
            if (rateLimit != null) KeyValueRow(MkStrings.planHotspotRateLimit, rateLimit)
            if (sharedUsers != null) KeyValueRow(MkStrings.planHotspotSharedUsers, sharedUsers.toString())
            if (downloadValue != null) KeyValueRow(MkStrings.hotspotLimitsDownloadValue, downloadValue)
            if (timeValue != null) KeyValueRow(MkStrings.planTimeHm, timeValue)
            if (validityValue != null) KeyValueRow(MkStrings.planValidity, validityValue)
            if (salePrice != null) KeyValueRow(MkStrings.planSalePrice, salePrice)
            if (!fixedPassword.isNullOrEmpty()) KeyValueRow(MkStrings.batchFixedPassword, fixedPassword)
            KeyValueRow(MkStrings.usermanagerAutoProvision, if (autoProvision) MkStrings.yes else MkStrings.no)
            if (distributorName != null) KeyValueRow(MkLabels.distributor, distributorName)
            if (groceryAccountName != null) KeyValueRow(MkLabels.groceryAccount, groceryAccountName)
        }
    }
}
