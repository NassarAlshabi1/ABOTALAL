package com.example.domain.tools

/**
 * Pure logic for the read-only Firewall viewer: which RouterOS v6 menu
 * each section reads, the exact `.proplist` it asks for (so a weak
 * router returns only displayed fields), row mapping with secret-shaped
 * fields dropped, search matching, and the copy-text builders (one
 * rule, one section, everything loaded). No Android, no I/O, and no
 * write command anywhere: every section is a `print`.
 */
enum class FirewallSection(
    val key: String,
    val titleAr: String,
    val groupAr: String,
    val command: String,
    val proplist: String,
    val rowLimit: Int,
    val isSettings: Boolean = false,
) {
    FILTER(
        "filter", "قواعد التصفية Filter", "IPv4",
        "/ip/firewall/filter/print",
        ".id,chain,action,jump-target,address-list,address-list-timeout," +
            "protocol,src-address,dst-address,src-port,dst-port,port," +
            "in-interface,out-interface,in-interface-list,out-interface-list," +
            "src-address-list,dst-address-list,src-address-type,dst-address-type," +
            "src-mac-address,connection-state,connection-nat-state,connection-mark," +
            "packet-mark,routing-mark,connection-limit,connection-rate,limit," +
            "dst-limit,layer7-protocol,hotspot,content,tcp-flags,icmp-options," +
            "dscp,priority,ttl,log,log-prefix,comment,disabled,dynamic,invalid," +
            "packets,bytes",
        FirewallViewerLogic.RULE_ROW_LIMIT,
    ),
    NAT(
        "nat", "قواعد NAT", "IPv4",
        "/ip/firewall/nat/print",
        ".id,chain,action,jump-target,to-addresses,to-ports,protocol," +
            "src-address,dst-address,src-port,dst-port,in-interface,out-interface," +
            "in-interface-list,out-interface-list,src-address-list,dst-address-list," +
            "src-mac-address,connection-state,connection-mark,packet-mark," +
            "routing-mark,layer7-protocol,hotspot,limit,tcp-flags,log,log-prefix," +
            "comment,disabled,dynamic,invalid,packets,bytes",
        FirewallViewerLogic.RULE_ROW_LIMIT,
    ),
    MANGLE(
        "mangle", "قواعد Mangle", "IPv4",
        "/ip/firewall/mangle/print",
        ".id,chain,action,jump-target,new-connection-mark,new-packet-mark," +
            "new-routing-mark,new-mss,new-dscp,new-priority,new-ttl,passthrough," +
            "route-dst,protocol,src-address,dst-address,src-port,dst-port," +
            "in-interface,out-interface,in-interface-list,out-interface-list," +
            "src-address-list,dst-address-list,src-mac-address,connection-state," +
            "connection-mark,packet-mark,routing-mark,layer7-protocol,hotspot," +
            "limit,tcp-flags,log,log-prefix,comment,disabled,dynamic,invalid," +
            "packets,bytes",
        FirewallViewerLogic.RULE_ROW_LIMIT,
    ),
    RAW(
        "raw", "قواعد Raw", "IPv4",
        "/ip/firewall/raw/print",
        ".id,chain,action,jump-target,address-list,address-list-timeout," +
            "protocol,src-address,dst-address,src-port,dst-port,in-interface," +
            "out-interface,in-interface-list,out-interface-list,src-address-list," +
            "dst-address-list,src-mac-address,connection-mark,packet-mark," +
            "routing-mark,limit,tcp-flags,log,log-prefix,comment,disabled," +
            "dynamic,invalid,packets,bytes",
        FirewallViewerLogic.RULE_ROW_LIMIT,
    ),
    ADDRESS_LIST(
        "address_list", "قوائم العناوين Address List", "IPv4",
        "/ip/firewall/address-list/print",
        ".id,list,address,creation-time,timeout,comment,disabled,dynamic",
        FirewallViewerLogic.ADDRESS_LIST_ROW_LIMIT,
    ),
    LAYER7(
        "layer7", "بروتوكولات Layer7", "IPv4",
        "/ip/firewall/layer7-protocol/print",
        ".id,name,regexp,comment",
        FirewallViewerLogic.RULE_ROW_LIMIT,
    ),
    SERVICE_PORT(
        "service_port", "منافذ الخدمة Service Port", "IPv4",
        "/ip/firewall/service-port/print",
        ".id,name,ports,disabled,comment",
        FirewallViewerLogic.RULE_ROW_LIMIT,
    ),
    CONNECTION_TRACKING(
        "connection_tracking", "تتبّع الاتصالات Connection Tracking", "IPv4",
        "/ip/firewall/connection/tracking/print",
        "enabled,loose-tcp-tracking,max-entries,total-entries," +
            "generic-timeout,icmp-timeout,udp-timeout,udp-stream-timeout," +
            "tcp-syn-sent-timeout,tcp-syn-received-timeout,tcp-established-timeout," +
            "tcp-fin-wait-timeout,tcp-close-wait-timeout,tcp-last-ack-timeout," +
            "tcp-time-wait-timeout,tcp-close-timeout,tcp-unacked-timeout," +
            "tcp-max-retrans-timeout",
        1,
        isSettings = true,
    ),
    V6_FILTER(
        "v6_filter", "قواعد تصفية IPv6 Filter", "IPv6",
        "/ipv6/firewall/filter/print",
        ".id,chain,action,jump-target,address-list,address-list-timeout," +
            "protocol,src-address,dst-address,src-port,dst-port,in-interface," +
            "out-interface,in-interface-list,out-interface-list,src-address-list," +
            "dst-address-list,src-mac-address,connection-state,connection-mark," +
            "packet-mark,routing-mark,hop-limit,limit,log,log-prefix,comment," +
            "disabled,dynamic,invalid,packets,bytes",
        FirewallViewerLogic.RULE_ROW_LIMIT,
    ),
    V6_NAT(
        "v6_nat", "قواعد NAT لIPv6", "IPv6",
        "/ipv6/firewall/nat/print",
        ".id,chain,action,jump-target,to-addresses,to-ports,protocol," +
            "src-address,dst-address,src-port,dst-port,in-interface,out-interface," +
            "src-address-list,dst-address-list,connection-state,connection-mark," +
            "packet-mark,routing-mark,log,log-prefix,comment,disabled,dynamic," +
            "invalid,packets,bytes",
        FirewallViewerLogic.RULE_ROW_LIMIT,
    ),
    V6_MANGLE(
        "v6_mangle", "قواعد Mangle لIPv6", "IPv6",
        "/ipv6/firewall/mangle/print",
        ".id,chain,action,jump-target,new-connection-mark,new-packet-mark," +
            "new-routing-mark,new-mss,new-dscp,new-priority,passthrough,protocol," +
            "src-address,dst-address,src-port,dst-port,in-interface,out-interface," +
            "src-address-list,dst-address-list,connection-state,connection-mark," +
            "packet-mark,routing-mark,hop-limit,log,log-prefix,comment,disabled," +
            "dynamic,invalid,packets,bytes",
        FirewallViewerLogic.RULE_ROW_LIMIT,
    ),
    V6_RAW(
        "v6_raw", "قواعد Raw لIPv6", "IPv6",
        "/ipv6/firewall/raw/print",
        ".id,chain,action,jump-target,address-list,address-list-timeout," +
            "protocol,src-address,dst-address,src-port,dst-port,in-interface," +
            "out-interface,src-address-list,dst-address-list,connection-mark," +
            "packet-mark,routing-mark,hop-limit,log,log-prefix,comment,disabled," +
            "dynamic,invalid,packets,bytes",
        FirewallViewerLogic.RULE_ROW_LIMIT,
    ),
    V6_ADDRESS_LIST(
        "v6_address_list", "قوائم عناوين IPv6", "IPv6",
        "/ipv6/firewall/address-list/print",
        ".id,list,address,creation-time,timeout,comment,disabled,dynamic",
        FirewallViewerLogic.ADDRESS_LIST_ROW_LIMIT,
    ),
}

