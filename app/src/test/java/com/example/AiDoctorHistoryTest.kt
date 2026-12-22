package com.example

import com.example.data.ai.AiDoctorHistory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AiDoctorHistoryTest {

    @Test
    fun `entry diagnosis is redacted before storage`() {
        val entry = AiDoctorHistory.makeEntry(
            id = "1", createdAtMillis = 1000,
            providerLabel = "Kiyara", modelName = "model-x",
            sections = listOf("all"),
            rawDiagnosis = "المشكلة: password=hunter2secret على 192.168.1.50 " +
                "والماك AA:BB:CC:DD:EE:FF والتوكن 123456789:AAEabcdefghijklmnopqrstuvwxyz0123456789"
        )!!
        assertFalse(entry.diagnosis.contains("hunter2secret"))
        assertFalse(entry.diagnosis.contains("192.168.1.50"))
        assertFalse(entry.diagnosis.contains("AA:BB:CC:DD:EE:FF"))
        assertFalse(entry.diagnosis.contains("AAEabcdefghijklmnopqrstuvwxyz"))
        assertNull(
            AiDoctorHistory.makeEntry("2", 0, "p", "m", emptyList(), "  ")
        )
    }

    @Test
    fun `history is capped newest first and round trips`() {
        var entries = emptyList<AiDoctorHistory.Entry>()
        for (i in 1..25) {
            val entry = AiDoctorHistory.makeEntry(
                id = i.toString(), createdAtMillis = i.toLong(),
                providerLabel = "P", modelName = "M",
                sections = listOf("network"), rawDiagnosis = "تشخيص $i"
            )!!
            entries = AiDoctorHistory.prepend(entries, entry)
        }
        assertEquals(AiDoctorHistory.MAX_ENTRIES, entries.size)
        assertEquals("25", entries.first().id)
        val decoded = AiDoctorHistory.decode(AiDoctorHistory.encode(entries))
        assertEquals(entries.map { it.id }, decoded.map { it.id })
        assertEquals(entries.first().diagnosis, decoded.first().diagnosis)
        assertEquals(listOf("network"), decoded.first().sections)
    }

    @Test
    fun `corrupt storage decodes to empty and stored text is re-redacted`() {
        assertTrue(AiDoctorHistory.decode(null).isEmpty())
        assertTrue(AiDoctorHistory.decode("not json").isEmpty())
        assertTrue(AiDoctorHistory.decode("[{\"id\":\"\"}]").isEmpty())
        val legacy = """[{"id":"9","createdAtMillis":5,"providerLabel":"P","modelName":"M","sections":[],"diagnosis":"password=legacysecret1"}]"""
        val decoded = AiDoctorHistory.decode(legacy)
        assertEquals(1, decoded.size)
        assertFalse(decoded.first().diagnosis.contains("legacysecret1"))
    }

    @Test
    fun `export text carries metadata and redacted body only`() {
        val entry = AiDoctorHistory.makeEntry(
            id = "1", createdAtMillis = 0, providerLabel = "Gemini",
            modelName = "gemini-x", sections = listOf("firewall", "queues"),
            rawDiagnosis = "نتيجة الفحص"
        )!!
        val text = AiDoctorHistory.exportText(entry, "2026-12-22 10:00")
        assertTrue(text.contains("2026-12-22 10:00"))
        assertTrue(text.contains("Gemini"))
        assertTrue(text.contains("firewall"))
        assertTrue(text.contains("نتيجة الفحص"))
        assertTrue(text.contains("منقّح"))
        val all = AiDoctorHistory.exportAllText(listOf(entry, entry)) { "2026-12-22" }
        assertEquals(2, all.split("تشخيص AI Doctor").size - 1)
        assertEquals("", AiDoctorHistory.exportAllText(emptyList()) { "" })
    }
}
