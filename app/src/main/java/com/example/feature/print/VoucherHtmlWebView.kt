package com.example.feature.print

import com.example.core.common.AppDispatchers

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintJob
import android.print.PrintManager
import android.provider.MediaStore
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.content.FileProvider
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Hardened WebView rendering for the HTML voucher template, plus the two
 * output routes built on it: system print and sequential PDF export to
 * Downloads.
 *
 * Hardening (defence in depth with the template's escaping + CSP):
 * - JavaScript is disabled outright; the template contains none.
 * - File/content access and DOM storage are disabled; mixed content is
 *   never allowed; navigation is always blocked.
 * - Every request is intercepted: the ONLY resource served is the Cairo
 *   font from app assets on the fake asset host; everything else gets a
 *   403 empty response, so no network or device file can be reached even
 *   if a value somehow produced a URL. (Intercept-all is used instead of
 *   `blockNetworkLoads` so the local font is served deterministically.)
 * - The background image arrives as a capped data URI inside the document;
 *   the WebView is never given a path into device storage.
 *
 * Batch contract: documents hold at most
 * [VoucherHtmlTemplate.MAX_PAGES_PER_DOCUMENT] pages. Print runs one
 * system job per document, sequentially. Export renders one document at a
 * time to a PDF part in Downloads (`…_part1of3.pdf` when a batch needs
 * several), reporting progress and honouring cancellation between parts;
 * completed parts are kept and reported on cancel/failure. File names are
 * made unique against the existing Downloads listing, never overwritten
 * silently.
 */
object VoucherHtmlWebViews {

    private const val FONT_ASSET_PATH = "fonts/cairo.ttf"
    private const val BASE_URL = "https://${VoucherHtmlTemplate.ASSET_HOST}/"

    /** Create a WebView with the voucher hardening applied. Main thread only. */
    fun create(context: Context, onPageFinished: (() -> Unit)? = null): WebView {
        val webView = WebView(context)
        with(webView.settings) {
            javaScriptEnabled = false
            domStorageEnabled = false
            @Suppress("DEPRECATION")
            databaseEnabled = false
            allowFileAccess = false
            allowContentAccess = false
            @Suppress("DEPRECATION")
            allowFileAccessFromFileURLs = false
            @Suppress("DEPRECATION")
            allowUniversalAccessFromFileURLs = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            // Preview documents carry a viewport width; fit them to screen.
            useWideViewPort = true
            loadWithOverviewMode = true
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
        }
        webView.isVerticalScrollBarEnabled = false
        webView.isHorizontalScrollBarEnabled = false
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean = true // no navigation, ever

            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse {
                val url = request?.url
                val isFont = url != null &&
                    url.scheme == "https" &&
                    url.host == VoucherHtmlTemplate.ASSET_HOST &&
                    url.path == "/$FONT_ASSET_PATH"
                if (isFont) {
                    val stream = runCatching {
                        context.assets.open(FONT_ASSET_PATH)
                    }.getOrNull()
                    if (stream != null) {
                        return WebResourceResponse("font/ttf", null, stream).apply {
                            responseHeaders = mapOf("Cache-Control" to "max-age=86400")
                        }
                    }
                }
                return WebResourceResponse(
                    "text/plain", "utf-8", ByteArrayInputStream(ByteArray(0))
                ).apply { setStatusCodeAndReasonPhrase(403, "Forbidden") }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                onPageFinished?.invoke()
            }
        }
        return webView
    }

    fun loadHtml(webView: WebView, html: String) {
        webView.loadDataWithBaseURL(BASE_URL, html, "text/html", "utf-8", null)
    }
}

/** A4, zero margins: the template's @page + sheet padding own the geometry. */
private fun voucherPrintAttributes(): PrintAttributes =
    PrintAttributes.Builder()
        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
        .setMinMargins(PrintAttributes.Margins(0, 0, 0, 0))
        .setResolution(PrintAttributes.Resolution("300dpi", "300dpi", 300, 300))
        .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
        .build()

/**
 * System print for the HTML path (the dialog also offers "Save as PDF").
 * Batches beyond one document print as sequential jobs: the next dialog
 * opens after the previous job completes; cancelling stops the queue.
 */
