package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.tools.FirewallRule
import com.example.domain.tools.FirewallSection
import com.example.domain.tools.FirewallSectionData
import com.example.domain.tools.FirewallSectionState
import com.example.domain.tools.FirewallViewerLogic
import com.example.ui.components.LtrText
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing
import com.example.ui.theme.netCraftColors

/**
 * Firewall viewer building blocks: section header/status, section
 * actions with honest load states, and one rule card with copy.
 * Split from FirewallScreen so each file stays cohesive.
 */
@Composable
internal fun FirewallSectionHeader(
    section: FirewallSection,
    state: FirewallSectionState,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val colors = netCraftColors()
    Card(
        shape = RoundedCornerShape(Radii.md),
        colors = CardDefaults.cardColors(
            containerColor = colors.cardBg,
            contentColor = colors.textPrimary,
        ),
        border = colors.cardBorderStroke?.let { CardDefaults.outlinedCardBorder() },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Spacing.touchTarget)
                .clickable(role = Role.Button) { onToggle() }
                .padding(horizontal = Spacing.lg, vertical = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = section.titleAr,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    fontFamily = CairoFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                )
                LtrText(
                    text = section.command,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            FirewallStatusChip(state = state)
            Icon(
                imageVector = if (expanded) {
                    Icons.Filled.ExpandLess
                } else {
                    Icons.Filled.ExpandMore
                },
                contentDescription = if (expanded) {
                    "إغلاق قسم ${section.titleAr}"
                } else {
                    "فتح قسم ${section.titleAr}"
                },
                tint = colors.textMuted,
            )
        }
    }
}

@Composable
internal fun FirewallStatusChip(state: FirewallSectionState) {
    val colors = netCraftColors()
    val (label, container, content) = when (state) {
        FirewallSectionState.NotLoaded -> Triple(
            "غير محمّل",
            colors.surfaceMuted,
            colors.textSecondary,
        )
        is FirewallSectionState.Loading -> Triple(
            "جارٍ القراءة…",
            colors.infoContainer,
            colors.onInfoContainer,
        )
        is FirewallSectionState.Loaded -> Triple(
            if (state.data.truncated) {
                "${state.data.rules.size} من ${state.data.totalRows}"
            } else {
                "${state.data.totalRows} صفاً"
            },
            colors.successContainer,
            colors.onSuccessContainer,
        )
        is FirewallSectionState.Failed -> Triple(
            "فشل التحميل",
            colors.errorContainer,
            colors.onErrorContainer,
        )
    }
    Surface(shape = RoundedCornerShape(Radii.xs), color = container) {
        Text(
            text = label,
            fontFamily = CairoFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = content,
            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 2.dp),
        )
    }
}

