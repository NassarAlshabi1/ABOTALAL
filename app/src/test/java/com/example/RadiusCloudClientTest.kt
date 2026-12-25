package com.example

import com.example.data.radius.RadiusCardInput
import com.example.data.radius.RadiusCloudClient
import com.example.data.radius.RadiusCloudException
import com.example.data.radius.RadiusTransport
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.IOException
import java.net.SocketTimeoutException

@RunWith(RobolectricTestRunner::class)
class RadiusCloudClientTest {

    private class FakeTransport(
        val handler: (method: String, url: String, token: String, body: String?) -> Pair<Int, String>,
    ) : RadiusTransport {
        val calls = mutableListOf<Triple<String, String, String?>>()
        override suspend fun execute(method: String, url: String, token: String, jsonBody: String?): Pair<Int, String> {
            calls += Triple(method, url, jsonBody)
            return handler(method, url, token, jsonBody)
        }
    }

    private fun client(t: RadiusTransport) =
        RadiusCloudClient("https://abotalal-radius.example.workers.dev/", "tok-secret", t)

    @Test fun `health parses ok and sends no token`() = runBlocking {
        var seenToken: String? = null
        val t = FakeTransport { _, _, token, _ -> seenToken = token; 200 to """{"ok":true,"service":"abotalal-radius"}""" }
        assertTrue(client(t).health())
        assertEquals("", seenToken)
        assertEquals("https://abotalal-radius.example.workers.dev/health", t.calls[0].second)
    }

    @Test fun `create plan and cards send documented fields with bearer token`() = runBlocking {
        var seenToken: String? = null
        val t = FakeTransport { _, url, token, _ ->
            seenToken = token
            if (url.endsWith("/api/plans")) 201 to """{"id":7}""" else 201 to """{"inserted":2}"""
        }
        val c = client(t)
        assertEquals(7L, c.createPlan(1, "شهري", "512k/2M", 3600, 1_000_000, 2_592_000, 500.0))
        val planBody = JSONObject(t.calls[0].third!!)
        assertEquals("512k/2M", planBody.getString("rateLimit"))
        assertEquals(3600L, planBody.getLong("sessionSeconds"))

        val inserted = c.createCards(1, 7, listOf(RadiusCardInput("u1", "p1"), RadiusCardInput("u2", "p2")))
        assertEquals(2, inserted)
        val cardsBody = JSONObject(t.calls[1].third!!)
        assertEquals(2, cardsBody.getJSONArray("cards").length())
        assertEquals("u2", cardsBody.getJSONArray("cards").getJSONObject(1).getString("username"))
        assertEquals("tok-secret", seenToken)
    }

    @Test fun `list cards and sessions parse worker rows`() = runBlocking {
        val t = FakeTransport { _, url, _, _ ->
            if (url.contains("/api/cards")) 200 to
                """{"cards":[{"id":3,"username":"u1","status":"active","expires_at":null,"used_bytes":10,"used_seconds":5}]}"""
            else 200 to
                """{"sessions":[{"id":9,"username":"u1","status":3,"framed_ip":"10.0.0.2","calling_station":"AA:BB","session_time":60,"input_bytes":100,"output_bytes":200,"updated_at":123}]}"""
        }
        val c = client(t)
        val cards = c.listCards(1)
        assertEquals(1, cards.size)
        assertEquals(null, cards[0].expiresAt)
        assertEquals(10L, cards[0].usedBytes)
        val sessions = c.listSessions(1)
        assertEquals("10.0.0.2", sessions[0].framedIp)
        assertEquals(200L, sessions[0].outputBytes)
    }

    @Test fun `unauthorized becomes arabic error without token`() {
        val t = FakeTransport { _, _, _, _ -> 401 to """{"error":"unauthorized"}""" }
        val e = assertThrows(RadiusCloudException::class.java) {
            runBlocking { client(t).listCards(1) }
        }
        assertTrue(e.message!!.contains("توكن"))
        assertFalse(e.message!!.contains("tok-secret"))
    }

    @Test fun `timeout and io failures become arabic errors`() {
        val timeout = FakeTransport { _, _, _, _ -> throw SocketTimeoutException() }
        val e1 = assertThrows(RadiusCloudException::class.java) {
            runBlocking { client(timeout).health() }
        }
        assertTrue(e1.message!!.contains("مهلة"))
        val io = FakeTransport { _, _, _, _ -> throw IOException("boom") }
        val e2 = assertThrows(RadiusCloudException::class.java) {
            runBlocking { client(io).health() }
        }
        assertTrue(e2.message!!.contains("تعذر الوصول"))
    }

    @Test fun `base url must be https except loopback`() {
        assertThrows(IllegalArgumentException::class.java) {
            RadiusCloudClient.normalizeBaseUrl("http://example.workers.dev")
        }
        assertEquals(
            "http://127.0.0.1:8787",
            RadiusCloudClient.normalizeBaseUrl("http://127.0.0.1:8787/"),
        )
        assertThrows(IllegalArgumentException::class.java) {
            RadiusCloudClient.normalizeBaseUrl("https://x.workers.dev/?a=b")
        }
        // ::1 cleartext is not in network_security_config exceptions:
        // reject here instead of failing generically at runtime.
        assertThrows(IllegalArgumentException::class.java) {
            RadiusCloudClient.normalizeBaseUrl("http://[::1]:8787")
        }
        assertEquals(
            "https://[::1]:8787",
            RadiusCloudClient.normalizeBaseUrl("https://[::1]:8787/"),
        )
    }

    @Test fun `non-json error body is classified by status`() {
        val gateway = FakeTransport { _, _, _, _ ->
            502 to "<html><body>Bad Gateway</body></html>"
        }
        val e1 = assertThrows(RadiusCloudException::class.java) {
            runBlocking { client(gateway).health() }
        }
        assertTrue(e1.message!!.contains("خطأ داخل خادم RADIUS"))
        assertTrue(e1.message!!.contains("502"))

        val unauthorized = FakeTransport { _, _, _, _ ->
            401 to "<html>challenge</html>"
        }
        val e2 = assertThrows(RadiusCloudException::class.java) {
            runBlocking { client(unauthorized).listCards(1) }
        }
        assertTrue(e2.message!!.contains("توكن الإدارة مرفوض"))

        val redirect = FakeTransport { _, _, _, _ ->
            302 to "<html>redirect</html>"
        }
        val e3 = assertThrows(RadiusCloudException::class.java) {
            runBlocking { client(redirect).health() }
        }
        assertTrue(e3.message!!.contains("إعادة توجيه"))
    }

    @Test fun `loopback lookalike hosts are rejected`() {
        // Prefix checks would accept these and send the token in clear.
        for (bad in listOf(
            "http://127.0.0.1.evil.com",
            "http://localhost.evil.com",
            "http://127.0.0.1@evil.com",
            "http://evil.com#@127.0.0.1",
        )) {
            assertThrows(IllegalArgumentException::class.java) {
                RadiusCloudClient.normalizeBaseUrl(bad)
            }
        }
        assertEquals(
            "http://localhost:8787",
            RadiusCloudClient.normalizeBaseUrl("http://localhost:8787/"),
        )
    }
}
