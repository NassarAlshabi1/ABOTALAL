package com.example.ui.screens.ops

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.example.i18n.MkStrings
import com.example.ui.theme.CairoFontFamily
import com.example.ui.viewmodel.MikroTikViewModel

/**
 * شاشة «الاعدادات والصيانة» — منقولة من استخراج MKCards v2.0.1
 * (المصدر: views.settings + views.settings_tabs + كتالوج i18n: settings_*, dashboard_backups_settings).
 * الأقسام: الإعدادات (الثيم)، النسخ الاحتياطية، الملاحظات، معلومات التطبيق.
 * تبديل الثيم مربوط فعلياً بـ MikroTikViewModel.toggleDarkMode() مع حفظ دائم.
 */

@Composable
fun SettingsScreen(
    viewModel: MikroTikViewModel,
    onBack: () -> Unit
) {
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    var feedback by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
        ) {
            OpsScreenHeader(title = MkStrings.navSettingsMaintenance, onBack = onBack)
            OpsPreviewBanner()
            Spacer(Modifier.height(12.dp))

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

            // النسخ الاحتياطية
            OpsSectionCard(
                title = MkStrings.settingsTabBackups,
                subtitle = MkStrings.dashboardBackupsSettings
            ) {
                Text(
                    text = "ستُربط هذه القائمة بوحدات النسخ الاحتياطي المستخرجة: local_backup، portal_backup، ledger_backup_summary.",
                    fontFamily = CairoFontFamily,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { feedback = "قائمة النسخ الاحتياطية — الربط لم يكتمل بعد" },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(MkStrings.dashboardManageRouters, fontFamily = CairoFontFamily)
                }
            }
            Spacer(Modifier.height(14.dp))

            // الملاحظات
            OpsSectionCard(title = MkStrings.settingsTabFeedback) {
                OutlinedButton(
                    onClick = { feedback = "نموذج الملاحظات — الربط لم يكتمل بعد" },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("إرسال ملاحظة", fontFamily = CairoFontFamily)
                }
            }
            Spacer(Modifier.height(14.dp))

            // معلومات التطبيق
            OpsSectionCard(title = MkStrings.appTitle) {
                OpsInfoRow("الإصدار", "2.0.1")
                OpsInfoRow("رقم البناء", "26111103")
                OpsInfoRow("المصدر", "استخراج MKCards v2.0.1")
            }

            feedback?.let {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = it,
                    fontFamily = CairoFontFamily,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
