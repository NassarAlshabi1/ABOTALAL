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
import android.os.Handler
import android.os.Looper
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
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.core.telemetry.OperationTelemetry
import com.example.domain.cards.CredentialStrength
import com.example.domain.cards.VoucherPrintPolicy

object CardPrintAndExportHelper {

    fun getTemplatesList(context: Context): List<String> {
        val prefs = context.getSharedPreferences("card_templates_prefs", Context.MODE_PRIVATE)
        val saved = prefs.getStringSet("all_templates_set", null)
        return saved.orEmpty().toList().sorted()
    }

    fun saveTemplatesList(context: Context, list: List<String>) {
        val prefs = context.getSharedPreferences("card_templates_prefs", Context.MODE_PRIVATE)
        prefs.edit { putStringSet("all_templates_set", list.toSet()) }
    }

    /**
     * Name of the print template linked to a User Manager / Hotspot profile.
     * The link lives in `card_templates_prefs` under `"<profileName>_template"`
     * (written by the batch dialog and by [saveTemplateConfig]).
     *
     * Returns null when the profile has no link, or when the link points at a
     * template that no longer exists — a stale link must never resurrect a
     * deleted design.
     */
    fun resolveLinkedTemplateName(context: Context, profileName: String): String? {
        if (profileName.isBlank()) return null
        val prefs = context.getSharedPreferences("card_templates_prefs", Context.MODE_PRIVATE)
        val name = prefs.getString("${profileName}_template", "")?.trim().orEmpty()
        if (name.isEmpty()) return null
        return name.takeIf { it in getTemplatesList(context) }
    }

    /**
     * The template config linked to [profileName], or [fallback] when the
     * profile has no usable template link.
     */
    fun loadLinkedTemplateConfig(
        context: Context,
        profileName: String,
        fallback: CardTemplateConfig = CardTemplateConfig()
    ): CardTemplateConfig {
        val name = resolveLinkedTemplateName(context, profileName) ?: return fallback
        return loadTemplateConfig(context, name)
    }

    /**
     * Layout used when a card is printed without a linked template: shows what
     * the customer actually needs — the card code, the password, the package
     * name — plus a scannable barcode. The bare default config printed the
     * username only.
     */
    private fun defaultSingleCardConfig(username: String): CardTemplateConfig = CardTemplateConfig(
        templateName = "كرت_فردي_$username",
        columns = 1,
        rows = 1,
        autoFitA4 = false,
        cardWidthMm = 80f,
        cardHeightMm = 32f,
        usernameConfig = CardElementConfig(
            visible = true,
            showTitle = true,
            titleText = "رمز الدخول",
            xMm = 4f,
            yMm = 3f,
            fontSize = 12f,
            isBold = true,
            colorHex = "#0F172A"
        ),
        passwordConfig = CardElementConfig(
            visible = true,
            showTitle = true,
            titleText = "كلمة المرور",
            xMm = 4f,
            yMm = 13f,
            fontSize = 10f,
            isBold = false,
            colorHex = "#0F172A"
        ),
        profileConfig = CardElementConfig(
            visible = true,
            showTitle = true,
            titleText = "الباقة",
            xMm = 4f,
            yMm = 22f,
            fontSize = 8f,
            isBold = true,
            colorHex = "#475569"
        ),
        barcodeConfig = CardElementConfig(
            visible = true,
            xMm = 52f,
            yMm = 6f,
            widthMm = 24f,
            heightMm = 16f
        )
    )

    /** Persist a saved card design as the exact template consumed by voucher printing. */
    fun saveDesignAsTemplate(context: Context, design: Design) {
        saveTemplateConfig(context, designToTemplateConfig(design))
    }

    /**
     * The one Design -> print-template conversion. Printing, PDF export and
     * previews (including the design editor, once wired to
     * [renderDesignPreviewBitmap]) all consume this, so an element means the
     * same thing everywhere:
     * - `asLabel = true`: the element's text is its LABEL, printed above the
     *   real card value (username, password, serial, profile).
     * - `asLabel = false`: the element's text IS the printed value (title,
     *   payment, POS, and price as a fallback when the batch has no price).
     * Element x/y are millimetres from the card's top-left corner.
     */
    fun designToTemplateConfig(design: Design): CardTemplateConfig {
        fun ElementStyle.toPrintElement(asLabel: Boolean = true) = CardElementConfig(
            visible = show,
            showTitle = asLabel && text.isNotEmpty(),
            titleText = text,
            xMm = x,
            yMm = y,
            fontSize = fontSize,
            isBold = bold,
            isItalic = italic,
            colorHex = color,
            // Editor coordinates are left-anchored; there is no alignment UI.
            alignment = "left"
        )

        return CardTemplateConfig(
            templateName = design.name,
            columns = design.columns.coerceAtLeast(1),
            rows = design.rows.coerceAtLeast(1),
            autoFitA4 = design.autoFit,
            pageMarginMm = design.pageMargin,
            horizontalMarginMm = design.marginH,
            verticalMarginMm = design.marginV,
            cardWidthMm = design.cardWidth,
            cardHeightMm = design.cardHeight,
            userManagerPackageId = design.userManagerPackageId.orEmpty(),
            hotspotPackageId = design.hotspotPackageId.orEmpty(),
            // Keep the raw bgUrl (file://, content:// or plain path):
            // dropping non-file URLs here is what made the background
            // silently disappear in print while showing in the editor.
            // loadPresetBitmap resolves every local scheme; an unloadable
            // background now produces an explicit warning at print time.
            backgroundEnabled = design.bgOn,
            bgPreset = if (design.bgOn && !design.bgUrl.isNullOrBlank()) "custom" else "none",
            customBgPath = design.bgUrl?.takeIf { it.isNotBlank() },
            borderEnabled = design.borderOn,
            borderSizeMm = design.borderSize,
            borderColorHex = design.borderColor,
            pageNoteEnabled = design.pageNote.show,
            pageNoteText = design.pageNote.text,
            pageNoteX = design.pageNote.x,
            pageNoteY = design.pageNote.y,
            pageNoteSize = design.pageNote.fontSize,
            pageNoteColorHex = design.pageNote.color,
            pageNumberingEnabled = design.pageNumber.show,
            pageNumberingText = design.pageNumber.text,
            digits = design.digits,
            charset = if (design.charset.name == "LETTERS_AND_NUMBERS") "أحرف وأرقام" else "أرقام فقط",
            moveStep = design.moveStep,
            showUsername = design.showUsername,
            usernameConfig = design.username.toPrintElement(),
            titleConfig = design.title.toPrintElement(asLabel = false),
            passwordConfig = design.password.toPrintElement(),
            priceConfig = design.price.toPrintElement(asLabel = false),
            profileConfig = CardElementConfig(
                visible = design.profile.show,
                showTitle = design.profile.text.isNotEmpty(),
                titleText = design.profile.text.ifEmpty { "الباقة" },
                xMm = design.profile.x,
                yMm = design.profile.y,
                fontSize = design.profile.fontSize,
                isBold = design.profile.bold,
                isItalic = design.profile.italic,
                colorHex = design.profile.color,
                alignment = "left"
            ),
            paymentConfig = design.payment.toPrintElement(asLabel = false),
            serialConfig = design.serial.toPrintElement(),
            posConfig = design.pos.toPrintElement(asLabel = false),
            barcodeConfig = CardElementConfig(
                visible = design.barcodeOn,
                xMm = design.barcodeX,
                yMm = design.barcodeY,
                widthMm = design.barcodeWidth,
                heightMm = design.barcodeHeight,
                barcodeType = design.barcodeType
            ),
            logoUrl = design.logoUrl,
            logoConfig = CardElementConfig(
                visible = design.logoOn,
                xMm = design.logoX,
                yMm = design.logoY,
                widthMm = design.logoWidth,
                heightMm = design.logoHeight
            )
        )
    }

    /**
     * Every config-key suffix load/save use. Legacy-prefix matching must
     * check the suffix against this set: a bare prefix match for template
     * "Default" would also match template "Default_2"'s legacy keys
     * ("Default_2_columns" starts with "Default_"), so migration/delete
     * could wipe a different template. The new hex prefix is prefix-free
     * and needs no such guard, but the same check is harmless there.
     */
    private val TEMPLATE_KEY_SUFFIXES: Set<String> = setOf(
        "auto_fit", "barcode_h_mm", "barcode_padding", "barcode_type",
        "barcode_vis", "barcode_w_mm", "barcode_x_mm", "barcode_y_mm",
        "bg_enabled", "bg_preset", "border_color", "border_enabled",
        "border_size", "card_h_mm", "card_w_mm", "charset",
        "columns", "custom_bg_path", "digits", "h_margin",
        "hs_pkg_id", "logo_h_mm", "logo_url", "logo_vis",
        "logo_w_mm", "logo_x_mm", "logo_y_mm", "move_step",
        "orientation", "page_margin_mm", "page_note_color", "page_note_enabled",
        "page_note_size", "page_note_text", "page_note_x", "page_note_y",
        "page_num_enabled", "page_num_text", "pass_align", "pass_bold",
        "pass_color", "pass_italic", "pass_size", "pass_title_on",
        "pass_title_text", "pass_vis", "pass_x_mm", "pass_y_mm",
        "payment_align", "payment_bold", "payment_color", "payment_italic",
        "payment_size", "payment_text", "payment_title_on", "payment_vis",
        "payment_x_mm", "payment_y_mm", "pos_align", "pos_bold",
        "pos_color", "pos_italic", "pos_size", "pos_text",
        "pos_title_on", "pos_vis", "pos_x_mm", "pos_y_mm",
        "price_align", "price_bold", "price_color", "price_italic",
        "price_size", "price_title_on", "price_title_text", "price_vis",
        "price_x_mm", "price_y_mm", "prof_align", "prof_bold",
        "prof_color", "prof_italic", "prof_size", "prof_title_on",
        "prof_title_text", "prof_vis", "prof_x_mm", "prof_y_mm",
        "rows", "ser_align", "ser_bold", "ser_color",
        "ser_italic", "ser_size", "ser_title_on", "ser_title_text",
        "ser_vis", "ser_x_mm", "ser_y_mm", "show_username",
        "title_align", "title_bold", "title_color", "title_italic",
        "title_size", "title_text", "title_vis", "title_x_mm",
        "title_y_mm", "um_pkg_id", "user_align", "user_bold",
        "user_color", "user_italic", "user_size", "user_title_on",
        "user_title_text", "user_vis", "user_x_mm", "user_y_mm",
        "v_margin"
    )

    private fun isTemplateConfigKey(key: String, prefix: String): Boolean =
        key.startsWith(prefix) && key.removePrefix(prefix) in TEMPLATE_KEY_SUFFIXES

    /**
     * True when another template's legacy keys can hide under
     * [templateName]'s legacy prefix: same-length Arabic names collided
     * outright, and "x_user"'s keys ("x_user_vis") are indistinguishable
     * from template "x"'s ("x" + "_user_vis"). Legacy entries are then
     * copied on migration but never deleted by this template.
     */
    private fun legacyPrefixAmbiguous(
        templates: List<String>,
        templateName: String
    ): Boolean = templates.any { other ->
        other.trim() != templateName.trim() &&
            (TemplatePrefKey.legacyCollides(other, templateName) ||
                TemplatePrefKey.legacyKey(other)
                    .startsWith(TemplatePrefKey.legacyKey(templateName) + "_"))
    }

    /**
     * Points every profile link (`"<profile>_template"`) that named
     * [oldName] at [newName], so renaming a design keeps its linked
     * profiles printing with it instead of the orphaned old template.
     * Config keys never end in `_template`, so suffix+value match is
     * exactly the link keys.
     */
    fun retargetTemplateLinks(context: Context, oldName: String, newName: String) {
        if (oldName.isBlank() || oldName == newName) return
        val prefs = context.getSharedPreferences("card_templates_prefs", Context.MODE_PRIVATE)
        val linkKeys = prefs.all.entries
            .filter { (key, value) -> key.endsWith("_template") && value == oldName }
            .map { it.key }
        if (linkKeys.isEmpty()) return
        prefs.edit {
            linkKeys.forEach { putString(it, newName) }
        }
    }

