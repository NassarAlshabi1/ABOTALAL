package com.example.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    secondary = SecondaryDark,
    tertiary = TertiaryDark,
    background = BackgroundDark,
    surface = SurfaceDark,
    onPrimary = OnPrimaryDark,
    onSecondary = OnSecondaryDark,
    onBackground = OnBackgroundDark,
    onSurface = OnSurfaceDark,
    error = Color(BrandPalette.ErrorDark),
    onError = Color(BrandPalette.BackgroundDark),
    errorContainer = Color(BrandPalette.ErrorContainerDark),
    onErrorContainer = Color(BrandPalette.OnErrorContainerDark),
    primaryContainer = Color(BrandPalette.PrimaryContainerDark),
    onPrimaryContainer = Color(BrandPalette.OnPrimaryContainerDark),
    secondaryContainer = Color(BrandPalette.AccentContainerDark),
    onSecondaryContainer = Color(BrandPalette.OnAccentContainerDark),
    tertiaryContainer = Color(BrandPalette.SuccessContainerDark),
    onTertiaryContainer = Color(BrandPalette.OnSuccessContainerDark),
    surfaceVariant = Color(BrandPalette.SurfaceDarkAlt),
    onSurfaceVariant = Color(BrandPalette.TextSecondaryDark),
    outline = Color(BrandPalette.OutlineDark),
    outlineVariant = Color(BrandPalette.BorderDark)
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    secondary = SecondaryLight,
    tertiary = TertiaryLight,
    background = BackgroundLight,
    surface = SurfaceLight,
    onPrimary = OnPrimaryLight,
    onSecondary = OnSecondaryLight,
    onBackground = OnBackgroundLight,
    onSurface = OnSurfaceLight,
    error = ErrorColor,
    onError = Color(BrandPalette.OnPrimary),
    errorContainer = Brand.errorContainer,
    onErrorContainer = Brand.onErrorContainer,
    primaryContainer = Brand.primaryContainer,
    onPrimaryContainer = Brand.onPrimaryContainer,
    secondaryContainer = Brand.accentContainer,
    onSecondaryContainer = Brand.onAccentContainer,
    tertiaryContainer = Brand.successContainer,
    onTertiaryContainer = Brand.onSuccessContainer,
    surfaceVariant = Brand.surfaceSubtle,
    onSurfaceVariant = Brand.textSecondary,
    outline = Color(BrandPalette.Outline),
    outlineVariant = Brand.border
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    // Material You is opt-in: the brand identity (Brand tokens used across
    // screens) must stay consistent instead of following the wallpaper.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // Semantic NetCraft tokens: screens read these instead of hardcoding
    // Color(0xFF...) values and instead of querying viewModel.isDarkMode.
    val semanticColors = if (darkTheme) DarkNetCraftColors else LightNetCraftColors

    CompositionLocalProvider(
        LocalNetCraftColors provides semanticColors,
        LocalIsDarkTheme provides darkTheme,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
