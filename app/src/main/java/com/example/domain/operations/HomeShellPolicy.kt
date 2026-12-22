package com.example.domain.operations

import com.example.domain.tools.RouterToolsLogic

/**
 * Pure home-screen / shell policy: router-temperature alerting, numbered
 * neighbours with a confirmed Netwatch action, and honest navigation
 * guarding with a transition indicator.
 *
 * Written independently for this app, with our own texts and thresholds.
 * No Android, Room or RouterOS dependency, so every rule is regression
 * testable without a device or a weak router.
 */

// ---------------------------------------------------------------------
// Router temperature: needs-cooling alert
// ---------------------------------------------------------------------

enum class TemperatureLevel { UNKNOWN, NORMAL, WATCH, NEEDS_COOLING, STALE }

data class TemperatureAssessment(
    val level: TemperatureLevel,
    /** Measured value, kept only when it is a plausible reading. */
    val celsius: Double?,
    val messageAr: String,
    /** True only for a fresh reading at/above the cooling threshold. */
    val needsCooling: Boolean,
)

object RouterTemperaturePolicy {
    /**
     * Our conservative thresholds for a small/weak router in a hot room.
     * They deliberately match the operations health check (65/75) so the
     * home screen and the health report can never contradict each other:
     *  - below [WATCH_CELSIUS]: normal;
     *  - [WATCH_CELSIUS] up to [COOLING_CELSIUS]: watch ventilation;
     *  - at/above [COOLING_CELSIUS]: alert — the router needs cooling.
     * These are advisory only; the app never changes fan/thermal settings
     * on the router.
     */
    const val WATCH_CELSIUS = 65.0
    const val COOLING_CELSIUS = 75.0

    /** A reading older than this is shown as stale, never as current. */
    const val FRESH_WINDOW_MS = 30L * 60L * 1000L

    // Plausibility window: outside it the value is treated as unread
    // rather than displayed (a parsing artefact must not raise an alarm).
    private const val MIN_PLAUSIBLE_CELSIUS = -40.0
    private const val MAX_PLAUSIBLE_CELSIUS = 150.0

    fun assess(
        celsius: Double?,
        checkedAtEpochMs: Long,
        nowEpochMs: Long,
        connected: Boolean,
    ): TemperatureAssessment {
        if (!connected) {
            return TemperatureAssessment(
                TemperatureLevel.UNKNOWN, null,
                "الحرارة غير مقروءة: لا اتصال بالراوتر الآن.", false,
            )
        }
        if (celsius == null || celsius.isNaN() || celsius.isInfinite() ||
            celsius !in MIN_PLAUSIBLE_CELSIUS..MAX_PLAUSIBLE_CELSIUS
        ) {
            return TemperatureAssessment(
                TemperatureLevel.UNKNOWN, null,
                "الحرارة غير مقروءة بعد؛ بعض الطرازات لا تعرض حساس حرارة. " +
                    "اضغط «قراءة الحرارة» لمحاولة قراءة يدوية واحدة.", false,
            )
        }
        val shown = formatCelsius(celsius)
        val ageMs = nowEpochMs - checkedAtEpochMs
        if (checkedAtEpochMs <= 0L || ageMs > FRESH_WINDOW_MS) {
            return TemperatureAssessment(
                TemperatureLevel.STALE, celsius,
                "آخر قراءة حرارة محفوظة $shown وهي قديمة؛ حدّثها قبل الاعتماد عليها.",
                false,
            )
        }
        return when {
            celsius >= COOLING_CELSIUS -> TemperatureAssessment(
                TemperatureLevel.NEEDS_COOLING, celsius,
                "تنبيه: حرارة الراوتر $shown وتحتاج تبريداً. حسّن التهوية حوله، " +
                    "وأبعده عن الشمس ومصادر الحرارة، وخفف الحمل حتى تنخفض.",
                true,
            )
            celsius >= WATCH_CELSIUS -> TemperatureAssessment(
                TemperatureLevel.WATCH, celsius,
                "حرارة الراوتر $shown وترتفع؛ راقب التهوية حوله قبل أن تصل حد التبريد.",
                false,
            )
            else -> TemperatureAssessment(
                TemperatureLevel.NORMAL, celsius,
                "حرارة الراوتر $shown ضمن الحد المعتاد.", false,
            )
        }
    }