    fun deleteTemplate(context: Context, templateName: String) {
        val prefs = context.getSharedPreferences("card_templates_prefs", Context.MODE_PRIVATE)
        val current = getTemplatesList(context).toMutableList()
        current.remove(templateName)
        saveTemplatesList(context, current)
        // Clear this template's keys under the new collision-free prefix
        // (exact prefix match: the hex segment makes it prefix-free, so
        // deleting "A" never deletes "A_1"). Legacy keys are cleared only
        // when no remaining template shares the legacy prefix — two
        // same-length Arabic names shared one legacy prefix, and deleting
        // one must not wipe the other's not-yet-migrated template.
        val prefixes = mutableListOf(prefKey(templateName) + "_")
        if (!legacyPrefixAmbiguous(current, templateName)) {
            prefixes += TemplatePrefKey.legacyKey(templateName) + "_"
        }
        val allKeys = prefs.all.keys.filter { key ->
            prefixes.any { isTemplateConfigKey(key, it) }
        }
        prefs.edit {
            allKeys.forEach { remove(it) }
        }
    }

    /**
     * SharedPreferences key prefix for a template name. Hex-encoded UTF-8
     * (see [TemplatePrefKey]): Arabic names keep distinct keys instead of
     * collapsing to underscores and overwriting each other (audit P-01).
     */
    private fun prefKey(name: String): String = TemplatePrefKey.encode(name)

    /**
     * One-time migration of a template saved under the legacy sanitised
     * prefix to its collision-free prefix, run before loading. Copies
     * every legacy entry when no new-prefix entry exists yet, so no saved
     * template is lost. Legacy entries are removed afterwards only when
     * this template is their sole owner; when same-length Arabic names
     * shared a legacy prefix, each copies the shared config to its own
     * new prefix first (future saves then diverge), and the legacy copy
     * stays until the last owner migrates or is deleted.
     */
    private fun migrateLegacyTemplateKeys(context: Context, templateName: String) {
        val prefs = context.getSharedPreferences("card_templates_prefs", Context.MODE_PRIVATE)
        val newPrefix = prefKey(templateName) + "_"
        val legacyPrefix = TemplatePrefKey.legacyKey(templateName) + "_"
        if (newPrefix == legacyPrefix) return
        val all = prefs.all
        if (all.keys.any { it.startsWith(newPrefix) }) return
        val legacyEntries = all.filterKeys { isTemplateConfigKey(it, legacyPrefix) }
        if (legacyEntries.isEmpty()) return
        val soleLegacyOwner = !legacyPrefixAmbiguous(
            getTemplatesList(context), templateName
        )
        prefs.edit {
            for ((key, value) in legacyEntries) {
                val newKey = newPrefix + key.removePrefix(legacyPrefix)
                when (value) {
                    is Boolean -> putBoolean(newKey, value)
                    is Int -> putInt(newKey, value)
                    is Long -> putLong(newKey, value)
                    is Float -> putFloat(newKey, value)
                    is String -> putString(newKey, value)
                    is Set<*> -> putStringSet(
                        newKey, value.filterIsInstance<String>().toSet()
                    )
                }
                if (soleLegacyOwner) remove(key)
            }
        }
    }

    fun loadTemplateConfig(context: Context, templateName: String): CardTemplateConfig {
        migrateLegacyTemplateKeys(context, templateName)
        val prefs = context.getSharedPreferences("card_templates_prefs", Context.MODE_PRIVATE)
        val p = prefKey(templateName)
        val cardWMm = prefs.getFloat("${p}_card_w_mm", 65.0f)
        val cardHMm = prefs.getFloat("${p}_card_h_mm", 15.0f)

        return CardTemplateConfig(
            templateName = templateName,
            columns = prefs.getInt("${p}_columns", 3),
            rows = prefs.getInt("${p}_rows", 17),
            autoFitA4 = prefs.getBoolean("${p}_auto_fit", true),
            pageOrientation = prefs.getString("${p}_orientation", "portrait") ?: "portrait",
            horizontalMarginMm = prefs.getFloat("${p}_h_margin", 0.0f),
            verticalMarginMm = prefs.getFloat("${p}_v_margin", 0.0f),
            pageMarginMm = prefs.getFloat("${p}_page_margin_mm", 5.0f),
            cardWidthMm = cardWMm,
            cardHeightMm = cardHMm,
            userManagerPackageId = prefs.getString("${p}_um_pkg_id", "") ?: "",
            hotspotPackageId = prefs.getString("${p}_hs_pkg_id", "") ?: "",
            backgroundEnabled = prefs.getBoolean("${p}_bg_enabled", true),
            bgPreset = prefs.getString("${p}_bg_preset", "bg_card_100") ?: "bg_card_100",
            customBgPath = prefs.getString("${p}_custom_bg_path", null),
            borderEnabled = prefs.getBoolean("${p}_border_enabled", true),
            borderSizeMm = prefs.getFloat("${p}_border_size", 0.35f),
            borderColorHex = prefs.getString("${p}_border_color", "#000000") ?: "#000000",
            pageNoteEnabled = prefs.getBoolean("${p}_page_note_enabled", false),
            pageNoteText = prefs.getString("${p}_page_note_text", "أهلاً بكم في شبكة NetCraft") ?: "أهلاً بكم في شبكة NetCraft",
            pageNoteX = prefs.getFloat("${p}_page_note_x", 40f),
            pageNoteY = prefs.getFloat("${p}_page_note_y", 6f),
            pageNoteSize = prefs.getFloat("${p}_page_note_size", 10f),
            pageNoteColorHex = prefs.getString("${p}_page_note_color", "#0C5A60") ?: "#0C5A60",
            pageNumberingEnabled = prefs.getBoolean("${p}_page_num_enabled", false),
            pageNumberingText = prefs.getString("${p}_page_num_text", "{page}") ?: "{page}",
            digits = prefs.getInt("${p}_digits", 10),
            charset = prefs.getString("${p}_charset", "أرقام فقط") ?: "أرقام فقط",
            moveStep = prefs.getFloat("${p}_move_step", 0.5f),
            showUsername = prefs.getBoolean("${p}_show_username", true),
            usernameConfig = CardElementConfig(
                visible = prefs.getBoolean("${p}_user_vis", true),
                showTitle = prefs.getBoolean("${p}_user_title_on", false),
                titleText = prefs.getString("${p}_user_title_text", "") ?: "",
                xMm = prefs.getFloat("${p}_user_x_mm", 4f),
                yMm = prefs.getFloat("${p}_user_y_mm", 4f),
                fontSize = prefs.getFloat("${p}_user_size", 11f),
                isBold = prefs.getBoolean("${p}_user_bold", true),
                isItalic = prefs.getBoolean("${p}_user_italic", false),
                colorHex = prefs.getString("${p}_user_color", "#0F172A") ?: "#0F172A",
                alignment = prefs.getString("${p}_user_align", "right") ?: "right"
            ),
            titleConfig = CardElementConfig(
                visible = prefs.getBoolean("${p}_title_vis", false),
                showTitle = false,
                titleText = prefs.getString("${p}_title_text", "NetCraft") ?: "NetCraft",
                xMm = prefs.getFloat("${p}_title_x_mm", 4f),
                yMm = prefs.getFloat("${p}_title_y_mm", 2f),
                fontSize = prefs.getFloat("${p}_title_size", 8f),
                isBold = prefs.getBoolean("${p}_title_bold", true),
                isItalic = prefs.getBoolean("${p}_title_italic", false),
                colorHex = prefs.getString("${p}_title_color", "#0C5A60") ?: "#0C5A60",
                alignment = prefs.getString("${p}_title_align", "right") ?: "right"
            ),
            passwordConfig = CardElementConfig(
                visible = prefs.getBoolean("${p}_pass_vis", false),
                showTitle = prefs.getBoolean("${p}_pass_title_on", false),
                titleText = prefs.getString("${p}_pass_title_text", "") ?: "",
                xMm = prefs.getFloat("${p}_pass_x_mm", 34f),
                yMm = prefs.getFloat("${p}_pass_y_mm", 4f),
                fontSize = prefs.getFloat("${p}_pass_size", 10f),
                isBold = prefs.getBoolean("${p}_pass_bold", false),
                isItalic = prefs.getBoolean("${p}_pass_italic", false),
                colorHex = prefs.getString("${p}_pass_color", "#0F172A") ?: "#0F172A",
                alignment = prefs.getString("${p}_pass_align", "right") ?: "right"
            ),
            priceConfig = CardElementConfig(
                visible = prefs.getBoolean("${p}_price_vis", false),
                showTitle = prefs.getBoolean("${p}_price_title_on", false),
                titleText = prefs.getString("${p}_price_title_text", "").orEmpty(),
                xMm = prefs.getFloat("${p}_price_x_mm", 20f),
                yMm = prefs.getFloat("${p}_price_y_mm", 10f),
                fontSize = prefs.getFloat("${p}_price_size", 9f),
                isBold = prefs.getBoolean("${p}_price_bold", true),
                isItalic = prefs.getBoolean("${p}_price_italic", false),
                colorHex = prefs.getString("${p}_price_color", "#0C5A60") ?: "#0C5A60",
                alignment = prefs.getString("${p}_price_align", "right") ?: "right"
            ),
            profileConfig = CardElementConfig(
                visible = prefs.getBoolean("${p}_prof_vis", false),
                showTitle = prefs.getBoolean("${p}_prof_title_on", false),
                titleText = prefs.getString("${p}_prof_title_text", "الباقة") ?: "الباقة",
                xMm = prefs.getFloat("${p}_prof_x_mm", 25f),
                yMm = prefs.getFloat("${p}_prof_y_mm", 8f),
                fontSize = prefs.getFloat("${p}_prof_size", 8f),
                isBold = prefs.getBoolean("${p}_prof_bold", true),
                isItalic = prefs.getBoolean("${p}_prof_italic", false),
                colorHex = prefs.getString("${p}_prof_color", "#475569") ?: "#475569",
                alignment = prefs.getString("${p}_prof_align", "right") ?: "right"
            ),
            paymentConfig = CardElementConfig(
                visible = prefs.getBoolean("${p}_payment_vis", false),
                showTitle = prefs.getBoolean("${p}_payment_title_on", false),
                titleText = prefs.getString("${p}_payment_text", "") ?: "",
                xMm = prefs.getFloat("${p}_payment_x_mm", 4f),
                yMm = prefs.getFloat("${p}_payment_y_mm", 10f),
                fontSize = prefs.getFloat("${p}_payment_size", 8f),
                isBold = prefs.getBoolean("${p}_payment_bold", false),
                isItalic = prefs.getBoolean("${p}_payment_italic", false),
                colorHex = prefs.getString("${p}_payment_color", "#64748B") ?: "#64748B",
                alignment = prefs.getString("${p}_payment_align", "right") ?: "right"
            ),
            serialConfig = CardElementConfig(
                visible = prefs.getBoolean("${p}_ser_vis", false),
                showTitle = prefs.getBoolean("${p}_ser_title_on", false),
                titleText = prefs.getString("${p}_ser_title_text", "") ?: "",
                xMm = prefs.getFloat("${p}_ser_x_mm", 34f),
                yMm = prefs.getFloat("${p}_ser_y_mm", 10f),
                fontSize = prefs.getFloat("${p}_ser_size", 8f),
                isBold = prefs.getBoolean("${p}_ser_bold", false),
                isItalic = prefs.getBoolean("${p}_ser_italic", false),
                colorHex = prefs.getString("${p}_ser_color", "#64748B") ?: "#64748B",
                alignment = prefs.getString("${p}_ser_align", "right") ?: "right"
            ),
            posConfig = CardElementConfig(
                visible = prefs.getBoolean("${p}_pos_vis", false),
                showTitle = prefs.getBoolean("${p}_pos_title_on", false),
                titleText = prefs.getString("${p}_pos_text", "") ?: "",
                xMm = prefs.getFloat("${p}_pos_x_mm", 4f),
                yMm = prefs.getFloat("${p}_pos_y_mm", 12f),
                fontSize = prefs.getFloat("${p}_pos_size", 8f),
                isBold = prefs.getBoolean("${p}_pos_bold", false),
                isItalic = prefs.getBoolean("${p}_pos_italic", false),
                colorHex = prefs.getString("${p}_pos_color", "#64748B") ?: "#64748B",
                alignment = prefs.getString("${p}_pos_align", "right") ?: "right"
            ),
            barcodeConfig = CardElementConfig(
                visible = prefs.getBoolean("${p}_barcode_vis", false),
                xMm = prefs.getFloat("${p}_barcode_x_mm", 44f),
                yMm = prefs.getFloat("${p}_barcode_y_mm", 3f),
                widthMm = prefs.getFloat("${p}_barcode_w_mm", 18f),
                heightMm = prefs.getFloat("${p}_barcode_h_mm", 8f),
                barcodeType = prefs.getString("${p}_barcode_type", "barcode") ?: "barcode",
                paddingMm = prefs.getFloat("${p}_barcode_padding", 1.0f)
            ),
            logoConfig = CardElementConfig(
                visible = prefs.getBoolean("${p}_logo_vis", false),
                xMm = prefs.getFloat("${p}_logo_x_mm", 4f),
                yMm = prefs.getFloat("${p}_logo_y_mm", 8f),
                widthMm = prefs.getFloat("${p}_logo_w_mm", 10f),
                heightMm = prefs.getFloat("${p}_logo_h_mm", 10f)
            ),
            logoUrl = prefs.getString("${p}_logo_url", null)
        )
    }

