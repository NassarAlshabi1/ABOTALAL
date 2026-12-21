package com.example

import com.example.feature.print.VoucherHtmlTemplate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import com.example.feature.print.CardPrintLayout

/**
 * HTML voucher stage: sanitising is the security boundary (values from the
 * user/router must only ever be text), geometry must match the Canvas
 * sheet, and large batches must chunk into bounded documents.
 */
class VoucherHtmlTemplateTest {

    private val style = VoucherHtmlTemplate.Style()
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
    fun `password line is derived from the actual credential not a flag`() {
        // Differing password always prints (there is no toggle that can
        // hide it), equal or empty password never gets its own line.
        val differing = VoucherHtmlTemplate.renderSingleCard(card, style)
        assertTrue(differing.contains("P: X7K9P2"))

        val equal = VoucherHtmlTemplate.renderSingleCard(
            card.copy(password = card.username), style
        )
        assertFalse(equal.contains("P:"))
        assertTrue(equal.contains("U: A482913"))

        assertTrue(VoucherHtmlTemplate.shouldShowPassword("user1", "pass2"))
        assertFalse(VoucherHtmlTemplate.shouldShowPassword("user1", "user1"))
        assertFalse(VoucherHtmlTemplate.shouldShowPassword("user1", ""))
    }

    @Test
    fun `empty password never prints as the username`() {
        val html = VoucherHtmlTemplate.renderSingleCard(
            card.copy(password = ""), style
        )
        assertFalse(html.contains("P:"))
        // The username appears exactly once: as itself, never dressed up
        // as the password.
        assertEquals(1, html.split("A482913").size - 1)
        assertNotNull(
            VoucherHtmlTemplate.unprintableReason(card.copy(password = ""), style)
        )
    }

    @Test
    fun `long credential shrinks instead of being ellipsised`() {
        val longUser = "A".repeat(32)
        val longPass = "B".repeat(30)
        val html = VoucherHtmlTemplate.renderSingleCard(
            card.copy(username = longUser, password = longPass), style
        )
        // Whole credential present, both lines.
        assertTrue(html.contains("U: $longUser"))
        assertTrue(html.contains("P: $longPass"))
        // Credential CSS wraps instead of clipping/ellipsising.
        assertTrue(html.contains("overflow-wrap: anywhere"))
        assertFalse(html.contains(".card .brand, .card .cred"))
        // Font shrunk below the style size to fit the card width.
        val userFont = Regex("cred user\" style=\"font-size: ([0-9.]+)pt")
            .find(html)!!.groupValues[1].toFloat()
        assertTrue(userFont < style.sizeUserPt)
        assertTrue(userFont >= VoucherHtmlTemplate.MIN_CREDENTIAL_FONT_PT)
        // Sizing is monotonic in length and floored at the readable min.
        assertTrue(
            VoucherHtmlTemplate.credentialFontSizePt(10, 9.8f, 150f) >
                VoucherHtmlTemplate.credentialFontSizePt(35, 9.8f, 150f)
        )
        assertEquals(
            VoucherHtmlTemplate.MIN_CREDENTIAL_FONT_PT,
            VoucherHtmlTemplate.credentialFontSizePt(500, 9.8f, 150f),
            0.001f
        )
    }

    @Test
    fun `credential too long for two lines at min font is refused explicitly`() {
        val huge = card.copy(username = "A".repeat(200))
        assertNotNull(VoucherHtmlTemplate.credentialFitError(huge, style))
        assertNotNull(VoucherHtmlTemplate.unprintableReason(huge, style))
        assertThrows(IllegalArgumentException::class.java) {
            VoucherHtmlTemplate.renderSingleCard(huge, style)
        }
        // A long-but-wrappable credential (fits two lines at min font)
        // still renders whole.
        val wrappable = card.copy(username = "A".repeat(60), password = "B".repeat(60))
        assertNull(VoucherHtmlTemplate.credentialFitError(wrappable, style))
        val html = VoucherHtmlTemplate.renderSingleCard(wrappable, style)
        assertTrue(html.contains("U: " + "A".repeat(60)))
        assertTrue(html.contains("P: " + "B".repeat(60)))
    }

    @Test
    fun `unprintableReason excludes unknown password profile and blank username`() {
        assertNull(VoucherHtmlTemplate.unprintableReason(card, style))
        assertNotNull(
            VoucherHtmlTemplate.unprintableReason(card.copy(password = " "), style)
        )
        assertNotNull(
            VoucherHtmlTemplate.unprintableReason(card.copy(profile = ""), style)
        )
        assertNotNull(
            VoucherHtmlTemplate.unprintableReason(card.copy(username = ""), style)
        )
        // Username-equal password is a valid printable credential.
        assertNull(
            VoucherHtmlTemplate.unprintableReason(
                card.copy(password = card.username), style
            )
        )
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
