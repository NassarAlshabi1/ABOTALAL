package com.example

import com.example.core.network.HttpClients
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class HttpClientsTest {
    private fun response(body: String): Response = Response.Builder()
        .request(Request.Builder().url("https://example.invalid/").build())
        .protocol(Protocol.HTTP_1_1)
        .code(200)
        .message("OK")
        .body(body.toResponseBody("application/json".toMediaType()))
        .build()

    @Test
    fun `body under cap is returned whole`() {
        assertEquals("{\"ok\":true}", HttpClients.readBodyCapped(response("{\"ok\":true}"), 1024, "too large"))
    }

    @Test
    fun `body over cap throws instead of partial data`() {
        assertThrows(IllegalStateException::class.java) {
            HttpClients.readBodyCapped(response("x".repeat(2048)), 1024, "too large")
        }
    }
}
