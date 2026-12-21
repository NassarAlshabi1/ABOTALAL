package com.example.ui.screens.designs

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

private data class PendingDesignSave(
    val design: Design,
    val successMessage: String,
    val previousBgUrlToDelete: String?
)

private data class PendingDesignDelete(
    val designId: String,
    val bgUrl: String?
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
    val designs by viewModel.designs.collectAsState()
    val selectedDesign by viewModel.selectedDesign.collectAsState()
    val draftDesign by viewModel.draftDesign.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isMutating by viewModel.isMutating.collectAsState()
    val designFeedback by viewModel.feedback.collectAsState()
    
    val activeDesign = draftDesign ?: selectedDesign
    
    var showColorPickerFor by remember { mutableStateOf<String?>(null) } // "border", "title", "username", etc.
    var currentColorValue by remember { mutableStateOf("#000000") }
    var onColorSelectedCallback by remember { mutableStateOf<(String) -> Unit>({}) }
    
    var showBuiltInBgDialog by remember { mutableStateOf(false) }
    var showDeleteDesignConfirm by remember { mutableStateOf(false) }
    var showDeleteBackgroundConfirm by remember { mutableStateOf(false) }
    var designPendingPdf by remember { mutableStateOf<Design?>(null) }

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

    fun requestSave(design: Design, successMessage: String, previousBgUrlToDelete: String? = null) {
        if (pendingSave != null || isMutating) return
        pendingSave = PendingDesignSave(design, successMessage, previousBgUrlToDelete)
        viewModel.saveDesign(design)
    }

    LaunchedEffect(designFeedback) {
        when (val feedback = designFeedback) {
            null -> Unit
            is DesignOperationFeedback.Saved -> {
                val pending = pendingSave
                if (pending != null && pending.design.id == feedback.designId) {
                    pendingSave = null
                    CardPrintAndExportHelper.saveDesignAsTemplate(context, pending.design)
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
                    deleteStoredBackgroundIfOwned(context, pending.bgUrl)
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
                val storedImage = withContext(Dispatchers.IO) {
                    copyBackgroundToAppStorage(context, picked, design.id)
                }
                if (storedImage != null) {
                    val updatedDesign = design.copy(
                        bgOn = true,
                        bgUrl = storedImage,
                        bgType = BackgroundType.CUSTOM
                    )
                    // Old background file is deleted only after the save is
                    // confirmed (see the feedback collector), never before.
                    requestSave(
                        updatedDesign,
                        "تم حفظ الخلفية مع التصميم والباقة المختارة",
                        previousBgUrlToDelete = design.bgUrl
                    )
                    AppFeedback.info("نُسخت الخلفية؛ جارٍ حفظ التصميم…")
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
        uri?.let {
            activeDesign?.let { d ->
                viewModel.updateDraft(d.copy(logoOn = true, logoUrl = it.toString()))
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("تصاميم الكروت", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0C5A60),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = {
                        activeDesign?.let { d ->
                            designPendingPdf = d
                        }
                    }) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "معاينة PDF وطباعة")
                    }
                    IconButton(onClick = { viewModel.createNewDesign() }, enabled = !isLoading && !isMutating && pendingSave == null && pendingDelete == null) {
                        Icon(Icons.Default.Add, contentDescription = "تصميم جديد")
                    }
                }
            )
        }
    ) { paddingValues ->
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
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    if (isLoading) "جارٍ تحميل التصاميم…"
                                    else "لا توجد تصاميم محفوظة بعد.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (!isLoading) {
                                    Button(
                                        onClick = { viewModel.createNewDesign() },
                                        enabled = !isMutating,
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF0C5A60)
                                        )
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("إنشاء تصميم جديد")
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                designs.forEach { design ->
                                    val isSel = (selectedDesign?.id == design.id)
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { viewModel.selectDesign(design.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSel) Color(0xFF0C5A60) else MaterialTheme.colorScheme.surfaceVariant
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
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                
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
                            label = { Text("اسم القالب") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
                
                // --- 3. ربط الباقة ---
                item {
                    DesignCard(title = "ربط الباقة مع القالب") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { remoteBgError = null; showBuiltInBgDialog = true },
                                    enabled = !isBackgroundBusy && !remoteBgDownloading && pendingSave == null,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0C5A60))
                                ) {
                                    Text("خلفيات عن بُعد (Unsplash)")
                                }
                                
                                OutlinedButton(
                                    onClick = {
                                        val design = activeDesign
                                        if (design.userManagerPackageId.isNullOrBlank() && design.hotspotPackageId.isNullOrBlank()) {
                                            AppFeedback.info("اختر باقة User Manager أو Hotspot قبل إضافة الخلفية", long = true)
                                        } else {
                                            bgImagePicker.launch("image/*")
                                        }
                                    },
                                    enabled = !isBackgroundBusy && !remoteBgDownloading && pendingSave == null,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(if (isBackgroundBusy) "جارٍ النسخ…" else "رفع صورة")
                                }
                            }
                            
                            // عرض الخلفية الحالية
                            if (activeDesign?.bgUrl != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(activeDesign.bgUrl)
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
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                viewModel.updateDraft(design.copy(username = newElement))
                            },
                            step = design.moveStep,
                            onStepChange = { newStep ->
                                viewModel.updateDraft(design.copy(moveStep = newStep))
                            },
                            cardWidth = cardSize(design).first,
                            cardHeight = cardSize(design).second,
                            showUsernameToggle = true,
                            isUsernameEnabled = design.showUsername,
                            onUsernameToggle = { enabled ->
                                viewModel.updateDraft(design.copy(showUsername = enabled))
                            },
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
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { logoImagePicker.launch("image/*") },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0C5A60))
                                    ) {
                                        Text("اختيار صورة الشعار")
                                    }
                                    
                                    if (design.logoUrl != null) {
                                        Button(
                                            onClick = {
                                                viewModel.updateDraft(design.copy(logoUrl = null, logoOn = false))
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(10.dp),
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
                                            .data(design.logoUrl)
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
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    activeDesign?.let {
                                        requestSave(it, "تم حفظ التصميم بنجاح ✅")
                                    }
                                },
                                enabled = !isMutating && pendingSave == null && !isBackgroundBusy && !remoteBgDownloading,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0C5A60))
                            ) {
                                Icon(Icons.Default.Save, contentDescription = "حفظ")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (pendingSave != null || isMutating) "جارٍ الحفظ…" else "حفظ التصميم")
                            }
                            
                            Button(
                                onClick = {
                                    if (selectedDesign != null) { deleteError = null; showDeleteDesignConfirm = true }
                                },
                                enabled = !isMutating && pendingDelete == null && selectedDesign != null,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "حذف")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("حذف")
                            }
                        }

                        Button(
                            onClick = {
                                activeDesign?.let { d ->
                                    designPendingPdf = d
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("معاينة وتصدير PDF (أندرويد)")
                        }
                    }
                }
            }
            
            // ============================================================
            // ✅ الجزء السفلي: معاينة الكرت (ثابتة - غير قابلة للتمرير)
            // ============================================================
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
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
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "معاينة الكرت الفورية",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0C5A60)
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
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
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
                        text = "اسحب داخل المعاينة لتحريك رقم الكرت",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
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
                            val storedImage = withContext(Dispatchers.IO) {
                                copyBackgroundToAppStorage(context, url.toUri(), design.id) { read, total ->
                                    remoteBgProgress = if (total > 0) read.toFloat() / total.toFloat() else null
                                }
                            }
                            if (storedImage != null) {
                                val updatedDesign = design.copy(
                                    bgOn = true,
                                    bgType = BackgroundType.BUILT_IN,
                                    bgUrl = storedImage
                                )
                                showBuiltInBgDialog = false
                                requestSave(
                                    updatedDesign,
                                    "تم تنزيل الخلفية وحفظها مع التصميم",
                                    previousBgUrlToDelete = design.bgUrl
                                )
                                AppFeedback.info("اكتمل تنزيل الخلفية؛ جارٍ حفظ التصميم…")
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
                            requestSave(
                                design.copy(bgUrl = null, bgOn = false),
                                "تم حذف الخلفية وحفظ التصميم",
                                previousBgUrlToDelete = design.bgUrl
                            )
                            AppFeedback.info("جارٍ حذف الخلفية وحفظ التصميم…")
                        }
                    },
                    enabled = !isMutating && pendingSave == null,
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
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "هل تريد حذف التصميم \"${selectedDesign?.name.orEmpty()}\" نهائياً؟ لا يمكن التراجع عن هذه العملية.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (pendingDelete != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                        pendingDelete = PendingDesignDelete(design.id, design.bgUrl)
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

