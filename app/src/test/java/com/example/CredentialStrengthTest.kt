package com.example

import com.example.domain.cards.CredentialStrength
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Audit G01/G02/H2 regression: strong credential defaults, entropy math,
 * explicit confirmation for weak/sequential configurations, and batch
 * print-template resolution. Pure JVM logic only.
 */
class CredentialStrengthTest {

    @Test
    fun `entropy bits follow pool size and length`() {
        assertEquals(29.897, CredentialStrength.entropyBits(10, 9), 0.001)
        assertEquals(45.0, CredentialStrength.entropyBits(32, 9), 0.001)
        assertEquals(30.0, CredentialStrength.entropyBits(32, 6), 0.001)
        assertEquals(0.0, CredentialStrength.entropyBits(1, 9), 0.0)
        assertEquals(0.0, CredentialStrength.entropyBits(32, 0), 0.0)
        assertEquals(0.0, CredentialStrength.entropyBits(0, 9), 0.0)
    }

    @Test
    fun `user manager defaults are strong and need no confirmation`() {
        val assessment = CredentialStrength.assessUm(
            pattern = CredentialStrength.UM_DEFAULT_NAME_PATTERN,
            totalLength = CredentialStrength.UM_DEFAULT_NAME_LENGTH,
            prefixLength = 0,
            suffixLength = 0,
            cardType = CredentialStrength.UM_DEFAULT_CARD_TYPE
        )
        // 9 alphanumeric username (45) + 8 alphanumeric combined password (40).
        assertEquals(45.0, assessment.usernameBits, 0.001)
        assertEquals(40.0, assessment.passwordBits, 0.001)
        assertEquals(85.0, assessment.totalBits, 0.001)
        assertEquals(CredentialStrength.Level.OK, assessment.level)
        assertFalse(assessment.requiresConfirmation)
        assertNull(assessment.warningAr())
    }

    @Test
    fun `voucher default is strong and sequential is never required`() {
        val assessment = CredentialStrength.assessVoucher(
            sequential = false,
            usernameLength = CredentialStrength.VOUCHER_DEFAULT_USERNAME_LENGTH,
            matchPasswordWithUsername = true
        )
        assertEquals(45.0, assessment.totalBits, 0.001)
        assertFalse(assessment.requiresConfirmation)
        assertNull(assessment.warningAr())
    }

    @Test
    fun `old weak defaults now require confirmation`() {
        // Old UM default: 9 digits, empty password (~29.9 bits).
        val oldUm = CredentialStrength.assessUm(
            pattern = "ارقام فقط",
            totalLength = 9,
            prefixLength = 0,
            suffixLength = 0,
            cardType = CredentialStrength.UM_CARD_TYPE_EMPTY
        )
        assertEquals(29.897, oldUm.totalBits, 0.001)
        assertEquals(CredentialStrength.Level.WEAK, oldUm.level)
        assertTrue(oldUm.requiresConfirmation)
        assertTrue(oldUm.warningAr()!!.contains("29.9"))

        // Old voucher default: prefix + 6 alphanumeric, password = username.
        val oldVoucher = CredentialStrength.assessVoucher(
            sequential = false,
            usernameLength = 6,
            matchPasswordWithUsername = true
        )
        assertEquals(30.0, oldVoucher.totalBits, 0.001)
        assertTrue(oldVoucher.requiresConfirmation)
    }

    @Test
    fun `sequential with password equal to username is zero entropy critical`() {
        val assessment = CredentialStrength.assessVoucher(
            sequential = true,
            usernameLength = 9,
            matchPasswordWithUsername = true
        )
        assertEquals(0.0, assessment.usernameBits, 0.0)
        assertEquals(0.0, assessment.passwordBits, 0.0)
        assertEquals(0.0, assessment.totalBits, 0.0)
        assertEquals(CredentialStrength.Level.CRITICAL, assessment.level)
        assertTrue(assessment.requiresConfirmation)
        val warning = assessment.warningAr()!!
        assertTrue(warning.contains("تسلسلية"))
        assertTrue(warning.contains("صفر"))
    }

    @Test
    fun `sequential with separate password counts only the password`() {
        val assessment = CredentialStrength.assessVoucher(
            sequential = true,
            usernameLength = 9,
            matchPasswordWithUsername = false
        )
        assertEquals(0.0, assessment.usernameBits, 0.0)
        assertEquals(30.0, assessment.passwordBits, 0.001)
        assertTrue(assessment.requiresConfirmation)
        assertTrue(assessment.warningAr()!!.contains("متوقعة"))
    }

    @Test
    fun `prefix and suffix shrink the random core`() {
        val assessment = CredentialStrength.assessUm(
            pattern = "ارقام فقط",
            totalLength = 9,
            prefixLength = 2,
            suffixLength = 2,
            cardType = CredentialStrength.UM_CARD_TYPE_EMPTY
        )
        assertEquals(5, assessment.coreLength)
        assertEquals(16.61, assessment.totalBits, 0.01)
        assertTrue(assessment.requiresConfirmation)
    }

