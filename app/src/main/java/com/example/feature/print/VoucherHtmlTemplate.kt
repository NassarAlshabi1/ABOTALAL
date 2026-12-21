package com.example.feature.print

import java.util.Locale
import kotlin.math.ceil
import com.example.domain.cards.VoucherPrintPolicy

/**
 * One HTML/CSS template for the voucher path: single-card preview, A4 sheet
 * preview, system print and PDF export all render from this exact markup
 * and stylesheet, so they cannot diverge (the HTML stage of the staged
 * adoption decided after the desktop prototype in
 * `abotalal-html-prototype/`; geometry and colours mirror the Canvas
 * renderer, which stays as the selectable fallback).
 *
 * Security model (enforced here, not by callers):
 * - The template is fixed app code. Every value that comes from the user or
 *   the router (network/brand name, package, price, username, password)
 *   passes through [escapeHtml] before interpolation, so it can only ever
 *   be a text node — never markup, an attribute, or a script.
 * - Colours are accepted only as `#RRGGBB`; anything else falls back to a
 *   safe default instead of reaching the stylesheet.
 * - The optional background image is accepted only as a size-capped
 *   `data:image/jpeg;base64,…` URI produced by the app's own background
 *   store; URLs (`http:`, `file:`, `javascript:`…) are dropped.
 * - The document carries a CSP of `default-src 'none'` with only inline
 *   styles, `data:` images and the app-asset font host allowed. The
 *   WebView that renders it additionally runs with JavaScript disabled and
 *   intercepts every request (see VoucherHtmlWebView).
 * - No JavaScript, no network resource, works fully offline.
 *
 * Geometry comes from [CardPrintLayout.computeVoucherSheet] — the same
 * layout object the Canvas preview/print consume — so the default
 * 3 columns x 12 cards sheet is the prototype's 57x38mm card centred in a
 * 171.67x185.5pt cell on A4 with 40/50pt margins, and other column /
 * cards-per-page choices follow the same maths in both renderers.
 *
 * Memory contract for large batches: a batch is split into pages
 * ([Style.cardsPerPage] cards) and pages into documents of at most
 * [MAX_PAGES_PER_DOCUMENT] pages. Callers render/export one document at a
 * time (sequential chunks with progress and cancellation), so a 500-card
 * batch never becomes one giant DOM. The background data URI lives once in
 * a CSS variable, never repeated per card.
 *
 * This file is deliberately Android-free so sanitising, geometry and
 * chunking are unit testable on the JVM (see VoucherHtmlTemplateTest).
 */
object VoucherHtmlTemplate {

    /** Host the WebView intercepts to serve app assets (the Cairo font). */
    const val ASSET_HOST: String = "appassets.androidplatform.net"
    const val FONT_URL: String = "https://$ASSET_HOST/fonts/cairo.ttf"

    /** Pages per WebView document; larger batches render chunk by chunk. */
    const val MAX_PAGES_PER_DOCUMENT: Int = 10

    /**
     * Hard cap on the embedded background data URI. The store targets
     * <= 220KB of JPEG (~293KB base64); anything beyond this is treated as
     * corrupt/hostile and the card falls back to its gradient.
     */
    const val MAX_BACKGROUND_DATA_URI_CHARS: Int = 400_000

    /**
     * Smallest credential font (print points) the template will shrink to.
     * A credential that does not fit on one line at this size wraps onto a
     * second line; one that does not fit on two lines at this size is
     * refused with an explicit error ([credentialFitError]) instead of
     * being clipped or ellipsised — a printed card must carry the whole
     * credential or not be printed at all (audit B04).
     */
    const val MIN_CREDENTIAL_FONT_PT: Float = 5f

    /** Lines a wrapped credential may occupy before it is refused. */
    const val MAX_CREDENTIAL_LINES: Int = 2

    /** Smallest details (package + price) font; below it the line wraps. */
    const val MIN_DETAILS_FONT_PT: Float = 5f

    /** Lines a wrapped details line may occupy before it is refused. */
    const val MAX_DETAILS_LINES: Int = 2

