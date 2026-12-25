package com.example.ui.screens
import com.example.ui.theme.Radii
import com.example.ui.theme.Spacing
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.local.GeneratedBatchSummary
import com.example.data.model.InterfaceStats
import com.example.data.model.RouterBackupFile
import com.example.domain.operations.DashboardActivityFact
import com.example.domain.operations.DashboardConnectionStatus
import com.example.domain.operations.DashboardNeighbor
import com.example.domain.operations.DashboardPager
import com.example.domain.operations.DashboardSnapshot
import com.example.domain.operations.NeighborNetwatchEligibility
import com.example.domain.operations.NeighborNetwatchPolicy
import com.example.domain.operations.TemperatureLevel
import com.example.domain.operations.itemNumber
import com.example.R
import com.example.ui.components.LiveLineChart
import com.example.ui.components.RefreshableListContainer
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.netCraftColors
import com.example.ui.viewmodel.MikroTikViewModel
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun RouterDetailPill(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    value: String,
    hasProgressBar: Boolean = false,
    progressFraction: Float = 0f
) {
    val colors = netCraftColors()
    Surface(
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(Radii.md),
        color = colors.textOnPrimary.copy(alpha = 0.14f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.textOnPrimary.copy(alpha = 0.88f),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = label,
                        fontFamily = CairoFontFamily,
                        color = colors.textOnPrimary.copy(alpha = 0.88f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = value,
                    fontFamily = CairoFontFamily,
                    color = colors.textOnPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (hasProgressBar) {
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(colors.textOnPrimary.copy(alpha = 0.30f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = progressFraction.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .background(colors.textOnPrimary)
                    )
                }
            }
        }
    }
}

@Composable
fun StatCardItem(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    iconTint: Color,
    iconBackground: Color,
    value: String,
    footer: String,
    onClick: () -> Unit
) {
    val colors = netCraftColors()

    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(Radii.md))
            .clip(RoundedCornerShape(Radii.md))
            .clickable(role = androidx.compose.ui.semantics.Role.Button) { onClick() },
        shape = RoundedCornerShape(Radii.md),
        color = colors.cardBg,
        border = colors.cardBorderStroke
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(9.dp),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = iconBackground,
                    modifier = Modifier.size(24.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Text(
                text = value,
                fontFamily = CairoFontFamily,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = footer,
                fontFamily = CairoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ServiceCard(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    backgroundColor: Color,
    contentColor: Color,
    hasBorder: Boolean = false,
    onClick: () -> Unit
) {
    val colors = netCraftColors()
    // Arrangement: calm card surface, tinted rounded-square icon chip
    // (backgroundColor is the chip tint, contentColor its icon ink),
    // title in primary text — same structure in light and dark.
    Surface(
        modifier = modifier
            .heightIn(min = 92.dp)
            .shadow(elevation = if (hasBorder) 1.dp else 2.dp, shape = RoundedCornerShape(Radii.lg))
            .clip(RoundedCornerShape(Radii.lg))
            .clickable(role = androidx.compose.ui.semantics.Role.Button) { onClick() },
        shape = RoundedCornerShape(Radii.lg),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = RoundedCornerShape(Radii.md),
                color = backgroundColor,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null, // decorative; title Text below is read once
                        tint = contentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.xs))

            Text(
                text = title,
                fontFamily = CairoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun WideServiceCard(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    backgroundColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    val colors = netCraftColors()

    Surface(
        modifier = modifier
            .heightIn(min = 68.dp)
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(Radii.lg))
            .clip(RoundedCornerShape(Radii.lg))
            .clickable(role = androidx.compose.ui.semantics.Role.Button) { onClick() },
        shape = RoundedCornerShape(Radii.lg),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = RoundedCornerShape(Radii.md),
                color = backgroundColor,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null, // decorative; title Text below is read once
                        tint = contentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = title,
                fontFamily = CairoFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

internal fun formatBackupFileSize(bytes: Long): String {
    val b = bytes.toDouble()
    return when {
        b >= 1024 * 1024 * 1024 -> String.format(Locale.US, "%.2f GB", b / (1024 * 1024 * 1024))
        b >= 1024 * 1024 -> String.format(Locale.US, "%.1f MB", b / (1024 * 1024))
        b >= 1024 -> String.format(Locale.US, "%.0f KB", b / 1024)
        else -> "$bytes B"
    }
}

/**
 * Dashboard live-metric card: header row (title + current value) over a
 * [LiveLineChart] rendering the rolling history sampled from routerStats.
 */
@Composable
internal fun LiveMetricCard(
    title: String,
    currentLabel: String,
    values: List<Int>,
    lineColor: Color,
    fillColor: Color,
    gridColor: Color,
    labelColor: Color,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Radii.lg),
        color = netCraftColors().cardBg,
        border = BorderStroke(1.dp, netCraftColors().cardBorder),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = labelColor,
                )
                Text(
                    text = if (values.isEmpty()) stringResource(R.string.chart_no_data) else currentLabel,
                    fontFamily = CairoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = lineColor,
                )
            }
            if (values.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.chart_no_data),
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = labelColor,
                    )
                }
            } else {
                LiveLineChart(
                    values = values.map { it.toFloat() },
                    lineColor = lineColor,
                    fillColor = fillColor,
                    gridColor = gridColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp),
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Home snapshot presentation. Everything below only renders a precomputed
// DashboardSnapshot / precomputed pages: no counting, summing or sorting
// happens during composition. A null value renders as "غير متاح" — the UI
// never substitutes an invented zero for data the app does not hold.
// ─────────────────────────────────────────────────────────────────────────────

internal const val DASHBOARD_UNAVAILABLE = "غير متاح"

/**
 * Whether the dashboard alert surface should exist at all. Alerts are
 * conditional only: an abnormal temperature reading, pending work, a
 * confirmed-expired card, or a sync conflict. A normal/unknown
 * temperature with nothing pending shows no banner (the manual
 * temperature read stays available outside the alert surface).
 */
internal fun dashboardHasAlerts(
    pendingOperations: Int,
    expiredCards: Int?,
    conflicts: Int,
    temperatureLevel: TemperatureLevel,
): Boolean =
    pendingOperations > 0 ||
        (expiredCards ?: 0) > 0 ||
        conflicts > 0 ||
        temperatureLevel == TemperatureLevel.WATCH ||
        temperatureLevel == TemperatureLevel.NEEDS_COOLING ||
        temperatureLevel == TemperatureLevel.STALE

/** Clear section heading used across the redesigned dashboard. */
@Composable
internal fun DashboardSectionTitle(title: String, subtitle: String) {
    val colors = netCraftColors()
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            fontFamily = CairoFontFamily,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = subtitle,
            fontFamily = CairoFontFamily,
            fontSize = 12.sp,
            color = colors.textSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

internal fun dashboardCountText(value: Int?): String =
    value?.let { String.format(Locale.US, "%,d", it) } ?: DASHBOARD_UNAVAILABLE

/** Minor units (100 = 1.00) as a plain amount; null stays unavailable. */
internal fun dashboardMoneyText(minorUnits: Long?): String {
    if (minorUnits == null) return DASHBOARD_UNAVAILABLE
    val sign = if (minorUnits < 0) "-" else ""
    val abs = kotlin.math.abs(minorUnits)
    return if (abs % 100L == 0L) {
        sign + String.format(Locale.US, "%,d", abs / 100L)
    } else {
        sign + String.format(Locale.US, "%,d.%02d", abs / 100L, abs % 100L)
    }
}

/** Whole currency units (card account value); null stays unavailable. */
internal fun dashboardWholeAmountText(amount: Long?): String =
    amount?.let { String.format(Locale.US, "%,d", it) } ?: DASHBOARD_UNAVAILABLE

internal fun dashboardTimestampText(epochMs: Long?): String =
    epochMs?.takeIf { it > 0L }?.let {
        java.text.SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US)
            .format(java.util.Date(it))
    } ?: DASHBOARD_UNAVAILABLE

/**
 * Sales / cards / remaining / active strip plus connection status and last
 * update, all from the precomputed [snapshot].
 */
@Composable
internal fun DashboardStatsStrip(
    snapshot: DashboardSnapshot,
    onSalesClick: () -> Unit,
    onCardsClick: () -> Unit,
    onRemainingClick: () -> Unit,
    onActiveClick: () -> Unit,
) {
    val colors = netCraftColors()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            StatCardItem(
                modifier = Modifier.weight(1f),
                title = "المبيعات المحصّلة",
                icon = Icons.Filled.PointOfSale,
                iconTint = colors.onInfoContainer,
                iconBackground = colors.infoContainer,
                value = dashboardMoneyText(snapshot.salesCollectedMinor)
                    .let { if (it == DASHBOARD_UNAVAILABLE) it else "$it ريال" },
                footer = if (snapshot.salesCollectedMinor == null) {
                    "لا تحصيل مسجل في دفتر الموزعين بعد"
                } else {
                    "من دفتر الموزعين المحلي"
                },
                onClick = onSalesClick,
            )
            StatCardItem(
                modifier = Modifier.weight(1f),
                title = "الكروت",
                icon = Icons.Filled.CreditCard,
                iconTint = colors.onWarningContainer,
                iconBackground = colors.warningContainer,
                value = dashboardCountText(snapshot.totalCards),
                footer = "يوزر مانجر ${dashboardCountText(snapshot.umCards)}" +
                    " • هوتسبوت ${dashboardCountText(snapshot.hotspotCards)}",
                onClick = onCardsClick,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            StatCardItem(
                modifier = Modifier.weight(1f),
                title = "الكروت المتبقية",
                icon = Icons.AutoMirrored.Filled.Article,
                iconTint = colors.onSuccessContainer,
                iconBackground = colors.successContainer,
                value = dashboardCountText(snapshot.remainingCards),
                footer = "صالحة للاستخدام الآن",
                onClick = onRemainingClick,
            )
            StatCardItem(
                modifier = Modifier.weight(1f),
                title = "المتصلون الآن",
                icon = Icons.Filled.Group,
                iconTint = colors.onInfoContainer,
                iconBackground = colors.infoContainer,
                value = dashboardCountText(snapshot.activeSessions),
                footer = "جلسات هوتسبوت نشطة",
                onClick = onActiveClick,
            )
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Radii.md),
            color = colors.cardBg,
            border = colors.cardBorderStroke,
            shadowElevation = 1.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.md, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(
                                if (snapshot.status == DashboardConnectionStatus.CONNECTED) {
                                    colors.success
                                } else {
                                    colors.error
                                },
                            ),
                    )
                    Text(
                        text = if (snapshot.status == DashboardConnectionStatus.CONNECTED) {
                            "متصل بالراوتر"
                        } else {
                            "غير متصل بالراوتر"
                        },
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                    )
                }
                Text(
                    text = "آخر تحديث: ${dashboardTimestampText(snapshot.lastUpdateAtEpochMs)}",
                    fontFamily = CairoFontFamily,
                    fontSize = 12.sp,
                    color = colors.textSecondary,
                )
            }
        }
    }
}

