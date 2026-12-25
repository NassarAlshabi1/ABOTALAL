package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.Design
import com.example.data.DesignDao
import com.example.data.local.ActivityLog
import com.example.data.local.ActivityLogRetention
import com.example.data.local.AppDatabase
import com.example.data.local.LegacyCardSecretReencryptor
import com.example.ui.components.AppFeedback
import com.example.ui.components.FeedbackEvent
import com.example.ui.components.FeedbackType
import com.example.core.security.AesGcmSecretCodec
import com.example.core.security.CardSecretCryptoException
import com.example.core.security.CorruptSecretGuard
import com.example.core.security.CryptoManager
import com.example.core.security.SecretBase64Codec
import com.example.data.telegram.TelegramBotLogic
import com.example.data.telegram.TelegramHelper
import com.example.ui.viewmodel.DesignsViewModel
import androidx.compose.material3.SnackbarDuration
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Base64
import javax.crypto.KeyGenerator

/**
 * B10/B16/B28/B33/B40 regressions:
 *  - legacy card-secret re-encryption touches only legacy rows, CAS-guards
 *    each row against newer writes, and names failures without stopping;
 *  - corrupt saved secrets (router password / bot token) are explicit and
 *    never erased by a blank save;
 *  - Telegram probe results are dropped when token/bot changed mid-flight;
 *  - ActivityLog retention (age + count) and bounded feedback queue;
 *  - DesignsViewModel reserves the mutation slot atomically.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class B10SecretAndRetentionTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun newDb(): AppDatabase {
        installTestCryptoKey()
        return Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    private fun rawValue(db: AppDatabase, sql: String): String? {
        db.openHelper.readableDatabase.query(sql).use { c ->
            return if (c.moveToFirst()) c.getString(0) else null
        }
    }

    @Test
    fun `reencrypt touches only legacy rows and names failures without stopping`() = runBlocking {
        val db = newDb()
        val sql = db.openHelper.writableDatabase
        // Legacy plaintext hotspot row.
        sql.execSQL(
            "INSERT INTO cached_hotspot_users (routerKey,id,routerHost,name,password,profile,limitUptime,comment,disabled,bytesOut,bytesIn) " +
                "VALUES ('rk1','*1','h','user1','plain-pw','default','unlimited','',0,0,0)"
        )
        // Current v2 row: must stay byte-for-byte identical.
        val v2 = CryptoManager.encryptCardSecret(
            "already-safe", com.example.data.local.CardSecretAad.CACHED_HOTSPOT_PASSWORD
        )
        sql.execSQL(
            "INSERT INTO cached_hotspot_users (routerKey,id,routerHost,name,password,profile,limitUptime,comment,disabled,bytesOut,bytesIn) " +
                "VALUES ('rk1','*2','h','user2',?,'default','unlimited','',0,0,0)",
            arrayOf<Any>(v2)
        )
        // Corrupt v1 UM row: fails, is named, does not stop the others.
        sql.execSQL(
            "INSERT INTO cached_usermanager_users (routerKey,username,routerHost,password,profile,active,uptimeUsed,downloadLimit,profileExpired) " +
                "VALUES ('rk1','baduser','h','enc:v1:AAAA:BBBB','default',1,'0s','unlimited',0)"
        )
        // Legacy plaintext journal row.
        sql.execSQL(
            "INSERT INTO batch_journal (batchId,routerKey,routerHost,profileName,mode,state,createdAt,updatedAt,cardsJson) " +
                "VALUES ('j1','rk1','h','p','USER_MANAGER','COMPLETED',1,1,'[]')"
        )

        try {
            LegacyCardSecretReencryptor.reencryptAll(
                db.cacheDao(), db.generatedBatchDao(), db.batchJournalDao()
            )
            fail("corrupt row must surface as a named failure")
        } catch (e: CardSecretCryptoException) {
            assertTrue(e.message!!.contains("cached_usermanager_users"))
            assertTrue(e.message!!.contains("baduser"))
            assertFalse(e.message!!.contains("plain-pw"))
        }

        // Legacy row re-encrypted and readable through the converter.
        val stored1 = rawValue(db, "SELECT password FROM cached_hotspot_users WHERE id='*1'")
        assertTrue(stored1!!.startsWith("enc:v2:"))
        assertEquals("plain-pw", db.cacheDao().getHotspotUsers("rk1")
            .first { it.id == "*1" }.password.plain)
        // v2 row untouched.
        assertEquals(v2, rawValue(db, "SELECT password FROM cached_hotspot_users WHERE id='*2'"))
        // Journal legacy row re-encrypted despite the UM failure.
        assertTrue(rawValue(db, "SELECT cardsJson FROM batch_journal WHERE batchId='j1'")!!
            .startsWith("enc:v2:"))
        // Corrupt row left as-is (not blanked, not overwritten).
        assertEquals("enc:v1:AAAA:BBBB",
            rawValue(db, "SELECT password FROM cached_usermanager_users WHERE username='baduser'"))
        db.close()
    }

    @Test
    fun `reencrypt CAS never overwrites a newer write`() = runBlocking {
        val db = newDb()
        val sql = db.openHelper.writableDatabase
        sql.execSQL(
            "INSERT INTO cached_hotspot_users (routerKey,id,routerHost,name,password,profile,limitUptime,comment,disabled,bytesOut,bytesIn) " +
                "VALUES ('rk1','*1','h','user1','newer-value','default','unlimited','',0,0,0)"
        )
        // Stale expected value (what a sweep read before the newer write):
        val updated = db.cacheDao().reencryptHotspotSecretCas(
            "rk1", "*1", expectedOld = "stale-legacy", newValue = "enc:v2:x:y"
        )
        assertEquals(0, updated)
        assertEquals("newer-value",
            rawValue(db, "SELECT password FROM cached_hotspot_users WHERE id='*1'"))
        db.close()
    }

    @Test
    fun `strict decrypt distinguishes corrupt from blank and plaintext`() {
        val key = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
        val b64 = object : SecretBase64Codec {
            override fun encode(bytes: ByteArray): String = Base64.getEncoder().encodeToString(bytes)
            override fun decode(text: String): ByteArray = Base64.getDecoder().decode(text)
        }
        val codec = AesGcmSecretCodec({ key }, b64)
        assertEquals("", codec.decryptLegacyStrict("").getOrThrow())
        assertEquals("", codec.decryptLegacyStrict(null).getOrThrow())
        assertEquals("old-plain", codec.decryptLegacyStrict("old-plain").getOrThrow())
        assertTrue(codec.decryptLegacyStrict("enc:v1:AAAA:BBBB").isFailure)
        assertTrue(codec.decryptLegacyStrict("enc:v2:AAAA:BBBB").isFailure)

        // Blank overwrite of a corrupt secret is refused; a typed new one is not.
        assertTrue(CorruptSecretGuard.refuseBlankOverwrite(true, ""))
        assertTrue(CorruptSecretGuard.refuseBlankOverwrite(true, "  "))
        assertFalse(CorruptSecretGuard.refuseBlankOverwrite(true, "new-pw"))
        assertFalse(CorruptSecretGuard.refuseBlankOverwrite(false, ""))
    }

    @Test
    fun `corrupt telegram token is explicit and preserved across saves`() {
        installTestCryptoKey()
        val prefs = context.getSharedPreferences("netcraft_telegram_prefs", Context.MODE_PRIVATE)
        val corrupt = "enc:v1:AAAA:BBBB"
        val botsJson = JSONArray().put(JSONObject().apply {
            put("id", "bot1"); put("name", "بوت"); put("token", corrupt)
            put("chatId", "123"); put("isDefault", true)
            put("isConnected", true); put("botUsername", "somebot")
        }).toString()
        prefs.edit().putString("saved_bots_json", botsJson).commit()

        val loaded = TelegramHelper.loadSavedBots(context)
        assertEquals(1, loaded.size)
        assertTrue(loaded[0].tokenDecryptFailed)
        assertEquals("", loaded[0].token)
        assertFalse(loaded[0].isConnected)

        // Saving an unrelated edit (name) with the blank token must not erase it.
        assertTrue(TelegramHelper.saveBots(context, listOf(loaded[0].copy(name = "اسم جديد"))))
        val afterRename = JSONObject(
            JSONArray(prefs.getString("saved_bots_json", null)).getJSONObject(0).toString()
        )
        assertEquals(corrupt, afterRename.optString("token"))
        assertEquals("اسم جديد", afterRename.optString("name"))

        // Explicitly entering a new token replaces it and decrypts back.
        val replacement = loaded[0].copy(token = "123456:AAE-new-token-value-1234567890")
        assertTrue(TelegramHelper.saveBots(context, listOf(replacement)))
        val reloaded = TelegramHelper.loadSavedBots(context)
        assertFalse(reloaded[0].tokenDecryptFailed)
        assertEquals(replacement.token, reloaded[0].token)
    }

    @Test
    fun `telegram probe result is dropped when token or bot changed`() {
        val capture = TelegramBotLogic.captureProbe("bot1", "123456:token-a")
        assertTrue(TelegramBotLogic.isProbeStillCurrent(capture, "bot1", "123456:token-a"))
        assertTrue(TelegramBotLogic.isProbeStillCurrent(capture, "bot1", " 123456:token-a "))
        assertFalse(TelegramBotLogic.isProbeStillCurrent(capture, "bot1", "123456:token-b"))
        assertFalse(TelegramBotLogic.isProbeStillCurrent(capture, "bot2", "123456:token-a"))
        // Fingerprint never contains the token.
        assertFalse(capture.tokenFingerprint.contains("token-a"))

        assertTrue(TelegramBotLogic.shouldPreserveStoredToken(true, ""))
        assertFalse(TelegramBotLogic.shouldPreserveStoredToken(true, "123456:new"))
        assertFalse(TelegramBotLogic.shouldPreserveStoredToken(false, ""))
    }

    @Test
    fun `activity log retention prunes by age and count`() = runBlocking {
        val db = newDb()
        val dao = db.activityLogDao()
        val now = System.currentTimeMillis()
        dao.insertLogRow(ActivityLog(timestamp = now - ActivityLogRetention.MAX_AGE_MS - 1,
            action = "old", details = "", routerHost = "h"))
        dao.insertLog(ActivityLog(timestamp = now, action = "new", details = "", routerHost = "h"))
        var logs = dao.getAllLogs().first()
        assertEquals(listOf("new"), logs.map { it.action })

        // Count cap: bulk-plant rows, one insert enforces the bound.
        val sql = db.openHelper.writableDatabase
        sql.beginTransaction()
        try {
            repeat(ActivityLogRetention.MAX_ROWS + 5) { i ->
                sql.execSQL(
                    "INSERT INTO activity_logs (timestamp,action,details,routerHost) VALUES (?,?,?,?)",
                    arrayOf<Any>(now + i, "bulk$i", "", "h")
                )
            }
            sql.setTransactionSuccessful()
        } finally {
            sql.endTransaction()
        }
        dao.insertLog(ActivityLog(timestamp = now + 100_000, action = "trigger",
            details = "", routerHost = "h"))
        val count = rawValue(db, "SELECT COUNT(*) FROM activity_logs")!!.toInt()
        assertEquals(ActivityLogRetention.MAX_ROWS, count)
        // Read cap holds regardless of table size.
        logs = dao.getAllLogs().first()
        assertEquals(ActivityLogRetention.QUERY_LIMIT, logs.size)
        assertEquals("trigger", logs.first().action)
        db.close()
    }

    @Test
    fun `feedback queue is bounded and drops oldest`() {
        val channel = AppFeedback.newEventChannel()
        repeat(AppFeedback.QUEUE_CAPACITY + 10) { i ->
            channel.trySend(FeedbackEvent("m$i", FeedbackType.INFO, SnackbarDuration.Short, null, null))
        }
        val drained = mutableListOf<String>()
        while (true) {
            val result = channel.tryReceive()
            if (result.isFailure) break
            drained += result.getOrThrow().message
        }
        assertEquals(AppFeedback.QUEUE_CAPACITY, drained.size)
        assertEquals("m${AppFeedback.QUEUE_CAPACITY + 9}", drained.last())
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `designs mutation slot is reserved atomically before launch`() {
        // One scheduler shared by Main and the test body: slot reservation is
        // synchronous (compareAndSet before launch), but coroutine completion
        // is not a synchronous contract, so completion is driven explicitly
        // with advanceUntilIdle instead of assumed to have already happened.
        val dispatcher = UnconfinedTestDispatcher()
        Dispatchers.setMain(dispatcher)
        runTest(dispatcher) {
            val gate = CompletableDeferred<Unit>()
            var insertCount = 0
            val rows = MutableStateFlow(listOf(Design(id = "d1", name = "one")))
            val dao = object : DesignDao {
                override fun getAllDesigns(): Flow<List<Design>> = rows
                override fun getDesignById(id: String): Flow<Design?> =
                    rows.map { list -> list.firstOrNull { it.id == id } }
                override suspend fun insertDesign(design: Design) {
                    insertCount++
                    gate.await()
                    rows.update { list -> list.map { if (it.id == design.id) design else it } }
                }
                override suspend fun updateDesign(design: Design): Int {
                    val existed = rows.value.any { it.id == design.id }
                    insertDesign(design)
                    return if (existed) 1 else 0
                }
                override suspend fun updateBackground(
                    id: String,
                    bgOn: Boolean,
                    bgUrl: String?,
                    bgType: com.example.data.BackgroundType,
                ): Int {
                    var updated = 0
                    rows.update { list ->
                        list.map { design ->
                            if (design.id == id) {
                                updated = 1
                                design.copy(bgOn = bgOn, bgUrl = bgUrl, bgType = bgType)
                            } else {
                                design
                            }
                        }
                    }
                    return updated
                }
                override suspend fun deleteDesign(design: Design) = deleteDesignById(design.id)
                override suspend fun deleteDesignById(id: String) {
                    rows.update { list -> list.filter { it.id != id } }
                }
                override suspend fun getDesignCount(): Int = rows.value.size
            }
            val vm = DesignsViewModel(dao)
            vm.saveDesign(Design(id = "d1", name = "first"))
            // Slot is taken synchronously; concurrent mutations are refused.
            assertTrue(vm.isMutating.value)
            vm.saveDesign(Design(id = "d1", name = "second"))
            vm.deleteDesign("d1")
            assertEquals(1, insertCount)
            assertEquals(1, rows.value.size)

            gate.complete(Unit)
            advanceUntilIdle()
            assertFalse(vm.isMutating.value)
            assertEquals("first", rows.value.first().name)
            // Slot released: a later mutation is accepted and runs to completion.
            vm.saveDesign(Design(id = "d1", name = "third"))
            advanceUntilIdle()
            assertEquals(2, insertCount)
            assertEquals("third", rows.value.first().name)
            assertFalse(vm.isMutating.value)
        }
    }
}
