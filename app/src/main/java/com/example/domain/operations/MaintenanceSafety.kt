package com.example.domain.operations

/**
 * Safety policies for expired-card maintenance, written for this app.
 *
 * Everything here is pure and evidence-based: a plan is produced only from
 * rows actually read from the router, and any ambiguity refuses the action
 * instead of guessing. RouterOS v6 on a weak box is assumed throughout —
 * callers read with proplists, sequentially, one command at a time.
 */

// ---------------------------------------------------------------------------
// Step-card presentation state
// ---------------------------------------------------------------------------

object MaintenanceStepPresentation {
    /** Short state label shown on every maintenance step card. */
    fun stateLabelAr(state: MaintenanceStepState): String = when (state) {
        MaintenanceStepState.PENDING -> "بانتظار التنفيذ"
        MaintenanceStepState.RUNNING -> "جارٍ"
        MaintenanceStepState.DONE -> "تم"
        MaintenanceStepState.FAILED -> "فشل"
    }

    /** Overall wizard progress in 0f..1f; a running step is not counted. */
    fun progressFraction(states: List<MaintenanceStepState>): Float {
        if (states.isEmpty()) return 0f
        return states.count { it == MaintenanceStepState.DONE }.toFloat() / states.size
    }

    /** While any step (or the card-repair action) runs, every other control
     *  on the maintenance screen — including back navigation — is disabled. */
    fun controlsEnabled(anyRunning: Boolean, connected: Boolean): Boolean =
        !anyRunning && connected
}

// ---------------------------------------------------------------------------
// Storage check before a router-side backup
// ---------------------------------------------------------------------------

enum class BackupStorageVerdict { OK, LOW, UNKNOWN }

data class BackupStorageAssessment(
    val verdict: BackupStorageVerdict,
    val freeBytes: Long?,
    val totalBytes: Long?,
    val requiredBytes: Long,
    val reasonAr: String,
) {
    val mayProceedWithoutConfirmation: Boolean
        get() = verdict == BackupStorageVerdict.OK
}

object BackupStoragePolicy {
    /** Floor kept free after a backup so the router can still write logs
     *  and its own state on a small-flash v6 box. */
    const val MIN_FREE_BYTES: Long = 1024L * 1024L

    /**
     * Prefix of the repository error raised when this check blocks a backup.
     * The wizard recognises it and offers a confirmed skip of the *check*
     * (the backup itself is still attempted and still required before any
     * deletion); other screens show the bounded storage failure.
     */
    const val STORAGE_BLOCK_PREFIX: String = "فحص التخزين قبل النسخ:"

    fun isStorageBlock(rawError: String?): Boolean =
        rawError?.startsWith(STORAGE_BLOCK_PREFIX) == true

    /**
     * [largestExistingBackupBytes] is the biggest same-kind backup already on
     * the router — the best local evidence for how large the new one will be.
     * Required headroom is that size plus a quarter, never below the floor.
     * Missing or unparsable space figures are UNKNOWN, never assumed fine.
     */
    fun assess(
        freeBytes: Long?,
        totalBytes: Long?,
        largestExistingBackupBytes: Long?,
    ): BackupStorageAssessment {
        val largest = largestExistingBackupBytes?.takeIf { it > 0L } ?: 0L
        val required = maxOf(MIN_FREE_BYTES, largest + largest / 4)
        if (freeBytes == null || totalBytes == null || totalBytes <= 0L || freeBytes < 0L) {
            return BackupStorageAssessment(
                verdict = BackupStorageVerdict.UNKNOWN,
                freeBytes = freeBytes,
                totalBytes = totalBytes,
                requiredBytes = required,
                reasonAr = "تعذّرت قراءة مساحة تخزين الراوتر قبل النسخ؛ " +
                    "لا يُفترض أنها كافية",
            )
        }
        if (freeBytes < required) {
            return BackupStorageAssessment(
                verdict = BackupStorageVerdict.LOW,
                freeBytes = freeBytes,
                totalBytes = totalBytes,
                requiredBytes = required,
                reasonAr = "المساحة الحرة على الراوتر (${formatBytesAr(freeBytes)}) " +
                    "أقل من الحد الآمن قبل النسخ (${formatBytesAr(required)})",
            )
        }
        return BackupStorageAssessment(
            verdict = BackupStorageVerdict.OK,
            freeBytes = freeBytes,
            totalBytes = totalBytes,
            requiredBytes = required,
            reasonAr = "المساحة الحرة كافية للنسخ (${formatBytesAr(freeBytes)})",
        )
    }

    fun formatBytesAr(bytes: Long): String = when {
        bytes >= 1024L * 1024L * 1024L ->
            String.format(java.util.Locale.US, "%.1f غيغابايت", bytes / 1073741824.0)
        bytes >= 1024L * 1024L ->
            String.format(java.util.Locale.US, "%.1f ميغابايت", bytes / 1048576.0)
        bytes >= 1024L ->
            String.format(java.util.Locale.US, "%.1f كيلوبايت", bytes / 1024.0)
        else -> "$bytes بايت"
    }
}

