package com.example

import com.example.domain.cards.CredentialStrength
import com.example.ui.screens.generateRandomFromPool
import com.example.ui.screens.parseImportedBatchUsers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Import parsing (empty password, never silent user=password) and the
 * 4-digit password generator shape.
 */
class UserManagerBatchImportTest {

    @Test
    fun `explicit blank password imports as empty not username`() {
        val parsed = parseImportedBatchUsers(
            """
            TK1001,4829
            TK1002,
            TK1003,بدون كلمة مرور
            TK1004
            """.trimIndent()
        )
        assertEquals(
            listOf(
                "TK1001" to "4829",
                "TK1002" to "",
                "TK1003" to "",
                // Bare username is an EMPTY password (confirmed in the UI
                // via parseImportedBatchUsersDetailed), never silently
                // user=password.
                "TK1004" to ""
            ),
            parsed
        )
    }

    @Test
    fun `import skips header comments blanks and duplicates`() {
        val parsed = parseImportedBatchUsers(
            "\uFEFFusername,password\n# comment\n\nA1,1111\nA1,2222\nA2;3333"
        )
        assertEquals(listOf("A1" to "1111", "A2" to "3333"), parsed)
    }

    @Test
    fun `four digit generator keeps shape and leading zeros possible`() {
        val pool = CredentialStrength.umPasswordPool(
            CredentialStrength.UM_CARD_TYPE_FOUR_DIGIT
        )
        repeat(200) {
            val pin = generateRandomFromPool(pool, CredentialStrength.FOUR_DIGIT_PASSWORD_LENGTH)
            assertEquals(4, pin.length)
            assertTrue(pin.all { it.isDigit() })
        }
        // A pool of only '0' proves leading zeros are never trimmed.
        assertEquals("0000", generateRandomFromPool("0", 4))
    }
}
