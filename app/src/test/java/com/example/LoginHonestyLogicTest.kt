package com.example

import com.example.ui.screens.sslForTypedPort
import com.example.ui.viewmodel.passwordToPersist
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure-logic tests for the login honesty fixes (H1): port/SSL sync and the
 * remember-password gate on what may reach Room.
 */
class LoginHonestyLogicTest {

    @Test
    fun `standard plain port turns SSL off`() {
        assertFalse(sslForTypedPort("8728", currentUseSsl = true))
        assertFalse(sslForTypedPort("8728", currentUseSsl = false))
    }

    @Test
    fun `standard api-ssl port turns SSL on`() {
        assertTrue(sslForTypedPort("8729", currentUseSsl = false))
        assertTrue(sslForTypedPort("8729", currentUseSsl = true))
    }

    @Test
    fun `custom port respects the explicit SSL switch`() {
        assertTrue(sslForTypedPort("18729", currentUseSsl = true))
        assertFalse(sslForTypedPort("18729", currentUseSsl = false))
        assertTrue(sslForTypedPort("443", currentUseSsl = true))
        assertFalse(sslForTypedPort("8080", currentUseSsl = false))
    }

    @Test
    fun `partial or blank port text does not flip SSL while typing`() {
        assertTrue(sslForTypedPort("872", currentUseSsl = true))
        assertFalse(sslForTypedPort("872", currentUseSsl = false))
        assertTrue(sslForTypedPort("", currentUseSsl = true))
        assertFalse(sslForTypedPort("", currentUseSsl = false))
    }

    @Test
    fun `remembered password is the value allowed into storage`() {
        assertEquals("secret", passwordToPersist(rememberPassword = true, password = "secret"))
    }

    @Test
    fun `unremembered password stores empty, clearing any saved one`() {
        assertEquals("", passwordToPersist(rememberPassword = false, password = "secret"))
        assertEquals("", passwordToPersist(rememberPassword = false, password = ""))
    }
}