    /**
     * Conservative average advance width (fraction of font size) for the
     * Arabic details line in Cairo. Used only to size the font from the
     * text length; the CSS additionally wraps, so a wider-than-estimated
     * face wraps to a second line instead of ellipsising the package
     * name away (audit F2: a long Arabic package made the whole
     * details line disappear).
     */
    private const val DETAILS_ADVANCE_EM: Float = 0.62f

    /**
     * Conservative monospace advance width as a fraction of the font size
     * (typical monospace is 0.6em; bold faces can be wider). Used only to
     * size the credential font from its length — the CSS additionally
     * allows wrapping, so a wider-than-estimated face wraps instead of
     * clipping.
     */
    private const val MONOSPACE_ADVANCE_EM: Float = 0.65f

    private const val BACKGROUND_PREFIX = "data:image/jpeg;base64,"
    private val HEX_COLOR = Regex("^#[0-9A-Fa-f]{6}$")
    private val BASE64 = Regex("^[A-Za-z0-9+/=]+$")

    /** One card's printable values. All fields are untrusted text. */
    data class Card(
        val username: String,
        val password: String,
        val profile: String,
        /** Already formatted, e.g. via [CardPrintLayout.formatPrice]. */
        val priceText: String
    )

    /**
     * Style snapshot for one document. Positions are fractions of the card
     * (0..1, same sliders as the Canvas renderer); font sizes are print
     * points (the mapper applies the Canvas renderer's slider x 0.7 rule).
     */
    data class Style(
        val brand: String = "شبكة NetCraft",
        val gradientColors: List<String> = listOf("#0F2027", "#203A43", "#2C5364"),
        val textColor: String = "#FFFFFF",
        val brandColor: String = "#FFFFFF",
        val detailsColor: String = "#FFFFFF",
        val columns: Int = 3,
        val cardsPerPage: Int = 12,
        val xUser: Float = 0.5f,
        val yUser: Float = 0.35f,
        val xPass: Float = 0.5f,
        val yPass: Float = 0.55f,
        val xDetails: Float = 0.5f,
        val yDetails: Float = 0.80f,
        val sizeUserPt: Float = 9.8f,
        val sizePassPt: Float = 8.4f,
        val sizeDetailsPt: Float = 7.0f,
        // No show-password flag: whether the password line prints is
        // derived per card from the actual credential
        // ([shouldShowPassword]), never from a UI toggle that can drift
        // from the data (audit B04). A differing password always prints;
        // an empty or username-equal password never does.
        /** App-produced JPEG data URI, or null for the gradient. */
        val backgroundDataUri: String? = null,
        /** Black shade over the background image, 0..0.85, for readability. */
        val overlayOpacity: Float = 0.35f
    )

    /**
     * Escape a value for safe interpolation as HTML text. Also strips C0/C1
     * control characters and bidi override/isolate controls, which have no
     * legitimate place in a printed credential and could visually spoof it.
     */
    fun escapeHtml(value: String): String {
        val out = StringBuilder(value.length + 16)
        for (ch in value) {
            when {
                ch == '&' -> out.append("&amp;")
                ch == '<' -> out.append("&lt;")
                ch == '>' -> out.append("&gt;")
                ch == '"' -> out.append("&quot;")
                ch == '\'' -> out.append("&#39;")
                ch.code < 0x20 || ch.code in 0x7F..0x9F -> Unit // drop controls
                ch.code in 0x202A..0x202E || ch.code in 0x2066..0x2069 -> Unit // bidi spoofing
                else -> out.append(ch)
            }
        }
        return out.toString()
    }

    /** `#RRGGBB` or [fallback]; user text never reaches the stylesheet raw. */
    fun safeColor(value: String, fallback: String): String =
        if (HEX_COLOR.matches(value.trim())) value.trim().uppercase(Locale.US) else fallback

