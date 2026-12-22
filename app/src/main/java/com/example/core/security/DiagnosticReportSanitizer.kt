package com.example.core.security


/**
 * Pure (Android-free) sanitization + assembly for the user-reviewed
 * "مشاركة التشخيص" diagnostic report.
 *
 * Privacy contract:
 * - The report is built ONLY from data the caller explicitly passes in;
 *   callers must never pass router/card credentials (the builder's input
 *   types have no fields for them).
 * - As a second line of defence, [DiagnosticReportSanitizer] scrubs the
 *   assembled text: passwords, tokens, AI keys, card credentials, Bearer
 *   headers and URL credentials are removed; IP / MAC addresses and
 *   hostnames are masked by default.
 * - Nothing here sends anything anywhere. Sharing/copying happens only
 *   from the preview UI after the user reviews the exact text.
 */
enum class RedactionCategory(val arabicLabel: String) {
    SECRET("أسرار وكلمات مرور واعتماد كروت"),
    TOKEN("توكنات ومفاتيح API/AI"),
    URL_CREDENTIAL("بيانات اعتماد داخل روابط"),
    IP_ADDRESS("عناوين IP مقنّعة"),
    MAC_ADDRESS("عناوين MAC مقنّعة"),
    HOSTNAME("أسماء مضيف مقنّعة")
}

data class SanitizedText(
    val text: String,
    /** How many values were removed/masked, per category (zero counts omitted). */
    val redactions: Map<RedactionCategory, Int>
) {
    val totalRedactions: Int get() = redactions.values.sum()

    /** One Arabic line for the report header stating what was removed/masked. */
    fun summaryLine(): String =
        if (totalRedactions == 0) {
            "التعقيم: لم يُعثر على أسرار أو عناوين حساسة في هذا التقرير."
        } else {
            val parts = RedactionCategory.entries
                .mapNotNull { category ->
                    redactions[category]?.takeIf { it > 0 }
                        ?.let { "${category.arabicLabel}: $it" }
                }
                .joinToString("، ")
            "التعقيم: حُذفت/قُنّعت $totalRedactions قيمة قبل العرض ($parts)."
        }
}

object DiagnosticReportSanitizer {

    private const val REMOVED = "[محذوف]"

    // Telegram bot token: <bot-id>:<35-ish chars>. Must run before the
    // generic assignment rule so "token: 123456:ABC..." is counted once.
    private val telegramToken = Regex("""\b\d{5,}:[A-Za-z0-9_-]{30,}\b""")

    private val bearerOrBasic =
        Regex("""(?i)\b(Bearer|Basic)\s+[A-Za-z0-9._~+/=-]{8,}""")

    // scheme://user:password@host  ->  scheme://[محذوف]@host
    private val urlCredentials =
        Regex("""([a-zA-Z][a-zA-Z0-9+.-]*://)[^\s/@:]+:[^\s/@]+@""")

    // Well-known AI / provider key shapes (value alone, no label needed).
    private val providerKeys = listOf(
        Regex("""\bsk-(?:ant-|proj-)?[A-Za-z0-9_-]{16,}\b"""),       // OpenAI / Anthropic
        Regex("""\bAIza[A-Za-z0-9_-]{20,}\b"""),                      // Google / Gemini
        Regex("""\bgsk_[A-Za-z0-9]{20,}\b"""),                        // Groq
        Regex("""\bxai-[A-Za-z0-9]{16,}\b"""),                        // xAI
        Regex("""\bhf_[A-Za-z0-9]{16,}\b"""),                         // Hugging Face
        Regex("""\bgh[pousr]_[A-Za-z0-9]{20,}\b"""),                  // GitHub
        Regex("""\bgithub_pat_[A-Za-z0-9_]{20,}\b"""),                // GitHub fine-grained
        Regex("""\bAKIA[A-Z0-9]{16}\b"""),                            // AWS access key id
        // JWT (three base64url segments, header starts with eyJ)
        Regex("""\beyJ[A-Za-z0-9_-]{10,}\.[A-Za-z0-9_-]{10,}\.[A-Za-z0-9_-]{5,}\b"""),
        // Long hex blobs (API keys / hashes) — a diagnostic report never
        // needs a 40+ char hex string verbatim.
        Regex("""\b[0-9a-fA-F]{40,}\b"""),
        // Long base64-ish blobs mixing letters and digits.
        Regex("""(?=[A-Za-z0-9+/]*\d)(?=[A-Za-z0-9+/]*[A-Za-z])[A-Za-z0-9+/]{40,}={0,2}""")
    )

