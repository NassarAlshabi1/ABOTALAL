package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// NetCraft identity (2026 restructure): deep indigo + dark cyan.
// Values mirror BrandPalette; screens should prefer Brand / NetCraftColors
// tokens over these legacy names, kept for source compatibility.
val PrimaryLight = Color(BrandPalette.Primary)
val PrimaryGradientStart = Color(BrandPalette.PrimaryDark)
val PrimaryGradientEnd = Color(BrandPalette.Accent)
val SecondaryLight = Color(BrandPalette.Accent)
val TertiaryLight = Color(BrandPalette.Success)
val BackgroundLight = Color(BrandPalette.Background)
val SurfaceLight = Color(BrandPalette.Surface)
val OnPrimaryLight = Color(0xFFFFFFFF)
val OnSecondaryLight = Color(0xFFFFFFFF)
val OnBackgroundLight = Color(BrandPalette.TextPrimary)
val OnSurfaceLight = Color(BrandPalette.TextPrimary)

// Dark Colors
val PrimaryDark = Color(BrandPalette.PrimaryDarkTheme)
val SecondaryDark = Color(BrandPalette.AccentDarkTheme)
val TertiaryDark = Color(BrandPalette.SuccessDark)
val BackgroundDark = Color(BrandPalette.BackgroundDark)
val SurfaceDark = Color(BrandPalette.SurfaceDark)
val OnPrimaryDark = Color(BrandPalette.BackgroundDark)
val OnSecondaryDark = Color(BrandPalette.BackgroundDark)
val OnBackgroundDark = Color(BrandPalette.TextPrimaryDark)
val OnSurfaceDark = Color(BrandPalette.TextPrimaryDark)

// Accent and Alerts
val ActiveColor = Color(BrandPalette.Success)
val WarningColor = Color(BrandPalette.Warning)
val ErrorColor = Color(BrandPalette.Error)
val StatCardGradientStart = Color(BrandPalette.Primary)
val StatCardGradientEnd = Color(BrandPalette.Accent)
val BannerGold = Color(BrandPalette.Warning)

// Pastel service tints, harmonised with the indigo/cyan identity.
// These are decorative icon-chip backgrounds only, never text colors.
val PastelUserManager = Color(0xFFE0E7FF)
val PastelHotspot = Color(0xFFDCFCE7)
val PastelExpenses = Color(0xFFFEE2E2)
val PastelCardDesign = Color(0xFFF3E8FF)
val PastelActiveHotspot = Color(0xFFFEF3C7)
val PastelFinancial = Color(0xFFFEF9C3)
val PastelProfile = Color(0xFFE0F2FE)
val PastelBackup = Color(0xFFF1F5F9)
val PastelHistory = Color(0xFFCFFAFE)
val PastelHelp = Color(0xFFECFCCB)
val PastelAbout = Color(0xFFE8EBF3)
