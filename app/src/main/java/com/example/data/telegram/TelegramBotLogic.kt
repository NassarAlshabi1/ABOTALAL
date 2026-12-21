package com.example.data.telegram


/**
 * Pure Telegram bot-state logic, separated from Android/OkHttp for unit tests.
 */
object TelegramBotLogic {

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

    /**
     * SHA-256 fingerprint of a token (hex, truncated). Lets async probe
     * results be matched to the token they were started for without keeping
     * or logging the token itself.
     */
    fun tokenFingerprint(token: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(token.trim().toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(16)
    }

    /** Identity captured when an async bot probe (test / fetch chats) starts. */
    data class ProbeCapture(val botId: String, val tokenFingerprint: String)

    fun captureProbe(botId: String, token: String): ProbeCapture =
        ProbeCapture(botId, tokenFingerprint(token))

    /**
     * A probe result may be published (connected flag, verified username,
     * chat candidates, persistence) only if the user is still looking at
     * the same bot with the same token as when the probe started. Editing
     * the token or switching bots mid-flight makes the result stale: it
     * must be dropped, never applied to the new token/bot.
     */
    fun isProbeStillCurrent(capture: ProbeCapture, currentBotId: String, currentToken: String): Boolean =
        capture.botId == currentBotId &&
            capture.tokenFingerprint == tokenFingerprint(currentToken)

    /**
     * When the saved token could not be decrypted, the UI holds a blank.
     * Persisting that blank (e.g. because the user edited the bot name)
     * would erase the stored ciphertext forever; it must be preserved
     * until the user explicitly enters a replacement token.
     */
    fun shouldPreserveStoredToken(tokenDecryptFailed: Boolean, currentToken: String): Boolean =
        tokenDecryptFailed && currentToken.isBlank()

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

    // ------------------------------------------------------------------
    // RouterOS script input validation + escaping (B08)
    //
    // Token / Chat ID / bot name used to be interpolated raw into RouterOS
    // source: a quote or newline could break out of the string/comment and
    // inject arbitrary RouterOS commands at install time. Every value is now
    // format-validated AND escaped for its RouterOS context; invalid input
    // is rejected with a user-facing reason instead of generating a script.
    // ------------------------------------------------------------------

    // BotFather tokens: numeric bot id, ':', then a URL-safe secret
    // (35 chars today; a range is allowed so a length change at Telegram
    // does not brick valid tokens, while quotes/spaces/slashes stay banned).
    private val BOT_TOKEN_REGEX = Regex("""^\d{5,16}:[A-Za-z0-9_-]{30,64}$""")

    // Numeric chat id (negative for groups/channels) or @channelusername,
    // the two forms the Telegram Bot API accepts as chat_id.
    private val CHAT_ID_REGEX = Regex("""^(-?[1-9]\d{0,19}|@[A-Za-z][A-Za-z0-9_]{4,31})$""")

    private val BOT_USERNAME_REGEX = Regex("""^[A-Za-z][A-Za-z0-9_]{4,31}$""")

    fun isValidBotToken(token: String): Boolean = BOT_TOKEN_REGEX.matches(token.trim())

    fun isValidChatId(chatId: String): Boolean = CHAT_ID_REGEX.matches(chatId.trim())

    fun isValidBotUsername(username: String): Boolean =
        BOT_USERNAME_REGEX.matches(username.removePrefix("@").trim())

    /**
     * Bot display name is written into a RouterOS comment line. It must be a
     * single line of plain text: no newline/control characters (comment
     * break-out), no quote/backslash/`$`/`[`/`]`/`{`/`}`/`;`/`#` (string or
     * command syntax if the name is ever reused in code context).
     */
    fun isValidBotName(name: String): Boolean {
        val clean = name.trim()
        if (clean.isEmpty() || clean.length > 64) return false
        return clean.none { ch ->
            ch.isISOControl() || ch in "\"\\$[]{};#"
        }
    }

    /**
     * Validates the three script inputs. Returns an Arabic user-facing error
     * describing the first problem, or null when a script may be generated.
     */
    fun scriptInputError(token: String, chatId: String, botName: String): String? = when {
        !isValidBotToken(token) ->
            "صيغة توكن البوت غير صحيحة. انسخ التوكن كاملًا من BotFather كما هو (أرقام ثم : ثم حروف)، دون مسافات أو علامات اقتباس."
        !isValidChatId(chatId) ->
            "صيغة Chat ID غير صحيحة. أدخل معرفًا رقميًا (قد يبدأ بـ - للمجموعات والقنوات) أو @اسم_قناة، دون علامات اقتباس أو مسافات."
        !isValidBotName(botName) ->
            "اسم البوت غير صالح للسكربت. استخدم اسمًا من سطر واحد دون علامات اقتباس أو رموز مثل \$ أو [ ] أو ; أو #."
        else -> null
    }

    /**
     * Escapes [value] as a RouterOS double-quoted string literal (including
     * the surrounding quotes). Backslash, quote and `$` (variable/command
     * substitution) are escaped; control characters are rejected outright
     * because RouterOS source must stay single-line per statement here.
     */
    fun routerOsQuoted(value: String): String {
        require(value.none { it.isISOControl() }) {
            "قيمة تحتوي أحرف تحكم لا يمكن وضعها بأمان في سكربت RouterOS."
        }
        val escaped = buildString(value.length + 2) {
            append('"')
            for (ch in value) {
                when (ch) {
                    '\\' -> append("\\\\")
                    '"' -> append("\\\"")
                    '$' -> append("\\$")
                    else -> append(ch)
                }
            }
            append('"')
        }
        return escaped
    }

    /**
     * Generates the RouterOS notification script from validated, escaped
     * inputs. Throws [IllegalArgumentException] with the [scriptInputError]
     * message when any input is malformed — a script is never produced from
     * unvalidated values.
     */
    fun generateRouterOsScript(token: String, chatId: String, botName: String): String {
        scriptInputError(token, chatId, botName)?.let { throw IllegalArgumentException(it) }
        val cleanToken = token.trim()
        val cleanChatId = chatId.trim()
        val cleanName = botName.trim()
        return """
# ====================================================
# NetCraft - سكربت إشعارات تيليجرام للمايكروتك
# البوت: $cleanName
# ====================================================
:global botToken ${routerOsQuoted(cleanToken)};
:global chatId ${routerOsQuoted(cleanChatId)};

# دالة إرسال التنبيه
:global sendTelegram do={
    :local text [%0];
    :local url ("https://api.telegram.org/bot" . ${'$'}botToken . "/sendMessage?chat_id=" . ${'$'}chatId . "&parse_mode=HTML&text=" . ${'$'}text);
    /tool fetch url=${'$'}url mode=https keep-result=no;
}

# تنبيه تشغيل السيرفر
${'$'}sendTelegram "🔔%0A<b>[NetCraft]</b>%0Aتم تشغيل راوتر المايكروتك بنجاح!%0Aالتاريخ: ${'$'}[/system clock get date]%0Aالوقت: ${'$'}[/system clock get time]";
        """.trimIndent()
    }
}
