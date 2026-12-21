package com.alqursan.mkcards.ui.addcards

// شاشة إضافة كروت اليوزرمنجر — Layout مطابق للأصل
// مطابق: mkcards/ui_flet/views/usermanager_add_cards/view.py :: _UserManagerAddCardsView
// التعليق الحرفي في الأصل: «تجميع شاشة إضافة كروت اليوزرمنجر (Layout فقط)»
// نفس تخطيط الهوتسبوت تماماً مع فروقات النصوص:
//   عنوان الجدول: إضافة كروت (add_cards) — وطريقة الطباعة: usermanager_print_mode
//   والباقات: usermanager_tab_add_cards / views.plans

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alqursan.mkcards.i18n.MkStrings

@Composable
fun UserManagerAddCardsScreen(
    plans: List<MkPlan>,
    routers: List<MkRouter>,
    salePoints: List<MkSalePoint>,
    batches: List<MkBatch>,
    loading: Boolean,
    modifier: Modifier = Modifier,
) {
    var form by remember { mutableStateOf(AddCardsFormState()) }
    var recordMode by remember { mutableStateOf(RecordMode.NEW_BATCH) }
    var existingBatchId by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var printMode by remember { mutableStateOf(PrintMode.DEFAULT) }
    var selectedBatchId by remember { mutableStateOf<String?>(null) }
    var flowStep by remember { mutableStateOf(AddFlowStep.IDLE) }

    val selectedPlan = plans.firstOrNull { it.id == form.planId }

    Row(
        modifier = modifier.fillMaxSize().padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier
                .width(340.dp)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RecentBatchesTable(
                title = MkStrings.usermanagerTabAddCards, // إضافة كروت — كما في الأصل
                batches = batches,
                selectedBatchId = selectedBatchId,
                onSelectBatch = { selectedBatchId = it.id },
                loading = loading,
            )
            TemplatePreview(
                plan = selectedPlan,
                designName = selectedPlan?.linkedDesignName ?: "Default_Design",
                elements = DesignElements(showSalePoint = form.showSalePointOnCard),
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PlanOptionsForm(
                title = MkStrings.usermanagerTabAddCards,
                state = form,
                plans = plans,
                routers = routers,
                salePoints = salePoints,
                onStateChange = { form = it },
                onOpenPlanPicker = { },
                onOpenSalePointPicker = { },
                onOpenPasswordStylePicker = { },
                onGoToCardDesigns = { },
                onAddPlan = { },
                onAddRouter = { },
            )
            RegisterBox(
                recordMode = recordMode,
                onRecordModeChange = { recordMode = it },
                existingBatchId = existingBatchId,
                onExistingBatchIdChange = { existingBatchId = it },
                note = note,
                onNoteChange = { note = it },
                onOpenOutputDir = { },
                onRenderPdf = { },
            )
            PrintBox(
                mode = printMode,
                onModeChange = { printMode = it },
                flowStep = flowStep,
                progressDone = 0,
                progressTotal = form.cardsCount,
                onAdd = { flowStep = AddFlowStep.CREATING },
                onOpenImportTab = { },
            )
        }
    }
}
