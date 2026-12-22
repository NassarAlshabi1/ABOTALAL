package com.example.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * ABOTALAL / NetCraft brand palette — single source of truth for app chrome.
 *
 * Identity (2026 restructure): deep indigo primary with a dark-cyan accent
 * on a cool neutral ground. Every text/background pair used for body text
 * meets WCAG AA (>= 4.5:1); the ratios are locked by ThemeContrastTest.
 *
 * Card print templates deliberately do NOT read these tokens: a printed
 * voucher keeps the design its owner chose, independent of the app theme.
 *
 * Raw ARGB values live in [BrandPalette] so contrast can be unit-tested
 * without Compose; [Brand] exposes them as [Color] for the UI.
 */
object BrandPalette {
    // Brand
    const val Primary: Long = 0xFF4338CA
    const val PrimaryDark: Long = 0xFF312E81
    const val PrimaryContainer: Long = 0xFFE0E7FF
    const val OnPrimaryContainer: Long = 0xFF312E81
    const val Accent: Long = 0xFF0E7490
    const val AccentContainer: Long = 0xFFCFFAFE
    const val OnAccentContainer: Long = 0xFF164E63

    // Neutrals (light)
    const val Background: Long = 0xFFF6F7FB
    const val Surface: Long = 0xFFFFFFFF
    const val SurfaceSubtle: Long = 0xFFF1F5F9
    const val SurfaceMuted: Long = 0xFFE8EBF3
    const val Border: Long = 0xFFDDE3EE
    const val BorderStrong: Long = 0xFFC3CBDD
    const val TextPrimary: Long = 0xFF0F172A
    const val TextSecondary: Long = 0xFF475569
    const val TextMuted: Long = 0xFF5B6B82

    // Neutrals (dark)
    const val BackgroundDark: Long = 0xFF0B1020
    const val SurfaceDark: Long = 0xFF151B2E
    const val SurfaceDarkAlt: Long = 0xFF1E2440
    const val BorderDark: Long = 0xFF2A3350
    const val TextPrimaryDark: Long = 0xFFF8FAFC
    const val TextSecondaryDark: Long = 0xFFCBD5E1
    const val TextMutedDark: Long = 0xFF94A3B8
    const val PrimaryDarkTheme: Long = 0xFFA5B4FC
    const val AccentDarkTheme: Long = 0xFF67E8F9

    // Status (light-theme values pass AA on white and on Background)
    const val Success: Long = 0xFF047857
    const val SuccessContainer: Long = 0xFFDCFCE7
    const val OnSuccessContainer: Long = 0xFF166534
    const val Warning: Long = 0xFFB45309
    const val WarningContainer: Long = 0xFFFEF3C7
    const val OnWarningContainer: Long = 0xFF92400E
    const val Error: Long = 0xFFDC2626
    const val ErrorContainer: Long = 0xFFFEE2E2
    const val OnErrorContainer: Long = 0xFF991B1B
    const val Info: Long = 0xFF0369A1
    const val InfoContainer: Long = 0xFFE0F2FE
    const val OnInfoContainer: Long = 0xFF075985

    // Status (dark theme, on SurfaceDark)
    const val SuccessDark: Long = 0xFF34D399
    const val WarningDark: Long = 0xFFFBBF24
    const val ErrorDark: Long = 0xFFF87171
    const val InfoDark: Long = 0xFF38BDF8

    // Status containers (dark theme): deep tint surface, light on-color.
    const val PrimaryContainerDark: Long = 0xFF312E81
    const val OnPrimaryContainerDark: Long = 0xFFE0E7FF
    const val AccentContainerDark: Long = 0xFF164E63
    const val OnAccentContainerDark: Long = 0xFFA5F3FC
    const val SuccessContainerDark: Long = 0xFF052E22
    const val OnSuccessContainerDark: Long = 0xFF6EE7B7
    const val WarningContainerDark: Long = 0xFF451A03
    const val OnWarningContainerDark: Long = 0xFFFCD34D
    const val ErrorContainerDark: Long = 0xFF450A0A
    const val OnErrorContainerDark: Long = 0xFFFCA5A5
    const val InfoContainerDark: Long = 0xFF082F49
    const val OnInfoContainerDark: Long = 0xFF7DD3FC
}

/** Compose [Color] view of [BrandPalette] for screens and components. */
object Brand {
    val primary = Color(BrandPalette.Primary)
    val primaryDark = Color(BrandPalette.PrimaryDark)
    val primaryContainer = Color(BrandPalette.PrimaryContainer)
    val onPrimaryContainer = Color(BrandPalette.OnPrimaryContainer)
    val accent = Color(BrandPalette.Accent)
    val accentContainer = Color(BrandPalette.AccentContainer)
    val onAccentContainer = Color(BrandPalette.OnAccentContainer)

    val background = Color(BrandPalette.Background)
    val surface = Color(BrandPalette.Surface)
    val surfaceSubtle = Color(BrandPalette.SurfaceSubtle)
    val surfaceMuted = Color(BrandPalette.SurfaceMuted)
    val border = Color(BrandPalette.Border)
    val borderStrong = Color(BrandPalette.BorderStrong)
    val textPrimary = Color(BrandPalette.TextPrimary)
    val textSecondary = Color(BrandPalette.TextSecondary)
    val textMuted = Color(BrandPalette.TextMuted)

    val success = Color(BrandPalette.Success)
    val successContainer = Color(BrandPalette.SuccessContainer)
    val onSuccessContainer = Color(BrandPalette.OnSuccessContainer)
    val warning = Color(BrandPalette.Warning)
    val warningContainer = Color(BrandPalette.WarningContainer)
    val onWarningContainer = Color(BrandPalette.OnWarningContainer)
    val error = Color(BrandPalette.Error)
    val errorContainer = Color(BrandPalette.ErrorContainer)
    val onErrorContainer = Color(BrandPalette.OnErrorContainer)
    val info = Color(BrandPalette.Info)
    val infoContainer = Color(BrandPalette.InfoContainer)
    val onInfoContainer = Color(BrandPalette.OnInfoContainer)

    /** Header / hero gradient, light theme. */
    val headerGradient = listOf(primaryDark, primary, accent)

    /** Header / hero gradient, dark theme. */
    val headerGradientDark = listOf(Color(0xFF1E1B4B), primaryDark, Color(0xFF155E75))
}
