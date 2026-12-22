package com.example

import com.example.feature.print.CardPrintLayout
import com.example.feature.print.TemplatePrefKey
import com.example.feature.print.VoucherBackgroundPolicy
import com.example.feature.print.VoucherHtmlPdfExporter
import com.example.feature.print.VoucherHtmlTemplate
import com.example.domain.cards.VoucherPrintPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression tests for the deep cards audit (part 2, B20-B23):
 * Arabic template-key collisions (P-01), Minimal White invisible ink
 * (P-08), extreme grids (P-18), long Arabic package line (F2), and the
 * Canvas/HTML shade + anchor parity rules (P-07). Pure JVM only.
 */
class VoucherPrintPolicyTest {

    private val card = VoucherHtmlTemplate.Card(
        username = "A482913",
        password = "X7K9P2",
        profile = "يومية 2 جيجا",
        priceText = "500 د.ع"
    )

    // ---- P-01: template keys -------------------------------------------------

    @Test
    fun `arabic template names of equal length get distinct keys`() {
        // The audit pair: both collapsed to "__________" under the old key.
        assertEquals(
            TemplatePrefKey.legacyKey("تصميم أزرق"),
            TemplatePrefKey.legacyKey("تصميم أحمر")
        )
        assertNotEquals(
            TemplatePrefKey.encode("تصميم أزرق"),
            TemplatePrefKey.encode("تصميم أحمر")
        )
        assertNotEquals(
            TemplatePrefKey.encode("قالب ١"),
            TemplatePrefKey.encode("قالب ٢")
        )
        assertTrue(TemplatePrefKey.legacyCollides("تصميم أزرق", "تصميم أحمر"))
        assertFalse(TemplatePrefKey.legacyCollides("تصميم أزرق", "تصميم أزرق"))
    }

    @Test
    fun `template key is injective and prefix-free`() {
        val names = listOf(
            "A", "A_1", "A 1", "A-1", "a", "افتراضي", "قالب", "قالب ",
            "تصميم أزرق", "تصميم أحمر", "", " ", "x_columns", "x",
            "NetCraft", "شبكة NetCraft", "🎨 قالب"
        )
        val keys = names.map { TemplatePrefKey.encode(it) }
        // Only exact duplicates after trimming may share a key.
        assertEquals(
            names.map { it.trim() }.toSet().size,
            keys.toSet().size
        )
        // Deleting one template by prefix can never match another's keys.
        for ((i, key) in keys.withIndex()) {
            for ((j, other) in keys.withIndex()) {
                if (i != j && names[i].trim() != names[j].trim()) {
                    assertFalse(
                        "${names[j]} keys must not match ${names[i]} prefix",
                        (other + "_columns").startsWith(key + "_")
                    )
                }
            }
        }
        // Same name, same key (stable across saves/loads).
        assertEquals(
            TemplatePrefKey.encode("تصميم أزرق"),
            TemplatePrefKey.encode(" تصميم أزرق ")
        )
    }

    // ---- P-08: Minimal White ink ----------------------------------------------

    @Test
    fun `minimal white default white ink is corrected to a readable ink`() {
        val minimal = VoucherHtmlTemplate.Style(
            gradientColors = listOf("#E2E8F0", "#F8FAFC"),
            textColor = "#FFFFFF",
            brandColor = "#000000",
            detailsColor = "#444444"
        )
        // White on the light gradient really is ~1.05:1 (invisible).
        val whiteContrast = VoucherPrintPolicy.contrastHex("#FFFFFF", "#F8FAFC")!!
        assertTrue(whiteContrast < 1.2)

        assertEquals(
            VoucherPrintPolicy.DARK_INK_HEX,
            VoucherHtmlTemplate.effectiveInkColor(minimal)
        )
        val correctedContrast = VoucherPrintPolicy.contrastHex(
            VoucherHtmlTemplate.effectiveInkColor(minimal), "#E2E8F0"
        )!!
        assertTrue(correctedContrast >= VoucherPrintPolicy.MIN_INK_CONTRAST)

        val html = VoucherHtmlTemplate.renderSingleCard(card, minimal)
        assertTrue(html.contains("--ink: ${VoucherPrintPolicy.DARK_INK_HEX}"))
        assertFalse(html.contains("--ink: #FFFFFF"))
    }

