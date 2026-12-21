package com.example

import com.example.core.routeros.NetworkUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class NetworkUtilsCleanHostTest {
    @Test
    fun `ipv6 bracketed and bare survive intact`() {
        assertEquals("2001:db8::1" to 8729, NetworkUtils.cleanHost("[2001:db8::1]:8729"))
        assertEquals("2001:db8::1" to null, NetworkUtils.cleanHost("2001:db8::1"))
    }

    @Test
    fun `host canonicalizes case trailing dot userinfo and path`() {
        assertEquals("router.local" to null, NetworkUtils.cleanHost("Router.Local."))
        assertEquals("router.local" to 8729, NetworkUtils.cleanHost("https://user@router.local:8729/path?x=1"))
        assertEquals("192.168.1.1" to 8728, NetworkUtils.cleanHost("192.168.1.1:8728"))
    }
}
