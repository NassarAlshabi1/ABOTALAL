package com.example.ui.screens
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing

import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.toggleable
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.domain.settings.SettingsCenterLogic
import com.example.ui.components.AppFeedback
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.netCraftColors
import com.example.ui.viewmodel.MikroTikViewModel

/**
 * Unified settings center: gathers settings that already exist in their
 * current stores (no store is moved or renamed) plus About/version and
 * support. Telegram, AI Doctor, Cloud, designs and the diagnostic log
 * keep their own screens; this center links to them.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MikroTikViewModel,
    onBack: () -> Unit,
    onOpenTelegram: () -> Unit,
    onOpenAiDoctor: () -> Unit,
    onOpenCloud: () -> Unit,
    onOpenDesigns: () -> Unit,
    onOpenLog: () -> Unit,
) {
    val colors = netCraftColors()
    val context = LocalContext.current
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val parallelSessions by viewModel.parallelVoucherSessions.collectAsStateWithLifecycle()
    var showRadiusCloud by rememberSaveable { mutableStateOf(false) }
    val connection by viewModel.currentConnection.collectAsStateWithLifecycle()
    val isConnected by viewModel.isConnected.collectAsStateWithLifecycle()

    // Existing welcome opt-out store (netcraft_prefs), read/written as-is.
    val welcomePrefs = remember {
        context.getSharedPreferences("netcraft_prefs", Context.MODE_PRIVATE)
    }
    var showWelcome by remember {
        mutableStateOf(!welcomePrefs.getBoolean("dont_show_developer_welcome", false))
    }

    fun openLink(url: String, failureMessage: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        } catch (e: Exception) {
            AppFeedback.error(failureMessage)
        }
    }

    if (showRadiusCloud) {
        RadiusCloudScreen(onBack = { showRadiusCloud = false })
        return
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                Surface(modifier = Modifier.fillMaxWidth(), shadowElevation = 6.dp) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(colors.headerGradient)
                            )
                            .statusBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = Spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "رجوع",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    "مركز الإعدادات",
                                    fontFamily = CairoFontFamily, fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold, color = Color.White
                                )
                                Text(
                                    "كل الإعدادات الموجودة في مكان واحد، دون تغيير مخازنها",
                                    fontFamily = CairoFontFamily, fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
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
                    .background(colors.screenBg)
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                item { Spacer(Modifier.height(4.dp)) }

                item {
                    SettingsCard(title = "المظهر", icon = Icons.Filled.Palette) {
                        SettingsSwitchRow(
                            title = "الوضع الليلي",
                            subtitle = "يُحفظ في إعدادات واجهة التطبيق الحالية",
                            checked = isDarkMode,
                            onCheckedChange = { viewModel.toggleDarkMode() }
                        )
                        SettingsSwitchRow(
                            title = "إظهار شاشة الترحيب عند البدء",
                            subtitle = "نفس خيار «لا تُظهر مجدداً» في شاشة الترحيب",
                            checked = showWelcome,
                            onCheckedChange = { show ->
                                showWelcome = show
                                welcomePrefs.edit {
                                    putBoolean("dont_show_developer_welcome", !show)
                                }
                            }
                        )
                    }
                }

                item {
                    SettingsCard(title = "إنشاء الكروت", icon = Icons.Filled.ConfirmationNumber) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "جلسات إنشاء الكروت المتوازية",
                                    fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp
                                )
                                Text(
                                    "كل جلسة دخول API إضافي على الراوتر (1–8، الافتراضي 2)",
                                    fontFamily = CairoFontFamily, fontSize = 11.sp, color = colors.textMuted
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { viewModel.setParallelVoucherSessions(parallelSessions - 1) },
                                    enabled = parallelSessions > 1
                                ) { Icon(Icons.Filled.Remove, contentDescription = "إنقاص") }
                                Text(
                                    parallelSessions.toString(),
                                    fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp
                                )
                                IconButton(
                                    onClick = { viewModel.setParallelVoucherSessions(parallelSessions + 1) },
                                    enabled = parallelSessions < 8
                                ) { Icon(Icons.Filled.Add, contentDescription = "زيادة") }
                            }
                        }
                        SettingsCenterLogic.parallelSessionsWarning(parallelSessions)?.let { warning ->
                            Text(
                                warning,
                                fontFamily = CairoFontFamily, fontSize = 11.sp,
                                fontWeight = FontWeight.Bold, color = colors.warning
                            )
                        }
                    }
                }

                item {
                    SettingsCard(title = "خدمات وإعدادات مرتبطة", icon = Icons.Filled.Tune) {
                        SettingsLinkRow(
                            icon = Icons.AutoMirrored.Filled.Send,
                            title = "إشعارات Telegram",
                            subtitle = "البوتات ومفاتيح الأحداث وتثبيت المجدولات على الراوتر",
                            onClick = onOpenTelegram
                        )
                        SettingsLinkRow(
                            icon = Icons.Filled.HealthAndSafety,
                            title = "AI Doctor",
                            subtitle = "مفاتيح المزودين وسجل التشخيص المحلي المنقّح",
                            onClick = onOpenAiDoctor
                        )
                        SettingsLinkRow(
                            icon = Icons.Filled.Cloud,
                            title = "سحابة MikroTik",
                            subtitle = "DDNS والنسخ السحابي المشفر بكلمة مرور",
                            onClick = onOpenCloud
                        )
                        SettingsLinkRow(
                            icon = Icons.Filled.CloudQueue,
                            title = "RADIUS السحابي",
                            subtitle = "تجريبي: كروت مركزية عبر Cloudflare Worker، يحتاج مرحّل OpenWrt ولم يُتحقق على راوتر بعد",
                            onClick = { showRadiusCloud = true }
                        )
                        SettingsLinkRow(
                            icon = Icons.Filled.DesignServices,
                            title = "تصاميم وقوالب الكروت",
                            subtitle = "قوالب الطباعة المحفوظة على الجهاز",
                            onClick = onOpenDesigns
                        )
                        SettingsLinkRow(
                            icon = Icons.Filled.ListAlt,
                            title = "السجل وتقرير التشخيص",
                            subtitle = "سجل النشاط ومشاركة تقرير تشخيص منقّح",
                            onClick = onOpenLog
                        )
                    }
                }

                item {
                    SettingsCard(title = "الاتصال الحالي", icon = Icons.Filled.Router) {
                        Text(
                            if (isConnected && connection != null) {
                                "متصل بالراوتر ${connection!!.host}:${connection!!.port} كمستخدم ${connection!!.username}"
                            } else {
                                "غير متصل بأي راوتر حالياً"
                            },
                            fontFamily = CairoFontFamily, fontSize = 13.sp
                        )
                        Text(
                            "يدعم التطبيق RouterOS v6 (6.x) عبر API/API-SSL فقط.",
                            fontFamily = CairoFontFamily, fontSize = 11.sp, color = colors.textMuted
                        )
                    }
                }

                item {
                    SettingsCard(title = "حول التطبيق والدعم", icon = Icons.Filled.Info) {
                        Text(
                            "NetCraft — إدارة وطباعة كروت MikroTik",
                            fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp
                        )
                        Text(
                            SettingsCenterLogic.versionLabel(
                                BuildConfig.VERSION_NAME,
                                BuildConfig.VERSION_CODE.toLong()
                            ),
                            fontFamily = CairoFontFamily, fontSize = 12.sp, color = colors.textMuted
                        )
                        Text(
                            "تطوير: ${SettingsCenterLogic.DEVELOPER_NAME}",
                            fontFamily = CairoFontFamily, fontSize = 12.sp, color = colors.textMuted
                        )
                        Text(
                            "هاتف الدعم الفني: ${SettingsCenterLogic.SUPPORT_PHONE}",
                            fontFamily = CairoFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            Button(
                                onClick = {
                                    try {
                                        context.startActivity(
                                            Intent(
                                                Intent.ACTION_DIAL,
                                                SettingsCenterLogic.telLink().toUri()
                                            )
                                        )
                                    } catch (e: Exception) {
                                        AppFeedback.error("تعذر فتح لوحة الاتصال")
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("اتصال بالدعم", fontFamily = CairoFontFamily, fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    openLink(
                                        SettingsCenterLogic.whatsAppLink(),
                                        "تعذر فتح واتساب على هذا الجهاز"
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("واتساب", fontFamily = CairoFontFamily, fontSize = 12.sp)
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = netCraftColors()
    Card(
        shape = RoundedCornerShape(Radii.md),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                Text(title, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = netCraftColors()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(value = checked, role = Role.Switch) { onCheckedChange(it) },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subtitle, fontFamily = CairoFontFamily, fontSize = 11.sp, color = colors.textMuted)
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun SettingsLinkRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val colors = netCraftColors()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radii.sm))
            .clickable(role = androidx.compose.ui.semantics.Role.Button) { onClick() }
            .padding(vertical = Spacing.sm, horizontal = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        Surface(shape = CircleShape, color = colors.primary.copy(alpha = 0.12f), modifier = Modifier.size(38.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(19.dp))
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subtitle, fontFamily = CairoFontFamily, fontSize = 11.sp, color = colors.textMuted)
        }
        Icon(
            Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "فتح",
            tint = colors.textMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}