@Composable
internal fun FirewallSectionActions(
    section: FirewallSection,
    state: FirewallSectionState,
    isConnected: Boolean,
    loadAllRunning: Boolean,
    onRefresh: () -> Unit,
    onLoad: () -> Unit,
    onCopySection: () -> Unit,
) {
    val colors = netCraftColors()
    val data = state.dataOrNull
    Card(
        shape = RoundedCornerShape(Radii.md),
        colors = CardDefaults.cardColors(
            containerColor = colors.cardBgAlt,
            contentColor = colors.textPrimary,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            when (state) {
                FirewallSectionState.NotLoaded -> Text(
                    text = if (isConnected) {
                        "لم يُقرأ هذا القسم بعد؛ اضغط تحميل القسم لقراءته من الراوتر."
                    } else {
                        "غير متصل بالراوتر؛ لا يمكن قراءة هذا القسم الآن."
                    },
                    fontFamily = CairoFontFamily,
                    fontSize = 12.sp,
                    color = colors.textSecondary,
                )
                is FirewallSectionState.Loading -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    CircularProgressIndicator(
                        color = colors.primary,
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                    )
                    Text(
                        text = if (state.previous != null) {
                            "جارٍ تحديث القسم؛ البيانات السابقة معروضة حتى يصل الجديد."
                        } else {
                            "جارٍ قراءة القسم من الراوتر…"
                        },
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                    )
                }
                is FirewallSectionState.Loaded -> FirewallDataSummary(data = state.data)
                is FirewallSectionState.Failed -> {
                    Text(
                        text = state.message,
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.error,
                    )
                    if (state.previous != null) {
                        Text(
                            text = "البيانات المعروضة أدناه من قراءة سابقة وقديمة.",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = colors.warning,
                        )
                        FirewallDataSummary(data = state.previous)
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                if (state is FirewallSectionState.NotLoaded ||
                    state is FirewallSectionState.Failed
                ) {
                    Button(
                        onClick = onLoad,
                        enabled = isConnected && !loadAllRunning,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primarySolid,
                            contentColor = colors.textOnPrimary,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = Spacing.touchTarget),
                        shape = RoundedCornerShape(Radii.sm),
                    ) {
                        Text(
                            if (state is FirewallSectionState.Failed) {
                                "إعادة المحاولة"
                            } else {
                                "تحميل القسم"
                            },
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onRefresh,
                        enabled = isConnected && !loadAllRunning &&
                            state !is FirewallSectionState.Loading,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = Spacing.touchTarget),
                        shape = RoundedCornerShape(Radii.sm),
                    ) {
                        Icon(
                            Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "تحديث القسم",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                OutlinedButton(
                    onClick = onCopySection,
                    enabled = data != null || state is FirewallSectionState.Failed,
                    modifier = Modifier
                        .weight(1f)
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
                        "نسخ القسم",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
internal fun FirewallDataSummary(data: FirewallSectionData) {
    val colors = netCraftColors()
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Text(
            text = "العدد على الراوتر: ${data.totalRows} — المعروض والمحفوظ للنسخ: " +
                "${data.rules.size}",
            fontFamily = CairoFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
        )
        if (data.truncated) {
            Text(
                text = "تنبيه قصّ معلن: يُعرض ويُنسخ أول ${data.rowLimit} فقط من " +
                    "${data.totalRows} حماية للهاتف؛ البحث داخل المعروض فقط.",
                fontFamily = CairoFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = colors.warning,
            )
        }
        if (data.section == FirewallSection.CONNECTION_TRACKING) {
            val rule = data.rules.firstOrNull()
            val count = rule?.field("total-entries") ?: rule?.field("connection-count")
            val max = rule?.field("max-entries")
            Text(
                text = when {
                    count != null && max != null ->
                        "عدد الاتصالات الحالي: $count من حد أقصى $max. " +
                            "قائمة الاتصالات الكاملة لا تُجلب حماية للراوتر الضعيف."
                    count != null ->
                        "عدد الاتصالات الحالي: $count. " +
                            "قائمة الاتصالات الكاملة لا تُجلب حماية للراوتر الضعيف."
                    else ->
                        "عدد الاتصالات الحالي غير متاح من رد هذا الراوتر؛ " +
                            "لم تُجلب قائمة الاتصالات الكاملة حماية لمعالجه الضعيف."
                },
                fontFamily = CairoFontFamily,
                fontSize = 12.sp,
                color = colors.textSecondary,
            )
        }
    }
}

@Composable
internal fun FirewallRuleCard(
    section: FirewallSection,
    rule: FirewallRule,
    onCopy: () -> Unit,
) {
    val colors = netCraftColors()
    Card(
        shape = RoundedCornerShape(Radii.md),
        colors = CardDefaults.cardColors(
            containerColor = colors.cardBg,
            contentColor = colors.textPrimary,
        ),
        border = colors.cardBorderStroke?.let { CardDefaults.outlinedCardBorder() },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.primaryContainer,
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = rule.position.toString(),
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onPrimaryContainer,
                        )
                    }
                }
                LtrText(
                    text = FirewallViewerLogic.headline(section, rule),
                    modifier = Modifier.weight(1f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                )
                val status = FirewallViewerLogic.statusLabel(rule)
                if (status.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(Radii.xs),
                        color = when {
                            rule.disabled -> colors.errorContainer
                            rule.dynamic -> colors.warningContainer
                            else -> colors.successContainer
                        },
                    ) {
                        Text(
                            text = status,
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                rule.disabled -> colors.onErrorContainer
                                rule.dynamic -> colors.onWarningContainer
                                else -> colors.onSuccessContainer
                            },
                            modifier = Modifier.padding(
                                horizontal = Spacing.sm,
                                vertical = 2.dp,
                            ),
                        )
                    }
                }
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.size(Spacing.touchTarget),
                ) {
                    Icon(
                        Icons.Filled.ContentCopy,
                        contentDescription = "نسخ القاعدة ${rule.position} من ${section.titleAr}",
                        tint = colors.primary,
                    )
                }
            }
            val chain = rule.chain
            val action = rule.action
            if (chain != null || action != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    if (chain != null) {
                        FirewallTechnicalChip(label = "chain", value = chain)
                    }
                    if (action != null) {
                        FirewallTechnicalChip(label = "action", value = action)
                    }
                }
            }
            if (rule.id.isNotBlank()) {
                FirewallFieldRow(key = ".id", value = rule.id)
            }
            rule.fields.forEach { field ->
                FirewallFieldRow(key = field.key, value = field.value)
            }
        }
    }
}

@Composable
internal fun FirewallTechnicalChip(label: String, value: String) {
    val colors = netCraftColors()
    Surface(shape = RoundedCornerShape(Radii.xs), color = colors.surfaceMuted) {
        LtrText(
            text = "$label=$value",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textSecondary,
            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 2.dp),
        )
    }
}

@Composable
internal fun FirewallFieldRow(key: String, value: String) {
    val colors = netCraftColors()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        LtrText(
            text = key,
            modifier = Modifier.weight(0.9f),
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = colors.textMuted,
        )
        LtrText(
            text = value,
            modifier = Modifier.weight(1.1f),
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = colors.textSecondary,
        )
    }
}
