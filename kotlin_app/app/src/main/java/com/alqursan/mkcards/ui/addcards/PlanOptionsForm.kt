package com.alqursan.mkcards.ui.addcards

// نموذج خيارات الباقة — القسم الأول في العمود الأيمن
// مطابق: mkcards/ui_flet/views/hotspot_add_cards/plan_options_form.py :: _PlanOptionsForm
// الترتيب الأصلي للحقول كما في build():
//   باقة (plan picker) → نقطة البيع + إظهارها على الكرت → عدد الصفحات/الكروت
//   → بداية/نهاية الكرت → نمط الاسم + طوله + حالته → نمط المرور + طوله + حالته
//   → كلمة مرور ثابتة → استبعاد حرف/رقم → الانتقال إلى تصاميم الكروت

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ManageSearch
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.alqursan.mkcards.i18n.MkStrings
import com.alqursan.mkcards.ui.components.SectionHeader

@Composable
fun PlanOptionsForm(
    title: String,
    state: AddCardsFormState,
    plans: List<MkPlan>,
    routers: List<MkRouter>,
    salePoints: List<MkSalePoint>,
    onStateChange: (AddCardsFormState) -> Unit,
    onOpenPlanPicker: () -> Unit,
    onOpenSalePointPicker: () -> Unit,
    onOpenPasswordStylePicker: () -> Unit,
    onGoToCardDesigns: () -> Unit,
    onAddPlan: () -> Unit,
    onAddRouter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(title, hint = MkStrings.hotspotAddCardsTipProvision)
        Spacer(Modifier.height(8.dp))

        // 1) الباقة — _build_plan_picker_field (MANAGE_SEARCH / ARROW_DROP_DOWN)
        PickerField(
            label = MkStrings.hotspotTablePlan,
            value = plans.firstOrNull { it.id == state.planId }?.name
                ?: MkStrings.chooseAction,
            leadingIcon = Icons.Filled.ManageSearch,
            onClick = onOpenPlanPicker,
        )

        // 2) نقطة البيع — _build_sale_point_picker_field (STORE) + إظهارها على الكرت
        PickerField(
            label = MkStrings.hotspotSalePoint,
            value = state.salePoint?.let {
                it.name + (it.number?.let { n -> " · " + MkStrings.salePointNumber + " $n" } ?: "")
            } ?: MkStrings.salePointBlank,
            leadingIcon = Icons.Filled.Store,
            onClick = onOpenSalePointPicker,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = state.showSalePointOnCard,
                onCheckedChange = { onStateChange(state.copy(showSalePointOnCard = it)) },
            )
            Text(MkStrings.salePointShowOnCard, style = MaterialTheme.typography.bodyMedium)
        }

        // 3) عدد الصفحات / عدد الكروت — _field_with_stepper + _configure_count_field_hint
        //    (اجعل حقل عدد الصفحات فارغاً لتغيير عدد الكروت — cards_count_pages_empty_hint)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StepperField(
                label = MkStrings.hotspotPagesCount,
                value = state.pagesCount?.toString() ?: "",
                onValue = { txt ->
                    val v = txt.toIntOrNull()
                    onStateChange(state.copy(pagesCount = v))
                },
                modifier = Modifier.weight(1f),
            )
            StepperField(
                label = MkStrings.hotspotCardsCount,
                value = state.cardsCount.toString(),
                onValue = { txt ->
                    onStateChange(state.copy(cardsCount = txt.toIntOrNull() ?: 0))
                },
                modifier = Modifier.weight(1f),
            )
        }
        if (state.pagesCount == null) {
            Text(
                MkStrings.cardsCountPagesEmptyHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // 4) بداية/نهاية الكرت — _on_start_change/_on_end_change + _sync_sequence_fields
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StepperField(
                label = MkStrings.hotspotCardStart,
                value = state.cardStart.toString(),
                onValue = { onStateChange(state.copy(cardStart = it.toIntOrNull() ?: 1)) },
                modifier = Modifier.weight(1f),
            )
            StepperField(
                label = MkStrings.hotspotCardEnd,
                value = state.cardEnd.toString(),
                onValue = { onStateChange(state.copy(cardEnd = it.toIntOrNull() ?: 1)) },
                modifier = Modifier.weight(1f),
            )
        }

        // 5) نمط الاسم وطوله وحالته — hotspot_username_pattern / hotspot_letter_case
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CharsetChips(
                label = MkStrings.hotspotUsernamePattern,
                selected = state.usernameCharset,
                onPick = { onStateChange(state.copy(usernameCharset = it)) },
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = state.usernameLength.toString(),
                onValueChange = { onStateChange(state.copy(usernameLength = it.toIntOrNull() ?: 6)) },
                label = { Text(MkStrings.batchCodeLength) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
            FilterChip(
                selected = state.usernameUpperCase,
                onClick = { onStateChange(state.copy(usernameUpperCase = true)) },
                label = { Text(MkStrings.hotspotLetterCaseUpper) },
            )
            FilterChip(
                selected = !state.usernameUpperCase,
                onClick = { onStateChange(state.copy(usernameUpperCase = false)) },
                label = { Text(MkStrings.hotspotLetterCaseLower) },
            )
        }

        // 6) نمط المرور وطوله وحالته — _build_password_style_picker_field (PASSWORD)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
            PickerField(
                label = MkStrings.hotspotPasswordPattern,
                value = passwordStyleLabel(state.passwordStyle),
                leadingIcon = Icons.Filled.Password,
                onClick = onOpenPasswordStylePicker,
                modifier = Modifier.weight(1f),
            )
            if (state.passwordStyle != PasswordStyle.FIXED && state.passwordStyle != PasswordStyle.EMPTY) {
                OutlinedTextField(
                    value = state.passwordLength.toString(),
                    onValueChange = { onStateChange(state.copy(passwordLength = it.toIntOrNull() ?: 6)) },
                    label = { Text(MkStrings.batchPasswordLength) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // 7) كلمة مرور ثابتة — batch_fixed_password (عند اختيار النمط الثابت)
        if (state.passwordStyle == PasswordStyle.FIXED) {
            OutlinedTextField(
                value = state.fixedPassword,
                onValueChange = { onStateChange(state.copy(fixedPassword = it)) },
                label = { Text(MkStrings.batchFixedPassword) },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            )
        }

        // 8) استبعاد حرف/رقم — generation_exclude_char + التفعيل + التلميح
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
            Checkbox(
                checked = state.excludeCharEnabled,
                onCheckedChange = { onStateChange(state.copy(excludeCharEnabled = it)) },
            )
            Text(MkStrings.generationExcludeChar, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.width(8.dp))
            if (state.excludeCharEnabled) {
                OutlinedTextField(
                    value = state.excludeChar,
                    onValueChange = { onStateChange(state.copy(excludeChar = it.take(1))) },
                    label = { Text(MkStrings.generationExcludeCharHint) },
                    modifier = Modifier.width(120.dp),
                )
            }
        }

        // 9) أزرار الانتقال والإضافة — go_to_card_designs / add_plan / add_router
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 12.dp)) {
            OutlinedButton(onClick = onGoToCardDesigns, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Palette, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(MkStrings.goToCardDesigns)
            }
            OutlinedButton(onClick = onAddPlan) { Text(MkStrings.addPlan) }
            OutlinedButton(onClick = onAddRouter) { Text(MkStrings.addRouter) }
        }
    }
}

