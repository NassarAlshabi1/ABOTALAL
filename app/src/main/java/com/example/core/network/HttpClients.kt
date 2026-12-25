package com.example.core.network

import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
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
    /**
     * Executes [call] asynchronously and runs [block] on the response
     * (closed afterwards). Cancelling the coroutine cancels the call:
     * blocking execute() ignored cancellation, so leaving a screen
     * during a POST (e.g. RADIUS card creation) let it complete
     * server-side while the operator believed it cancelled.
     */
    suspend fun <T> executeCancellable(
        call: Call,
        block: (Response) -> T,
    ): T = suspendCancellableCoroutine { continuation ->
        continuation.invokeOnCancellation { call.cancel() }
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (continuation.isActive) {
                    continuation.resumeWithException(e)
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val result = try {
                    response.use(block)
                } catch (e: Throwable) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(e)
                    }
                    return
                }
                if (continuation.isActive) continuation.resume(result)
            }
        })
    }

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
