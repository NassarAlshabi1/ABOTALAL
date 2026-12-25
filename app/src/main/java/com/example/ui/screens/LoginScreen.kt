package com.example.ui.screens

import com.example.ui.theme.netCraftColors
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing

import androidx.compose.material.icons.automirrored.filled.Login

import android.app.Activity
import android.content.Context
import android.net.VpnService
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.local.RouterConnection
import com.example.l2tp.L2tpClientConfig
import com.example.l2tp.L2tpPhase
import com.example.l2tp.L2tpStatus
import com.example.l2tp.L2tpStatusRepository
import com.example.l2tp.L2tpVpnService
import com.example.l2tp.parseL2tpEndpoint
import com.example.ui.components.AppExitConfirmationDialog
import com.example.ui.components.SegmentedIpField
import com.example.ui.components.SecretTextField
import com.example.ui.viewmodel.MikroTikViewModel
import com.example.core.security.CryptoManager
import com.example.core.security.RouterOsTls
import com.example.core.security.RouterOsTlsPolicy
import com.example.core.routeros.NetworkUtils
import com.example.ui.theme.Brand

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: MikroTikViewModel,
    onLoginSuccess: () -> Unit
) {
    val savedConnections by viewModel.savedConnections.collectAsStateWithLifecycle()
    val isConnecting by viewModel.isConnecting.collectAsStateWithLifecycle()
    val connectionError by viewModel.connectionError.collectAsStateWithLifecycle()
    val tlsTrustPrompt by viewModel.tlsTrustRequest.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val l2tpStatus by L2tpStatusRepository.state.collectAsStateWithLifecycle()

    // Back button confirmation dialog
    var showExitAppDialog by remember { mutableStateOf(false) }
    BackHandler {
        showExitAppDialog = true
    }

    val context = LocalContext.current
    val detectedGateway = remember { NetworkUtils.getRouterGatewayIp(context) }

    // Active Tab: 0 = بيانات الدخول, 1 = الراوترات المسجلة
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    // Connection Mode: 0 = عنوان IP, 1 = كلاود Cloud, 2 = رابط Domain, 3 = L2TP VPN عن بعد
    var connectionMode by rememberSaveable { mutableIntStateOf(0) }
    // Local access (IP/Cloud/Domain) is kept separate from remote L2TP access.
    var lastLocalMode by rememberSaveable { mutableIntStateOf(0) }

    // Input States
    var routerHost by rememberSaveable { mutableStateOf(detectedGateway) }
    var routerCloudDns by rememberSaveable { mutableStateOf("") }
    var routerDomain by rememberSaveable { mutableStateOf("") }
    // API-SSL 8729 is the default for new connections; plain 8728 requires an
    // explicit blocking warning before any password is sent.
    var routerPort by rememberSaveable { mutableStateOf("8729") }
    var vpnServerLink by rememberSaveable { mutableStateOf("") }
    // The L2TP client runs inside this app. These are the VPN account details,
    // not the RouterOS API credentials used further below.
    var l2tpServer by rememberSaveable { mutableStateOf("") }
    var l2tpPort by rememberSaveable { mutableStateOf("1701") }
    var l2tpPsk by remember { mutableStateOf("") }
    var l2tpUser by rememberSaveable { mutableStateOf("") }
    var l2tpPassword by remember { mutableStateOf("") }
    var l2tpPskVisible by remember { mutableStateOf(false) }
    var l2tpPasswordVisible by remember { mutableStateOf(false) }
    // After the tunnel is active this is the RouterOS API port, not the L2TP transport port.
    // API-SSL is the safest default for remote access; the 8728 chip switches to plain API.
    var vpnPort by rememberSaveable { mutableStateOf("8729") }
    var routerUser by rememberSaveable { mutableStateOf("") }
    var routerPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // Login Options Checkboxes
    var rememberPassword by rememberSaveable { mutableStateOf(true) }
    var isAdvancedOpen by rememberSaveable { mutableStateOf(false) }

    // Advanced fields
    var routerCustomName by rememberSaveable { mutableStateOf("") }
    var useSsl by rememberSaveable { mutableStateOf(true) }

    // Selected router from saved list (default first or null)
    var selectedSavedRouterId by rememberSaveable { mutableStateOf<Int?>(null) }
    // Auto-selecting a saved router must NOT overwrite a manually entered
    // L2TP/Cloud/Domain form. Only an explicit card tap syncs the form.
    var syncFormFromSavedRouter by remember { mutableStateOf(false) }
    LaunchedEffect(savedConnections) {
        val selectedStillExists = savedConnections.any { it.id == selectedSavedRouterId }
        if (savedConnections.isNotEmpty() && !selectedStillExists) {
            selectedSavedRouterId = savedConnections.first().id
        }
    }

    // Keep the manual form in sync with the selected saved router so the bottom
    // "تسجيل الدخول" button, the card "تسجيل" button and "اختبار الاتصال" all
    // target the same host/port/credentials the user sees on screen.
    LaunchedEffect(selectedSavedRouterId, syncFormFromSavedRouter) {
        if (!syncFormFromSavedRouter) return@LaunchedEffect
        syncFormFromSavedRouter = false
        val conn = savedConnections.firstOrNull { it.id == selectedSavedRouterId } ?: return@LaunchedEffect
        // A saved router always stores a direct host/port, so selecting one must
        // leave L2TP/Cloud/Domain modes; otherwise login would target a stale field.
        connectionMode = 0
        lastLocalMode = 0
        routerHost = conn.host
        routerPort = conn.port.toString()
        routerCustomName = conn.name
        routerUser = conn.username
        routerPassword = conn.password
        useSsl = conn.useSsl
        rememberPassword = conn.password.isNotEmpty() || conn.passwordDecryptFailed
    }

    // Dialogs & Feedback
    var showAccountIdDialog by remember { mutableStateOf(false) }
    var testResultDialog by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    // Login errors used to be rendered only at the top of the form's LazyColumn.
    // In L2TP mode the user is usually scrolled far below it, so a failed login
    // looked like "nothing happened". Surface the same message in a dialog.
    var loginErrorDialog by remember { mutableStateOf<String?>(null) }
    var pendingClearPin by remember { mutableStateOf<Pair<String, Int>?>(null) }
    LaunchedEffect(connectionError) {
        if (!connectionError.isNullOrBlank()) loginErrorDialog = connectionError
    }
    var isTestingConnection by remember { mutableStateOf(false) }
    var showAddRouterDialog by remember { mutableStateOf(false) }
    // Blocking plain-API warning: holds the pending connect/test action until
    // the user explicitly accepts sending the password unencrypted.
    var pendingPlainAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    fun guardedPlain(ssl: Boolean, action: () -> Unit) {
        if (ssl) action() else pendingPlainAction = action
    }

    // The SSL switch and the standard ports move together; a custom port is
    // left as typed and only its encryption changes.
    fun applyUseSsl(enabled: Boolean) {
        useSsl = enabled
        if (connectionMode == 3) {
            if (enabled && vpnPort == "8728") vpnPort = "8729"
            if (!enabled && vpnPort == "8729") vpnPort = "8728"
        } else {
            if (enabled && routerPort == "8728") routerPort = "8729"
            if (!enabled && routerPort == "8729") routerPort = "8728"
        }
    }
    var deleteConfirmRouter by remember { mutableStateOf<RouterConnection?>(null) }
    var showBackupRestoreDialog by remember { mutableStateOf(false) }

    // ---------------------------------------------------------------- in-app L2TP client
    val l2tpPrefs = remember { context.getSharedPreferences("l2tp_prefs", Context.MODE_PRIVATE) }
    LaunchedEffect(Unit) {
        // Secrets are remember-only (never in the saved-state bundle), so
        // after rotation the server field survives but secrets are empty:
        // reload them from encrypted storage instead of letting a later
        // save overwrite them with blanks.
        if (l2tpServer.isBlank()) {
            l2tpServer = l2tpPrefs.getString("server", "").orEmpty()
            l2tpPort = l2tpPrefs.getString("port", "1701").orEmpty().ifBlank { "1701" }
            l2tpUser = l2tpPrefs.getString("user", "").orEmpty()
        }
        if (l2tpPsk.isBlank()) {
            l2tpPsk = CryptoManager.decrypt(l2tpPrefs.getString("psk", ""))
        }
        if (l2tpPassword.isBlank()) {
            l2tpPassword = CryptoManager.decrypt(l2tpPrefs.getString("password", ""))
        }
    }

    fun saveL2tpSettings() {
        val encryptedPsk = CryptoManager.encrypt(l2tpPsk)
        val encryptedPassword = CryptoManager.encrypt(l2tpPassword)
        if ((l2tpPsk.isNotBlank() && encryptedPsk == null) ||
            (l2tpPassword.isNotBlank() && encryptedPassword == null)
        ) {
            loginErrorDialog = "تعذر تشفير إعدادات L2TP على هذا الجهاز، لذلك لم تُحفظ."
            return
        }
        l2tpPrefs.edit()
            .putString("server", l2tpServer.trim())
            .putString("port", l2tpPort.trim())
            .putString("user", l2tpUser.trim())
            .putString("psk", encryptedPsk.orEmpty())
            .putString("password", encryptedPassword.orEmpty())
            .apply()
        testResultDialog = Pair(true, "تم حفظ إعدادات L2TP على هذا الجهاز.")
    }

    var pendingL2tpConfig by remember { mutableStateOf<L2tpClientConfig?>(null) }
    val vpnConsentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val config = pendingL2tpConfig
        pendingL2tpConfig = null
        if (result.resultCode == Activity.RESULT_OK && config != null) {
            runCatching { L2tpVpnService.start(context, config) }
                .onFailure {
                    loginErrorDialog = "تعذر بدء خدمة VPN: ${it.localizedMessage ?: "خطأ غير معروف"}"
                }
        } else {
            loginErrorDialog = "لم يُمنح إذن إنشاء نفق VPN. لا يمكن الاتصال بـ L2TP بدونه."
        }
    }

    fun beginL2tpTunnel(config: L2tpClientConfig) {
        val consent = try {
            VpnService.prepare(context)
        } catch (e: Exception) {
            loginErrorDialog = "تعذر بدء طلب إذن VPN: ${e.localizedMessage ?: "خطأ غير معروف"}"
            return
        }
        if (consent == null) {
            runCatching { L2tpVpnService.start(context, config) }
                .onFailure {
                    loginErrorDialog = "تعذر بدء خدمة VPN: ${it.localizedMessage ?: "خطأ غير معروف"}"
                }
        } else {
            pendingL2tpConfig = config
            vpnConsentLauncher.launch(consent)
        }
    }

    fun buildL2tpConfig(): L2tpClientConfig? {
        val endpoint = parseL2tpEndpoint(
            l2tpServer,
            l2tpPort.toIntOrNull() ?: L2tpClientConfig.DEFAULT_L2TP_PORT,
        )
        if (endpoint == null) {
            loginErrorDialog = "أدخل عنوان خادم L2TP صحيحًا، مثل ath.vpnbersama.us أو ath.vpnbersama.us:1701."
            return null
        }
        if (l2tpPsk.isBlank()) {
            loginErrorDialog = "أدخل مفتاح IPsec PSK. التطبيق يدعم حاليًا L2TP/IPsec PSK."
            return null
        }
        if (l2tpUser.isBlank()) {
            loginErrorDialog = "أدخل اسم مستخدم VPN (حساب L2TP)."
            return null
        }
        if (l2tpPassword.isBlank()) {
            loginErrorDialog = "أدخل كلمة مرور VPN (حساب L2TP)."
            return null
        }
        return L2tpClientConfig(
            host = endpoint.host,
            port = endpoint.port,
            presharedKey = l2tpPsk,
            username = l2tpUser.trim(),
            password = l2tpPassword,
            displayName = routerCustomName.ifBlank { "L2TP" },
        )
    }

    fun ensureL2tpReady(): Boolean {
        if (connectionMode != 3) return true
        if (l2tpStatus.isConnected) return true
        loginErrorDialog = when (l2tpStatus.phase) {
            L2tpPhase.CONNECTING ->
                "نفق L2TP قيد الاتصال الآن. انتظر حتى تظهر حالة «متصل» ثم أعد المحاولة."
            L2tpPhase.DISCONNECTING ->
                "نفق L2TP قيد الإيقاف. انتظر قليلًا ثم أعد المحاولة."
            L2tpPhase.FAILED ->
                "فشل نفق L2TP:\n${l2tpStatus.detail ?: "خطأ غير معروف"}"
            else ->
                "شغّل نفق L2TP أولًا من زر «تشغيل نفق L2TP» أعلاه."
        }
        return false
    }

    var lastAutoPeer by remember { mutableStateOf("") }
    LaunchedEffect(connectionMode, l2tpStatus.phase, l2tpStatus.peerAddress) {
        if (connectionMode == 3 && l2tpStatus.isConnected) {
            val peer = l2tpStatus.peerAddress.orEmpty()
            if (peer.isNotBlank() && (vpnServerLink.isBlank() || vpnServerLink == lastAutoPeer)) {
                vpnServerLink = peer
                lastAutoPeer = peer
            }
        }
    }

    // Resolves the active connection-mode inputs into (host, port) shared by
    // the "اختبار الاتصال" and "تسجيل الدخول" buttons on both tabs.
    fun resolveTarget(): Pair<String, Int> {
        val targetRaw = when (connectionMode) {
            0 -> routerHost.trim()
            1 -> {
                val raw = routerCloudDns.trim()
                if (raw.isNotEmpty() && !raw.contains(".") && !raw.contains(":")) {
                    "$raw.sn.mynetname.net"
                } else {
                    raw
                }
            }
            3 -> vpnServerLink.trim().ifBlank { l2tpStatus.peerAddress.orEmpty() }
            else -> routerDomain.trim()
        }
        val (cleanHostStr, parsedPort) = NetworkUtils.cleanHost(targetRaw)
        val portField = if (connectionMode == 3) vpnPort else routerPort
        // The L2TP client runs in this app. Login still speaks RouterOS API
        // through the active tunnel; the target is normally the tunnel peer.
        val defaultPort = 8729
        // An explicit port in the entered URL wins for every mode. If no
        // port is embedded, use the selected field.
        val resolvedPort = parsedPort ?: (portField.toIntOrNull() ?: defaultPort)
        return Pair(cleanHostStr, resolvedPort)
    }

    fun connectionDisplayName(host: String): String = routerCustomName.ifBlank {
        if (connectionMode == 3) "VPN $host" else "راوتر $host"
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                // Top Header Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(elevation = 8.dp),
                    color = Color.Transparent
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Brand.primary, // Deep Teal
                                        Color(0xFF167C80)
                                    )
                                )
                            )
                            .statusBarsPadding()
                            .padding(horizontal = Spacing.lg, vertical = Spacing.md)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left: Router emblem button
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.15f),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Router,
                                        contentDescription = "Router",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            // Center: App Title
                            Text(
                                text = "NetCraft",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )

                            // Right: Controls Row
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                            ) {
                                // Dark / Light Mode Toggle Button (Default is Light)
                                IconButton(
                                    onClick = { viewModel.toggleDarkMode() },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                        contentDescription = if (isDarkMode) "الوضع النهاري" else "الوضع الليلي",
                                        tint = if (isDarkMode) Color(0xFFFBBF24) else Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // Version Pill Badge
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "v${BuildConfig.VERSION_NAME}",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = Spacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Spacer(modifier = Modifier.height(14.dp))

                    // Top Tab Selector: [بيانات الدخول ➔] | [الراوترات المسجلة 📶]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Radii.md))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(Spacing.xs)
                    ) {
                        // Tab 0: بيانات الدخول
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(role = androidx.compose.ui.semantics.Role.Button) { selectedTab = 0 },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedTab == 0) MaterialTheme.colorScheme.primary else Color.Transparent,
                            shadowElevation = if (selectedTab == 0) 3.dp else 0.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "بيانات الدخول",
                                    color = if (selectedTab == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 14.sp,
                                    fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Login,
                                    contentDescription = null,
                                    tint = if (selectedTab == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // Tab 1: الراوترات المسجلة
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(role = androidx.compose.ui.semantics.Role.Button) { selectedTab = 1 },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedTab == 1) MaterialTheme.colorScheme.primary else Color.Transparent,
                            shadowElevation = if (selectedTab == 1) 3.dp else 0.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "الراوترات المسجلة",
                                    color = if (selectedTab == 1) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 14.sp,
                                    fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Filled.Wifi,
                                    contentDescription = null,
                                    tint = if (selectedTab == 1) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Error Alert Banner
                    if (!connectionError.isNullOrBlank()) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = Spacing.md),
                            shape = RoundedCornerShape(Radii.md),
                            color = Brand.errorContainer,
                            border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(Brand.error, Color(0xFFF87171))))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ErrorOutline,
                                    contentDescription = "Error",
                                    tint = netCraftColors().error,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(Spacing.md))
                                Text(
                                    text = connectionError ?: "",
                                    color = Brand.onErrorContainer,
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { viewModel.clearConnectionError() },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "إغلاق",
                                        tint = netCraftColors().error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // TAB 0: بيانات الدخول (Screenshots 3)
                if (selectedTab == 0) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(Spacing.lg)) {
                                // Access layer: local network vs remote L2TP tunnel
                                Text(
                                    text = "نوع الوصول",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(bottom = Spacing.xs)
                                )
                                Text(
                                    text = "الإصدار المدعوم: RouterOS v6 (6.x) فقط — تم التحقق على 6.49.21",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = Spacing.sm)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                ) {
                                    AccessModeOption(
                                        selected = connectionMode != 3,
                                        icon = Icons.Filled.Lan,
                                        title = "دخول مباشر",
                                        subtitle = "IP / كلاود / دومين",
                                        onClick = { connectionMode = lastLocalMode }
                                    )
                                    AccessModeOption(
                                        selected = connectionMode == 3,
                                        icon = Icons.Filled.VpnKey,
                                        title = "L2TP عن بعد",
                                        subtitle = "نفق L2TP داخل التطبيق",
                                        onClick = { connectionMode = 3 }
                                    )
                                }

                                Spacer(modifier = Modifier.height(Spacing.md))

                                if (connectionMode != 3) {
                                    Text(
                                        text = when (connectionMode) { 1 -> "اسم MikroTik Cloud DDNS"; 2 -> "دومين الراوتر"; else -> "عنوان IP الراوتر على الشبكة المحلية" },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        LocalModeChip(
                                            selected = connectionMode == 0,
                                            icon = Icons.Filled.Language,
                                            label = "عنوان IP",
                                            onClick = { connectionMode = 0; lastLocalMode = 0 }
                                        )
                                        LocalModeChip(
                                            selected = connectionMode == 1,
                                            icon = Icons.Filled.Cloud,
                                            label = "كلاود",
                                            onClick = { connectionMode = 1; lastLocalMode = 1 }
                                        )
                                        LocalModeChip(
                                            selected = connectionMode == 2,
                                            icon = Icons.Filled.Dns,
                                            label = "رابط دومين",
                                            onClick = { connectionMode = 2; lastLocalMode = 2 }
                                        )
                                    }
                                }

                                when (connectionMode) {
                                    0 -> {
                                        // 1. IP Mode: Segmented IP Input + Port
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 6.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "عنوان الآي بي للراوتر",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )

                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = if (detectedGateway.isNotBlank()) netCraftColors().successContainer else netCraftColors().warningContainer,
                                                    modifier = Modifier.clickable(enabled = detectedGateway.isNotBlank(), role = androidx.compose.ui.semantics.Role.Button) { routerHost = detectedGateway }
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 3.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(6.dp)
                                                                .clip(CircleShape)
                                                                .background(if (detectedGateway.isNotBlank()) netCraftColors().success else netCraftColors().warning)
                                                        )
                                                        Text(
                                                            text = if (detectedGateway.isNotBlank()) "بوابة الراوتر: $detectedGateway ⚡" else "لم تُكتشف بوابة تلقائياً",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (detectedGateway.isNotBlank()) netCraftColors().onSuccessContainer else netCraftColors().onWarningContainer
                                                        )
                                                    }
                                                }
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // Port Input (بورت)
                                                OutlinedTextField(
                                                    value = routerPort,
                                                    onValueChange = { value ->
                                                        routerPort = com.example.domain.cards.CardCreationOptions.normalizeDigits(value).filter { it.isDigit() }.take(5)
                                                        useSsl = sslForTypedPort(routerPort, useSsl)
                                                    },
                                                    label = { Text("بورت") },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    modifier = Modifier.width(82.dp),
                                                    shape = RoundedCornerShape(12.dp),
                                                    singleLine = true
                                                )

                                                // Segmented IP Field (4 Octets with dot separators)
                                                SegmentedIpField(
                                                    ipAddress = routerHost,
                                                    onIpChange = { routerHost = it },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                    1 -> {
                                        // 2. Cloud Mode: Cloud DDNS / Serial Input + Port
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // Port Input (بورت)
                                                OutlinedTextField(
                                                    value = routerPort,
                                                    onValueChange = { value ->
                                                        routerPort = com.example.domain.cards.CardCreationOptions.normalizeDigits(value).filter { it.isDigit() }.take(5)
                                                        useSsl = sslForTypedPort(routerPort, useSsl)
                                                    },
                                                    label = { Text("بورت") },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    modifier = Modifier.width(82.dp),
                                                    shape = RoundedCornerShape(12.dp),
                                                    singleLine = true
                                                )

                                                // Cloud DNS / Serial Input
                                                OutlinedTextField(
                                                    value = routerCloudDns,
                                                    onValueChange = { routerCloudDns = it },
                                                    label = { Text("كلاود DDNS أو سيريال الراوتر") },
                                                    singleLine = true,
                                                    placeholder = { Text("e.g. 4f8205f2a1b3.sn.mynetname.net") },
                                                    leadingIcon = {
                                                        Icon(
                                                            imageVector = Icons.Filled.Cloud,
                                                            contentDescription = "Cloud",
                                                            tint = netCraftColors().primary
                                                        )
                                                    },
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(12.dp),
                                                )
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = Spacing.xs),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "اسم DDNS من MikroTik Cloud يشير إلى راوترك؛ الاتصال مباشر إليه، والتشفير فقط مع API-SSL (8729)",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                if (routerCloudDns.isNotBlank() && !routerCloudDns.contains(".")) {
                                                    Surface(
                                                        shape = RoundedCornerShape(Radii.xs),
                                                        color = Brand.successContainer,
                                                        modifier = Modifier.clickable(role = androidx.compose.ui.semantics.Role.Button) {
                                                            routerCloudDns = "${routerCloudDns.trim()}.sn.mynetname.net"
                                                        }
                                                    ) {
                                                        Text(
                                                            text = "+ إضافة .sn.mynetname.net",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Brand.onSuccessContainer,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    2 -> {
                                        // 3. Domain Mode: Domain/URL Input + Port
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // Port Input (بورت)
                                                OutlinedTextField(
                                                    value = routerPort,
                                                    onValueChange = { value ->
                                                        routerPort = com.example.domain.cards.CardCreationOptions.normalizeDigits(value).filter { it.isDigit() }.take(5)
                                                        useSsl = sslForTypedPort(routerPort, useSsl)
                                                    },
                                                    label = { Text("بورت") },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    modifier = Modifier.width(82.dp),
                                                    shape = RoundedCornerShape(12.dp),
                                                    singleLine = true
                                                )

                                                // Domain Input (رابط الدومين)
                                                OutlinedTextField(
                                                    value = routerDomain,
                                                    onValueChange = { routerDomain = it },
                                                    label = { Text("رابط الدومين / السيرفر") },
                                                    singleLine = true,
                                                    placeholder = { Text("example.sn.mynetname.net") },
                                                    leadingIcon = {
                                                        Icon(
                                                            imageVector = Icons.Filled.Dns,
                                                            contentDescription = "Domain",
                                                            tint = netCraftColors().primary
                                                        )
                                                    },
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(12.dp),
                                                )
                                            }
                                            Text(
                                                text = "يدعم دومينات MikroTik Cloud DDNS ومنفذ API فقط (لا WebFig)",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(top = Spacing.xs, start = Spacing.xs)
                                            )
                                        }
                                    }
                                    3 -> {
                                        // 4. L2TP client running inside this app
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                OutlinedTextField(
                                                    value = l2tpServer,
                                                    onValueChange = { l2tpServer = it },
                                                    label = { Text("خادم L2TP") },
                                                    singleLine = true,
                                                    placeholder = { Text("ath.vpnbersama.us") },
                                                    supportingText = {
                                                        Text("يمكن إضافة المنفذ: ath.vpnbersama.us:13196", fontSize = 11.sp)
                                                    },
                                                    leadingIcon = {
                                                        Icon(
                                                            imageVector = Icons.Filled.VpnKey,
                                                            contentDescription = "L2TP",
                                                            tint = netCraftColors().primary
                                                        )
                                                    },
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(12.dp),
                                                )
                                                OutlinedTextField(
                                                    value = l2tpPort,
                                                    onValueChange = { value ->
                                                        l2tpPort = value.filter { it.isDigit() }.take(5)
                                                    },
                                                    label = { Text("منفذ L2TP") },
                                                    supportingText = { Text("داخل IPsec عادة 1701", fontSize = 11.sp) },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    modifier = Modifier.width(96.dp),
                                                    shape = RoundedCornerShape(12.dp),
                                                    singleLine = true
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(Spacing.sm))

                                            OutlinedTextField(
                                                value = l2tpPsk,
                                                onValueChange = { l2tpPsk = it },
                                                label = { Text("مفتاح IPsec PSK") },
                                                singleLine = true,
                                                placeholder = { Text("المفتاح المشترك من مزود VPN") },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Filled.Lock,
                                                        contentDescription = null,
                                                        tint = netCraftColors().primary
                                                    )
                                                },
                                                trailingIcon = {
                                                    IconButton(onClick = { l2tpPskVisible = !l2tpPskVisible }) {
                                                        Icon(
                                                            imageVector = if (l2tpPskVisible) Icons.Filled.VisibilityOff
                                                            else Icons.Filled.Visibility,
                                                            contentDescription = "إظهار مفتاح PSK"
                                                        )
                                                    }
                                                },
                                                visualTransformation = if (l2tpPskVisible) VisualTransformation.None
                                                else PasswordVisualTransformation(),
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(12.dp),
                                            )

                                            Spacer(modifier = Modifier.height(Spacing.sm))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                            ) {
                                                OutlinedTextField(
                                                    value = l2tpUser,
                                                    onValueChange = { l2tpUser = it },
                                                    label = { Text("مستخدم VPN") },
                                                    singleLine = true,
                                                    leadingIcon = {
                                                        Icon(
                                                            imageVector = Icons.Filled.Person,
                                                            contentDescription = null,
                                                            tint = netCraftColors().primary
                                                        )
                                                    },
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(12.dp),
                                                )
                                                OutlinedTextField(
                                                    value = l2tpPassword,
                                                    onValueChange = { l2tpPassword = it },
                                                    label = { Text("كلمة مرور VPN") },
                                                    singleLine = true,
                                                    trailingIcon = {
                                                        IconButton(onClick = { l2tpPasswordVisible = !l2tpPasswordVisible }) {
                                                            Icon(
                                                                imageVector = if (l2tpPasswordVisible) Icons.Filled.VisibilityOff
                                                                else Icons.Filled.Visibility,
                                                                contentDescription = "إظهار كلمة مرور VPN"
                                                            )
                                                        }
                                                    },
                                                    visualTransformation = if (l2tpPasswordVisible) VisualTransformation.None
                                                    else PasswordVisualTransformation(),
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(12.dp),
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            L2tpStatusCard(l2tpStatus)

                                            Spacer(modifier = Modifier.height(10.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                            ) {
                                                Button(
                                                    onClick = {
                                                        if (l2tpStatus.isConnected || l2tpStatus.isBusy) {
                                                            L2tpVpnService.stop(context)
                                                        } else {
                                                            buildL2tpConfig()?.let { beginL2tpTunnel(it) }
                                                        }
                                                    },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp),
                                                    shape = RoundedCornerShape(12.dp),
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = if (l2tpStatus.isConnected || l2tpStatus.isBusy)
                                                            netCraftColors().error else MaterialTheme.colorScheme.primary,
                                                        contentColor = Color.White
                                                    )
                                                ) {
                                                    Icon(
                                                        imageVector = if (l2tpStatus.isConnected || l2tpStatus.isBusy)
                                                            Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = if (l2tpStatus.isConnected || l2tpStatus.isBusy)
                                                            "إيقاف نفق L2TP" else "تشغيل نفق L2TP",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1, overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                OutlinedButton(
                                                    onClick = { saveL2tpSettings() },
                                                    modifier = Modifier
                                                        .width(92.dp)
                                                        .height(48.dp),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Save,
                                                        contentDescription = "حفظ",
                                                        modifier = Modifier.size(17.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(Spacing.xs))
                                                    Text(text = "حفظ", fontSize = 12.sp)
                                                }
                                            }

                                            Text(
                                                text = "التطبيق ينشئ النفق بنفسه عبر خدمة VPN في أندرويد، ثم يسجل الدخول إلى RouterOS من خلاله. تنبيه: أثناء تشغيل النفق تمر كل حركة هاتفك عبر مزوّد VPN هذا، لا حركة التطبيق فقط. يستخدم هذا الإصدار L2TP/IPsec PSK؛ إن كان حسابك L2TP بدون IPsec فلن يتصل.",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(top = 6.dp, start = Spacing.xs)
                                            )

                                            Spacer(modifier = Modifier.height(Spacing.md))

                                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                            Text(
                                                text = "بعد نجاح النفق: عنوان RouterOS API",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(top = 10.dp, bottom = 6.dp)
                                            )

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                OutlinedTextField(
                                                    value = vpnServerLink,
                                                    onValueChange = { vpnServerLink = it },
                                                    label = { Text("عنوان الراوتر داخل النفق (اختياري)") },
                                                    singleLine = true,
                                                    placeholder = {
                                                        Text(
                                                            l2tpStatus.peerAddress
                                                                ?: "يُملأ تلقائيًا من بوابة L2TP"
                                                        )
                                                    },
                                                    supportingText = {
                                                        val peer = l2tpStatus.peerAddress
                                                        Text(
                                                            if (l2tpStatus.isConnected && !peer.isNullOrBlank())
                                                                "بوابة النفق: $peer — يمكنك تعديل العنوان يدويًا."
                                                            else
                                                                "اتركه فارغًا ليُستخدم عنوان بوابة L2TP بعد الاتصال.",
                                                            fontSize = 11.sp
                                                        )
                                                    },
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(12.dp),
                                                )
                                                OutlinedTextField(
                                                    value = vpnPort,
                                                    onValueChange = { value ->
                                                        vpnPort = com.example.domain.cards.CardCreationOptions.normalizeDigits(value).filter { it.isDigit() }.take(5)
                                                        useSsl = sslForTypedPort(vpnPort, useSsl)
                                                    },
                                                    label = { Text("منفذ API") },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    modifier = Modifier.width(82.dp),
                                                    shape = RoundedCornerShape(12.dp),
                                                    singleLine = true
                                                )
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 2.dp),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                listOf("API 8728" to "8728", "API-SSL 8729" to "8729")
                                                    .forEach { (chipLabel, chipPort) ->
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = if (vpnPort == chipPort) MaterialTheme.colorScheme.primary
                                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                                        modifier = Modifier.clickable(role = androidx.compose.ui.semantics.Role.Button) {
                                                            vpnPort = chipPort
                                                            useSsl = chipPort == "8729"
                                                        }
                                                    ) {
                                                        Text(
                                                            text = chipLabel,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (vpnPort == chipPort) MaterialTheme.colorScheme.onPrimary
                                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 3.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            if (vpnPort == "13196" || vpnServerLink.contains(":13196")) {
                                                Surface(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(top = Spacing.sm),
                                                    shape = RoundedCornerShape(Radii.sm),
                                                    color = netCraftColors().warningContainer,
                                                    border = BorderStroke(1.dp, netCraftColors().warning)
                                                ) {
                                                    Text(
                                                        text = "تنبيه: المنفذ 13196 على ath.vpnbersama.us هو WebFig (HTTP) وليس RouterOS API. استخدم 8728، أو 8729 مع SSL.",
                                                        fontSize = 11.sp,
                                                        color = netCraftColors().onWarningContainer,
                                                        modifier = Modifier.padding(10.dp)
                                                    )
                                                }
                                            }

                                            if (!l2tpStatus.isConnected) {
                                                Text(
                                                    text = "شغّل نفق L2TP أولًا، ثم اضغط «اختبار الاتصال» أو «تسجيل الدخول». إذا تعذر الوصول إلى الراوتر، أدخل عنوانه داخل النفق يدويًا.",
                                                    fontSize = 11.sp,
                                                    color = netCraftColors().onWarningContainer,
                                                    modifier = Modifier.padding(top = 6.dp, start = Spacing.xs)
                                                )
                                            }

                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = Spacing.sm),
                                                shape = RoundedCornerShape(Radii.sm),
                                                color = netCraftColors().warningContainer,
                                                border = BorderStroke(1.dp, netCraftColors().warning)
                                            ) {
                                                Text(
                                                    text = "مهم: اسم المستخدم وكلمة المرور في الأسفل هما حساب RouterOS (مثل admin)، وليسا حساب خدمة VPN. حساب VPN يُدخل في الحقول أعلاه فقط.",
                                                    fontSize = 11.sp,
                                                    color = netCraftColors().onWarningContainer,
                                                    modifier = Modifier.padding(10.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(Spacing.md))

                                // Username Input (اسم المستخدم)
                                OutlinedTextField(
                                    value = routerUser,
                                    onValueChange = { routerUser = it },
                                    label = { Text("اسم المستخدم") },
                                    singleLine = true,
                                    placeholder = { Text("أدخل اسم المستخدم للراوتر") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.Person,
                                            contentDescription = "Username",
                                            tint = netCraftColors().primary
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                )

                                Spacer(modifier = Modifier.height(Spacing.md))

                                // Password Input (كلمة المرور)
                                OutlinedTextField(
                                    value = routerPassword,
                                    onValueChange = { routerPassword = it },
                                    label = { Text("كلمة المرور") },
                                    singleLine = true,
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = null,
                                            tint = netCraftColors().primary
                                        )
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                            Icon(
                                                imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                                contentDescription = if (passwordVisible) "إخفاء كلمة المرور" else "إظهار كلمة المرور"
                                            )
                                        }
                                    },
                                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                )

                                Spacer(modifier = Modifier.height(Spacing.lg))

                                // 3 Action Buttons Row: [معرف حسابي] [اختبار الاتصال] [تسجيل الدخول]
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                ) {
                                    // معرف حسابي
                                    OutlinedButton(
                                        onClick = { showAccountIdDialog = true },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(text = "لا حساب ولا ترخيص", fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }

                                    // اختبار الاتصال
                                    OutlinedButton(
                                        onClick = {
                                            if (!ensureL2tpReady()) return@OutlinedButton
                                            val (cleanHostStr, p) = resolveTarget()
                                            if (cleanHostStr.isBlank()) {
                                                loginErrorDialog = when (connectionMode) {
                                                    0 -> "أدخل عنوان IP للراوتر أولاً."
                                                    1 -> "أدخل اسم MikroTik Cloud DDNS أولاً."
                                                    3 -> "أدخل عنوان الراوتر داخل النفق في قسم «بعد نجاح النفق» أولاً."
                                                    else -> "أدخل دومين الراوتر أولاً."
                                                }
                                                return@OutlinedButton
                                            }
                                            if (p !in 1..65535) {
                                                loginErrorDialog = "المنفذ غير صالح؛ أدخل رقماً بين 1 و65535 (API-SSL عادة 8729)."
                                                return@OutlinedButton
                                            }
                                            NetworkUtils.validateHost(cleanHostStr)?.let { hostError ->
                                                loginErrorDialog = hostError
                                                return@OutlinedButton
                                            }
                                            if (routerUser.isBlank()) {
                                                loginErrorDialog = "أدخل اسم مستخدم RouterOS أولاً."
                                                return@OutlinedButton
                                            }
                                            val effectiveSsl = sslForTypedPort(p.toString(), useSsl)
                                            guardedPlain(effectiveSsl) {
                                                isTestingConnection = true
                                            viewModel.testConnection(
                                                cleanHostStr,
                                                p,
                                                routerUser.trim(),
                                                routerPassword,
                                                effectiveSsl
                                            ) { ok, msg ->
                                                isTestingConnection = false
                                                testResultDialog = Pair(ok, msg)
                                            }
                                            }
                                        },
                                        modifier = Modifier.weight(1.1f),
                                        shape = RoundedCornerShape(12.dp),
                                        enabled = !isTestingConnection && !isConnecting
                                    ) {
                                        if (isTestingConnection) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                        } else {
                                            Text(text = "اختبار الاتصال", fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }

                                    // تسجيل الدخول (Primary Teal Button)
                                    Button(
                                        onClick = {
                                            if (!ensureL2tpReady()) return@Button
                                            val (cleanHostStr, p) = resolveTarget()
                                            if (cleanHostStr.isBlank()) {
                                                loginErrorDialog = when (connectionMode) {
                                                    0 -> "أدخل عنوان IP للراوتر أولاً."
                                                    1 -> "أدخل اسم MikroTik Cloud DDNS أولاً."
                                                    3 -> "أدخل عنوان الراوتر داخل النفق في قسم «بعد نجاح النفق» أولاً."
                                                    else -> "أدخل دومين الراوتر أولاً."
                                                }
                                                return@Button
                                            }
                                            if (p !in 1..65535) {
                                                loginErrorDialog = "المنفذ غير صالح؛ أدخل رقماً بين 1 و65535 (API-SSL عادة 8729)."
                                                return@Button
                                            }
                                            NetworkUtils.validateHost(cleanHostStr)?.let { hostError ->
                                                loginErrorDialog = hostError
                                                return@Button
                                            }
                                            if (routerUser.isBlank()) {
                                                loginErrorDialog = "أدخل اسم مستخدم RouterOS أولاً."
                                                return@Button
                                            }
                                            val name = connectionDisplayName(cleanHostStr)
                                            val effectiveSsl = sslForTypedPort(p.toString(), useSsl)
                                            guardedPlain(effectiveSsl) {
                                                viewModel.connectManualRouter(
                                                name = name,
                                                host = cleanHostStr,
                                                port = p,
                                                username = routerUser.trim(),
                                                password = routerPassword,
                                                useSsl = effectiveSsl,
                                                rememberPassword = rememberPassword,
                                                onSuccess = { onLoginSuccess() }
                                                )
                                            }
                                        },
                                        modifier = Modifier.weight(1.2f),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        enabled = !isConnecting && !isTestingConnection
                                    ) {
                                        if (isConnecting) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Text(
                                                text = "تسجيل الدخول",
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1, overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // خيارات الدخول ⚙ Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(Spacing.lg)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "خيارات الدخول ⚙",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Spacer(modifier = Modifier.height(Spacing.sm))

                                // Checkbox: تذكر كلمة المرور
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(role = androidx.compose.ui.semantics.Role.Button) { rememberPassword = !rememberPassword }
                                        .padding(vertical = Spacing.xs),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = rememberPassword,
                                        onCheckedChange = { rememberPassword = it }
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "تذكّر كلمة المرور (تُحفظ مشفّرة على هذا الجهاز)",
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Text(
                                    text = if (rememberPassword) {
                                        "عند الدخول الناجح ستُحفظ كلمة المرور مشفّرة (AES-GCM بمفتاح Android Keystore)، لا كنص مكشوف."
                                    } else {
                                        "لن تُحفظ كلمة المرور، وستُحذف أي كلمة مرور محفوظة لهذا الراوتر بعد دخول ناجح."
                                    },
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 48.dp, bottom = Spacing.xs)
                                )

                                // Switch: متقدم
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = Spacing.sm),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "خيارات متقدمة (SSL، اسم الراوتر)",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Switch(
                                        checked = isAdvancedOpen,
                                        onCheckedChange = { isAdvancedOpen = it }
                                    )
                                }

                                AnimatedVisibility(visible = isAdvancedOpen) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 10.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = routerCustomName,
                                            onValueChange = { routerCustomName = it },
                                            label = { Text("اسم الراوتر (اختياري)") },
                                            singleLine = true,
                                            placeholder = { Text("راوتر الفرع الرئيسي") },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(Radii.sm)
                                        )

                                        Spacer(modifier = Modifier.height(Spacing.sm))

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(role = androidx.compose.ui.semantics.Role.Button) { applyUseSsl(!useSsl) }
                                        ) {
                                            Checkbox(
                                                checked = useSsl,
                                                onCheckedChange = { enabled -> applyUseSsl(enabled) }
                                            )
                                            Text(
                                                "تشفير SSL (كتابة 8729 تفعّله و8728 تطفئه؛ المنفذ المخصص يحترم هذا المفتاح)",
                                                fontSize = 12.sp
                                            )
                                        }

                                        // Shown even with SSL off: a pin saved
                                        // earlier must stay clearable, and
                                        // clearing is confirmed because the
                                        // next SSL connect becomes first-use
                                        // trust again.
                                        run {
                                            TextButton(
                                                onClick = {
                                                    val (sslHost, sslPort) = resolveTarget()
                                                    if (sslHost.isBlank()) {
                                                        loginErrorDialog = "أدخل عنوان الراوتر أولًا ثم امسح شهادة SSL."
                                                    } else {
                                                        // Pins are keyed by the SSL
                                                        // port actually connected to:
                                                        // with SSL off the field shows
                                                        // 8728, whose pin does not
                                                        // exist; target 8729 instead
                                                        // of reporting a false clear.
                                                        val pinPort = if (!useSsl && sslPort == 8728) 8729 else sslPort
                                                        pendingClearPin = sslHost to pinPort
                                                    }
                                                },
                                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                                            ) {
                                                Text("مسح شهادة SSL المحفوظة", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 1: الراوترات المسجلة (Screenshot 4)
                if (selectedTab == 1) {
                    item {
                        // Header with Add and Refresh icons
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "الراوترات المسجلة",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                // Add button (+)
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clickable(role = androidx.compose.ui.semantics.Role.Button) { showAddRouterDialog = true }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Add,
                                            contentDescription = "إضافة راوتر",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                            }
                        }

                        Spacer(modifier = Modifier.height(Spacing.sm))
                    }

                    // If empty, show helpful prompt to add or connect
                    if (savedConnections.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = Spacing.md),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(Spacing.xl),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Router,
                                        contentDescription = null,
                                        tint = netCraftColors().primary,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "لا يوجد راوترات محفوظة حالياً",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Spacer(modifier = Modifier.height(Spacing.xs))
                                    Text(
                                        text = "يمكنك إضافة راوترك من علامة (+) أعلاه أو إدخال البيانات في تبويب 'بيانات الدخول'",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        items(savedConnections) { conn ->
                            val isSelected = selectedSavedRouterId == conn.id

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp)
                                    .clickable(role = androidx.compose.ui.semantics.Role.Button) {
                                        selectedSavedRouterId = conn.id
                                        syncFormFromSavedRouter = true
                                    },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) netCraftColors().primaryContainer else MaterialTheme.colorScheme.surface
                                ),
                                border = if (isSelected) {
                                    CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(Brand.primary, Color(0xFF167C80))))
                                } else null,
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Radio selector
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            selectedSavedRouterId = conn.id
                                            syncFormFromSavedRouter = true
                                        }
                                    )

                                    // Squircle router emblem with green active dot
                                    Box(contentAlignment = Alignment.BottomEnd) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = netCraftColors().primary.copy(alpha = 0.12f),
                                            modifier = Modifier.size(46.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Filled.Router,
                                                    contentDescription = null,
                                                    tint = netCraftColors().primary,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        }
                                        // Neutral marker only: the app has not
                                        // probed this router, so a green
                                        // "online" dot would be invented.
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(netCraftColors().textMuted)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(Spacing.md))

                                    // Info
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = conn.name.ifBlank { conn.host },
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(Spacing.xs))
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(Radii.xs),
                                                color = MaterialTheme.colorScheme.surfaceVariant
                                            ) {
                                                Text(
                                                    text = "${conn.host}:${conn.port}",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }

                                            Surface(
                                                shape = RoundedCornerShape(Radii.xs),
                                                color = MaterialTheme.colorScheme.surfaceVariant
                                            ) {
                                                Text(
                                                    text = conn.username,
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    if (conn.passwordDecryptFailed) {
                                        Text(
                                            text = "⚠️ كلمة المرور المحفوظة تالفة ولا تُفك؛ حرّر الراوتر وأدخلها من جديد",
                                            fontSize = 11.sp,
                                            color = netCraftColors().error
                                        )
                                    }

                                    // Action buttons: Delete, Edit, Quick Connect
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        // Delete Trash icon
                                        IconButton(
                                            onClick = { deleteConfirmRouter = conn },
                                            enabled = !isConnecting && !isTestingConnection,
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = "Delete",
                                                tint = netCraftColors().error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        // Edit: fill the credentials form from this
                                        // card and show it. Saving matches by
                                        // host+port+username, so changing any of
                                        // those creates a new saved entry.
                                        IconButton(
                                            onClick = {
                                                selectedSavedRouterId = conn.id
                                                syncFormFromSavedRouter = true
                                                isAdvancedOpen = true
                                                selectedTab = 0
                                            },
                                            enabled = !isConnecting && !isTestingConnection,
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Edit,
                                                contentDescription = "تحرير الراوتر ${conn.name.ifBlank { conn.host }}",
                                                tint = netCraftColors().primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        // Quick Connect Lightning (disabled when the
                                        // stored password cannot be decrypted: it
                                        // would only fail; Edit is the way back)
                                        IconButton(
                                            enabled = !isConnecting && !isTestingConnection && !conn.passwordDecryptFailed,
                                            onClick = {
                                                // Saved routers store a direct host/port, so never
                                                // route them through the L2TP/Cloud/Domain fields.
                                                selectedSavedRouterId = conn.id
                                                syncFormFromSavedRouter = true
                                                guardedPlain(conn.useSsl) {
                                                    viewModel.connectRouter(conn, conn.host, conn.port, true) {
                                                        onLoginSuccess()
                                                    }
                                                }
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Bolt,
                                                contentDescription = "Quick Connect",
                                                tint = netCraftColors().primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(14.dp))

                        // Bottom Action: [تسجيل الدخول ➔]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Right: تسجيل الدخول ➔ (Connects to chosen router)
                            Button(
                                onClick = {
                                    // On the saved-routers tab the selected card is the
                                    // source of truth; on the credentials tab the form is.
                                    // This keeps the auto-selected first card from silently
                                    // overriding a manually entered L2TP/Cloud/Domain form.
                                    val saved = savedConnections.firstOrNull { it.id == selectedSavedRouterId }
                                    if (selectedTab == 1 && saved != null) {
                                        guardedPlain(saved.useSsl) {
                                            viewModel.connectRouter(saved, saved.host, saved.port, true) {
                                                onLoginSuccess()
                                            }
                                        }
                                    } else {
                                        if (!ensureL2tpReady()) return@Button
                                        val (cleanHostStr, p) = resolveTarget()
                                        if (cleanHostStr.isBlank()) {
                                            loginErrorDialog = when (connectionMode) {
                                                    0 -> "أدخل عنوان IP للراوتر أولاً."
                                                    1 -> "أدخل اسم MikroTik Cloud DDNS أولاً."
                                                    3 -> "أدخل عنوان الراوتر داخل النفق في قسم «بعد نجاح النفق» أولاً."
                                                    else -> "أدخل دومين الراوتر أولاً."
                                                }
                                            return@Button
                                        }
                                        if (p !in 1..65535) {
                                            loginErrorDialog = "المنفذ غير صالح؛ أدخل رقماً بين 1 و65535 (API-SSL عادة 8729)."
                                            return@Button
                                        }
                                        NetworkUtils.validateHost(cleanHostStr)?.let { hostError ->
                                            loginErrorDialog = hostError
                                            return@Button
                                        }
                                        if (routerUser.isBlank()) {
                                            loginErrorDialog = "أدخل اسم مستخدم RouterOS أولاً."
                                            return@Button
                                        }
                                        val name = connectionDisplayName(cleanHostStr)
                                        val effectiveSsl = sslForTypedPort(p.toString(), useSsl)
                                        guardedPlain(effectiveSsl) {
                                            viewModel.connectManualRouter(
                                            name = name,
                                            host = cleanHostStr,
                                            port = p,
                                            username = routerUser.trim(),
                                            password = routerPassword,
                                            useSsl = effectiveSsl,
                                                rememberPassword = rememberPassword,
                                            onSuccess = { onLoginSuccess() }
                                            )
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(Radii.md),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                enabled = !isConnecting && !isTestingConnection &&
                                    !(selectedTab == 1 && savedConnections.isEmpty())
                            ) {
                                if (isConnecting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "تسجيل الدخول",
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Login,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Full width: استرجاع نسخة مشفرة (غير متاح — الحوار يصرّح بذلك)
                        OutlinedButton(
                            onClick = { showBackupRestoreDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(Radii.md)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.UploadFile,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(Spacing.sm))
                                Text(
                                    text = "استرجاع نسخة مشفرة (غير متاح في هذا الإصدار)",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Mandatory Developer Credits in Footer as explicitly requested
                item {
                    Spacer(modifier = Modifier.height(Spacing.xl))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "تطوير وبرمجة شركة الهيثم للبرمجيات",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "هاتف التواصل: 773114243 | NetCraft v${BuildConfig.VERSION_NAME}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }

    // Dialog 1: معرف حسابي
    if (showAccountIdDialog) {
        AlertDialog(
            onDismissRequest = { showAccountIdDialog = false },
            title = {
                Text("معرف الحساب والنظام", fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text("لا يوجد معرف حساب أو ترخيص مرتبط بهذا التطبيق؛ الاتصال يتم مباشرة براوترك ببياناتك أنت، ولا تُرسل إلى أي خادم حسابات.")
                }
            },
            confirmButton = {
                TextButton(onClick = { showAccountIdDialog = false }) {
                    Text("حسناً")
                }
            }
        )
    }

    // Dialog 2: نتيجة اختبار الاتصال
    pendingClearPin?.let { (sslHost, sslPort) ->
        AlertDialog(
            onDismissRequest = { pendingClearPin = null },
            title = { Text("مسح شهادة SSL المحفوظة؟", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "ستُمسح بصمة شهادة $sslHost:$sslPort التي أكّدتها سابقاً. " +
                        "عند الاتصال التالي عبر SSL ستظهر مطالبة الثقة الأولى من جديد، " +
                        "ويجب مقارنة البصمة الجديدة مع الراوتر نفسه قبل قبولها. " +
                        "امسحها فقط إذا جدّدت شهادة الراوتر أو أعدت ضبطه."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        RouterOsTls.clearPin(context, sslHost, sslPort)
                        pendingClearPin = null
                        testResultDialog = Pair(
                            true,
                            "تم مسح شهادة SSL المحفوظة لـ $sslHost:$sslPort. " +
                                "سيُطلب تأكيد الشهادة من جديد عند الاتصال التالي عبر SSL."
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = netCraftColors().errorSolid,
                        contentColor = Color.White
                    )
                ) { Text("نعم، امسح الشهادة") }
            },
            dismissButton = {
                TextButton(onClick = { pendingClearPin = null }) { Text("إلغاء") }
            }
        )
    }

    testResultDialog?.let { result ->
        AlertDialog(
            onDismissRequest = { testResultDialog = null },
            icon = {
                Icon(
                    imageVector = if (result.first) Icons.Filled.CheckCircle else Icons.Filled.Error,
                    contentDescription = null,
                    tint = if (result.first) netCraftColors().success else netCraftColors().error,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = {
                Text(
                    text = if (result.first) "نتيجة الاختبار" else "فشل اختبار الاتصال",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(text = result.second)
            },
            confirmButton = {
                Button(
                    onClick = { testResultDialog = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.primary, contentColor = Color.White)
                ) {
                    Text("إغلاق")
                }
            }
        )
    }


    // Blocking warning before any plain (unencrypted) API connection.
    pendingPlainAction?.let { action ->
        AlertDialog(
            onDismissRequest = { pendingPlainAction = null },
            title = { Text("⚠️ اتصال غير مشفّر", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "أنت على وشك الاتصال عبر API دون تشفير (المنفذ 8728 أو منفذ plain آخر). " +
                    "ستُرسل كلمة مرور مدير الراوتر مكشوفة على الشبكة، وأي شخص يتنصت على الاتصال " +
                    "يمكنه التقاطها والتحكم الكامل بالراوتر.\n\n" +
                    "الأكثر أماناً: فعّل خدمة api-ssl في الراوتر (IP ← Services) واستخدم المنفذ 8729 مع SSL."
                )
            },
            confirmButton = {
                Button(
                    onClick = { pendingPlainAction = null; action() },
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.error, contentColor = Color.White)
                ) { Text("أفهم الخطر، متابعة دون تشفير") }
            },
            dismissButton = {
                TextButton(onClick = { pendingPlainAction = null }) { Text("إلغاء") }
            }
        )
    }

    // Dialog 3: إضافة راوتر جديد
    if (showAddRouterDialog) {
        var newName by remember { mutableStateOf("") }
        var newHost by remember { mutableStateOf(detectedGateway) }
        var newPort by remember { mutableStateOf("8729") }
        var newUser by remember { mutableStateOf("") }
        var newPass by remember { mutableStateOf("") }
        var newUseSsl by remember { mutableStateOf(true) }
        var newRememberPassword by remember { mutableStateOf(true) }
        var addRouterError by remember { mutableStateOf<String?>(null) }
        var overwriteConfirmed by remember { mutableStateOf(false) }
        // Identity match against an already-saved router: saving would
        // update that row, so it must be named before it happens.
        // Same canonical form as login: a saved router must not keep a
        // raw typo host that login would clean differently later.
        val (cleanedNewHost, embeddedNewPort) = NetworkUtils.cleanHost(newHost)
        val matchingSaved = savedConnections.firstOrNull {
            it.host.trim() == cleanedNewHost &&
                it.port == (embeddedNewPort ?: newPort.trim().toIntOrNull()) &&
                it.username.trim() == newUser.trim()
        }
        fun applyNewUseSsl(enabled: Boolean) {
            newUseSsl = enabled
            if (enabled && newPort == "8728") newPort = "8729"
            if (!enabled && newPort == "8729") newPort = "8728"
        }

        AlertDialog(
            onDismissRequest = { showAddRouterDialog = false },
            title = { Text("إضافة راوتر جديد", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("اسم الراوتر") },
                        singleLine = true,
                        placeholder = { Text("راوتر الشبكة") }
                    )
                    OutlinedTextField(
                        value = newHost,
                        onValueChange = { newHost = it; overwriteConfirmed = false },
                        label = { Text("عنوان IP / Domain") }
                    )
                    OutlinedTextField(
                        value = newPort,
                        onValueChange = { value ->
                            overwriteConfirmed = false
                            newPort = com.example.domain.cards.CardCreationOptions.normalizeDigits(value).filter { it.isDigit() }.take(5)
                            newUseSsl = sslForTypedPort(newPort, newUseSsl)
                        },
                        label = { Text("المنفذ (Port)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = newUser,
                        onValueChange = { newUser = it; overwriteConfirmed = false },
                        label = { Text("اسم المستخدم") }
                    )
                    SecretTextField(value = newPass, onValueChange = { newPass = it }, label = "كلمة المرور", modifier = Modifier.fillMaxWidth())
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().clickable(role = androidx.compose.ui.semantics.Role.Button) { applyNewUseSsl(!newUseSsl) }
                    ) {
                        Checkbox(
                            checked = newUseSsl,
                            onCheckedChange = { enabled -> applyNewUseSsl(enabled) }
                        )
                        Text("تشفير SSL (8729 يفعّله و8728 يطفئه؛ المنفذ المخصص يحترم هذا المفتاح)", fontSize = 12.sp)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().clickable(role = androidx.compose.ui.semantics.Role.Button) { newRememberPassword = !newRememberPassword }
                    ) {
                        Checkbox(
                            checked = newRememberPassword,
                            onCheckedChange = { newRememberPassword = it }
                        )
                        Text("حفظ كلمة المرور مشفّرة على هذا الجهاز", fontSize = 12.sp)
                    }
                    if (!newUseSsl) {
                        Text(
                            "تنبيه: دون SSL ستُرسل كلمة المرور مكشوفة عند الاتصال بهذا الراوتر.",
                            color = netCraftColors().warning,
                            fontSize = 12.sp
                        )
                    }
                    matchingSaved?.let { existing ->
                        Text(
                            "يوجد راوتر محفوظ بنفس العنوان والمنفذ والمستخدم (${existing.name.ifBlank { existing.host }})؛ الحفظ سيحدّثه لا يضيف نسخة. " +
                                when {
                                    !newRememberPassword -> "وإطفاء «حفظ كلمة المرور» سيمسح كلمة المرور المحفوظة."
                                    newPass.isBlank() -> "وحقل كلمة المرور فارغ، فستبقى كلمة المرور المحفوظة كما هي."
                                    else -> "وستُستبدل كلمة المرور المحفوظة بالمكتوبة."
                                },
                            color = netCraftColors().warning,
                            fontSize = 12.sp
                        )
                    }
                    addRouterError?.let { error ->
                        Text(error, color = netCraftColors().error, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val p = embeddedNewPort ?: newPort.trim().toIntOrNull()
                        if (newHost.isBlank() || newUser.isBlank() || p == null || p !in 1..65535) {
                            addRouterError = "أدخل عنوان الراوتر واسم المستخدم ومنفذاً صحيحاً (1-65535) قبل الحفظ"
                            return@Button
                        }
                        NetworkUtils.validateHost(cleanedNewHost)?.let { hostError ->
                            addRouterError = hostError
                            return@Button
                        }
                        if (matchingSaved != null && !overwriteConfirmed) {
                            overwriteConfirmed = true
                            addRouterError = "هذا تحديث لراوتر محفوظ موجود؛ راجع التنبيه أعلاه ثم اضغط «حفظ الراوتر» مرة أخرى للتأكيد"
                            return@Button
                        }
                        viewModel.saveRouterConnection(
                            RouterConnection(
                                name = newName.ifBlank { "راوتر $cleanedNewHost" },
                                host = cleanedNewHost,
                                port = p,
                                username = newUser.trim(),
                                password = newPass,
                                useSsl = newUseSsl
                            ),
                            rememberPassword = newRememberPassword
                        )
                        showAddRouterDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.primary, contentColor = Color.White)
                ) {
                    Text("حفظ الراوتر")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddRouterDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // Dialog 4: تأكيد حذف راوتر
    deleteConfirmRouter?.let { conn ->
        AlertDialog(
            onDismissRequest = { deleteConfirmRouter = null },
            title = { Text("تأكيد الحذف", fontWeight = FontWeight.Bold) },
            text = { Text("هل أنت متأكد من حذف الراوتر '${conn.name}' (${conn.host}) من القائمة المحفوظة؟") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteSavedConnection(conn)
                        deleteConfirmRouter = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.error, contentColor = Color.White)
                ) {
                    Text("نعم، احذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmRouter = null }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // Dialog 5: استرجاع نسخة مشفرة
    if (showBackupRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showBackupRestoreDialog = false },
            title = { Text("استرجاع نسخة احتياطية", fontWeight = FontWeight.Bold) },
            text = {
                Text("استرجاع ملفات نسخ احتياطية من الهاتف غير متاح في هذا الإصدار، وتنزيل ملف النسخة إلى الهاتف أُزيل أيضاً. النسخ الاحتياطية تُنشأ وتُستعاد من الراوتر نفسه عبر API، أو عبر MikroTik Cloud إن فعّلته.")
            },
            confirmButton = {
                Button(
                    onClick = { showBackupRestoreDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.primary, contentColor = Color.White)
                ) {
                    Text("حسناً")
                }
            }
        )
    }

    // Login failure dialog (always visible, even when the form is scrolled away
    // from the inline error banner).
    loginErrorDialog?.let { message ->
        AlertDialog(
            onDismissRequest = { loginErrorDialog = null },
            icon = {
                Icon(
                    imageVector = Icons.Filled.ErrorOutline,
                    contentDescription = null,
                    tint = netCraftColors().error,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = { Text("تعذر تسجيل الدخول", fontWeight = FontWeight.Bold) },
            text = { Text(message) },
            confirmButton = {
                Button(
                    onClick = { loginErrorDialog = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.primary, contentColor = Color.White)
                ) {
                    Text("حسناً")
                }
            }
        )
    }

    // Animated Connection Overlay
    if (isConnecting) {
        // Match the overlay to the target the login button actually uses:
        // the selected saved card on the saved-routers tab, otherwise the form.
        val savedTarget = if (selectedTab == 1) {
            savedConnections.firstOrNull { it.id == selectedSavedRouterId }
        } else null
        val (formHost, _) = resolveTarget()
        val targetName = savedTarget?.name ?: connectionDisplayName(formHost)
        val targetHost = savedTarget?.host ?: formHost
        com.example.ui.components.AnimatedConnectingDialog(
            routerName = targetName,
            host = targetHost,
            onCancel = {
                // Real cancel: invalidates the attempt generation, cancels
                // its Job and closes its socket in the repository.
                viewModel.cancelConnectAttempt()
            }
        )
    }

    // TLS trust-on-first-use: the handshake (IO thread) is blocked waiting
    // for this explicit decision. Shown after the connecting overlay so it
    // sits on top of it. Dismissing (back/outside) rejects — fail closed.
    tlsTrustPrompt?.let { prompt ->
        val request = prompt.request
        val dateFormat = remember {
            java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US)
        }
        val reasonText = when (request.reason) {
            RouterOsTlsPolicy.ConfirmationReason.FIRST_USE ->
                "هذه أول مرة ترى فيها شهادة SSL لهذا الراوتر. قارن البصمة أدناه مع بصمة الشهادة على الراوتر نفسه (WinBox / IP ← Services ← api-ssl) قبل القبول."
            RouterOsTlsPolicy.ConfirmationReason.CHANGED ->
                "تغيّرت شهادة SSL عن الشهادة التي أكّدتها سابقاً لهذا العنوان. قد يكون السبب تجديد الشهادة أو إعادة ضبط الراوتر — أو اعتراض الاتصال. لا تقبل إلا إذا تحققت من البصمة الجديدة على الراوتر نفسه."
            RouterOsTlsPolicy.ConfirmationReason.LEGACY_UNCONFIRMED ->
                "حُفظت هذه الشهادة تلقائياً في إصدار سابق دون تأكيدك. أكّد بصمتها مرة واحدة الآن للمتابعة، بعد مقارنتها مع الراوتر نفسه."
        }
        AlertDialog(
            onDismissRequest = { viewModel.respondTlsTrust(prompt.id, false) },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = netCraftColors().warning,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = { Text("تأكيد شهادة SSL للراوتر", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    Text(reasonText)
                    Text(
                        "الراوتر: ${request.host}:${request.port}",
                        fontWeight = FontWeight.Bold
                    )
                    Text("بصمة SHA-256 (كاملة للمقارنة):", fontWeight = FontWeight.Bold)
                    SelectionContainer {
                        Text(
                            text = request.fingerprintDisplay,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                    }
                    request.previousFingerprint?.let { previous ->
                        Text("البصمة المؤكدة سابقاً:", fontWeight = FontWeight.Bold)
                        SelectionContainer {
                            Text(
                                // Same hex format as the new fingerprint so
                                // the comparison is actually possible.
                                text = runCatching {
                                    if (previous.startsWith("sha256/")) {
                                        android.util.Base64.decode(
                                            previous.removePrefix("sha256/"),
                                            android.util.Base64.DEFAULT
                                        )
                                            .joinToString(":") { "%02X".format(it) }
                                    } else previous
                                }.getOrDefault(previous),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Text("الموضوع (Subject): ${request.subject}", fontSize = 12.sp)
                    Text("المُصدِر (Issuer): ${request.issuer}", fontSize = 12.sp)
                    Text(
                        "الصلاحية: من ${dateFormat.format(request.notBefore)} " +
                            "إلى ${dateFormat.format(request.notAfter)}",
                        fontSize = 12.sp
                    )
                    val san = (request.sanDnsNames + request.sanIpAddresses)
                        .joinToString("، ")
                    Text(
                        "أسماء الشهادة (SAN): ${san.ifBlank { "لا يوجد" }}",
                        fontSize = 12.sp
                    )
                    if (!request.hostnameMatches) {
                        Text(
                            "تنبيه: اسم الشهادة لا يطابق عنوان الاتصال (شائع في شهادات RouterOS الافتراضية)؛ لذلك مقارنة البصمة مع الراوتر نفسه ضرورية قبل القبول.",
                            color = netCraftColors().warning,
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        "إن لم تؤكد خلال دقيقتين سيُرفض الاتصال تلقائياً. الرفض يلغي الاتصال ولا يحفظ أي ثقة.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.respondTlsTrust(prompt.id, true) },
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.primary, contentColor = Color.White)
                ) { Text("قارنتها — قبول") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.respondTlsTrust(prompt.id, false) }) {
                    Text("رفض")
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
}
