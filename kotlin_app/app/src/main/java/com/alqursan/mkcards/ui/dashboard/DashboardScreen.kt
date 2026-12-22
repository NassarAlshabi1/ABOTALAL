package com.alqursan.mkcards.ui.dashboard

// مطابق: mkcards/ui_flet/views/main.py + views/dashboard_content.py + dashboard_sections/*
// الشاشة الرئيسية (Main): «الصفحة الرئيسية تعرض بطاقات الخدمات فقط، وأي صفحة فرعية تُعرض
// منفصلة مع زر رجوع في AppBar للعودة إلى الرئيسية.»
//
// تركيب _build_dashboard_loaded_view المثبت من البايت كود:
//   شريط إحصاءات (_build_dashboard_stat_strip) ← بانر الإعلانات ← بطاقة محفظة الجوال
//   ← لوحة معلومات الراوتر (_build_router_info_panel) ← لوحة الجيران (_build_neighbor_panel)
//   ← الخدمات (build_service_panels) ← الأنشطة الحديثة ← الإرشاد والمساعدة ← حول التطبيق
// سياق السمة _build_theme_ctx (ثوابت حرفية):
//   ألوان الأقسام #2DD4BF/#0F766E/#FBBF24/#B7791F/#34D399/#047857
//   نقاط التوقف: 920 (compact) / 560 (narrow) / 1280 (wide) / 1540 (large desktop)
// السحب للتحديث في الجوال (_on_mobile_dashboard_scroll): «اسحب للأسفل لتحديث» →
//   «اسحب أكثر لتحديث» → «جارٍ التحديث ...» (مسافة الزناد 2.0، مهلة 1.15 ثانية)
// تأجيل تحديث النظرة العامة: 0.35 ثانية (_deferred_overview_refresh)
// مهلة تسوية التحميل: 15.0 ثانية (_schedule_loading_settle في build_dashboard_view)

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsEthernet
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alqursan.mkcards.i18n.MkStrings
import com.alqursan.mkcards.ui.theme.MkColors

// ---------- سياق السمة: ثوابت _build_theme_ctx الحرفية ----------
object DashColors {
    val Teal300 = Color(0xFF2DD4BF)
    val Teal700 = Color(0xFF0F766E)
    val Gold300 = Color(0xFFFBBF24)
    val Gold700 = Color(0xFFB7791F)
    val Green300 = Color(0xFF34D399)
    val Green700 = Color(0xFF047857)
    val CyanNote = Color(0xFF67E8F9)      // لون بطاقة إحصاء الإنشاق #67E8F9/#0E7490
    val CyanDark = Color(0xFF0E7490)
    val AmberWarning = Color(0xFFF59E0B)  // لون دفعة/تفصيل مميز (#F59E0B في hub)
    val ErrorLight = Color(0xFFF87171)    // #F87171
    val ErrorDark = Color(0xFFB91C1C)     // #B91C1C
    val MintSuccess = Color(0xFFA7F3D0)   // appbar_internet_connected — متصل
    val RedMetric = Color(0xFFFCA5A5)     // قيمة قياس بطاقة الجوال عند الخلل
}

/** حالات التفاصيل الجوال المثبتة في _open_dashboard_detail/_close_dashboard_detail */
enum class DashDetail(val key: String) {
    NONE("home"),
    ROUTER_INFO("router_info"),
    RECENT_ACTIVITY("recent_activity"),
    SUPPORT_HELP("support_help"),
    PURCHASE_COPY("purchase_copy"),
    CLOUD("cloud"),
    NEIGHBORS("neighbors"),
    WINBOX("winbox"),
}

/**
 * الشاشة الرئيسية — build_main_root + build_main_content + build_dashboard_view.
 * «غلاف بسيط للمحتوى فقط بدون قائمة جانبية» + Overlay تحميل التنقل.
 */