private const val MAX_BACKGROUND_BYTES = 5L * 1024L * 1024L
private const val MAX_BACKGROUND_DIMENSION = 4096

/**
 * Copies a background image into app-private storage with hard limits:
 * remote sources must be HTTPS from the built-in Unsplash host only, with
 * connect/read timeouts, a 5 MiB size cap enforced while streaming, and
 * image type/dimension validation (bounds decode only, no full bitmap).
 * Local picks get the same size/type/dimension checks. Throws with an
 * Arabic, user-facing message on any rejection; the partial file is
 * always removed on failure.
 */
private fun copyBackgroundToAppStorage(
    context: Context,
    source: Uri,
    designId: String,
    onProgress: (readBytes: Long, totalBytes: Long) -> Unit = { _, _ -> }
): String? {
    val directory = File(context.filesDir, "card_backgrounds").apply { mkdirs() }
    val target = File(directory, "${designId}_${System.currentTimeMillis()}.img")
    return try {
        var totalBytes = -1L
        val inputStream: InputStream? = when (source.scheme?.lowercase(Locale.ROOT)) {
            "https" -> {
                val url = URL(source.toString())
                require(url.host.equals("images.unsplash.com", ignoreCase = true)) {
                    "مصدر الخلفية عن بُعد غير مسموح"
                }
                val connection = url.openConnection() as HttpURLConnection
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
    }
}

private fun deleteStoredBackgroundIfOwned(context: Context, url: String?) {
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
            shape = RoundedCornerShape(10.dp)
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
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0C5A60),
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
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .clickable { onCheckedChange(!checked) }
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
                modifier = Modifier.size(28.dp)
            ) {
                Text("-", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            
            OutlinedTextField(
                value = String.format(Locale.US, "%.${decimals}f", value),
                onValueChange = { newValue ->
                    val parsed = newValue.toFloatOrNull()
                    if (parsed != null) onValueChange(clamp(parsed))
                },
                modifier = Modifier.weight(1f),
                textStyle = MaterialTheme.typography.bodySmall.copy(
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                ),
                singleLine = true,
                shape = RoundedCornerShape(8.dp)
            )
            
            IconButton(
                onClick = { onValueChange(clamp(value + step)) },
                modifier = Modifier.size(28.dp)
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
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .clickable { onSelectClick() }
            .padding(horizontal = 8.dp, vertical = 6.dp),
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
                .clip(RoundedCornerShape(6.dp))
                .background(color)
                .border(1.dp, Color.Gray.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                    shape = RoundedCornerShape(10.dp)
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
        
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            QuickPosButton("↗ أعلى يمين") { onPositionSelected(maxOf(0f, cardWidth - 25f), 2f) }
            QuickPosButton("↑ أعلى وسط") { onPositionSelected(maxOf(0f, (cardWidth - 25) / 2f), 2f) }
            QuickPosButton("↖ أعلى يسار") { onPositionSelected(2f, 2f) }
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            QuickPosButton("→ وسط يمين") { onPositionSelected(maxOf(0f, cardWidth - 25f), maxOf(0f, (cardHeight - 6) / 2f)) }
            QuickPosButton("🎯 مركز الكرت", true) { 
                onPositionSelected(maxOf(0f, (cardWidth - 25) / 2f), maxOf(0f, (cardHeight - 6) / 2f)) 
            }
            QuickPosButton("← وسط يسار") { onPositionSelected(2f, maxOf(0f, (cardHeight - 6) / 2f)) }
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                containerColor = Color(0xFF0C5A60),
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
        Text(label, fontSize = 11.sp, maxLines = 1)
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
        
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NumField(
                label = "خطوة التحريك (مم)",
                value = step,
                onValueChange = onStepChange,
                step = 0.5f, min = 0.1f, max = 10f, decimals = 1,
                modifier = Modifier.weight(1f)
            )
            
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = { onMove(-step, 0f) },
                    modifier = Modifier.size(32.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                ) {
                    Text("→", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(
                    onClick = { onMove(step, 0f) },
                    modifier = Modifier.size(32.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                ) {
                    Text("←", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(
                    onClick = { onMove(0f, -step) },
                    modifier = Modifier.size(32.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                ) {
                    Text("↑", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(
                    onClick = { onMove(0f, step) },
                    modifier = Modifier.size(32.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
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
                shape = RoundedCornerShape(6.dp)
            )
            .clip(RoundedCornerShape(6.dp))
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                .clickable { customHex = hex },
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
                    onValueChange = { customHex = it },
                    label = { Text("رمز اللون Hex") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onColorSelected(customHex) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0C5A60))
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
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0C5A60))
                    ) {
                        Text("أفهم، اعرض الخلفيات عن بُعد")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.height(280.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(backgrounds) { (url, name) ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !downloading) { onSelect(url, name) },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AsyncImage(
                                        model = url,
                                        contentDescription = name,
                                        modifier = Modifier
                                            .size(60.dp, 40.dp)
                                            .clip(RoundedCornerShape(6.dp)),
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
private fun inspectDesignForPdf(design: Design): List<String> {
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