object VoucherHtmlPrinter {

    // Strong references while a queue is active so the WebView/adapter are
    // not collected under the print framework.
    private var activeWebView: WebView? = null
    private var activeJob: PrintJob? = null

    /**
     * Single-print guard (audit P-11/B20): a second print request while a
     * queue is active is refused with a message instead of destroying the
     * first queue's WebView and interleaving its callbacks (double-tap on
     * the print button was enough to trigger that).
     */
    private val busy = AtomicBoolean(false)

    /** True while a print queue is active; UI can disable its button. */
    fun isPrinting(): Boolean = busy.get()

    fun print(
        context: Context,
        cards: List<VoucherHtmlTemplate.Card>,
        style: VoucherHtmlTemplate.Style,
        jobName: String,
        onNotice: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!busy.compareAndSet(false, true)) {
            onError("طباعة جارية الآن؛ انتظر انتهاءها أو إلغاءها قبل بدء طباعة أخرى.")
            return
        }
        try {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            if (printManager == null) {
                finishQueue()
                onError("خدمة الطباعة غير متوفرة في هذا الجهاز!")
                return
            }
            if (cards.isEmpty()) {
                finishQueue()
                onError("لا توجد كروت مستهدفة للطباعة!")
                return
            }
            // Extreme grid: refuse here too, not only in the screen gate,
            // so no caller can print a millimetre-scale unreadable card.
            if (VoucherHtmlTemplate.gridBelowHardMinimum(style)) {
                finishQueue()
                onError(
                    VoucherHtmlTemplate.gridWarning(style)
                        ?: "مقاس الكرت أصغر من الحد الأدنى المقروء."
                )
                return
            }
            VoucherHtmlTemplate.gridWarning(style)?.let { onNotice(it) }
            // Chunk the cards now, but render each document only when its
            // turn comes: building every document up front duplicated the
            // background data URI in memory for the whole batch (P-11).
            val chunks = VoucherHtmlTemplate.chunkIntoDocuments(cards, style)
            if (chunks.size > 1) {
                onNotice(
                    "الدفعة كبيرة: ستُطبع على ${chunks.size} أجزاء متتابعة " +
                        "(حتى ${VoucherHtmlTemplate.MAX_PAGES_PER_DOCUMENT} صفحات في الجزء) " +
                        "لحماية الذاكرة. أكّد كل جزء من حوار الطباعة."
                )
            }
            printNext(context, printManager, chunks, style, 0, jobName, onNotice, onError)
        } catch (e: Exception) {
            finishQueue()
            onError("تعذّر بدء الطباعة: ${e.localizedMessage ?: "خطأ غير معروف"}")
        }
    }

    private fun printNext(
        context: Context,
        printManager: PrintManager,
        chunks: List<List<List<VoucherHtmlTemplate.Card>>>,
        style: VoucherHtmlTemplate.Style,
        index: Int,
        jobName: String,
        onNotice: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (index >= chunks.size) {
            finishQueue()
            return
        }
        // Render this chunk's document on demand (see print()).
        val html = try {
            VoucherHtmlTemplate.renderDocument(chunks[index], style)
        } catch (e: Exception) {
            finishQueue()
            onError("تعذّر تجهيز مستند الطباعة: ${e.localizedMessage ?: "خطأ غير معروف"}")
            return
        }
        val handler = Handler(Looper.getMainLooper())
        val pageSeen = AtomicBoolean(false)
        val settled = AtomicBoolean(false)
        // Timeout for onPageFinished + visual-state: without it a page
        // that never finishes held the queue (and the Activity context)
        // forever with no message (audit P-11).
        val timeout = Runnable {
            if (settled.compareAndSet(false, true)) {
                activeWebView?.stopLoading()
                finishQueue()
                onError(
                    "انتهت مهلة تجهيز صفحة الطباعة (${PAGE_TIMEOUT_MS / 1000} ثانية)؛ " +
                        "لم تُطبع الأجزاء المتبقية."
                )
            }
        }
        lateinit var webView: WebView
        webView = VoucherHtmlWebViews.create(context) {
            if (!pageSeen.compareAndSet(false, true)) return@create
            // Page laid out: hand it to the print framework.
            webView.postVisualStateCallback(1L, object : WebView.VisualStateCallback() {
                override fun onComplete(requestId: Long) {
                    if (!settled.compareAndSet(false, true)) return
                    handler.removeCallbacks(timeout)
                    val adapter = webView.createPrintDocumentAdapter(
                        if (chunks.size > 1) "$jobName (${index + 1}/${chunks.size})"
                        else jobName
                    )
                    val job = runCatching {
                        printManager.print(jobName, adapter, voucherPrintAttributes())
                    }.getOrNull()
                    if (job == null) {
                        finishQueue()
                        onError("تعذّر بدء الطباعة.")
                        return
                    }
                    activeJob = job
                    awaitJob(job) { completed ->
                        if (completed) {
                            printNext(
                                context, printManager, chunks, style, index + 1,
                                jobName, onNotice, onError
                            )
                        } else {
                            if (chunks.size > 1) {
                                onNotice("أُلغيت الطباعة؛ لم تُطبع الأجزاء المتبقية.")
                            }
                            finishQueue()
                        }
                    }
                }
            })
        }
        activeWebView?.destroy()
        activeWebView = webView
        // Give the off-screen view an A4-ish size so layout is final.
        webView.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(794, android.view.View.MeasureSpec.EXACTLY),
            android.view.View.MeasureSpec.makeMeasureSpec(1123, android.view.View.MeasureSpec.EXACTLY)
        )
        webView.layout(0, 0, 794, 1123)
        handler.postDelayed(timeout, PAGE_TIMEOUT_MS)
        VoucherHtmlWebViews.loadHtml(webView, html)
    }

    /** Release the queue and the single-print guard; every exit path. */
    private fun finishQueue() {
        activeWebView?.destroy()
        activeWebView = null
        activeJob = null
        busy.set(false)
    }

    /** PrintJob has no completion callback; poll its state on the main loop. */
    private fun awaitJob(job: PrintJob, onDone: (completed: Boolean) -> Unit) {
        val handler = Handler(Looper.getMainLooper())
        val startedAt = System.currentTimeMillis()
        fun poll() {
            when {
                job.isCompleted -> onDone(true)
                job.isCancelled || job.isFailed -> onDone(false)
                // A dialog left open for half an hour: stop holding the queue.
                System.currentTimeMillis() - startedAt > 30 * 60 * 1000L -> onDone(false)
                else -> handler.postDelayed({ poll() }, 500L)
            }
        }
        handler.postDelayed({ poll() }, 500L)
    }

    /** Page-load + visual-state budget per chunk before giving up. */
    private const val PAGE_TIMEOUT_MS: Long = 30_000L
}

