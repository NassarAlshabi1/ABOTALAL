package com.example.data.telegram

import com.example.core.common.AppDispatchers

import androidx.core.net.toUri
import androidx.core.content.edit

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.model.TelegramBotItem
import com.example.data.model.TelegramNotificationSettings
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import com.example.core.security.CryptoManager
import com.example.core.network.HttpClients
import com.example.core.telemetry.OperationTelemetry
import kotlinx.coroutines.CancellationException

object TelegramHelper {
    private const val PREFS_NAME = "netcraft_telegram_prefs"
    private const val KEY_BOTS_JSON = "saved_bots_json"
    private const val KEY_SETTINGS_JSON = "notification_settings_json"

    // The bot token travels in the URL path, which OkHttp does not
    // know is a secret: never follow a redirect with it (same policy
    // as the AI and RADIUS clients).
    private val httpClient = HttpClients.base.newBuilder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    /** Telegram replies are small JSON; cap them like AI replies. */
    private const val MAX_RESPONSE_BYTES = 1024 * 1024

    private fun readBodyCapped(response: okhttp3.Response): String =
        HttpClients.readBodyCapped(
            response, MAX_RESPONSE_BYTES,
            "رد تيليجرام تجاوز حد الحجم الآمن (1MB)؛ لم تُعرض بيانات جزئية",
        )

    /** Parses a Telegram JSON reply, classifying redirects and
     *  non-JSON bodies (proxy HTML etc.) by status instead of letting
     *  a JSONException quote the body back to the user. */
    private fun readJson(response: okhttp3.Response): JSONObject {
        if (response.code in 300..399) {
            throw java.io.IOException(
                "خوادم تيليجرام ردت بإعادة توجيه (${response.code}) ولم تُتبع حمايةً للتوكن"
            )
        }
        val body = readBodyCapped(response)
        return try {
            JSONObject(body)
        } catch (e: org.json.JSONException) {
            throw java.io.IOException(
                when (response.code) {
                    401, 404 -> "رفض تيليجرام الطلب (${response.code})؛ تحقق من التوكن"
                    429 -> "تيليجرام يحدّ الطلبات مؤقتاً (429)؛ انتظر ثم أعد المحاولة"
                    in 500..599 -> "خطأ داخل خوادم تيليجرام (${response.code})؛ أعد المحاولة لاحقاً"
                    else -> "رد غير مفهوم من تيليجرام (${response.code})"
                }
            )
        }
    }

    /** Result of a getMe probe; [botUsername] is set only on success. */
    data class BotProbeResult(
        val ok: Boolean,
        val botUsername: String,
        val message: String,
    )

    /** Result of a getUpdates chat-candidate fetch. */
    data class ChatCandidatesResult(
        val ok: Boolean,
        val candidates: List<TelegramBotLogic.ChatCandidate>,
        val message: String,
    )

    suspend fun testBot(token: String): Pair<Boolean, String> {
        val result = testBotDetailed(token)
        return Pair(result.ok, result.message)
    }

