package com.example.data.radius

import com.example.core.common.AppDispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit

/** Arabic, user-facing failure from the RADIUS cloud Worker. Never carries the token. */
class RadiusCloudException(message: String) : Exception(message)

data class RadiusCardInput(val username: String, val password: String)

data class RadiusCloudCard(
    val id: Long,
    val username: String,
    val status: String,
    val expiresAt: Long?,
    val usedBytes: Long,
    val usedSeconds: Long,
)

data class RadiusCloudSession(
    val id: Long,
    val username: String?,
    val status: Int,
    val framedIp: String?,
    val callingStation: String?,
    val sessionTime: Long,
    val inputBytes: Long,
    val outputBytes: Long,
    val updatedAt: Long,
)

/** One HTTP exchange; injectable so unit tests mock the Worker without a network. */
fun interface RadiusTransport {
    /** Returns (status code, body). Throws IOException on transport failure. */
    fun execute(method: String, url: String, token: String, jsonBody: String?): Pair<Int, String>
}

class OkHttpRadiusTransport : RadiusTransport {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    override fun execute(method: String, url: String, token: String, jsonBody: String?): Pair<Int, String> {
        val builder = Request.Builder().url(url)
            .header("Authorization", "Bearer $token")
            .header("Accept", "application/json")
        if (method == "POST") {
            builder.post((jsonBody ?: "{}").toRequestBody("application/json".toMediaType()))
        }
        client.newCall(builder.build()).execute().use { response ->
            val body = response.body?.let { rb ->
                val bytes = rb.bytes()
                if (bytes.size > MAX_BODY_BYTES) throw RadiusCloudException("رد الخادم كبير جداً")
                String(bytes, Charsets.UTF_8)
            } ?: ""
            return response.code to body
        }
    }

    private companion object { const val MAX_BODY_BYTES = 1024 * 1024 }
}

/**
 * Client for the ABOTALAL RADIUS Worker admin API (workers.dev).
 * Local router paths are untouched; this only talks HTTPS to the Worker.
 */