    @Test
    fun `excluded characters shrink pool entropy`() {
        val excluded = CredentialStrength.ALPHANUMERIC_POOL.drop(2).toSet()
        val assessment = CredentialStrength.assessUm(
            pattern = "احرف وارقام",
            totalLength = 9,
            prefixLength = 0,
            suffixLength = 0,
            cardType = CredentialStrength.UM_CARD_TYPE_SAME_AS_USERNAME,
            excludedChars = excluded
        )
        // Pool collapsed to 2 symbols: 9 bits, must warn.
        assertEquals(9.0, assessment.totalBits, 0.001)
        assertTrue(assessment.requiresConfirmation)
    }

    @Test
    fun `independent passwords are alphanumeric and sized as documented`() {
        assertEquals(6, CredentialStrength.umPasswordLength(CredentialStrength.UM_CARD_TYPE_SEPARATE))
        assertEquals(8, CredentialStrength.umPasswordLength(CredentialStrength.UM_CARD_TYPE_COMBINED))
        assertEquals(0, CredentialStrength.umPasswordLength(CredentialStrength.UM_CARD_TYPE_EMPTY))
        assertEquals(0, CredentialStrength.umPasswordLength(CredentialStrength.UM_CARD_TYPE_SAME_AS_USERNAME))
        assertEquals(
            CredentialStrength.ALPHANUMERIC_POOL,
            CredentialStrength.umPasswordPool(CredentialStrength.UM_CARD_TYPE_SEPARATE)
        )
        assertEquals("", CredentialStrength.umPasswordPool(CredentialStrength.UM_CARD_TYPE_EMPTY))
        // Same-as-username adds no entropy beyond the username itself.
        val same = CredentialStrength.assessUm(
            pattern = "احرف وارقام",
            totalLength = 9,
            prefixLength = 0,
            suffixLength = 0,
            cardType = CredentialStrength.UM_CARD_TYPE_SAME_AS_USERNAME
        )
        assertEquals(45.0, same.totalBits, 0.001)
        assertFalse(same.requiresConfirmation)
    }

    @Test
    fun `threshold boundary at forty bits needs no confirmation`() {
        val atThreshold = CredentialStrength.assessVoucher(
            sequential = false,
            usernameLength = 8,
            matchPasswordWithUsername = true
        )
        assertEquals(40.0, atThreshold.totalBits, 0.001)
        assertFalse(atThreshold.requiresConfirmation)

        val below = CredentialStrength.assessVoucher(
            sequential = false,
            usernameLength = 7,
            matchPasswordWithUsername = true
        )
        assertTrue(below.requiresConfirmation)
    }

    @Test
    fun `minimum core length floor is six`() {
        assertEquals(6, CredentialStrength.MIN_CORE_LENGTH)
        // A 6-digit core with no password is still weak and must warn.
        val floor = CredentialStrength.assessUm(
            pattern = "ارقام فقط",
            totalLength = 6,
            prefixLength = 0,
            suffixLength = 0,
            cardType = CredentialStrength.UM_CARD_TYPE_EMPTY
        )
        assertTrue(floor.requiresConfirmation)
    }

    @Test
    fun `missing template requires confirmation`() {
        assertTrue(CredentialStrength.requiresTemplateConfirmation(""))
        assertTrue(CredentialStrength.requiresTemplateConfirmation(null))
        assertTrue(CredentialStrength.requiresTemplateConfirmation("-"))
        assertTrue(CredentialStrength.requiresTemplateConfirmation("  "))
        assertFalse(CredentialStrength.requiresTemplateConfirmation("قالب أ"))
    }

    @Test
    fun `batch print template prefers frozen then batch profile never silent default`() {
        // Frozen snapshot template wins over any later link change.
        assertEquals(
            "قالب الدفعة",
            CredentialStrength.resolveBatchPrintTemplate("قالب الدفعة", "قالب آخر")
        )
        // Created without a template: fall back to the batch profile's link.
        assertEquals(
            "قالب باقة الدفعة",
            CredentialStrength.resolveBatchPrintTemplate("", "قالب باقة الدفعة")
        )
        assertEquals(
            "قالب باقة الدفعة",
            CredentialStrength.resolveBatchPrintTemplate("-", "قالب باقة الدفعة")
        )
        // Neither: empty means do not print (no silent default template).
        assertEquals("", CredentialStrength.resolveBatchPrintTemplate("", ""))
        assertEquals("", CredentialStrength.resolveBatchPrintTemplate(null, null))
    }