@Composable
fun DashboardScreen(
    snapshot: DashboardSnapshot?,
    loading: Boolean,
    isRtl: Boolean,
    narrowView: Boolean,
    onOpenView: (Int) -> Unit,
    onRefresh: () -> Unit,
    onCreateCloud: () -> Unit,
    onManageRouters: () -> Unit,
    onOpenNeighbors: () -> Unit,
    onNetWatchForNeighbor: (NeighborRow) -> Unit,
    onRebootRouter: () -> Unit,
    onOpenIpBindings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var detail by remember { mutableStateOf(DashDetail.NONE) }
    var pullIndicator by remember { mutableStateOf(0) }   // 0 عادي 1 أكثر 2 جارٍ

    Box(modifier = modifier.fillMaxSize()) {
        if (snapshot == null && loading) {
            // _build_dashboard_loading_view: app_title + loading_data (١٤/١٦ فونت، عرض ٢٤)
            LoadingShell()
        } else if (snapshot != null && snapshot.routerPanelState.overviewError != null && detail == DashDetail.NONE) {
            // _build_dashboard_error_view: «فشل تحميل البيانات. يرجى التحقق من الاتصال
            // بالراوتر وإعادة المحاولة.» + زر «إعادة المحاولة»
            ErrorShell(onRetry = onRefresh)
        } else if (snapshot != null) {
            if (detail == DashDetail.NONE) {
                LoadedDashboard(
                    snapshot = snapshot,
                    isRtl = isRtl,
                    narrowView = narrowView,
                    pullIndicator = pullIndicator,
                    onOpenDetail = { detail = it },
                    onRefresh = onRefresh,
                    onCreateCloud = onCreateCloud,
                    onManageRouters = onManageRouters,
                    onOpenNeighbors = onOpenNeighbors,
                    onNetWatchForNeighbor = onNetWatchForNeighbor,
                    onRebootRouter = onRebootRouter,
                    onOpenIpBindings = onOpenIpBindings,
                    onOpenView = onOpenView,
                )
            } else {
                MobileDetailPage(
                    snapshot = snapshot,
                    detail = detail,
                    isRtl = isRtl,
                    onBack = { detail = DashDetail.NONE },
                    onNetWatchForNeighbor = onNetWatchForNeighbor,
                )
            }
        }

        // build_main_root: main_navigation_loading_overlay (شفافية 0.96/0.99، شعارات 90)
        if (loading && snapshot != null) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.96f)),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
                Text(
                    MkStrings.loadingData,
                    modifier = Modifier.padding(top = 64.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun LoadingShell() {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(MkStrings.appTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))
        CircularProgressIndicator()
        Spacer(Modifier.height(12.dp))
        Text(MkStrings.loadingData, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ErrorShell(onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(MkStrings.appTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        // النص المضمّن الحرفي من _build_dashboard_error_view
        Text(
            "فشل تحميل البيانات. يرجى التحقق من الاتصال بالراوتر وإعادة المحاولة.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        // النص المضمّن: «إعادة المحاولة» / Retry
        Button(onClick = onRetry) { Text("إعادة المحاولة") }
    }
}

/** _build_dashboard_loaded_view — العمود الرئيسي كامل */
@Composable
private fun LoadedDashboard(
    snapshot: DashboardSnapshot,
    isRtl: Boolean,
    narrowView: Boolean,
    pullIndicator: Int,
    onOpenDetail: (DashDetail) -> Unit,
    onRefresh: () -> Unit,
    onCreateCloud: () -> Unit,
    onManageRouters: () -> Unit,
    onOpenNeighbors: () -> Unit,
    onNetWatchForNeighbor: (NeighborRow) -> Unit,
    onRebootRouter: () -> Unit,
    onOpenIpBindings: () -> Unit,
    onOpenView: (Int) -> Unit,
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // build_dashboard_hero: شريط العنوان العلوي
        item { HeroSection(isRtl) }
        // بانر الإعلانات المتحرك (build_dashboard_announcement_banner)
        item { AnnouncementBanner() }
        // شريط الإحصاءات _build_dashboard_stat_strip
        item { StatStrip(snapshot) }
        // بطاقة محفظة الجوال _build_mobile_wallet_card
        item { WalletCard(snapshot, isRtl, onOpenDetail) }
        // لوحة معلومات الراوتر
        item { RouterInfoPanel(snapshot.routerPanelState, onOpenDetail, onRefresh, onCreateCloud, onManageRouters) }
        // لوحة الجيران
        item { NeighborsPanel(snapshot.routerPanelState, onOpenNeighbors, onNetWatchForNeighbor) }
        // أقسام الخدمات build_service_panels
        item { ServiceCards(onOpenView) }
        // الأنشطة الحديثة build_recent_activity_panel
        item { RecentActivityPanel(snapshot, onOpenDetail) }
        // الإرشاد والمساعدة
        item { SupportHelpPanel() }
        // حول التطبيق
        item { AboutAppPanel() }
    }
}

/** build_dashboard_hero — عنوان الرصيد/الترحيب العلوي */
@Composable
private fun HeroSection(isRtl: Boolean) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DashColors.Teal700,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                MkStrings.appTitle,
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            Text(MkStrings.dashboardDataReady, color = Color.White.copy(alpha = 0.88f), fontSize = 13.sp)
        }
    }
}

