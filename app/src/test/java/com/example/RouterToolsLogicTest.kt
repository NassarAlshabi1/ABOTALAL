package com.example

import com.example.domain.tools.RouterToolsLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RouterToolsLogicTest {

    @Test
    fun `every section reads with a proplist and no credential fields`() {
        assertTrue(RouterToolsLogic.sections.isNotEmpty())
        for ((key, spec) in RouterToolsLogic.sections) {
            assertTrue("$key command", spec.command.endsWith("/print"))
            assertTrue("$key proplist", spec.proplist.isNotBlank())
            val fields = spec.proplist.split(",")
            for (field in fields) {
                val f = field.lowercase()
                assertFalse(
                    "$key must not request $field",
                    listOf("password", "secret", "community", "psk", "token", "private")
                        .any { f.contains(it) }
                )
            }
            assertTrue("$key row limit", spec.rowLimit in 1..1000)
        }
        // Heavy lists are capped tighter.
        assertEquals(
            RouterToolsLogic.CONNECTIONS_ROW_LIMIT,
            RouterToolsLogic.sections.getValue("connections").rowLimit
        )
        assertTrue(RouterToolsLogic.sections.containsKey("netwatch"))
        assertTrue(RouterToolsLogic.sections.containsKey("ip_bindings"))
    }

    @Test
    fun `row cap announces truncation with the real total`() {
        val rows = (1..1200).toList()
        val capped = RouterToolsLogic.capRows(rows, 500)
        assertEquals(500, capped.rows.size)
        assertEquals(1200, capped.totalRows)
        assertTrue(capped.truncated)
        val exact = RouterToolsLogic.capRows((1..500).toList(), 500)
        assertFalse(exact.truncated)
        assertEquals(500, exact.totalRows)
    }

    @Test
    fun `pagination slices and clamps`() {
        val items = (1..125).toList()
        assertEquals(3, RouterToolsLogic.pageCount(items.size))
        assertEquals(50, RouterToolsLogic.pageSlice(items, 0).size)
        assertEquals(25, RouterToolsLogic.pageSlice(items, 2).size)
        assertEquals(RouterToolsLogic.pageSlice(items, 2), RouterToolsLogic.pageSlice(items, 99))
        assertEquals(1, RouterToolsLogic.pageCount(0))
    }

    @Test
    fun `ping formatting never invents missing fields`() {
        val out = RouterToolsLogic.formatPingRows(
            "8.8.8.8",
            listOf(
                mapOf("host" to "8.8.8.8", "size" to "56", "ttl" to "117", "time" to "12ms"),
                mapOf("host" to "8.8.8.8", "status" to "timeout"),
                mapOf("host" to "8.8.8.8"),
            )
        )
        assertTrue(out.contains("bytes=56"))
        assertTrue(out.contains("time=12ms"))
        assertTrue(out.contains("TTL=117"))
        assertTrue(out.contains("status=timeout"))
        // The bare row must not gain invented defaults.
        assertFalse(out.contains("bytes=64"))
        assertFalse(out.contains("TTL=56"))
        assertFalse(out.contains("time=15ms"))
        assertTrue(out.contains("لا زمن ولا حالة"))
        assertTrue(RouterToolsLogic.formatPingRows("1.1.1.1", emptyList()).contains("لم يتم تلقي"))
    }

    @Test
    fun `traceroute formatting shows only returned hop fields and caps rows`() {
        val rows = (1..40).map { i ->
            mapOf(
                "address" to "10.0.0.$i", "last" to "1ms",
                "avg" to "2ms", "loss" to "0", "status" to "ok"
            )
        } + mapOf("status" to "timeout")
        val out = RouterToolsLogic.formatTracerouteRows("8.8.8.8", rows)
        assertTrue(out.contains("1. 10.0.0.1"))
        assertTrue(out.contains("last=1ms"))
        assertTrue(out.contains("اقتُطعت"))
        assertEquals(15, RouterToolsLogic.TRACEROUTE_MAX_HOPS)
        val noAddress = RouterToolsLogic.formatTracerouteRows(
            "8.8.8.8", listOf(mapOf("status" to "timeout"))
        )
        assertTrue(noAddress.contains("لا عنوان"))
        assertTrue(noAddress.contains("status=timeout"))
    }

    @Test
    fun `netwatch validation bounds interval timeout and host`() {
        assertEquals(null, RouterToolsLogic.netwatchError("192.168.1.1", 60, 3, "مودم"))
        assertEquals(null, RouterToolsLogic.netwatchError("example.com", 10, 9, ""))
        // Too-frequent polling would load a weak router.
        assertTrue(RouterToolsLogic.netwatchError("192.168.1.1", 5, 1, "") != null)
        assertTrue(RouterToolsLogic.netwatchError("192.168.1.1", 7200, 3, "") != null)
        assertTrue(RouterToolsLogic.netwatchError("192.168.1.1", 60, 60, "") != null)
        assertTrue(RouterToolsLogic.netwatchError("192.168.1.1", 60, 0, "") != null)
        // Injection-shaped hosts/comments are rejected.
        assertTrue(RouterToolsLogic.netwatchError("1.1.1.1; /system reboot", 60, 3, "") != null)
        assertTrue(RouterToolsLogic.netwatchError("1.1.1.1\n/system reboot", 60, 3, "") != null)
        assertTrue(RouterToolsLogic.netwatchError("", 60, 3, "") != null)
        assertTrue(RouterToolsLogic.netwatchError("1.1.1.1", 60, 3, "a\nb") != null)
        assertTrue(RouterToolsLogic.netwatchError("1.1.1.1", 60, 3, "x".repeat(65)) != null)
    }

    @Test
    fun `routeros id validation`() {
        assertTrue(RouterToolsLogic.isRouterOsId("*3"))
        assertTrue(RouterToolsLogic.isRouterOsId("*1A"))
        assertFalse(RouterToolsLogic.isRouterOsId("3"))
        assertFalse(RouterToolsLogic.isRouterOsId("*3; /system reboot"))
        assertFalse(RouterToolsLogic.isRouterOsId(""))
    }
}
