package com.example.ui.screens.designs
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.theme.Radii
import com.example.ui.theme.netCraftColors
import com.example.ui.theme.Spacing
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.core.graphics.toColorInt
import androidx.core.net.toUri
import com.example.ui.components.AppFeedback
import java.util.Locale
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.BackgroundType
import com.example.data.CardsCharset
import com.example.data.Design
import com.example.data.ElementStyle
import com.example.ui.screens.designs.cardSize
import com.example.data.model.UserManagerUser
import com.example.ui.screens.GeneratedBatchRecord
import com.example.ui.viewmodel.DesignOperationFeedback
import com.example.ui.viewmodel.DesignsViewModel
import com.example.feature.print.CardPrintAndExportHelper
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Coil model allowlist for stored design images: local files and
 *  the one consented remote host only. A legacy/foreign remote URL
 *  in bgUrl/logoUrl must not load (IP/timing leak, redirect and
 *  size limits bypassed) merely by opening the designs screen. */
internal fun safeDesignImageModel(url: String?): String? {
    val value = url?.trim().orEmpty()
    if (value.isEmpty()) return null
    val lower = value.lowercase(java.util.Locale.ROOT)
    return when {
        lower.startsWith("file:") ||
            lower.startsWith("content:") ||
            lower.startsWith("android.resource:") -> value
        lower.startsWith("https://images.unsplash.com/") -> value
        else -> null
    }
}

internal suspend fun copyBackgroundToAppStorage(
    context: Context,
    source: Uri,
    designId: String,
    onProgress: (readBytes: Long, totalBytes: Long) -> Unit = { _, _ -> }
): String? {
    val directory = File(context.filesDir, "card_backgrounds").apply { mkdirs() }
    val target = File(directory, "${designId}_${System.currentTimeMillis()}.img")
    var httpConnection: HttpURLConnection? = null
    return try {
        var totalBytes = -1L
        val inputStream: InputStream? = when (source.scheme?.lowercase(Locale.ROOT)) {
            "https" -> {
                val url = URL(source.toString())
                require(url.host.equals("images.unsplash.com", ignoreCase = true)) {
                    "مصدر الخلفية عن بُعد غير مسموح"
                }
                val connection = (url.openConnection() as HttpURLConnection).also { httpConnection = it }
                connection.connectTimeout = 10_000
                connection.readTimeout = 15_000
                connection.instanceFollowRedirects = true
                connection.setRequestProperty("Accept", "image/jpeg,image/png,image/webp")
                connection.connect()
                val finalUrl = connection.url
                require(
                    finalUrl.protocol.equals("https", ignoreCase = true) &&
                        finalUrl.host.equals("images.unsplash.com", ignoreCase = true)
                ) { "أُعيد توجيه التنزيل إلى مصدر غير مسموح" }
                val contentType = connection.contentType
                    ?.substringBefore(';')?.trim()?.lowercase(Locale.ROOT)
                require(contentType == null || contentType.startsWith("image/")) {
                    "المحتوى المنزّل ليس صورة"
                }
                totalBytes = connection.contentLengthLong
                require(totalBytes < 0 || totalBytes <= MAX_BACKGROUND_BYTES) {
                    "حجم الخلفية يتجاوز الحد المسموح (5 ميغابايت)"
                }
                connection.inputStream
            }
            "http" -> throw IllegalArgumentException("لا تُقبل خلفيات عبر HTTP غير المشفّر")
            else -> context.contentResolver.openInputStream(source)
        }
        inputStream?.use { input ->
            FileOutputStream(target).use { output ->
                val buffer = ByteArray(16 * 1024)
                var copied = 0L
                while (true) {
                    // Blocking copy must honour coroutine cancellation
                    // between chunks; the catch below deletes the
                    // partial target so no orphan file remains.
                    kotlinx.coroutines.currentCoroutineContext()
                        .let { ctx ->
                            val job = ctx[kotlinx.coroutines.Job]
                            if (job != null && !job.isActive) {
                                throw kotlinx.coroutines.CancellationException(
                                    "background copy cancelled"
                                )
                            }
                        }
                    val read = input.read(buffer)
                    if (read < 0) break
                    copied += read
                    require(copied <= MAX_BACKGROUND_BYTES) {
                        "حجم الخلفية يتجاوز الحد المسموح (5 ميغابايت)"
                    }
                    output.write(buffer, 0, read)
                    onProgress(copied, totalBytes)
                }
                require(copied > 0) { "ملف الخلفية فارغ" }
            }
        } ?: return null

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(target.absolutePath, bounds)
        val mime = bounds.outMimeType?.lowercase(Locale.ROOT)
        require(
            mime in setOf("image/jpeg", "image/png", "image/webp") &&
                bounds.outWidth > 0 && bounds.outHeight > 0
        ) { "الملف ليس صورة مدعومة (JPEG أو PNG أو WebP)" }
        require(
            bounds.outWidth <= MAX_BACKGROUND_DIMENSION &&
                bounds.outHeight <= MAX_BACKGROUND_DIMENSION
        ) { "أبعاد الصورة كبيرة جداً (الحد الأقصى 4096×4096)" }
        Uri.fromFile(target).toString()
    } catch (e: Exception) {
        target.delete()
        throw e
    } finally {
        httpConnection?.disconnect()
    }
}

