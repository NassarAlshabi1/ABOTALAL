package com.example

import com.example.core.routeros.RouterOsInputValidation
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class RouterOsInputValidationTest {
    @Test
    fun `search operators are rejected, literal text passes`() {
        assertNull(RouterOsInputValidation.searchQueryError("card123"))
        assertNotNull(RouterOsInputValidation.searchQueryError("?name~x"))
        assertNotNull(RouterOsInputValidation.searchQueryError("a|b"))
        assertNotNull(RouterOsInputValidation.searchQueryError(""))
    }

    @Test
    fun `ping target and count are bounded`() {
        assertNull(RouterOsInputValidation.pingTargetError("8.8.8.8", 4))
        assertNull(RouterOsInputValidation.pingTargetError("router.local", 4))
        assertNotNull(RouterOsInputValidation.pingTargetError("8.8.8.8;reboot", 4))
        assertNotNull(RouterOsInputValidation.pingTargetError("8.8.8.8", 1000))
    }

    @Test
    fun `html directory cannot traverse`() {
        assertNull(RouterOsInputValidation.htmlDirectoryError("hotspot"))
        assertNotNull(RouterOsInputValidation.htmlDirectoryError("../etc"))
        assertNotNull(RouterOsInputValidation.htmlDirectoryError("/abs"))
        assertNotNull(RouterOsInputValidation.htmlDirectoryError("a b"))
    }
}
