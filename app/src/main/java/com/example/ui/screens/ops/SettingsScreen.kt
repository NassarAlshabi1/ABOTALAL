package com.example.ui.screens.ops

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.i18n.MkStrings
import com.example.ui.components.AppFeedback
import com.example.ui.theme.CairoFontFamily
import com.example.ui.viewmodel.MikroTikViewModel

/**
 * شاشة «الاعدادات والصيانة» — مربوطة فعلياً بـ MikroTikViewModel:
 * - تبديل الثيم مع حفظ دائم
 * - إنشاء نسخة احتياطية للراوتر وعرض عدد النسخ المتوفرة
 * - معلومات الإصدار الفعلية من BuildConfig
 */
@Composable
fun SettingsScreen(
    viewModel: MikroTikViewModel,
    onBack: () -> Unit
) {
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val conn by viewModel.currentConnection.collectAsStateWithLifecycle()
    var isBackingUp by remember { mutableStateOf(false) }
    var isLoadingBackups by remember { mutableStateOf(false) }
    var backupsCountText by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
        ) {
            OpsScreenHeader(title = MkStrings.navSettingsMaintenance, onBack = onBack)
            Spacer(Modifier.height(8.dp))

            // الإعدادات
            OpsSectionCard(title = MkStrings.settingsTabSettings) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isDarkMode) MkStrings.profileThemeDark else MkStrings.profileThemeLight,
                            fontFamily = CairoFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "وضع العرض الحالي — يُحفظ تلقائياً",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = isDarkMode, onCheckedChange = { viewModel.toggleDarkMode() })
                }
            }
            Spacer(Modifier.height(14.dp))

            // النسخ الاحتياطية للراوتر
            OpsSectionCard(
                title = MkStrings.settingsTabBackups,
                subtitle = MkStrings.dashboardBackupsSettings
            ) {
                OpsInfoRow("الراوتر المتصل", conn?.host ?: "غير متصل")
                backupsCountText?.let {
                    OpsInfoRow("النسخ على الراوتر", it)
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    enabled = !isBackingUp,
                    onClick = {
                        isBackingUp = true
                        viewModel.createRouterBackup(
                            onSuccess = { name ->
                                isBackingUp = false
                                AppFeedback.success("تم إنشاء النسخة الاحتياطية: $name")
                            },
                            onError = { err ->
                                isBackingUp = false
                                AppFeedback.error(err)
                            }
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isBackingUp) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Text("إنشاء نسخة احتياطية الآن", fontFamily = CairoFontFamily)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    enabled = !isLoadingBackups,
                    onClick = {
                        isLoadingBackups = true
                        viewModel.fetchRouterBackups(
                            onSuccess = { list ->
                                isLoadingBackups = false
                                backupsCountText = "${list.size} ملف"
                                AppFeedback.info("عدد النسخ الاحتياطية: ${list.size}")
                            },
                            onError = { err ->
                                isLoadingBackups = false
                                AppFeedback.error(err)
                            }
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isLoadingBackups) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Text("عرض عدد النسخ الاحتياطية", fontFamily = CairoFontFamily)
                }
            }
            Spacer(Modifier.height(14.dp))

            // معلومات التطبيق
            OpsSectionCard(title = "معلومات التطبيق") {
                OpsInfoRow("التطبيق", "NetCraft")
                OpsInfoRow("الإصدار", BuildConfig.VERSION_NAME)
                OpsInfoRow("رقم البناء", BuildConfig.VERSION_CODE.toString())
                OpsInfoRow("التوافق", "MKCards workflows")
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
