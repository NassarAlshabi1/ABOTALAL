package com.example

import com.example.core.routeros.NetworkUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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

    @Test
    fun `arabic digits in host normalize to ascii`() {
        assertEquals("192.168.88.1" to null, NetworkUtils.cleanHost("١٩٢.١٦٨.٨٨.١"))
    }

    @Test
    fun `validateHost accepts ipv4 hostname ddns lan label and ipv6`() {
        assertNull(NetworkUtils.validateHost("192.168.88.1"))
        assertNull(NetworkUtils.validateHost("router.local"))
        assertNull(NetworkUtils.validateHost("abc123.sn.mynetname.net"))
        assertNull(NetworkUtils.validateHost("mikrotik"))
        assertNull(NetworkUtils.validateHost("2001:db8::1"))
        assertNull(NetworkUtils.validateHost("::1"))
    }

    @Test
    fun `validateHost rejects typo ips and malformed hostnames`() {
        assertNotNull(NetworkUtils.validateHost("192.168"))
        assertNotNull(NetworkUtils.validateHost("192.168.1"))
        assertNotNull(NetworkUtils.validateHost("192.168.1.999"))
        assertNotNull(NetworkUtils.validateHost("192.168.01.1"))
        assertNotNull(NetworkUtils.validateHost("my router"))
        assertNotNull(NetworkUtils.validateHost("router..local"))
        assertNotNull(NetworkUtils.validateHost("-router.local"))
        assertNotNull(NetworkUtils.validateHost("router_local"))
        assertNotNull(NetworkUtils.validateHost("router.123"))
        assertNotNull(NetworkUtils.validateHost("2001:::1"))
        assertNotNull(NetworkUtils.validateHost(""))
    }
}
