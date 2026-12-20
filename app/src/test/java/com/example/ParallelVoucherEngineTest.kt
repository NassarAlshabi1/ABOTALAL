package com.example

import com.example.data.repository.ExistingVoucherUser
import com.example.data.repository.ParallelBatchConfig
import com.example.data.repository.ParallelCard
import com.example.data.repository.ParallelCardStatus
import com.example.data.repository.ParallelVoucherEngine
import com.example.data.repository.ParallelVoucherSession
import com.example.data.repository.VoucherTransientException
import com.example.data.repository.VoucherTrapException
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * Parallel voucher engine against slow fake sessions. These tests prove
 * scheduling behaviour (parallelism, collision-freedom, partial failure,
 * reconciliation, cancellation) — they say nothing about how fast a real
 * RouterOS box answers; that needs the user's router.
 */
class ParallelVoucherEngineTest {

    /** Shared fake router state behind every fake session. */
    private class FakeRouter(
        val latencyMs: Long = 0,
        val hotspotStyle: Boolean = false
    ) {
        val users = ConcurrentHashMap<String, ExistingVoucherUser>()
        val addCalls = ConcurrentHashMap<String, AtomicInteger>()
        val assignCalls = ConcurrentHashMap<String, AtomicInteger>()
        val trapAdds = ConcurrentHashMap.newKeySet<String>()
        val trapAssigns = ConcurrentHashMap.newKeySet<String>()
        /** Throw transient AFTER applying the add (unknown execution). */
        val transientAfterApply = ConcurrentHashMap.newKeySet<String>()
        /** Throw transient WITHOUT applying the add. */
        val transientBeforeApply = ConcurrentHashMap.newKeySet<String>()
        val openFailuresRemaining = AtomicInteger(0)
        val sessionsOpened = AtomicInteger(0)
        val sessionsAborted = AtomicInteger(0)
        val sessionsClosed = AtomicInteger(0)
        val inFlightAdds = AtomicInteger(0)
        val maxInFlightAdds = AtomicInteger(0)
        @Volatile var blockAddsUntilAbort: Boolean = false
        val abortLatch = CountDownLatch(1)
        private val idSequence = AtomicInteger(0)

        fun nextId(): String = "*${idSequence.incrementAndGet()}"
        fun addCount(name: String): Int = addCalls[name]?.get() ?: 0
        fun assignCount(name: String): Int = assignCalls[name]?.get() ?: 0
    }

    private class FakeSession(private val router: FakeRouter) : ParallelVoucherSession {
        @Volatile private var aborted = false

        override fun open() {
            if (router.openFailuresRemaining.getAndDecrement() > 0) {
                throw VoucherTransientException("login refused (fake)", unknownExecution = false)
            }
            router.sessionsOpened.incrementAndGet()
        }

        override fun add(card: ParallelCard): String? {
            router.addCalls.computeIfAbsent(card.username) { AtomicInteger(0) }.incrementAndGet()
            val now = router.inFlightAdds.incrementAndGet()
            router.maxInFlightAdds.accumulateAndGet(now) { a, b -> maxOf(a, b) }
            try {
                if (router.blockAddsUntilAbort) {
                    router.abortLatch.await(10, TimeUnit.SECONDS)
                    throw VoucherTransientException("socket closed by abort (fake)")
                }
                if (router.latencyMs > 0) Thread.sleep(router.latencyMs)
                if (card.username in router.trapAdds) {
                    throw VoucherTrapException("failure: already have user with this name (fake trap)")
                }
                if (router.transientBeforeApply.remove(card.username)) {
                    throw VoucherTransientException("connection reset (fake)")
                }
                if (router.users.containsKey(card.username)) {
                    throw VoucherTrapException("failure: already have user with this name (fake)")
                }
                val id = router.nextId()
                router.users[card.username] = ExistingVoucherUser(
                    routerId = id,
                    profile = if (router.hotspotStyle) card.profile else null,
                    password = card.password
                )
                if (router.transientAfterApply.remove(card.username)) {
                    throw VoucherTransientException("EOF after add (fake)")
                }
                return id
            } finally {
                router.inFlightAdds.decrementAndGet()
            }
        }

        override fun assignProfile(card: ParallelCard, routerId: String?) {
            router.assignCalls.computeIfAbsent(card.username) { AtomicInteger(0) }.incrementAndGet()
            if (router.latencyMs > 0) Thread.sleep(router.latencyMs)
            if (card.username in router.trapAssigns) {
                throw VoucherTrapException("failure: no such profile (fake trap)")
            }
            val existing = router.users[card.username]
                ?: throw VoucherTrapException("failure: no such user (fake trap)")
            router.users[card.username] = existing.copy(profile = card.profile)
        }

        override fun findUser(username: String): ExistingVoucherUser? = router.users[username]

        override fun fetchUserIds(): Map<String, String> =
            router.users.mapNotNull { (name, user) -> user.routerId?.let { name to it } }.toMap()

