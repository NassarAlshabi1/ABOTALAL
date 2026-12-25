package com.example.ui.screens

import com.example.ui.theme.netCraftColors
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing
import androidx.compose.material.icons.automirrored.filled.Login
import android.app.Activity
import android.content.Context
import android.net.VpnService
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.local.RouterConnection
import com.example.l2tp.L2tpClientConfig
import com.example.l2tp.L2tpPhase
import com.example.l2tp.L2tpStatus
import com.example.l2tp.L2tpStatusRepository
import com.example.l2tp.L2tpVpnService
import com.example.l2tp.parseL2tpEndpoint
import com.example.ui.components.AppExitConfirmationDialog
import com.example.ui.components.SegmentedIpField
import com.example.ui.viewmodel.MikroTikViewModel
import com.example.core.security.CryptoManager
import com.example.core.security.RouterOsTls
import com.example.core.security.RouterOsTlsPolicy
import com.example.core.routeros.NetworkUtils
import com.example.ui.theme.Brand

@Composable
internal fun RowScope.AccessModeOption(
    selected: Boolean,
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .weight(1f)
            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onClick),
        shape = RoundedCornerShape(Radii.md),
        color = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = if (selected) null
        else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun RowScope.LocalModeChip(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .weight(1f)
            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onClick),
        shape = RoundedCornerShape(Radii.sm),
        color = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = if (selected) null
        else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(vertical = Spacing.sm, horizontal = 2.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun L2tpStatusCard(status: L2tpStatus) {
    val container = when (status.phase) {
        L2tpPhase.CONNECTED -> Brand.successContainer
        L2tpPhase.CONNECTING, L2tpPhase.DISCONNECTING -> Color(0xFFFFF7ED)
        L2tpPhase.FAILED -> Brand.errorContainer
        L2tpPhase.IDLE -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    }
    val accent = when (status.phase) {
        L2tpPhase.CONNECTED -> netCraftColors().success
        L2tpPhase.CONNECTING, L2tpPhase.DISCONNECTING -> netCraftColors().onWarningContainer
        L2tpPhase.FAILED -> netCraftColors().error
        L2tpPhase.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val border = when (status.phase) {
        L2tpPhase.CONNECTED -> Color(0xFF86EFAC)
        L2tpPhase.CONNECTING, L2tpPhase.DISCONNECTING -> Color(0xFFFDBA74)
        L2tpPhase.FAILED -> Color(0xFFFCA5A5)
        L2tpPhase.IDLE -> MaterialTheme.colorScheme.outlineVariant
    }
    val title = when (status.phase) {
        L2tpPhase.CONNECTED -> "نفق L2TP متصل"
        L2tpPhase.CONNECTING -> "جارٍ الاتصال بنفق L2TP"
        L2tpPhase.DISCONNECTING -> "جارٍ إيقاف نفق L2TP"
        L2tpPhase.FAILED -> "تعذر إنشاء نفق L2TP"
        L2tpPhase.IDLE -> "نفق L2TP غير متصل"
    }
    val body = when (status.phase) {
        L2tpPhase.CONNECTED -> buildString {
            append("عنوانك داخل النفق: ")
            append(status.assignedAddress ?: "—")
            val peer = status.peerAddress ?: status.serverAddress
            if (!peer.isNullOrBlank()) {
                append(" • بوابة الراوتر: ")
                append(peer)
            }
        }
        L2tpPhase.CONNECTING -> status.detail ?: "جارٍ تجهيز النفق ومصادقة IPsec..."
        L2tpPhase.DISCONNECTING -> "جارٍ إغلاق النفق وإعادة المسار الطبيعي..."
        L2tpPhase.FAILED -> status.detail
            ?: "فشل الاتصال. تحقق من الخادم والمنفذ ومفتاح PSK وحساب VPN."
        L2tpPhase.IDLE -> "أدخل بيانات حساب L2TP ثم اضغط «تشغيل نفق L2TP»."
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = container,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = 10.dp),
            verticalAlignment = Alignment.Top
        ) {
            if (status.phase == L2tpPhase.CONNECTING || status.phase == L2tpPhase.DISCONNECTING) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .padding(top = 1.dp)
                        .size(18.dp),
                    strokeWidth = 2.dp,
                    color = accent
                )
            } else {
                Icon(
                    imageVector = when (status.phase) {
                        L2tpPhase.CONNECTED -> Icons.Filled.CheckCircle
                        L2tpPhase.FAILED -> Icons.Filled.Warning
                        else -> Icons.Filled.Info
                    },
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(modifier = Modifier.width(Spacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                if (!body.isNullOrBlank()) {
                    Text(
                        text = body,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

/**
 * SSL state implied by a typed RouterOS API port: the standard plain port
 * (8728) turns SSL off and the standard API-SSL port (8729) turns it on.
 * Any other (custom) port keeps the user's explicit SSL switch state —
 * encryption is never inferred from a custom port number.
 */
internal fun sslForTypedPort(portText: String, currentUseSsl: Boolean): Boolean =
    when (portText.trim()) {
        "8728" -> false
        "8729" -> true
        else -> currentUseSsl
    }