/**
 * بناء شريط الإعلانات: ألوان #FBBF24/#B7791F، أيقونة CAMPAIGN_OUTLINED،
 * النص الاحتياطي المضمّن «سيُفعّل الرابط بعد ربط السيرفر».
 */
@Composable
fun AnnouncementBanner(text: String? = null, url: String? = null) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DashColors.Gold300,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Campaign, contentDescription = null, tint = DashColors.Gold700, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text ?: "الشريط الإعلاني جاهز — سيظهر هنا إعلان السيرفر فور ربطه",
                fontSize = 12.sp,
                color = DashColors.Gold700,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** _build_dashboard_stat_strip — البطاقات الثماني بالمفاتيح والألوان المثبتة */
@Composable
private fun StatStrip(snapshot: DashboardSnapshot) {
    val rp = snapshot.routerPanelState
    val rows = listOf(
        Triple(MkStrings.dashboardDataStatus, MkStrings.dashboardDataReady, DashColors.Teal300),
        Triple(MkStrings.accountingTotalSale, formatMoney(0.0), DashColors.Teal300),
        Triple(MkStrings.dashboardCardTotal, snapshot.totalCardCount.toString(), DashColors.CyanNote),
        Triple(
            MkStrings.dashboardCardsLast30Days + ": ",
            snapshot.recentCardWindowCount.toString(),
            DashColors.CyanNote,
        ),
        Triple(MkStrings.dashboardUsermanagerCards + ": ", rp.usermanagerCardsTotal.toString(), DashColors.Gold300),
        Triple(MkStrings.dashboardCardsRemaining, snapshot.totalCardCount.toString(), DashColors.Gold300),
        Triple(MkStrings.dashboardHotspotCards + ": ", rp.hotspotCardsTotal.toString(), DashColors.Green300),
        Triple(MkStrings.dashboardActiveUsers, rp.activeCountValue.ifEmpty { "0" }, DashColors.Green300),
        Triple(MkStrings.dashboardRouterStatus + ": ", rp.routerStatusText.ifEmpty { "-" }, DashColors.Gold300),
        Triple(MkStrings.dashboardLastUpdate, rp.lastUpdateValue.ifEmpty { "-" }, DashColors.Teal300),
    )
    // بطاقات بعرض متساوٍ على السطح المكتبي، وشبكة صفّين على الجوال
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        for (chunk in rows.chunked(2)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for ((label, value, tone) in chunk) {
                    StatCard(label, value, tone, Modifier.weight(1f))
                }
            }
        }
    }
}

private fun formatMoney(v: Double): String = String.format("%,.2f", v)

/** _stat_card: حاوية 0.16/0.11 عتامة + قيمة 20 فونت + تسمية 11 فونت (nums مثبتة) */
@Composable
private fun StatCard(label: String, value: String, tone: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.16f),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = tone)
        }
    }
}

