package com.example

import com.example.util.VoucherHtmlTemplate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * HTML voucher stage: sanitising is the security boundary (values from the
 * user/router must only ever be text), geometry must match the Canvas
 * sheet, and large batches must chunk into bounded documents.
 */
class VoucherHtmlTemplateTest {

    private val style = VoucherHtmlTemplate.Style(showPassword = true)
    private val card = VoucherHtmlTemplate.Card(
        username = "A482913",
        password = "X7K9P2",
        profile = "يومية 2 جيجا",
        priceText = "500 د.ع"
    )

    @Test
    fun `escapeHtml neutralises markup quotes and controls`() {
        assertEquals(
            "&lt;script&gt;alert(1)&lt;/script&gt;",
            VoucherHtmlTemplate.escapeHtml("<script>alert(1)</script>")
        )
        assertEquals(
            "&quot; onmouseover=&quot;x",
            VoucherHtmlTemplate.escapeHtml("\" onmouseover=\"x")
        )
        assertEquals("a&amp;b&#39;c", VoucherHtmlTemplate.escapeHtml("a&b'c"))
        // Bidi override + control chars are stripped, Arabic survives.
        assertEquals("شبكةAB", VoucherHtmlTemplate.escapeHtml("شبكة\u202EAB\u0007"))
    }

    @Test
    fun `hostile values render as inert text in every field`() {
        val hostile = VoucherHtmlTemplate.Card(
            username = "<script>alert(1)</script>",
            password = "\"><img src=x onerror=alert(2)>",
            profile = "</style><svg onload=alert(3)>",
            priceText = "<b>500</b>"
        )
        val hostileStyle = style.copy(brand = "<iframe src=//evil.example>")
        val html = VoucherHtmlTemplate.renderSheetPage(listOf(hostile), hostileStyle)

        assertFalse(html.contains("<script"))
        assertFalse(html.contains("<img"))
        assertFalse(html.contains("<svg"))
        assertFalse(html.contains("<iframe"))
        assertFalse(html.contains("onerror=alert(2)>"))
        assertTrue(html.contains("&lt;script&gt;alert(1)&lt;/script&gt;"))
        assertTrue(html.contains("&lt;/style&gt;&lt;svg onload=alert(3)&gt;"))
        // The only <style> is the template's own.
        assertEquals(1, html.split("<style>").size - 1)
    }

    @Test
    fun `document has CSP no script and only the asset font host`() {
        val html = VoucherHtmlTemplate.renderSheetPage(listOf(card), style)
        assertTrue(html.contains("Content-Security-Policy"))
        assertTrue(html.contains("default-src 'none'"))
        assertFalse(html.contains("<script"))
        assertFalse(html.contains("http://"))
        // The only https references are the intercepted asset host
        // (CSP font-src + @font-face src); nothing reaches the network.
        assertEquals(
            html.split("https://").size - 1,
            html.split("https://${VoucherHtmlTemplate.ASSET_HOST}").size - 1
        )
        assertTrue(html.contains(VoucherHtmlTemplate.FONT_URL))
        assertTrue(html.contains("@font-face"))
        assertTrue(html.contains("'Cairo'"))
    }

    @Test
    fun `default sheet geometry matches the Canvas 3x12 layout`() {
        val html = VoucherHtmlTemplate.renderSheetPage(List(12) { card }, style)
        // CardPrintLayout.computeVoucherSheet(3, 12): cell 171.67x185.50pt,
        // card 161.67x107.78pt (~57x38mm), A4 sheet, 40/50pt margins.
        assertTrue(html.contains("--cell-w: 171.67pt"))
        assertTrue(html.contains("--cell-h: 185.50pt"))
        assertTrue(html.contains("--card-w: 161.67pt"))
        assertTrue(html.contains("--card-h: 107.78pt"))
        assertTrue(html.contains("@page { size: A4 portrait; margin: 0; }"))
        assertTrue(html.contains("width: 595.00pt"))
        assertTrue(html.contains("height: 842.00pt"))
        assertTrue(html.contains("padding: 50.00pt 40.00pt"))
        assertTrue(html.contains("grid-template-columns: repeat(3, var(--cell-w))"))
        assertTrue(html.contains("grid-template-rows: repeat(4, var(--cell-h))"))
        assertTrue(html.contains("break-inside: avoid"))
        assertEquals(12, html.split("class=\"card\"").size - 1)
    }

