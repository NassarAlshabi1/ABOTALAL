package com.example.feature.print
import androidx.core.content.edit
import androidx.core.graphics.createBitmap
import androidx.core.graphics.toColorInt
import androidx.core.net.toUri
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import com.example.ui.components.AppFeedback
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.oned.Code128Writer
import android.graphics.Color as AndroidColor
import android.graphics.DashPathEffect
import android.graphics.Paint as AndroidPaint
import android.graphics.Rect as AndroidRect
import android.graphics.RectF as AndroidRectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.Design
import com.example.data.ElementStyle
import com.example.R
import com.example.data.model.UserManagerUser
import com.example.ui.screens.GeneratedBatchRecord
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.core.telemetry.OperationTelemetry
import com.example.domain.cards.VoucherPrintPolicy

data class CardElementConfig(
    val visible: Boolean = true,
    val showTitle: Boolean = false,
    val titleText: String = "",
    val xMm: Float = 4f,
    val yMm: Float = 4f,
    val xPercent: Float = 0.5f,
    val yPercent: Float = 0.5f,
    val fontSize: Float = 10f,
    val isBold: Boolean = true,
    val isItalic: Boolean = false,
    val colorHex: String = "#0F172A",
    val alignment: String = "right", // "right", "center", "left"
    val widthMm: Float = 10f,
    val heightMm: Float = 10f,
    val barcodeType: String = "barcode", // "barcode" or "qr"
    val paddingMm: Float = 1.0f
)

data class CardTemplateConfig(
    val templateName: String = "افتراضي",
    val columns: Int = 3,
    val rows: Int = 17,
    val autoFitA4: Boolean = true,
    val pageOrientation: String = "portrait", // "portrait" or "landscape"
    val horizontalMarginMm: Float = 0.0f,
    val verticalMarginMm: Float = 0.0f,
    val pageMarginMm: Float = 5.0f,
    val cardWidthMm: Float = 65.0f,
    val cardHeightMm: Float = 15.0f,
    val userManagerPackageId: String = "",
    val hotspotPackageId: String = "",
    val backgroundEnabled: Boolean = true,
    val bgPreset: String = "bg_card_100",
    val customBgPath: String? = null,
    val borderEnabled: Boolean = true,
    val borderSizeMm: Float = 0.35f,
    val borderColorHex: String = "#000000",
    val pageNoteEnabled: Boolean = false,
    val pageNoteText: String = "أهلاً بكم في شبكة NetCraft",
    val pageNoteX: Float = 40f,
    val pageNoteY: Float = 6f,
    val pageNoteSize: Float = 10f,
    val pageNoteColorHex: String = "#0C5A60",
    val pageNumberingEnabled: Boolean = false,
    val pageNumberingText: String = "{page}",
    val digits: Int = 10,
    val charset: String = "أرقام فقط",
    val moveStep: Float = 0.5f,
    val showUsername: Boolean = true,
    // Independent Elements:
    val usernameConfig: CardElementConfig = CardElementConfig(
        visible = true,
        showTitle = false,
        titleText = "",
        xMm = 4f,
        yMm = 4f,
        xPercent = 0.50f,
        yPercent = 0.42f,
        fontSize = 11f,
        isBold = true,
        colorHex = "#0F172A"
    ),
    val titleConfig: CardElementConfig = CardElementConfig(
        visible = false,
        showTitle = false,
        titleText = "NetCraft",
        xMm = 4f,
        yMm = 2f,
        fontSize = 8f,
        isBold = true,
        colorHex = "#0C5A60"
    ),
    val passwordConfig: CardElementConfig = CardElementConfig(
        visible = false,
        showTitle = false,
        titleText = "",
        xMm = 34f,
        yMm = 4f,
        xPercent = 0.50f,
        yPercent = 0.65f,
        fontSize = 10f,
        isBold = false,
        colorHex = "#0F172A"
    ),
    val priceConfig: CardElementConfig = CardElementConfig(
        visible = false,
        showTitle = false,
        titleText = "",
        xMm = 20f,
        yMm = 10f,
        xPercent = 0.88f,
        yPercent = 0.50f,
        fontSize = 9f,
        isBold = true,
        colorHex = "#0C5A60"
    ),
    val profileConfig: CardElementConfig = CardElementConfig(
        visible = false,
        showTitle = false,
        titleText = "الباقة",
        xMm = 25f,
        yMm = 8f,
        xPercent = 0.50f,
        yPercent = 0.82f,
        fontSize = 8f,
        isBold = true,
        colorHex = "#475569"
    ),
    val paymentConfig: CardElementConfig = CardElementConfig(
        visible = false,
        showTitle = false,
        titleText = "",
        xMm = 4f,
        yMm = 10f,
        fontSize = 8f,
        isBold = false,
        colorHex = "#64748B"
    ),
    val serialConfig: CardElementConfig = CardElementConfig(
        visible = false,
        showTitle = false,
        titleText = "",
        xMm = 34f,
        yMm = 10f,
        xPercent = 0.15f,
        yPercent = 0.90f,
        fontSize = 8f,
        isBold = false,
        colorHex = "#64748B"
    ),
    val posConfig: CardElementConfig = CardElementConfig(
        visible = false,
        showTitle = false,
        titleText = "",
        xMm = 4f,
        yMm = 12f,
        fontSize = 8f,
        isBold = false,
        colorHex = "#64748B"
    ),
    val barcodeConfig: CardElementConfig = CardElementConfig(
        visible = false,
        xMm = 44f,
        yMm = 3f,
        widthMm = 18f,
        heightMm = 8f
    ),
    val logoConfig: CardElementConfig = CardElementConfig(
        visible = false,
        xMm = 4f,
        yMm = 8f,
        widthMm = 10f,
        heightMm = 10f
    ),
    val logoUrl: String? = null,
    val validityConfig: CardElementConfig = CardElementConfig(
        visible = false,
        showTitle = true,
        titleText = "صلاحية:",
        xPercent = 0.25f,
        yPercent = 0.82f,
        fontSize = 7f,
        isBold = false,
        colorHex = "#475569"
    ),
    val quotaConfig: CardElementConfig = CardElementConfig(
        visible = false,
        showTitle = true,
        titleText = "الرصيد:",
        xPercent = 0.75f,
        yPercent = 0.82f,
        fontSize = 7f,
        isBold = false,
        colorHex = "#475569"
    ),
    val qrConfig: CardElementConfig = CardElementConfig(
        visible = false,
        showTitle = false,
        titleText = "",
        xPercent = 0.15f,
        yPercent = 0.50f,
        fontSize = 0f,
        isBold = false,
        widthMm = 12f,
        heightMm = 12f
    ),
    val batchConfig: CardElementConfig = CardElementConfig(
        visible = false,
        showTitle = true,
        titleText = "الدفعة:",
        xPercent = 0.85f,
        yPercent = 0.90f,
        fontSize = 6.5f,
        isBold = false,
        colorHex = "#64748B"
    )
)
