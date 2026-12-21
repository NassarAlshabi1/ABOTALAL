package com.example

import com.example.domain.cards.CardImport
import com.example.feature.print.SpreadsheetExport
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.charset.Charset
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * Regression tests for the import/export hardening audit: memory bounds,
 * XLSX expansion/sheet choice, encoding, round-trip of the empty-password
 * marker and formula guard, explicit profile, and field limits.
 */
class CardImportHardeningTest {

    private fun zipOf(parts: Map<String, String>): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            for ((name, content) in parts) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
        }
        return out.toByteArray()
    }

    private fun sheetXml(rows: String): String =
        """<?xml version="1.0"?><worksheet><sheetData>$rows</sheetData></worksheet>"""

    private fun inlineCell(ref: String, value: String): String =
        """<c r="$ref" t="inlineStr"><is><t>$value</t></is></c>"""

    // ---- size / memory bounds ----

    @Test
    fun readLimited_stopsAtCapInsteadOfReadingWholeFile() {
        val big = ByteArrayInputStream(ByteArray(1024 * 1024))
        try {
            CardImport.readLimited(big, maxBytes = 4096)
            fail("expected size refusal")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("أكبر"))
        }
        assertEquals(3, CardImport.readLimited(ByteArrayInputStream(byteArrayOf(1, 2, 3))).size)
    }

    @Test
    fun parseAuto_oversizedBytesRefusedBeforeParsing() {
        val result = CardImport.parseAuto(
            ByteArray(CardImport.MAX_FILE_BYTES + 1), emptySet(), "10d",
        )
        assertNotNull(result.fatalErrorAr)
        assertTrue(result.accepted.isEmpty())
    }

    @Test
    fun csv_rowColumnAndCellCapsAreFatalNotOom() {
        val manyRows = buildString {
            append("username,password,profile\n")
            repeat(CardImport.MAX_ROWS + 5) { append("u$it,secret1,10d\n") }
        }
        assertNotNull(CardImport.parseCsv(manyRows, emptySet(), "").fatalErrorAr)

        val manyCols = "username,password,profile," +
            (1..CardImport.MAX_COLUMNS).joinToString(",") { "x$it" } + "\n"
        assertNotNull(CardImport.parseCsv(manyCols, emptySet(), "").fatalErrorAr)

        val hugeCell = "username,password,profile\nu1," +
            "a".repeat(CardImport.MAX_CELL_LENGTH + 1) + ",10d\n"
        assertNotNull(CardImport.parseCsv(hugeCell, emptySet(), "").fatalErrorAr)
    }

    @Test
    fun xlsx_absurdColumnRefRejectedNotMaterialised() {
        val bytes = zipOf(
            mapOf(
                "xl/worksheets/sheet1.xml" to sheetXml(
                    "<row r=\"1\">" + inlineCell("A1", "username") +
                        inlineCell("ZZZZZZ1", "boom") + "</row>"
                )
            )
        )
        val result = CardImport.parseXlsx(bytes, emptySet(), "10d")
        assertNotNull(result.fatalErrorAr)
        assertTrue(result.accepted.isEmpty())
    }

    @Test
    fun xlsx_zipBombExpansionAndEntryCountRefused() {
        // ~3 MB of zeros in one part compresses to a few KB: ratio cap.
        val bomb = zipOf(
            mapOf("xl/worksheets/sheet1.xml" to "0".repeat(3 * 1024 * 1024))
        )
        assertTrue(bomb.size < 64 * 1024)
        assertNotNull(CardImport.parseXlsx(bomb, emptySet(), "10d").fatalErrorAr)

        val manyEntries = zipOf(
            (1..CardImport.MAX_ZIP_ENTRIES + 1).associate { "part$it.xml" to "x" }
        )
        assertNotNull(CardImport.parseXlsx(manyEntries, emptySet(), "10d").fatalErrorAr)
    }

    // ---- round-trip: empty marker + formula guard ----

    @Test
    fun roundTrip_emptyMarkerAndFormulaGuardCsvAndXlsx() {
        val rows = listOf(
            listOf("اسم المستخدم", "كلمة المرور", "الباقة"),
            listOf("card01", "بدون كلمة مرور", "10d"),
            listOf("=evil", "+cmd", "10d"),
            listOf("card03", "'=literal", "10d"),
            listOf("card04", " padded ", "10d"),
        )
        val csvResult = CardImport.parseAuto(
            SpreadsheetExport.csv(rows).toByteArray(Charsets.UTF_8),
            emptySet(), defaultProfile = "",
        )
        assertNull(csvResult.fatalErrorAr)
        assertEquals(
            listOf("card01" to "", "=evil" to "+cmd", "card03" to "'=literal", "card04" to " padded "),
            csvResult.accepted.map { it.username to it.password },
        )

        val xlsxResult = CardImport.parseAuto(
            SpreadsheetExport.xlsx(rows), emptySet(), defaultProfile = "",
        )
        assertNull(xlsxResult.fatalErrorAr)
        assertEquals(
            csvResult.accepted.map { it.username to it.password },
            xlsxResult.accepted.map { it.username to it.password },
        )
    }

    @Test
    fun export_neutralizeIsReversibleAndFileNameSanitized() {
        assertEquals("'=x", SpreadsheetExport.neutralizeFormulaCell("=x"))
        assertEquals("''=x", SpreadsheetExport.neutralizeFormulaCell("'=x"))
        assertEquals("hello", SpreadsheetExport.neutralizeFormulaCell("hello"))
        assertEquals(
            "etc_passwd",
            SpreadsheetExport.sanitizeFileNamePart("../../etc/passwd"),
        )
        assertEquals("batch", SpreadsheetExport.sanitizeFileNamePart("///"))
        assertFalse(
            SpreadsheetExport.sanitizeFileNamePart("a/b\\c:d").any { it in "/\\:" }
        )
    }

    // ---- password column / quoting ----

    @Test
    fun missingPasswordColumnNeverMakesEveryoneEmptySilently() {
        val headerOnly = CardImport.parseCsv(
            "username,profile\ncard01,10d\n", emptySet(), defaultProfile = "",
        )
        assertNotNull(headerOnly.fatalErrorAr)
        assertTrue(headerOnly.accepted.isEmpty())

        // Headerless bare username: rejected per row, not empty-password.
        val bare = CardImport.parseCsv("card01\n", emptySet(), defaultProfile = "10d")
        assertEquals(0, bare.accepted.size)
        assertEquals(1, bare.rejected.size)

        // Explicit empty cell is the intentional empty password.
        val explicit = CardImport.parseCsv(
            "username,password,profile\ncard01,,10d\n", emptySet(), defaultProfile = "",
        )
        assertEquals(listOf(""), explicit.accepted.map { it.password })
        assertTrue(explicit.requiresWeakConfirmation)
    }

    @Test
    fun quotedPasswordSpacesPreservedUnquotedTrimmed() {
        val result = CardImport.parseCsv(
            "username,password,profile\n" +
                "card01,\" secret1 \",10d\n" +
                "card02,  secret2  ,10d\n" +
                "card03,\"   \",10d\n",
            emptySet(), defaultProfile = "",
        )
        assertEquals(
            listOf(" secret1 ", "secret2"),
            result.accepted.map { it.password },
        )
        // Whitespace-only is neither empty nor a real password.
        assertEquals(1, result.rejected.size)
    }

    // ---- encoding ----

    @Test
    fun csv_windows1256ArabicDecodedUtf8StillWorks() {
        val text = "اسم المستخدم,كلمة المرور,الباقة\ncard01,secret1,باقة-شهر\n"
        val cp1256 = text.toByteArray(Charset.forName("windows-1256"))
        val fromCp = CardImport.parseAuto(cp1256, emptySet(), defaultProfile = "")
        assertNull(fromCp.fatalErrorAr)
        assertEquals(listOf("باقة-شهر"), fromCp.accepted.map { it.profile })
        assertTrue(fromCp.warningsAr.any { it.contains("Windows-1256") })

        val fromUtf8 = CardImport.parseAuto(
            text.toByteArray(Charsets.UTF_8), emptySet(), defaultProfile = "",
        )
        assertEquals(listOf("باقة-شهر"), fromUtf8.accepted.map { it.profile })
        assertTrue(fromUtf8.warningsAr.none { it.contains("Windows-1256") })
    }

    // ---- XLSX sheet choice + numeric cells ----

    @Test
    fun xlsx_picksHeaderSheetInWorkbookOrderNotAlphabetical() {
        val junk = sheetXml(
            "<row r=\"1\">" + inlineCell("A1", "notes") + "</row>"
        )
        val cards = sheetXml(
            "<row r=\"1\">" + inlineCell("A1", "username") +
                inlineCell("B1", "password") + inlineCell("C1", "profile") + "</row>" +
                "<row r=\"2\">" + inlineCell("A2", "card01") +
                inlineCell("B2", "secret1") + inlineCell("C2", "10d") + "</row>"
        )
        // Workbook order: sheet2 (junk, first tab) then sheet10 (cards).
        // Alphabetical part order would also pick sheet10 first here, so
        // the header score is what must win; warning names the sheet.
        val bytes = zipOf(
            mapOf(
                "xl/workbook.xml" to
                    """<?xml version="1.0"?><workbook xmlns:r="urn:x"><sheets>""" +
                    """<sheet name="ملاحظات" sheetId="1" r:id="rId1"/>""" +
                    """<sheet name="الكروت" sheetId="2" r:id="rId2"/></sheets></workbook>""",
                "xl/_rels/workbook.xml.rels" to
                    """<?xml version="1.0"?><Relationships>""" +
                    """<Relationship Id="rId1" Target="worksheets/sheet2.xml"/>""" +
                    """<Relationship Id="rId2" Target="worksheets/sheet10.xml"/>""" +
                    """</Relationships>""",
                "xl/worksheets/sheet2.xml" to junk,
                "xl/worksheets/sheet10.xml" to cards,
            )
        )
        val result = CardImport.parseXlsx(bytes, emptySet(), defaultProfile = "")
        assertNull(result.fatalErrorAr)
        assertEquals(listOf("card01"), result.accepted.map { it.username })
        assertTrue(result.warningsAr.any { it.contains("الكروت") })
    }

    @Test
    fun xlsx_numericCellsNormalisedLeadingZerosKept() {
        val bytes = zipOf(
            mapOf(
                "xl/worksheets/sheet1.xml" to sheetXml(
                    "<row r=\"1\">" + inlineCell("A1", "username") +
                        inlineCell("B1", "password") + inlineCell("C1", "profile") + "</row>" +
                        "<row r=\"2\"><c r=\"A2\"><v>123.0</v></c>" +
                        "<c r=\"B2\"><v>1.23E+7</v></c>" + inlineCell("C2", "10d") + "</row>" +
                        "<row r=\"3\">" + inlineCell("A3", "card03") +
                        "<c r=\"B3\"><v>0123</v></c>" + inlineCell("C3", "10d") + "</row>"
                )
            )
        )
        val result = CardImport.parseXlsx(bytes, emptySet(), defaultProfile = "")
        assertNull(result.fatalErrorAr)
        assertEquals(
            listOf("123" to "12300000", "card03" to "0123"),
            result.accepted.map { it.username to it.password },
        )
    }

    // ---- profile explicitness + field limits ----

    @Test
    fun profile_defaultMustBeExplicitAndKnownProfilesEnforced() {
        val noDefault = CardImport.parseCsv(
            "username,password\ncard01,secret1\n", emptySet(), defaultProfile = "",
        )
        assertEquals(0, noDefault.accepted.size)
        assertTrue(noDefault.rejected.single().reasonAr.contains("افتراضية"))

        val unknown = CardImport.parseCsv(
            "username,password,profile\ncard01,secret1,ghost\ncard02,secret2,10d\n",
            emptySet(), defaultProfile = "", knownProfiles = setOf("10d"),
        )
        assertEquals(listOf("card02"), unknown.accepted.map { it.username })
        assertTrue(unknown.rejected.single().reasonAr.contains("غير موجودة"))

        val unsynced = CardImport.parseCsv(
            "username,password,profile\ncard01,secret1,10d\n",
            emptySet(), defaultProfile = "", knownProfiles = emptySet(),
        )
        assertEquals(1, unsynced.accepted.size)
        assertTrue(unsynced.warningsAr.any { it.contains("لم تُزامَن") })
    }

    @Test
    fun fieldLimits_usernamePasswordProfileComment() {
        val csv = "username,password,profile,comment\n" +
            "${"u".repeat(CardImport.MAX_USERNAME_LENGTH + 1)},secret1,10d,\n" +
            "card02,${"p".repeat(CardImport.MAX_PASSWORD_LENGTH + 1)},10d,\n" +
            "card03,secret3,${"x".repeat(CardImport.MAX_PROFILE_LENGTH + 1)},\n" +
            "card04,secret4,10d,${"c".repeat(CardImport.MAX_COMMENT_LENGTH + 1)}\n" +
            "card05,secret5,10d,ok\n"
        val result = CardImport.parseCsv(csv, emptySet(), defaultProfile = "")
        assertEquals(listOf("card05"), result.accepted.map { it.username })
        assertEquals(4, result.rejected.size)
    }

    // ---- identity + secret hygiene ----

    @Test
    fun importIdentity_uniquePerOperationAndToStringMasksPassword() {
        val a = CardImport.newImportBatchName(nowMs = 1_700_000_000_000L)
        val b = CardImport.newImportBatchName(nowMs = 1_700_000_000_000L)
        assertNotEquals(a, b)
        assertTrue(a.startsWith("استيراد ملف "))

        val card = CardImport.ImportedCard("card01", "topsecret", "10d", sourceLine = 2)
        assertFalse(card.toString().contains("topsecret"))
    }

    @Test
    fun largeImportFlagAtThreshold() {
        val csv = buildString {
            append("username,password,profile\n")
            repeat(CardImport.LARGE_IMPORT_THRESHOLD) { append("u$it,secret1,10d\n") }
        }
        val result = CardImport.parseCsv(csv, emptySet(), defaultProfile = "")
        assertEquals(CardImport.LARGE_IMPORT_THRESHOLD, result.accepted.size)
        assertTrue(result.isLargeImport)
    }
}