    /**
     * The background URI if it is exactly the shape the app's store
     * produces (capped JPEG data URI), else null (gradient fallback).
     */
    fun safeBackgroundDataUri(value: String?): String? {
        if (value == null) return null
        if (value.length > MAX_BACKGROUND_DATA_URI_CHARS) return null
        if (!value.startsWith(BACKGROUND_PREFIX)) return null
        val payload = value.substring(BACKGROUND_PREFIX.length)
        if (payload.isEmpty() || !BASE64.matches(payload)) return null
        return value
    }

    fun pageCount(cardCount: Int, cardsPerPage: Int): Int {
        val perPage = cardsPerPage.coerceAtLeast(1)
        return if (cardCount <= 0) 1 else ceil(cardCount.toDouble() / perPage).toInt()
    }

    /**
     * Split a batch into documents -> pages -> cards, preserving order.
     * Each document holds at most [MAX_PAGES_PER_DOCUMENT] pages; callers
     * render/export documents sequentially to bound WebView memory.
     */
    fun chunkIntoDocuments(cards: List<Card>, style: Style): List<List<List<Card>>> {
        val perPage = style.cardsPerPage.coerceAtLeast(1)
        val pages = cards.chunked(perPage).ifEmpty { listOf(emptyList()) }
        return pages.chunked(MAX_PAGES_PER_DOCUMENT)
    }

    /** Single-card preview document (same card markup/CSS as the sheet). */
    fun renderSingleCard(card: Card, style: Style): String {
        val layout = layout(style)
        // Viewport = card width in CSS px (pt * 96/72) so the WebView's
        // overview mode scales the exact print proportions to the screen.
        val viewportWidth = (layout.cardWidthPt * 96f / 72f).toInt().coerceAtLeast(1)
        return document(
            style = style,
            layout = layout,
            body = "<main class=\"single\">${cardHtml(card, style)}</main>",
            viewportWidthPx = viewportWidth
        )
    }

    /** One A4 sheet page document (preview of the first printed page). */
    fun renderSheetPage(cards: List<Card>, style: Style): String =
        renderDocument(listOf(cards.take(style.cardsPerPage.coerceAtLeast(1))), style, forPreview = true)

    /**
     * A print/export document of [pages] A4 sheets (at most
     * [MAX_PAGES_PER_DOCUMENT] by the chunking contract; extra pages are
     * still rendered rather than silently dropped if a caller passes more).
     */
    fun renderDocument(pages: List<List<Card>>, style: Style, forPreview: Boolean = false): String {
        val layout = layout(style)
        val sheets = pages.ifEmpty { listOf(emptyList()) }.joinToString("\n") { pageCards ->
            val cells = pageCards.joinToString("\n") { card ->
                "<div class=\"cell\">${cardHtml(card, style)}</div>"
            }
            "<main class=\"sheet\">\n$cells\n</main>"
        }
        val viewportWidth = if (forPreview) {
            (CardPrintLayout.A4_WIDTH_PT * 96f / 72f).toInt()
        } else {
            null
        }
        return document(style, layout, sheets, viewportWidth)
    }

    private fun layout(style: Style): CardPrintLayout.Layout =
        CardPrintLayout.computeVoucherSheet(
            columns = style.columns,
            cardsPerPageLimit = style.cardsPerPage
        )

    /**
     * Whether the password line prints for this credential, derived from
     * the credential itself: only a non-empty password that differs from
     * the username needs (and gets) its own line. An empty password is
     * unknown, not "the username", and is never printed as one; a
     * differing password prints even if a UI toggle claims they match.
     */
    fun shouldShowPassword(username: String, password: String): Boolean =
        password.isNotBlank() && password != username

    /**
     * Width (pt) a centre-anchored line may occupy without
     * crossing either card edge, given its anchor fraction [xFraction].
     */
    private fun anchoredAvailableWidthPt(style: Style, xFraction: Float): Float {
        val cardWidthPt = layout(style).cardWidthPt
        val x = xFraction.coerceIn(0f, 1f)
        // 97% of the card at the centre anchor, less when the operator
        // moved the anchor toward an edge (the line is centre-anchored).
        return (2f * minOf(x, 1f - x) * cardWidthPt * 0.97f).coerceAtLeast(1f)
    }