/** Sequential PDF export of the HTML voucher path into Downloads. */
object VoucherHtmlPdfExporter {

    /** Single-export guard: concurrent exports race the name uniquifier. */
    private val exporting = AtomicBoolean(false)

    sealed interface Result {
        data class Success(val uris: List<Uri>, val fileNames: List<String>) : Result
        data class Cancelled(val uris: List<Uri>, val fileNames: List<String>) : Result
        data class Failure(
            val messageAr: String,
            val uris: List<Uri>,
            val fileNames: List<String>
        ) : Result
    }

    /**
     * Render [cards] chunk by chunk (see the batch contract above) into
     * Downloads. [baseName] is the file stem without extension/part suffix;
     * names are uniquified against existing Downloads entries.
     * [onProgress] receives (finishedParts, totalParts) on the main thread.
     * Cancelling the calling coroutine cancels between/within parts and
     * returns [Result.Cancelled] with the parts already saved.
     */
    suspend fun export(
        context: Context,
        cards: List<VoucherHtmlTemplate.Card>,
        style: VoucherHtmlTemplate.Style,
        baseName: String,
        onProgress: (finishedParts: Int, totalParts: Int) -> Unit
    ): Result {
        if (cards.isEmpty()) {
            return Result.Failure("لا توجد كروت لتصديرها.", emptyList(), emptyList())
        }
        if (VoucherHtmlTemplate.gridBelowHardMinimum(style)) {
            return Result.Failure(
                VoucherHtmlTemplate.gridWarning(style)
                    ?: "مقاس الكرت أصغر من الحد الأدنى المقروء.",
                emptyList(), emptyList()
            )
        }
        if (!exporting.compareAndSet(false, true)) {
            return Result.Failure(
                "تصدير PDF جارٍ الآن؛ انتظر انتهاءه قبل بدء تصدير آخر.",
                emptyList(), emptyList()
            )
        }
        try {
            // Chunk now, render each document only when its turn comes:
            // building every document up front duplicated the background
            // data URI in memory for the whole batch (audit P-11).
            val chunks = VoucherHtmlTemplate.chunkIntoDocuments(cards, style)
            val uris = mutableListOf<Uri>()
            val names = mutableListOf<String>()
            onProgress(0, chunks.size)
            try {
                chunks.forEachIndexed { index, pages ->
                    currentCoroutineContext().ensureActive()
                    val html = VoucherHtmlTemplate.renderDocument(pages, style)
                    val tempFile = renderChunkToTempPdf(context, html)
                        ?: return Result.Failure(
                            "تعذّر إنشاء ملف PDF (الجزء ${index + 1} من ${chunks.size}).",
                            uris, names
                        )
                    try {
                        val desired = if (chunks.size > 1) {
                            "${baseName}_part${index + 1}of${chunks.size}.pdf"
                        } else {
                            "$baseName.pdf"
                        }
                        val (uri, actualName) = withContext(AppDispatchers.io) {
                            saveToDownloads(context, tempFile, desired)
                        }
                        uris += uri
                        names += actualName
                    } finally {
                        tempFile.delete()
                    }
                    onProgress(index + 1, chunks.size)
                }
            } catch (cancelled: CancellationException) {
                return Result.Cancelled(uris, names)
            } catch (e: Exception) {
                return Result.Failure(
                    "فشل تصدير PDF: ${e.localizedMessage ?: "خطأ غير معروف"}",
                    uris, names
                )
            }
            return Result.Success(uris, names)
        } finally {
            exporting.set(false)
        }
    }