/** One displayed `key=value` field exactly as the router returned it. */
data class FirewallField(val key: String, val value: String)

/** One retained firewall row (rule, list entry, or settings row). */
data class FirewallRule(
    /** 1-based position in the router's own order. */
    val position: Int,
    /** RouterOS `.id` when the menu exposes one, else empty. */
    val id: String,
    val fields: List<FirewallField>,
) {
    fun field(key: String): String? =
        fields.firstOrNull { it.key == key }?.value?.takeIf { it.isNotBlank() }

    val chain: String? get() = field("chain")
    val action: String? get() = field("action")
    val disabled: Boolean get() = FirewallViewerLogic.parseBoolean(field("disabled")) == true
    val dynamic: Boolean get() = FirewallViewerLogic.parseBoolean(field("dynamic")) == true
    val hasDisabledField: Boolean get() = fields.any { it.key == "disabled" }
}

/** One loaded section: retained rows plus the router's real total. */
data class FirewallSectionData(
    val section: FirewallSection,
    val rules: List<FirewallRule>,
    val totalRows: Int,
    val truncated: Boolean,
    val rowLimit: Int,
)

/** What one section contributes to a copy-everything text. */
sealed interface FirewallCopyEntry {
    val section: FirewallSection

    data class Loaded(val data: FirewallSectionData) : FirewallCopyEntry {
        override val section: FirewallSection get() = data.section
    }

