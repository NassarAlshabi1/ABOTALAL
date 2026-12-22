package com.example

import com.example.ui.theme.BrandPalette
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

/**
 * Locks the brand identity to WCAG AA contrast for text pairs, so a future
 * palette tweak cannot silently make Arabic body text unreadable.
 */
class ThemeContrastTest {

    private fun luminance(argb: Long): Double {
        fun channel(shift: Int): Double {
            val c = ((argb shr shift) and 0xFF) / 255.0
            return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
    }

    private fun ratio(fg: Long, bg: Long): Double {
        val a = luminance(fg)
        val b = luminance(bg)
        return (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
    }

    @Test
    fun `light text pairs meet WCAG AA`() {
        val white = 0xFFFFFFFFL
        val pairs = listOf(
            white to BrandPalette.Primary,
            white to BrandPalette.Accent,
            white to BrandPalette.Success,
            white to BrandPalette.Error,
            BrandPalette.TextPrimary to BrandPalette.Background,
            BrandPalette.TextSecondary to BrandPalette.Surface,
            BrandPalette.TextMuted to BrandPalette.Surface,
            BrandPalette.TextMuted to BrandPalette.Background,
            BrandPalette.TextMuted to BrandPalette.SurfaceSubtle,
            BrandPalette.TextMuted to BrandPalette.SurfaceMuted,
            BrandPalette.Primary to BrandPalette.Background,
            BrandPalette.OnPrimaryContainer to BrandPalette.PrimaryContainer,
            BrandPalette.OnSuccessContainer to BrandPalette.SuccessContainer,
            BrandPalette.OnWarningContainer to BrandPalette.WarningContainer,
            BrandPalette.OnErrorContainer to BrandPalette.ErrorContainer,
            BrandPalette.OnInfoContainer to BrandPalette.InfoContainer,
            // Petrol-teal/blue refresh: every semantic foreground that can
            // carry text on the app ground, card, or its own container.
            BrandPalette.Primary to BrandPalette.Surface,
            BrandPalette.Accent to BrandPalette.Background,
            BrandPalette.Accent to BrandPalette.Surface,
            BrandPalette.Success to BrandPalette.Surface,
            BrandPalette.Warning to BrandPalette.Surface,
            BrandPalette.Error to BrandPalette.Surface,
            BrandPalette.Info to BrandPalette.Surface,
            BrandPalette.OnAccentContainer to BrandPalette.AccentContainer,
            BrandPalette.TextSecondary to BrandPalette.Background,
            BrandPalette.TextPrimary to BrandPalette.Surface,
            // White wallet-header text on every gradient stop.
            white to BrandPalette.HeaderGradientStart,
            white to BrandPalette.HeaderGradientMid,
            white to BrandPalette.HeaderGradientEnd,
        )
        for ((fg, bg) in pairs) {
            assertTrue("contrast ${ratio(fg, bg)} for $fg on $bg", ratio(fg, bg) >= 4.5)
        }
    }

    @Test
    fun `dark text pairs meet WCAG AA`() {
        val pairs = listOf(
            BrandPalette.TextPrimaryDark to BrandPalette.BackgroundDark,
            BrandPalette.TextPrimaryDark to BrandPalette.SurfaceDark,
            BrandPalette.TextSecondaryDark to BrandPalette.SurfaceDark,
            BrandPalette.TextMutedDark to BrandPalette.SurfaceDark,
            BrandPalette.PrimaryDarkTheme to BrandPalette.BackgroundDark,
            BrandPalette.ErrorDark to BrandPalette.SurfaceDark,
            BrandPalette.SuccessDark to BrandPalette.SurfaceDark,
            BrandPalette.WarningDark to BrandPalette.SurfaceDark,
            BrandPalette.InfoDark to BrandPalette.SurfaceDark,
            BrandPalette.BackgroundDark to BrandPalette.PrimaryDarkTheme,
            BrandPalette.TextMutedDark to BrandPalette.BackgroundDark,
            BrandPalette.TextMutedDark to BrandPalette.SurfaceDarkAlt,
            BrandPalette.AccentDarkTheme to BrandPalette.SurfaceDark,
            BrandPalette.OnPrimaryContainerDark to BrandPalette.PrimaryContainerDark,
            BrandPalette.OnAccentContainerDark to BrandPalette.AccentContainerDark,
            BrandPalette.OnSuccessContainerDark to BrandPalette.SuccessContainerDark,
            BrandPalette.OnWarningContainerDark to BrandPalette.WarningContainerDark,
            BrandPalette.OnErrorContainerDark to BrandPalette.ErrorContainerDark,
            BrandPalette.OnInfoContainerDark to BrandPalette.InfoContainerDark,
            // Solid fills keep white text in both themes.
            0xFFFFFFFFL to BrandPalette.Primary,
            0xFFFFFFFFL to BrandPalette.Warning,
            0xFFFFFFFFL to BrandPalette.Error,
            // Dark semantic foregrounds and Material on-colors.
            BrandPalette.PrimaryDarkTheme to BrandPalette.SurfaceDark,
            BrandPalette.AccentDarkTheme to BrandPalette.BackgroundDark,
            BrandPalette.TextSecondaryDark to BrandPalette.BackgroundDark,
            BrandPalette.TextSecondaryDark to BrandPalette.SurfaceDarkAlt,
            BrandPalette.BackgroundDark to BrandPalette.AccentDarkTheme,
            BrandPalette.BackgroundDark to BrandPalette.ErrorDark,
            0xFFFFFFFFL to BrandPalette.HeaderGradientDarkStart,
            0xFFFFFFFFL to BrandPalette.HeaderGradientDarkMid,
            0xFFFFFFFFL to BrandPalette.HeaderGradientDarkEnd,
        )
        for ((fg, bg) in pairs) {
            assertTrue("contrast ${ratio(fg, bg)} for $fg on $bg", ratio(fg, bg) >= 4.5)
        }
    }

    @Test
    fun `step number and voucher step headings meet WCAG AA in both themes`() {
        // CardStepHeader circle: primary background, onPrimary number.
        // Light: white on Primary; dark: BackgroundDark on PrimaryDarkTheme
        // (the old fixed white on dark lavender was ~1.99:1).
        // VoucherPrinter step headings: onSurface text on surface/background
        // (the old fixed 0xFF001E2F vanished on dark surfaces).
        val white = 0xFFFFFFFFL
        val pairs = listOf(
            white to BrandPalette.Primary,
            BrandPalette.BackgroundDark to BrandPalette.PrimaryDarkTheme,
            BrandPalette.TextPrimary to BrandPalette.Surface,
            BrandPalette.TextPrimary to BrandPalette.Background,
            BrandPalette.TextPrimaryDark to BrandPalette.SurfaceDark,
            BrandPalette.TextPrimaryDark to BrandPalette.BackgroundDark,
        )
        for ((fg, bg) in pairs) {
            assertTrue("contrast ${ratio(fg, bg)} for $fg on $bg", ratio(fg, bg) >= 4.5)
        }
        // Lock the regression itself: white on the dark primary must stay
        // known-bad, so nobody "simplifies" the step number back to white.
        assertTrue(ratio(white, BrandPalette.PrimaryDarkTheme) < 4.5)
    }
}
