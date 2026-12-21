package com.example

import com.example.core.routeros.RouterOsValues
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RouterOsValuesTest {
    @Test
    fun `yes parses true - regression for B29`() {
        assertEquals(true, RouterOsValues.parseBoolean("yes"))
        assertEquals(true, RouterOsValues.parseBoolean("true"))
        assertEquals(false, RouterOsValues.parseBoolean("no"))
        assertEquals(false, RouterOsValues.parseBoolean("false"))
        assertNull(RouterOsValues.parseBoolean(null))
        assertNull(RouterOsValues.parseBoolean(""))
        assertNull(RouterOsValues.parseBoolean("maybe"))
    }
}