    @Test
    fun `readable ink is left alone and mixed gradients keep operator choice`() {
        // Classic blue + white ink: already readable, untouched.
        val classic = VoucherHtmlTemplate.Style()
        assertEquals("#FFFFFF", VoucherHtmlTemplate.effectiveInkColor(classic))
        // Minimal white + dark ink chosen by the operator: untouched.
        assertEquals(
            "#123456",
            VoucherPrintPolicy.readableInkHex(
                "#123456", listOf("#E2E8F0", "#F8FAFC"), hasBackgroundImage = false
            )
        )
        // Shiny purple is a mixed gradient: no single ink wins, keep choice.
        assertEquals(
            "#FFFFFF",
            VoucherPrintPolicy.readableInkHex(
                "#FFFFFF", listOf("#3F2B96", "#A8C0FF"), hasBackgroundImage = false
            )
        )
        // Imported background image: overlay shade handles readability.
        assertEquals(
            "#FFFFFF",
            VoucherPrintPolicy.readableInkHex(
                "#FFFFFF", listOf("#E2E8F0", "#F8FAFC"), hasBackgroundImage = true
            )
        )
        // Dark ink on a uniformly dark gradient is corrected to white.
        assertEquals(
            VoucherPrintPolicy.LIGHT_INK_HEX,
            VoucherPrintPolicy.readableInkHex(
                "#000000", listOf("#0F2027", "#203A43", "#2C5364"),
                hasBackgroundImage = false
            )
        )
    }

    @Test
    fun `canvas argb ink rule matches the html hex rule`() {
        val minimalStops = intArrayOf(0xFFE2E8F0.toInt(), 0xFFF8FAFC.toInt())
        assertEquals(
            VoucherPrintPolicy.DARK_INK_ARGB,
            VoucherPrintPolicy.readableInkArgb(
                0xFFFFFFFF.toInt(), minimalStops, hasBackgroundImage = false
            )
        )
        val classicStops = intArrayOf(
            0xFF0F2027.toInt(), 0xFF203A43.toInt(), 0xFF2C5364.toInt()
        )
        assertEquals(
            0xFFFFFFFF.toInt(),
            VoucherPrintPolicy.readableInkArgb(
                0xFFFFFFFF.toInt(), classicStops, hasBackgroundImage = false
            )
        )
    }

    // ---- P-18: extreme grids ----------------------------------------------------

    @Test
    fun `grid 1x40 is refused before print with a size reason`() {
        val extreme = VoucherHtmlTemplate.Style(columns = 1, cardsPerPage = 40)
        val layout = CardPrintLayout.computeVoucherSheet(1, 40)
        // ~4.5x3.0mm card, as measured in the audit.
        assertTrue(layout.cardWidthPt / CardPrintLayout.PT_PER_MM < 5f)
        assertTrue(
            CardPrintLayout.LayoutWarning.CARD_TOO_SMALL in layout.warnings
        )
        assertTrue(VoucherHtmlTemplate.gridBelowHardMinimum(extreme))
        assertNotNull(VoucherHtmlTemplate.gridWarning(extreme))
        // Even a short credential that would fit is refused by size.
        val short = card.copy(username = "A1", password = "A1")
        assertNotNull(VoucherHtmlTemplate.unprintableReason(short, extreme))
        assertTrue(
            VoucherHtmlTemplate.unprintableReason(short, extreme)!!
                .contains("الحد الأدنى")
        )
    }

    @Test
    fun `default and dense-but-readable grids are not refused`() {
        val default = VoucherHtmlTemplate.Style()
        assertFalse(VoucherHtmlTemplate.gridBelowHardMinimum(default))
        assertNull(VoucherHtmlTemplate.gridWarning(default))
        assertNull(VoucherHtmlTemplate.unprintableReason(card, default))

        // 5 columns x 40/page: ~32.8x21.9mm, dense but readable.
        val dense = VoucherHtmlTemplate.Style(columns = 5, cardsPerPage = 40)
        assertFalse(VoucherHtmlTemplate.gridBelowHardMinimum(dense))
        assertNull(VoucherHtmlTemplate.gridWarning(dense))

        // 3x40: ~22.7x15.2mm — warn tier, still printable.
        val cramped = VoucherHtmlTemplate.Style(columns = 3, cardsPerPage = 40)
        assertFalse(VoucherHtmlTemplate.gridBelowHardMinimum(cramped))
        assertNotNull(VoucherHtmlTemplate.gridWarning(cramped))
    }

