package com.example.data.ai

import com.example.core.common.AppDispatchers

import com.example.core.network.HttpClients
import com.example.core.telemetry.OperationTelemetry
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.util.concurrent.TimeUnit

/** Client for user-configured OpenAI-compatible chat-completions endpoints. */
internal object AiDoctorClient {
    const val GEMINI_ENDPOINT = "https://generativelanguage.googleapis.com/v1beta"

    // Meta Muse API (dev.meta.ai): OpenAI-compatible chat completions with
    // Authorization: Bearer <key>. The destination is fixed in code — the
    // user's Meta key is only ever sent to api.meta.ai, never to a
    // user-typed endpoint.
    const val META_ENDPOINT = "https://api.meta.ai/v1"
    const val META_CHAT_COMPLETIONS_URL = "$META_ENDPOINT/chat/completions"

    data class GeminiModel(val id: String, val label: String)

    /** Provider replies are capped (B27): a huge/streaming body must not
     *  exhaust memory. 2 MiB is far above any diagnosis/model list. */
    internal const val MAX_RESPONSE_BYTES = 2 * 1024 * 1024

    private fun readBodyCapped(response: okhttp3.Response): String =
        HttpClients.readBodyCapped(
            response, MAX_RESPONSE_BYTES,
            "رد مزود AI تجاوز حد الحجم الآمن (2MB)؛ لم تُعرض بيانات جزئية",
        )
    data class MetaModel(val id: String, val label: String)
    private val http = HttpClients.base.newBuilder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        // Never forward custom credential headers to a redirect target.
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    suspend fun complete(
        endpointUrl: String,
        apiKey: String,
        modelName: String,
        additionalHeaders: String,
        systemPrompt: String,
        userPrompt: String,
        httpErrorMessage: (Int) -> String = { code ->
            "استجاب endpoint برمز HTTP $code؛ تحقق من الرابط ومفتاح API والنموذج والترويسات."
        }
    ): String = withContext(AppDispatchers.io) {
        val operationId = OperationTelemetry.newOperationId()
        val startedAt = OperationTelemetry.elapsedRealtime()
        var transport = OperationTelemetry.Transport.HTTPS
        try {
        val model = modelName.trim()
        require(model.isNotBlank()) { "أدخل اسم النموذج الذي توفره خدمتك؛ لا يفرض التطبيق اسمًا محددًا." }
        val endpoint = validateApiEndpoint(endpointUrl, apiKey, additionalHeaders)
        if (URI(endpoint).scheme == "http") transport = OperationTelemetry.Transport.LOCAL
        val body = JSONObject()
            .put("model", model)
            .put("temperature", 0.2)
            .put("messages", JSONArray()
                .put(JSONObject().put("role", "system").put("content", systemPrompt))
                .put(JSONObject().put("role", "user").put("content", userPrompt)))
            .toString()
            .toRequestBody("application/json; charset=utf-8".toMediaType())
        val requestBuilder = Request.Builder().url(endpoint).post(body)
        addConfiguredHeaders(requestBuilder, additionalHeaders, apiKey)
        val content = HttpClients.executeCancellable(http.newCall(requestBuilder.build())) { response ->
            if (!response.isSuccessful) throw IllegalStateException(httpErrorMessage(response.code))
            val raw = readBodyCapped(response)
            val json = runCatching { JSONObject(raw) }.getOrElse {
                throw IllegalStateException("استجابة API ليست JSON متوافقًا؛ لم تُعرض بيانات حساسة من الاستجابة.")
            }
            json.optJSONArray("choices")?.optJSONObject(0)?.optJSONObject("message")?.opt("content")
                ?.let(::contentAsText)
                ?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("استجابة الخدمة لا تحتوي choices[0].message.content كما يتوقع معيار OpenAI-compatible.")
        }
        OperationTelemetry.record(
            event = OperationTelemetry.Event.AI_REQUEST_RESULT,
            operation = OperationTelemetry.Operation.AI_COMPLETION,
            operationId = operationId,
            outcome = OperationTelemetry.Outcome.SUCCESS,
            transport = transport,
            durationMs = OperationTelemetry.elapsedRealtime() - startedAt
        )
        content
        } catch (e: Exception) {
            val errorClass = OperationTelemetry.classify(e)
            OperationTelemetry.record(
                event = OperationTelemetry.Event.AI_REQUEST_RESULT,
                operation = OperationTelemetry.Operation.AI_COMPLETION,
                operationId = operationId,
                outcome = if (e is kotlinx.coroutines.CancellationException) OperationTelemetry.Outcome.CANCELLED else if (errorClass == OperationTelemetry.ErrorClass.TIMEOUT) OperationTelemetry.Outcome.TIMEOUT else OperationTelemetry.Outcome.FAILURE,
                errorClass = errorClass,
                transport = transport,
                durationMs = OperationTelemetry.elapsedRealtime() - startedAt
            )
            throw e
        }
    }

