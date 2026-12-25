package com.example.ui.screens
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing
import androidx.compose.material.icons.automirrored.filled.LastPage
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.LastPage
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.example.data.model.UserManagerProfile
import com.example.data.model.UserManagerUser
import com.example.ui.components.AppFeedback
import com.example.ui.theme.CairoFontFamily
import com.example.ui.viewmodel.MikroTikViewModel
import com.example.feature.print.CardPrintAndExportHelper
import com.example.ui.components.RefreshableListContainer
import com.example.ui.components.LtrText
import com.example.ui.theme.netCraftColors
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets

@Composable
fun CardDetailsDialog(
    user: UserManagerUser,
    profiles: List<UserManagerProfile>,
    onDismiss: () -> Unit,
    onRenew: () -> Unit,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit,
    onPrint: () -> Unit
) {
    val colors = netCraftColors()
    val context = LocalContext.current
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Dialog(onDismissRequest = onDismiss) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = netCraftColors().cardBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "تفاصيل الكرت",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "بيانات الحساب والاستهلاك",
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                color = colors.textMuted
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "إغلاق")
                        }
                    }

                    HorizontalDivider(color = colors.cardBorder)

                    // User Info Card
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surfaceSubtle,
                        border = BorderStroke(1.dp, colors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Spacing.md),
                            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            // Username & Copy
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "اسم المستخدم:",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    color = colors.textMuted
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                                ) {
                                    LtrText(
                                        text = user.username,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = colors.primary
                                    )
                                    IconButton(
                                        onClick = {
                                            clipboard.setPrimaryClip(ClipData.newPlainText("username", user.username))
                                            AppFeedback.success("تم نسخ اسم المستخدم")
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = "نسخ", modifier = Modifier.size(14.dp))
                                    }
                                }
                            }

                            // Password & Copy
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "كلمة المرور:",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    color = colors.textMuted
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                                ) {
                                    // An empty password is unknown — it is
                                    // shown as such and never copied as the
                                    // username (audit H5/B03).
                                    LtrText(
                                        text = user.password.ifBlank { "غير معروفة/فارغة" },
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (user.password.isBlank()) {
                                            colors.error
                                        } else {
                                            colors.textPrimary
                                        }
                                    )
                                    IconButton(
                                        onClick = {
                                            com.example.ui.components.copySensitiveText(
                                                context, "password", user.password,
                                            )
                                            AppFeedback.success("تم نسخ كلمة المرور")
                                        },
                                        enabled = user.password.isNotBlank(),
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.ContentCopy,
                                            contentDescription = if (user.password.isBlank()) {
                                                "النسخ غير متاح: كلمة المرور فارغة/غير معروفة"
                                            } else {
                                                "نسخ كلمة المرور"
                                            },
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }

                            // Profile
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "الباقة الحالية:",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    color = colors.textMuted
                                )
                                Text(
                                    text = user.profile.ifBlank { "غير معروفة" },
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = colors.warning
                                )
                            }

                            // Status
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "حالة الكرت:",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    color = colors.textMuted
                                )
                                Surface(
                                    shape = RoundedCornerShape(Radii.xs),
                                    color = if (user.active) colors.successContainer else colors.errorContainer
                                ) {
                                    Text(
                                        text = if (user.active) "نشط ومفعل" else "معطل وغير مفعل",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (user.active) colors.success else colors.error,
                                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 2.dp)
                                    )
                                }
                            }

                            // Uptime Used
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "الوقت المستهلك:",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    color = colors.textMuted
                                )
                                Text(
                                    text = user.uptimeUsed,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }

                    // Action Buttons Grid
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        // 1. زر تجديد الكرت (Renew)
                        Button(
                            onClick = onRenew,
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid, contentColor = Color.White),
                            shape = RoundedCornerShape(Radii.sm),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Autorenew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "تجديد الكرت واختيار باقة جديدة",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        // 2. زر تفعيل / تعطيل + طباعة
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            OutlinedButton(
                                onClick = onToggleActive,
                                shape = RoundedCornerShape(Radii.sm),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = if (user.active) "تعطيل الكرت" else "تفعيل الكرت",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    color = if (user.active) colors.warning else colors.success
                                )
                            }

                            OutlinedButton(
                                onClick = onPrint,
                                enabled = user.password.isNotBlank() &&
                                    user.profile.isNotBlank(),
                                shape = RoundedCornerShape(Radii.sm),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(Spacing.xs))
                                Text("طباعة الكرت", fontFamily = CairoFontFamily, fontSize = 12.sp)
                            }
                        }

                        if (user.password.isBlank() || user.profile.isBlank()) {
                            Text(
                                text = "الطباعة معطلة: " + listOfNotNull(
                                    "كلمة المرور فارغة/غير معروفة"
                                        .takeIf { user.password.isBlank() },
                                    "الباقة غير معروفة"
                                        .takeIf { user.profile.isBlank() }
                                ).joinToString(" و") +
                                    "؛ لن يُطبع الكرت باعتماد أو باقة مخترعة.",
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                color = colors.error
                            )
                        }

                        // 3. زر حذف الكرت
                        Button(
                            onClick = onDelete,
                            colors = ButtonDefaults.buttonColors(containerColor = colors.errorContainer),
                            shape = RoundedCornerShape(Radii.sm),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = colors.error, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "حذف الكرت نهائياً",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = colors.error
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dialog: تجديد الكرت واختيار باقة من باقات اليوزر مانجر
 */
@Composable
fun RenewCardDialog(
    user: UserManagerUser,
    profiles: List<UserManagerProfile>,
    onDismiss: () -> Unit,
    onConfirmRenew: (targetProfile: String, resetUptime: Boolean) -> Unit
) {
    val colors = netCraftColors()
    var selectedProfileName by remember {
        mutableStateOf(if (profiles.any { it.name == user.profile }) user.profile else profiles.firstOrNull()?.name ?: "")
    }
    var resetUptime by remember { mutableStateOf(true) }
    var renewing by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = netCraftColors().cardBg,
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .padding(vertical = 20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colors.cardBgAlt,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Autorenew,
                                        contentDescription = null,
                                        tint = colors.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "تجديد الكرت",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "الكرت: ${user.username}",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    color = colors.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "إغلاق")
                        }
                    }

                    HorizontalDivider(color = colors.cardBorder)

                    Text(
                        text = "اختر الباقة المطلوبة لتجديد الكرت بها:",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = colors.textSecondary
                    )

                    // Profile options list
                    if (profiles.isEmpty()) {
                        Text(
                            text = "لا توجد باقات على الراوتر — أنشئ باقة في User Manager أولاً",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = colors.textMuted
                        )
                    }
                    val displayProfiles = profiles

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        displayProfiles.forEach { profile ->
                            val isSelected = selectedProfileName == profile.name
                            Surface(
                                shape = RoundedCornerShape(Radii.sm),
                                border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) colors.primary else colors.borderStrong),
                                color = if (isSelected) colors.cardBgAlt else netCraftColors().cardBg,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(role = androidx.compose.ui.semantics.Role.Button) { selectedProfileName = profile.name }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { selectedProfileName = profile.name },
                                            colors = RadioButtonDefaults.colors(selectedColor = colors.primary)
                                        )
                                        Column {
                                            Text(
                                                text = profile.name,
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = colors.textPrimary
                                            )
                                            Text(
                                                text = "الصلاحية: ${profile.validity} | التحميل: ${profile.downloadLimit}",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 11.sp,
                                                color = colors.textMuted
                                            )
                                        }
                                    }

                                    Text(
                                        text = "السعر: ${profile.price}",
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = colors.primary
                                    )
                                }
                            }
                        }
                    }

                    // Reset Uptime Checkbox
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = androidx.compose.ui.semantics.Role.Button) { resetUptime = !resetUptime },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        Checkbox(
                            checked = resetUptime,
                            onCheckedChange = { resetUptime = it },
                            colors = CheckboxDefaults.colors(checkedColor = colors.primary)
                        )
                        Text(
                            text = "تصفير وقت الاستهلاك والعدادات (Start Fresh)",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = colors.textSecondary
                        )
                    }

                    // Confirm Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(Radii.sm),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("إلغاء", fontFamily = CairoFontFamily)
                        }

                        Button(
                            onClick = {
                                if (selectedProfileName.isNotBlank() && !renewing) {
                                    renewing = true
                                    onConfirmRenew(selectedProfileName, resetUptime)
                                }
                            },
                            enabled = selectedProfileName.isNotBlank() && !renewing,
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid, contentColor = Color.White),
                            shape = RoundedCornerShape(Radii.sm),
                            modifier = Modifier.weight(1.5f)
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (renewing) "جارٍ التجديد…" else "تأكيد التجديد",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Helper: Export cards list to CSV file with UTF-8 BOM so Excel opens it with Arabic text cleanly
 */