    @Test
    fun `rtl card with ltr monospace credentials and arabic details`() {
        val html = VoucherHtmlTemplate.renderSingleCard(card, style)
        assertTrue(html.contains("dir=\"rtl\""))
        assertTrue(html.contains("direction: ltr"))
        assertTrue(html.contains("unicode-bidi: isolate"))
        assertTrue(html.contains("font-family: monospace"))
        assertTrue(html.contains("U: A482913"))
        assertTrue(html.contains("P: X7K9P2"))
        assertTrue(html.contains("باقة: يومية 2 جيجا | السعر: 500 د.ع"))
    }

    @Test
    fun `password line follows the showPassword flag`() {
        val hidden = VoucherHtmlTemplate.renderSingleCard(
            card, style.copy(showPassword = false)
        )
        assertFalse(hidden.contains("P: X7K9P2"))
        assertTrue(hidden.contains("U: A482913"))
    }

    @Test
    fun `single preview and sheet share the identical card markup`() {
        val single = VoucherHtmlTemplate.renderSingleCard(card, style)
        val sheet = VoucherHtmlTemplate.renderSheetPage(listOf(card), style)
        val markup = VoucherHtmlTemplate.cardHtml(card, style)
        assertTrue(single.contains(markup))
        assertTrue(sheet.contains(markup))
    }

    @Test
    fun `large batch chunks into bounded documents preserving order`() {
        val cards = (1..500).map { card.copy(username = "U$it") }
        val documents = VoucherHtmlTemplate.chunkIntoDocuments(cards, style)
        // 500 cards / 12 per page = 42 pages; <=10 pages per document.
        assertEquals(42, VoucherHtmlTemplate.pageCount(500, 12))
        assertEquals(listOf(10, 10, 10, 10, 2), documents.map { it.size })
        val flattened = documents.flatten().flatten()
        assertEquals(cards, flattened)
        assertTrue(documents.all { doc -> doc.all { it.size <= 12 } })
    }

    @Test
    fun `background data uri embedded once and invalid values dropped`() {
        val uri = "data:image/jpeg;base64,/9j/4AAQSkZJRg=="
        val withBg = VoucherHtmlTemplate.renderSheetPage(
            List(12) { card },
            style.copy(backgroundDataUri = uri, overlayOpacity = 0.4f)
        )
        assertEquals(1, withBg.split(uri).size - 1)
        assertTrue(withBg.contains("background-size: cover"))
        assertTrue(withBg.contains("--shade: 0.40"))

        for (bad in listOf(
            "https://evil.example/x.jpg",
            "file:///sdcard/x.jpg",
            "javascript:alert(1)",
            "data:image/png;base64,iVBORw0KGgo=",
            "data:image/jpeg;base64,not*base64*",
            "data:image/jpeg;base64," + "A".repeat(
                VoucherHtmlTemplate.MAX_BACKGROUND_DATA_URI_CHARS
            )
        )) {
            assertNull(VoucherHtmlTemplate.safeBackgroundDataUri(bad))
            val html = VoucherHtmlTemplate.renderSingleCard(
                card, style.copy(backgroundDataUri = bad)
            )
            assertTrue(html.contains("--bg-image: none"))
            assertTrue(html.contains("--shade: 0.00"))
        }
    }

    @Test
    fun `overlay is clamped and colours are validated`() {
        val html = VoucherHtmlTemplate.renderSingleCard(
            card,
            style.copy(
                backgroundDataUri = "data:image/jpeg;base64,/9j/4AAQ",
                overlayOpacity = 5f,
                textColor = "red; } </style><script>alert(1)</script>",
                gradientColors = listOf("#0F2027", "url(evil)", "#2C5364")
            )
        )
        assertTrue(html.contains("--shade: 0.85"))
        assertTrue(html.contains("--ink: #FFFFFF"))
        assertFalse(html.contains("url(evil)"))
        assertFalse(html.contains("<script"))
        assertEquals("#AABBCC", VoucherHtmlTemplate.safeColor("#aabbcc", "#000000"))
        assertEquals("#000000", VoucherHtmlTemplate.safeColor("blue", "#000000"))
    }
}
