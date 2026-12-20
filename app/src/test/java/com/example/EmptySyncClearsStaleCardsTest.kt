package com.example

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Re-audit B02 regression: a confirmed empty card list from the router must
 * clear stale cards from state (and cache), while a failed read (!trap)
 * must keep the previous snapshot and report the error.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class EmptySyncClearsStaleCardsTest {

    @Test
    fun `confirmed empty sync clears cards but trap keeps them`() {
        val server = ScriptableMockServer()
        try {
            var mode = "present"
            server.handler = { words ->
                when {
                    words.firstOrNull() == "/tool/user-manager/user/print" -> when (mode) {
                        "present" -> listOf(
                            listOf(
                                "!re", "=.id=*1", "=name=card1",
                                "=password=pw1", "=profile=p1"
                            ),
                            listOf("!done")
                        )
                        "empty" -> listOf(listOf("!done"))
                        else -> listOf(
                            listOf("!trap", "=message=no such command"),
                            listOf("!done")
                        )
                    }
                    else -> listOf(listOf("!done"))
                }
            }
            val repo = connectRepoToMockRouter(server)

            fun sync(): String? {
                var done = false
                var error: String? = null
                repo.syncVoucherCards(
                    useUserManager = true,
                    onComplete = { done = true },
                    onError = { error = it }
                )
                pumpMainUntil { done || error != null }
                return error
            }

            assertEquals(null, sync())
            assertEquals(listOf("card1"), repo.userManagerUsers.value.map { it.username })

            // Router now genuinely has no cards: state must clear, not keep
            // selling the stale card.
            mode = "empty"
            assertEquals(null, sync())
            assertTrue(
                "confirmed empty must clear stale cards",
                repo.userManagerUsers.value.isEmpty()
            )

            // Repopulate, then fail the read: snapshot stays, error surfaces.
            mode = "present"
            assertEquals(null, sync())
            assertEquals(1, repo.userManagerUsers.value.size)
            mode = "trap"
            val error = sync()
            assertTrue("trap must surface as error: $error", error != null)
            assertEquals(
                "failed read must keep the previous snapshot",
                listOf("card1"), repo.userManagerUsers.value.map { it.username }
            )
        } finally {
            server.shutdown()
        }
    }
}
