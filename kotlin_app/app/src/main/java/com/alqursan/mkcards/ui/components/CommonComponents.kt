package com.alqursan.mkcards.ui.components

// مكونات مشتركة مطابقة لـ mkcards/ui_flet/views/hotspot_add_cards/component_base.py
//   _SectionHeader   -> عنوان قسم صغير (داخل العمود الأيمن) مع خط سفلي
//   square_icon_btn  -> زر أيقوني مربع بنفس ستايل الصفحة
//   hint_icon        -> أيقونة إيحاء تعرض Tooltip (AMBER_400)
//   build_modal_dialog -> AlertDialog بتصميم موحد (Header + Body + Actions)

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alqursan.mkcards.i18n.MkStrings
import com.alqursan.mkcards.ui.theme.MkColors

/** _SectionHeader: عنوان قسم مع خط سفلي */
@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, hint: String? = null) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (hint != null) {
                HintIcon(text = hint)
            }
        }
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
        androidx.compose.foundation.layout.Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outline),
        )
    }
}

/** hint_icon: أيقونة إيحاء بسيطة تعرض Tooltip عند المرور — AMBER_400 */
@Composable
fun HintIcon(text: String) {
    IconButton(onClick = {}, modifier = Modifier.size(24.dp)) {
        Icon(
            imageVector = Icons.Filled.Info,
            contentDescription = text, // Tooltip مكافئ عبر contentDescription
            tint = MkColors.Amber,
            modifier = Modifier.size(16.dp),
        )
    }
}

/** square_icon_btn: زر أيقوني مربع بنفس ستايل الصفحة */
@Composable
fun SquareIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
) {
    Surface(
        modifier = modifier.size(40.dp),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        onClick = onClick,
    ) {
        androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(20.dp))
        }
    }
}

/**
 * build_modal_dialog: AlertDialog بتصميم موحد (Header + Body + Actions).
 * Header يعرض العنوان مع زر إغلاق (close) كما في الأصل.
 */
@Composable
fun MkModalDialog(
    title: String,
    onDismiss: () -> Unit,
    confirmText: String? = null,
    onConfirm: (() -> Unit)? = null,
    dismissText: String = MkStrings.cancel,
    content: @Composable () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(title, fontSize = 18.sp)
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = MkStrings.close, modifier = Modifier.size(18.dp))
                }
            }
        },
        text = content,
        confirmButton = {
            if (confirmText != null && onConfirm != null) {
                TextButton(onClick = onConfirm) { Text(confirmText) }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(dismissText) }
        },
    )
}

/** صف قيمة/عنوان داخل الحوارات — مكافئ _kv_row في _confirm_create_hotspot_batch */
@Composable
fun KeyValueRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        Text(value, fontSize = 14.sp)
    }
}
