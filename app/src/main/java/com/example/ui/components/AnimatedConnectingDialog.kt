package com.example.ui.components
import com.example.ui.theme.Spacing

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.Brand
import com.example.ui.theme.netCraftColors

@Composable
fun AnimatedConnectingDialog(
    routerName: String,
    host: String,
    onCancel: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "connecting_anim")

    // Rotation animation for outer rings
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_rotate"
    )

    // Pulsing scale for signal waves
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .wrapContentHeight()
                .shadow(24.dp, RoundedCornerShape(26.dp)),
            shape = RoundedCornerShape(26.dp),
            color = netCraftColors().cardBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.lg)
            ) {
                // Animated Radar Wave / Router Circle
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .padding(Spacing.sm),
                    contentAlignment = Alignment.Center
                ) {
                    // Outer Pulsing Glow
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .scale(pulseScale)
                            .clip(CircleShape)
                            .background(netCraftColors().primary.copy(alpha = 0.12f))
                    )

                    // Rotating Gradient Ring
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .rotate(rotation)
                            .clip(CircleShape)
                            .background(
                                Brush.sweepGradient(
                                    listOf(
                                        Brand.primary,
                                        Brand.accent,
                                        Brand.warning,
                                        Brand.primary
                                    )
                                )
                            )
                    )

                    // Inner White Core with Router Icon
                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 6.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Router,
                                contentDescription = null,
                                tint = netCraftColors().primary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }

                // Title and Status
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    Text(
                        text = "جاري الاتصال بالراوتر...",
                        fontFamily = CairoFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = netCraftColors().textPrimary,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "$routerName ($host)",
                        fontFamily = CairoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = netCraftColors().accent,
                        textAlign = TextAlign.Center
                    )
                }

                // Micro Steps / Progress Description
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = netCraftColors().surfaceMuted,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = Spacing.md, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = netCraftColors().primary,
                            strokeWidth = 2.dp
                        )

                        Text(
                            text = "جاري التحقق من مصادقة البيانات ومسار API المباشر...",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = netCraftColors().textSecondary
                        )
                    }
                }

                // Cancel Button
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, netCraftColors().cardBorder)
                ) {
                    Text(
                        text = "إلغاء المحاولة",
                        fontFamily = CairoFontFamily,
                        fontSize = 13.sp,
                        color = netCraftColors().textMuted
                    )
                }
            }
        }
    }
}
