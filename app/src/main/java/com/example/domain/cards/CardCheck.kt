package com.example.domain.cards

/**
 * Read-only card check across User Manager and Hotspot. The repository
 * reads each menu with an exact-name query and a restricted `.proplist`
 * that deliberately excludes the password, so checking a card can never
 * leak or mutate its credential. Pure mapping/summary logic lives here.
 */
object CardCheck {

    enum class Mode(val labelAr: String) {
        USER_MANAGER("User Manager"),
        HOTSPOT("Hotspot"),
    }

    data class Finding(
        val mode: Mode,
        val name: String,
        val found: Boolean,
        val profile: String = "",
        val disabled: Boolean = false,
        /** UM only: assigned profile present but actual-profile empty. */
        val expired: Boolean = false,
        val uptimeUsed: String = "",
        val limitUptime: String = "",
        val bytesIn: Long = 0L,
        val bytesOut: Long = 0L,
        val comment: String = "",
        /** Live sessions; null = not read / unknown, never invented. */
        val activeSessions: Int? = null,
        val activeDetail: String = "",
    ) {
        val statusAr: String
            get() = when {
                !found -> "غير موجود"
                disabled -> "معطل"
                expired -> "منتهي الصلاحية"
                else -> "فعال"
            }
    }

    data class Result(
        val name: String,
        val findings: List<Finding>,
        val checkedAtEpochMs: Long,
    ) {
        val foundAnywhere: Boolean get() = findings.any { it.found }

        fun summaryAr(): String = buildString {
            append("فحص الكرت «$name» (قراءة فقط، دون كلمة المرور):")
            findings.forEach { finding ->
                append("\n• ${finding.mode.labelAr}: ${finding.statusAr}")
                if (finding.found) {
                    if (finding.profile.isNotBlank()) {
                        append(" — الباقة: ${finding.profile}")
                    }
                    if (finding.uptimeUsed.isNotBlank()) {
                        append(" — مستخدم: ${finding.uptimeUsed}")
                    }
                    if (finding.limitUptime.isNotBlank() &&
                        finding.limitUptime != "unlimited"
                    ) {
                        append(" — الحد: ${finding.limitUptime}")
                    }
                    if (finding.bytesIn > 0 || finding.bytesOut > 0) {
                        append(
                            " — بيانات: ↓${finding.bytesIn} ↑${finding.bytesOut} بايت"
                        )
                    }
                    finding.activeSessions?.let { count ->
                        append(" — جلسات نشطة: $count")
                        if (finding.activeDetail.isNotBlank()) {
                            append(" (${finding.activeDetail})")
                        }
                    }
                    if (finding.comment.isNotBlank()) {
                        append(" — ملاحظة: ${finding.comment}")
                    }
                }
            }
            if (!foundAnywhere) {
                append(
                    "\nلم يُعثر على الكرت في أي من النظامين على هذا الراوتر؛ " +
                        "تحقق من الاسم والراوتر المتصل."
                )
            }
        }
    }

    private fun isDisabled(value: String?): Boolean =
        value?.trim()?.lowercase() in setOf("true", "yes", "on", "1")

    /** Maps one UM user row (password intentionally never requested). */
    fun fromUmRow(name: String, row: Map<String, String>?): Finding {
        if (row == null) return Finding(Mode.USER_MANAGER, name, found = false)
        val assigned = row["profile"]?.takeIf { it.isNotBlank() }
        val actual = row["actual-profile"]?.takeIf { it.isNotBlank() }
        val uptime = row["uptime-used"] ?: row["uptime"] ?: ""
        return Finding(
            mode = Mode.USER_MANAGER,
            name = name,
            found = true,
            profile = actual ?: assigned ?: "",
            disabled = isDisabled(row["disabled"]),
            expired = assigned != null && actual == null &&
                uptime.isNotBlank() && uptime != "0s",
            uptimeUsed = uptime,
            comment = row["comment"] ?: "",
        )
    }

    /** Maps one Hotspot user row (password intentionally never requested). */
    fun fromHotspotRow(
        name: String,
        row: Map<String, String>?,
        activeRows: List<Map<String, String>>? = null,
    ): Finding {
        if (row == null) {
            return Finding(
                Mode.HOTSPOT, name, found = false,
                activeSessions = activeRows?.size,
            )
        }
        val firstActive = activeRows?.firstOrNull()
        val activeDetail = listOfNotNull(
            firstActive?.get("address")?.takeIf { it.isNotBlank() },
            firstActive?.get("uptime")?.takeIf { it.isNotBlank() },
        ).joinToString(" • ")
        return Finding(
            mode = Mode.HOTSPOT,
            name = name,
            found = true,
            profile = row["profile"] ?: "",
            disabled = isDisabled(row["disabled"]),
            uptimeUsed = row["uptime"] ?: "",
            limitUptime = row["limit-uptime"] ?: "",
            bytesIn = row["bytes-in"]?.toLongOrNull() ?: 0L,
            bytesOut = row["bytes-out"]?.toLongOrNull() ?: 0L,
            comment = row["comment"] ?: "",
            activeSessions = activeRows?.size,
            activeDetail = activeDetail,
        )
    }
}
