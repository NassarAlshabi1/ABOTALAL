package com.example

import com.example.data.repository.RouterInputValidation
import com.example.data.repository.SessionGuard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.Callable
import java.util.concurrent.Executors

/**
 * P1: single-flight connect guard + session generation, and MAC/IP
 * validation for hotspot IP bindings. Pure logic, no Android/Robolectric.
 */
class SessionGuardTest {

    @Test
    fun `second concurrent connect attempt is rejected`() {
        val guard = SessionGuard()
        val first = guard.tryBeginConnect()
        assertNotNull(first)
        assertNull(guard.tryBeginConnect())
        assertTrue(guard.hasConnectInFlight())
    }

    @Test
    fun `concurrent begin attempts yield exactly one winner`() {
        val guard = SessionGuard()
        val pool = Executors.newFixedThreadPool(16)
        try {
            val results = pool.invokeAll(
                List(64) { Callable { guard.tryBeginConnect() } }
            ).map { it.get() }
            assertEquals(1, results.count { it != null })
        } finally {
            pool.shutdownNow()
        }
    }

    @Test
    fun `cancelled attempt cannot publish and its failure is not delivered`() {
        val guard = SessionGuard()
        val attempt = guard.tryBeginConnect()!!
        assertEquals(attempt, guard.cancelConnect())
        assertFalse(guard.isConnecting(attempt))
        assertFalse(guard.publish(attempt))
        assertFalse(guard.finishConnect(attempt))
        assertFalse(guard.isLatestGeneration(attempt))
        assertNull(guard.activeGeneration())
        // A new attempt may start immediately after cancel.
        assertNotNull(guard.tryBeginConnect())
    }

    @Test
    fun `published generation is active and stale generations are not`() {
        val guard = SessionGuard()
        val first = guard.tryBeginConnect()!!
        assertTrue(guard.publish(first))
        assertTrue(guard.isActive(first))
        assertEquals(first, guard.activeGeneration())

        // Reconnect over the live session publishes a newer generation.
        val second = guard.tryBeginConnect()!!
        assertTrue(guard.publish(second))
        assertTrue(guard.isActive(second))
        assertFalse(guard.isActive(first))
    }

    @Test
    fun `late logout for an old generation does not kill the new session`() {
        val guard = SessionGuard()
        val first = guard.tryBeginConnect()!!
        assertTrue(guard.publish(first))
        val second = guard.tryBeginConnect()!!
        assertTrue(guard.publish(second))

        assertNull(guard.invalidate(expectedGeneration = first))
        assertTrue(guard.isActive(second))

        assertEquals(second, guard.invalidate(expectedGeneration = second))
        assertFalse(guard.isActive(second))
        assertNull(guard.activeGeneration())
    }

    @Test
    fun `disconnect invalidates both active session and in-flight attempt`() {
        val guard = SessionGuard()
        val active = guard.tryBeginConnect()!!
        assertTrue(guard.publish(active))
        val pending = guard.tryBeginConnect()!!

        guard.invalidate()
        assertFalse(guard.isActive(active))
        assertFalse(guard.isConnecting(pending))
        assertFalse(guard.publish(pending))
        assertNotNull(guard.tryBeginConnect())
    }

    @Test
    fun `failed attempt clears the guard and stays latest until superseded`() {
        val guard = SessionGuard()
        val attempt = guard.tryBeginConnect()!!
        assertTrue(guard.finishConnect(attempt))
        assertTrue(guard.isLatestGeneration(attempt))
        val next = guard.tryBeginConnect()!!
        assertFalse(guard.isLatestGeneration(attempt))
        assertTrue(guard.isLatestGeneration(next))
    }

    @Test
    fun `mac validation accepts colon and dash forms and normalizes`() {
        assertTrue(RouterInputValidation.isValidMacAddress("AA:BB:CC:11:22:33"))
        assertTrue(RouterInputValidation.isValidMacAddress("aa-bb-cc-11-22-33"))
        assertEquals(
            "AA:BB:CC:11:22:33",
            RouterInputValidation.normalizeMacAddress(" aa-bb-cc-11-22-33 ")
        )
        assertFalse(RouterInputValidation.isValidMacAddress(""))
        assertFalse(RouterInputValidation.isValidMacAddress("AA:BB:CC:11:22"))
        assertFalse(RouterInputValidation.isValidMacAddress("GG:BB:CC:11:22:33"))
        assertFalse(RouterInputValidation.isValidMacAddress("AABBCC112233"))
    }

    @Test
    fun `ipv4 validation rejects malformed addresses`() {
        assertTrue(RouterInputValidation.isValidIpv4Address("172.16.0.50"))
        assertTrue(RouterInputValidation.isValidIpv4Address("0.0.0.0"))
        assertTrue(RouterInputValidation.isValidIpv4Address("255.255.255.255"))
        assertFalse(RouterInputValidation.isValidIpv4Address(""))
        assertFalse(RouterInputValidation.isValidIpv4Address("172.16.0"))
        assertFalse(RouterInputValidation.isValidIpv4Address("172.16.0.256"))
        assertFalse(RouterInputValidation.isValidIpv4Address("172.16.0.x"))
        assertFalse(RouterInputValidation.isValidIpv4Address("172.16.0.50.1"))
    }
}