internal fun exportCardsCsv(context: Context, users: List<UserManagerUser>) {
    try {
        val fileName = "UserManager_Cards_${System.currentTimeMillis()}.csv"
        val exportDir = File(context.cacheDir, "exports")
        if (!exportDir.exists()) exportDir.mkdirs()
        // Plaintext credential exports must not accumulate in cache (B25):
        // previous exports are deleted before the new one is written.
        exportDir.listFiles { f ->
            f.name.startsWith("UserManager_Cards_") || f.name.startsWith("NetCraft_TK_")
        }?.forEach { runCatching { it.delete() } }
        val file = File(exportDir, fileName)

        FileOutputStream(file).use { fos ->
            fos.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
            OutputStreamWriter(fos, StandardCharsets.UTF_8).use { writer ->
                writer.write("م,اسم المستخدم,الرقم التسلسلي,كلمة المرور,الباقة,الحالة,الوقت المستهلك\n")
                users.forEachIndexed { index, user ->
                    val num = index + 1
                    val uName = sanitize(user.username)
                    val uSerial = sanitize(user.serialNumber)
                    // Empty marker round-trips back to an empty password on
                    // re-import instead of becoming a literal password.
                    val uPass = sanitize(
                        user.password.ifEmpty {
                            com.example.domain.cards.CredentialStrength.EMPTY_PASSWORD_DISPLAY
                        }
                    )
                    val uProf = sanitize(user.profile)
                    val uStatus = if (user.active) "تم التفعيل" else "غير مفعل"
                    val uUptime = sanitize(user.uptimeUsed)
                    writer.write("$num,$uName,$uSerial,$uPass,$uProf,$uStatus,$uUptime\n")
                }
            }
        }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "مشاركة أو فتح ملف الكروت (Excel)"))
        AppFeedback.success("تم تجهيز ملف Excel بنجاح")
    } catch (e: Exception) {
        AppFeedback.error("حدث خطأ أثناء تصدير الملف: ${e.localizedMessage}")
    }
}

internal fun sanitize(input: String?): String {
    if (input == null) return ""
    var s = input
    // Neutralize spreadsheet formula injection before CSV quoting.
    if (s.startsWith("=") || s.startsWith("+") || s.startsWith("-") ||
        s.startsWith("@") || s.startsWith("\t") || s.startsWith("\r")
    ) {
        s = "'$s"
    }
    s = s.replace("\"", "\"\"")
    if (s.contains(",") || s.contains("\n") || s.contains("\"")) {
        s = "\"$s\""
    }
    return s
}
