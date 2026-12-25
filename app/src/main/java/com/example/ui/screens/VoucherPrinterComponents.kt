package com.example.ui.screens
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing
import com.example.ui.components.AppFeedback
import com.example.ui.components.ParallelBatchProgressBar
import com.example.ui.components.ParallelSessionSelector
import java.util.Locale
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Path as AndroidPath
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.Paint as AndroidPaint
import android.graphics.Rect as AndroidRect
import android.graphics.RectF as AndroidRectF
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.HotspotUser
import com.example.data.model.UserManagerUser
import com.example.feature.print.CardPrintLayout
import com.example.domain.cards.CredentialStrength
import com.example.feature.print.VoucherBackgroundStore
import com.example.feature.print.VoucherHtmlPdfExporter
import com.example.feature.print.VoucherHtmlPrinter
import com.example.feature.print.VoucherHtmlTemplate
import com.example.domain.cards.VoucherPrintPolicy
import com.example.feature.print.VoucherHtmlWebViews
import com.example.feature.print.VoucherRenderer
import com.example.ui.viewmodel.MikroTikViewModel
import com.example.ui.theme.Brand
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.UUID
import kotlin.math.roundToInt

@Composable
fun PrintVoucherCardItem(
    voucher: TempVoucher,
    theme: CardDesignTheme,
    customImageBitmap: Bitmap?,
    selectedProfilePrice: Int,
    usernameX: Float,
    usernameY: Float,
    passwordX: Float,
    passwordY: Float,
    detailsX: Float,
    detailsY: Float,
    usernameFontSize: Int,
    passwordFontSize: Int,
    detailsFontSize: Int,
    textDesignColor: Color,
    selectedProfile: String
) {
    val style = VoucherCardStyle(
        theme = theme,
        customBg = customImageBitmap,
        xUser = usernameX,
        yUser = usernameY,
        xPass = passwordX,
        yPass = passwordY,
        xDetails = detailsX,
        yDetails = detailsY,
        sizeUser = usernameFontSize,
        sizePass = passwordFontSize,
        sizeDetails = detailsFontSize,
        textColorArgb = textDesignColor.toArgb(),
        profileName = selectedProfile,
        profilePrice = selectedProfilePrice
        // No match-password flag in the style: both renderers derive the
        // password line from each card's actual credential (audit B04).
    )
    val bitmap = remember(voucher, style) {
        VoucherPrintRenderer.renderCardBitmap(voucher, style)
    }
    Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
fun PresetDesignItem(
    title: String,
    isSelected: Boolean,
    brush: Brush,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(width = 110.dp, height = 70.dp)
            .clip(RoundedCornerShape(Radii.sm))
            .background(brush)
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) Color(0xFF60A5FA) else Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(Radii.sm)
            )
            .clickable(enabled = enabled, role = androidx.compose.ui.semantics.Role.Button) { onClick() }
            .padding(Spacing.sm),
        contentAlignment = Alignment.BottomCenter
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (title == "الناصع الأبيض") Color.Black else Color.White,
            modifier = Modifier
                .background(
                    if (title == "الناصع الأبيض") Color.White.copy(alpha = 0.8f) else Color.Black.copy(
                        alpha = 0.4f
                    ), RoundedCornerShape(4.dp)
                )
                .padding(horizontal = Spacing.xs, vertical = 2.dp)
        )
    }
}


/* =========================================================================
   ONE RENDERER FOR PREVIEW + PRINT (P1 item 13)

   VoucherPrintRenderer draws a voucher card / sheet in PostScript points.
   The live preview, the sheet preview and the system-print job all call it
   with the same VoucherCardStyle and the same CardPrintLayout sheet, so
   preview and print cannot diverge. Text sizes are fixed points derived
   from the size sliders; printer DPI and device font scale never enter
   the geometry (the old dpi/160 factor inflated text x1.875 at 300dpi
   and x3.75 at 600dpi until it clipped).
   ========================================================================= */