    /**
     * label [:|=] value assignments, English and Arabic labels, quoted or
     * bare, JSON-style included. The separator is required so prose such as
     * "كلمة المرور غير صحيحة" (wrong-password error) survives untouched.
     * Username values are masked too: a card username is half a credential.
     */
    private val assignment = Regex(
        """(?i)((?<![A-Za-z0-9_-])["']?(?:password|passwd|passphrase|eap[-_ ]?password|wpa[-_ ]?psk|psk|pwd|pass|secret|client[-_ ]?secret|access[-_ ]?token|refresh[-_ ]?token|token|api[-_ ]?key|apikey|auth[-_ ]?key|private[-_ ]?key|router[-_ ]?key|community|authorization|credential|username|user[-_ ]?name|user|login|pin|key|كلمة المرور|كلمه المرور|كلمة السر|رمز المرور|الباسورد|التوكن|المفتاح السري|مفتاح الوصول|مفتاح API|اسم المستخدم)["']?\s*[:=]\s*)(?:"[^"]*"|'[^']*'|[^\s"',;}\]]+)"""
    )

    // "password is hunter2" / "كلمة المرور هي ..." without a separator.
    // A stoplist keeps error prose ("password incorrect/expired/...") intact.
    private val barePassword = Regex(
        """(?i)\b(password|passwd|pwd)\s+(?:is\s+)?(?!(?:incorrect|invalid|wrong|expired|required|changed|reset|empty|missing|mismatch|authentication|field|policy|must|should|not|for|the|and)\b)([A-Za-z0-9!@#$%^&*._~+-]{4,})"""
    )
    private val bareArabicPassword = Regex(
        """(كلمة المرور|كلمة السر|الباسورد)\s+هي\s+(\S+)"""
    )

    private val macAddress =
        Regex("""\b([0-9A-Fa-f]{2})[:-]([0-9A-Fa-f]{2})(?:[:-][0-9A-Fa-f]{2}){4}\b""")
    private val macAddressDotted =
        Regex("""\b([0-9A-Fa-f]{4})\.([0-9A-Fa-f]{4})\.([0-9A-Fa-f]{4})\b""")

    private val ipv4 =
        Regex("""\b(\d{1,3})\.(\d{1,3})\.(\d{1,3})\.(\d{1,3})(:\d{1,5})?\b""")

    // IPv6: full form, or any form containing "::". The "::" requirement
    // keeps times (12:30:45) and ratios untouched.
    private val ipv6Full =
        Regex("""\b(?:[0-9A-Fa-f]{1,4}:){7}[0-9A-Fa-f]{1,4}\b""")
    private val ipv6Compressed =
        Regex("""\b[0-9A-Fa-f:]*::[0-9A-Fa-f:]+\b""")

    /**
     * Fully-qualified hostnames (incl. MikroTik cloud *.mynetname.net and
     * DDNS providers). Only the suffix survives: "myrouter.mynetname.net"
     * becomes "***.net", "nas.local" becomes "***.local".
     */
    private val hostname = Regex(
        """(?i)\b(?:[a-z0-9-]+\.)+(com|net|org|io|me|info|biz|online|site|cloud|xyz|top|local|lan|home|internal|intranet|ye|sa|ae|eg|jo|lb|sy|iq|kw|qa|bh|om|ps|tr|de|uk|us)\b"""
    )