        override fun abort() {
            if (!aborted) {
                aborted = true
                router.sessionsAborted.incrementAndGet()
                router.abortLatch.countDown()
            }
        }

        override fun close() {
            router.sessionsClosed.incrementAndGet()
        }
    }

    private fun cards(count: Int, profile: String = "p1"): List<ParallelCard> =
        (1..count).map { ParallelCard("card$it", "pw$it", profile) }

    @Test
    fun `four sessions are clearly faster than one with slow sessions`() = runBlocking {
        val engine = ParallelVoucherEngine()
        val batch = cards(32)

        val serialRouter = FakeRouter(latencyMs = 15)
        val serialStart = System.nanoTime()
        val serial = engine.run(
            cards = batch,
            config = ParallelBatchConfig(sessionCount = 1, retryDelayMs = 0),
            knownProfiles = setOf("p1"),
            sessionFactory = { FakeSession(serialRouter) }
        )
        val serialMs = (System.nanoTime() - serialStart) / 1_000_000

        val parallelRouter = FakeRouter(latencyMs = 15)
        val parallelStart = System.nanoTime()
        val parallel = engine.run(
            cards = batch,
            config = ParallelBatchConfig(sessionCount = 4, retryDelayMs = 0),
            knownProfiles = setOf("p1"),
            sessionFactory = { FakeSession(parallelRouter) }
        )
        val parallelMs = (System.nanoTime() - parallelStart) / 1_000_000

        assertTrue(serial.complete)
        assertTrue(parallel.complete)
        assertEquals(1, serial.sessionsOpened)
        assertEquals(4, parallel.sessionsOpened)
        assertTrue(
            "expected real overlap, max in-flight adds was ${parallelRouter.maxInFlightAdds.get()}",
            parallelRouter.maxInFlightAdds.get() >= 3
        )
        assertTrue(
            "4 sessions (${parallelMs}ms) must be clearly faster than 1 (${serialMs}ms)",
            parallelMs < serialMs * 0.6
        )
        // Every session is closed at the end of the batch.
        assertEquals(4, parallelRouter.sessionsClosed.get())
    }

    @Test
    fun `duplicates existing names and unknown profiles never reach the router`() = runBlocking {
        val router = FakeRouter()
        router.users["taken"] = ExistingVoucherUser("*9", "p1", "other-pw")
        val batch = listOf(
            ParallelCard("alpha", "pw", "p1"),
            ParallelCard("alpha", "pw2", "p1"),          // duplicate in batch
            ParallelCard("taken", "pw", "p1"),           // already on router
            ParallelCard("beta", "pw", "no-such"),       // unknown profile
            ParallelCard("gamma", "pw", "p1")
        )
        val result = ParallelVoucherEngine().run(
            cards = batch,
            config = ParallelBatchConfig(sessionCount = 4, retryDelayMs = 0),
            existingUsers = mapOf("taken" to router.users.getValue("taken")),
            knownProfiles = setOf("p1"),
            sessionFactory = { FakeSession(router) }
        )
        assertEquals(
            listOf(
                ParallelCardStatus.PROFILE_LINKED,
                ParallelCardStatus.FAILED,
                ParallelCardStatus.FAILED,
                ParallelCardStatus.FAILED,
                ParallelCardStatus.PROFILE_LINKED
            ),
            result.outcomes.map { it.status }
        )
        assertEquals(1, router.addCount("alpha"))
        assertEquals(0, router.addCount("taken"))
        assertEquals(0, router.addCount("beta"))
        assertEquals(2, result.printable.size)
    }

    @Test
    fun `partial failure traps are final and transient failures reconcile without duplicates`() =
        runBlocking {
            val router = FakeRouter()
            router.trapAdds += "trap-add"
            router.trapAssigns += "trap-assign"
            router.transientAfterApply += "eof-after-add"   // applied, reply lost
            router.transientBeforeApply += "reset-before-add" // not applied, safe retry
            val batch = listOf("ok", "trap-add", "trap-assign", "eof-after-add", "reset-before-add")
                .map { ParallelCard(it, "pw-$it", "p1") }

            val result = ParallelVoucherEngine().run(
                cards = batch,
                config = ParallelBatchConfig(sessionCount = 3, retryDelayMs = 0),
                knownProfiles = setOf("p1"),
                sessionFactory = { FakeSession(router) }
            )

            val byName = result.outcomes.associateBy { it.card.username }
            assertEquals(ParallelCardStatus.PROFILE_LINKED, byName.getValue("ok").status)
            assertEquals(ParallelCardStatus.FAILED, byName.getValue("trap-add").status)
            assertEquals(1, router.addCount("trap-add")) // trap: never retried
            assertEquals(ParallelCardStatus.FAILED, byName.getValue("trap-assign").status)
            assertEquals(1, router.assignCount("trap-assign"))
            // Unknown execution was reconciled, not re-created.
            assertEquals(ParallelCardStatus.PROFILE_LINKED, byName.getValue("eof-after-add").status)
            assertEquals(1, router.addCount("eof-after-add"))
            // Proven-absent card was retried exactly once and succeeded.
            assertEquals(ParallelCardStatus.PROFILE_LINKED, byName.getValue("reset-before-add").status)
            assertEquals(2, router.addCount("reset-before-add"))
            assertEquals(3, result.printable.size)
        }

