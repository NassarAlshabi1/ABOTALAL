package com.example

import com.example.data.model.TelegramNotificationSettings
import com.example.data.telegram.TelegramBotLogic
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Telegram install plan end-to-end against the scriptable mock router:
 * scripts + schedulers are written with the narrow policy, entries for
 * disabled events are removed, and verification re-reads both menus.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TelegramInstallMockTest {

    private val token = "123456789:AAEabcdefghijklmnopqrstuvwxyz0123456789_-"

    @Test
    fun `install writes scripts and schedulers and removes disabled events`() = runBlocking {
        val server = ScriptableMockServer()
        try {
            // Stateful fake menus.
            val scripts = mutableMapOf(
                "telegram_cpu" to mutableMapOf(
                    ".id" to "*1", "name" to "telegram_cpu",
                    "policy" to "read,write,test", "disabled" to "false"
                )
            )
            val schedulers = mutableMapOf(
                "telegram_sched_cpu" to mutableMapOf(
                    ".id" to "*2", "name" to "telegram_sched_cpu",
                    "start-time" to "00:00:00", "interval" to "10m",
                    "on-event" to "telegram_cpu", "policy" to "read,write,test",
                    "disabled" to "false"
                )
            )
            var nextId = 10
            fun rows(menu: Map<String, Map<String, String>>) =
                menu.values.map { row -> listOf("!re") + row.map { (k, v) -> "=$k=$v" } } +
                    listOf(listOf("!done"))
            fun params(words: List<String>) = words.drop(1)
                .filter { it.startsWith("=") }
                .associate {
                    val body = it.removePrefix("=")
                    body.substringBefore("=") to body.substringAfter("=", "")
                }
            server.handler = { words ->
                val cmd = words.firstOrNull() ?: ""
                val p = params(words)
                when (cmd) {
                    "/system/script/print" -> rows(scripts)
                    "/system/scheduler/print" -> rows(schedulers)
                    "/system/script/add" -> {
                        val name = p.getValue("name")
                        scripts[name] = mutableMapOf(
                            ".id" to "*${nextId++}", "name" to name,
                            "policy" to (p["policy"] ?: ""), "disabled" to "false"
                        )
                        listOf(listOf("!done"))
                    }
                    "/system/script/set" -> {
                        val row = scripts.values.find { it[".id"] == p["numbers"] }
                        if (row != null) {
                            p["policy"]?.let { row["policy"] = it }
                            p["disabled"]?.let { row["disabled"] = if (it == "no") "false" else "true" }
                        }
                        listOf(listOf("!done"))
                    }
                    "/system/script/remove" -> {
                        scripts.entries.removeIf { it.value[".id"] == p["numbers"] }
                        listOf(listOf("!done"))
                    }
                    "/system/scheduler/add" -> {
                        val name = p.getValue("name")
                        schedulers[name] = mutableMapOf(
                            ".id" to "*${nextId++}", "name" to name,
                            "start-time" to (p["start-time"] ?: ""),
                            "interval" to (p["interval"] ?: ""),
                            "on-event" to (p["on-event"] ?: ""),
                            "policy" to (p["policy"] ?: ""), "disabled" to "false"
                        )
                        listOf(listOf("!done"))
                    }
                    "/system/scheduler/set" -> {
                        val row = schedulers.values.find { it[".id"] == p["numbers"] }
                        if (row != null) {
                            listOf("start-time", "interval", "on-event", "policy").forEach { k ->
                                p[k]?.let { row[k] = it }
                            }
                            p["disabled"]?.let { row["disabled"] = if (it == "no") "false" else "true" }
                        }
                        listOf(listOf("!done"))
                    }
                    "/system/scheduler/remove" -> {
                        schedulers.entries.removeIf { it.value[".id"] == p["numbers"] }
                        listOf(listOf("!done"))
                    }
                    else -> listOf(listOf("!done"))
                }
            }
            val repo = connectRepoToMockRouter(server)

            // Enable reboot + daily only: cpu entries must be removed.
            val plan = TelegramBotLogic.generateInstallPlan(
                token, "123456", "بوت الإشعارات",
                TelegramNotificationSettings(
                    notifyNewCardSold = true, notifyServerReboot = true,
                    notifyHighCpu = false, notifyNewActiveUser = false,
                    notifyDailySummary = true
                )
            )
            var success = false
            var error: String? = null
            repo.installTelegramPlan(plan, { success = true }, { error = it })
            pumpMainUntil { success || error != null }
            assertTrue("install must succeed: $error", success)

            assertEquals(setOf("telegram_notify", "telegram_daily"), scripts.keys)
            assertEquals(
                setOf("telegram_sched_reboot", "telegram_sched_daily"),
                schedulers.keys
            )
            assertTrue(scripts.values.all { it["policy"] == "read,test" })
            assertTrue(schedulers.values.all { it["policy"] == "read,test" })
            assertEquals("startup", schedulers.getValue("telegram_sched_reboot")["start-time"])
            assertEquals("0s", schedulers.getValue("telegram_sched_reboot")["interval"])
            assertEquals("23:55:00", schedulers.getValue("telegram_sched_daily")["start-time"])
            assertEquals("1d", schedulers.getValue("telegram_sched_daily")["interval"])
            // Verification re-read both menus with a proplist.
            val scriptPrints = server.commandsMatching("/system/script/print")
            assertTrue(scriptPrints.size >= 3)
            assertTrue(scriptPrints.all { w -> w.any { it.startsWith(".proplist=") } })
            val schedulerPrints = server.commandsMatching("/system/scheduler/print")
            assertTrue(schedulerPrints.all { w -> w.any { it.startsWith(".proplist=") } })
        } finally {
            server.shutdown()
        }
    }
}