    fun sanitize(raw: String): SanitizedText {
        val counts = mutableMapOf<RedactionCategory, Int>()
        fun bump(category: RedactionCategory, by: Int = 1) {
            counts[category] = (counts[category] ?: 0) + by
        }

        var text = raw

        text = telegramToken.replace(text) { bump(RedactionCategory.TOKEN); REMOVED }
        text = bearerOrBasic.replace(text) {
            bump(RedactionCategory.TOKEN); "${it.groupValues[1]} $REMOVED"
        }
        text = urlCredentials.replace(text) {
            bump(RedactionCategory.URL_CREDENTIAL); "${it.groupValues[1]}$REMOVED@"
        }
        for (pattern in providerKeys) {
            text = pattern.replace(text) { bump(RedactionCategory.TOKEN); REMOVED }
        }
        text = assignment.replace(text) {
            bump(RedactionCategory.SECRET); "${it.groupValues[1]}$REMOVED"
        }
        text = barePassword.replace(text) {
            bump(RedactionCategory.SECRET); "${it.groupValues[1]} $REMOVED"
        }
        text = bareArabicPassword.replace(text) {
            bump(RedactionCategory.SECRET); "${it.groupValues[1]} هي $REMOVED"
        }

        text = macAddress.replace(text) {
            bump(RedactionCategory.MAC_ADDRESS)
            "${it.groupValues[1]}:${it.groupValues[2]}:**:**:**:**"
        }
        text = macAddressDotted.replace(text) {
            bump(RedactionCategory.MAC_ADDRESS)
            "${it.groupValues[1]}.****.****"
        }

        text = ipv4.replace(text) { match ->
            val (a, b, _, _, port) = match.destructured
            val first = a.toIntOrNull() ?: 0
            val second = b.toIntOrNull() ?: 0
            if (first > 255 || second > 255) {
                match.value // not an IP (e.g. a 4-part version); leave it
            } else {
                bump(RedactionCategory.IP_ADDRESS)
                // Private LAN addresses keep the subnet (useful, low risk);
                // public addresses keep only the first octet.
                val isPrivate = first == 10 || first == 127 ||
                    (first == 172 && second in 16..31) ||
                    (first == 192 && second == 168) ||
                    (first == 169 && second == 254)
                if (isPrivate) "$a.$b.*.*$port" else "$a.*.*.*$port"
            }
        }
        text = ipv6Full.replace(text) {
            bump(RedactionCategory.IP_ADDRESS); "[IPv6 مقنّع]"
        }
        text = ipv6Compressed.replace(text) {
            bump(RedactionCategory.IP_ADDRESS); "[IPv6 مقنّع]"
        }

        text = hostname.replace(text) {
            bump(RedactionCategory.HOSTNAME); "***.${it.groupValues[1].lowercase()}"
        }

        return SanitizedText(text, counts)
    }
}

/** One activity-log line, pre-formatted by the caller. No credentials. */
data class DiagnosticLogLine(
    val timeText: String,
    val action: String,
    val details: String
)

/**
 * Journal/batch state as COUNTS ONLY. Card usernames/passwords are never
 * part of this input, so they cannot reach the report.
 */
data class DiagnosticJournalLine(
    val state: String,
    val mode: String,
    val profileName: String,
    val createdAtText: String,
    val total: Int,
    val pending: Int,
    val created: Int,
    val profileLinked: Int,
    val failed: Int,
    /** Distinct failure reasons (no card names), already capped by caller. */
    val failureReasons: List<String> = emptyList()
)

data class DiagnosticBatchLine(
    val dateText: String,
    val profileName: String,
    val count: Int
)

data class DiagnosticTemplateLine(
    val name: String,
    val columns: Int,
    val rows: Int,
    val cardWidthMm: Float,
    val cardHeightMm: Float,
    val orientation: String,
    val autoFitA4: Boolean,
    val backgroundEnabled: Boolean,
    val borderEnabled: Boolean
)

/**
 * Everything the report may contain. Deliberately has NO field for router
 * host/username/password or card credentials — omission by construction,
 * with [DiagnosticReportSanitizer] as the second line of defence.
 */
