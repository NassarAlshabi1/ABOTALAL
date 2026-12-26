package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.tools.FirewallCopyEntry
import com.example.domain.tools.FirewallSection
import com.example.domain.tools.FirewallSectionState
import com.example.domain.tools.FirewallViewerLogic
import com.example.domain.tools.RouterToolsLogic
import com.example.ui.components.AppFeedback
import com.example.ui.components.FieldLimits
import com.example.ui.components.capped
import com.example.ui.components.copySensitiveText
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing
import com.example.ui.theme.netCraftColors
import com.example.ui.viewmodel.MikroTikViewModel

/**
 * Read-only Firewall viewer. Sections load sequentially on demand from
 * the current router session (never polling, never parallel, never a
 * write), each section fails alone, and every copy action states
 * exactly what was copied — including failed, unloaded, and truncated
 * sections. The full connection table is never fetched; the tracking
 * section shows settings plus the current count only.
 */
@Composable
fun FirewallScreen(
    viewModel: MikroTikViewModel,
    onBack: () -> Unit = {},
) {
    val context = LocalContext.current
    val colors = netCraftColors()
    val sections by viewModel.firewallSections.collectAsStateWithLifecycle()
    val progress by viewModel.firewallLoadProgress.collectAsStateWithLifecycle()
    val isConnected by viewModel.isConnected.collectAsStateWithLifecycle()
    val currentConnection by viewModel.currentConnection.collectAsStateWithLifecycle()

    var expandedKey by rememberSaveable {
        mutableStateOf<String?>(FirewallSection.FILTER.key)
    }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var page by remember(expandedKey, searchQuery) { mutableIntStateOf(0) }

    val expandedSection = FirewallViewerLogic.sections
        .firstOrNull { it.key == expandedKey }

    LaunchedEffect(currentConnection) { viewModel.syncFirewallSession() }
    LaunchedEffect(expandedSection, isConnected) {
        val section = expandedSection
        if (section != null && isConnected) {
            viewModel.loadFirewallSection(section)
        }
    }
    DisposableEffect(Unit) {
        onDispose { viewModel.cancelFirewallLoads() }
    }

    fun copyText(label: String, text: String, feedback: String) {
        copySensitiveText(context, label, text)
        AppFeedback.success(feedback, long = true)
    }

    fun copyAll(cancelled: Boolean) {
        val entries = firewallCopyEntries(viewModel.firewallSections.value)
        val loaded = entries.filterIsInstance<FirewallCopyEntry.Loaded>()
        val failed = entries.filterIsInstance<FirewallCopyEntry.Failed>()
        val notLoaded = entries.filterIsInstance<FirewallCopyEntry.NotLoaded>()
        val rows = loaded.sumOf { it.data.rules.size }
        val truncated = loaded.count { it.data.truncated }
        val summary = buildString {
            if (cancelled) append("أُلغي التحميل قبل اكتماله؛ ")
            append("نُسخ ${loaded.size} قسماً محمّلاً ($rows صفاً)")
            if (failed.isNotEmpty()) append("، وفشل ${failed.size} قسماً مذكوراً في النص")
            if (notLoaded.isNotEmpty()) {
                append("، ولم يُحمّل ${notLoaded.size} قسماً مذكوراً في النص")
            }
            if (truncated > 0) append("، و$truncated قسماً مقصوصاً عند حد العرض")
            append(".")
        }
        copyText(
            "جدار الحماية Firewall",
            FirewallViewerLogic.allCopyText(entries),
            summary,
        )
    }

    val loadedCount = sections.values.count { it is FirewallSectionState.Loaded }
    val retainedRows = sections.values.sumOf { it.dataOrNull?.rules?.size ?: 0 }
    val expandedState = expandedSection?.let { sections[it] }
    val expandedData = expandedState?.dataOrNull
    val filteredRules = remember(expandedData, searchQuery) {
        expandedData?.let { FirewallViewerLogic.filterRules(it, searchQuery) }
            ?: emptyList()
    }
    val pageCount = RouterToolsLogic.pageCount(
        filteredRules.size,
        FirewallViewerLogic.PAGE_SIZE,
    )
    val safePage = page.coerceIn(0, pageCount - 1)
    val pageRules = RouterToolsLogic.pageSlice(
        filteredRules,
        safePage,
        FirewallViewerLogic.PAGE_SIZE,
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                Surface(modifier = Modifier.fillMaxWidth(), shadowElevation = 6.dp) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(colors.headerGradient))
                            .statusBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = Spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = colors.textOnPrimary.copy(alpha = 0.2f),
                                modifier = Modifier
                                    .size(Spacing.touchTarget)
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button) { onBack() }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "رجوع",
                                        tint = colors.textOnPrimary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Filled.Security,
                                contentDescription = null,
                                tint = colors.textOnPrimary,
                                modifier = Modifier.size(26.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "جدار الحماية Firewall",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textOnPrimary,
                                )
                                Text(
                                    text = "عرض قراءة فقط من الراوتر الحالي — بلا أي تعديل",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 11.sp,
                                    color = colors.textOnPrimary.copy(alpha = 0.85f),
                                )
                            }
                        }
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(colors.screenBg)
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                item { Spacer(modifier = Modifier.height(Spacing.xs)) }

                item {
                    Card(
                        shape = RoundedCornerShape(Radii.md),
                        colors = CardDefaults.cardColors(
                            containerColor = colors.cardBg,
                            contentColor = colors.textPrimary,
                        ),
                        border = colors.cardBorderStroke?.let {
                            CardDefaults.outlinedCardBorder()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(Spacing.lg),
                            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                        ) {
                            Text(
                                text = "كل قسم يُقرأ عند فتحه فقط، واحداً بعد واحد، " +
                                    "حماية لمعالج الراوتر الضعيف. قسم تتبّع الاتصالات " +
                                    "يعرض الإعدادات وعدد الاتصالات الحالي فقط، " +
                                    "ولا يجلب قائمة الاتصالات الكاملة.",
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                color = colors.textSecondary,
                            )
                            Text(
                                text = "المحمّل الآن: $loadedCount من " +
                                    "${FirewallViewerLogic.sections.size} قسماً — " +
                                    "$retainedRows صفاً محفوظاً للعرض والنسخ",
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                            )
                            if (!isConnected) {
                                Text(
                                    text = "غير متصل بالراوتر؛ اتصل أولاً لتحميل أقسام Firewall.",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.error,
                                )
                            }
                            val currentProgress = progress
                            if (currentProgress != null) {
                                LinearProgressIndicator(
                                    color = colors.primary,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Text(
                                    text = "اكتمل ${currentProgress.completed} من " +
                                        "${currentProgress.total} قسماً" +
                                        if (currentProgress.currentTitleAr.isNotBlank()) {
                                            " — يقرأ الآن: ${currentProgress.currentTitleAr}"
                                        } else {
                                            ""
                                        },
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary,
                                )
                                OutlinedButton(
                                    onClick = { viewModel.cancelFirewallLoadAll() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = Spacing.touchTarget),
                                    shape = RoundedCornerShape(Radii.sm),
                                ) {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "إلغاء التحميل والنسخ بما اكتمل",
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            } else {
                                Button(
                                    onClick = {
                                        viewModel.loadAllFirewallSections { cancelled ->
                                            copyAll(cancelled)
                                        }
                                    },
                                    enabled = isConnected,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.primarySolid,
                                        contentColor = colors.textOnPrimary,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = Spacing.touchTarget),
                                    shape = RoundedCornerShape(Radii.sm),
                                ) {
                                    Icon(
                                        Icons.Filled.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "تحميل غير المحمّل ونسخ الكل",
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                OutlinedButton(
                                    onClick = { copyAll(cancelled = false) },
                                    enabled = loadedCount > 0,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = Spacing.touchTarget),
                                    shape = RoundedCornerShape(Radii.sm),
                                ) {
                                    Icon(
                                        Icons.Filled.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "نسخ المحمّل الآن فقط",
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                if (!isConnected) {
                                    Text(
                                        text = "زر التحميل معطّل لأن الراوتر غير متصل.",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 11.sp,
                                        color = colors.textMuted,
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it.capped(FieldLimits.SEARCH)
                        },
                        singleLine = true,
                        placeholder = {
                            Text(
                                "بحث داخل القسم المفتوح المحمّل…",
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Search,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        modifier = Modifier
                            .semantics {
                                contentDescription = "بحث داخل قسم Firewall المفتوح"
                            }
                            .fillMaxWidth()
                            .heightIn(min = Spacing.touchTarget),
                        shape = RoundedCornerShape(Radii.sm),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = colors.cardBg,
                            focusedContainerColor = colors.cardBg,
                        ),
                    )
                }

                FirewallViewerLogic.sections
                    .groupBy { it.groupAr }
                    .forEach { (group, groupSections) ->
                        item(key = "group-$group") {
                            Text(
                                text = "أقسام $group",
                                fontFamily = CairoFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                modifier = Modifier.padding(top = Spacing.sm),
                            )
                        }
                        groupSections.forEach { section ->
                            val state = sections[section]
                                ?: FirewallSectionState.NotLoaded
                            val expanded = expandedKey == section.key
                            item(key = "section-${section.key}") {
                                FirewallSectionHeader(
                                    section = section,
                                    state = state,
                                    expanded = expanded,
                                    onToggle = {
                                        expandedKey = if (expanded) null else section.key
                                    },
                                )
                            }
                            if (expanded) {
                                item(key = "body-${section.key}") {
                                    FirewallSectionActions(
                                        section = section,
                                        state = state,
                                        isConnected = isConnected,
                                        loadAllRunning = progress != null,
                                        onRefresh = {
                                            viewModel.loadFirewallSection(
                                                section,
                                                force = true,
                                            )
                                        },
                                        onLoad = {
                                            viewModel.loadFirewallSection(section)
                                        },
                                        onCopySection = {
                                            val entry = firewallCopyEntry(section, state)
                                            copyText(
                                                "قسم ${section.titleAr}",
                                                FirewallViewerLogic.entryCopyText(entry),
                                                when (entry) {
                                                    is FirewallCopyEntry.Loaded ->
                                                        "نُسخ قسم ${section.titleAr}: " +
                                                            "${entry.data.rules.size} من " +
                                                            "${entry.data.totalRows} صفاً" +
                                                            if (entry.data.truncated) {
                                                                " (مقصوص عند حد العرض)"
                                                            } else {
                                                                ""
                                                            }
                                                    is FirewallCopyEntry.Failed ->
                                                        "نُسخ تنبيه فشل قسم ${section.titleAr}؛ لا بيانات فيه"
                                                    is FirewallCopyEntry.NotLoaded ->
                                                        "القسم غير محمّل؛ نُسخ تنبيه بذلك فقط"
                                                },
                                            )
                                        },
                                    )
                                }
                                if (expandedData != null) {
                                    if (filteredRules.isEmpty()) {
                                        item(key = "empty-${section.key}") {
                                            Text(
                                                text = if (searchQuery.isBlank()) {
                                                    "لا عناصر في هذا القسم على الراوتر."
                                                } else {
                                                    "لا نتائج مطابقة داخل الصفوف المحمّلة؛ " +
                                                        "البحث لا يشمل غير المحمّل أو المقصوص."
                                                },
                                                fontFamily = CairoFontFamily,
                                                fontSize = 12.sp,
                                                color = colors.textMuted,
                                                modifier = Modifier.padding(
                                                    horizontal = Spacing.md,
                                                    vertical = Spacing.sm,
                                                ),
                                            )
                                        }
                                    } else {
                                        items(
                                            pageRules,
                                            key = { rule ->
                                                "${section.key}-${rule.position}-${rule.id}"
                                            },
                                        ) { rule ->
                                            FirewallRuleCard(
                                                section = section,
                                                rule = rule,
                                                onCopy = {
                                                    copyText(
                                                        "قاعدة Firewall ${rule.position}",
                                                        FirewallViewerLogic.ruleCopyText(
                                                            section,
                                                            rule,
                                                        ),
                                                        "نُسخت القاعدة ${rule.position} من ${section.titleAr}",
                                                    )
                                                },
                                            )
                                        }
                                        if (pageCount > 1) {
                                            item(key = "pager-${section.key}") {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = Spacing.xs),
                                                    horizontalArrangement =
                                                        Arrangement.SpaceBetween,
                                                    verticalAlignment =
                                                        Alignment.CenterVertically,
                                                ) {
                                                    OutlinedButton(
                                                        onClick = {
                                                            page = (safePage - 1)
                                                                .coerceAtLeast(0)
                                                        },
                                                        enabled = safePage > 0,
                                                        modifier = Modifier.heightIn(
                                                            min = Spacing.touchTarget,
                                                        ),
                                                    ) {
                                                        Text(
                                                            "السابق",
                                                            fontFamily = CairoFontFamily,
                                                        )
                                                    }
                                                    Text(
                                                        text = "صفحة ${safePage + 1} من " +
                                                            "$pageCount — ${filteredRules.size} " +
                                                            "صفاً مطابقاً",
                                                        fontFamily = CairoFontFamily,
                                                        fontSize = 12.sp,
                                                        color = colors.textSecondary,
                                                    )
                                                    OutlinedButton(
                                                        onClick = {
                                                            page = (safePage + 1)
                                                                .coerceAtMost(pageCount - 1)
                                                        },
                                                        enabled = safePage < pageCount - 1,
                                                        modifier = Modifier.heightIn(
                                                            min = Spacing.touchTarget,
                                                        ),
                                                    ) {
                                                        Text(
                                                            "التالي",
                                                            fontFamily = CairoFontFamily,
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

                item { Spacer(modifier = Modifier.height(Spacing.xl)) }
            }
        }
    }
}

private fun firewallCopyEntry(
    section: FirewallSection,
    state: FirewallSectionState,
): FirewallCopyEntry = when (state) {
    is FirewallSectionState.Loaded -> FirewallCopyEntry.Loaded(state.data)
    is FirewallSectionState.Failed -> FirewallCopyEntry.Failed(section, state.message)
    is FirewallSectionState.Loading -> state.previous
        ?.let { FirewallCopyEntry.Loaded(it) }
        ?: FirewallCopyEntry.NotLoaded(section)
    FirewallSectionState.NotLoaded -> FirewallCopyEntry.NotLoaded(section)
}

private fun firewallCopyEntries(
    states: Map<FirewallSection, FirewallSectionState>,
): List<FirewallCopyEntry> = FirewallViewerLogic.sections.map { section ->
    firewallCopyEntry(section, states[section] ?: FirewallSectionState.NotLoaded)
}
