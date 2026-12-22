package com.alqursan.mkcards.ui.addcards

// شاشة إضافة كروت الهوتسبوت — التجميع الكامل
// مطابق: mkcards/ui_flet/views/hotspot_add_cards/view.py :: _HotspotAddCardsView
// التخطيط الأصلي (من التعليقات الحرفية في الكود):
//   العمود الأيسر  : أعلى = جدول آخر الدفعات (_RecentBatchesTable)
//                    أسفل = معاينة الكرت (_TemplatePreview)
//   العمود الأيمن : القسم الأول = نموذج خيارات الباقة (_PlanOptionsForm)
//                   القسم الثاني = التسجيل + PDF (_RegisterBox)
//                   القسم الثالث = خيارات الطباعة + إنشاء الدفعة (_PrintBox)
// الاتجاه RTL مع شريط أدوار (Hotspot) كما في tabs_add_cards

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alqursan.mkcards.i18n.MkStrings
import com.alqursan.mkcards.ui.theme.MkColors

@Composable
fun HotspotAddCardsScreen(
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
    var showAddModeDialog by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }

    val selectedPlan = plans.firstOrNull { it.id == form.planId }
    val selectedRouter = routers.firstOrNull { it.id == form.routerId }

    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp)
            .scrollable(rememberScrollState(), Orientation.Vertical, reverseDirection = true),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // العمود الأيسر (في RTL يظهر أولاً يميناً) — الترتيب نفسه كما في الأصل
        Column(
            modifier = Modifier
                .width(340.dp)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RecentBatchesTable(
                title = MkStrings.hotspotRecentPrintsTitle,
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

        // العمود الأيمن — الأقسام الثلاثة بنفس ترتيب الأصل
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PlanOptionsForm(
                title = MkStrings.hotspotPlanOptionsTitle,
                state = form,
                plans = plans,
                routers = routers,
                salePoints = salePoints,
                onStateChange = { form = it },
                onOpenPlanPicker = { /* حوار اختيار الباقة — hotspot_local_plans_label */ },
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
                onAdd = {
                    // _on_add: التحقق من err_hotspot_plan_has_no_ending_limit ثم حوار الطريقة
                    if (selectedPlan?.timeHours == null &&
                        selectedPlan?.validityDays == null &&
                        selectedPlan?.downloadGb == null
                    ) {
                        flowStep = AddFlowStep.IDLE // أعرض الخطأ في التطبيق الفعلي
                    } else {
                        showAddModeDialog = true
                    }
                },
                onOpenImportTab = { },
            )
        }
    }

    if (showAddModeDialog) {
        AddModeDialog(
            onDismiss = { showAddModeDialog = false },
            onPickMikrotik = {
                showAddModeDialog = false
                showConfirmDialog = true
            },
            onPickLocalOnly = {
                showAddModeDialog = false
                showConfirmDialog = true
            },
        )
    }

    if (showConfirmDialog) {
        ConfirmCreateBatchDialog(
            planName = selectedPlan?.name ?: "—",
            serverProfile = selectedRouter?.serverProfile ?: selectedPlan?.serverProfile,
            cardsCount = form.cardsCount,
            pagesCount = form.pagesCount,
            cardStart = form.cardStart,
            cardEnd = form.cardEnd,
            codeLength = form.usernameLength,
            codeStartsWith = null,
            codeEndsWith = null,
            rateLimit = selectedPlan?.rateLimit,
            sharedUsers = selectedPlan?.sharedUsers,
            downloadValue = selectedPlan?.downloadGb?.let { "${MkFormat.number(it)} GB" },
            timeValue = selectedPlan?.timeHours?.let { "$it" },
            validityValue = selectedPlan?.validityDays?.let { "$it" },
            salePrice = selectedPlan?.price?.let { MkFormat.number(it) },
            fixedPassword = form.fixedPassword.takeIf { it.isNotBlank() },
            autoProvision = true,
            distributorName = null,
            groceryAccountName = form.salePoint?.accountName,
            onDismiss = { showConfirmDialog = false },
            onConfirm = {
                showConfirmDialog = false
                flowStep = AddFlowStep.CREATING
            },
        )
    }
}