/** _build_mobile_wallet_card — بطاقة الراوتر الجوالة بأيقونات DEVICES_OTHER/STORAGE */
@Composable
private fun WalletCard(snapshot: DashboardSnapshot, isRtl: Boolean, onOpenDetail: (DashDetail) -> Unit) {
    val rp = snapshot.routerPanelState
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DashColors.Teal700,
        modifier = Modifier.fillMaxWidth().height(128.dp),
        onClick = { onOpenDetail(DashDetail.ROUTER_INFO) },
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Router, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    rp.selectedRouterName ?: MkStrings.routerInfoSelectRouter,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { onOpenDetail(DashDetail.ROUTER_INFO) }) {
                    Icon(Icons.Filled.Refresh, contentDescription = MkStrings.refresh, tint = Color.White)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                RouterMetric(MkStrings.routerCpu, rp.cpuValue, Icons.Filled.Memory)
                RouterMetric(MkStrings.dashboardActiveUsers, rp.activeCountValue.ifEmpty { "0" }, Icons.Filled.Devices)
                RouterMetric(
                    MkStrings.routerTemperature,
                    rp.temperatureValue.ifEmpty { "-" },
                    Icons.Filled.Thermostat,
                    valueColor = if (rp.temperatureRequiresCooling) DashColors.RedMetric else Color.White,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(MkStrings.dashboardMemory + ": " + rp.memoryValue, fontSize = 11.sp, color = Color.White.copy(alpha = 0.9f))
        }
    }
}

@Composable
private fun RouterMetric(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, valueColor: Color = Color.White) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = label, tint = valueColor, modifier = Modifier.size(16.dp))
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = valueColor)
        Text(label, fontSize = 9.sp, color = Color.White.copy(alpha = 0.85f))
    }
}

/** build_router_info_panel — 17 مفتاحاً مثبتاً + مؤشر تحديث النظرة العامة */
@Composable
private fun RouterInfoPanel(
    rp: RouterPanelState,
    onOpenDetail: (DashDetail) -> Unit,
    onRefresh: () -> Unit,
    onCreateCloud: () -> Unit,
    onManageRouters: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(MkStrings.dashboardRouterHealth, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Filled.Refresh, contentDescription = MkStrings.refresh, modifier = Modifier.size(18.dp))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onManageRouters) { Text(MkStrings.dashboardManageRouters, fontSize = 11.sp) }
                OutlinedButton(onClick = onCreateCloud) { Text(MkStrings.cloudCreate, fontSize = 11.sp) }
            }
            Spacer(Modifier.height(10.dp))
            if (rp.selectedRouterName == null) {
                Text(MkStrings.routerInfoSelectRouter, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            } else {
                InfoItem(MkStrings.dashboardHost, rp.hostValue)
                InfoItem(MkStrings.dashboardIdentity, rp.identityValue)
                InfoItem(MkStrings.routerVersion, rp.versionValue)
                InfoItem(MkStrings.dashboardUptime, rp.uptimeValue)
                InfoItem(MkStrings.dashboardMemory, rp.memoryValue + if (rp.memoryNote.isNotEmpty()) " — " + rp.memoryNote else "")
                InfoItem(MkStrings.routerCpu, rp.cpuValue)
                InfoItem(MkStrings.routerTemperature, rp.temperatureValue + if (rp.temperatureRequiresCooling) " " + MkStrings.dashboardTemperatureCoolingWarning else "")
                InfoItem(MkStrings.dashboardActiveUsers, rp.activeCountValue)
                InfoItem(MkStrings.dashboardUsermanagerCards, rp.usermanagerCardsTotal.toString())
                InfoItem(MkStrings.dashboardHotspotCards, rp.hotspotCardsTotal.toString())
                InfoItem(
                    MkStrings.dashboardPlanMix,
                    "${rp.usermanagerPlanCount} / ${rp.hotspotPlanCount}",
                )
                InfoItem(MkStrings.dashboardLastUpdate, rp.lastUpdateValue)
            }
        }
    }
}