// ---------------------------------------------------------------------------
// Safe Hotspot-disable plan that protects the current management connection
// ---------------------------------------------------------------------------

data class HotspotServerRow(
    val id: String?,
    val name: String?,
    val interfaceName: String?,
    val disabled: Boolean,
)

data class InterfaceAddressRow(
    val interfaceName: String?,
    val cidr: String?,
    val disabled: Boolean,
)

sealed interface HotspotDisablePlan {
    /** Disable exactly [serverIds]; evidence shows the management source
     *  address is outside every subnet served by those servers and holds no
     *  Hotspot session on them. */
    data class Ready(
        val serverIds: List<String>,
        val interfaceNames: List<String>,
        val managementSourceIp: String?,
    ) : HotspotDisablePlan

    /** Ambiguous or unsafe evidence: nothing may be written. */
    data class Refused(val reasonAr: String) : HotspotDisablePlan
}

object HotspotDisablePlanner {
    /**
     * Builds the disable plan from router evidence only:
     * - [managementSourceIps]: distinct source addresses of established TCP
     *   connections to this app's API endpoint, from connection tracking.
     *   Exactly one is required; zero or several is ambiguous.
     * - [hotspotActiveAddresses]: addresses holding a live Hotspot session.
     * - [arpInterfaceNames]: interfaces the router's ARP table places the
     *   management source on (may be empty for a routed/VPN source).
     * - [interfaceAddresses]: IPv4 addresses of the Hotspot interfaces, used
     *   to prove the management source is not on a Hotspot subnet.
     *
     * Any missing identifier, unparsable address, or interface without a
     * readable subnet refuses the whole plan — a weak router mid-maintenance
     * is the worst place to discover the admin link depended on Hotspot.
     */
    fun plan(
        servers: List<HotspotServerRow>,
        managementSourceIps: List<String>,
        hotspotActiveAddresses: List<String>,
        arpInterfaceNames: List<String>,
        interfaceAddresses: List<InterfaceAddressRow>,
    ): HotspotDisablePlan {
        val enabled = servers.filter { !it.disabled }
        if (enabled.isEmpty()) {
            return HotspotDisablePlan.Ready(emptyList(), emptyList(), null)
        }
        if (enabled.any { it.id.isNullOrBlank() }) {
            return HotspotDisablePlan.Refused(
                "خادم Hotspot عامل بلا معرّف مقروء؛ رُفض التعطيل حتى لا تبقى حالة مجهولة",
            )
        }
        if (enabled.any { it.interfaceName.isNullOrBlank() }) {
            return HotspotDisablePlan.Refused(
                "تعذّرت قراءة واجهة أحد خوادم Hotspot العاملة؛ رُفض التعطيل لغموض الأدلة",
            )
        }
        val interfaces = enabled.map {
            checkNotNull(it.interfaceName) { "enabled Hotspot server without interface" }.trim()
        }.distinct()

        val sources = managementSourceIps.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (sources.size != 1) {
            return HotspotDisablePlan.Refused(
                "تعذّر تحديد عنوان مصدر اتصال الإدارة الحالي بيقين " +
                    "(${sources.size} عناوين مرشحة)؛ رُفض تعطيل Hotspot حمايةً للاتصال",
            )
        }
        val sourceIp = sources.single()
        val source = parseIpv4(sourceIp) ?: return HotspotDisablePlan.Refused(
            "عنوان مصدر اتصال الإدارة غير قابل للتحقق؛ رُفض تعطيل Hotspot حمايةً للاتصال",
        )

        if (hotspotActiveAddresses.any { it.trim() == sourceIp }) {
            return HotspotDisablePlan.Refused(
                "اتصال الإدارة الحالي نفسه جلسة Hotspot نشطة؛ " +
                    "عطّل Hotspot من شبكة إدارة مستقلة ثم أعد المحاولة",
            )
        }
        val arpInterfaces = arpInterfaceNames.map { it.trim() }
            .filter { it.isNotEmpty() }.distinct()
        if (arpInterfaces.size > 1) {
            return HotspotDisablePlan.Refused(
                "جدول ARP يضع عنوان الإدارة على أكثر من واجهة؛ رُفض التعطيل لغموض الأدلة",
            )
        }
        if (arpInterfaces.singleOrNull() in interfaces) {
            return HotspotDisablePlan.Refused(
                "يصل اتصال الإدارة الحالي عبر واجهة Hotspot نفسها؛ " +
                    "رُفض التعطيل حمايةً للاتصال",
            )
        }

        for (iface in interfaces) {
            val subnets = interfaceAddresses
                .filter { !it.disabled && it.interfaceName?.trim() == iface }
                .mapNotNull { it.cidr?.let(::parseCidr) }
            if (subnets.isEmpty()) {
                return HotspotDisablePlan.Refused(
                    "تعذّرت قراءة شبكة واجهة Hotspot ${safeInterfaceLabel(iface)}؛ رُفض التعطيل لغموض الأدلة",
                )
            }
            if (subnets.any { (network, prefix) -> contains(network, prefix, source) }) {
                return HotspotDisablePlan.Refused(
                    "عنوان اتصال الإدارة الحالي داخل شبكة واجهة Hotspot ${safeInterfaceLabel(iface)}؛ " +
                        "رُفض التعطيل حمايةً للاتصال",
                )
            }
        }

        return HotspotDisablePlan.Ready(
            serverIds = enabled.map {
                checkNotNull(it.id) { "enabled Hotspot server without id" }.trim()
            },
            interfaceNames = interfaces,
            managementSourceIp = sourceIp,
        )
    }