    suspend fun listGeminiModels(apiKey: String): List<GeminiModel> = withContext(AppDispatchers.io) {
        val key = apiKey.trim()
        require(key.isNotBlank()) { "أدخل Gemini API Key أولاً." }
        val url = "$GEMINI_ENDPOINT/models"
        HttpClients.executeCancellable(http.newCall(Request.Builder().url(url).header("x-goog-api-key", key).get().build())) { response ->
            val raw = readBodyCapped(response)
            if (!response.isSuccessful) throw IllegalStateException("فشل تحميل نماذج Gemini: HTTP ${response.code}.")
            val models = JSONObject(raw).optJSONArray("models") ?: JSONArray()
            buildList {
                for (i in 0 until models.length()) {
                    val item = models.optJSONObject(i) ?: continue
                    val methods = item.optJSONArray("supportedGenerationMethods") ?: JSONArray()
                    val supportsGenerate = (0 until methods.length()).any { methods.optString(it) == "generateContent" }
                    val fullName = item.optString("name")
                    if (supportsGenerate && fullName.startsWith("models/")) {
                        add(GeminiModel(fullName.removePrefix("models/"), item.optString("displayName").ifBlank { fullName }))
                    }
                }
            }.sortedBy { it.label.lowercase() }
        }
    }

    suspend fun testGemini(apiKey: String, modelName: String): String {
        completeGemini(apiKey, modelName, "Reply with the single word OK.", "Connection test. Reply with OK.")
        return "نجح اختبار Gemini API والنموذج المحدد."
    }

