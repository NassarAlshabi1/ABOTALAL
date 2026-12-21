package com.example.domain.cards

import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream

/**
 * Independent card-file import (CSV + XLSX), pure JVM and unit-testable.
 *
 * Contract: parsing never creates anything. It returns validated rows plus
 * per-line rejections so the UI can show a preview and the operator confirms
 * before the existing journal/outbox batch path writes to the router.
 * Duplicates inside the file and names already on the router are rejected,
 * never silently merged — a re-imported file must not mint duplicate cards
 * or overwrite a sold card's password.
 */
object CardImport {

    const val MAX_ROWS = 5_000
    const val MAX_USERNAME_LENGTH = 64
    const val MAX_PASSWORD_LENGTH = 128

    data class ImportedCard(
        val username: String,
        val password: String,
        val profile: String,
        val comment: String = "",
        val sourceLine: Int,
    ) {
        val weakCredential: Boolean
            get() = password.isEmpty() || password == username || password.length < 6
    }

    data class Rejection(val sourceLine: Int, val username: String, val reasonAr: String)

    data class Result(
        val accepted: List<ImportedCard>,
        val rejected: List<Rejection>,
        val fatalErrorAr: String? = null,
    ) {
        val weakCount: Int get() = accepted.count { it.weakCredential }
        val requiresWeakConfirmation: Boolean get() = weakCount > 0
    }

    // Header aliases are our own short labels for the four columns.
    private val USERNAME_HEADERS = setOf("username", "user", "name", "اسم المستخدم", "الاسم", "المستخدم")
    private val PASSWORD_HEADERS = setOf("password", "pass", "كلمة المرور", "كلمة السر", "الباسورد")
    private val PROFILE_HEADERS = setOf("profile", "plan", "package", "الباقة", "البروفايل", "الملف")
    private val COMMENT_HEADERS = setOf("comment", "note", "تعليق", "ملاحظة")

    fun parseCsv(
        text: String,
        existingUsernames: Set<String>,
        defaultProfile: String,
    ): Result {
        val clean = text.removePrefix("\uFEFF")
        if (clean.isBlank()) return Result(emptyList(), emptyList(), "الملف فارغ")
        val delimiter = detectDelimiter(clean)
        val rows = parseDelimited(clean, delimiter)
        return validate(rows, existingUsernames, defaultProfile)
    }

    fun parseXlsx(
        bytes: ByteArray,
        existingUsernames: Set<String>,
        defaultProfile: String,
    ): Result {
        val rows = runCatching { readXlsxRows(bytes) }
            .getOrElse { return Result(emptyList(), emptyList(), "تعذّرت قراءة ملف Excel: ${it.message ?: "صيغة غير صالحة"}") }
        if (rows.isEmpty()) return Result(emptyList(), emptyList(), "الملف فارغ")
        return validate(rows, existingUsernames, defaultProfile)
    }

    /** Dispatch by magic bytes: XLSX is a zip (PK), everything else is CSV text. */
    fun parseAuto(
        bytes: ByteArray,
        existingUsernames: Set<String>,
        defaultProfile: String,
    ): Result =
        if (bytes.size >= 2 && bytes[0] == 'P'.code.toByte() && bytes[1] == 'K'.code.toByte()) {
            parseXlsx(bytes, existingUsernames, defaultProfile)
        } else {
            parseCsv(String(bytes, Charsets.UTF_8), existingUsernames, defaultProfile)
        }