    fun formatCelsius(celsius: Double): String =
        if (celsius % 1.0 == 0.0) "${celsius.toInt()}°م"
        else "%.1f°م".format(java.util.Locale.US, celsius)
}

// ---------------------------------------------------------------------
// Numbered neighbours + confirmed Netwatch action
// ---------------------------------------------------------------------

/** Global (cross-page) 1-based number of the [indexInPage]-th row. */
fun <T> DashboardPage<T>.itemNumber(indexInPage: Int, pageSize: Int): Int =
    page * pageSize.coerceIn(1, DashboardPager.MAX_PAGE_SIZE) + indexInPage + 1

data class NeighborNetwatchPlan(
    val host: String,
    val intervalSeconds: Int,
    val timeoutSeconds: Int,
    val comment: String,
)

sealed interface NeighborNetwatchEligibility {
    data class Eligible(val plan: NeighborNetwatchPlan) : NeighborNetwatchEligibility
    data class Ineligible(val reasonAr: String) : NeighborNetwatchEligibility
}

object NeighborNetwatchPolicy {
    /**
     * Conservative defaults for a weak router: one ICMP check a minute,
     * monitor-only (the repository never sets up/down scripts).
     */
    const val DEFAULT_INTERVAL_SECONDS = 60
    const val DEFAULT_TIMEOUT_SECONDS = 3
    const val COMMENT = "مراقبة جهاز مجاور من الشاشة الرئيسية"

    fun eligibility(neighbor: DashboardNeighbor): NeighborNetwatchEligibility {
        val host = neighbor.address.trim()
        if (host.isEmpty()) {
            return NeighborNetwatchEligibility.Ineligible(
                "لا عنوان IP مقروء لهذا الجهاز، فلا يمكن مراقبته بـNetwatch.",
            )
        }
        val error = RouterToolsLogic.netwatchError(
            host, DEFAULT_INTERVAL_SECONDS, DEFAULT_TIMEOUT_SECONDS, COMMENT,
        )
        if (error != null) {
            return NeighborNetwatchEligibility.Ineligible(
                "عنوان هذا الجهاز غير صالح لمراقبة Netwatch: $host",
            )
        }
        return NeighborNetwatchEligibility.Eligible(
            NeighborNetwatchPlan(
                host, DEFAULT_INTERVAL_SECONDS, DEFAULT_TIMEOUT_SECONDS, COMMENT,
            ),
        )
    }

    /** Confirmation text shown before anything is written to the router. */
    fun confirmationAr(plan: NeighborNetwatchPlan): String =
        "سيُضاف قيد Netwatch لمراقبة ${plan.host} كل ${plan.intervalSeconds} ثانية " +
            "(مهلة ${plan.timeoutSeconds} ثوانٍ)، مراقبة فقط دون أي سكربت. " +
            "إن وُجد قيد للمضيف نفسه فلن يُكرَّر وسيظهر لك ذلك."
}

// ---------------------------------------------------------------------
// Navigation guard + transition loading indicator
// ---------------------------------------------------------------------

/** Typed shell destinations; [tab] is the stable persisted index. */
enum class ShellTab(val tab: Int) {
    HOME(0), HOTSPOT(1), LOG(2), NETWORK(3), USER_MANAGER(4),
    DESIGNS(5), TOOLS(6), CLOUD(7), OPERATIONS(8), SETTINGS(9);

    companion object {
        fun fromTab(tab: Int): ShellTab? = entries.firstOrNull { it.tab == tab }
        fun fromName(name: String?): ShellTab =
            entries.firstOrNull { it.name == name } ?: HOME
    }
}