data class DiagnosticReportInput(
    val generatedAtText: String,
    val appVersionName: String,
    val appVersionCode: Long,
    val androidRelease: String,
    val androidSdk: Int,
    val deviceText: String,
    val connected: Boolean,
    val connecting: Boolean,
    /** e.g. "RouterOS API عبر TLS (المنفذ 8729)" — never host/credentials. */
    val connectionTypeText: String?,
    val routerOsVersion: String?,
    val boardName: String?,
    val routerUptime: String?,
    val cpuUsagePercent: Int?,
    val freeMemoryBytes: Long?,
    val totalMemoryBytes: Long?,
    val lastOperationStatus: String?,
    val lastConnectionError: String?,
    /** Newest first, as stored. */
    val recentOperations: List<DiagnosticLogLine>,
    val incompleteJournals: List<DiagnosticJournalLine>,
    /** Completed batches for the current router, newest first. */
    val recentBatches: List<DiagnosticBatchLine>,
    val legacyBatchCount: Int,
    val parallelVoucherSessions: Int,
    val templates: List<DiagnosticTemplateLine>
)

object DiagnosticReportBuilder {

    const val MAX_OPERATIONS = 30
    const val MAX_ERRORS = 10
    const val MAX_JOURNALS = 10
    const val MAX_BATCHES = 5
    const val MAX_TEMPLATES = 20
    private const val MAX_DETAIL_CHARS = 300

    private val errorKeywords = listOf(
        "فشل", "فاشل", "فشلت", "خطأ", "تعذر", "تعذّر", "رفض", "انقطع", "مهلة",
        "error", "fail", "exception", "timeout", "timed out", "denied", "refused"
    )

    fun isErrorLine(line: DiagnosticLogLine): Boolean {
        val haystack = "${line.action} ${line.details}".lowercase()
        return errorKeywords.any { it in haystack }
    }

    /** Builds the report and sanitizes it; the returned text is final. */
    fun build(input: DiagnosticReportInput): String {
        val raw = buildRaw(input)
        val sanitized = DiagnosticReportSanitizer.sanitize(raw)
        // Insert the sanitization summary right under the title lines so
        // the user sees what was removed before reviewing/sharing.
        val lines = sanitized.text.lines().toMutableList()
        val insertAt = minOf(2, lines.size)
        lines.add(insertAt, sanitized.summaryLine())
        return lines.joinToString("\n")
    }

