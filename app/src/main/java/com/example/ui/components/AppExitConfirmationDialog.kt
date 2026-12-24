package com.example.ui.components

import com.example.ui.theme.netCraftColors
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing

import androidx.compose.material.icons.automirrored.filled.ExitToApp

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.Brand

@Composable
fun AppExitConfirmationDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .shadow(elevation = 20.dp, shape = RoundedCornerShape(Radii.xl)),
            shape = RoundedCornerShape(Radii.xl),
            color = netCraftColors().cardBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = Spacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Custom Icon Badge with Warning Indicator
                Box(
                    modifier = Modifier.size(76.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Gradient Background Rounded Box
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF81B8C5),
                                        Color(0xFF5A9CA9)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    // Bottom Right Yellow Warning Mini Badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = (-2).dp, y = (-2).dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(netCraftColors().warningContainer)
                            .border(1.5.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = netCraftColors().onWarningContainer,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.lg))

                // Title
                Text(
                    text = "تأكيد الإغلاق",
                    fontFamily = CairoFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = netCraftColors().textPrimary
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Subtitle
                Text(
                    text = "سيُغلق التطبيق فوراً. إن كانت دفعة كروت جارية فستتوقف وتبقى قابلة للاستئناف من سجلها دون تكرار، وجلسة الراوتر تنقطع بإغلاق التطبيق.",
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp,
                    color = netCraftColors().textMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Box 1: Alert / Question Box
                Surface(
                    shape = RoundedCornerShape(Radii.md),
                    color = netCraftColors().infoContainer,
                    border = androidx.compose.foundation.BorderStroke(1.dp, netCraftColors().onPrimaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = Spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = netCraftColors().onInfoContainer,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "هل تريد إغلاق البرنامج؟",
                            fontFamily = CairoFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = netCraftColors().onInfoContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Box 2: Info Guidance Box
                Surface(
                    shape = RoundedCornerShape(Radii.md),
                    color = netCraftColors().surfaceMuted,
                    border = androidx.compose.foundation.BorderStroke(1.dp, netCraftColors().cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = Spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = netCraftColors().textMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "تأكد من اكتمال عملك الحالي قبل إغلاق التطبيق.",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = netCraftColors().textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.xl))

                // Bottom Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    // Cancel Text Button
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(0.7f)
                    ) {
                        Text(
                            text = "إلغاء",
                            fontFamily = CairoFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = netCraftColors().primary
                        )
                    }

                    // Confirm Exit Button
                    Button(
                        onClick = {
                            onDismiss()
                            (context as? Activity)?.finishAffinity()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Brand.primary, contentColor = Color.White),
                        shape = RoundedCornerShape(Radii.xl),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PowerSettingsNew,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "إغلاق التطبيق",
                                fontFamily = CairoFontFamily,
                                fontSize = 13.sp,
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