internal fun deleteStoredBackgroundIfOwned(context: Context, url: String?) {
    if (url.isNullOrBlank()) return
    try {
        val uri = (url).toUri()
        val file = if (uri.scheme == "file") File(uri.path ?: "") else null
        val ownedDirectory = File(context.filesDir, "card_backgrounds").canonicalFile
        if (file != null && file.exists() && file.canonicalFile.parentFile == ownedDirectory) {
            file.delete()
        }
    } catch (_: Exception) {
        // A remote/built-in URL or an already removed file needs no cleanup.
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackageDropdown(
    label: String,
    selectedValue: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedValue.ifEmpty { "غير مرتبط" },
            onValueChange = {},
            readOnly = true,
            label = { Text(label, fontSize = 11.sp) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, true)
                .fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(Radii.sm)
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("بدون ربط (افتراضي)") },
                onClick = {
                    onSelect("")
                    expanded = false
                }
            )
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt) },
                    onClick = {
                        onSelect(opt)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun DesignCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Radii.md),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = netCraftColors().primary,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            content()
        }
    }
}

@Composable
fun SwitchRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(Radii.sm))
            .clickable(role = androidx.compose.ui.semantics.Role.Button) { onCheckedChange(!checked) }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

/**
 * Honest notice for a NumField text, or null when the text is a
 * partial value ("", "-", "1.") or exactly what will be stored.
 * Clamping, invalid text and excess precision used to be silent:
 * the field showed 999 while the draft used 12, invalid text kept
 * the old value invisibly, and 1.234 stored while displaying 1.2.
 */
internal fun numFieldNotice(
    text: String,
    value: Float,
    min: Float,
    max: Float,
    decimals: Int,
): String? {
    val trimmed = text.trim()
    if (trimmed.isEmpty() || trimmed == "-") return null
    if (trimmed.endsWith(".") && trimmed.count { it == '.' } == 1) return null
    fun fmt(v: Float): String =
        String.format(Locale.US, "%.${decimals}f", v)
    val parsed = trimmed.toFloatOrNull()
        ?: return "رقم غير صالح؛ القيمة الحالية ${fmt(value)} لم تتغير"
    if (parsed < min || parsed > max) {
        val clamped = minOf(max, maxOf(min, parsed))
        return "المسموح من ${fmt(min)} إلى ${fmt(max)}؛ " +
            "القيمة المستخدمة الآن ${fmt(clamped)}"
    }
    val fractionDigits = trimmed.substringAfter('.', "")
        .trimEnd('0').length
    if (fractionDigits > decimals) {
        return if (decimals == 0) {
            "عدد صحيح فقط؛ سيُستخدم ${parsed.toInt()} من $trimmed"
        } else {
            "سيُحفظ $trimmed ويُعرض مقرّباً إلى ${fmt(parsed)}"
        }
    }
    return null
}

