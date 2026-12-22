package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// NetCraft identity (2026 refresh): deep petrol teal + clear blue.
// Values mirror BrandPalette; screens should prefer Brand / NetCraftColors
// tokens over these legacy names, kept for source compatibility.
val PrimaryLight = Color(BrandPalette.Primary)
val PrimaryGradientStart = Color(BrandPalette.PrimaryDark)
val PrimaryGradientEnd = Color(BrandPalette.Accent)
val SecondaryLight = Color(BrandPalette.Accent)
val TertiaryLight = Color(BrandPalette.Success)
val BackgroundLight = Color(BrandPalette.Background)
val SurfaceLight = Color(BrandPalette.Surface)
val OnPrimaryLight = Color(BrandPalette.OnPrimary)
val OnSecondaryLight = Color(BrandPalette.OnPrimary)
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

// Legacy service-tint names kept for source compatibility. They now alias
// the semantic containers, so any consumer follows light/dark branding
// instead of a fixed pastel. Prefer NetCraftColors in new code.
val PastelUserManager = Color(BrandPalette.PrimaryContainer)
val PastelHotspot = Color(BrandPalette.SuccessContainer)
val PastelExpenses = Color(BrandPalette.ErrorContainer)
val PastelCardDesign = Color(BrandPalette.AccentContainer)
val PastelActiveHotspot = Color(BrandPalette.WarningContainer)
val PastelFinancial = Color(BrandPalette.WarningContainer)
val PastelProfile = Color(BrandPalette.InfoContainer)
val PastelBackup = Color(BrandPalette.SurfaceSubtle)
val PastelHistory = Color(BrandPalette.AccentContainer)
val PastelHelp = Color(BrandPalette.SuccessContainer)
val PastelAbout = Color(BrandPalette.SurfaceMuted)
