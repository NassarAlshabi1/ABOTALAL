package com.example.domain.cards

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.math.BigDecimal
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.util.UUID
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
 *
 * Resource contract (audit: a small crafted file must not OOM the phone):
 * the caller reads at most [MAX_FILE_BYTES] via [readLimited] before any
 * parsing, XLSX decompression is capped by entry count, per-part and total
 * uncompressed size and expansion ratio, and row/column/cell counts are
 * capped while parsing — never after building an unbounded list. A cell
 * reference beyond [MAX_COLUMNS] (e.g. `ZZZZZZ1`) rejects the file instead
 * of materialising hundreds of millions of empty columns.
 *
 * Round-trip contract with our own export: an empty password exported as
 * «بدون كلمة مرور» imports back as empty (never as that literal password),
 * and the apostrophe formula guard the exporter prefixes to cells starting
 * with `= + - @` is stripped exactly once on import.
 */
object CardImport {

    const val MAX_ROWS = 5_000
    const val MAX_USERNAME_LENGTH = 64
    const val MAX_PASSWORD_LENGTH = 128
    const val MAX_PROFILE_LENGTH = 64
    const val MAX_COMMENT_LENGTH = 256

    /** Hard cap on the picked file, enforced while streaming it in. */
    const val MAX_FILE_BYTES = 10 * 1024 * 1024

    /** Stored rows cap: [MAX_ROWS] data rows plus one header row. */
    const val MAX_RAW_ROWS = MAX_ROWS + 1

    /** Widest sheet/CSV row we materialise; our export has 9 columns. */
    const val MAX_COLUMNS = 64

    /** Longest single cell we materialise (limits above reject far sooner). */
    const val MAX_CELL_LENGTH = 4_096

    const val MAX_ZIP_ENTRIES = 256
    const val MAX_XLSX_SHEETS = 32
    const val MAX_XLSX_PART_BYTES = 16 * 1024 * 1024
    const val MAX_XLSX_UNCOMPRESSED_BYTES = 32 * 1024 * 1024
    const val MAX_XLSX_EXPANSION_RATIO = 100
    const val MAX_SHARED_STRINGS = 30_000

    /** Accepted-count at/above which the preview demands a router-load ack. */
    const val LARGE_IMPORT_THRESHOLD = 1_000

    data class ImportedCard(
        val username: String,
        val password: String,
        val profile: String,
        val comment: String = "",
        val sourceLine: Int,
    ) {
        val weakCredential: Boolean
            get() = password.isEmpty() || password == username || password.length < 6

        // Never leak a real password into logs/crash reports via toString.
        override fun toString(): String =
            "ImportedCard(username=$username, password=${if (password.isEmpty()) "<empty>" else "•••"}, " +
                "profile=$profile, sourceLine=$sourceLine)"
    }

    data class Rejection(val sourceLine: Int, val username: String, val reasonAr: String)

    data class Result(
        val accepted: List<ImportedCard>,
        val rejected: List<Rejection>,
        val fatalErrorAr: String? = null,
        /** Non-blocking facts the operator must see (encoding, sheet, …). */
        val warningsAr: List<String> = emptyList(),
    ) {
        val weakCount: Int get() = accepted.count { it.weakCredential }
        val requiresWeakConfirmation: Boolean get() = weakCount > 0
        val isLargeImport: Boolean get() = accepted.size >= LARGE_IMPORT_THRESHOLD
    }

    /**
     * Unique journal/outbox identity for one picked file/operation.
     * The repository uses `batchName` verbatim as the journal `batchId`
     * (and outbox key), so a fixed name made every import overwrite the
     * previous import's journal and inherit its attempts/pending worker.
     * A fresh name per import keeps resume/audit per file. The readable
     * prefix stays so batch lists still say what this was.
     */
    fun newImportBatchName(nowMs: Long = System.currentTimeMillis()): String =
        "استيراد ملف $nowMs-${UUID.randomUUID().toString().take(8)}"

