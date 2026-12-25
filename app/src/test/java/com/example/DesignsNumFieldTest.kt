package com.example

import com.example.ui.screens.designs.numFieldNotice
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DesignsNumFieldTest {

    @Test
    fun `partial and exact values have no notice`() {
        assertNull(numFieldNotice("", 12f, 1f, 12f, 0))
        assertNull(numFieldNotice("-", 0f, -10f, 10f, 1))
        assertNull(numFieldNotice("1.", 1f, 0f, 10f, 1))
        assertNull(numFieldNotice("12", 12f, 1f, 12f, 0))
        assertNull(numFieldNotice("1.20", 1.2f, 0f, 10f, 1))
    }

    @Test
    fun `clamp invalid and precision are named`() {
        val clamp = numFieldNotice("999", 12f, 1f, 12f, 0)
        assertNotNull(clamp)
        assertTrue(clamp!!.contains("12"))
        assertNotNull(numFieldNotice("1.2.3", 1f, 0f, 10f, 1))
        assertNotNull(numFieldNotice("--1", 1f, 0f, 10f, 1))
        val precision = numFieldNotice("1.234", 1.234f, 0f, 10f, 1)
        assertNotNull(precision)
        assertTrue(precision!!.contains("1.2"))
        val integer = numFieldNotice("3.9", 3f, 1f, 40f, 0)
        assertNotNull(integer)
        assertTrue(integer!!.contains("3"))
    }
}
