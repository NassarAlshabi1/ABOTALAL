package com.example

import com.example.domain.cards.CardCreationOptions
import com.example.domain.cards.CardCreationOptions.BatchRegistration
import com.example.domain.cards.CardCreationOptions.CharSetKind
import com.example.domain.cards.CardCreationOptions.PasswordPattern
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression tests for the shared creation options of the Hotspot voucher
 * screen and the User Manager batch dialog: character sets/case, password
 * patterns (fixed is explicitly weak), exclusions, Arabic-digit sequence
 * ranges, pages<->cards sync, searchable options, point of sale, batch
 * registration comments, existing-batch merge, and table pagination.
 */
class CardCreationOptionsTest {

    @Test
    fun `character sets honour case and exclusions`() {
        assertEquals("0123456789", CardCreationOptions.pool(CharSetKind.DIGITS))
        assertTrue(CardCreationOptions.pool(CharSetKind.LOWER).all { it.isLowerCase() })
        assertTrue(CardCreationOptions.pool(CharSetKind.UPPER).all { it.isUpperCase() })
        assertEquals(
            "abcdefghijklmnopqrstuvwxyz0123456789",
            CardCreationOptions.pool(CharSetKind.LOWER_DIGITS)
        )
        assertEquals(
            62,
            CardCreationOptions.pool(CharSetKind.MIXED).length
        )
        // Excluded characters leave every pool, case-sensitively.
        assertEquals(
            "123456789",
            CardCreationOptions.pool(CharSetKind.DIGITS, setOf('0'))
        )
        assertFalse(
            'a' in CardCreationOptions.pool(CharSetKind.MIXED, setOf('a'))
        )
        assertTrue(
            'A' in CardCreationOptions.pool(CharSetKind.MIXED, setOf('a'))
        )
        // Readable pool keeps look-alikes out by construction.
        val readable = CardCreationOptions.pool(CharSetKind.READABLE_UPPER_DIGITS)
        assertTrue(readable.none { it in "0O1Il" })
    }

    @Test
    fun `fixed password is explicitly weak even with strong usernames`() {
        val assessment = CardCreationOptions.assess(
            CardCreationOptions.Spec(
                sequential = false,
                usernameCoreLength = 12,
                usernamePool = CardCreationOptions.pool(CharSetKind.MIXED),
                passwordPattern = PasswordPattern.FIXED,
            )
        )
        assertEquals(0.0, assessment.passwordBits, 0.0)
        assertTrue(assessment.totalBits >= 40.0)
        assertTrue(assessment.requiresConfirmation())
        val warning = assessment.warningAr()
        assertTrue(warning!!.contains("ثابتة"))
        assertTrue(warning.contains("ضعيفة صراحة"))
    }

    @Test
    fun `same empty random and sequential assessments`() {
        val pool = CardCreationOptions.pool(CharSetKind.READABLE_UPPER_DIGITS)
        val same = CardCreationOptions.assess(
            CardCreationOptions.Spec(false, 9, pool, PasswordPattern.SAME_AS_USERNAME)
        )
        assertEquals(45.0, same.totalBits, 0.001)
        assertFalse(same.requiresConfirmation())
        assertNull(same.warningAr())

        val empty = CardCreationOptions.assess(
            CardCreationOptions.Spec(false, 12, pool, PasswordPattern.EMPTY)
        )
        assertTrue(empty.requiresConfirmation())
        assertTrue(empty.warningAr()!!.contains("فارغة"))

        val sequentialSame = CardCreationOptions.assess(
            CardCreationOptions.Spec(true, 0, pool, PasswordPattern.SAME_AS_USERNAME)
        )
        assertEquals(0.0, sequentialSame.totalBits, 0.0)
        assertTrue(sequentialSame.requiresConfirmation())

        // Random password: length and charset drive its own bits; the
        // password floor catches a short one under a long username.
        val shortRandom = CardCreationOptions.assess(
            CardCreationOptions.Spec(
                sequential = false,
                usernameCoreLength = 12,
                usernamePool = pool,
                passwordPattern = PasswordPattern.RANDOM,
                passwordLength = 4,
                passwordPool = CardCreationOptions.pool(CharSetKind.DIGITS),
            )
        )
        assertEquals(13.288, shortRandom.passwordBits, 0.001)
        assertFalse(shortRandom.requiresConfirmation())
        assertTrue(shortRandom.requiresConfirmation(passwordFloorBits = 40.0))
        assertTrue(
            shortRandom.warningAr(passwordFloorBits = 40.0)!!.contains("وحدها ضعيفة")
        )
    }