    data class Failed(
        override val section: FirewallSection,
        val error: String,
    ) : FirewallCopyEntry

    data class NotLoaded(override val section: FirewallSection) : FirewallCopyEntry
}

/** Per-section UI state; loading/error keep the previous data visible. */
sealed interface FirewallSectionState {
    val dataOrNull: FirewallSectionData? get() = null

    data object NotLoaded : FirewallSectionState
    data class Loading(val previous: FirewallSectionData?) : FirewallSectionState {
        override val dataOrNull: FirewallSectionData? get() = previous
    }

    data class Loaded(val data: FirewallSectionData) : FirewallSectionState {
        override val dataOrNull: FirewallSectionData? get() = data
    }

    data class Failed(
        val message: String,
        val previous: FirewallSectionData?,
    ) : FirewallSectionState {
        override val dataOrNull: FirewallSectionData? get() = previous
    }
}

/** Sequential load-all progress: sections finished out of those queued. */
data class FirewallLoadProgress(
    val completed: Int,
    val total: Int,
    val currentTitleAr: String,
)

/** Outcome of one section read on the captured router session. */
sealed interface FirewallFetchOutcome {
    data class Loaded(val data: FirewallSectionData) : FirewallFetchOutcome
    data class Failed(val message: String) : FirewallFetchOutcome

    /** The session changed mid-read; the result belongs to no router. */
    data object StaleSession : FirewallFetchOutcome
}

object FirewallViewerLogic {

    const val RULE_ROW_LIMIT = 500
    const val ADDRESS_LIST_ROW_LIMIT = 1000
    const val PAGE_SIZE = 50

    val sections: List<FirewallSection> = FirewallSection.entries

    /** RouterOS boolean words; null when absent or unrecognised. */
    fun parseBoolean(value: String?): Boolean? = when (value?.trim()?.lowercase()) {
        "yes", "true" -> true
        "no", "false" -> false
        else -> null
    }

    private val secretKeyParts = listOf(
        "password", "secret", "passphrase", "psk", "private",
        "community", "token", "auth", "key",
    )

