package com.example

import com.example.domain.cards.ExistingVoucherUser
import com.example.domain.cards.ParallelBatchConfig
import com.example.domain.cards.ParallelCard
import com.example.domain.cards.ParallelCardStatus
import com.example.domain.cards.ParallelVoucherEngine
import com.example.domain.cards.ParallelVoucherSession
import com.example.domain.cards.VoucherTransientException
import com.example.domain.cards.VoucherTrapException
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
        /** Throw transient WITHOUT applying the profile link. */
        val transientAssigns = ConcurrentHashMap.newKeySet<String>()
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
            if (router.transientAssigns.remove(card.username)) {
                throw VoucherTransientException("connection reset during assign (fake)")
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
        var captured: com.example.domain.cards.ParallelBatchResult? = null
        val job = async {
            captured = engine.run(
                cards = batch,
                config = ParallelBatchConfig(sessionCount = 4, retryDelayMs = 0),
                knownProfiles = setOf("p1"),
                sessionFactory = { FakeSession(router) }
            )
        }
        // Wait until workers are actually parked inside blocking adds;
        // a fixed sleep races slow CI and cancels before they park.
        var waitedMs = 0
        while (router.inFlightAdds.get() < 4 && waitedMs < 5_000) {
            delay(10)
            waitedMs += 10
        }
        assertEquals(4, router.inFlightAdds.get())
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
    fun `workers dying with a full channel still settle every buffered card`() = runBlocking {
        // Regression (B05): 2 workers, channel capacity 4. Slow adds let the
        // producer fill the channel; both workers then die on their first
        // card (transient failure, no replacement budget) and exit with
        // items still buffered. Those buffered cards used to get no
        // record()/onOutcome at all (settlement covered only unsent items),
        // leaving the journal PENDING behind a generic batch failure.
        val router = FakeRouter(latencyMs = 150)
        val batch = cards(12)
        router.transientBeforeApply += batch.map { it.username }
        val outcomeIndices = ConcurrentHashMap.newKeySet<Int>()
        val outcomeCalls = AtomicInteger(0)

        val result = ParallelVoucherEngine().run(
            cards = batch,
            config = ParallelBatchConfig(
                sessionCount = 2,
                maxSessionReplacementsPerWorker = 0,
                retryDelayMs = 0
            ),
            knownProfiles = setOf("p1"),
            sessionFactory = { FakeSession(router) },
            onOutcome = { outcome ->
                outcomeCalls.incrementAndGet()
                outcomeIndices += outcome.index
            }
        )

        // Only the two started cards ever reached the router.
        assertEquals(2, batch.sumOf { router.addCount(it.username) })
        assertEquals(12, result.outcomes.size)
        assertTrue(result.outcomes.all { it.status == ParallelCardStatus.FAILED })
        assertTrue(result.printable.isEmpty())
        // onOutcome reached every card exactly once, buffered included.
        assertEquals((0 until 12).toSet(), outcomeIndices)
        assertEquals(12, outcomeCalls.get())
        // Started cards are unknown-state; buffered/unsent cards say plainly
        // they never started and were never sent (safe to create on resume).
        assertEquals(2, result.outcomes.count { it.error.contains("غير مؤكدة") })
        assertEquals(10, result.outcomes.count { it.error.contains("لم يُرسل") })
        assertTrue(
            result.outcomes.filter { it.error.contains("لم يُرسل") }
                .all { it.error.contains("لم يبدأ") }
        )
    }

    @Test
    fun `workers dying during assign settle created cards left buffered`() = runBlocking {
        // Same B05 hole in phase 2: cards already recorded CREATED sit
        // buffered in the assign channel when every worker dies. They must
        // end FAILED (created, unlinked, not printable) with an onOutcome,
        // not stay CREATED in the journal.
        val router = FakeRouter(latencyMs = 30)
        val batch = cards(12)
        router.transientAssigns += batch.map { it.username }
        val finalOutcomes = ConcurrentHashMap<Int, ParallelCardStatus>()
        val outcomeCalls = AtomicInteger(0)

        val result = ParallelVoucherEngine().run(
            cards = batch,
            config = ParallelBatchConfig(
                sessionCount = 2,
                maxSessionReplacementsPerWorker = 0,
                retryDelayMs = 0
            ),
            knownProfiles = setOf("p1"),
            sessionFactory = { FakeSession(router) },
            onOutcome = { outcome ->
                outcomeCalls.incrementAndGet()
                finalOutcomes[outcome.index] = outcome.status
            }
        )

        assertEquals(12, batch.sumOf { router.addCount(it.username) })
        // Only the two started links were attempted.
        assertEquals(2, batch.sumOf { router.assignCount(it.username) })
        assertTrue(result.outcomes.all { it.status == ParallelCardStatus.FAILED })
        assertTrue(result.printable.isEmpty())
        // 12 CREATED + 12 final FAILED deliveries; every card's last
        // onOutcome is its FAILED settlement.
        assertEquals(24, outcomeCalls.get())
        assertEquals((0 until 12).toSet(), finalOutcomes.keys)
        assertTrue(finalOutcomes.values.all { it == ParallelCardStatus.FAILED })
        // Buffered/unsent links never started; the card exists unlinked.
        assertEquals(
            10,
            result.outcomes.count { it.error.contains("لم يبدأ ربط الباقة") }
        )
    }

    @Test
    fun `cancellation with buffered items delivers onOutcome for every card once`() =
        runBlocking {
            // 4 workers park inside blocking adds while 8 more cards sit
            // buffered in the channel and the rest unsent. Cancelling must
            // settle all three groups, exactly one onOutcome per card, and
            // never start a buffered card after cancellation.
            val router = FakeRouter()
            router.blockAddsUntilAbort = true
            val batch = cards(20)
            val outcomeIndices = mutableListOf<Int>()
            var captured: com.example.domain.cards.ParallelBatchResult? = null
            val job = async {
                captured = ParallelVoucherEngine().run(
                    cards = batch,
                    config = ParallelBatchConfig(sessionCount = 4, retryDelayMs = 0),
                    knownProfiles = setOf("p1"),
                    sessionFactory = { FakeSession(router) },
                    onOutcome = { outcome ->
                        synchronized(outcomeIndices) { outcomeIndices += outcome.index }
                    }
                )
            }
            // Wait until all four workers are parked inside blocking adds
            // (channel then holds buffered cards, the rest unsent).
            var waitedMs = 0
            while (router.inFlightAdds.get() < 4 && waitedMs < 5_000) {
                delay(10)
                waitedMs += 10
            }
            assertEquals(4, router.inFlightAdds.get())
            delay(100) // let the producer top the channel back up
            job.cancel()
            job.join()
            val result = captured!!

            assertTrue(result.cancelled)
            assertTrue(result.outcomes.all { it.status == ParallelCardStatus.FAILED })
            assertTrue(result.printable.isEmpty())
            synchronized(outcomeIndices) {
                assertEquals((0 until 20).toList(), outcomeIndices.sorted())
            }
            // Only the four started cards were ever attempted on the router.
            assertEquals(4, batch.sumOf { router.addCount(it.username) })
            assertEquals(4, result.outcomes.count { it.error.contains("غير مؤكدة") })
            assertEquals(16, result.outcomes.count { it.error.contains("لم يُرسل") })
        }

    @Test
    fun `session count is clamped to the documented range`() {
        assertEquals(1, ParallelBatchConfig(sessionCount = 0).effectiveSessionCount)
        // Weak-router default is 2 pool sessions (owner hardware is small);
        // the range stays 1..8 and a saved preference is untouched.
        assertEquals(2, ParallelBatchConfig().effectiveSessionCount)
        assertEquals(8, ParallelBatchConfig(sessionCount = 99).effectiveSessionCount)
    }
}
