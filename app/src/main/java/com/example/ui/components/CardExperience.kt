package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing
import com.example.ui.theme.netCraftColors

/**
 * Unified card-experience building blocks (independent re-implementation;
 * style-inspired only — no third-party assets, logos, or texts).
 *
 * One visual language for every card flow — generate (User Manager and
 * hotspot voucher), manage, import, preview, and the local distributor
 * ledger: numbered steps, section cards, a live preview card, and summary
 * strips. Everything reads [netCraftColors] so light/dark stay consistent,
 * and credential values are always laid out LTR inside the Arabic RTL UI so
 * usernames/passwords never render bidi-scrambled.
 */

/** Numbered step header: circled number + title + optional hint. */
@Composable
fun CardStepHeader(
    step: Int,
    title: String,
    hint: String? = null,
    modifier: Modifier = Modifier,
) {
    val colors = netCraftColors()
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = step.toString(),
                // onPrimary, not a fixed white: in the dark theme primary is
                // light lavender, where white text is ~2:1 contrast.
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = colors.textPrimary,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            if (!hint.isNullOrBlank()) {
                Text(
                    text = hint,
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

/** Section card wrapping one step's controls. */
@Composable
fun CardSection(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = netCraftColors()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radii.lg))
            .background(colors.cardBg)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(Radii.lg))
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) { content() }
}

/**
 * Live preview of how a card will look. [previewOnly] must stay true for
 * anything not yet created on the router: the strip says so explicitly so a
 * screenshot of the preview can never be sold or used as a real card.
 */
@Composable
fun LiveCardPreview(
    username: String,
    password: String,
    profile: String,
    previewOnly: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val colors = netCraftColors()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radii.lg))
            .background(colors.cardBgAlt)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(Radii.lg))
            .padding(Spacing.lg)
            .semantics {
                contentDescription =
                    if (previewOnly) "معاينة فقط، ليست كرتاً حقيقياً" else "كرت حقيقي"
            },
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        if (previewOnly) {
            Text(
                text = "معاينة فقط — ليست كرتاً حقيقياً ولا تُطبع قبل الإنشاء على الراوتر",
                color = colors.warning,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        if (profile.isNotBlank()) {
            Text(
                text = profile,
                color = colors.textSecondary,
                style = MaterialTheme.typography.labelLarge,
            )
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(
                    text = username.ifBlank { "—" },
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = password.ifBlank { "بدون كلمة مرور" },
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FontFamily.Monospace,
                )
            }
        }
    }
}

/** One label/value pair for [CardSummaryStrip]. */
data class CardSummaryItem(val label: String, val value: String)

/** Compact totals strip (counts, amounts) shared by manage/ledger screens. */
@Composable
fun CardSummaryStrip(
    items: List<CardSummaryItem>,
    modifier: Modifier = Modifier,
) {
    val colors = netCraftColors()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radii.md))
            .background(colors.surfaceSubtle)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(Radii.md))
            .padding(horizontal = Spacing.md, vertical = Spacing.sm),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        items.forEach { item ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = item.value,
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = item.label,
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

/** Inline warning banner for weak credentials / destructive bulk actions. */
@Composable
fun CardWarningBanner(text: String, modifier: Modifier = Modifier) {
    val colors = netCraftColors()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radii.md))
            .background(colors.warningBanner)
            .then(
                colors.warningBannerBorder?.let {
                    Modifier.border(it, RoundedCornerShape(Radii.md))
                } ?: Modifier
            )
            .padding(Spacing.md),
    ) {
        Text(
            text = text,
            color = colors.textPrimary,
            style = MaterialTheme.typography.bodySmall,
        )
    }
    Spacer(Modifier.height(Spacing.xs))
}
