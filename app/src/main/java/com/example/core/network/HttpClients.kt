package com.example.core.network

import okhttp3.OkHttpClient
import okhttp3.Response

/**
 * One shared OkHttp base client for the whole app: connection pool and
 * dispatcher threads are shared instead of duplicated per feature.
 * Callers derive their own timeouts/redirect policy via [OkHttpClient.newBuilder],
 * which keeps sharing the pools.
 */
internal object HttpClients {
    val base: OkHttpClient = OkHttpClient.Builder().build()

    /**
     * Reads a response body with a hard byte cap: a huge or streaming body
     * must never exhaust memory on a weak phone. Throws instead of
     * returning partial data.
     */
    fun readBodyCapped(response: Response, maxBytes: Int, tooLargeMessage: String): String {
        val body = response.body ?: return ""
        val source = body.source()
        val buffer = okio.Buffer()
        var total = 0L
        while (true) {
            val read = source.read(buffer, 8192)
            if (read == -1L) break
            total += read
            if (total > maxBytes) throw IllegalStateException(tooLargeMessage)
        }
        return buffer.readUtf8()
    }
}
