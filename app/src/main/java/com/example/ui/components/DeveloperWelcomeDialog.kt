package com.example.ui.components

import com.example.ui.theme.netCraftColors
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing

import androidx.compose.material.icons.automirrored.filled.Chat

import androidx.core.net.toUri
import androidx.core.content.edit

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.Brand

@Composable
fun DeveloperWelcomeDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sharedPrefs = remember { context.getSharedPreferences("netcraft_prefs", Context.MODE_PRIVATE) }
    var dontShowAgain by remember { mutableStateOf(false) }

    fun dialNumber(number: String) {
        try {
            val intent = Intent(Intent.ACTION_DIAL, ("tel:$number").toUri())
            context.startActivity(intent)
        } catch (e: Exception) {
            AppFeedback.error("تعذر فتح لوحة الاتصال: $number")
        }
    }

    fun openWhatsApp(number: String) {
        try {
            val cleanNumber = if (number.startsWith("7")) "967$number" else number
            val intent = Intent(Intent.ACTION_VIEW, ("https://wa.me/$cleanNumber").toUri())
            context.startActivity(intent)
        } catch (e: Exception) {
            AppFeedback.error("تعذر فتح واتساب: $number")
        }
    }

    Dialog(
        onDismissRequest = {
            if (dontShowAgain) {
                sharedPrefs.edit { putBoolean("dont_show_developer_welcome", true) }
            }
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
      // The dialog window must follow the app's forced Arabic RTL, not the
      // system locale direction.
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .shadow(24.dp, RoundedCornerShape(26.dp)),
            shape = RoundedCornerShape(26.dp),
            color = netCraftColors().cardBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Banner with Luxury Gradient & App Identity
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Brand.primaryDark,
                                    Brand.primary,
                                    Brand.accent
                                )
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 22.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        // App Badge Icon
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f),
                            border = BorderStroke(2.dp, Brand.warning),
                            modifier = Modifier.size(60.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Router,
                                    contentDescription = "NetCraft",
                                    tint = Color(0xFFFDE047),
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }

                        // App Title
                        Text(
                            text = "NetCraft",
                            fontFamily = CairoFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )

                        // Subtitle
                        Text(
                            text = "النظام الذكي المتكامل لإدارة وطباعة شبكات ميكروتك",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )

                        // Version Pill
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Brand.warning.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, Brand.warning)
                        ) {
                            Text(
                                text = "الإصدار: v${BuildConfig.VERSION_NAME} (قيد التطوير والتحديث المستمر)",
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFEF08A),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Body Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(Spacing.lg)
                ) {
                    // Developer Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = netCraftColors().successContainer,
                        border = BorderStroke(1.dp, netCraftColors().success),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Engineering,
                                    contentDescription = null,
                                    tint = netCraftColors().onSuccessContainer,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "حقوق البرمجة والتطوير:",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = netCraftColors().onSuccessContainer
                                )
                            }

                            Text(
                                text = "شركة الهيثم للبرمجيات",
                                fontFamily = CairoFontFamily,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = netCraftColors().textPrimary
                            )

                            HorizontalDivider(color = netCraftColors().divider, thickness = 1.dp)

                            Text(
                                text = "للتواصل المباشر والدعم الفني وطلب الأنظمة:",
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                color = netCraftColors().textSecondary
                            )

                            // Contact Row 1: 773114243
                            ContactRow(
                                number = "773114243",
                                onCall = { dialNumber("773114243") },
                                onWhatsApp = { openWhatsApp("773114243") }
                            )

                            // Contact Row 2: 734587456
                            ContactRow(
                                number = "734587456",
                                onCall = { dialNumber("734587456") },
                                onWhatsApp = { openWhatsApp("734587456") }
                            )
                        }
                    }

                    // Gratitude & Dedication Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = netCraftColors().infoContainer,
                        border = BorderStroke(1.dp, netCraftColors().info),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VolunteerActivism,
                                    contentDescription = null,
                                    tint = netCraftColors().onInfoContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "شكر وتقدير وعرفان:",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = netCraftColors().onInfoContainer
                                )
                            }

                            Text(
                                text = "الشكر والتقدير لمن قام بالدعم والمساندة وتوفير بيئة ومتطلبات العمل.. ولا أنسى والداي وإخواني هم سبب نجاحي بعد الله عزوجل.",
                                fontFamily = CairoFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = netCraftColors().textPrimary,
                                lineHeight = 21.sp
                            )
                        }
                    }

                    // Checkbox: عدم العرض مرة أخرى
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Radii.sm))
                            .clickable { dontShowAgain = !dontShowAgain }
                            .padding(vertical = Spacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        Checkbox(
                            checked = dontShowAgain,
                            onCheckedChange = { dontShowAgain = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Brand.primary,
                                uncheckedColor = netCraftColors().textMuted
                            )
                        )
                        Text(
                            text = "عدم إظهار هذه النافذة تلقائياً مرة أخرى",
                            fontFamily = CairoFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = netCraftColors().textSecondary
                        )
                    }

                    // Close Button
                    Button(
                        onClick = {
                            if (dontShowAgain) {
                                sharedPrefs.edit { putBoolean("dont_show_developer_welcome", true) }
                            }
                            onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(Radii.md),
                        colors = ButtonDefaults.buttonColors(containerColor = Brand.primary, contentColor = Color.White)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "إغلاق ومتابعة إلى البرنامج",
                                fontFamily = CairoFontFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
      }
    }
}

@Composable
private fun ContactRow(
    number: String,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = netCraftColors().cardBg,
        border = BorderStroke(1.dp, netCraftColors().cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = number,
                fontFamily = CairoFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = netCraftColors().textPrimary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                // Call button
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF22C55E),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onCall() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Phone,
                            contentDescription = "اتصال",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "اتصال",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                // WhatsApp button
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = netCraftColors().success,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onWhatsApp() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = "واتساب",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "واتساب",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
