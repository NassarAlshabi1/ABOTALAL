package com.example.ui.screens

import com.example.ui.theme.netCraftColors
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.capped
import com.example.ui.components.FieldLimits
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.InterfaceStats

import com.example.ui.components.AppFeedback
import com.example.ui.theme.CairoFontFamily
import com.example.ui.viewmodel.MikroTikViewModel
import com.example.ui.components.RefreshableListContainer
import com.example.ui.theme.Brand
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortsBandwidthScreen(
    viewModel: MikroTikViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val interfaces by viewModel.interfaces.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("الكل") } // الكل, إيثرنت, وايرلس, جسور

    // Target for action dialogs
    var actionTargetInterface by remember { mutableStateOf<InterfaceStats?>(null) }
    var showToggleDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var isOperating by remember { mutableStateOf(false) }

    // Summary stats
    // Bridge/VLAN counters aggregate their members; summing every
    // interface double-counts. Totals cover physical ether/wlan only.
    val physicalInterfaces = interfaces.filter {
        it.type.equals("ether", true) || it.type.equals("wlan", true)
    }.ifEmpty { interfaces }
    val totalRxBytes = physicalInterfaces.sumOf { it.rxByte }
    val totalTxBytes = physicalInterfaces.sumOf { it.txByte }
    val totalRxSpeed = physicalInterfaces.sumOf { it.rxSpeedKbps }
    val totalTxSpeed = physicalInterfaces.sumOf { it.txSpeedKbps }
    val activeCount = interfaces.count { it.running }

    val filteredList = interfaces.filter { iface ->
        val matchesSearch = searchQuery.isBlank() ||
                iface.name.contains(searchQuery, ignoreCase = true) ||
                iface.type.contains(searchQuery, ignoreCase = true)
        val matchesFilter = when (selectedFilter) {
            "إيثرنت" -> iface.name.contains("ether", ignoreCase = true) || iface.type.contains("ether", ignoreCase = true)
            "وايرلس" -> iface.type.equals("wlan", true) || iface.type.contains("wireless", ignoreCase = true) || iface.name.contains("wlan", ignoreCase = true)
            "جسور" -> iface.name.contains("bridge", ignoreCase = true) || iface.type.contains("bridge", ignoreCase = true)
            else -> true
        }
        matchesSearch && matchesFilter
    }

    // Pull-to-refresh: re-syncs data from the router.
    var isPullRefreshing by remember { mutableStateOf(false) }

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
                                Brush.horizontalGradient(netCraftColors().headerGradient)
                            )
                            .statusBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = Spacing.md),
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
                                        .clickable(role = androidx.compose.ui.semantics.Role.Button) { onBack() }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "رجوع",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "عرض المنافذ واستهلاك الإنترنت",
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "حركة وبيانات المنافذ من آخر مزامنة، مع تشغيل/تعطيل بتأكيد",
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.18f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(Brand.success, CircleShape)
                                    )
                                    Text(
                                        text = "من آخر قراءة",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFEF08A)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) { padding ->
            RefreshableListContainer(
                isRefreshing = isPullRefreshing,
                onRefresh = {
                    if (!isPullRefreshing) {
                        isPullRefreshing = true
                        viewModel.refreshAllData { isPullRefreshing = false }
                    }
                },
                modifier = Modifier
                    .fillMaxSize(),
            ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(netCraftColors().screenBg)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    item { Spacer(modifier = Modifier.height(Spacing.xs)) }

                    // Network Throughput Summary Card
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
                                    Text(
                                        text = "مجموع حركة المنافذ الفعلية (ether/wlan)",
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = netCraftColors().primary
                                    )
                                    Text(
                                        text = "المنافذ: $activeCount / ${interfaces.size} نشطة",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = netCraftColors().success
                                    )
                                }

                                Spacer(modifier = Modifier.height(Spacing.md))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // Total Download Box
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = netCraftColors().infoContainer,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(modifier = Modifier.padding(Spacing.md)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                                            ) {
                                                Icon(
                                                    Icons.AutoMirrored.Filled.TrendingDown,
                                                    contentDescription = null,
                                                    tint = netCraftColors().onInfoContainer,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = "مجموع الاستقبال Rx على المنافذ",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 11.sp,
                                                    color = netCraftColors().onInfoContainer
                                                )
                                            }
                                            Text(
                                                text = formatSpeed(totalRxSpeed),
                                                fontFamily = CairoFontFamily,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = netCraftColors().onInfoContainer
                                            )
                                            Text(
                                                text = "الحجم: ${formatBytes(totalRxBytes)}",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 11.sp,
                                                color = netCraftColors().onInfoContainer
                                            )
                                        }
                                    }

                                    // Total Upload Box
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = netCraftColors().infoContainer,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(modifier = Modifier.padding(Spacing.md)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                                            ) {
                                                Icon(
                                                    Icons.AutoMirrored.Filled.TrendingUp,
                                                    contentDescription = null,
                                                    tint = netCraftColors().onInfoContainer,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = "مجموع الإرسال Tx على المنافذ",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 11.sp,
                                                    color = netCraftColors().onInfoContainer
                                                )
                                            }
                                            Text(
                                                text = formatSpeed(totalTxSpeed),
                                                fontFamily = CairoFontFamily,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = netCraftColors().onInfoContainer
                                            )
                                            Text(
                                                text = "الحجم: ${formatBytes(totalTxBytes)}",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 11.sp,
                                                color = netCraftColors().onInfoContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Search & Filter Row
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it.capped(FieldLimits.SEARCH) },
                                placeholder = { Text("بحث عن اسم المنفذ...", fontFamily = CairoFontFamily, fontSize = 12.sp) },
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                modifier = Modifier.semantics { contentDescription = "بحث عن اسم المنفذ" }
                                    .fillMaxWidth()
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor = netCraftColors().cardBg,
                                    focusedContainerColor = netCraftColors().cardBg
                                )
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                            listOf("الكل", "إيثرنت", "وايرلس", "جسور").forEach { filterName ->
                                FilterChip(
                                    selected = selectedFilter == filterName,
                                    onClick = { selectedFilter = filterName },
                                    label = { Text(filterName, fontFamily = CairoFontFamily, fontSize = 11.sp) }
                                )
                            }
                            }
                        }
                    }

                    if (filteredList.isEmpty()) {
                        item {
                            Text(
                                text = if (interfaces.isEmpty()) {
                                    "لا بيانات منافذ بعد — تأكد من الاتصال بالراوتر ثم اسحب للتحديث."
                                } else {
                                    "لا منافذ مطابقة للبحث أو التصفية الحالية."
                                },
                                fontFamily = CairoFontFamily,
                                fontSize = 13.sp,
                                color = netCraftColors().textMuted,
                                modifier = Modifier.padding(vertical = Spacing.lg),
                            )
                        }
                    }

                    // Interface Port Cards
                    items(filteredList) { iface ->
                        PortCard(
                            iface = iface,
                            isOperating = isOperating,
                            onToggle = {
                                if (!isOperating) {
                                    actionTargetInterface = iface
                                    showToggleDialog = true
                                }
                            },
                            onResetCounters = {
                                if (!isOperating) {
                                    actionTargetInterface = iface
                                    showResetDialog = true
                                }
                            }
                        )
                    }

                    item { Spacer(modifier = Modifier.height(Spacing.lg)) }
                }
            }
            } // RefreshableListContainer
        }
    }

    // Toggle Port Dialog
    val toggleTarget = actionTargetInterface
    if (showToggleDialog && toggleTarget != null) {
        val target = toggleTarget
        val actionText = if (!target.disabled) "تعطيل المنفذ" else "تشغيل المنفذ"
        AlertDialog(
            onDismissRequest = { if (!isOperating) showToggleDialog = false },
            title = { Text("$actionText (${target.name})", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = if (!target.disabled) {
                        "هل أنت متأكد من رغبتك في تعطيل المنفذ (${target.name})؟ سيؤدي ذلك لقطع الاتصال عن الكيبل أو الأجهزة المتصلة به. تنبيه: إن كان هذا منفذ وصول التطبيق إلى الراوتر فسينقطع اتصال التطبيق نفسه."
                    } else {
                        "هل تريد تفعيل وتشغيل المنفذ (${target.name}) الآن؟"
                    },
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    enabled = !isOperating,
                    onClick = {
                        if (isOperating) return@Button
                        isOperating = true
                        viewModel.toggleInterface(
                            interfaceName = target.name,
                            enable = target.disabled,
                            onSuccess = {
                                isOperating = false
                                showToggleDialog = false
                                AppFeedback.success("تم تنفيذ الأمر على المنفذ بنجاح")
                            },
                            onError = { err ->
                                isOperating = false
                                AppFeedback.error("فشل: $err")
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!target.disabled) netCraftColors().errorSolid else netCraftColors().successSolid,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        when {
                            isOperating -> "جارٍ التنفيذ..."
                            !target.disabled -> "نعم، عطّل المنفذ"
                            else -> "نعم، شغّل المنفذ"
                        },
                        fontFamily = CairoFontFamily
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showToggleDialog = false }, enabled = !isOperating) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // Reset Counters Dialog
    val resetTarget = actionTargetInterface
    if (showResetDialog && resetTarget != null) {
        val target = resetTarget
        AlertDialog(
            onDismissRequest = { if (!isOperating) showResetDialog = false },
            title = { Text("إعادة ضبط عدادات المنفذ (${target.name})", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "سيتم تصفير حجم استهلاك الإنترنت المسجل على هذا المنفذ (Rx/Tx) وإعادة العدادات إلى 0 بايت.",
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    enabled = !isOperating,
                    onClick = {
                        if (isOperating) return@Button
                        isOperating = true
                        viewModel.resetInterfaceCounters(
                            interfaceName = target.name,
                            onSuccess = {
                                isOperating = false
                                showResetDialog = false
                                AppFeedback.success("تم تصفير عدادات المنفذ بنجاح")
                            },
                            onError = { err ->
                                isOperating = false
                                AppFeedback.error("فشل: $err")
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.primary, contentColor = Color.White)
                ) {
                    Text(if (isOperating) "جارٍ التصفير..." else "تصفير العدادات الآن", fontFamily = CairoFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }, enabled = !isOperating) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }
}

@Composable
private fun PortCard(
    iface: InterfaceStats,
    isOperating: Boolean = false,
    onToggle: () -> Unit,
    onResetCounters: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(Radii.md),
        colors = CardDefaults.cardColors(containerColor = netCraftColors().cardBg, contentColor = netCraftColors().textPrimary),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = when { iface.disabled -> netCraftColors().errorContainer; iface.running -> netCraftColors().infoContainer; else -> netCraftColors().warningContainer },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (iface.name.contains("wlan")) Icons.Filled.Wifi else Icons.Filled.Router,
                                contentDescription = null,
                                tint = when { iface.disabled -> netCraftColors().onErrorContainer; iface.running -> netCraftColors().onInfoContainer; else -> netCraftColors().onWarningContainer },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column {
                        Text(
                            text = iface.name,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "نوع الواجهة: ${iface.type}",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            color = netCraftColors().textMuted
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when { iface.disabled -> netCraftColors().errorContainer; iface.running -> netCraftColors().successContainer; else -> netCraftColors().warningContainer }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(when { iface.disabled -> netCraftColors().error; iface.running -> netCraftColors().success; else -> netCraftColors().warning }, CircleShape)
                        )
                        Text(
                            text = when { iface.disabled -> "معطّل"; iface.running -> "متصل"; else -> "مفعّل بلا رابط" },
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = when { iface.disabled -> netCraftColors().onErrorContainer; iface.running -> netCraftColors().onSuccessContainer; else -> netCraftColors().onWarningContainer }
                        )
                    }
                }
            }

            HorizontalDivider(color = netCraftColors().divider)

            // Speeds & Data Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                // Rx Box
                Surface(
                    shape = RoundedCornerShape(Radii.sm),
                    color = netCraftColors().surfaceMuted,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.TrendingDown, contentDescription = null, tint = netCraftColors().accent, modifier = Modifier.size(16.dp))
                            Text("تنزيل (Rx)", fontFamily = CairoFontFamily, fontSize = 11.sp, color = netCraftColors().textSecondary)
                        }
                        Text(
                            text = formatSpeed(iface.rxSpeedKbps),
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "الحجم: ${formatBytes(iface.rxByte)}",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            color = netCraftColors().textMuted
                        )
                    }
                }

                // Tx Box
                Surface(
                    shape = RoundedCornerShape(Radii.sm),
                    color = netCraftColors().surfaceMuted,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = netCraftColors().onInfoContainer, modifier = Modifier.size(16.dp))
                            Text("رفع (Tx)", fontFamily = CairoFontFamily, fontSize = 11.sp, color = netCraftColors().textSecondary)
                        }
                        Text(
                            text = formatSpeed(iface.txSpeedKbps),
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "الحجم: ${formatBytes(iface.txByte)}",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            color = netCraftColors().textMuted
                        )
                    }
                }
            }

            // Total Port Traffic Progress Indicator
            val totalPortBytes = iface.rxByte + iface.txByte
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "إجمالي البيانات المستهلكة:",
                    fontFamily = CairoFontFamily,
                    fontSize = 11.sp,
                    color = netCraftColors().textMuted
                )
                Text(
                    text = formatBytes(totalPortBytes),
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = netCraftColors().primary
                )
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                OutlinedButton(
                    onClick = onToggle,
                    enabled = !isOperating,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (!iface.disabled) Brand.error else Brand.success
                    )
                ) {
                    Icon(
                        imageVector = if (!iface.disabled) Icons.Filled.PowerSettingsNew else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(Spacing.xs))
                    Text(if (!iface.disabled) "تعطيل المنفذ" else "تشغيل المنفذ", fontFamily = CairoFontFamily, fontSize = 11.sp)
                }

                OutlinedButton(
                    onClick = onResetCounters,
                    enabled = !isOperating,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(Spacing.xs))
                    Text("تصفير العداد", fontFamily = CairoFontFamily, fontSize = 11.sp)
                }
            }
        }
    }
}

private fun formatSpeed(kbps: Double): String {
    return if (kbps >= 1024.0) {
        String.format(Locale.US, "%.1f Mbps", kbps / 1024.0)
    } else {
        String.format(Locale.US, "%.0f Kbps", kbps)
    }
}

private fun formatBytes(bytes: Long): String {
    val b = bytes.toDouble()
    return when {
        b >= 1024 * 1024 * 1024 -> String.format(Locale.US, "%.2f GB", b / (1024 * 1024 * 1024))
        b >= 1024 * 1024 -> String.format(Locale.US, "%.1f MB", b / (1024 * 1024))
        b >= 1024 -> String.format(Locale.US, "%.0f KB", b / 1024)
        else -> "$bytes B"
    }
}
