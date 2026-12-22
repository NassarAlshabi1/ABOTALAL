package com.example

import com.example.domain.operations.DashboardNeighbor
import com.example.domain.operations.DashboardPager
import com.example.domain.operations.HomeNavigationPolicy
import com.example.domain.operations.NavigationDecision
import com.example.domain.operations.NeighborNetwatchEligibility
import com.example.domain.operations.NeighborNetwatchPolicy
import com.example.domain.operations.RouterTemperaturePolicy
import com.example.domain.operations.TemperatureLevel
import com.example.domain.operations.itemNumber
import com.example.domain.settings.SettingsCenterLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeShellPolicyTest {

    private val now = 1_800_000_000_000L

    // --- Temperature ---------------------------------------------------

    @Test
    fun `fresh reading at cooling threshold alerts needs cooling`() {
        val a = RouterTemperaturePolicy.assess(75.0, now, now, connected = true)
        assertEquals(TemperatureLevel.NEEDS_COOLING, a.level)
        assertTrue(a.needsCooling)
        assertTrue(a.messageAr.contains("تبريد"))
        val hotter = RouterTemperaturePolicy.assess(91.4, now, now, true)
        assertTrue(hotter.needsCooling)
    }

    @Test
    fun `watch band and normal band do not claim cooling`() {
        val watch = RouterTemperaturePolicy.assess(65.0, now, now, true)
        assertEquals(TemperatureLevel.WATCH, watch.level)
        assertFalse(watch.needsCooling)
        val normal = RouterTemperaturePolicy.assess(64.9, now, now, true)
        assertEquals(TemperatureLevel.NORMAL, normal.level)
        assertFalse(normal.needsCooling)
    }

    @Test
    fun `missing implausible or disconnected reading stays unknown`() {
        for (value in listOf<Double?>(null, Double.NaN, 999.0, -100.0)) {
            val a = RouterTemperaturePolicy.assess(value, now, now, true)
            assertEquals(TemperatureLevel.UNKNOWN, a.level)
            assertNull(a.celsius)
            assertFalse(a.needsCooling)
        }
        val offline = RouterTemperaturePolicy.assess(90.0, now, now, false)
        assertEquals(TemperatureLevel.UNKNOWN, offline.level)
        assertFalse(offline.needsCooling)
    }

    @Test
    fun `stale hot reading is labelled stale not a current alarm`() {
        val old = now - RouterTemperaturePolicy.FRESH_WINDOW_MS - 1
        val a = RouterTemperaturePolicy.assess(90.0, old, now, true)
        assertEquals(TemperatureLevel.STALE, a.level)
        assertFalse(a.needsCooling)
        assertEquals(90.0, a.celsius!!, 0.0)
    }

    // --- Numbered neighbours + Netwatch --------------------------------

    @Test
    fun `neighbour numbers continue across pages`() {
        val neighbors = (1..12).map { DashboardNeighbor(address = "10.0.0.$it") }
        val first = DashboardPager.page(neighbors, 0)
        val second = DashboardPager.page(neighbors, 1)
        val third = DashboardPager.page(neighbors, 2)
        assertEquals(1, first.itemNumber(0, DashboardPager.DEFAULT_PAGE_SIZE))
        assertEquals(5, first.itemNumber(4, DashboardPager.DEFAULT_PAGE_SIZE))
        assertEquals(6, second.itemNumber(0, DashboardPager.DEFAULT_PAGE_SIZE))
        assertEquals(11, third.itemNumber(0, DashboardPager.DEFAULT_PAGE_SIZE))
        assertEquals(12, third.itemNumber(1, DashboardPager.DEFAULT_PAGE_SIZE))
    }

    @Test
    fun `neighbour with valid address gets conservative netwatch plan`() {
        val result = NeighborNetwatchPolicy.eligibility(
            DashboardNeighbor(identity = "ap-1", address = " 192.168.1.20 "),
        )
        val plan = (result as NeighborNetwatchEligibility.Eligible).plan
        assertEquals("192.168.1.20", plan.host)
        assertEquals(60, plan.intervalSeconds)
        assertEquals(3, plan.timeoutSeconds)
        assertTrue(
            NeighborNetwatchPolicy.confirmationAr(plan).contains("192.168.1.20"),
        )
    }

    @Test
    fun `neighbour without usable address is honestly ineligible`() {
        for (address in listOf("", "  ", "not a host!!", "10.0.0.1; reboot")) {
            val result = NeighborNetwatchPolicy.eligibility(
                DashboardNeighbor(address = address),
            )
            assertTrue(result is NeighborNetwatchEligibility.Ineligible)
        }
    }

    // --- Navigation guard + loading ------------------------------------

    @Test
    fun `known destinations allowed only while connected`() {
        assertTrue(
            HomeNavigationPolicy.guard(6, connected = true)
                is NavigationDecision.Allowed,
        )
        val blocked = HomeNavigationPolicy.guard(6, connected = false)
        assertTrue(blocked is NavigationDecision.Blocked)
        assertTrue(
            (blocked as NavigationDecision.Blocked).reasonAr.contains("اتصال"),
        )
    }

    @Test
    fun `unknown tab and unknown dashboard code blocked not sent home`() {
        assertTrue(
            HomeNavigationPolicy.guard(99, true) is NavigationDecision.Blocked,
        )
        assertTrue(
            HomeNavigationPolicy.resolveDashboardRequest(42, true)
                is NavigationDecision.Blocked,
        )
        assertTrue(
            HomeNavigationPolicy.resolveDashboardRequest(0, true)
                is NavigationDecision.Blocked,
        )
    }

    @Test
    fun `dashboard codes map to their documented shell tabs`() {
        val expected = mapOf(1 to 1, 2 to 4, 3 to 2, 4 to 3, 5 to 5, 6 to 6, 7 to 7, 8 to 8, 9 to 9)
        for ((code, tab) in expected) {
            val decision = HomeNavigationPolicy.resolveDashboardRequest(code, true)
            assertEquals(
                tab,
                (decision as NavigationDecision.Allowed).destination.tab,
            )
        }
    }

    @Test
    fun `loading indicator only for a real transition and its floor`() {
        assertNull(HomeNavigationPolicy.transitionLabelAr(0, 0))
        assertTrue(
            HomeNavigationPolicy.transitionLabelAr(0, 6)!!.contains("الأدوات"),
        )
        assertFalse(HomeNavigationPolicy.isLoadingVisible(null, 0, 0))
        assertTrue(HomeNavigationPolicy.isLoadingVisible(6, 0, 0))
        assertTrue(HomeNavigationPolicy.isLoadingVisible(6, 6, 100))
        assertFalse(
            HomeNavigationPolicy.isLoadingVisible(
                6, 6, HomeNavigationPolicy.MIN_LOADING_VISIBLE_MS,
            ),
        )
    }

    // --- Support / about panels ----------------------------------------

    @Test
    fun `support and about lines are ours honest and versioned`() {
        val support = SettingsCenterLogic.supportLines()
        assertTrue(support.any { it.contains(SettingsCenterLogic.SUPPORT_PHONE) })
        assertTrue(support.any { it.contains("لا ترسل كلمة مرور") })
        val about = SettingsCenterLogic.aboutLines("2.0", 42)
        assertTrue(about.any { it.contains("v2.0") && it.contains("42") })
        assertTrue(about.any { it.contains("RouterOS v6") })
        assertTrue(about.any { it.contains(SettingsCenterLogic.DEVELOPER_NAME) })
    }
}
