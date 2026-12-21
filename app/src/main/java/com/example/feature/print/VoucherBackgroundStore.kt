package com.example.feature.print

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

/** Which renderer the voucher path uses; HTML is the default, Canvas the fallback. */
enum class VoucherRenderer { HTML, CANVAS }

/**
 * Durable storage for the imported print-template background image plus the
 * template preferences (renderer choice, overlay shade) that must survive
 * closing the app.
 *
 * Storage decision: the optimised image lives in `filesDir/voucher_template/`
 * (app-private, durable), NOT only in `cacheDir` as first requested —
 * Android may purge the cache at any time, which would silently lose the
 * operator's template. A small preview thumbnail is kept in `cacheDir`
 * where purging is harmless; it is regenerated from the durable copy.
 *
 * Import pipeline (all limits in [VoucherBackgroundPolicy]):
 * bounds-decode first (no full bitmap), validate type/size/dimensions,
 * read EXIF orientation, decode subsampled, apply orientation, centre-crop
 * to the card aspect, scale to print resolution, re-encode as JPEG with a
 * quality ladder under the byte cap. Re-encoding strips EXIF/GPS metadata.
 * The write is atomic (temp file + rename), so a failed import never
 * destroys the previous background.
 *
 * A missing/corrupt stored file is a normal state, not a crash: [state]
 * reports it and callers fall back to the gradient with a notice.
 */