    fun saveTemplateConfig(context: Context, config: CardTemplateConfig) {
        val prefs = context.getSharedPreferences("card_templates_prefs", Context.MODE_PRIVATE)
        val p = prefKey(config.templateName)
        val templates = getTemplatesList(context).toMutableList()
        if (!templates.contains(config.templateName)) {
            templates.add(config.templateName)
            saveTemplatesList(context, templates)
        }

        prefs.edit {
            putInt("${p}_columns", config.columns)
            putInt("${p}_rows", config.rows)
            putBoolean("${p}_auto_fit", config.autoFitA4)
            putString("${p}_orientation", config.pageOrientation)
            putFloat("${p}_h_margin", config.horizontalMarginMm)
            putFloat("${p}_v_margin", config.verticalMarginMm)
            putFloat("${p}_page_margin_mm", config.pageMarginMm)
            putFloat("${p}_card_w_mm", config.cardWidthMm)
            putFloat("${p}_card_h_mm", config.cardHeightMm)
            putString("${p}_um_pkg_id", config.userManagerPackageId)
            putString("${p}_hs_pkg_id", config.hotspotPackageId)
            putBoolean("${p}_bg_enabled", config.backgroundEnabled)
            putString("${p}_bg_preset", config.bgPreset)
            putString("${p}_custom_bg_path", config.customBgPath)
            putBoolean("${p}_border_enabled", config.borderEnabled)
            putFloat("${p}_border_size", config.borderSizeMm)
            putString("${p}_border_color", config.borderColorHex)
            putBoolean("${p}_page_note_enabled", config.pageNoteEnabled)
            putString("${p}_page_note_text", config.pageNoteText)
            putFloat("${p}_page_note_x", config.pageNoteX)
            putFloat("${p}_page_note_y", config.pageNoteY)
            putFloat("${p}_page_note_size", config.pageNoteSize)
            putString("${p}_page_note_color", config.pageNoteColorHex)
            putBoolean("${p}_page_num_enabled", config.pageNumberingEnabled)
            putString("${p}_page_num_text", config.pageNumberingText)
            putInt("${p}_digits", config.digits)
            putString("${p}_charset", config.charset)
            putFloat("${p}_move_step", config.moveStep)
            putBoolean("${p}_show_username", config.showUsername)
            // Username
            putBoolean("${p}_user_vis", config.usernameConfig.visible)
            putBoolean("${p}_user_title_on", config.usernameConfig.showTitle)
            putString("${p}_user_title_text", config.usernameConfig.titleText)
            putFloat("${p}_user_x_mm", config.usernameConfig.xMm)
            putFloat("${p}_user_y_mm", config.usernameConfig.yMm)
            putFloat("${p}_user_size", config.usernameConfig.fontSize)
            putBoolean("${p}_user_bold", config.usernameConfig.isBold)
            putBoolean("${p}_user_italic", config.usernameConfig.isItalic)
            putString("${p}_user_color", config.usernameConfig.colorHex)
            putString("${p}_user_align", config.usernameConfig.alignment)
            // Title
            putBoolean("${p}_title_vis", config.titleConfig.visible)
            putString("${p}_title_text", config.titleConfig.titleText)
            putFloat("${p}_title_x_mm", config.titleConfig.xMm)
            putFloat("${p}_title_y_mm", config.titleConfig.yMm)
            putFloat("${p}_title_size", config.titleConfig.fontSize)
            putBoolean("${p}_title_bold", config.titleConfig.isBold)
            putBoolean("${p}_title_italic", config.titleConfig.isItalic)
            putString("${p}_title_color", config.titleConfig.colorHex)
            putString("${p}_title_align", config.titleConfig.alignment)
            // Password
            putBoolean("${p}_pass_vis", config.passwordConfig.visible)
            putBoolean("${p}_pass_title_on", config.passwordConfig.showTitle)
            putString("${p}_pass_title_text", config.passwordConfig.titleText)
            putFloat("${p}_pass_x_mm", config.passwordConfig.xMm)
            putFloat("${p}_pass_y_mm", config.passwordConfig.yMm)
            putFloat("${p}_pass_size", config.passwordConfig.fontSize)
            putBoolean("${p}_pass_bold", config.passwordConfig.isBold)
            putBoolean("${p}_pass_italic", config.passwordConfig.isItalic)
            putString("${p}_pass_color", config.passwordConfig.colorHex)
            putString("${p}_pass_align", config.passwordConfig.alignment)
            // Price
            putBoolean("${p}_price_vis", config.priceConfig.visible)
            putBoolean("${p}_price_title_on", config.priceConfig.showTitle)
            putString("${p}_price_title_text", config.priceConfig.titleText)
            putFloat("${p}_price_x_mm", config.priceConfig.xMm)
            putFloat("${p}_price_y_mm", config.priceConfig.yMm)
            putFloat("${p}_price_size", config.priceConfig.fontSize)
            putBoolean("${p}_price_bold", config.priceConfig.isBold)
            putBoolean("${p}_price_italic", config.priceConfig.isItalic)
            putString("${p}_price_color", config.priceConfig.colorHex)
            putString("${p}_price_align", config.priceConfig.alignment)
            // Profile
            putBoolean("${p}_prof_vis", config.profileConfig.visible)
            putBoolean("${p}_prof_title_on", config.profileConfig.showTitle)
            putString("${p}_prof_title_text", config.profileConfig.titleText)
            putFloat("${p}_prof_x_mm", config.profileConfig.xMm)
            putFloat("${p}_prof_y_mm", config.profileConfig.yMm)
            putFloat("${p}_prof_size", config.profileConfig.fontSize)
            putBoolean("${p}_prof_bold", config.profileConfig.isBold)
            putBoolean("${p}_prof_italic", config.profileConfig.isItalic)
            putString("${p}_prof_color", config.profileConfig.colorHex)
            putString("${p}_prof_align", config.profileConfig.alignment)
            // Payment
            putBoolean("${p}_payment_vis", config.paymentConfig.visible)
            putBoolean("${p}_payment_title_on", config.paymentConfig.showTitle)
            putString("${p}_payment_text", config.paymentConfig.titleText)
            putFloat("${p}_payment_x_mm", config.paymentConfig.xMm)
            putFloat("${p}_payment_y_mm", config.paymentConfig.yMm)
            putFloat("${p}_payment_size", config.paymentConfig.fontSize)
            putBoolean("${p}_payment_bold", config.paymentConfig.isBold)
            putBoolean("${p}_payment_italic", config.paymentConfig.isItalic)
            putString("${p}_payment_color", config.paymentConfig.colorHex)
            putString("${p}_payment_align", config.paymentConfig.alignment)
            // Serial
            putBoolean("${p}_ser_vis", config.serialConfig.visible)
            putBoolean("${p}_ser_title_on", config.serialConfig.showTitle)
            putString("${p}_ser_title_text", config.serialConfig.titleText)
            putFloat("${p}_ser_x_mm", config.serialConfig.xMm)
            putFloat("${p}_ser_y_mm", config.serialConfig.yMm)
            putFloat("${p}_ser_size", config.serialConfig.fontSize)
            putBoolean("${p}_ser_bold", config.serialConfig.isBold)
            putBoolean("${p}_ser_italic", config.serialConfig.isItalic)
            putString("${p}_ser_color", config.serialConfig.colorHex)
            putString("${p}_ser_align", config.serialConfig.alignment)
            // POS
            putBoolean("${p}_pos_vis", config.posConfig.visible)
            putBoolean("${p}_pos_title_on", config.posConfig.showTitle)
            putString("${p}_pos_text", config.posConfig.titleText)
            putFloat("${p}_pos_x_mm", config.posConfig.xMm)
            putFloat("${p}_pos_y_mm", config.posConfig.yMm)
            putFloat("${p}_pos_size", config.posConfig.fontSize)
            putBoolean("${p}_pos_bold", config.posConfig.isBold)
            putBoolean("${p}_pos_italic", config.posConfig.isItalic)
            putString("${p}_pos_color", config.posConfig.colorHex)
            putString("${p}_pos_align", config.posConfig.alignment)
            // Barcode
            putBoolean("${p}_barcode_vis", config.barcodeConfig.visible)
            putFloat("${p}_barcode_x_mm", config.barcodeConfig.xMm)
            putFloat("${p}_barcode_y_mm", config.barcodeConfig.yMm)
            putFloat("${p}_barcode_w_mm", config.barcodeConfig.widthMm)
            putFloat("${p}_barcode_h_mm", config.barcodeConfig.heightMm)
            putString("${p}_barcode_type", config.barcodeConfig.barcodeType)
            putFloat("${p}_barcode_padding", config.barcodeConfig.paddingMm)
            // Logo
            putBoolean("${p}_logo_vis", config.logoConfig.visible)
            putFloat("${p}_logo_x_mm", config.logoConfig.xMm)
            putFloat("${p}_logo_y_mm", config.logoConfig.yMm)
            putFloat("${p}_logo_w_mm", config.logoConfig.widthMm)
            putFloat("${p}_logo_h_mm", config.logoConfig.heightMm)
            putString("${p}_logo_url", config.logoUrl)
        }

        // The new-prefix copy is now authoritative. Drop this template's
        // legacy-prefix entries when it is their sole owner, so a stale
        // pre-migration config can never resurface; a shared legacy prefix
        // (same-length Arabic names) is kept until every owner migrates.
        val legacyPrefix = TemplatePrefKey.legacyKey(config.templateName) + "_"
        if (!legacyPrefixAmbiguous(getTemplatesList(context), config.templateName)) {
            val staleKeys = prefs.all.keys.filter {
                isTemplateConfigKey(it, legacyPrefix)
            }
            if (staleKeys.isNotEmpty()) {
                prefs.edit { staleKeys.forEach { remove(it) } }
            }
        }

        // Also sync profile link if package specified
        if (config.userManagerPackageId.isNotEmpty()) {
            prefs.edit { putString("${config.userManagerPackageId}_template", config.templateName) }
        }
        if (config.hotspotPackageId.isNotEmpty()) {
            prefs.edit { putString("${config.hotspotPackageId}_template", config.templateName) }
        }
    }

    /**
     * Grid limits honoured by [drawHighFidelityCardPage] — the full range
     * the design editor offers (was a silent 10x30 clamp that changed the
     * printed card size versus the preview).
     */
    const val MAX_COLUMNS = CardPrintLayout.MAX_COLUMNS
    const val MAX_ROWS = CardPrintLayout.MAX_ROWS

    /** A4 page size in points for [config]'s orientation (PDF/preview). */
    fun pageSizePt(config: CardTemplateConfig): Pair<Float, Float> =
        if (config.pageOrientation.equals("landscape", ignoreCase = true)) {
            CardPrintLayout.A4_HEIGHT_PT to CardPrintLayout.A4_WIDTH_PT
        } else {
            CardPrintLayout.A4_WIDTH_PT to CardPrintLayout.A4_HEIGHT_PT
        }

