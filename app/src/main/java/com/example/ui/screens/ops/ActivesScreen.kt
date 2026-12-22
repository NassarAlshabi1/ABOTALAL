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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.PersonOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.HotspotActive
import com.example.i18n.MkStrings
import com.example.ui.components.AppFeedback
import com.example.ui.theme.CairoFontFamily
import com.example.ui.viewmodel.MikroTikViewModel
import java.util.Locale

/**
 * شاشة «الاكتف والهوتسبوت» — مربوطة فعلياً ببيانات الراوتر عبر MikroTikViewModel.activeHotspot.
 * تعرض الجلسات النشطة مع البحث والطرد الفعلي (kickActiveUser) وتحديث البيانات.
 */
@Composable
fun ActivesScreen(
    viewModel: MikroTikViewModel,
    onBack: () -> Unit
) {
    val activeSessions by viewModel.activeHotspot.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var isRefreshing by remember { mutableStateOf(false) }
    var pendingKick by remember { mutableStateOf<HotspotActive?>(null) }

    val filtered = remember(activeSessions, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.getDefault())
        if (q.isEmpty()) activeSessions
        else activeSessions.filter {
            it.user.lowercase(Locale.getDefault()).contains(q) ||
                it.address.lowercase(Locale.getDefault()).contains(q) ||
                it.macAddress.lowercase(Locale.getDefault()).contains(q)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    OpsScreenHeader(title = MkStrings.navActivesHotspot, onBack = onBack)
                }
                IconButton(
                    enabled = !isRefreshing,
                    onClick = {
                        isRefreshing = true
                        viewModel.refreshAllData { err ->
                            isRefreshing = false
                            if (err != null) AppFeedback.error(err)
                            else AppFeedback.success("تم تحديث الجلسات النشطة")
                        }
                    }
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "تحديث",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("ابحث باسم المستخدم أو IP أو MAC...", fontFamily = CairoFontFamily, fontSize = 13.sp) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = MkStrings.activesCount.replace("{count}", filtered.size.toString()),
                fontFamily = CairoFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))

            if (filtered.isEmpty()) {
                OpsSectionCard(title = MkStrings.activesEmpty) {
                    Text(
                        text = if (activeSessions.isEmpty())
                            "لا توجد جلسات هوتسبوت نشطة حالياً على الراوتر المتصل."
                        else
                            "لا توجد نتائج مطابقة للبحث الحالي.",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                filtered.forEach { session ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = session.user,
                                fontFamily = CairoFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(6.dp))
                            OpsInfoRow(MkStrings.activesColAddress, session.address.ifBlank { "-" })
                            OpsInfoRow("MAC", session.macAddress.ifBlank { "-" })
                            OpsInfoRow(MkStrings.activesColSession, session.uptime.ifBlank { "-" })
                            OpsInfoRow(MkStrings.activesColDownload, formatBytes(session.bytesOut))
                            OpsInfoRow(MkStrings.activesColUpload, formatBytes(session.bytesIn))
                            if (session.keepaliveTimeout.isNotBlank()) {
                                OpsInfoRow("مهلة الاتصال", session.keepaliveTimeout)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                TextButton(onClick = { pendingKick = session }) {
                                    Icon(
                                        imageVector = Icons.Outlined.PersonOff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        MkStrings.activesActionKick,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    pendingKick?.let { session ->
        AlertDialog(
            onDismissRequest = { pendingKick = null },
            title = {
                Text("تأكيد طرد المستخدم", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "هل تريد فصل جلسة المستخدم «${session.user}» (${session.address}) فوراً؟",
                    fontFamily = CairoFontFamily
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        pendingKick = null
                        viewModel.kickActiveUser(
                            id = session.id,
                            username = session.user,
                            onSuccess = { AppFeedback.success("${MkStrings.activesKicked}: ${session.user}") },
                            onError = { err -> AppFeedback.error(err) }
                        )
                    }
                ) {
                    Text(MkStrings.activesActionKick, fontFamily = CairoFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingKick = null }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format(Locale.US, "%.2f GB", gb)
        mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
        kb >= 1.0 -> String.format(Locale.US, "%.0f KB", kb)
        else -> "$bytes B"
    }
}