    /**
     * Test connection to Telegram Bot API with getMe, returning the verified
     * bot username so the UI can persist it and open the right chat.
     */
    suspend fun testBotDetailed(token: String): BotProbeResult = withContext(AppDispatchers.io) {
        val operationId = OperationTelemetry.newOperationId()
        val startedAt = OperationTelemetry.elapsedRealtime()
        val cleanToken = token.trim()
        if (cleanToken.isBlank()) {
            recordTelegramResult(operationId, OperationTelemetry.Operation.TELEGRAM_PROBE, startedAt, false, OperationTelemetry.ErrorClass.VALIDATION)
            return@withContext BotProbeResult(false, "", "الرجاء إدخال توكن البوت (Bot Token)")
        }
        if (!TelegramBotLogic.isValidBotToken(cleanToken)) {
            recordTelegramResult(operationId, OperationTelemetry.Operation.TELEGRAM_PROBE, startedAt, false, OperationTelemetry.ErrorClass.VALIDATION)
            return@withContext BotProbeResult(false, "", "صيغة توكن البوت غير صحيحة. انسخ التوكن كاملًا من BotFather كما هو، دون مسافات أو علامات اقتباس.")
        }
        try {
            val url = "https://api.telegram.org/bot$cleanToken/getMe"
            val request = Request.Builder().url(url).get().build()
            val result = HttpClients.executeCancellable(httpClient.newCall(request)) { response ->
                val json = readJson(response)
                if (json.optBoolean("ok")) {
                    val bot = json.getJSONObject("result")
                    val username = bot.optString("username", "bot")
                    val firstName = bot.optString("first_name", "Telegram Bot")
                    BotProbeResult(true, username, "متصل بنجاح! اسم البوت: @$username ($firstName)")
                } else {
                    BotProbeResult(false, "", "فشل الاتصال بالبوت: ${json.optString("description", "التوكن غير صحيح")}")
                }
            }
            recordTelegramResult(operationId, OperationTelemetry.Operation.TELEGRAM_PROBE, startedAt, result.ok, if (result.ok) null else OperationTelemetry.ErrorClass.AUTHENTICATION)
            result
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            recordTelegramResult(operationId, OperationTelemetry.Operation.TELEGRAM_PROBE, startedAt, false, OperationTelemetry.classify(e))
            BotProbeResult(false, "", "تعذر الاتصال بخوادم تيليجرام: ${e.localizedMessage ?: "خطأ في الشبكة"}")
        }
    }

    /**
     * Fetches recent chats from getUpdates as candidates for explicit user
     * selection. Never picks one silently: the caller must show the list and
     * confirm before overwriting a saved Chat ID.
     */
    suspend fun fetchChatCandidates(token: String): ChatCandidatesResult = withContext(AppDispatchers.io) {
        val operationId = OperationTelemetry.newOperationId()
        val startedAt = OperationTelemetry.elapsedRealtime()
        val cleanToken = token.trim()
        if (cleanToken.isBlank()) {
            recordTelegramResult(operationId, OperationTelemetry.Operation.TELEGRAM_PROBE, startedAt, false, OperationTelemetry.ErrorClass.VALIDATION)
            return@withContext ChatCandidatesResult(false, emptyList(), "الرجاء إدخال التوكن أولاً")
        }
        if (!TelegramBotLogic.isValidBotToken(cleanToken)) {
            recordTelegramResult(operationId, OperationTelemetry.Operation.TELEGRAM_PROBE, startedAt, false, OperationTelemetry.ErrorClass.VALIDATION)
            return@withContext ChatCandidatesResult(false, emptyList(), "صيغة توكن البوت غير صحيحة. انسخ التوكن كاملًا من BotFather كما هو، دون مسافات أو علامات اقتباس.")
        }
        try {
            val url = "https://api.telegram.org/bot$cleanToken/getUpdates?limit=50"
            val request = Request.Builder().url(url).get().build()
            val result = HttpClients.executeCancellable(httpClient.newCall(request)) { response ->
                val json = readJson(response)
                if (!json.optBoolean("ok")) {
                    ChatCandidatesResult(false, emptyList(), json.optString("description", "خطأ في التوكن"))
                } else {
                    val candidates = parseChatCandidates(json.optJSONArray("result") ?: JSONArray())
                    if (candidates.isEmpty()) {
                        ChatCandidatesResult(false, emptyList(), "لم يتم العثور على محادثات. أرسل رسالة للبوت ثم حاول ثانية.")
                    } else {
                        ChatCandidatesResult(true, candidates, "تم العثور على ${candidates.size} محادثة؛ اختر المحادثة الصحيحة.")
                    }
                }
            }
            recordTelegramResult(operationId, OperationTelemetry.Operation.TELEGRAM_PROBE, startedAt, result.ok, if (result.ok) null else OperationTelemetry.ErrorClass.UNKNOWN)
            result
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            recordTelegramResult(operationId, OperationTelemetry.Operation.TELEGRAM_PROBE, startedAt, false, OperationTelemetry.classify(e))
            ChatCandidatesResult(false, emptyList(), "خطأ أثناء جلب المحادثات: ${e.localizedMessage ?: "خطأ في الشبكة"}")
        }
    }

