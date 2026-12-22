package com.example

import com.example.data.model.TelegramNotificationSettings
import com.example.data.telegram.TelegramBotLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class TelegramBotLogicTest {

    @Test
    fun `masking never reveals the secret`() {
        val masked = TelegramBotLogic.maskSecretIn("token is abc123secret end", "abc123secret")
        assertFalse(masked.contains("abc123secret"))
        assertTrue(masked.contains("••••••••"))
        assertEquals("", TelegramBotLogic.maskSecret(""))
    }

    @Test
    fun `editing token clears connected state and verified username`() {
        val verified = TelegramBotLogic.BotIdentity(isConnected = true, botUsername = "my_bot")
        assertEquals(verified, TelegramBotLogic.onTokenEdited("tok", "tok", verified))
        assertEquals(
            TelegramBotLogic.BotIdentity(isConnected = false, botUsername = ""),
            TelegramBotLogic.onTokenEdited("tok", "tok2", verified)
        )
    }

    @Test
    fun `candidates dedupe by chat keeping newest first`() {
        val candidates = TelegramBotLogic.dedupeCandidates(
            listOf(
                TelegramBotLogic.ChatCandidate("111", "Alice", "private", "alice", 100),
                TelegramBotLogic.ChatCandidate("222", "Group", "group", "", 300),
                TelegramBotLogic.ChatCandidate("111", "Alice New", "private", "alice", 200),
                TelegramBotLogic.ChatCandidate("0", "Bad", "private", "", 400),
                TelegramBotLogic.ChatCandidate("", "Bad", "private", "", 500),
            )
        )
        assertEquals(listOf("222", "111"), candidates.map { it.chatId })
        assertEquals("Alice New", candidates[1].title)
    }

    @Test
    fun `test message reflects actual router state`() {
        val connected = TelegramBotLogic.buildTestMessage(true, "192.168.1.1:8729", "my_bot", "2026-01-01")
        assertTrue(connected.contains("متصل بالتطبيق الآن"))
        assertTrue(connected.contains("192.168.1.1:8729"))
        assertTrue(connected.contains("@my_bot"))

        val disconnected = TelegramBotLogic.buildTestMessage(false, null, "", "2026-01-01")
        assertTrue(disconnected.contains("غير متصل بالتطبيق حاليًا"))
        assertFalse(disconnected.contains("متصل ومستقر"))
    }
    // Valid-shaped fixtures (not real credentials).
    private val validToken = "123456789:AAEabcdefghijklmnopqrstuvwxyz0123456789_-"
    private val validName = "بوت الإشعارات الرئيسي"

    private fun settings(
        reboot: Boolean = false, cpu: Boolean = false,
        active: Boolean = false, daily: Boolean = false, sold: Boolean = false,
    ) = TelegramNotificationSettings(
        notifyNewCardSold = sold, notifyServerReboot = reboot,
        notifyHighCpu = cpu, notifyNewActiveUser = active,
        notifyDailySummary = daily
    )

    @Test
    fun `each enabled key generates exactly its script and scheduler`() {
        val cases = listOf(
            settings(reboot = true) to TelegramBotLogic.TelegramEvent.SERVER_REBOOT,
            settings(cpu = true) to TelegramBotLogic.TelegramEvent.HIGH_CPU,
            settings(active = true) to TelegramBotLogic.TelegramEvent.NEW_ACTIVE_USER,
            settings(daily = true) to TelegramBotLogic.TelegramEvent.DAILY_SUMMARY,
        )
        for ((settings, event) in cases) {
            val plan = TelegramBotLogic.generateInstallPlan(validToken, "-1001234567890", validName, settings)
            assertEquals(listOf(event), plan.events)
            assertEquals(listOf(event.scriptName), plan.scripts.map { it.name })
            assertEquals(1, plan.schedulers.size)
            val scheduler = plan.schedulers.single()
            assertEquals(event.schedulerName, scheduler.name)
            assertEquals(event.startTime, scheduler.startTime)
            assertEquals(event.interval, scheduler.interval)
            assertEquals(event.scriptName, scheduler.onEvent)
            // The other three known entries are scheduled for removal.
            assertEquals(3, plan.removeScriptNames.size)
            assertEquals(3, plan.removeSchedulerNames.size)
            val source = plan.scripts.single().source
            assertTrue(source.contains(":local tgToken \"$validToken\";"))
            assertTrue(source.contains(":local tgChat \"-1001234567890\";"))
            assertTrue(source.contains("/tool fetch"))
            // Bounded retries, never an unbounded loop.
            assertTrue(source.contains("tries < 3"))
        }
        // Conservative schedule values are pinned.
        assertEquals("startup", TelegramBotLogic.TelegramEvent.SERVER_REBOOT.startTime)
        assertEquals("10m", TelegramBotLogic.TelegramEvent.HIGH_CPU.interval)
        assertEquals("5m", TelegramBotLogic.TelegramEvent.NEW_ACTIVE_USER.interval)
        assertEquals("23:55:00", TelegramBotLogic.TelegramEvent.DAILY_SUMMARY.startTime)
        assertEquals("read,test", TelegramBotLogic.SCRIPT_POLICY)
    }

    @Test
    fun `event scripts contain their real checks`() {
        val reboot = TelegramBotLogic.generateInstallPlan(validToken, "123456", validName, settings(reboot = true))
            .scripts.single().source
        assertTrue(reboot.contains("dst-address=0.0.0.0/0"))
        assertTrue(reboot.contains("tries < 24"))

        val cpu = TelegramBotLogic.generateInstallPlan(validToken, "123456", validName, settings(cpu = true))
            .scripts.single().source
        assertTrue(cpu.contains("cpu-load"))
        assertTrue(cpu.contains("> 90"))
        assertTrue(cpu.contains("tgCpuLastAlert"))
        assertTrue(cpu.contains("> 1h"))

        val active = TelegramBotLogic.generateInstallPlan(validToken, "123456", validName, settings(active = true))
            .scripts.single().source
        assertTrue(active.contains("/ip hotspot active find"))
        assertTrue(active.contains("tgActivePrev"))

        val daily = TelegramBotLogic.generateInstallPlan(validToken, "123456", validName, settings(daily = true))
            .scripts.single().source
        assertTrue(daily.contains("free-memory"))
        assertTrue(daily.contains("/ip hotspot active find"))
    }

    @Test
    fun `generated scripts have no broken string concatenation`() {
        val plan = TelegramBotLogic.generateInstallPlan(
            validToken, "123456", validName,
            settings(reboot = true, cpu = true, active = true, daily = true)
        )
        for (script in plan.scripts) {
            // Regression: the date/time fragment once produced
            // `"static" " . [date]` (missing dot) in every event script.
            assertFalse(script.name, script.source.contains("\" \" ."))
            assertTrue(script.name, script.source.contains(". [/system clock get date]"))
            assertTrue(script.name, script.source.contains(". [/system clock get time]"))
        }
    }

    @Test
    fun `card sold key never generates anything and is labelled unsupported`() {
        val plan = TelegramBotLogic.generateInstallPlan(
            validToken, "123456", validName, settings(sold = true)
        )
        assertTrue(plan.events.isEmpty())
        assertTrue(plan.scripts.isEmpty())
        assertTrue(plan.schedulers.isEmpty())
        assertEquals(4, plan.removeScriptNames.size)
        assertTrue(TelegramBotLogic.CARD_SOLD_UNSUPPORTED_REASON.contains("غير مفعّل"))
    }

    @Test
    fun `all keys on generates four events and no removals`() {
        val plan = TelegramBotLogic.generateInstallPlan(
            validToken, "@my_channel", validName,
            settings(reboot = true, cpu = true, active = true, daily = true, sold = true)
        )
        assertEquals(4, plan.events.size)
        assertEquals(4, plan.scripts.size)
        assertEquals(4, plan.schedulers.size)
        assertTrue(plan.removeScriptNames.isEmpty())
        assertTrue(plan.removeSchedulerNames.isEmpty())
        assertEquals(null, TelegramBotLogic.scriptInputError(validToken, "@my_channel", validName))
    }

    @Test
    fun `static message text is percent encoded for the telegram url`() {
        val encoded = TelegramBotLogic.urlEncodeText("a b\nc&d#e")
        assertEquals("a%20b%0Ac%26d%23e", encoded)
        val plan = TelegramBotLogic.generateInstallPlan(
            validToken, "123456", validName, settings(reboot = true, daily = true)
        )
        for (script in plan.scripts) {
            // No raw spaces inside the sendMessage text argument segments:
            // every static segment went through percent-encoding.
            assertFalse(script.source.contains("&text= "))
            assertTrue(script.source.contains("%20") || script.source.contains("%0A"))
        }
    }

    @Test
    fun `quote and newline injection in script inputs is rejected`() {
        val injections = listOf(
            Triple("\"; /system reboot; \"", "123456", validName),
            Triple("$validToken\n/system reboot", "123456", validName),
            Triple("123456789:AAE abcdefghijklmnopqrstuvwxyz012345", "123456", validName),
            Triple("not-a-token", "123456", validName),
            Triple(validToken, "123\"; /user add name=x; \"", validName),
            Triple(validToken, "123\n/system reboot", validName),
            Triple(validToken, "chat id", validName),
            Triple(validToken, "", validName),
            Triple(validToken, "123456", "bot\n/system reboot"),
            Triple(validToken, "123456", "bot\r/system reboot"),
            Triple(validToken, "123456", "bot \"quoted\""),
            Triple(validToken, "123456", "bot \$[/system reboot]"),
            Triple(validToken, "123456", ""),
        )
        for ((token, chatId, name) in injections) {
            assertTrue(
                "must reject token=$token chatId=$chatId name=$name",
                TelegramBotLogic.scriptInputError(token, chatId, name) != null
            )
            assertThrows(IllegalArgumentException::class.java) {
                TelegramBotLogic.generateInstallPlan(token, chatId, name, settings(reboot = true))
            }
        }
    }

    @Test
    fun `routerOsQuoted escapes quote backslash and dollar`() {
        assertEquals("\"plain\"", TelegramBotLogic.routerOsQuoted("plain"))
        assertEquals("\"a\\\"b\"", TelegramBotLogic.routerOsQuoted("a\"b"))
        assertEquals("\"a\\\\b\"", TelegramBotLogic.routerOsQuoted("a\\b"))
        assertEquals("\"a\\\$b\"", TelegramBotLogic.routerOsQuoted("a\$b"))
        assertThrows(IllegalArgumentException::class.java) {
            TelegramBotLogic.routerOsQuoted("a\nb")
        }
    }
}
