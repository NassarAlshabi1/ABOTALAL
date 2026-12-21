package com.example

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

    @Test
    fun `script is generated only from validated inputs`() {
        val script = TelegramBotLogic.generateRouterOsScript(validToken, "-1001234567890", validName)
        assertTrue(script.contains(":global botToken \"$validToken\";"))
        assertTrue(script.contains(":global chatId \"-1001234567890\";"))
        assertTrue(script.contains("# البوت: $validName"))
        assertEquals(null, TelegramBotLogic.scriptInputError(validToken, "@my_channel", validName))
        assertTrue(TelegramBotLogic.isValidChatId("123456789"))
        assertFalse(TelegramBotLogic.isValidChatId("0"))
    }

    @Test
    fun `quote and newline injection in script inputs is rejected`() {
        val injections = listOf(
            // token break-out attempts
            Triple("\"; /system reboot; \"", "123456", validName),
            Triple("$validToken\n/system reboot", "123456", validName),
            Triple("123456789:AAE abcdefghijklmnopqrstuvwxyz012345", "123456", validName),
            Triple("not-a-token", "123456", validName),
            // chat id break-out attempts
            Triple(validToken, "123\"; /user add name=x; \"", validName),
            Triple(validToken, "123\n/system reboot", validName),
            Triple(validToken, "chat id", validName),
            Triple(validToken, "", validName),
            // bot name comment break-out attempts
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
                TelegramBotLogic.generateRouterOsScript(token, chatId, name)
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