    /**
     * Font size (pt) for one credential line of [textLength] characters
     * (including its "U: "/"P: " prefix): the style size, shrunk by length
     * so the whole line fits [availableWidthPt], never below
     * [MIN_CREDENTIAL_FONT_PT]. Below that floor the CSS wraps the line
     * instead of shrinking further.
     */
    fun credentialFontSizePt(
        textLength: Int,
        baseSizePt: Float,
        availableWidthPt: Float
    ): Float {
        val chars = textLength.coerceAtLeast(1)
        val fitting = availableWidthPt / (chars * MONOSPACE_ADVANCE_EM)
        return minOf(baseSizePt.coerceIn(4f, 40f), fitting)
            .coerceAtLeast(MIN_CREDENTIAL_FONT_PT)
    }

    /** Characters that fit on one line at [MIN_CREDENTIAL_FONT_PT]. */
    private fun minFontCharsPerLine(availableWidthPt: Float): Int =
        (availableWidthPt / (MIN_CREDENTIAL_FONT_PT * MONOSPACE_ADVANCE_EM))
            .toInt().coerceAtLeast(1)

    /**
     * Explicit refusal reason when a credential is too long to print
     * whole — it would need more than [MAX_CREDENTIAL_LINES] lines even
     * at the minimum readable font — or null when it fits (shrunk and/or
     * wrapped). The password itself is never included in the message.
     */
    fun credentialFitError(card: Card, style: Style): String? {
        val userTextLength = "U: ".length + card.username.length
        if (userTextLength >
            minFontCharsPerLine(anchoredAvailableWidthPt(style, style.xUser)) *
            MAX_CREDENTIAL_LINES
        ) {
            return "اسم المستخدم «${card.username}» طويل جداً (${card.username.length} حرفاً) " +
                "ولا يتسع على الكرت بخط مقروء؛ لن يُطبع مقصوصاً."
        }
        if (shouldShowPassword(card.username, card.password)) {
            val passTextLength = "P: ".length + card.password.length
            if (passTextLength >
                minFontCharsPerLine(anchoredAvailableWidthPt(style, style.xPass)) *
                MAX_CREDENTIAL_LINES
            ) {
                return "كلمة مرور الكرت «${card.username}» طويلة جداً " +
                    "(${card.password.length} حرفاً) ولا تتسع على الكرت بخط مقروء؛ " +
                    "لن تُطبع مقصوصة."
            }
        }
        return null
    }

    /** The details line exactly as printed: package + price, one source. */
    fun detailsLineText(card: Card): String =
        "باقة: ${card.profile} | السعر: ${card.priceText}"

    /**
     * Font size (pt) for the details line of [textLength] characters:
     * the style size shrunk so the whole line fits [availableWidthPt],
     * never below [MIN_DETAILS_FONT_PT]. Below that floor the CSS wraps
     * the line instead of shrinking further or ellipsising it.
     */
    fun detailsFontSizePt(
        textLength: Int,
        baseSizePt: Float,
        availableWidthPt: Float
    ): Float {
        val chars = textLength.coerceAtLeast(1)
        val fitting = availableWidthPt / (chars * DETAILS_ADVANCE_EM)
        return minOf(baseSizePt.coerceIn(4f, 40f), fitting)
            .coerceAtLeast(MIN_DETAILS_FONT_PT)
    }

    /**
     * Explicit refusal when the package/price line is too long to print
     * whole within [MAX_DETAILS_LINES] lines at the minimum readable
     * font, or null when it fits (shrunk and/or wrapped). A long Arabic
     * package name must never silently vanish from the printed card.
     */
    fun detailsFitError(card: Card, style: Style): String? {
        val availableWidthPt = anchoredAvailableWidthPt(style, style.xDetails)
        val charsPerLine = (availableWidthPt /
            (MIN_DETAILS_FONT_PT * DETAILS_ADVANCE_EM)).toInt().coerceAtLeast(1)
        val textLength = detailsLineText(card).length
        return if (textLength > charsPerLine * MAX_DETAILS_LINES) {
            "اسم الباقة «${card.profile}» طويل جداً (${card.profile.length} حرفاً) " +
                "ولا يتسع سطر الباقة والسعر على الكرت بخط مقروء؛ لن يُطبع مختفياً."
        } else {
            null
        }
    }