    /** Credential-shaped keys never reach the screen or the clipboard. */
    fun isSecretKey(key: String): Boolean {
        val k = key.lowercase()
        return secretKeyParts.any { k.contains(it) }
    }

    /**
     * Maps raw router rows to display rules: secret-shaped and blank
     * fields dropped, fields ordered as requested in the `.proplist`
     * (unknown extras last, alphabetically), retained rows capped with
     * the real total kept for an explicit truncation notice. RouterOS
     * v6 API print has no server-side row limit, so the cap bounds
     * phone memory/UI/copy size, not what the router sent.
     */
    fun mapRows(
        section: FirewallSection,
        rows: List<Map<String, String>>,
    ): FirewallSectionData {
        val order = section.proplist.split(",")
            .mapIndexed { index, field -> field to index }.toMap()
        val retained = rows.take(section.rowLimit)
        val rules = retained.mapIndexed { index, row ->
            val fields = row.entries
                .filter { (key, value) ->
                    key != ".id" && value.isNotBlank() && !isSecretKey(key)
                }
                .sortedWith(
                    compareBy(
                        { order[it.key] ?: Int.MAX_VALUE },
                        { it.key },
                    )
                )
                .map { (key, value) -> FirewallField(key, value) }
            FirewallRule(
                position = index + 1,
                id = row[".id"]?.trim().orEmpty(),
                fields = fields,
            )
        }
        return FirewallSectionData(
            section = section,
            rules = rules,
            totalRows = rows.size,
            truncated = rows.size > section.rowLimit,
            rowLimit = section.rowLimit,
        )
    }

    /** Short honest headline for one row, from returned fields only. */
    fun headline(section: FirewallSection, rule: FirewallRule): String {
        val chain = rule.chain
        val action = rule.action
        if (chain != null || action != null) {
            return listOfNotNull(chain, action).joinToString(" ← ")
        }
        val name = rule.field("name")
        if (name != null) return name
        val list = rule.field("list")
        val address = rule.field("address")
        if (list != null || address != null) {
            return listOfNotNull(list, address).joinToString(" ← ")
        }
        return if (section.isSettings) "إعدادات التتبّع" else "عنصر ${rule.position}"
    }

    /** Status label from real flags; empty when the menu has none. */
    fun statusLabel(rule: FirewallRule): String = when {
        rule.disabled && rule.dynamic -> "معطّلة • ديناميكية"
        rule.disabled -> "معطّلة"
        rule.dynamic -> "ديناميكية"
        rule.hasDisabledField -> "مفعّلة"
        else -> ""
    }

    /** Search inside retained rows: headline, keys, and values. */
    fun matches(section: FirewallSection, rule: FirewallRule, query: String): Boolean {
        val q = query.trim()
        if (q.isEmpty()) return true
        if (headline(section, rule).contains(q, ignoreCase = true)) return true
        if (rule.id.contains(q, ignoreCase = true)) return true
        return rule.fields.any {
            it.key.contains(q, ignoreCase = true) ||
                it.value.contains(q, ignoreCase = true)
        }
    }

    fun filterRules(data: FirewallSectionData, query: String): List<FirewallRule> =
        if (query.isBlank()) data.rules
        else data.rules.filter { matches(data.section, it, query) }

    // ------------------------------------------------------------------
    // Copy text. Arabic headings, router fields verbatim, and every
    // failure/truncation stated inside the text itself so a pasted copy
    // can never look more complete than what was actually loaded.
    // ------------------------------------------------------------------

    fun ruleCopyText(section: FirewallSection, rule: FirewallRule): String =
        buildString {
            appendLine("قاعدة ${rule.position} — ${section.titleAr}")
            appendLine(headline(section, rule))
            if (rule.id.isNotBlank()) appendLine(".id=${rule.id}")
            rule.fields.forEach { appendLine("${it.key}=${it.value}") }
        }.trimEnd()

