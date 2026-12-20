package com.example

import com.example.util.TelegramBotLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
}