    @Test
    fun `design grid 12x40 carries the too-small warning`() {
        val layout = CardPrintLayout.compute(
            columns = 12, rows = 40, autoFit = true,
            cardWidthMm = 65f, cardHeightMm = 15f,
            pageMarginMm = 5f, horizontalSpacingMm = 0f, verticalSpacingMm = 0f
        )
        assertTrue(
            CardPrintLayout.LayoutWarning.CARD_TOO_SMALL in layout.warnings
        )
        assertFalse(
            CardPrintLayout.LayoutWarning.GRID_CLAMPED in layout.warnings
        )
    }

    // ---- F2: long Arabic package line -------------------------------------------

    @Test
    fun `long arabic package shrinks and wraps instead of disappearing`() {
        val longProfile = "باقة الإنترنت المنزلي الشهرية غير المحدودة بسرعة عالية جداً"
        val longCard = card.copy(profile = longProfile)
        val style = VoucherHtmlTemplate.Style()
        assertNull(VoucherHtmlTemplate.detailsFitError(longCard, style))
        assertNull(VoucherHtmlTemplate.unprintableReason(longCard, style))

        val html = VoucherHtmlTemplate.renderSingleCard(longCard, style)
        // Whole package + price present, no ellipsis clipping for details.
        assertTrue(html.contains(longProfile))
        assertTrue(html.contains("السعر: 500 د.ع"))
        assertFalse(html.contains(".card .brand, .card .details"))
        // Font shrunk below the style size to fit/wrap on the card.
        val detailsFont = Regex("class=\"details\" style=\"font-size: ([0-9.]+)pt")
            .find(html)!!.groupValues[1].toFloat()
        assertTrue(detailsFont < style.sizeDetailsPt)
        assertTrue(detailsFont >= VoucherHtmlTemplate.MIN_DETAILS_FONT_PT)
    }

    @Test
    fun `absurdly long package is refused explicitly not hidden`() {
        val huge = card.copy(profile = "ب".repeat(200))
        val style = VoucherHtmlTemplate.Style()
        assertNotNull(VoucherHtmlTemplate.detailsFitError(huge, style))
        assertNotNull(VoucherHtmlTemplate.unprintableReason(huge, style))
    }

    // ---- P-07: shade + anchor parity ----------------------------------------------

    @Test
    fun `overlay alpha matches html shade and is nan safe`() {
        assertEquals(0, VoucherPrintPolicy.overlayAlpha(0f))
        assertEquals(89, VoucherPrintPolicy.overlayAlpha(0.35f)) // 0.35*255
        assertEquals(217, VoucherPrintPolicy.overlayAlpha(0.85f))
        assertEquals(217, VoucherPrintPolicy.overlayAlpha(5f)) // clamped
        assertEquals(0, VoucherPrintPolicy.overlayAlpha(-1f))
        // NaN falls back to the default shade instead of corrupting CSS.
        assertEquals(0.35f, VoucherPrintPolicy.clampOverlayOpacity(Float.NaN), 0.001f)
        assertEquals(0.35f, VoucherBackgroundPolicy.clampOverlay(Float.NaN), 0.001f)
        assertEquals(
            VoucherPrintPolicy.overlayAlpha(0.35f) shl 24,
            VoucherPrintPolicy.overlayShadeArgb(0.35f)
        )
        // HTML shade for the same slider value.
        val html = VoucherHtmlTemplate.renderSingleCard(
            card,
            VoucherHtmlTemplate.Style(
                backgroundDataUri = "data:image/jpeg;base64,/9j/4AAQ",
                overlayOpacity = Float.NaN
            )
        )
        assertTrue(html.contains("--shade: 0.35"))
        assertFalse(html.contains("NaN"))
    }

    @Test
    fun `centred baseline anchors the line centre like html translate`() {
        // ascent -8, descent +2: line box centre is 3pt above baseline.
        assertEquals(53f, VoucherPrintPolicy.centredBaselineY(50f, -8f, 2f), 0.001f)
        // Symmetric metrics: baseline on the anchor.
        assertEquals(50f, VoucherPrintPolicy.centredBaselineY(50f, -5f, 5f), 0.001f)
    }

    @Test
    fun `legacy pdf export folder matches file provider root`() {
        // file_paths.xml exposes Download/NetCraft/ only; the API 24-28
        // writer must land inside it or FileProvider throws.
        val dir = VoucherHtmlPdfExporter.legacyDownloadsDir(java.io.File("/sdcard/Download"))
        assertEquals("/sdcard/Download/NetCraft", dir.path)
    }
}
