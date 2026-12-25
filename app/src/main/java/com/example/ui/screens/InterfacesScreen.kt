package com.example.ui.screens

import com.example.ui.theme.netCraftColors
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing

import java.util.Locale
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.InterfaceStats
import com.example.ui.components.AppFeedback
import com.example.ui.theme.CairoFontFamily
import com.example.ui.viewmodel.MikroTikViewModel
import com.example.ui.components.RefreshableListContainer
import com.example.ui.theme.Brand
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterfacesScreen(
    viewModel: MikroTikViewModel,
    onRouterDisconnected: () -> Unit,
    onBack: () -> Unit = {}
) {
    val interfaces by viewModel.interfaces.collectAsStateWithLifecycle()
    val isConnected by viewModel.isConnected.collectAsStateWithLifecycle()
    
    var showRebootConfirm by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var runningCommand by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    // Pull-to-refresh: re-syncs data from the router.
    var isPullRefreshing by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 4.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(netCraftColors().headerGradient)
                            )
                            .statusBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.15f),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable(role = androidx.compose.ui.semantics.Role.Button) { onBack() }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "الرجوع للرئيسية",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "كروت الشبكة والواجهات",
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "مراقبة مستمرة لمنافذ الراوتر والسرعات",
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(Radii.sm),
                                color = Color.White.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = "المنافذ: ${interfaces.size}",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFEF08A),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = Spacing.xs)
                                )
                            }
                        }
                    }
                }
            }
        ) { padding ->
            RefreshableListContainer(
                isRefreshing = isPullRefreshing,
                onRefresh = {
                    if (!isPullRefreshing) {
                        isPullRefreshing = true
                        viewModel.refreshAllData { isPullRefreshing = false }
                    }
                },
                modifier = Modifier
                    .fillMaxSize(),
            ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = Spacing.xl),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // System control panel
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = netCraftColors().errorContainer
                            ),
                            border = CardDefaults.outlinedCardBorder(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Warning,
                                        contentDescription = "تحذير",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                    Text(
                                        text = "التحكم بالنظام والصيانة",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                                
                                Text(
                                    text = "إعادة التشغيل ستقطع اتصال جميع العملاء حتى يكتمل إقلاع الراوتر؛ المدة تعتمد على الجهاز ولا يتحقق التطبيق من عودته.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f),
                                    modifier = Modifier.padding(top = Spacing.sm, bottom = Spacing.lg)
                                )

                                Button(
                                    onClick = { showRebootConfirm = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = netCraftColors().errorSolid,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(Radii.sm),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Filled.PowerSettingsNew, null)
                                    Spacer(modifier = Modifier.width(Spacing.sm))
                                    Text(
                                        text = "إعادة تشغيل جهاز المايكروتيك (Reboot)",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // Interfaces title
                    item {
                        Text(
                            text = "منافذ وواجهات الراوتر المتاحة",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = Spacing.sm)
                        )
                    }

                    if (interfaces.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = Spacing.md)
                            ) {
                                Text(
                                    text = if (isConnected) "لا واجهات ظاهرة بعد؛ اسحب للتحديث أو تحقق من صلاحيات حساب API" else "غير متصل بالراوتر؛ اتصل أولاً لعرض الواجهات",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(Spacing.xl),
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(interfaces) { info ->
                            InterfaceItemCard(info)
                        }
                    }

                    item { Spacer(modifier = Modifier.height(100.dp)) }
                }
            }

            // Reboot system double check confirm dialog
            if (showRebootConfirm) {
                AlertDialog(
                    onDismissRequest = { showRebootConfirm = false },
                    title = {
                        Text(
                            text = "تأكيد إعادة تشغيل الراوتر",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                    },
                    text = {
                        Text(
                            text = "هل أنت متأكد تماماً من إرسال أمر إعادة التشغيل؟ سيتم خروجك من لوحة التحكم وفصل الاتصال بالجهاز.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showRebootConfirm = false
                                runningCommand = true
                                viewModel.rebootSystem(
                                    onSuccess = { msg ->
                                        runningCommand = false
                                        successMessage = msg
                                    },
                                    onError = { err ->
                                        runningCommand = false
                                        AppFeedback.error(err)
                                    }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = netCraftColors().errorSolid, contentColor = Color.White)
                        ) {
                            Text("نعم، أرسل الأمر", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showRebootConfirm = false }) {
                            Text("إلغاء", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                )
            }

            // Reboot success overlay block
            successMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.8f))
                        .padding(Spacing.xl),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(Spacing.xxl),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(Spacing.lg)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "نجاح",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(64.dp)
                            )
                            Text(
                                text = "أُرسل أمر إعادة التشغيل",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.displaySmall,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(Spacing.sm))
                            Button(
                                onClick = {
                                    successMessage = null
                                    onRouterDisconnected() // Force welcome screen redirections
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("العودة لشاشة الدخول الرئيسية", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                            }
                        }
                    }
                }
            }

            // Small reboot command execution waiting overlay
            if (runningCommand) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            } // RefreshableListContainer
        }
    }
}

@Composable
fun InterfaceItemCard(info: InterfaceStats) {
    Card(
        shape = RoundedCornerShape(Radii.md),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(Spacing.lg)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Glowing status circle indicator
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(
                                color = when { info.disabled -> netCraftColors().error; info.running -> Brand.success; else -> netCraftColors().warning },
                                shape = CircleShape
                            )
                    )
                    
                    Text(
                        text = info.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Type label chip
                Text(
                    text = info.type + " • " + when {
                        info.disabled -> "معطّل"
                        info.running -> "متصل"
                        else -> "مفعّل بلا رابط"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            RoundedCornerShape(Radii.xs)
                        )
                        .padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Speed gauge rates live representation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Download Rx Speed Box
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                    ),
                    shape = RoundedCornerShape(Radii.sm)
                ) {
                    Column(
                        modifier = Modifier.padding(Spacing.md)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            Icon(
                                imageVector = Icons.Filled.ArrowDownward,
                                contentDescription = "تنزيل",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "سرعة الاستلام (Rx Download)",
                                style = MaterialTheme.typography.labelSmall,
                                color = netCraftColors().textMuted
                            )
                        }
                        
                        Text(
                            text = if (info.rxSpeedKbps > 1000) {
                                String.format(Locale.US, "%.2f Mbps", info.rxSpeedKbps / 1024)
                            } else {
                                String.format(Locale.US, "%.0f Kbps", info.rxSpeedKbps)
                            },
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.padding(top = Spacing.xs)
                        )
                    }
                }

                // Upload Tx Speed Box
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                    ),
                    shape = RoundedCornerShape(Radii.sm)
                ) {
                    Column(
                        modifier = Modifier.padding(Spacing.md)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            Icon(
                                imageVector = Icons.Filled.ArrowUpward,
                                contentDescription = "رفع",
                                tint = netCraftColors().warning,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "سرعة الارسال (Tx Upload)",
                                style = MaterialTheme.typography.labelSmall,
                                color = netCraftColors().textMuted
                            )
                        }
                        
                        Text(
                            text = if (info.txSpeedKbps > 1000) {
                                String.format(Locale.US, "%.2f Mbps", info.txSpeedKbps / 1024)
                            } else {
                                String.format(Locale.US, "%.0f Kbps", info.txSpeedKbps)
                            },
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge,
                            color = netCraftColors().warning,
                            modifier = Modifier.padding(top = Spacing.xs)
                        )
                    }
                }
            }
        }
    }
}
