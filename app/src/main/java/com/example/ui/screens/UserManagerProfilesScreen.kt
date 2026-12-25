package com.example.ui.screens
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.UserManagerProfile

import com.example.ui.components.AppFeedback
import com.example.ui.components.RefreshableListContainer
import com.example.ui.theme.CairoFontFamily
import com.example.ui.viewmodel.MikroTikViewModel
import com.example.ui.theme.netCraftColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserManagerProfilesDialog(
    viewModel: MikroTikViewModel,
    onDismiss: () -> Unit
) {
    val colors = netCraftColors()
    val context = LocalContext.current
    val profiles by viewModel.userManagerProfiles.collectAsStateWithLifecycle()
    val userManagerUsers by viewModel.userManagerUsers.collectAsStateWithLifecycle()

    // Dialogs state
    var showAddDialog by remember { mutableStateOf(false) }
    var profileToEdit by remember { mutableStateOf<UserManagerProfile?>(null) }
    var profileToDelete by remember { mutableStateOf<UserManagerProfile?>(null) }
    var isImporting by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }

    // Pull-to-refresh + manual refresh share one path; the indicator
    // runs until the repository actually reports back, success or
    // failure — never on a fixed timer that can claim completion
    // before the read finished (or hide that it failed).
    fun refreshProfiles() {
        if (isRefreshing) return
        isRefreshing = true
        viewModel.refreshAllData { isRefreshing = false }
    }

    // Pagination state
    val itemsPerPage = 4
    var currentPage by remember { mutableIntStateOf(1) }

    val totalPages = remember(profiles) {
        val count = (profiles.size + itemsPerPage - 1) / itemsPerPage
        if (count < 1) 1 else count
    }

    // Keep currentPage within bounds
    LaunchedEffect(totalPages) {
        if (currentPage > totalPages) {
            currentPage = totalPages
        }
    }

    val currentProfilesPage = remember(profiles, currentPage) {
        val startIndex = (currentPage - 1) * itemsPerPage
        profiles.drop(startIndex).take(itemsPerPage)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding(),
                color = colors.surfaceSubtle
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    // --- 1. Top Header Bar matching Screenshot ---
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(elevation = 2.dp),
                        color = netCraftColors().cardBg
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Spacing.lg, vertical = Spacing.md),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Title & Icon
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(Radii.sm),
                                    color = colors.infoContainer,
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Layers,
                                            contentDescription = null,
                                            tint = colors.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "الباقات",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }

                            // Close Button
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceSubtle)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "إغلاق",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // --- Scrollable Content (pull-to-refresh) ---
                    RefreshableListContainer(
                        isRefreshing = isRefreshing,
                        onRefresh = { refreshProfiles() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(Spacing.md)
                    ) {
                        // --- 2. Top 3 Action Buttons matching Screenshot ---
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                            ) {
                                // Button 1: استيراد باقات اليوزر مانجر (Dark Teal)
                                Surface(
                                    shape = RoundedCornerShape(Radii.sm),
                                    color = colors.primarySolid,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(Radii.sm))
                                        .clickable(role = androidx.compose.ui.semantics.Role.Button) {
                                            isImporting = true
                                            viewModel.importUserManagerProfiles(
                                                onSuccess = { count ->
                                                    isImporting = false
                                                    AppFeedback.success("تم استيراد ومزامنة $count باقة يوزرمانجر بنجاح!")
                                                },
                                                onError = { err ->
                                                    isImporting = false
                                                    AppFeedback.error("خطأ: $err")
                                                }
                                            )
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = Spacing.lg),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isImporting) "جاري الاستيراد..." else "استيراد باقات اليوزر مانجر",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.width(Spacing.sm))
                                        Icon(
                                            imageVector = Icons.Filled.FileDownload,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                // Button 2: تحديث (Ocean Blue)
                                Surface(
                                    shape = RoundedCornerShape(Radii.sm),
                                    color = colors.accentSolid,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(Radii.sm))
                                        .clickable(role = androidx.compose.ui.semantics.Role.Button) {
                                            refreshProfiles()
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = Spacing.lg),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "تحديث",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.width(Spacing.sm))
                                        Icon(
                                            imageVector = Icons.Filled.Refresh,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }

                                // Button 3: + إضافة باقة (Emerald Green)
                                Surface(
                                    shape = RoundedCornerShape(Radii.sm),
                                    color = colors.successSolid,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(Radii.sm))
                                        .clickable(role = androidx.compose.ui.semantics.Role.Button) { showAddDialog = true }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = Spacing.lg),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Add,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "إضافة باقة",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        // --- 3. List of Profile Cards matching Screenshot ---
                        if (profiles.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(Radii.md),
                                    color = netCraftColors().cardBg,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 20.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(30.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.LayersClear,
                                            contentDescription = null,
                                            tint = colors.textMuted,
                                            modifier = Modifier.size(48.dp)
                                        )
                                        Text(
                                            text = "لا توجد باقات حالياً في نظام اليوزر مانجر",
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.textMuted
                                        )
                                        Text(
                                            text = "انقر على 'استيراد باقات اليوزر مانجر' أو 'إضافة باقة' للبدء",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = colors.textMuted
                                        )
                                    }
                                }
                            }
                        } else {
                            items(currentProfilesPage, key = { it.name }) { profile ->
                                val linkedCardsCount = remember(userManagerUsers, profile.name) {
                                    userManagerUsers.count { it.profile == profile.name }
                                }

                                ProfileDetailCard(
                                    profile = profile,
                                    linkedCardsCount = linkedCardsCount,
                                    onEdit = { profileToEdit = profile },
                                    onDelete = { profileToDelete = profile }
                                )
                            }
                        }

                        // --- 4. Pagination Bar matching Screenshot ---
                        if (totalPages > 1 || profiles.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(Spacing.xs))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.cardBorder.copy(alpha = 0.6f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp, horizontal = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                        // Previous Page Button
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (currentPage > 1) netCraftColors().cardBg else colors.surfaceSubtle,
                                            border = BorderStroke(1.dp, colors.borderStrong),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable(enabled = currentPage > 1, role = androidx.compose.ui.semantics.Role.Button) {
                                                    if (currentPage > 1) currentPage--
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.ChevronRight,
                                                    contentDescription = "السابق",
                                                    tint = if (currentPage > 1) colors.primary else colors.textMuted,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "السابق",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (currentPage > 1) colors.primary else colors.textMuted
                                                )
                                            }
                                        }
                                        Text(
                                            text = "صفحة $currentPage من $totalPages",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.textSecondary,
                                            maxLines = 1
                                        )
                                        // Next Page Button
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (currentPage < totalPages) netCraftColors().cardBg else colors.surfaceSubtle,
                                            border = BorderStroke(1.dp, colors.borderStrong),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable(enabled = currentPage < totalPages, role = androidx.compose.ui.semantics.Role.Button) {
                                                    if (currentPage < totalPages) currentPage++
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                                            ) {
                                                Text(
                                                    text = "التالي",
                                                    fontFamily = CairoFontFamily,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (currentPage < totalPages) colors.primary else colors.textMuted
                                                )
                                                Icon(
                                                    imageVector = Icons.Filled.ChevronLeft,
                                                    contentDescription = "التالي",
                                                    tint = if (currentPage < totalPages) colors.primary else colors.textMuted,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        }
                                        // Page Numbers Row
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Windowed: first/last + neighbours, never an
                                            // unbounded row that squeezes off-screen.
                                            listOf(1, currentPage - 1, currentPage, currentPage + 1, totalPages)
                                                .filter { it in 1..totalPages }
                                                .distinct()
                                                .sorted()
                                                .forEach { pageNum ->
                                                val isSelected = pageNum == currentPage
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = if (isSelected) colors.primarySolid else netCraftColors().cardBg,
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (isSelected) colors.primary else colors.borderStrong
                                                    ),
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .clickable(role = androidx.compose.ui.semantics.Role.Button) { currentPage = pageNum }
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = "$pageNum",
                                                            fontFamily = CairoFontFamily,
                                                            fontSize = 13.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isSelected) Color.White else colors.primary
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }
                    }
                    } // RefreshableListContainer
                }
            }
        }
    }

    // --- Dialog: إضافة باقة جديدة ---
    if (showAddDialog) {
        ProfileEditDialog(
            title = "إضافة باقة يوزرمانجر جديدة",
            initialProfile = UserManagerProfile(
                name = "",
                validity = "",
                price = 0,
                downloadLimit = "",
                uptimeLimit = "",
                templateName = "",
                sharedUsers = 1
            ),
            onSave = { newProf ->
                viewModel.addUserManagerProfile(
                    profile = newProf,
                    onSuccess = {
                        showAddDialog = false
                        AppFeedback.success("تمت إضافة الباقة '${newProf.name}' بنجاح")
                    },
                    onError = { err ->
                        AppFeedback.error("خطأ: $err")
                    }
                )
            },
            onDismiss = { showAddDialog = false }
        )
    }

    // --- Dialog: تعديل باقة ---
    profileToEdit?.let { prof ->
        ProfileEditDialog(
            title = "تعديل باقة: ${prof.name}",
            initialProfile = prof,
            onSave = { updatedProf ->
                viewModel.updateUserManagerProfile(
                    oldName = prof.name,
                    profile = updatedProf,
                    onSuccess = {
                        profileToEdit = null
                        AppFeedback.success("تم حفظ تعديلات الباقة بنجاح")
                    },
                    onError = { err ->
                        AppFeedback.error("خطأ: $err")
                    }
                )
            },
            onDismiss = { profileToEdit = null }
        )
    }

    // --- Dialog: تأكيد حذف الباقة ---
    profileToDelete?.let { prof ->
        AlertDialog(
            onDismissRequest = { profileToDelete = null },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = null,
                    tint = colors.error,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "حذف الباقة: ${prof.name}",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                val linked = userManagerUsers.count { it.profile == prof.name }
                Text(
                    text = if (linked > 0) {
                        "يرتبط بهذه الباقة حالياً $linked كرت. حذفها قد " +
                            "يترك كروتها دون باقة فعالة أو يرفضه الراوتر؛ " +
                            "انقل الكروت لباقة أخرى أولاً إن أردت الحفاظ " +
                            "على خدمتها. سيُحذف رابط القيود وقيدها أيضاً، " +
                            "وإن فشل التنظيف لن تُحذف الباقة وسيُعلن السبب."
                    } else {
                        "لا كروت مرتبطة بهذه الباقة في القائمة الحالية. " +
                            "سيُحذف رابط القيود وقيدها أيضاً، وإن فشل " +
                            "التنظيف لن تُحذف الباقة وسيُعلن السبب."
                    },
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteUserManagerProfile(
                            profileName = prof.name,
                            onSuccess = {
                                profileToDelete = null
                                AppFeedback.success("تم حذف الباقة بنجاح")
                            },
                            onError = { err ->
                                AppFeedback.error(err, long = true)
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.errorSolid, contentColor = Color.White)
                ) {
                    Text("تأكيد الحذف", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { profileToDelete = null }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }
}

/**
 * Profile Card matching Screenshot_٢٠٢٦٠٨٠٥-١٧١٥٤٠.jpg exactly
 */
@Composable
fun ProfileDetailCard(
    profile: UserManagerProfile,
    linkedCardsCount: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = netCraftColors()
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = netCraftColors().cardBg,
        border = BorderStroke(1.dp, colors.cardBorder),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md)
        ) {
            // --- Header Row: Avatar + Name + Edit/Delete Icons ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Avatar Icon + Profile Name + Subtitle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Green Avatar Icon
                    Surface(
                        shape = CircleShape,
                        color = colors.successContainer,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.WifiProtectedSetup,
                                contentDescription = null,
                                tint = colors.success,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Column {
                        Text(
                            text = profile.name,
                            fontFamily = CairoFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "User Manager",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            color = colors.textMuted
                        )
                    }
                }

                // Right: Edit & Delete Action Buttons
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    // Edit (Green Pencil)
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "تعديل",
                            tint = colors.success,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Delete (Red Trash)
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "حذف",
                            tint = colors.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // --- 6 Info Pills (2 columns x 3 rows) ---
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Row 1: عدد الكروت المرتبطة | قالب الطباعة
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    InfoPill(
                        icon = Icons.Outlined.ConfirmationNumber,
                        iconTint = Color(0xFF0D9488),
                        text = "$linkedCardsCount عدد الكروت المرتبطة",
                        modifier = Modifier.weight(1f)
                    )
                    InfoPill(
                        icon = Icons.Outlined.Palette,
                        iconTint = colors.accent,
                        text = if (profile.templateName.isBlank()) "لا قالب طباعة مرتبط" else "${profile.templateName} قالب الطباعة",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Row 2: التحميل | السعر
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    InfoPill(
                        icon = Icons.Filled.ArrowDownward,
                        iconTint = colors.success,
                        text = "${profile.downloadLimit.ifBlank { "بلا حدود" }} التحميل",
                        modifier = Modifier.weight(1f)
                    )
                    InfoPill(
                        icon = Icons.Outlined.MonetizationOn,
                        iconTint = colors.warning,
                        text = "${profile.price} السعر",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Row 3: الوقت | الصلاحية
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    InfoPill(
                        icon = Icons.Outlined.Schedule,
                        iconTint = Color(0xFF06B6D4),
                        text = "${profile.uptimeLimit.ifBlank { "بلا حدود" }} الوقت",
                        modifier = Modifier.weight(1f)
                    )
                    InfoPill(
                        icon = Icons.Outlined.CalendarMonth,
                        iconTint = colors.primary,
                        text = if (profile.validity.isBlank()) "الصلاحية غير مضبوطة" else "${profile.validity} الصلاحية",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Modern pill badge inside profile card
 */
@Composable
fun InfoPill(
    icon: ImageVector,
    iconTint: Color,
    text: String,
    modifier: Modifier = Modifier
) {
    val colors = netCraftColors()
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = colors.cardBgAlt,
        border = BorderStroke(1.dp, colors.infoContainer),
        modifier = modifier.height(34.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                fontFamily = CairoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textSecondary,
                textAlign = TextAlign.End
            )
        }
    }
}

/**
 * Add / Edit Profile Dialog
 */
@Composable
fun ProfileEditDialog(
    title: String,
    initialProfile: UserManagerProfile,
    onSave: (UserManagerProfile) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = netCraftColors()
    var name by remember { mutableStateOf(initialProfile.name) }
    var price by remember { mutableStateOf(if (initialProfile.price > 0) initialProfile.price.toString() else "") }
    var downloadLimit by remember { mutableStateOf(initialProfile.downloadLimit) }
    var uptimeLimit by remember { mutableStateOf(initialProfile.uptimeLimit) }
    var validity by remember { mutableStateOf(initialProfile.validity) }
    var templateName by remember { mutableStateOf(initialProfile.templateName) }
    var sharedUsers by remember { mutableIntStateOf(initialProfile.sharedUsers) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Name Field
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (templateName.isBlank() || templateName == initialProfile.name) {
                            templateName = it
                        }
                    },
                    label = { Text("اسم الباقة (مثال: 500RY)", fontFamily = CairoFontFamily) },
                    isError = name.isBlank(),
                    supportingText = if (name.isBlank()) ({ Text("اسم الباقة مطلوب") }) else null,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Radii.sm),
                    singleLine = true
                )

                // Price & Shared Users Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    OutlinedTextField(
                        value = price,
                        onValueChange = { raw ->
                            // Whole units only in every layer (model,
                            // cache, router param): accepting 1.5 here
                            // silently truncated it to 1 on save.
                            price = com.example.domain.cards.CardCreationOptions.normalizeDigits(raw)
                                .filter { it.isDigit() }.take(9)
                        },
                        label = { Text("السعر (رقم صحيح)", fontFamily = CairoFontFamily) },
                        isError = price.isNotBlank() && price.toIntOrNull() == null,
                        supportingText = {
                            Text(
                                if (price.isNotBlank() && price.toIntOrNull() == null) {
                                    "سعر غير صالح"
                                } else {
                                    "وحدات كاملة بعملة باقتك؛ الكسور غير مدعومة"
                                }
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(Radii.sm),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = downloadLimit,
                        onValueChange = { downloadLimit = it },
                        label = { Text("حد التحميل (مثال: 2G أو 500M)", fontFamily = CairoFontFamily) },
                        isError = downloadLimit.isNotBlank() &&
                            !downloadLimit.trim().matches(Regex("^[0-9]+(\\.[0-9]+)?[KMGTkmgt]?$")),
                        supportingText = if (downloadLimit.isNotBlank() &&
                            !downloadLimit.trim().matches(Regex("^[0-9]+(\\.[0-9]+)?[KMGTkmgt]?$"))
                        ) ({ Text("صيغة RouterOS: رقم ثم K/M/G/T، مثال 2G") }) else null,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(Radii.sm),
                        singleLine = true
                    )
                }

                // Validity & Uptime Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    OutlinedTextField(
                        value = validity,
                        onValueChange = { validity = it },
                        label = { Text("الصلاحية (مثال: 10d أو 4w2d)", fontFamily = CairoFontFamily) },
                        supportingText = { Text("فارغ = بلا صلاحية مضبوطة (يُرسل للراوتر كمسح)") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(Radii.sm),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = uptimeLimit,
                        onValueChange = { uptimeLimit = it },
                        label = { Text("حد الاستخدام (مثال: 1h30m)", fontFamily = CairoFontFamily) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(Radii.sm),
                        singleLine = true
                    )
                }

                // Template Name Field
                OutlinedTextField(
                    value = templateName,
                    onValueChange = { templateName = it },
                    label = { Text("قالب الطباعة المرتبط (اسم تصميم محفوظ، فارغ = بلا قالب)", fontFamily = CairoFontFamily) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Radii.sm),
                    singleLine = true
                )

                // Preset Chips for Quick Validity
                Text("خيارات سريعة للصلاحية:", fontFamily = CairoFontFamily, fontSize = 11.sp, color = colors.textMuted)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "" to "بلا صلاحية",
                        "4d" to "4 أيام",
                        "5d" to "5 أيام",
                        "10d" to "10 أيام",
                        "1w" to "أسبوع",
                        "4w" to "4 أسابيع"
                    ).forEach { (duration, label) ->
                        FilterChip(
                            selected = validity == duration,
                            onClick = { validity = duration },
                            label = { Text(label, fontFamily = CairoFontFamily, fontSize = 11.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank() && (price.isBlank() || price.toIntOrNull() != null),
                onClick = {
                    if (name.isNotBlank()) {
                        val prof = UserManagerProfile(
                            name = name.trim(),
                            validity = validity.trim(),
                            price = price.toIntOrNull() ?: 0,
                            sharedUsers = sharedUsers,
                            downloadLimit = downloadLimit.trim(),
                            uptimeLimit = uptimeLimit.trim(),
                            templateName = templateName.trim()
                        )
                        onSave(prof)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid, contentColor = Color.White)
            ) {
                Text("حفظ الباقة", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء", fontFamily = CairoFontFamily)
            }
        }
    )
}