    internal fun parseChatCandidates(updates: JSONArray): List<TelegramBotLogic.ChatCandidate> {
        val found = mutableListOf<TelegramBotLogic.ChatCandidate>()
        for (i in 0 until updates.length()) {
            val update = updates.optJSONObject(i) ?: continue
            val message = update.optJSONObject("message")
                ?: update.optJSONObject("edited_message")
                ?: update.optJSONObject("channel_post")
                ?: update.optJSONObject("my_chat_member")
                ?: continue
            val chat = message.optJSONObject("chat") ?: continue
            val id = chat.optLong("id", 0L)
            if (id == 0L) continue
            val title = chat.optString("title").ifBlank {
                listOf(chat.optString("first_name"), chat.optString("last_name"))
                    .filter { it.isNotBlank() }.joinToString(" ")
            }
            found += TelegramBotLogic.ChatCandidate(
                chatId = id.toString(),
                title = title,
                type = chat.optString("type"),
                username = chat.optString("username"),
                lastSeenEpochSeconds = message.optLong("date", 0L),
            )
        }
        return TelegramBotLogic.dedupeCandidates(found)
    }

    /** Send test or notification message to the Telegram chat. */
    suspend fun sendMessage(token: String, chatId: String, text: String): Pair<Boolean, String> = withContext(AppDispatchers.io) {
        val operationId = OperationTelemetry.newOperationId()
        val startedAt = OperationTelemetry.elapsedRealtime()
        val cleanToken = token.trim()
        val cleanChatId = chatId.trim()
        if (cleanToken.isBlank() || cleanChatId.isBlank()) {
            recordTelegramResult(operationId, OperationTelemetry.Operation.TELEGRAM_SEND, startedAt, false, OperationTelemetry.ErrorClass.VALIDATION)
            return@withContext Pair(false, "الرجاء التأكد من تعبئة التوكن ومعرف الشات (Chat ID)")
        }
        if (!TelegramBotLogic.isValidBotToken(cleanToken)) {
            recordTelegramResult(operationId, OperationTelemetry.Operation.TELEGRAM_SEND, startedAt, false, OperationTelemetry.ErrorClass.VALIDATION)
            return@withContext Pair(false, "صيغة توكن البوت غير صحيحة. انسخ التوكن كاملًا من BotFather كما هو، دون مسافات أو علامات اقتباس.")
        }
        if (!TelegramBotLogic.isValidChatId(cleanChatId)) {
            recordTelegramResult(operationId, OperationTelemetry.Operation.TELEGRAM_SEND, startedAt, false, OperationTelemetry.ErrorClass.VALIDATION)
            return@withContext Pair(false, "صيغة Chat ID غير صحيحة. أدخل معرفًا رقميًا (قد يبدأ بـ - للمجموعات والقنوات) أو @اسم_قناة.")
        }
        try {
            val url = "https://api.telegram.org/bot$cleanToken/sendMessage"
            val jsonPayload = JSONObject().apply {
                put("chat_id", cleanChatId)
                put("text", text)
                put("parse_mode", "HTML")
            }
            val body = jsonPayload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder().url(url).post(body).build()
            val result = HttpClients.executeCancellable(httpClient.newCall(request)) { response ->
                val json = readJson(response)
                if (json.optBoolean("ok")) Pair(true, "تم إرسال الرسالة إلى تليجرام بنجاح! 🚀")
                else Pair(false, "فشل الإرسال: ${json.optString("description", "فشل الإرسال")}")
            }
            recordTelegramResult(operationId, OperationTelemetry.Operation.TELEGRAM_SEND, startedAt, result.first, if (result.first) null else OperationTelemetry.ErrorClass.UNKNOWN)
            result
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            recordTelegramResult(operationId, OperationTelemetry.Operation.TELEGRAM_SEND, startedAt, false, OperationTelemetry.classify(e))
            Pair(false, "خطأ في الاتصال بتيليجرام: ${e.localizedMessage ?: "خطأ في الشبكة"}")
        }
    }

