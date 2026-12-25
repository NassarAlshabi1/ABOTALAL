package com.example.ui.screens.designs

import com.example.core.common.AppDispatchers
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.theme.Radii
import com.example.ui.theme.netCraftColors
import com.example.ui.theme.Spacing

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.FilterChip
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private data class PendingDesignSave(
    val design: Design,
    val successMessage: String,
    val previousBgUrlToDelete: String?,
    /** Saved name before this save; a rename must retarget profile
     *  template links and delete the old-name template orphan. */
    val previousName: String? = null,
)

private data class PendingDesignDelete(
    val designId: String,
    /** Saved design name: key of its print template in
     *  card_templates_prefs, removed only after DB delete confirms. */
    val designName: String,
    /** Stored image files (background + logo, saved and draft) to remove
     *  only after the delete is confirmed. */
    val imageUrls: List<String?>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesignsScreen(
    context: Context = LocalContext.current,
    viewModel: DesignsViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = DesignsViewModel.Factory(context)
    ),
    availableUmPackages: List<String> = emptyList(),
    availableHotspotProfiles: List<String> = emptyList(),
    onBack: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    val designs by viewModel.designs.collectAsStateWithLifecycle()
    val selectedDesign by viewModel.selectedDesign.collectAsStateWithLifecycle()
    val draftDesign by viewModel.draftDesign.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()
    val designFeedback by viewModel.feedback.collectAsStateWithLifecycle()
    
    val activeDesign = draftDesign ?: selectedDesign
    
    var showColorPickerFor by remember { mutableStateOf<String?>(null) } // "border", "title", "username", etc.
    var currentColorValue by remember { mutableStateOf("#000000") }
    var onColorSelectedCallback by remember { mutableStateOf<(String) -> Unit>({}) }
    
    var showBuiltInBgDialog by remember { mutableStateOf(false) }
    var showDeleteDesignConfirm by remember { mutableStateOf(false) }
    var showDeleteBackgroundConfirm by remember { mutableStateOf(false) }
    var designPendingPdf by remember { mutableStateOf<Design?>(null) }
    // Unsaved draft must never be discarded silently by switching,
    // creating, or leaving.
    val draftDirty = draftDesign != null && draftDesign != selectedDesign
    var pendingDiscard by remember { mutableStateOf<(() -> Unit)?>(null) }
    fun guardDiscard(action: () -> Unit) {
        if (draftDirty) pendingDiscard = action else action()
    }

    // Honest completion: success/failure come from DesignsViewModel.feedback,
    // emitted only after the DAO call actually completes — never announced
    // optimistically at click time. Pending records only carry the side
    // effects that must wait for that confirmation (template persistence,
    // old-background cleanup).
    var pendingSave by remember { mutableStateOf<PendingDesignSave?>(null) }
    var pendingDelete by remember { mutableStateOf<PendingDesignDelete?>(null) }
    var deleteError by remember { mutableStateOf<String?>(null) }
    var isBackgroundBusy by remember { mutableStateOf(false) }
    var remoteBgDownloading by remember { mutableStateOf(false) }
    var remoteBgProgress by remember { mutableStateOf<Float?>(null) }
    var remoteBgError by remember { mutableStateOf<String?>(null) }

    fun requestSave(design: Design, successMessage: String, previousBgUrlToDelete: String? = null): Boolean {
        if (pendingSave != null || isMutating) return false
        if (design.name.isBlank()) {
            AppFeedback.error("أدخل اسماً للتصميم قبل الحفظ")
            return false
        }
        if (designs.any { it.id != design.id && it.name.trim().equals(design.name.trim(), ignoreCase = true) }) {
            AppFeedback.error("يوجد تصميم آخر بنفس الاسم؛ غيّر الاسم قبل الحفظ")
            return false
        }
        pendingSave = PendingDesignSave(
            design, successMessage, previousBgUrlToDelete,
            previousName = designs.firstOrNull { it.id == design.id }?.name,
        )
        viewModel.saveDesign(design)
        return true
    }

    /**
     * Background-only save: writes just the background columns of the
     * SAVED row, never the whole draft snapshot — unsaved (or discarded)
     * draft edits must not ride along with a background choice. The
     * pending record carries the saved row with new background fields
     * so the print template is rebuilt from actual saved state.
     */
    fun requestBackgroundSave(
        designId: String,
        bgOn: Boolean,
        bgUrl: String?,
        bgType: BackgroundType,
        successMessage: String,
        previousBgUrlToDelete: String? = null
    ): Boolean {
        if (pendingSave != null || isMutating) return false
        val saved = designs.firstOrNull { it.id == designId }
            ?: selectedDesign?.takeIf { it.id == designId }
            ?: return false
        pendingSave = PendingDesignSave(
            saved.copy(bgOn = bgOn, bgUrl = bgUrl, bgType = bgType),
            successMessage,
            previousBgUrlToDelete
        )
        viewModel.saveBackground(designId, bgOn, bgUrl, bgType)
        return true
    }

    LaunchedEffect(designFeedback) {
        when (val feedback = designFeedback) {
            null -> Unit
            is DesignOperationFeedback.Saved -> {
                val pending = pendingSave
                if (pending != null && pending.design.id == feedback.designId) {
                    pendingSave = null
                    CardPrintAndExportHelper.saveDesignAsTemplate(context, pending.design)
                    val previousName = pending.previousName
                    if (previousName != null && previousName != pending.design.name) {
                        // Rename: links follow the design, old template dies.
                        CardPrintAndExportHelper.retargetTemplateLinks(
                            context, previousName, pending.design.name
                        )
                        CardPrintAndExportHelper.deleteTemplate(context, previousName)
                    }
                    pending.previousBgUrlToDelete
                        ?.takeIf { it != pending.design.bgUrl }
                        ?.let { deleteStoredBackgroundIfOwned(context, it) }
                    AppFeedback.success(pending.successMessage)
                }
                viewModel.clearFeedback()
            }
            is DesignOperationFeedback.Created -> {
                AppFeedback.success("تم إنشاء تصميم جديد")
                viewModel.clearFeedback()
            }
            is DesignOperationFeedback.Deleted -> {
                val pending = pendingDelete
                if (pending != null && pending.designId == feedback.designId) {
                    pendingDelete = null
                    pending.imageUrls.distinct().forEach { deleteStoredBackgroundIfOwned(context, it) }
                    // The design's named print template must die with it:
                    // left behind, the deleted design stayed in template
                    // pickers and kept printing for its linked profile.
                    CardPrintAndExportHelper.deleteTemplate(context, pending.designName)
                    showDeleteDesignConfirm = false
                    deleteError = null
                    AppFeedback.success("تم حذف التصميم")
                }
                viewModel.clearFeedback()
            }
            is DesignOperationFeedback.Failed -> {
                when {
                    feedback.operation == "save" && pendingSave != null -> {
                        // Draft is kept by the ViewModel for retry.
                        pendingSave = null
                        AppFeedback.error(feedback.message)
                    }
                    feedback.operation == "delete" && pendingDelete != null -> {
                        pendingDelete = null
                        deleteError = feedback.message
                    }
                    else -> AppFeedback.error(feedback.message)
                }
                viewModel.clearFeedback()
            }
        }
    }

    // Launchers for image picking
    val bgImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        val picked = uri ?: return@rememberLauncherForActivityResult
        val design = activeDesign ?: return@rememberLauncherForActivityResult
        if (isBackgroundBusy || pendingSave != null) return@rememberLauncherForActivityResult
        isBackgroundBusy = true
        coroutineScope.launch {
            try {
                val storedImage = withContext(AppDispatchers.io) {
                    copyBackgroundToAppStorage(context, picked, design.id)
                }
                if (storedImage != null && selectedDesign?.id != design.id) {
                    // Switched/deleted while copying: never write onto a
                    // design the operator already left (or resurrect it).
                    deleteStoredBackgroundIfOwned(context, storedImage)
                    AppFeedback.error("تغيّر التصميم أثناء نسخ الخلفية؛ لم تُطبق")
                } else if (storedImage != null) {
                    // Old background file is deleted only after the save is
                    // confirmed (see the feedback collector), never before.
                    if (requestBackgroundSave(
                            design.id,
                            bgOn = true,
                            bgUrl = storedImage,
                            bgType = BackgroundType.CUSTOM,
                            successMessage = "تم حفظ الخلفية مع التصميم",
                            previousBgUrlToDelete = design.bgUrl
                        )
                    ) {
                        AppFeedback.info("نُسخت الخلفية؛ جارٍ حفظ التصميم…")
                    } else {
                        // Refused (busy/deleted meanwhile): do not claim a
                        // save is running, and do not orphan the copy.
                        deleteStoredBackgroundIfOwned(context, storedImage)
                        AppFeedback.error("لم تُحفظ الخلفية؛ توجد عملية جارية أو تغيّر التصميم")
                    }
                } else {
                    AppFeedback.error("تعذر قراءة صورة الخلفية")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppFeedback.error("فشل حفظ الخلفية: ${e.localizedMessage ?: "خطأ غير معروف"}")
            } finally {
                isBackgroundBusy = false
            }
        }
    }

    val logoImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        val picked = uri ?: return@rememberLauncherForActivityResult
        val design = activeDesign ?: return@rememberLauncherForActivityResult
        // Copy into app storage like the background: a raw content://
        // grant dies with the picker session, leaving logoOn=true with
        // a silently missing logo in preview and print.
        coroutineScope.launch {
            try {
                val storedImage = withContext(AppDispatchers.io) {
                    copyBackgroundToAppStorage(context, picked, design.id + "_logo")
                }
                if (storedImage != null) {
                    val current = (draftDesign ?: selectedDesign)
                        ?.takeIf { it.id == design.id }
                    if (current != null) {
                        // Current draft, not the pre-copy snapshot: edits
                        // made while copying must not be overwritten.
                        viewModel.updateDraft(current.copy(logoOn = true, logoUrl = storedImage))
                        AppFeedback.info("نُسخ الشعار إلى تخزين التطبيق؛ احفظ التصميم لتثبيته")
                    } else {
                        // Switched/deleted while copying: never resurrect
                        // that design as the draft of another.
                        deleteStoredBackgroundIfOwned(context, storedImage)
                        AppFeedback.error("تغيّر التصميم أثناء نسخ الشعار؛ لم يُطبق")
                    }
                } else {
                    AppFeedback.error("تعذر قراءة صورة الشعار")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppFeedback.error("فشل حفظ الشعار: ${e.localizedMessage ?: "خطأ غير معروف"}")
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("تصاميم الكروت", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { guardDiscard(onBack) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = netCraftColors().primarySolid,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(
                        onClick = {
                            activeDesign?.let { d ->
                                designPendingPdf = d
                            }
                        },
                        enabled = activeDesign != null,
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "معاينة PDF وطباعة")
                    }
                    IconButton(onClick = { guardDiscard { viewModel.createNewDesign() } }, enabled = !isLoading && !isMutating && pendingSave == null && pendingDelete == null && !isBackgroundBusy && !remoteBgDownloading) {
                        Icon(Icons.Default.Add, contentDescription = "تصميم جديد")
                    }
                }
            )
        }
    ) { paddingValues ->
        pendingDiscard?.let { action ->
            AlertDialog(
                onDismissRequest = { pendingDiscard = null },
                title = { Text("تعديلات غير محفوظة", fontWeight = FontWeight.Bold) },
                text = { Text("لديك تعديلات على «${activeDesign?.name ?: ""}» لم تُحفظ بعد. المتابعة سترميها نهائياً. احفظ أولاً إن أردت الاحتفاظ بها.") },
                confirmButton = {
                    Button(
                        onClick = { pendingDiscard = null; action() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = netCraftColors().errorSolid,
                            contentColor = Color.White
                        )
                    ) { Text("رمي التعديلات والمتابعة") }
                },
                dismissButton = {
                    TextButton(onClick = { pendingDiscard = null }) { Text("البقاء والتحرير") }
                }
            )
        }
        designPendingPdf?.let { design ->
            val warnings = remember(design) { inspectDesignForPdf(design) }
            AlertDialog(
                onDismissRequest = { designPendingPdf = null },
                title = { Text("فحص معاينة PDF", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(if (warnings.isEmpty()) "تخطيط البطاقة يقع ضمن حدود الصفحة والبطاقة." else "تحذيرات قبل إنشاء PDF:")
                        warnings.take(8).forEach { Text("• $it", color = MaterialTheme.colorScheme.error) }
                        if (warnings.size > 8) Text("و${warnings.size - 8} تحذيرات أخرى.", color = MaterialTheme.colorScheme.error)
                        Text("ستُستخدم قيم توضيحية غير حساسة؛ العناصر غير المدعومة موضحة في التحذيرات.")
                    }
                },
                confirmButton = { TextButton(onClick = { designPendingPdf = null; generateAndPreviewPdf(context, design) }) { Text("متابعة إلى PDF") } },
                dismissButton = { TextButton(onClick = { designPendingPdf = null }) { Text("إلغاء") } }
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // ============================================================
            // ✅ الجزء العلوي: الإعدادات (قابل للتمرير)
            // ============================================================
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // --- 1. اختيار التصميم ---
                item {
                    DesignCard(title = "اختيار التصميم المحفوظ") {
                        if (designs.isEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                            ) {
                                Text(
                                    if (isLoading) "جارٍ تحميل التصاميم…"
                                    else "لا توجد تصاميم محفوظة بعد.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (!isLoading) {
                                    Button(
                                        onClick = { guardDiscard { viewModel.createNewDesign() } },
                                        enabled = !isMutating,
                                        shape = RoundedCornerShape(Radii.sm),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = netCraftColors().primarySolid,
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null)
                                        Spacer(modifier = Modifier.width(Spacing.xs))
                                        Text("إنشاء تصميم جديد")
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                            ) {
                                designs.forEach { design ->
                                    val isSel = (selectedDesign?.id == design.id)
                                    Card(
                                        modifier = Modifier
                                            .widthIn(min = 120.dp, max = 180.dp)
                                            .clickable(role = androidx.compose.ui.semantics.Role.Button) { if (!isSel) guardDiscard { viewModel.selectDesign(design.id) } },
                                        shape = RoundedCornerShape(Radii.sm),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSel) netCraftColors().primarySolid else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    ) {
                                        Text(
                                            text = design.name,
                                            modifier = Modifier.padding(10.dp),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                                textAlign = TextAlign.Center
                                            ),
                                            maxLines = 1, overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                
                // Editor sections 2-11 render only when a design actually
                // exists. Ungated, they showed live-looking controls bound
                // to invented defaults during loading and in the empty
                // state, with handlers that silently did nothing. The
                // selection card above already carries the honest
                // loading/empty state and the create action.
                if (activeDesign != null) {
                // --- 2. اسم القالب ---
                item {
                    DesignCard(title = "اسم القالب") {
                        OutlinedTextField(
                            value = activeDesign?.name ?: "",
                            onValueChange = { newName ->
                                activeDesign?.let {
                                    viewModel.updateDraft(it.copy(name = newName))
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(if (draftDirty) "اسم القالب — تعديلات غير محفوظة" else "اسم القالب") },
                            enabled = activeDesign != null,
                            singleLine = true,
                            shape = RoundedCornerShape(Radii.sm)
                        )
                    }
                }
                
                // --- 3. ربط الباقة ---
                item {
                    DesignCard(title = "ربط الباقة مع القالب") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            // User Manager Package Dropdown
                            PackageDropdown(
                                label = "باقة User Manager",
                                selectedValue = activeDesign?.userManagerPackageId ?: "",
                                options = availableUmPackages,
                                onSelect = { sel ->
                                    activeDesign?.let {
                                        viewModel.updateDraft(it.copy(userManagerPackageId = sel.ifEmpty { null }))
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            
                            // Hotspot Profile Dropdown
                            PackageDropdown(
                                label = "باقة Hotspot",
                                selectedValue = activeDesign?.hotspotPackageId ?: "",
                                options = availableHotspotProfiles,
                                onSelect = { sel ->
                                    activeDesign?.let {
                                        viewModel.updateDraft(it.copy(hotspotPackageId = sel.ifEmpty { null }))
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                
                // --- 4. إعدادات الصفحة ---
                item {
                    DesignCard(title = "بيانات الصفحة (A4)") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            NumField(
                                label = "الأعمدة",
                                value = (activeDesign?.columns ?: 3).toFloat(),
                                onValueChange = { value ->
                                    activeDesign?.let {
                                        viewModel.updateDraft(it.copy(columns = value.toInt()))
                                    }
                                },
                                step = 1f, min = 1f, max = 12f, decimals = 0,
                                modifier = Modifier.weight(1f)
                            )
                            
                            NumField(
                                label = "الصفوف",
                                value = (activeDesign?.rows ?: 17).toFloat(),
                                onValueChange = { value ->
                                    activeDesign?.let {
                                        viewModel.updateDraft(it.copy(rows = value.toInt()))
                                    }
                                },
                                step = 1f, min = 1f, max = 40f, decimals = 0,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        SwitchRow(
                            checked = activeDesign?.autoFit ?: true,
                            onCheckedChange = { checked ->
                                activeDesign?.let {
                                    viewModel.updateDraft(it.copy(autoFit = checked))
                                }
                            },
                            label = "ملاءمة تلقائية لمقاس A4 (الحساب التلقائي)"
                        )
                        
                        if (activeDesign?.autoFit == false) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                            ) {
                                NumField(
                                    label = "عرض الكرت (مم)",
                                    value = activeDesign?.cardWidth ?: 65f,
                                    onValueChange = { value ->
                                        activeDesign?.let {
                                            viewModel.updateDraft(it.copy(cardWidth = value))
                                        }
                                    },
                                    step = 0.5f, min = 10f, max = 210f, decimals = 1,
                                    modifier = Modifier.weight(1f)
                                )
                                
                                NumField(
                                    label = "طول الكرت (مم)",
                                    value = activeDesign?.cardHeight ?: 15f,
                                    onValueChange = { value ->
                                        activeDesign?.let {
                                            viewModel.updateDraft(it.copy(cardHeight = value))
                                        }
                                    },
                                    step = 0.5f, min = 6f, max = 297f, decimals = 1,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
                
                // --- 5. هامش بين الكروت ---
                item {
                    DesignCard(title = "هوامش الصفحة والتباعد بين الكروت") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            NumField(
                                label = "أفقي (مم)",
                                value = activeDesign?.marginH ?: 0f,
                                onValueChange = { value ->
                                    activeDesign?.let {
                                        viewModel.updateDraft(it.copy(marginH = value))
                                    }
                                },
                                step = 0.5f, min = 0f, max = 50f, decimals = 1,
                                modifier = Modifier.weight(1f)
                            )
                            
                            NumField(
                                label = "رأسي (مم)",
                                value = activeDesign?.marginV ?: 0f,
                                onValueChange = { value ->
                                    activeDesign?.let {
                                        viewModel.updateDraft(it.copy(marginV = value))
                                    }
                                },
                                step = 0.5f, min = 0f, max = 50f, decimals = 1,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        NumField(
                            label = "هامش الصفحة الخارجي (مم)",
                            value = activeDesign?.pageMargin ?: 5f,
                            onValueChange = { value ->
                                activeDesign?.let {
                                    viewModel.updateDraft(it.copy(pageMargin = value))
                                }
                            },
                            step = 0.5f, min = 0f, max = 30f, decimals = 1,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                
                // --- 6. خلفية الكرت ---
                item {
                    DesignCard(title = "خلفية الكرت") {
                        SwitchRow(
                            checked = activeDesign?.bgOn ?: false,
                            onCheckedChange = { checked ->
                                activeDesign?.let {
                                    viewModel.updateDraft(it.copy(bgOn = checked))
                                }
                            },
                            label = "تفعيل خلفية الكرت"
                        )
                        
                        if (activeDesign?.bgOn == true) {
                            Spacer(modifier = Modifier.height(Spacing.sm))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                            ) {
                                Button(
                                    onClick = { remoteBgError = null; showBuiltInBgDialog = true },
                                    enabled = !isBackgroundBusy && !remoteBgDownloading && pendingSave == null,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(Radii.sm),
                                    colors = ButtonDefaults.buttonColors(containerColor = netCraftColors().primarySolid, contentColor = Color.White)
                                ) {
                                    Text("خلفيات عن بُعد (Unsplash)")
                                }
                                
                                OutlinedButton(
                                    onClick = { bgImagePicker.launch("image/*") },
                                    enabled = !isBackgroundBusy && !remoteBgDownloading && pendingSave == null,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(Radii.sm)
                                ) {
                                    Text(if (isBackgroundBusy) "جارٍ النسخ…" else "رفع صورة")
                                }
                            }
                            
                            // عرض الخلفية الحالية
                            if (activeDesign?.bgUrl != null) {
                                Spacer(modifier = Modifier.height(Spacing.sm))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                ) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(safeDesignImageModel(activeDesign.bgUrl))
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = "خلفية الكرت",
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(70.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    IconButton(
                                        onClick = { showDeleteBackgroundConfirm = true },
                                        enabled = !isBackgroundBusy && pendingSave == null
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "حذف الخلفية", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
                
                // --- 7. إطار الكرت ---
                item {
                    DesignCard(title = "إطار الكرت (Border)") {
                        SwitchRow(
                            checked = activeDesign?.borderOn ?: false,
                            onCheckedChange = { checked ->
                                activeDesign?.let {
                                    viewModel.updateDraft(it.copy(borderOn = checked))
                                }
                            },
                            label = "تفعيل الإطار الخارجي"
                        )
                        
                        if (activeDesign?.borderOn == true) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                            ) {
                                NumField(
                                    label = "حجم الإطار (مم)",
                                    value = activeDesign?.borderSize ?: 0.35f,
                                    onValueChange = { value ->
                                        activeDesign?.let {
                                            viewModel.updateDraft(it.copy(borderSize = value))
                                        }
                                    },
                                    step = 0.05f, min = 0.05f, max = 5f, decimals = 2,
                                    modifier = Modifier.weight(1f)
                                )
                                
                                ColorField(
                                    label = "لون الإطار",
                                    value = activeDesign?.borderColor ?: "#000000",
                                    onSelectClick = {
                                        currentColorValue = activeDesign?.borderColor ?: "#000000"
                                        showColorPickerFor = "إطار الكرت"
                                        onColorSelectedCallback = { col ->
                                            activeDesign?.let { viewModel.updateDraft(it.copy(borderColor = col)) }
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
                
                // --- 8. عناصر الكرت (اسم المستخدم، كلمة المرور، العنوان، السعر، إلخ) ---
                activeDesign?.let { design ->
                    // اسم المستخدم
                    item {
                        ElementEditorCard(
                            title = "اسم المستخدم (Username)",
                            element = design.username,
                            onElementChange = { newElement ->
                                // One switch only: element visibility and the
                                // print flag are the same fact, kept in sync
                                // so neither can silently veto the other.
                                viewModel.updateDraft(
                                    design.copy(
                                        username = newElement,
                                        showUsername = newElement.show,
                                    )
                                )
                            },
                            step = design.moveStep,
                            onStepChange = { newStep ->
                                viewModel.updateDraft(design.copy(moveStep = newStep))
                            },
                            cardWidth = cardSize(design).first,
                            cardHeight = cardSize(design).second,
                            onColorRequest = {
                                currentColorValue = design.username.color
                                showColorPickerFor = "لون اسم المستخدم"
                                onColorSelectedCallback = { c ->
                                    viewModel.updateDraft(design.copy(username = design.username.copy(color = c)))
                                }
                            }
                        )
                    }
                    
                    // كلمة المرور
                    item {
                        ElementEditorCard(
                            title = "كلمة المرور (Password)",
                            element = design.password,
                            onElementChange = { newElement ->
                                viewModel.updateDraft(design.copy(password = newElement))
                            },
                            step = design.moveStep,
                            onStepChange = { newStep ->
                                viewModel.updateDraft(design.copy(moveStep = newStep))
                            },
                            cardWidth = cardSize(design).first,
                            cardHeight = cardSize(design).second,
                            onColorRequest = {
                                currentColorValue = design.password.color
                                showColorPickerFor = "لون كلمة المرور"
                                onColorSelectedCallback = { c ->
                                    viewModel.updateDraft(design.copy(password = design.password.copy(color = c)))
                                }
                            }
                        )
                    }
                    
                    // العنوان
                    item {
                        ElementEditorCard(
                            title = "نص العنوان (Title / Header)",
                            element = design.title,
                            onElementChange = { newElement ->
                                viewModel.updateDraft(design.copy(title = newElement))
                            },
                            step = design.moveStep,
                            onStepChange = { newStep ->
                                viewModel.updateDraft(design.copy(moveStep = newStep))
                            },
                            cardWidth = cardSize(design).first,
                            cardHeight = cardSize(design).second,
                            withText = true,
                            textLabel = "نص العنوان",
                            onColorRequest = {
                                currentColorValue = design.title.color
                                showColorPickerFor = "لون نص العنوان"
                                onColorSelectedCallback = { c ->
                                    viewModel.updateDraft(design.copy(title = design.title.copy(color = c)))
                                }
                            }
                        )
                    }
                    
                    // السعر
                    item {
                        ElementEditorCard(
                            title = "سعر الباقة (Price)",
                            element = design.price,
                            onElementChange = { newElement ->
                                viewModel.updateDraft(design.copy(price = newElement))
                            },
                            step = design.moveStep,
                            onStepChange = { newStep ->
                                viewModel.updateDraft(design.copy(moveStep = newStep))
                            },
                            cardWidth = cardSize(design).first,
                            cardHeight = cardSize(design).second,
                            onColorRequest = {
                                currentColorValue = design.price.color
                                showColorPickerFor = "لون السعر"
                                onColorSelectedCallback = { c ->
                                    viewModel.updateDraft(design.copy(price = design.price.copy(color = c)))
                                }
                            }
                        )
                    }
                    
                    // الرقم التسلسلي
                    item {
                        ElementEditorCard(
                            title = "الرقم التسلسلي (Serial)",
                            element = design.serial,
                            onElementChange = { newElement ->
                                viewModel.updateDraft(design.copy(serial = newElement))
                            },
                            step = design.moveStep,
                            onStepChange = { newStep ->
                                viewModel.updateDraft(design.copy(moveStep = newStep))
                            },
                            cardWidth = cardSize(design).first,
                            cardHeight = cardSize(design).second,
                            onColorRequest = {
                                currentColorValue = design.serial.color
                                showColorPickerFor = "لون الرقم التسلسلي"
                                onColorSelectedCallback = { c ->
                                    viewModel.updateDraft(design.copy(serial = design.serial.copy(color = c)))
                                }
                            }
                        )
                    }
                    
                    // الدفعة
                    item {
                        ElementEditorCard(
                            title = "رقم الدفعة (Batch)",
                            element = design.payment,
                            onElementChange = { newElement ->
                                viewModel.updateDraft(design.copy(payment = newElement))
                            },
                            step = design.moveStep,
                            onStepChange = { newStep ->
                                viewModel.updateDraft(design.copy(moveStep = newStep))
                            },
                            cardWidth = cardSize(design).first,
                            cardHeight = cardSize(design).second,
                            withText = true,
                            textLabel = "نص الدفعة",
                            onColorRequest = {
                                currentColorValue = design.payment.color
                                showColorPickerFor = "لون الدفعة"
                                onColorSelectedCallback = { c ->
                                    viewModel.updateDraft(design.copy(payment = design.payment.copy(color = c)))
                                }
                            }
                        )
                    }
                    
                    // نقطة البيع
                    item {
                        ElementEditorCard(
                            title = "نقطة البيع (POS)",
                            element = design.pos,
                            onElementChange = { newElement ->
                                viewModel.updateDraft(design.copy(pos = newElement))
                            },
                            step = design.moveStep,
                            onStepChange = { newStep ->
                                viewModel.updateDraft(design.copy(moveStep = newStep))
                            },
                            cardWidth = cardSize(design).first,
                            cardHeight = cardSize(design).second,
                            withText = true,
                            textLabel = "نص نقطة البيع",
                            onColorRequest = {
                                currentColorValue = design.pos.color
                                showColorPickerFor = "لون نقطة البيع"
                                onColorSelectedCallback = { c ->
                                    viewModel.updateDraft(design.copy(pos = design.pos.copy(color = c)))
                                }
                            }
                        )
                    }
                    
                    // اسم الباقة
                    item {
                        ElementEditorCard(
                            title = "اسم الباقة (Profile)",
                            element = design.profile,
                            onElementChange = { newElement ->
                                viewModel.updateDraft(design.copy(profile = newElement))
                            },
                            step = design.moveStep,
                            onStepChange = { newStep ->
                                viewModel.updateDraft(design.copy(moveStep = newStep))
                            },
                            cardWidth = cardSize(design).first,
                            cardHeight = cardSize(design).second,
                            withText = true,
                            textLabel = "عنوان قبل اسم الباقة (فارغ = بلا عنوان)",
                            onColorRequest = {
                                currentColorValue = design.profile.color
                                showColorPickerFor = "لون اسم الباقة"
                                onColorSelectedCallback = { c ->
                                    viewModel.updateDraft(design.copy(profile = design.profile.copy(color = c)))
                                }
                            }
                        )
                    }

                    // ملاحظة الصفحة
                    item {
                        ElementEditorCard(
                            title = "ملاحظة على الصفحة",
                            element = design.pageNote,
                            onElementChange = { newElement ->
                                viewModel.updateDraft(design.copy(pageNote = newElement))
                            },
                            step = design.moveStep,
                            onStepChange = { newStep ->
                                viewModel.updateDraft(design.copy(moveStep = newStep))
                            },
                            cardWidth = cardSize(design).first,
                            cardHeight = cardSize(design).second,
                            withText = true,
                            textLabel = "نص الملاحظة",
                            onColorRequest = {
                                currentColorValue = design.pageNote.color
                                showColorPickerFor = "لون ملاحظة الصفحة"
                                onColorSelectedCallback = { c ->
                                    viewModel.updateDraft(design.copy(pageNote = design.pageNote.copy(color = c)))
                                }
                            }
                        )
                    }
                    
                    // ترقيم الصفحة
                    item {
                        ElementEditorCard(
                            title = "ترقيم الصفحة",
                            element = design.pageNumber,
                            onElementChange = { newElement ->
                                viewModel.updateDraft(design.copy(pageNumber = newElement))
                            },
                            step = design.moveStep,
                            onStepChange = { newStep ->
                                viewModel.updateDraft(design.copy(moveStep = newStep))
                            },
                            cardWidth = cardSize(design).first,
                            cardHeight = cardSize(design).second,
                            withText = true,
                            textLabel = "النص — {page}",
                            onColorRequest = {
                                currentColorValue = design.pageNumber.color
                                showColorPickerFor = "لون ترقيم الصفحة"
                                onColorSelectedCallback = { c ->
                                    viewModel.updateDraft(design.copy(pageNumber = design.pageNumber.copy(color = c)))
                                }
                            }
                        )
                    }
                }
                
                // --- 9. الباركود ---
                item {
                    activeDesign?.let { design ->
                        DesignCard(title = "الباركود / رمز الاستجابة السريعة (Barcode)") {
                            SwitchRow(
                                checked = design.barcodeOn,
                                onCheckedChange = { checked ->
                                    viewModel.updateDraft(design.copy(barcodeOn = checked))
                                },
                                label = "تفعيل الباركود على الكرت"
                            )
                            
                            if (design.barcodeOn) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                ) {
                                    FilterChip(
                                        selected = design.barcodeType != "qr",
                                        onClick = {
                                            viewModel.updateDraft(design.copy(barcodeType = "barcode"))
                                        },
                                        label = { Text("باركود Code128 (رمز الكرت)") },
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilterChip(
                                        selected = design.barcodeType == "qr",
                                        onClick = {
                                            viewModel.updateDraft(design.copy(barcodeType = "qr"))
                                        },
                                        label = { Text("QR (الرمز:كلمة المرور)") },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                ) {
                                    NumField(
                                        label = "العرض (مم)",
                                        value = design.barcodeWidth,
                                        onValueChange = { value ->
                                            viewModel.updateDraft(design.copy(barcodeWidth = value))
                                        },
                                        step = 0.5f, min = 5f, max = 80f, decimals = 1,
                                        modifier = Modifier.weight(1f)
                                    )
                                    
                                    NumField(
                                        label = "الارتفاع (مم)",
                                        value = design.barcodeHeight,
                                        onValueChange = { value ->
                                            viewModel.updateDraft(design.copy(barcodeHeight = value))
                                        },
                                        step = 0.5f, min = 3f, max = 50f, decimals = 1,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                ) {
                                    NumField(
                                        label = "الموضع س من اليسار (مم)",
                                        value = design.barcodeX,
                                        onValueChange = { value ->
                                            viewModel.updateDraft(design.copy(barcodeX = value))
                                        },
                                        step = 0.5f, min = 0f, max = 150f, decimals = 1,
                                        modifier = Modifier.weight(1f)
                                    )
                                    
                                    NumField(
                                        label = "الموضع ص (رأسي مم)",
                                        value = design.barcodeY,
                                        onValueChange = { value ->
                                            viewModel.updateDraft(design.copy(barcodeY = value))
                                        },
                                        step = 0.5f, min = 0f, max = 150f, decimals = 1,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
                
                // --- 10. الشعار ---
                item {
                    activeDesign?.let { design ->
                        DesignCard(title = "الشعار (Logo)") {
                            SwitchRow(
                                checked = design.logoOn,
                                onCheckedChange = { checked ->
                                    viewModel.updateDraft(design.copy(logoOn = checked))
                                },
                                label = "تفعيل الشعار على الكرت"
                            )
                            
                            if (design.logoOn) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                ) {
                                    Button(
                                        onClick = { logoImagePicker.launch("image/*") },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(Radii.sm),
                                        colors = ButtonDefaults.buttonColors(containerColor = netCraftColors().primarySolid, contentColor = Color.White)
                                    ) {
                                        Text("اختيار صورة الشعار")
                                    }
                                    
                                    if (design.logoUrl != null) {
                                        Button(
                                            onClick = {
                                                viewModel.updateDraft(design.copy(logoUrl = null, logoOn = false))
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(Radii.sm),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                        ) {
                                            Text("مسح")
                                        }
                                    }
                                }
                                
                                if (design.logoUrl != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(safeDesignImageModel(design.logoUrl))
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = "الشعار",
                                        modifier = Modifier
                                            .size(54.dp)
                                            .align(Alignment.CenterHorizontally)
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                ) {
                                    NumField(
                                        label = "العرض (مم)",
                                        value = design.logoWidth,
                                        onValueChange = { value ->
                                            viewModel.updateDraft(design.copy(logoWidth = value))
                                        },
                                        step = 0.5f, min = 4f, max = 50f, decimals = 1,
                                        modifier = Modifier.weight(1f)
                                    )
                                    
                                    NumField(
                                        label = "الارتفاع (مم)",
                                        value = design.logoHeight,
                                        onValueChange = { value ->
                                            viewModel.updateDraft(design.copy(logoHeight = value))
                                        },
                                        step = 0.5f, min = 4f, max = 50f, decimals = 1,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                ) {
                                    NumField(
                                        label = "الموضع س من اليسار (مم)",
                                        value = design.logoX,
                                        onValueChange = { value ->
                                            viewModel.updateDraft(design.copy(logoX = value))
                                        },
                                        step = 0.5f, min = 0f, max = 150f, decimals = 1,
                                        modifier = Modifier.weight(1f)
                                    )
                                    
                                    NumField(
                                        label = "الموضع ص (رأسي مم)",
                                        value = design.logoY,
                                        onValueChange = { value ->
                                            viewModel.updateDraft(design.copy(logoY = value))
                                        },
                                        step = 0.5f, min = 0f, max = 150f, decimals = 1,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
                
                // --- 11. أزرار التحكم (حفظ، حذف، وتوليد PDF) ---
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = Spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            Button(
                                onClick = {
                                    activeDesign?.let {
                                        requestSave(it, "تم حفظ التصميم بنجاح ✅")
                                    }
                                },
                                enabled = !isMutating && pendingSave == null && !isBackgroundBusy && !remoteBgDownloading,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(Radii.sm),
                                colors = ButtonDefaults.buttonColors(containerColor = netCraftColors().primarySolid, contentColor = Color.White)
                            ) {
                                Icon(Icons.Default.Save, contentDescription = "حفظ")
                                Spacer(modifier = Modifier.width(Spacing.xs))
                                Text(if (pendingSave != null || isMutating) "جارٍ الحفظ…" else "حفظ التصميم")
                            }
                            
                            Button(
                                onClick = {
                                    if (selectedDesign != null) { deleteError = null; showDeleteDesignConfirm = true }
                                },
                                enabled = !isMutating && pendingDelete == null && selectedDesign != null && !isBackgroundBusy && !remoteBgDownloading,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(Radii.sm),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "حذف التصميم المحفوظ")
                                Spacer(modifier = Modifier.width(Spacing.xs))
                                Text(
                                    if (draftDirty) "حذف التصميم ومسودته" else "حذف التصميم",
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Button(
                            onClick = {
                                activeDesign?.let { d ->
                                    designPendingPdf = d
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(Radii.sm),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("معاينة وتصدير PDF (أندرويد)")
                        }
                    }
                }
                } // activeDesign != null (editor sections)
            }

            // ============================================================
            // ✅ الجزء السفلي: معاينة الكرت (ثابتة - غير قابلة للتمرير)
            // ============================================================
            if (activeDesign != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.sm)
                    .height(230.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(Spacing.sm),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "معاينة الكرت (قيم توضيحية)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = netCraftColors().primary
                        )
                        activeDesign?.let { d ->
                            val (wMm, hMm) = cardSize(d)
                            Text(
                                text = "${String.format(Locale.US, "%.1f", wMm)} × ${String.format(Locale.US, "%.1f", hMm)} مم",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(Spacing.xs))
                    
                    activeDesign?.let { design ->
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            val (wMm, hMm) = cardSize(design)
                            val fitWidth = if (wMm <= 0f || hMm <= 0f) {
                                maxWidth.value
                            } else {
                                min(maxWidth.value, maxHeight.value * (wMm / hMm))
                            }
                            CardPreview(
                                design = design,
                                width = fitWidth,
                                onUsernamePositionChange = { x, y ->
                                    viewModel.updateDraft(
                                        design.copy(username = design.username.copy(x = x, y = y))
                                    )
                                }
                            )
                        }
                    }
                    Text(
                        text = if (activeDesign?.username?.show == true) "اسحب داخل المعاينة لتحريك رقم الكرت" else "اسم المستخدم مخفي؛ فعّله من بطاقته أعلاه لتحريكه بالسحب",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            } // activeDesign != null (preview)
        }
    }

    // Color Picker Dialog
    if (showColorPickerFor != null) {
        ColorPickerDialog(
            title = showColorPickerFor ?: "اختر اللون",
            initialColor = currentColorValue,
            onDismiss = { showColorPickerFor = null },
            onColorSelected = { col ->
                onColorSelectedCallback(col)
                showColorPickerFor = null
            }
        )
    }

    // Remote backgrounds dialog: stays open with progress/error while
    // downloading; it only closes after the file is stored locally, and
    // the save itself is then confirmed via pendingSave before any
    // success message.
    if (showBuiltInBgDialog) {
        BuiltInBackgroundsDialog(
            downloading = remoteBgDownloading,
            progress = remoteBgProgress,
            error = remoteBgError,
            onDismiss = {
                if (!remoteBgDownloading) {
                    showBuiltInBgDialog = false
                    remoteBgError = null
                }
            },
            onSelect = { url, _ ->
                val design = activeDesign
                if (design != null && !remoteBgDownloading && pendingSave == null) {
                    remoteBgDownloading = true
                    remoteBgError = null
                    remoteBgProgress = null
                    coroutineScope.launch {
                        try {
                            val storedImage = withContext(AppDispatchers.io) {
                                copyBackgroundToAppStorage(context, url.toUri(), design.id) { read, total ->
                                    remoteBgProgress = if (total > 0) read.toFloat() / total.toFloat() else null
                                }
                            }
                            if (storedImage != null && selectedDesign?.id != design.id) {
                                deleteStoredBackgroundIfOwned(context, storedImage)
                                showBuiltInBgDialog = false
                                AppFeedback.error("تغيّر التصميم أثناء تنزيل الخلفية؛ لم تُطبق")
                            } else if (storedImage != null) {
                                showBuiltInBgDialog = false
                                if (requestBackgroundSave(
                                        design.id,
                                        bgOn = true,
                                        bgUrl = storedImage,
                                        bgType = BackgroundType.BUILT_IN,
                                        successMessage = "تم تنزيل الخلفية وحفظها مع التصميم",
                                        previousBgUrlToDelete = design.bgUrl
                                    )
                                ) {
                                    AppFeedback.info("اكتمل تنزيل الخلفية؛ جارٍ حفظ التصميم…")
                                } else {
                                    deleteStoredBackgroundIfOwned(context, storedImage)
                                    AppFeedback.error("لم تُحفظ الخلفية؛ توجد عملية جارية أو تغيّر التصميم")
                                }
                            } else {
                                remoteBgError = "تعذر تنزيل الخلفية الجاهزة"
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            remoteBgError = "فشل تنزيل الخلفية: ${e.localizedMessage ?: "خطأ غير معروف"}"
                        } finally {
                            remoteBgDownloading = false
                            remoteBgProgress = null
                        }
                    }
                }
            }
        )
    }

    if (showDeleteBackgroundConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteBackgroundConfirm = false },
            title = { Text("حذف الخلفية", fontWeight = FontWeight.Bold) },
            text = { Text("سيُحذف ملف الخلفية الحالية من التطبيق ويُحفظ التصميم بدونها. لا يمكن التراجع.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteBackgroundConfirm = false
                        activeDesign?.let { design ->
                            if (requestBackgroundSave(
                                    design.id,
                                    bgOn = false,
                                    bgUrl = null,
                                    bgType = BackgroundType.NONE,
                                    successMessage = "تم حذف الخلفية وحفظ التصميم",
                                    previousBgUrlToDelete = design.bgUrl
                                )
                            ) {
                                AppFeedback.info("جارٍ حذف الخلفية وحفظ التصميم…")
                            }
                        }
                    },
                    enabled = !isMutating && pendingSave == null && !isBackgroundBusy && !remoteBgDownloading,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("نعم، احذف الخلفية", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteBackgroundConfirm = false }) { Text("إلغاء") }
            }
        )
    }

    if (showDeleteDesignConfirm) {
        AlertDialog(
            onDismissRequest = { if (pendingDelete == null) showDeleteDesignConfirm = false },
            title = {
                Text(
                    text = "حذف التصميم",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Text(
                        text = "هل تريد حذف التصميم \"${selectedDesign?.name.orEmpty()}\" نهائياً؟ لا يمكن التراجع عن هذه العملية.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (pendingDelete != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Text("جارٍ حذف التصميم…", fontSize = 13.sp)
                        }
                    }
                    deleteError?.let {
                        Text(it, fontSize = 13.sp, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val design = selectedDesign ?: return@Button
                        if (pendingDelete != null || isMutating) return@Button
                        deleteError = null
                        pendingDelete = PendingDesignDelete(
                            design.id,
                            design.name,
                            listOf(
                                design.bgUrl,
                                design.logoUrl,
                                draftDesign?.takeIf { it.id == design.id }?.bgUrl,
                                draftDesign?.takeIf { it.id == design.id }?.logoUrl,
                            ),
                        )
                        viewModel.deleteDesign(design.id)
                    },
                    enabled = !isMutating && pendingDelete == null,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(if (pendingDelete != null) "جارٍ الحذف…" else "نعم، احذف", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDesignConfirm = false },
                    enabled = !isMutating && pendingDelete == null
                ) {
                    Text("إلغاء")
                }
            }
        )
    }
}

// ============================================================
// 🧩 المكونات المساعدة (Dropdowns, Cards, Fields, Pad, Preview)
// ============================================================

// internal, not private: copyBackgroundToAppStorage lives in
// DesignsComponents.kt (same package) after the giant-file split, and a
// file-private top-level const is invisible across files.
internal const val MAX_BACKGROUND_BYTES = 5L * 1024L * 1024L
internal const val MAX_BACKGROUND_DIMENSION = 4096

/**
 * Copies a background image into app-private storage with hard limits:
 * remote sources must be HTTPS from the built-in Unsplash host only, with
 * connect/read timeouts, a 5 MiB size cap enforced while streaming, and
 * image type/dimension validation (bounds decode only, no full bitmap).
 * Local picks get the same size/type/dimension checks. Throws with an
 * Arabic, user-facing message on any rejection; the partial file is
 * always removed on failure.
 */
