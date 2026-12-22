package com.example

import com.example.ui.components.FieldLimits
import com.example.ui.components.capped
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FieldLimitsTest {
    @Test fun `capped truncates only beyond the limit`() {
        assertEquals("abc", "abc".capped(3))
        assertEquals("ab", "abc".capped(2))
        assertEquals("", "abc".capped(0))
        assertEquals("", "abc".capped(-5))
        assertEquals("", "".capped(FieldLimits.SEARCH))
    }

    @Test fun `limits stay above legitimate values`() {
        assertTrue(FieldLimits.HOST >= 253)
        assertTrue(FieldLimits.SECRET >= 256)
        assertTrue(FieldLimits.IMPORT_TEXT >= 100_000)
        assertTrue(FieldLimits.SEARCH >= 64)
    }
}
