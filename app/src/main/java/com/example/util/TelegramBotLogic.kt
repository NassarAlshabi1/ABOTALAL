package com.example.util

/**
 * Pure Telegram bot-state logic, separated from Android/OkHttp for unit tests.
 */
internal object TelegramBotLogic {

    /** Masks a secret for previews; never reveals any part of the real value. */
    fun maskSecret(secret: String): String = if (secret.isBlank()) "" else "••••••••"

    fun maskSecretIn(text: String, secret: String): String =
        if (secret.isBlank()) text else text.replace(secret, maskSecret(secret))

    data class BotIdentity(val isConnected: Boolean, val botUsername: String)

    /**
     * Editing the token invalidates any previous verification: the connected
     * check and the verified username belong to the old token only.
     */
    fun onTokenEdited(previousToken: String, newToken: String, current: BotIdentity): BotIdentity =
        if (newToken == previousToken) current else BotIdentity(isConnected = false, botUsername = "")

    /** One chat seen in getUpdates, as a candidate for explicit user selection. */
    data class ChatCandidate(
        val chatId: String,
        val title: String,
        val type: String,
        val username: String,
        /** Unix seconds of the most recent update from this chat. */
        val lastSeenEpochSeconds: Long,
    ) {
        val displayName: String
            get() = when {
                title.isNotBlank() -> title
                username.isNotBlank() -> "@$username"
                else -> chatId
            }
    }

    /**
     * Dedupes candidates by chat id keeping the most recent sighting, newest
     * first. Selection is always explicit in the UI; nothing is auto-picked.
     */
    fun dedupeCandidates(candidates: List<ChatCandidate>): List<ChatCandidate> =
        candidates
            .filter { it.chatId.isNotBlank() && it.chatId != "0" }
            .groupBy { it.chatId }
            .values
            .map { group -> group.maxByOrNull { it.lastSeenEpochSeconds }!! }
            .sortedByDescending { it.lastSeenEpochSeconds }

    /**
     * Test message reflecting the actual router connection state at send time,
     * never a fixed "connected and stable" claim.
     */
    fun buildTestMessage(
        routerConnected: Boolean,
        routerLabel: String?,
        botUsername: String,
        timestamp: String,
    ): String {
        val routerLine = if (routerConnected) {
            "📡 <b>الراوتر:</b> متصل بالتطبيق الآن${routerLabel?.let { " ($it)" } ?: ""}"
        } else {
            "📡 <b>الراوتر:</b> غير متصل بالتطبيق حاليًا — هذه الرسالة تختبر بوت Telegram فقط ولا تثبت حالة الراوتر"
        }
        val botLine = if (botUsername.isNotBlank()) {
            "\n🤖 <b>البوت:</b> @${botUsername.removePrefix("@")}"
        } else {
            ""
        }
        return """
            🚀 <b>[NetCraft] - تجربة الاتصال بالبوت</b>
            ━━━━━━━━━━━━━━━━━━━━
            ✅ وصلت هذه الرسالة من تطبيق إدارة شبكات المايكروتك إلى المحادثة المحددة.
            $routerLine$botLine
            ⏰ <b>التاريخ:</b> $timestamp
            ━━━━━━━━━━━━━━━━━━━━
        """.trimIndent()
    }
}
