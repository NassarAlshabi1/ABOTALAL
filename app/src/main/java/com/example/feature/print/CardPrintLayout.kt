package com.example.feature.print

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.min
import com.example.domain.cards.VoucherPrintPolicy

/**
 * Single source of truth for card-sheet geometry, shared by the system-print
 * renderer, the PDF exporter and every on-screen preview.
 *
 * Units contract (the P1 DPI fix):
 * - All geometry is in PostScript points (1 pt = 1/72 inch), which is the
 *   unit of an Android print/PDF [android.graphics.Canvas] regardless of the
 *   printer resolution. A 300 dpi and a 600 dpi printer therefore receive
 *   byte-identical page geometry; resolution only affects how finely the
 *   printer rasterises it.
 * - Font sizes in a card design are points at physical size and are used
 *   verbatim ([printTextSizePt]). They are NEVER scaled by dpi/160 or by the
 *   device font scale — that was the bug that inflated voucher text by
 *   x1.875 at 300 dpi and x3.75 at 600 dpi until it was clipped.
 * - Design coordinates (element x/y, card size, margins, spacing) are
 *   millimetres from the card's top-left corner, converted once via
 *   [PT_PER_MM].
 *
 * This file is deliberately Android-free so the layout maths is unit
 * testable on the JVM (see CardPrintLayoutTest).
 */
object CardPrintLayout {

    /** Points per millimetre: 72 pt/inch over 25.4 mm/inch. */
    const val PT_PER_MM: Float = 72f / 25.4f

    /** A4 in points, as used for generated PDF pages (595 x 842). */
    const val A4_WIDTH_PT: Float = 595f
    const val A4_HEIGHT_PT: Float = 842f

    /**
     * Grid limits the design editor offers (DesignsScreen sliders: columns
     * 1..12, rows 1..40). The renderer supports the full editor range; the
     * old silent clamp to 10x30 changed the printed card size versus the
     * preview. Requests beyond this are clamped AND reported via
     * [LayoutWarning.GRID_CLAMPED] instead of silently.
     */
    const val MAX_COLUMNS: Int = 12
    const val MAX_ROWS: Int = 40

    /** The one currency label printed on cards, in every renderer. */
    const val CURRENCY_LABEL: String = "د.ع"

    /** Price text exactly as printed/previewed; "—" when there is no price. */
    fun formatPrice(pricePerCard: Int): String =
        if (pricePerCard > 0) "$pricePerCard $CURRENCY_LABEL" else "—"

    /**
     * Print text size in points for a design font size. Identity (within
     * sanity bounds) by design: no DPI, no display density, no font scale.
     */
    fun printTextSizePt(designFontSizePt: Float): Float =
        designFontSizePt.coerceIn(1f, 72f)

    fun mmToPt(mm: Float): Float = mm * PT_PER_MM

    /** Page/content size in points from Android print mils (1/1000 inch). */
    fun milsToPt(mils: Int): Float = mils * 72f / 1000f

    enum class LayoutWarning {
        /** Requested grid exceeded [MAX_COLUMNS]x[MAX_ROWS] and was clamped. */
        GRID_CLAMPED,

        /**
         * Fixed-size cards (autoFit off) do not all fit on one sheet at the
         * requested grid; the sheet holds fewer cards and the batch paginates
         * onto more sheets. No card is dropped or clipped.
         */
        GRID_PAGINATED,

        /** A single fixed-size card is larger than the printable area and was
         *  scaled down proportionally so it is never clipped. */
        CARD_SCALED_TO_FIT,

        /** Page margin left no printable area and was reduced. */
        MARGIN_REDUCED,

        /** Card spacing left no room for the cards and was reduced. */
        SPACING_REDUCED,