    /**
     * The one layout resolution for [config] on a page of the given point
     * size. Print, PDF and preview all draw from this; only the page size
     * differs (printer printable area vs full A4).
     */
    fun layoutFor(
        config: CardTemplateConfig,
        pageWidthPt: Float = pageSizePt(config).first,
        pageHeightPt: Float = pageSizePt(config).second
    ): CardPrintLayout.Layout = CardPrintLayout.compute(
        columns = config.columns,
        rows = config.rows,
        autoFit = config.autoFitA4,
        cardWidthMm = config.cardWidthMm,
        cardHeightMm = config.cardHeightMm,
        pageMarginMm = config.pageMarginMm,
        horizontalSpacingMm = config.horizontalMarginMm,
        verticalSpacingMm = config.verticalMarginMm,
        pageWidthPt = pageWidthPt,
        pageHeightPt = pageHeightPt,
        footerPt = if (config.pageNumberingEnabled) 20f else 6f
    )

    /**
     * Layout for the printer described by [attributes]. Resolution (DPI) is
     * intentionally not read: the print canvas is in points, so geometry
     * and text size are identical at 150/300/600 dpi.
     */
    fun layoutForPrintAttributes(
        config: CardTemplateConfig,
        attributes: PrintAttributes
    ): CardPrintLayout.Layout {
        val media = attributes.mediaSize
        val margins = attributes.minMargins
        if (media == null) return layoutFor(config)
        return CardPrintLayout.computeForPrinter(
            columns = config.columns,
            rows = config.rows,
            autoFit = config.autoFitA4,
            cardWidthMm = config.cardWidthMm,
            cardHeightMm = config.cardHeightMm,
            pageMarginMm = config.pageMarginMm,
            horizontalSpacingMm = config.horizontalMarginMm,
            verticalSpacingMm = config.verticalMarginMm,
            mediaWidthMils = media.widthMils,
            mediaHeightMils = media.heightMils,
            marginLeftMils = margins?.leftMils ?: 0,
            marginTopMils = margins?.topMils ?: 0,
            marginRightMils = margins?.rightMils ?: 0,
            marginBottomMils = margins?.bottomMils ?: 0,
            footerPt = if (config.pageNumberingEnabled) 20f else 6f
        )
    }

    /** Print attributes we request: A4 (per orientation), zero min margins
     *  so the printable area matches the A4 preview/PDF as closely as the
     *  printer allows. The user can still change paper in the dialog; the
     *  layout then re-resolves from the chosen attributes. */
    fun printAttributesFor(config: CardTemplateConfig): PrintAttributes {
        val media = if (config.pageOrientation.equals("landscape", ignoreCase = true)) {
            PrintAttributes.MediaSize.ISO_A4.asLandscape()
        } else {
            PrintAttributes.MediaSize.ISO_A4
        }
        return PrintAttributes.Builder()
            .setMediaSize(media)
            .setMinMargins(PrintAttributes.Margins(0, 0, 0, 0))
            .build()
    }

    /** Cards that really go on one A4 sheet for [config] (pagination-aware). */
    fun cardsPerPage(config: CardTemplateConfig): Int = layoutFor(config).cardsPerPage

    /** Sheets needed to print exactly [cardCount] cards with [config]. */
    fun pageCountFor(cardCount: Int, config: CardTemplateConfig): Int =
        layoutFor(config).pageCount(cardCount)

    /**
     * Grid-only estimate kept for existing callers. Prefer
     * [pageCountFor] with the full config: for fixed-size cards the real
     * sheet capacity can be smaller than columns*rows.
     */
    fun pageCountFor(cardCount: Int, columns: Int, rows: Int): Int {
        val perPage = columns.coerceIn(1, MAX_COLUMNS) * rows.coerceIn(1, MAX_ROWS)
        return ((cardCount.coerceAtLeast(0) + perPage - 1) / perPage).coerceAtLeast(1)
    }

    /** Human-readable, explicit layout warnings (never silent clipping). */
    fun layoutWarningMessages(layout: CardPrintLayout.Layout): List<String> =
        layout.warnings.map { warning ->
            when (warning) {
                CardPrintLayout.LayoutWarning.GRID_CLAMPED ->
                    "الشبكة المطلوبة (${layout.requestedColumns}×${layout.requestedRows}) تتجاوز الحد المدعوم " +
                        "${MAX_COLUMNS}×${MAX_ROWS}؛ ستُطبع بحد ${layout.columns}×${layout.rows}."
                CardPrintLayout.LayoutWarning.GRID_PAGINATED ->
                    "الشبكة المطلوبة (${layout.requestedColumns}×${layout.requestedRows}) لا تتسع في صفحة واحدة " +
                        "بمقاس الكرت الثابت؛ ستُقسّم الكروت على صفحات إضافية (${layout.columns}×${layout.rows} في الصفحة) ولن يُقصّ أي كرت."
                CardPrintLayout.LayoutWarning.CARD_SCALED_TO_FIT ->
                    "مقاس الكرت أكبر من مساحة الطباعة في الصفحة؛ سيُصغّر تناسبياً حتى لا يُقصّ."
                CardPrintLayout.LayoutWarning.MARGIN_REDUCED ->
                    "هامش الصفحة كبير جداً لمقاس الورق؛ خُفّض تلقائياً حتى تتسع الكروت."
                CardPrintLayout.LayoutWarning.SPACING_REDUCED ->
                    "التباعد بين الكروت كبير جداً للشبكة المطلوبة؛ خُفّض تلقائياً حتى تتسع الكروت."
                CardPrintLayout.LayoutWarning.CARD_TOO_SMALL ->
                    VoucherPrintPolicy.cardSizeWarning(
                        layout.cardWidthPt / CardPrintLayout.PT_PER_MM,
                        layout.cardHeightPt / CardPrintLayout.PT_PER_MM
                    ) ?: "مقاس الكرت صغير؛ قد يصعب قراءة النص المطبوع."
            }
        }

    private fun warnLayoutIssues(layout: CardPrintLayout.Layout) {
        layoutWarningMessages(layout).forEach { AppFeedback.warning(it, long = true) }
    }

    private data class CardAssets(val background: Bitmap?, val logo: Bitmap?)

    /**
     * Load background/logo once per job and warn explicitly when an enabled
     * asset cannot be loaded — a missing background or logo must never just
     * vanish from the printed card.
     */
    private fun loadAssets(
        context: Context,
        config: CardTemplateConfig,
        customBgBitmap: Bitmap?,
        warn: Boolean = true
    ): CardAssets {
        val bg = customBgBitmap ?: loadPresetBitmap(context, config.bgPreset, config.customBgPath)
        val logo = loadLogoBitmap(context, config.logoUrl)
        if (warn) {
            if (config.backgroundEnabled && bg == null) {
                AppFeedback.warning(
                    "تعذر تحميل خلفية الكرت من التصميم؛ ستُطبع الكروت بدونها. تحقق من صورة الخلفية في التصميم.",
                    long = true
                )
            }
            if (config.logoConfig.visible && logo == null) {
                AppFeedback.warning(
                    "تعذر تحميل شعار الكرت من التصميم؛ سيظهر مكانه إطار فارغ. تحقق من صورة الشعار في التصميم.",
                    long = true
                )
            }
        }
        return CardAssets(bg, logo)
    }

    /**
     * WYSIWYG preview: renders sheet pages with the exact same
     * [drawHighFidelityCardPage] + [layoutFor] the PDF/print paths use, at
     * [scale] pixels per point. What this shows is what prints (on A4).
     */
    fun renderPreviewBitmaps(
        context: Context,
        config: CardTemplateConfig,
        users: List<UserManagerUser>,
        batch: GeneratedBatchRecord,
        customBgBitmap: Bitmap? = null,
        maxPages: Int = 3,
        scale: Float = 2f
    ): List<Bitmap> {
        if (users.isEmpty()) return emptyList()
        val assets = loadAssets(context, config, customBgBitmap, warn = false)
        val layout = layoutFor(config)
        val totalPages = layout.pageCount(users.size)
        return (0 until minOf(totalPages, maxPages.coerceAtLeast(1))).map { page ->
            val bmp = createBitmap(
                (layout.pageWidthPt * scale).toInt().coerceAtLeast(1),
                (layout.pageHeightPt * scale).toInt().coerceAtLeast(1),
                Bitmap.Config.ARGB_8888
            )
            val canvas = AndroidCanvas(bmp)
            canvas.drawColor(AndroidColor.WHITE)
            // drawHighFidelityCardPage scales layout points onto the canvas
            // size, which already includes `scale` pixels per point.
            drawHighFidelityCardPage(
                canvas = canvas,
                pageIndex = page,
                totalPages = totalPages,
                users = users,
                config = config,
                bgBitmap = assets.background,
                batch = batch,
                logoBitmap = assets.logo,
                layout = layout
            )
            bmp
        }
    }

    /**
     * Single-card WYSIWYG preview for the design editor: same card renderer
     * as print, with sample credentials so the barcode/QR shown is a real,
     * scannable code (of the sample data), the logo sits at its printed
     * left-anchored position, and the background is the printed one.
     */
    fun renderDesignPreviewBitmap(
        context: Context,
        design: Design,
        widthPx: Int = 840
    ): Bitmap {
        val config = designToTemplateConfig(design)
        val assets = loadAssets(context, config, null, warn = false)
        val layout = layoutFor(config)
        val cardAspect = (layout.designCardWidthMm / layout.designCardHeightMm)
            .coerceIn(0.2f, 10f)
        val heightPx = (widthPx / cardAspect).toInt().coerceAtLeast(1)
        val bmp = createBitmap(widthPx.coerceAtLeast(1), heightPx, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bmp)
        canvas.drawColor(AndroidColor.WHITE)
        // Draw in design millimetres scaled to the bitmap: element positions
        // and text point sizes scale exactly as they do on the printed card.
        val pxPerMm = widthPx / layout.designCardWidthMm
        canvas.scale(pxPerMm / CardPrintLayout.PT_PER_MM, pxPerMm / CardPrintLayout.PT_PER_MM)
        val cardRect = AndroidRectF(
            0f, 0f,
            CardPrintLayout.mmToPt(layout.designCardWidthMm),
            CardPrintLayout.mmToPt(layout.designCardHeightMm)
        )
        val sampleUser = UserManagerUser(
            username = "1234567890",
            password = "123456",
            profile = design.profile.text.ifBlank { "الباقة" }
        )
        val sampleBatch = GeneratedBatchRecord(
            batchId = "",
            profileName = sampleUser.profile,
            pricePerCard = design.price.text.filter { it.isDigit() }.toIntOrNull() ?: 0,
            count = 1,
            date = "",
            prefix = ""
        )
        drawCard(
            canvas = canvas,
            cardRect = cardRect,
            user = sampleUser,
            batch = sampleBatch,
            config = config,
            bgBitmap = assets.background,
            logoBitmap = assets.logo,
            layout = layout
        )
        return bmp
    }