/** Immutable style snapshot shared by preview and print. */
data class VoucherCardStyle(
    val theme: CardDesignTheme,
    val customBg: Bitmap?,
    val xUser: Float,
    val yUser: Float,
    val xPass: Float,
    val yPass: Float,
    val xDetails: Float,
    val yDetails: Float,
    val sizeUser: Int,
    val sizePass: Int,
    val sizeDetails: Int,
    val textColorArgb: Int,
    val profileName: String,
    val profilePrice: Int,
    /** Background-image dimming, same value HTML uses (B23/P-07). */
    val bgOverlayOpacity: Float = 0.35f
    // No match-password flag: the password line is derived per card from
    // the actual credential (audit B04).
)

object VoucherPrintRenderer {

    /** Gradient stops per theme — the same colours preview and print use. */
    /** Shared with the HTML style mapper so both renderers use identical colours. */
    fun gradientColors(theme: CardDesignTheme): IntArray = when (theme) {
        CardDesignTheme.CLASSIC_BLUE ->
            intArrayOf(0xFF0F2027.toInt(), 0xFF203A43.toInt(), 0xFF2C5364.toInt())
        CardDesignTheme.ROYAL_GOLD ->
            intArrayOf(0xFF141414.toInt(), 0xFF332010.toInt(), 0xFF141414.toInt())
        CardDesignTheme.SHINY_PURPLE ->
            intArrayOf(0xFF3F2B96.toInt(), 0xFFA8C0FF.toInt())
        CardDesignTheme.MINIMAL_WHITE ->
            intArrayOf(0xFFE2E8F0.toInt(), 0xFFF8FAFC.toInt())
        CardDesignTheme.CUSTOM_IMAGE ->
            intArrayOf(AndroidColor.DKGRAY, AndroidColor.GRAY)
    }

