package com.example.feature.print

import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Dependency-free spreadsheet export for card batches: real `.xlsx`
 * (Office Open XML: a zip of XML parts) plus the legacy CSV form.
 *
 * Safety/format rules, shared by both forms:
 *  - Every cell is text. In XLSX that means `t="inlineStr"`, never a
 *    formula element, so a username like `=2+2` can never execute; the
 *    CSV form additionally prefixes formula-looking cells with an
 *    apostrophe (the long-standing [neutralizeFormulaCell] rule).
 *  - Text cells preserve leading zeros — a 4-digit password `0123` or a
 *    numeric username must not collapse to `123` in Excel.
 *  - XML-invalid control characters are stripped and markup is escaped,
 *    so imported usernames/comments cannot break or inject into the file.
 *
 * Pure JVM (no Android types) so the writer is unit-testable as-is.
 */
object SpreadsheetExport {

    const val XLSX_MIME_TYPE: String =
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"

    /**
     * Neutralize spreadsheet formula injection: a cell whose first
     * non-space character is `=`, `+`, `-` or `@` (or that starts with a
     * tab/CR) is read as a formula by Excel/LibreOffice/Sheets when a CSV
     * is opened, letting an imported username/comment run formulas (e.g.
     * DDE) on whoever opens the export. The apostrophe prefix forces
     * plain text in every major spreadsheet app.
     */
    fun neutralizeFormulaCell(value: String): String {
        if (value.isEmpty()) return value
        // A genuine value that already starts with the guard shape ('=…)
        // gets one more apostrophe, so import stripping exactly one guard
        // round-trips it instead of silently eating its first character.
        val unguarded = value.trimStart('\'')
        val first = unguarded.firstOrNull()
        val firstNonSpace = unguarded.trimStart(' ', '\t').firstOrNull()
        val dangerous = first == '\t' || first == '\r' ||
            (firstNonSpace != null && firstNonSpace in charArrayOf('=', '+', '-', '@'))
        return if (dangerous) "'$value" else value
    }

    /**
     * A batch id is operator/router data, not a safe file name: strip path
     * separators, controls and shell/hostile punctuation so it can never
     * escape the export directory or produce an unopenable name. Arabic
     * and other letters/digits survive; length is capped.
     */
    fun sanitizeFileNamePart(value: String, fallback: String = "batch"): String {
        val cleaned = value.map { ch ->
            if (ch.isLetterOrDigit() || ch in charArrayOf('-', '_', '.')) ch else '_'
        }.joinToString("")
            .trim('.', '_', ' ')
            .take(64)
            .trim('.', '_', ' ')
        return cleaned.ifBlank { fallback }
    }

    /** CSV text with a UTF-8 BOM so Excel reads the Arabic headers. */
    fun csv(rows: List<List<String>>): String = buildString {
        append('\uFEFF')
        rows.forEach { row ->
            append(row.joinToString(",") { csvCell(it) })
            append('\n')
        }
    }

    private fun csvCell(value: String): String {
        var res = neutralizeFormulaCell(value)
        res = res.replace("\"", "\"\"")
        // Leading/trailing spaces are quoted too: an unquoted padded
        // password would be trimmed on re-import, a quoted one is exact.
        if (res.contains(",") || res.contains("\n") ||
            res.contains("\r") || res.contains("\"") ||
            res != res.trim()
        ) {
            res = "\"$res\""
        }
        return res
    }

    /** A complete `.xlsx` workbook with one right-to-left sheet. */
    fun xlsx(rows: List<List<String>>, sheetName: String = "الكروت"): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            zip.writePart("[Content_Types].xml", CONTENT_TYPES_XML)
            zip.writePart("_rels/.rels", ROOT_RELS_XML)
            zip.writePart("xl/workbook.xml", workbookXml(sheetName))
            zip.writePart("xl/_rels/workbook.xml.rels", WORKBOOK_RELS_XML)
            zip.writePart("xl/worksheets/sheet1.xml", sheetXml(rows))
        }
        return out.toByteArray()
    }

    private fun ZipOutputStream.writePart(name: String, content: String) {
        // Fixed timestamp (1980-01-01, the zip epoch) keeps the output
        // deterministic for identical rows.
        val entry = ZipEntry(name).apply { time = 315_532_800_000L }
        putNextEntry(entry)
        write(content.toByteArray(Charsets.UTF_8))
        closeEntry()
    }

    private fun workbookXml(sheetName: String): String {
        // Excel sheet names: max 31 chars, none of \ / ? * [ ] :
        val safeName = sheetName
            .filter { it !in "\\/?*[]:" }
            .take(31)
            .ifBlank { "Cards" }
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheets><sheet name="${escapeXml(safeName)}" sheetId="1" r:id="rId1"/></sheets></workbook>"""
    }

    private fun sheetXml(rows: List<List<String>>): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append('\n')
        append(
            "<worksheet xmlns=\"http://schemas.openxmlformats.org/" +
                "spreadsheetml/2006/main\">"
        )
        append("<sheetViews><sheetView workbookViewId=\"0\" rightToLeft=\"1\"/></sheetViews>")
        val columnCount = rows.maxOfOrNull { it.size } ?: 0
        if (columnCount > 0) {
            append("<cols>")
            for (col in 1..columnCount) {
                append("<col min=\"$col\" max=\"$col\" width=\"18\" customWidth=\"1\"/>")
            }
            append("</cols>")
        }
        append("<sheetData>")
        rows.forEachIndexed { rowIndex, row ->
            append("<row r=\"${rowIndex + 1}\">")
            row.forEachIndexed { colIndex, value ->
                val ref = "${columnLetters(colIndex)}${rowIndex + 1}"
                // inlineStr: always text, never a formula; leading zeros
                // and Arabic survive verbatim. The apostrophe guard is
                // kept too so the visible value matches the CSV export.
                append("<c r=\"$ref\" t=\"inlineStr\"><is><t xml:space=\"preserve\">")
                append(escapeXml(neutralizeFormulaCell(value)))
                append("</t></is></c>")
            }
            append("</row>")
        }
        append("</sheetData></worksheet>")
    }

    /** 0 -> A, 25 -> Z, 26 -> AA, ... */
    internal fun columnLetters(index: Int): String {
        var n = index
        val letters = StringBuilder()
        do {
            letters.append('A' + (n % 26))
            n = n / 26 - 1
        } while (n >= 0)
        return letters.reverse().toString()
    }

    internal fun escapeXml(value: String): String = buildString(value.length) {
        for (ch in value) {
            when (ch) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&apos;")
                // XML 1.0 allows tab/newline/CR; other C0 controls and
                // lone surrogates would make Excel reject the file.
                '\t', '\n', '\r' -> append(ch)
                else -> if (ch.code >= 0x20 && ch.code != 0xFFFE && ch.code != 0xFFFF) {
                    append(ch)
                }
            }
        }
    }

    private const val CONTENT_TYPES_XML: String =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/><Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/></Types>"""

    private const val ROOT_RELS_XML: String =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/></Relationships>"""

    private const val WORKBOOK_RELS_XML: String =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/></Relationships>"""
}
