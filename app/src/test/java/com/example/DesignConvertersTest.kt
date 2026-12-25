package com.example

import com.example.data.Converters
import com.example.data.ElementStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DesignConvertersTest {
    private val converters = Converters()

    @Test
    fun `json round trip keeps commas and arabic in text`() {
        val style = ElementStyle(
            show = true, x = 1.5f, y = 2.5f, fontSize = 12f,
            color = "#112233", bold = false, italic = true,
            text = "الباقة, الذهبية, 2026",
        )
        assertEquals(style, converters.toElementStyle(converters.fromElementStyle(style)))
    }

    @Test
    fun `legacy csv rows still read`() {
        val legacy = "false,4.0,14.0,8.0,#000000,true,false,2KfZhNio2KfZgtip"
        val style = converters.toElementStyle(legacy)
        assertEquals("الباقة", style.text)
        assertEquals(14f, style.y, 0.001f)
    }

    @Test
    fun `non finite values sanitize instead of crashing save`() {
        val style = ElementStyle(
            show = true, x = Float.NaN, y = Float.POSITIVE_INFINITY,
            fontSize = Float.NaN, text = "x",
        )
        val restored = converters.toElementStyle(
            converters.fromElementStyle(style)
        )
        assertTrue(restored.x.isFinite())
        assertTrue(restored.y.isFinite())
        assertTrue(restored.fontSize.isFinite())
    }

    @Test
    fun `corrupt json surfaces visibly instead of silent default`() {
        val style = converters.toElementStyle("{not json")
        assertTrue(style.show)
        assertTrue(style.text.contains("تالفة"))
    }
}