    /**
     * Draw one card inside [rect] (points). Fractional anchors and point
     * text sizes come from [style]; identical for bitmap preview and print.
     */
    fun drawCard(
        canvas: AndroidCanvas,
        rect: AndroidRectF,
        voucher: TempVoucher,
        style: VoucherCardStyle
    ) {
        val radius = minOf(10f, rect.height() * 0.09f)
        val saveCount = canvas.save()
        try {
            val clipPath = AndroidPath().apply {
                addRoundRect(rect, radius, radius, AndroidPath.Direction.CW)
            }
            canvas.clipPath(clipPath)

            val customBg = style.customBg
            if (style.theme == CardDesignTheme.CUSTOM_IMAGE && customBg != null) {
                // Centre-crop the custom image to the card aspect, exactly
                // as the preview bitmap shows it.
                val targetRatio = rect.width() / rect.height()
                val sourceRatio = customBg.width.toFloat() / customBg.height.toFloat()
                val srcRect = if (sourceRatio > targetRatio) {
                    val croppedWidth = (customBg.height * targetRatio).roundToInt()
                    val left = (customBg.width - croppedWidth) / 2
                    AndroidRect(left, 0, left + croppedWidth, customBg.height)
                } else {
                    val croppedHeight = (customBg.width / targetRatio).roundToInt()
                    val top = (customBg.height - croppedHeight) / 2
                    AndroidRect(0, top, customBg.width, top + croppedHeight)
                }
                canvas.drawBitmap(
                    customBg, srcRect, rect,
                    AndroidPaint().apply { isAntiAlias = true; isFilterBitmap = true }
                )
                canvas.drawRect(
                    rect,
                    AndroidPaint().apply {
                        color = VoucherPrintPolicy.overlayShadeArgb(style.bgOverlayOpacity)
                    }
                )
            } else {
                val bgPaint = AndroidPaint().apply {
                    isAntiAlias = true
                    shader = LinearGradient(
                        rect.left, rect.top, rect.right, rect.bottom,
                        gradientColors(style.theme), null, Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(rect, bgPaint)
            }

            val minimal = style.theme == CardDesignTheme.MINIMAL_WHITE
            fun textPaint(sizePt: Float, color: Int, monospace: Boolean = false) =
                AndroidPaint().apply {
                    isAntiAlias = true
                    textAlign = AndroidPaint.Align.CENTER
                    textSize = CardPrintLayout.printTextSizePt(sizePt)
                    this.color = color
                    isFakeBoldText = true
                    if (monospace) typeface = Typeface.MONOSPACE
                }

            // Centre-anchored text shrinks to the width available around
            // its anchor instead of being clipped at a card edge (long
            // prefix/profile names, off-centre anchors).
            fun availableWidth(anchorX: Float): Float =
                (2f * minOf(anchorX - rect.left, rect.right - anchorX) - 8f)
                    .coerceAtLeast(1f)

            fun fit(paint: AndroidPaint, text: String, anchorX: Float) {
                val maxW = availableWidth(anchorX)
                val measured = paint.measureText(text)
                if (measured > maxW) {
                    paint.textSize = (paint.textSize * maxW / measured)
                        .coerceAtLeast(VoucherHtmlTemplate.MIN_CREDENTIAL_FONT_PT)
                }
            }

            // A credential is never clipped: shrink to the minimum
            // readable size, then wrap onto two lines — the same rule as
            // the HTML template (audit B04). Longer than that is excluded
            // upstream by partitionPrintable.
            fun drawCredential(
                paint: AndroidPaint,
                text: String,
                anchorX: Float,
                anchorY: Float
            ) {
                fit(paint, text, anchorX)
                if (paint.measureText(text) <= availableWidth(anchorX)) {
                    canvas.drawText(
                        text, anchorX,
                        VoucherPrintPolicy.centredBaselineY(
                            anchorY, paint.fontMetrics.ascent, paint.fontMetrics.descent
                        ),
                        paint
                    )
                } else {
                    val mid = (text.length + 1) / 2
                    val lineHeight = paint.textSize * 1.15f
                    canvas.drawText(
                        text.substring(0, mid), anchorX,
                        anchorY - lineHeight / 2f - paint.fontMetrics.ascent, paint
                    )
                    canvas.drawText(
                        text.substring(mid), anchorX,
                        anchorY + lineHeight / 2f - paint.fontMetrics.ascent, paint
                    )
                }
            }

            val centerX = rect.left + rect.width() / 2f
            // Brand header
            val brandPaint = textPaint(
                10f,
                if (minimal) AndroidColor.BLACK else AndroidColor.WHITE
            )
            val brandTop = rect.top + rect.height() * 0.08f
            canvas.drawText(
                "شبكة NetCraft", centerX,
                brandTop - brandPaint.fontMetrics.ascent, brandPaint
            )

            // Username
            val inkArgb = VoucherPrintPolicy.readableInkArgb(
                style.textColorArgb, gradientColors(style.theme),
                hasBackgroundImage = style.theme == CardDesignTheme.CUSTOM_IMAGE && customBg != null
            )
            val userPaint = textPaint(style.sizeUser * 0.7f, inkArgb, monospace = true)
            val uX = rect.left + rect.width() * style.xUser
            val uY = rect.top + rect.height() * style.yUser
            drawCredential(userPaint, "U: ${voucher.username}", uX, uY)

            // Password: derived from the actual credential, never a UI
            // flag — a differing password always prints, an empty or
            // username-equal one never does (audit B04).
            if (VoucherHtmlTemplate.shouldShowPassword(
                    voucher.username, voucher.password
                )
            ) {
                val passPaint = textPaint(style.sizePass * 0.7f, inkArgb, monospace = true)
                val pX = rect.left + rect.width() * style.xPass
                val pY = rect.top + rect.height() * style.yPass
                drawCredential(passPaint, "P: ${voucher.password}", pX, pY)
            }

            // Profile + price, one currency source for every renderer.
            val detailsPaint = textPaint(
                style.sizeDetails * 0.7f,
                if (minimal) AndroidColor.DKGRAY else AndroidColor.WHITE
            )
            // No invented profile fallback (audit B03): blank stays blank
            // here and such cards are excluded from print/export upstream.
            val profile = voucher.profile
            val detailsText =
                "باقة: $profile | السعر: ${CardPrintLayout.formatPrice(style.profilePrice)}"
            val dX = rect.left + rect.width() * style.xDetails
            val dY = rect.top + rect.height() * style.yDetails
            fit(detailsPaint, detailsText, rect.left + rect.width() * style.xDetails)
            canvas.drawText(
                detailsText, dX,
                VoucherPrintPolicy.centredBaselineY(
                    dY, detailsPaint.fontMetrics.ascent, detailsPaint.fontMetrics.descent
                ),
                detailsPaint
            )
        } finally {
            canvas.restoreToCount(saveCount)
        }

        // Border last, unclipped.
        val borderPaint = AndroidPaint().apply {
            isAntiAlias = true
            // `this.` matters: the VoucherCardStyle parameter shadows Paint.style
            this.style = AndroidPaint.Style.STROKE
            strokeWidth = 0.75f
            this.color = if (style.theme == CardDesignTheme.MINIMAL_WHITE) {
                0x33000000
            } else {
                0x26FFFFFF
            }
        }
        canvas.drawRoundRect(rect, radius, radius, borderPaint)
    }

    /** Draw one sheet page; [layout] places every card. */
    fun drawPage(
        canvas: AndroidCanvas,
        vouchers: List<TempVoucher>,
        pageIndex: Int,
        layout: CardPrintLayout.Layout,
        style: VoucherCardStyle
    ) {
        val startIndex = pageIndex * layout.cardsPerPage
        if (startIndex >= vouchers.size || pageIndex < 0) return
        val endIndex = minOf(startIndex + layout.cardsPerPage, vouchers.size)
        val saveCount = canvas.save()
        try {
            if (canvas.width > 0 && canvas.height > 0) {
                canvas.scale(
                    canvas.width / layout.pageWidthPt,
                    canvas.height / layout.pageHeightPt
                )
            }
            for (slot in 0 until endIndex - startIndex) {
                val r = layout.cardRect(slot)
                drawCard(
                    canvas,
                    AndroidRectF(r.left, r.top, r.right, r.bottom),
                    vouchers[startIndex + slot],
                    style
                )
            }
        } finally {
            canvas.restoreToCount(saveCount)
        }
    }

    /** Single-card preview bitmap, drawn by [drawCard] at print proportions. */
    fun renderCardBitmap(
        voucher: TempVoucher,
        style: VoucherCardStyle,
        widthPx: Int = 900
    ): Bitmap {
        val heightPx = (widthPx / CardPrintLayout.VOUCHER_CARD_ASPECT).toInt().coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bitmap)
        // Reference card size in points at 3 columns on A4; scale to pixels
        // so text point sizes keep their printed proportion to the card.
        val reference = CardPrintLayout.computeVoucherSheet(columns = 3, cardsPerPageLimit = 12)
        canvas.scale(widthPx / reference.cardWidthPt, heightPx / reference.cardHeightPt)
        drawCard(
            canvas,
            AndroidRectF(0f, 0f, reference.cardWidthPt, reference.cardHeightPt),
            voucher,
            style
        )
        return bitmap
    }

    /** Whole-sheet A4 preview bitmap, drawn by [drawPage]. */
    fun renderPageBitmap(
        vouchers: List<TempVoucher>,
        columns: Int,
        cardsPerPageLimit: Int,
        style: VoucherCardStyle,
        scale: Float = 1.5f
    ): Bitmap {
        val layout = CardPrintLayout.computeVoucherSheet(columns, cardsPerPageLimit)
        val bitmap = Bitmap.createBitmap(
            (layout.pageWidthPt * scale).toInt().coerceAtLeast(1),
            (layout.pageHeightPt * scale).toInt().coerceAtLeast(1),
            Bitmap.Config.ARGB_8888
        )
        val canvas = AndroidCanvas(bitmap)
        canvas.drawColor(AndroidColor.WHITE)
        // drawPage scales layout points onto the canvas size, which already
        // includes `scale` pixels per point.
        drawPage(canvas, vouchers, 0, layout, style)
        return bitmap
    }
}

class VoucherPDFPrinter(
    private val context: Context,
    private val vouchers: List<TempVoucher>,
    private val style: VoucherCardStyle,
    private val cols: Int,
    private val cardsPerPage: Int
) {
    fun startPrintFlow() {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager == null) {
            AppFeedback.info("خدمة الطباعة غير متوفرة في هذا الجهاز!", long = true)
            return
        }
        if (vouchers.isEmpty()) {
            AppFeedback.info("لا توجد كروت مستهدفة للطباعة!", long = true)
            return
        }

        val printAdapter = object : PrintDocumentAdapter() {
            private var mPdfDocument: PrintedPdfDocument? = null
            private var layout: CardPrintLayout.Layout =
                CardPrintLayout.computeVoucherSheet(cols, cardsPerPage)
            private var mTotalPages = layout.pageCount(vouchers.size)

            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                mPdfDocument?.close()
                mPdfDocument = PrintedPdfDocument(context, newAttributes)
                // Resolve the sheet from the printer's media size and
                // minimum margins. Resolution/DPI is deliberately ignored:
                // the print canvas is in points, so text and geometry are
                // identical at 150/300/600 dpi.
                val media = newAttributes.mediaSize
                val margins = newAttributes.minMargins
                layout = if (media != null) {
                    CardPrintLayout.computeVoucherSheet(
                        columns = cols,
                        cardsPerPageLimit = cardsPerPage,
                        pageWidthPt = CardPrintLayout.milsToPt(
                            media.widthMils - (margins?.leftMils ?: 0) - (margins?.rightMils ?: 0)
                        ),
                        pageHeightPt = CardPrintLayout.milsToPt(
                            media.heightMils - (margins?.topMils ?: 0) - (margins?.bottomMils ?: 0)
                        )
                    )
                } else {
                    CardPrintLayout.computeVoucherSheet(cols, cardsPerPage)
                }
                mTotalPages = layout.pageCount(vouchers.size)

                val info = PrintDocumentInfo.Builder("NetCraft_Vouchers.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(mTotalPages)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                val pdfDocument = mPdfDocument
                if (pdfDocument == null) {
                    callback.onWriteFailed("تعذر إنشاء ملف الطباعة.")
                    return
                }
                try {
                    val requested = pages.filter { it.getStart() <= it.getEnd() }
                        .flatMap { r -> (r.getStart()..minOf(r.getEnd(), mTotalPages - 1)).toList() }
                        .filter { it in 0 until mTotalPages }
                        .distinct()
                        .sorted()
                        .ifEmpty { (0 until mTotalPages).toList() }

                    for (pageNumber in requested) {
                        if (cancellationSignal?.isCanceled == true) {
                            callback.onWriteCancelled()
                            return
                        }
                        val page = pdfDocument.startPage(pageNumber)
                        VoucherPrintRenderer.drawPage(
                            page.canvas, vouchers, pageNumber, layout, style
                        )
                        pdfDocument.finishPage(page)
                    }

                    FileOutputStream(destination.fileDescriptor).use { out ->
                        pdfDocument.writeTo(out)
                    }
                    callback.onWriteFinished(
                        requested.map { PageRange(it, it) }.toTypedArray()
                    )
                } catch (e: Exception) {
                    callback.onWriteFailed(e.localizedMessage)
                } finally {
                    pdfDocument.close()
                    mPdfDocument = null
                }
            }
        }

        // Request A4 with zero minimum margins so the printable area matches
        // the previewed sheet as closely as the printer allows.
        val attributes = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setMinMargins(PrintAttributes.Margins(0, 0, 0, 0))
            .build()
        printManager.print("NetCraft Cards", printAdapter, attributes)
    }
}

