package com.example

import com.example.data.local.RouterConnection
import com.example.core.security.RouterOsTlsPolicy
import com.example.core.security.RouterOsTlsPolicy.ConfirmationReason
import com.example.core.security.RouterOsTlsPolicy.Decision
import com.example.core.security.RouterOsTlsPolicy.PinState
import com.example.core.security.RouterOsTlsPolicy.Validity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RouterOsTlsPolicyTest {

    @Test
    fun `new router connections default to API-SSL`() {
        // P0 security default: plain API is an explicit opt-out (the mock
        // router tests set useSsl=false for their loopback plain server).
        val connection = RouterConnection(
            name = "t", host = "192.168.88.1", port = 8729,
            username = "admin", password = "secret"
        )
        assertTrue(connection.useSsl)
    }

    private fun decide(
        pin: PinState,
        ca: Boolean = false,
        host: Boolean = false,
        validity: Validity = Validity.VALID,
    ) = RouterOsTlsPolicy.decide(pin, ca, host, validity)

    @Test
    fun `first use of self-signed requires explicit confirmation`() {
        assertEquals(
            Decision.RequireConfirmation(ConfirmationReason.FIRST_USE),
            decide(PinState.NONE)
        )
    }

    @Test
    fun `ca chain with hostname match and no pin is accepted`() {
        assertEquals(Decision.AcceptCaVerified, decide(PinState.NONE, ca = true, host = true))
    }

    @Test
    fun `ca chain for a different hostname is rejected`() {
        assertTrue(decide(PinState.NONE, ca = true, host = false) is Decision.Reject)
    }

    @Test
    fun `ca chain never bypasses an existing pin`() {
        assertEquals(
            Decision.RequireConfirmation(ConfirmationReason.CHANGED),
            decide(PinState.MISMATCH, ca = true, host = true)
        )
    }

    @Test
    fun `changed certificate always requires confirmation`() {
        assertEquals(
            Decision.RequireConfirmation(ConfirmationReason.CHANGED),
            decide(PinState.MISMATCH)
        )
    }

    @Test
    fun `confirmed pin match is accepted`() {
        assertEquals(Decision.AcceptPinned, decide(PinState.CONFIRMED_MATCH))
    }

    @Test
    fun `legacy silent pin must be re-confirmed once`() {
        assertEquals(
            Decision.RequireConfirmation(ConfirmationReason.LEGACY_UNCONFIRMED),
            decide(PinState.LEGACY_MATCH)
        )
    }

    @Test
    fun `expired certificate is rejected even when pinned`() {
        assertTrue(decide(PinState.CONFIRMED_MATCH, validity = Validity.EXPIRED) is Decision.Reject)
        assertTrue(decide(PinState.NONE, ca = true, host = true, validity = Validity.NOT_YET_VALID) is Decision.Reject)
    }

    @Test
    fun `hostname matching covers dns ip wildcard and cn fallback`() {
        assertTrue(RouterOsTlsPolicy.hostnameMatches("router.local", listOf("router.local"), emptyList()))
        assertTrue(RouterOsTlsPolicy.hostnameMatches("192.168.1.1", emptyList(), listOf("192.168.1.1")))
        assertTrue(RouterOsTlsPolicy.hostnameMatches("a.example.com", listOf("*.example.com"), emptyList()))
        assertFalse(RouterOsTlsPolicy.hostnameMatches("a.b.example.com", listOf("*.example.com"), emptyList()))
        assertFalse(RouterOsTlsPolicy.hostnameMatches("other.local", listOf("router.local"), emptyList()))
        // CN fallback only when there are no SANs at all.
        assertTrue(RouterOsTlsPolicy.hostnameMatches("router.local", emptyList(), emptyList(), "router.local"))
        assertFalse(
            RouterOsTlsPolicy.hostnameMatches(
                "router.local", listOf("other.local"), emptyList(), "router.local"
            )
        )
        // CA path passes commonName=null, so CN alone never verifies.
        assertFalse(RouterOsTlsPolicy.hostnameMatches("router.local", emptyList(), emptyList(), null))
    }
}