data class ShellDestination(
    val tab: Int,
    val labelAr: String,
    /** Every shell destination needs a live router session in this app. */
    val requiresConnection: Boolean = true,
    /** False marks a feature that is not enabled in this build. */
    val enabled: Boolean = true,
    val disabledReasonAr: String? = null,
)

sealed interface NavigationDecision {
    data class Allowed(val destination: ShellDestination) : NavigationDecision
    data class Blocked(val reasonAr: String) : NavigationDecision
}

object HomeNavigationPolicy {
    /** Minimum time the transition indicator stays visible once shown. */
    const val MIN_LOADING_VISIBLE_MS = 300L

    val destinations: List<ShellDestination> = listOf(
        ShellDestination(0, "الرئيسية"),
        ShellDestination(1, "الهوتسبوت"),
        ShellDestination(2, "السجل"),
        ShellDestination(3, "الشبكة"),
        ShellDestination(4, "يوزر مانجر"),
        ShellDestination(5, "التصاميم"),
        ShellDestination(6, "الأدوات"),
        ShellDestination(7, "السحابة"),
        ShellDestination(8, "المزامنة والصيانة"),
        ShellDestination(9, "الإعدادات"),
    )

    fun destination(tab: Int): ShellDestination? =
        destinations.firstOrNull { it.tab == tab }

    fun destination(tab: ShellTab): ShellDestination = destination(tab.tab)!!

    fun guard(tab: ShellTab, connected: Boolean): NavigationDecision =
        guard(tab.tab, connected)

    /**
     * Honest access guard: an unknown tab, a not-yet-enabled feature, or a
     * destination that needs a router while disconnected is blocked with a
     * plain reason — never silently redirected to the home screen.
     */
    fun guard(tab: Int, connected: Boolean): NavigationDecision {
        val dest = destination(tab)
            ?: return NavigationDecision.Blocked(
                "هذه الشاشة غير موجودة في هذا الإصدار؛ لم يُفتح شيء.",
            )
        if (!dest.enabled) {
            return NavigationDecision.Blocked(
                dest.disabledReasonAr
                    ?: "ميزة «${dest.labelAr}» غير مفعّلة في هذا الإصدار بعد.",
            )
        }
        if (dest.requiresConnection && !connected) {
            return NavigationDecision.Blocked(
                "ميزة «${dest.labelAr}» تحتاج اتصالاً بالراوتر أولاً.",
            )
        }
        return NavigationDecision.Allowed(dest)
    }

    /**
     * Dashboard service cards use their own request codes (1..9); map them
     * to shell tabs here, once. An unknown code is blocked honestly
     * instead of falling back to home as if it had worked.
     */
    fun resolveDashboardRequest(code: Int, connected: Boolean): NavigationDecision {
        val tab = when (code) {
            1 -> 1 // Hotspot
            2 -> 4 // User Manager
            3 -> 2 // Log
            4 -> 3 // Interfaces / network
            5 -> 5 // Designs
            6 -> 6 // Tools
            7 -> 7 // Cloud
            8 -> 8 // Operations centre
            9 -> 9 // Settings
            else -> return NavigationDecision.Blocked(
                "هذا الاختصار غير متاح في هذا الإصدار؛ لم يُفتح شيء.",
            )
        }
        return guard(tab, connected)
    }

    /** Loading label for a transition, or null when staying put. */
    fun transitionLabelAr(fromTab: Int, toTab: Int): String? {
        if (fromTab == toTab) return null
        val dest = destination(toTab) ?: return null
        return "جارٍ فتح ${dest.labelAr}…"
    }

    /**
     * The indicator is visible while a different destination is pending,
     * and for at least [MIN_LOADING_VISIBLE_MS] so it does not flash
     * invisibly on fast devices. It never blocks longer than that once
     * the destination has actually switched.
     */
    fun isLoadingVisible(
        pendingTab: Int?,
        currentTab: Int,
        elapsedMs: Long,
    ): Boolean {
        if (pendingTab == null) return false
        if (pendingTab != currentTab) return true
        return elapsedMs < MIN_LOADING_VISIBLE_MS
    }
}
