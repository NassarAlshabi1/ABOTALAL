package com.example

import com.example.domain.cards.CardCheck
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CardCheckTest {

    @Test
    fun `um expired and disabled statuses are distinguished`() {
        val expired = CardCheck.fromUmRow(
            "c1",
            mapOf(
                "username" to "c1", "profile" to "p1",
                "actual-profile" to "", "disabled" to "no",
                "uptime-used" to "2h",
            ),
        )
        assertTrue(expired.found)
        assertTrue(expired.expired)
        assertEquals("منتهي الصلاحية", expired.statusAr)
        assertEquals("p1", expired.profile)

        val disabled = CardCheck.fromUmRow(
            "c2",
            mapOf(
                "username" to "c2", "actual-profile" to "p1",
                "disabled" to "yes", "uptime-used" to "0s",
            ),
        )
        assertEquals("معطل", disabled.statusAr)
        assertFalse(disabled.expired)
    }

    @Test
    fun `hotspot finding carries usage and active sessions`() {
        val finding = CardCheck.fromHotspotRow(
            "h1",
            mapOf(
                "name" to "h1", "profile" to "hs1", "disabled" to "no",
                "limit-uptime" to "12h", "uptime" to "1h",
                "bytes-in" to "100", "bytes-out" to "200",
                "comment" to "batch-1",
            ),
            activeRows = listOf(
                mapOf("user" to "h1", "address" to "10.0.0.5", "uptime" to "5m")
            ),
        )
        assertEquals("فعال", finding.statusAr)
        assertEquals(1, finding.activeSessions)
        assertTrue(finding.activeDetail.contains("10.0.0.5"))
        assertEquals(100L, finding.bytesIn)
    }

    @Test
    fun `summary names both menus and never a password`() {
        val result = CardCheck.Result(
            name = "c1",
            findings = listOf(
                CardCheck.fromUmRow(
                    "c1",
                    mapOf(
                        "username" to "c1", "actual-profile" to "p1",
                        "disabled" to "no", "uptime-used" to "1h",
                        // Even if a row somehow carried one, it is not read.
                        "password" to "secret-value",
                    ),
                ),
                CardCheck.fromHotspotRow("c1", null),
            ),
            checkedAtEpochMs = 1L,
        )
        val summary = result.summaryAr()
        assertTrue(summary, summary.contains("User Manager"))
        assertTrue(summary.contains("Hotspot"))
        assertTrue(summary.contains("غير موجود"))
        assertFalse(summary.contains("secret-value"))
    }

    @Test
    fun `missing everywhere is explicit`() {
        val result = CardCheck.Result(
            name = "nope",
            findings = listOf(
                CardCheck.fromUmRow("nope", null),
                CardCheck.fromHotspotRow("nope", null),
            ),
            checkedAtEpochMs = 1L,
        )
        assertFalse(result.foundAnywhere)
        assertTrue(result.summaryAr().contains("لم يُعثر"))
    }
}