/** ARGB int -> "#RRGGBB" for the HTML template's validated colour variables. */
internal fun argbToHex(argb: Int): String =
    String.format(Locale.US, "#%06X", argb and 0xFFFFFF)

/**
 * Non-interactive HTML preview (single card or A4 sheet) in the hardened
 * WebView: JavaScript disabled, only the asset font is served. Reloads
 * only when the generated document actually changes.
 */
@Composable
internal fun VoucherHtmlPreview(html: String, modifier: Modifier = Modifier) {
    var webViewRef by remember { mutableStateOf<android.webkit.WebView?>(null) }
    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
            webViewRef = null
        }
    }
    AndroidView(
        factory = { ctx ->
            VoucherHtmlWebViews.create(ctx).also { webView ->
                webViewRef = webView
                webView.tag = html
                VoucherHtmlWebViews.loadHtml(webView, html)
            }
        },
        update = { webView ->
            if (webView.tag != html) {
                webView.tag = html
                VoucherHtmlWebViews.loadHtml(webView, html)
            }
        },
        modifier = modifier
    )
}

/* =========================================================================
   VOUCHER GENERATOR GAPS — pure policy (unit-tested, no Android state)

   Password mode is an explicit three-way choice: match the username, a
   separate alphanumeric password (existing behaviour), or a separate
   numeric-only password of 4/6/8 digits. Numeric strength is computed
   locally here (CredentialStrength is owned elsewhere and untouched):
   4 digits ~= 13.3 bits, 6 ~= 19.9, 8 ~= 26.6, and it feeds the same
   total-bits assessment, so the existing weak-credential confirmation
   applies to numeric passwords exactly as to the other modes.
   ========================================================================= */

