package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * NetCraft semantic color tokens.
 *
 * Screens must read colors from here (or from MaterialTheme) instead of
 * hardcoding `Color(0xFF...)` values, so the whole app can switch between
 * light and dark and re-brand from a single place.
 *
 * Usage:
 * ```
 * val colors = NetCraftColors.current
 * Box(Modifier.background(colors.screenBg))
 * ```
 */
data class NetCraftColors(
    // Surfaces
    val screenBg: Color,
    val cardBg: Color,
    val cardBgAlt: Color,
    val cardBorder: Color,
    val divider: Color,
    // Text
    val textPrimary: Color,
    val textSecondary: Color,
    val textOnPrimary: Color,
    // Status
    val success: Color,
    val warning: Color,
    val error: Color,
    val info: Color,
    // Warning banner (printing-system strip on the dashboard)
    val warningBanner: Color,
    val warningBannerBorder: BorderStroke?,
    val warningChipBg: Color,
    val warningChipIcon: Color,
    // Subtle inset surface (e.g. list rows nested inside a card)
    val surfaceSubtle: Color,
    // Icon chip translucency applied on tint colors (service cards)
    val iconChipAlpha: Float,
    // Card outline stroke (light cards rely on shadow instead of a border)
    val cardBorderStroke: BorderStroke?,
    // Header gradient (brand identity)
    val headerGradient: List<Color>,
    // Live charts
    val chartLinePrimary: Color,
    val chartLineSecondary: Color,
    val chartGrid: Color,
    val chartLabel: Color,
)

/** Light palette — indigo/cyan identity, see [BrandPalette]. */
val LightNetCraftColors = NetCraftColors(
    screenBg = Brand.background,
    cardBg = Brand.surface,
    cardBgAlt = Brand.surfaceSubtle,
    cardBorder = Brand.border,
    divider = Brand.border,
    textPrimary = Brand.textPrimary,
    textSecondary = Brand.textSecondary,
    textOnPrimary = Color(0xFFFFFFFF),
    success = Brand.success,
    warning = Brand.warning,
    error = Brand.error,
    info = Brand.info,
    warningBanner = Brand.warningContainer,
    warningBannerBorder = null,
    warningChipBg = Color(0xFFFDE68A),
    warningChipIcon = Brand.onWarningContainer,
    surfaceSubtle = Brand.surfaceSubtle,
    iconChipAlpha = 0.15f,
    cardBorderStroke = null,
    headerGradient = Brand.headerGradient,
    chartLinePrimary = Brand.primary,
    chartLineSecondary = Brand.accent,
    chartGrid = Brand.border,
    chartLabel = Brand.textMuted,
)

/** Dark palette — indigo/cyan identity, see [BrandPalette]. */
val DarkNetCraftColors = NetCraftColors(
    screenBg = Color(BrandPalette.BackgroundDark),
    cardBg = Color(BrandPalette.SurfaceDark),
    cardBgAlt = Color(BrandPalette.SurfaceDarkAlt),
    cardBorder = Color(BrandPalette.BorderDark),
    divider = Color(BrandPalette.BorderDark),
    textPrimary = Color(BrandPalette.TextPrimaryDark),
    textSecondary = Color(BrandPalette.TextSecondaryDark),
    textOnPrimary = Color(0xFFFFFFFF),
    success = Color(BrandPalette.SuccessDark),
    warning = Color(BrandPalette.WarningDark),
    error = Color(BrandPalette.ErrorDark),
    info = Color(BrandPalette.InfoDark),
    warningBanner = Color(BrandPalette.SurfaceDarkAlt),
    warningBannerBorder = BorderStroke(1.dp, Brand.warning.copy(alpha = 0.5f)),
    warningChipBg = Brand.warning.copy(alpha = 0.25f),
    warningChipIcon = Color(BrandPalette.WarningDark),
    surfaceSubtle = Color(BrandPalette.BackgroundDark),
    iconChipAlpha = 0.22f,
    cardBorderStroke = BorderStroke(1.dp, Color(BrandPalette.BorderDark)),
    headerGradient = Brand.headerGradientDark,
    chartLinePrimary = Color(BrandPalette.PrimaryDarkTheme),
    chartLineSecondary = Color(BrandPalette.AccentDarkTheme),
    chartGrid = Color(BrandPalette.BorderDark),
    chartLabel = Color(BrandPalette.TextMutedDark),
)

val LocalNetCraftColors = staticCompositionLocalOf { LightNetCraftColors }

/** Whether the current [MyApplicationTheme] is the dark variant. */
val LocalIsDarkTheme = staticCompositionLocalOf { false }

/** Accessor so screens can simply write `NetCraftColors.current`. */
object NetCraftColorsAccessor {
    val current: NetCraftColors
        @Composable get() = LocalNetCraftColors.current

    val isDark: Boolean
        @Composable get() = LocalIsDarkTheme.current
}

@Composable
fun netCraftColors(): NetCraftColors = LocalNetCraftColors.current
