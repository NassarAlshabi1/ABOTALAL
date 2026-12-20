package com.example.ui.screens

import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.OpenInNew

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import com.example.ui.theme.CairoFontFamily
import com.example.ui.viewmodel.MikroTikViewModel
import com.example.util.TelegramBotLogic
import com.example.util.TelegramHelper
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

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
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF006699),
                                        Color(0xFF0088CC),
                                        Color(0xFF0C5A60)
                                    )
                                )
                            )
                            .statusBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.2f),
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .clickable { onBack() }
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

                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "ربط وإشعارات التيليجرام",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(0xFF00C853)
                                        ) {
                                            Text(
                                                text = "VIP Bot",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "تنبيهات فورية للمبيعات وحالة السيرفر وتحكم مباشر",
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
                                    .size(36.dp)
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
                    .background(Color(0xFFF4F6F9))
            ) {
                if (secretStorageWarning) {
                    Text(
                        text = "تعذر تشفير توكن البوت بأمان؛ لن يُحفظ على الجهاز حتى يتوفر Android Keystore.",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        fontFamily = CairoFontFamily
                    )
                }
                if (currentBot.tokenDecryptFailed && botToken.isBlank()) {
                    Text(
                        text = "تعذر فك تشفير التوكن المحفوظ لهذا البوت (قد يكون تالفاً أو فُقد مفتاح التشفير). لن يُمحى التوكن المحفوظ عند الحفظ؛ أدخل توكناً جديداً صراحةً لاستبداله.",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        fontFamily = CairoFontFamily
                    )
                }
                // Tab Selection Row
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.White,
                    contentColor = Color(0xFF0088CC),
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
                                text = "أوامر السيرفر",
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
                        onBotNameChange = { botName = it; persistCurrentBot(name = it) },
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
                            persistCurrentBot(
                                token = newToken,
                                username = identity.botUsername,
                                connected = identity.isConnected,
                            )
                        },
                        chatId = chatId,
                        onChatIdChange = { chatId = it; persistCurrentBot(chat = it) },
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
                            showScriptPreviewDialog = true
                        },
                        onAddNewBot = { showAddBotDialog = true }
                    )

                    1 -> BotAlertsCustomizationTab(
                        settings = notifSettings,
                        onSettingsChange = {
                            notifSettings = it
                            TelegramHelper.saveSettings(context, it)
                            AppFeedback.success("تم حفظ تخصيصات التنبيهات")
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
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newToken,
                        onValueChange = { newToken = it },
                        label = { Text("توكن البوت (Bot Token)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newChatId,
                        onValueChange = { newChatId = it },
                        label = { Text("معرف المحادثة (Chat ID - اختياري)") },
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
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                    AppFeedback.success("تم تعيين Chat ID للمحادثة: ${candidate.displayName}")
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
                    AppFeedback.success("تم استبدال Chat ID: ${candidate.displayName}")
                }) { Text("استبدال", fontFamily = CairoFontFamily) }
            },
            dismissButton = {
                TextButton(onClick = { pendingChatCandidate = null }) {
                    Text("إبقاء الحالي", fontFamily = CairoFontFamily)
                }
            }
        )
    }

    // Dialog: Script Preview & Direct Install to Router
    if (showScriptPreviewDialog) {
        // Validate before generating: invalid token/Chat ID/name is shown as
        // an error and no script is produced (never inject raw input into
        // RouterOS source, and never crash composition on bad input).
        val scriptInputError = TelegramBotLogic.scriptInputError(botToken, chatId, botName)
        val scriptSource = if (scriptInputError == null) {
            TelegramHelper.generateRouterOsScript(botToken, chatId, botName)
        } else ""
        // Preview never shows the real token (script holds the trimmed token).
        val maskedScript = TelegramBotLogic.maskSecretIn(scriptSource, botToken.trim())
        AlertDialog(
            onDismissRequest = { showScriptPreviewDialog = false },
            title = {
                Text("تثبيت السكربت على راوتر المايكروتك", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "يقوم هذا الإجراء بإنشاء سكربت رسمي داخل نظام RouterOS باسم (telegram_notify) لإرسال التنبيهات من الراوتر مباشرة إلى التيليجرام حتى لو كان تطبيق الهاتف مغلقاً!",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = Color.DarkGray
                    )
                    if (scriptInputError != null) {
                        Text(
                            text = scriptInputError,
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = Color(0xFFDC2626)
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF1E293B),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 160.dp)
                        ) {
                            Text(
                                text = maskedScript,
                                color = Color(0xFF38BDF8),
                                fontSize = 11.sp,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        isInstallingScript = true
                        viewModel.installTelegramScript(
                            scriptName = "telegram_notify",
                            scriptSource = scriptSource,
                            onSuccess = {
                                isInstallingScript = false
                                showScriptPreviewDialog = false
                                AppFeedback.success("✅ تم تثبيت السكربت على الراوتر بنجاح!", long = true)
                            },
                            onError = { err ->
                                isInstallingScript = false
                                AppFeedback.error("فشل التثبيت: $err")
                            }
                        )
                    },
                    enabled = scriptInputError == null && !isInstallingScript,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0C5A60))
                ) {
                    if (isInstallingScript) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Text("تثبيت على الراوتر الآن 🚀", fontFamily = CairoFontFamily)
                    }
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showCopyScriptConfirm = true },
                    enabled = scriptInputError == null
                ) {
                    Text("نسخ الكود", fontFamily = CairoFontFamily)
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
                    "السكربت المنسوخ يحتوي توكن بوت Telegram بنصه الصريح. أي تطبيق يقرأ الحافظة " +
                    "يمكنه التقاط التوكن والتحكم بالبوت. انسخه فقط إذا كنت ستضعه فوراً في مكان آمن، " +
                    "وامسح الحافظة بعدها.",
                    fontFamily = CairoFontFamily, fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCopyScriptConfirm = false
                        clipboardManager.setText(
                            AnnotatedString(TelegramHelper.generateRouterOsScript(botToken, chatId, botName))
                        )
                        AppFeedback.success("تم نسخ كود السكربت للحافظة — امسحها بعد الاستخدام")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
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
    onAddNewBot: () -> Unit
) {
    var tokenVisible by remember { mutableStateOf(false) }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Multi-Bot Selection Row
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "قائمة البوتات المحفوظة (${savedBots.size})",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        TextButton(onClick = onAddNewBot) {
                            Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("إضافة بوت", fontFamily = CairoFontFamily, fontSize = 12.sp)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        savedBots.forEachIndexed { index, bot ->
                            FilterChip(
                                selected = selectedBotIndex == index,
                                onClick = { onSelectBot(index) },
                                label = {
                                    Text(
                                        text = bot.name.ifBlank { "بوت ${index + 1}" },
                                        fontFamily = CairoFontFamily,
                                        fontSize = 12.sp
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (bot.isConnected) Icons.Filled.CheckCircle else Icons.Filled.SmartToy,
                                        contentDescription = null,
                                        tint = if (bot.isConnected) Color(0xFF10B981) else Color(0xFF0088CC),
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
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "بيانات الربط والاعتماد",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF0088CC)
                    )

                    OutlinedTextField(
                        value = botName,
                        onValueChange = onBotNameChange,
                        label = { Text("اسم البوت التوضيحي", fontFamily = CairoFontFamily) },
                        leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = botToken,
                        onValueChange = onBotTokenChange,
                        label = { Text("توكن البوت (API Token)", fontFamily = CairoFontFamily) },
                        placeholder = { Text("1234567890:AAHq...") },
                        leadingIcon = { Icon(Icons.Filled.Key, contentDescription = null) },
                        visualTransformation = if (tokenVisible) VisualTransformation.None
                        else PasswordVisualTransformation(),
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
                                        Icon(Icons.Filled.NetworkCheck, contentDescription = "فحص التوكن", tint = Color(0xFF0088CC))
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
                        placeholder = { Text("مثال: 987654321 أو @channel_name") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = onFetchChatId) {
                                if (isFetchingChatId) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Filled.AutoFixHigh, contentDescription = "جلب الآي دي تلقائياً", tint = Color(0xFF10B981))
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Helper banner with instructions
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFE0F2FE),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(20.dp))
                            Text(
                                text = "💡 للحصول على الآي دي: افتح محادثة البوت بالضغط أدناه، ثم أرسل له كلمة (/start)، ثم اضغط زر العصا السحرية لجلب الـ Chat ID فوراً!",
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                color = Color(0xFF0369A1)
                            )
                        }
                    }
                }
            }
        }

        // Action Buttons Row
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "الإجراءات والاختبارات الفورية",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF0C5A60)
                    )

                    // Button: Open Telegram
                    OutlinedButton(
                        onClick = onOpenBotInTelegram,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = Color(0xFF0088CC))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("فتح المحادثة في تطبيق تيليجرام", fontFamily = CairoFontFamily, color = Color(0xFF0088CC), fontWeight = FontWeight.Bold)
                    }

                    // Button: Test Send Message
                    Button(
                        onClick = onSendTestMessage,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0088CC))
                    ) {
                        if (isSendingTestMsg) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("إرسال رسالة تجريبية لهاتفي", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Button: Direct Router Script Installation
                    Button(
                        onClick = onInstallScriptOnRouter,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0C5A60))
                    ) {
                        Icon(Icons.Filled.Bolt, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("تثبيت السكربت على المايكروتك مباشرة 🚀", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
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
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "⚠️ تنبيهات الأحداث التالية غير مفعّلة بعد في هذا الإصدار؛ تفعيل المفاتيح لا يرسل أي إشعار حالياً. السكربت المثبّت على الراوتر يرسل إشعار بدء فقط.",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color(0xFFB45309)
            )
        }
        item {
            Text(
                text = "الأحداث المخطط لها مستقبلاً:",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.DarkGray
            )
        }

        item {
            AlertToggleCard(
                title = "تنبيه بيع وتفعيل كرت جديد",
                subtitle = "يرسل إشعاراً فورياً باسم الكرت وسعره والفئة والوقت",
                icon = Icons.Filled.ConfirmationNumber,
                checked = settings.notifyNewCardSold,
                onCheckedChange = { onSettingsChange(settings.copy(notifyNewCardSold = it)) }
            )
        }

        item {
            AlertToggleCard(
                title = "تنبيه إعادة تشغيل السيرفر أو انقطاع التيار",
                subtitle = "تنبيهك فور إعادة إقلاع الراوتر وعودته للعمل",
                icon = Icons.Filled.PowerSettingsNew,
                checked = settings.notifyServerReboot,
                onCheckedChange = { onSettingsChange(settings.copy(notifyServerReboot = it)) }
            )
        }

        item {
            AlertToggleCard(
                title = "تنبيه ارتفاع استهلاك المعالج CPU > 90%",
                subtitle = "حماية الراوتر والتنبيه عند وجود ضغط غير طبيعي",
                icon = Icons.Filled.Speed,
                checked = settings.notifyHighCpu,
                onCheckedChange = { onSettingsChange(settings.copy(notifyHighCpu = it)) }
            )
        }

        item {
            AlertToggleCard(
                title = "تنبيه تسجيل دخول مستخدم نشط",
                subtitle = "إشعار عند اتصال عميل جديد بالهوتسبوت أو البروباند",
                icon = Icons.Filled.PersonAdd,
                checked = settings.notifyNewActiveUser,
                onCheckedChange = { onSettingsChange(settings.copy(notifyNewActiveUser = it)) }
            )
        }

        item {
            AlertToggleCard(
                title = "تقرير الملخص اليومي للمبيعات والأرباح",
                subtitle = "ملخص في نهاية كل يوم بعدد الكروت المباعة وإجمالي الإيراد",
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
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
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
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                // These alerts are not implemented yet: render honestly as
                // disabled (gray) regardless of the saved preference value,
                // never in the enabled blue.
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFF1F5F9),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.Gray,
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
                        color = Color.Gray
                    )
                    Text(
                        text = subtitle,
                        fontFamily = CairoFontFamily,
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "غير مفعّل بعد في هذا الإصدار",
                        fontFamily = CairoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB45309)
                    )
                }
            }

            Switch(
                checked = false,
                onCheckedChange = null,
                enabled = false,
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF0088CC))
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
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2FE)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.Terminal, contentDescription = null, tint = Color(0xFF0284C7))
                    Text(
                        text = "⚠️ أوامر البوت التالية غير مفعّلة بعد في هذا الإصدار؛ إرسالها إلى البوت لن ينفّذ شيئاً على الراوتر. القائمة للاطلاع على المخطط فقط:",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0369A1)
                    )
                }
            }
        }

        items(commands) { cmd ->
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = cmd.first,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF0088CC)
                        )
                        Text(
                            text = cmd.second,
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            color = Color.DarkGray
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFF1F5F9)
                    ) {
                        Text(
                            text = "غير مفعّل بعد",
                            fontFamily = CairoFontFamily,
                            fontSize = 10.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