/** How a generated voucher's password is chosen. */
enum class VoucherPasswordMode {
    MATCH_USERNAME,
    SEPARATE_ALPHANUMERIC,
    SEPARATE_NUMERIC
}

object VoucherPrinterPolicy {

    /** Hard cap for the username prefix, enforced at input time. */
    const val MAX_PREFIX_LENGTH: Int = 12

    /** Selectable lengths for a numeric-only separate password. */
    val NUMERIC_PASSWORD_LENGTHS: List<Int> = listOf(4, 6, 8)

    /** Ordered step headings shown by the screen (headings only; the
     *  underlying controls/state are not reordered). */
    val STEP_TITLES: List<String> = listOf(
        "الخطوة 1: الوضع والبروفايل",
        "الخطوة 2: التوليد",
        "الخطوة 3: التصميم",
        "الخطوة 4: التخطيط",
        "الخطوة 5: المعاينة",
        "الخطوة 6: الإضافة للسيرفر",
        "الخطوة 7: الطباعة / PDF"
    )

    /** Badge for a preview whose cards do not exist on the router yet. */
    const val PREVIEW_ONLY_BADGE: String = "معاينة فقط — لم تُنشأ بعد"

    fun previewBadge(pushedToRouter: Boolean): String =
        if (pushedToRouter) "كروت منشأة على السيرفر" else PREVIEW_ONLY_BADGE

