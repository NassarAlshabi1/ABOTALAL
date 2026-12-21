package com.example

import com.example.core.routeros.MikroTikNativeApi
import com.example.core.routeros.RouterOsApiWordCodec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException

/**
 * Session-integrity regression tests (P0): a !trap during login must not
 * poison the stream so a retry reads the leftover !done as success, and
 * EOF mid-command must surface as an explicit error, never as success.
 * Uses injected mock streams — no real socket needed.
 */
class MikroTikNativeApiSessionTest {

    private fun sentences(vararg replies: List<String>): ByteArrayInputStream {
        val out = ByteArrayOutputStream()
        for (reply in replies) {
            for (word in reply) RouterOsApiWordCodec.writeWord(out, word)
            out.write(0)
        }
        return ByteArrayInputStream(out.toByteArray())
    }

    private fun apiWith(vararg replies: List<String>): MikroTikNativeApi =
        MikroTikNativeApi(sentences(*replies), ByteArrayOutputStream())

    @Test
    fun `trap plus done in login does not fake success on retry`() {
        val api = apiWith(
            listOf("!trap", "=message=invalid user name or password"),
            listOf("!done"),
            // If the first !done were left unread, this second attempt would
            // wrongly succeed by consuming it. It must fail on its own trap.
            listOf("!trap", "=message=invalid user name or password"),
            listOf("!done"),
            listOf("!done")
        )

        val first = api.login("admin", "wrong")
        assertFalse("first login must fail: ${first.second}", first.first)
        assertFalse(api.isAuthenticated)
        assertFalse(api.isConnected())

        val second = api.login("admin", "wrong")
        assertFalse("retry must fail on its own trap, not reuse leftover !done", second.first)
        assertFalse(api.isAuthenticated)

        val third = api.login("admin", "correct")
        assertTrue("third login should succeed: ${third.second}", third.first)
        assertTrue(api.isAuthenticated)
        assertTrue(api.isConnected())
    }

    @Test
    fun `eof during login is a failure, never success`() {
        val api = apiWith()
        val result = api.login("admin", "1234")
        assertFalse(result.first)
        assertFalse(api.isAuthenticated)
        assertFalse(api.isConnected())
    }

    @Test
    fun `eof mid command is an explicit error`() {
        val api = apiWith(
            listOf("!done"), // login
            listOf("!re", "=name=ether1")
            // stream ends here: EOF before !done
        )
        assertTrue(api.login("admin", "1234").first)
        try {
            api.executeStrict("/interface/print")
            fail("EOF mid-command must throw, not return partial success")
        } catch (expected: IOException) {
            assertNotNull(expected.message)
        }
        assertNotNull(api.lastError)
        assertFalse(api.isConnected())
    }

    @Test
    fun `aborted session never reconnects or executes a queued command`() {
        // Regression (re-audit B01): logout aborts the active instance; an
        // operation queued before logout and holding this instance must fail
        // instead of resurrecting the session with saved credentials.
        val output = ByteArrayOutputStream()
        val api = MikroTikNativeApi(sentences(listOf("!done")), output)
        assertTrue(api.login("admin", "1234").first)
        val bytesAfterLogin = output.size()

        api.abort()

        assertFalse(api.isConnected())
        assertFalse(api.ensureConnected())
        assertFalse(api.connect())
        try {
            api.executeStrict("/user-manager/user/remove", "=numbers=victim")
            fail("aborted session must not execute queued commands")
        } catch (expected: IOException) {
            assertNotNull(expected.message)
        }
        assertEquals(
            "no command bytes may be written after abort",
            bytesAfterLogin, output.size()
        )
    }

    @Test
    fun `normal login and command succeed`() {
        val api = apiWith(
            listOf("!done"),
            listOf("!re", "=name=ether1", "=running=true"),
            listOf("!done")
        )
        assertTrue(api.login("admin", "1234").first)
        assertTrue(api.isAuthenticated)
        val rows = api.executeStrict("/interface/print")
        assertEquals(1, rows.size)
        assertEquals("ether1", rows[0]["name"])
        assertEquals(null, api.lastError)
    }

    @Test
    fun `oversized reply is rejected instead of exhausting memory`() {
        val api = apiWith(
            listOf("!done"),
            listOf("!re", "=name=a"),
            listOf("!re", "=name=b"),
            listOf("!re", "=name=c"),
            listOf("!done")
        )
        assertTrue(api.login("admin", "1234").first)
        api.maxReplyRecords = 1
        try {
            api.executeStrict("/interface/print")
            fail("reply above the record cap must fail explicitly")
        } catch (e: IOException) {
            assertTrue(e.message!!.contains("حد الحجم"))
        }
    }

    @Test
    fun `reply past the overall deadline times out explicitly`() {
        // The deadline is computed when the command executes, so sleeping
        // before executeStrict proves nothing and an in-memory reply can
        // complete inside 1 ms. Delay the reply itself instead: once armed
        // (after login), the first read blocks far past the 1 ms deadline,
        // and the loop's next deadline check must fire deterministically.
        val stream = SlowReplyInputStream(
            sentences(
                listOf("!done"),
                listOf("!re", "=name=a"),
                listOf("!done")
            )
        )
        val api = MikroTikNativeApi(stream, ByteArrayOutputStream())
        assertTrue(api.login("admin", "1234").first)
        api.commandDeadlineMs = 1
        stream.delayNextReadMs = 250
        try {
            api.executeStrict("/interface/print")
            fail("reply past the overall deadline must not succeed")
        } catch (e: IOException) {
            assertTrue(e.message!!.contains("المهلة الإجمالية"))
        }
    }

    /** Delegating stream whose next read can be made to block once. */
    private class SlowReplyInputStream(
        private val delegate: ByteArrayInputStream
    ) : java.io.InputStream() {
        @Volatile var delayNextReadMs: Long = 0

        private fun maybeDelay() {
            val delay = delayNextReadMs
            if (delay > 0) {
                delayNextReadMs = 0
                Thread.sleep(delay)
            }
        }

        override fun read(): Int {
            maybeDelay()
            return delegate.read()
        }

        override fun read(b: ByteArray, off: Int, len: Int): Int {
            maybeDelay()
            return delegate.read(b, off, len)
        }

        override fun available(): Int = delegate.available()
        override fun close() = delegate.close()
    }
}
