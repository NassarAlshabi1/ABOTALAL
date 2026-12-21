package com.example

import com.example.domain.cards.HotspotProfilePolicy
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HotspotProfilePolicyTest {

    @Test
    fun `valid profile shapes pass`() {
        assertNull(HotspotProfilePolicy.validate("p1", "1", "1M/1M", "2m"))
        assertNull(
            HotspotProfilePolicy.validate("p2", "4", "unlimited", "1h30m")
        )
        assertNull(HotspotProfilePolicy.validate("p3", "2", "512k/2M", "none"))
        assertNull(HotspotProfilePolicy.validate("p4", "2", "", ""))
    }

    @Test
    fun `invalid profile shapes are explained`() {
        assertNotNull(HotspotProfilePolicy.validate("", "1", "1M/1M", "2m"))
        assertNotNull(
            HotspotProfilePolicy.validate("bad name", "1", "1M/1M", "2m")
        )
        assertNotNull(HotspotProfilePolicy.validate("p1", "0", "1M/1M", "2m"))
        assertNotNull(HotspotProfilePolicy.validate("p1", "x", "1M/1M", "2m"))
        assertNotNull(HotspotProfilePolicy.validate("p1", "1", "fast", "2m"))
        assertNotNull(HotspotProfilePolicy.validate("p1", "1", "1M/1M", "soon"))
    }

    @Test
    fun `delete and edit warnings name linked count`() {
        val delete = HotspotProfilePolicy.deleteWarningAr("p1", 7)
        assertTrue(delete, delete.contains("7"))
        assertTrue(delete.contains("p1"))
        val default = HotspotProfilePolicy.deleteWarningAr("default", 3)
        assertTrue(default, default.contains("افتراضية"))
        val rename = HotspotProfilePolicy.editWarningAr("p1", "p2", 5)
        assertTrue(rename!!, rename.contains("5"))
        assertNull(HotspotProfilePolicy.editWarningAr("p1", "p2", 0))
    }
}