class RadiusCloudClient(
    baseUrl: String,
    private val token: String,
    private val transport: RadiusTransport = OkHttpRadiusTransport(),
) {
    private val base: String = normalizeBaseUrl(baseUrl)

    suspend fun health(): Boolean = call("GET", "/health", null, auth = false)
        .optBoolean("ok", false)

    /** Authenticated probe: lists cards for [operatorId]; 401 surfaces as Arabic error. */
    suspend fun testConnection(operatorId: Long): Int = listCards(operatorId).size

    suspend fun createOperator(name: String): Long =
        call("POST", "/api/operators", JSONObject().put("name", name)).getLong("id")

    suspend fun createNas(
        operatorId: Long, name: String, secret: String,
        nasIdentifier: String?, sourceIp: String?,
    ): Long = call(
        "POST", "/api/nas",
        JSONObject()
            .put("operatorId", operatorId).put("name", name).put("secret", secret)
            .put("nasIdentifier", nasIdentifier ?: JSONObject.NULL)
            .put("sourceIp", sourceIp ?: JSONObject.NULL),
    ).getLong("id")

    suspend fun createPlan(
        operatorId: Long, name: String, rateLimit: String?,
        sessionSeconds: Long?, totalBytes: Long?, validitySeconds: Long?, price: Double?,
    ): Long = call(
        "POST", "/api/plans",
        JSONObject()
            .put("operatorId", operatorId).put("name", name)
            .put("rateLimit", rateLimit ?: JSONObject.NULL)
            .put("sessionSeconds", sessionSeconds ?: JSONObject.NULL)
            .put("totalBytes", totalBytes ?: JSONObject.NULL)
            .put("validitySeconds", validitySeconds ?: JSONObject.NULL)
            .put("price", price ?: JSONObject.NULL),
    ).getLong("id")

    suspend fun createCards(operatorId: Long, planId: Long, cards: List<RadiusCardInput>): Int {
        require(cards.isNotEmpty()) { "لا كروت للإنشاء" }
        val arr = JSONArray()
        cards.forEach { arr.put(JSONObject().put("username", it.username).put("password", it.password)) }
        return call(
            "POST", "/api/cards",
            JSONObject().put("operatorId", operatorId).put("planId", planId).put("cards", arr),
        ).getInt("inserted")
    }

    suspend fun listCards(operatorId: Long): List<RadiusCloudCard> {
        val arr = call("GET", "/api/cards?operatorId=$operatorId", null).optJSONArray("cards") ?: JSONArray()
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            RadiusCloudCard(
                id = o.optLong("id"), username = o.optString("username"),
                status = o.optString("status"),
                expiresAt = if (o.isNull("expires_at")) null else o.optLong("expires_at"),
                usedBytes = o.optLong("used_bytes"), usedSeconds = o.optLong("used_seconds"),
            )
        }
    }

    suspend fun listSessions(operatorId: Long): List<RadiusCloudSession> {
        val arr = call("GET", "/api/sessions?operatorId=$operatorId", null).optJSONArray("sessions") ?: JSONArray()
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            RadiusCloudSession(
                id = o.optLong("id"),
                username = if (o.isNull("username")) null else o.optString("username"),
                status = o.optInt("status"),
                framedIp = if (o.isNull("framed_ip")) null else o.optString("framed_ip"),
                callingStation = if (o.isNull("calling_station")) null else o.optString("calling_station"),
                sessionTime = o.optLong("session_time"),
                inputBytes = o.optLong("input_bytes"), outputBytes = o.optLong("output_bytes"),
                updatedAt = o.optLong("updated_at"),
            )
        }
    }

    private suspend fun call(method: String, path: String, body: JSONObject?, auth: Boolean = true): JSONObject =
        withContext(AppDispatchers.io) {
            val (code, raw) = try {
                transport.execute(method, base + path, if (auth) token else "", body?.toString())
            } catch (e: CancellationException) {
                throw e
            } catch (e: SocketTimeoutException) {
                throw RadiusCloudException("انتهت مهلة الاتصال بالخادم، تحقق من الإنترنت وحاول مجدداً")
            } catch (e: RadiusCloudException) {
                throw e
            } catch (e: IOException) {
                throw RadiusCloudException("تعذر الوصول إلى خادم RADIUS، تحقق من الرابط والإنترنت")
            }
            val json = try {
                if (raw.isBlank()) JSONObject() else JSONObject(raw)
            } catch (e: Exception) {
                throw RadiusCloudException("رد غير مفهوم من الخادم (HTTP $code)")
            }
            if (code !in 200..299) throw RadiusCloudException(httpErrorAr(code, json.optString("error")))
            json
        }

    companion object {
        /** HTTPS only (token must never travel in clear); loopback HTTP allowed for local dev. */
        fun normalizeBaseUrl(raw: String): String {
            val url = raw.trim().trimEnd('/')
            require(url.isNotEmpty()) { "أدخل رابط Worker" }
            val loopback = url.startsWith("http://127.0.0.1") || url.startsWith("http://localhost")
            require(url.startsWith("https://") || loopback) {
                "الرابط يجب أن يبدأ بـ https:// حتى لا يُرسل التوكن مكشوفاً"
            }
            require(!url.contains('?') && !url.contains('#')) { "رابط Worker غير صالح" }
            return url
        }

        fun httpErrorAr(code: Int, serverError: String): String = when (code) {
            401, 403 -> "توكن الإدارة مرفوض، تحقق منه"
            404 -> "المسار غير موجود على الخادم، تحقق من رابط Worker"
            400 -> "رفض الخادم الطلب" + if (serverError.isNotBlank()) ": $serverError" else ""
            in 500..599 -> "خطأ داخل خادم RADIUS (HTTP $code)، حاول لاحقاً"
            else -> "فشل الطلب (HTTP $code)" + if (serverError.isNotBlank()) ": $serverError" else ""
        }
    }
}
