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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WifiTethering
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.MkStrings
import com.example.ui.theme.CairoFontFamily

/**
 * شاشة «الاكتف والهوتسبوت» — منقولة من استخراج MKCards v2.0.1
 * (المصدر: views.actives + كتالوج i18n: actives_*).
 * تُعرض الجلسات النشطة مع إجراءات: طرد المستخدم / حظر المستخدم / إضافة تعليق.
 * حالياً تُغذّى ببيانات معاينة محلية؛ الربط الفعلي مع MikroTikRepository لاحقاً.
 */

// بيانات معاينة محلية — تُستبدل بمصدر الراوتر عند الربط
private data class OpsActiveSession(
    val user: String,
    val address: String,
    val server: String,
    val loginTime: String,
    val uptime: String,
    val download: String,
    val upload: String
)

private val previewSessions = listOf(
    OpsActiveSession("user-1024", "10.5.50.24", "hotspot1", "14:02", "00:41:12", "1.2 G", "86 M"),
    OpsActiveSession("vip_omar", "10.5.50.31", "hotspot1", "13:47", "01:05:38", "3.4 G", "210 M"),
    OpsActiveSession("cafe-table-3", "10.5.50.45", "hotspot2", "15:10", "00:12:04", "420 M", "35 M")
)

@Composable
fun ActivesScreen(onBack: () -> Unit) {
    var feedback by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
        ) {
            OpsScreenHeader(title = MkStrings.navActivesHotspot, onBack = onBack)
            OpsPreviewBanner()
            Spacer(Modifier.height(12.dp))

            // عدد المستخدمين النشطين: {count}
            Text(
                text = MkStrings.activesCount.replace("{count}", previewSessions.size.toString()),
                fontFamily = CairoFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))

            if (previewSessions.isEmpty()) {
                Text(
                    text = MkStrings.activesEmpty,
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                previewSessions.forEach { s ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = s.user,
                                fontFamily = CairoFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(6.dp))
                            OpsInfoRow(MkStrings.activesColAddress, s.address)
                            OpsInfoRow(MkStrings.activesColServer, s.server)
                            OpsInfoRow(MkStrings.activesColLoginTime, s.loginTime)
                            OpsInfoRow(MkStrings.activesColSession, s.uptime)
                            OpsInfoRow(MkStrings.activesColDownload, s.download)
                            OpsInfoRow(MkStrings.activesColUpload, s.upload)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { feedback = MkStrings.activesKicked }) {
                                    Text(MkStrings.activesActionKick, fontFamily = CairoFontFamily, fontSize = 12.sp)
                                }
                                TextButton(onClick = { feedback = MkStrings.activesBlocked }) {
                                    Text(MkStrings.activesActionBlock, fontFamily = CairoFontFamily, fontSize = 12.sp)
                                }
                                TextButton(onClick = { feedback = MkStrings.activesCommentTitle }) {
                                    Text(MkStrings.activesActionComment, fontFamily = CairoFontFamily, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            feedback?.let {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "$it (معاينة — لم تُرسل إلى الراوتر)",
                    fontFamily = CairoFontFamily,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
