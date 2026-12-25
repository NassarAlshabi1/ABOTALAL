package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.cards.BatchCredentialChange
import com.example.domain.cards.CardImport
import com.example.ui.components.CardStepHeader
import com.example.ui.components.CardSummaryItem
import com.example.ui.components.CardSummaryStrip
import com.example.ui.components.CardWarningBanner
import com.example.ui.components.LiveCardPreview
import com.example.ui.components.SecretTextField
import com.example.ui.components.ltrIsolate

/**
 * Dialogs for the bulk card-management actions: file import preview,
 * batch password change, and username-edge rename. Each dialog plans and
 * validates first (pure domain), shows the operator exactly what will
 * happen, and only then calls back to write to the router.
 */

@Composable
fun CardImportPreviewDialog(
    result: CardImport.Result,
    onDismiss: () -> Unit,
    onConfirm: (List<CardImport.ImportedCard>) -> Unit,
    batchIdentity: String = "",
    sessionCount: Int = 1,
) {
    var weakConfirmed by remember { mutableStateOf(false) }
    var largeConfirmed by remember { mutableStateOf(false) }
    val needsWeak = result.requiresWeakConfirmation && !weakConfirmed
    val needsLargeAck = result.isLargeImport && !largeConfirmed
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("معاينة استيراد الكروت", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CardStepHeader(1, "مراجعة الملف", "لا يُنشأ أي كرت قبل تأكيدك")
                result.fatalErrorAr?.let { CardWarningBanner(it) }
                result.warningsAr.forEach { CardWarningBanner(it) }
                if (batchIdentity.isNotBlank()) {
                    Text("هوية دفعة الاستيراد: $batchIdentity")
                }
                CardSummaryStrip(
                    listOf(
                        CardSummaryItem("مقبول", result.accepted.size.toString()),
                        CardSummaryItem("مرفوض", result.rejected.size.toString()),
                        CardSummaryItem("اعتماد ضعيف", result.weakCount.toString()),
                    )
                )
                result.accepted.firstOrNull()?.let { first ->
                    // The real password never renders in preview: a
                    // screenshot/shoulder-surf must not hand out a live
                    // credential before the card is even created/sold.
                    LiveCardPreview(
                        first.username,
                        if (first.password.isEmpty()) "" else "••••••",
                        first.profile,
                        previewOnly = true,
                    )
                    Text("كلمة المرور مخفية في المعاينة عمداً؛ تُكتب على الراوتر كما في الملف")
                    val profiles = result.accepted.map { it.profile }.distinct()
                    Text(
                        "الباقات: ${profiles.take(5).joinToString("، ")}" +
                            if (profiles.size > 5) " و${profiles.size - 5} أخرى" else ""
                    )
                }
                if (result.accepted.size >= 500) {
                    CardWarningBanner(
                        "استيراد كبير (${result.accepted.size} كرتاً) بـ$sessionCount جلسة متوازية: " +
                            "راوتر ضعيف المعالج قد يبطؤ أو يقطع الجلسات. قلّل الجلسات من إعدادات " +
                            "التوليد أو قسّم الملف إن لاحظت بطئاً؛ الانقطاع يُستأنف من سجل الدفعة دون تكرار."
                    )
                }
                if (result.isLargeImport) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clickable(role = androidx.compose.ui.semantics.Role.Button) {
                                largeConfirmed = !largeConfirmed
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        androidx.compose.material3.Checkbox(
                            checked = largeConfirmed,
                            onCheckedChange = { largeConfirmed = it },
                        )
                        Text("أفهم حمل الاستيراد الكبير على الراوتر وأريد المتابعة")
                    }
                }
                if (result.rejected.isNotEmpty()) {
                    Text("أسباب الرفض (أول 10):", fontWeight = FontWeight.Bold)
                    result.rejected.take(10).forEach {
                        Text("سطر ${it.sourceLine}: ${ltrIsolate(it.username)} — ${it.reasonAr}")
                    }
                }
                if (result.requiresWeakConfirmation) {
                    CardWarningBanner(
                        "${result.weakCount} كرتاً باعتماد ضعيف (كلمة مرور فارغة أو تساوي الاسم " +
                            "أو أقصر من 6): من يعرف اسم المستخدم قد يدخل بسهولة."
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clickable(role = androidx.compose.ui.semantics.Role.Button) {
                                weakConfirmed = !weakConfirmed
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        androidx.compose.material3.Checkbox(
                            checked = weakConfirmed,
                            onCheckedChange = { weakConfirmed = it },
                        )
                        Text("أفهم المخاطرة وأريد الاستيراد كما هو")
                    }
                }
                Text(
                    "الإنشاء يمر بسجل الدفعات وصندوق العمليات المعلقة، فلا يتكرر كرت عند انقطاع الاتصال."
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = result.accepted.isNotEmpty() && !needsWeak && !needsLargeAck,
                onClick = { onConfirm(result.accepted) },
            ) { Text("إنشاء ${result.accepted.size} كرتاً على الراوتر") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
    )
}

@Composable
fun BatchPasswordDialog(
    selectedCount: Int,
    onDismiss: () -> Unit,
    onConfirm: (BatchCredentialChange.PasswordMode, String) -> Unit,
) {
    var mode by remember { mutableStateOf(BatchCredentialChange.PasswordMode.RANDOM_ALPHANUMERIC) }
    var fixed by remember { mutableStateOf("") }
    var weakAck by remember(mode, fixed) { mutableStateOf(false) }
    val plan = remember(mode, fixed, selectedCount) {
        BatchCredentialChange.planPasswords(
            usernames = List(selectedCount) { "card$it" },
            mode = mode,
            fixedPassword = fixed,
        )
    }
    val labels = listOf(
        BatchCredentialChange.PasswordMode.RANDOM_ALPHANUMERIC to "عشوائية قوية (أحرف وأرقام)",
        BatchCredentialChange.PasswordMode.RANDOM_FOUR_DIGIT to "رقم عشوائي من 4 أرقام",
        BatchCredentialChange.PasswordMode.FIXED to "كلمة مرور موحدة أكتبها",
        BatchCredentialChange.PasswordMode.SAME_AS_USERNAME to "تساوي اسم المستخدم",
        BatchCredentialChange.PasswordMode.EMPTY to "فارغة (بدون كلمة مرور)",
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تغيير كلمات مرور $selectedCount كرتاً", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CardStepHeader(1, "اختر وضع كلمة المرور", "يُطبق على الكروت المحددة فقط")
                labels.forEach { (value, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = mode == value,
                                role = Role.RadioButton,
                            ) { mode = value },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = mode == value, onClick = null)
                        Text(label)
                    }
                }
                if (mode == BatchCredentialChange.PasswordMode.FIXED) {
                    SecretTextField(value = fixed, onValueChange = { fixed = it }, label = "كلمة المرور الموحدة", modifier = Modifier.fillMaxWidth())
                }
                plan.errorAr?.let { CardWarningBanner(it) }
                plan.weakWarningAr?.let { warning ->
                    CardWarningBanner(warning)
                    Row(
                        modifier = Modifier.fillMaxWidth().selectable(
                            selected = weakAck,
                            role = Role.Checkbox,
                        ) { weakAck = !weakAck },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        androidx.compose.material3.Checkbox(
                            checked = weakAck,
                            onCheckedChange = { weakAck = it },
                        )
                        Text("أقرّ أن كلمات المرور الجديدة ضعيفة وأتحمل مسؤولية بيعها بهذا الشكل")
                    }
                }
                Text("الكروت المطبوعة سابقاً لن تطابق كلمات المرور الجديدة؛ أعد طباعتها بعد التغيير.")
            }
        },
        confirmButton = {
            TextButton(
                enabled = plan.errorAr == null && selectedCount > 0 && (plan.weakWarningAr == null || weakAck),
                onClick = { onConfirm(mode, fixed) },
            ) { Text("تطبيق على الراوتر") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
    )
}