    /**
     * Generates a preview PDF file in cache directory and returns the File.
     */
    fun generatePdfPreviewFile(
        context: Context,
        config: CardTemplateConfig,
        customBgBitmap: Bitmap? = null,
        users: List<UserManagerUser> = emptyList(),
        batch: GeneratedBatchRecord? = null
    ): File? {
        return try {
            if (users.isEmpty()) {
                AppFeedback.info("لا توجد كروت فعلية لمعاينتها أو تصديرها", long = true)
                return null
            }
            val realCards = users
            val curBatch = batch ?: GeneratedBatchRecord(
                batchId = "",
                profileName = realCards.firstOrNull()?.profile.orEmpty(),
                pricePerCard = 0,
                count = realCards.size,
                date = SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date()),
                prefix = ""
            )

            val assets = loadAssets(context, config, customBgBitmap)
            val layout = layoutFor(config)
            warnLayoutIssues(layout)

            val pdfDocument = android.graphics.pdf.PdfDocument()
            val totalPages = layout.pageCount(realCards.size)
            for (p in 0 until totalPages) {
                val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(
                    layout.pageWidthPt.toInt(), layout.pageHeightPt.toInt(), p + 1
                ).create()
                val page = pdfDocument.startPage(pageInfo)
                drawHighFidelityCardPage(
                    canvas = page.canvas,
                    pageIndex = p,
                    totalPages = totalPages,
                    users = realCards,
                    config = config,
                    bgBitmap = assets.background,
                    batch = curBatch,
                    logoBitmap = assets.logo,
                    layout = layout
                )
                pdfDocument.finishPage(page)
            }

            val previewDir = File(context.cacheDir, "previews").apply { mkdirs() }
            // Collision-free file stem: same-length Arabic template names
            // previously collapsed to the same preview file (audit P-15).
            val safeTemplateName = TemplatePrefKey.encode(config.templateName)
            val cacheFile = File(previewDir, "preview_$safeTemplateName.pdf")
            try {
                FileOutputStream(cacheFile).use { fos ->
                    pdfDocument.writeTo(fos)
                    fos.flush()
                }
            } catch (e: Exception) {
                // Never leave a truncated preview behind to be opened later
                // as if it were the whole batch.
                runCatching { cacheFile.delete() }
                throw e
            } finally {
                pdfDocument.close()
            }

            cacheFile
        } catch (e: Exception) {
            OperationTelemetry.record(event = OperationTelemetry.Event.EXPORT_RESULT, operation = OperationTelemetry.Operation.EXPORT, outcome = OperationTelemetry.Outcome.FAILURE, errorClass = OperationTelemetry.classify(e))
            null
        }
    }

    /**
     * Renders pages of a PDF file to Bitmaps using Android's native PdfRenderer.
     */
    fun renderPdfFileToBitmaps(pdfFile: File, maxPages: Int = 3): List<Bitmap> {
        val list = mutableListOf<Bitmap>()
        var pfd: android.os.ParcelFileDescriptor? = null
        var renderer: android.graphics.pdf.PdfRenderer? = null
        try {
            pfd = android.os.ParcelFileDescriptor.open(pdfFile, android.os.ParcelFileDescriptor.MODE_READ_ONLY)
            renderer = android.graphics.pdf.PdfRenderer(pfd)
            val pages = renderer.pageCount.coerceAtMost(maxPages)
            for (i in 0 until pages) {
                val page = renderer.openPage(i)
                val scale = 2
                val bmp = createBitmap(page.width * scale, page.height * scale, Bitmap.Config.ARGB_8888)
                val canvas = android.graphics.Canvas(bmp)
                canvas.drawColor(android.graphics.Color.WHITE)
                page.render(bmp, null, null, android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()
                list.add(bmp)
            }
        } catch (e: Exception) {
            OperationTelemetry.record(event = OperationTelemetry.Event.EXPORT_RESULT, operation = OperationTelemetry.Operation.EXPORT, outcome = OperationTelemetry.Outcome.FAILURE, errorClass = OperationTelemetry.classify(e))
        } finally {
            // Separate closes: a renderer close failure must not skip
            // closing the file descriptor underneath it.
            try { renderer?.close() } catch (ignored: Exception) {}
            try { pfd?.close() } catch (ignored: Exception) {}
        }
        return list
    }

    /**
     * Preview card design directly in built-in Android PDF reader
     */
    fun openPdfPreviewWithBuiltInViewer(
        context: Context,
        config: CardTemplateConfig,
        customBgBitmap: Bitmap? = null,
        users: List<UserManagerUser> = emptyList(),
        batch: GeneratedBatchRecord? = null
    ) {
        try {
            val cacheFile = generatePdfPreviewFile(context, config, customBgBitmap, users, batch) ?: return

            val uri = androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                cacheFile
            )

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(Intent.createChooser(intent, "معاينة ملف PDF - NetCraft"))
        } catch (e: Exception) {
            OperationTelemetry.record(event = OperationTelemetry.Event.EXPORT_RESULT, operation = OperationTelemetry.Operation.EXPORT, outcome = OperationTelemetry.Outcome.FAILURE, errorClass = OperationTelemetry.classify(e))
            AppFeedback.error("تعذر فتح معاينة PDF.")
        }
    }

    /**
     * Saves a file into the device's public Downloads collection and returns a
     * shareable Uri for it, or throws on failure.
     *
     * On Android 10+ (API 29+) direct File()/FileOutputStream writes into
     * Environment.getExternalStoragePublicDirectory(DIRECTORY_DOWNLOADS) fail
     * silently or throw under scoped storage — there is no legacy-storage
     * opt-in and no WRITE_EXTERNAL_STORAGE permission declared for this app.
     * MediaStore.Downloads is the only API that reliably works there without
     * any extra permission. Below API 29, MediaStore.Downloads does not exist
     * yet, so we fall back to the legacy direct-file path.
     */
    private fun saveToDownloads(context: Context, fileName: String, mimeType: String, write: (java.io.OutputStream) -> Unit): Uri {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                // Pending until fully written: a half-written PDF is never
                // visible in Downloads as if it were complete.
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw java.io.IOException("تعذر إنشاء الملف في مجلد التنزيلات")
            try {
                val stream = resolver.openOutputStream(uri)
                    ?: throw java.io.IOException("تعذر فتح ملف التنزيلات للكتابة")
                stream.use(write)
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                // Verify the publish actually happened: announcing success
                // while the row stays pending leaves an invisible file
                // (audit P-12). On failure delete the row, never orphan it.
                if (resolver.update(uri, values, null, null) < 1) {
                    throw java.io.IOException("تعذر نشر الملف في مجلد التنزيلات")
                }
            } catch (e: Exception) {
                runCatching { resolver.delete(uri, null, null) }
                throw e
            }
            return uri
        } else {
            @Suppress("DEPRECATION")
            // App subfolder only: FileProvider exposes Download/NetCraft/,
            // never the whole shared Downloads directory (B30).
            val downloadsDir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "NetCraft"
            )
            if (!downloadsDir.exists() && !downloadsDir.mkdirs()) {
                throw java.io.IOException("تعذر إنشاء مجلد التنزيلات")
            }
            // Basename only: a template/batch name must never traverse out
            // of Downloads on the legacy direct-file path.
            val targetFile = File(downloadsDir, File(fileName).name)
            FileOutputStream(targetFile).use(write)
            return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", targetFile)
        }
    }

    /**
     * Print cards and save PDF file directly to device Downloads
     */
    fun printAndSavePdfDocument(
        context: Context,
        config: CardTemplateConfig,
        customBgBitmap: Bitmap? = null,
        users: List<UserManagerUser> = emptyList(),
        batch: GeneratedBatchRecord? = null
    ) {
        try {
            if (users.isEmpty()) {
                AppFeedback.info("لا توجد كروت فعلية للطباعة أو التصدير", long = true)
                return
            }
            val realCards = users
            val curBatch = batch ?: GeneratedBatchRecord(
                batchId = "",
                profileName = realCards.firstOrNull()?.profile.orEmpty(),
                pricePerCard = 0,
                count = realCards.size,
                date = SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date()),
                prefix = ""
            )

            val assets = loadAssets(context, config, customBgBitmap)
            val layout = layoutFor(config)
            warnLayoutIssues(layout)

            // 1. Save PDF file to Downloads
            try {
                val safeTemplate = config.templateName.replace(Regex("[^A-Za-z0-9._-]"), "_").take(60)
                val fileName = "NetCraft_${safeTemplate}_${System.currentTimeMillis()}.pdf"

                val pdfDocument = android.graphics.pdf.PdfDocument()
                val totalPages = layout.pageCount(realCards.size)

                for (p in 0 until totalPages) {
                    val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(
                        layout.pageWidthPt.toInt(), layout.pageHeightPt.toInt(), p + 1
                    ).create()
                    val page = pdfDocument.startPage(pageInfo)
                    drawHighFidelityCardPage(
                        canvas = page.canvas,
                        pageIndex = p,
                        totalPages = totalPages,
                        users = realCards,
                        config = config,
                        bgBitmap = assets.background,
                        batch = curBatch,
                        logoBitmap = assets.logo,
                        layout = layout
                    )
                    pdfDocument.finishPage(page)
                }

                try {
                    saveToDownloads(context, fileName, "application/pdf") { out -> pdfDocument.writeTo(out) }
                    AppFeedback.success("تم حفظ ملف PDF في التنزيلات:\n$fileName", long = true)
                } finally {
                    pdfDocument.close()
                }
            } catch (e: Exception) {
                OperationTelemetry.record(event = OperationTelemetry.Event.EXPORT_RESULT, operation = OperationTelemetry.Operation.EXPORT, outcome = OperationTelemetry.Outcome.FAILURE, errorClass = OperationTelemetry.classify(e))
                AppFeedback.error("تعذر حفظ ملف PDF في التنزيلات.")
            }

            // 2. Open native print manager (assets/warnings already handled above)
            previewDesignInSystemPrint(context, config, assets.background, realCards, curBatch, assets, warn = false)
        } catch (e: Exception) {
            OperationTelemetry.record(event = OperationTelemetry.Event.EXPORT_RESULT, operation = OperationTelemetry.Operation.EXPORT, outcome = OperationTelemetry.Outcome.FAILURE, errorClass = OperationTelemetry.classify(e))
            AppFeedback.error("فشل إنشاء ملف الطباعة.")
        }
    }

    /**
     * The one system-print adapter for card sheets. The layout is resolved
     * in onLayout from the printer's actual media size and minimum margins,
     * so page count and card placement always match the paper the user
     * picked — and resolution/DPI never enters the geometry (points only).
     * [users] is the already-filtered printable set (profile-linked cards
     * only, per P0); this adapter prints exactly those, honouring the page
     * range chosen in the dialog.
     */
    private fun cardPrintAdapter(
        context: Context,
        config: CardTemplateConfig,
        users: List<UserManagerUser>,
        batch: GeneratedBatchRecord,
        assets: CardAssets,
        documentName: String
    ): PrintDocumentAdapter = object : PrintDocumentAdapter() {
        private var mPdfDocument: PrintedPdfDocument? = null
        private var layout: CardPrintLayout.Layout = layoutFor(config)
        private var totalPages: Int = layout.pageCount(users.size)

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
            layout = layoutForPrintAttributes(config, newAttributes)
            totalPages = layout.pageCount(users.size)
            val info = PrintDocumentInfo.Builder(documentName)
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(totalPages)
                .build()
            callback.onLayoutFinished(info, true)
        }

        override fun onWrite(
            pages: Array<out PageRange>,
            destination: ParcelFileDescriptor,
            cancellationSignal: CancellationSignal?,
            callback: WriteResultCallback
        ) {
            val pdfDoc = mPdfDocument
            if (pdfDoc == null) {
                callback.onWriteFailed("تعذر إنشاء ملف الطباعة.")
                return
            }
            try {
                // Honour the page selection the user made in the print
                // dialog — printing every sheet regardless silently prints
                // cards the user asked not to print.
                val requested = pages.filter { it.getStart() <= it.getEnd() }
                    .flatMap { r -> (r.getStart()..minOf(r.getEnd(), totalPages - 1)).toList() }
                    .filter { it in 0 until totalPages }
                    .distinct()
                    .sorted()
                    .ifEmpty { (0 until totalPages).toList() }

                for (pageNumber in requested) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback.onWriteCancelled()
                        return
                    }
                    val page = pdfDoc.startPage(pageNumber)
                    drawHighFidelityCardPage(
                        canvas = page.canvas,
                        pageIndex = pageNumber,
                        totalPages = totalPages,
                        users = users,
                        config = config,
                        bgBitmap = assets.background,
                        batch = batch,
                        logoBitmap = assets.logo,
                        layout = layout
                    )
                    pdfDoc.finishPage(page)
                }

                FileOutputStream(destination.fileDescriptor).use { out ->
                    pdfDoc.writeTo(out)
                }
                // Report exactly the pages written, not ALL_PAGES when the
                // user selected a subset in the print dialog.
                callback.onWriteFinished(
                    requested.map { PageRange(it, it) }.toTypedArray()
                )
            } catch (e: Exception) {
                OperationTelemetry.record(event = OperationTelemetry.Event.EXPORT_RESULT, operation = OperationTelemetry.Operation.EXPORT, outcome = OperationTelemetry.Outcome.FAILURE, errorClass = OperationTelemetry.classify(e))
                callback.onWriteFailed("تعذر إنشاء ملف الطباعة.")
            } finally {
                pdfDoc.close()
                mPdfDocument = null
            }
        }
    }

    /**
     * Preview card design directly in Android native System Print Spooler (PDF Preview)
     */
    fun previewDesignInSystemPrint(
        context: Context,
        config: CardTemplateConfig,
        customBgBitmap: Bitmap? = null,
        users: List<UserManagerUser>,
        batch: GeneratedBatchRecord
    ) {
        previewDesignInSystemPrint(context, config, customBgBitmap, users, batch, null, warn = true)
    }

    private fun previewDesignInSystemPrint(
        context: Context,
        config: CardTemplateConfig,
        customBgBitmap: Bitmap?,
        users: List<UserManagerUser>,
        batch: GeneratedBatchRecord,
        preloadedAssets: CardAssets?,
        warn: Boolean
    ) {
        if (users.isEmpty()) {
            AppFeedback.info("لا توجد كروت فعلية لمعاينتها", long = true)
            return
        }
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager == null) {
            AppFeedback.info("خدمة الطباعة غير متوفرة في هذا الجهاز!", long = true)
            return
        }
        val assets = preloadedAssets ?: loadAssets(context, config, customBgBitmap, warn)
        if (warn) warnLayoutIssues(layoutFor(config))
        printManager.print(
            "NetCraft - معاينة تصميم ${config.templateName}",
            cardPrintAdapter(
                context, config, users, batch, assets,
                "NetCraft_Preview_${config.templateName}.pdf"
            ),
            printAttributesFor(config)
        )
    }

    /**
     * Direct print of single user card.
     *
     * The card must look like the batch it belongs to, so the template linked
     * to the card's profile is used (the same lookup the batch print uses).
     * The grid collapses to a single voucher-sized card — stretching one card
     * over a whole A4 sheet is not a voucher.
     */
    fun printSingleCardDirectly(context: Context, user: UserManagerUser) {
        val singleBatch = GeneratedBatchRecord(
            batchId = "CARD_${user.username}",
            profileName = user.profile,
            pricePerCard = 0,
            count = 1,
            date = "",
            prefix = ""
        )
        val linkedTemplate = resolveLinkedTemplateName(context, user.profile)
        val template = linkedTemplate?.let { loadTemplateConfig(context, it) }
            ?: defaultSingleCardConfig(user.username)
        val cfg = template.copy(
            templateName = "كرت_فردي_${user.username}",
            columns = 1,
            rows = 1,
            autoFitA4 = false
        )
        printVoucherBatchDirectly(
            context = context,
            batch = singleBatch,
            users = listOf(user),
            config = cfg
        )
    }

    /**
     * Direct print of real generated batch. [users] must already be the
     * printable set (profile-linked only, per P0); exactly those print.
     */
    /**
     * Returns true only when the system print dialog was actually
     * handed the job. [onOutcome] reports the job's real end
     * (completed — including save-as-PDF — vs cancelled/failed):
     * callers must mark a batch printed from there, never at handoff,
     * or a cancelled dialog still leaves «طُبعت سابقاً» behind.
     */
    fun printVoucherBatchDirectly(
        context: Context,
        batch: GeneratedBatchRecord,
        users: List<UserManagerUser>,
        config: CardTemplateConfig,
        customBgBitmap: Bitmap? = null,
        onOutcome: ((completed: Boolean) -> Unit)? = null
    ): Boolean {
        if (users.isEmpty()) {
            AppFeedback.info("لا توجد كروت فعلية للطباعة", long = true)
            return false
        }
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager == null) {
            AppFeedback.info("خدمة الطباعة غير متوفرة في هذا الجهاز!", long = true)
            return false
        }
        val assets = loadAssets(context, config, customBgBitmap)
        warnLayoutIssues(layoutFor(config))
        val job = printManager.print(
            "NetCraft - كروت ${batch.batchId}",
            cardPrintAdapter(context, config, users, batch, assets, "NetCraft_TK_${batch.batchId}.pdf"),
            printAttributesFor(config)
        )
        if (onOutcome != null) {
            // PrintJob has no callback; poll like VoucherHtmlPrinter.
            val handler = Handler(Looper.getMainLooper())
            val startedAt = System.currentTimeMillis()
            fun poll() {
                when {
                    job.isCompleted -> onOutcome(true)
                    job.isCancelled || job.isFailed -> onOutcome(false)
                    System.currentTimeMillis() - startedAt > 30 * 60 * 1000L ->
                        onOutcome(false)
                    else -> handler.postDelayed({ poll() }, 500L)
                }
            }
            handler.postDelayed({ poll() }, 500L)
        }
        return true
    }

    private val pdfExportInProgress = java.util.concurrent.atomic.AtomicBoolean(false)

    /**
     * Save Cards Batch to PDF file and share.
     *
     * Rendering runs on a background thread: a 5000-card batch is ~100 A4
     * pages of canvas work and froze the UI (ANR risk) when done inline in
     * the click handler. [onComplete] is therefore invoked on that
     * background thread. A second export while one is running is refused
     * instead of producing two files / two share sheets.
     */
    fun saveBatchAsPdf(
        context: Context,
        batch: GeneratedBatchRecord,
        users: List<UserManagerUser>,
        config: CardTemplateConfig,
        customBgBitmap: Bitmap? = null,
        onComplete: (Uri?) -> Unit = {}
    ) {
        if (!pdfExportInProgress.compareAndSet(false, true)) {
            AppFeedback.info("يوجد تصدير PDF قيد التنفيذ؛ انتظر اكتماله أولاً", long = true)
            onComplete(null)
            return
        }
        val appContext = context.applicationContext
        Thread {
            try {
                saveBatchAsPdfBlocking(appContext, batch, users, config, customBgBitmap, onComplete)
            } finally {
                pdfExportInProgress.set(false)
            }
        }.apply { name = "card-pdf-export"; isDaemon = true }.start()
    }

    private fun saveBatchAsPdfBlocking(
        context: Context,
        batch: GeneratedBatchRecord,
        users: List<UserManagerUser>,
        config: CardTemplateConfig,
        customBgBitmap: Bitmap? = null,
        onComplete: (Uri?) -> Unit = {}
    ) {
        try {
            if (users.isEmpty()) {
                AppFeedback.info("لا توجد كروت فعلية للتصدير", long = true)
                onComplete(null)
                return
            }
            val assets = loadAssets(context, config, customBgBitmap)
            val layout = layoutFor(config)
            warnLayoutIssues(layout)
            val totalPages = layout.pageCount(users.size)

            // Standard ISO A4 in points (595 x 842 or 842 x 595)
            val pdfDoc = PdfDocument()

            for (pageNumber in 0 until totalPages) {
                val pageInfo = PdfDocument.PageInfo.Builder(
                    layout.pageWidthPt.toInt(), layout.pageHeightPt.toInt(), pageNumber + 1
                ).create()
                val page = pdfDoc.startPage(pageInfo)

                drawHighFidelityCardPage(
                    canvas = page.canvas,
                    pageIndex = pageNumber,
                    totalPages = totalPages,
                    users = users,
                    config = config,
                    bgBitmap = assets.background,
                    batch = batch,
                    logoBitmap = assets.logo,
                    layout = layout
                )

                pdfDoc.finishPage(page)
            }

            val fileName = "NetCraft_TK_${SpreadsheetExport.sanitizeFileNamePart(batch.batchId)}_${System.currentTimeMillis()}.pdf"
            val uri: Uri
            try {
                uri = saveToDownloads(context, fileName, "application/pdf") { out -> pdfDoc.writeTo(out) }
            } finally {
                pdfDoc.close()
            }

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "كروت ${batch.batchId} - NetCraft")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "حفظ أو مشاركة ملف PDF")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)

            AppFeedback.success("تم حفظ ملف PDF بنجاح (${users.size} كرت)", long = true)
            onComplete(uri)
        } catch (e: Exception) {
            OperationTelemetry.record(event = OperationTelemetry.Event.EXPORT_RESULT, operation = OperationTelemetry.Operation.EXPORT, outcome = OperationTelemetry.Outcome.FAILURE, errorClass = OperationTelemetry.classify(e))
            AppFeedback.error("تعذر حفظ ملف PDF.")
            onComplete(null)
        }
    }

    /** Header + one row per card, shared by the XLSX and CSV exports. An
     *  empty password exports as «بدون كلمة مرور», never as the username
     *  and never as a blank cell a reader could mistake for missing data. */
    private fun batchExportRows(
        batch: GeneratedBatchRecord,
        users: List<UserManagerUser>,
        posName: String
    ): List<List<String>> = buildList {
        add(
            listOf(
                "م", "اسم المستخدم", "كلمة المرور", "الباقة", "السعر",
                "نقطة البيع", "تاريخ التوليد", "الدفعة", "الحالة"
            )
        )
        users.forEachIndexed { index, user ->
            add(
                listOf(
                    (index + 1).toString(),
                    user.username,
                    CredentialStrength.displayPassword(user.password),
                    user.profile.ifEmpty { batch.profileName },
                    batch.pricePerCard.toString(),
                    posName,
                    batch.date,
                    batch.batchId,
                    if (user.active) "نشط" else "غير نشط"
                )
            )
        }
    }

    /**
     * Real Excel export: an `.xlsx` workbook written by [SpreadsheetExport]
     * (zip/XML, no library). All cells are text, so leading zeros in
     * 4-digit passwords survive and formula-looking values cannot execute.
     */
    fun exportBatchToXlsx(
        context: Context,
        batch: GeneratedBatchRecord,
        users: List<UserManagerUser>,
        posName: String = "المركز الرئيسي"
    ): File? = exportBatchSpreadsheet(
        context, batch, users, posName,
        extension = "xlsx",
        mimeType = SpreadsheetExport.XLSX_MIME_TYPE,
        chooserTitle = "مشاركة أو فتح في Excel",
        successLabel = "Excel"
    ) { rows -> SpreadsheetExport.xlsx(rows) }

    /**
     * CSV export (UTF-8 BOM for Arabic headers). Kept as its own option
     * next to the real XLSX export; the historical name stays so existing
     * callers keep compiling, but the file/messages now say CSV honestly.
     */
    fun exportBatchToExcel(
        context: Context,
        batch: GeneratedBatchRecord,
        users: List<UserManagerUser>,
        posName: String = "المركز الرئيسي"
    ): File? = exportBatchSpreadsheet(
        context, batch, users, posName,
        extension = "csv",
        mimeType = "text/csv",
        chooserTitle = "مشاركة أو فتح ملف CSV",
        successLabel = "CSV"
    ) { rows -> SpreadsheetExport.csv(rows).toByteArray(StandardCharsets.UTF_8) }

    private val spreadsheetExportInProgress =
        java.util.concurrent.atomic.AtomicBoolean(false)

    /**
     * Spreadsheet export runs on a background thread (encoding thousands
     * of credential rows froze the UI inline) and delivers the file via
     * the share sheet, so this returns null immediately; a second export
     * while one runs is refused instead of stacking share sheets.
     * Plaintext credential files must not accumulate in cache: previous
     * spreadsheet exports are deleted before the new one is written.
     */
    private fun exportBatchSpreadsheet(
        context: Context,
        batch: GeneratedBatchRecord,
        users: List<UserManagerUser>,
        posName: String,
        extension: String,
        mimeType: String,
        chooserTitle: String,
        successLabel: String,
        encode: (List<List<String>>) -> ByteArray
    ): File? {
        if (users.isEmpty()) {
            AppFeedback.info("لا توجد كروت فعلية للتصدير", long = true)
            return null
        }
        if (!spreadsheetExportInProgress.compareAndSet(false, true)) {
            AppFeedback.info("يوجد تصدير قيد التنفيذ؛ انتظر اكتماله أولاً", long = true)
            return null
        }
        val appContext = context.applicationContext
        Thread {
            try {
                exportBatchSpreadsheetBlocking(
                    appContext, batch, users, posName, extension, mimeType,
                    chooserTitle, successLabel, encode,
                )
            } finally {
                spreadsheetExportInProgress.set(false)
            }
        }.apply { name = "card-spreadsheet-export"; isDaemon = true }.start()
        return null
    }

    private fun exportBatchSpreadsheetBlocking(
        context: Context,
        batch: GeneratedBatchRecord,
        users: List<UserManagerUser>,
        posName: String,
        extension: String,
        mimeType: String,
        chooserTitle: String,
        successLabel: String,
        encode: (List<List<String>>) -> ByteArray
    ): File? {
        var file: File? = null
        try {
            val safeBatchId = SpreadsheetExport.sanitizeFileNamePart(batch.batchId)
            val fileName = "NetCraft_TK_${safeBatchId}_${System.currentTimeMillis()}.$extension"
            val exportDir = File(context.cacheDir, "exports")
            if (!exportDir.exists()) exportDir.mkdirs()
            // Delete prior plaintext credential exports (both forms)
            // before writing the new one.
            exportDir.listFiles { f ->
                f.name.startsWith("NetCraft_TK_") &&
                    (f.name.endsWith(".xlsx") || f.name.endsWith(".csv"))
            }?.forEach { runCatching { it.delete() } }
            file = File(exportDir, fileName)
            FileOutputStream(file).use { fos ->
                fos.write(encode(batchExportRows(batch, users, posName)))
            }

            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "تصدير دفعة كروت: ${batch.batchId}")
                putExtra(Intent.EXTRA_TEXT, "ملف $successLabel لكروت الدفعة ${batch.batchId} - نظام NetCraft (${users.size} كرت)")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, chooserTitle)
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)

            AppFeedback.success("تم تصدير ${users.size} كرت إلى $successLabel بنجاح!", long = true)
            return file
        } catch (e: Exception) {
            // Never leave a partial plaintext credential file behind.
            file?.let { runCatching { it.delete() } }
            OperationTelemetry.record(event = OperationTelemetry.Event.EXPORT_RESULT, operation = OperationTelemetry.Operation.EXPORT, outcome = OperationTelemetry.Outcome.FAILURE, errorClass = OperationTelemetry.classify(e))
            AppFeedback.error("تعذر تصدير الملف.")
            return null
        }
    }

    /**
     * Decode a local image reference in any form the app stores: plain file
     * path, file:// URI, or content:// URI (image picker). Remote http(s)
     * references are NOT fetched here — printing must not silently depend on
     * the network; callers warn explicitly when an enabled asset is missing.
     */
    // Tiny decode cache: editor previews re-render on every slider change
    // and must not re-decode the background/logo each time.
    private val bitmapCache = LinkedHashMap<String, Bitmap?>()

    @Synchronized
    private fun loadLocalBitmap(context: Context, reference: String?): Bitmap? {
        if (reference.isNullOrBlank()) return null
        if (bitmapCache.containsKey(reference)) return bitmapCache[reference]
        val decoded = try {
            val uri = reference.toUri()
            when (uri.scheme?.lowercase()) {
                "file" -> uri.path?.let { decodeFileBounded(it) }
                "content" -> decodeStreamBounded { context.contentResolver.openInputStream(uri) }
                null -> decodeFileBounded(reference)
                else -> null
            }
        } catch (_: Exception) {
            null
        }
        bitmapCache[reference] = decoded
        while (bitmapCache.size > 4) bitmapCache.remove(bitmapCache.keys.first())
        return decoded
    }


    // Print assets never need more than ~2048px on a side; decode bounds
    // first and sample down so a 12000x9000 photo cannot OOM the print path.
    private fun sampleSize(width: Int, height: Int, maxDim: Int = 2048): Int {
        var sample = 1
        var w = width
        var h = height
        while (w > maxDim || h > maxDim) {
            sample *= 2
            w /= 2
            h /= 2
        }
        return sample
    }

    private fun decodeFileBounded(path: String): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight)
        }
        return BitmapFactory.decodeFile(path, opts)
    }

    private fun decodeStreamBounded(open: () -> java.io.InputStream?): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open()?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return null
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight)
        }
        return open()?.use { BitmapFactory.decodeStream(it, null, opts) }
    }

    private fun loadPresetBitmap(context: Context, bgPreset: String, customBgPath: String?): Bitmap? {
        // A stored custom background always wins over a preset name, whatever
        // scheme it was saved with (file/content/plain path).
        loadLocalBitmap(context, customBgPath)?.let { return it }
        if (bgPreset == "custom" || bgPreset == "none") return null
        val resId = when (bgPreset) {
            "bg_card_200" -> R.drawable.bg_card_200
            "bg_card_500" -> R.drawable.bg_card_500
            else -> R.drawable.bg_card_100
        }
        return try {
            val opts = BitmapFactory.Options().apply {
                inScaled = false
            }
            BitmapFactory.decodeResource(context.resources, resId, opts)
        } catch (_: Exception) {
            null
        }
    }

    /** Loads the card logo from a file path, file:// or content:// URI. */
    private fun loadLogoBitmap(context: Context, url: String?): Bitmap? =
        loadLocalBitmap(context, url)

    /**
     * Render one sheet of cards. This is the ONLY card-sheet renderer:
     * system print, PDF export and previews all call it with a layout from
     * [layoutFor]/[layoutForPrintAttributes], so they cannot diverge.
     *
     * The canvas is scaled from layout points to the canvas size, which
     * absorbs the small difference between the requested page size and a
     * printer's printable area without changing pagination or text size
     * (points in, points out — DPI never enters).
     *
     * `users` is the whole printable set (profile-linked only, per P0);
     * each page draws only its own slice so the printed total equals the
     * generated count exactly (no repeats, no padding, no clipped extras:
     * fixed-size grids paginate via the layout).
     */
    fun drawHighFidelityCardPage(
        canvas: AndroidCanvas,
        pageIndex: Int,
        totalPages: Int,
        users: List<UserManagerUser>,
        config: CardTemplateConfig,
        bgBitmap: Bitmap?,
        batch: GeneratedBatchRecord,
        logoBitmap: Bitmap? = null,
        layout: CardPrintLayout.Layout = layoutFor(
            config,
            canvas.width.toFloat().coerceAtLeast(1f),
            canvas.height.toFloat().coerceAtLeast(1f)
        )
    ) {
        val startIndex = pageIndex * layout.cardsPerPage
        if (startIndex >= users.size || pageIndex < 0) return
        val endIndex = minOf(startIndex + layout.cardsPerPage, users.size)

        val saveCount = canvas.save()
        try {
            if (canvas.width > 0 && canvas.height > 0) {
                canvas.scale(
                    canvas.width / layout.pageWidthPt,
                    canvas.height / layout.pageHeightPt
                )
            }
            for (slot in 0 until endIndex - startIndex) {
                val rect = layout.cardRect(slot)
                drawCard(
                    canvas = canvas,
                    cardRect = AndroidRectF(rect.left, rect.top, rect.right, rect.bottom),
                    user = users[startIndex + slot],
                    batch = batch,
                    config = config,
                    bgBitmap = bgBitmap,
                    logoBitmap = logoBitmap,
                    layout = layout
                )
            }

            // Page numbering is page-level metadata and remains in the footer.
            if (config.pageNumberingEnabled) {
                val numPaint = AndroidPaint().apply {
                    isAntiAlias = true
                    textAlign = AndroidPaint.Align.RIGHT
                    textSize = CardPrintLayout.printTextSizePt(8f)
                    color = ("#64748B").toColorInt()
                }
                val numText = config.pageNumberingText
                    .replace("{page}", "${pageIndex + 1}")
                    .replace("{total}", "$totalPages")
                    .ifEmpty { "${pageIndex + 1}/$totalPages" }
                canvas.drawText(
                    numText,
                    layout.pageWidthPt - layout.originXPt,
                    layout.pageHeightPt - 8f,
                    numPaint
                )
            }
        } finally {
            canvas.restoreToCount(saveCount)
        }
    }

    /**
     * Draw a single card (background, elements, border) inside [cardRect]
     * in layout points. Shared by the sheet renderer and the design-editor
     * preview bitmap. Elements are clipped to the card, exactly as the
     * preview clips them, so overflow looks the same before printing.
     */
    private fun drawCard(
        canvas: AndroidCanvas,
        cardRect: AndroidRectF,
        user: UserManagerUser,
        batch: GeneratedBatchRecord,
        config: CardTemplateConfig,
        bgBitmap: Bitmap?,
        logoBitmap: Bitmap?,
        layout: CardPrintLayout.Layout
    ) {
        val saveCount = canvas.save()
        try {
            canvas.clipRect(cardRect)
            // 1. Background
            if (config.backgroundEnabled && bgBitmap != null) {
                val bitmapPaint = AndroidPaint().apply {
                    isAntiAlias = true
                    isFilterBitmap = true
                    isDither = true
                }
                val src = AndroidRect(0, 0, bgBitmap.width, bgBitmap.height)
                canvas.drawBitmap(bgBitmap, src, cardRect, bitmapPaint)
            } else if (config.backgroundEnabled && config.bgPreset !in listOf("custom", "none")) {
                // Built-in preset artwork could not be decoded: fall back to
                // the default voucher graphic (loadAssets already warned).
                drawDefaultVoucherGraphic(canvas, cardRect, config)
            } else {
                // Background disabled, or a custom background that failed to
                // load (already warned explicitly): clean white card, never a
                // silently substituted design.
                val whitePaint = AndroidPaint().apply {
                    isAntiAlias = true
                    style = AndroidPaint.Style.FILL
                    color = AndroidColor.WHITE
                }
                canvas.drawRect(cardRect, whitePaint)
            }

            // 2. All configured elements (real data, real barcode/QR)
            drawCardElements(canvas, cardRect, user, batch, config, logoBitmap, layout)
        } finally {
            canvas.restoreToCount(saveCount)
        }

        // 3. Border last, unclipped, so its stroke is fully visible.
        if (config.borderEnabled) {
            val borderPaint = AndroidPaint().apply {
                isAntiAlias = true
                style = AndroidPaint.Style.STROKE
                strokeWidth = CardPrintLayout.mmToPt(config.borderSizeMm).coerceAtLeast(0.5f)
                color = parseColorSafe(config.borderColorHex, AndroidColor.BLACK)
            }
            canvas.drawRect(cardRect, borderPaint)
        }
    }

    /** Renders a ZXing [BitMatrix] (QR or Code128) scaled to fit [rect], keeping
     *  square modules crisp for reliable scanning. */
    private fun drawBitMatrix(
        canvas: AndroidCanvas,
        matrix: BitMatrix,
        rect: AndroidRectF,
        paint: AndroidPaint
    ) {
        val w = matrix.width
        val h = matrix.height
        if (w <= 0 || h <= 0) return
        // Fit the matrix inside the rect while preserving module aspect ratio
        val moduleSize = minOf(rect.width() / w, rect.height() / h)
        val totalW = moduleSize * w
        val totalH = moduleSize * h
        val originX = rect.left + (rect.width() - totalW) / 2f
        val originY = rect.top + (rect.height() - totalH) / 2f
        for (x in 0 until w) {
            var runStart = -1
            for (y in 0 until h) {
                if (matrix[x, y]) {
                    if (runStart < 0) runStart = y
                } else if (runStart >= 0) {
                    canvas.drawRect(
                        originX + x * moduleSize,
                        originY + runStart * moduleSize,
                        originX + (x + 1) * moduleSize,
                        originY + y * moduleSize,
                        paint
                    )
                    runStart = -1
                }
            }
            if (runStart >= 0) {
                canvas.drawRect(
                    originX + x * moduleSize,
                    originY + runStart * moduleSize,
                    originX + (x + 1) * moduleSize,
                    originY + h * moduleSize,
                    paint
                )
            }
        }
    }

    private fun drawCardElements(
        canvas: AndroidCanvas,
        cardRect: AndroidRectF,
        user: UserManagerUser,
        batch: GeneratedBatchRecord,
        config: CardTemplateConfig,
        logoBitmap: Bitmap? = null,
        layout: CardPrintLayout.Layout
    ) {
        // Element coordinates are design millimetres; the layout says which
        // physical card size they refer to, so positions scale exactly with
        // the card (including the scaled-to-fit case) at any printer DPI.
        val scaleX = cardRect.width() / layout.designCardWidthMm
        val scaleY = cardRect.height() / layout.designCardHeightMm

        // Design editor positions X from the card's left edge. Match that contract
        // in exports rather than interpreting it as a right-edge offset.
        // `elem.titleText` is the element's LABEL (drawn on the line above the
        // value) while `displayText` is the actual data of this card.
        // Shrink (never grow) text so a long value — a 30-char username, a
        // long Arabic profile/network name — fits inside the card instead
        // of being silently clipped by the card clip rect. Floor 4pt keeps
        // it legible; anything still wider is a design error the preview
        // shows identically.
        fun fitTextSize(paint: AndroidPaint, text: String, maxWidthPt: Float) {
            if (text.isEmpty() || maxWidthPt <= 0f) return
            val measured = paint.measureText(text)
            if (measured > maxWidthPt) {
                paint.textSize = (paint.textSize * maxWidthPt / measured).coerceAtLeast(4f)
            }
        }

        fun drawTextItem(elem: CardElementConfig, displayText: String) {
            if (!elem.visible || displayText.isEmpty()) return
            val paint = AndroidPaint().apply {
                isAntiAlias = true
                textAlign = AndroidPaint.Align.LEFT
                textSize = CardPrintLayout.printTextSizePt(elem.fontSize)
                color = parseColorSafe(elem.colorHex, ("#0F172A").toColorInt())
                isFakeBoldText = elem.isBold
                if (elem.isItalic) textSkewX = -0.25f
            }
            val posX = cardRect.left + (elem.xMm * scaleX)
            fitTextSize(paint, displayText, cardRect.right - 2f - posX)
            val textTop = cardRect.top + (elem.yMm * scaleY)
            if (elem.showTitle && elem.titleText.isNotEmpty()) {
                val titlePaint = AndroidPaint().apply {
                    isAntiAlias = true
                    textAlign = paint.textAlign
                    textSize = CardPrintLayout.printTextSizePt(elem.fontSize * 0.7f)
                    color = parseColorSafe(elem.colorHex, AndroidColor.DKGRAY)
                }
                val labelBaseline = textTop - titlePaint.fontMetrics.descent - titlePaint.textSize * 0.15f
                canvas.drawText(elem.titleText, posX, labelBaseline, titlePaint)
            }
            canvas.drawText(displayText, posX, textTop - paint.fontMetrics.ascent, paint)
        }

        // 1. Username / Code (ALWAYS displays real user code, positioned at exact xMm & yMm)
        if (config.showUsername && config.usernameConfig.visible) {
            val uCfg = config.usernameConfig
            val uPaint = AndroidPaint().apply {
                isAntiAlias = true
                textAlign = AndroidPaint.Align.LEFT
                textSize = CardPrintLayout.printTextSizePt(uCfg.fontSize)
                color = parseColorSafe(uCfg.colorHex, ("#0F172A").toColorInt())
                isFakeBoldText = uCfg.isBold
                if (uCfg.isItalic) textSkewX = -0.25f
            }
            val posX = cardRect.left + (uCfg.xMm * scaleX)
            val textTop = cardRect.top + (uCfg.yMm * scaleY)

            if (uCfg.showTitle && uCfg.titleText.isNotEmpty()) {
                val titlePaint = AndroidPaint().apply {
                    isAntiAlias = true
                    textAlign = uPaint.textAlign
                    textSize = CardPrintLayout.printTextSizePt(uCfg.fontSize * 0.65f)
                    color = parseColorSafe(uCfg.colorHex, AndroidColor.DKGRAY)
                }
                val labelBaseline = textTop - titlePaint.fontMetrics.descent - titlePaint.textSize * 0.15f
                canvas.drawText(uCfg.titleText, posX, labelBaseline, titlePaint)
            }

            // Real user username code (shrunk to fit, never clipped)
            fitTextSize(uPaint, user.username, cardRect.right - 2f - posX)
            canvas.drawText(user.username, posX, textTop - uPaint.fontMetrics.ascent, uPaint)
        }

        // 2. Title
        if (config.titleConfig.visible) {
            drawTextItem(config.titleConfig, config.titleConfig.titleText)
        }

        // 3. Password. An empty password is printed as such — never as the
        // username, which would hand the customer a credential that does
        // not log in (User=Pass cards carry password == username already).
        if (config.passwordConfig.visible) {
            val pText = CredentialStrength.displayPassword(user.password)
            drawTextItem(config.passwordConfig, pText)
        }

        // 4. Price — the batch price is the real value; the design's own text is
        // only used when the batch carries no price at all.
        if (config.priceConfig.visible) {
            val prText = when {
                batch.pricePerCard > 0 -> CardPrintLayout.formatPrice(batch.pricePerCard)
                config.priceConfig.titleText.isNotEmpty() -> config.priceConfig.titleText
                else -> ""
            }
            drawTextItem(config.priceConfig, prText)
        }

        // 5. Profile (package name) — the plan the card is worth.
        if (config.profileConfig.visible) {
            val pfText = user.profile.ifEmpty { batch.profileName }
            drawTextItem(config.profileConfig, pfText)
        }

        // 6. Payment / Batch
        if (config.paymentConfig.visible) {
            // This field is configured as literal text in the design editor.
            // Never print the internal batch identifier as card content.
            drawTextItem(config.paymentConfig.copy(showTitle = false), config.paymentConfig.titleText)
        }

        // 7. Serial
        if (config.serialConfig.visible) {
            drawTextItem(config.serialConfig, user.username.takeLast(4))
        }

        // 8. POS
        if (config.posConfig.visible) {
            val posText = config.posConfig.titleText.ifEmpty { "المركز الرئيسي" }
            drawTextItem(config.posConfig, posText)
        }

        // 9. Barcode / QR Code — REAL scannable codes via ZXing.
        // QR encodes "username:password" (readable by any scanner app), the linear
        // barcode encodes the username as Code128.
        if (config.barcodeConfig.visible) {
            val bCfg = config.barcodeConfig
            val bw = (bCfg.widthMm * scaleX).coerceAtLeast(10f)
            val bh = (bCfg.heightMm * scaleY).coerceAtLeast(6f)
            val bx = cardRect.left + (bCfg.xMm * scaleX)
            val by = cardRect.top + (bCfg.yMm * scaleY)
            val bRect = AndroidRectF(bx, by, bx + bw, by + bh)

            val bgPaint = AndroidPaint().apply {
                isAntiAlias = true
                style = AndroidPaint.Style.FILL
                color = AndroidColor.WHITE
            }
            canvas.drawRoundRect(bRect, 2f, 2f, bgPaint)

            val pad = (bCfg.paddingMm * scaleX).coerceIn(0f, bw * 0.25f)
            val innerRect = AndroidRectF(bRect.left + pad, bRect.top + pad, bRect.right - pad, bRect.bottom - pad)

            val darkPaint = AndroidPaint().apply {
                isAntiAlias = false // crisp module edges scan better
                color = AndroidColor.BLACK
                style = AndroidPaint.Style.FILL
            }

            try {
                if (bCfg.barcodeType == "qr") {
                    // Real QR code (ZXing) carrying the voucher credentials
                    val content = if (user.password.isNotBlank()) {
                        "${user.username}:${user.password}"
                    } else {
                        user.username
                    }
                    val hints = mapOf(EncodeHintType.MARGIN to 0, EncodeHintType.CHARACTER_SET to "UTF-8")
                    val matrix: BitMatrix = QRCodeWriter().encode(
                        content, BarcodeFormat.QR_CODE,
                        innerRect.width().toInt().coerceAtLeast(21),
                        innerRect.height().toInt().coerceAtLeast(21),
                        hints
                    )
                    drawBitMatrix(canvas, matrix, innerRect, darkPaint)
                } else {
                    // Real Code128 barcode (ZXing) carrying the username
                    val content = user.username
                    val hints = mapOf(EncodeHintType.MARGIN to 1)
                    val matrix: BitMatrix = Code128Writer().encode(
                        content, BarcodeFormat.CODE_128,
                        innerRect.width().toInt().coerceAtLeast(40),
                        innerRect.height().toInt().coerceAtLeast(12),
                        hints
                    )
                    drawBitMatrix(canvas, matrix, innerRect, darkPaint)
                }
            } catch (e: Exception) {
                // Encoding failed (e.g. empty content) — draw an honest empty box
                // instead of a fake decorative pattern.
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.EXPORT_RESULT,
                    operation = OperationTelemetry.Operation.EXPORT,
                    outcome = OperationTelemetry.Outcome.FAILURE,
                    errorClass = OperationTelemetry.ErrorClass.PARSE
                )
            }
        }

        // 10. Logo
        if (config.logoConfig.visible) {
            val lCfg = config.logoConfig
            val lw = (lCfg.widthMm * scaleX).coerceAtLeast(8f)
            val lh = (lCfg.heightMm * scaleY).coerceAtLeast(8f)
            val lx = cardRect.left + (lCfg.xMm * scaleX)
            val ly = cardRect.top + (lCfg.yMm * scaleY)
            val lRect = AndroidRectF(lx, ly, lx + lw, ly + lh)

            if (logoBitmap != null) {
                val logoPaint = AndroidPaint().apply {
                    isAntiAlias = true
                    isFilterBitmap = true
                    isDither = true
                }
                canvas.drawBitmap(logoBitmap, AndroidRect(0, 0, logoBitmap.width, logoBitmap.height), lRect, logoPaint)
            } else {
                // No image available — draw an honest empty placeholder instead
                // of pretending a logo is there.
                val logoPaint = AndroidPaint().apply {
                    isAntiAlias = true
                    style = AndroidPaint.Style.STROKE
                    strokeWidth = 1f
                    color = AndroidColor.DKGRAY
                }
                canvas.drawRoundRect(lRect, 2f, 2f, logoPaint)
            }
        }

        // Page note is a card element in the editor preview, so honor its saved
        // millimeter coordinates on every card instead of moving it to the sheet footer.
        if (config.pageNoteEnabled && config.pageNoteText.isNotEmpty()) {
            val notePaint = AndroidPaint().apply {
                isAntiAlias = true
                textAlign = AndroidPaint.Align.LEFT
                textSize = CardPrintLayout.printTextSizePt(config.pageNoteSize)
                color = parseColorSafe(config.pageNoteColorHex, ("#0C5A60").toColorInt())
                isFakeBoldText = true
            }
            val noteX = cardRect.left + config.pageNoteX * scaleX
            val noteTop = cardRect.top + config.pageNoteY * scaleY
            fitTextSize(notePaint, config.pageNoteText, cardRect.right - 2f - noteX)
            canvas.drawText(config.pageNoteText, noteX, noteTop - notePaint.fontMetrics.ascent, notePaint)
        }
    }

    private fun drawDefaultVoucherGraphic(
        canvas: AndroidCanvas,
        cardRect: AndroidRectF,
        config: CardTemplateConfig
    ) {
        // Deep Navy Background like Screenshot 1
        val bgPaint = AndroidPaint().apply {
            isAntiAlias = true
            style = AndroidPaint.Style.FILL
            color = ("#0C2340").toColorInt() // Deep Luxury Navy
        }
        canvas.drawRoundRect(cardRect, 3f, 3f, bgPaint)

        // Right White Price Pill
        val pillRight = cardRect.right - 3f
        val pillLeft = cardRect.right - (cardRect.width() * 0.22f)
        val pillTop = cardRect.top + 3f
        val pillBottom = cardRect.bottom - 3f
        val pricePill = AndroidRectF(pillLeft, pillTop, pillRight, pillBottom)

        val whitePaint = AndroidPaint().apply {
            isAntiAlias = true
            style = AndroidPaint.Style.FILL
            color = AndroidColor.WHITE
        }
        canvas.drawRoundRect(pricePill, 8f, 8f, whitePaint)

        // Center White Pin/Username Pill
        val pinLeft = cardRect.left + (cardRect.width() * 0.22f)
        val pinRight = pillLeft - 4f
        val pinTop = cardRect.top + (cardRect.height() * 0.22f)
        val pinBottom = cardRect.top + (cardRect.height() * 0.58f)
        val pinPill = AndroidRectF(pinLeft, pinTop, pinRight, pinBottom)
        canvas.drawRoundRect(pinPill, 6f, 6f, whitePaint)

        // Left Network Icon Area
        val netPaint = AndroidPaint().apply {
            isAntiAlias = true
            textAlign = AndroidPaint.Align.CENTER
            textSize = 5.5f
            color = AndroidColor.WHITE
            isFakeBoldText = true
        }
        val leftCenterX = cardRect.left + (cardRect.width() * 0.11f)
        canvas.drawText("Network", leftCenterX, cardRect.bottom - 5f, netPaint)
    }

    private fun parseColorSafe(hex: String, fallback: Int): Int {
        return try {
            if (hex.startsWith("#")) (hex).toColorInt()
            else ("#$hex").toColorInt()
        } catch (_: Exception) {
            fallback
        }
    }
}
