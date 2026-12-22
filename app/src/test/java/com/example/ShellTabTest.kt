package com.example

import com.example.domain.operations.HomeNavigationPolicy
import com.example.domain.operations.NavigationDecision
import com.example.domain.operations.ShellTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShellTabTest {
    @Test fun `tab indices are stable and unique`() {
        assertEquals((0..9).toList(), ShellTab.entries.map { it.tab })
        assertEquals(ShellTab.entries.size, ShellTab.entries.map { it.name }.toSet().size)
    }
    @Test fun `restore by name falls back home`() {
        assertEquals(ShellTab.TOOLS, ShellTab.fromName("TOOLS"))
        assertEquals(ShellTab.HOME, ShellTab.fromName("NOPE"))
        assertEquals(ShellTab.HOME, ShellTab.fromName(null))
        assertNull(ShellTab.fromTab(99))
    }
    @Test fun `typed guard matches int guard`() {
        assertTrue(HomeNavigationPolicy.guard(ShellTab.HOME, true) is NavigationDecision.Allowed)
        assertTrue(HomeNavigationPolicy.guard(ShellTab.TOOLS, false) is NavigationDecision.Blocked)
    }
}