@Composable
fun BatchEdgeRenameDialog(
    selected: List<String>,
    allExistingNames: Set<String>,
    onDismiss: () -> Unit,
    onConfirm: (List<BatchCredentialChange.Rename>) -> Unit,
) {
    var operation by remember { mutableStateOf(BatchCredentialChange.EdgeOperation.ADD_PREFIX) }
    var edge by remember { mutableStateOf("") }
    val plan = remember(selected, allExistingNames, operation, edge) {
        if (edge.isBlank()) null
        else BatchCredentialChange.planEdgeRename(selected, allExistingNames, operation, edge)
    }
    val labels = listOf(
        BatchCredentialChange.EdgeOperation.ADD_PREFIX to "إضافة بادئة قبل الاسم",
        BatchCredentialChange.EdgeOperation.REMOVE_PREFIX to "إزالة بادئة من الاسم",
        BatchCredentialChange.EdgeOperation.ADD_SUFFIX to "إضافة لاحقة بعد الاسم",
        BatchCredentialChange.EdgeOperation.REMOVE_SUFFIX to "إزالة لاحقة من الاسم",
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("حواف أسماء ${selected.size} كرتاً", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CardStepHeader(1, "اختر العملية والحافة", "تُفحص التصادمات قبل أي كتابة")
                labels.forEach { (value, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = operation == value,
                                role = Role.RadioButton,
                            ) { operation = value },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = operation == value, onClick = null)
                        Text(label)
                    }
                }
                OutlinedTextField(
                    value = edge,
                    onValueChange = { edge = it },
                    label = { Text("البادئة / اللاحقة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                plan?.let { p ->
                    CardSummaryStrip(
                        listOf(
                            CardSummaryItem("سيُعاد تسميته", p.renames.size.toString()),
                            CardSummaryItem("بلا تغيير", p.skippedUnchanged.size.toString()),
                            CardSummaryItem("أخطاء", p.errorsAr.size.toString()),
                        )
                    )
                    p.renames.take(5).forEach { Text("${it.oldName} ← ${it.newName}") }
                    p.errorsAr.take(5).forEach { CardWarningBanner(it) }
                }
                CardWarningBanner(
                    "إعادة تسمية كرت متصل حالياً قد تقطع جلسته، والكروت المطبوعة بالاسم القديم لن تعمل."
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = plan?.isExecutable == true,
                onClick = { plan?.let { onConfirm(it.renames) } },
            ) { Text("تطبيق على الراوتر") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
    )
}
