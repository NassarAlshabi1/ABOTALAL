package android.print

import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import java.io.File

/**
 * Drives a [PrintDocumentAdapter] programmatically (layout, then write all
 * pages to a file) so the HTML voucher path can save a vector PDF straight
 * to Downloads without the system print dialog.
 *
 * Why this file lives in package `android.print`: the constructors of
 * [PrintDocumentAdapter.LayoutResultCallback] and
 * [PrintDocumentAdapter.WriteResultCallback] are package-private in the
 * framework, so app-package code cannot subclass them at all (verified
 * against android.jar). This is the same approach the widely used
 * android-pdf-print library takes. Callers must still treat failure as a
 * normal outcome (catch [Throwable]): if a device's runtime rejects the
 * cross-classloader package access, export reports failure and the system
 * print dialog (with its own "Save as PDF") remains available.
 */
object VoucherPdfPrint {

    fun writeToFile(
        adapter: PrintDocumentAdapter,
        attributes: PrintAttributes,
        target: File,
        onDone: (Boolean) -> Unit
    ) {
        val cancellation = CancellationSignal()
        var pfd: ParcelFileDescriptor? = null
        var done = false
        fun finish(success: Boolean) {
            if (done) return
            done = true
            runCatching { pfd?.close() }
            pfd = null
            onDone(success)
        }
        try {
            adapter.onLayout(
                null,
                attributes,
                cancellation,
                object : PrintDocumentAdapter.LayoutResultCallback() {
                    override fun onLayoutFinished(
                        info: PrintDocumentInfo?,
                        changed: Boolean
                    ) {
                        try {
                            val descriptor = ParcelFileDescriptor.open(
                                target,
                                ParcelFileDescriptor.MODE_WRITE_ONLY or
                                    ParcelFileDescriptor.MODE_CREATE or
                                    ParcelFileDescriptor.MODE_TRUNCATE
                            )
                            pfd = descriptor
                            adapter.onWrite(
                                arrayOf(PageRange.ALL_PAGES),
                                descriptor,
                                cancellation,
                                object : PrintDocumentAdapter.WriteResultCallback() {
                                    override fun onWriteFinished(
                                        pages: Array<out PageRange>?
                                    ) = finish(true)

                                    override fun onWriteFailed(error: CharSequence?) =
                                        finish(false)

                                    override fun onWriteCancelled() = finish(false)
                                }
                            )
                        } catch (t: Throwable) {
                            finish(false)
                        }
                    }

                    override fun onLayoutFailed(error: CharSequence?) = finish(false)
                    override fun onLayoutCancelled() = finish(false)
                },
                Bundle()
            )
        } catch (t: Throwable) {
            finish(false)
        }
    }
}