@Composable
private fun InfoItem(label: String, value: String) {
    Row(Modifier.padding(vertical = 3.dp)) {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(150.dp))
        Text(value, fontSize = 12.sp)
    }
}

/** _build_neighbor_panel — الجيران مع ترقيم بنمط جداول الكروت وأفعال NetWatch */
@Composable
private fun NeighborsPanel(
    rp: RouterPanelState,
    onOpenNeighbors: () -> Unit,
    onNetWatchForNeighbor: (NeighborRow) -> Unit,
) {
    var page by remember { mutableStateOf(1) }        // _dashboard_neighbors_page_index يبدأ 1
    val pageSize = 20                                  // ثابت 20 في _build_neighbor_panel (nums)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Devices, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(MkStrings.routerNeighborsTitle, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(
                    MkStrings.routerNeighborsTotal + ": " + rp.neighborCountValue,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(8.dp))
            if (rp.neighborRows.isEmpty()) {
                Text(MkStrings.routerNeighborsEmpty, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                val start = (page - 1) * pageSize
                val slice = rp.neighborRows.drop(start).take(pageSize)
                slice.forEach { row ->
                    NeighborRowItem(row, onNetWatchForNeighbor)
                }
                // _build_neighbor_pagination_footer: pagination_first/previous/next/last + batch_show/batch_total
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = { page = 1 }, enabled = page > 1) { Text(MkStrings.paginationFirst, fontSize = 11.sp) }
                    TextButton(onClick = { if (page > 1) page -= 1 }, enabled = page > 1) { Text(MkStrings.paginationPrevious, fontSize = 11.sp) }
                    Text(
                        "$page / ${ceilDiv(rp.neighborRows.size, pageSize)}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(onClick = { if (page < ceilDiv(rp.neighborRows.size, pageSize)) page += 1 }) { Text(MkStrings.paginationNext, fontSize = 11.sp) }
                    TextButton(onClick = { page = ceilDiv(rp.neighborRows.size, pageSize) }) { Text(MkStrings.paginationLast, fontSize = 11.sp) }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(MkStrings.routerNeighborsTableHint, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(onClick = onOpenNeighbors, modifier = Modifier.padding(top = 6.dp)) {
                Text(MkStrings.routerNeighborsSelectRouter, fontSize = 11.sp)
            }
        }
    }
}

private fun ceilDiv(a: Int, b: Int): Int = (a + b - 1) / b