    private fun recordTelegramResult(
        operationId: String,
        operation: OperationTelemetry.Operation,
        startedAt: Long,
        success: Boolean,
        errorClass: OperationTelemetry.ErrorClass?
    ) {
        OperationTelemetry.record(
            event = OperationTelemetry.Event.TELEGRAM_REQUEST_RESULT,
            operation = operation,
            operationId = operationId,
            outcome = if (success) OperationTelemetry.Outcome.SUCCESS else OperationTelemetry.Outcome.FAILURE,
            errorClass = errorClass,
            transport = OperationTelemetry.Transport.HTTPS,
            durationMs = OperationTelemetry.elapsedRealtime() - startedAt
        )
    }

    /**
     * Generate RouterOS MikroTik Script to send alerts directly from Router.
     *
     * Inputs are format-validated and escaped by [TelegramBotLogic] (B08):
     * a quote/newline in token, Chat ID or bot name can no longer break out
     * of its RouterOS string/comment and inject commands. Throws
     * [IllegalArgumentException] with an Arabic reason on invalid input;
     * callers that render UI should check
     * [TelegramBotLogic.scriptInputError] first and show it instead.
     */
    fun generateInstallPlan(
        token: String,
        chatId: String,
        botName: String,
        settings: TelegramNotificationSettings,
    ): TelegramBotLogic.InstallPlan =
        TelegramBotLogic.generateInstallPlan(token, chatId, botName, settings)

    /**
     * Open bot in Telegram app via intent
     */
    /**
     * Opens the verified bot chat. Returns false without opening anything
     * when the username is unknown (never silently opens BotFather) or when
     * no app can handle the link.
     */
    fun openBotInTelegram(context: Context, botUsername: String): Boolean {
        val cleanUser = botUsername.removePrefix("@").trim()
        if (!TelegramBotLogic.isValidBotUsername(cleanUser)) return false
        val intent = Intent(Intent.ACTION_VIEW, ("https://t.me/$cleanUser").toUri()).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        return try {
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }
    }

