package com.example

import com.example.feature.print.CardPrintLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * P1 item 13: print geometry/text are in points and independent of printer
 * DPI; the editor grid (12x40) is fully supported; fixed-size cards paginate
 * instead of being clipped off the sheet.
 */
class CardPrintLayoutTest {

    private fun layout(
        columns: Int = 3,
        rows: Int = 17,
        autoFit: Boolean = true,
        cardWidthMm: Float = 65f,
        cardHeightMm: Float = 15f,
        pageMarginMm: Float = 5f,
        hSpacingMm: Float = 0f,
        vSpacingMm: Float = 0f,
        pageWidthPt: Float = CardPrintLayout.A4_WIDTH_PT,
        pageHeightPt: Float = CardPrintLayout.A4_HEIGHT_PT
    ) = CardPrintLayout.compute(
        columns, rows, autoFit, cardWidthMm, cardHeightMm,
        pageMarginMm, hSpacingMm, vSpacingMm, pageWidthPt, pageHeightPt
    )

    @Test
    fun `layout and text size are identical at 150 300 and 600 dpi`() {
        // A4 media: 8270 x 11690 mils, quarter-inch printer margins.
        fun atDpi(dpi: Int) = CardPrintLayout.computeForPrinter(
            columns = 3, rows = 17, autoFit = true,
            cardWidthMm = 65f, cardHeightMm = 15f, pageMarginMm = 5f,
            horizontalSpacingMm = 0f, verticalSpacingMm = 0f,
            mediaWidthMils = 8270, mediaHeightMils = 11690,
            marginLeftMils = 250, marginTopMils = 250,
            marginRightMils = 250, marginBottomMils = 250,
            horizontalDpi = dpi, verticalDpi = dpi
        )
        val at150 = atDpi(150)
        assertEquals(at150, atDpi(300))
        assertEquals(at150, atDpi(600))
        // Text size is the design point size verbatim at every DPI.
        assertEquals(11f, CardPrintLayout.printTextSizePt(11f), 0.001f)
        assertEquals(8f, CardPrintLayout.printTextSizePt(8f), 0.001f)
    }

    @Test
    fun `autoFit grid fills printable area inside margins`() {
        val l = layout()
        assertEquals(51, l.cardsPerPage)
        assertTrue(l.warnings.isEmpty())
        val marginPt = CardPrintLayout.mmToPt(5f)
        val first = l.cardRect(0)
        val last = l.cardRect(50)
        assertEquals(marginPt, first.left, 0.01f)
        assertEquals(marginPt, first.top, 0.01f)
        assertEquals(CardPrintLayout.A4_WIDTH_PT - marginPt, last.right, 0.01f)
        assertEquals(CardPrintLayout.A4_HEIGHT_PT - marginPt, last.bottom, 0.01f)
        // Design mm the element coordinates refer to = physical card mm.
        assertEquals(l.cardWidthPt / CardPrintLayout.PT_PER_MM, l.designCardWidthMm, 0.01f)
        assertEquals(2, l.pageCount(52))
        assertEquals(1, l.pageCount(51))
    }

    @Test
    fun `editor maximum grid 12x40 is supported not clamped to 10x30`() {
        val l = layout(columns = 12, rows = 40)
        assertEquals(12, l.columns)
        assertEquals(40, l.rows)
        assertEquals(480, l.cardsPerPage)
        // Supported, not clamped — but the ~16.7x7.1mm card is below the
        // readable warn size and must be flagged before printing (P-18).
        assertTrue(
            CardPrintLayout.LayoutWarning.CARD_TOO_SMALL in l.warnings
        )
        assertTrue(
            CardPrintLayout.LayoutWarning.GRID_CLAMPED !in l.warnings
        )
        val last = l.cardRect(479)
        assertTrue(last.right <= CardPrintLayout.A4_WIDTH_PT)
        assertTrue(last.bottom <= CardPrintLayout.A4_HEIGHT_PT)
    }

    @Test
    fun `grid beyond editor maximum is clamped with an explicit warning`() {
        val l = layout(columns = 20, rows = 60)
        assertEquals(CardPrintLayout.MAX_COLUMNS, l.columns)
        assertEquals(CardPrintLayout.MAX_ROWS, l.rows)
        assertTrue(CardPrintLayout.LayoutWarning.GRID_CLAMPED in l.warnings)
    }