@Composable
private fun NeighborRowItem(row: NeighborRow, onNetWatch: (NeighborRow) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(row.identity, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text("${row.address} · ${row.platform} ${row.version}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TextButton(onClick = { onNetWatch(row) }) { Text(MkStrings.netwatchMonitorNeighborActions, fontSize = 10.sp) }
    }
}

/** build_service_panels — بطاقات الخدمات بالنصوص المضمّنة الحرفية */
@Composable
private fun ServiceCards(onOpenView: (Int) -> Unit) {
    val services = listOf(
        ServiceCardData("موزعين الكروت", "الدفعات والأرصدة والتحصيلات", Icons.Filled.Payments, 2),
        ServiceCardData("دفتر حساب بقالات", "له وعليه وكشف حركة الحساب", Icons.Filled.History, 3),
        ServiceCardData(MkStrings.dashboardBackupsSettings, MkStrings.settingsBackupsSubtitle, Icons.Filled.Settings, 4),
        ServiceCardData("الإرشاد والمساعدة", "الدعم عبر واتساب وتليجرام وشرح الاستخدام في فيسبوك", Icons.Filled.SupportAgent, 5),
        ServiceCardData("شراء نسخة", "حسابات الدفع وتعليمات التحويل", Icons.Filled.Add, 6),
        ServiceCardData("إدارة المايكروتك", "واجهات الراوتر ومراقبة الأجهزة", Icons.Filled.SettingsEthernet, 7),
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        services.forEach { s ->
            ServiceRow(s, onOpenView)
        }
    }
}

private data class ServiceCardData(val title: String, val desc: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val navIndex: Int)

@Composable
private fun ServiceRow(s: ServiceCardData, onOpenView: (Int) -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth(),
        onClick = { onOpenView(s.navIndex) },
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(s.icon, contentDescription = null, tint = DashColors.Teal300, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(s.title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(s.desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** build_recent_activity_panel — dashboard_recent_activity + dashboard_no_recent_batches */
@Composable
private fun RecentActivityPanel(snapshot: DashboardSnapshot, onOpenDetail: (DashDetail) -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
        ),
        modifier = Modifier.fillMaxWidth(),
        onClick = { onOpenDetail(DashDetail.RECENT_ACTIVITY) },
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(MkStrings.dashboardRecentActivity, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            if (snapshot.recentBatches.isEmpty()) {
                Text(MkStrings.dashboardNoRecentBatches, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                snapshot.recentBatches.take(5).forEach { b ->
                    Row(Modifier.padding(vertical = 4.dp)) {
                        Text(b.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text(
                            "${b.count} ${MkStrings.dashboardBatchCards} · ${b.createdAt}",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/** _build_support_help_panel — الواتساب/التليجرام/فيسبوك بالنصوص المضمّنة */
@Composable
private fun SupportHelpPanel() {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text("الإرشاد والمساعدة", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                "للدعم تواصل معنا عبر واتساب أو تليجرام. شرح الاستخدام موجود في صفحتنا على فيسبوك.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { /* whatsapp_url */ }, modifier = Modifier.height(36.dp)) {
                    Text("تواصل عبر واتساب", fontSize = 10.sp)
                }
                OutlinedButton(onClick = { /* telegram_url */ }, modifier = Modifier.height(36.dp)) {
                    Text("تواصل عبر تليجرام", fontSize = 10.sp)
                }
            }
        }
    }
}

/** _build_about_app_panel — النصوص المضمّنة الحرفية + MKCARDS_VERSION */
@Composable
private fun AboutAppPanel() {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp)) {
            // «الإصدار » + MKCARDS_VERSION — نص مضمّن في _build_about_app_panel
            InfoItem("إصدار التطبيق", "الإصدار " + MkStrings.appTitle)
            InfoItem("التطوير والصيانة", "فريق MKCards — تطوير مستمر لتحسين الأداء وتجربة الاستخدام.")
            InfoItem("حقوق النشر", " MKCards. جميع الحقوق محفوظة.")
        }
    }
}

// ---------- صفحات تفاصيل الجوال (_open_dashboard_detail) ----------

@Composable
private fun MobileDetailPage(
    snapshot: DashboardSnapshot,
    detail: DashDetail,
    isRtl: Boolean,
    onBack: () -> Unit,
    onNetWatchForNeighbor: (NeighborRow) -> Unit,
) {
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        // _build_mobile_detail_header: زر «رجوع» بارتفاع 44
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "رجوع")
            }
            Text("رجوع", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        when (detail) {
            DashDetail.ROUTER_INFO -> RouterInfoPanel(
                snapshot.routerPanelState,
                onOpenDetail = {},
                onRefresh = {},
                onCreateCloud = {},
                onManageRouters = {},
            )
            DashDetail.RECENT_ACTIVITY -> Column {
                Text(MkStrings.dashboardRecentActivity, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                snapshot.recentBatches.forEach { b ->
                    Row(Modifier.padding(vertical = 6.dp)) {
                        Text(b.name, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Text("${b.count} · ${b.createdAt}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            DashDetail.SUPPORT_HELP -> SupportHelpPanel()
            DashDetail.NEIGHBORS -> NeighborsPanel(snapshot.routerPanelState, onOpenNeighbors = {}, onNetWatchForNeighbor = onNetWatchForNeighbor)
            else -> {
                // _build_mobile_detail_loading_panel: loading_data (190 ارتفاع)
                Box(
                    Modifier.fillMaxWidth().height(190.dp),
                    contentAlignment = Alignment.Center,
                ) { Text(MkStrings.loadingData) }
            }
        }
    }
}
