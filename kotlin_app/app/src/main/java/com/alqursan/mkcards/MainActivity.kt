package com.alqursan.mkcards

// نقطة الدخول + قلب الشاشات — بنفس ترتيب تبويبات MKCards الأصلية
// hotspot_tab_add_cards (إضافة كروت) / hotspot_tab_manage_plans (إدارة الباقات)
// usermanager_tab_add_cards / usermanager_tab_manage_plans / التصاميم والمعاينة

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alqursan.mkcards.i18n.MkStrings
import com.alqursan.mkcards.ui.addcards.HotspotAddCardsScreen
import com.alqursan.mkcards.ui.addcards.MkBatch
import com.alqursan.mkcards.ui.addcards.MkPlan
import com.alqursan.mkcards.ui.addcards.MkRouter
import com.alqursan.mkcards.ui.addcards.MkSalePoint
import com.alqursan.mkcards.ui.addcards.PlanMode
import com.alqursan.mkcards.ui.addcards.UserManagerAddCardsScreen
import com.alqursan.mkcards.ui.dashboard.DashboardScreen
import com.alqursan.mkcards.ui.dashboard.DashboardSnapshot
import com.alqursan.mkcards.ui.dashboard.MkDashBatch
import com.alqursan.mkcards.ui.dashboard.RouterPanelState
import com.alqursan.mkcards.ui.designs.CardDesignPreview
import com.alqursan.mkcards.ui.maintenance.ExpiredMaintenanceScreen
import com.alqursan.mkcards.ui.maintenance.ExpiredMaintenanceState
import com.alqursan.mkcards.ui.plans.PlansScreen
import com.alqursan.mkcards.ui.sync.LedgerSyncStatusBanner
import com.alqursan.mkcards.ui.sync.LedgerSyncMode
import com.alqursan.mkcards.ui.sync.LedgerSyncStatus
import com.alqursan.mkcards.ui.sync.LocalRouterSyncDialog
import com.alqursan.mkcards.ui.sync.LocalRouterSyncStage
import com.alqursan.mkcards.ui.sync.LocalRouterSyncUiState
import com.alqursan.mkcards.ui.theme.MkCardsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MkCardsTheme {
                Surface(modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background) {
                    AppRoot()
                }
            }
        }
    }
}

enum class AppDestination(val title: String) {
    DASHBOARD("dashboard"),                    // الشاشة الرئيسية — views/main.py + dashboard_content.py
    HOTSPOT_ADD_CARDS("hotspot_tab_add_cards"),
    HOTSPOT_PLANS("hotspot_tab_manage_plans"),
    UM_ADD_CARDS("usermanager_tab_add_cards"),
    UM_PLANS("usermanager_tab_manage_plans"),
    CARD_DESIGNS("nav_card_designs"),
    SYNC_STATUS("owner_ledger_sync"),          // المزامنة — views/ledger_sync_status.py
    EXPIRED_MAINTENANCE("expired_maintenance"), // الصيانة — views/usermanager_system.py
}

