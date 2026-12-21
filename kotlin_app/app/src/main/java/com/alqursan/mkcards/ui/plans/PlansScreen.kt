package com.alqursan.mkcards.ui.plans

// شاشة الباقات — مطابق: mkcards/ui_flet/views/plans.py :: _build_plans_loaded_view
// البنية الأصلية:
//   شريط علوي: تحديث + إضافة باقة + استيراد باقات الهوتسبوت/اليوزرمنجر
//   بطاقات الباقات: الاسم + رقائق (السعر/الوقت/التحميل/الصلاحية/عدد الكروت المرتبطة/قالب الطباعة)
//   إجراءات البطاقة: تعديل / حذف (RED_500) — واختيار الباقة (on_select)
//   وضع الباقة: هوتسبوت / User Manager / RADIUS خارجي (plan_mode_label)
//   ترقيم الصفحات: build_pagination
//   الحذف: تأكيد plan_delete_confirm + تحذير الكروت المرتبطة plans_table_linked_cards

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alqursan.mkcards.i18n.MkStrings
import com.alqursan.mkcards.ui.addcards.MkFormat
import com.alqursan.mkcards.ui.addcards.MkPlan
import com.alqursan.mkcards.ui.addcards.PlanMode
import com.alqursan.mkcards.ui.theme.MkColors

@Composable
fun PlansScreen(
    plans: List<MkPlan>,
    selectedPlanId: String?,
    onSelectPlan: (MkPlan) -> Unit,
    onEditPlan: (MkPlan) -> Unit,
    onDeletePlan: (MkPlan) -> Unit,
    onAddPlan: () -> Unit,
    onRefresh: () -> Unit,
    onImportHotspot: () -> Unit,
    onImportUserManager: () -> Unit,
    loading: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().padding(12.dp)) {
        // شريط الأدوات — toolbar_item + action_btn
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(MkStrings.plansTitle, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onRefresh) {
                Icon(Icons.Filled.Refresh, contentDescription = MkStrings.refresh)
            }
            Button(onClick = onAddPlan) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(MkStrings.addPlan)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
            OutlinedButton(onClick = onImportHotspot) { Text(MkStrings.plansImportHotspot) }
            OutlinedButton(onClick = onImportUserManager) { Text(MkStrings.plansImportUsermanager) }
        }

        if (loading) {
            Text(MkStrings.loadingData, modifier = Modifier.padding(top = 12.dp),
                style = MaterialTheme.typography.bodySmall)
            return@Column
        }
        if (plans.isEmpty()) {
            Text(
                MkStrings.plansEmpty,
                modifier = Modifier.padding(top = 24.dp).fillMaxWidth(),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@Column
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(top = 12.dp),
        ) {
            items(plans, key = { it.id }) { plan ->
                PlanCard(
                    plan = plan,
                    selected = plan.id == selectedPlanId,
                    onSelect = { onSelectPlan(plan) },
                    onEdit = { onEditPlan(plan) },
                    onDelete = { onDeletePlan(plan) },
                )
            }
        }
    }
}

/** بطاقة باقة — plan_card: الاسم + chips + وضع الباقة + إجراءات التعديل/الحذف */
@Composable
fun PlanCard(
    plan: MkPlan,
    selected: Boolean,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onSelect,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
            else MaterialTheme.colorScheme.surface,
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(plan.name, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                    modifier = Modifier.weight(1f))
                PlanModeChip(plan.mode)
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = MkStrings.edit)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = MkStrings.delete,
                        tint = MkColors.DeleteRed) // RED_500 كما في الأصل
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                plan.price?.let { AssistChip(onClick = {}, label = {
                    Text(MkStrings.plansTablePrice + ": " + MkFormat.number(it)) }) }
                plan.timeHours?.let { AssistChip(onClick = {}, label = {
                    Text(MkStrings.plansTableTime + ": $it") }) }
                plan.downloadGb?.let { AssistChip(onClick = {}, label = {
                    Text(MkStrings.plansTableDownload + ": " + MkFormat.number(it)) }) }
                plan.validityDays?.let { AssistChip(onClick = {}, label = {
                    Text(MkStrings.plansTableValidity + ": $it") }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                plan.linkedCards?.let { AssistChip(onClick = {}, label = {
                    Text(MkStrings.plansTableLinkedCards + ": $it") }) }
                plan.linkedDesignName?.let { AssistChip(onClick = {}, label = {
                    Text(MkStrings.hotspotPrintTemplate + ": $it") }) }
            }
        }
    }
}

@Composable
private fun PlanModeChip(mode: PlanMode) {
    val label = when (mode) {
        PlanMode.HOTSPOT -> MkStrings.planModeHotspot
        PlanMode.USERMANAGER -> MkStrings.planModeUsermanager
        PlanMode.EXTERNAL -> MkStrings.planModeExternal
    }
    AssistChip(onClick = {}, label = { Text(label, fontSize = 11.sp) })
}