@Composable
fun NumField(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    step: Float = 1f,
    min: Float = 0f,
    max: Float = 999f,
    decimals: Int = 0,
    modifier: Modifier = Modifier
) {
    val clamp = { v: Float -> min(max, max(min, v)) }
    // Local text so the field can be cleared or hold a partial value
    // ("1.", "-") and Arabic-Indic digits; parent updates on parse.
    var text by remember(label) { mutableStateOf(String.format(Locale.US, "%.${decimals}f", value)) }
    var focused by remember { mutableStateOf(false) }
    val notice = if (focused) numFieldNotice(text, value, min, max, decimals) else null
    LaunchedEffect(value, focused) {
        if (!focused) text = String.format(Locale.US, "%.${decimals}f", value)
    }
    
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 2.dp)
        )
        
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            IconButton(
                onClick = { onValueChange(clamp(value - step)) },
                enabled = value > min + 0.0001f,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("-", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            
            OutlinedTextField(
                value = text,
                onValueChange = { raw ->
                    val normalized = com.example.domain.cards.CardCreationOptions.normalizeDigits(raw)
                        .replace('٫', '.').replace(',', '.')
                    if (normalized.length <= 12 && normalized.all { it.isDigit() || it == '.' || it == '-' }) {
                        text = normalized
                        normalized.toFloatOrNull()?.let { onValueChange(clamp(it)) }
                    }
                },
                label = { Text(label) },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
                ),
                modifier = Modifier.weight(1f).onFocusChanged { focused = it.isFocused },
                textStyle = MaterialTheme.typography.bodySmall.copy(
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                ),
                singleLine = true,
                isError = notice != null,
                supportingText = notice?.let { n -> { Text(n) } },
                shape = RoundedCornerShape(8.dp)
            )
            
            IconButton(
                onClick = { onValueChange(clamp(value + step)) },
                enabled = value < max - 0.0001f,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("+", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ColorField(
    label: String,
    value: String,
    onSelectClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = try {
        Color((value).toColorInt())
    } catch (_: Exception) {
        Color.Black
    }
    
    Row(
        modifier = modifier
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(Radii.sm))
            .clickable(role = androidx.compose.ui.semantics.Role.Button) { onSelectClick() }
            .padding(horizontal = Spacing.sm, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.weight(1f)
        )
        
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(Radii.xs))
                .background(color)
                .border(1.dp, Color.Gray.copy(alpha = 0.5f), RoundedCornerShape(Radii.xs))
        )
    }
}

@Composable
fun ElementEditorCard(
    title: String,
    element: ElementStyle,
    onElementChange: (ElementStyle) -> Unit,
    step: Float,
    onStepChange: (Float) -> Unit,
    cardWidth: Float? = null,
    cardHeight: Float? = null,
    withText: Boolean = false,
    textLabel: String = "النص",
    showUsernameToggle: Boolean = false,
    isUsernameEnabled: Boolean = true,
    onUsernameToggle: ((Boolean) -> Unit)? = null,
    onColorRequest: () -> Unit = {}
) {
    DesignCard(title = title) {
        SwitchRow(
            checked = element.show,
            onCheckedChange = { checked ->
                onElementChange(element.copy(show = checked))
            },
            label = "إظهار العنصر على الكرت"
        )
        
        if (element.show) {
            Spacer(modifier = Modifier.height(6.dp))
            // أزرار التموضع السريع (9 أوضاع)
            if (cardWidth != null && cardHeight != null) {
                QuickPositionButtons(
                    cardWidth = cardWidth,
                    cardHeight = cardHeight,
                    onPositionSelected = { x, y ->
                        onElementChange(element.copy(x = x, y = y))
                    }
                )
            }
            
            Spacer(modifier = Modifier.height(6.dp))
            // لوحة التحريك
            MovePad(
                step = step,
                onStepChange = onStepChange,
                onMove = { dx, dy ->
                    val newX = maxOf(0f, element.x + dx)
                    val newY = maxOf(0f, element.y + dy)
                    onElementChange(
                        element.copy(
                            x = String.format(Locale.US, "%.1f", newX).toFloat(),
                            y = String.format(Locale.US, "%.1f", newY).toFloat()
                        )
                    )
                }
            )
            
            Spacer(modifier = Modifier.height(6.dp))
            // إعدادات الحجم واللون والموضع
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                NumField(
                    label = "أفقي س من اليسار (مم)",
                    value = element.x,
                    onValueChange = { x -> onElementChange(element.copy(x = x)) },
                    step = 0.5f, min = 0f, max = 200f, decimals = 1,
                    modifier = Modifier.weight(1f)
                )
                
                NumField(
                    label = "رأسي ص (مم)",
                    value = element.y,
                    onValueChange = { y -> onElementChange(element.copy(y = y)) },
                    step = 0.5f, min = 0f, max = 200f, decimals = 1,
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                NumField(
                    label = "حجم الخط",
                    value = element.fontSize,
                    onValueChange = { size -> onElementChange(element.copy(fontSize = size)) },
                    step = 0.5f, min = 4f, max = 48f, decimals = 1,
                    modifier = Modifier.weight(1f)
                )
                
                ColorField(
                    label = "لون الخط",
                    value = element.color,
                    onSelectClick = onColorRequest,
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                SwitchRow(
                    checked = element.bold,
                    onCheckedChange = { bold -> onElementChange(element.copy(bold = bold)) },
                    label = "عريض",
                    modifier = Modifier.weight(1f)
                )
                
                SwitchRow(
                    checked = element.italic,
                    onCheckedChange = { italic -> onElementChange(element.copy(italic = italic)) },
                    label = "مائل",
                    modifier = Modifier.weight(1f)
                )
            }
            
            if (withText) {
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = element.text,
                    onValueChange = { text -> onElementChange(element.copy(text = text)) },
                    label = { Text(textLabel) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Radii.sm)
                )
            }
            
            if (showUsernameToggle && onUsernameToggle != null) {
                Spacer(modifier = Modifier.height(6.dp))
                SwitchRow(
                    checked = isUsernameEnabled,
                    onCheckedChange = onUsernameToggle,
                    label = "إظهار اسم المستخدم على الكرت"
                )
            }
        }
    }
}

