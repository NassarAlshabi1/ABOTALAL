package com.alqursan.mkcards.ui.dashboard

// مطابق: mkcards/ui_flet/dashboard_snapshot.py + views/dashboard_sections/router_panel.py
// حقول dataclass مستخرجة حرفياً من co_consts:
//   DashboardSnapshot: key, loaded_at, selected_router_id, selected_router_name,
//     preferred_system, router_map, plan_map, recent_batches, total_card_count,
//     recent_batch_window_count, recent_card_window_count, router_panel_state,
//     needs_overview_refresh
//   RouterPanelState: selected_router_name, overview_error, router_status_text/tone/icon,
//     router_type_value, version_value, temperature_value, temperature_requires_cooling,
//     cpu_value, active_count_value, neighbor_count_value, neighbor_rows,
//     usermanager_cards_total, hotspot_cards_total, usermanager_plan_count,
//     hotspot_plan_count, host_value, identity_value, uptime_value, memory_value,
//     memory_note, memory_progress, last_update_value
// دوال المساعدة مثبتة من البايت كود:
//   dashboard_temperature_requires_cooling(value) -> value > 40.0  (ثابت 40.0)
//   _DASHBOARD_TEMPERATURE_NUMBER_RE = [-+]?\d+(?:[.,]\d+)?
//   compact_dashboard_byte_value / format_dashboard_memory_value (used / total)

import androidx.compose.runtime.Immutable

@Immutable
data class RouterPanelState(
    val selectedRouterName: String? = null,
    val overviewError: String? = null,
    val routerStatusText: String = "",
    val routerStatusTone: String = "",        // ok | warn | error | muted
    val routerStatusIcon: String = "",        // اسم أيقونة Flet الأصلية
    val routerTypeValue: String = "",
    val versionValue: String = "",
    val temperatureValue: String = "",
    val temperatureRequiresCooling: Boolean = false,
    val cpuValue: String = "",
    val activeCountValue: String = "",
    val neighborCountValue: String = "",
    val neighborRows: List<NeighborRow> = emptyList(),
    val usermanagerCardsTotal: Int = 0,
    val hotspotCardsTotal: Int = 0,
    val usermanagerPlanCount: Int = 0,
    val hotspotPlanCount: Int = 0,
    val hostValue: String = "",
    val identityValue: String = "",
    val uptimeValue: String = "",
    val memoryValue: String = "",
    val memoryNote: String = "",
    val memoryProgress: Float? = null,
    val lastUpdateValue: String = "",
)

@Immutable
data class DashboardSnapshot(
    val key: String = "",
    val loadedAt: Long = 0L,               // datetime
    val selectedRouterId: Int? = null,
    val selectedRouterName: String? = null,
    val preferredSystem: Int = 0,
    val recentBatches: List<MkDashBatch> = emptyList(),
    val totalCardCount: Int = 0,
    val recentBatchWindowCount: Int = 0,
    val recentCardWindowCount: Int = 0,
    val routerPanelState: RouterPanelState = RouterPanelState(),
    val needsOverviewRefresh: Boolean = false,
)

/** صف دفعة مختصر للأنشطة الحديثة — name/prefix/count/created_at (dashboard_snapshot) */
@Immutable
data class MkDashBatch(
    val name: String,
    val prefix: String,
    val count: Int,
    val createdAt: String,
)

/** صف جار مكتشف — أعمدة الجدول نصوص ثنائية مضمّنة في _neighbor_column_label */
data class NeighborRow(
    val identity: String,
    val address: String,
    val addressFamily: String,   // IPv4/IPv6 عنوان
    val macAddress: String,
    val platform: String,
    val version: String,
    val board: String,
    val uptime: String,
    val age: String,
    val discoveredBy: String,
)

// ---------- دوال المساعدة المثبتة من البايت كود ----------

/** عتبة التبريد المثبتة: ثابت 40.0 في dashboard_snapshot (nums) */
const val DASHBOARD_COOLING_THRESHOLD: Float = 40.0f

/** dashboard_temperature_requires_cooling: «RouterOS temperature label exceeds the cooling threshold» */
fun dashboardTemperatureRequiresCooling(value: Float?): Boolean =
    value != null && value > DASHBOARD_COOLING_THRESHOLD

/** استخراج الرقم من تسمية الحرارة عبر النمط المثبت [-+]?\d+(?:[.,]\d+)? */
fun dashboardTemperatureNumber(label: String): Float? {
    val regex = Regex("[-+]?\\d+(?:[.,]\\d+)?")
    val match = regex.find(label) ?: return null
    return match.value.replace(',', '.').toFloatOrNull()
}

/** compact_dashboard_byte_value: «Keep byte labels compact without discarding meaningful fractions» */
fun compactDashboardByteValue(value: Long): String {
    if (value < 1024) return "$value"
    val kb = value / 1024.0
    if (kb < 1024) return trimFraction(kb) + "K"
    val mb = kb / 1024.0
    if (mb < 1024) return trimFraction(mb) + "M"
    val gb = mb / 1024.0
    return trimFraction(gb) + "G"
}

private fun trimFraction(v: Double): String =
    if (v >= 100) v.toInt().toString() else String.format("%.1f", v).removeSuffix(".0")

/** format_dashboard_memory_value: «Format the compact dashboard metric in used / total order» */
fun formatDashboardMemoryValue(used: Long, total: Long): String =
    "${compactDashboardByteValue(used)} / ${compactDashboardByteValue(total)}"