    /**
     * Read [input] fully but stop as soon as it exceeds [maxBytes], so an
     * oversized file is refused before it is ever fully in memory.
     * @throws IllegalArgumentException with an Arabic operator message.
     */
    fun readLimited(input: InputStream, maxBytes: Int = MAX_FILE_BYTES): ByteArray {
        val out = ByteArrayOutputStream(minOf(maxBytes, 64 * 1024))
        val buffer = ByteArray(16 * 1024)
        var total = 0
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            total += read
            if (total > maxBytes) {
                throw IllegalArgumentException(
                    "الملف أكبر من ${maxBytes / (1024 * 1024)} ميغابايت؛ قسّمه إلى دفعات أصغر"
                )
            }
            out.write(buffer, 0, read)
        }
        return out.toByteArray()
    }

    // Header aliases are our own short labels for the four columns.
    private val USERNAME_HEADERS = setOf(
        "username", "user", "name", "user name",
        "اسم المستخدم", "الاسم", "المستخدم", "اسم الكرت",
    )
    private val PASSWORD_HEADERS = setOf(
        "password", "pass", "كلمة المرور", "كلمة مرور", "كلمة السر", "الباسورد",
    )
    private val PROFILE_HEADERS = setOf(
        "profile", "plan", "package", "الباقة", "باقة", "البروفايل", "الملف",
    )
    private val COMMENT_HEADERS = setOf("comment", "note", "تعليق", "ملاحظة")

    /**
     * @param defaultProfile profile for rows that carry none. Must be an
     *   explicit operator choice (the UI asks); blank means such rows are
     *   rejected, never silently assigned the first profile on the router.
     * @param knownProfiles profiles known to exist on the router, or null
     *   when not synced. When non-empty, a row naming any other profile is
     *   rejected in preview instead of failing the whole batch at write
     *   time; when empty, a warning says profiles were not verified.
     */
    fun parseCsv(
        text: String,
        existingUsernames: Set<String>,
        defaultProfile: String,
        knownProfiles: Set<String>? = null,
    ): Result {
        if (text.length > MAX_FILE_BYTES) {
            return Result(emptyList(), emptyList(), "الملف أكبر من ${MAX_FILE_BYTES / (1024 * 1024)} ميغابايت")
        }
        val clean = text.removePrefix("\uFEFF")
        if (clean.isBlank()) return Result(emptyList(), emptyList(), "الملف فارغ")
        val delimiter = detectDelimiter(clean)
        val rows = try {
            parseDelimited(clean, delimiter)
        } catch (e: ImportLimitException) {
            return Result(emptyList(), emptyList(), e.message)
        }
        return validate(rows, existingUsernames, defaultProfile, knownProfiles, emptyList())
    }

    fun parseXlsx(
        bytes: ByteArray,
        existingUsernames: Set<String>,
        defaultProfile: String,
        knownProfiles: Set<String>? = null,
    ): Result {
        if (bytes.size > MAX_FILE_BYTES) {
            return Result(emptyList(), emptyList(), "الملف أكبر من ${MAX_FILE_BYTES / (1024 * 1024)} ميغابايت")
        }
        val sheet = try {
            readXlsxSheet(bytes)
        } catch (e: Exception) {
            return Result(
                emptyList(), emptyList(),
                "تعذّرت قراءة ملف Excel: ${e.message ?: "صيغة غير صالحة"}",
            )
        }
        if (sheet.rows.isEmpty()) return Result(emptyList(), emptyList(), "الملف فارغ")
        return validate(sheet.rows, existingUsernames, defaultProfile, knownProfiles, sheet.warningsAr)
    }

    /** Dispatch by magic bytes: XLSX is a zip (PK), everything else is CSV text. */
    fun parseAuto(
        bytes: ByteArray,
        existingUsernames: Set<String>,
        defaultProfile: String,
        knownProfiles: Set<String>? = null,
    ): Result {
        if (bytes.size > MAX_FILE_BYTES) {
            return Result(emptyList(), emptyList(), "الملف أكبر من ${MAX_FILE_BYTES / (1024 * 1024)} ميغابايت")
        }
        return if (bytes.size >= 2 && bytes[0] == 'P'.code.toByte() && bytes[1] == 'K'.code.toByte()) {
            parseXlsx(bytes, existingUsernames, defaultProfile, knownProfiles)
        } else {
            val decoded = decodeCsvBytes(bytes)
            val parsed = parseCsv(decoded.text, existingUsernames, defaultProfile, knownProfiles)
            if (decoded.warningAr == null) parsed
            else parsed.copy(warningsAr = listOf(decoded.warningAr) + parsed.warningsAr)
        }
    }

    internal class DecodedCsv(val text: String, val warningAr: String?)

    /**
     * CSV bytes -> text. UTF-8 (with/without BOM) and UTF-16 BOMs are read
     * as such; bytes that are not valid UTF-8 fall back to Windows-1256,
     * the encoding Arabic Excel on Windows writes, instead of corrupting
     * every Arabic profile/comment into replacement characters.
     */
    internal fun decodeCsvBytes(bytes: ByteArray): DecodedCsv {
        if (bytes.size >= 3 &&
            bytes[0] == 0xEF.toByte() && bytes[1] == 0xBB.toByte() && bytes[2] == 0xBF.toByte()
        ) {
            return DecodedCsv(String(bytes, 3, bytes.size - 3, Charsets.UTF_8), null)
        }
        if (bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte()) {
            return DecodedCsv(String(bytes, 2, bytes.size - 2, Charsets.UTF_16LE), null)
        }
        if (bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()) {
            return DecodedCsv(String(bytes, 2, bytes.size - 2, Charsets.UTF_16BE), null)
        }
        return try {
            val strict = Charsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
            DecodedCsv(strict.decode(ByteBuffer.wrap(bytes)).toString(), null)
        } catch (e: CharacterCodingException) {
            DecodedCsv(
                String(bytes, Charset.forName("windows-1256")),
                "ترميز الملف ليس UTF-8؛ قُرئ كـ Windows-1256 (عربي ويندوز) — راجع أسماء الباقات في المعاينة",
            )
        }
    }

    /** One raw cell. [exact] = quoted CSV / spreadsheet text: keep spaces. */
    internal data class RawCell(val value: String, val exact: Boolean = false)

    internal data class RawRow(val cells: List<RawCell>, val sourceLine: Int)

    internal class ImportLimitException(message: String) : IllegalArgumentException(message)

    private fun validate(
        rawRows: List<RawRow>,
        existingUsernames: Set<String>,
        defaultProfile: String,
        knownProfiles: Set<String>?,
        warningsIn: List<String>,
    ): Result {
        val warnings = warningsIn.toMutableList()
        val rows = rawRows.filter { row -> row.cells.any { it.value.isNotBlank() } }
        if (rows.isEmpty()) return Result(emptyList(), emptyList(), "الملف فارغ", warnings)

        // Header detection: first row naming a username column; a title row
        // or two above the header (common in Excel exports) is skipped with
        // a warning, but only when a later row unambiguously is the header
        // (username + password), so data rows are never eaten as titles.
        var userCol = 0; var passCol = 1; var profileCol = 2; var commentCol = 3
        var firstData = 0
        var headerFound = false
        for (candidate in rows.indices.take(5)) {
            val head = rows[candidate].cells.map { normalizeHeader(it.value) }
            val headerUser = head.indexOfFirst { it in USERNAME_HEADERS }
            if (headerUser < 0) continue
            val headerPass = head.indexOfFirst { it in PASSWORD_HEADERS }
            if (candidate > 0 && headerPass < 0) continue
            userCol = headerUser
            passCol = headerPass
            profileCol = head.indexOfFirst { it in PROFILE_HEADERS }
            commentCol = head.indexOfFirst { it in COMMENT_HEADERS }
            firstData = candidate + 1
            headerFound = true
            if (candidate > 0) {
                warnings += "تُخطّي $candidate سطراً قبل سطر الترويسة (عناوين/فراغات)"
            }
            break
        }
        if (headerFound && passCol < 0) {
            // Without a password column every card would silently become
            // empty-password. Refuse loudly; an intentional empty-password
            // import adds the column (blank cells / «بدون كلمة مرور»).
            return Result(
                emptyList(), emptyList(),
                "لا عمود كلمة مرور في ترويسة الملف؛ لن يُستورد الكل بكلمة فارغة صامتاً. " +
                    "أضف عمود «كلمة المرور» (خلايا فارغة إن قصدت بلا كلمة مرور)",
                warnings,
            )
        }
        if (knownProfiles != null && knownProfiles.isEmpty()) {
            warnings += "لم تُزامَن باقات الراوتر بعد، فلم يُتحقق أن باقات الملف موجودة عليه"
        }

        fun cell(row: RawRow, col: Int): RawCell? =
            if (col in row.cells.indices) row.cells[col] else null

        val accepted = mutableListOf<ImportedCard>()
        val rejected = mutableListOf<Rejection>()
        val seen = mutableSetOf<String>()
        var dataCount = 0
        for (i in firstData until rows.size) {
            val row = rows[i]
            val line = row.sourceLine
            dataCount++
            val username = stripFormulaGuard(cell(row, userCol)?.value?.trim() ?: "")
            if (dataCount > MAX_ROWS) {
                rejected += Rejection(
                    line, username.take(MAX_USERNAME_LENGTH),
                    "تجاوز حد $MAX_ROWS كرتاً في الاستيراد الواحد",
                )
                continue
            }
            val passwordCell = cell(row, passCol)
            // Quoted/spreadsheet passwords keep their spaces exactly;
            // unquoted CSV padding is operator noise and is trimmed.
            val rawPassword = passwordCell?.let {
                if (it.exact) it.value else it.value.trim()
            }
            val password = rawPassword?.let { value ->
                val unguarded = stripFormulaGuard(value)
                if (unguarded.trim() == CredentialStrength.EMPTY_PASSWORD_DISPLAY) "" else unguarded
            }
            val profile = stripFormulaGuard(cell(row, profileCol)?.value?.trim() ?: "")
                .ifBlank { defaultProfile.trim() }
            val comment = stripFormulaGuard(cell(row, commentCol)?.value?.trim() ?: "")
            val reason = when {
                username.isEmpty() -> "اسم مستخدم فارغ"
                username.length > MAX_USERNAME_LENGTH ->
                    "اسم المستخدم أطول من $MAX_USERNAME_LENGTH حرفاً"
                username.any { it.isWhitespace() || it.isISOControl() } ->
                    "اسم المستخدم يحتوي مسافة أو حرف تحكم"
                passwordCell == null ->
                    "لا خلية كلمة مرور في الصف؛ لن يصبح فارغاً صامتاً"
                password == null -> "لا خلية كلمة مرور في الصف"
                password.length > MAX_PASSWORD_LENGTH ->
                    "كلمة المرور أطول من $MAX_PASSWORD_LENGTH حرفاً"
                password.isNotEmpty() && password.isBlank() ->
                    "كلمة المرور مسافات فقط"
                password.any { it.isISOControl() } -> "كلمة المرور تحتوي حرف تحكم"
                profile.isEmpty() ->
                    "لا باقة في الصف ولا باقة افتراضية مختارة صراحة"
                profile.length > MAX_PROFILE_LENGTH ->
                    "اسم الباقة أطول من $MAX_PROFILE_LENGTH حرفاً"
                profile.any { it.isISOControl() } -> "اسم الباقة يحتوي حرف تحكم"
                !knownProfiles.isNullOrEmpty() && profile !in knownProfiles ->
                    "الباقة «${profile.take(MAX_PROFILE_LENGTH)}» غير موجودة على الراوتر"
                comment.length > MAX_COMMENT_LENGTH ->
                    "التعليق أطول من $MAX_COMMENT_LENGTH حرفاً"
                comment.any { it.isISOControl() } -> "التعليق يحتوي حرف تحكم"
                username in seen -> "مكرر داخل الملف"
                username in existingUsernames -> "موجود أصلاً على الراوتر"
                else -> null
            }
            if (reason != null) {
                rejected += Rejection(line, username.take(MAX_USERNAME_LENGTH), reason)
            } else {
                seen += username
                accepted += ImportedCard(
                    username,
                    checkNotNull(password) { "accepted import row without a password cell" },
                    profile, comment, line,
                )
            }
        }
        return Result(accepted, rejected, warningsAr = warnings)
    }

    private fun normalizeHeader(value: String): String =
        stripFormulaGuard(value.trim().removePrefix("\uFEFF")).trim().lowercase().trimEnd(':')

    /**
     * Undo the exporter's formula guard exactly once: `'=` / `'+` / `'-` /
     * `'@` (optionally after spaces the guard preserved) is our marker, not
     * part of the credential. A genuine value that itself starts with the
     * guard shape is exported double-guarded (`''=…`) and round-trips here.
     */
    internal fun stripFormulaGuard(value: String): String =
        if (Regex("^'(?='*[ \\t]*[=+\\-@]|[\\t\\r])").containsMatchIn(value)) {
            value.substring(1)
        } else {
            value
        }

    private fun detectDelimiter(text: String): Char {
        val firstLine = text.lineSequence().firstOrNull { it.isNotBlank() } ?: return ','
        var commas = 0; var semis = 0; var tabs = 0
        var inQuotes = false
        var i = 0
        while (i < firstLine.length) {
            val c = firstLine[i]
            when {
                c == '"' && inQuotes && i + 1 < firstLine.length && firstLine[i + 1] == '"' -> i++
                c == '"' -> inQuotes = !inQuotes
                !inQuotes && c == ',' -> commas++
                !inQuotes && c == ';' -> semis++
                !inQuotes && c == '\t' -> tabs++
            }
            i++
        }
        return when {
            tabs > commas && tabs > semis -> '\t'
            semis > commas -> ';'
            else -> ','
        }
    }

    /**
     * RFC-4180-style delimited parser: quoted cells, doubled quotes, CRLF.
     * Bounded while parsing: blank rows are not stored (source lines still
     * counted), and row/column/cell caps throw [ImportLimitException]
     * instead of building an unbounded list first.
     */
    internal fun parseDelimited(text: String, delimiter: Char): List<RawRow> {
        val rows = mutableListOf<RawRow>()
        var row = mutableListOf<RawCell>()
        val cell = StringBuilder()
        var cellQuoted = false
        var cellStarted = false
        var inQuotes = false
        var line = 1
        var rowStartLine = 1
        var i = 0

        fun appendChar(c: Char) {
            if (cell.length >= MAX_CELL_LENGTH) {
                throw ImportLimitException("خلية أطول من $MAX_CELL_LENGTH حرفاً في سطر $rowStartLine")
            }
            cell.append(c)
        }
        fun endCell() {
            if (row.size >= MAX_COLUMNS) {
                throw ImportLimitException("أعمدة أكثر من $MAX_COLUMNS في سطر $rowStartLine")
            }
            row.add(RawCell(cell.toString(), exact = cellQuoted))
            cell.clear(); cellQuoted = false; cellStarted = false
        }
        fun endRow() {
            endCell()
            if (row.any { it.value.isNotBlank() }) {
                if (rows.size >= MAX_RAW_ROWS) {
                    throw ImportLimitException(
                        "صفوف أكثر من $MAX_ROWS في الملف؛ قسّمه إلى دفعات أصغر"
                    )
                }
                rows.add(RawRow(row, rowStartLine))
            }
            row = mutableListOf()
            line++
            rowStartLine = line
        }
        while (i < text.length) {
            val c = text[i]
            when {
                inQuotes && c == '"' && i + 1 < text.length && text[i + 1] == '"' -> {
                    appendChar('"'); i += 2
                }
                c == '"' && inQuotes -> { inQuotes = false; i++ }
                c == '"' && !cellStarted -> {
                    inQuotes = true; cellQuoted = true; cellStarted = true; i++
                }
                inQuotes -> {
                    if (c == '\n') line++
                    appendChar(c); i++
                }
                c == delimiter -> { endCell(); i++ }
                c == '\r' -> {
                    if (i + 1 < text.length && text[i + 1] == '\n') i++
                    endRow(); i++
                }
                c == '\n' -> { endRow(); i++ }
                else -> { appendChar(c); cellStarted = true; i++ }
            }
        }
        if (inQuotes) {
            throw ImportLimitException("علامة اقتباس غير مغلقة بدءاً من سطر $rowStartLine")
        }
        if (cell.isNotEmpty() || row.isNotEmpty() || cellQuoted) endRow()
        return rows
    }

    // ---- Minimal XLSX reader (shared strings + workbook sheet order) ----
    // Handles the shapes Excel/LibreOffice/our own exporter produce:
    // inlineStr, shared-string (t="s"), plain numeric/text <v>. Formulas are
    // read as their cached <v> only and never evaluated. Regex parsing means
    // no XML entity expansion ever runs on the untrusted file.

    internal class XlsxSheet(val rows: List<RawRow>, val warningsAr: List<String>)

    internal fun readXlsxSheet(bytes: ByteArray): XlsxSheet {
        val parts = readZipParts(bytes)
        val shared = parts["xl/sharedStrings.xml"]?.let { parseSharedStrings(it) }
            ?: emptyList()
        val candidates = sheetCandidates(parts)
        if (candidates.isEmpty()) throw IllegalArgumentException("لا ورقة عمل في الملف")
        if (candidates.size > MAX_XLSX_SHEETS) {
            throw IllegalArgumentException("أوراق عمل أكثر من $MAX_XLSX_SHEETS في الملف")
        }
        // Logical sheet choice: the sheet whose head rows name our columns
        // wins; otherwise the first sheet in workbook order (the order the
        // operator sees in Excel), never alphabetical part-name order.
        var best: Pair<SheetCandidate, Int>? = null
        for (candidate in candidates) {
            val headRows = parseSheetRows(parts.getValue(candidate.part), shared, maxRows = 5)
            val score = headerScore(headRows)
            val currentBest = best
            if (currentBest == null || score > currentBest.second) best = candidate to score
            if (score >= 3) break
        }
        val chosen = checkNotNull(best) { "sheet candidates were non-empty" }.first
        val warnings = mutableListOf<String>()
        if (candidates.size > 1) {
            warnings += "اختيرت ورقة «${chosen.displayName}» من ${candidates.size} أوراق في الملف"
        }
        return XlsxSheet(
            parseSheetRows(parts.getValue(chosen.part), shared, maxRows = MAX_RAW_ROWS),
            warnings,
        )
    }

    private fun headerScore(rows: List<RawRow>): Int {
        var best = 0
        for (row in rows.take(5)) {
            val head = row.cells.map { normalizeHeader(it.value) }.toSet()
            var score = 0
            if (head.any { it in USERNAME_HEADERS }) score += 2
            if (head.any { it in PASSWORD_HEADERS }) score += 1
            if (head.any { it in PROFILE_HEADERS }) score += 1
            if (score > best) best = score
        }
        return best
    }

    private class SheetCandidate(val part: String, val displayName: String)

    /** Sheets in workbook order via workbook.xml + its rels; numeric part
     *  order (sheet2 before sheet10) only as a fallback. Hidden sheets are
     *  skipped while any visible sheet exists. */
    private fun sheetCandidates(parts: Map<String, String>): List<SheetCandidate> {
        val sheetParts = parts.keys.filter {
            it.startsWith("xl/worksheets/") && it.endsWith(".xml")
        }
        val workbook = parts["xl/workbook.xml"]
        if (workbook != null) {
            val rels = parts["xl/_rels/workbook.xml.rels"]?.let { xml ->
                Regex("<Relationship\\b[^>]*>").findAll(xml).mapNotNull { tag ->
                    val id = attr(tag.value, "Id") ?: return@mapNotNull null
                    val target = attr(tag.value, "Target") ?: return@mapNotNull null
                    id to normalizePart(target)
                }.toMap()
            } ?: emptyMap()
            val visible = mutableListOf<SheetCandidate>()
            val hidden = mutableListOf<SheetCandidate>()
            for (tag in Regex("<sheet\\b[^>]*>").findAll(workbook)) {
                val relId = attr(tag.value, "r:id") ?: attr(tag.value, "id")
                val part = relId?.let { rels[it] } ?: continue
                if (part !in parts) continue
                val name = attr(tag.value, "name")?.let { unescapeXml(it) } ?: part
                val state = attr(tag.value, "state")
                val candidate = SheetCandidate(part, name)
                if (state == "hidden" || state == "veryHidden") hidden += candidate
                else visible += candidate
            }
            if (visible.isNotEmpty()) return visible
            if (hidden.isNotEmpty()) return hidden
        }
        return sheetParts
            .sortedWith(compareBy({ sheetNumber(it) }, { it }))
            .map { SheetCandidate(it, it.substringAfterLast('/')) }
    }

    private fun sheetNumber(part: String): Int =
        Regex("sheet(\\d+)\\.xml$").find(part)?.groupValues?.get(1)?.toIntOrNull()
            ?: Int.MAX_VALUE

    private fun normalizePart(target: String): String {
        val clean = target.removePrefix("/")
        return when {
            clean.startsWith("xl/") -> clean
            clean.startsWith("worksheets/") -> "xl/$clean"
            else -> "xl/$clean"
        }
    }

    private fun attr(tag: String, name: String): String? =
        Regex("\\b${Regex.escape(name)}=\"([^\"]*)\"").find(tag)?.groupValues?.get(1)

    /**
     * Read only the parts we need, counting every entry and every
     * decompressed byte on the way: entry-count, per-part, total-size and
     * expansion-ratio caps all throw before memory can blow up.
     */
    private fun readZipParts(bytes: ByteArray): Map<String, String> {
        val wanted = { name: String ->
            name == "xl/sharedStrings.xml" || name == "xl/workbook.xml" ||
                name == "xl/_rels/workbook.xml.rels" ||
                (name.startsWith("xl/worksheets/") && name.endsWith(".xml"))
        }
        val parts = mutableMapOf<String, String>()
        var entryCount = 0
        var totalUncompressed = 0L
        val ratioCap = maxOf(2L * 1024 * 1024, bytes.size.toLong() * MAX_XLSX_EXPANSION_RATIO)
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                entryCount++
                if (entryCount > MAX_ZIP_ENTRIES) {
                    throw IllegalArgumentException("مدخلات مضغوطة أكثر من $MAX_ZIP_ENTRIES في الملف")
                }
                val keep = wanted(entry.name)
                if (keep && entry.name in parts) {
                    throw IllegalArgumentException("جزء مكرر داخل ملف Excel: ${entry.name}")
                }
                val partCap = if (entry.name == "xl/workbook.xml" ||
                    entry.name == "xl/_rels/workbook.xml.rels"
                ) {
                    1024 * 1024
                } else {
                    MAX_XLSX_PART_BYTES
                }
                val out = if (keep) ByteArrayOutputStream() else null
                val buffer = ByteArray(16 * 1024)
                var partSize = 0L
                while (true) {
                    val read = zip.read(buffer)
                    if (read < 0) break
                    partSize += read
                    totalUncompressed += read
                    if (totalUncompressed > MAX_XLSX_UNCOMPRESSED_BYTES ||
                        totalUncompressed > ratioCap
                    ) {
                        throw IllegalArgumentException(
                            "حجم فك ضغط ملف Excel مفرط (احتمال ملف مصمم للإنهاك)؛ رُفض الاستيراد"
                        )
                    }
                    if (keep && partSize > partCap) {
                        throw IllegalArgumentException(
                            "جزء داخل ملف Excel أكبر من الحد المسموح: ${entry.name}"
                        )
                    }
                    out?.write(buffer, 0, read)
                }
                if (out != null) parts[entry.name] = String(out.toByteArray(), Charsets.UTF_8)
                entry = zip.nextEntry
            }
        }
        return parts
    }

    private fun parseSharedStrings(xml: String): List<String> {
        val result = mutableListOf<String>()
        var totalChars = 0
        for (si in Regex("<si>(.*?)</si>", RegexOption.DOT_MATCHES_ALL).findAll(xml)) {
            if (result.size >= MAX_SHARED_STRINGS) {
                throw IllegalArgumentException("نصوص مشتركة أكثر من $MAX_SHARED_STRINGS في ملف Excel")
            }
            // Phonetic guides (<rPh>) are not cell text.
            val body = si.groupValues[1].replace(
                Regex("<rPh\\b.*?</rPh>", RegexOption.DOT_MATCHES_ALL), "",
            )
            val text = Regex("<t[^>]*>(.*?)</t>", RegexOption.DOT_MATCHES_ALL)
                .findAll(body)
                .joinToString("") { unescapeXml(it.groupValues[1]) }
            if (text.length > MAX_CELL_LENGTH) {
                throw IllegalArgumentException("خلية أطول من $MAX_CELL_LENGTH حرفاً في ملف Excel")
            }
            totalChars += text.length
            if (totalChars > 8 * 1024 * 1024) {
                throw IllegalArgumentException("نصوص ملف Excel أكبر من الحد المسموح")
            }
            result += text
        }
        return result
    }

    private fun parseSheetRows(
        sheet: String,
        shared: List<String>,
        maxRows: Int,
    ): List<RawRow> {
        val rows = mutableListOf<RawRow>()
        for (rowMatch in Regex("<row\\b([^>]*)>(.*?)</row>|<row\\b([^>]*)/>", RegexOption.DOT_MATCHES_ALL)
            .findAll(sheet)) {
            if (rows.size >= maxRows) {
                if (maxRows >= MAX_RAW_ROWS) {
                    throw IllegalArgumentException(
                        "صفوف أكثر من $MAX_ROWS في ورقة Excel؛ قسّمها إلى دفعات أصغر"
                    )
                }
                break
            }
            val rowAttrs = rowMatch.groupValues[1].ifBlank { rowMatch.groupValues[3] }
            val rowNumber = attr(rowAttrs, "r")?.toLongOrNull()
            if (rowNumber != null && (rowNumber < 1 || rowNumber > 1_000_000)) {
                throw IllegalArgumentException("رقم صف شاذ في ورقة Excel: $rowNumber")
            }
            val cells = mutableMapOf<Int, RawCell>()
            for (c in Regex("<c\\s+([^>]*)>(.*?)</c>|<c\\s+([^>]*)/>", RegexOption.DOT_MATCHES_ALL)
                .findAll(rowMatch.groupValues[2])) {
                val attrs = c.groupValues[1].ifBlank { c.groupValues[3] }
                val body = c.groupValues[2]
                val ref = Regex("r=\"([A-Za-z]+)([0-9]+)\"").find(attrs)
                val col = if (ref != null) {
                    columnIndex(ref.groupValues[1])
                } else {
                    (cells.keys.maxOrNull()?.plus(1) ?: 0)
                }
                if (col >= MAX_COLUMNS) {
                    throw IllegalArgumentException(
                        "مرجع خلية شاذ في ورقة Excel (عمود ${ref?.groupValues?.get(1) ?: col})؛ " +
                            "الحد $MAX_COLUMNS عموداً"
                    )
                }
                val type = attr(attrs, "t")
                val value = when (type) {
                    "inlineStr" -> Regex("<t[^>]*>(.*?)</t>", RegexOption.DOT_MATCHES_ALL)
                        .findAll(body).joinToString("") { unescapeXml(it.groupValues[1]) }
                    "s" -> Regex("<v>(.*?)</v>").find(body)?.groupValues?.get(1)
                        ?.trim()?.toIntOrNull()?.let { shared.getOrNull(it) } ?: ""
                    "e" -> "" // cached formula error: no credential value
                    "b" -> when (Regex("<v>(.*?)</v>").find(body)?.groupValues?.get(1)?.trim()) {
                        "1" -> "TRUE"
                        "0" -> "FALSE"
                        else -> ""
                    }
                    // "str" is a cached formula string; absent/"n" is numeric.
                    "str" -> Regex("<v>(.*?)</v>", RegexOption.DOT_MATCHES_ALL)
                        .find(body)?.groupValues?.get(1)?.let { unescapeXml(it) } ?: ""
                    else -> Regex("<v>(.*?)</v>").find(body)?.groupValues?.get(1)
                        ?.let { normalizeNumericCell(it.trim()) } ?: ""
                }
                if (value.length > MAX_CELL_LENGTH) {
                    throw IllegalArgumentException("خلية أطول من $MAX_CELL_LENGTH حرفاً في ورقة Excel")
                }
                cells[col] = RawCell(value, exact = true)
            }
            if (cells.values.any { it.value.isNotBlank() }) {
                val width = (cells.keys.maxOrNull() ?: -1) + 1
                rows += RawRow(
                    (0 until width).map { cells[it] ?: RawCell("", exact = true) },
                    sourceLine = rowNumber?.toInt() ?: (rows.size + 1),
                )
            }
        }
        return rows
    }

    /**
     * Numeric spreadsheet cells: `123.0` is the card number 123, `1.23E+7`
     * must not become a literal scientific-notation password, and a stored
     * `0123` keeps its leading zero. (A zero Excel already dropped when the
     * operator typed the cell as a number cannot be recovered here.)
     */
    internal fun normalizeNumericCell(raw: String): String {
        if (raw.isEmpty()) return raw
        if (Regex("-?0\\d+").matches(raw)) return raw
        val decimal = try {
            BigDecimal(raw)
        } catch (e: NumberFormatException) {
            return raw
        }
        val stripped = decimal.stripTrailingZeros()
        // Estimate the plain length BEFORE materializing it: a 12-char
        // cell like 1E+100000000 would otherwise allocate a 100M-char
        // string before the length check below could reject it.
        val scale = stripped.scale().toLong()
        val plainLength = if (scale <= 0L) {
            stripped.precision().toLong() - scale
        } else {
            maxOf(stripped.precision().toLong(), scale + 1L) + 1L
        }
        if (plainLength > MAX_CELL_LENGTH) return raw
        val plain = stripped.toPlainString()
        return if (plain.length > MAX_CELL_LENGTH) raw else plain
    }

    /** Column letters -> 0-based index, overflow- and cap-guarded. */
    private fun columnIndex(letters: String): Int {
        if (letters.length > 3) return MAX_COLUMNS // rejected by caller
        var acc = 0
        for (ch in letters.uppercase()) {
            if (ch !in 'A'..'Z') return MAX_COLUMNS
            acc = acc * 26 + (ch - 'A' + 1)
            if (acc > MAX_COLUMNS) return MAX_COLUMNS
        }
        return acc - 1
    }

    /** Single-pass XML unescape: `&amp;#65;` stays the literal `&#65;`. */
    private fun unescapeXml(s: String): String =
        Regex("&(#x[0-9A-Fa-f]+|#\\d+|lt|gt|quot|apos|amp);").replace(s) { match ->
            when (val entity = match.groupValues[1]) {
                "lt" -> "<"
                "gt" -> ">"
                "quot" -> "\""
                "apos" -> "'"
                "amp" -> "&"
                else -> {
                    val code = if (entity.startsWith("#x")) {
                        entity.drop(2).toLongOrNull(16)
                    } else {
                        entity.drop(1).toLongOrNull()
                    }
                    if (code == null ||
                        (code < 0x20L && code != 0x9L && code != 0xAL && code != 0xDL) ||
                        code > 0x10FFFFL || code in 0xD800L..0xDFFFL
                    ) {
                        "\uFFFD"
                    } else {
                        String(Character.toChars(code.toInt()))
                    }
                }
            }
        }
}