    /** Load one document off-screen and write it via its print adapter. */
    private suspend fun renderChunkToTempPdf(context: Context, html: String): File? {
        val tempDir = File(context.cacheDir, "voucher_export").apply { mkdirs() }
        val tempFile = File(tempDir, "part_${System.nanoTime()}.pdf")
        val rendered = withTimeoutOrNull(CHUNK_TIMEOUT_MS) {
            withContext(AppDispatchers.main) {
                suspendCancellableCoroutine { continuation ->
                    lateinit var webView: WebView
                    var finished = false
                    fun complete(success: Boolean) {
                        if (finished) return
                        finished = true
                        webView.destroy()
                        if (continuation.isActive) continuation.resume(success)
                    }
                    webView = VoucherHtmlWebViews.create(context) {
                        webView.postVisualStateCallback(
                            1L,
                            object : WebView.VisualStateCallback() {
                                override fun onComplete(requestId: Long) {
                                    writeAdapterToFile(
                                        webView.createPrintDocumentAdapter("NetCraft_Vouchers"),
                                        tempFile
                                    ) { success -> complete(success) }
                                }
                            }
                        )
                    }
                    continuation.invokeOnCancellation {
                        finished = true
                        webView.stopLoading()
                        webView.destroy()
                    }
                    webView.measure(
                        android.view.View.MeasureSpec.makeMeasureSpec(
                            794, android.view.View.MeasureSpec.EXACTLY
                        ),
                        android.view.View.MeasureSpec.makeMeasureSpec(
                            1123, android.view.View.MeasureSpec.EXACTLY
                        )
                    )
                    webView.layout(0, 0, 794, 1123)
                    VoucherHtmlWebViews.loadHtml(webView, html)
                }
            }
        }
        if (rendered != true || !tempFile.isFile || tempFile.length() == 0L) {
            tempFile.delete()
            return null
        }
        return tempFile
    }

