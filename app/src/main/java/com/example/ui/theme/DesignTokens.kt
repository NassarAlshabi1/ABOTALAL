package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Spacing, shape and touch-target tokens for the whole app.
 *
 * Screens use these instead of inventing paddings and corner radii per
 * file, so density and geometry stay consistent in Arabic RTL and LTR.
 * Values follow a 4dp grid; interactive targets never go below 48dp.
 */
object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp

    /** Horizontal screen gutter. */
    val screen = 16.dp

    /** Minimum interactive target (WCAG / Material guidance). */
    val touchTarget = 48.dp
}

/** Corner radii, smallest to largest. */
object Radii {
    val xs = 6.dp
    val sm = 10.dp
    val md = 14.dp
    val lg = 18.dp
    val xl = 24.dp
    val pill = 999.dp
}

/** Material shapes wired into [MyApplicationTheme]. */
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(Radii.xs),
    small = RoundedCornerShape(Radii.sm),
    medium = RoundedCornerShape(Radii.md),
    large = RoundedCornerShape(Radii.lg),
    extraLarge = RoundedCornerShape(Radii.xl),
)

/** Elevation steps; prefer borders over heavy shadows on weak devices. */
object Elevation {
    val none = 0.dp
    val card = 1.dp
    val raised = 3.dp
    val dialog = 6.dp
}
