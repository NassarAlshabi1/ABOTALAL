package com.example

import com.example.data.repository.isDisabledValue
import com.example.data.repository.mapHotspotRows
import com.example.data.repository.mapUserManagerRows
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RepositoryMappersTest {
    @Test fun `disabled values`() {
        assertTrue(isDisabledValue(" yes "))
        assertTrue(isDisabledValue("1"))
        assertFalse(isDisabledValue("no"))
        assertFalse(isDisabledValue(null))
    }

    @Test fun `user manager row mapping keeps actual profile`() {
        val users = mapUserManagerRows(
            listOf(mapOf("name" to "u1", "profile" to "p", "actual-profile" to "p2", "disabled" to "yes")),
        ) { _, _, _ -> false }
        assertEquals("u1", users[0].username)
        assertEquals("p2", users[0].profile)
        assertFalse(users[0].active)
    }

    @Test fun `hotspot row mapping`() {
        val users = mapHotspotRows(listOf(mapOf(".id" to "*1", "name" to "h", "bytes-in" to "5")))
        assertEquals("*1", users[0].id)
        assertEquals(5L, users[0].bytesIn)
    }
}