    /**
     * Numeric-only password from [random] (a SecureRandom in production).
     * Leading zeros are kept: the result is always exactly [length] digits.
     */
    fun generateNumericPassword(
        length: Int,
        random: java.security.SecureRandom
    ): String {
        require(length in NUMERIC_PASSWORD_LENGTHS) {
            "Numeric password length must be one of $NUMERIC_PASSWORD_LENGTHS"
        }
        return buildString(length) {
            repeat(length) { append('0' + random.nextInt(10)) }
        }
    }

    /** Entropy of a uniformly random numeric password of [length] digits. */
    fun numericPasswordBits(length: Int): Double =
        CredentialStrength.entropyBits(10, length)

    /**
     * Total credential strength for any password mode. The numeric mode's
     * own bits replace the alphanumeric separate-password bits, so a
     * 4-digit password (~13.3 bits) with sequential names stays far below
     * the recommended floor and triggers the existing confirmation.
     */
    fun assess(
        sequential: Boolean,
        usernameLength: Int,
        passwordMode: VoucherPasswordMode,
        numericPasswordLength: Int
    ): CredentialStrength.Assessment {
        val usernameBits = if (sequential) {
            0.0
        } else {
            CredentialStrength.entropyBits(
                CredentialStrength.ALPHANUMERIC_POOL.length, usernameLength
            )
        }
        val passwordBits = when (passwordMode) {
            VoucherPasswordMode.MATCH_USERNAME -> 0.0
            VoucherPasswordMode.SEPARATE_ALPHANUMERIC ->
                CredentialStrength.entropyBits(
                    CredentialStrength.ALPHANUMERIC_POOL.length,
                    CredentialStrength.SEPARATE_PASSWORD_LENGTH
                )
            VoucherPasswordMode.SEPARATE_NUMERIC ->
                numericPasswordBits(numericPasswordLength)
        }
        return CredentialStrength.Assessment(
            usernameBits = usernameBits,
            passwordBits = passwordBits,
            totalBits = usernameBits + passwordBits,
            sequential = sequential,
            passwordEqualsUsername =
                passwordMode == VoucherPasswordMode.MATCH_USERNAME,
            coreLength = if (sequential) 0 else usernameLength
        )
    }

