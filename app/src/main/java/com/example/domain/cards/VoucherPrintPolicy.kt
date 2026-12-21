package com.example.domain.cards

import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Pure print-readability policy shared by the HTML voucher template and
 * the Canvas fallback renderer, so the two engines cannot drift on the
 * things the audit found diverging (P-07/P-08/P-18, B23):
 *
 * - ink colour: a default white ink on the uniformly light Minimal White
 *   gradient was invisible (contrast ~1.05:1); [readableInkHex] /
 *   [readableInkArgb] substitute a readable ink only when the background
 *   is uniformly light or uniformly dark and the requested ink is
 *   unreadable on it. Mixed gradients and imported background images keep
 *   the operator's chosen ink (the overlay shade exists for those).
 * - background shade: [overlayAlpha] is the Canvas twin of the HTML
 *   `rgba(0,0,0,opacity)` shade, NaN-safe and clamped to the same range.
 * - text anchor: [centredBaselineY] is the Canvas twin of the HTML
 *   `translate(-50%,-50%)` centre anchor (Canvas `drawText` takes a
 *   baseline; anchoring by `-ascent` alone put the text half a line low).
 * - smallest readable card: grids like 1x40 produced 4.5x3mm cards with
 *   no warning (P-18). Below [MIN_CARD_WIDTH_MM]x[MIN_CARD_HEIGHT_MM] a
 *   card is refused before print; below the warn tier it is flagged.
 *
 * Android-free so every rule is unit testable on the JVM.
 */
object VoucherPrintPolicy {

    /** WCAG AA contrast for normal text; the floor for auto-corrected ink. */
    const val MIN_INK_CONTRAST: Double = 4.5

    /** Dark ink substituted on uniformly light backgrounds. */
    const val DARK_INK_HEX: String = "#0F172A"
    const val DARK_INK_ARGB: Int = 0xFF0F172A.toInt()

    /** Light ink substituted on uniformly dark backgrounds. */
    const val LIGHT_INK_HEX: String = "#FFFFFF"
    const val LIGHT_INK_ARGB: Int = 0xFFFFFFFF.toInt()

    /** Hard floor: a card smaller than this is not printed at all. */
    const val MIN_CARD_WIDTH_MM: Float = 15f
    const val MIN_CARD_HEIGHT_MM: Float = 8f

    /** Warn tier: printable, but text will be cramped; flag it pre-print. */
    const val WARN_CARD_WIDTH_MM: Float = 30f
    const val WARN_CARD_HEIGHT_MM: Float = 15f

    /** Shade opacity range, identical to the HTML template's clamp. */
    const val MAX_OVERLAY_OPACITY: Float = 0.85f

    // ---- contrast -----------------------------------------------------------

