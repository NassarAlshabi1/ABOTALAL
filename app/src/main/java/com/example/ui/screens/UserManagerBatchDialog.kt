package com.example.ui.screens

import androidx.core.content.edit


import com.example.ui.components.AppFeedback
import java.util.Locale
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.UserManagerProfile
import com.example.data.model.UserManagerUser
import com.example.ui.theme.CairoFontFamily
import com.example.ui.viewmodel.MikroTikViewModel
import com.example.util.CardPrintAndExportHelper
import com.example.viewmodel.DesignsViewModel
import com.example.util.toAsciiDigits
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.pow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserManagerBatchFullDialog(
    viewModel: MikroTikViewModel,
    batchRecords: List<GeneratedBatchRecord>,
    onUpdateBatches: (List<GeneratedBatchRecord>) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val designsViewModel: DesignsViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = DesignsViewModel.Factory(context)
    )
    val savedDesigns by designsViewModel.designs.collectAsStateWithLifecycle()
    val sharedPrefs = remember { context.getSharedPreferences("card_templates_prefs", Context.MODE_PRIVATE) }
    val userManagerProfiles by viewModel.userManagerProfiles.collectAsStateWithLifecycle()
    val userManagerUsers by viewModel.userManagerUsers.collectAsStateWithLifecycle()

    // Top Tabs: 0 -> إنشاء دفعة (Create Batch), 1 -> استيراد دفعة (Import Batch)
    var selectedTopTab by rememberSaveable { mutableIntStateOf(0) }

    // Section 1: خيارات الباقة
    var selectedProfileName by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(userManagerProfiles) {
        val names = userManagerProfiles.map { it.name }
        if (names.isNotEmpty() && selectedProfileName !in names) {
            selectedProfileName = names.first()
        }
    }
    var profileDropdownExpanded by remember { mutableStateOf(false) }
    var showAddProfileDialog by remember { mutableStateOf(false) }
    var newProfileNameInput by remember { mutableStateOf("") }
    var newProfilePriceInput by remember { mutableStateOf("") }

    // POS / نقطة البيع
    var posList by remember {
        mutableStateOf(
            listOf("بدون نقطة بيع")
        )
    }
    var selectedPos by remember { mutableStateOf("بدون نقطة بيع") }
    var posDropdownExpanded by remember { mutableStateOf(false) }
    var showAddPosDialog by remember { mutableStateOf(false) }
    var newPosInput by remember { mutableStateOf("") }
    var showPosOnCard by remember { mutableStateOf(false) }

    // Template Binding
    var linkedTemplateName by remember {
        mutableStateOf(sharedPrefs.getString("${selectedProfileName}_template", "") ?: "")
    }
    var showLinkTemplateDialog by remember { mutableStateOf(false) }

    // Section 2: مواصفات الكروت
    // مطابق لأصنف الكرت في MKCards الأصلية (plan_options_form.py :: _open_password_style_picker):
    // نفس اسم المستخدم / عشوائي / ثابت / كلمة سر فارغة
    val cardTypeOptions = listOf("نفس اسم المستخدم", "عشوائي", "ثابت", "كلمة سر فارغة")
    var selectedCardType by rememberSaveable { mutableStateOf("كلمة سر فارغة") }
    var cardTypeDropdownExpanded by remember { mutableStateOf(false) }

    // كلمة مرور ثابتة — batch_fixed_password (تظهر عند اختيار صنف «ثابت»)
    var fixedPasswordInput by rememberSaveable { mutableStateOf("") }

    val namePatternOptions = listOf("ارقام فقط", "احرف وارقام", "احرف صغيرة فقط", "احرف كبيرة فقط")
    var selectedNamePattern by rememberSaveable { mutableStateOf("ارقام فقط") }
    var namePatternDropdownExpanded by remember { mutableStateOf(false) }
    var nameLengthInput by rememberSaveable { mutableStateOf("9") }

    // Page count is derived from the selected saved design; only cardCountInput is user-editable.
    val linkedDesign = savedDesigns.firstOrNull { it.name == linkedTemplateName }
    // Same clamps the PDF renderer applies, so the displayed page count equals the printed one.
    // Key sanitized exactly like CardPrintAndExportHelper.prefKey() so names with
    // spaces/dots read the same template the renderer writes.
    val templatePrefKey = linkedTemplateName.trim().replace(Regex("[^A-Za-z0-9_-]"), "_")
    val templateCols = (linkedDesign?.columns
        ?: sharedPrefs.getInt("${templatePrefKey}_columns", 3))
        .coerceIn(1, CardPrintAndExportHelper.MAX_COLUMNS)
    val templateRows = (linkedDesign?.rows
        ?: sharedPrefs.getInt("${templatePrefKey}_rows", 17))
        .coerceIn(1, CardPrintAndExportHelper.MAX_ROWS)
    val cardsPerPage = templateCols * templateRows
    var cardCountInput by rememberSaveable { mutableStateOf("1") }
    val pageCountDisplay = cardCountInput.toAsciiDigits().toIntOrNull()
        ?.takeIf { it > 0 }
        ?.let { CardPrintAndExportHelper.pageCountFor(it, templateCols, templateRows).toString() }
        .orEmpty()
    var cardPrefixInput by rememberSaveable { mutableStateOf("") }
    var cardSuffixInput by rememberSaveable { mutableStateOf("") }

    var excludeCharEnabled by rememberSaveable { mutableStateOf(false) }
    var excludedCharInput by rememberSaveable { mutableStateOf("0") }

    // UI Feedback & Dialogs
    var isGenerating by remember { mutableStateOf(false) }
    var isImporting by remember { mutableStateOf(false) }
    var successNotification by remember { mutableStateOf<String?>(null) }
    var previewBatchForPrint by remember { mutableStateOf<GeneratedBatchRecord?>(null) }
    var previewBatchUsers by remember { mutableStateOf<List<UserManagerUser>>(emptyList()) }
    var showInAppPrintPreview by remember { mutableStateOf(false) }
    // Deleting a batch record is permanent (it's the only local record linking
    // these cards/price/profile together for exports and financial tracking) —
    // require confirmation instead of deleting on the first tap.
    var pendingDeleteBatch by remember { mutableStateOf<GeneratedBatchRecord?>(null) }

    // Import Batch State
    var importRawText by remember { mutableStateOf("") }

    // Update template link when profile changes
    LaunchedEffect(selectedProfileName) {
        linkedTemplateName = sharedPrefs.getString("${selectedProfileName}_template", "") ?: ""
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF0F4F8)),
                color = Color(0xFFF0F4F8)
            ) {
                Scaffold(
                    topBar = {
                        // Top Luxury Header with NetCraft TK Branding
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(4.dp),
                            color = Color.White
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Right: Back Button & Badge
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFFE2E8F0),
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { onDismiss() }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                    contentDescription = "الرجوع",
                                                    tint = Color(0xFF0C5A60),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }

                                        Text(
                                            text = "إضافة وتوليد كروت يوزرمانجر",
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = Color(0xFF0C5A60)
                                        )
                                    }

                                    // Left: System Brand Badge
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFE0F2FE)
                                    ) {
                                        Text(
                                            text = "NetCraft",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF0284C7),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                // Top Tabs Bar: [إنشاء دفعة | استيراد دفعة] - Matching Screenshot
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color.White)
                                        .padding(horizontal = 16.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    // Tab 1: إنشاء دفعة
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { selectedTopTab = 0 }
                                            .padding(vertical = 8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.AddCard,
                                                contentDescription = null,
                                                tint = if (selectedTopTab == 0) Color(0xFF0C5A60) else Color(0xFF94A3B8),
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = "إنشاء دفعة",
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = if (selectedTopTab == 0) Color(0xFF0C5A60) else Color(0xFF94A3B8)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(3.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(
                                                    if (selectedTopTab == 0) Color(0xFF0C5A60) else Color.Transparent
                                                )
                                        )
                                    }

                                    // Tab 2: استيراد دفعة
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { selectedTopTab = 1 }
                                            .padding(vertical = 8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.UploadFile,
                                                contentDescription = null,
                                                tint = if (selectedTopTab == 1) Color(0xFF0C5A60) else Color(0xFF94A3B8),
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = "استيراد دفعة",
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = if (selectedTopTab == 1) Color(0xFF0C5A60) else Color(0xFF94A3B8)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(3.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(
                                                    if (selectedTopTab == 1) Color(0xFF0C5A60) else Color.Transparent
                                                )
                                        )
                                    }
                                }
                                HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
                            }
                        }
                    },
                    containerColor = Color(0xFFF8FAFC)
                ) { innerPadding ->
                    if (selectedTopTab == 0) {
                        // --- TAB 1: إنشاء دفعة (Create Batch UI strictly matching Screenshots) ---
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .padding(horizontal = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item {
                                Spacer(modifier = Modifier.height(6.dp))
                            }

                            // Success Notification Banner
                            if (successNotification != null) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFDCFCE7),
                                        border = BorderStroke(1.dp, Color(0xFF86EFAC)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = null,
                                                    tint = Color(0xFF15803D),
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Text(
                                                    text = successNotification!!,
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF166534)
                                                )
                                            }
                                            if (previewBatchForPrint != null && previewBatchUsers.isNotEmpty()) {
                                                TextButton(
                                                    onClick = { showInAppPrintPreview = true },
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                ) {
                                                    Icon(Icons.Filled.Print, contentDescription = null, tint = Color(0xFF166534))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("معاينة وطباعة", fontFamily = CairoFontFamily, color = Color(0xFF166534))
                                                }
                                            }
                                            IconButton(
                                                onClick = { successNotification = null },
                                                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                            ) {
                                                Icon(Icons.Filled.Close, contentDescription = "إغلاق إشعار النجاح", tint = Color(0xFF166534), modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            // 1. خيارات الباقة Container Card (Matching Screenshot 1)
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        // Card Header: خيارات الباقة
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Tune,
                                                    contentDescription = null,
                                                    tint = Color(0xFF0284C7),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = "خيارات الباقة",
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = Color(0xFF0F172A)
                                                )
                                            }
                                        }

                                        HorizontalDivider(color = Color(0xFFF1F5F9))

                                        // باقات اليوزارمنجر (Selector with EQ Icon & '+' button)
                                        Text(
                                            text = "باقات اليوزارمنجر",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = Color(0xFF475569),
                                            fontWeight = FontWeight.Medium
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            // EQ Icon Box
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFFF1F5F9),
                                                modifier = Modifier.size(44.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Equalizer,
                                                        contentDescription = null,
                                                        tint = Color(0xFF0C5A60),
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }

                                            // Dropdown Button
                                            Box(modifier = Modifier.weight(1f)) {
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = Color.White,
                                                    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(46.dp)
                                                        .clickable { profileDropdownExpanded = true }
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .padding(horizontal = 12.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = selectedProfileName,
                                                            fontFamily = CairoFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 13.sp,
                                                            color = Color(0xFF0F172A)
                                                        )
                                                        Icon(
                                                            imageVector = Icons.Filled.UnfoldMore,
                                                            contentDescription = null,
                                                            tint = Color(0xFF64748B)
                                                        )
                                                    }
                                                }

                                                DropdownMenu(
                                                    expanded = profileDropdownExpanded,
                                                    onDismissRequest = { profileDropdownExpanded = false }
                                                ) {
                                                    if (userManagerProfiles.isEmpty()) {
                                                        DropdownMenuItem(
                                                            text = { Text("لا توجد باقات على الراوتر — أنشئ باقة في User Manager", fontFamily = CairoFontFamily, fontSize = 12.sp) },
                                                            enabled = false,
                                                            onClick = {}
                                                        )
                                                    } else {
                                                        userManagerProfiles.forEach { prof ->
                                                            DropdownMenuItem(
                                                                text = { Text(prof.name, fontFamily = CairoFontFamily) },
                                                                onClick = {
                                                                    selectedProfileName = prof.name
                                                                    profileDropdownExpanded = false
                                                                }
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            // Add New Profile '+' Button
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color.White,
                                                border = BorderStroke(1.dp, Color(0xFF0C5A60)),
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clickable { showAddProfileDialog = true }
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Add,
                                                        contentDescription = "إضافة باقة",
                                                        tint = Color(0xFF0C5A60),
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }

                                        // قالب الطباعة Field
                                        Text(
                                            text = "قالب الطباعة",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = Color(0xFF475569),
                                            fontWeight = FontWeight.Medium
                                        )

                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFFF8FAFC),
                                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(46.dp)
                                                .clickable { showLinkTemplateDialog = true }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = linkedTemplateName.ifEmpty { "-" },
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (linkedTemplateName.isNotEmpty()) Color(0xFF0C5A60) else Color(0xFF94A3B8)
                                                )
                                                Text(
                                                    text = "تغيير القالب",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 11.sp,
                                                    color = Color(0xFF0284C7),
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        // نقطة البيع (POS Selector)
                                        Text(
                                            text = "نقطة البيع",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = Color(0xFF475569),
                                            fontWeight = FontWeight.Medium
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            // Store Icon Box
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFFF1F5F9),
                                                modifier = Modifier.size(44.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Storefront,
                                                        contentDescription = null,
                                                        tint = Color(0xFF0C5A60),
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }

                                            // Dropdown Button
                                            Box(modifier = Modifier.weight(1f)) {
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = Color.White,
                                                    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(46.dp)
                                                        .clickable { posDropdownExpanded = true }
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .padding(horizontal = 12.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = selectedPos,
                                                            fontFamily = CairoFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 13.sp,
                                                            color = Color(0xFF0F172A)
                                                        )
                                                        Icon(
                                                            imageVector = Icons.Filled.UnfoldMore,
                                                            contentDescription = null,
                                                            tint = Color(0xFF64748B)
                                                        )
                                                    }
                                                }

                                                DropdownMenu(
                                                    expanded = posDropdownExpanded,
                                                    onDismissRequest = { posDropdownExpanded = false }
                                                ) {
                                                    posList.forEach { pos ->
                                                        DropdownMenuItem(
                                                            text = { Text(pos, fontFamily = CairoFontFamily) },
                                                            onClick = {
                                                                selectedPos = pos
                                                                posDropdownExpanded = false
                                                            }
                                                        )
                                                    }
                                                }
                                            }

                                            // Add New POS '+' Button
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color.White,
                                                border = BorderStroke(1.dp, Color(0xFF0C5A60)),
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clickable { showAddPosDialog = true }
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Add,
                                                        contentDescription = "إضافة نقطة بيع",
                                                        tint = Color(0xFF0C5A60),
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }

                                        // Checkbox: إظهار نقطة البيع على الكرت
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { showPosOnCard = !showPosOnCard }
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Text(
                                                text = "إظهار نقطة البيع على الكرت",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFF334155)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Checkbox(
                                                checked = showPosOnCard,
                                                onCheckedChange = { showPosOnCard = it },
                                                colors = CheckboxDefaults.colors(checkedColor = Color(0xFF0C5A60))
                                            )
                                        }
                                    }
                                }
                            }

                            // 2. مواصفات الكرت والتوليد Container Card (Matching Screenshot 1 & 2)
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        // صنف الكرت (Card Password Type)
                                        Text(
                                            text = "صنف الكرت",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = Color(0xFF475569),
                                            fontWeight = FontWeight.Medium
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            // Password Key Icon Box
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFFF1F5F9),
                                                modifier = Modifier.size(44.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Password,
                                                        contentDescription = null,
                                                        tint = Color(0xFF0C5A60),
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }

                                            // Dropdown Button
                                            Box(modifier = Modifier.weight(1f)) {
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = Color.White,
                                                    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(46.dp)
                                                        .clickable { cardTypeDropdownExpanded = true }
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .padding(horizontal = 12.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = selectedCardType,
                                                            fontFamily = CairoFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 13.sp,
                                                            color = Color(0xFF0F172A)
                                                        )
                                                        Icon(
                                                            imageVector = Icons.Filled.UnfoldMore,
                                                            contentDescription = null,
                                                            tint = Color(0xFF64748B)
                                                        )
                                                    }
                                                }

                                                DropdownMenu(
                                                    expanded = cardTypeDropdownExpanded,
                                                    onDismissRequest = { cardTypeDropdownExpanded = false }
                                                ) {
                                                    cardTypeOptions.forEach { type ->
                                                        DropdownMenuItem(
                                                            text = { Text(type, fontFamily = CairoFontFamily) },
                                                            onClick = {
                                                                selectedCardType = type
                                                                cardTypeDropdownExpanded = false
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // نمط الاسم و عدد (Row with Name Pattern & Username Length)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            // نمط الاسم (Pattern Selector)
                                            Column(modifier = Modifier.weight(0.68f)) {
                                                Text(
                                                    text = "نمط الاسم",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 12.sp,
                                                    color = Color(0xFF475569),
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Box(modifier = Modifier.fillMaxWidth()) {
                                                    Surface(
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = Color.White,
                                                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(46.dp)
                                                            .clickable { namePatternDropdownExpanded = true }
                                                    ) {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxSize()
                                                                .padding(horizontal = 12.dp),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = selectedNamePattern,
                                                                fontFamily = CairoFontFamily,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 13.sp,
                                                                color = Color(0xFF0F172A)
                                                            )
                                                            Icon(
                                                                imageVector = Icons.Filled.ArrowDropDown,
                                                                contentDescription = null,
                                                                tint = Color(0xFF64748B)
                                                            )
                                                        }
                                                    }

                                                    DropdownMenu(
                                                        expanded = namePatternDropdownExpanded,
                                                        onDismissRequest = { namePatternDropdownExpanded = false }
                                                    ) {
                                                        namePatternOptions.forEach { pat ->
                                                            DropdownMenuItem(
                                                                text = { Text(pat, fontFamily = CairoFontFamily) },
                                                                onClick = {
                                                                    selectedNamePattern = pat
                                                                    namePatternDropdownExpanded = false
                                                                }
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            // عدد (Length)
                                            Column(modifier = Modifier.weight(0.32f)) {
                                                Text(
                                                    text = "عدد",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 12.sp,
                                                    color = Color(0xFF475569),
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                OutlinedTextField(
                                                    value = nameLengthInput,
                                                    onValueChange = { nameLengthInput = it },
                                                    singleLine = true,
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(52.dp),
                                                    shape = RoundedCornerShape(10.dp),
                                                    textStyle = LocalTextStyle.current.copy(
                                                        fontFamily = CairoFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        textAlign = TextAlign.Center
                                                    )
                                                )
                                            }
                                        }

                                        // عدد الصفحات (Pages Count)
                                        Text(
                                            text = "عدد الصفحات (محسوب من عدد الكروت)",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = Color(0xFF475569),
                                            fontWeight = FontWeight.Medium
                                        )
                                        OutlinedTextField(
                                            value = pageCountDisplay,
                                            onValueChange = {},
                                            readOnly = true,
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp),
                                            placeholder = { Text("1 صفحة A4 ($cardsPerPage كرت)", fontFamily = CairoFontFamily, fontSize = 12.sp) }
                                        )

                                        // عدد الكروت (Cards Count)
                                        Text(
                                            text = "عدد الكروت",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = Color(0xFF475569),
                                            fontWeight = FontWeight.Medium
                                        )
                                        OutlinedTextField(
                                            value = cardCountInput,
                                            onValueChange = { cardCountInput = it },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp),
                                            placeholder = { Text("مثلاً 51 أو 650", fontFamily = CairoFontFamily, fontSize = 12.sp) }
                                        )

                                        // نهاية الكرت (Suffix)
                                        Text(
                                            text = "نهاية الكرت",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = Color(0xFF475569),
                                            fontWeight = FontWeight.Medium
                                        )
                                        OutlinedTextField(
                                            value = cardSuffixInput,
                                            onValueChange = { cardSuffixInput = it },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp),
                                            placeholder = { Text("نهاية اختيارية (مثلاً 99)", fontFamily = CairoFontFamily, fontSize = 12.sp) }
                                        )

                                        // بداية الكرت (Prefix)
                                        Text(
                                            text = "بداية الكرت",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = Color(0xFF475569),
                                            fontWeight = FontWeight.Medium
                                        )
                                        OutlinedTextField(
                                            value = cardPrefixInput,
                                            onValueChange = { cardPrefixInput = it },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp),
                                            placeholder = { Text("بادئة اختيارية (مثلاً TK أو 77)", fontFamily = CairoFontFamily, fontSize = 12.sp) }
                                        )

                                        // استبعاد حرف/رقم (Exclude Ambiguous Characters)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { excludeCharEnabled = !excludeCharEnabled }
                                                .padding(vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Text(
                                                text = "استبعاد حرف/رقم",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFF334155)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Checkbox(
                                                checked = excludeCharEnabled,
                                                onCheckedChange = { excludeCharEnabled = it },
                                                colors = CheckboxDefaults.colors(checkedColor = Color(0xFF0C5A60))
                                            )
                                        }

                                        if (excludeCharEnabled) {
                                            OutlinedTextField(
                                                value = excludedCharInput,
                                                onValueChange = { excludedCharInput = it },
                                                singleLine = true,
                                                placeholder = { Text("رقم واحد أو حرف واحد (مثال: 0 أو O أو 1)", fontFamily = CairoFontFamily, fontSize = 12.sp) },
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                        }

                                        // كلمة مرور ثابتة — batch_fixed_password
                                        // تظهر عند اختيار صنف الكرت «ثابت» كما في MKCards الأصلية
                                        if (selectedCardType == "ثابت") {
                                            OutlinedTextField(
                                                value = fixedPasswordInput,
                                                onValueChange = { fixedPasswordInput = it },
                                                singleLine = true,
                                                placeholder = { Text("كلمة مرور ثابتة لكل كروت الدفعة", fontFamily = CairoFontFamily, fontSize = 12.sp) },
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // 3. Main Action Button: [ [+] اضافة ] (Matching Screenshots)
                            item {
                                Button(
                                    onClick = {
                                        if (selectedProfileName.isBlank() || userManagerProfiles.none { it.name == selectedProfileName }) {
                                            AppFeedback.info("يرجى اختيار باقة User Manager موجودة أولاً", long = true)
                                            return@Button
                                        }
                                        val count = cardCountInput.toAsciiDigits().toIntOrNull()
                                        if (count == null || count !in 1..5000) {
                                            AppFeedback.info("أدخل عددًا صحيحًا من 1 إلى 5000 كرت", long = true)
                                            return@Button
                                        }
                                        val len = nameLengthInput.toAsciiDigits().toIntOrNull()
                                        if (len == null || len !in 4..30) {
                                            AppFeedback.info("طول اسم المستخدم يجب أن يكون من 4 إلى 30 حرفًا", long = true)
                                            return@Button
                                        }
                                        val cleanPrefix = cardPrefixInput.toAsciiDigits()
                                        val cleanSuffix = cardSuffixInput.toAsciiDigits()
                                        if (cleanPrefix.length + cleanSuffix.length + 3 > len) {
                                            AppFeedback.info("البادئة واللاحقة يجب أن تتركا مساحة لثلاثة أحرف عشوائية على الأقل ضمن الطول المحدد", long = true)
                                            return@Button
                                        }
                                        // مطابق للأصل: err_batch_fixed_password_required
                                        if (selectedCardType == "ثابت" && fixedPasswordInput.isBlank()) {
                                            AppFeedback.info("أدخل كلمة المرور الثابتة، أو اختر كلمة مرور فارغة.", long = true)
                                            return@Button
                                        }
                                        val price = userManagerProfiles.firstOrNull { it.name == selectedProfileName }?.price ?: 0
                                        val excluded = if (excludeCharEnabled) excludedCharInput.toAsciiDigits().toSet() else emptySet()
                                        val allowedChars = cardCodeCharacterPool(selectedNamePattern, excluded)
                                        if (allowedChars.isEmpty()) {
                                            AppFeedback.info("لا توجد أحرف متاحة بعد تطبيق الاستثناءات", long = true)
                                            return@Button
                                        }

                                        val coreLength = (len - cleanPrefix.length - cleanSuffix.length).coerceAtLeast(3)
                                        val possibleCodes = allowedChars.length.toDouble().pow(coreLength)
                                        val usedUsernames = userManagerUsers.mapTo(mutableSetOf()) { it.username }
                                        val alreadyUsedCodes = usedUsernames.count { username ->
                                            username.startsWith(cleanPrefix) && username.endsWith(cleanSuffix) &&
                                                username.length == cleanPrefix.length + coreLength + cleanSuffix.length &&
                                                username.substring(cleanPrefix.length, username.length - cleanSuffix.length.coerceAtMost(username.length))
                                                    .all { it in allowedChars }
                                        }
                                        if (possibleCodes - alreadyUsedCodes < count.toDouble()) {
                                            AppFeedback.info("عدد التركيبات المتاحة لا يكفي لإنشاء $count اسمًا فريدًا. زد طول الاسم أو غيّر نمطه.", long = true)
                                            return@Button
                                        }

                                        isGenerating = true

                                        // Build exactly the requested number of unique usernames.
                                        val uniqueUsernames = usedUsernames
                                        val generatedUsers = ArrayList<UserManagerUser>(count)
                                        var attempts = 0
                                        val maxAttempts = count * 100
                                        while (generatedUsers.size < count && attempts < maxAttempts) {
                                            attempts++
                                            val uname = generateCardCode(
                                                prefix = cleanPrefix,
                                                suffix = cleanSuffix,
                                                length = len,
                                                pattern = selectedNamePattern,
                                                excludedChars = excluded
                                            )
                                            if (!uniqueUsernames.add(uname)) continue
                                            val pwd = when (selectedCardType) {
                                                "كلمة سر فارغة" -> ""
                                                "نفس اسم المستخدم" -> uname
                                                "عشوائي" -> generateRandomAlphaNumeric(6, excluded)
                                                "ثابت" -> fixedPasswordInput.trim()
                                                else -> String.format(Locale.US, "%04d", 1000 + secureRandom.nextInt(9000))
                                            }
                                            generatedUsers.add(
                                                UserManagerUser(
                                                    username = uname,
                                                    password = pwd,
                                                    profile = selectedProfileName,
                                                    active = true,
                                                    uptimeUsed = "0s",
                                                    downloadLimit = "unlimited"
                                                )
                                            )
                                        }
                                        if (generatedUsers.size != count) {
                                            isGenerating = false
                                            AppFeedback.error("تعذر إنشاء $count اسمًا فريدًا؛ زد طول الاسم أو غيّر نمطه.")
                                            return@Button
                                        }

                                        val batchCode = "BATCH-${UUID.randomUUID()}"

                                        // Send to router via ViewModel
                                        viewModel.batchAddUserManagerUsers(
                                            users = generatedUsers,
                                            batchName = batchCode,
                                            onSuccess = { created ->
                                                val newRecord = GeneratedBatchRecord(
                                                    batchId = batchCode,
                                                    date = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date()),
                                                    profileName = selectedProfileName,
                                                    count = created.size,
                                                    pricePerCard = price,
                                                    prefix = cleanPrefix,
                                                    cards = created
                                                )
                                                onUpdateBatches(listOf(newRecord) + batchRecords)
                                                isGenerating = false
                                                successNotification = "تم توليد وإضافة ${created.size} كرت بنجاح في راوتر المايكروتيك!"
                                                previewBatchForPrint = newRecord
                                                previewBatchUsers = created
                                            },
                                            onError = { err, created ->
                                                isGenerating = false
                                                if (created.isNotEmpty()) {
                                                    // Keep the cards the router did accept so they can still be printed.
                                                    val partialRecord = GeneratedBatchRecord(
                                                        batchId = batchCode,
                                                        date = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date()),
                                                        profileName = selectedProfileName,
                                                        count = created.size,
                                                        pricePerCard = price,
                                                        prefix = cleanPrefix,
                                                        cards = created
                                                    )
                                                    onUpdateBatches(listOf(partialRecord) + batchRecords)
                                                }
                                                AppFeedback.error("خطأ في التوليد: $err")
                                            }
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .shadow(elevation = 2.dp, shape = RoundedCornerShape(12.dp)),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0C5A60)),
                                    shape = RoundedCornerShape(12.dp),
                                    enabled = !isGenerating
                                ) {
                                    if (isGenerating) {
                                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("جاري توليد الكروت في الراوتر...", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, color = Color.White)
                                    } else {
                                        Icon(imageVector = Icons.Filled.AddCard, contentDescription = null, tint = Color.White)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("اضافة +", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                                    }
                                }
                            }

                            // 4. قالب الطباعة Status Card (Matching Screenshot 2)
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        // Header
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Visibility,
                                                    contentDescription = null,
                                                    tint = Color(0xFF0284C7),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = "قالب الطباعة",
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = Color(0xFF0F172A)
                                                )
                                            }
                                        }

                                        HorizontalDivider(color = Color(0xFFF1F5F9))

                                        if (linkedTemplateName.isEmpty() || linkedTemplateName == "-") {
                                            // Warning Banner matching screenshot
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.WarningAmber,
                                                    contentDescription = null,
                                                    tint = Color(0xFFD97706),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Text(
                                                    text = "لا يمكنك المتابعة. الباقة \"$selectedProfileName\" غير مرتبطة بقالب طباعة.",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 12.sp,
                                                    color = Color(0xFF64748B),
                                                    lineHeight = 18.sp
                                                )
                                            }

                                            OutlinedButton(
                                                onClick = { showLinkTemplateDialog = true },
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, Color(0xFF0284C7))
                                            ) {
                                                Text("ربط الباقة الآن", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, color = Color(0xFF0284C7))
                                            }
                                        } else {
                                            // Linked Template Active Status
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = Color(0xFFF0FDF4),
                                                border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(20.dp))
                                                        Column {
                                                            Text(
                                                                text = "قالب الطباعة المرتبط: $linkedTemplateName",
                                                                fontFamily = CairoFontFamily,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 12.sp,
                                                                color = Color(0xFF166534)
                                                            )
                                                            Text(
                                                                text = "$templateCols أعمدة × $templateRows صفوف ($cardsPerPage كرت في الورقة)",
                                                                fontFamily = CairoFontFamily,
                                                                fontSize = 11.sp,
                                                                color = Color(0xFF15803D)
                                                            )
                                                        }
                                                    }

                                                    TextButton(onClick = { showLinkTemplateDialog = true }) {
                                                        Text("تغيير", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, color = Color(0xFF0C5A60))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 5. آخر دفعات يوزارمنجر Table Card (Matching Screenshot 2)
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        // Header
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.History,
                                                    contentDescription = null,
                                                    tint = Color(0xFF0284C7),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = "آخر دفعات يوزارمنجر",
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = Color(0xFF0F172A)
                                                )
                                            }

                                            Text(
                                                text = "${batchRecords.size} دفعات",
                                                fontFamily = CairoFontFamily,
                                                fontSize = 11.sp,
                                                color = Color(0xFF64748B)
                                            )
                                        }

                                        // Table Header (Matching Screenshot: الحالة | الباقة | التاريخ | العدد | الدفعة)
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFF0C5A60),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(text = "الدفعة", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(0.2f), textAlign = TextAlign.Center)
                                                Text(text = "العدد", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(0.15f), textAlign = TextAlign.Center)
                                                Text(text = "التاريخ", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(0.28f), textAlign = TextAlign.Center)
                                                Text(text = "الباقة", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(0.22f), textAlign = TextAlign.Center)
                                                Text(text = "الحالة", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(0.15f), textAlign = TextAlign.Center)
                                            }
                                        }

                                        // Table Rows
                                        if (batchRecords.isEmpty()) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(20.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("لا توجد دفعات مسجلة حالياً", fontFamily = CairoFontFamily, color = Color(0xFF94A3B8), fontSize = 12.sp)
                                            }
                                        } else {
                                            batchRecords.forEach { batch ->
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = Color(0xFFF8FAFC),
                                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(modifier = Modifier.padding(8.dp)) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(text = batch.batchId, fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), modifier = Modifier.weight(0.2f), textAlign = TextAlign.Center)
                                                            Text(text = "${batch.count}", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0284C7), modifier = Modifier.weight(0.15f), textAlign = TextAlign.Center)
                                                            Text(text = batch.date.substringBefore(" "), fontFamily = CairoFontFamily, fontSize = 10.sp, color = Color(0xFF64748B), modifier = Modifier.weight(0.28f), textAlign = TextAlign.Center)
                                                            Text(text = batch.profileName, fontFamily = CairoFontFamily, fontSize = 10.sp, color = Color(0xFF334155), modifier = Modifier.weight(0.22f), textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                            Surface(
                                                                shape = RoundedCornerShape(4.dp),
                                                                color = Color(0xFFDCFCE7),
                                                                modifier = Modifier.weight(0.15f)
                                                            ) {
                                                                Text(text = "جاهز", fontFamily = CairoFontFamily, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF166534), textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 2.dp))
                                                            }
                                                        }

                                                        Spacer(modifier = Modifier.height(6.dp))

                                                        // Action Row for each batch
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.End,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            // 1. In-App Print Preview & Direct Print
                                                            TextButton(
                                                                onClick = {
                                                                    // Get users for this batch
                                                                    val usersForBatch = batch.resolveCards(userManagerUsers)
                                                                    if (usersForBatch.isEmpty()) {
                                                                        AppFeedback.info("لا توجد كروت فعلية لهذه الدفعة في بيانات الراوتر", long = true)
                                                                        return@TextButton
                                                                    }
                                                                    val printDesign = savedDesigns.firstOrNull { it.name == linkedTemplateName }
                                                                    if (printDesign == null) {
                                                                        AppFeedback.info("اختر تصميمًا محفوظًا من شاشة تصاميم الكروت أولًا", long = true)
                                                                        return@TextButton
                                                                    }
                                                                    CardPrintAndExportHelper.saveDesignAsTemplate(context, printDesign)
                                                                    val templateCfg = CardPrintAndExportHelper.loadTemplateConfig(context, linkedTemplateName)
                                                                    CardPrintAndExportHelper.printVoucherBatchDirectly(
                                                                        context = context,
                                                                        batch = batch,
                                                                        users = usersForBatch,
                                                                        config = templateCfg.copy(posConfig = templateCfg.posConfig.copy(visible = templateCfg.posConfig.visible && showPosOnCard))
                                                                    )
                                                                },
                                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                            ) {
                                                                Icon(Icons.Filled.Print, contentDescription = null, tint = Color(0xFF0C5A60), modifier = Modifier.size(16.dp))
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Text("معاينة وطباعة", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0C5A60))
                                                            }

                                                            // 2. Export to PDF
                                                            TextButton(
                                                                onClick = {
                                                                    val usersForBatch = batch.resolveCards(userManagerUsers)
                                                                    if (usersForBatch.isEmpty()) {
                                                                        AppFeedback.info("لا توجد كروت فعلية لهذه الدفعة في بيانات الراوتر", long = true)
                                                                        return@TextButton
                                                                    }
                                                                    val printDesign = savedDesigns.firstOrNull { it.name == linkedTemplateName }
                                                                    if (printDesign == null) {
                                                                        AppFeedback.info("اختر تصميمًا محفوظًا من شاشة تصاميم الكروت أولًا", long = true)
                                                                        return@TextButton
                                                                    }
                                                                    CardPrintAndExportHelper.saveDesignAsTemplate(context, printDesign)
                                                                    val templateCfg = CardPrintAndExportHelper.loadTemplateConfig(context, linkedTemplateName)
                                                                    CardPrintAndExportHelper.saveBatchAsPdf(
                                                                        context = context,
                                                                        batch = batch,
                                                                        users = usersForBatch,
                                                                        config = templateCfg.copy(posConfig = templateCfg.posConfig.copy(visible = templateCfg.posConfig.visible && showPosOnCard)),
                                                                        onComplete = {}
                                                                    )
                                                                },
                                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                            ) {
                                                                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Text("تصدير PDF", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
                                                            }

                                                            // 3. Export to Excel
                                                            TextButton(
                                                                onClick = {
                                                                    val usersForBatch = batch.resolveCards(userManagerUsers)
                                                                    if (usersForBatch.isEmpty()) {
                                                                        AppFeedback.info("لا توجد كروت فعلية لهذه الدفعة في بيانات الراوتر", long = true)
                                                                        return@TextButton
                                                                    }
                                                                    CardPrintAndExportHelper.exportBatchToExcel(
                                                                        context = context,
                                                                        batch = batch,
                                                                        users = usersForBatch,
                                                                        posName = selectedPos
                                                                    )
                                                                },
                                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                            ) {
                                                                Icon(Icons.Filled.FileDownload, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(16.dp))
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Text("تصدير CSV", fontFamily = CairoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0284C7))
                                                            }

                                                            // 3. Delete Batch
                                                            IconButton(
                                                                onClick = { pendingDeleteBatch = batch },
                                                                modifier = Modifier.size(28.dp)
                                                            ) {
                                                                Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                Spacer(modifier = Modifier.height(30.dp))
                            }
                        }
                    } else {
                        // --- TAB 2: استيراد دفعة (Import Batch UI) ---
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item {
                                Spacer(modifier = Modifier.height(10.dp))
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = "استيراد كروت من ملف أو نص",
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = Color(0xFF0C5A60)
                                        )
                                        Text(
                                            text = "الصق أسطر الكروت بصيغة: اسم_المستخدم,كلمة_المرور أو اسم_المستخدم فقط:",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = Color(0xFF64748B)
                                        )

                                        OutlinedTextField(
                                            value = importRawText,
                                            onValueChange = { importRawText = it },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(160.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            placeholder = {
                                                Text(
                                                    "TK1001,4829\nTK1002,9182\nTK1003,7712",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        )

                                        Button(
                                            onClick = {
                                                if (selectedProfileName.isBlank()) {
                                                    AppFeedback.info("يرجى اختيار باقة User Manager أولاً", long = true)
                                                    return@Button
                                                }

                                                // RouterOS v6 exports User Manager rows as username,password.
                                                // Accept comma/semicolon/tab separators, tolerate a UTF-8 BOM and
                                                // quoted values, and split only once so passwords may contain spaces.
                                                val importedUsers = importRawText
                                                    .lineSequence()
                                                    .map { it.trim().removePrefix("\uFEFF") }
                                                    .filter { it.isNotBlank() && !it.startsWith("#") }
                                                    .mapNotNull { line ->
                                                        val fields = if (line.any { it == ',' || it == ';' || it == '\t' }) {
                                                            line.split(Regex("[,;\\t]"), limit = 2)
                                                        } else {
                                                            line.split(Regex("\\s+"), limit = 2)
                                                        }
                                                        val username = fields.getOrNull(0)?.trim()?.trim('"', '\'').orEmpty()
                                                        val password = fields.getOrNull(1)?.trim()?.trim('"', '\'')
                                                            ?.takeIf { it.isNotEmpty() } ?: username
                                                        if (username.isBlank() || username.equals("username", ignoreCase = true)) null
                                                        else username to password
                                                    }
                                                    .distinctBy { it.first }
                                                    .toList()

                                                if (importedUsers.isEmpty()) {
                                                    AppFeedback.info("يرجى إدخال بيانات الكروت أولاً")
                                                    return@Button
                                                }

                                                val users = importedUsers.map { (u, p) ->
                                                    UserManagerUser(
                                                        username = u,
                                                        password = p,
                                                        profile = selectedProfileName,
                                                        active = true,
                                                        uptimeUsed = "0s",
                                                        downloadLimit = "unlimited"
                                                    )
                                                }
                                                if (isImporting) return@Button
                                                val batchId = "IMPORT-${UUID.randomUUID()}"

                                                isImporting = true
                                                viewModel.batchAddUserManagerUsers(
                                                    users = users,
                                                    batchName = batchId,
                                                    onSuccess = { created ->
                                                        val record = GeneratedBatchRecord(
                                                            batchId = batchId,
                                                            date = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault()).format(Date()),
                                                            profileName = selectedProfileName,
                                                            count = created.size,
                                                            pricePerCard = userManagerProfiles.firstOrNull { it.name == selectedProfileName }?.price?.toInt() ?: 0,
                                                            prefix = "IMP",
                                                            cards = created
                                                        )
                                                        onUpdateBatches(listOf(record) + batchRecords)
                                                        importRawText = ""
                                                        selectedTopTab = 0
                                                        successNotification = "تم استيراد ${created.size} كرت وإضافتها للراوتر بنجاح!"
                                                        previewBatchForPrint = record
                                                        previewBatchUsers = created
                                                        isImporting = false
                                                    },
                                                    onError = { err, created ->
                                                        isImporting = false
                                                        if (created.isNotEmpty()) {
                                                            onUpdateBatches(listOf(GeneratedBatchRecord(
                                                                batchId = batchId,
                                                                date = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault()).format(Date()),
                                                                profileName = selectedProfileName,
                                                                count = created.size,
                                                                pricePerCard = userManagerProfiles.firstOrNull { it.name == selectedProfileName }?.price?.toInt() ?: 0,
                                                                prefix = "IMP",
                                                                cards = created
                                                            )) + batchRecords)
                                                        }
                                                        AppFeedback.error("خطأ أثناء الاستيراد: $err")
                                                    }
                                                )
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            enabled = !isImporting,
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0C5A60)),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            if (isImporting) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                                            else Icon(Icons.Filled.CloudUpload, contentDescription = null)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(if (isImporting) "جارٍ استيراد الكروت..." else "استيراد وإضافة للراوتر الآن", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DIALOG: Link Template Dialog (ربط الباقة بقالب الطباعة المحفوظ) ---
    if (showLinkTemplateDialog) {
        val availableTemplates = savedDesigns.map { it.name }.filter { it.isNotBlank() }.distinct()

        AlertDialog(
            onDismissRequest = { showLinkTemplateDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Palette, contentDescription = null, tint = Color(0xFF0C5A60))
                    Text("ربط الباقة بقالب الطباعة", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "اختر القالب الذي ترغب بربطه مع الباقة \"$selectedProfileName\":",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )

                    if (availableTemplates.isEmpty()) {
                        Text(
                            text = "لا توجد تصاميم محفوظة. أنشئ قالبًا واحفظه أولًا من شاشة تصاميم الكروت.",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    } else {
                        availableTemplates.forEach { tmpl ->
                            val isSelected = linkedTemplateName == tmpl
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        savedDesigns.firstOrNull { it.name == tmpl }?.let { design ->
                                            CardPrintAndExportHelper.saveDesignAsTemplate(context, design)
                                        }
                                        linkedTemplateName = tmpl
                                        sharedPrefs.edit { putString("${selectedProfileName}_template", tmpl) }
                                        showLinkTemplateDialog = false
                                        AppFeedback.success("تم ربط الباقة $selectedProfileName بقالب التصميم $tmpl")
                                    },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) Color(0xFF0C5A60) else Color(0xFFE2E8F0)
                                ),
                                colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFFF0FDF4) else Color.White)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(text = tmpl, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                                        Text(text = "تصميم محفوظ في شاشة تصاميم الكروت", fontFamily = CairoFontFamily, fontSize = 10.sp, color = Color(0xFF64748B))
                                    }
                                    if (isSelected) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showLinkTemplateDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0C5A60))
                ) {
                    Text("تم", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // --- DIALOG: Add POS Dialog ---
    if (showAddPosDialog) {
        AlertDialog(
            onDismissRequest = { showAddPosDialog = false },
            title = { Text("إضافة نقطة بيع جديدة", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newPosInput,
                    onValueChange = { newPosInput = it },
                    label = { Text("اسم نقطة البيع أو المتجر", fontFamily = CairoFontFamily) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPosInput.isNotBlank()) {
                            posList = posList + newPosInput.trim()
                            selectedPos = newPosInput.trim()
                            newPosInput = ""
                            showAddPosDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0C5A60))
                ) {
                    Text("إضافة", fontFamily = CairoFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddPosDialog = false }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // --- DIALOG: Add Profile Dialog ---
    if (showAddProfileDialog) {
        AlertDialog(
            onDismissRequest = { showAddProfileDialog = false },
            title = { Text("إضافة باقة يوزرمانجر جديدة", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newProfileNameInput,
                        onValueChange = { newProfileNameInput = it },
                        label = { Text("اسم الباقة (مثلاً: باقة 2000 د.ع)", fontFamily = CairoFontFamily) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = newProfilePriceInput,
                        onValueChange = { newProfilePriceInput = it },
                        label = { Text("السعر (د.ع)", fontFamily = CairoFontFamily) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newProfileNameInput.isNotBlank()) {
                            val profName = newProfileNameInput.trim()
                            val price = newProfilePriceInput.toIntOrNull() ?: 0
                            viewModel.addUserManagerProfile(
                                profile = UserManagerProfile(
                                    name = profName,
                                    validity = "30d",
                                    price = price,
                                    sharedUsers = 1
                                ),
                                onSuccess = {
                                    selectedProfileName = profName
                                    newProfileNameInput = ""
                                    showAddProfileDialog = false
                                },
                                onError = { errMsg ->
                                    AppFeedback.error("خطأ: $errMsg")
                                }
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0C5A60))
                ) {
                    Text("حفظ الباقة", fontFamily = CairoFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddProfileDialog = false }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // --- Confirm batch-record deletion (permanent local record, not just a toggle) ---
    pendingDeleteBatch?.let { batch ->
        AlertDialog(
            onDismissRequest = { pendingDeleteBatch = null },
            title = { Text("تأكيد حذف الدفعة", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "سيتم حذف سجل الدفعة '${batch.batchId}' نهائيًا من التطبيق (لا يحذف الكروت من الراوتر). لا يمكن التراجع عن هذا الإجراء. هل تريد المتابعة؟",
                    fontFamily = CairoFontFamily
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateBatches(batchRecords.filter { it.batchId != batch.batchId })
                    AppFeedback.success("تم حذف الدفعة ${batch.batchId}")
                    pendingDeleteBatch = null
                }) {
                    Text("حذف", color = Color(0xFFEF4444), fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteBatch = null }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // --- NATIVE PRINT PREVIEW TRIGGER ---
    if (showInAppPrintPreview && previewBatchForPrint != null) {
        LaunchedEffect(previewBatchForPrint) {
            // Sync the saved design into the print template first so columns/rows match the design.
            savedDesigns.firstOrNull { it.name == linkedTemplateName }?.let {
                CardPrintAndExportHelper.saveDesignAsTemplate(context, it)
            }
            val cfg = CardPrintAndExportHelper.loadTemplateConfig(context, linkedTemplateName)
            CardPrintAndExportHelper.printVoucherBatchDirectly(
                context = context,
                batch = previewBatchForPrint!!,
                users = previewBatchUsers,
                config = cfg
            )
            showInAppPrintPreview = false
        }
    }
}

// -------------------------------------------------------------
// Generator Helpers — card codes use a cryptographically secure
// SecureRandom so voucher credentials cannot be predicted.
// -------------------------------------------------------------
private val secureRandom = java.security.SecureRandom()

private fun cardCodeCharacterPool(pattern: String, excludedChars: Set<Char>): String = when (pattern) {
    "احرف وارقام" -> "23456789ABCDEFGHJKLMNPQRSTUVWXYZ"
    "احرف صغيرة فقط" -> "abcdefghijkmnopqrstuvwxyz"
    "احرف كبيرة فقط" -> "ABCDEFGHJKLMNPQRSTUVWXYZ"
    else -> "0123456789"
}.filter { it !in excludedChars }

private fun generateCardCode(
    prefix: String,
    suffix: String,
    length: Int,
    pattern: String,
    excludedChars: Set<Char>
): String {
    val cleanPrefix = prefix.toAsciiDigits()
    val cleanSuffix = suffix.toAsciiDigits()
    val allowedLength = (length - cleanPrefix.length - cleanSuffix.length).coerceAtLeast(3)
    val pool = cardCodeCharacterPool(pattern, excludedChars)
    require(pool.isNotEmpty()) { "No available username characters" }
    val core = (1..allowedLength).map { pool[secureRandom.nextInt(pool.length)] }.joinToString("")
    return "$cleanPrefix$core$cleanSuffix"
}

private fun generateRandomAlphaNumeric(length: Int, excludedChars: Set<Char>): String {
    val pool = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ".filter { it !in excludedChars }
    require(pool.isNotEmpty()) { "No available password characters" }
    return (1..length).map { pool[secureRandom.nextInt(pool.length)] }.joinToString("")
}