    @Test
    fun `resume adopts existing cards and only writes what is missing`() = runBlocking {
        val router = FakeRouter()
        router.users["already-linked"] = ExistingVoucherUser("*1", "p1", "pw1")
        router.users["created-unlinked"] = ExistingVoucherUser("*2", null, "pw2")
        router.users["wrong-password"] = ExistingVoucherUser("*3", "p1", "someone-else")
        val batch = listOf(
            ParallelCard("already-linked", "pw1", "p1"),
            ParallelCard("created-unlinked", "pw2", "p1"),
            ParallelCard("wrong-password", "pw3", "p1"),
            ParallelCard("never-created", "pw4", "p1")
        )
        val result = ParallelVoucherEngine().run(
            cards = batch,
            config = ParallelBatchConfig(sessionCount = 2, retryDelayMs = 0),
            existingUsers = router.users.toMap(),
            knownProfiles = setOf("p1"),
            resumeExisting = true,
            sessionFactory = { FakeSession(router) }
        )
        val byName = result.outcomes.associateBy { it.card.username }
        assertEquals(ParallelCardStatus.PROFILE_LINKED, byName.getValue("already-linked").status)
        assertEquals(0, router.addCount("already-linked"))
        assertEquals(0, router.assignCount("already-linked"))
        assertEquals(ParallelCardStatus.PROFILE_LINKED, byName.getValue("created-unlinked").status)
        assertEquals(0, router.addCount("created-unlinked"))
        assertEquals(1, router.assignCount("created-unlinked"))
        assertEquals(ParallelCardStatus.FAILED, byName.getValue("wrong-password").status)
        assertEquals(0, router.addCount("wrong-password"))
        assertEquals(ParallelCardStatus.PROFILE_LINKED, byName.getValue("never-created").status)
        assertEquals(1, router.addCount("never-created"))
    }

    @Test
    fun `cancellation aborts sessions and settles every card`() = runBlocking {
        val router = FakeRouter()
        router.blockAddsUntilAbort = true
        val batch = cards(20)
        val engine = ParallelVoucherEngine()
        // The result is delivered to the same coroutine (awaiting a
        // cancelled Deferred would discard it), so capture it in a var.
        var captured: com.example.data.repository.ParallelBatchResult? = null
        val job = async {
            captured = engine.run(
                cards = batch,
                config = ParallelBatchConfig(sessionCount = 4, retryDelayMs = 0),
                knownProfiles = setOf("p1"),
                sessionFactory = { FakeSession(router) }
            )
        }
        delay(300) // let workers park inside blocking adds
        job.cancel()
        job.join()
        val result = captured!!

        assertTrue(result.cancelled)
        assertEquals(20, result.outcomes.size)
        assertTrue(result.outcomes.all { it.status == ParallelCardStatus.FAILED })
        assertTrue(result.printable.isEmpty())
        assertTrue("sessions must be aborted", router.sessionsAborted.get() >= 1)
        assertTrue(
            "started cards must say state is unknown",
            result.outcomes.any { it.error.contains("غير مؤكدة") }
        )
        assertTrue(
            "unstarted cards must say they were not sent",
            result.outcomes.any { it.error.contains("لم يُرسل") }
        )
    }

    @Test
    fun `degraded pool still completes and total login failure fails locally`() = runBlocking {
        val degraded = FakeRouter()
        degraded.openFailuresRemaining.set(2)
        val result = ParallelVoucherEngine().run(
            cards = cards(8),
            config = ParallelBatchConfig(sessionCount = 4, retryDelayMs = 0),
            knownProfiles = setOf("p1"),
            sessionFactory = { FakeSession(degraded) }
        )
        assertTrue(result.complete)
        assertEquals(2, result.sessionsOpened)
        assertEquals(2, result.sessionOpenFailures.size)

        val dead = FakeRouter()
        dead.openFailuresRemaining.set(100)
        val failed = ParallelVoucherEngine().run(
            cards = cards(5),
            config = ParallelBatchConfig(sessionCount = 4, retryDelayMs = 0),
            knownProfiles = setOf("p1"),
            sessionFactory = { FakeSession(dead) }
        )
        assertEquals(0, failed.sessionsOpened)
        assertTrue(failed.outcomes.all { it.status == ParallelCardStatus.FAILED })
        assertTrue(failed.outcomes.all { it.error.contains("تعذر فتح جلسة") })
    }

    @Test
    fun `session count is clamped to the documented range`() {
        assertEquals(1, ParallelBatchConfig(sessionCount = 0).effectiveSessionCount)
        assertEquals(4, ParallelBatchConfig().effectiveSessionCount)
        assertEquals(8, ParallelBatchConfig(sessionCount = 99).effectiveSessionCount)
    }
}