    private fun buildRaw(input: DiagnosticReportInput): String = buildString {
        appendLine("تقرير تشخيص ABOTALAL")
        appendLine("أُنشئ: ${input.generatedAtText}")
        appendLine(
            "تنبيه: راجع هذا التقرير كاملاً قبل مشاركته. لا يتضمن كلمات مرور " +
                "أو اعتماد كروت، وقُنّعت العناوين تلقائياً. لا يُرسل شيء إلا " +
                "باختيارك «مشاركة» أو «نسخ»."
        )
        appendLine()

        appendLine("[التطبيق والجهاز]")
        appendLine("إصدار التطبيق: ${input.appVersionName} (رمز الإصدار ${input.appVersionCode})")
        appendLine("أندرويد: ${input.androidRelease} (SDK ${input.androidSdk})")
        appendLine("الجهاز: ${input.deviceText}")
        appendLine()

        appendLine("[الاتصال بالراوتر]")
        appendLine(
            "الحالة: " + when {
                input.connected -> "متصل"
                input.connecting -> "جاري الاتصال"
                else -> "غير متصل"
            }
        )
        input.connectionTypeText?.takeIf { it.isNotBlank() }
            ?.let { appendLine("النوع: $it") }
        input.routerOsVersion?.takeIf { it.isNotBlank() }
            ?.let { appendLine("إصدار RouterOS: $it") }
        input.boardName?.takeIf { it.isNotBlank() }
            ?.let { appendLine("لوحة الراوتر: $it") }
        input.routerUptime?.takeIf { it.isNotBlank() }
            ?.let { appendLine("مدة تشغيل الراوتر: $it") }
        input.cpuUsagePercent?.let { appendLine("استخدام المعالج: $it%") }
        if (input.freeMemoryBytes != null && input.totalMemoryBytes != null &&
            input.totalMemoryBytes > 0
        ) {
            appendLine(
                "ذاكرة الراوتر الحرة/الكلية: " +
                    "${input.freeMemoryBytes / (1024 * 1024)} / " +
                    "${input.totalMemoryBytes / (1024 * 1024)} ميغابايت"
            )
        }
        input.lastOperationStatus?.takeIf { it.isNotBlank() }
            ?.let { appendLine("آخر حالة عملية: ${it.truncate()}") }
        input.lastConnectionError?.takeIf { it.isNotBlank() }
            ?.let { appendLine("آخر خطأ اتصال: ${it.truncate()}") }
        appendLine()

        val operations = input.recentOperations.take(MAX_OPERATIONS)
        val errors = operations.filter { isErrorLine(it) }.take(MAX_ERRORS)

        appendLine("[آخر الأخطاء من سجل النشاط]")
        if (errors.isEmpty()) {
            appendLine("لا أخطاء مسجلة في آخر ${operations.size} عملية.")
        } else {
            errors.forEach { appendLine("- ${it.format()}") }
        }
        appendLine()

        appendLine("[آخر العمليات] (الأحدث أولاً، حتى $MAX_OPERATIONS)")
        if (operations.isEmpty()) {
            appendLine("سجل النشاط فارغ.")
        } else {
            operations.forEach { appendLine("- ${it.format()}") }
        }
        appendLine()

        appendLine("[دفعات الكروت والجورنال] (أعداد فقط، دون اعتماد كروت)")
        appendLine("جورنال دفعات غير مكتملة: ${input.incompleteJournals.size}")
        input.incompleteJournals.take(MAX_JOURNALS).forEach { journal ->
            appendLine(
                "- الحالة ${journal.state}، الوضع ${journal.mode}، " +
                    "الباقة ${journal.profileName.ifBlank { "—" }}، " +
                    "أُنشئ ${journal.createdAtText}، الإجمالي ${journal.total} " +
                    "(معلّق ${journal.pending}، مُنشأ ${journal.created}، " +
                    "مرتبط بباقة ${journal.profileLinked}، فاشل ${journal.failed})"
            )
            journal.failureReasons.take(3).forEach { reason ->
                appendLine("  سبب فشل: ${reason.truncate()}")
            }
        }
        appendLine("دفعات مكتملة مسجلة للراوتر الحالي: ${input.recentBatches.size}")
        input.recentBatches.take(MAX_BATCHES).forEach { batch ->
            appendLine(
                "- ${batch.dateText}، الباقة ${batch.profileName.ifBlank { "—" }}، " +
                    "العدد ${batch.count}"
            )
        }
        appendLine("دفعات قديمة (قبل ترحيل v9): ${input.legacyBatchCount}")
        appendLine()

        appendLine("[القوالب والطباعة]")
        appendLine("جلسات إنشاء الكروت المتوازية: ${input.parallelVoucherSessions}")
        appendLine("قوالب طباعة محفوظة: ${input.templates.size}")
        input.templates.take(MAX_TEMPLATES).forEach { template ->
            appendLine(
                "- ${template.name}: ${template.columns} أعمدة × ${template.rows} صفوف، " +
                    "مقاس الكرت ${template.cardWidthMm}×${template.cardHeightMm} مم، " +
                    "الاتجاه ${template.orientation}، " +
                    "ملاءمة A4 تلقائية ${if (template.autoFitA4) "مفعّلة" else "معطّلة"}، " +
                    "خلفية ${if (template.backgroundEnabled) "مفعّلة" else "معطّلة"}، " +
                    "إطار ${if (template.borderEnabled) "مفعّل" else "معطّل"}"
            )
        }
    }.trimEnd() + "\n"

    private fun DiagnosticLogLine.format(): String {
        val detail = details.truncate()
        return if (detail.isBlank()) "[$timeText] $action"
        else "[$timeText] $action: $detail"
    }

    private fun String.truncate(): String {
        val singleLine = replace(Regex("""\s+"""), " ").trim()
        return if (singleLine.length <= MAX_DETAIL_CHARS) singleLine
        else singleLine.take(MAX_DETAIL_CHARS) + "…"
    }
}