    @Test
    fun `fixed size grid that does not fit paginates instead of clipping`() {
        // 65x15mm cards, 3x17 requested, but only 3 columns x 17 rows of
        // 15mm = 255mm + margins fits A4 height; use 20 rows to overflow.
        val l = layout(autoFit = false, rows = 20)
        assertTrue(CardPrintLayout.LayoutWarning.GRID_PAGINATED in l.warnings)
        assertTrue(l.rows < 20)
        // Every card slot is fully on the sheet...
        for (i in 0 until l.cardsPerPage) {
            val r = l.cardRect(i)
            assertTrue(r.left >= 0f && r.top >= 0f)
            assertTrue(r.right <= CardPrintLayout.A4_WIDTH_PT + 0.01f)
            assertTrue(r.bottom <= CardPrintLayout.A4_HEIGHT_PT + 0.01f)
        }
        // ...and the overflow cards land on later sheets, none are lost.
        assertEquals(2, l.pageCount(60))
        assertEquals(l.cardsPerPage * 2 >= 60, true)
    }

    @Test
    fun `single card larger than sheet is scaled to fit with warning`() {
        val l = layout(
            columns = 1, rows = 1, autoFit = false,
            cardWidthMm = 400f, cardHeightMm = 100f
        )
        assertTrue(CardPrintLayout.LayoutWarning.CARD_SCALED_TO_FIT in l.warnings)
        val r = l.cardRect(0)
        assertTrue(r.right <= CardPrintLayout.A4_WIDTH_PT + 0.01f)
        assertTrue(r.bottom <= CardPrintLayout.A4_HEIGHT_PT + 0.01f)
        // Aspect preserved and design coordinates still refer to 400mm.
        assertEquals(4f, r.width / r.height, 0.01f)
        assertEquals(400f, l.designCardWidthMm, 0.01f)
    }

    @Test
    fun `spacing and margins are honoured in points`() {
        val l = layout(
            columns = 2, rows = 2, pageMarginMm = 10f,
            hSpacingMm = 4f, vSpacingMm = 6f
        )
        val a = l.cardRect(0)
        val b = l.cardRect(1)
        val c = l.cardRect(2)
        assertEquals(CardPrintLayout.mmToPt(10f), a.left, 0.01f)
        assertEquals(CardPrintLayout.mmToPt(4f), b.left - a.right, 0.01f)
        assertEquals(CardPrintLayout.mmToPt(6f), c.top - a.bottom, 0.01f)
    }

    @Test
    fun `landscape page swaps printable area`() {
        val l = layout(
            pageWidthPt = CardPrintLayout.A4_HEIGHT_PT,
            pageHeightPt = CardPrintLayout.A4_WIDTH_PT
        )
        val last = l.cardRect(50)
        assertEquals(CardPrintLayout.A4_HEIGHT_PT - CardPrintLayout.mmToPt(5f), last.right, 0.01f)
        assertEquals(CardPrintLayout.A4_WIDTH_PT - CardPrintLayout.mmToPt(5f), last.bottom, 0.01f)
    }

    @Test
    fun `voucher sheet keeps aspect limit and stays on page`() {
        val l = CardPrintLayout.computeVoucherSheet(columns = 3, cardsPerPageLimit = 10)
        assertEquals(10, l.cardsPerPage)
        assertEquals(4, l.rows)
        assertEquals(1.5f, l.cardWidthPt / l.cardHeightPt, 0.001f)
        assertEquals(2, l.pageCount(11))
        for (i in 0 until l.cardsPerPage) {
            val r = l.cardRect(i)
            assertTrue(r.left >= 0f && r.top >= 0f)
            assertTrue(r.right <= CardPrintLayout.A4_WIDTH_PT)
            assertTrue(r.bottom <= CardPrintLayout.A4_HEIGHT_PT)
        }
        // Same sheet at any printer DPI: geometry has no DPI input at all.
        val again = CardPrintLayout.computeVoucherSheet(columns = 3, cardsPerPageLimit = 10)
        assertEquals(l, again)
    }

    @Test
    fun `price formatting is the single currency source`() {
        assertEquals("1000 ${CardPrintLayout.CURRENCY_LABEL}", CardPrintLayout.formatPrice(1000))
        assertEquals("—", CardPrintLayout.formatPrice(0))
    }
}
