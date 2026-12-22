package com.example

import com.example.core.telemetry.CrashReport
import com.example.core.telemetry.CrashReportStore
import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CrashReportTest {

    @Test
    fun `planted secrets never reach the stored report`() {
        val error = IllegalStateException(
            "login failed password=hunter2secret token=ghp_1234567890abcdefghijklmnopqrstuv " +
                "at 192.168.88.1 user=carduser42",
            RuntimeException("cause password: anothersecret99")
        )
        val report = CrashReport.build("1.0 (1)", "2026-12-22 21:30:00", "main", error)
        assertFalse(report.contains("hunter2secret"))
        assertFalse(report.contains("anothersecret99"))
        assertFalse(report.contains("ghp_1234567890"))
        assertFalse(report.contains("192.168.88.1"))
        assertFalse(report.contains("carduser42"))
        assertTrue(report.contains("IllegalStateException"))
        assertTrue(report.contains("السبب 1"))
    }

    @Test
    fun `report is capped and frames are bounded`() {
        val error = RuntimeException("x".repeat(50_000))
        val report = CrashReport.build("1.0", "t", "main", error)
        assertTrue(report.length <= CrashReport.MAX_CHARS + 64)
    }

    @Test
    fun `store round trip and clear`() {
        val dir = Files.createTempDirectory("crash-store").toFile()
        try {
            val store = CrashReportStore(dir)
            assertNull(store.read())
            store.save("تقرير تجريبي")
            assertEquals("تقرير تجريبي", store.read())
            assertTrue(File(dir, CrashReport.FILE_NAME).isFile)
            store.clear()
            assertNull(store.read())
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `store save never throws on unwritable dir`() {
        val file = Files.createTempFile("not-a-dir", ".tmp").toFile()
        try {
            CrashReportStore(file).save("x") // must not throw
        } finally {
            file.delete()
        }
    }
}