        /**
         * The resolved card is below the readable warn size
         * ([VoucherPrintPolicy.WARN_CARD_WIDTH_MM] x
         * [VoucherPrintPolicy.WARN_CARD_HEIGHT_MM]): extreme grids such
         * as 1x40 or 12x40 otherwise produced millimetre-scale cards
         * with no warning at all (audit P-18). The layout is still
         * honoured; callers must surface the warning before printing,
         * and the voucher path refuses cards below the hard minimum.
         */
        CARD_TOO_SMALL
    }

    data class RectPt(
        val left: Float,
        val top: Float,
        val right: Float,
        val bottom: Float
    ) {
        val width: Float get() = right - left
        val height: Float get() = bottom - top
    }

    /**
     * Resolved sheet layout in points. [cardRect] is the only placement
     * function renderers may use, so preview and print place every card at
     * identical coordinates.
     */
    data class Layout(
        val pageWidthPt: Float,
        val pageHeightPt: Float,
        val requestedColumns: Int,
        val requestedRows: Int,
        /** Grid actually drawn on one sheet (may paginate, never clips). */
        val columns: Int,
        val rows: Int,
        /** Cards sliced onto one sheet (<= columns*rows). */
        val cardsPerPage: Int,
        val cardWidthPt: Float,
        val cardHeightPt: Float,
        /**
         * Card size in design millimetres that element coordinates refer to.
         * Equals the physical card size except when a fixed card was scaled
         * to fit, in which case element positions scale with the card.
         */
        val designCardWidthMm: Float,
        val designCardHeightMm: Float,
        val originXPt: Float,
        val originYPt: Float,
        val stepXPt: Float,
        val stepYPt: Float,
        val warnings: List<LayoutWarning> = emptyList()
    ) {
        fun pageCount(cardCount: Int): Int =
            if (cardCount <= 0) 1 else ceil(cardCount.toDouble() / cardsPerPage).toInt()

        /** Rect of the [indexOnPage]-th card slot on a sheet, in points. */
        fun cardRect(indexOnPage: Int): RectPt {
            val col = indexOnPage % columns
            val row = indexOnPage / columns
            val left = originXPt + col * stepXPt
            val top = originYPt + row * stepYPt
            return RectPt(left, top, left + cardWidthPt, top + cardHeightPt)
        }
    }

