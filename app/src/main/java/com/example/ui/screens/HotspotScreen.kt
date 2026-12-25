package com.example.ui.screens

import com.example.ui.theme.netCraftColors
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.capped
import com.example.ui.components.FieldLimits
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HotspotActive
import com.example.data.model.HotspotProfile
import com.example.data.model.HotspotUser
import com.example.ui.components.RefreshableListContainer
import com.example.ui.components.AppFeedback
import com.example.ui.theme.CairoFontFamily
import com.example.domain.cards.BatchCredentialChange
import com.example.domain.cards.HotspotProfilePolicy
import com.example.ui.viewmodel.MikroTikViewModel
import com.example.ui.theme.Brand

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HotspotScreen(
    viewModel: MikroTikViewModel,
    onBack: () -> Unit = {},
    /** Profile to filter users/batches by (dashboard batch navigation). */
    initialProfileFilter: String? = null,
    onProfileFilterConsumed: () -> Unit = {},
) {
    val activeUsers by viewModel.activeHotspot.collectAsStateWithLifecycle()
    val hotspotUsers by viewModel.hotspotUsers.collectAsStateWithLifecycle()
    val profiles by viewModel.hotspotProfiles.collectAsStateWithLifecycle()

    var activeTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "المتصلون حالياً", "قائمة الحسابات", "بروفايلات الخدمة",
        "دفعات Hotspot", "توليد وطباعة الكروت",
    )
    var profileFilter by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(initialProfileFilter) {
        if (initialProfileFilter != null) {
            profileFilter = initialProfileFilter
            activeTab = 1
            onProfileFilterConsumed()
        }
    }

    // Adding Modals User
    var showAddUserDialog by remember { mutableStateOf(false) }
    var showAddProfileDialog by remember { mutableStateOf(false) }
    var editProfile by remember { mutableStateOf<HotspotProfile?>(null) }
    var deleteProfile by remember { mutableStateOf<HotspotProfile?>(null) }
    var isImportingProfiles by remember { mutableStateOf(false) }
    var isOperatingProfile by remember { mutableStateOf(false) }

    // Destructive actions require confirmation and are disabled while running
    // (per-target, so a double tap can never fire the same remove twice).
    var kickConfirm by remember { mutableStateOf<Pair<String, String>?>(null) }
    var deleteConfirm by remember { mutableStateOf<Pair<String, String>?>(null) }
    val operatingIds = remember { mutableStateListOf<String>() }
    var isAddingUser by remember { mutableStateOf(false) }
    var isAddingProfile by remember { mutableStateOf(false) }

    // Search query states
    var searchUserQuery by remember { mutableStateOf("") }
    var searchActiveQuery by remember { mutableStateOf("") }

    val filteredUsers = remember(hotspotUsers, searchUserQuery, profileFilter) {
        hotspotUsers.filter { user ->
            user.name.contains(searchUserQuery, ignoreCase = true) &&
                (profileFilter == null || user.profile == profileFilter)
        }
    }

    val filteredActive = remember(activeUsers, searchActiveQuery) {
        activeUsers.filter { it.user.contains(searchActiveQuery, ignoreCase = true) }
    }

    val scope = rememberCoroutineScope()

    // Pull-to-refresh: re-syncs hotspot users, sessions and stats from the router.
    var isPullRefreshing by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 4.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(netCraftColors().headerGradient)
                            )
                            .statusBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.15f),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable(role = androidx.compose.ui.semantics.Role.Button) { onBack() }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "الرجوع للرئيسية",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "نظام الهوتسبوت",
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "المستخدمون والبروفايلات والكروت",
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 11.sp,
                                        color = netCraftColors().onPrimaryContainer
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(Radii.sm),
                                color = Color.White.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = "المتصلون: ${activeUsers.size}",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFEF08A),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = Spacing.xs)
                                )
                            }
                        }
                    }
                }
            },
            floatingActionButton = {
                if (activeTab == 1) { // Add User FAB
                    ExtendedFloatingActionButton(
                        onClick = { showAddUserDialog = true },
                        icon = { Icon(Icons.Filled.Add, "إضافة حساب") },
                        text = { Text("إضافة مستخدم هوتسبوت", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
                        containerColor = netCraftColors().primarySolid,
                        contentColor = Color.White,
                        modifier = Modifier.padding(bottom = Spacing.lg)
                    )
                } else if (activeTab == 2) { // Add Profile FAB
                    ExtendedFloatingActionButton(
                        onClick = { showAddProfileDialog = true },
                        icon = { Icon(Icons.Filled.Category, "إضافة بروفايل") },
                        text = { Text("إضافة بروفايل سرعة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
                        containerColor = netCraftColors().successSolid,
                        contentColor = Color.White,
                        modifier = Modifier.padding(bottom = Spacing.lg)
                    )
                }
            }
        ) { padding ->
            RefreshableListContainer(
                isRefreshing = isPullRefreshing,
                onRefresh = {
                    if (!isPullRefreshing) {
                        isPullRefreshing = true
                        viewModel.refreshAllData { isPullRefreshing = false }
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                // Sub-tabs segment switcher inside dynamic pills
                ScrollableTabRow(
                    selectedTabIndex = activeTab,
                    edgePadding = 0.dp,
                    containerColor = Color.Transparent,
                    divider = {},
                    indicator = { tabPositions ->
                        Box(
                            modifier = Modifier
                                .tabIndicatorOffset(tabPositions[activeTab])
                                .height(3.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    },
                    modifier = Modifier
                        .padding(horizontal = Spacing.xl)
                        .clip(RoundedCornerShape(Radii.sm))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                ) {
                    tabs.forEachIndexed { index, text ->
                        Tab(
                            selected = activeTab == index,
                            onClick = { activeTab = index },
                            text = {
                                Text(
                                    text = text,
                                    fontWeight = if (activeTab == index) FontWeight.Bold else FontWeight.Medium,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (activeTab == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.lg))

                profileFilter?.let { filter ->
                    Row(
                        modifier = Modifier.padding(horizontal = Spacing.xl),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "مفلترة بالباقة: $filter",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                        )
                        TextButton(onClick = { profileFilter = null }) {
                            Text("إلغاء الفلتر")
                        }
                    }
                }

                // Render matching Tab Screens
                when (activeTab) {
                    0 -> ActiveConnectionsTab(
                        activeList = filteredActive,
                        searchQuery = searchActiveQuery,
                        onSearchChange = { searchActiveQuery = it.capped(FieldLimits.SEARCH) },
                        operatingIds = operatingIds.toSet(),
                        onKick = { id, user ->
                            if (id !in operatingIds) kickConfirm = id to user
                        }
                    )
                    1 -> HotspotUsersTab(
                        usersList = filteredUsers,
                        searchQuery = searchUserQuery,
                        onSearchChange = { searchUserQuery = it.capped(FieldLimits.SEARCH) },
                        operatingIds = operatingIds.toSet(),
                        onDelete = { id, name ->
                            if (id !in operatingIds) deleteConfirm = id to name
                        }
                    )
                    2 -> HotspotProfilesTab(
                        profilesList = profiles,
                        linkedCounts = profiles.associate { profile ->
                            profile.name to hotspotUsers.count {
                                it.profile == profile.name
                            }
                        },
                        importing = isImportingProfiles,
                        onImport = {
                            if (!isImportingProfiles) {
                                isImportingProfiles = true
                                viewModel.importHotspotProfiles(
                                    onSuccess = { count ->
                                        isImportingProfiles = false
                                        AppFeedback.success(
                                            "تم استيراد $count باقة Hotspot من الراوتر"
                                        )
                                    },
                                    onError = { err ->
                                        isImportingProfiles = false
                                        AppFeedback.error(err, long = true)
                                    },
                                )
                            }
                        },
                        onEdit = { editProfile = it },
                        onDelete = { deleteProfile = it },
                    )
                    3 -> HotspotBatchesTab(
                        viewModel = viewModel,
                        profileFilter = profileFilter,
                        onClearProfileFilter = { profileFilter = null },
                    )
                    4 -> VoucherPrinterScreen(viewModel = viewModel, initialMode = VoucherMode.HOTSPOT)
                }
            }

            // User Creation Modal Dialog
            if (showAddUserDialog) {
                AddUserDialog(
                    profiles = profiles,
                    isSubmitting = isAddingUser,
                    onDismiss = { if (!isAddingUser) showAddUserDialog = false },
                    onConfirm = { name, password, profile, limit, comment ->
                        if (isAddingUser) return@AddUserDialog
                        isAddingUser = true
                        viewModel.addHotspotUser(
                            HotspotUser(
                                name = name,
                                password = password,
                                profile = profile,
                                limitUptime = limit,
                                comment = comment
                            ),
                            onSuccess = {
                                isAddingUser = false
                                showAddUserDialog = false
                                AppFeedback.success("تم إنشاء كارت هوتسبوت جديد: $name")
                            },
                            onError = { err ->
                                isAddingUser = false
                                AppFeedback.error(err)
                            }
                        )
                    }
                )
            }

            // Speed Profile Creation Modal Dialog
            if (showAddProfileDialog) {
                AddProfileDialog(
                    isSubmitting = isAddingProfile,
                    onDismiss = { if (!isAddingProfile) showAddProfileDialog = false },
                    onConfirm = { name, sharedUsers, rateLimit, keepalive ->
                        if (isAddingProfile) return@AddProfileDialog
                        isAddingProfile = true
                        viewModel.addHotspotProfile(
                            HotspotProfile(
                                name = name,
                                sharedUsers = sharedUsers,
                                rateLimit = rateLimit,
                                keepaliveTimeout = keepalive
                            ),
                            onSuccess = {
                                isAddingProfile = false
                                showAddProfileDialog = false
                                AppFeedback.success("تم إضافة بروفايل السرعة الجديد: $name")
                            },
                            onError = { err ->
                                isAddingProfile = false
                                AppFeedback.error(err)
                            }
                        )
                    }
                )
            }
            // Edit profile dialog (rename warns about linked users).
            editProfile?.let { profile ->
                val linked = hotspotUsers.count { it.profile == profile.name }
                AddProfileDialog(
                    isSubmitting = isOperatingProfile,
                    title = "تعديل باقة Hotspot: ${profile.name}",
                    confirmLabel = "حفظ التعديل",
                    initial = profile,
                    warningForName = { newName ->
                        HotspotProfilePolicy.editWarningAr(profile.name, newName, linked)
                    },
                    onDismiss = { if (!isOperatingProfile) editProfile = null },
                    onConfirm = { name, sharedUsers, rateLimit, keepalive ->
                        if (isOperatingProfile) return@AddProfileDialog
                        isOperatingProfile = true
                        viewModel.updateHotspotProfile(
                            oldName = profile.name,
                            profile = HotspotProfile(
                                name = name,
                                sharedUsers = sharedUsers,
                                rateLimit = rateLimit,
                                keepaliveTimeout = keepalive,
                            ),
                            onSuccess = {
                                isOperatingProfile = false
                                editProfile = null
                                AppFeedback.success(
                                    "تم تعديل الباقة؛ جارٍ تحديث البيانات " +
                                        "للتحقق من ارتباط المستخدمين"
                                )
                                viewModel.refreshAllData { }
                            },
                            onError = { err ->
                                isOperatingProfile = false
                                AppFeedback.error(err, long = true)
                            },
                        )
                    },
                )
            }

            // Delete profile confirmation with linked-user count.
            deleteProfile?.let { profile ->
                val linked = hotspotUsers.count { it.profile == profile.name }
                AlertDialog(
                    onDismissRequest = {
                        if (!isOperatingProfile) deleteProfile = null
                    },
                    title = {
                        Text(
                            "حذف باقة Hotspot: ${profile.name}",
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    text = {
                        Text(
                            HotspotProfilePolicy.deleteWarningAr(
                                profile.name, linked,
                            )
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (isOperatingProfile) return@Button
                                isOperatingProfile = true
                                viewModel.deleteHotspotProfile(
                                    profile.name,
                                    onSuccess = {
                                        isOperatingProfile = false
                                        deleteProfile = null
                                        AppFeedback.success(
                                            "تم حذف الباقة '${profile.name}'"
                                        )
                                    },
                                    onError = { err ->
                                        isOperatingProfile = false
                                        AppFeedback.error(err, long = true)
                                    },
                                )
                            },
                            enabled = !isOperatingProfile &&
                                !HotspotProfilePolicy
                                    .isDefaultProfile(profile.name),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            ),
                        ) {
                            Text(
                                if (isOperatingProfile) {
                                    "جارٍ الحذف..."
                                } else {
                                    "نعم، احذف الباقة"
                                }
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { deleteProfile = null },
                            enabled = !isOperatingProfile,
                        ) { Text("إلغاء") }
                    },
                )
            }

            // Kick confirmation: cutting a live session is destructive.
            kickConfirm?.let { (id, user) ->
                val operating = id in operatingIds
                AlertDialog(
                    onDismissRequest = { if (!operating) kickConfirm = null },
                    title = { Text("تأكيد فصل المستخدم", fontWeight = FontWeight.Bold) },
                    text = {
                        Text("سيتم قطع اتصال '$user' بالشبكة فوراً. الحساب نفسه لن يُحذف، لكن جلسة الجهاز الحالية ستنتهي وسيحتاج لتسجيل الدخول من جديد.")
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (operating) return@Button
                                operatingIds.add(id)
                                viewModel.kickActiveUser(id, user,
                                    onSuccess = {
                                        operatingIds.remove(id)
                                        kickConfirm = null
                                        AppFeedback.success("تم فصل المستخدم '$user' من الشبكة")
                                    },
                                    onError = { err ->
                                        operatingIds.remove(id)
                                        AppFeedback.error(err)
                                    }
                                )
                            },
                            enabled = !operating,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text(if (operating) "جارٍ الفصل..." else "نعم، افصل الآن")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { kickConfirm = null }, enabled = !operating) {
                            Text("إلغاء")
                        }
                    }
                )
            }

            // Delete confirmation: removing the account is permanent.
            deleteConfirm?.let { (id, name) ->
                val operating = id in operatingIds
                AlertDialog(
                    onDismissRequest = { if (!operating) deleteConfirm = null },
                    title = { Text("تأكيد حذف الحساب نهائياً", fontWeight = FontWeight.Bold) },
                    text = {
                        Text("سيتم حذف حساب الهوتسبوت '$name' من الراوتر نهائياً ولا يمكن التراجع. إن كان متصلاً الآن فقد تنقطع جلسته أيضاً.")
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (operating) return@Button
                                operatingIds.add(id)
                                viewModel.deleteHotspotUser(id, name,
                                    onSuccess = {
                                        operatingIds.remove(id)
                                        deleteConfirm = null
                                        AppFeedback.success("تم حذف الحساب '$name' نهائياً")
                                    },
                                    onError = { err ->
                                        operatingIds.remove(id)
                                        AppFeedback.error(err)
                                    }
                                )
                            },
                            enabled = !operating,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text(if (operating) "جارٍ الحذف..." else "نعم، احذف نهائياً")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { deleteConfirm = null }, enabled = !operating) {
                            Text("إلغاء")
                        }
                    }
                )
            }
            } // RefreshableListContainer
        }
    }
}

/* Tab View 1: Active Users representation */
@Composable
fun ActiveConnectionsTab(
    activeList: List<HotspotActive>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    operatingIds: Set<String> = emptySet(),
    onKick: (String, String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = Spacing.xl)) {
        // Search filter
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("ابحث عن مستخدم نشط...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.semantics { contentDescription = "ابحث عن مستخدم نشط" }
                .fillMaxWidth()
                .padding(bottom = Spacing.md),
            shape = RoundedCornerShape(12.dp)
        )

        if (activeList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Icon(Icons.Filled.SignalWifiOff, null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f), modifier = Modifier.size(60.dp))
                    Text("لا يوجد مستخدمون متصلون بالشبكة حالياً", color = netCraftColors().textMuted, fontSize = 16.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(activeList, key = { it.id }) { active ->
                    ActiveUserItemCard(active, active.id in operatingIds, onKick)
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
fun ActiveUserItemCard(
    active: HotspotActive,
    isOperating: Boolean = false,
    onKick: (String, String) -> Unit
) {
    val downloadedMb = active.bytesOut / 1024 / 1024
    val uploadedMb = active.bytesIn / 1024 / 1024

    Card(
        shape = RoundedCornerShape(Radii.md),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    Box(modifier = Modifier.size(10.dp).background(Brand.success, CircleShape))
                    Text(
                        text = active.user,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                
                // IP & MAC
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("عنوان IP", style = MaterialTheme.typography.labelSmall, color = netCraftColors().textMuted)
                        Text(active.address, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    }
                    Column(modifier = Modifier.weight(1.4f)) {
                        Text("عنوان MAC", style = MaterialTheme.typography.labelSmall, color = netCraftColors().textMuted)
                        Text(active.macAddress, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.sm))

                // Stats: Uptime, RX, TX
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("زمن الاتصال", style = MaterialTheme.typography.labelSmall, color = netCraftColors().textMuted)
                        Text(active.uptime, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("مجموع التنزيل", style = MaterialTheme.typography.labelSmall, color = netCraftColors().textMuted)
                        Text("$downloadedMb MB", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.tertiary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("مجموع الرفع", style = MaterialTheme.typography.labelSmall, color = netCraftColors().textMuted)
                        Text("$uploadedMb MB", style = MaterialTheme.typography.bodyMedium, color = netCraftColors().warning)
                    }
                }
            }

            // Kick user out button
            Button(
                onClick = { onKick(active.id, active.user) },
                enabled = !isOperating,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                ),
                shape = RoundedCornerShape(Radii.sm),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Filled.PowerSettingsNew, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(Spacing.xs))
                Text(if (isOperating) "جارٍ الفصل" else "فصل", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}


/* Tab View 2: Configured Users List */
@Composable
fun HotspotUsersTab(
    usersList: List<HotspotUser>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    operatingIds: Set<String> = emptySet(),
    onDelete: (String, String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = Spacing.xl)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("ابحث باسم الحساب...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.semantics { contentDescription = "ابحث باسم الحساب" }
                .fillMaxWidth()
                .padding(bottom = Spacing.md),
            shape = RoundedCornerShape(12.dp)
        )

        if (usersList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Icon(Icons.Filled.PeopleOutline, null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f), modifier = Modifier.size(60.dp))
                    Text("لا توجد حسابات مطابقة للبحث", color = netCraftColors().textMuted, fontSize = 16.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(usersList, key = { it.id }) { u ->
                    HotspotUserItemCard(u, u.id in operatingIds, onDelete)
                }
                item { Spacer(modifier = Modifier.height(110.dp)) }
            }
        }
    }
}

@Composable
fun HotspotUserItemCard(
    user: HotspotUser,
    isOperating: Boolean = false,
    onDelete: (String, String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(Radii.md),
        colors = CardDefaults.cardColors(
            containerColor = if (user.disabled) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
        ),
        border = CardDefaults.outlinedCardBorder(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                color = if (user.disabled) netCraftColors().textMuted else MaterialTheme.colorScheme.primary,
                                shape = CircleShape
                            )
                    )
                    Text(
                        text = user.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (user.disabled) netCraftColors().textMuted else MaterialTheme.colorScheme.onSurface
                    )
                    // If comment is set, show tag
                    if (user.comment.isNotBlank()) {
                        Text(
                            text = user.comment,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(Spacing.sm))

                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    Column {
                        Text("الباقة / البروفايل", style = MaterialTheme.typography.labelSmall, color = netCraftColors().textMuted)
                        Text(user.profile, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Column {
                        Text("الحد الأقصى للإنترنت", style = MaterialTheme.typography.labelSmall, color = netCraftColors().textMuted)
                        Text(user.limitUptime ?: "unlimited", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Column {
                        Text("حالة الكارت", style = MaterialTheme.typography.labelSmall, color = netCraftColors().textMuted)
                        Text(
                            text = if (user.disabled) "معطل" else "مفعل ومتاح",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (user.disabled) netCraftColors().error else netCraftColors().success,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            IconButton(
                onClick = { onDelete(user.id, user.name) },
                enabled = !isOperating,
                colors = IconButtonDefaults.iconButtonColors(
                    contentColor = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                )
            ) {
                Icon(Icons.Outlined.Delete, "حذف كارت")
            }
        }
    }
}


/* Tab View 3: Hotspot Speed Profiles representation */
@Composable
fun HotspotProfilesTab(
    profilesList: List<HotspotProfile>,
    linkedCounts: Map<String, Int> = emptyMap(),
    importing: Boolean = false,
    onImport: () -> Unit = {},
    onEdit: (HotspotProfile) -> Unit = {},
    onDelete: (HotspotProfile) -> Unit = {},
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "باقات Hotspot (${profilesList.size})",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                )
                OutlinedButton(onClick = onImport, enabled = !importing) {
                    Text(
                        if (importing) "جارٍ الاستيراد..."
                        else "استيراد من الراوتر"
                    )
                }
            }
        }
        if (profilesList.isEmpty()) {
            item {
                Text(
                    "لا باقات Hotspot محملة؛ استوردها من الراوتر أو أضف باقة جديدة.",
                    fontFamily = CairoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(profilesList, key = { it.name }) { profile ->
            val linked = linkedCounts[profile.name] ?: 0
            Card(
                shape = RoundedCornerShape(Radii.md),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(Spacing.xs))
                            Text(
                                text = "تحديد سرعة العميل: " + if (profile.rateLimit == "unlimited") "سرعة مفتوحة بلا قيود" else profile.rateLimit,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "مستخدمون مرتبطون: $linked",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (linked > 0) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("أجهزة متزامنة", style = MaterialTheme.typography.labelSmall, color = netCraftColors().textMuted)
                                Text("${profile.sharedUsers} عميل", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("توقيت الخروج", style = MaterialTheme.typography.labelSmall, color = netCraftColors().textMuted)
                                Text(if (profile.keepaliveTimeout == "none" || profile.keepaliveTimeout.isBlank()) "بلا انتهاء" else profile.keepaliveTimeout, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        OutlinedButton(onClick = { onEdit(profile) }) {
                            Text("تعديل")
                        }
                        OutlinedButton(
                            onClick = { onDelete(profile) },
                            enabled = !HotspotProfilePolicy
                                .isDefaultProfile(profile.name),
                        ) {
                            Text(
                                if (HotspotProfilePolicy
                                        .isDefaultProfile(profile.name)
                                ) {
                                    "افتراضية لا تُحذف"
                                } else {
                                    "حذف"
                                }
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(110.dp)) }
    }
}


/* MODALS DIALOGS */

@Composable
fun AddUserDialog(
    profiles: List<HotspotProfile>,
    isSubmitting: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var selectedProfile by remember(profiles) { mutableStateOf(profiles.firstOrNull()?.name ?: "") }
    var limitUptime by remember { mutableStateOf("unlimited") }
    var comment by remember { mutableStateOf("") }

    var expandedDropdown by remember { mutableStateOf(false) }
    var weakAcknowledged by remember { mutableStateOf(false) }
    // Same 40-bit policy as batch creation: empty, equal to the
    // username, or a guessable literal needs explicit acknowledgement,
    // never silent creation. Editing either field resets it.
    val weakWarning = when {
        password.isEmpty() ->
            "كلمة المرور فارغة: أي شخص يعرف اسم المستخدم يستطيع الدخول به."
        password == name.trim() ->
            "كلمة المرور مطابقة لاسم المستخدم؛ من يعرف الاسم يعرف كلمة المرور."
        BatchCredentialChange.assessFixedPassword(password).weak ->
            "كلمة مرور ضعيفة سهلة التخمين (أقل من 40 بت قوة تقديرية)."
        else -> null
    }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text("إنشاء حساب مستخدم هوتسبوت جديد", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; weakAcknowledged = false },
                    label = { Text("اسم المستخدم / اسم الكارت (مطلوب)") },
                    isError = name.isEmpty(),
                    supportingText = if (name.isEmpty()) ({ Text("اسم المستخدم مطلوب") }) else null,
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; weakAcknowledged = false },
                    label = { Text("كلمة المرور (اختياري)") },
                    singleLine = true,
                    // Masked by default like every other password field.
                    visualTransformation = if (passwordVisible) VisualTransformation.None
                        else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (passwordVisible) "إخفاء كلمة المرور" else "إظهار كلمة المرور"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (weakWarning != null && name.isNotBlank()) {
                    Text(
                        weakWarning + if (weakAcknowledged) {
                            " اضغط «إنشاء رغم ضعف كلمة المرور» للتأكيد."
                        } else {
                            ""
                        },
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                // Profile Selector Dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { expandedDropdown = true },
                        enabled = !isSubmitting,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(if (profiles.isEmpty()) "لا باقات Hotspot على الراوتر — أنشئ باقة أولاً" else "البروفايل المختار: $selectedProfile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    DropdownMenu(
                        expanded = expandedDropdown,
                        onDismissRequest = { expandedDropdown = false }
                    ) {
                        profiles.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p.name) },
                                onClick = {
                                    selectedProfile = p.name
                                    expandedDropdown = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = limitUptime,
                    onValueChange = { limitUptime = it },
                    label = { Text("الحد الزمني للكارت (مثال: 12h, 1d, unlimited)") },
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("ملاحظات / فئة الكارت") },
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && selectedProfile.isNotBlank() && !isSubmitting) {
                        if (weakWarning != null && !weakAcknowledged) {
                            weakAcknowledged = true
                        } else {
                            onConfirm(name.trim(), password, selectedProfile, limitUptime.trim(), comment.trim())
                        }
                    }
                },
                enabled = name.isNotBlank() && selectedProfile.isNotBlank() && profiles.any { it.name == selectedProfile } && !isSubmitting
            ) {
                Text(
                    when {
                        isSubmitting -> "جارٍ الإضافة..."
                        weakWarning != null && weakAcknowledged -> "إنشاء رغم ضعف كلمة المرور"
                        weakWarning != null -> "إضافة وحفظ (كلمة مرور ضعيفة)"
                        else -> "إضافة وحفظ"
                    },
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("إلغاء", style = MaterialTheme.typography.titleMedium)
            }
        }
    )
}

@Composable
fun AddProfileDialog(
    isSubmitting: Boolean = false,
    title: String = "إضافة بروفايل سرعة للعملاء",
    confirmLabel: String = "إنشاء البروفايل",
    initial: HotspotProfile? = null,
    warning: String? = null,
    warningForName: ((String) -> String?)? = null,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var name by remember(initial?.name) { mutableStateOf(initial?.name ?: "") }
    var sharedUsers by remember(initial?.name) {
        mutableStateOf(initial?.sharedUsers ?: "1")
    }
    var rateLimit by remember(initial?.name) {
        mutableStateOf(initial?.rateLimit ?: "1M/1M")
    }
    var keepalive by remember(initial?.name) {
        mutableStateOf(initial?.keepaliveTimeout ?: "2m")
    }
    val validationError = HotspotProfilePolicy.validate(
        name, sharedUsers, rateLimit, keepalive,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                (warningForName?.invoke(name.trim()) ?: warning)?.let {
                    Text(
                        it,
                        fontFamily = CairoFontFamily,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                validationError?.let {
                    if (name.isNotBlank()) {
                        Text(
                            it,
                            fontFamily = CairoFontFamily,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم الباقة / البروفايل (مطلوب)") },
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = rateLimit,
                    onValueChange = { rateLimit = it },
                    label = { Text("تحديد السرعة أبلود/داونلود (مثال 2M/2M؛ فارغ = بلا حد)") },
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = sharedUsers,
                    onValueChange = { sharedUsers = it },
                    label = { Text("عدد الأجهزة المتاحة لكل مستخدم بالبروفايل") },
                    enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = keepalive,
                    onValueChange = { keepalive = it },
                    label = { Text("زمن خمول الجلسة (مثال 2m؛ فارغ أو none = بلا مهلة)") },
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (validationError == null && !isSubmitting) onConfirm(name.trim(), sharedUsers.trim(), rateLimit.trim(), keepalive.trim()) },
                enabled = validationError == null && !isSubmitting
            ) {
                Text(if (isSubmitting) "جارٍ الحفظ..." else confirmLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("إلغاء", style = MaterialTheme.typography.titleMedium)
            }
        }
    )
}
