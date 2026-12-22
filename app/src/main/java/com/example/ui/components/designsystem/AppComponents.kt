package com.example.ui.components.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Brand
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.Elevation
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing
import com.example.ui.theme.netCraftColors

/**
 * Shared design-system components. Screens compose these instead of copying
 * card/header/state markup, so geometry, contrast and touch targets stay
 * identical across the app in light and dark, Arabic RTL and LTR.
 */

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val colors = netCraftColors()
    val shape = RoundedCornerShape(Radii.lg)
    val cardColors = CardDefaults.cardColors(containerColor = colors.cardBg)
    val border = colors.cardBorderStroke ?: BorderStroke(1.dp, colors.cardBorder)
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            colors = cardColors,
            border = border,
            elevation = CardDefaults.cardElevation(defaultElevation = Elevation.card),
        ) { content() }
    } else {
        Card(
            modifier = modifier,
            shape = shape,
            colors = cardColors,
            border = border,
            elevation = CardDefaults.cardElevation(defaultElevation = Elevation.card),
        ) { content() }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    val colors = netCraftColors()
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = CairoFontFamily,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontFamily = CairoFontFamily,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
        }
        trailing?.invoke()
    }
}

/** Pure state resolution for [PrimaryButton]; loading always wins over enabled. */
object PrimaryButtonState {
    fun isEnabled(enabled: Boolean, loading: Boolean): Boolean = enabled && !loading

    /** Reason shown only when disabled for a cause other than loading. */
    fun visibleReason(enabled: Boolean, loading: Boolean, disabledReason: String?): String? =
        if (!enabled && !loading) disabledReason?.takeIf { it.isNotBlank() } else null
}

/**
 * Primary action button. While [loading] the label stays visible beside a
 * spinner (never replaced), and a disabled button can state why through
 * [disabledReason], shown under the button and in its semantics.
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    disabledReason: String? = null,
) {
    val colors = netCraftColors()
    val reason = PrimaryButtonState.visibleReason(enabled, loading, disabledReason)
    Column(modifier = modifier) {
        Button(
            onClick = onClick,
            enabled = PrimaryButtonState.isEnabled(enabled, loading),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Spacing.touchTarget)
                .semantics {
                    contentDescription = when {
                        loading -> "$text، جارٍ التنفيذ"
                        reason != null -> "$text، غير متاح: $reason"
                        else -> text
                    }
                },
            shape = RoundedCornerShape(Radii.md),
            colors = ButtonDefaults.buttonColors(
                containerColor = Brand.primary,
                contentColor = Color.White,
            ),
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color.White,
                    strokeWidth = 2.dp,
                )
                Spacer(modifier = Modifier.width(Spacing.sm))
            }
            Text(
                text = text,
                fontFamily = CairoFontFamily,
                style = MaterialTheme.typography.labelLarge,
            )
        }
        if (reason != null) {
            Text(
                text = reason,
                fontFamily = CairoFontFamily,
                fontSize = 11.sp,
                color = colors.textSecondary,
                modifier = Modifier.padding(top = Spacing.xs),
            )
        }
    }
}

@Composable
fun StatusChip(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(Radii.pill),
        color = containerColor,
    ) {
        Text(
            text = text,
            fontFamily = CairoFontFamily,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs),
        )
    }
}

@Composable
fun LoadingState(modifier: Modifier = Modifier, message: String? = null) {
    val colors = netCraftColors()
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Brand.primary)
            if (message != null) {
                Spacer(modifier = Modifier.height(Spacing.md))
                Text(
                    text = message,
                    fontFamily = CairoFontFamily,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
fun EmptyState(
    message: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = netCraftColors()
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(Spacing.xl),
        ) {
            Text(
                text = message,
                fontFamily = CairoFontFamily,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
            if (actionText != null && onAction != null) {
                Spacer(modifier = Modifier.height(Spacing.lg))
                PrimaryButton(text = actionText, onClick = onAction)
            }
        }
    }
}

@Composable
fun ErrorState(
    message: String,
    modifier: Modifier = Modifier,
    retryText: String? = null,
    onRetry: (() -> Unit)? = null,
) {
    val colors = netCraftColors()
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(Spacing.xl),
        ) {
            Text(
                text = message,
                fontFamily = CairoFontFamily,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.error,
                textAlign = TextAlign.Center,
            )
            if (retryText != null && onRetry != null) {
                Spacer(modifier = Modifier.height(Spacing.lg))
                PrimaryButton(text = retryText, onClick = onRetry)
            }
        }
    }
}
