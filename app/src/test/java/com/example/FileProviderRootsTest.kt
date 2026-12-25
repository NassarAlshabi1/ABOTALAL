package com.example

import android.content.Context
import androidx.core.content.FileProvider
import androidx.test.core.app.ApplicationProvider
import java.io.File
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Every cache directory handed to FileProvider must sit under a
 * file_paths.xml root, or getUriForFile throws at runtime and the
 * export fails on every device while CI stays green. The distributor
 * ledger export shipped broken exactly this way (distributor-exports
 * was not a configured root).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FileProviderRootsTest {

    @Test
    fun `export directories resolve through fileprovider`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val authority = "${context.packageName}.fileprovider"
        listOf("exports/distributor", "exports", "previews", "designs")
            .forEach { relative ->
                val dir = File(context.cacheDir, relative).apply { mkdirs() }
                val file = File(dir, "probe.xlsx").apply { writeBytes(byteArrayOf(1)) }
                val uri = FileProvider.getUriForFile(context, authority, file)
                assertNotNull("no FileProvider root for $relative", uri)
            }
    }
}
