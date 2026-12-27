package com.example.domain.tools

import com.example.core.routeros.RouterOsInputValidation

/**
 * Pure logic for the diagnostic tools: which RouterOS menu each section
 * reads, the exact `.proplist` it asks for (so a weak router returns
 * only displayed fields), the retained-row cap with explicit truncation,
 * honest Ping/Traceroute formatting (only fields the router returned),
 * and Netwatch/IP-binding input validation. No Android, no I/O.
 */
object RouterToolsLogic {

    data class SectionSpec(
        val command: String,
        val proplist: String,
        val rowLimit: Int = DEFAULT_ROW_LIMIT,
    )

    const val DEFAULT_ROW_LIMIT = 500
    const val CONNECTIONS_ROW_LIMIT = 300
    const val PAGE_SIZE = 50

    /**
     * Every generic section and its read. Proplists contain only fields
     * the UI maps; credential-shaped fields (password/secret/community…)
     * are never requested. Single-row menus (resource/health/…) omit
     * `.id`, which those menus do not expose in RouterOS v6.
     */
    val sections: Map<String, SectionSpec> = mapOf(
        "dhcp_server" to SectionSpec(
            "/ip/dhcp-server/print",
            ".id,name,interface,lease-time,address-pool,disabled,comment"
        ),
        "ip_addresses" to SectionSpec(
            "/ip/address/print",
            ".id,address,network,interface,disabled,comment"
        ),
        "dhcp_leases" to SectionSpec(
            "/ip/dhcp-server/lease/print",
            ".id,address,mac-address,host-name,status,expires-after,disabled,comment"
        ),
        "dhcp_relay" to SectionSpec(
            "/ip/dhcp-relay/print",
            ".id,name,interface,dhcp-server,local-address,disabled,comment"
        ),
        "nat" to SectionSpec(
            "/ip/firewall/nat/print",
            ".id,chain,action,src-address,dst-address,protocol,out-interface,disabled,comment"
        ),
        "dns" to SectionSpec(
            "/ip/dns/static/print",
            ".id,name,address,type,ttl,disabled,comment"
        ),
        "blocked_sites" to SectionSpec(
            "/ip/dns/static/print",
            ".id,name,address,type,ttl,disabled,comment"
        ),
        "address_lists" to SectionSpec(
            "/ip/firewall/address-list/print",
            ".id,list,address,timeout,disabled,comment"
        ),
        "firewall_filter" to SectionSpec(
            "/ip/firewall/filter/print",
            ".id,chain,action,src-address,dst-address,protocol,in-interface,disabled,comment"
        ),
        "arp" to SectionSpec(
            "/ip/arp/print",
            ".id,address,mac-address,interface,status,disabled,comment"
        ),
        "mangle" to SectionSpec(
            "/ip/firewall/mangle/print",
            ".id,chain,action,src-address,dst-address,protocol,in-interface,disabled,comment"
        ),
        "connections" to SectionSpec(
            "/ip/firewall/connection/print",
            ".id,src-address,dst-address,protocol,tcp-state,timeout",
            CONNECTIONS_ROW_LIMIT
        ),
        "queues" to SectionSpec(
            "/queue/simple/print",
            ".id,name,target,max-limit,rate,disabled,comment"
        ),
        "neighbors" to SectionSpec(
            "/ip/neighbor/print",
            ".id,identity,address,interface,mac-address,platform,version"
        ),
        "resources" to SectionSpec(
            "/system/resource/print",
            "version,board-name,uptime,cpu-load,free-memory,total-memory"
        ),
        "routerboard" to SectionSpec(
            "/system/routerboard/print",
            "model,serial-number,firmware-type,current-firmware,upgrade-firmware"
        ),
        "health" to SectionSpec(
            "/system/health/print",
            "name,value,type"
        ),
        "logs" to SectionSpec(
            "/log/print",
            "time,topics,message"
        ),
        "users" to SectionSpec(
            "/user/print",
            ".id,name,group,last-logged-in,disabled,comment"
        ),
        "backup" to SectionSpec(
            "/file/print",
            ".id,name,type,size,creation-time"
        ),
        "fetch" to SectionSpec(
            "/file/print",
            ".id,name,type,size,creation-time"
        ),
        "layer7" to SectionSpec(
            "/ip/firewall/layer7-protocol/print",
            ".id,name,regexp,comment"
        ),
        "bandwidth_test" to SectionSpec(
            "/tool/bandwidth-server/print",
            "enabled,max-session-count,authenticate,allocate-udp-ports-from"
        ),
        "sniffer" to SectionSpec(
            "/tool/sniffer/print",
            "filter-interface,filter-ip-address,memory-limit,file-name,running"
        ),
        "netwatch" to SectionSpec(
            "/tool/netwatch/print",
            ".id,host,interval,timeout,status,since,disabled,comment"
        ),
        "graphing" to SectionSpec(
            "/tool/graphing/print",
            ".id,interface,allow-address,store-on-disk,disabled,comment"
        ),
        "graphing_interface" to SectionSpec(
            "/tool/graphing/interface/print",
            ".id,interface,allow-address,store-on-disk,disabled,comment"
        ),
        // The e-mail username is deliberately not requested or shown.
        "email" to SectionSpec(
            "/tool/e-mail/print",
            "server,from,port"
        ),
        "sms" to SectionSpec(
            "/tool/sms/print",
            "port,number,channel,allowed-number"
        ),
        "ip_bindings" to SectionSpec(
            "/ip/hotspot/ip-binding/print",
            ".id,mac-address,address,to-address,server,type,disabled,comment"
        ),
    )