    /**
     * Resolve a design grid onto a page of [pageWidthPt] x [pageHeightPt]
     * points (the printable content area for system print, the full A4 page
     * for generated PDFs and previews).
     *
     * autoFit: cards stretch to fill the printable area at the requested
     * grid. Fixed size: cards keep their millimetre size; if the requested
     * grid does not fit, fewer cards go on each sheet and the rest paginate
     * ([LayoutWarning.GRID_PAGINATED]) — cards are never drawn off-page.
     */
    fun compute(
        columns: Int,
        rows: Int,
        autoFit: Boolean,
        cardWidthMm: Float,
        cardHeightMm: Float,
        pageMarginMm: Float,
        horizontalSpacingMm: Float,
        verticalSpacingMm: Float,
        pageWidthPt: Float = A4_WIDTH_PT,
        pageHeightPt: Float = A4_HEIGHT_PT,
        footerPt: Float = 0f
    ): Layout {
        val warnings = mutableListOf<LayoutWarning>()
        val reqCols = columns.coerceAtLeast(1)
        val reqRows = rows.coerceAtLeast(1)
        var cols = reqCols.coerceAtMost(MAX_COLUMNS)
        var rowsEff = reqRows.coerceAtMost(MAX_ROWS)
        if (cols != reqCols || rowsEff != reqRows) warnings += LayoutWarning.GRID_CLAMPED

        val pageW = pageWidthPt.coerceAtLeast(1f)
        val pageH = pageHeightPt.coerceAtLeast(1f)
        var marginPt = mmToPt(pageMarginMm.coerceAtLeast(0f))
        val maxMargin = min(pageW, pageH - footerPt.coerceAtLeast(0f)) / 2f - 0.5f
        if (marginPt > maxMargin) {
            marginPt = maxMargin.coerceAtLeast(0f)
            warnings += LayoutWarning.MARGIN_REDUCED
        }
        val printableW = pageW - marginPt * 2f
        val printableH = pageH - marginPt * 2f - footerPt.coerceAtLeast(0f)

        var hSpacingPt = mmToPt(horizontalSpacingMm.coerceAtLeast(0f))
        var vSpacingPt = mmToPt(verticalSpacingMm.coerceAtLeast(0f))

        val cardW: Float
        val cardH: Float
        val designCardWidthMm: Float
        val designCardHeightMm: Float

        if (autoFit) {
            // Spacing may not eat the whole sheet: keep at least 1pt per card.
            if (cols > 1 && hSpacingPt * (cols - 1) > printableW - cols) {
                hSpacingPt = ((printableW - cols) / (cols - 1)).coerceAtLeast(0f)
                warnings += LayoutWarning.SPACING_REDUCED
            }
            if (rowsEff > 1 && vSpacingPt * (rowsEff - 1) > printableH - rowsEff) {
                vSpacingPt = ((printableH - rowsEff) / (rowsEff - 1)).coerceAtLeast(0f)
                warnings += LayoutWarning.SPACING_REDUCED
            }
            cardW = (printableW - hSpacingPt * (cols - 1)) / cols
            cardH = (printableH - vSpacingPt * (rowsEff - 1)) / rowsEff
            designCardWidthMm = cardW / PT_PER_MM
            designCardHeightMm = cardH / PT_PER_MM
        } else {
            designCardWidthMm = cardWidthMm.coerceAtLeast(1f)
            designCardHeightMm = cardHeightMm.coerceAtLeast(1f)
            val fixedW = mmToPt(designCardWidthMm)
            val fixedH = mmToPt(designCardHeightMm)
            val fitCols = floor((printableW + hSpacingPt) / (fixedW + hSpacingPt)).toInt()
            val fitRows = floor((printableH + vSpacingPt) / (fixedH + vSpacingPt)).toInt()
            if (fitCols < 1 || fitRows < 1) {
                // One card bigger than the sheet: scale it down to fit rather
                // than clipping its right/bottom edge off the page.
                val scale = min(printableW / fixedW, printableH / fixedH)
                cardW = fixedW * scale
                cardH = fixedH * scale
                cols = 1
                rowsEff = 1
                warnings += LayoutWarning.CARD_SCALED_TO_FIT
            } else {
                cardW = fixedW
                cardH = fixedH
                if (fitCols < cols || fitRows < rowsEff) {
                    cols = min(cols, fitCols)
                    rowsEff = min(rowsEff, fitRows)
                    warnings += LayoutWarning.GRID_PAGINATED
                }
            }
        }

        if (VoucherPrintPolicy.cardBelowWarnSize(cardW / PT_PER_MM, cardH / PT_PER_MM)) {
            warnings += LayoutWarning.CARD_TOO_SMALL
        }

        return Layout(
            pageWidthPt = pageW,
            pageHeightPt = pageH,
            requestedColumns = reqCols,
            requestedRows = reqRows,
            columns = cols,
            rows = rowsEff,
            cardsPerPage = cols * rowsEff,
            cardWidthPt = cardW,
            cardHeightPt = cardH,
            designCardWidthMm = designCardWidthMm,
            designCardHeightMm = designCardHeightMm,
            originXPt = marginPt,
            originYPt = marginPt,
            stepXPt = cardW + hSpacingPt,
            stepYPt = cardH + vSpacingPt,
            warnings = warnings
        )
    }