    // Persistence (bot tokens encrypted at rest via CryptoManager/Android Keystore)
    fun loadSavedBots(context: Context): List<TelegramBotItem> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val jsonStr = prefs.getString(KEY_BOTS_JSON, null) ?: return defaultInitialBots()
        val list = mutableListOf<TelegramBotItem>()
        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                // Strict decrypt: a corrupt saved token is an explicit
                // state (tokenDecryptFailed), not a silent blank, and the
                // bot must not claim to be connected with it.
                val decrypted = CryptoManager.decryptStrict(obj.optString("token"))
                list.add(
                    TelegramBotItem(
                        id = obj.optString("id"),
                        name = obj.optString("name"),
                        token = decrypted.getOrDefault(""),
                        chatId = obj.optString("chatId"),
                        isDefault = obj.optBoolean("isDefault"),
                        isConnected = obj.optBoolean("isConnected") && decrypted.isSuccess,
                        botUsername = obj.optString("botUsername"),
                        tokenDecryptFailed = decrypted.isFailure
                    )
                )
            }
        } catch (e: Exception) {
            // Unparseable stored JSON: keep a raw backup before any later
            // save overwrites it, so the bots are recoverable by hand.
            backupCorruptValue(prefs, KEY_BOTS_JSON, jsonStr)
            return defaultInitialBots()
        }
        return if (list.isEmpty()) defaultInitialBots() else list
    }

    fun saveBots(context: Context, bots: List<TelegramBotItem>): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        // Raw stored tokens by bot id, so a token that failed to decrypt
        // can be preserved verbatim instead of being erased by a blank.
        val storedRawTokens = readStoredRawTokens(prefs)
        val array = JSONArray()
        bots.forEach { bot ->
            val encryptedToken = if (
                TelegramBotLogic.shouldPreserveStoredToken(bot.tokenDecryptFailed, bot.token)
            ) {
                // No explicit replacement entered: keep the ciphertext.
                storedRawTokens[bot.id] ?: ""
            } else {
                CryptoManager.encrypt(bot.token)
            }
            if (encryptedToken == null) {
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.CRYPTO_RESULT,
                    operation = OperationTelemetry.Operation.CRYPTO_ENCRYPT,
                    outcome = OperationTelemetry.Outcome.FAILURE,
                    errorClass = OperationTelemetry.ErrorClass.CRYPTO
                )
                return false
            }
            val obj = JSONObject().apply {
                put("id", bot.id)
                put("name", bot.name)
                put("token", encryptedToken)
                put("chatId", bot.chatId)
                put("isDefault", bot.isDefault)
                put("isConnected", bot.isConnected)
                put("botUsername", bot.botUsername)
            }
            array.put(obj)
        }
        prefs.edit { putString(KEY_BOTS_JSON, array.toString()) }
        return true
    }

    private fun readStoredRawTokens(
        prefs: android.content.SharedPreferences
    ): Map<String, String> {
        val jsonStr = prefs.getString(KEY_BOTS_JSON, null) ?: return emptyMap()
        return try {
            val array = JSONArray(jsonStr)
            buildMap {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    put(obj.optString("id"), obj.optString("token"))
                }
            }
        } catch (e: Exception) {
            backupCorruptValue(prefs, KEY_BOTS_JSON, jsonStr)
            emptyMap()
        }
    }

    /** Stashes an unparseable stored value under `<key>_corrupt_backup`
     *  (first corrupt copy wins) before it can be overwritten. */
    private fun backupCorruptValue(
        prefs: android.content.SharedPreferences,
        key: String,
        raw: String
    ) {
        val backupKey = key + "_corrupt_backup"
        if (!prefs.contains(backupKey)) {
            prefs.edit { putString(backupKey, raw) }
        }
    }

    fun loadSettings(context: Context): TelegramNotificationSettings {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val jsonStr = prefs.getString(KEY_SETTINGS_JSON, null) ?: return TelegramNotificationSettings()
        return try {
            val obj = JSONObject(jsonStr)
            TelegramNotificationSettings(
                notifyNewCardSold = obj.optBoolean("notifyNewCardSold", true),
                notifyServerReboot = obj.optBoolean("notifyServerReboot", false),
                notifyHighCpu = obj.optBoolean("notifyHighCpu", false),
                notifyNewActiveUser = obj.optBoolean("notifyNewActiveUser", false),
                notifyDailySummary = obj.optBoolean("notifyDailySummary", false)
            )
        } catch (e: Exception) {
            TelegramNotificationSettings()
        }
    }

    fun saveSettings(context: Context, settings: TelegramNotificationSettings): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val obj = JSONObject().apply {
            put("notifyNewCardSold", settings.notifyNewCardSold)
            put("notifyServerReboot", settings.notifyServerReboot)
            put("notifyHighCpu", settings.notifyHighCpu)
            put("notifyNewActiveUser", settings.notifyNewActiveUser)
            put("notifyDailySummary", settings.notifyDailySummary)
        }
        return try {
            prefs.edit().putString(KEY_SETTINGS_JSON, obj.toString()).commit()
        } catch (e: Exception) {
            false
        }
    }

    private fun defaultInitialBots(): List<TelegramBotItem> {
        return listOf(
            TelegramBotItem(
                id = "bot_default_1",
                name = "بوت الإشعارات الرئيسي",
                token = "",
                chatId = "",
                isDefault = true,
                isConnected = false,
                botUsername = ""
            )
        )
    }
}