    suspend fun completeGemini(
        apiKey: String,
        modelName: String,
        systemPrompt: String,
        userPrompt: String
    ): String = withContext(AppDispatchers.io) {
        val key = apiKey.trim()
        val model = modelName.trim().removePrefix("models/")
        require(key.isNotBlank()) { "أدخل Gemini API Key أولاً." }
        require(model.isNotBlank()) { "اختر نموذج Gemini بعد تحميل النماذج." }
        val encodedModel = java.net.URLEncoder.encode(model, "UTF-8").replace("+", "%20")
        val url = "$GEMINI_ENDPOINT/models/$encodedModel:generateContent"
        val body = JSONObject()
            .put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt))))
            .put("contents", JSONArray().put(JSONObject().put("role", "user").put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))))
            .toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        HttpClients.executeCancellable(http.newCall(Request.Builder().url(url).header("x-goog-api-key", key).post(body).build())) { response ->
            val raw = readBodyCapped(response)
            if (!response.isSuccessful) throw IllegalStateException("استجاب Gemini برمز HTTP ${response.code}; تحقق من المفتاح والنموذج.")
            val parts = JSONObject(raw).optJSONArray("candidates")?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")
                ?: throw IllegalStateException("استجابة Gemini لا تحتوي نصًا قابلًا للعرض.")
            buildString { for (i in 0 until parts.length()) append(parts.optJSONObject(i)?.optString("text").orEmpty()) }
                .trim().ifBlank { throw IllegalStateException("أعاد Gemini استجابة فارغة.") }
        }
    }

    suspend fun completeMeta(
        apiKey: String,
        modelName: String,
        systemPrompt: String,
        userPrompt: String
    ): String {
        val key = apiKey.trim()
        require(key.isNotBlank()) { "أدخل Meta Muse API Key أولاً؛ أنشئه في dev.meta.ai (يُعرض مرة واحدة)." }
        require(modelName.isNotBlank()) { "اختر نموذج Meta Muse أو اجلب النماذج أولاً." }
        // Fixed destination and no custom headers: the Meta key travels only
        // as Authorization: Bearer to api.meta.ai (added by complete()).
        return complete(
            endpointUrl = META_CHAT_COMPLETIONS_URL,
            apiKey = key,
            modelName = modelName,
            additionalHeaders = "",
            systemPrompt = systemPrompt,
            userPrompt = userPrompt,
            httpErrorMessage = ::metaHttpErrorMessage
        )
    }

    suspend fun testMeta(apiKey: String, modelName: String): String {
        completeMeta(apiKey, modelName, "Reply with the single word OK.", "Connection test. Reply with OK.")
        return "نجح اختبار Meta Muse API والنموذج المحدد."
    }

    suspend fun listMetaModels(apiKey: String): List<MetaModel> = withContext(AppDispatchers.io) {
        val key = apiKey.trim()
        require(key.isNotBlank()) { "أدخل Meta Muse API Key أولاً؛ أنشئه في dev.meta.ai (يُعرض مرة واحدة)." }
        val url = "$META_ENDPOINT/models"
        HttpClients.executeCancellable(
            http.newCall(
                Request.Builder().url(url).header("Authorization", "Bearer $key").get().build()
            )
        ) { response ->
            if (!response.isSuccessful) throw IllegalStateException(metaHttpErrorMessage(response.code))
            parseMetaModels(readBodyCapped(response))
        }
    }

    /**
     * Pure parse of GET /v1/models: ids come from data[].id only. Blank and
     * duplicate ids are dropped, known presets get their display
     * label, anything else is shown by its raw id. A malformed body throws
     * without echoing any of it (it may contain account details).
     */
    internal fun parseMetaModels(rawJson: String): List<MetaModel> {
        val data = runCatching { JSONObject(rawJson).optJSONArray("data") }.getOrElse {
            throw IllegalStateException("استجابة Meta Muse لقائمة النماذج ليست JSON متوافقًا؛ لم تُعرض بيانات من الاستجابة.")
        } ?: return emptyList()
        val ids = buildList {
            for (i in 0 until data.length()) {
                val id = data.optJSONObject(i)?.optString("id")?.trim().orEmpty()
                if (id.isNotBlank()) add(id)
            }
        }.distinct()
        return ids.map { id ->
            MetaModel(id, AiDoctorDefaults.metaModelPresets.firstOrNull { it.id == id }?.label ?: id)
        }.sortedBy { it.label.lowercase() }
    }

    /**
     * Arabic Meta error naming the HTTP status and its likely meaning. The
     * response body is never included: it can carry account/billing details.
     */
    internal fun metaHttpErrorMessage(code: Int): String = when (code) {
        401 -> "رفض Meta Muse المفتاح (HTTP 401): تحقق أن المفتاح منسوخ كاملًا من dev.meta.ai وأنه لم يُلغَ أو يُستبدل."
        403 -> "رفض Meta Muse الطلب (HTTP 403): قد لا تكون الخدمة أو الفوترة مفعّلة لحسابك أو بلدك؛ تحقق في dev.meta.ai."
        404 -> "لم يعثر Meta Muse على النموذج أو المسار المطلوب (HTTP 404): تحقق من معرّف النموذج أو اجلب النماذج من جديد."
        429 -> "تجاوزت حد الطلبات أو الرصيد لدى Meta Muse (HTTP 429): انتظر قليلًا ثم أعد المحاولة، أو تحقق من رصيد وفوترة حسابك في dev.meta.ai."
        in 500..599 -> "خطأ مؤقت لدى Meta Muse (HTTP $code): أعد المحاولة بعد قليل."
        else -> "استجاب Meta Muse برمز HTTP $code؛ تحقق من المفتاح والنموذج في dev.meta.ai."
    }

    /** If a model is configured, exercise the API with a tiny completion. Otherwise
     *  issue GET only as a reachability/auth probe and state its limited meaning. */
    suspend fun testApi(
        endpointUrl: String,
        apiKey: String,
        modelName: String,
        additionalHeaders: String
    ): String {
        if (modelName.isNotBlank()) {
            complete(
                endpointUrl = endpointUrl,
                apiKey = apiKey,
                modelName = modelName,
                additionalHeaders = additionalHeaders,
                systemPrompt = "Reply with the single word OK.",
                userPrompt = "Connection test. Reply with OK."
            )
            return "نجح اختبار API بإكمال طلب للنموذج المحدد."
        }
        return withContext(AppDispatchers.io) {
            val operationId = OperationTelemetry.newOperationId()
            val startedAt = OperationTelemetry.elapsedRealtime()
            var transport = OperationTelemetry.Transport.HTTPS
            try {
            val endpoint = validateApiEndpoint(endpointUrl, apiKey, additionalHeaders)
            if (URI(endpoint).scheme == "http") transport = OperationTelemetry.Transport.LOCAL
            val requestBuilder = Request.Builder().url(endpoint).get()
            addConfiguredHeaders(requestBuilder, additionalHeaders, apiKey)
            val result = HttpClients.executeCancellable(http.newCall(requestBuilder.build())) { response ->
                when {
                    response.code in 200..299 -> "الخادم استجاب HTTP ${response.code}. هذا يثبت الوصول فقط؛ لم يُختبر نموذج أو إكمال طلب لأن Model Name فارغ."
                    response.code == 405 -> "الخادم استجاب HTTP 405. يبدو أن العنوان قابل للوصول لكنه يتطلب POST؛ أدخل اسم النموذج لاختبار إكمال API فعليًا."
                    else -> throw IllegalStateException("فشل اختبار الوصول إلى API: HTTP ${response.code}. تحقق من الرابط والترويسات ومفتاح الخدمة.")
                }
            }
            OperationTelemetry.record(
                event = OperationTelemetry.Event.AI_REQUEST_RESULT,
                operation = OperationTelemetry.Operation.AI_API_PROBE,
                operationId = operationId,
                outcome = OperationTelemetry.Outcome.SUCCESS,
                transport = transport,
                durationMs = OperationTelemetry.elapsedRealtime() - startedAt
            )
            result
            } catch (e: Exception) {
                val errorClass = OperationTelemetry.classify(e)
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.AI_REQUEST_RESULT,
                    operation = OperationTelemetry.Operation.AI_API_PROBE,
                    operationId = operationId,
                    outcome = if (e is kotlinx.coroutines.CancellationException) OperationTelemetry.Outcome.CANCELLED else if (errorClass == OperationTelemetry.ErrorClass.TIMEOUT) OperationTelemetry.Outcome.TIMEOUT else OperationTelemetry.Outcome.FAILURE,
                    errorClass = errorClass,
                    transport = transport,
                    durationMs = OperationTelemetry.elapsedRealtime() - startedAt
                )
                throw e
            }
        }
    }

    /** Reachability test only: no universal connector protocol is assumed. */
    suspend fun testConnector(connectorUrl: String): String = withContext(AppDispatchers.io) {
        val operationId = OperationTelemetry.newOperationId()
        val startedAt = OperationTelemetry.elapsedRealtime()
        try {
        val endpoint = validateUrl(connectorUrl)
        // Do not send the AI provider key or custom headers to an unrelated
        // connector URL. A generic connector has no universal auth contract.
        val requestBuilder = Request.Builder().url(endpoint).get()
        val result = HttpClients.executeCancellable(http.newCall(requestBuilder.build())) { response ->
            when {
                response.code in 200..299 -> "استجاب رابط الموصل HTTP ${response.code}. هذا اختبار وصول فقط ولا يثبت دعم بروتوكول MikroTik أو أوامره؛ يلزم توثيق خدمة الموصل."
                response.code in 300..399 -> "رابط الموصل قابل للوصول وأعاد HTTP ${response.code} بعد التحويل، لكنه لم يُتحقق من بروتوكوله."
                else -> throw IllegalStateException("استجاب رابط الموصل HTTP ${response.code}. تحقق من الرابط والترويسات؛ لم يُرسل أي أمر إلى الراوتر.")
            }
        }
        OperationTelemetry.record(
            event = OperationTelemetry.Event.AI_REQUEST_RESULT,
            operation = OperationTelemetry.Operation.AI_API_PROBE,
            operationId = operationId,
            outcome = OperationTelemetry.Outcome.SUCCESS,
            transport = if (URI(endpoint).scheme == "https") OperationTelemetry.Transport.HTTPS else OperationTelemetry.Transport.LOCAL,
            durationMs = OperationTelemetry.elapsedRealtime() - startedAt
        )
        result
        } catch (e: Exception) {
            val errorClass = OperationTelemetry.classify(e)
            OperationTelemetry.record(
                event = OperationTelemetry.Event.AI_REQUEST_RESULT,
                operation = OperationTelemetry.Operation.AI_API_PROBE,
                operationId = operationId,
                outcome = if (e is kotlinx.coroutines.CancellationException) OperationTelemetry.Outcome.CANCELLED else if (errorClass == OperationTelemetry.ErrorClass.TIMEOUT) OperationTelemetry.Outcome.TIMEOUT else OperationTelemetry.Outcome.FAILURE,
                errorClass = errorClass,
                durationMs = OperationTelemetry.elapsedRealtime() - startedAt
            )
            throw e
        }
    }

    internal fun validateUrl(value: String): String {
        val text = value.trim()
        require(text.isNotEmpty()) { "أدخل رابط API أو الموصل أولاً." }
        val uri = runCatching { URI(text) }.getOrElse { throw IllegalArgumentException("الرابط غير صالح.") }
        require((uri.scheme == "https" || uri.scheme == "http") && !uri.host.isNullOrBlank() && uri.userInfo == null && uri.fragment == null) {
            "استخدم رابط HTTP أو HTTPS صالحًا من دون بيانات دخول مضمّنة في الرابط."
        }
        // Cleartext config permits HTTP only to localhost/127.0.0.1;
        // refuse other HTTP here instead of failing raw in OkHttp.
        require(
            uri.scheme == "https" ||
                uri.host?.lowercase() in setOf("localhost", "127.0.0.1")
        ) {
            "HTTP مسموح فقط لخدمة على نفس الجهاز (localhost أو 127.0.0.1)؛ استخدم HTTPS لغيرها."
        }
        require(!Regex("(?i)(^|&)(api[-_]?key|access[-_]?token|refresh[-_]?token|token|secret|authorization|password|passwd|key|signature)=").containsMatchIn(uri.rawQuery.orEmpty())) {
            "لا تضع API Key أو token أو كلمة مرور في query URL؛ خزّن الاعتماد في الحقل المخصص أو Additional Headers."
        }
        return text
    }

    /** Kiyara publishes a single OpenAI-compatible route. Older builds and
     *  hand-typed values sometimes saved the host root or /chat/completions,
     *  which the provider answers with HTTP 405. */
    internal fun normalizeKnownEndpoint(value: String): String {
        val text = value.trim()
        val uri = runCatching { URI(text) }.getOrNull() ?: return text
        val host = uri.host?.lowercase() ?: return text
        if (host != "kiyararouter.web.id" && host != "www.kiyararouter.web.id") return text
        val path = uri.path.orEmpty()
        if (path.trimEnd('/') == "/v1/chat/completions") return text
        val scheme = uri.scheme?.lowercase() ?: "https"
        return URI(scheme, null, host, uri.port, "/v1/chat/completions", null, null).toString()
    }

    internal fun validateApiEndpoint(endpointUrl: String, apiKey: String, additionalHeaders: String): String {
        val endpoint = validateUrl(normalizeKnownEndpoint(endpointUrl))
        val uri = URI(endpoint)
        if (uri.scheme == "http") {
            val host = uri.host.orEmpty().lowercase().removePrefix("[").removeSuffix("]")
            // network_security_config permits cleartext only to
            // localhost/127.0.0.1 and cannot express "private LAN
            // only", so promising HTTP to a LAN address (Ollama on
            // 192.168.x) would pass validation then fail in OkHttp
            // with a raw cleartext error. Promise only what works.
            require(host == "localhost" || host == "127.0.0.1") {
                "HTTP مسموح فقط لخدمة على نفس الجهاز (localhost أو 127.0.0.1)؛ " +
                    "لخدمة على الشبكة المحلية أو العامة استخدم HTTPS."
            }
            require(apiKey.isBlank() && additionalHeaders.isBlank()) {
                "لا يمكن إرسال API Key أو Additional Headers عبر HTTP غير مشفّر؛ استخدم HTTPS."
            }
        }
        return endpoint
    }

    private fun addConfiguredHeaders(builder: Request.Builder, headerText: String, apiKey: String) {
        val headers = parseHeaders(headerText)
        headers.forEach { (name, value) -> builder.header(name, value) }
        if (apiKey.isNotBlank() && headers.keys.none { it.equals("Authorization", ignoreCase = true) }) {
            builder.header("Authorization", "Bearer ${apiKey.trim()}")
        }
    }

    internal fun parseHeaders(headerText: String): Map<String, String> {
        val result = linkedMapOf<String, String>()
        for (line in headerText.lineSequence().map(String::trim).filter(String::isNotEmpty)) {
            val separator = line.indexOf(':')
            require(separator > 0) { "صيغة Additional Headers يجب أن تكون سطرًا لكل ترويسة: Name: Value" }
            val name = line.substring(0, separator).trim()
            val value = line.substring(separator + 1).trim()
            require(name.matches(Regex("[!#$%&'*+.^_`|~0-9A-Za-z-]+")) && value.none { it == '\r' || it == '\n' }) {
                "اسم أو قيمة إحدى الترويسات غير صالحة."
            }
            require(name.lowercase() !in setOf("host", "content-length", "connection", "transfer-encoding")) {
                "لا يمكن تجاوز ترويسة النقل المحمية: $name"
            }
            result[name] = value
        }
        return result
    }

    private fun contentAsText(content: Any): String = when (content) {
        is String -> content
        is JSONArray -> buildString {
            for (i in 0 until content.length()) {
                val part = content.optJSONObject(i) ?: continue
                val text = part.optString("text")
                if (text.isNotBlank()) appendLine(text)
            }
        }
        else -> content.toString()
    }
}
