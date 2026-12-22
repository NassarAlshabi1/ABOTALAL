package com.example.data.ai

import com.example.core.security.DiagnosticReportSanitizer
import org.json.JSONArray
import org.json.JSONObject

/**
 * Local, redacted AI Doctor diagnosis history.
 *
 * Privacy contract: an entry stores only the provider/model labels, the
 * selected section ids and the diagnosis text AFTER
 * [DiagnosticReportSanitizer] redaction (secrets/tokens removed, IPs,
 * MACs and hostnames masked). The router snapshot that was sent for
 * analysis is never stored here, and nothing in this file sends
 * anything anywhere: export/share happens only from explicit UI actions
 * with the exact redacted text shown to the user.
 */
object AiDoctorHistory {

    const val MAX_ENTRIES = 20
    const val MAX_DIAGNOSIS_CHARS = 20_000
    const val PREFS_NAME = "ai_doctor_history"
    const val PREFS_KEY = "diagnosis_history_json"

    data class Entry(
        val id: String,
        val createdAtMillis: Long,
        val providerLabel: String,
        val modelName: String,
        val sections: List<String>,
        /** Already redacted; safe to display/export as-is. */
        val diagnosis: String,
    )

    /**
     * Builds an entry, redacting the diagnosis first. Returns null for
     * a blank diagnosis so failures are never recorded as results.
     */
    fun makeEntry(
        id: String,
        createdAtMillis: Long,
        providerLabel: String,
        modelName: String,
        sections: Collection<String>,
        rawDiagnosis: String,
    ): Entry? {
        if (rawDiagnosis.isBlank()) return null
        val redacted = DiagnosticReportSanitizer.sanitize(rawDiagnosis).text
            .take(MAX_DIAGNOSIS_CHARS)
        return Entry(
            id = id,
            createdAtMillis = createdAtMillis,
            providerLabel = providerLabel.trim().take(64),
            modelName = modelName.trim().take(128),
            sections = sections.map { it.trim() }.filter { it.isNotEmpty() }.take(16),
            diagnosis = redacted,
        )
    }

    /** Newest first, capped; re-adding the same id replaces it. */
    fun prepend(entries: List<Entry>, entry: Entry): List<Entry> =
        (listOf(entry) + entries.filter { it.id != entry.id }).take(MAX_ENTRIES)

    fun encode(entries: List<Entry>): String {
        val array = JSONArray()
        entries.take(MAX_ENTRIES).forEach { entry ->
            array.put(
                JSONObject()
                    .put("id", entry.id)
                    .put("createdAtMillis", entry.createdAtMillis)
                    .put("providerLabel", entry.providerLabel)
                    .put("modelName", entry.modelName)
                    .put("sections", JSONArray(entry.sections))
                    .put("diagnosis", entry.diagnosis)
            )
        }
        return array.toString()
    }

    /** Tolerant decode: corrupt storage yields an empty history, never a crash. */
    fun decode(json: String?): List<Entry> {
        if (json.isNullOrBlank()) return emptyList()
        val array = runCatching { JSONArray(json) }.getOrNull() ?: return emptyList()
        val entries = mutableListOf<Entry>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
            val diagnosis = obj.optString("diagnosis").takeIf { it.isNotBlank() } ?: continue
            val sectionsArray = obj.optJSONArray("sections")
            val sections = if (sectionsArray == null) emptyList() else
                (0 until sectionsArray.length()).mapNotNull {
                    sectionsArray.optString(it).takeIf { s -> s.isNotBlank() }
                }
            entries += Entry(
                id = id,
                createdAtMillis = obj.optLong("createdAtMillis"),
                providerLabel = obj.optString("providerLabel"),
                modelName = obj.optString("modelName"),
                sections = sections,
                // Re-redact on load as a second line of defence in case
                // storage was written by an older build.
                diagnosis = DiagnosticReportSanitizer.sanitize(diagnosis).text
                    .take(MAX_DIAGNOSIS_CHARS),
            )
        }
        return entries.take(MAX_ENTRIES)
    }

    /** Export/share text for one entry; [dateText] is pre-formatted by the UI. */
    fun exportText(entry: Entry, dateText: String): String = buildString {
        appendLine("تشخيص AI Doctor — NetCraft")
        appendLine("التاريخ: $dateText")
        appendLine("المزود: ${entry.providerLabel} — النموذج: ${entry.modelName}")
        if (entry.sections.isNotEmpty()) {
            appendLine("الأقسام المفحوصة: ${entry.sections.joinToString("، ")}")
        }
        appendLine("ملاحظة: هذا النص منقّح محلياً (أُزيلت الأسرار وقُنّعت العناوين) ولا يتضمن لقطة بيانات الراوتر.")
        appendLine()
        append(entry.diagnosis)
    }.trimEnd() + "\n"

    fun exportAllText(entries: List<Entry>, dateTextOf: (Entry) -> String): String =
        entries.joinToString("\n\n━━━━━━━━━━━━━━━━━━━━\n\n") { exportText(it, dateTextOf(it)).trimEnd() } +
            if (entries.isEmpty()) "" else "\n"
}
