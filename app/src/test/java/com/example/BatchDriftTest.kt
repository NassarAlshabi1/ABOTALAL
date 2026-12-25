package com.example

import com.example.data.model.UserManagerUser
import com.example.domain.cards.BatchDrift
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Hotspot/UM batch drift: missing, changed, disabled, printable set. */
class BatchDriftTest {

    private val frozen = listOf(
        UserManagerUser("a", password = "pw-a", profile = "p1"),
        UserManagerUser("b", password = "pw-b", profile = "p1"),
        UserManagerUser("c", password = "pw-c", profile = "p1"),
        UserManagerUser("gone", password = "pw-g", profile = "p1"),
    )

    private val live = listOf(
        BatchDrift.LiveCard("a", "pw-a", "p1"),
        BatchDrift.LiveCard("b", "changed", "p1"),
        BatchDrift.LiveCard("c", "pw-c", "p2", disabled = true),
    )

    @Test
    fun `disabled only is drift`() {
        val drift = BatchDrift.compare(
            listOf(UserManagerUser("a", password = "pw-a", profile = "p1")),
            listOf(BatchDrift.LiveCard("a", "pw-a", "p1", disabled = true)),
        )
        assertTrue(drift.hasDrift)
        assertEquals(listOf("a"), drift.disabled)
        assertTrue(drift.summaryAr().contains("معطلة"))
    }

    @Test
    fun `drift names missing password profile and disabled cards`() {
        val drift = BatchDrift.compare(frozen, live)
        assertTrue(drift.compared)
        assertTrue(drift.hasDrift)
        assertEquals(listOf("gone"), drift.missing)
        assertEquals(listOf("b"), drift.passwordChanged)
        assertEquals(listOf("c"), drift.profileChanged)
        assertEquals(listOf("c"), drift.disabled)
        val summary = drift.summaryAr()
        assertTrue(summary, summary.contains("gone"))
        assertTrue(summary.contains("b"))
        assertTrue(summary.contains("c"))
    }

    @Test
    fun `printable excludes missing and uses live credential`() {
        val printable = BatchDrift.printable(frozen, live)
        assertEquals(listOf("a", "b", "c"), printable.map { it.username })
        assertEquals("changed", printable[1].password)
        assertEquals("p2", printable[2].profile)
        assertFalse(printable[2].active)
    }

    @Test
    fun `no live list claims no drift and keeps frozen record`() {
        val drift = BatchDrift.compare(frozen, emptyList())
        assertFalse(drift.compared)
        assertFalse(drift.hasDrift)
        assertEquals(frozen, BatchDrift.printable(frozen, emptyList()))
    }

    @Test
    fun `user manager disabled moved and expired are drift`() {
        // The UM path previously saw only missing/password: a disabled
        // card, a profile-moved card and an exhausted card (blank live
        // profile + profileExpired) all reprinted silently.
        val umFrozen = listOf(
            UserManagerUser("off", password = "pw", profile = "p1"),
            UserManagerUser("moved", password = "pw", profile = "p1"),
            UserManagerUser("used", password = "pw", profile = "p1"),
            UserManagerUser("ok", password = "pw", profile = "p1"),
        )
        val umLive = listOf(
            UserManagerUser("off", password = "pw", profile = "p1", active = false),
            UserManagerUser("moved", password = "pw", profile = "p2"),
            UserManagerUser(
                "used", password = "pw", profile = "",
                profileExpired = true,
            ),
            UserManagerUser("ok", password = "pw", profile = "p1"),
        )
        val drift = BatchDrift.compare(
            umFrozen, BatchDrift.fromUserManager(umLive)
        )
        assertTrue(drift.hasDrift)
        assertEquals(listOf("off"), drift.disabled)
        assertEquals(listOf("moved"), drift.profileChanged)
        assertEquals(listOf("used"), drift.expired)
        assertTrue(drift.summaryAr().contains("منتهية"))
    }

    @Test
    fun `blank live profile without expiry flag is not false drift`() {
        val drift = BatchDrift.compare(
            listOf(UserManagerUser("a", password = "pw", profile = "p1")),
            BatchDrift.fromUserManager(
                listOf(UserManagerUser("a", password = "pw", profile = ""))
            ),
        )
        assertTrue(drift.compared)
        assertFalse(drift.hasDrift)
    }

    @Test
    fun `identical lists have no drift`() {
        val same = frozen.map {
            BatchDrift.LiveCard(it.username, it.password, it.profile)
        }
        val drift = BatchDrift.compare(frozen, same)
        assertTrue(drift.compared)
        assertFalse(drift.hasDrift)
        assertTrue(drift.summaryAr().contains("لا انحراف"))
    }
}