    @Test
    fun `fixed password validation`() {
        assertTrue(CardCreationOptions.validateFixedPassword("") != null)
        assertTrue(CardCreationOptions.validateFixedPassword("has space") != null)
        assertTrue(
            CardCreationOptions.validateFixedPassword("x".repeat(65)) != null
        )
        assertNull(CardCreationOptions.validateFixedPassword("4829"))
    }

    @Test
    fun `arabic digits normalise and sequence ranges count inclusively`() {
        assertEquals("1234567890", CardCreationOptions.normalizeDigits("١٢٣٤٥٦٧٨٩٠"))
        assertEquals("123", CardCreationOptions.normalizeDigits("۱۲۳"))
        assertEquals(650, CardCreationOptions.parseNonNegativeInt(" ٦٥٠ "))
        assertEquals(51, CardCreationOptions.parseNonNegativeInt("51"))
        assertNull(CardCreationOptions.parseNonNegativeInt(""))
        assertNull(CardCreationOptions.parseNonNegativeInt("١٢a"))
        assertNull(CardCreationOptions.parseNonNegativeInt("-5"))

        assertEquals(1099L, CardCreationOptions.sequenceEnd(1001L, 99L))
        assertNull(CardCreationOptions.sequenceEnd(0L, 10L))
        assertNull(CardCreationOptions.sequenceEnd(10L, 0L))
        assertEquals(99L, CardCreationOptions.sequenceCount(1001L, 1099L))
        assertEquals(1L, CardCreationOptions.sequenceCount(7L, 7L))
        assertNull(CardCreationOptions.sequenceCount(1099L, 1001L))
        assertNull(CardCreationOptions.sequenceCount(0L, 10L))
    }

    @Test
    fun `pages and cards sync in both directions`() {
        assertEquals(0, CardCreationOptions.pagesForCards(0, 12))
        assertEquals(1, CardCreationOptions.pagesForCards(12, 12))
        assertEquals(2, CardCreationOptions.pagesForCards(13, 12))
        assertEquals(5, CardCreationOptions.pagesForCards(51, 12))
        assertEquals(0, CardCreationOptions.cardsForPages(0, 12))
        assertEquals(60, CardCreationOptions.cardsForPages(5, 12))
        // Round trip: whole pages -> cards -> same page count.
        val cards = CardCreationOptions.cardsForPages(7, 51)
        assertEquals(7, CardCreationOptions.pagesForCards(cards, 51))
    }

    @Test
    fun `option search ignores case digits and arabic variants`() {
        val options = listOf("باقة 1000", "باقه ذهبية", "Gold 2000", "مكتبة النور")
        assertEquals(options, CardCreationOptions.filterByQuery(options, ""))
        assertEquals(
            listOf("باقة 1000"),
            CardCreationOptions.filterByQuery(options, "١٠٠٠")
        )
        assertEquals(
            listOf("باقة 1000", "باقه ذهبية"),
            CardCreationOptions.filterByQuery(options, "باقة")
        )
        assertEquals(
            listOf("Gold 2000"),
            CardCreationOptions.filterByQuery(options, "gold")
        )
        assertEquals(
            listOf("مكتبة النور"),
            CardCreationOptions.filterByQuery(options, "مكتبه")
        )
        assertTrue(CardCreationOptions.filterByQuery(options, "غير موجود").isEmpty())
    }

    @Test
    fun `point of sale shows on the card only when asked`() {
        assertNull(
            CardCreationOptions.posDisplayName("متجر النور", showOnCard = false)
        )
        assertNull(
            CardCreationOptions.posDisplayName(
                CardCreationOptions.NO_POS_LABEL, showOnCard = true
            )
        )
        assertEquals(
            "متجر النور",
            CardCreationOptions.posDisplayName(" متجر النور ", showOnCard = true)
        )
        assertEquals(
            "باقة شهرية",
            CardCreationOptions.profileDetailsText("باقة شهرية", "متجر النور", false)
        )
        assertEquals(
            "باقة شهرية | نقطة البيع: متجر النور",
            CardCreationOptions.profileDetailsText("باقة شهرية", "متجر النور", true)
        )
    }