@Composable
internal fun DashboardPagerControls(
    page: Int,
    pageCount: Int,
    total: Int,
    onPageChange: (Int) -> Unit,
) {
    if (total <= 0) return
    val colors = netCraftColors()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(
            onClick = { onPageChange(page - 1) },
            enabled = page > 0,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text("السابق", fontFamily = CairoFontFamily, fontSize = 12.sp)
        }
        Text(
            text = "صفحة ${page + 1} من $pageCount • $total عنصر",
            fontFamily = CairoFontFamily,
            fontSize = 12.sp,
            color = colors.textSecondary,
        )
        TextButton(
            onClick = { onPageChange(page + 1) },
            enabled = page < pageCount - 1,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text("التالي", fontFamily = CairoFontFamily, fontSize = 12.sp)
        }
    }
}

@Composable
private fun DashboardPanelTitle(title: String, subtitle: String) {
    val colors = netCraftColors()
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            fontFamily = CairoFontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = colors.textPrimary,
        )
        Text(
            text = subtitle,
            fontFamily = CairoFontFamily,
            fontSize = 11.sp,
            color = colors.textSecondary,
        )
    }
}

@Composable
private fun DashboardEmptyText(text: String) {
    Text(
        text = text,
        fontFamily = CairoFontFamily,
        fontSize = 12.sp,
        color = netCraftColors().textSecondary,
        modifier = Modifier.padding(vertical = 6.dp),
    )
}

