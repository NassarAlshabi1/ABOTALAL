package com.example

import com.example.ui.components.designsystem.PrimaryButtonState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PrimaryButtonStateTest {
    @Test fun `loading disables even when enabled`() {
        assertFalse(PrimaryButtonState.isEnabled(enabled = true, loading = true))
        assertTrue(PrimaryButtonState.isEnabled(enabled = true, loading = false))
        assertFalse(PrimaryButtonState.isEnabled(enabled = false, loading = false))
    }

    @Test fun `reason shows only when disabled and not loading`() {
        assertEquals("اتصل أولاً", PrimaryButtonState.visibleReason(false, false, "اتصل أولاً"))
        assertNull(PrimaryButtonState.visibleReason(false, true, "اتصل أولاً"))
        assertNull(PrimaryButtonState.visibleReason(true, false, "اتصل أولاً"))
        assertNull(PrimaryButtonState.visibleReason(false, false, "  "))
        assertNull(PrimaryButtonState.visibleReason(false, false, null))
    }
}
