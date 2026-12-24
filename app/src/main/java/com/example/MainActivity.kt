package com.example
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing

import android.app.Activity
import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.core.telemetry.CrashReportStore
import com.example.ui.components.AppExitConfirmationDialog
import com.example.ui.components.AppFeedback
import com.example.ui.components.AppFeedbackHost
import com.example.domain.operations.HomeNavigationPolicy
import com.example.domain.operations.NavigationDecision
import com.example.domain.operations.ShellTab
import kotlinx.coroutines.delay
import com.example.ui.components.DeveloperWelcomeDialog
import com.example.ui.screens.*
import com.example.ui.screens.designs.DesignsScreen
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MikroTikViewModel
import com.example.ui.theme.Brand

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val application = context.applicationContext as Application
            val viewModel: MikroTikViewModel = viewModel(
                factory = MikroTikViewModel.Factory(application)
            )
            val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
            var crashReport by remember { mutableStateOf(CrashReportStore(application.filesDir).read()) }

            MyApplicationTheme(darkTheme = isDarkMode) {
                val view = LocalView.current
                if (!view.isInEditMode) {
                    SideEffect {
                        (view.context as? Activity)?.window?.let { window ->
                            WindowCompat.getInsetsController(window, view).apply {
                                // The header follows the active light/dark Material You scheme.
                                isAppearanceLightStatusBars = !isDarkMode
                                isAppearanceLightNavigationBars = !isDarkMode
                            }
                        }
                    }
                }
                // App-wide feedback snackbars: single host above every screen
                // (login, splash and all tabs) so any AppFeedback call renders
                // here instead of system toasts.
                Box(modifier = Modifier.fillMaxSize()) {
                    MainAppNavigation(viewModel)
                    crashReport?.let { report ->
                        AlertDialog(
                            onDismissRequest = { crashReport = null },
                            title = {
                                Text(
                                    "انهار التطبيق في المرة السابقة",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            text = {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 320.dp)
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    Text(
                                        "هذا تقرير منقّح من الأسرار. لن يُرسل شيء إلا إذا ضغطت مشاركة.",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 12.sp
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(report, fontSize = 11.sp)
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    runCatching {
                                        val send = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "تقرير انهيار NetCraft")
                                            putExtra(Intent.EXTRA_TEXT, report)
                                        }
                                        context.startActivity(
                                            Intent.createChooser(send, "مشاركة تقرير الانهيار")
                                        )
                                    }
                                }) { Text("مشاركة", fontFamily = CairoFontFamily) }
                            },
                            dismissButton = {
                                Row {
                                    TextButton(onClick = { crashReport = null }) {
                                        Text("لاحقاً", fontFamily = CairoFontFamily)
                                    }
                                    TextButton(onClick = {
                                        CrashReportStore(application.filesDir).clear()
                                        crashReport = null
                                    }) { Text("حذف", fontFamily = CairoFontFamily) }
                                }
                            }
                        )
                    }
                    AppFeedbackHost(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppNavigation(viewModel: MikroTikViewModel) {
    val isConnected by viewModel.isConnected.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val conn by viewModel.currentConnection.collectAsStateWithLifecycle()
    val userManagerProfiles by viewModel.userManagerProfiles.collectAsStateWithLifecycle()
    val hotspotProfiles by viewModel.hotspotProfiles.collectAsStateWithLifecycle()

    var showSplash by rememberSaveable { mutableStateOf(true) }
    // Typed destination, saved by name (never by ordinal).
    var currentTab by rememberSaveable(
        stateSaver = Saver<ShellTab, String>(
            save = { it.name },
            restore = { ShellTab.fromName(it) },
        )
    ) { mutableStateOf(viewModel.shellTab.value) }
    // Dashboard batch navigation: profile filter for the target screen.
    var pendingToolsView by remember { mutableStateOf<ToolsActiveView>(ToolsActiveView.MainList) }
    var pendingUmProfileFilter by remember { mutableStateOf<String?>(null) }
    var pendingHotspotProfileFilter by remember { mutableStateOf<String?>(null) }
    // Destination being opened; while non-null the shell shows the
    // navigation loading indicator and ignores further tab taps.
    var pendingTab by remember { mutableStateOf<ShellTab?>(null) }
    // Real back stack: every forward navigation pushes the origin tab, so
    // system back and each screen's back arrow return to where the user
    // actually came from (e.g. Settings -> Tools -> back to Settings)
    // instead of always landing on HOME. Saved by tab name, capped so a
    // long session cannot grow it without bound.
    var backStack by rememberSaveable(
        stateSaver = Saver<List<ShellTab>, String>(
            save = { stack -> stack.joinToString(",") { it.name } },
            restore = { saved ->
                if (saved.isEmpty()) emptyList()
                else saved.split(",").map { ShellTab.fromName(it) }
            },
        )
    ) { mutableStateOf<List<ShellTab>>(emptyList()) }
    // True while the pending switch is a back pop, which must not push
    // the tab being left onto the stack again.
    var pendingIsBack by remember { mutableStateOf(false) }

    // Single guarded entry point for every shell navigation: unknown or
    // not-yet-enabled destinations and router-bound features while
    // disconnected are refused with a plain reason instead of silently
    // landing on the home screen.
    fun navigateTo(tab: ShellTab) {
        if (pendingTab != null || tab == currentTab) return
        when (val decision = HomeNavigationPolicy.guard(tab, isConnected)) {
            is NavigationDecision.Blocked -> AppFeedback.info(decision.reasonAr)
            is NavigationDecision.Allowed -> pendingTab = ShellTab.fromTab(decision.destination.tab)
        }
    }
    fun navigateFromDashboard(code: Int) {
        if (pendingTab != null) return
        when (val decision =
            HomeNavigationPolicy.resolveDashboardRequest(code, isConnected)) {
            is NavigationDecision.Blocked -> AppFeedback.info(decision.reasonAr)
            is NavigationDecision.Allowed ->
                if (ShellTab.fromTab(decision.destination.tab) != currentTab) {
                    pendingTab = ShellTab.fromTab(decision.destination.tab)
                }
        }
    }
    LaunchedEffect(pendingTab) {
        val target = pendingTab ?: return@LaunchedEffect
        // Keep the indicator visible for its documented minimum, then
        // switch. The delay is only the indicator's floor, not a load.
        // Back pops skip it: returning must feel immediate.
        if (!pendingIsBack) delay(HomeNavigationPolicy.MIN_LOADING_VISIBLE_MS)
        if (!pendingIsBack) {
            backStack = when {
                // HOME is the root: arriving there resets history.
                target == ShellTab.HOME -> emptyList()
                // Jumping to a tab already in history unwinds to it
                // instead of stacking a second copy.
                target in backStack -> backStack.takeWhile { it != target }
                currentTab != target -> (backStack + currentTab).takeLast(12)
                else -> backStack
            }
        }
        currentTab = target
        viewModel.setShellTab(target)
        pendingTab = null
        pendingIsBack = false
    }
    // A restored tab that no longer exists must not render a blank shell.
    LaunchedEffect(currentTab, isConnected) {
        // ShellTab is exhaustive by construction; a restored unknown name
        // already fell back to HOME in the saver.
    }

    // Dialogs for Header Actions
    var showPowerDialog by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }
    var showExitAppDialog by remember { mutableStateOf(false) }
    var actionMessage by remember { mutableStateOf<String?>(null) }
    var isSyncing by remember { mutableStateOf(false) }
    // Power action awaiting explicit confirmation: "reboot" or "shutdown".
    var pendingPowerAction by remember { mutableStateOf<String?>(null) }
    var isPowerActionRunning by remember { mutableStateOf(false) }
    var isLoggingOut by remember { mutableStateOf(false) }

    // Single back entry point for the system back button and every
    // screen's back arrow: pop the stack, fall back to HOME, and only
    // offer exiting the app from HOME with an empty stack.
    fun goBack() {
        if (pendingTab != null) return
        val previous = backStack.lastOrNull()
        when {
            previous != null -> {
                backStack = backStack.dropLast(1)
                pendingIsBack = true
                pendingTab = previous
            }
            currentTab != ShellTab.HOME -> {
                pendingIsBack = true
                pendingTab = ShellTab.HOME
            }
            else -> showExitAppDialog = true
        }
    }

    // Welcome dialog: DeveloperWelcomeDialog is the single wired welcome
    // dialog (shown after splash until the user checks "don't show again"
    // inside it). The near-duplicate WelcomeCreditsDialog was removed in
    // the P1 cleanup instead of showing two credit dialogs back to back.
    val context = LocalContext.current
    var welcomeDismissedThisSession by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(isConnected) {
        if (!isConnected) isLoggingOut = false
    }
    val welcomeOptedOut = remember {
        context.getSharedPreferences("netcraft_prefs", Context.MODE_PRIVATE)
            .getBoolean("dont_show_developer_welcome", false)
    }

    // First: Splash Screen
    if (showSplash) {
        SplashScreen(
            onFinished = {
                showSplash = false
            }
        )
        return
    }

    if (!welcomeOptedOut && !welcomeDismissedThisSession) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            DeveloperWelcomeDialog(onDismiss = { welcomeDismissedThisSession = true })
        }
    }

    // Enforce Arabic RTL direction by default
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        if (!isConnected) {
            // Login & Router Selection Screen
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    backStack = emptyList()
                    currentTab = ShellTab.HOME // Navigate to Dashboard
                }
            )
        } else {
            // Back handler when logged in
            BackHandler { goBack() }

            // Main Authenticated Scaffold. Tab screens (Hotspot, Tools, Cloud, …)
            // already own a Scaffold/TopAppBar that applies system-bar insets; letting
            // this shell apply them again doubled the status/navigation padding and
            // shrank their content. Keep the shell inset-free and let the active
            // screen handle insets exactly once.
            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    if (currentTab == ShellTab.HOME) {
                        // Two-row header: brand + actions on row 1, connection
                        // identity on row 2. The previous single row packed a
                        // badge, username/IP, brand and four 48dp actions into
                        // one line (~470dp of content on a ~360dp phone), so
                        // texts overlapped and the refresh action was pushed
                        // off-screen. Every text here ellipsizes inside a
                        // weighted slot instead of overlapping its neighbour.
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.background)
                                    .statusBarsPadding()
                                    .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                                verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Star,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = "NetCraft",
                                                fontFamily = CairoFontFamily,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                        Text(
                                            text = "إدارة وطباعة الكروت",
                                            fontFamily = CairoFontFamily,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        HeaderAction(
                                            icon = Icons.Filled.PowerSettingsNew,
                                            description = "طاقة الراوتر"
                                        ) { showPowerDialog = true }
                                        HeaderAction(
                                            icon = Icons.AutoMirrored.Filled.ExitToApp,
                                            description = "تسجيل الخروج"
                                        ) { showExitDialog = true }
                                        HeaderAction(
                                            icon = if (isDarkMode) Icons.Filled.LightMode else Icons.Filled.NightlightRound,
                                            description = "الوضع الليلي"
                                        ) { viewModel.toggleDarkMode() }
                                        HeaderAction(
                                            icon = Icons.Filled.Refresh,
                                            description = "مزامنة وتحديث",
                                            enabled = !isSyncing,
                                            showSpinner = isSyncing
                                        ) {
                                            // Honest refresh: spinner runs until the
                                            // repository reports a result; success is
                                            // only announced from that callback.
                                            isSyncing = true
                                            viewModel.refreshAllData { error ->
                                                isSyncing = false
                                                actionMessage = if (error == null) {
                                                    "تم تحديث بيانات الشبكة والراوتر بنجاح."
                                                } else {
                                                    "تعذّر تحديث البيانات: $error"
                                                }
                                            }
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.tertiaryContainer,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.onTertiaryContainer)
                                            )
                                            Text(
                                                text = "متصل",
                                                fontFamily = CairoFontFamily,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                    Text(
                                        text = conn?.username?.takeIf { it.isNotBlank() } ?: "المدير",
                                        fontFamily = CairoFontFamily,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = conn?.host?.takeIf { it.isNotBlank() } ?: "-",
                                        fontFamily = CairoFontFamily,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                },
                bottomBar = {
                    // Shown on every tab so the selected destination is
                    // always visible; destinations without a bar item
                    // (User Manager, Designs, Operations, Settings)
                    // simply show no selection.
                    run {
                        // Six destinations share the width equally (weight 1f
                        // each). The previous intrinsic-width row overflowed
                        // a ~360dp phone: the last item (السحابة) was squeezed
                        // to a sliver and its label wrapped letter by letter.
                        // Floating pill bar: inset from the screen edges with
                        // a full radius, above the system navigation area.
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = Spacing.md, vertical = Spacing.sm)
                                .shadow(elevation = 10.dp, shape = RoundedCornerShape(28.dp)),
                            shape = RoundedCornerShape(28.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Spacing.xs, vertical = Spacing.xs),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BottomNavItem(
                                    label = "الرئيسية",
                                    icon = Icons.Filled.Home,
                                    selected = currentTab == ShellTab.HOME,
                                    modifier = Modifier.weight(1f)
                                ) { navigateTo(ShellTab.HOME) }
                                BottomNavItem(
                                    label = "الهوتسبوت",
                                    icon = Icons.Filled.Wifi,
                                    selected = currentTab == ShellTab.HOTSPOT,
                                    modifier = Modifier.weight(1f)
                                ) { navigateTo(ShellTab.HOTSPOT) }
                                BottomNavItem(
                                    label = "السجل",
                                    icon = Icons.AutoMirrored.Filled.ListAlt,
                                    selected = currentTab == ShellTab.LOG,
                                    modifier = Modifier.weight(1f)
                                ) { navigateTo(ShellTab.LOG) }
                                BottomNavItem(
                                    label = "الأدوات",
                                    icon = Icons.Filled.Build,
                                    selected = currentTab == ShellTab.TOOLS,
                                    modifier = Modifier.weight(1f)
                                ) { navigateTo(ShellTab.TOOLS) }
                                BottomNavItem(
                                    label = "الشبكة",
                                    icon = Icons.Filled.Router,
                                    selected = currentTab == ShellTab.NETWORK,
                                    modifier = Modifier.weight(1f)
                                ) { navigateTo(ShellTab.NETWORK) }
                                BottomNavItem(
                                    label = "السحابة",
                                    icon = Icons.Filled.Cloud,
                                    selected = currentTab == ShellTab.CLOUD,
                                    modifier = Modifier.weight(1f)
                                ) { navigateTo(ShellTab.CLOUD) }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .imePadding()
                ) {
                    when (currentTab) {
                        ShellTab.HOME -> DashboardScreen(
                            viewModel = viewModel,
                            navigateToTab = { tabIndex ->
                                navigateFromDashboard(tabIndex)
                            },
                            onOpenBatch = { mode, profileName ->
                                if (mode == "HOTSPOT") {
                                    pendingHotspotProfileFilter = profileName
                                    navigateTo(ShellTab.HOTSPOT)
                                } else {
                                    pendingUmProfileFilter = profileName
                                    navigateTo(ShellTab.USER_MANAGER)
                                }
                            }
                        )
                        ShellTab.HOTSPOT -> HotspotScreen(
                            viewModel = viewModel,
                            onBack = { goBack() },
                            initialProfileFilter = pendingHotspotProfileFilter,
                            onProfileFilterConsumed = {
                                pendingHotspotProfileFilter = null
                            }
                        )
                        ShellTab.LOG -> LogScreen(
                            viewModel = viewModel,
                            onBack = { goBack() }
                        )
                        ShellTab.NETWORK -> InterfacesScreen(
                            viewModel = viewModel,
                            onRouterDisconnected = { viewModel.logout() },
                            onBack = { goBack() }
                        )
                        ShellTab.USER_MANAGER -> UserManagerScreen(
                            viewModel = viewModel,
                            onBack = { goBack() },
                            initialCardProfileFilter = pendingUmProfileFilter,
                            onCardFilterConsumed = {
                                pendingUmProfileFilter = null
                            }
                        )
                        ShellTab.DESIGNS -> DesignsScreen(
                            availableUmPackages = userManagerProfiles.map { it.name },
                            availableHotspotProfiles = hotspotProfiles.map { it.name },
                            onBack = { goBack() }
                        )
                        ShellTab.TOOLS -> ToolsScreen(
                            viewModel = viewModel,
                            onBack = { goBack() },
                            initialSubView = pendingToolsView,
                            onInitialSubViewConsumed = {
                                pendingToolsView = ToolsActiveView.MainList
                            },
                            onOpenSettings = { navigateTo(ShellTab.SETTINGS) }
                        )
                        ShellTab.CLOUD -> CloudScreen(
                            viewModel = viewModel,
                            onBack = { goBack() }
                        )
                        ShellTab.OPERATIONS -> OperationsCenterScreen(
                            viewModel = viewModel,
                            onBack = { goBack() }
                        )
                        ShellTab.SETTINGS -> SettingsScreen(
                            viewModel = viewModel,
                            onBack = { goBack() },
                            onOpenTelegram = {
                                pendingToolsView = ToolsActiveView.TelegramConfig
                                navigateTo(ShellTab.TOOLS)
                            },
                            onOpenAiDoctor = {
                                pendingToolsView = ToolsActiveView.AiDoctor
                                navigateTo(ShellTab.TOOLS)
                            },
                            onOpenCloud = { navigateTo(ShellTab.CLOUD) },
                            onOpenDesigns = { navigateTo(ShellTab.DESIGNS) },
                            onOpenLog = { navigateTo(ShellTab.LOG) }
                        )
                    }
                    // Navigation loading indicator: shown while a guarded
                    // destination is opening, labelled with where we are
                    // going; taps are ignored until it lands (navigateTo).
                    pendingTab?.let { target ->
                        val label = HomeNavigationPolicy.transitionLabelAr(
                            currentTab.tab, target.tab,
                        )
                        if (label != null && HomeNavigationPolicy.isLoadingVisible(
                                target.tab, currentTab.tab,
                                HomeNavigationPolicy.MIN_LOADING_VISIBLE_MS - 1,
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .fillMaxWidth()
                                    .statusBarsPadding(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.padding(top = Spacing.sm),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            horizontal = Spacing.md, vertical = Spacing.sm,
                                        ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                        )
                                        Text(
                                            text = label,
                                            fontFamily = CairoFontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme
                                                .onPrimaryContainer,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Header dialogs live inside the same forced Arabic RTL as the screens
    // below them, instead of following the system locale direction.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        // Power Dialog: Reboot or Shutdown Router.
        // Two-step: choosing an action only arms it; execution needs the
        // explicit confirmation button, and while the command is in flight
        // the dialog cannot be dismissed or re-triggered (no double reboot).
        if (showPowerDialog) {
            AlertDialog(
                onDismissRequest = {
                    if (!isPowerActionRunning) {
                        showPowerDialog = false
                        pendingPowerAction = null
                    }
                },
                icon = {
                    Icon(
                        imageVector = Icons.Filled.PowerSettingsNew,
                        contentDescription = null,
                        tint = Brand.error,
                        modifier = Modifier.size(36.dp)
                    )
                },
                title = {
                    Text("التحكم بطاقة الراوتر", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (pendingPowerAction == null) {
                            Text(
                                "اختر الإجراء الذي ترغب بتنفيذه على الراوتر المتصل (${conn?.host ?: "-"}):",
                                fontFamily = CairoFontFamily
                            )
                            Button(
                                onClick = { pendingPowerAction = "reboot" },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Brand.warning),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(imageVector = Icons.Filled.RestartAlt, contentDescription = null)
                                Spacer(modifier = Modifier.width(Spacing.sm))
                                Text("إعادة تشغيل الراوتر (Reboot)", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { pendingPowerAction = "shutdown" },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Brand.error),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(imageVector = Icons.Filled.PowerSettingsNew, contentDescription = null)
                                Spacer(modifier = Modifier.width(Spacing.sm))
                                Text("إيقاف تشغيل الراوتر (Shutdown)", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Text(
                                if (pendingPowerAction == "reboot") {
                                    "تأكيد: ستُعاد تشغيل الراوتر (${conn?.host ?: "-"}) وسينقطع اتصال جميع المستخدمين حتى يكتمل الإقلاع."
                                } else {
                                    "تأكيد: سيُوقف تشغيل الراوتر (${conn?.host ?: "-"}) نهائياً ولن يعود للعمل إلا بتشغيله يدوياً من موقعه."
                                },
                                fontFamily = CairoFontFamily
                            )
                            if (isPowerActionRunning) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Text("جارٍ إرسال الأمر إلى الراوتر…", fontFamily = CairoFontFamily)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    if (pendingPowerAction != null) {
                        Button(
                            onClick = {
                                if (isPowerActionRunning) return@Button
                                isPowerActionRunning = true
                                val onDone = { msg: String ->
                                    isPowerActionRunning = false
                                    showPowerDialog = false
                                    pendingPowerAction = null
                                    actionMessage = msg
                                }
                                if (pendingPowerAction == "reboot") {
                                    viewModel.rebootSystem(onSuccess = onDone, onError = onDone)
                                } else {
                                    viewModel.shutdownSystem(onSuccess = onDone, onError = onDone)
                                }
                            },
                            enabled = !isPowerActionRunning,
                            colors = ButtonDefaults.buttonColors(containerColor = Brand.error)
                        ) {
                            Text(
                                if (pendingPowerAction == "reboot") "نعم، أعد التشغيل" else "نعم، أوقف التشغيل",
                                fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showPowerDialog = false
                            pendingPowerAction = null
                        },
                        enabled = !isPowerActionRunning
                    ) {
                        Text("إلغاء", fontFamily = CairoFontFamily)
                    }
                }
            )
        }

        // Exit Dialog: Disconnect and return to Login
        if (showExitDialog) {
            AlertDialog(
                onDismissRequest = { showExitDialog = false },
                icon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = null,
                        tint = Brand.primary,
                        modifier = Modifier.size(36.dp)
                    )
                },
                title = { Text("تسجيل الخروج", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
                text = {
                    Text("هل تريد قطع الاتصال بالراوتر والعودة إلى شاشة تسجيل الدخول؟", fontFamily = CairoFontFamily)
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (isLoggingOut) return@Button
                            isLoggingOut = true
                            showExitDialog = false
                            viewModel.logout()
                        },
                        enabled = !isLoggingOut,
                        colors = ButtonDefaults.buttonColors(containerColor = Brand.error)
                    ) {
                        Text("تسجيل الخروج", fontFamily = CairoFontFamily)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showExitDialog = false }) {
                        Text("إلغاء", fontFamily = CairoFontFamily)
                    }
                }
            )
        }

        // App Exit Confirmation Dialog
        if (showExitAppDialog) {
            AppExitConfirmationDialog(
                onDismiss = { showExitAppDialog = false }
            )
        }

        // Result Notification Dialog
        actionMessage?.let { msg ->
            AlertDialog(
                onDismissRequest = { actionMessage = null },
                title = { Text("تنبيه النظام", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
                text = { Text(msg, fontFamily = CairoFontFamily) },
                confirmButton = {
                    Button(
                        onClick = { actionMessage = null },
                        colors = ButtonDefaults.buttonColors(containerColor = Brand.primary)
                    ) {
                        Text("حسناً", fontFamily = CairoFontFamily)
                    }
                }
            )
        }
    }
}

/** 48dp header action with a consistent surface; spinner while busy. */
@Composable
private fun HeaderAction(
    icon: ImageVector,
    description: String,
    enabled: Boolean = true,
    showSpinner: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(Radii.sm),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(Radii.sm))
            .clickable(enabled = enabled, role = Role.Button) { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (showSpinner) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = description,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * One bottom-navigation destination. The caller gives it an equal
 * `weight(1f)` slot; the label never wraps (single line, ellipsis) so a
 * narrow phone or a large font scale cannot squeeze an item into a
 * vertical letter stack. Selected state is the icon pill plus the dot;
 * the dot slot is always reserved so heights stay identical.
 */
@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(Radii.md))
            .semantics(mergeDescendants = true) {}
            .selectable(selected = selected, role = Role.Tab) { onClick() }
            .padding(horizontal = 2.dp, vertical = Spacing.xs)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                Color.Transparent
            }
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .size(20.dp)
            )
        }
        Text(
            text = label,
            fontFamily = CairoFontFamily,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            color = if (selected) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(5.dp)
                .clip(CircleShape)
                .background(
                    if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                )
        )
    }
}
