package com.example.ui.screens

import com.example.ui.theme.netCraftColors
import com.example.ui.components.capped
import com.example.ui.components.FieldLimits
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GenericSectionResult
import com.example.data.model.RouterGenericItem
import com.example.domain.tools.RouterToolsLogic
import com.example.ui.components.AppFeedback
import com.example.ui.components.RefreshableListContainer
import com.example.ui.theme.Brand
import com.example.ui.theme.CairoFontFamily
import com.example.ui.viewmodel.MikroTikViewModel

/**
 * One diagnostic tool section. Lists are read with a restricted
 * `.proplist`, retained rows are capped with the truncation announced,
 * and display is paginated. Netwatch (monitor-only, no scripts) and
 * Hotspot IP bindings support confirmed, verified mutations; every
 * other section is honestly read-only.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemToolDetailScreen(
    viewModel: MikroTikViewModel,
    toolKey: String,
    toolTitle: String,
    toolSubtitle: String,
    onBack: () -> Unit
) {
    var result by remember { mutableStateOf<GenericSectionResult?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var page by remember { mutableIntStateOf(0) }

    // Ping / Traceroute console.
    val isConsole = toolKey == "ping" || toolKey == "traceroute"
    var consoleMode by remember { mutableStateOf(if (toolKey == "traceroute") "traceroute" else "ping") }
    var pingTarget by remember { mutableStateOf("8.8.8.8") }
    var pingOutput by remember { mutableStateOf("") }
    var isPinging by remember { mutableStateOf(false) }

    // Netwatch add form + pending confirmed mutations.
    var nwHost by remember { mutableStateOf("") }
    var nwInterval by remember { mutableStateOf("60") }
    var nwTimeout by remember { mutableStateOf("3") }
    var nwComment by remember { mutableStateOf("") }
    var pendingNetwatchAdd by remember { mutableStateOf(false) }
    var pendingItemAction by remember { mutableStateOf<Pair<RouterGenericItem, String>?>(null) }
    var isMutating by remember { mutableStateOf(false) }

    val knownToolKeys = RouterToolsLogic.sections.keys + setOf("ping", "traceroute", "torch")

    fun refreshData() {
        if (toolKey !in knownToolKeys) {
            isLoading = false
            loadError = "هذه الأداة غير متاحة في هذا الإصدار"
            return
        }
        if (isConsole) {
            isLoading = false
            return
        }
        isLoading = true
        loadError = null
        viewModel.fetchGenericSectionData(
            categoryKey = toolKey,
            onSuccess = {
                result = it
                isLoading = false
                page = 0
            },
            onError = {
                isLoading = false
                loadError = it
                AppFeedback.info(it)
            }
        )
    }

    LaunchedEffect(toolKey) { refreshData() }

    val itemsList = result?.items ?: emptyList()
    val filteredList = itemsList.filter {
        searchQuery.isBlank() ||
            it.title.contains(searchQuery, ignoreCase = true) ||
            it.subtitle.contains(searchQuery, ignoreCase = true) ||
            it.extra.contains(searchQuery, ignoreCase = true)
    }
    val pageCount = RouterToolsLogic.pageCount(filteredList.size)
    val safePage = page.coerceIn(0, pageCount - 1)
    val pageItems = RouterToolsLogic.pageSlice(filteredList, safePage)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                Surface(modifier = Modifier.fillMaxWidth(), shadowElevation = 6.dp) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    netCraftColors().headerGradient
                                )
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
                                        text = toolTitle,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = toolSubtitle,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.85f),
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (!isConsole) IconButton(
                                onClick = { if (!isLoading) refreshData() },
                                enabled = !isLoading,
                                modifier = Modifier
                                    .background(Color.White.copy(alpha = 0.15f), CircleShape)
                                    .size(48.dp)
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = "تحديث", tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(netCraftColors().screenBg)
            ) {
                if (isConsole) {
                    ConsoleTool(
                        mode = consoleMode,
                        onModeChange = { consoleMode = it },
                        target = pingTarget,
                        onTargetChange = { pingTarget = it },
                        output = pingOutput,
                        isRunning = isPinging,
                        onRun = {
                            if (pingTarget.isNotBlank() && !isPinging) {
                                isPinging = true
                                val done: (String) -> Unit = { res ->
                                    isPinging = false
                                    pingOutput = res
                                }
                                if (consoleMode == "traceroute") {
                                    viewModel.executeTraceroute(pingTarget.trim(), done)
                                } else {
                                    viewModel.executePing(pingTarget.trim(), 4, done)
                                }
                            }
                        }
                    )
                } else {
                    Text(
                        text = when (toolKey) {
                            "netwatch" -> "مراقبة فقط دون سكربتات: إضافة/تفعيل/تعطيل/حذف بتأكيد وتحقق بإعادة القراءة"
                            "ip_bindings" -> "قيود IP Binding: عرض وحذف بتأكيد وتحقق؛ الإضافة من شاشة يوزر مانجر"
                            else -> "عرض قراءة فقط — لا إضافة أو تعديل أو حذف من هذه الشاشة"
                        },
                        fontFamily = CairoFontFamily,
                        fontSize = 11.sp,
                        color = netCraftColors().textMuted,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                    result?.let { r ->
                        Text(
                            text = if (r.truncated) {
                                "⚠️ اقتطاع معلن: أرجع الراوتر ${r.totalRows} صفاً، ويُحتفظ ويُعرض أول ${r.rowLimit} فقط حماية للهاتف. البحث يعمل داخل المعروض فقط."
                            } else {
                                "عدد الصفوف من الراوتر: ${r.totalRows} (قُرئت الحقول المعروضة فقط عبر .proplist)"
                            },
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = if (r.truncated) FontWeight.Bold else FontWeight.Normal,
                            color = if (r.truncated) netCraftColors().warning else netCraftColors().textMuted,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)
                        )
                    }
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it.capped(FieldLimits.SEARCH); page = 0 },
                        singleLine = true,
                        placeholder = { Text("بحث في السجلات والبيانات...", fontFamily = CairoFontFamily, fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.semantics { contentDescription = "بحث في السجلات والبيانات" }
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = Spacing.sm)
                            .height(48.dp),
                        shape = RoundedCornerShape(Radii.sm),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = netCraftColors().cardBg,
                            focusedContainerColor = netCraftColors().cardBg
                        )
                    )

                    if (toolKey == "netwatch") {
                        NetwatchAddCard(
                            host = nwHost, onHostChange = { nwHost = it },
                            interval = nwInterval, onIntervalChange = { nwInterval = com.example.domain.cards.CardCreationOptions.normalizeDigits(it).filter { c -> c.isDigit() }.take(6) },
                            timeout = nwTimeout, onTimeoutChange = { nwTimeout = com.example.domain.cards.CardCreationOptions.normalizeDigits(it).filter { c -> c.isDigit() }.take(6) },
                            comment = nwComment, onCommentChange = { nwComment = it },
                            enabled = !isMutating,
                            onAddClick = {
                                val error = RouterToolsLogic.netwatchError(
                                    nwHost.trim(),
                                    nwInterval.toIntOrNull() ?: -1,
                                    nwTimeout.toIntOrNull() ?: -1,
                                    nwComment
                                )
                                if (error != null) AppFeedback.error(error)
                                else pendingNetwatchAdd = true
                            }
                        )
                    }

                    if (isLoading && itemsList.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = netCraftColors().primary)
                        }
                    } else if (loadError != null && itemsList.isEmpty()) {
                        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text(loadError ?: "تعذر تحميل البيانات", fontFamily = CairoFontFamily, color = MaterialTheme.colorScheme.error)
                            TextButton(onClick = { refreshData() }) { Text("إعادة المحاولة", fontFamily = CairoFontFamily) }
                        }
                    } else if (filteredList.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                if (loadError != null) "تعذر التحديث؛ البيانات المعروضة قديمة" else "لا توجد عناصر لعرضها في هذا القسم",
                                fontFamily = CairoFontFamily,
                                color = if (loadError != null) MaterialTheme.colorScheme.error else netCraftColors().textMuted
                            )
                        }
                    } else {
                        if (isLoading || loadError != null) {
                            Text(
                                if (isLoading) "جارٍ تحديث البيانات…" else "تعذر التحديث: $loadError. البيانات المعروضة قديمة",
                                modifier = Modifier.padding(horizontal = Spacing.lg),
                                color = if (loadError != null) MaterialTheme.colorScheme.error else netCraftColors().textMuted,
                                fontFamily = CairoFontFamily
                            )
                        }
                        RefreshableListContainer(
                            isRefreshing = isLoading,
                            onRefresh = { refreshData() },
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        ) {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                            ) {
                                itemsIndexed(
                                    pageItems,
                                    key = { index, item -> (safePage * RouterToolsLogic.PAGE_SIZE + index).toString() + "|" + item.id + "|" + item.title }
                                ) { _, item ->
                                    GenericItemCard(
                                        item = item,
                                        toolKey = toolKey,
                                        actionsEnabled = !isMutating,
                                        onAction = { action -> pendingItemAction = item to action }
                                    )
                                }
                                item { Spacer(modifier = Modifier.height(Spacing.sm)) }
                            }
                        }
                        if (pageCount > 1) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = Spacing.sm),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { page = (safePage - 1).coerceAtLeast(0) },
                                    enabled = safePage > 0
                                ) { Text("السابق", fontFamily = CairoFontFamily) }
                                Text(
                                    "صفحة ${safePage + 1} من $pageCount — ${filteredList.size} عنصراً مطابقاً",
                                    fontFamily = CairoFontFamily, fontSize = 12.sp
                                )
                                OutlinedButton(
                                    onClick = { page = (safePage + 1).coerceAtMost(pageCount - 1) },
                                    enabled = safePage < pageCount - 1
                                ) { Text("التالي", fontFamily = CairoFontFamily) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (pendingNetwatchAdd) {
        AlertDialog(
            onDismissRequest = { if (!isMutating) pendingNetwatchAdd = false },
            title = { Text("تأكيد إضافة قيد Netwatch", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "سيُضاف على الراوتر قيد مراقبة للمضيف ${nwHost.trim()} كل ${nwInterval} ثانية " +
                        "بمهلة ${nwTimeout} ثانية، دون أي سكربت عند الصعود/الهبوط. " +
                        "سيتحقق التطبيق بإعادة القراءة بعد الإضافة.",
                    fontFamily = CairoFontFamily, fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        isMutating = true
                        viewModel.addNetwatch(
                            nwHost.trim(),
                            nwInterval.toIntOrNull() ?: -1,
                            nwTimeout.toIntOrNull() ?: -1,
                            nwComment.trim(),
                            onSuccess = {
                                isMutating = false
                                pendingNetwatchAdd = false
                                nwHost = ""; nwComment = ""
                                AppFeedback.success("أُضيف قيد Netwatch وتُحقق منه")
                                refreshData()
                            },
                            onError = { err ->
                                isMutating = false
                                AppFeedback.error(err, long = true)
                            }
                        )
                    },
                    enabled = !isMutating
                ) { Text(if (isMutating) "جارٍ الإضافة…" else "تأكيد الإضافة", fontFamily = CairoFontFamily) }
            },
            dismissButton = {
                TextButton(onClick = { pendingNetwatchAdd = false }, enabled = !isMutating) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    pendingItemAction?.let { (item, action) ->
        val isNetwatch = toolKey == "netwatch"
        val title = when (action) {
            "delete" -> if (isNetwatch) "تأكيد حذف قيد Netwatch" else "تأكيد حذف قيد IP Binding"
            "disable" -> "تأكيد تعطيل قيد Netwatch"
            else -> "تأكيد تفعيل قيد Netwatch"
        }
        val body = when {
            isNetwatch && action == "delete" ->
                "سيُحذف قيد مراقبة المضيف ${item.title} نهائياً من الراوتر، ويُتحقق بالحذف بإعادة القراءة."
            isNetwatch ->
                "سيُ${if (action == "disable") "عطّل" else "فعّل"} قيد مراقبة المضيف ${item.title} على الراوتر، ويُتحقق بإعادة القراءة."
            else ->
                "سيُحذف قيد IP Binding للجهاز ${item.title}" +
                    (item.rawProperties["address"]?.let { " ($it)" } ?: "") +
                    " من نوع ${item.rawProperties["type"] ?: "غير معروف"} نهائياً، ويُتحقق بالحذف بإعادة القراءة. " +
                    "قد يتغير وصول هذا الجهاز إلى الشبكة فوراً."
        }
        AlertDialog(
            onDismissRequest = { if (!isMutating) pendingItemAction = null },
            title = { Text(title, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = { Text(body, fontFamily = CairoFontFamily, fontSize = 13.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        isMutating = true
                        val onSuccess = {
                            isMutating = false
                            pendingItemAction = null
                            AppFeedback.success("نُفّذ الإجراء وتُحقق منه بإعادة القراءة")
                            refreshData()
                        }
                        val onError: (String) -> Unit = { err ->
                            isMutating = false
                            AppFeedback.error(err, long = true)
                        }
                        when {
                            isNetwatch && action == "delete" ->
                                viewModel.deleteNetwatch(item.id, item.title, onSuccess, onError)
                            isNetwatch ->
                                viewModel.setNetwatchDisabled(
                                    item.id, item.title, disabled = action == "disable",
                                    onSuccess, onError
                                )
                            else -> viewModel.deleteIpBinding(
                                item.id,
                                item.rawProperties["mac-address"] ?: "",
                                item.rawProperties["address"] ?: "",
                                onSuccess, onError
                            )
                        }
                    },
                    enabled = !isMutating,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (action == "delete") Brand.error else netCraftColors().primary
                    )
                ) { Text(if (isMutating) "جارٍ التنفيذ…" else "تأكيد", fontFamily = CairoFontFamily) }
            },
            dismissButton = {
                TextButton(onClick = { pendingItemAction = null }, enabled = !isMutating) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }
}

@Composable
private fun ConsoleTool(
    mode: String,
    onModeChange: (String) -> Unit,
    target: String,
    onTargetChange: (String) -> Unit,
    output: String,
    isRunning: Boolean,
    onRun: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(Radii.md),
            colors = CardDefaults.cardColors(containerColor = netCraftColors().cardBg, contentColor = netCraftColors().textPrimary),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    FilterChip(
                        selected = mode == "ping",
                        onClick = { onModeChange("ping") },
                        label = { Text("Ping", fontFamily = CairoFontFamily) }
                    )
                    FilterChip(
                        selected = mode == "traceroute",
                        onClick = { onModeChange("traceroute") },
                        label = { Text("Traceroute", fontFamily = CairoFontFamily) }
                    )
                }
                Text(
                    if (mode == "traceroute") {
                        "تتبع محدود من الراوتر: جولة واحدة، ${RouterToolsLogic.TRACEROUTE_MAX_HOPS} قفزة كحد أقصى، مهلة ${RouterToolsLogic.TRACEROUTE_TIMEOUT} لكل قفزة، دون DNS عكسي."
                    } else {
                        "فحص اتصال من الراوتر نفسه (4 محاولات). تُعرض فقط القيم التي أرجعها الراوتر فعلاً."
                    },
                    fontFamily = CairoFontFamily, fontSize = 11.sp, color = Brand.textMuted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = target,
                        onValueChange = onTargetChange,
                        singleLine = true,
                        label = { Text("عنوان المضيف أو الآي بي (Host / IP)") },
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = onRun,
                        colors = ButtonDefaults.buttonColors(containerColor = Brand.primary, contentColor = Color.White),
                        enabled = !isRunning && target.isNotBlank()
                    ) {
                        if (isRunning) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                            Spacer(modifier = Modifier.width(Spacing.xs))
                            Text("بدء الفحص", fontFamily = CairoFontFamily)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("8.8.8.8", "1.1.1.1", "192.168.1.1", "google.com").forEach { quickTarget ->
                        SuggestionChip(
                            onClick = { onTargetChange(quickTarget) },
                            label = { Text(quickTarget, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF07181D), contentColor = Color(0xFFF4FAFA)),
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("مخرجات الطرفية Terminal:", color = Color(0xFF38BDF8), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(Spacing.sm))
                Text(
                    text = if (output.isBlank()) "بانتظار بدء الفحص..." else output,
                    color = Color(0xFFC7DADB),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    // Ping/traceroute lines are LTR protocol text;
                    // inside the RTL screen their punctuation and
                    // addresses must not visually reorder.
                    style = androidx.compose.ui.text.TextStyle(
                        textDirection =
                            androidx.compose.ui.text.style.TextDirection.Ltr,
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun NetwatchAddCard(
    host: String, onHostChange: (String) -> Unit,
    interval: String, onIntervalChange: (String) -> Unit,
    timeout: String, onTimeoutChange: (String) -> Unit,
    comment: String, onCommentChange: (String) -> Unit,
    enabled: Boolean,
    onAddClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = netCraftColors().cardBg, contentColor = netCraftColors().textPrimary),
        elevation = CardDefaults.cardElevation(1.5.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = Spacing.xs)
    ) {
        Column(modifier = Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text("إضافة مراقبة Netwatch (دون سكربتات)", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            OutlinedTextField(
                value = host, onValueChange = onHostChange, singleLine = true,
                label = { Text("المضيف (IP أو اسم)", fontFamily = CairoFontFamily, fontSize = 12.sp) },
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                OutlinedTextField(
                    value = interval, onValueChange = onIntervalChange, singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    label = { Text("الفاصل (ثوانٍ)", fontFamily = CairoFontFamily, fontSize = 12.sp) },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = timeout, onValueChange = onTimeoutChange, singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    label = { Text("المهلة (ثوانٍ)", fontFamily = CairoFontFamily, fontSize = 12.sp) },
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = comment, onValueChange = onCommentChange, singleLine = true,
                label = { Text("تعليق (اختياري)", fontFamily = CairoFontFamily, fontSize = 12.sp) },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = onAddClick, enabled = enabled && host.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("مراجعة وتأكيد الإضافة", fontFamily = CairoFontFamily)
            }
        }
    }
}

@Composable
private fun GenericItemCard(
    item: RouterGenericItem,
    toolKey: String,
    actionsEnabled: Boolean,
    onAction: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = netCraftColors().cardBg, contentColor = netCraftColors().textPrimary),
        elevation = CardDefaults.cardElevation(1.5.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(Spacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.title,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = netCraftColors().textPrimary
                )
                if (item.status.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(Radii.xs),
                        color = if (item.isEnabled) netCraftColors().successContainer else netCraftColors().errorContainer
                    ) {
                        Text(
                            text = item.status,
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (item.isEnabled) netCraftColors().onSuccessContainer else netCraftColors().onErrorContainer,
                            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 2.dp)
                        )
                    }
                }
            }
            if (item.subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(Spacing.xs))
                Text(item.subtitle, fontFamily = CairoFontFamily, fontSize = 12.sp, color = netCraftColors().textMuted)
            }
            // Labeled fields actually fetched from the router (secrets
            // already filtered in the repository), not just title+subtitle.
            val shownFields = item.rawProperties.entries
                .filter { (k, v) -> k != ".id" && v.isNotBlank() && v != item.title && v != item.subtitle }
                .take(8)
            if (shownFields.isNotEmpty()) {
                Spacer(modifier = Modifier.height(Spacing.sm))
                shownFields.forEach { (key, value) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            key,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = netCraftColors().textMuted
                        )
                        Text(
                            value,
                            style = androidx.compose.ui.text.TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                textDirection = androidx.compose.ui.text.style.TextDirection.Ltr
                            ),
                            color = netCraftColors().textSecondary,
                            modifier = Modifier.padding(start = Spacing.md)
                        )
                    }
                }
            }
            if (item.extra.isNotBlank()) {
                Spacer(modifier = Modifier.height(Spacing.xs))
                Text(item.extra, fontFamily = CairoFontFamily, fontSize = 11.sp, color = netCraftColors().textMuted)
            }
            if (toolKey == "netwatch" || toolKey == "ip_bindings") {
                Spacer(modifier = Modifier.height(Spacing.sm))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    if (toolKey == "netwatch") {
                        OutlinedButton(
                            onClick = { onAction(if (item.isEnabled) "disable" else "enable") },
                            enabled = actionsEnabled
                        ) {
                            Text(if (item.isEnabled) "تعطيل" else "تفعيل", fontFamily = CairoFontFamily, fontSize = 12.sp)
                        }
                    }
                    OutlinedButton(
                        onClick = { onAction("delete") },
                        enabled = actionsEnabled,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Brand.error)
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(Spacing.xs))
                        Text("حذف", fontFamily = CairoFontFamily, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