@Composable
private fun passwordStyleLabel(style: PasswordStyle): String = when (style) {
    PasswordStyle.SAME_AS_USERNAME -> MkStrings.pwdSameAsUsername
    PasswordStyle.RANDOM -> MkStrings.pwdRandom
    PasswordStyle.FIXED -> MkStrings.pwdFixed
    PasswordStyle.EMPTY -> MkStrings.hotspotPwdEmpty
}

/** حقل منتقي عام — يطابق _build_plan_picker_field / _build_sale_point_picker_field */
@Composable
fun PickerField(
    label: String,
    value: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(onClick = onClick, modifier = modifier.fillMaxWidth().height(56.dp)) {
        Icon(leadingIcon, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
            Text(label, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
        }
        Icon(Icons.Filled.ArrowDropDown, contentDescription = MkStrings.chooseAction)
    }
}

/** حقل بعدّاد +/- — مطابق _field_with_stepper (REMOVE/ADD_CIRCLE_OUTLINE) */
@Composable
fun StepperField(
    label: String,
    value: String,
    onValue: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValue,
            label = { Text(label) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
        )
        androidx.compose.material3.IconButton(onClick = {
            val n = (value.toIntOrNull() ?: 0)
            if (n > 0) onValue((n - 1).toString())
        }) { Icon(Icons.Filled.RemoveCircleOutline, contentDescription = "decrease") }
        androidx.compose.material3.IconButton(onClick = {
            onValue(((value.toIntOrNull() ?: 0) + 1).toString())
        }) { Icon(Icons.Filled.AddCircleOutline, contentDescription = "increase") }
    }
}

/** رقائق مجموعة التوليد — مطابق constants.py :: build_generation_alphabet */
@Composable
fun CharsetChips(
    label: String,
    selected: Charset,
    onPick: (Charset) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            FilterChip(selected = selected == Charset.ALNUM, onClick = { onPick(Charset.ALNUM) },
                label = { Text(MkStrings.hotspotCharsetAlnum) })
            FilterChip(selected = selected == Charset.LETTERS, onClick = { onPick(Charset.LETTERS) },
                label = { Text(MkStrings.hotspotCharsetLetters) })
            FilterChip(selected = selected == Charset.DIGITS, onClick = { onPick(Charset.DIGITS) },
                label = { Text(MkStrings.hotspotCharsetDigits) })
        }
    }
}