@Composable
fun QuickPositionButtons(
    cardWidth: Float,
    cardHeight: Float,
    onPositionSelected: (x: Float, y: Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Text(
            text = "أوضاع التموضع الجاهزة (9 اتجاهات)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(Spacing.xs))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            QuickPosButton("↗ أعلى يمين") { onPositionSelected(maxOf(0f, cardWidth - 25f), 2f) }
            QuickPosButton("↑ أعلى وسط") { onPositionSelected(maxOf(0f, (cardWidth - 25) / 2f), 2f) }
            QuickPosButton("↖ أعلى يسار") { onPositionSelected(2f, 2f) }
        }
        
        Spacer(modifier = Modifier.height(Spacing.xs))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            QuickPosButton("→ وسط يمين") { onPositionSelected(maxOf(0f, cardWidth - 25f), maxOf(0f, (cardHeight - 6) / 2f)) }
            QuickPosButton("🎯 مركز الكرت", true) { 
                onPositionSelected(maxOf(0f, (cardWidth - 25) / 2f), maxOf(0f, (cardHeight - 6) / 2f)) 
            }
            QuickPosButton("← وسط يسار") { onPositionSelected(2f, maxOf(0f, (cardHeight - 6) / 2f)) }
        }
        
        Spacer(modifier = Modifier.height(Spacing.xs))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            QuickPosButton("↘ أسفل يمين") { onPositionSelected(maxOf(0f, cardWidth - 25f), maxOf(0f, cardHeight - 6f)) }
            QuickPosButton("↓ أسفل وسط") { onPositionSelected(maxOf(0f, (cardWidth - 25) / 2f), maxOf(0f, cardHeight - 6f)) }
            QuickPosButton("↙ أسفل يسار") { onPositionSelected(2f, maxOf(0f, cardHeight - 6f)) }
        }
    }
}

