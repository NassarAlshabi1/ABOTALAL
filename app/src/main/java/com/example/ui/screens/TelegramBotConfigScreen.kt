package com.example.ui.screens

import com.example.ui.theme.netCraftColors
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing

import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.OpenInNew

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TelegramBotItem
import com.example.data.model.TelegramNotificationSettings

import com.example.ui.components.AppFeedback
import com.example.ui.components.SecretTextField
import com.example.ui.theme.CairoFontFamily
import com.example.ui.viewmodel.MikroTikViewModel
import com.example.data.telegram.TelegramBotLogic
import com.example.data.telegram.TelegramHelper
import com.example.ui.theme.Brand
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.core.common.AppDispatchers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelegramBotConfigScreen(
    viewModel: MikroTikViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    // Saved Bots
    var savedBots by remember { mutableStateOf(TelegramHelper.loadSavedBots(context)) }
    var selectedBotIndex by remember { mutableIntStateOf(0) }
    val currentBot = savedBots.getOrNull(selectedBotIndex) ?: savedBots.firstOrNull() ?: TelegramBotItem(name = "بوت الإشعارات", token = "", chatId = "")

    // Fields for current bot
    var botName by remember(currentBot.id) { mutableStateOf(currentBot.name) }
    var botToken by remember(currentBot.id) { mutableStateOf(currentBot.token) }
    var chatId by remember(currentBot.id) { mutableStateOf(currentBot.chatId) }
    var botUsername by remember(currentBot.id) { mutableStateOf(currentBot.botUsername) }
    var botIsConnected by remember(currentBot.id) { mutableStateOf(currentBot.isConnected) }
    val routerConnected by viewModel.isConnected.collectAsStateWithLifecycle()
    val routerConnection by viewModel.currentConnection.collectAsStateWithLifecycle()

    // Settings
    var notifSettings by remember { mutableStateOf(TelegramHelper.loadSettings(context)) }

    // UI States
    var selectedTab by remember { mutableIntStateOf(0) } // 0: الإعدادات والربط, 1: تخصيص التنبيهات, 2: أوامر البوت المباشرة
    var isTestingConnection by remember { mutableStateOf(false) }
    var isFetchingChatId by remember { mutableStateOf(false) }
    var isSendingTestMsg by remember { mutableStateOf(false) }
    var isInstallingScript by remember { mutableStateOf(false) }

    var testResultDialogText by remember { mutableStateOf<String?>(null) }
    var secretStorageWarning by remember { mutableStateOf(false) }
    var showAddBotDialog by remember { mutableStateOf(false) }
    var showScriptPreviewDialog by remember { mutableStateOf(false) }
    var showCopyScriptConfirm by remember { mutableStateOf(false) }
    var chatCandidates by remember { mutableStateOf<List<TelegramBotLogic.ChatCandidate>>(emptyList()) }
    var pendingChatCandidate by remember { mutableStateOf<TelegramBotLogic.ChatCandidate?>(null) }

    fun persistCurrentBot(
        name: String = botName,
        token: String = botToken,
        chat: String = chatId,
        username: String = botUsername,
        connected: Boolean = botIsConnected,
    ) {
        val updatedList = savedBots.toMutableList()
        val idx = selectedBotIndex.coerceIn(0, updatedList.lastIndex.coerceAtLeast(0))
        if (idx in updatedList.indices) {
            updatedList[idx] = updatedList[idx].copy(
                name = name, token = token, chatId = chat,
                botUsername = username, isConnected = connected,
                // Entering a replacement token resolves the corrupt state;
                // a blank keeps it (stored ciphertext is preserved on save).
                tokenDecryptFailed = updatedList[idx].tokenDecryptFailed && token.isBlank(),
            )
            savedBots = updatedList
            secretStorageWarning = !TelegramHelper.saveBots(context, updatedList)
        }
    }

    // Persist edits debounced, not per keystroke: deleting one character
    // by mistake must not instantly overwrite the working saved token.
    LaunchedEffect(botName, botToken, chatId, botUsername, botIsConnected, currentBot.id) {
        kotlinx.coroutines.delay(900)
        if (savedBots.isNotEmpty()) persistCurrentBot()
    }

    var showDeleteBotConfirm by remember { mutableStateOf(false) }
    if (showDeleteBotConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteBotConfirm = false },
            title = { Text("حذف البوت؟", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "سيُحذف «${currentBot.name.ifBlank { "بوت الإشعارات" }}» وتوكنه المحفوظ من هذا الهاتف. سكربت الإشعارات المثبّت على الراوتر لا يُمس.",
                    fontFamily = CairoFontFamily
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteBotConfirm = false
                        val remaining = savedBots.filterIndexed { i, _ -> i != selectedBotIndex }
                        val next = remaining.ifEmpty {
                            listOf(TelegramBotItem(name = "بوت الإشعارات", token = "", chatId = ""))
                        }
                        savedBots = next
                        selectedBotIndex = 0
                        secretStorageWarning = !TelegramHelper.saveBots(context, next)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = netCraftColors().errorSolid,
                        contentColor = Color.White
                    )
                ) { Text("نعم، احذف البوت", fontFamily = CairoFontFamily) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteBotConfirm = false }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 6.dp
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
                                .padding(horizontal = 14.dp, vertical = Spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.2f),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable(role = androidx.compose.ui.semantics.Role.Button) { onBack() }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "رجوع",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "ربط وإشعارات التيليجرام",
                                            maxLines = 1,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false),
                                            fontFamily = CairoFontFamily,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                    Text(
                                        text = "تنبيهات أحداث مجدولة من الراوتر نفسه بعد تأكيد التثبيت",
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }

                            // Bot switcher / quick add
                            IconButton(
                                onClick = { showAddBotDialog = true },
                                modifier = Modifier
                                    .background(Color.White.copy(alpha = 0.2f), CircleShape)
                                    .size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "إضافة بوت جديد",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(netCraftColors().screenBg)
            ) {
                if (secretStorageWarning) {
                    Text(
                        text = "تعذر تشفير توكن البوت بأمان؛ لن يُحفظ على الجهاز حتى يتوفر Android Keystore.",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.sm),
                        fontFamily = CairoFontFamily
                    )
                }
                if (currentBot.tokenDecryptFailed && botToken.isBlank()) {
                    Text(
                        text = "تعذر فك تشفير التوكن المحفوظ لهذا البوت (قد يكون تالفاً أو فُقد مفتاح التشفير). لن يُمحى التوكن المحفوظ عند الحفظ؛ أدخل توكناً جديداً صراحةً لاستبداله.",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.sm),
                        fontFamily = CairoFontFamily
                    )
                }
                // Tab Selection Row
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = netCraftColors().cardBg,
                    contentColor = netCraftColors().accent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                text = "إعدادات البوت والربط",
                                fontFamily = CairoFontFamily,
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        },
                        icon = { Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                text = "تخصيص التنبيهات",
                                fontFamily = CairoFontFamily,
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        },
                        icon = { Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = {
                            Text(
                                text = "أوامر السيرفر (غير مفعّلة)",
                                fontFamily = CairoFontFamily,
                                fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        },
                        icon = { Icon(Icons.Filled.Terminal, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                }

                when (selectedTab) {
                    0 -> BotConnectionTab(
                        savedBots = savedBots,
                        selectedBotIndex = selectedBotIndex,
                        onSelectBot = {
                            persistCurrentBot()
                            selectedBotIndex = it
                        },
                        botName = botName,
                        onBotNameChange = { botName = it },
                        botToken = botToken,
                        onBotTokenChange = { newToken ->
                            val identity = TelegramBotLogic.onTokenEdited(
                                previousToken = botToken,
                                newToken = newToken,
                                current = TelegramBotLogic.BotIdentity(botIsConnected, botUsername),
                            )
                            botToken = newToken
                            botIsConnected = identity.isConnected
                            botUsername = identity.botUsername
                        },
                        chatId = chatId,
                        onChatIdChange = { chatId = it },
                        isTestingConnection = isTestingConnection,
                        isFetchingChatId = isFetchingChatId,
                        isSendingTestMsg = isSendingTestMsg,
                        isInstallingScript = isInstallingScript,
                        onTestConnection = {
                            // Capture bot + token fingerprint: if the user
                            // edits the token or switches bots while the
                            // probe runs, its result belongs to the old
                            // token and must not be published or persisted.
                            val capture = TelegramBotLogic.captureProbe(currentBot.id, botToken)
                            val tokenAtStart = botToken
                            scope.launch {
                                isTestingConnection = true
                                val res = TelegramHelper.testBotDetailed(tokenAtStart)
                                isTestingConnection = false
                                if (!TelegramBotLogic.isProbeStillCurrent(capture, currentBot.id, botToken)) {
                                    testResultDialogText =
                                        "تغيّر التوكن أو البوت أثناء الفحص؛ أُهملت نتيجة الفحص السابق. افحص التوكن الحالي من جديد."
                                    return@launch
                                }
                                testResultDialogText = res.message
                                botIsConnected = res.ok
                                if (res.ok && res.botUsername.isNotBlank()) {
                                    botUsername = res.botUsername
                                }
                                persistCurrentBot(
                                    username = botUsername,
                                    connected = res.ok,
                                )
                            }
                        },
                        onFetchChatId = {
                            val capture = TelegramBotLogic.captureProbe(currentBot.id, botToken)
                            val tokenAtStart = botToken
                            scope.launch {
                                isFetchingChatId = true
                                val res = TelegramHelper.fetchChatCandidates(tokenAtStart)
                                isFetchingChatId = false
                                if (!TelegramBotLogic.isProbeStillCurrent(capture, currentBot.id, botToken)) {
                                    testResultDialogText =
                                        "تغيّر التوكن أو البوت أثناء الجلب؛ أُهملت المحادثات السابقة. حاول من جديد بالتوكن الحالي."
                                    return@launch
                                }
                                if (res.ok) {
                                    chatCandidates = res.candidates
                                } else {
                                    testResultDialogText = res.message
                                }
                            }
                        },
                        onOpenBotInTelegram = {
                            if (botUsername.isBlank()) {
                                AppFeedback.info("افحص التوكن أولاً لمعرفة اسم البوت، ثم افتح محادثته")
                            } else if (!TelegramHelper.openBotInTelegram(context, botUsername)) {
                                AppFeedback.error("تعذر فتح Telegram؛ تأكد من تثبيته أو افتح @$botUsername يدويًا")
                            }
                        },
                        onSendTestMessage = {
                            scope.launch {
                                isSendingTestMsg = true
                                val testMsg = TelegramBotLogic.buildTestMessage(
                                    routerConnected = routerConnected,
                                    routerLabel = routerConnection?.let { "${it.host}:${it.port}" },
                                    botUsername = botUsername,
                                    timestamp = java.text.SimpleDateFormat(
                                        "yyyy-MM-dd HH:mm:ss", java.util.Locale.US
                                    ).format(java.util.Date()),
                                )
                                val res = TelegramHelper.sendMessage(botToken, chatId, testMsg)
                                isSendingTestMsg = false
                                testResultDialogText = res.second
                            }
                        },
                        onInstallScriptOnRouter = {
                            if (!routerConnected) {
                                AppFeedback.error("اتصل بالراوتر أولاً؛ التثبيت يكتب سكربتات على الراوتر المتصل حالياً")
                            } else {
                                showScriptPreviewDialog = true
                            }
                        },
                        onDeleteBot = { showDeleteBotConfirm = true },
                        onAddNewBot = { showAddBotDialog = true }
                    )

                    1 -> BotAlertsCustomizationTab(
                        settings = notifSettings,
                        onSettingsChange = { updated ->
                            notifSettings = updated
                            // saveSettings commits synchronously for an
                            // honest Boolean; keep that disk write off
                            // the main thread and report its real result.
                            scope.launch {
                                val saved = withContext(AppDispatchers.io) {
                                    TelegramHelper.saveSettings(context, updated)
                                }
                                if (saved) {
                                    AppFeedback.success("تم حفظ تخصيصات التنبيهات (تفضيل محلي؛ يسري على الراوتر بعد التثبيت)")
                                } else {
                                    AppFeedback.error("تعذر حفظ تخصيصات التنبيهات على هذا الجهاز")
                                }
                            }
                        }
                    )

                    2 -> BotCommandsTab(
                        botToken = botToken,
                        chatId = chatId
                    )
                }
            }
        }
    }

    // Dialog: Result or Info
    testResultDialogText?.let { text ->
        AlertDialog(
            onDismissRequest = { testResultDialogText = null },
            title = {
                Text("نتيجة فحص التيليجرام", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(text, fontFamily = CairoFontFamily, fontSize = 14.sp)
            },
            confirmButton = {
                Button(onClick = { testResultDialogText = null }) {
                    Text("حسناً", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // Dialog: Add New Bot
    if (showAddBotDialog) {
        var newName by remember { mutableStateOf("") }
        var newToken by remember { mutableStateOf("") }
        var newChatId by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddBotDialog = false },
            title = {
                Text("إضافة بوت تيليجرام جديد", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("اسم البوت (مثال: بوت المبيعات)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    SecretTextField(value = newToken, onValueChange = { newToken = it }, label = "توكن البوت (Bot Token)", modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = newChatId,
                        onValueChange = { newChatId = it },
                        label = { Text("معرف المحادثة (Chat ID - اختياري)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank() && newToken.isNotBlank()) {
                            val newBot = TelegramBotItem(
                                name = newName.trim(),
                                token = newToken.trim(),
                                chatId = newChatId.trim()
                            )
                            val updated = savedBots + newBot
                            if (TelegramHelper.saveBots(context, updated)) {
                                savedBots = updated
                                selectedBotIndex = updated.lastIndex
                                secretStorageWarning = false
                                showAddBotDialog = false
                                AppFeedback.success("تمت إضافة البوت بنجاح!")
                            } else {
                                secretStorageWarning = true
                                AppFeedback.error("تعذر حفظ البوت لأن التشفير الآمن غير متاح")
                            }
                        } else {
                            AppFeedback.info("يرجى ملء الاسم والتوكن")
                        }
                    }
                ) {
                    Text("إضافة وحفظ", fontFamily = CairoFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddBotDialog = false }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }


    // Chat ID candidates: explicit selection, confirmation before overwrite.
    if (chatCandidates.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { chatCandidates = emptyList() },
            title = { Text("اختر المحادثة الصحيحة", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Text(
                        "هذه المحادثات الحديثة مع البوت، الأحدث أولاً. لن يُكتب أي معرف قبل اختيارك" +
                            if (chatId.isNotBlank()) "، وسيُطلب تأكيد قبل استبدال المعرف الحالي ($chatId)." else ".",
                        fontFamily = CairoFontFamily, fontSize = 13.sp
                    )
                    chatCandidates.forEach { candidate ->
                        OutlinedButton(
                            onClick = {
                                chatCandidates = emptyList()
                                if (chatId.isNotBlank() && chatId != candidate.chatId) {
                                    pendingChatCandidate = candidate
                                } else {
                                    chatId = candidate.chatId
                                    persistCurrentBot(chat = candidate.chatId)
                                    if (secretStorageWarning) {
                                        AppFeedback.error("عُيّن Chat ID لكن تعذر حفظه مشفراً على هذا الجهاز")
                                    } else {
                                        AppFeedback.success("تم تعيين Chat ID للمحادثة: ${candidate.displayName}")
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "${candidate.displayName} • ${candidate.type.ifBlank { "chat" }} • ${candidate.chatId}",
                                fontFamily = CairoFontFamily, fontSize = 12.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { chatCandidates = emptyList() }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    pendingChatCandidate?.let { candidate ->
        AlertDialog(
            onDismissRequest = { pendingChatCandidate = null },
            title = { Text("استبدال Chat ID الحالي؟", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "المعرف الحالي: $chatId\nالجديد: ${candidate.chatId} (${candidate.displayName})\n" +
                        "بعد الاستبدال ستذهب الإشعارات إلى المحادثة الجديدة فقط.",
                    fontFamily = CairoFontFamily, fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(onClick = {
                    chatId = candidate.chatId
                    persistCurrentBot(chat = candidate.chatId)
                    pendingChatCandidate = null
                    if (secretStorageWarning) {
                        AppFeedback.error("استُبدل Chat ID لكن تعذر حفظه مشفراً على هذا الجهاز")
                    } else {
                        AppFeedback.success("تم استبدال Chat ID: ${candidate.displayName}")
                    }
                }) { Text("استبدال", fontFamily = CairoFontFamily) }
            },
            dismissButton = {
                TextButton(onClick = { pendingChatCandidate = null }) {
                    Text("إبقاء الحالي", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // Dialog: install confirmation. Nothing is written to the router
    // until the user confirms the exact plan (scripts, schedulers,
    // removals, policy) shown here.
    if (showScriptPreviewDialog) {
        val scriptInputError = TelegramBotLogic.scriptInputError(botToken, chatId, botName)
        val plan = if (scriptInputError == null) {
            TelegramHelper.generateInstallPlan(botToken, chatId, botName, notifSettings)
        } else null
        val maskedScript = plan?.let {
            TelegramBotLogic.maskSecretIn(it.combinedSource(), botToken.trim())
        } ?: ""
        AlertDialog(
            onDismissRequest = { if (!isInstallingScript) showScriptPreviewDialog = false },
            title = {
                Text("تأكيد تثبيت إشعارات Telegram على الراوتر", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "سيكتب التطبيق ما يلي على الراوتر المتصل حالياً، ثم يعيد قراءته للتحقق. لن يُكتب شيء قبل ضغطك زر التأكيد:",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = netCraftColors().textMuted
                    )
                    if (scriptInputError != null || plan == null) {
                        Text(
                            text = scriptInputError ?: "تعذر توليد خطة التثبيت",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = netCraftColors().error
                        )
                    } else {
                        plan.describe().forEach { line ->
                            Text(line, fontFamily = CairoFontFamily, fontSize = 12.sp)
                        }
                        if (plan.scripts.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF07181D),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 220.dp)
                            ) {
                                SelectionContainer {
                                    Text(
                                        text = maskedScript,
                                        color = Color(0xFF7DD3FC),
                                        fontSize = 11.sp,
                                        modifier = Modifier
                                            .verticalScroll(rememberScrollState())
                                            .padding(Spacing.sm)
                                    )
                                }
                            }
                            Text(
                                "المعاينة مقنّعة التوكن. تغيير مفاتيح الأحداث لاحقاً لا يسري على الراوتر إلا بعد إعادة التثبيت من هنا.",
                                fontFamily = CairoFontFamily, fontSize = 11.sp, color = netCraftColors().textMuted
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val confirmedPlan = plan ?: return@Button
                        isInstallingScript = true
                        viewModel.installTelegramPlan(
                            plan = confirmedPlan,
                            onSuccess = {
                                isInstallingScript = false
                                showScriptPreviewDialog = false
                                AppFeedback.success(
                                    if (confirmedPlan.scripts.isEmpty()) {
                                        "أُزيلت إشعارات Telegram من الراوتر وتُحقق منها بإعادة القراءة"
                                    } else {
                                        "✅ ثُبّتت إشعارات Telegram على الراوتر وتُحقق منها بإعادة القراءة"
                                    },
                                    long = true
                                )
                            },
                            onError = { err ->
                                isInstallingScript = false
                                AppFeedback.error(err, long = true)
                            }
                        )
                    },
                    enabled = plan != null && !isInstallingScript,
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.primary, contentColor = Color.White)
                ) {
                    if (isInstallingScript) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(Spacing.sm))
                    }
                    Text("تأكيد الكتابة على الراوتر", fontFamily = CairoFontFamily)
                }
            },
            dismissButton = {
                Row {
                    OutlinedButton(
                        onClick = { showCopyScriptConfirm = true },
                        enabled = plan != null && plan.scripts.isNotEmpty() && !isInstallingScript
                    ) {
                        Text("نسخ الكود", fontFamily = CairoFontFamily)
                    }
                    TextButton(
                        onClick = { showScriptPreviewDialog = false },
                        enabled = !isInstallingScript
                    ) {
                        Text("إلغاء", fontFamily = CairoFontFamily)
                    }
                }
            }
        )
    }

    if (showScriptPreviewDialog && showCopyScriptConfirm) {
        AlertDialog(
            onDismissRequest = { showCopyScriptConfirm = false },
            title = { Text("⚠️ النسخ يحتوي توكن البوت", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "السكربتات المنسوخة تحتوي توكن بوت Telegram بنصه الصريح. أي تطبيق يقرأ الحافظة " +
                    "يمكنه التقاط التوكن والتحكم بالبوت. انسخها فقط إذا كنت ستضعها فوراً في مكان آمن، " +
                    "وامسح الحافظة بعدها. النسخ وحده لا يثبّت أي مجدول على الراوتر.",
                    fontFamily = CairoFontFamily, fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCopyScriptConfirm = false
                        com.example.ui.components.copySensitiveText(
                            context,
                            "telegram-script",
                            TelegramHelper.generateInstallPlan(botToken, chatId, botName, notifSettings)
                                .combinedSource(),
                        )
                        AppFeedback.success("تم نسخ كود السكربتات للحافظة — امسحها بعد الاستخدام")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Brand.error, contentColor = Color.White)
                ) { Text("أفهم الخطر، انسخ", fontFamily = CairoFontFamily) }
            },
            dismissButton = {
                TextButton(onClick = { showCopyScriptConfirm = false }) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            }
        )
    }
}

@Composable
private fun BotConnectionTab(
    savedBots: List<TelegramBotItem>,
    selectedBotIndex: Int,
    onSelectBot: (Int) -> Unit,
    botName: String,
    onBotNameChange: (String) -> Unit,
    botToken: String,
    onBotTokenChange: (String) -> Unit,
    chatId: String,
    onChatIdChange: (String) -> Unit,
    isTestingConnection: Boolean,
    isFetchingChatId: Boolean,
    isSendingTestMsg: Boolean,
    isInstallingScript: Boolean,
    onTestConnection: () -> Unit,
    onFetchChatId: () -> Unit,
    onOpenBotInTelegram: () -> Unit,
    onSendTestMessage: () -> Unit,
    onInstallScriptOnRouter: () -> Unit,
    onAddNewBot: () -> Unit,
    onDeleteBot: () -> Unit = {}
) {
    var tokenVisible by remember(selectedBotIndex) { mutableStateOf(false) }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Multi-Bot Selection Row
        item {
            Card(
                shape = RoundedCornerShape(Radii.md),
                colors = CardDefaults.cardColors(containerColor = netCraftColors().cardBg, contentColor = netCraftColors().textPrimary),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (savedBots.none { it.token.isNotBlank() }) "لا بوت مضبوط بعد — املأ البيانات أدناه" else "قائمة البوتات المحفوظة (${savedBots.count { it.token.isNotBlank() }})",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Row {
                        TextButton(onClick = onDeleteBot) {
                            Text("حذف البوت", fontFamily = CairoFontFamily, fontSize = 12.sp, color = netCraftColors().error)
                        }
                        TextButton(onClick = onAddNewBot) {
                            Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(Spacing.xs))
                            Text("إضافة بوت", fontFamily = CairoFontFamily, fontSize = 12.sp)
                        }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = Spacing.sm)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        savedBots.forEachIndexed { index, bot ->
                            FilterChip(
                                selected = selectedBotIndex == index,
                                onClick = { onSelectBot(index) },
                                label = {
                                    Text(
                                        text = bot.name.ifBlank { "بوت ${index + 1}" } + if (bot.token.isBlank()) " (غير مضبوط)" else "",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 12.sp
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (bot.isConnected) Icons.Filled.CheckCircle else Icons.Filled.SmartToy,
                                        contentDescription = if (bot.isConnected) "آخر فحص اتصال ناجح" else null,
                                        tint = if (bot.isConnected) netCraftColors().success else netCraftColors().accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        // Main Credentials Form
        item {
            Card(
                shape = RoundedCornerShape(Radii.md),
                colors = CardDefaults.cardColors(containerColor = netCraftColors().cardBg, contentColor = netCraftColors().textPrimary),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(Spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    Text(
                        text = "بيانات الربط والاعتماد",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = netCraftColors().accent
                    )

                    OutlinedTextField(
                        value = botName,
                        onValueChange = onBotNameChange,
                        label = { Text("اسم البوت التوضيحي", fontFamily = CairoFontFamily) },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = botToken,
                        onValueChange = onBotTokenChange,
                        label = { Text("توكن البوت (API Token)", fontFamily = CairoFontFamily) },
                        singleLine = true,
                        placeholder = { Text("1234567890:AAHq...") },
                        leadingIcon = { Icon(Icons.Filled.Key, contentDescription = null) },
                        visualTransformation = if (tokenVisible) VisualTransformation.None
                        else PasswordVisualTransformation(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Password, autoCorrectEnabled = false),
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { tokenVisible = !tokenVisible }) {
                                    Icon(
                                        imageVector = if (tokenVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (tokenVisible) "إخفاء التوكن" else "إظهار التوكن"
                                    )
                                }
                                IconButton(onClick = onTestConnection) {
                                    if (isTestingConnection) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Filled.NetworkCheck, contentDescription = "فحص التوكن", tint = netCraftColors().accent)
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = chatId,
                        onValueChange = onChatIdChange,
                        label = { Text("معرف المحادثة أو القناة (Chat ID)", fontFamily = CairoFontFamily) },
                        singleLine = true,
                        placeholder = { Text("مثال: 987654321 أو @channel_name") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = onFetchChatId) {
                                if (isFetchingChatId) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Filled.AutoFixHigh, contentDescription = "جلب الآي دي تلقائياً", tint = netCraftColors().success)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Helper banner with instructions
                    Surface(
                        shape = RoundedCornerShape(Radii.sm),
                        color = netCraftColors().infoContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = netCraftColors().accent, modifier = Modifier.size(20.dp))
                            Text(
                                text = "💡 للحصول على الآي دي: افتح محادثة البوت بالضغط أدناه، ثم أرسل له كلمة (/start)، ثم اضغط زر العصا السحرية لجلب الـ Chat ID فوراً!",
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                color = netCraftColors().info
                            )
                        }
                    }
                }
            }
        }

        // Action Buttons Row
        item {
            Card(
                shape = RoundedCornerShape(Radii.md),
                colors = CardDefaults.cardColors(containerColor = netCraftColors().cardBg, contentColor = netCraftColors().textPrimary),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(Spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "الإجراءات والاختبارات الفورية",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = netCraftColors().primary
                    )

                    // Button: Open Telegram
                    OutlinedButton(
                        onClick = onOpenBotInTelegram,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(Radii.sm)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = netCraftColors().accent)
                        Spacer(modifier = Modifier.width(Spacing.sm))
                        Text("فتح المحادثة في تطبيق تيليجرام", fontFamily = CairoFontFamily, color = netCraftColors().accent, fontWeight = FontWeight.Bold)
                    }

                    // Button: Test Send Message
                    Button(
                        onClick = onSendTestMessage,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(Radii.sm),
                        colors = ButtonDefaults.buttonColors(containerColor = netCraftColors().primarySolid, contentColor = Color.White)
                    ) {
                        if (isSendingTestMsg) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                            Spacer(modifier = Modifier.width(Spacing.sm))
                            Text("إرسال رسالة تجريبية إلى Chat ID المضبوط", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Button: Direct Router Script Installation
                    Button(
                        onClick = onInstallScriptOnRouter,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(Radii.sm),
                        colors = ButtonDefaults.buttonColors(containerColor = Brand.primary, contentColor = Color.White)
                    ) {
                        Icon(Icons.Filled.Bolt, contentDescription = null)
                        Spacer(modifier = Modifier.width(Spacing.sm))
                        Text("مراجعة وتثبيت الإشعارات على المايكروتك", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun BotAlertsCustomizationTab(
    settings: TelegramNotificationSettings,
    onSettingsChange: (TelegramNotificationSettings) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        item {
            Text(
                text = "المفاتيح التالية تُترجم عند التثبيت إلى سكربتات ومجدولات RouterOS بصلاحية read,test وفواصل محافظة. تغيير مفتاح هنا يحفظ التفضيل فقط؛ لا يسري على الراوتر إلا بعد «مراجعة وتثبيت الإشعارات على المايكروتك» من تبويب الربط وتأكيد الكتابة. المفاتيح المطفأة افتراضياً تعني غير مثبّتة بعد.",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = netCraftColors().warning
            )
        }

        item {
            AlertToggleCard(
                title = "تنبيه بيع وتفعيل كرت جديد",
                subtitle = TelegramBotLogic.CARD_SOLD_UNSUPPORTED_REASON,
                icon = Icons.Filled.ConfirmationNumber,
                checked = false,
                enabled = false,
                onCheckedChange = {}
            )
        }

        item {
            AlertToggleCard(
                title = "تنبيه إعادة تشغيل السيرفر أو انقطاع التيار",
                subtitle = "رسالة عند كل إقلاع بعد عودة المسار الافتراضي (مهلة قصوى دقيقتين + إعادة محاولة محدودة)",
                icon = Icons.Filled.PowerSettingsNew,
                checked = settings.notifyServerReboot,
                onCheckedChange = { onSettingsChange(settings.copy(notifyServerReboot = it)) }
            )
        }

        item {
            AlertToggleCard(
                title = "تنبيه ارتفاع استهلاك المعالج CPU > 90%",
                subtitle = "فحص كل 10 دقائق على الراوتر، وتنبيه واحد كحد أقصى كل ساعة",
                icon = Icons.Filled.Speed,
                checked = settings.notifyHighCpu,
                onCheckedChange = { onSettingsChange(settings.copy(notifyHighCpu = it)) }
            )
        }

        item {
            AlertToggleCard(
                title = "تنبيه زيادة مستخدمي Hotspot النشطين",
                subtitle = "فحص العدد كل 5 دقائق ورسالة واحدة عند الزيادة؛ لا يشمل PPPoE ولا يرسل أسماء المستخدمين",
                icon = Icons.Filled.PersonAdd,
                checked = settings.notifyNewActiveUser,
                onCheckedChange = { onSettingsChange(settings.copy(notifyNewActiveUser = it)) }
            )
        }

        item {
            AlertToggleCard(
                title = "ملخص يومي لحالة الراوتر",
                subtitle = "الساعة 23:55 بتوقيت الراوتر: مدة التشغيل والمعالج والذاكرة الحرة وعدد نشطي Hotspot — ليس تقرير مبيعات",
                icon = Icons.Filled.Summarize,
                checked = settings.notifyDailySummary,
                onCheckedChange = { onSettingsChange(settings.copy(notifyDailySummary = it)) }
            )
        }
    }
}

@Composable
private fun AlertToggleCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = netCraftColors().cardBg, contentColor = netCraftColors().textPrimary),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (enabled && checked) netCraftColors().accent.copy(alpha = 0.12f) else netCraftColors().surfaceMuted,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (enabled && checked) netCraftColors().accent else netCraftColors().textMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Column {
                    Text(
                        text = title,
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (enabled) netCraftColors().textMuted else netCraftColors().textMuted
                    )
                    Text(
                        text = subtitle,
                        fontFamily = CairoFontFamily,
                        fontSize = 11.sp,
                        color = netCraftColors().textMuted
                    )
                    if (!enabled) {
                        Text(
                            text = "غير مفعّل صراحة في هذا الإصدار",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = netCraftColors().warning
                        )
                    }
                }
            }

            Switch(
                checked = enabled && checked,
                onCheckedChange = if (enabled) onCheckedChange else null,
                enabled = enabled,
            )
        }
    }
}

@Composable
private fun BotCommandsTab(
    botToken: String,
    chatId: String
) {
    val commands = listOf(
        Pair("/status", "عرض حالة الراوتر: المعالج، الذاكرة، وقت التشغيل، والمستخدمين النشطين."),
        Pair("/sales", "عرض إحصائية مبيعات الكروت لليوم الحالي والإجمالي."),
        Pair("/active", "عرض قائمة أسماء المستخدمين المتصلين حالياً على الهوتسبوت."),
        Pair("/reboot", "إرسال أمر إعادة تشغيل السيرفر من هاتفك عن بعد (يتطلب تأكيد)."),
        Pair("/ping [IP]", "فحص استجابة المودم أو اتصال خادم خارجي عبر الراوتر."),
        Pair("/free_on", "تفعيل وضع الشبكة المجانية بدون كروت مؤقتاً."),
        Pair("/free_off", "إعادة إغلاق الشبكة وتفعيل نظام الكروت الفوري.")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = netCraftColors().infoContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.Terminal, contentDescription = null, tint = netCraftColors().accent)
                    Text(
                        text = "⚠️ أوامر البوت التالية غير مفعّلة بعد في هذا الإصدار؛ إرسالها إلى البوت لن ينفّذ شيئاً على الراوتر. القائمة للاطلاع على المخطط فقط:",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = netCraftColors().info
                    )
                }
            }
        }

        items(commands) { cmd ->
            Card(
                shape = RoundedCornerShape(Radii.sm),
                colors = CardDefaults.cardColors(containerColor = netCraftColors().cardBg, contentColor = netCraftColors().textPrimary),
                elevation = CardDefaults.cardElevation(1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = cmd.first,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = netCraftColors().accent
                        )
                        Text(
                            text = cmd.second,
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            color = netCraftColors().textMuted
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(Radii.xs),
                        color = netCraftColors().divider
                    ) {
                        Text(
                            text = "غير مفعّل بعد",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            color = netCraftColors().textMuted,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
