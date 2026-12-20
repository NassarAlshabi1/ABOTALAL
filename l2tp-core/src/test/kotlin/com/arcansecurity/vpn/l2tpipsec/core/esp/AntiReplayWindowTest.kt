package com.arcansecurity.vpn.l2tpipsec.core.esp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** RFC 4303 section 3.3.3 and appendix A: the sliding anti-replay window. */
class AntiReplayWindowTest {

    @Test
    fun firstPacketMustUseSequenceOneOrMore() {
        val window = AntiReplayWindow()
        assertFalse(window.accept(0))
        assertTrue(window.isReplay(0))
        assertTrue(window.accept(1))
        assertEquals(1L, window.highest)
    }

    @Test
    fun duplicateSequenceIsRejected() {
        val window = AntiReplayWindow()
        assertTrue(window.accept(10))
        assertFalse(window.accept(10))
        assertTrue(window.isReplay(10))
        assertTrue(window.accept(11))
        assertFalse(window.accept(10))
    }

    @Test
    fun outOfOrderInsideWindowIsAcceptedOnce() {
        val window = AntiReplayWindow(size = 64)
        assertTrue(window.accept(100))
        assertTrue(window.accept(98))
        assertTrue(window.accept(99))
        assertFalse(window.accept(98))
        assertFalse(window.accept(99))
        assertFalse(window.isReplay(97))
        assertTrue(window.accept(97))
    }

    @Test
    fun sequenceLeftOfWindowIsRejected() {
        val window = AntiReplayWindow(size = 64)
        assertTrue(window.accept(100))
        // 100 - 64 = 36 is exactly at the left edge: unverifiably old, must be dropped.
        assertFalse(window.accept(36))
        assertTrue(window.isReplay(36))
        assertTrue(window.accept(37))
    }

    @Test
    fun largeJumpClearsWindow() {
        val window = AntiReplayWindow(size = 64)
        assertTrue(window.accept(5))
        assertTrue(window.accept(1000))
        assertEquals(1000L, window.highest)
        assertFalse(window.accept(5))
        assertTrue(window.accept(999))
        assertFalse(window.accept(999))
    }

    @Test
    fun windowWiderThanOneWordShiftsAcrossWords() {
        val window = AntiReplayWindow(size = 128)
        assertTrue(window.accept(200))
        assertTrue(window.accept(200 - 127))
        assertFalse(window.accept(200 - 127))
        assertFalse(window.accept(200 - 128))
        // Advancing by 65 crosses a word boundary; the recorded bits must follow.
        assertTrue(window.accept(265))
        assertFalse(window.accept(200))
        assertTrue(window.accept(264))
    }

    @Test
    fun smallWindowEdge() {
        val window = AntiReplayWindow(size = 8)
        assertTrue(window.accept(8))
        assertTrue(window.accept(1))
        assertFalse(window.accept(1))
        assertTrue(window.accept(16))
        assertFalse(window.accept(8))
        assertTrue(window.accept(9))
    }

    @Test
    fun maxSequenceNumber() {
        val window = AntiReplayWindow()
        assertTrue(window.accept(AntiReplayWindow.MAX_SEQ))
        assertFalse(window.accept(AntiReplayWindow.MAX_SEQ))
        // Above the 32-bit space is never legal, and must not wrap into acceptance.
        assertFalse(window.accept(AntiReplayWindow.MAX_SEQ + 1))
        assertTrue(window.isReplay(AntiReplayWindow.MAX_SEQ + 1))
        assertFalse(window.accept(-1))
    }

    @Test
    fun isReplayDoesNotRecord() {
        val window = AntiReplayWindow()
        assertFalse(window.isReplay(42))
        assertEquals(0L, window.highest)
        assertTrue(window.accept(42))
    }

    @Test
    fun invalidWindowSizesAreRejected() {
        assertThrows(IllegalArgumentException::class.java) { AntiReplayWindow(size = 0) }
        assertThrows(IllegalArgumentException::class.java) {
            AntiReplayWindow(size = AntiReplayWindow.MAX_SIZE + 1)
        }
    }
}
