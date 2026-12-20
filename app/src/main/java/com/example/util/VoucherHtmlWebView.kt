package com.example.util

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
import kotlin.coroutines.resume
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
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

    fun print(
        context: Context,
        cards: List<VoucherHtmlTemplate.Card>,
        style: VoucherHtmlTemplate.Style,
        jobName: String,
        onNotice: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager == null) {
            onError("خدمة الطباعة غير متوفرة في هذا الجهاز!")
            return
        }
        if (cards.isEmpty()) {
            onError("لا توجد كروت مستهدفة للطباعة!")
            return
        }
        val documents = VoucherHtmlTemplate.chunkIntoDocuments(cards, style)
            .map { pages -> VoucherHtmlTemplate.renderDocument(pages, style) }
        if (documents.size > 1) {
            onNotice(
                "الدفعة كبيرة: ستُطبع على ${documents.size} أجزاء متتابعة " +
                    "(حتى ${VoucherHtmlTemplate.MAX_PAGES_PER_DOCUMENT} صفحات في الجزء) " +
                    "لحماية الذاكرة. أكّد كل جزء من حوار الطباعة."
            )
        }
        printNext(context, printManager, documents, 0, jobName, onNotice, onError)
    }

    private fun printNext(
        context: Context,
        printManager: PrintManager,
        documents: List<String>,
        index: Int,
        jobName: String,
        onNotice: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (index >= documents.size) {
            activeWebView?.destroy()
            activeWebView = null
            activeJob = null
            return
        }
        lateinit var webView: WebView
        webView = VoucherHtmlWebViews.create(context) {
            // Page laid out: hand it to the print framework.
            webView.postVisualStateCallback(1L, object : WebView.VisualStateCallback() {
                override fun onComplete(requestId: Long) {
                    val adapter = webView.createPrintDocumentAdapter(
                        if (documents.size > 1) "$jobName (${index + 1}/${documents.size})"
                        else jobName
                    )
                    val job = runCatching {
                        printManager.print(jobName, adapter, voucherPrintAttributes())
                    }.getOrNull()
                    if (job == null) {
                        onError("تعذّر بدء الطباعة.")
                        activeWebView?.destroy()
                        activeWebView = null
                        return
                    }
                    activeJob = job
                    awaitJob(job) { completed ->
                        if (completed) {
                            printNext(
                                context, printManager, documents, index + 1,
                                jobName, onNotice, onError
                            )
                        } else {
                            if (documents.size > 1) {
                                onNotice("أُلغيت الطباعة؛ لم تُطبع الأجزاء المتبقية.")
                            }
                            activeWebView?.destroy()
                            activeWebView = null
                            activeJob = null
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
        VoucherHtmlWebViews.loadHtml(webView, documents[index])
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
}

/** Sequential PDF export of the HTML voucher path into Downloads. */
object VoucherHtmlPdfExporter {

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
        val documents = VoucherHtmlTemplate.chunkIntoDocuments(cards, style)
            .map { pages -> VoucherHtmlTemplate.renderDocument(pages, style) }
        val uris = mutableListOf<Uri>()
        val names = mutableListOf<String>()
        onProgress(0, documents.size)
        try {
            documents.forEachIndexed { index, html ->
                val tempFile = renderChunkToTempPdf(context, html)
                    ?: return Result.Failure(
                        "تعذّر إنشاء ملف PDF (الجزء ${index + 1} من ${documents.size}).",
                        uris, names
                    )
                try {
                    val desired = if (documents.size > 1) {
                        "${baseName}_part${index + 1}of${documents.size}.pdf"
                    } else {
                        "$baseName.pdf"
                    }
                    val (uri, actualName) = withContext(Dispatchers.IO) {
                        saveToDownloads(context, tempFile, desired)
                    }
                    uris += uri
                    names += actualName
                } finally {
                    tempFile.delete()
                }
                onProgress(index + 1, documents.size)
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
    }

    /** Load one document off-screen and write it via its print adapter. */
    private suspend fun renderChunkToTempPdf(context: Context, html: String): File? {
        val tempDir = File(context.cacheDir, "voucher_export").apply { mkdirs() }
        val tempFile = File(tempDir, "part_${System.nanoTime()}.pdf")
        val rendered = withTimeoutOrNull(CHUNK_TIMEOUT_MS) {
            withContext(Dispatchers.Main) {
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
    private fun saveToDownloads(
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
                stream.use { out -> FileInputStream(source).use { it.copyTo(out) } }
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            } catch (e: Exception) {
                runCatching { resolver.delete(uri, null, null) }
                throw e
            }
            uri to actualName
        } else {
            @Suppress("DEPRECATION")
            val downloadsDir = Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS
            )
            if (!downloadsDir.exists() && !downloadsDir.mkdirs()) {
                throw java.io.IOException("تعذّر إنشاء مجلد التنزيلات")
            }
            val existing = downloadsDir.list()?.toSet() ?: emptySet()
            val actualName = VoucherBackgroundPolicy.uniqueFileName(
                File(desiredName).name, existing
            )
            val target = File(downloadsDir, actualName)
            FileOutputStream(target).use { out ->
                FileInputStream(source).use { it.copyTo(out) }
            }
            val uri = FileProvider.getUriForFile(
                context, "${context.packageName}.fileprovider", target
            )
            uri to actualName
        }
    }

    private const val CHUNK_TIMEOUT_MS: Long = 90_000L
}
