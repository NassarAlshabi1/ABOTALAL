package com.example.ui.screens.ops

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.i18n.MkStrings
import com.example.ui.theme.CairoFontFamily
import com.example.ui.viewmodel.MikroTikViewModel

/**
 * شاشة «الملف الشخصي» — منقولة من استخراج MKCards v2.0.1
 * (المصدر: views.profile + controller_pages.profile + كتالوج i18n: profile_*).
 * بيانات الحساب والترخيص + الصورة الشخصية + تسجيل الخروج/إغلاق التطبيق.
 * تسجيل الخروج مربوط فعلياً بـ MikroTikViewModel.logout().
 */

@Composable
fun ProfileScreen(
    viewModel: MikroTikViewModel,
    onBack: () -> Unit,
    onCloseApp: () -> Unit
) {
    var feedback by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
        ) {
            OpsScreenHeader(title = MkStrings.profileTitle, onBack = onBack)
            OpsPreviewBanner()
            Spacer(Modifier.height(16.dp))

            // الصورة الشخصية
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = MkStrings.profilePhotoLabel,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(44.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = MkStrings.profilePhotoEmpty,
                    fontFamily = CairoFontFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { feedback = MkStrings.profilePhotoPick + " (لم يكتمل الربط)" }) {
                        Text(MkStrings.profilePhotoPick, fontFamily = CairoFontFamily, fontSize = 12.sp)
                    }
                    TextButton(onClick = { feedback = MkStrings.profilePhotoRemoved }) {
                        Text(MkStrings.profilePhotoRemove, fontFamily = CairoFontFamily, fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))

            // بيانات الحساب
            OpsSectionCard(
                title = MkStrings.profileAccountDetails,
                subtitle = MkStrings.profileAccountDetailsSubtitle
            ) {
                OpsInfoRow(MkStrings.profileAccountNumber, "NC-100234")
                OpsInfoRow(MkStrings.profileAccountId, "a91f-4c72-9be3")
                OpsInfoRow(MkStrings.profileAccountType, "مالك")
                OpsInfoRow(MkStrings.profileAccountStatus, MkStrings.profileAccountStatusActive)
                OpsInfoRow(MkStrings.profileAccountStart, "2026-01-14")
                OpsInfoRow(MkStrings.profileAccountEnd, "2027-01-14")
            }
            Spacer(Modifier.height(14.dp))

            // الإجراءات
            OpsSectionCard(title = MkStrings.profileSubtitle) {
                Button(
                    onClick = { feedback = MkStrings.profileEditData + " (لم يكتمل الربط)" },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(MkStrings.profileEditData, fontFamily = CairoFontFamily)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        viewModel.logout()
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(MkStrings.profileLogout, fontFamily = CairoFontFamily)
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onCloseApp, modifier = Modifier.fillMaxWidth()) {
                    Text(MkStrings.profileCloseApp, fontFamily = CairoFontFamily, color = MaterialTheme.colorScheme.error)
                }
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
