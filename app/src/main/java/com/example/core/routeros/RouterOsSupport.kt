package com.example.core.routeros

/** Single source of truth for the RouterOS generation this build supports.
 *
 *  The legacy User Manager and the maintenance wizard were validated against
 *  RouterOS 6.49.21, but all 6.x releases share the v6 API/menu family. Any
 *  non-6.x release is rejected before the connection is published. */
internal object RouterOsSupport {
    /** Release this build was actually validated against. Deliberately
     *  NOT raised to [SECURITY_MIN_VERSION] without real validation on
     *  that release — the two constants have different roles and the
     *  user-facing text names both so they do not read as a conflict. */
    const val TARGET_VERSION: String = "6.49.21"

    /** Security floor for v6: releases below this predate later security
     *  and stability fixes. Advisory only — never blocks the connection. */
    const val SECURITY_MIN_VERSION: String = "6.49.24"

    fun parseVersion(version: String): Pair<Int, Int>? {
        val match = Regex("^\\s*(\\d+)\\.(\\d+)").find(version) ?: return null
        val major = match.groupValues[1].toIntOrNull() ?: return null
        val minor = match.groupValues[2].toIntOrNull() ?: return null
        return major to minor
    }

    fun isSupported(version: String): Boolean {
        val (major, _) = parseVersion(version) ?: return false
        return major == 6
    }

    fun isExactTarget(version: String): Boolean {
        // Component-wise compare: "6.49.210" is not the 6.49.21 target (B39).
        val found = Regex("^\\s*(\\d+)\\.(\\d+)\\.(\\d+)").find(version) ?: return false
        val target = TARGET_VERSION.split(".").map { it.toInt() }
        return found.groupValues.drop(1).map { it.toInt() } == target
    }

    /**
     * Non-blocking Arabic security notice when [version] is a confidently
     * parsed v6 release below [SECURITY_MIN_VERSION]; null otherwise —
     * including unparseable values, a missing patch component, and any
     * non-v6 release, so the app never warns on a guess. Pure function of
     * the version already read during login: no extra router traffic.
     */
    fun securityWarning(version: String): String? {
        val match = Regex("^\\s*(?:\\(\\w+\\)\\s*)?(\\d+)\\.(\\d+)\\.(\\d+)\\b")
            .find(version) ?: return null
        val found = match.groupValues.drop(1).map { it.toIntOrNull() ?: return null }
        if (found[0] != 6) return null
        val floor = SECURITY_MIN_VERSION.split(".").map { it.toInt() }
        val below = found.zip(floor).firstOrNull { (a, b) -> a != b }
            ?.let { (a, b) -> a < b } ?: false
        if (!below) return null
        val shown = found.joinToString(".")
        return "تنبيه أمني: إصدار RouterOS على هذا الراوتر هو $shown، وهو دون " +
            "$SECURITY_MIN_VERSION. الإصدارات الأقدم لا تتضمن إصلاحات الأمان " +
            "والاستقرار التي صدرت بعدها، فخطّط للترقية إلى $SECURITY_MIN_VERSION " +
            "أو أحدث بعد نسخة احتياطية وفي وقت صيانة مناسب. هذا التنبيه لا يمنع " +
            "استخدام التطبيق ولا يغيّر شيئاً في الراوتر."
    }

    fun unsupportedMessage(version: String): String {
        val shown = version.trim().ifBlank { "غير معروف" }
        return "إصدار RouterOS المكتشف ($shown) غير مدعوم. هذا الإصدار من التطبيق يعمل فقط مع RouterOS v6 (6.x)؛ تم التحقق على $TARGET_VERSION، ويُنصح أمنياً بـ$SECURITY_MIN_VERSION أو أحدث."
    }
}