    /**
     * Pre-print warning for an extreme grid (e.g. 1 column x 40 cards
     * resolves to a ~4.5x3mm card), or null for a readable card size.
     * Below the hard minimum the card is also refused by
     * [unprintableReason]; between the tiers this warning is what the
     * operator must see before printing (audit P-18).
     */
    fun gridWarning(style: Style): String? {
        val layout = layout(style)
        return VoucherPrintPolicy.cardSizeWarning(
            layout.cardWidthPt / CardPrintLayout.PT_PER_MM,
            layout.cardHeightPt / CardPrintLayout.PT_PER_MM
        )
    }

    /** True when the grid resolves below the hard readable card minimum. */
    fun gridBelowHardMinimum(style: Style): Boolean {
        val layout = layout(style)
        return VoucherPrintPolicy.cardBelowHardMinimum(
            layout.cardWidthPt / CardPrintLayout.PT_PER_MM,
            layout.cardHeightPt / CardPrintLayout.PT_PER_MM
        )
    }

    /**
     * The credential ink that will actually print for [style]: the
     * requested colour, auto-corrected only when it is unreadable on a
     * uniformly light/dark gradient (Minimal White with the default
     * white ink printed invisible, audit P-08). The Canvas fallback
     * applies the same rule via [VoucherPrintPolicy.readableInkArgb].
     */
    fun effectiveInkColor(style: Style): String =
        VoucherPrintPolicy.readableInkHex(
            safeColor(style.textColor, "#FFFFFF"),
            style.gradientColors.map { safeColor(it, "#203A43") },
            hasBackgroundImage = safeBackgroundDataUri(style.backgroundDataUri) != null
        )

    /**
     * Why [card] must be excluded from a print/export list, or null when
     * it may print. A card with an unknown (empty) password or profile
     * is never printed with an invented substitute (audit B03/B04);
     * callers surface this reason to the operator.
     */
    fun unprintableReason(card: Card, style: Style): String? = when {
        card.username.isBlank() -> "اسم مستخدم فارغ"
        card.password.isBlank() -> "كلمة مرور فارغة/غير معروفة"
        card.profile.isBlank() -> "باقة غير معروفة"
        // Extreme grid: refuse before print in BOTH engines (the screen
        // gates Canvas and HTML through this same check) instead of
        // printing a millimetre-scale unreadable card (audit P-18).
        gridBelowHardMinimum(style) -> gridWarning(style)
        else -> credentialFitError(card, style) ?: detailsFitError(card, style)
    }

    private fun credentialLine(
        cssClass: String,
        prefix: String,
        value: String,
        baseSizePt: Float,
        style: Style,
        xFraction: Float
    ): String {
        val availableWidthPt = anchoredAvailableWidthPt(style, xFraction)
        val fontPt = credentialFontSizePt(
            textLength = prefix.length + value.length,
            baseSizePt = baseSizePt,
            availableWidthPt = availableWidthPt
        )
        // Inline sizes are computed numbers, never user text. The explicit
        // width pins the centre-anchored box inside the card at any anchor
        // position, so wrapping happens at the width the font was sized
        // for instead of the box spilling past a card edge and clipping.
        val fontSize = String.format(Locale.US, "%.2fpt", fontPt)
        val width = String.format(Locale.US, "%.2fpt", availableWidthPt)
        return "<div class=\"cred $cssClass\" " +
            "style=\"font-size: $fontSize; width: $width\">" +
            "${escapeHtml(prefix + value)}</div>"
    }