    data class CappedRows<T>(
        val rows: List<T>,
        val totalRows: Int,
        val truncated: Boolean,
        val rowLimit: Int,
    )

    /**
     * Caps retained rows. RouterOS v6 API print has no server-side row
     * limit, so the router still returns every row (shrunk by the
     * proplist); the cap bounds phone memory/UI work and the truncation
     * is always announced with the real total, never hidden.
     */
    fun <T> capRows(rows: List<T>, rowLimit: Int): CappedRows<T> {
        val limit = rowLimit.coerceAtLeast(1)
        return CappedRows(
            rows = rows.take(limit),
            totalRows = rows.size,
            truncated = rows.size > limit,
            rowLimit = limit,
        )
    }

    /**
     * RouterOS duration (validity/uptime-limit): components like 4w2d,
     * each unit at most once, total strictly positive and at most ten
     * years. A shape-only regex accepted 0s (instant expiry on a sold
     * card), 999999999999w (router-side overflow) and 1d1d.
     */
    fun isRouterOsDuration(value: String): Boolean {
        val trimmed = value.trim()
        if (trimmed.isEmpty() || trimmed.length > 32) return false
        val component = Regex("(\\d+)([smhdw])", RegexOption.IGNORE_CASE)
        var rest = trimmed
        var totalSeconds = 0L
        val seenUnits = mutableSetOf<Char>()
        while (rest.isNotEmpty()) {
            val match = component.matchAt(rest, 0) ?: return false
            val amount = match.groupValues[1].toLongOrNull() ?: return false
            val unit = match.groupValues[2].lowercase()[0]
            if (!seenUnits.add(unit)) return false
            val unitSeconds = when (unit) {
                's' -> 1L; 'm' -> 60L; 'h' -> 3_600L; 'd' -> 86_400L; else -> 604_800L
            }
            if (amount > MAX_DURATION_SECONDS / unitSeconds) return false
            totalSeconds += amount * unitSeconds
            if (totalSeconds > MAX_DURATION_SECONDS) return false
            rest = rest.substring(match.value.length)
        }
        return totalSeconds > 0L
    }

    private const val MAX_DURATION_SECONDS = 10L * 365L * 86_400L

    fun pageCount(itemCount: Int, pageSize: Int = PAGE_SIZE): Int {
        val size = pageSize.coerceAtLeast(1)
        return if (itemCount <= 0) 1
        else ((itemCount.toLong() + size - 1L) / size).toInt()
    }

    fun <T> pageSlice(items: List<T>, page: Int, pageSize: Int = PAGE_SIZE): List<T> {
        val size = pageSize.coerceAtLeast(1)
        val safePage = page.coerceIn(0, pageCount(items.size, size) - 1)
        return items.drop(safePage * size).take(size)
    }

    // ------------------------------------------------------------------
    // Ping / Traceroute formatting: only router-returned fields.
    // ------------------------------------------------------------------

