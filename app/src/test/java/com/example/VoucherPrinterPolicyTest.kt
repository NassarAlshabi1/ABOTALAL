package com.example

import com.example.ui.screens.CardDesignTheme
import com.example.ui.screens.VoucherPasswordMode
import com.example.ui.screens.VoucherPrinterPolicy
import java.security.SecureRandom
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * Pure policy behind the general voucher generator gaps: numeric-only
 * separate passwords (4/6/8 digits, SecureRandom, weak warning applies),
 * nominal sequence end, 12-char prefix cap, saved-background re-select,
 * and the 1..7 step headings with the preview-only badge.
 */
class VoucherPrinterPolicyTest {

    @Test
    fun `numeric password has exact digit length and keeps leading zeros`() {
        // Deterministic SecureRandom: nextInt(bound) is not overridable
        // portably, so seed the SHA1PRNG instance instead and only assert
        // shape over many draws (digits only, exact length).
        val random = SecureRandom.getInstance("SHA1PRNG").apply { setSeed(42L) }
        for (length in VoucherPrinterPolicy.NUMERIC_PASSWORD_LENGTHS) {
            repeat(200) {
                val password =
                    VoucherPrinterPolicy.generateNumericPassword(length, random)
                assertEquals(length, password.length)
                assertTrue(password.all { it in '0'..'9' })
            }
        }
        assertEquals(listOf(4, 6, 8), VoucherPrinterPolicy.NUMERIC_PASSWORD_LENGTHS)
    }

    @Test
    fun `numeric password rejects unselectable lengths`() {
        for (length in listOf(0, 3, 5, 7, 9, -4)) {
            try {
                VoucherPrinterPolicy.generateNumericPassword(length, SecureRandom())
                fail("length $length must be rejected")
            } catch (expected: IllegalArgumentException) {
                // expected
            }
        }
    }

    @Test
    fun `numeric password bits are about 13 for 4 digits`() {
        assertEquals(13.29, VoucherPrinterPolicy.numericPasswordBits(4), 0.01)
        assertEquals(19.93, VoucherPrinterPolicy.numericPasswordBits(6), 0.01)
        assertEquals(26.58, VoucherPrinterPolicy.numericPasswordBits(8), 0.01)
    }

    @Test
    fun `weak warning applies to numeric password with sequential names`() {
        val assessment = VoucherPrinterPolicy.assess(
            sequential = true,
            usernameLength = 9,
            passwordMode = VoucherPasswordMode.SEPARATE_NUMERIC,
            numericPasswordLength = 4
        )
        assertEquals(0.0, assessment.usernameBits, 0.001)
        assertEquals(13.29, assessment.totalBits, 0.01)
        assertTrue(assessment.requiresConfirmation)
        val warning = VoucherPrinterPolicy.weakWarningAr(
            assessment, VoucherPasswordMode.SEPARATE_NUMERIC, 4
        )
        assertTrue(warning!!.contains("4 أرقام"))
        assertTrue(warning.contains("13.3"))
    }

    @Test
    fun `numeric bits replace alphanumeric bits, matching adds none`() {
        val numeric = VoucherPrinterPolicy.assess(
            sequential = false,
            usernameLength = 9,
            passwordMode = VoucherPasswordMode.SEPARATE_NUMERIC,
            numericPasswordLength = 8
        )
        val alphanumeric = VoucherPrinterPolicy.assess(
            sequential = false,
            usernameLength = 9,
            passwordMode = VoucherPasswordMode.SEPARATE_ALPHANUMERIC,
            numericPasswordLength = 8
        )
        val matching = VoucherPrinterPolicy.assess(
            sequential = false,
            usernameLength = 9,
            passwordMode = VoucherPasswordMode.MATCH_USERNAME,
            numericPasswordLength = 8
        )
        // Same username entropy; password entropy differs by mode.
        assertEquals(numeric.usernameBits, alphanumeric.usernameBits, 0.001)
        assertEquals(26.58, numeric.passwordBits, 0.01)
        assertEquals(30.0, alphanumeric.passwordBits, 0.01)
        assertEquals(0.0, matching.passwordBits, 0.001)
        assertTrue(matching.passwordEqualsUsername)
        assertFalse(numeric.passwordEqualsUsername)
        // Strong random username + 8-digit password needs no confirmation.
        assertFalse(numeric.requiresConfirmation)
        assertNull(
            VoucherPrinterPolicy.weakWarningAr(
                numeric, VoucherPasswordMode.SEPARATE_NUMERIC, 8
            )
        )
    }

