package com.example.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * ABOTALAL / NetCraft brand palette — single source of truth for app chrome.
 *
 * Identity (2026 refresh): a deep petrol-teal primary with a clear blue
 * accent on a pale teal-neutral ground in light mode, and the same hues
 * lifted for legibility on deep teal-navy surfaces in dark mode. The
 * values are our own; only the general wallet/router-dashboard spirit —
 * a strong coloured header over calm cards — is shared with similar
 * router tools. Every text/background pair used for body text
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
    const val Primary: Long = 0xFF0B5F66
    const val PrimaryDark: Long = 0xFF073F4A
    const val PrimaryContainer: Long = 0xFFD7F0EE
    const val OnPrimaryContainer: Long = 0xFF073F4A
    const val Accent: Long = 0xFF175C9E
    const val AccentContainer: Long = 0xFFDCEEFF
    const val OnAccentContainer: Long = 0xFF123E66

    // Neutrals (light)
    const val Background: Long = 0xFFF2F7F7
    const val Surface: Long = 0xFFFFFFFF
    const val SurfaceSubtle: Long = 0xFFEAF2F1
    const val SurfaceMuted: Long = 0xFFDCE8E7
    const val Border: Long = 0xFFC9DAD8
    const val BorderStrong: Long = 0xFF9FB8B5
    const val TextPrimary: Long = 0xFF102A2E
    const val TextSecondary: Long = 0xFF3F5A5E
    const val TextMuted: Long = 0xFF486468

    // Neutrals (dark)
    const val BackgroundDark: Long = 0xFF07181D
    const val SurfaceDark: Long = 0xFF0E242B
    const val SurfaceDarkAlt: Long = 0xFF17333B
    const val BorderDark: Long = 0xFF2A4A52
    const val TextPrimaryDark: Long = 0xFFF4FAFA
    const val TextSecondaryDark: Long = 0xFFC7DADB
    const val TextMutedDark: Long = 0xFF9FB8BB
    const val PrimaryDarkTheme: Long = 0xFF5EEAD4
    const val AccentDarkTheme: Long = 0xFF7DD3FC

    // Status (light-theme values pass AA on white and on Background)
    const val Success: Long = 0xFF137547
    const val SuccessContainer: Long = 0xFFD9F2E3
    const val OnSuccessContainer: Long = 0xFF0B4D2E
    const val Warning: Long = 0xFF9A5B00
    const val WarningContainer: Long = 0xFFFEF0C7
    const val OnWarningContainer: Long = 0xFF7A4300
    const val Error: Long = 0xFFC62828
    const val ErrorContainer: Long = 0xFFFDE3E3
    const val OnErrorContainer: Long = 0xFF8E1B1B
    const val Info: Long = 0xFF175C9E
    const val InfoContainer: Long = 0xFFDCEEFF
    const val OnInfoContainer: Long = 0xFF123E66

    // Status (dark theme, on SurfaceDark)
    const val SuccessDark: Long = 0xFF4ADE80
    const val WarningDark: Long = 0xFFFBBF24
    const val ErrorDark: Long = 0xFFFCA5A5
    const val InfoDark: Long = 0xFF7DD3FC

    // Status containers (dark theme): deep tint surface, light on-color.
    const val PrimaryContainerDark: Long = 0xFF0B3F45
    const val OnPrimaryContainerDark: Long = 0xFF99F6E4
    const val AccentContainerDark: Long = 0xFF123E66
    // Header gradient stops (white text sits on every stop; AA-locked).
    const val HeaderGradientStart: Long = 0xFF073F4A
    const val HeaderGradientMid: Long = 0xFF0B5F66
    const val HeaderGradientEnd: Long = 0xFF175C9E
    const val HeaderGradientDarkStart: Long = 0xFF042F36
    const val HeaderGradientDarkMid: Long = 0xFF073F4A
    const val HeaderGradientDarkEnd: Long = 0xFF0B4F6C
    const val OnPrimary: Long = 0xFFFFFFFF
    const val Outline: Long = 0xFF6E8B8E
    const val OutlineDark: Long = 0xFF7FA3A8
    const val OnAccentContainerDark: Long = 0xFFBAE6FD
    const val SuccessContainerDark: Long = 0xFF0B3D28
    const val OnSuccessContainerDark: Long = 0xFF86EFAC
    const val WarningContainerDark: Long = 0xFF4A2E05
    const val OnWarningContainerDark: Long = 0xFFFCD34D
    const val ErrorContainerDark: Long = 0xFF4A1515
    const val OnErrorContainerDark: Long = 0xFFFCA5A5
    const val InfoContainerDark: Long = 0xFF12324F
    const val OnInfoContainerDark: Long = 0xFFBAE6FD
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
    val headerGradient = listOf(
        Color(BrandPalette.HeaderGradientStart),
        Color(BrandPalette.HeaderGradientMid),
        Color(BrandPalette.HeaderGradientEnd),
    )

    /** Header / hero gradient, dark theme. */
    val headerGradientDark = listOf(
        Color(BrandPalette.HeaderGradientDarkStart),
        Color(BrandPalette.HeaderGradientDarkMid),
        Color(BrandPalette.HeaderGradientDarkEnd),
    )
}