    /**
     * Layout for a physical printer. [horizontalDpi]/[verticalDpi] are
     * accepted only to make the contract explicit and testable: they do not
     * influence geometry or text size in any way, because the print canvas
     * is measured in points. The printable area is the media size minus the
     * printer's minimum margins.
     */
    fun computeForPrinter(
        columns: Int,
        rows: Int,
        autoFit: Boolean,
        cardWidthMm: Float,
        cardHeightMm: Float,
        pageMarginMm: Float,
        horizontalSpacingMm: Float,
        verticalSpacingMm: Float,
        mediaWidthMils: Int,
        mediaHeightMils: Int,
        marginLeftMils: Int = 0,
        marginTopMils: Int = 0,
        marginRightMils: Int = 0,
        marginBottomMils: Int = 0,
        footerPt: Float = 0f,
        @Suppress("UNUSED_PARAMETER") horizontalDpi: Int = 300,
        @Suppress("UNUSED_PARAMETER") verticalDpi: Int = 300
    ): Layout = compute(
        columns = columns,
        rows = rows,
        autoFit = autoFit,
        cardWidthMm = cardWidthMm,
        cardHeightMm = cardHeightMm,
        pageMarginMm = pageMarginMm,
        horizontalSpacingMm = horizontalSpacingMm,
        verticalSpacingMm = verticalSpacingMm,
        pageWidthPt = milsToPt(mediaWidthMils - marginLeftMils - marginRightMils),
        pageHeightPt = milsToPt(mediaHeightMils - marginTopMils - marginBottomMils),
        footerPt = footerPt
    )

    /**
     * Voucher-printer sheet: a fixed column count and cards-per-page limit,
     * cards keep the 1.5 aspect ratio and centre inside their grid cell.
     * Same layout object the preview bitmap and the print adapter consume.
     */
    fun computeVoucherSheet(
        columns: Int,
        cardsPerPageLimit: Int,
        pageWidthPt: Float = A4_WIDTH_PT,
        pageHeightPt: Float = A4_HEIGHT_PT
    ): Layout {
        val cols = columns.coerceIn(1, MAX_COLUMNS)
        val limit = cardsPerPageLimit.coerceAtLeast(1)
        val rows = ceil(limit.toDouble() / cols).toInt().coerceAtLeast(1)
        val marginX = VOUCHER_MARGIN_X_PT
        val marginY = VOUCHER_MARGIN_Y_PT
        val gridW = (pageWidthPt - marginX * 2f).coerceAtLeast(1f)
        val gridH = (pageHeightPt - marginY * 2f).coerceAtLeast(1f)
        val cellW = gridW / cols
        val cellH = gridH / rows
        val availableW = (cellW - VOUCHER_CELL_GAP_PT).coerceAtLeast(1f)
        val availableH = (cellH - VOUCHER_CELL_GAP_PT).coerceAtLeast(1f)
        val cardW = min(availableW, availableH * VOUCHER_CARD_ASPECT)
        val cardH = cardW / VOUCHER_CARD_ASPECT
        return Layout(
            pageWidthPt = pageWidthPt,
            pageHeightPt = pageHeightPt,
            requestedColumns = columns,
            requestedRows = rows,
            columns = cols,
            rows = rows,
            cardsPerPage = limit,
            cardWidthPt = cardW,
            cardHeightPt = cardH,
            designCardWidthMm = cardW / PT_PER_MM,
            designCardHeightMm = cardH / PT_PER_MM,
            originXPt = marginX + (cellW - cardW) / 2f,
            originYPt = marginY + (cellH - cardH) / 2f,
            stepXPt = cellW,
            stepYPt = cellH,
            warnings = buildList {
                if (cols != columns) add(LayoutWarning.GRID_CLAMPED)
                if (VoucherPrintPolicy.cardBelowWarnSize(
                        cardW / PT_PER_MM, cardH / PT_PER_MM
                    )
                ) {
                    add(LayoutWarning.CARD_TOO_SMALL)
                }
            }
        )
    }

    const val VOUCHER_CARD_ASPECT: Float = 1.5f
    const val VOUCHER_MARGIN_X_PT: Float = 40f
    const val VOUCHER_MARGIN_Y_PT: Float = 50f
    const val VOUCHER_CELL_GAP_PT: Float = 10f
}
