package com.example

import androidx.compose.ui.unit.dp
import com.example.ui.theme.Elevation
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Locks token values so the dp-to-token migration stays visually identical. */
class DesignTokensTest {
    @Test fun `spacing scale is the 4dp grid`() {
        assertEquals(4.dp, Spacing.xs)
        assertEquals(8.dp, Spacing.sm)
        assertEquals(12.dp, Spacing.md)
        assertEquals(16.dp, Spacing.lg)
        assertEquals(24.dp, Spacing.xl)
        assertEquals(32.dp, Spacing.xxl)
        assertEquals(16.dp, Spacing.screen)
    }

    @Test fun `touch target never below 48dp`() {
        assertTrue(Spacing.touchTarget >= 48.dp)
    }

    @Test fun `radii and elevation scales are ordered`() {
        assertEquals(6.dp, Radii.xs)
        assertEquals(10.dp, Radii.sm)
        assertEquals(14.dp, Radii.md)
        assertEquals(18.dp, Radii.lg)
        assertEquals(24.dp, Radii.xl)
        assertTrue(Radii.xs < Radii.sm && Radii.sm < Radii.md && Radii.md < Radii.lg && Radii.lg < Radii.xl)
        assertTrue(Elevation.none < Elevation.card && Elevation.card < Elevation.raised && Elevation.raised < Elevation.dialog)
    }
}