    fun sectionCopyText(data: FirewallSectionData): String = buildString {
        appendLine("قسم ${data.section.titleAr} (${data.section.groupAr})")
        appendLine("الأمر: ${data.section.command}")
        appendLine("العدد على الراوتر: ${data.totalRows} — المنسوخ هنا: ${data.rules.size}")
        if (data.truncated) {
            appendLine(
                "تنبيه قصّ: يُحتفظ ويُنسخ أول ${data.rowLimit} فقط من ${data.totalRows} " +
                    "حماية للهاتف والراوتر الضعيف؛ الباقي غير موجود في هذا النص."
            )
        }
        if (data.section == FirewallSection.CONNECTION_TRACKING) {
            appendLine(
                "ملاحظة: هذا القسم يعرض إعدادات التتبّع وعدد الاتصالات الحالي فقط؛ " +
                    "قائمة الاتصالات الكاملة لا تُجلب حماية لمعالج الراوتر الضعيف."
            )
        }
        if (data.rules.isEmpty()) {
            appendLine("لا عناصر في هذا القسم على الراوتر.")
        } else {
            data.rules.forEach { rule ->
                appendLine()
                appendLine(ruleCopyText(data.section, rule))
            }
        }
    }.trimEnd()

    fun entryCopyText(entry: FirewallCopyEntry): String = when (entry) {
        is FirewallCopyEntry.Loaded -> sectionCopyText(entry.data)
        is FirewallCopyEntry.Failed -> buildString {
            appendLine("قسم ${entry.section.titleAr} (${entry.section.groupAr})")
            appendLine("الأمر: ${entry.section.command}")
            appendLine("فشل تحميل هذا القسم ولم يُنسخ منه شيء: ${entry.error}")
        }.trimEnd()
        is FirewallCopyEntry.NotLoaded -> buildString {
            appendLine("قسم ${entry.section.titleAr} (${entry.section.groupAr})")
            appendLine("الأمر: ${entry.section.command}")
            appendLine("هذا القسم لم يُحمّل بعد، فلا بيانات منه في هذا النص.")
        }.trimEnd()
    }

    /**
     * Copy-everything text with an honest summary first: how many
     * sections were actually loaded, which failed or were never
     * loaded, how many rows are inside, and which sections were cut.
     */
    fun allCopyText(entries: List<FirewallCopyEntry>): String {
        val loaded = entries.filterIsInstance<FirewallCopyEntry.Loaded>()
        val failed = entries.filterIsInstance<FirewallCopyEntry.Failed>()
        val notLoaded = entries.filterIsInstance<FirewallCopyEntry.NotLoaded>()
        val retainedRows = loaded.sumOf { it.data.rules.size }
        val truncated = loaded.filter { it.data.truncated }
        return buildString {
            appendLine("جدار الحماية Firewall — RouterOS v6 (قراءة فقط)")
            appendLine(
                "الأقسام المحمّلة والمنسوخة: ${loaded.size} من ${entries.size} — " +
                    "الصفوف المنسوخة: $retainedRows"
            )
            if (failed.isNotEmpty()) {
                appendLine(
                    "أقسام فشل تحميلها ولم تُنسخ: " +
                        failed.joinToString("، ") { it.section.titleAr }
                )
            }
            if (notLoaded.isNotEmpty()) {
                appendLine(
                    "أقسام لم تُحمّل بعد ولم تُنسخ: " +
                        notLoaded.joinToString("، ") { it.section.titleAr }
                )
            }
            if (truncated.isNotEmpty()) {
                appendLine(
                    "أقسام مقصوصة عند حد العرض: " +
                        truncated.joinToString("، ") {
                            "${it.data.section.titleAr} (${it.data.rules.size} من ${it.data.totalRows})"
                        }
                )
            }
            entries.forEach { entry ->
                appendLine()
                appendLine("==============================")
                appendLine(entryCopyText(entry))
            }
        }.trimEnd()
    }
}