    @Test
    fun `pos options encode decode and dedupe`() {
        val options = listOf("متجر النور", CardCreationOptions.NO_POS_LABEL, "كشك السوق")
        val stored = CardCreationOptions.encodePosOptions(options)
        assertEquals(
            listOf("متجر النور", "كشك السوق"),
            CardCreationOptions.decodePosOptions(stored)
        )
        assertEquals(emptyList<String>(), CardCreationOptions.decodePosOptions(null))
        assertEquals(
            listOf("متجر النور"),
            CardCreationOptions.withPosOption(listOf("متجر النور"), " متجر النور ")
        )
        assertEquals(
            listOf("متجر النور", "كشك السوق"),
            CardCreationOptions.withPosOption(listOf("متجر النور"), "كشك السوق")
        )
        assertEquals(
            listOf("متجر النور"),
            CardCreationOptions.withPosOption(
                listOf("متجر النور"), CardCreationOptions.NO_POS_LABEL
            )
        )
    }

    @Test
    fun `batch comment round trips registration pos and note`() {
        val comment = CardCreationOptions.batchComment(
            registration = BatchRegistration.EXISTING,
            existingBatchRef = "BATCH-42",
            posName = "متجر النور",
            showPosOnCard = true,
            note = "دفعة | تجريبية\nثانية",
        )
        val parsed = CardCreationOptions.parseBatchComment(comment)
        assertEquals("BATCH-42", parsed.existingBatchRef)
        assertEquals("متجر النور", parsed.posName)
        assertTrue(parsed.showPosOnCard)
        assertEquals("دفعة تجريبية ثانية", parsed.note)

        val hidden = CardCreationOptions.parseBatchComment(
            CardCreationOptions.batchComment(
                registration = BatchRegistration.NEW,
                posName = "كشك السوق",
                showPosOnCard = false,
            )
        )
        assertNull(hidden.existingBatchRef)
        assertEquals("كشك السوق", hidden.posName)
        assertFalse(hidden.showPosOnCard)
        assertNull(hidden.note)

        // No POS and no note: only the registration segment remains.
        assertEquals(
            "تسجيل: دفعة جديدة",
            CardCreationOptions.batchComment(BatchRegistration.NEW)
        )
        // Long notes are capped, never breaking the comment apart.
        val longNote = CardCreationOptions.sanitizeNote("ن".repeat(500))
        assertEquals(CardCreationOptions.MAX_NOTE_LENGTH, longNote.length)
    }

    @Test
    fun `existing batch merge never duplicates a card`() {
        val existing = listOf("a" to 1, "b" to 2, "c" to 3)
        val created = listOf("b" to 20, "d" to 4)
        val merged = CardCreationOptions.mergeByKey(existing, created) { it.first }
        assertEquals(
            listOf("a" to 1, "b" to 20, "c" to 3, "d" to 4),
            merged
        )
        assertEquals(
            existing,
            CardCreationOptions.mergeByKey(existing, emptyList()) { it.first }
        )
    }

    @Test
    fun `pagination clamps and slices`() {
        val items = (1..23).toList()
        val first = CardCreationOptions.paginate(items.size, page = 1, pageSize = 5)
        assertEquals(5, first.pageCount)
        assertEquals(listOf(1, 2, 3, 4, 5), CardCreationOptions.pageSlice(items, 1, 5))
        assertEquals(listOf(21, 22, 23), CardCreationOptions.pageSlice(items, 5, 5))
        // Out-of-range pages clamp instead of showing an empty table.
        assertEquals(5, CardCreationOptions.paginate(items.size, 99, 5).page)
        assertEquals(1, CardCreationOptions.paginate(items.size, 0, 5).page)
        assertEquals(1, CardCreationOptions.paginate(0, 3, 5).pageCount)
        assertTrue(CardCreationOptions.pageSlice(emptyList<Int>(), 2, 5).isEmpty())
    }
}