@Composable
fun QuickPosButton(
    label: String,
    isPrimary: Boolean = false,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.height(34.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 2.dp),
        colors = if (isPrimary) {
            ButtonDefaults.buttonColors(
                containerColor = netCraftColors().primarySolid,
                contentColor = Color.White
            )
        } else {
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        },
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(label, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun MovePad(
    step: Float,
    onStepChange: (Float) -> Unit,
    onMove: (dx: Float, dy: Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Text(
            text = "تحريك الموضع بالأزرار التوجيهية",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(Spacing.xs))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NumField(
                label = "خطوة التحريك (مم)",
                value = step,
                onValueChange = onStepChange,
                step = 0.5f, min = 0.1f, max = 10f, decimals = 1,
                modifier = Modifier.weight(1f)
            )
            
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                IconButton(
                    onClick = { onMove(step, 0f) },
                    modifier = Modifier.size(48.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                ) {
                    Text("→", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(
                    onClick = { onMove(-step, 0f) },
                    modifier = Modifier.size(48.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                ) {
                    Text("←", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(
                    onClick = { onMove(0f, -step) },
                    modifier = Modifier.size(48.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                ) {
                    Text("↑", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(
                    onClick = { onMove(0f, step) },
                    modifier = Modifier.size(48.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                ) {
                    Text("↓", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ============================================================
// 🎴 CardPreview - معاينة الكرت الثابتة في الأسفل
// ============================================================

private const val PREVIEW_CARD_NUMBER = "1234567890"

/**
 * WYSIWYG card preview: the bitmap comes from
 * [CardPrintAndExportHelper.renderDesignPreviewBitmap] — the exact print
 * renderer (real barcode of the sample data, printed background/logo
 * placement) — instead of a separate Compose drawing that could drift
 * from what actually prints. The drag gesture to move the card number is
 * kept on the same Box.
 */
@Composable
fun CardPreview(
    design: Design,
    width: Float = 280f,
    onUsernamePositionChange: ((Float, Float) -> Unit)? = null
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val (cardWidthMm, cardHeightMm) = cardSize(design)
    val dpPerMm = width / maxOf(10f, cardWidthMm)
    val scale = with(density) { width.dp.toPx() / maxOf(10f, cardWidthMm) }
    val previewHeightDp = cardHeightMm * dpPerMm
    val latestUsername by rememberUpdatedState(design.username)
    val latestPositionChange by rememberUpdatedState(onUsernamePositionChange)
    val previewBitmap = remember(design, width) {
        runCatching {
            CardPrintAndExportHelper.renderDesignPreviewBitmap(
                context = context,
                design = design,
                widthPx = (width * 2f).toInt().coerceIn(360, 960)
            )
        }.getOrNull()
    }

    Box(
        modifier = Modifier
            .size(
                width = width.dp,
                height = previewHeightDp.dp
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                shape = RoundedCornerShape(Radii.xs)
            )
            .clip(RoundedCornerShape(Radii.xs))
            .background(Color.White)
            .pointerInput(dpPerMm) {
                if (latestPositionChange == null) return@pointerInput
                var startPointer = Offset.Zero
                var startMm = Offset.Zero
                detectDragGestures(
                    onDragStart = { offset ->
                        startPointer = offset
                        startMm = Offset(latestUsername.x, latestUsername.y)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val x = (startMm.x + (change.position.x - startPointer.x) / scale)
                            .coerceIn(0f, cardWidthMm)
                        val y = (startMm.y + (change.position.y - startPointer.y) / scale)
                            .coerceIn(0f, cardHeightMm)
                        latestPositionChange?.invoke(
                            (x * 10f).roundToInt() / 10f,
                            (y * 10f).roundToInt() / 10f
                        )
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        if (previewBitmap != null) {
            Image(
                bitmap = previewBitmap.asImageBitmap(),
                contentDescription = "معاينة الكرت كما سيُطبع",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
        } else {
            Text(
                text = "تعذر رسم معاينة الكرت",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

// ============================================================
// 🎨 حوار اختيار الألوان وحوار الخلفيات المدمجة
// ============================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorPickerDialog(
    title: String,
    initialColor: String,
    onDismiss: () -> Unit,
    onColorSelected: (String) -> Unit
) {
    val presetColors = listOf(
        "#000000", "#FFFFFF", "#0C5A60", "#0284C7", "#16A34A",
        "#DC2626", "#D97706", "#7C3AED", "#475569", "#B45309"
    )
    var customHex by remember { mutableStateOf(initialColor) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("اختر لوناً من القائمة أو اكتب الرمز:", style = MaterialTheme.typography.bodySmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    presetColors.forEach { hex ->
                        val col = try { Color((hex).toColorInt()) } catch (_: Exception) { Color.Black }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(col)
                                .border(
                                    width = if (customHex.equals(hex, ignoreCase = true)) 3.dp else 1.dp,
                                    color = if (customHex.equals(hex, ignoreCase = true)) Color.Blue else Color.Gray,
                                    shape = CircleShape
                                )
                                .clickable(role = androidx.compose.ui.semantics.Role.Button) { customHex = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (customHex.equals(hex, ignoreCase = true)) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = if (hex == "#FFFFFF") Color.Black else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
                
                OutlinedTextField(
                    value = customHex,
                    onValueChange = { raw ->
                        val filtered = raw.filter { it == '#' || it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }
                        if (filtered.length <= 9) customHex = filtered
                    },
                    isError = customHex.isNotEmpty() && !Regex("^#?[0-9A-Fa-f]{6}([0-9A-Fa-f]{2})?$").matches(customHex),
                    supportingText = { Text("مثال: #4338CA") },
                    label = { Text("رمز اللون Hex") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Radii.sm)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onColorSelected(customHex) },
                enabled = Regex("^#?[0-9A-Fa-f]{6}([0-9A-Fa-f]{2})?$").matches(customHex),
                colors = ButtonDefaults.buttonColors(containerColor = netCraftColors().primarySolid, contentColor = Color.White)
            ) {
                Text("تأكيد")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
fun BuiltInBackgroundsDialog(
    downloading: Boolean = false,
    progress: Float? = null,
    error: String? = null,
    onDismiss: () -> Unit,
    onSelect: (url: String, name: String) -> Unit
) {
    // These are NOT bundled assets: thumbnails and full images are fetched
    // from Unsplash (a third party) over the internet. Nothing is loaded
    // until the user explicitly consents after the warning below.
    var consented by remember { mutableStateOf(false) }
    val backgrounds = listOf(
        "https://images.unsplash.com/photo-1579546929518-9e396f3cc809?w=600" to "تدرج ناعم أزرق ووردي",
        "https://images.unsplash.com/photo-1557683316-973673baf926?w=600" to "تدرج كحلي راقي",
        "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?w=600" to "شبكة تكنولوجية داكنة",
        "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=600" to "فن تجريدي حديث"
    )

    AlertDialog(
        onDismissRequest = { if (!downloading) onDismiss() },
        title = { Text("خلفيات عن بُعد (Unsplash)", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!consented) {
                    Text(
                        "تنبيه: هذه الخلفيات ليست مدمجة في التطبيق. عند المتابعة سيتصل التطبيق بخادم Unsplash (طرف ثالث) عبر الإنترنت لعرض الصور المصغّرة وتنزيل الخلفية التي تختارها، وسيظهر عنوان IP الخاص بك لذلك الخادم. تُحفظ الصورة المختارة بعد التنزيل داخل التطبيق فقط.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = { consented = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(Radii.sm),
                        colors = ButtonDefaults.buttonColors(containerColor = netCraftColors().primarySolid, contentColor = Color.White)
                    ) {
                        Text("أفهم، اعرض الخلفيات عن بُعد")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.height(280.dp),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        items(backgrounds) { (url, name) ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !downloading, role = androidx.compose.ui.semantics.Role.Button) { onSelect(url, name) },
                                shape = RoundedCornerShape(Radii.sm)
                            ) {
                                Row(
                                    modifier = Modifier.padding(Spacing.sm),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AsyncImage(
                                        model = safeDesignImageModel(url),
                                        contentDescription = name,
                                        modifier = Modifier
                                            .size(60.dp, 40.dp)
                                            .clip(RoundedCornerShape(Radii.xs)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Text(name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                    if (downloading) {
                        if (progress != null) {
                            LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth())
                            Text("جارٍ تنزيل الخلفية… ${(progress * 100).toInt()}٪", style = MaterialTheme.typography.bodySmall)
                        } else {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Text("جارٍ تنزيل الخلفية…", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, enabled = !downloading) {
                Text("إغلاق")
            }
        }
    )
}

// ============================================================
// 📄 دالة توليد وفتح PDF عبر عارض أندرويد الأصلي
// ============================================================

private const val PREVIEW_PASSWORD = "DEMO-PASS"
private const val PREVIEW_SERIAL = "SAMPLE-001"

/**
 * Pre-PDF warnings from the SAME layout the printer uses:
 * [CardPrintAndExportHelper.layoutWarningMessages] over
 * `layoutFor(designToTemplateConfig(design))`, plus approximate
 * element-out-of-card bounds. No separate renderer/geometry to drift.
 */
internal fun inspectDesignForPdf(design: Design): List<String> {
    val config = CardPrintAndExportHelper.designToTemplateConfig(design)
    val warnings = CardPrintAndExportHelper
        .layoutWarningMessages(CardPrintAndExportHelper.layoutFor(config))
        .toMutableList()
    val (cw, ch) = cardSize(design)
    fun bounds(name: String, x: Float, y: Float, w: Float, h: Float) {
        if (x < 0f || y < 0f || x + w > cw || y + h > ch)
            warnings += "$name يتجاوز حدود البطاقة (موضع/حجم تقريبي)."
    }
    fun text(name: String, e: ElementStyle, value: String, enabled: Boolean = e.show) {
        if (!enabled || value.isBlank()) return
        // Approximate glyph width at 0.55em; height is one font size in mm.
        bounds(name, e.x, e.y, max(1f, value.length * e.fontSize * 0.55f / 2.83465f), max(1f, e.fontSize / 2.83465f))
    }
    text("العنوان", design.title, design.title.text)
    text("اسم المستخدم التوضيحي", design.username, PREVIEW_CARD_NUMBER, design.showUsername && design.username.show)
    text("كلمة المرور التوضيحية", design.password, PREVIEW_PASSWORD)
    text("السعر", design.price, design.price.text)
    text("الرقم التسلسلي التوضيحي", design.serial, PREVIEW_SERIAL)
    text("الدفعة", design.payment, design.payment.text)
    text("نقطة البيع", design.pos, design.pos.text)
    text("اسم الباقة", design.profile, design.profile.text)
    text("ملاحظة الصفحة", design.pageNote, design.pageNote.text)
    text("رقم الصفحة", design.pageNumber, design.pageNumber.text.replace("{page}", "999"))
    if (design.barcodeOn) bounds("الباركود", design.barcodeX, design.barcodeY, design.barcodeWidth, design.barcodeHeight)
    if (design.logoOn) bounds("الشعار", design.logoX, design.logoY, design.logoWidth, design.logoHeight)
    if (design.logoOn && design.logoUrl.isNullOrBlank())
        warnings += "الشعار مفعّل لكن لا يوجد ملف قابل للتحميل؛ سيظهر مكانه إطار فارغ في الطباعة."
    return warnings.distinct()
}

/**
 * PDF preview through the print pipeline itself: the design is converted
 * with [CardPrintAndExportHelper.designToTemplateConfig], filled with
 * non-sensitive sample cards (one per grid cell), and opened with
 * [CardPrintAndExportHelper.openPdfPreviewWithBuiltInViewer] — the same
 * layout/renderer as real batch printing, including its layout warnings.
 */
fun generateAndPreviewPdf(context: Context, design: Design) {
    val config = CardPrintAndExportHelper.designToTemplateConfig(design)
    val sampleCount = (config.columns.coerceAtLeast(1) * config.rows.coerceAtLeast(1))
        .coerceAtLeast(1)
    val profileName = design.profile.text.ifBlank { "الباقة" }
    val samples = (1..sampleCount).map { index ->
        UserManagerUser(
            username = (1_000_000_000L + index).toString(),
            password = PREVIEW_PASSWORD,
            profile = profileName,
            serialNumber = "SAMPLE-%03d".format(index)
        )
    }
    val sampleBatch = GeneratedBatchRecord(
        batchId = "",
        date = "",
        profileName = profileName,
        count = sampleCount,
        pricePerCard = design.price.text.filter { it.isDigit() }.toIntOrNull() ?: 0,
        prefix = "",
        cards = samples
    )
    CardPrintAndExportHelper.openPdfPreviewWithBuiltInViewer(
        context = context,
        config = config,
        users = samples,
        batch = sampleBatch
    )
}