    /**
     * The one card markup used by preview, sheet, print and PDF alike.
     *
     * @throws IllegalArgumentException when a credential cannot fit whole
     * at the minimum readable font within [MAX_CREDENTIAL_LINES] lines —
     * generation is refused explicitly rather than clipping the
     * credential. Callers that list cards should pre-filter with
     * [unprintableReason] and show the reason instead.
     */
    fun cardHtml(card: Card, style: Style): String {
        credentialFitError(card, style)?.let { throw IllegalArgumentException(it) }
        val userLine = credentialLine(
            "user", "U: ", card.username, style.sizeUserPt, style, style.xUser
        )
        val passLine = if (shouldShowPassword(card.username, card.password)) {
            "\n      " + credentialLine(
                "pass", "P: ", card.password, style.sizePassPt, style, style.xPass
            )
        } else {
            ""
        }
        // Details line: font shrunk by length and box width pinned to
        // the anchored width, exactly like a credential line, so a long
        // Arabic package wraps visibly instead of ellipsising away.
        val detailsWidthPt = anchoredAvailableWidthPt(style, style.xDetails)
        val detailsFontPt = detailsFontSizePt(
            textLength = detailsLineText(card).length,
            baseSizePt = style.sizeDetailsPt,
            availableWidthPt = detailsWidthPt
        )
        val detailsStyle = "font-size: " +
            String.format(Locale.US, "%.2fpt", detailsFontPt) +
            "; width: " + String.format(Locale.US, "%.2fpt", detailsWidthPt)
        return """<div class="card">
      <div class="shade"></div>
      <div class="brand">${escapeHtml(style.brand)}</div>
      $userLine$passLine
      <div class="details" style="$detailsStyle">${escapeHtml(detailsLineText(card))}</div>
    </div>"""
    }

    private fun document(
        style: Style,
        layout: CardPrintLayout.Layout,
        body: String,
        viewportWidthPx: Int?
    ): String {
        val viewport = if (viewportWidthPx != null) {
            "\n<meta name=\"viewport\" content=\"width=$viewportWidthPx\">"
        } else {
            ""
        }
        return """<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
<meta charset="utf-8">
<meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline'; img-src data:; font-src https://$ASSET_HOST; base-uri 'none'; form-action 'none'">$viewport
<title>كروت الشبكة</title>
<style>${css(style, layout)}</style>
</head>
<body>
$body
</body>
</html>
"""
    }

