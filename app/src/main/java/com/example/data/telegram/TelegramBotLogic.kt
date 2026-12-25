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
            .mapNotNull { group -> group.maxByOrNull { it.lastSeenEpochSeconds } }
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

    // ------------------------------------------------------------------
    // Event notifications actually installed on the router.
    //
    // Each enabled toggle becomes ONE self-contained RouterOS v6 script
    // plus ONE /system/scheduler entry with the narrow policy "read,test"
    // (read state + /tool fetch; no write/policy/reboot/file/password).
    // Intervals are conservative for a weak CPU: CPU every 10m with a 1h
    // alert cooldown, hotspot-active count every 5m (one message per
    // interval at most), daily summary once at 23:55, reboot once at
    // startup (waiting for a default route, then bounded fetch retries).
    //
    // "New card sold" is deliberately NOT implemented: RouterOS exposes no
    // sale event, and polling User Manager to guess sales from count
    // changes would mislabel card creation/cleanup as sales and load a
    // weak router. The UI marks that toggle explicitly as not enabled.
    // ------------------------------------------------------------------

    const val SCRIPT_POLICY = "read,test"
    const val CPU_THRESHOLD_PERCENT = 90
    const val CARD_SOLD_UNSUPPORTED_REASON =
        "غير مفعّل: لا يوفّر RouterOS حدث بيع كرت، واستنتاج البيع من تغيّر عدد الكروت قد يخلط الإنشاء أو التنظيف بالبيع ويحمّل راوتراً ضعيفاً باستطلاع متكرر."

    enum class TelegramEvent(
        val scriptName: String,
        val schedulerName: String,
        val startTime: String,
        val interval: String,
        val arabicLabel: String,
        val scheduleLabel: String,
    ) {
        SERVER_REBOOT(
            "telegram_notify", "telegram_sched_reboot", "startup", "0s",
            "إعادة تشغيل الراوتر", "عند كل إقلاع (بعد ظهور المسار الافتراضي، بمهلة قصوى دقيقتين)"
        ),
        HIGH_CPU(
            "telegram_cpu", "telegram_sched_cpu", "00:00:00", "10m",
            "ارتفاع المعالج فوق $CPU_THRESHOLD_PERCENT%", "فحص كل 10 دقائق، وتنبيه واحد كحد أقصى كل ساعة"
        ),
        NEW_ACTIVE_USER(
            "telegram_active", "telegram_sched_active", "00:00:00", "5m",
            "زيادة مستخدمي Hotspot النشطين", "فحص العدد كل 5 دقائق، ورسالة واحدة كحد أقصى في كل فحص"
        ),
        DAILY_SUMMARY(
            "telegram_daily", "telegram_sched_daily", "23:55:00", "1d",
            "ملخص يومي لحالة الراوتر", "مرة يومياً الساعة 23:55 بتوقيت الراوتر"
        ),
    }

    data class ScriptSpec(val name: String, val source: String)
    data class SchedulerSpec(
        val name: String,
        val startTime: String,
        val interval: String,
        val onEvent: String,
    )

    /**
     * Everything an install writes to the router, plus the known
     * NetCraft script/scheduler names it must remove because their event
     * is now disabled. Nothing outside these names is ever touched.
     */
    data class InstallPlan(
        val events: List<TelegramEvent>,
        val scripts: List<ScriptSpec>,
        val schedulers: List<SchedulerSpec>,
        val removeScriptNames: List<String>,
        val removeSchedulerNames: List<String>,
    ) {
        /** Arabic lines for the pre-write confirmation dialog. */
        fun describe(): List<String> {
            val lines = mutableListOf<String>()
            if (events.isEmpty()) {
                lines += "لا أحداث مفعّلة: سيُزال أي سكربت/مجدول إشعارات NetCraft موجود على الراوتر."
            }
            events.forEach { e ->
                lines += "• ${e.arabicLabel}: سكربت ${e.scriptName} + مجدول ${e.schedulerName} (${e.scheduleLabel})"
            }
            if (removeSchedulerNames.isNotEmpty() || removeScriptNames.isNotEmpty()) {
                lines += "• إزالة عناصر الأحداث المعطّلة: " +
                    (removeSchedulerNames + removeScriptNames).joinToString("، ")
            }
            lines += "• الصلاحية لكل سكربت ومجدول: $SCRIPT_POLICY فقط (قراءة + إرسال fetch)، دون كتابة إعدادات أو إعادة تشغيل."
            lines += "• يحتوي كل سكربت على توكن البوت بنص صريح داخل الراوتر؛ من يملك صلاحية قراءة السكربتات على الراوتر يستطيع رؤيته."
            return lines
        }

        /** All script sources concatenated (for masked preview / copy). */
        fun combinedSource(): String =
            scripts.joinToString("\n\n") { "# ===== ${it.name} =====\n${it.source}" }
    }

    fun enabledEvents(settings: com.example.data.model.TelegramNotificationSettings): List<TelegramEvent> =
        buildList {
            // notifyNewCardSold intentionally excluded; see reason above.
            if (settings.notifyServerReboot) add(TelegramEvent.SERVER_REBOOT)
            if (settings.notifyHighCpu) add(TelegramEvent.HIGH_CPU)
            if (settings.notifyNewActiveUser) add(TelegramEvent.NEW_ACTIVE_USER)
            if (settings.notifyDailySummary) add(TelegramEvent.DAILY_SUMMARY)
        }

    /**
     * Percent-encodes static message text (UTF-8) for the Telegram URL
     * query. Dynamic RouterOS values appended in the script are limited
     * to dates/times/numbers, which need no encoding; no user-controlled
     * string is ever concatenated unencoded.
     */
    fun urlEncodeText(text: String): String {
        val sb = StringBuilder()
        for (byte in text.toByteArray(Charsets.UTF_8)) {
            val b = byte.toInt() and 0xFF
            val ch = b.toChar()
            if (ch in 'A'..'Z' || ch in 'a'..'z' || ch in '0'..'9' || ch in "-_.~") {
                sb.append(ch)
            } else {
                sb.append('%').append("%02X".format(b))
            }
        }
        return sb.toString()
    }

    private fun enc(text: String): String = urlEncodeText(text)

    /**
     * Builds the install plan from validated, escaped inputs. Throws
     * [IllegalArgumentException] with the [scriptInputError] message when
     * any input is malformed — scripts are never produced from
     * unvalidated values.
     */
    fun generateInstallPlan(
        token: String,
        chatId: String,
        botName: String,
        settings: com.example.data.model.TelegramNotificationSettings,
    ): InstallPlan {
        scriptInputError(token, chatId, botName)?.let { throw IllegalArgumentException(it) }
        val cleanToken = token.trim()
        val cleanChatId = chatId.trim()
        val cleanName = botName.trim()
        val events = enabledEvents(settings)
        val scripts = events.map { event ->
            ScriptSpec(event.scriptName, eventScript(event, cleanToken, cleanChatId, cleanName))
        }
        val schedulers = events.map { event ->
            SchedulerSpec(event.schedulerName, event.startTime, event.interval, event.scriptName)
        }
        val disabled = TelegramEvent.entries.filter { it !in events }
        return InstallPlan(
            events = events,
            scripts = scripts,
            schedulers = schedulers,
            removeScriptNames = disabled.map { it.scriptName },
            removeSchedulerNames = disabled.map { it.schedulerName },
        )
    }

    private fun eventScript(
        event: TelegramEvent,
        token: String,
        chatId: String,
        botName: String,
    ): String {
        // Shared sender: token/chat passed as arguments (no reliance on
        // outer-scope capture), bounded retries so a dead WAN cannot spin
        // a weak CPU forever.
        val header = """
# NetCraft Telegram: ${event.arabicLabel}
# البوت: $botName
:local tgToken ${routerOsQuoted(token)};
:local tgChat ${routerOsQuoted(chatId)};
:local tgSend do={
    :local url ("https://api.telegram.org/bot" . ${'$'}1 . "/sendMessage?chat_id=" . ${'$'}2 . "&text=" . ${'$'}3);
    :local tries 0;
    :local sent false;
    :while ((${ '$'}sent = false) && (${ '$'}tries < 3)) do={
        :do {
            /tool fetch url=${'$'}url mode=https keep-result=no;
            :set sent true;
        } on-error={
            :set tries (${'$'}tries + 1);
            :delay 15s;
        }
    }
}
""".trimIndent()
        // Concatenation fragment: every use is `"static" $now ...`, so it
        // must start with the `.` operator, not a quote.
        val now = ". [/system clock get date] . \"%20\" . [/system clock get time]"
        val body = when (event) {
            TelegramEvent.SERVER_REBOOT -> """
# Startup runs before interfaces/WAN are ready: wait (bounded) for a
# default route, then send with the sender's own bounded retries.
:local tries 0;
:while (([:len [/ip route find where dst-address=0.0.0.0/0]] = 0) && (${'$'}tries < 24)) do={
    :delay 5s;
    :set tries (${'$'}tries + 1);
}
${'$'}tgSend ${'$'}tgToken ${'$'}tgChat ("${enc("🔔 [NetCraft]\nتم إقلاع راوتر المايكروتك.\nالوقت: ")}" $now . "${enc("\nمدة التشغيل: ")}" . [/system resource get uptime]);
""".trimIndent()
            TelegramEvent.HIGH_CPU -> """
:global tgCpuLastAlert;
:local cpu [/system resource get cpu-load];
:local uptime [/system resource get uptime];
:if ((${ '$'}cpu > $CPU_THRESHOLD_PERCENT) && (([:typeof ${'$'}tgCpuLastAlert] = "nothing") || ((${ '$'}uptime - ${'$'}tgCpuLastAlert) > 1h))) do={
    ${'$'}tgSend ${'$'}tgToken ${'$'}tgChat ("${enc("⚠️ [NetCraft]\nارتفاع استهلاك المعالج إلى ")}" . ${'$'}cpu . "${enc("%\nالوقت: ")}" $now);
    :set tgCpuLastAlert ${'$'}uptime;
}
""".trimIndent()
            TelegramEvent.NEW_ACTIVE_USER -> """
:global tgActivePrev;
:local cur -1;
:do { :set cur [:len [/ip hotspot active find]]; } on-error={ :set cur -1; }
:if (${ '$'}cur >= 0) do={
    :if ([:typeof ${'$'}tgActivePrev] != "nothing") do={
        :if (${ '$'}cur > ${'$'}tgActivePrev) do={
            ${'$'}tgSend ${'$'}tgToken ${'$'}tgChat ("${enc("👤 [NetCraft]\nزاد عدد مستخدمي Hotspot النشطين بمقدار ")}" . (${'$'}cur - ${'$'}tgActivePrev) . "${enc("\nالعدد الحالي: ")}" . ${'$'}cur . "${enc("\nالوقت: ")}" $now);
        }
    }
    :set tgActivePrev ${'$'}cur;
}
""".trimIndent()
            TelegramEvent.DAILY_SUMMARY -> """
:local active -1;
:do { :set active [:len [/ip hotspot active find]]; } on-error={ :set active -1; }
${'$'}tgSend ${'$'}tgToken ${'$'}tgChat ("${enc("📊 [NetCraft] ملخص يومي لحالة الراوتر\nالوقت: ")}" $now . "${enc("\nمدة التشغيل: ")}" . [/system resource get uptime] . "${enc("\nالمعالج: ")}" . [/system resource get cpu-load] . "${enc("%\nالذاكرة الحرة (بايت): ")}" . [/system resource get free-memory] . "${enc("\nمستخدمو Hotspot النشطون: ")}" . ${'$'}active);
""".trimIndent()
        }
        return header + "\n" + body + "\n"
    }
}