    /**
     * Post-execution verification: every planned server must still exist and
     * read back disabled. Returns the ids that failed verification.
     */
    fun unverifiedAfterDisable(
        plannedIds: List<String>,
        serversAfter: List<HotspotServerRow>,
    ): List<String> {
        val byId = serversAfter.mapNotNull { row -> row.id?.trim()?.let { it to row } }.toMap()
        return plannedIds.filter { id -> byId[id]?.disabled != true }
    }

    /** Router-supplied interface names enter operator text only when they
     *  are plain bounded names; anything else collapses to a generic label. */
    private fun safeInterfaceLabel(name: String): String =
        if (Regex("[A-Za-z0-9][A-Za-z0-9._-]{0,31}").matches(name)) "«$name»" else "المقصودة"

    internal fun parseIpv4(text: String): Long? {
        val parts = text.trim().split(".")
        if (parts.size != 4) return null
        var value = 0L
        for (part in parts) {
            if (part.isEmpty() || part.length > 3 || !part.all { it.isDigit() }) return null
            val octet = part.toIntOrNull() ?: return null
            if (octet > 255) return null
            value = (value shl 8) or octet.toLong()
        }
        return value
    }

    /** Parses "a.b.c.d/prefix" into (address, prefix); null when malformed. */
    internal fun parseCidr(text: String): Pair<Long, Int>? {
        val slash = text.lastIndexOf('/')
        if (slash <= 0) return null
        val address = parseIpv4(text.substring(0, slash)) ?: return null
        val prefix = text.substring(slash + 1).trim().toIntOrNull() ?: return null
        if (prefix !in 0..32) return null
        return address to prefix
    }

    private fun contains(networkAddress: Long, prefix: Int, candidate: Long): Boolean {
        if (prefix == 0) return true
        val mask = (0xFFFFFFFFL shl (32 - prefix)) and 0xFFFFFFFFL
        return (networkAddress and mask) == (candidate and mask)
    }
}

// ---------------------------------------------------------------------------
// Repair of specifically selected cards
// ---------------------------------------------------------------------------

data class CardRepairCandidate(
    val username: String,
    val active: Boolean,
    val profileExpired: Boolean,
)

data class CardRepairSelection(
    /** Confirmed cards that fresh router evidence still allows repairing. */
    val repairable: List<String>,
    /** Confirmed cards skipped because they are missing, already active, or
     *  profile-expired (re-enabling cannot restore an exhausted profile). */
    val skipped: List<String>,
)

object CardRepairPolicy {
    /** Sequential writes on a weak router: one confirmed run is bounded. */
    const val MAX_CARDS_PER_RUN: Int = 50

    /** A card is repairable only when it is disabled while its profile is
     *  still valid. Expired-profile cards belong to the cleanup flow, and
     *  active cards need no repair. */
    fun isRepairable(candidate: CardRepairCandidate): Boolean =
        candidate.username.isNotBlank() && !candidate.active && !candidate.profileExpired

    /**
     * Intersects the operator-confirmed usernames with fresh router
     * candidates. Only confirmed names are ever returned; duplicates in the
     * confirmation collapse to one repair.
     */
    fun select(
        confirmedUsernames: List<String>,
        freshCandidates: List<CardRepairCandidate>,
    ): CardRepairSelection {
        val byName = freshCandidates.associateBy { it.username }
        val confirmed = confirmedUsernames.map { it.trim() }
            .filter { it.isNotEmpty() }.distinct()
        val repairable = confirmed.filter { name ->
            byName[name]?.let(::isRepairable) == true
        }
        return CardRepairSelection(
            repairable = repairable,
            skipped = confirmed - repairable.toSet(),
        )
    }

    fun confirmationSummaryAr(usernames: List<String>): String {
        val names = usernames.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        return "سيُعاد تفعيل ${names.size} كرت محدد بالاسم: ${names.joinToString("، ")}. " +
            "لن يُمس أي كرت آخر، والكروت المنتهية الباقة أو المفعّلة أصلاً تُتخطى " +
            "بعد إعادة قراءتها من الراوتر."
    }
}