class VoucherBackgroundStore(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val durableDir = File(appContext.filesDir, "voucher_template")
    private val backgroundFile = File(durableDir, "background.jpg")
    private val thumbnailFile = File(appContext.cacheDir, "voucher_template/thumb.jpg")

    enum class State { NONE, READY, MISSING_OR_CORRUPT }

    data class Imported(val widthPx: Int, val heightPx: Int, val storedBytes: Int)

    sealed interface ImportResult {
        data class Success(val imported: Imported) : ImportResult
        data class Rejected(val messageAr: String) : ImportResult
    }

    // ---- preferences -------------------------------------------------------

    fun renderer(): VoucherRenderer =
        if (prefs.getString(KEY_RENDERER, null) == VoucherRenderer.CANVAS.name) {
            VoucherRenderer.CANVAS
        } else {
            VoucherRenderer.HTML
        }

    fun setRenderer(renderer: VoucherRenderer) {
        prefs.edit().putString(KEY_RENDERER, renderer.name).apply()
    }

    fun overlayOpacity(): Float =
        VoucherBackgroundPolicy.clampOverlay(prefs.getFloat(KEY_OVERLAY, 0.35f))

    fun setOverlayOpacity(opacity: Float) {
        prefs.edit()
            .putFloat(KEY_OVERLAY, VoucherBackgroundPolicy.clampOverlay(opacity))
            .apply()
    }

    // ---- state / loading ---------------------------------------------------

    fun state(): State {
        if (!prefs.getBoolean(KEY_BG_PRESENT, false)) return State.NONE
        if (!backgroundFile.isFile || backgroundFile.length() == 0L) {
            return State.MISSING_OR_CORRUPT
        }
        if (backgroundFile.length() > VoucherBackgroundPolicy.MAX_STORED_BYTES) {
            return State.MISSING_OR_CORRUPT
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(backgroundFile.absolutePath, bounds)
        return if (bounds.outWidth > 0 && bounds.outHeight > 0) {
            State.READY
        } else {
            State.MISSING_OR_CORRUPT
        }
    }

    /** Decoded stored background for the Canvas fallback / previews, or null. */
    fun loadBitmap(): Bitmap? {
        if (state() != State.READY) return null
        return runCatching { BitmapFactory.decodeFile(backgroundFile.absolutePath) }
            .getOrNull()
    }

    // Guarded by STORE_LOCK; @Volatile so the fast-path read is safe.
    @Volatile
    private var cachedDataUri: Pair<String, String>? = null // file stamp -> uri

    /**
     * `data:image/jpeg;base64,…` of the stored image for embedding once in
     * the HTML template's CSS variable. The WebView never gets file access;
     * this capped in-memory copy is the only route the image takes.
     */
    fun loadDataUri(): String? {
        if (state() != State.READY) return null
        // Serialised with import/remove so the stamp, the bytes read and
        // the cache entry can never describe different generations of
        // the file (audit P-23: cachedDataUri was not thread-safe).
        synchronized(STORE_LOCK) {
            val stamp = "${backgroundFile.lastModified()}:${backgroundFile.length()}"
            cachedDataUri?.let { (cachedStamp, uri) ->
                if (cachedStamp == stamp) return uri
            }
            val bytes = runCatching { backgroundFile.readBytes() }.getOrNull()
                ?: return null
            if (!VoucherBackgroundPolicy.fitsDataUriCap(bytes.size)) return null
            val uri = "data:image/jpeg;base64," +
                Base64.encodeToString(bytes, Base64.NO_WRAP)
            // The template re-validates shape/size before embedding.
            val safe = VoucherHtmlTemplate.safeBackgroundDataUri(uri) ?: return null
            cachedDataUri = stamp to safe
            return safe
        }
    }

    fun remove() {
        synchronized(STORE_LOCK) {
            runCatching { backgroundFile.delete() }
            runCatching { thumbnailFile.delete() }
            cachedDataUri = null
            prefs.edit().putBoolean(KEY_BG_PRESENT, false).apply()
        }
    }

    // ---- import --------------------------------------------------------------

    /**
     * Import the picked image. Blocking IO/decode work — call from a
     * background dispatcher. Never throws for bad input; rejections carry
     * an Arabic message for the UI.
     */
    fun importFrom(uri: Uri): ImportResult {
        val resolver = appContext.contentResolver
        val mimeType = runCatching { resolver.getType(uri) }.getOrNull()
        val sizeBytes = querySize(uri)

        // 1) Bounds only: dimensions without allocating the bitmap.
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val boundsOk = runCatching {
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            bounds.outWidth > 0 && bounds.outHeight > 0
        }.getOrDefault(false)
        if (!boundsOk) {
            return ImportResult.Rejected(
                VoucherBackgroundPolicy.Rejection.CORRUPT.messageAr
            )
        }
        // The decoder's own MIME is more trustworthy than the provider's.
        val rejection = VoucherBackgroundPolicy.validate(
            mimeType = bounds.outMimeType ?: mimeType,
            sizeBytes = sizeBytes,
            widthPx = bounds.outWidth,
            heightPx = bounds.outHeight
        )
        if (rejection != null) return ImportResult.Rejected(rejection.messageAr)

        // 2) EXIF orientation (read before re-encode strips it).
        val orientation = runCatching {
            resolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        // 3) Subsampled decode: a 40MP photo never lands in memory whole.
        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = VoucherBackgroundPolicy.sampleSize(
                bounds.outWidth, bounds.outHeight,
                VoucherBackgroundPolicy.TARGET_WIDTH_PX,
                VoucherBackgroundPolicy.TARGET_HEIGHT_PX
            )
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = runCatching {
            resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOptions)
            }
        }.getOrNull() ?: return ImportResult.Rejected(
            VoucherBackgroundPolicy.Rejection.CORRUPT.messageAr
        )

        var working = applyOrientation(decoded, orientation)
        if (working !== decoded) decoded.recycle()

        // 4) Centre-crop to the card aspect, then scale to print size.
        val crop = VoucherBackgroundPolicy.cropRect(working.width, working.height)
        val cropped = Bitmap.createBitmap(
            working, crop.left, crop.top, crop.width, crop.height
        )
        if (cropped !== working) working.recycle()
        val (targetW, targetH) = VoucherBackgroundPolicy.targetSize(crop.width, crop.height)
        var scaled = if (cropped.width == targetW && cropped.height == targetH) {
            cropped
        } else {
            Bitmap.createScaledBitmap(cropped, targetW, targetH, true).also {
                if (it !== cropped) cropped.recycle()
            }
        }

        // 5) JPEG quality ladder under the byte cap; downscale if needed.
        var encoded: ByteArray? = null
        var attempts = 0
        while (encoded == null && attempts < 4) {
            for (quality in VoucherBackgroundPolicy.QUALITY_STEPS) {
                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                val bytes = out.toByteArray()
                if (bytes.size <= VoucherBackgroundPolicy.MAX_STORED_BYTES) {
                    encoded = bytes
                    break
                }
            }
            if (encoded == null) {
                val smaller = Bitmap.createScaledBitmap(
                    scaled,
                    max(1, (scaled.width * 0.75f).roundToInt()),
                    max(1, (scaled.height * 0.75f).roundToInt()),
                    true
                )
                if (smaller !== scaled) scaled.recycle()
                scaled = smaller
                attempts++
            }
        }
        val finalBytes = encoded ?: run {
            scaled.recycle()
            return ImportResult.Rejected(
                "تعذّر ضغط الصورة ضمن الحد المسموح. اختر صورة أبسط أو أصغر."
            )
        }
        val result = Imported(scaled.width, scaled.height, finalBytes.size)

        // 6) Atomic durable write + cache thumbnail + preference
        // reference, serialised across store instances (audit P-23):
        // a unique temp file per import (the old fixed
        // "background.jpg.tmp" let concurrent imports truncate each
        // other), fsync before rename, and rename-only publish — the
        // old copyTo fallback truncated the previous background in
        // place, so a crash mid-copy destroyed it. A failed publish
        // now leaves the previous background untouched.
        val written = synchronized(STORE_LOCK) {
            runCatching {
                durableDir.mkdirs()
                val tmp = File.createTempFile("background-", ".tmp", durableDir)
                try {
                    FileOutputStream(tmp).use { out ->
                        out.write(finalBytes)
                        out.flush()
                        out.fd.sync()
                    }
                    if (!tmp.renameTo(backgroundFile)) {
                        throw java.io.IOException("تعذّر نشر صورة الخلفية")
                    }
                } finally {
                    if (tmp.exists()) tmp.delete()
                }
                writeThumbnail(scaled)
                cachedDataUri = null
                prefs.edit()
                    .putBoolean(KEY_BG_PRESENT, true)
                    .putLong(KEY_BG_UPDATED_AT, System.currentTimeMillis())
                    .apply()
                true
            }.getOrDefault(false)
        }
        scaled.recycle()
        if (!written) {
            return ImportResult.Rejected("تعذّر حفظ الصورة في تخزين التطبيق.")
        }
        return ImportResult.Success(result)
    }

    private fun writeThumbnail(source: Bitmap) {
        runCatching {
            thumbnailFile.parentFile?.mkdirs()
            val scale = VoucherBackgroundPolicy.THUMB_WIDTH_PX.toFloat() / source.width
            val thumb = if (scale >= 1f) {
                source
            } else {
                Bitmap.createScaledBitmap(
                    source,
                    VoucherBackgroundPolicy.THUMB_WIDTH_PX,
                    max(1, (source.height * scale).roundToInt()),
                    true
                )
            }
            // Unique temp + rename, like the durable copy: a concurrent
            // import must not truncate the thumbnail mid-write.
            val tmp = File.createTempFile(
                "thumb-", ".tmp", thumbnailFile.parentFile
            )
            try {
                FileOutputStream(tmp).use {
                    thumb.compress(Bitmap.CompressFormat.JPEG, 70, it)
                }
                if (!tmp.renameTo(thumbnailFile)) tmp.delete()
            } finally {
                if (tmp.exists()) tmp.delete()
            }
            if (thumb !== source) thumb.recycle()
        }
    }

    private fun querySize(uri: Uri): Long? = runCatching {
        appContext.contentResolver.query(
            uri, arrayOf(OpenableColumns.SIZE), null, null, null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (index >= 0 && !cursor.isNull(index)) cursor.getLong(index) else null
            } else {
                null
            }
        }
    }.getOrNull()

    /** Apply an EXIF orientation (rotate/flip) so the stored image is upright. */
    private fun applyOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f); matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f); matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            else -> return bitmap
        }
        return runCatching {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }.getOrDefault(bitmap)
    }

    private companion object {
        /**
         * One lock for every store instance (the screen recreates the
         * store): import publish, remove and the data-URI cache are
         * serialised against each other, never against decode work.
         */
        val STORE_LOCK = Any()

        const val PREFS_NAME = "voucher_template_prefs"
        const val KEY_BG_PRESENT = "background_present"
        const val KEY_BG_UPDATED_AT = "background_updated_at"
        const val KEY_OVERLAY = "background_overlay_opacity"
        const val KEY_RENDERER = "voucher_renderer"
    }
}