    /**
     * Weak-credential warning for the confirmation dialog, or null when
     * strong enough. For a numeric password the warning names its own
     * digit count and bits so the operator sees why it is weak.
     */
    fun weakWarningAr(
        assessment: CredentialStrength.Assessment,
        passwordMode: VoucherPasswordMode,
        numericPasswordLength: Int
    ): String? {
        val warning = assessment.warningAr() ?: return null
        if (passwordMode != VoucherPasswordMode.SEPARATE_NUMERIC) return warning
        val bits = String.format(Locale.US, "%.1f", numericPasswordBits(numericPasswordLength))
        return warning +
            " كلمة المرور الرقمية $numericPasswordLength أرقام فقط (~$bits بت) " +
            "قابلة للتخمين السريع إن عُرف اسم المستخدم."
    }

    /**
     * Nominal last sequence number for display, or null when there is
     * nothing to show (quantity 0 or a non-positive start). Computed in
     * Long so a large start cannot wrap around. This is nominal only:
     * generation skips names already occupied on the router, so the
     * actual last number can exceed the displayed one.
     */
    fun displayedSequenceEnd(startSeqNum: Int, quantity: Int): Long? =
        if (startSeqNum < 1 || quantity < 1) {
            null
        } else {
            startSeqNum.toLong() + quantity - 1L
        }

    /** A sequential batch needs a positive start that cannot overflow Int. */
    fun isValidSequenceStart(startSeqNum: Int, quantity: Int): Boolean =
        displayedSequenceEnd(startSeqNum, quantity)
            ?.let { it <= Int.MAX_VALUE } == true

    /** Result of applying the prefix length cap to raw input. */
    data class PrefixInput(val value: String, val truncated: Boolean)

    /** Cap prefix input at [MAX_PREFIX_LENGTH] chars, flagging truncation. */
    fun limitPrefixInput(raw: String): PrefixInput =
        if (raw.length <= MAX_PREFIX_LENGTH) {
            PrefixInput(raw, truncated = false)
        } else {
            PrefixInput(raw.take(MAX_PREFIX_LENGTH), truncated = true)
        }

    /**
     * True when a saved background image exists but another template is
     * currently selected, so the operator can re-select the saved image
     * without reopening the picker.
     */
    fun canReselectSavedBackground(
        savedBackgroundReady: Boolean,
        designTheme: CardDesignTheme
    ): Boolean =
        savedBackgroundReady && designTheme != CardDesignTheme.CUSTOM_IMAGE
}