/**
 * Router interfaces (real state, paginated) and discovered neighbours.
 * [neighbors] is null when the app holds no neighbour data in state — the
 * panel then says so plainly instead of inventing devices; when data is
 * supplied it is paginated the same way as the interfaces.
 */
@Composable
internal fun RouterNeighborsPanel(
    interfaces: List<InterfaceStats>?,
    neighbors: List<DashboardNeighbor>?,
    onOpenTools: () -> Unit,
    neighborsLoading: Boolean = false,
    neighborsUpdatedAtEpochMs: Long = 0L,
    onRefreshNeighbors: () -> Unit = {},
    onAddNetwatch: (String, () -> Unit, (String) -> Unit) -> Unit =
        { _, _, onError -> onError("مراقبة Netwatch غير متاحة من هنا الآن") },
) {
    val colors = netCraftColors()
    var interfacePage by remember(interfaces) { mutableStateOf(0) }
    var neighborPage by remember(neighbors) { mutableStateOf(0) }
    // Neighbour awaiting explicit Netwatch confirmation, plus the
    // in-flight/result state so a double tap cannot add it twice.
    var pendingNetwatch by remember {
        mutableStateOf<com.example.domain.operations.NeighborNetwatchPlan?>(null)
    }
    var netwatchBusy by remember { mutableStateOf(false) }
    var netwatchResult by remember { mutableStateOf<String?>(null) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Radii.lg),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.cardBorder),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DashboardPanelTitle(
                title = "واجهات الراوتر والجيران",
                subtitle = "الواجهات كما قرئت من الراوتر، خمس في كل صفحة",
            )
            when {
                interfaces == null -> DashboardEmptyText(
                    "بيانات الواجهات غير متاحة الآن؛ اتصل بالراوتر وحدّث البيانات.",
                )
                interfaces.isEmpty() -> DashboardEmptyText(
                    "لم تُقرأ أي واجهة من الراوتر بعد؛ حدّث البيانات.",
                )
                else -> {
                    val page = DashboardPager.page(interfaces, interfacePage)
                    page.items.forEachIndexed { indexInPage, iface ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.surfaceSubtle, RoundedCornerShape(Radii.sm))
                                .padding(horizontal = 10.dp, vertical = Spacing.sm),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "#${page.itemNumber(indexInPage, DashboardPager.DEFAULT_PAGE_SIZE)}",
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.accent,
                                modifier = Modifier.padding(end = Spacing.sm),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = iface.name,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = iface.type.ifBlank { DASHBOARD_UNAVAILABLE },
                                    fontFamily = CairoFontFamily,
                                    fontSize = 11.sp,
                                    color = colors.textSecondary,
                                )
                            }
                            Text(
                                text = if (iface.running) "تعمل" else "متوقفة",
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (iface.running) colors.success else colors.error,
                            )
                        }
                    }
                    DashboardPagerControls(
                        page = page.page,
                        pageCount = page.pageCount,
                        total = page.total,
                        onPageChange = { interfacePage = it },
                    )
                }
            }

            HorizontalDivider(color = colors.divider)
            DashboardPanelTitle(
                title = "الأجهزة المجاورة",
                subtitle = "أجهزة مكتشفة على الشبكة المحلية",
            )
            when {
                neighbors == null -> {
                    DashboardEmptyText(
                        "بيانات الجيران غير محمّلة بعد؛ تُقرأ من الراوتر " +
                            "عند التحديث اليدوي فقط حفاظاً على راوتر ضعيف.",
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        Button(
                            onClick = onRefreshNeighbors,
                            enabled = !neighborsLoading,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(
                                if (neighborsLoading) "جارٍ القراءة..."
                                else "تحديث الجيران الآن",
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        TextButton(
                            onClick = onOpenTools,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(
                                "فتح قسم الأدوات",
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                neighbors.isEmpty() -> {
                    DashboardEmptyText(
                        "لا أجهزة مجاورة مكتشفة عند آخر قراءة يدوية.",
                    )
                    NeighborsRefreshRow(
                        loading = neighborsLoading,
                        updatedAtEpochMs = neighborsUpdatedAtEpochMs,
                        onRefresh = onRefreshNeighbors,
                    )
                }
                else -> {
                    val page = DashboardPager.page(neighbors, neighborPage)
                    page.items.forEachIndexed { indexInPage, neighbor ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.surfaceSubtle, RoundedCornerShape(Radii.sm))
                                .padding(horizontal = 10.dp, vertical = Spacing.sm),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "#${page.itemNumber(indexInPage, DashboardPager.DEFAULT_PAGE_SIZE)}",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.accent,
                                    modifier = Modifier.padding(end = Spacing.sm),
                                )
                                Text(
                                    text = neighbor.identity.ifBlank {
                                        neighbor.address.ifBlank { DASHBOARD_UNAVAILABLE }
                                    },
                                    fontFamily = CairoFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = listOf(
                                    neighbor.address,
                                    neighbor.interfaceName,
                                    neighbor.macAddress,
                                    neighbor.platform,
                                ).filter { it.isNotBlank() }
                                    .joinToString(" • ")
                                    .ifBlank { DASHBOARD_UNAVAILABLE },
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            when (val eligibility =
                                NeighborNetwatchPolicy.eligibility(neighbor)) {
                                is NeighborNetwatchEligibility.Eligible ->
                                    TextButton(
                                        onClick = {
                                            netwatchResult = null
                                            pendingNetwatch = eligibility.plan
                                        },
                                        enabled = !netwatchBusy,
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    ) {
                                        Text(
                                            "مراقبة هذا الجهاز بـNetwatch",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                is NeighborNetwatchEligibility.Ineligible ->
                                    Text(
                                        text = eligibility.reasonAr,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 11.sp,
                                        color = colors.textSecondary,
                                    )
                            }
                        }
                    }
                    netwatchResult?.let { result ->
                        Text(
                            text = result,
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                        )
                    }
                    DashboardPagerControls(
                        page = page.page,
                        pageCount = page.pageCount,
                        total = page.total,
                        onPageChange = { neighborPage = it },
                    )
                    NeighborsRefreshRow(
                        loading = neighborsLoading,
                        updatedAtEpochMs = neighborsUpdatedAtEpochMs,
                        onRefresh = onRefreshNeighbors,
                    )
                }
            }
        }
    }
    pendingNetwatch?.let { plan ->
        AlertDialog(
            onDismissRequest = { if (!netwatchBusy) pendingNetwatch = null },
            title = {
                Text(
                    "تأكيد مراقبة Netwatch",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    NeighborNetwatchPolicy.confirmationAr(plan),
                    fontFamily = CairoFontFamily,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (netwatchBusy) return@Button
                        netwatchBusy = true
                        onAddNetwatch(
                            plan.host,
                            {
                                netwatchBusy = false
                                pendingNetwatch = null
                                netwatchResult =
                                    "أُضيفت مراقبة Netwatch للمضيف ${plan.host} وتُحقق منها على الراوتر."
                            },
                            { error ->
                                netwatchBusy = false
                                pendingNetwatch = null
                                netwatchResult = error
                            },
                        )
                    },
                    enabled = !netwatchBusy,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        if (netwatchBusy) "جارٍ الإضافة والتحقق…" else "نعم، أضف المراقبة",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingNetwatch = null },
                    enabled = !netwatchBusy,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            },
        )
    }
}

@Composable
private fun NeighborsRefreshRow(
    loading: Boolean,
    updatedAtEpochMs: Long,
    onRefresh: () -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedButton(
            onClick = onRefresh,
            enabled = !loading,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text(
                if (loading) "جارٍ القراءة..." else "تحديث يدوي",
                fontFamily = CairoFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        if (updatedAtEpochMs > 0L) {
            Text(
                text = "آخر قراءة: " + java.text.SimpleDateFormat(
                    "HH:mm:ss", Locale.US,
                ).format(java.util.Date(updatedAtEpochMs)),
                fontFamily = CairoFontFamily,
                fontSize = 11.sp,
                color = netCraftColors().textSecondary,
            )
        }
    }
}

/**
 * Read-only card check (UM + Hotspot) from the dashboard. The callback
 * performs exact-name restricted reads; this panel only collects the
 * name and renders the named result.
 */
@Composable
internal fun CardCheckPanel(
    onCheck: (String, (String) -> Unit, (String) -> Unit) -> Unit,
) {
    val colors = netCraftColors()
    var name by remember { mutableStateOf("") }
    var checking by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<String?>(null) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Radii.lg),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.cardBorder),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            DashboardPanelTitle(
                title = "فحص كرت",
                subtitle = "قراءة فقط من User Manager وHotspot دون كلمة المرور ودون أي كتابة",
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم الكرت", fontFamily = CairoFontFamily) },
                    singleLine = true,
                    enabled = !checking,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        if (checking || name.isBlank()) return@Button
                        checking = true
                        result = null
                        onCheck(
                            name.trim(),
                            { summary ->
                                checking = false
                                result = summary
                            },
                            { error ->
                                checking = false
                                result = error
                            },
                        )
                    },
                    enabled = !checking && name.isNotBlank(),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        if (checking) "جارٍ الفحص..." else "فحص",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            result?.let { text ->
                Text(
                    text = text,
                    fontFamily = CairoFontFamily,
                    fontSize = 12.sp,
                    color = colors.textPrimary,
                )
            }
        }
    }
}