    @Test
    fun `displayed sequence end handles zero quantity and invalid start`() {
        assertEquals(1010L, VoucherPrinterPolicy.displayedSequenceEnd(1001, 10))
        assertEquals(1L, VoucherPrinterPolicy.displayedSequenceEnd(1, 1))
        // Quantity 0 must not display start-1.
        assertNull(VoucherPrinterPolicy.displayedSequenceEnd(1001, 0))
        assertNull(VoucherPrinterPolicy.displayedSequenceEnd(0, 10))
        assertNull(VoucherPrinterPolicy.displayedSequenceEnd(-5, 10))
        // No Int wrap-around for a huge start.
        assertEquals(
            Int.MAX_VALUE.toLong() + 4L,
            VoucherPrinterPolicy.displayedSequenceEnd(Int.MAX_VALUE, 5)
        )
    }

    @Test
    fun `sequence start must be positive and not overflow`() {
        assertTrue(VoucherPrinterPolicy.isValidSequenceStart(1, 10))
        assertTrue(VoucherPrinterPolicy.isValidSequenceStart(1001, 500))
        assertFalse(VoucherPrinterPolicy.isValidSequenceStart(0, 10))
        assertFalse(VoucherPrinterPolicy.isValidSequenceStart(-1, 10))
        assertFalse(VoucherPrinterPolicy.isValidSequenceStart(1001, 0))
        assertFalse(
            VoucherPrinterPolicy.isValidSequenceStart(Int.MAX_VALUE, 2)
        )
    }

    @Test
    fun `prefix input is capped at 12 chars with truncation flag`() {
        assertEquals(12, VoucherPrinterPolicy.MAX_PREFIX_LENGTH)
        val short = VoucherPrinterPolicy.limitPrefixInput("ABC")
        assertEquals("ABC", short.value)
        assertFalse(short.truncated)
        val exact = VoucherPrinterPolicy.limitPrefixInput("ABCDEFGHIJKL")
        assertEquals("ABCDEFGHIJKL", exact.value)
        assertFalse(exact.truncated)
        val long = VoucherPrinterPolicy.limitPrefixInput("ABCDEFGHIJKLMNOP")
        assertEquals("ABCDEFGHIJKL", long.value)
        assertTrue(long.truncated)
        val empty = VoucherPrinterPolicy.limitPrefixInput("")
        assertEquals("", empty.value)
        assertFalse(empty.truncated)
    }

    @Test
    fun `saved background can be reselected only when ready and not active`() {
        assertTrue(
            VoucherPrinterPolicy.canReselectSavedBackground(
                savedBackgroundReady = true,
                designTheme = CardDesignTheme.CLASSIC_BLUE
            )
        )
        assertFalse(
            VoucherPrinterPolicy.canReselectSavedBackground(
                savedBackgroundReady = true,
                designTheme = CardDesignTheme.CUSTOM_IMAGE
            )
        )
        assertFalse(
            VoucherPrinterPolicy.canReselectSavedBackground(
                savedBackgroundReady = false,
                designTheme = CardDesignTheme.CLASSIC_BLUE
            )
        )
    }

    @Test
    fun `step titles are seven and sequential, preview badge is explicit`() {
        assertEquals(7, VoucherPrinterPolicy.STEP_TITLES.size)
        VoucherPrinterPolicy.STEP_TITLES.forEachIndexed { index, title ->
            assertTrue(title.startsWith("الخطوة ${index + 1}:"))
        }
        assertEquals(
            "معاينة فقط — لم تُنشأ بعد",
            VoucherPrinterPolicy.previewBadge(pushedToRouter = false)
        )
        assertFalse(
            VoucherPrinterPolicy.previewBadge(pushedToRouter = true)
                .contains("لم تُنشأ")
        )
    }
}