    private fun validate(
        rawRows: List<List<String>>,
        existingUsernames: Set<String>,
        defaultProfile: String,
    ): Result {
        val rows = rawRows.filter { row -> row.any { it.isNotBlank() } }
        if (rows.isEmpty()) return Result(emptyList(), emptyList(), "الملف فارغ")

        // Header detection: first row naming a username column.
        var userCol = 0; var passCol = 1; var profileCol = 2; var commentCol = 3
        var firstData = 0
        val head = rows.first().map { it.trim().lowercase() }
        val headerUser = head.indexOfFirst { it in USERNAME_HEADERS }
        if (headerUser >= 0) {
            userCol = headerUser
            passCol = head.indexOfFirst { it in PASSWORD_HEADERS }
            profileCol = head.indexOfFirst { it in PROFILE_HEADERS }
            commentCol = head.indexOfFirst { it in COMMENT_HEADERS }
            firstData = 1
        }
        fun cell(row: List<String>, col: Int): String =
            if (col in row.indices) row[col].trim() else ""

        val accepted = mutableListOf<ImportedCard>()
        val rejected = mutableListOf<Rejection>()
        val seen = mutableSetOf<String>()
        var dataCount = 0
        for (i in firstData until rows.size) {
            val line = i + 1
            val row = rows[i]
            dataCount++
            if (dataCount > MAX_ROWS) {
                rejected += Rejection(line, cell(row, userCol), "تجاوز حد $MAX_ROWS كرتاً في الاستيراد الواحد")
                continue
            }
            val username = cell(row, userCol)
            // Passwords are NOT trimmed inside quotes by the delimited parser;
            // outer spaces from a spreadsheet cell are operator noise.
            val password = cell(row, passCol)
            val profile = cell(row, profileCol).ifBlank { defaultProfile.trim() }
            val comment = cell(row, commentCol)
            val reason = when {
                username.isEmpty() -> "اسم مستخدم فارغ"
                username.length > MAX_USERNAME_LENGTH -> "اسم المستخدم أطول من $MAX_USERNAME_LENGTH حرفاً"
                username.any { it.isWhitespace() || it.isISOControl() } ->
                    "اسم المستخدم يحتوي مسافة أو حرف تحكم"
                password.length > MAX_PASSWORD_LENGTH -> "كلمة المرور أطول من $MAX_PASSWORD_LENGTH حرفاً"
                password.any { it.isISOControl() } -> "كلمة المرور تحتوي حرف تحكم"
                profile.isEmpty() -> "لا باقة في الصف ولا باقة افتراضية مختارة"
                profile.any { it.isISOControl() } -> "اسم الباقة يحتوي حرف تحكم"
                username in seen -> "مكرر داخل الملف"
                username in existingUsernames -> "موجود أصلاً على الراوتر"
                else -> null
            }
            if (reason != null) {
                rejected += Rejection(line, username, reason)
            } else {
                seen += username
                accepted += ImportedCard(username, password, profile, comment, line)
            }
        }
        return Result(accepted, rejected)
    }

    private fun detectDelimiter(text: String): Char {
        val firstLine = text.lineSequence().firstOrNull { it.isNotBlank() } ?: return ','
        val commas = firstLine.count { it == ',' }
        val semis = firstLine.count { it == ';' }
        val tabs = firstLine.count { it == '\t' }
        return when {
            tabs > commas && tabs > semis -> '\t'
            semis > commas -> ';'
            else -> ','
        }
    }

