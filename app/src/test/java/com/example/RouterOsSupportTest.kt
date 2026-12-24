package com.example

import com.example.core.routeros.RouterOsSupport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RouterOsSupportTest {
    @Test
    fun `accepts any RouterOS v6 release and the validated target`() {
        assertTrue(RouterOsSupport.isSupported("6.49.21"))
        assertTrue(RouterOsSupport.isSupported("6.49.21 (stable)"))
        assertTrue(RouterOsSupport.isSupported("6.49.20"))
        assertTrue(RouterOsSupport.isSupported("6.48.7"))
        assertTrue(RouterOsSupport.isSupported("6.43.16"))
        assertTrue(RouterOsSupport.isExactTarget("6.49.21 (long-term)"))
        assertFalse(RouterOsSupport.isExactTarget("6.49.20"))
    }

    @Test
    fun `rejects v7 and unknown versions`() {
        assertFalse(RouterOsSupport.isSupported("7.14.3"))
        assertFalse(RouterOsSupport.isSupported("7.0"))
        assertFalse(RouterOsSupport.isSupported("6"))
        assertFalse(RouterOsSupport.isSupported(""))
        assertFalse(RouterOsSupport.isSupported("unknown"))
    }

    @Test
    fun `parses version components using the support gate parser`() {
        assertTrue(RouterOsSupport.parseVersion("6.49.21 (stable)") == (6 to 49))
        assertTrue(RouterOsSupport.parseVersion(" 6.43.16") == (6 to 43))
        assertTrue(RouterOsSupport.parseVersion("6") == null)
        assertTrue(RouterOsSupport.parseVersion("unknown") == null)
    }

    @Test
    fun `unsupported message states that only v6 is supported`() {
        val message = RouterOsSupport.unsupportedMessage("7.14.3")
        assertTrue(message.contains("7.14.3"))
        assertTrue(message.contains("v6"))
        assertTrue(message.contains("6.49.21"))
    }

    @Test
    fun `exact target compares components not prefix`() {
        assertEquals(true, RouterOsSupport.isExactTarget("6.49.21 (stable)"))
        assertEquals(false, RouterOsSupport.isExactTarget("6.49.210"))
        assertEquals(false, RouterOsSupport.isExactTarget("6.49.2"))
    }

    @Test
    fun `security warning below the 6_49_24 floor names current and floor`() {
        for (version in listOf("6.49.23", "6.49.19 (stable)", "(stable) 6.49.10", "6.48.7", "6.43.16")) {
            val warning = RouterOsSupport.securityWarning(version)
            assertNotNull(version, warning)
            assertTrue(warning!!.contains("6.49.24"))
            assertTrue(warning.contains("لا يمنع"))
        }
        assertTrue(RouterOsSupport.securityWarning("6.49.19 (stable)")!!.contains("6.49.19"))
    }

    @Test
    fun `no security warning at or above the floor`() {
        assertNull(RouterOsSupport.securityWarning("6.49.24"))
        assertNull(RouterOsSupport.securityWarning("6.49.24 (stable)"))
        assertNull(RouterOsSupport.securityWarning("6.49.25"))
        assertNull(RouterOsSupport.securityWarning("6.50.1"))
    }

    @Test
    fun `no security warning when unreadable or outside v6`() {
        assertNull(RouterOsSupport.securityWarning(""))
        assertNull(RouterOsSupport.securityWarning("unknown"))
        assertNull(RouterOsSupport.securityWarning("6.49"))
        assertNull(RouterOsSupport.securityWarning("6"))
        assertNull(RouterOsSupport.securityWarning("7.14.3"))
        assertNull(RouterOsSupport.securityWarning("5.26"))
    }
}
