package com.example

import com.example.feature.print.SpreadsheetExport
import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Real .xlsx export (zip/XML, no library) + CSV: formula injection is
 * neutralized in both, leading zeros survive, and an empty password is
 * exported as «بدون كلمة مرور» by the row builder (display text itself is
 * covered in CredentialStrengthTest).
 */
class SpreadsheetExportTest {

    private fun unzip(bytes: ByteArray): Map<String, String> {
        val parts = mutableMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                parts[entry.name] = zip.readBytes().toString(Charsets.UTF_8)
                entry = zip.nextEntry
            }
        }
        return parts
    }

    @Test
    fun `xlsx is a real office open xml package`() {
        val bytes = SpreadsheetExport.xlsx(
            listOf(
                listOf("اسم المستخدم", "كلمة المرور"),
                listOf("0123", "بدون كلمة مرور"),
                listOf("user2", "0456")
            )
        )
        // Zip magic, not a renamed CSV.
        assertEquals('P'.code.toByte(), bytes[0])
        assertEquals('K'.code.toByte(), bytes[1])
        val parts = unzip(bytes)
        assertTrue(parts.keys.contains("[Content_Types].xml"))
        assertTrue(parts.keys.contains("xl/workbook.xml"))
        assertTrue(parts.keys.contains("xl/worksheets/sheet1.xml"))
        val sheet = parts.getValue("xl/worksheets/sheet1.xml")
        // Text cells keep leading zeros and the empty-password marker.
        assertTrue(sheet.contains("0123"))
        assertTrue(sheet.contains("0456"))
        assertTrue(sheet.contains("بدون كلمة مرور"))
        assertTrue(sheet.contains("t=\"inlineStr\""))
        assertTrue(sheet.contains("rightToLeft=\"1\""))
        // Deterministic for identical rows.
        assertTrue(bytes.contentEquals(SpreadsheetExport.xlsx(
            listOf(
                listOf("اسم المستخدم", "كلمة المرور"),
                listOf("0123", "بدون كلمة مرور"),
                listOf("user2", "0456")
            )
        )))
    }

    @Test
    fun `xlsx neutralizes formula injection and escapes xml`() {
        val sheet = unzip(
            SpreadsheetExport.xlsx(
                listOf(listOf("=2+2", "+cmd", "-2+2", "@SUM(A1)", "a<b>&\"c\""))
            )
        ).getValue("xl/worksheets/sheet1.xml")
        // No formula element is ever emitted, and dangerous cells are
        // apostrophe-prefixed exactly like the CSV export.
        assertFalse(sheet.contains("<f>"))
        assertTrue(sheet.contains("&apos;=2+2"))
        assertTrue(sheet.contains("&apos;+cmd"))
        assertTrue(sheet.contains("&apos;@SUM(A1)"))
        assertTrue(sheet.contains("a&lt;b&gt;&amp;&quot;c&quot;"))
        assertFalse(sheet.contains("a<b>"))
    }

    @Test
    fun `csv keeps bom quoting and formula guard`() {
        val csv = SpreadsheetExport.csv(
            listOf(
                listOf("اسم المستخدم", "كلمة المرور"),
                listOf("=evil", "بدون كلمة مرور"),
                listOf("a,b", "say \"hi\"")
            )
        )
        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.contains("'=evil,بدون كلمة مرور"))
        assertTrue(csv.contains("\"a,b\",\"say \"\"hi\"\"\""))
    }

    @Test
    fun `column letters go beyond z`() {
        assertEquals("A", SpreadsheetExport.columnLetters(0))
        assertEquals("Z", SpreadsheetExport.columnLetters(25))
        assertEquals("AA", SpreadsheetExport.columnLetters(26))
        assertEquals("AZ", SpreadsheetExport.columnLetters(51))
        assertEquals("BA", SpreadsheetExport.columnLetters(52))
    }
}
