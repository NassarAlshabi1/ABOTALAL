package com.example

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Netwatch / IP-binding mutations against the scriptable mock router:
 * confirmed writes are verified by re-reading, no up/down script is
 * ever sent, and stale ids cannot mutate a different entry.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ToolsMockTest {

    private fun params(words: List<String>) = words.drop(1)
        .filter { it.startsWith("=") }
        .associate {
            val body = it.removePrefix("=")
            body.substringBefore("=") to body.substringAfter("=", "")
        }

    private fun rows(menu: Map<String, Map<String, String>>) =
        menu.values.map { row -> listOf("!re") + row.map { (k, v) -> "=$k=$v" } } +
            listOf(listOf("!done"))

    @Test
    fun `netwatch add disable delete are verified and script free`() = runBlocking {
        val server = ScriptableMockServer()
        try {
            val netwatch = mutableMapOf<String, MutableMap<String, String>>()
            var nextId = 5
            server.handler = { words ->
                val cmd = words.firstOrNull() ?: ""
                val p = params(words)
                when (cmd) {
                    "/tool/netwatch/print" -> rows(netwatch)
                    "/tool/netwatch/add" -> {
                        val id = "*${nextId++}"
                        netwatch[id] = mutableMapOf(
                            ".id" to id, "host" to p.getValue("host"),
                            "interval" to (p["interval"] ?: ""),
                            "timeout" to (p["timeout"] ?: ""),
                            "status" to "unknown", "disabled" to "false",
                            "comment" to (p["comment"] ?: "")
                        )
                        listOf(listOf("!done"))
                    }
                    "/tool/netwatch/set" -> {
                        netwatch[p["numbers"]]?.let { row ->
                            row["disabled"] = if (p["disabled"] == "yes") "true" else "false"
                        }
                        listOf(listOf("!done"))
                    }
                    "/tool/netwatch/remove" -> {
                        netwatch.remove(p["numbers"])
                        listOf(listOf("!done"))
                    }
                    else -> listOf(listOf("!done"))
                }
            }
            val repo = connectRepoToMockRouter(server)
            var success = false
            var error: String? = null
            repo.addNetwatch("192.168.1.1", 60, 3, "مودم", { success = true }, { error = it })
            pumpMainUntil { success || error != null }
            assertTrue("add must succeed: $error", success)
            assertEquals(1, netwatch.size)
            val adds = server.commandsMatching("/tool/netwatch/add")
            assertEquals(1, adds.size)
            assertTrue("no free-form scripts", adds.first().none {
                it.startsWith("=up-script") || it.startsWith("=down-script")
            })
            assertTrue(adds.first().any { it == "=interval=60s" })

            val id = netwatch.keys.single()
            success = false; error = null
            repo.setNetwatchDisabled(id, "192.168.1.1", true, { success = true }, { error = it })
            pumpMainUntil { success || error != null }
            assertTrue("disable must succeed: $error", success)
            assertEquals("true", netwatch.getValue(id)["disabled"])

            // Stale host for the same id must not mutate anything.
            success = false; error = null
            repo.deleteNetwatch(id, "10.0.0.9", { success = true }, { error = it })
            pumpMainUntil { success || error != null }
            assertTrue("stale delete must fail", error != null)
            assertEquals(1, netwatch.size)

            success = false; error = null
            repo.deleteNetwatch(id, "192.168.1.1", { success = true }, { error = it })
            pumpMainUntil { success || error != null }
            assertTrue("delete must succeed: $error", success)
            assertTrue(netwatch.isEmpty())
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun `ip binding delete re-resolves and verifies`() = runBlocking {
        val server = ScriptableMockServer()
        try {
            val bindings = mutableMapOf(
                "*7" to mutableMapOf(
                    ".id" to "*7", "mac-address" to "AA:BB:CC:DD:EE:FF",
                    "address" to "192.168.1.50", "type" to "blocked",
                    "disabled" to "false", "comment" to ""
                )
            )
            server.handler = { words ->
                val cmd = words.firstOrNull() ?: ""
                val p = params(words)
                when (cmd) {
                    "/ip/hotspot/ip-binding/print" -> rows(bindings)
                    "/ip/hotspot/ip-binding/remove" -> {
                        bindings.remove(p["numbers"])
                        listOf(listOf("!done"))
                    }
                    else -> listOf(listOf("!done"))
                }
            }
            val repo = connectRepoToMockRouter(server)
            var success = false
            var error: String? = null
            // Wrong MAC for the id: refuse.
            repo.deleteIpBinding("*7", "11:22:33:44:55:66", "192.168.1.50",
                { success = true }, { error = it })
            pumpMainUntil { success || error != null }
            assertTrue("mismatched delete must fail", error != null)
            assertEquals(1, bindings.size)

            success = false; error = null
            repo.deleteIpBinding("*7", "AA:BB:CC:DD:EE:FF", "192.168.1.50",
                { success = true }, { error = it })
            pumpMainUntil { success || error != null }
            assertTrue("delete must succeed: $error", success)
            assertTrue(bindings.isEmpty())
            val prints = server.commandsMatching("/ip/hotspot/ip-binding/print")
            assertTrue(prints.all { w -> w.any { it.startsWith(".proplist=") } })
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun `traceroute sends bounded documented parameters`() = runBlocking {
        val server = ScriptableMockServer()
        try {
            server.handler = { words ->
                if (words.firstOrNull() == "/tool/traceroute") {
                    listOf(
                        listOf("!re", "=address=192.168.1.1", "=last=1ms", "=avg=1ms", "=loss=0", "=status=ok"),
                        listOf("!re", "=address=8.8.8.8", "=last=20ms", "=avg=21ms", "=loss=0", "=status=ok"),
                        listOf("!done")
                    )
                } else listOf(listOf("!done"))
            }
            val repo = connectRepoToMockRouter(server)
            var output: String? = null
            repo.executeTraceroute("8.8.8.8") { output = it }
            pumpMainUntil { output != null }
            assertTrue(output!!.contains("192.168.1.1"))
            assertTrue(output!!.contains("8.8.8.8"))
            val sent = server.commandsMatching("/tool/traceroute").single()
            assertTrue(sent.any { it == "=count=1" })
            assertTrue(sent.any { it == "=max-hops=15" })
            assertTrue(sent.any { it == "=use-dns=no" })
        } finally {
            server.shutdown()
        }
    }
}
