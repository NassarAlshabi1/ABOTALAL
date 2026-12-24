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
    val textMuted: Color,
    // Brand foreground (text/icon) vs solid fill (white text sits on it in
    // both themes, so the solid value does not lighten in dark mode)
    val primary: Color,
    val primarySolid: Color,
    val accent: Color,
    // Solid fills that carry white text in BOTH themes (the foreground
    // accent/success lighten in dark mode and would fail under white).
    val accentSolid: Color,
    val successSolid: Color,
    val errorSolid: Color,
    val warningSolid: Color,
    val errorSolid: Color,
    val surfaceMuted: Color,
    val borderStrong: Color,
    // Status containers with their on-colors
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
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

/** Light palette — petrol-teal/blue identity, see [BrandPalette]. */
val LightNetCraftColors = NetCraftColors(
    screenBg = Brand.background,
    cardBg = Brand.surface,
    cardBgAlt = Brand.surfaceSubtle,
    cardBorder = Brand.border,
    divider = Brand.border,
    textPrimary = Brand.textPrimary,
    textSecondary = Brand.textSecondary,
    textOnPrimary = Color(BrandPalette.OnPrimary),
    textMuted = Brand.textMuted,
    primary = Brand.primary,
    primarySolid = Brand.primary,
    accent = Brand.accent,
    accentSolid = Brand.accent,
    successSolid = Brand.success,
    errorSolid = Brand.error,
    warningSolid = Brand.warning,
    errorSolid = Brand.error,
    surfaceMuted = Brand.surfaceMuted,
    borderStrong = Brand.borderStrong,
    primaryContainer = Brand.primaryContainer,
    onPrimaryContainer = Brand.onPrimaryContainer,
    accentContainer = Brand.accentContainer,
    onAccentContainer = Brand.onAccentContainer,
    successContainer = Brand.successContainer,
    onSuccessContainer = Brand.onSuccessContainer,
    warningContainer = Brand.warningContainer,
    onWarningContainer = Brand.onWarningContainer,
    errorContainer = Brand.errorContainer,
    onErrorContainer = Brand.onErrorContainer,
    infoContainer = Brand.infoContainer,
    onInfoContainer = Brand.onInfoContainer,
    success = Brand.success,
    warning = Brand.warning,
    error = Brand.error,
    info = Brand.info,
    warningBanner = Brand.warningContainer,
    warningBannerBorder = null,
    warningChipBg = Brand.warningContainer,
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

/** Dark palette — petrol-teal/blue identity, see [BrandPalette]. */
val DarkNetCraftColors = NetCraftColors(
    screenBg = Color(BrandPalette.BackgroundDark),
    cardBg = Color(BrandPalette.SurfaceDark),
    cardBgAlt = Color(BrandPalette.SurfaceDarkAlt),
    cardBorder = Color(BrandPalette.BorderDark),
    divider = Color(BrandPalette.BorderDark),
    textPrimary = Color(BrandPalette.TextPrimaryDark),
    textSecondary = Color(BrandPalette.TextSecondaryDark),
    textOnPrimary = Color(BrandPalette.OnPrimary),
    textMuted = Color(BrandPalette.TextMutedDark),
    primary = Color(BrandPalette.PrimaryDarkTheme),
    primarySolid = Brand.primary,
    accent = Color(BrandPalette.AccentDarkTheme),
    accentSolid = Brand.accent,
    successSolid = Brand.success,
    errorSolid = Brand.error,
    warningSolid = Brand.warning,
    errorSolid = Brand.error,
    surfaceMuted = Color(BrandPalette.SurfaceDarkAlt),
    borderStrong = Color(BrandPalette.BorderDark),
    primaryContainer = Color(BrandPalette.PrimaryContainerDark),
    onPrimaryContainer = Color(BrandPalette.OnPrimaryContainerDark),
    accentContainer = Color(BrandPalette.AccentContainerDark),
    onAccentContainer = Color(BrandPalette.OnAccentContainerDark),
    successContainer = Color(BrandPalette.SuccessContainerDark),
    onSuccessContainer = Color(BrandPalette.OnSuccessContainerDark),
    warningContainer = Color(BrandPalette.WarningContainerDark),
    onWarningContainer = Color(BrandPalette.OnWarningContainerDark),
    errorContainer = Color(BrandPalette.ErrorContainerDark),
    onErrorContainer = Color(BrandPalette.OnErrorContainerDark),
    infoContainer = Color(BrandPalette.InfoContainerDark),
    onInfoContainer = Color(BrandPalette.OnInfoContainerDark),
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