    /** Drive a print adapter programmatically: layout, then write all pages. */
    private fun writeAdapterToFile(
        adapter: PrintDocumentAdapter,
        target: File,
        onDone: (Boolean) -> Unit
    ) {
        // The framework callbacks are package-private; see VoucherPdfPrint.
        // Any runtime rejection surfaces as a clean export failure, and the
        // system print dialog remains as the save-as-PDF route.
        try {
            android.print.VoucherPdfPrint.writeToFile(
                adapter, voucherPrintAttributes(), target, onDone
            )
        } catch (t: Throwable) {
            onDone(false)
        }
    }

    /**
     * Copy [source] into Downloads under a name that does not collide with
     * an existing entry (MediaStore on Android 10+, legacy file below).
     * Returns the shareable Uri and the actual file name used.
     */
    private suspend fun saveToDownloads(
        context: Context,
        source: File,
        desiredName: String
    ): Pair<Uri, String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val existing = mutableSetOf<String>()
            runCatching {
                resolver.query(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    arrayOf(MediaStore.MediaColumns.DISPLAY_NAME),
                    "${MediaStore.MediaColumns.DISPLAY_NAME} LIKE ?",
                    arrayOf("NetCraft_Vouchers%"),
                    null
                )?.use { cursor ->
                    val index = cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME)
                    while (index >= 0 && cursor.moveToNext()) {
                        cursor.getString(index)?.let { existing += it }
                    }
                }
            }
            val actualName = VoucherBackgroundPolicy.uniqueFileName(desiredName, existing)
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, actualName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw java.io.IOException("تعذّر إنشاء الملف في مجلد التنزيلات")
            try {
                val stream = resolver.openOutputStream(uri)
                    ?: throw java.io.IOException("تعذّر فتح ملف التنزيلات للكتابة")
                stream.use { out ->
                    FileInputStream(source).use { copyCancellable(it, out) }
                }
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                // Verify the publish: success must not be announced while
                // the row stays pending/invisible (audit P-12). The catch
                // below deletes the row, so no orphan is left behind.
                if (resolver.update(uri, values, null, null) < 1) {
                    throw java.io.IOException("تعذّر نشر الملف في مجلد التنزيلات")
                }
            } catch (e: Exception) {
                runCatching { resolver.delete(uri, null, null) }
                throw e
            }
            uri to actualName
        } else {
            // FileProvider only exposes Download/NetCraft/ (file_paths.xml);
            // writing to the Download root crashed share on API 24-28.
            @Suppress("DEPRECATION")
            val downloadsDir = legacyDownloadsDir(
                Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS
                )
            )
            if (!downloadsDir.exists() && !downloadsDir.mkdirs()) {
                throw java.io.IOException("تعذّر إنشاء مجلد التنزيلات")
            }
            val existing = downloadsDir.list()?.toSet() ?: emptySet()
            val actualName = VoucherBackgroundPolicy.uniqueFileName(
                File(desiredName).name, existing
            )
            val target = File(downloadsDir, actualName)
            try {
                FileOutputStream(target).use { out ->
                    FileInputStream(source).use { copyCancellable(it, out) }
                }
            } catch (e: Exception) {
                // Never leave a truncated PDF behind under a final name.
                runCatching { target.delete() }
                throw e
            }
            val uri = FileProvider.getUriForFile(
                context, "${context.packageName}.fileprovider", target
            )
            uri to actualName
        }
    }

    /**
     * Chunked copy that honours coroutine cancellation between chunks
     * (plain `copyTo` ran to completion after the operator cancelled,
     * audit P-12). The caller deletes the partial destination on throw.
     */
    private suspend fun copyCancellable(input: InputStream, output: OutputStream) {
        val buffer = ByteArray(COPY_BUFFER_BYTES)
        while (true) {
            currentCoroutineContext().ensureActive()
            val read = input.read(buffer)
            if (read < 0) break
            output.write(buffer, 0, read)
        }
        output.flush()
    }

    private const val COPY_BUFFER_BYTES: Int = 64 * 1024

    /** Legacy (API <= 28) export folder; must match file_paths.xml. */
    internal fun legacyDownloadsDir(downloadsRoot: File): File =
        File(downloadsRoot, "NetCraft")
    private const val CHUNK_TIMEOUT_MS: Long = 90_000L
}
