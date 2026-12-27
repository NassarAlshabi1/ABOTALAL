package com.example

import com.example.data.model.parseUmProfilePrice
import com.example.domain.cards.CardCreationOptions
import com.example.domain.cards.CardImport
import com.example.domain.distributor.DistributorLedger
import com.example.domain.operations.RouterHealthPolicy
import com.example.domain.tools.RouterToolsLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Boundary pairs (limit-1 / limit / limit+1) for the numeric edges the
 * 2026-12-27 audit found unguarded. Each test names the defect it pins.
 */
class BoundaryHardeningTest {

    @Test
    fun `xlsx exponent cell cannot allocate an unbounded plain string`() {
        // 12-char cell, 100M-char expansion: returned raw, never built.
        assertEquals("1E+100000000", CardImport.normalizeNumericCell("1E+100000000"))
        assertEquals("1E-100000", CardImport.normalizeNumericCell("1E-100000"))
        assertEquals("123", CardImport.normalizeNumericCell("123.0"))
        assertEquals("12300000", CardImport.normalizeNumericCell("1.23E+7"))
        assertEquals("0123", CardImport.normalizeNumericCell("0123"))
    }

    @Test
    fun `pages for cards never goes negative at Int MAX`() {
        assertEquals(178956971, CardCreationOptions.pagesForCards(Int.MAX_VALUE, 12))
        assertEquals(Int.MAX_VALUE, CardCreationOptions.pagesForCards(Int.MAX_VALUE, 1))
        assertEquals(0, CardCreationOptions.pagesForCards(0, 12))
        assertEquals(1, CardCreationOptions.pagesForCards(1, 12))
        assertEquals(1, CardCreationOptions.pagesForCards(12, 12))
        assertEquals(2, CardCreationOptions.pagesForCards(13, 12))
    }

    @Test
    fun `sequence bounds return null instead of overflowing`() {
        assertNull(CardCreationOptions.sequenceEnd(Long.MAX_VALUE, 2L))
        assertEquals(Long.MAX_VALUE, CardCreationOptions.sequenceEnd(Long.MAX_VALUE - 1L, 2L))
        assertEquals(Long.MAX_VALUE, CardCreationOptions.sequenceCount(1L, Long.MAX_VALUE))
        assertEquals(Long.MAX_VALUE - 1L, CardCreationOptions.sequenceCount(2L, Long.MAX_VALUE))
        assertNull(CardCreationOptions.sequenceEnd(0L, 5L))
        assertNull(CardCreationOptions.sequenceCount(5L, 4L))
    }

    @Test
    fun `um profile price rounds like the migration and saturates`() {
        assertEquals(11, parseUmProfilePrice("10.5"))
        assertEquals(10, parseUmProfilePrice("10.4"))
        assertEquals(0, parseUmProfilePrice("-5"))
        assertEquals(0, parseUmProfilePrice("NaN"))
        assertEquals(0, parseUmProfilePrice(""))
        assertEquals(0, parseUmProfilePrice(null))
        assertEquals(Int.MAX_VALUE, parseUmProfilePrice("1E20"))
    }

    @Test
    fun `routeros duration rejects zero huge and repeated units`() {
        assertTrue(RouterToolsLogic.isRouterOsDuration("4w2d"))
        assertTrue(RouterToolsLogic.isRouterOsDuration("1w2d3h4m5s"))
        assertTrue(RouterToolsLogic.isRouterOsDuration("30d"))
        assertFalse(RouterToolsLogic.isRouterOsDuration("0s"))
        assertFalse(RouterToolsLogic.isRouterOsDuration("0d"))
        assertFalse(RouterToolsLogic.isRouterOsDuration("999999999w"))
        assertFalse(RouterToolsLogic.isRouterOsDuration("1d1d"))
        assertFalse(RouterToolsLogic.isRouterOsDuration(""))
        assertFalse(RouterToolsLogic.isRouterOsDuration("1".repeat(10_000) + "d"))
        assertFalse(RouterToolsLogic.isRouterOsDuration("10x"))
    }

    @Test
    fun `formatMinor survives Long MIN`() {
        assertEquals("-92233720368547758.08", DistributorLedger.formatMinor(Long.MIN_VALUE))
        assertEquals("-0.01", DistributorLedger.formatMinor(-1L))
        assertEquals("-0.99", DistributorLedger.formatMinor(-99L))
        assertEquals("-1", DistributorLedger.formatMinor(-100L))
        assertEquals("0", DistributorLedger.formatMinor(0L))
        assertEquals("10.5", DistributorLedger.formatMinor(1050L))
    }

    @Test
    fun `paging guards zero and negative page size`() {
        assertEquals(1, RouterToolsLogic.pageCount(0, 0))
        assertEquals(5, RouterToolsLogic.pageCount(5, 0))
        assertEquals(5, RouterToolsLogic.pageCount(5, -1))
        assertEquals(listOf(3), RouterToolsLogic.pageSlice(listOf(1, 2, 3), Int.MAX_VALUE, 0))
        assertEquals(emptyList<Int>(), RouterToolsLogic.pageSlice(emptyList<Int>(), 0, 0))
    }

    @Test
    fun `percent does not overflow near Long MAX`() {
        assertEquals(100, RouterHealthPolicy.usedPercent(Long.MAX_VALUE, 0L))
        assertEquals(0, RouterHealthPolicy.usedPercent(Long.MAX_VALUE, Long.MAX_VALUE))
        assertEquals(100, RouterHealthPolicy.ratioPercent(Long.MAX_VALUE, Long.MAX_VALUE))
        assertEquals(49, RouterHealthPolicy.ratioPercent(Long.MAX_VALUE / 2L, Long.MAX_VALUE))
        assertNull(RouterHealthPolicy.usedPercent(0L, 0L))
        assertNull(RouterHealthPolicy.ratioPercent(1L, 0L))
    }
}
