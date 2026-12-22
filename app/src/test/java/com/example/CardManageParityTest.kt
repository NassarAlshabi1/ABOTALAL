package com.example

import com.example.data.model.UserManagerUser
import com.example.domain.cards.BatchCredentialChange
import com.example.domain.cards.CardFilter
import com.example.domain.cards.CardImport
import com.example.domain.cards.CredentialStrength
import com.example.domain.cards.SampleCardPreview
import com.example.feature.print.SpreadsheetExport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CardManageParityTest {

    // ---- Import: CSV ----

    @Test
    fun csvImport_validatesDuplicatesExistingAndWeak() {
        val csv = "\uFEFFusername,password,profile\n" +
            "card001,secret1,10d\n" +
            "card001,other,10d\n" +
            "existing1,secret2,10d\n" +
            "card002,,10d\n" +
            "bad name,secret3,10d\n" +
            "card003,card003,10d\n"
        val result = CardImport.parseCsv(csv, setOf("existing1"), defaultProfile = "")
        assertEquals(listOf("card001", "card002", "card003"), result.accepted.map { it.username })
        assertEquals(3, result.rejected.size)
        assertTrue(result.rejected.any { it.reasonAr.contains("مكرر") })
        assertTrue(result.rejected.any { it.reasonAr.contains("موجود أصلاً") })
        assertEquals(2, result.weakCount)
        assertTrue(result.requiresWeakConfirmation)
    }

    @Test
    fun csvImport_quotedCellsSemicolonsAndDefaultProfile() {
        val csv = "الاسم;كلمة السر\n\"card;01\";\"p,1\"\ncard02;pass22\n"
        val result = CardImport.parseCsv(csv, emptySet(), defaultProfile = "30d")
        assertEquals(2, result.accepted.size)
        assertEquals("card;01", result.accepted[0].username)
        assertEquals("p,1", result.accepted[0].password)
        assertEquals("30d", result.accepted[1].profile)
    }

    @Test
    fun csvImport_noHeaderAndMissingProfileRejected() {
        val result = CardImport.parseCsv("card01,pass123\n", emptySet(), defaultProfile = "")
        assertEquals(0, result.accepted.size)
        assertEquals(1, result.rejected.size)
    }

    @Test
    fun xlsxImport_roundTripsOurOwnExport() {
        val bytes = SpreadsheetExport.xlsx(
            listOf(
                listOf("username", "password", "profile"),
                listOf("card01", "0123", "10d"),
                listOf("card02", "secret9", "10d"),
            )
        )
        val result = CardImport.parseAuto(bytes, setOf("card02"), defaultProfile = "")
        assertEquals(listOf("card01"), result.accepted.map { it.username })
        // Leading zero of a 4-digit password survives as text.
        assertEquals("0123", result.accepted[0].password)
        assertEquals(1, result.rejected.size)
    }

    @Test
    fun import_emptyFileIsFatalNotSilent() {
        assertNotNull(CardImport.parseCsv("  \n", emptySet(), "10d").fatalErrorAr)
        assertNotNull(CardImport.parseXlsx(byteArrayOf(1, 2, 3), emptySet(), "10d").fatalErrorAr)
    }

    // ---- Batch passwords ----

    @Test
    fun passwordPlan_modesAndWarnings() {
        val names = listOf("a1", "b2", "a1")
        val empty = BatchCredentialChange.planPasswords(
            names, BatchCredentialChange.PasswordMode.EMPTY
        )
        assertEquals(2, empty.changes.size)
        assertTrue(empty.changes.all { it.newPassword.isEmpty() })
        assertNotNull(empty.weakWarningAr)

        val four = BatchCredentialChange.planPasswords(
            names, BatchCredentialChange.PasswordMode.RANDOM_FOUR_DIGIT
        )
        assertTrue(four.changes.all { it.newPassword.length == 4 && it.newPassword.all(Char::isDigit) })
        assertNotNull(four.weakWarningAr)

        val strong = BatchCredentialChange.planPasswords(
            names, BatchCredentialChange.PasswordMode.RANDOM_ALPHANUMERIC
        )
        assertNull(strong.weakWarningAr)
        assertTrue(strong.changes.all { it.newPassword.length == 8 })

        val fixedBlank = BatchCredentialChange.planPasswords(
            names, BatchCredentialChange.PasswordMode.FIXED, fixedPassword = ""
        )
        assertNotNull(fixedBlank.errorAr)
        assertTrue(fixedBlank.changes.isEmpty())
    }

    // ---- Username edges ----

    @Test
    fun edgeRename_addRemoveAndCollisions() {
        val add = BatchCredentialChange.planEdgeRename(
            selected = listOf("card1", "card2"),
            allExistingNames = setOf("card1", "card2", "Xcard2"),
            operation = BatchCredentialChange.EdgeOperation.ADD_PREFIX,
            edge = "X",
        )
        assertFalse(add.isExecutable)
        // A non-executable plan carries no renames, so no caller can
        // accidentally execute the valid-looking subset.
        assertTrue(add.renames.isEmpty())
        assertTrue(add.errorsAr.any { it.contains("موجود أصلاً") })

        val remove = BatchCredentialChange.planEdgeRename(
            selected = listOf("Xcard1", "card2"),
            allExistingNames = setOf("Xcard1", "card2"),
            operation = BatchCredentialChange.EdgeOperation.REMOVE_PREFIX,
            edge = "X",
        )
        assertTrue(remove.isExecutable)
        assertEquals(listOf("card1"), remove.renames.map { it.newName })
        assertEquals(listOf("card2"), remove.skippedUnchanged)

        val tooLong = BatchCredentialChange.planEdgeRename(
            selected = listOf("a".repeat(30)),
            allExistingNames = setOf("a".repeat(30)),
            operation = BatchCredentialChange.EdgeOperation.ADD_SUFFIX,
            edge = "Z",
        )
        assertFalse(tooLong.isExecutable)
    }

    // ---- Filter / sort ----

    @Test
    fun cardFilter_scopeProfileQuerySort() {
        val users = listOf(
            UserManagerUser("b2", profile = "10d", active = true),
            UserManagerUser("a1", profile = "30d", active = false),
            UserManagerUser(
                "c3", profile = "10d", active = true,
                uptimeUsed = "1h", profileExpired = true,
            ),
        )
        assertEquals(
            listOf("c3"),
            CardFilter.filter(users, scope = CardFilter.Scope.EXPIRED).map { it.username },
        )
        assertEquals(
            listOf("b2", "c3"),
            CardFilter.filter(users, profile = "10d").map { it.username },
        )
        assertEquals(
            listOf("c3", "a1", "b2"),
            CardFilter.filter(users, sort = CardFilter.Sort.EXPIRED_FIRST).map { it.username },
        )
        assertEquals(listOf("10d", "30d"), CardFilter.profilesOf(users))
    }

    @Test
    fun samplePreview_isShapeOnlyAndHonest() {
        val sample = SampleCardPreview.sample(
            prefix = "net-", suffix = "", totalLength = 9,
            namePattern = "ارقام فقط",
            cardType = CredentialStrength.UM_CARD_TYPE_FOUR_DIGIT,
        )
        assertEquals(9, sample.username.length)
        assertTrue(sample.username.startsWith("net-"))
        assertEquals("••••", sample.passwordDisplay)
        val empty = SampleCardPreview.sample(
            "", "", 9, "احرف وارقام", CredentialStrength.UM_CARD_TYPE_EMPTY,
        )
        assertEquals("", empty.passwordDisplay)
    }
}