    /**
     * Formats /ping rows. A field the router did not return is omitted —
     * never replaced with an invented size/TTL/time. Timeout rows are
     * shown from their real `status`.
     */
    fun formatPingRows(target: String, rows: List<Map<String, String>>): String {
        if (rows.isEmpty()) return "لم يتم تلقي أي رد من المضيف: $target"
        var received = 0
        val lines = rows.map { row ->
            val host = row["host"]?.takeIf { it.isNotBlank() } ?: target
            val status = row["status"]?.takeIf { it.isNotBlank() }
            val time = row["time"]?.takeIf { it.isNotBlank() }
            if (time != null || (status != null && status.contains("ttl", ignoreCase = true))) {
                received++
            }
            buildString {
                append("Reply from $host")
                row["size"]?.takeIf { it.isNotBlank() }?.let { append(": bytes=$it") }
                time?.let { append(" time=$it") }
                row["ttl"]?.takeIf { it.isNotBlank() }?.let { append(" TTL=$it") }
                status?.let { append(" status=$it") }
                if (time == null && status == null) append(": (لا زمن ولا حالة في رد الراوتر)")
            }
        }
        return (lines + "— أُرسل ${rows.size}، ووصل رد بزمن/حالة من $received").joinToString("\n")
    }

    const val TRACEROUTE_MAX_HOPS = 15
    const val TRACEROUTE_TIMEOUT = "1s"

    /**
     * Formats /tool/traceroute rows (count=1 round, max-hops capped by
     * the caller). Only returned fields are shown; hops without an
     * address are marked as such instead of being given a fake one.
     */
    fun formatTracerouteRows(target: String, rows: List<Map<String, String>>): String {
        if (rows.isEmpty()) return "لم يُعد الراوتر أي قفزات نحو: $target"
        val capped = rows.take(TRACEROUTE_MAX_HOPS + 5)
        val lines = capped.mapIndexed { index, row ->
            val address = row["address"]?.takeIf { it.isNotBlank() }
            buildString {
                append("${index + 1}. ")
                append(address ?: "* (لا عنوان في رد الراوتر)")
                row["last"]?.takeIf { it.isNotBlank() }?.let { append("  last=$it") }
                row["avg"]?.takeIf { it.isNotBlank() }?.let { append("  avg=$it") }
                row["loss"]?.takeIf { it.isNotBlank() }?.let { append("  loss=$it%") }
                row["status"]?.takeIf { it.isNotBlank() }?.let { append("  status=$it") }
            }
        }
        val note = if (rows.size > capped.size) {
            listOf("— اقتُطعت النتيجة عند ${capped.size} صفاً من ${rows.size}")
        } else emptyList()
        return (lines + note).joinToString("\n")
    }

    // ------------------------------------------------------------------
    // Netwatch / IP-binding validation (no free-form scripts, ever).
    // ------------------------------------------------------------------

    const val NETWATCH_MIN_INTERVAL_SECONDS = 10
    const val NETWATCH_MAX_INTERVAL_SECONDS = 3600
    const val NETWATCH_MAX_TIMEOUT_SECONDS = 30

    /**
     * Validates a Netwatch entry. Up/down scripts are not accepted at
     * all: entries created here only monitor and report status.
     * Returns an Arabic error or null.
     */
    fun netwatchError(
        host: String,
        intervalSeconds: Int,
        timeoutSeconds: Int,
        comment: String,
    ): String? {
        RouterOsInputValidation.pingTargetError(host, 1)?.let {
            return "مضيف Netwatch غير صالح؛ أدخل IP أو اسم مضيف فقط"
        }
        if (intervalSeconds !in NETWATCH_MIN_INTERVAL_SECONDS..NETWATCH_MAX_INTERVAL_SECONDS) {
            return "فاصل فحص Netwatch يجب أن يكون بين $NETWATCH_MIN_INTERVAL_SECONDS و$NETWATCH_MAX_INTERVAL_SECONDS ثانية (حماية لمعالج الراوتر)"
        }
        if (timeoutSeconds !in 1..NETWATCH_MAX_TIMEOUT_SECONDS) {
            return "مهلة Netwatch يجب أن تكون بين 1 و$NETWATCH_MAX_TIMEOUT_SECONDS ثانية"
        }
        if (timeoutSeconds >= intervalSeconds) {
            return "مهلة Netwatch يجب أن تكون أصغر من فاصل الفحص"
        }
        val cleanComment = comment.trim()
        if (cleanComment.length > 64 || cleanComment.any { it.isISOControl() }) {
            return "تعليق Netwatch يجب أن يكون سطراً واحداً بحد أقصى 64 محرفاً"
        }
        return null
    }

    /** A RouterOS internal id (`.id`) as returned by print, e.g. `*3`. */
    fun isRouterOsId(id: String): Boolean = Regex("^\\*[0-9A-Fa-f]+$").matches(id.trim())
}
