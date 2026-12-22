package com.example.core.telemetry

import com.example.core.security.DiagnosticReportSanitizer
import java.io.File

/**
 * Last-crash report: built locally, stored only in the app's internal
 * files directory, shown to the user on next launch, and shared only when
 * the user taps share after reviewing the exact text.
 *
 * Privacy contract: the whole report passes through
 * [DiagnosticReportSanitizer] before it is written, so passwords, tokens,
 * card credentials and addresses that leaked into an exception message are
 * removed/masked on disk too, not only at share time. Nothing is sent
 * anywhere automatically.
 */
object CrashReport {

    const val FILE_NAME = "last_crash.txt"
    const val MAX_CHARS = 8_000
    private const val MAX_CAUSE_DEPTH = 4
    private const val MAX_FRAMES = 60

    fun build(
        appVersion: String,
        timestamp: String,
        threadName: String,
        error: Throwable
    ): String {
        val raw = buildString {
            appendLine("تقرير انهيار NetCraft")
            appendLine("الإصدار: $appVersion")
            appendLine("الوقت: $timestamp")
            appendLine("الخيط: $threadName")
            appendLine()
            var current: Throwable? = error
            var depth = 0
            while (current != null && depth <= MAX_CAUSE_DEPTH) {
                if (depth > 0) appendLine("---- السبب $depth ----")
                appendLine("${current.javaClass.name}: ${current.message.orEmpty()}")
                current.stackTrace.take(MAX_FRAMES).forEach { frame ->
                    appendLine("    at $frame")
                }
                if (current.stackTrace.size > MAX_FRAMES) {
                    appendLine("    ... (${current.stackTrace.size - MAX_FRAMES} إطاراً إضافياً محذوفاً)")
                }
                current = current.cause
                depth++
            }
        }
        val sanitized = DiagnosticReportSanitizer.sanitize(raw)
        val text = sanitized.summaryLine() + "\n\n" + sanitized.text
        return if (text.length <= MAX_CHARS) text
        else text.take(MAX_CHARS) + "\n…[قُصّ التقرير عند $MAX_CHARS حرفاً]"
    }
}

/** Internal-storage persistence for the single last-crash report. */
class CrashReportStore(private val dir: File) {

    private val file: File get() = File(dir, CrashReport.FILE_NAME)

    /** Best-effort: a crash handler must never throw. */
    fun save(report: String) {
        runCatching {
            dir.mkdirs()
            val tmp = File(dir, CrashReport.FILE_NAME + ".tmp")
            tmp.writeText(report.take(CrashReport.MAX_CHARS))
            if (!tmp.renameTo(file)) {
                file.writeText(report.take(CrashReport.MAX_CHARS))
                tmp.delete()
            }
        }
    }

    fun read(): String? = runCatching {
        if (file.isFile && file.length() > 0L) {
            file.readText().take(CrashReport.MAX_CHARS).ifBlank { null }
        } else null
    }.getOrNull()

    fun clear() {
        runCatching { file.delete() }
    }
}
