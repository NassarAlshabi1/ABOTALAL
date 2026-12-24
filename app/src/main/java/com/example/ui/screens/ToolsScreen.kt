package com.example.ui.screens
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing

import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.filled.AltRoute
import androidx.compose.material.icons.automirrored.filled.Rule

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.ui.components.AppFeedback
import com.example.ui.theme.CairoFontFamily
import com.example.ui.viewmodel.MikroTikViewModel
import com.example.ui.theme.Brand
import com.example.ui.theme.netCraftColors

sealed class ToolsActiveView {
    object MainList : ToolsActiveView()
    object PortsBandwidth : ToolsActiveView()
    object TelegramConfig : ToolsActiveView()
    object LogManager : ToolsActiveView()
    object CloudManager : ToolsActiveView()
    object AiDoctor : ToolsActiveView()
    data class GenericTool(val key: String, val title: String, val subtitle: String) : ToolsActiveView()
}

data class ToolGridItem(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val iconColor: Color = Brand.primary,
    val badgeCount: Int? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsScreen(
    viewModel: MikroTikViewModel,
    onBack: () -> Unit = {},
    initialSubView: ToolsActiveView = ToolsActiveView.MainList,
    onInitialSubViewConsumed: () -> Unit = {},
    onOpenSettings: () -> Unit = {}
) {
    val context = LocalContext.current
    var activeSubView by remember { mutableStateOf(initialSubView) }
    // One-shot: a Settings shortcut must not pin every later Tools tap
    // to Telegram/AI Doctor. Consume after first composition.
    LaunchedEffect(Unit) { onInitialSubViewConsumed() }

    var showRebootDialog by remember { mutableStateOf(false) }
    var isOperating by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }

    // Semantic background: follows light/dark from the theme tokens.
    val toolsScreenBg = netCraftColors().screenBg

    // Back button handling
    BackHandler(enabled = activeSubView !is ToolsActiveView.MainList) {
        activeSubView = ToolsActiveView.MainList
    }

    when (val view = activeSubView) {
        is ToolsActiveView.PortsBandwidth -> {
            PortsBandwidthScreen(
                viewModel = viewModel,
                onBack = { activeSubView = ToolsActiveView.MainList }
            )
        }

        is ToolsActiveView.TelegramConfig -> {
            TelegramBotConfigScreen(
                viewModel = viewModel,
                onBack = { activeSubView = ToolsActiveView.MainList }
            )
        }

        is ToolsActiveView.LogManager -> {
            LogScreen(
                viewModel = viewModel,
                onBack = { activeSubView = ToolsActiveView.MainList }
            )
        }

        is ToolsActiveView.CloudManager -> {
            CloudScreen(
                viewModel = viewModel,
                onBack = { activeSubView = ToolsActiveView.MainList }
            )
        }

        is ToolsActiveView.AiDoctor -> {
            AiDoctorScreen(viewModel = viewModel, onBack = { activeSubView = ToolsActiveView.MainList })
        }

        is ToolsActiveView.GenericTool -> {
            SystemToolDetailScreen(
                viewModel = viewModel,
                toolKey = view.key,
                toolTitle = view.title,
                toolSubtitle = view.subtitle,
                onBack = { activeSubView = ToolsActiveView.MainList }
            )
        }

        is ToolsActiveView.MainList -> {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Scaffold(
                    topBar = {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shadowElevation = 6.dp
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color(0xFF034E54),
                                                Brand.primary,
                                                Brand.accent
                                            )
                                        )
                                    )
                                    .statusBarsPadding()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = Spacing.lg, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.White.copy(alpha = 0.2f),
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .clickable { onBack() }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                    contentDescription = "رجوع",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = "مركز الأدوات والخدمات",
                                                    maxLines = 1,
                                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 19.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(Radii.xs),
                                                    color = Brand.warning
                                                ) {
                                                    Text(
                                                        text = "PRO",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "مجموعة أدوات تحكم وتشخيص شبكات المايكروتك",
                                                maxLines = 1,
                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                                fontFamily = CairoFontFamily,
                                                fontSize = 11.sp,
                                                color = Color.White.copy(alpha = 0.85f)
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = {
                                            if (isRefreshing) return@IconButton
                                            isRefreshing = true
                                            viewModel.refreshAllData { error ->
                                                isRefreshing = false
                                                if (error == null) {
                                                    AppFeedback.success("تم تحديث البيانات")
                                                } else {
                                                    AppFeedback.error("تعذّر تحديث البيانات: $error")
                                                }
                                            }
                                        },
                                        enabled = !isRefreshing,
                                        modifier = Modifier
                                            .background(Color.White.copy(alpha = 0.18f), CircleShape)
                                            .size(48.dp)
                                    ) {
                                        if (isRefreshing) {
                                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                        } else {
                                            Icon(Icons.Filled.Refresh, contentDescription = "تحديث", tint = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                ) { padding ->
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .background(toolsScreenBg)
                            .padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item { Spacer(modifier = Modifier.height(6.dp)) }

                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Brand.primary),
                                elevation = CardDefaults.cardElevation(4.dp),
                                modifier = Modifier.fillMaxWidth().clickable { activeSubView = ToolsActiveView.AiDoctor }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().background(
                                        Brush.horizontalGradient(netCraftColors().headerGradient)
                                    ).padding(Spacing.lg),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                                ) {
                                    Icon(Icons.Filled.HealthAndSafety, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("AI Doctor", fontFamily = CairoFontFamily, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        Text("فحص قراءة فقط وتشخيص RouterOS v6", fontFamily = CairoFontFamily, fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                                    }
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "فتح", tint = Color.White)
                                }
                            }
                        }

                        // 5. Ports & Internet Bandwidth (Large Banner Card)
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = netCraftColors().cardBg, contentColor = netCraftColors().textPrimary),
                                elevation = CardDefaults.cardElevation(3.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { activeSubView = ToolsActiveView.PortsBandwidth }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.horizontalGradient(netCraftColors().headerGradient)
                                        )
                                        .padding(Spacing.lg),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                                            modifier = Modifier.weight(1f)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.White.copy(alpha = 0.22f),
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Filled.SettingsEthernet,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }
                                        }

                                        Column {
                                            Text(
                                                text = "عرض المنافذ واستهلاك الإنترنت",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                            Text(
                                                text = "مراقبة حركة المرور، حجم البيانات، والتحكم الفوري بالواجهات",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 11.sp,
                                                color = Brand.infoContainer
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = { activeSubView = ToolsActiveView.PortsBandwidth },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                        shape = RoundedCornerShape(Radii.sm),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "اضغط للعرض",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Brand.primary
                                        )
                                    }
                                }
                            }
                        }

                        // 6. Telegram Bot Banner Card (Complete)
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = netCraftColors().cardBg, contentColor = netCraftColors().textPrimary),
                                elevation = CardDefaults.cardElevation(3.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(Spacing.lg)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = netCraftColors().accent.copy(alpha = 0.15f),
                                                modifier = Modifier.size(44.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        Icons.AutoMirrored.Filled.Send,
                                                        contentDescription = null,
                                                        tint = netCraftColors().accent,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                }
                                            }

                                            Column {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = "ربط وإشعارات التيليجرام",
                                                        fontFamily = CairoFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 15.sp,
                                                        color = netCraftColors().accent
                                                    )
                                                    Surface(
                                                        shape = RoundedCornerShape(Radii.xs),
                                                        color = Brand.infoContainer
                                                    ) {
                                                        Text(
                                                            text = "VIP Bot",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = netCraftColors().accent,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = "إعداد بوت التيليجرام وتثبيت تنبيهات أحداث مجدولة على الراوتر بتأكيد",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 11.sp,
                                                    color = netCraftColors().textMuted
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(Spacing.md))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Button(
                                            onClick = { activeSubView = ToolsActiveView.TelegramConfig },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(Radii.sm),
                                            colors = ButtonDefaults.buttonColors(containerColor = netCraftColors().primarySolid, contentColor = Color.White)
                                        ) {
                                            Icon(Icons.Filled.SmartToy, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("ضبط البوت", fontFamily = CairoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }

                                    }
                                }
                            }
                        }

                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = netCraftColors().cardBg, contentColor = netCraftColors().textPrimary),
                                elevation = CardDefaults.cardElevation(3.dp),
                                modifier = Modifier.fillMaxWidth().clickable { onOpenSettings() }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(Spacing.lg),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Brand.primary.copy(alpha = 0.12f),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.Settings, contentDescription = null, tint = Brand.primary, modifier = Modifier.size(24.dp))
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("مركز الإعدادات", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text(
                                            "المظهر وجلسات الكروت والخدمات المرتبطة وحول/الدعم في مكان واحد",
                                            fontFamily = CairoFontFamily, fontSize = 11.sp, color = netCraftColors().textMuted
                                        )
                                    }
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "فتح", tint = netCraftColors().textMuted)
                                }
                            }
                        }

                        /* ========================================================
                           SECTION 2: إدارة النظام (SYSTEM) [4] (SCREENSHOT 2)
                           ======================================================== */
                        item {
                            SectionHeader(title = "إدارة النظام (System)", count = 4)
                        }

                        item {
                            ToolsGrid(
                                items = listOf(
                                    ToolGridItem("logs", "سجل النشاط وسجلات الراوتر", Icons.AutoMirrored.Filled.ListAlt, Brand.accent),
                                    ToolGridItem("users", "المستخدمون والصلاحيات (عرض فقط)", Icons.Filled.AdminPanelSettings, Brand.success),
                                    ToolGridItem("reboot", "إعادة تشغيل (Reboot)", Icons.Filled.RestartAlt, Brand.error),
                                    ToolGridItem("backup", "ملفات النسخ الاحتياطي (عرض فقط)", Icons.Filled.CloudUpload, Color(0xFF8B5CF6))
                                ),
                                onItemClick = { item ->
                                    when (item.id) {
                                        "reboot" -> showRebootDialog = true
                                        "logs" -> activeSubView = ToolsActiveView.LogManager
                                        "backup" -> activeSubView = ToolsActiveView.GenericTool(
                                            item.id, item.title,
                                            "قائمة ملفات الراوتر للعرض فقط؛ النسخ السحابي من شاشة السحابة"
                                        )
                                        else -> activeSubView = ToolsActiveView.GenericTool(item.id, item.title, "عرض قراءة فقط من نظام الراوتر")
                                    }
                                }
                            )
                        }

                        /* ========================================================
                           SECTION 3: إعدادات الشبكة (IP) [9] (SCREENSHOT 2)
                           ======================================================== */
                        item {
                            SectionHeader(title = "إعدادات الشبكة (IP)", count = 7)
                        }

                        item {
                            ToolsGrid(
                                items = listOf(
                                    ToolGridItem("dhcp_server", "خوادم DHCP (عرض فقط)", Icons.Filled.Router, Brand.primary),
                                    ToolGridItem("ip_addresses", "عناوين IP (عرض فقط)", Icons.Filled.PinDrop, Color(0xFF2563EB)),
                                    ToolGridItem("dhcp_leases", "عقود DHCP Leases (عرض فقط)", Icons.Filled.Devices, Brand.success),
                                    ToolGridItem("dhcp_relay", "DHCP Relay (عرض فقط)", Icons.AutoMirrored.Filled.AltRoute, Color(0xFF6366F1)),
                                    // /ip/dns/static/print: static DNS entries, which is
                                    // also where blocked-site entries live — one card only.
                                    ToolGridItem("dns", "سجلات DNS الثابتة والحظر (عرض فقط)", Icons.Filled.Language, Color(0xFF06B6D4)),
                                    ToolGridItem("arp", "جدول ARP (عرض فقط)", Icons.Filled.FormatListNumbered, Brand.textMuted),
                                    ToolGridItem("ip_bindings", "قيود IP Binding (عرض وحذف)", Icons.Filled.LinkOff, Brand.error)
                                ),
                                onItemClick = { item ->
                                    activeSubView = ToolsActiveView.GenericTool(
                                        item.id, item.title,
                                        if (item.id == "ip_bindings") "عرض وحذف بتأكيد وتحقق"
                                        else "عرض قراءة فقط — إعدادات الشبكة وبروتوكول IP"
                                    )
                                }
                            )
                        }

                        /* ========================================================
                           SECTION 4: جدار الحماية (FIREWALL) [6] (SCREENSHOT 3)
                           ======================================================== */
                        item {
                            SectionHeader(title = "جدار الحماية (Firewall) — عرض فقط", count = 6)
                        }

                        item {
                            ToolsGrid(
                                items = listOf(
                                    ToolGridItem("nat", "قواعد NAT (عرض فقط)", Icons.AutoMirrored.Filled.Rule, Brand.warning),
                                    ToolGridItem("firewall_filter", "قواعد التصفية Filter (عرض فقط)", Icons.Filled.FilterList, Brand.error),
                                    // Single address-list card: the router returns one
                                    // combined list; separate white/black cards were the
                                    // same data under two misleading names.
                                    ToolGridItem("address_lists", "قوائم العناوين Address Lists (عرض فقط)", Icons.Filled.Ballot, Color(0xFFEC4899)),
                                    ToolGridItem("mangle", "قواعد Mangle (عرض فقط)", Icons.Filled.Tune, Color(0xFF7C3AED)),
                                    ToolGridItem("connections", "الاتصالات النشطة (عرض فقط)", Icons.Filled.Sensors, Brand.success),
                                    ToolGridItem("layer7", "بروتوكولات Layer7 (عرض فقط)", Icons.Filled.Layers, Brand.accent)
                                ),
                                onItemClick = { item ->
                                    activeSubView = ToolsActiveView.GenericTool(item.id, item.title, "عرض قراءة فقط — جدار الحماية وقواعد الفلترة")
                                }
                            )
                        }

                        /* ========================================================
                           SECTION 6: إدارة النطاق الترددي (QUEUE) [1] (SCREENSHOT 3)
                           ======================================================== */
                        item {
                            SectionHeader(title = "إدارة النطاق الترددي (Queue)", count = 1)
                        }

                        item {
                            ToolsGrid(
                                items = listOf(
                                    ToolGridItem("queues", "قوائم Simple Queue (عرض فقط)", Icons.Filled.Speed, Color(0xFFEA580C))
                                ),
                                onItemClick = { item ->
                                    activeSubView = ToolsActiveView.GenericTool(item.id, item.title, "عرض قراءة فقط لقوائم الانتظار وحدود السرعة الحالية")
                                }
                            )
                        }

                        /* ========================================================
                           SECTION 7: أدوات التشخيص (TOOLS) [10] (SCREENSHOT 4)
                           ======================================================== */
                        item {
                            SectionHeader(title = "أدوات التشخيص (Tools)", count = 10)
                        }

                        item {
                            ToolsGrid(
                                items = listOf(
                                    ToolGridItem("bandwidth_test", "إعدادات خادم Bandwidth Test (عرض فقط)", Icons.Filled.NetworkCheck, Color(0xFF2563EB)),
                                    ToolGridItem("ping", "Ping (فحص الاتصال)", Icons.Filled.Radar, Brand.primary),
                                    ToolGridItem("traceroute", "Traceroute (تتبع محدود)", Icons.Filled.Route, Brand.accent),
                                    ToolGridItem("sniffer", "إعدادات Sniffer (عرض فقط)", Icons.Filled.Troubleshoot, Color(0xFF7C3AED)),
                                    ToolGridItem("torch", "Torch (غير متاح في التطبيق — WinBox)", Icons.Filled.FlashlightOn, Brand.warning),
                                    ToolGridItem("netwatch", "مراقبة الشبكة Netwatch", Icons.Filled.Visibility, Brand.success),
                                    ToolGridItem("graphing", "إعدادات الرسوم Graphing (عرض فقط)", Icons.Filled.BarChart, Brand.accent),
                                    ToolGridItem("email", "إعدادات البريد الإلكتروني (عرض فقط)", Icons.Filled.Email, Brand.error),
                                    ToolGridItem("neighbors", "الأجهزة المجاورة Neighbor (عرض فقط)", Icons.Filled.Hub, Color(0xFF4F46E5)),
                                    ToolGridItem("sms", "إعدادات SMS (عرض فقط)", Icons.Filled.Sms, Brand.warning)
                                ),
                                onItemClick = { item ->
                                    activeSubView = ToolsActiveView.GenericTool(item.id, item.title, "أدوات فحص وتشخيص النظام")
                                }
                            )
                        }

                        /* ========================================================
                           SECTION 8: مراقبة الأداء [6] (SCREENSHOT 5)
                           ======================================================== */
                        item {
                            SectionHeader(title = "مراقبة الأداء", count = 5)
                        }

                        item {
                            ToolsGrid(
                                items = listOf(
                                    ToolGridItem("cloud", "سحابة مايكروتيك (DDNS والنسخ السحابي)", Icons.Filled.Cloud, Brand.primary),
                                    ToolGridItem("resources", "موارد الجهاز CPU/ذاكرة (عرض فقط)", Icons.Filled.Memory, Brand.primary),
                                    ToolGridItem("graphing_interface", "رسوم مرور الواجهات (عرض فقط)", Icons.Filled.Insights, Brand.accent),
                                    ToolGridItem("routerboard", "RouterBOARD (عرض فقط)", Icons.Filled.DeveloperBoard, Color(0xFF7C3AED)),
                                    ToolGridItem("health", "صحة الجهاز Health (عرض فقط)", Icons.Filled.Favorite, Brand.error)
                                ),
                                onItemClick = { item ->
                                    if (item.id == "cloud") {
                                        activeSubView = ToolsActiveView.CloudManager
                                    } else {
                                        activeSubView = ToolsActiveView.GenericTool(item.id, item.title, "مؤشرات الأداء والمعالجة")
                                    }
                                }
                            )
                        }

                        item { Spacer(modifier = Modifier.height(Spacing.xl)) }
                    }
                }
            }
        }
    }

    // Dialog: Router Reboot Confirmation
    if (showRebootDialog) {
        AlertDialog(
            onDismissRequest = { if (!isOperating) showRebootDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = Brand.error)
                    Text("تأكيد إعادة تشغيل الراوتر", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    text = "تحذير: سيتم إرسال أمر (/system reboot) للراوتر وسينقطع اتصال كافة المستخدمين والشبكة لدقيقتين حتى يكتمل الإقلاع.",
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isOperating) return@Button
                        isOperating = true
                        viewModel.rebootSystem(
                            onSuccess = { msg ->
                                isOperating = false
                                showRebootDialog = false
                                AppFeedback.info(msg, long = true)
                            },
                            onError = { err ->
                                isOperating = false
                                AppFeedback.error("فشل: $err")
                            }
                        )
                    },
                    enabled = !isOperating,
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.error, contentColor = Color.White)
                ) {
                    Text(if (isOperating) "جارٍ إرسال الأمر…" else "نعم، أعد التشغيل الآن", fontFamily = CairoFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRebootDialog = false }, enabled = !isOperating) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }
}

@Composable
private fun SectionHeader(title: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Spacing.sm, bottom = Spacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = CairoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = netCraftColors().textPrimary
        )
        Surface(
            shape = RoundedCornerShape(Radii.sm),
            color = netCraftColors().surfaceMuted
        ) {
            Text(
                text = "[$count]",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = netCraftColors().textSecondary,
                modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun ToolsGrid(
    items: List<ToolGridItem>,
    onItemClick: (ToolGridItem) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // Chunk into pairs for 2-column layout in LazyColumn
        items.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                rowItems.forEach { item ->
                    Card(
                        shape = RoundedCornerShape(Radii.sm),
                        colors = CardDefaults.cardColors(containerColor = netCraftColors().cardBg, contentColor = netCraftColors().textPrimary),
                        elevation = CardDefaults.cardElevation(1.5.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onItemClick(item) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 9.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = item.iconColor.copy(alpha = 0.12f),
                                modifier = Modifier.size(30.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = null,
                                        tint = item.iconColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Text(
                                text = item.title,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = netCraftColors().textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                // If odd number in row, add empty space
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
