package com.example

import com.example.domain.settings.SettingsCenterLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsCenterLogicTest {

    @Test
    fun `version and support links`() {
        assertEquals(
            "الإصدار v1.0.16 (رمز الإصدار 16)",
            SettingsCenterLogic.versionLabel("1.0.16", 16)
        )
        assertEquals("tel:773114243", SettingsCenterLogic.telLink())
        assertEquals("https://wa.me/967773114243", SettingsCenterLogic.whatsAppLink())
        assertEquals(
            "https://wa.me/967773114243",
            SettingsCenterLogic.whatsAppLink("773 114 243")
        )
    }

    @Test
    fun `parallel session warning escalates for weak routers`() {
        assertNull(SettingsCenterLogic.parallelSessionsWarning(1))
        assertNull(SettingsCenterLogic.parallelSessionsWarning(2))
        assertTrue(SettingsCenterLogic.parallelSessionsWarning(3)!!.contains("تنبيه"))
        assertTrue(SettingsCenterLogic.parallelSessionsWarning(8)!!.contains("تحذير"))
    }
}