    /** WCAG relative luminance of an sRGB triple (0..255 each). */
    fun relativeLuminance(r: Int, g: Int, b: Int): Double {
        fun channel(value: Int): Double {
            val c = value.coerceIn(0, 255) / 255.0
            return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(r) + 0.7152 * channel(g) + 0.0722 * channel(b)
    }

    fun luminanceOfHex(hex: String): Double? {
        val rgb = parseHex(hex) ?: return null
        return relativeLuminance(rgb.first, rgb.second, rgb.third)
    }

    fun luminanceOfArgb(argb: Int): Double = relativeLuminance(
        (argb shr 16) and 0xFF, (argb shr 8) and 0xFF, argb and 0xFF
    )

    /** WCAG contrast ratio (1.0..21.0) between two luminances. */
    fun contrastRatio(luminanceA: Double, luminanceB: Double): Double {
        val lighter = max(luminanceA, luminanceB)
        val darker = min(luminanceA, luminanceB)
        return (lighter + 0.05) / (darker + 0.05)
    }

    fun contrastHex(foreground: String, background: String): Double? {
        val fg = luminanceOfHex(foreground) ?: return null
        val bg = luminanceOfHex(background) ?: return null
        return contrastRatio(fg, bg)
    }

    /**
     * The ink to actually print for [requestedHex] over [gradientHexStops].
     *
     * Auto-correction is deliberately narrow: it fires only when every
     * gradient stop is light (Minimal White: #E2E8F0..#F8FAFC) and the
     * requested ink fails [MIN_INK_CONTRAST] against the darkest stop, or
     * every stop is dark and the ink fails against the lightest stop.
     * A mixed gradient (Shiny Purple) has no single readable ink, and an
     * imported background image is shaded by the overlay instead — both
     * keep the requested ink exactly as the operator picked it.
     */
    fun readableInkHex(
        requestedHex: String,
        gradientHexStops: List<String>,
        hasBackgroundImage: Boolean
    ): String {
        if (hasBackgroundImage) return requestedHex
        val inkLuminance = luminanceOfHex(requestedHex) ?: return requestedHex
        val stops = gradientHexStops.mapNotNull { luminanceOfHex(it) }
        if (stops.isEmpty()) return requestedHex
        return when {
            stops.all { it >= LIGHT_STOP_MIN_LUMINANCE } &&
                contrastRatio(inkLuminance, stops.min()) < MIN_INK_CONTRAST ->
                DARK_INK_HEX
            stops.all { it <= DARK_STOP_MAX_LUMINANCE } &&
                contrastRatio(inkLuminance, stops.max()) < MIN_INK_CONTRAST ->
                LIGHT_INK_HEX
            else -> requestedHex
        }
    }

    /** ARGB twin of [readableInkHex] for the Canvas renderer. */
    fun readableInkArgb(
        requestedArgb: Int,
        gradientArgbStops: IntArray,
        hasBackgroundImage: Boolean
    ): Int {
        if (hasBackgroundImage || gradientArgbStops.isEmpty()) return requestedArgb
        val inkLuminance = luminanceOfArgb(requestedArgb)
        val stops = gradientArgbStops.map { luminanceOfArgb(it) }
        return when {
            stops.all { it >= LIGHT_STOP_MIN_LUMINANCE } &&
                contrastRatio(inkLuminance, stops.min()) < MIN_INK_CONTRAST ->
                DARK_INK_ARGB
            stops.all { it <= DARK_STOP_MAX_LUMINANCE } &&
                contrastRatio(inkLuminance, stops.max()) < MIN_INK_CONTRAST ->
                LIGHT_INK_ARGB
            else -> requestedArgb
        }
    }

    // A stop counts as "light" well below Minimal White's darkest stop
    // (#E2E8F0, luminance ~0.79) and as "dark" well above Classic Blue's
    // lightest stop (#2C5364, luminance ~0.08); Shiny Purple's stops
    // (~0.05 and ~0.51) are neither uniformly light nor uniformly dark.
    private const val LIGHT_STOP_MIN_LUMINANCE: Double = 0.35
    private const val DARK_STOP_MAX_LUMINANCE: Double = 0.10

    private fun parseHex(hex: String): Triple<Int, Int, Int>? {
        val value = hex.trim().removePrefix("#")
        if (value.length != 6) return null
        val parsed = value.toIntOrNull(16) ?: return null
        return Triple((parsed shr 16) and 0xFF, (parsed shr 8) and 0xFF, parsed and 0xFF)
    }

    // ---- background shade ---------------------------------------------------

    /** NaN/Infinity-safe overlay opacity in the HTML shade's range. */
    fun clampOverlayOpacity(opacity: Float): Float =
        if (opacity.isNaN()) 0.35f else opacity.coerceIn(0f, MAX_OVERLAY_OPACITY)

    /**
     * Alpha (0..255) for the Canvas black shade over a background image:
     * the exact twin of the HTML `rgba(0,0,0,var(--shade))` overlay, so a
     * 35% slider darkens both engines identically (audit P-07).
     */
    fun overlayAlpha(opacity: Float): Int =
        (clampOverlayOpacity(opacity) * 255f).roundToInt().coerceIn(0, 255)

    /** Black shade colour (ARGB) for Canvas `drawRect` over the background. */
    fun overlayShadeArgb(opacity: Float): Int = overlayAlpha(opacity) shl 24

    // ---- text anchor ----------------------------------------------------------

    /**
     * Baseline y that centres a text line vertically on [anchorY], given
     * the paint's font metrics ([ascent] is negative, [descent] positive).
     * Matches the HTML `top: y%; transform: translate(-50%,-50%)` anchor;
     * the old Canvas `anchorY - ascent` placed the line's top on the
     * anchor, half a line below the HTML position.
     */
    fun centredBaselineY(anchorY: Float, ascent: Float, descent: Float): Float =
        anchorY - (ascent + descent) / 2f

    // ---- smallest readable card ----------------------------------------------

    /** True when a card of this physical size must not be printed at all. */
    fun cardBelowHardMinimum(cardWidthMm: Float, cardHeightMm: Float): Boolean =
        !cardWidthMm.isFinite() || !cardHeightMm.isFinite() ||
            cardWidthMm < MIN_CARD_WIDTH_MM || cardHeightMm < MIN_CARD_HEIGHT_MM

    /** True when a card is printable but cramped enough to warn about. */
    fun cardBelowWarnSize(cardWidthMm: Float, cardHeightMm: Float): Boolean =
        cardWidthMm < WARN_CARD_WIDTH_MM || cardHeightMm < WARN_CARD_HEIGHT_MM

    /** Arabic pre-print warning for a cramped/refused card size, or null. */
    fun cardSizeWarning(cardWidthMm: Float, cardHeightMm: Float): String? {
        val size = "%.1f×%.1f مم".format(
            java.util.Locale.US, cardWidthMm, cardHeightMm
        )
        return when {
            cardBelowHardMinimum(cardWidthMm, cardHeightMm) ->
                "مقاس الكرت $size أصغر من الحد الأدنى المقروء " +
                    "(${MIN_CARD_WIDTH_MM.toInt()}×${MIN_CARD_HEIGHT_MM.toInt()} مم)؛ " +
                    "قلّل عدد الكروت في الصفحة أو الأعمدة قبل الطباعة."
            cardBelowWarnSize(cardWidthMm, cardHeightMm) ->
                "مقاس الكرت $size صغير؛ قد يصعب قراءة النص المطبوع. " +
                    "قلّل عدد الكروت في الصفحة لكرت أكبر."
            else -> null
        }
    }
}