    @Test
    fun `empty password is zero bits and always confirms`() {
        // Even with a long username, the password contributes 0 bits and
        // creation must confirm; the warning names that explicitly.
        val strongName = CredentialStrength.assessUm(
            pattern = "احرف وارقام",
            totalLength = 12,
            prefixLength = 0,
            suffixLength = 0,
            cardType = CredentialStrength.UM_CARD_TYPE_EMPTY
        )
        assertEquals(0.0, strongName.passwordBits, 0.0)
        assertTrue(strongName.emptyPassword)
        assertTrue(strongName.requiresConfirmation)
        val warning = strongName.warningAr()!!
        assertTrue(warning.contains("0 بت"))
        assertTrue(warning.contains(CredentialStrength.EMPTY_PASSWORD_DISPLAY))
        // Print/export display: marker, never the username.
        assertEquals("بدون كلمة مرور", CredentialStrength.displayPassword(""))
        assertEquals("0123", CredentialStrength.displayPassword("0123"))
    }

    @Test
    fun `four digit password mode strength and pool`() {
        assertEquals(
            4,
            CredentialStrength.umPasswordLength(CredentialStrength.UM_CARD_TYPE_FOUR_DIGIT)
        )
        assertEquals(
            "0123456789",
            CredentialStrength.umPasswordPool(CredentialStrength.UM_CARD_TYPE_FOUR_DIGIT)
        )
        val assessment = CredentialStrength.assessUm(
            pattern = "ارقام فقط",
            totalLength = 4,
            prefixLength = 0,
            suffixLength = 0,
            cardType = CredentialStrength.UM_CARD_TYPE_FOUR_DIGIT
        )
        // 4-digit name (13.29) + 4-digit password (13.29), still weak.
        assertEquals(13.288, assessment.passwordBits, 0.001)
        assertEquals(26.575, assessment.totalBits, 0.001)
        assertTrue(assessment.requiresConfirmation)
        // Excluding look-alikes shrinks the digit pool to 8 (0 and 1 gone).
        assertEquals(
            "23456789",
            CredentialStrength.umPasswordPool(
                CredentialStrength.UM_CARD_TYPE_FOUR_DIGIT,
                CredentialStrength.SIMILAR_CHARS.toSet()
            )
        )
    }

    @Test
    fun `user manager name length four to thirty with core at least two`() {
        assertEquals(4, CredentialStrength.UM_MIN_NAME_LENGTH)
        assertEquals(30, CredentialStrength.UM_MAX_NAME_LENGTH)
        assertEquals(2, CredentialStrength.UM_MIN_CORE_LENGTH)
        assertTrue(CredentialStrength.isValidUmNameShape(4, 0, 0))
        assertTrue(CredentialStrength.isValidUmNameShape(30, 0, 0))
        assertTrue(CredentialStrength.isValidUmNameShape(4, 1, 1)) // core 2
        assertFalse(CredentialStrength.isValidUmNameShape(3, 0, 0))
        assertFalse(CredentialStrength.isValidUmNameShape(31, 0, 0))
        assertFalse(CredentialStrength.isValidUmNameShape(4, 2, 1)) // core 1
        assertFalse(CredentialStrength.isValidUmNameShape(4, 4, 0)) // core 0
        // A 4-char name is allowed but weak: confirmation still applies.
        val short = CredentialStrength.assessUm(
            pattern = "ارقام فقط",
            totalLength = 4,
            prefixLength = 0,
            suffixLength = 0,
            cardType = CredentialStrength.UM_CARD_TYPE_SAME_AS_USERNAME
        )
        assertTrue(short.requiresConfirmation)
    }

    @Test
    fun `combination sufficiency accounts for already used codes`() {
        // 10^2 = 100 codes; 90 used leaves exactly 10.
        assertTrue(CredentialStrength.hasEnoughUmCombinations(10, 2, 90, 10))
        assertFalse(CredentialStrength.hasEnoughUmCombinations(10, 2, 90, 11))
        assertFalse(CredentialStrength.hasEnoughUmCombinations(10, 2, 100, 1))
        assertFalse(CredentialStrength.hasEnoughUmCombinations(0, 2, 0, 1))
        assertTrue(CredentialStrength.hasEnoughUmCombinations(32, 9, 0, 5000))
    }

    @Test
    fun `similar exclusion covers zero O one I l in one set`() {
        assertEquals("0O1Il", CredentialStrength.SIMILAR_CHARS)
        val excluded = CredentialStrength.withSimilarExcluded(setOf('x'))
        assertTrue(CredentialStrength.similarExcluded(excluded))
        assertTrue('x' in excluded)
        assertFalse(CredentialStrength.similarExcluded(setOf('0', 'O')))
        // Pools actually lose the look-alikes.
        val digits = CredentialStrength.umUsernamePool("ارقام فقط", excluded)
        assertEquals("23456789", digits)
        val lower = CredentialStrength.umUsernamePool("احرف صغيرة فقط", excluded)
        assertFalse(lower.any { it in CredentialStrength.SIMILAR_CHARS })
    }
}
