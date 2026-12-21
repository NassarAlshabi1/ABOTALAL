package com.example.feature.print

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import com.example.domain.cards.VoucherPrintPolicy

/**
 * Pure validation/sizing rules for the imported print-template background
 * image, kept Android-free so every limit is unit testable on the JVM
 * (see VoucherBackgroundPolicyTest). [VoucherBackgroundStore] applies them
 * around the actual decode/encode work.
 *
 * Sizing rationale: the printed card is ~57x38mm. 1024x683px is ~450dpi at
 * that size — sharper than the printer — while a quality-stepped JPEG of it
 * stays small enough to embed once per HTML document as a data URI and to
 * keep PDF parts reasonable when the same image repeats on every card.
 */
object VoucherBackgroundPolicy {

    /** Reject absurd inputs before any decode allocates memory. */
    const val MAX_INPUT_BYTES: Long = 15L * 1024 * 1024
    const val MAX_DIMENSION_PX: Int = 8000
    const val MAX_PIXELS: Long = 40_000_000L

    /** Stored (optimised) image bounds. */
    const val TARGET_WIDTH_PX: Int = 1024
    const val TARGET_HEIGHT_PX: Int = 683
    const val MAX_STORED_BYTES: Int = 220_000

    /** Cache thumbnail width for previews (the durable copy is in filesDir). */
    const val THUMB_WIDTH_PX: Int = 320

    /** Card aspect the background is centre-cropped to (CSS cover parity). */
    const val CARD_ASPECT: Float = CardPrintLayout.VOUCHER_CARD_ASPECT

    val ALLOWED_MIME_TYPES: Set<String> = setOf("image/jpeg", "image/png", "image/webp")

    /** JPEG quality ladder tried until the stored file fits the byte cap. */
    val QUALITY_STEPS: List<Int> = listOf(85, 75, 65, 55, 45)

    enum class Rejection(val messageAr: String) {
        UNSUPPORTED_TYPE("نوع الصورة غير مدعوم. اختر صورة JPG أو PNG أو WebP."),
        TOO_LARGE_BYTES("حجم الصورة كبير جداً (الحد 15 ميغابايت). اختر صورة أصغر."),
        TOO_LARGE_DIMENSIONS("أبعاد الصورة كبيرة جداً. اختر صورة بأبعاد أصغر."),
        CORRUPT("تعذّرت قراءة الصورة؛ قد تكون تالفة. اختر صورة أخرى.")
    }

    /**
     * Validate picker metadata + decoded bounds. [sizeBytes] may be null
     * when the provider does not report it; dimension/pixel caps still
     * bound the decode, and the stored output is capped regardless.
     */
    fun validate(mimeType: String?, sizeBytes: Long?, widthPx: Int, heightPx: Int): Rejection? {
        if (mimeType != null && mimeType.lowercase() !in ALLOWED_MIME_TYPES) {
            return Rejection.UNSUPPORTED_TYPE
        }
        if (sizeBytes != null && sizeBytes > MAX_INPUT_BYTES) {
            return Rejection.TOO_LARGE_BYTES
        }
        if (widthPx <= 0 || heightPx <= 0) return Rejection.CORRUPT
        if (widthPx > MAX_DIMENSION_PX || heightPx > MAX_DIMENSION_PX) {
            return Rejection.TOO_LARGE_DIMENSIONS
        }
        if (widthPx.toLong() * heightPx.toLong() > MAX_PIXELS) {
            return Rejection.TOO_LARGE_DIMENSIONS
        }
        return null
    }

    /**
     * Power-of-two BitmapFactory sample size: the largest subsampling that
     * still leaves both dimensions >= the target, so the full-resolution
     * bitmap is never allocated for a huge photo.
     */
    fun sampleSize(srcWidthPx: Int, srcHeightPx: Int, targetWidthPx: Int, targetHeightPx: Int): Int {
        var sample = 1
        while (srcWidthPx / (sample * 2) >= targetWidthPx &&
            srcHeightPx / (sample * 2) >= targetHeightPx
        ) {
            sample *= 2
        }
        return sample
    }

    data class CropRect(val left: Int, val top: Int, val width: Int, val height: Int)

    /** Centre crop to the card aspect (the same region CSS `cover` shows). */
    fun cropRect(srcWidthPx: Int, srcHeightPx: Int, aspect: Float = CARD_ASPECT): CropRect {
        val srcAspect = srcWidthPx.toFloat() / srcHeightPx.coerceAtLeast(1)
        return if (srcAspect > aspect) {
            val width = (srcHeightPx * aspect).roundToInt().coerceIn(1, srcWidthPx)
            CropRect(left = (srcWidthPx - width) / 2, top = 0, width = width, height = srcHeightPx)
        } else {
            val height = (srcWidthPx / aspect).roundToInt().coerceIn(1, srcHeightPx)
            CropRect(left = 0, top = (srcHeightPx - height) / 2, width = srcWidthPx, height = height)
        }
    }

    /**
     * Final stored size for a cropped source: fit inside
     * [TARGET_WIDTH_PX]x[TARGET_HEIGHT_PX], never upscale a small image.
     */
    fun targetSize(croppedWidthPx: Int, croppedHeightPx: Int): Pair<Int, Int> {
        val scale = min(
            TARGET_WIDTH_PX.toFloat() / croppedWidthPx.coerceAtLeast(1),
            TARGET_HEIGHT_PX.toFloat() / croppedHeightPx.coerceAtLeast(1)
        ).coerceAtMost(1f)
        return max(1, (croppedWidthPx * scale).roundToInt()) to
            max(1, (croppedHeightPx * scale).roundToInt())
    }

    /**
     * Overlay (shade) opacity the UI may store: readable but not opaque.
     * NaN-safe (a NaN slider value previously propagated into the CSS
     * shade and corrupted it, audit P-23); one clamp for HTML and Canvas.
     */
    fun clampOverlay(opacity: Float): Float =
        VoucherPrintPolicy.clampOverlayOpacity(opacity)

    /** Base64 length of [byteCount] bytes, for the data-URI size contract. */
    fun base64Length(byteCount: Int): Int = ((byteCount + 2) / 3) * 4

    /** True when a stored file of [byteCount] bytes may be embedded as-is. */
    fun fitsDataUriCap(byteCount: Int): Boolean =
        byteCount in 1..MAX_STORED_BYTES &&
            base64Length(byteCount) + "data:image/jpeg;base64,".length <=
            VoucherHtmlTemplate.MAX_BACKGROUND_DATA_URI_CHARS

    /**
     * First free variant of [desiredName]: itself, else `name_2.ext`,
     * `name_3.ext`, … so an export never silently overwrites an earlier
     * PDF in Downloads. [existingNames] is the caller's directory listing.
     */
    fun uniqueFileName(desiredName: String, existingNames: Set<String>): String {
        if (desiredName !in existingNames) return desiredName
        val dot = desiredName.lastIndexOf('.')
        val stem = if (dot > 0) desiredName.substring(0, dot) else desiredName
        val ext = if (dot > 0) desiredName.substring(dot) else ""
        var n = 2
        while (true) {
            val candidate = "${stem}_$n$ext"
            if (candidate !in existingNames) return candidate
            n++
        }
    }
}