/**
 * Latest generated batches on this router (UM + Hotspot, newest first as
 * supplied). Tapping a row opens the matching management screen filtered
 * by that batch's profile.
 */
@Composable
internal fun RecentBatchesPanel(
    batches: List<GeneratedBatchSummary>,
    onOpenBatch: (mode: String, profileName: String) -> Unit,
) {
    val colors = netCraftColors()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Radii.lg),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.cardBorder),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            DashboardPanelTitle(
                title = "أحدث الدفعات",
                subtitle = "سجل محلي مشفر لهذا الراوتر؛ اضغط دفعة لفتح إدارتها مفلترة بباقتها",
            )
            if (batches.isEmpty()) {
                DashboardEmptyText(
                    "لا دفعات محفوظة بعد على هذا الراوتر."
                )
            } else {
                // Header row (table-like, RTL: first cell is rightmost).
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    listOf("النوع", "الباقة", "العدد", "التاريخ").forEach { title ->
                        Text(
                            text = title,
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textSecondary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                batches.forEach { batch ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .background(colors.surfaceSubtle, RoundedCornerShape(Radii.sm))
                            .clickable(role = androidx.compose.ui.semantics.Role.Button) { onOpenBatch(batch.mode, batch.profileName) }
                            .padding(horizontal = 10.dp, vertical = Spacing.sm),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (batch.mode == "HOTSPOT") "Hotspot" else "User Manager",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = batch.profileName.ifBlank { DASHBOARD_UNAVAILABLE },
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = batch.count.toString(),
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = batch.date.ifBlank { DASHBOARD_UNAVAILABLE },
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            color = colors.textSecondary,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/** Latest local activities from the snapshot; empty stays honestly empty. */
@Composable
internal fun RecentActivitiesPanel(
    activities: List<DashboardActivityFact>,
    totalActivities: Int,
    onOpenAll: () -> Unit,
) {
    val colors = netCraftColors()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Radii.lg),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.cardBorder),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DashboardPanelTitle(
                    title = "الأنشطة الحديثة",
                    subtitle = "آخر العمليات المسجلة على هذا الجهاز",
                )
                if (totalActivities > activities.size) {
                    TextButton(
                        onClick = onOpenAll,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(
                            "عرض السجل الكامل ($totalActivities)",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            if (activities.isEmpty()) {
                DashboardEmptyText("لا أنشطة مسجلة بعد على هذا الجهاز.")
            } else {
                activities.forEach { activity ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.surfaceSubtle, RoundedCornerShape(Radii.sm))
                            .padding(horizontal = 10.dp, vertical = Spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activity.action.ifBlank { DASHBOARD_UNAVAILABLE },
                                fontFamily = CairoFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (activity.details.isNotBlank()) {
                                Text(
                                    text = activity.details,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 11.sp,
                                    color = colors.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Text(
                            text = dashboardTimestampText(activity.timestampEpochMs),
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            color = colors.textSecondary,
                        )
                    }
                }
            }
        }
    }
}
