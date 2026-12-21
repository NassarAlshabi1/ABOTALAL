package com.example

import com.example.core.routeros.RouterOsApiWordCodec
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.RouterConnection
import com.example.core.routeros.MikroTikNativeApi
import com.example.data.repository.MikroTikRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.InputStream
import java.io.OutputStream
import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread

/**
 * End-to-end check of the native MikroTik API socket path on a *custom* port
 * (regression test for the fix that routes any non-web port to the native API,
 * e.g. an `api` service remapped to port 1300).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NativeApiIntegrationTest {

    @Before
    fun installCryptoKey() = installTestCryptoKey()

    private class MockMikroTikServer {
        private val server = ServerSocket(0)
        val port: Int get() = server.localPort
        private var running = true
        private val worker = thread(isDaemon = true) { serve() }

        private fun writeWord(out: OutputStream, word: String) {
            RouterOsApiWordCodec.writeWord(out, word)
        }

        private fun writeSentence(out: OutputStream, words: List<String>) {
            for (w in words) writeWord(out, w)
            out.write(0)
            out.flush()
        }

        private fun readWord(input: InputStream): String? {
            return RouterOsApiWordCodec.readWord(input)
        }

        private fun readSentence(input: InputStream): List<String>? {
            val words = mutableListOf<String>()
            while (true) {
                val w = readWord(input) ?: return null
                if (w.isEmpty()) return words
                words.add(w)
            }
        }

        private fun answer(out: OutputStream, command: String) {
            when {
                command.startsWith("/login") -> writeSentence(out, listOf("!done"))
                command.startsWith("/system/resource/print") -> writeSentence(
                    out,
                    listOf(
                        "!done",
                        "=version=6.49.19 (stable)",
                        "=board-name=hEX",
                        "=uptime=1d00:00:00",
                        "=cpu-load=7",
                        "=total-memory=268435456",
                        "=free-memory=134217728"
                    )
                )
                command.startsWith("/ip/hotspot/user/print") -> {
                    writeSentence(out, listOf("!re", "=.id=*1", "=name=test_card1", "=password=1234", "=profile=default", "=bytes-out=100", "=bytes-in=200"))
                    writeSentence(out, listOf("!done"))
                }
                command.startsWith("/ip/hotspot/user/profile/print") -> {
                    writeSentence(out, listOf("!re", "=.id=*1", "=name=default", "=rate-limit=1M/1M"))
                    writeSentence(out, listOf("!done"))
                }
                command.startsWith("/user-manager/user/print") -> {
                    // Realistic ROS v6 router: the modern /user-manager menu does NOT
                    // exist — answer with a !trap like a real 6.49 device would.
                    writeSentence(out, listOf("!trap", "=message=no such command or directory"))
                    writeSentence(out, listOf("!done"))
                }
                command.startsWith("/tool/user-manager/user/print") -> {
                    // v6 user-manager menu actually lives under /tool/
                    writeSentence(out, listOf("!re", "=.id=*1", "=name=card_ahmed", "=password=1111", "=profile=1h_100MB", "=uptime-used=15m", "=disabled=false"))
                    writeSentence(out, listOf("!re", "=.id=*2", "=name=card_khalid", "=password=2222", "=profile=1h_100MB", "=uptime-used=30m", "=disabled=false"))
                    writeSentence(out, listOf("!done"))
                }
                command.startsWith("/tool/user-manager/customer/print") -> {
                    // A real v6 box always reports its customer; production
                    // refuses to invent one (21e4e52), so the mock must answer.
                    writeSentence(out, listOf("!re", "=.id=*1", "=login=admin"))
                    writeSentence(out, listOf("!done"))
                }
                command.startsWith("/tool/user-manager/profile/print") -> {
                    writeSentence(out, listOf("!re", "=.id=*1", "=name=1h_100MB", "=name-for-users=1h 100MB"))
                    writeSentence(out, listOf("!done"))
                }
                command.startsWith("/tool/user-manager/profile/profile-limitation/print") ->
                    writeSentence(out, listOf("!done"))
                command.startsWith("/system/identity/print") ->
                    writeSentence(out, listOf("!done", "=name=mock-router"))
                else -> writeSentence(out, listOf("!done"))
            }
        }

        private fun serve() {
            try {
                while (running) {
                    val client: Socket = try {
                        server.accept()
                    } catch (_: Exception) {
                        break
                    }
                    thread(isDaemon = true) {
                        try {
                            val input = client.getInputStream()
                            val out = client.getOutputStream()
                            while (true) {
                                val words = readSentence(input) ?: break
                                val command = words.firstOrNull() ?: continue
                                answer(out, command)
                            }
                        } catch (_: Exception) {
                        } finally {
                            runCatching { client.close() }
                        }
                    }
                }
            } catch (_: Exception) {
            }
        }

        fun shutdown() {
            running = false
            runCatching { server.close() }
        }
    }

    @Test
    fun `native api login and execute work on a custom port`() {
        val server = MockMikroTikServer()
        try {
            val api = MikroTikNativeApi(
                host = "127.0.0.1",
                port = server.port,
                connectTimeoutMs = 5000,
                commandTimeoutMs = 5000
            )
            val (ok, msg) = api.login("admin", "1234")
            assertTrue("login should succeed: $msg", ok)

            val users = api.execute("/ip/hotspot/user/print")
            assertEquals(1, users.size)
            assertEquals("test_card1", users[0]["name"])

            assertTrue(api.ping())
            api.close()
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun `does not replay a mutation when its reply times out`() {
        val server = ScriptableMockServer()
        server.handler = { words ->
            if (words.firstOrNull() == "/ip/hotspot/user/add") Thread.sleep(500)
            listOf(listOf("!done"))
        }
        val api = MikroTikNativeApi(
            host = "127.0.0.1",
            port = server.port,
            connectTimeoutMs = 2000,
            commandTimeoutMs = 150
        )
        try {
            val (loggedIn, message) = api.login("admin", "1234")
            assertTrue("login should succeed: $message", loggedIn)

            val error = runCatching {
                api.executeStrict("/ip/hotspot/user/add", "=name=timeout-test")
            }.exceptionOrNull()
            assertTrue("timed-out mutation should be reported", error is java.io.IOException)

            Thread.sleep(600)
            assertEquals(1, server.commandsMatching("/ip/hotspot/user/add").size)
        } finally {
            api.close()
            server.shutdown()
        }
    }

    @Test
    fun `connectToRouter uses native api on a custom port and loads data`() = runBlocking {
        val server = MockMikroTikServer()
        var repositoryForCleanup: MikroTikRepository? = null
        var databaseForCleanup: AppDatabase? = null
        try {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            databaseForCleanup = db
            val repo = MikroTikRepository(context, db.activityLogDao(), db.cacheDao(), db.batchJournalDao(), db.generatedBatchDao())
            repositoryForCleanup = repo

            var success = false
            var error: String? = null
            repo.connectToRouter(
                RouterConnection(
                    name = "test",
                    host = "127.0.0.1",
                    port = server.port,
                    username = "admin",
                    password = "1234",
                    // Mock server speaks plain API; production default is API-SSL (useSsl=true).
                    useSsl = false
                ),
                onSuccess = { success = true },
                onError = { error = it }
            )

            val deadline = System.currentTimeMillis() + 15_000
            while (!success && error == null && System.currentTimeMillis() < deadline) {
                // onSuccess/onError are delivered on Dispatchers.Main — pump the looper
                org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
                kotlinx.coroutines.delay(100)
            }
            assertTrue("connectToRouter should succeed on custom port ${server.port}: $error", success)

            // Post-login: data fetching should have populated the flows used by the dashboard
            val dataDeadline = System.currentTimeMillis() + 15_000
            while (repo.hotspotUsers.value.isEmpty() && System.currentTimeMillis() < dataDeadline) {
                kotlinx.coroutines.delay(100)
            }
            assertTrue(repo.isConnected.value)
            assertEquals("test_card1", repo.hotspotUsers.value.firstOrNull()?.name)
            assertEquals("default", repo.hotspotProfiles.value.firstOrNull()?.name)
        } finally {
            repositoryForCleanup?.shutdown()
            databaseForCleanup?.close()
            server.shutdown()
        }
    }

    private class RepositoryFixture(
        val repository: MikroTikRepository,
        private val database: AppDatabase
    ) {
        fun close() {
            repository.shutdown()
            database.close()
        }
    }

    private fun connectRepoToMock(server: MockMikroTikServer): RepositoryFixture {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        val repo = MikroTikRepository(context, db.activityLogDao(), db.cacheDao(), db.batchJournalDao(), db.generatedBatchDao())
        try {
            var success = false
            var error: String? = null
            repo.connectToRouter(
                RouterConnection(name = "test", host = "127.0.0.1", port = server.port, username = "admin", password = "1234", useSsl = false),
                onSuccess = { success = true },
                onError = { error = it }
            )
            val deadline = System.currentTimeMillis() + 15_000
            while ((!success && error == null) && System.currentTimeMillis() < deadline) {
                org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
                Thread.sleep(100)
            }
            assertTrue("connectToRouter failed: $error", success)
            return RepositoryFixture(repo, db)
        } catch (failure: Throwable) {
            repo.shutdown()
            db.close()
            throw failure
        }
    }

    private fun awaitUmUsers(repo: MikroTikRepository) {
        val deadline = System.currentTimeMillis() + 15_000
        while (repo.userManagerUsers.value.isEmpty() && System.currentTimeMillis() < deadline) {
            Thread.sleep(100)
        }
        assertTrue("user-manager users should load from router", repo.userManagerUsers.value.isNotEmpty())
    }

    @Test
    fun `card renewal updates profile and resets uptime`() = runBlocking {
        val server = MockMikroTikServer()
        var fixture: RepositoryFixture? = null
        try {
            val connected = connectRepoToMock(server)
            fixture = connected
            val repo = connected.repository
            awaitUmUsers(repo)

            val target = repo.userManagerUsers.value.first()
            var successCalled = false
            var renewError: String? = null
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
            repo.renewUserManagerUser(
                username = target.username,
                newProfile = "3000RY",
                resetUptime = true,
                onSuccess = { successCalled = true },
                onError = { renewError = it }
            )
            var wait = System.currentTimeMillis() + 10_000
            while (!successCalled && renewError == null && System.currentTimeMillis() < wait) {
                org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
                kotlinx.coroutines.delay(100)
            }

            assertTrue("renew must succeed: $renewError", successCalled)
            val updated = repo.userManagerUsers.value.find { it.username == target.username }
            assertEquals("3000RY", updated?.profile)
            assertTrue(updated?.active == true)
            assertEquals("0s", updated?.uptimeUsed)
        } finally {
            fixture?.close()
            server.shutdown()
        }
    }

    @Test
    fun `bulk toggle deactivates selected user-manager cards`() = runBlocking {
        val server = MockMikroTikServer()
        var fixture: RepositoryFixture? = null
        try {
            val connected = connectRepoToMock(server)
            fixture = connected
            val repo = connected.repository
            awaitUmUsers(repo)

            val usernames = repo.userManagerUsers.value.take(2).map { it.username }
            var toggled = -1
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
            repo.bulkToggleUserManagerUsers(usernames, active = false, onSuccess = { count -> toggled = count })
            var wait = System.currentTimeMillis() + 10_000
            while (toggled < 0 && System.currentTimeMillis() < wait) {
                org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
                kotlinx.coroutines.delay(100)
            }

            assertEquals(2, toggled)
            repo.userManagerUsers.value.filter { it.username in usernames }.forEach {
                assertFalse(it.active)
            }
        } finally {
            fixture?.close()
            server.shutdown()
        }
    }
}
