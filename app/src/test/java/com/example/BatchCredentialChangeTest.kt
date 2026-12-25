package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.CredentialChangeItem
import com.example.data.local.RouterConnection
import com.example.data.local.RouterIdentity
import com.example.data.local.decodeCredentialChangeItems
import com.example.data.local.encodeCredentialChangeItems
import com.example.data.local.fromCards
import com.example.data.local.toCards
import com.example.data.model.UserManagerUser
import com.example.data.repository.MikroTikRepository
import com.example.domain.cards.BatchCredentialChange
import com.example.domain.cards.CredentialStrength
import com.example.ui.screens.GeneratedBatchRecord
import com.example.ui.screens.batchDrift
import com.example.ui.screens.parseImportedBatchUsersDetailed
import com.example.ui.screens.resolveCards
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Regression for bulk credential edits: collision-complete rename plans
 * with safe chain order, fixed/4-digit strength honesty, encrypted
 * journal round-trip, stale-record reconciliation, legacy text import,
 * and repository execution against a stateful v6 mock (fresh validation,
 * trap vs ambiguous stop, resume without re-applying successes).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BatchCredentialChangeTest {

    // ---- Planner: collisions, skipped cards, chains, cycles ----

    @Test
    fun `rename colliding with unchanged selected card is refused`() {
        // Audit case: xB -> B while B is selected but unchanged (skipped).
        val plan = BatchCredentialChange.planEdgeRename(
            selected = listOf("xB", "B"),
            allExistingNames = setOf("xB", "B"),
            operation = BatchCredentialChange.EdgeOperation.REMOVE_PREFIX,
            edge = "x",
        )
        assertFalse(plan.isExecutable)
        assertEquals(listOf("B"), plan.skippedUnchanged)
        assertTrue(plan.errorsAr.any { it.contains("موجود أصلاً") })
        assertTrue(plan.renames.isEmpty())
    }

    @Test
    fun `rename chain executes in safe order`() {
        // xxB -> xB must wait until xB -> B vacates xB.
        val plan = BatchCredentialChange.planEdgeRename(
            selected = listOf("xxB", "xB"),
            allExistingNames = setOf("xxB", "xB"),
            operation = BatchCredentialChange.EdgeOperation.REMOVE_PREFIX,
            edge = "x",
        )
        assertTrue(plan.errorsAr.toString(), plan.isExecutable)
        assertEquals(
            listOf("xB" to "B", "xxB" to "xB"),
            plan.renames.map { it.oldName to it.newName },
        )
        // Adding a prefix chains the other way: xB -> xxB first.
        val add = BatchCredentialChange.planEdgeRename(
            selected = listOf("B", "xB"),
            allExistingNames = setOf("B", "xB"),
            operation = BatchCredentialChange.EdgeOperation.ADD_PREFIX,
            edge = "x",
        )
        assertTrue(add.errorsAr.toString(), add.isExecutable)
        assertEquals(
            listOf("xB" to "xxB", "B" to "xB"),
            add.renames.map { it.oldName to it.newName },
        )
    }

    @Test
    fun `cyclic generic rename plan is refused by ordering`() {
        val cyclic = listOf(
            BatchCredentialChange.Rename("a", "b"),
            BatchCredentialChange.Rename("b", "a"),
        )
        assertNull(
            BatchCredentialChange.orderRenamesSafely(cyclic, setOf("a", "b"))
        )
        val staying = listOf(BatchCredentialChange.Rename("a", "b"))
        assertNull(
            BatchCredentialChange.orderRenamesSafely(staying, setOf("a", "b"))
        )
    }

    @Test
    fun `fixed password warning names strength and sharing`() {
        val weak = BatchCredentialChange.planPasswords(
            listOf("c1", "c2"),
            BatchCredentialChange.PasswordMode.FIXED,
            fixedPassword = "1234",
        )
        assertNotNull(weak.weakWarningAr)
        assertTrue(weak.weakWarningAr!!.contains("تسريب كرت واحد"))
        assertTrue(weak.weakWarningAr.contains("ضعيفة"))
        assertTrue(
            BatchCredentialChange.assessFixedPassword("1234").bits < 20.0
        )
        assertTrue(
            BatchCredentialChange.assessFixedPassword("aaaaaaaa").weak
        )
        val strong = BatchCredentialChange.assessFixedPassword("Xq9!mZ2#vL8&pR4")
        assertFalse(strong.weak)
        // Even a strong fixed password warns about sharing.
        assertTrue(strong.warningAr.contains("تسريب كرت واحد"))
    }

    @Test
    fun `four digit password is weak regardless of username length`() {
        assertEquals(
            13.288,
            BatchCredentialChange.passwordOnlyBits(
                BatchCredentialChange.PasswordMode.RANDOM_FOUR_DIGIT
            ),
            0.001,
        )
        assertTrue(
            BatchCredentialChange.generationPasswordRequiresConfirmation(
                CredentialStrength.UM_CARD_TYPE_FOUR_DIGIT
            )
        )
        val warning = BatchCredentialChange.generationPasswordWarningAr(
            CredentialStrength.UM_CARD_TYPE_FOUR_DIGIT
        )
        assertNotNull(warning)
        assertTrue(warning!!.contains("طول اسم المستخدم لا يحميها"))
        assertFalse(
            BatchCredentialChange.generationPasswordRequiresConfirmation(
                CredentialStrength.UM_CARD_TYPE_COMBINED
            )
        )
        // Combined total with a long name passes, password alone does not.
        val assessment = CredentialStrength.assessUm(
            pattern = CredentialStrength.UM_DEFAULT_NAME_PATTERN,
            totalLength = 12,
            prefixLength = 0,
            suffixLength = 0,
            cardType = CredentialStrength.UM_CARD_TYPE_FOUR_DIGIT,
        )
        assertFalse(assessment.requiresConfirmation)
    }

    @Test
    fun `ambiguous failure classification and summary naming`() {
        assertEquals(
            BatchCredentialChange.ItemStatus.FAILED,
            BatchCredentialChange.classifyWriteFailure(wasTrap = true),
        )
        assertEquals(
            BatchCredentialChange.ItemStatus.UNKNOWN,
            BatchCredentialChange.classifyWriteFailure(wasTrap = false),
        )
        assertTrue(
            BatchCredentialChange.isAmbiguousTimeoutMessage(
                "انتهت المهلة أثناء تنفيذ /tool/user-manager/user/set؛ " +
                    "قد يكون الراوتر نفّذ الأمر"
            )
        )
        val items = listOf(
            BatchCredentialChange.ItemOutcome(
                "ok", newPassword = "secret1",
                status = BatchCredentialChange.ItemStatus.APPLIED,
            ),
            BatchCredentialChange.ItemOutcome(
                "bad", newPassword = "secret2",
                status = BatchCredentialChange.ItemStatus.FAILED,
                error = "trap",
            ),
            BatchCredentialChange.ItemOutcome(
                "maybe", newPassword = "secret3",
                status = BatchCredentialChange.ItemStatus.UNKNOWN,
            ),
            BatchCredentialChange.ItemOutcome(
                "later", newPassword = "secret4",
                status = BatchCredentialChange.ItemStatus.NOT_ATTEMPTED,
            ),
        )
        val summary = BatchCredentialChange.resultSummaryAr(
            "تغيير كلمات مرور دفعة", items, "CRED-test",
        )
        assertTrue(summary.contains("bad"))
        assertTrue(summary.contains("maybe"))
        assertTrue(summary.contains("later"))
        assertTrue(summary.contains("CRED-test"))
        assertFalse(summary.contains("secret"))
        assertEquals(
            listOf("bad", "maybe", "later"),
            BatchCredentialChange.remainingForResume(items).map { it.oldName },
        )
        assertFalse(items[0].toString().contains("secret1"))
    }

    // ---- Journal + record reconciliation (pure/local) ----

    @Test
    fun `credential journal items round trip without leaking password`() {
        val items = listOf(
            CredentialChangeItem(
                oldName = "c1", newPassword = "new-secret", status = "UNKNOWN",
                error = "timeout",
            ),
            CredentialChangeItem(
                oldName = "xB", newName = "B", status = "PENDING",
            ),
            CredentialChangeItem(
                oldName = "c2", newPassword = "", status = "APPLIED",
            ),
        )
        val decoded = decodeCredentialChangeItems(
            encodeCredentialChangeItems(items)
        )
        assertEquals(items, decoded)
        assertEquals("new-secret", decoded[0].newPassword)
        assertFalse(items[0].toString().contains("new-secret"))
        try {
            decodeCredentialChangeItems(
                com.example.data.local.StoredCardsJson("not json")
            )
            org.junit.Assert.fail("corrupt credential journal must throw")
        } catch (e: IllegalStateException) {
            assertTrue(e.message!!.contains("تالفة"))
        }
    }

    @Test
    fun `resolveCards uses live credential and drift names stale cards`() {
        val batch = GeneratedBatchRecord(
            batchId = "B1", date = "", profileName = "p1", count = 3,
            pricePerCard = 0, prefix = "",
            cards = listOf(
                UserManagerUser("c1", password = "old1", profile = "p1"),
                UserManagerUser("c2", password = "old2", profile = "p1"),
                UserManagerUser("gone", password = "old3", profile = "p1"),
            ),
        )
        val live = listOf(
            UserManagerUser("c1", password = "new1", profile = "p1"),
            UserManagerUser("c2", password = "old2", profile = "p1"),
        )
        val resolved = batch.resolveCards(live)
        assertEquals(listOf("c1", "c2"), resolved.map { it.username })
        assertEquals("new1", resolved[0].password)
        val drift = batch.batchDrift(live)
        assertEquals(listOf("c1"), drift.passwordChanged)
        assertEquals(listOf("gone"), drift.missing)
        assertTrue(drift.hasDrift)
        // No live list: frozen record is all we have, no drift claimed.
        assertEquals(3, batch.resolveCards(emptyList()).size)
        assertFalse(batch.batchDrift(emptyList()).compared)
    }

    @Test
    fun `legacy text import bare username is empty never same as name`() {
        val parsed = parseImportedBatchUsersDetailed(
            "TK1,4829\nTK2\nTK3,\nTK4,بدون كلمة مرور\nTK1,9999\nbad name,123456"
        )
        assertEquals(
            listOf("TK1" to "4829", "TK2" to "", "TK3" to "", "TK4" to ""),
            parsed.users,
        )
        assertEquals(listOf("TK2"), parsed.bareUsernames)
        assertEquals(listOf("TK1"), parsed.duplicateUsernames)
        assertEquals(1, parsed.invalidLines.size)
        assertTrue(parsed.users.none { it.first == it.second && it.second.isNotEmpty() })
    }

    // ---- Bulk delete/enable/disable reconcile (pure) ----

    @Test
    fun `bulk reconcile distinguishes absent already-state and pending`() {
        val change = BatchCredentialChange
        fun item(name: String) = BatchCredentialChange.ItemOutcome(oldName = name)
        val fresh = mapOf("on" to false, "off" to true)
        // Fresh delete plan: absent is a named failure, present pending.
        val deleteFresh = change.reconcileBulkItems(
            BatchCredentialChange.BulkAction.DELETE,
            listOf(item("on"), item("gone")), fresh, isResume = false,
        )
        assertEquals(
            listOf(BatchCredentialChange.ItemStatus.PENDING, BatchCredentialChange.ItemStatus.FAILED),
            deleteFresh.map { it.status },
        )
        // Resume delete: absent counts applied (lost reply landed).
        val deleteResume = change.reconcileBulkItems(
            BatchCredentialChange.BulkAction.DELETE,
            listOf(item("gone")), fresh, isResume = true,
        )
        assertEquals(BatchCredentialChange.ItemStatus.APPLIED, deleteResume.single().status)
        // Toggle already in target state: applied without a write.
        val disable = change.reconcileBulkItems(
            BatchCredentialChange.BulkAction.DISABLE,
            listOf(item("on"), item("off"), item("gone")), fresh,
            isResume = false,
        )
        assertEquals(
            listOf(
                BatchCredentialChange.ItemStatus.PENDING,
                BatchCredentialChange.ItemStatus.APPLIED,
                BatchCredentialChange.ItemStatus.FAILED,
            ),
            disable.map { it.status },
        )
        assertNotNull(change.validateBulkUsernames(emptyList()))
        assertNotNull(change.validateBulkUsernames(listOf("a", "a")))
        assertNull(change.validateBulkUsernames(listOf("a", "b")))
    }

    // ---- Repository execution against a stateful v6 mock ----

    private class MockUmState {
        // username -> (id, password)
        val users = linkedMapOf<String, Pair<String, String>>()
        var trapOnSetFor: String? = null
        var fatalOnSetFor: String? = null
        var trapOnRemoveFor: String? = null
        var fatalOnRemoveFor: String? = null
        val disabledByName = mutableMapOf<String, Boolean>()
        var profilePrice = 100
        var slowUserPrintMs = 0L

        fun add(name: String, password: String) {
            users[name] = "*${users.size + 1}" to password
        }

        fun handler(words: List<String>): List<List<String>> {
            val cmd = words.firstOrNull() ?: return listOf(listOf("!done"))
            fun arg(key: String): String? = words.firstOrNull {
                it.startsWith("=$key=")
            }?.removePrefix("=$key=")
            return when (cmd) {
                "/system/resource/print" -> listOf(
                    listOf("!re", "=version=6.49.21", "=board-name=TestBoard"),
                    listOf("!done"),
                )
                "/tool/user-manager/customer/print" -> listOf(
                    listOf("!re", "=.id=*1", "=login=admin"), listOf("!done"),
                )
                "/tool/user-manager/profile/print" -> listOf(
                    listOf(
                        "!re", "=.id=*9", "=name=p1",
                        "=price=$profilePrice", "=validity=30d",
                        "=override-shared-users=1",
                    ),
                    listOf("!done"),
                )
                "/tool/user-manager/user/print" -> {
                    if (slowUserPrintMs > 0) Thread.sleep(slowUserPrintMs)
                    users.map { (name, idPw) ->
                        listOf(
                            "!re", "=.id=${idPw.first}", "=username=$name",
                            "=password=${idPw.second}", "=actual-profile=p1",
                            "=disabled=${if (disabledByName[name] == true) "yes" else "no"}",
                            "=uptime-used=0s", "=comment=",
                        )
                    } + listOf(listOf("!done"))
                }
                "/tool/user-manager/user/set" -> {
                    val numbers = arg("numbers")
                    val name = users.entries.firstOrNull {
                        it.value.first == numbers || it.key == numbers
                    }?.key
                    when {
                        name == null -> listOf(
                            listOf("!trap", "=message=no such user"),
                        )
                        name == trapOnSetFor -> listOf(
                            listOf("!trap", "=message=simulated refusal"),
                        )
                        else -> {
                            val id = users.getValue(name).first
                            val newName = arg("username") ?: arg("name") ?: name
                            val newPassword = arg("password")
                                ?: users.getValue(name).second
                            users.remove(name)
                            users[newName] = id to newPassword
                            val wasDisabled = disabledByName.remove(name)
                            disabledByName[newName] = when (arg("disabled")) {
                                "yes" -> true
                                "no" -> false
                                else -> wasDisabled ?: false
                            }
                            if (name == fatalOnSetFor) {
                                // Applied, but the reply is lost.
                                listOf(listOf("!fatal"))
                            } else {
                                listOf(listOf("!done"))
                            }
                        }
                    }
                }
                "/tool/user-manager/user/remove" -> {
                    val numbers = arg("numbers")
                    val name = users.entries.firstOrNull {
                        it.value.first == numbers || it.key == numbers
                    }?.key
                    when {
                        name == null -> listOf(
                            listOf("!trap", "=message=no such user"),
                        )
                        name == trapOnRemoveFor -> listOf(
                            listOf("!trap", "=message=simulated refusal"),
                        )
                        else -> {
                            users.remove(name)
                            disabledByName.remove(name)
                            if (name == fatalOnRemoveFor) {
                                // Removed, but the reply is lost.
                                listOf(listOf("!fatal"))
                            } else {
                                listOf(listOf("!done"))
                            }
                        }
                    }
                }
                else -> listOf(listOf("!done"))
            }
        }
    }

    private fun connect(
        server: ScriptableMockServer,
        db: AppDatabase,
    ): MikroTikRepository {
        installTestCryptoKey()
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = MikroTikRepository(
            context, db.activityLogDao(), db.cacheDao(),
            db.batchJournalDao(), db.generatedBatchDao(),
            db.cardOutboxDao(), db.credentialChangeJournalDao(),
            db.batchCredentialStaleDao(),
        )
        var success = false
        var error: String? = null
        repo.connectToRouter(
            RouterConnection(
                name = "t", host = "127.0.0.1", port = server.port,
                username = "admin", password = "1234", useSsl = false,
            ),
            onSuccess = { success = true },
            onError = { error = it },
        )
        pumpMainUntil(15_000) { success || error != null }
        assertTrue("connect failed: $error", success)
        return repo
    }

    private fun newDb(): AppDatabase {
        val context = ApplicationProvider.getApplicationContext<Context>()
        return Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .build()
    }

    private fun operationIdFrom(message: String): String =
        Regex("CRED-[0-9a-fA-F-]+").find(message)?.value
            ?: error("no operation id in: $message")

    @Test
    fun `password batch trap names failed updates record and resumes only failed`() =
        runBlocking {
            val server = ScriptableMockServer()
            try {
                val state = MockUmState()
                state.add("c1", "old1"); state.add("c2", "old2")
                state.add("c3", "old3")
                state.trapOnSetFor = "c2"
                server.handler = state::handler
                val db = newDb()
                val repo = connect(server, db)
                val connection = repo.currentConnection.value!!
                db.generatedBatchDao().insert(
                    com.example.data.local.GeneratedBatchEntity.fromCards(
                        batchId = "BATCH-1",
                        routerKey = RouterIdentity.of(connection),
                        date = "2026/01/01", profileName = "p1",
                        pricePerCard = 100, prefix = "c",
                        routerHost = connection.host,
                        cards = listOf(
                            UserManagerUser("c1", password = "old1", profile = "p1"),
                            UserManagerUser("c2", password = "old2", profile = "p1"),
                            UserManagerUser("c3", password = "old3", profile = "p1"),
                        ),
                    ).copy(printedAtEpochMs = 12345L)
                )

                var error: String? = null
                repo.bulkChangeUserManagerPasswords(
                    listOf(
                        BatchCredentialChange.PasswordChange("c1", "new1"),
                        BatchCredentialChange.PasswordChange("c2", "new2"),
                        BatchCredentialChange.PasswordChange("c3", "new3"),
                    ),
                    onSuccess = { error = "unexpected success" },
                    onError = { error = it },
                )
                pumpMainUntil { error != null }
                assertTrue(error!!, error!!.contains("c2"))
                assertEquals("new1", state.users["c1"]?.second)
                assertEquals("old2", state.users["c2"]?.second)
                assertEquals("new3", state.users["c3"]?.second)

                val operationId = operationIdFrom(error!!)
                val journal = db.credentialChangeJournalDao().byId(operationId)
                assertNotNull(journal)
                assertEquals("PARTIAL", journal!!.state)
                assertEquals(
                    listOf("APPLIED", "FAILED", "APPLIED"),
                    journal.items().map { it.status },
                )
                assertEquals("new2", journal.items()[1].newPassword)

                // Batch record rewritten for applied cards only, printed-at kept.
                val record = db.generatedBatchDao().getById("BATCH-1")!!
                assertEquals(12345L, record.printedAtEpochMs)
                assertEquals(
                    listOf("new1", "old2", "new3"),
                    record.toCards().map { it.password },
                )

                // Resume writes ONLY the failed card, same journaled password.
                state.trapOnSetFor = null
                val setsBefore = server.commandsMatching(
                    "/tool/user-manager/user/set"
                ).size
                var resumed: Int? = null
                var resumeError: String? = null
                repo.resumeCredentialChange(
                    operationId,
                    onSuccess = { resumed = it },
                    onError = { resumeError = it },
                )
                pumpMainUntil { resumed != null || resumeError != null }
                assertEquals("resume error: $resumeError", 3, resumed)
                assertEquals("new2", state.users["c2"]?.second)
                assertEquals(
                    setsBefore + 1,
                    server.commandsMatching("/tool/user-manager/user/set").size,
                )
                assertEquals(
                    "COMPLETED",
                    db.credentialChangeJournalDao().byId(operationId)!!.state,
                )
                assertEquals(
                    listOf("new1", "new2", "new3"),
                    db.generatedBatchDao().getById("BATCH-1")!!
                        .toCards().map { it.password },
                )
            } finally {
                server.shutdown()
            }
        }

    @Test
    fun `ambiguous write stops batch marks stale and resume reconciles`() =
        runBlocking {
            val server = ScriptableMockServer()
            try {
                val state = MockUmState()
                state.add("c1", "old1"); state.add("c2", "old2")
                state.add("c3", "old3")
                state.fatalOnSetFor = "c2"
                server.handler = state::handler
                val db = newDb()
                val repo = connect(server, db)
                val connection = repo.currentConnection.value!!
                val routerKey = RouterIdentity.of(connection)
                db.generatedBatchDao().insert(
                    com.example.data.local.GeneratedBatchEntity.fromCards(
                        batchId = "BATCH-2", routerKey = routerKey,
                        date = "2026/01/01", profileName = "p1",
                        pricePerCard = 100, prefix = "c",
                        routerHost = connection.host,
                        cards = listOf(
                            UserManagerUser("c1", password = "old1", profile = "p1"),
                            UserManagerUser("c2", password = "old2", profile = "p1"),
                            UserManagerUser("c3", password = "old3", profile = "p1"),
                        ),
                    )
                )

                var error: String? = null
                repo.bulkChangeUserManagerPasswords(
                    listOf(
                        BatchCredentialChange.PasswordChange("c1", "new1"),
                        BatchCredentialChange.PasswordChange("c2", "new2"),
                        BatchCredentialChange.PasswordChange("c3", "new3"),
                    ),
                    onSuccess = { error = "unexpected success" },
                    onError = { error = it },
                )
                pumpMainUntil { error != null }
                // c3 was never attempted after the ambiguous c2 write.
                assertEquals("old3", state.users["c3"]?.second)
                assertTrue(error!!, error!!.contains("غير مؤكدة"))
                assertTrue(error!!.contains("c3"))
                val operationId = operationIdFrom(error!!)
                val journal = db.credentialChangeJournalDao().byId(operationId)!!
                assertEquals(
                    listOf("APPLIED", "UNKNOWN", "NOT_ATTEMPTED"),
                    journal.items().map { it.status },
                )
                // Record: c1 updated, c2/c3 frozen; batch marked stale.
                assertEquals(
                    listOf("new1", "old2", "old3"),
                    db.generatedBatchDao().getById("BATCH-2")!!
                        .toCards().map { it.password },
                )
                assertEquals(
                    listOf("BATCH-2"),
                    db.batchCredentialStaleDao().forRouter(routerKey)
                        .map { it.batchId },
                )

                state.fatalOnSetFor = null
                var resumed: Int? = null
                var resumeError: String? = null
                repo.resumeCredentialChange(
                    operationId,
                    onSuccess = { resumed = it },
                    onError = { resumeError = it },
                )
                pumpMainUntil { resumed != null || resumeError != null }
                assertEquals("resume error: $resumeError", 3, resumed)
                assertEquals("new2", state.users["c2"]?.second)
                assertEquals("new3", state.users["c3"]?.second)
                assertTrue(
                    db.batchCredentialStaleDao().forRouter(routerKey).isEmpty()
                )
                assertEquals(
                    listOf("new1", "new2", "new3"),
                    db.generatedBatchDao().getById("BATCH-2")!!
                        .toCards().map { it.password },
                )
            } finally {
                server.shutdown()
            }
        }

    @Test
    fun `rename chain uses username field and fresh collision writes nothing`() =
        runBlocking {
            val server = ScriptableMockServer()
            try {
                val state = MockUmState()
                state.add("xxB", "pw1"); state.add("xB", "pw2")
                state.add("taken", "pw3")
                server.handler = state::handler
                val db = newDb()
                val repo = connect(server, db)

                // Fresh collision: target exists unselected -> zero writes.
                var collisionError: String? = null
                repo.bulkRenameUserManagerUsers(
                    listOf(BatchCredentialChange.Rename("xB", "taken")),
                    onSuccess = { collisionError = "unexpected success" },
                    onError = { collisionError = it },
                )
                pumpMainUntil { collisionError != null }
                assertTrue(collisionError!!, collisionError!!.contains("taken"))
                assertEquals(
                    0,
                    server.commandsMatching("/tool/user-manager/user/set").size,
                )

                val plan = BatchCredentialChange.planEdgeRename(
                    selected = listOf("xxB", "xB"),
                    allExistingNames = setOf("xxB", "xB", "taken"),
                    operation = BatchCredentialChange.EdgeOperation.REMOVE_PREFIX,
                    edge = "x",
                )
                assertTrue(plan.isExecutable)
                var done: Int? = null
                var error: String? = null
                repo.bulkRenameUserManagerUsers(
                    plan.renames,
                    onSuccess = { done = it },
                    onError = { error = it },
                )
                pumpMainUntil { done != null || error != null }
                assertEquals("rename error: $error", 2, done)
                assertEquals(setOf("B", "xB", "taken"), state.users.keys)
                val setCommands = server.commandsMatching(
                    "/tool/user-manager/user/set"
                )
                assertTrue(setCommands.all { words ->
                    words.any { it.startsWith("=username=") } &&
                        words.none { it.startsWith("=name=") }
                })
                // Safe order: xB -> B before xxB -> xB.
                assertTrue(setCommands[0].contains("=username=B"))
                assertTrue(setCommands[1].contains("=username=xB"))
            } finally {
                server.shutdown()
            }
        }

    @Test
    fun `sync before generation refreshes profiles price with proplist`() {
        val server = ScriptableMockServer()
        try {
            val state = MockUmState()
            state.add("c1", "old1")
            state.profilePrice = 777
            server.handler = state::handler
            val db = newDb()
            val repo = connect(server, db)
            var completed = false
            var error: String? = null
            repo.syncVoucherCards(
                useUserManager = true,
                onComplete = { completed = true },
                onError = { error = it },
            )
            pumpMainUntil { completed || error != null }
            assertTrue("sync error: $error", completed)
            assertEquals(
                777,
                repo.userManagerProfiles.value.first { it.name == "p1" }.price,
            )
            val prints = server.commandsMatching("/tool/user-manager/user/print")
            assertTrue(prints.any { words ->
                words.any { it.startsWith(".proplist=") && it.contains("username") }
            })
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun `second credential operation is refused while one is in flight`() {
        val server = ScriptableMockServer()
        try {
            val state = MockUmState()
            state.add("c1", "old1")
            server.handler = state::handler
            val db = newDb()
            val repo = connect(server, db)
            // Slow the fresh read so the first operation stays in flight.
            state.slowUserPrintMs = 2_000
            var firstDone: Int? = null
            var firstError: String? = null
            repo.bulkChangeUserManagerPasswords(
                listOf(BatchCredentialChange.PasswordChange("c1", "new1")),
                onSuccess = { firstDone = it },
                onError = { firstError = it },
            )
            var secondError: String? = null
            repo.bulkChangeUserManagerPasswords(
                listOf(BatchCredentialChange.PasswordChange("c1", "other")),
                onSuccess = { secondError = "unexpected success" },
                onError = { secondError = it },
            )
            pumpMainUntil { secondError != null }
            assertTrue(secondError!!, secondError!!.contains("جارية"))
            state.slowUserPrintMs = 0
            pumpMainUntil(15_000) { firstDone != null || firstError != null }
            assertEquals("first error: $firstError", 1, firstDone)
            assertEquals("new1", state.users["c1"]?.second)
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun `bulk delete ambiguous stops names rest and resume finishes`() =
        runBlocking {
            val server = ScriptableMockServer()
            try {
                val state = MockUmState()
                state.add("c1", "pw1"); state.add("c2", "pw2")
                state.add("c3", "pw3")
                state.fatalOnRemoveFor = "c2"
                server.handler = state::handler
                val db = newDb()
                val repo = connect(server, db)
                val connection = repo.currentConnection.value!!
                val routerKey = RouterIdentity.of(connection)
                db.generatedBatchDao().insert(
                    com.example.data.local.GeneratedBatchEntity.fromCards(
                        batchId = "BATCH-DEL", routerKey = routerKey,
                        date = "2026/01/01", profileName = "p1",
                        pricePerCard = 100, prefix = "c",
                        routerHost = connection.host,
                        cards = listOf(
                            UserManagerUser("c1", password = "pw1", profile = "p1"),
                            UserManagerUser("c2", password = "pw2", profile = "p1"),
                            UserManagerUser("c3", password = "pw3", profile = "p1"),
                        ),
                    )
                )
                var error: String? = null
                repo.bulkDeleteUserManagerUsers(
                    listOf("c1", "c2", "c3"),
                    onSuccess = { error = "unexpected success" },
                    onError = { error = it },
                )
                pumpMainUntil { error != null }
                // c2 removed but reply lost (UNKNOWN); c3 never attempted.
                assertEquals(setOf("c3"), state.users.keys)
                assertTrue(error!!, error!!.contains("غير مؤكدة"))
                assertTrue(error!!.contains("لم تُحاول"))
                assertTrue(error!!.contains("c3"))
                val operationId = operationIdFrom(error!!)
                val journal = db.credentialChangeJournalDao().byId(operationId)!!
                assertEquals("DELETE", journal.kind)
                assertEquals(
                    listOf("APPLIED", "UNKNOWN", "NOT_ATTEMPTED"),
                    journal.items().map { it.status },
                )
                // Frozen record: c1 gone, c2/c3 kept, batch stale-marked.
                assertEquals(
                    listOf("c2", "c3"),
                    db.generatedBatchDao().getById("BATCH-DEL")!!
                        .toCards().map { it.username },
                )
                assertEquals(
                    listOf("BATCH-DEL"),
                    db.batchCredentialStaleDao().forRouter(routerKey)
                        .map { it.batchId },
                )
                // Resume: c2 absent counts applied, only c3 is removed.
                state.fatalOnRemoveFor = null
                val removesBefore = server.commandsMatching(
                    "/tool/user-manager/user/remove"
                ).size
                var resumed: Int? = null
                var resumeError: String? = null
                repo.resumeCredentialChange(
                    operationId,
                    onSuccess = { resumed = it },
                    onError = { resumeError = it },
                )
                pumpMainUntil { resumed != null || resumeError != null }
                assertEquals("resume error: $resumeError", 3, resumed)
                assertTrue(state.users.isEmpty())
                assertEquals(
                    removesBefore + 1,
                    server.commandsMatching("/tool/user-manager/user/remove").size,
                )
                assertEquals(
                    0,
                    db.generatedBatchDao().getById("BATCH-DEL")!!.count,
                )
            } finally {
                server.shutdown()
            }
        }

    @Test
    fun `bulk disable skips already disabled and trap names failed`() =
        runBlocking {
        val server = ScriptableMockServer()
        try {
            val state = MockUmState()
            state.add("c1", "pw1"); state.add("c2", "pw2")
            state.add("c3", "pw3")
            state.disabledByName["c2"] = true
            state.trapOnSetFor = "c3"
            server.handler = state::handler
            val db = newDb()
            val repo = connect(server, db)
            var error: String? = null
            repo.bulkToggleUserManagerUsers(
                listOf("c1", "c2", "c3"),
                active = false,
                onSuccess = { error = "unexpected success" },
                onError = { error = it },
            )
            pumpMainUntil { error != null }
            assertTrue(error!!, error!!.contains("فشل مؤكد"))
            assertTrue(error!!.contains("c3"))
            assertEquals(true, state.disabledByName["c1"])
            assertEquals(true, state.disabledByName["c2"])
            // Only c1 and c3 were written; c2 already disabled.
            assertEquals(
                2,
                server.commandsMatching("/tool/user-manager/user/set").size,
            )
            val journal = db.credentialChangeJournalDao()
                .byId(operationIdFrom(error!!))!!
            assertEquals("DISABLE", journal.kind)
            assertEquals(
                listOf("APPLIED", "APPLIED", "FAILED"),
                journal.items().map { it.status },
            )
        } finally {
            server.shutdown()
        }
    }
}