    private fun css(style: Style, layout: CardPrintLayout.Layout): String {
        val gradient = style.gradientColors
            .map { safeColor(it, "#203A43") }
            .ifEmpty { listOf("#0F2027", "#203A43", "#2C5364") }
        val background = safeBackgroundDataUri(style.backgroundDataUri)
        val bgImage = if (background != null) "url(\"$background\")" else "none"
        val shade = if (background != null) {
            // NaN-safe clamp: a NaN slider value must not corrupt the CSS.
            VoucherPrintPolicy.clampOverlayOpacity(style.overlayOpacity)
        } else {
            0f
        }
        val rows = ceil(
            style.cardsPerPage.coerceAtLeast(1).toDouble() / layout.columns
        ).toInt().coerceAtLeast(1)
        fun pt(value: Float): String = String.format(Locale.US, "%.2fpt", value)
        fun pct(value: Float): String =
            String.format(Locale.US, "%.1f%%", value.coerceIn(0f, 1f) * 100f)
        fun size(value: Float): String =
            String.format(Locale.US, "%.2fpt", value.coerceIn(4f, 40f))

        return """
@font-face {
  font-family: 'Cairo';
  src: url('$FONT_URL') format('truetype');
  font-weight: 400 700;
}
@page { size: A4 portrait; margin: 0; }
:root {
  --bg1: ${gradient.first()};
  --bg2: ${gradient.getOrElse(1) { gradient.first() }};
  --bg3: ${gradient.last()};
  --bg-image: $bgImage;
  --shade: ${String.format(Locale.US, "%.2f", shade)};
  --ink: ${effectiveInkColor(style)};
  --brand-ink: ${VoucherPrintPolicy.readableInkHex(
            safeColor(style.brandColor, "#FFFFFF"), gradient, background != null
        )};
  --details-ink: ${VoucherPrintPolicy.readableInkHex(
            safeColor(style.detailsColor, "#FFFFFF"), gradient, background != null
        )};
  --card-w: ${pt(layout.cardWidthPt)};
  --card-h: ${pt(layout.cardHeightPt)};
  --cell-w: ${pt(layout.stepXPt)};
  --cell-h: ${pt(layout.stepYPt)};
  --u-x: ${pct(style.xUser)}; --u-y: ${pct(style.yUser)};
  --p-x: ${pct(style.xPass)}; --p-y: ${pct(style.yPass)};
  --d-x: ${pct(style.xDetails)}; --d-y: ${pct(style.yDetails)};
  --u-size: ${size(style.sizeUserPt)};
  --p-size: ${size(style.sizePassPt)};
  --d-size: ${size(style.sizeDetailsPt)};
}
* { margin: 0; padding: 0; box-sizing: border-box; }
html, body { background: #fff; }
body {
  font-family: 'Cairo', sans-serif;
  direction: rtl;
  -webkit-print-color-adjust: exact;
  print-color-adjust: exact;
}
.sheet {
  /* Grid order LTR like the Canvas renderer (slot 0 top-left);
     RTL applies inside each card only. */
  direction: ltr;
  width: ${pt(CardPrintLayout.A4_WIDTH_PT)};
  height: ${pt(CardPrintLayout.A4_HEIGHT_PT)};
  padding: ${pt(CardPrintLayout.VOUCHER_MARGIN_Y_PT)} ${pt(CardPrintLayout.VOUCHER_MARGIN_X_PT)};
  display: grid;
  grid-template-columns: repeat(${layout.columns}, var(--cell-w));
  grid-template-rows: repeat($rows, var(--cell-h));
  page-break-after: always;
  break-after: page;
}
.sheet:last-child { page-break-after: auto; break-after: auto; }
.cell { display: flex; align-items: center; justify-content: center; }
.card {
  direction: rtl;
  position: relative;
  width: var(--card-w);
  height: var(--card-h);
  border-radius: 10pt;
  border: 0.75pt solid rgba(255,255,255,.15);
  background-color: var(--bg2);
  background-image: var(--bg-image), linear-gradient(to bottom right, var(--bg1), var(--bg2), var(--bg3));
  background-size: cover, cover;
  background-position: center, center;
  background-repeat: no-repeat, no-repeat;
  color: var(--ink);
  overflow: hidden;
  break-inside: avoid;
  page-break-inside: avoid;
}
.card .shade {
  position: absolute; inset: 0;
  background: rgba(0,0,0,var(--shade));
}
.card .brand {
  position: absolute;
  white-space: nowrap;
  max-width: 97%;
  overflow: hidden;
  text-overflow: ellipsis;
}
.card .details {
  /* Package + price are never ellipsised: the font shrinks by length
     (inline size from cardHtml) and, at the minimum readable size, the
     line wraps instead of disappearing (audit F2). */
  position: absolute;
  white-space: normal;
  max-width: 97%;
  overflow: visible;
  overflow-wrap: break-word;
  line-height: 1.15;
}
.card .cred {
  /* Credentials are never clipped or ellipsised: the font shrinks by
     length (inline size from cardHtml) and, at the minimum readable
     size, the line wraps instead (audit B04). */
  position: absolute;
  white-space: normal;
  max-width: 97%;
  overflow: visible;
  overflow-wrap: anywhere;
  word-break: break-all;
  line-height: 1.15;
}
.card .brand {
  top: 8%; left: 50%;
  transform: translateX(-50%);
  text-align: center;
  font-size: 10pt; font-weight: 700;
  color: var(--brand-ink);
}
.card .cred {
  transform: translate(-50%, -50%);
  text-align: center;
  font-family: monospace;
  font-weight: 700;
  direction: ltr;
  unicode-bidi: isolate;
  color: var(--ink);
}
.card .user { left: var(--u-x); top: var(--u-y); font-size: var(--u-size); }
.card .pass { left: var(--p-x); top: var(--p-y); font-size: var(--p-size); }
.card .details {
  left: var(--d-x); top: var(--d-y);
  transform: translate(-50%, -50%);
  text-align: center;
  font-size: var(--d-size);
  color: var(--details-ink);
}
.single { display: flex; align-items: flex-start; justify-content: center; }
"""
    }
}
