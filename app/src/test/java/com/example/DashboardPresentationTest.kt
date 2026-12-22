package com.example

import com.example.domain.operations.TemperatureLevel
import com.example.ui.screens.DASHBOARD_UNAVAILABLE
import com.example.ui.screens.dashboardHasAlerts
import com.example.ui.screens.dashboardMoneyText
import com.example.ui.screens.dashboardWholeAmountText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Display logic for the redesigned dashboard: money the app does not
 * know stays "غير متاح" (never an invented zero), and the alert surface
 * exists only when a real condition needs attention.
 */
class DashboardPresentationTest {

    @Test
    fun `unknown money stays unavailable`() {
        assertEquals(DASHBOARD_UNAVAILABLE, dashboardMoneyText(null))
        assertEquals(DASHBOARD_UNAVAILABLE, dashboardWholeAmountText(null))
        assertEquals("1,500", dashboardMoneyText(150_000L))
        assertEquals("12.50", dashboardMoneyText(1_250L))
        assertEquals("2,000", dashboardWholeAmountText(2_000L))
    }

    @Test
    fun `alerts are conditional only`() {
        // Nothing pending and a normal or unread temperature: no banner.
        assertFalse(
            dashboardHasAlerts(0, 0, 0, TemperatureLevel.NORMAL),
        )
        assertFalse(
            dashboardHasAlerts(0, null, 0, TemperatureLevel.UNKNOWN),
        )
        // Each real condition raises the alert surface on its own.
        assertTrue(dashboardHasAlerts(1, 0, 0, TemperatureLevel.NORMAL))
        assertTrue(dashboardHasAlerts(0, 3, 0, TemperatureLevel.NORMAL))
        assertTrue(dashboardHasAlerts(0, 0, 1, TemperatureLevel.NORMAL))
        assertTrue(dashboardHasAlerts(0, 0, 0, TemperatureLevel.WATCH))
        assertTrue(
            dashboardHasAlerts(0, 0, 0, TemperatureLevel.NEEDS_COOLING),
        )
        assertTrue(dashboardHasAlerts(0, 0, 0, TemperatureLevel.STALE))
    }
}