@Composable
fun AppRoot() {
    var destination by remember { mutableStateOf(AppDestination.HOTSPOT_ADD_CARDS) }

    // بيانات العرض الحالية — تُستبدل لاحقاً بمزودات الحالة الحقيقية
    // (routers/plans/batches من infra/storage كما في الأصل)
    val plans = remember { samplePlans() }
    val routers = remember { listOf(MkRouter("r1", "MikroTik-Home", serverProfile = "default")) }
    val salePoints = remember { listOf(MkSalePoint("s1", "بقالة النور", number = "1")) }
    val batches = remember { listOf(
        MkBatch(id = "b1", batchNumber = "10", planName = plans[0].name, count = 50,
            createdAt = "2024-01-01", status = "done"),
        MkBatch(id = "b2", batchNumber = "11", planName = plans[1].name, count = 20,
            createdAt = "2024-01-02", status = "done", isUrgent = true),
    ) }

    // بيانات الشاشة الرئيسية — DashboardSnapshot بنفس حقول البايت كود
    val snapshot = remember {
        DashboardSnapshot(
            key = "s1", loadedAt = 0L, selectedRouterId = 1, selectedRouterName = "MikroTik-Home",
            recentBatches = listOf(MkDashBatch("دفعة 10", "10", 50, "2024-01-01")),
            totalCardCount = 70,
            routerPanelState = RouterPanelState(
                selectedRouterName = "MikroTik-Home", routerStatusText = "-", cpuValue = "3%",
                temperatureValue = "38 C", memoryValue = "128M / 256M", versionValue = "7.14",
                activeCountValue = "4", usermanagerCardsTotal = 20, hotspotCardsTotal = 50,
            ),
        )
    }
    // حالة المزامنة — owner_ledger_sync_status
    val ledgerSync = remember { LedgerSyncStatus(mode = LedgerSyncMode.LOCAL, localMode = true) }
    // حالة الصيانة — _expired_maintenance_state
    val maintenance = remember { ExpiredMaintenanceState() }

    when (destination) {
        AppDestination.DASHBOARD -> DashboardScreen(
            snapshot = snapshot, loading = false, isRtl = true, narrowView = false,
            onOpenView = {}, onRefresh = {}, onCreateCloud = {}, onManageRouters = {},
            onOpenNeighbors = {}, onNetWatchForNeighbor = {}, onRebootRouter = {},
            onOpenIpBindings = {})
        AppDestination.SYNC_STATUS -> Column {
            LedgerSyncStatusBanner(
                status = ledgerSync, isArabic = true,
                onSync = {}, onOpenReview = {},
                modifier = Modifier.padding(12.dp))
            LocalRouterSyncDialog(
                isRtl = true,
                state = LocalRouterSyncUiState(stage = LocalRouterSyncStage.PREPARING, done = 2, total = 5, progress = 0.4f),
                onContinue = {}, onDismiss = {})
        }
        AppDestination.EXPIRED_MAINTENANCE -> ExpiredMaintenanceScreen(
            state = maintenance, isArabic = true, hasRouter = true,
            onRunStep = {}, onDeleteWithSalesChanged = {})
        AppDestination.HOTSPOT_ADD_CARDS -> HotspotAddCardsScreen(
            plans = plans.filter { it.mode == PlanMode.HOTSPOT },
            routers = routers, salePoints = salePoints, batches = batches, loading = false)
        AppDestination.HOTSPOT_PLANS -> PlansScreen(
            plans = plans.filter { it.mode == PlanMode.HOTSPOT },
            selectedPlanId = null,
            onSelectPlan = {}, onEditPlan = {}, onDeletePlan = {},
            onAddPlan = {}, onRefresh = {},
            onImportHotspot = {}, onImportUserManager = {}, loading = false)
        AppDestination.UM_ADD_CARDS -> UserManagerAddCardsScreen(
            plans = plans.filter { it.mode == PlanMode.USERMANAGER },
            routers = routers, salePoints = salePoints, batches = batches, loading = false)
        AppDestination.UM_PLANS -> PlansScreen(
            plans = plans.filter { it.mode == PlanMode.USERMANAGER },
            selectedPlanId = null,
            onSelectPlan = {}, onEditPlan = {}, onDeletePlan = {},
            onAddPlan = {}, onRefresh = {},
            onImportHotspot = {}, onImportUserManager = {}, loading = false)
        AppDestination.CARD_DESIGNS -> CardDesignPreview(
            designName = "Default_Design", cardWidthMm = 86, cardHeightMm = 54)
    }

    // ملاحظة: شريط التنقل السفلي يُضاف عند دمج nav.py الأصلي؛
    // عناوينه مطابقة لـ hotspot_tab_* و usermanager_tab_* و nav_card_designs في MkStrings
}

private fun samplePlans() = listOf(
    MkPlan(id = "p1", name = "باقة يومية", price = 500.0, timeHours = 24,
        downloadGb = 5.0, rateLimit = "2M/2M", sharedUsers = 1,
        serverProfile = "default", mode = PlanMode.HOTSPOT),
    MkPlan(id = "p2", name = "باقة أسبوعية", price = 2500.0, validityDays = 7,
        downloadGb = 30.0, rateLimit = "4M/4M", sharedUsers = 1,
        mode = PlanMode.HOTSPOT),
    MkPlan(id = "p3", name = "UM شهري", price = 10000.0, validityDays = 30,
        downloadGb = 100.0, mode = PlanMode.USERMANAGER),
)