    /** RFC-4180-style delimited parser: quoted cells, doubled quotes, CRLF. */
    internal fun parseDelimited(text: String, delimiter: Char): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        var row = mutableListOf<String>()
        val cell = StringBuilder()
        var inQuotes = false
        var i = 0
        fun endCell() { row.add(cell.toString()); cell.clear() }
        fun endRow() { endCell(); rows.add(row); row = mutableListOf() }
        while (i < text.length) {
            val c = text[i]
            when {
                inQuotes && c == '"' && i + 1 < text.length && text[i + 1] == '"' -> {
                    cell.append('"'); i += 2
                }
                c == '"' && inQuotes -> { inQuotes = false; i++ }
                c == '"' && cell.isEmpty() -> { inQuotes = true; i++ }
                inQuotes -> { cell.append(c); i++ }
                c == delimiter -> { endCell(); i++ }
                c == '\r' -> { if (i + 1 < text.length && text[i + 1] == '\n') i++; endRow(); i++ }
                c == '\n' -> { endRow(); i++ }
                else -> { cell.append(c); i++ }
            }
        }
        if (cell.isNotEmpty() || row.isNotEmpty()) endRow()
        return rows
    }

    // ---- Minimal XLSX reader (shared strings + first sheet) ----
    // Handles the shapes Excel/LibreOffice/our own exporter produce:
    // inlineStr, shared-string (t="s"), plain numeric/text <v>. Formulas are
    // read as their cached <v> only and never evaluated.

    internal fun readXlsxRows(bytes: ByteArray): List<List<String>> {
        val parts = mutableMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                if (entry.name == "xl/sharedStrings.xml" ||
                    entry.name.startsWith("xl/worksheets/sheet")
                ) {
                    parts[entry.name] = String(zip.readBytes(), Charsets.UTF_8)
                }
                entry = zip.nextEntry
            }
        }
        val sheetName = parts.keys.filter { it.startsWith("xl/worksheets/sheet") }
            .sorted().firstOrNull()
            ?: throw IllegalArgumentException("لا ورقة عمل في الملف")
        val shared = parts["xl/sharedStrings.xml"]?.let { xml ->
            Regex("<si>(.*?)</si>", RegexOption.DOT_MATCHES_ALL).findAll(xml)
                .map { si ->
                    Regex("<t[^>]*>(.*?)</t>", RegexOption.DOT_MATCHES_ALL)
                        .findAll(si.groupValues[1])
                        .joinToString("") { unescapeXml(it.groupValues[1]) }
                }.toList()
        } ?: emptyList()

        val sheet = parts.getValue(sheetName)
        return Regex("<row[^>]*>(.*?)</row>", RegexOption.DOT_MATCHES_ALL)
            .findAll(sheet).map { rowMatch ->
                val cells = mutableMapOf<Int, String>()
                Regex("<c\\s+([^>]*)>(.*?)</c>|<c\\s+([^>]*)/>", RegexOption.DOT_MATCHES_ALL)
                    .findAll(rowMatch.groupValues[1]).forEach { c ->
                        val attrs = c.groupValues[1].ifBlank { c.groupValues[3] }
                        val body = c.groupValues[2]
                        val ref = Regex("r=\"([A-Z]+)[0-9]+\"").find(attrs)?.groupValues?.get(1)
                        val col = ref?.let { columnIndex(it) } ?: (cells.keys.maxOrNull()?.plus(1) ?: 0)
                        val type = Regex("t=\"([^\"]+)\"").find(attrs)?.groupValues?.get(1)
                        val value = when (type) {
                            "inlineStr" -> Regex("<t[^>]*>(.*?)</t>", RegexOption.DOT_MATCHES_ALL)
                                .findAll(body).joinToString("") { unescapeXml(it.groupValues[1]) }
                            "s" -> Regex("<v>(.*?)</v>").find(body)?.groupValues?.get(1)
                                ?.trim()?.toIntOrNull()?.let { shared.getOrNull(it) } ?: ""
                            else -> Regex("<v>(.*?)</v>").find(body)?.groupValues?.get(1)
                                ?.let { unescapeXml(it.trim()) } ?: ""
                        }
                        cells[col] = value
                    }
                if (cells.isEmpty()) emptyList()
                else (0..cells.keys.max()).map { cells[it] ?: "" }
            }.toList()
    }

    private fun columnIndex(letters: String): Int =
        letters.fold(0) { acc, ch -> acc * 26 + (ch - 'A' + 1) } - 1

    private fun unescapeXml(s: String): String = s
        .replace("&lt;", "<").replace("&gt;", ">")
        .replace("&quot;", "\"").replace("&apos;", "'")
        .replace(Regex("&#(\\d+);")) { it.groupValues[1].toInt().toChar().toString() }
        .replace("&amp;", "&")
}
