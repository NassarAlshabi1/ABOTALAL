package com.example.ui.screens
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing

import androidx.core.net.toUri

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MikroTikCloudBackup

import com.example.ui.components.AppFeedback
import com.example.ui.theme.CairoFontFamily
import com.example.ui.viewmodel.MikroTikViewModel
import com.example.ui.components.RefreshableListContainer
import com.example.ui.components.SecretTextField
import com.example.ui.theme.Brand
import com.example.ui.theme.netCraftColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloudScreen(
    viewModel: MikroTikViewModel,
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val cloudInfo by viewModel.cloudInfo.collectAsStateWithLifecycle()
    val cloudBackups by viewModel.cloudBackups.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

    var isRefreshing by remember { mutableStateOf(false) }
    var cloudLoadError by remember { mutableStateOf<String?>(null) }
    var cloudLoaded by remember { mutableStateOf(false) }
    var isUpdatingDdns by remember { mutableStateOf(false) }
    var showUploadBackupDialog by remember { mutableStateOf(false) }
    var pingResult by remember { mutableStateOf<String?>(null) }
    var isPinging by remember { mutableStateOf(false) }
    var backupToDelete by remember { mutableStateOf<MikroTikCloudBackup?>(null) }
    var showWebFigHttpWarning by remember { mutableStateOf(false) }

    fun refreshCloud() {
        isRefreshing = true
        cloudLoadError = null
        viewModel.fetchCloudData(
            onSuccess = { cloudLoaded = true; isRefreshing = false },
            onError = { cloudLoadError = it; isRefreshing = false }
        )
    }

    LaunchedEffect(Unit) { refreshCloud() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Cloud,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(Spacing.sm))
                        Text(
                            text = "إدارة كلاود مايكروتيك (Cloud DDNS)",
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Color.White
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            refreshCloud()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "تحديث",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Brand.primary
                )
            )
        }
    ) { padding ->
        RefreshableListContainer(
            isRefreshing = isRefreshing,
            onRefresh = {
                refreshCloud()
            },
            modifier = Modifier
                .fillMaxSize(),
        ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isRefreshing || cloudLoadError != null) item {
                Row(Modifier.fillMaxWidth().padding(top = Spacing.sm), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    if (isRefreshing) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isRefreshing) "جارٍ تحميل بيانات الكلاود…" else "تعذر تحديث الكلاود: $cloudLoadError", color = if (cloudLoadError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant, fontFamily = CairoFontFamily)
                }
            }
            item {
                Spacer(modifier = Modifier.height(6.dp))

                // Hero Banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Radii.lg),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Brand.primaryDark, Brand.primary, Brand.accent)
                                )
                            )
                            .padding(Spacing.lg)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(if (!cloudLoaded) Color.White.copy(alpha = 0.5f) else if (cloudInfo.ddnsEnabled) Color(0xFF22C55E) else netCraftColors().error)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (!cloudLoaded) "حالة الكلاود غير مقروءة بعد" else if (cloudInfo.ddnsEnabled) "الكلاود نشط ومفعل" else "الكلاود معطل",
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = CairoFontFamily
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = when (cloudInfo.status.lowercase()) {
                                            "updated" -> "محدّث"
                                            "updating" -> "جارٍ التحديث"
                                            "error" -> "خطأ"
                                            "" -> "الحالة غير معروفة"
                                            else -> cloudInfo.status
                                        },
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "اسم الدومين السحابي للراوتر (Cloud DNS):",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                fontFamily = CairoFontFamily
                            )

                            Spacer(modifier = Modifier.height(Spacing.xs))

                            Surface(
                                shape = RoundedCornerShape(Radii.sm),
                                color = Color.Black.copy(alpha = 0.25f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = cloudInfo.dnsName.ifEmpty { "غير متوفر بعد..." },
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                        IconButton(
                                            onClick = {
                                                if (cloudInfo.dnsName.isBlank()) {
                                                    AppFeedback.info("اسم الدومين السحابي غير متوفر بعد؛ لا شيء لنسخه")
                                                } else {
                                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    val clip = ClipData.newPlainText("MikroTik Cloud DNS", cloudInfo.dnsName)
                                                    clipboard.setPrimaryClip(clip)
                                                    AppFeedback.success("تم نسخ رابط الكلاود ✅")
                                                }
                                            },
                                            enabled = cloudInfo.dnsName.isNotBlank(),
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ContentCopy,
                                                contentDescription = "نسخ",
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = {
                                                if (cloudInfo.dnsName.isBlank()) {
                                                    AppFeedback.info("اسم الدومين السحابي غير متوفر بعد؛ لا شيء لمشاركته")
                                                } else {
                                                    try {
                                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                            type = "text/plain"
                                                            putExtra(Intent.EXTRA_TEXT, "رابط الراوتر السحابي: ${cloudInfo.dnsName}")
                                                        }
                                                        context.startActivity(Intent.createChooser(shareIntent, "مشاركة رابط الكلاود"))
                                                    } catch (e: Exception) {
                                                        AppFeedback.error("تعذر فتح قائمة المشاركة على هذا الجهاز")
                                                    }
                                                }
                                            },
                                            enabled = cloudInfo.dnsName.isNotBlank(),
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Share,
                                                contentDescription = "مشاركة",
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Public IP & Status Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(Radii.md),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(Spacing.md)) {
                            Text(
                                text = "الآي بي العام (Public IP)",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontFamily = CairoFontFamily
                            )
                            Spacer(modifier = Modifier.height(Spacing.xs))
                            Text(
                                text = cloudInfo.publicAddress.ifEmpty { "---" },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = netCraftColors().primary
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(Radii.md),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(Spacing.md)) {
                            Text(
                                text = "مزامنة وقت الراوتر",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontFamily = CairoFontFamily
                            )
                            Spacer(modifier = Modifier.height(Spacing.xs))
                            Text(
                                text = if (!cloudLoaded) "غير مقروءة بعد" else if (cloudInfo.updateTime) "مفعلة تلقائياً ✅" else "معطلة ❌",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (!cloudLoaded) MaterialTheme.colorScheme.onSurfaceVariant else if (cloudInfo.updateTime) netCraftColors().success else netCraftColors().error,
                                fontFamily = CairoFontFamily
                            )
                        }
                    }
                }
            }

            // Action: Force Update DDNS Button
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "العمليات السريعة للكلاود",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = CairoFontFamily,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            Button(
                                onClick = {
                                    isUpdatingDdns = true
                                    viewModel.forceUpdateCloud(
                                        onSuccess = {
                                            isUpdatingDdns = false
                                            AppFeedback.success("تم إرسال أمر التحديث الفوري للكلاود بنجاح ✅")
                                        },
                                        onError = {
                                            isUpdatingDdns = false
                                            AppFeedback.info(it)
                                        }
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(Radii.sm),
                                colors = ButtonDefaults.buttonColors(containerColor = Brand.primary, contentColor = Color.White),
                                enabled = !isUpdatingDdns
                            ) {
                                if (isUpdatingDdns) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(Spacing.xs))
                                    Text("تحديث فوري DDNS", fontFamily = CairoFontFamily, fontSize = 12.sp)
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    if (cloudInfo.dnsName.isNotBlank()) {
                                        showWebFigHttpWarning = true
                                    } else {
                                        AppFeedback.info("اسم الدومين غير متوفر")
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(Radii.sm)
                            ) {
                                Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(Spacing.xs))
                                Text("فتح WebFig", fontFamily = CairoFontFamily, fontSize = 12.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Toggles
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(Radii.sm))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "تفعيل خدمة الكلاود (DDNS Enabled)",
                                fontSize = 13.sp,
                                fontFamily = CairoFontFamily
                            )
                            Switch(
                                checked = cloudInfo.ddnsEnabled,
                                enabled = cloudLoaded,
                                onCheckedChange = { checked ->
                                    viewModel.setCloudDdns(
                                        checked,
                                        onSuccess = {
                                            AppFeedback.info(if (checked) "تم تفعيل الكلاود" else "تم تعطيل الكلاود")
                                        },
                                        onError = { AppFeedback.info(it) }
                                    )
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(Radii.sm))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "مزامنة وقت الساعة تلقائياً عبر الكلاود",
                                fontSize = 13.sp,
                                fontFamily = CairoFontFamily
                            )
                            Switch(
                                checked = cloudInfo.updateTime,
                                enabled = cloudLoaded,
                                onCheckedChange = { checked ->
                                    viewModel.setCloudUpdateTime(
                                        checked,
                                        onSuccess = { AppFeedback.success("تم حفظ ضبط الوقت") },
                                        onError = { AppFeedback.info(it) }
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // Cloud Backups Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "النسخ الاحتياطية السحابية (Cloud Backup)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = CairoFontFamily,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            IconButton(onClick = { showUploadBackupDialog = true }) {
                                Icon(
                                    imageVector = Icons.Filled.CloudUpload,
                                    contentDescription = "رفع نسخة سحابية",
                                    tint = netCraftColors().primary
                                )
                            }
                        }

                        Text(
                            text = com.example.domain.cloud.CloudBackupPolicy.HONEST_DESCRIPTION,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontFamily = CairoFontFamily
                        )

                        Spacer(modifier = Modifier.height(Spacing.sm))

                        if (cloudLoadError != null) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Text(if (cloudBackups.isEmpty()) "تعذر تحميل النسخ الاحتياطية: $cloudLoadError" else "تعذر تحديث النسخ؛ المعروض قديم: $cloudLoadError", color = MaterialTheme.colorScheme.error, fontFamily = CairoFontFamily)
                                TextButton(onClick = { refreshCloud() }) { Text("إعادة المحاولة", fontFamily = CairoFontFamily) }
                            }
                        } else if (!cloudLoaded || (isRefreshing && cloudBackups.isEmpty())) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) { CircularProgressIndicator(Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)); Text("جارٍ تحميل بيانات الكلاود…", fontFamily = CairoFontFamily) }
                        } else if (cloudBackups.isEmpty()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(Radii.sm),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ) {
                                Text(
                                    text = "لا توجد نسخ احتياطية على الكلاود حالياً، اضغط على زر الرفع السحابي لحفظ نسخة الآن.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontFamily = CairoFontFamily,
                                    modifier = Modifier.padding(Spacing.md)
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                cloudBackups.forEach { backup ->
                                    CloudBackupItem(
                                        backup = backup,
                                        onDelete = { backupToDelete = backup }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Cloud Ping & Diagnostics
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "فحص استجابة دومين الكلاود (Ping & Diagnostics)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = CairoFontFamily,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    val target = cloudInfo.dnsName.ifEmpty { cloudInfo.publicAddress }
                                    if (target.isNotBlank()) {
                                        isPinging = true
                                        viewModel.executePing(target, 4) { result ->
                                            isPinging = false
                                            pingResult = result
                                        }
                                    } else {
                                        AppFeedback.info("لا يوجد عنوان لاختباره")
                                    }
                                },
                                shape = RoundedCornerShape(Radii.sm),
                                colors = ButtonDefaults.buttonColors(containerColor = Brand.accent, contentColor = Color.White),
                                enabled = !isPinging
                            ) {
                                if (isPinging) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Filled.NetworkCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(Spacing.xs))
                                    Text("فحص اتصال الكلاود", fontFamily = CairoFontFamily, fontSize = 12.sp)
                                }
                            }
                        }

                        if (pingResult != null) {
                            Spacer(modifier = Modifier.height(Spacing.sm))
                            Surface(
                                shape = RoundedCornerShape(Radii.sm),
                                color = Color.Black.copy(alpha = 0.85f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = pingResult ?: "",
                                    color = Color(0xFF4ADE80),
                                    fontSize = 12.sp,
                                    fontFamily = CairoFontFamily,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(Spacing.lg))
            }
        }
        } // RefreshableListContainer
    }

    // Dialog: Upload Cloud Backup

    if (showWebFigHttpWarning) {
        val dnsName = cloudInfo.dnsName
        AlertDialog(
            onDismissRequest = { showWebFigHttpWarning = false },
            title = { Text("⚠️ فتح WebFig عبر HTTP غير مشفّر", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "الرابط الافتراضي http://$dnsName ينقل بيانات دخول الراوتر وإعداداته دون تشفير؛ " +
                        "أي متنصّت على الشبكة أو المسار يمكنه التقاطها. " +
                        "إن فعّلت خدمة www-ssl على الراوتر فافتح عبر HTTPS، وإلا فاستخدم HTTP فقط عبر LAN موثوقة أو VPN، " +
                        "ولا تعرّض WebFig للإنترنت.",
                    fontFamily = CairoFontFamily, fontSize = 13.sp
                )
            },
            confirmButton = {
                Column {
                    Button(onClick = {
                        showWebFigHttpWarning = false
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, ("https://$dnsName").toUri()))
                        } catch (e: Exception) {
                            AppFeedback.error("تعذر فتح المتصفح؛ لا يوجد تطبيق متصفح متاح على هذا الجهاز")
                        }
                    }) { Text("فتح عبر HTTPS (موصى به)", fontFamily = CairoFontFamily) }
                    TextButton(onClick = {
                        showWebFigHttpWarning = false
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, ("http://$dnsName").toUri()))
                        } catch (e: Exception) {
                            AppFeedback.error("تعذر فتح المتصفح؛ لا يوجد تطبيق متصفح متاح على هذا الجهاز")
                        }
                    }) { Text("فتح عبر HTTP رغم الخطر", fontFamily = CairoFontFamily) }
                }
            },
            dismissButton = {
                TextButton(onClick = { showWebFigHttpWarning = false }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    if (showUploadBackupDialog) {
        var backupName by remember { mutableStateOf("backup-${System.currentTimeMillis() / 1000}") }
        var backupPassword by remember { mutableStateOf("") }
        var backupPasswordConfirm by remember { mutableStateOf("") }
        var isUploading by remember { mutableStateOf(false) }
        val backupPolicy = com.example.domain.cloud.CloudBackupPolicy
        val backupInputError = backupPolicy.nameError(backupName)
            ?: backupPolicy.passwordError(backupPassword, backupPasswordConfirm)

        AlertDialog(
            onDismissRequest = { if (!isUploading) showUploadBackupDialog = false },
            title = {
                Text(
                    text = "رفع نسخة احتياطية إلى الكلاود",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "سيتم رفع ملف النسخة مباشرة إلى حساب الراوتر في سحابة مايكروتيك:",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp
                    )
                    // Always warn: an empty list can also mean the fetch
                    // failed, and the repository always sends replace=.
                    run {
                        Text(
                            text = "⚠️ لدى RouterOS v6 خانة سحابية واحدة" +
                                (if (cloudBackups.isNotEmpty()) " (الحالية: ${cloudBackups.joinToString("، ") { it.name }})" else "") +
                                "، ورفع نسخة جديدة يستبدل أي نسخة حالية نهائياً ولا يمكن التراجع.",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = netCraftColors().warning
                        )
                    }

                    OutlinedTextField(
                        value = backupName,
                        onValueChange = { backupName = it },
                        label = { Text("اسم النسخة") },
                        singleLine = true,
                        enabled = !isUploading,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(Radii.sm)
                    )

                    SecretTextField(value = backupPassword, onValueChange = { backupPassword = it }, label = "كلمة مرور تشفير النسخة (إلزامية)", enabled = !isUploading, modifier = Modifier.fillMaxWidth())

                    SecretTextField(value = backupPasswordConfirm, onValueChange = { backupPasswordConfirm = it }, label = "تأكيد كلمة مرور النسخة", enabled = !isUploading, modifier = Modifier.fillMaxWidth())

                    Text(
                        text = backupPolicy.PASSWORD_WARNING,
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = netCraftColors().warning
                    )
                    backupInputError?.let { error ->
                        if (backupName.isNotBlank() || backupPassword.isNotEmpty() || backupPasswordConfirm.isNotEmpty()) {
                            Text(
                                text = error,
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        isUploading = true
                        viewModel.uploadCloudBackup(
                            backupName,
                            backupPassword,
                            onSuccess = {
                                isUploading = false
                                showUploadBackupDialog = false
                                AppFeedback.success("تم رفع النسخة الاحتياطية بنجاح ✅")
                            },
                            onError = {
                                isUploading = false
                                AppFeedback.info(it)
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.primary, contentColor = Color.White),
                    enabled = !isUploading && backupInputError == null
                ) {
                    if (isUploading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(Spacing.sm))
                    }
                    Text("رفع واستبدال أي نسخة حالية", fontFamily = CairoFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUploadBackupDialog = false }, enabled = !isUploading) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    backupToDelete?.let { backup ->
        AlertDialog(
            onDismissRequest = { backupToDelete = null },
            title = { Text("حذف النسخة السحابية", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "هل تريد حذف النسخة \"${backup.name}\" من سيرفر مايكروتيك السحابي؟ لا يمكن التراجع.",
                    fontFamily = CairoFontFamily
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        backupToDelete = null
                        viewModel.removeCloudBackup(
                            backup.id,
                            onSuccess = { AppFeedback.success("تم حذف النسخة السحابية") },
                            onError = { AppFeedback.info(it) }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("نعم، احذف", fontFamily = CairoFontFamily) }
            },
            dismissButton = {
                TextButton(onClick = { backupToDelete = null }) { Text("إلغاء", fontFamily = CairoFontFamily) }
            }
        )
    }
}

@Composable
fun CloudBackupItem(
    backup: MikroTikCloudBackup,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Radii.sm),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = backup.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "الحجم: ${backup.size} | الوقت: ${backup.time}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = CairoFontFamily
                )
                Text(
                    text = com.example.domain.cloud.CloudBackupPolicy.encryptionLabel(backup.encrypted),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (backup.encrypted) {
                        true -> netCraftColors().success
                        false -> netCraftColors().error
                        null -> netCraftColors().warning
                    },
                    fontFamily = CairoFontFamily
                )
            }

            IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "حذف",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
