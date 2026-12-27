package com.example.domain.distributor

import com.example.data.local.LedgerEntryEntity

/**
 * Pure money rules for the local distributor ledger.
 *
 * Currency: the same (unnamed) currency unit the app already uses for
 * profile/batch pricing — the app has no currency-code setting, so the
 * ledger must not invent one. Amounts are stored as [Long] MINOR units,
 * [MINOR_PER_UNIT] per whole unit (10.50 is stored as 1050), so fractional
 * amounts are exact and sums cannot wrap the way the old whole-unit Int
 * amounts could. Parsing never distorts silently: anything that is not a
 * plain non-negative decimal (Western, Arabic-Indic ٠-٩, or Eastern Arabic
 * ۰-۹ digits) is rejected with an Arabic explanation.
 *
 * Owed-by-distributor =
 *   OPENING − OPENING_CREDIT + CUSTODY − COLLECTION − EXPENSE − INCENTIVE
 *  - OPENING: debt carried in when the distributor was created.
 *  - OPENING_CREDIT: credit carried in (the owner already owes them).
 *  - CUSTODY: value of cards handed to the distributor (increases debt).
 *  - COLLECTION: cash received from the distributor.
 *  - EXPENSE: approved expense the distributor paid on the owner's behalf.
 *  - INCENTIVE: bonus earned, credited against what they owe.
 * A negative result means the owner owes the distributor (credit balance);
 * it is shown as such, never clamped to zero.
 *
 * Correction is append-only: a wrong entry is cancelled by a reversal entry
 * (stored type `REVERSAL_<ORIGINAL>`, idempotency key `reversal:<entryId>`)
 * and, for a correction, a fresh entry of the original type. History is
 * never edited or deleted, and an entry can be reversed at most once
 * because the reversal key is unique in the database.
 */
object DistributorLedger {

    /** Minor units per whole currency unit; two fraction digits. */
    const val MINOR_PER_UNIT: Long = 100L

    /**
     * Largest single entry accepted, in minor units (just under
     * 10^12 whole units). Far above any real card-custody value, and low
     * enough that even thousands of maximal entries cannot overflow Long
     * sums; [summarize] still uses exact arithmetic and throws rather than
     * wrapping if corrupt data ever exceeds it.
     */
    const val MAX_ENTRY_MINOR: Long = 99_999_999_999_999L

    /** Largest card count accepted on one custody entry. */
    const val MAX_CARD_COUNT: Long = 1_000_000L

    private const val REVERSAL_PREFIX = "REVERSAL_"
    private const val REVERSAL_KEY_PREFIX = "reversal:"

    enum class EntryType(val labelAr: String, val sign: Int) {
        OPENING("رصيد افتتاحي عليه", +1),
        OPENING_CREDIT("رصيد افتتاحي له", -1),
        CUSTODY("عهدة كروت", +1),
        COLLECTION("تحصيل نقدي", -1),
        EXPENSE("مصروف معتمد", -1),
        INCENTIVE("حافز مستحق", -1),
    }

    /** All amounts in minor units; [custodyCards] is a card count. */
    data class Summary(
        val opening: Long,
        val openingCredit: Long,
        val custodyAmount: Long,
        val custodyCards: Long,
        val collected: Long,
        val expenses: Long,
        val incentives: Long,
        val owed: Long,
        /** Entries whose stored type is not recognised; excluded from
         *  [owed] but counted so the UI can warn instead of hiding money. */
        val unknownEntries: Int,
    )

    /** Cross-distributor totals; debtors and creditors are never netted. */
    data class Totals(
        /** Sum of positive balances only (what distributors owe). */
        val owedByDistributors: Long,
        /** Sum of credit balances as a positive number (what they are owed). */
        val owedToDistributors: Long,
        val unknownEntries: Int,
    ) {
        val net: Long get() = Math.subtractExact(owedByDistributors, owedToDistributors)
    }

    fun totals(summaries: List<Summary>): Totals {
        var owedBy = 0L
        var owedTo = 0L
        var unknown = 0
        for (summary in summaries) {
            if (summary.owed > 0) owedBy = Math.addExact(owedBy, summary.owed)
            if (summary.owed < 0) owedTo = Math.addExact(owedTo, Math.negateExact(summary.owed))
            unknown += summary.unknownEntries
        }
        return Totals(owedBy, owedTo, unknown)
    }

    /**
     * Exact-arithmetic summary. Reversal entries subtract from the bucket of
     * the entry they cancel (including its card count), so a corrected
     * custody does not inflate collections. Throws [ArithmeticException]
     * instead of silently wrapping on corrupt/huge data.
     */
    fun summarize(entries: List<LedgerEntryEntity>): Summary {
        val buckets = mutableMapOf<EntryType, Long>()
        var custodyCards = 0L
        var unknown = 0
        for (entry in entries) {
            val base = baseTypeOf(entry.type)
            if (base == null) {
                unknown++
                continue
            }
            val factor = if (isReversalType(entry.type)) -1L else 1L
            buckets[base] = Math.addExact(
                buckets[base] ?: 0L,
                Math.multiplyExact(factor, entry.amount),
            )
            if (base == EntryType.CUSTODY) {
                custodyCards = Math.addExact(
                    custodyCards,
                    Math.multiplyExact(factor, entry.cardCount),
                )
            }
        }
        fun bucket(type: EntryType) = buckets[type] ?: 0L
        val owed = Math.subtractExact(
            Math.addExact(bucket(EntryType.OPENING), bucket(EntryType.CUSTODY)),
            Math.addExact(
                Math.addExact(bucket(EntryType.OPENING_CREDIT), bucket(EntryType.COLLECTION)),
                Math.addExact(bucket(EntryType.EXPENSE), bucket(EntryType.INCENTIVE)),
            ),
        )
        return Summary(
            opening = bucket(EntryType.OPENING),
            openingCredit = bucket(EntryType.OPENING_CREDIT),
            custodyAmount = bucket(EntryType.CUSTODY),
            custodyCards = custodyCards,
            collected = bucket(EntryType.COLLECTION),
            expenses = bucket(EntryType.EXPENSE),
            incentives = bucket(EntryType.INCENTIVE),
            owed = owed,
            unknownEntries = unknown,
        )
    }

    /** Validation shared by UI and ViewModel; null means valid. */
    fun validateEntry(type: EntryType, amountMinor: Long, cardCount: Long): String? = when {
        amountMinor < 0 ->
            "المبلغ لا يكون سالباً؛ الاتجاه من نوع القيد"
        amountMinor > MAX_ENTRY_MINOR ->
            "المبلغ أكبر من الحد المسموح لقيد واحد (${formatMinor(MAX_ENTRY_MINOR)})"
        amountMinor == 0L &&
            type != EntryType.OPENING && type != EntryType.OPENING_CREDIT ->
            "أدخل مبلغاً أكبر من صفر"
        cardCount < 0 -> "عدد الكروت لا يكون سالباً"
        cardCount > MAX_CARD_COUNT -> "عدد الكروت أكبر من الحد المسموح ($MAX_CARD_COUNT)"
        cardCount > 0 && type != EntryType.CUSTODY ->
            "عدد الكروت يُسجَّل مع عهدة الكروت فقط"
        else -> null
    }

    fun typeOf(name: String): EntryType? =
        EntryType.entries.firstOrNull { it.name == name }

    /** The entry type a stored type refers to, reversal or not. */
    fun baseTypeOf(storedType: String): EntryType? =
        typeOf(storedType.removePrefix(REVERSAL_PREFIX))

    fun isReversalType(storedType: String): Boolean =
        storedType.startsWith(REVERSAL_PREFIX) && baseTypeOf(storedType) != null

    fun reversalTypeName(original: EntryType): String = REVERSAL_PREFIX + original.name

    /** Unique key that makes a second reversal of the same entry impossible. */
    fun reversalKey(entryId: String): String = REVERSAL_KEY_PREFIX + entryId

    fun isReversalKey(idempotencyKey: String): Boolean =
        idempotencyKey.startsWith(REVERSAL_KEY_PREFIX)

    /** Arabic label for a stored type, including reversals. */
    fun labelAr(storedType: String): String {
        val base = baseTypeOf(storedType) ?: return storedType
        return if (isReversalType(storedType)) "عكس: ${base.labelAr}" else base.labelAr
    }

    /**
     * Honest movement state for one ledger entry, derived only from local
     * records. There is no server behind this ledger, so an entry is
     * never "synced": it is local-only, cancelled by its reversal, the
     * reversal itself, or — when custody came from a generated batch —
     * tied to that batch's local outbox state on the router. A linked
     * batch with no outbox row left is reported as a plain local link,
     * not upgraded to a confirmation nothing recorded.
     */
    enum class MovementState(val labelAr: String) {
        LOCAL_ONLY("محلي فقط"),
        LINKED_LOCAL_BATCH("مرتبط بدفعة محلية"),
        BATCH_PENDING("دفعته معلقة"),
        BATCH_FAILED("دفعته فاشلة"),
        BATCH_DONE("دفعته منجزة"),
        BATCH_CANCELLED("دفعته ملغاة"),
        REVERSED("ملغى بعكس"),
        REVERSAL("قيد عكسي"),
    }

    fun movementState(
        storedType: String,
        isReversed: Boolean,
        linkedBatchId: String,
        linkedBatchOutboxState: String?,
    ): MovementState = when {
        isReversed -> MovementState.REVERSED
        isReversalType(storedType) -> MovementState.REVERSAL
        linkedBatchId.isBlank() -> MovementState.LOCAL_ONLY
        else -> when (linkedBatchOutboxState) {
            "PENDING", "WAITING_SESSION" -> MovementState.BATCH_PENDING
            "FAILED_NEEDS_USER" -> MovementState.BATCH_FAILED
            "DONE" -> MovementState.BATCH_DONE
            "CANCELLED" -> MovementState.BATCH_CANCELLED
            else -> MovementState.LINKED_LOCAL_BATCH
        }
    }

    /** Ids of entries already cancelled by a reversal in [entries]. */
    fun reversedEntryIds(entries: List<LedgerEntryEntity>): Set<String> =
        entries.mapNotNull { entry ->
            entry.idempotencyKey
                .takeIf { isReversalKey(it) }
                ?.removePrefix(REVERSAL_KEY_PREFIX)
        }.toSet()

    /** Why [entry] cannot be reversed, or null when it can. */
    fun reversalError(entry: LedgerEntryEntity, entries: List<LedgerEntryEntity>): String? = when {
        isReversalType(entry.type) -> "قيد العكس نفسه لا يُعكس؛ صحّح القيد الأصلي"
        baseTypeOf(entry.type) == null -> "نوع قيد غير معروف، لا يمكن عكسه بأمان"
        entry.amount <= 0L -> "قيد بمبلغ صفر لا يحتاج عكساً"
        entry.id in reversedEntryIds(entries) -> "هذا القيد معكوس أصلاً"
        else -> null
    }

    /** Builds the compensating entry that cancels [original] exactly. */
    fun reversalEntryFor(
        original: LedgerEntryEntity,
        newId: String,
        createdAtEpochMs: Long,
        note: String,
    ): LedgerEntryEntity {
        val base = baseTypeOf(original.type)
            ?: throw IllegalArgumentException("نوع قيد غير معروف: ${original.type}")
        require(!isReversalType(original.type)) { "قيد العكس لا يُعكس" }
        return LedgerEntryEntity(
            id = newId,
            distributorId = original.distributorId,
            type = reversalTypeName(base),
            amount = original.amount,
            cardCount = original.cardCount,
            note = note,
            idempotencyKey = reversalKey(original.id),
            createdAtEpochMs = createdAtEpochMs,
            batchId = original.batchId,
            profileName = original.profileName,
            mode = original.mode,
        )
    }

    /** Parse outcome: exactly one of [minorUnits] / [errorAr] is non-null. */
    data class ParsedAmount(val minorUnits: Long?, val errorAr: String?)

    /**
     * Parses a typed amount into minor units, or explains the rejection.
     * Accepts Western (0-9), Arabic-Indic (٠-٩) and Eastern Arabic (۰-۹)
     * digits; '.' ',' or '٫' as the decimal separator with at most two
     * fraction digits; '٬' or a space between digit groups as a thousands
     * separator. Signs, letters, repeated separators, a trailing separator,
     * more than two fraction digits (e.g. "1,000" — ambiguous, use "1000"
     * or "1.00"), and values above [MAX_ENTRY_MINOR] are rejected, never
     * silently rewritten the way digit-stripping used to turn 10.5 into 105
     * and -500 into 500.
     */
    fun parseAmountMinor(raw: String): ParsedAmount {
        val text = raw.trim()
        if (text.isEmpty()) return ParsedAmount(null, "أدخل المبلغ")
        if (text.startsWith("-") || text.startsWith("+") || text.startsWith("−")) {
            return ParsedAmount(null, "لا تكتب إشارة سالب أو موجب؛ الاتجاه من نوع القيد")
        }
        val normalized = StringBuilder()
        var decimalSeen = false
        var digitSeen = false
        for ((index, ch) in text.withIndex()) {
            val digit = digitValue(ch)
            when {
                digit != null -> {
                    normalized.append('0' + digit)
                    digitSeen = true
                }
                ch == '.' || ch == ',' || ch == '٫' -> {
                    if (decimalSeen) {
                        return ParsedAmount(null, "المبلغ فيه أكثر من فاصلة عشرية")
                    }
                    decimalSeen = true
                    normalized.append('.')
                }
                ch == '٬' || ch == ' ' || ch == '\u00A0' -> {
                    // Thousands separator: only between digits, never after
                    // the decimal point, so it cannot hide a fraction.
                    val prevIsDigit = index > 0 && digitValue(text[index - 1]) != null
                    val nextIsDigit = index + 1 < text.length &&
                        digitValue(text[index + 1]) != null
                    if (decimalSeen || !prevIsDigit || !nextIsDigit) {
                        return ParsedAmount(null, "فاصل الآلاف في غير موضعه")
                    }
                }
                else -> return ParsedAmount(
                    null,
                    "المبلغ يحتوي رمزاً غير مفهوم: «$ch» — أرقام وفاصلة عشرية فقط",
                )
            }
        }
        if (!digitSeen) return ParsedAmount(null, "أدخل المبلغ بالأرقام")
        val parts = normalized.toString().split('.')
        val whole = parts[0]
        val fraction = if (parts.size == 2) parts[1] else ""
        if (parts.size == 2 && fraction.isEmpty()) {
            return ParsedAmount(null, "اكتب أرقاماً بعد الفاصلة العشرية أو احذفها")
        }
        if (fraction.length > 2) {
            return ParsedAmount(
                null,
                "الكسور بمنزلتين كحد أقصى (مثل 10.50)؛ إن قصدت آلافاً اكتب الرقم كاملاً",
            )
        }
        // 13 whole digits is already above the per-entry cap; reject before
        // any multiplication so huge inputs cannot overflow.
        if (whole.trimStart('0').length > 13) {
            return ParsedAmount(null, "المبلغ أكبر من الحد المسموح لقيد واحد")
        }
        val wholeValue = whole.ifEmpty { "0" }.toLongOrNull()
            ?: return ParsedAmount(null, "المبلغ أكبر من الحد المسموح لقيد واحد")
        val fractionValue = fraction.padEnd(2, '0').ifEmpty { "00" }.toLong()
        val minor = try {
            Math.addExact(Math.multiplyExact(wholeValue, MINOR_PER_UNIT), fractionValue)
        } catch (e: ArithmeticException) {
            return ParsedAmount(null, "المبلغ أكبر من الحد المسموح لقيد واحد")
        }
        if (minor > MAX_ENTRY_MINOR) {
            return ParsedAmount(
                null,
                "المبلغ أكبر من الحد المسموح لقيد واحد (${formatMinor(MAX_ENTRY_MINOR)})",
            )
        }
        return ParsedAmount(minor, null)
    }

    /** Parses a card count (any supported digit set); null on any junk. */
    fun parseCardCount(raw: String): Long? {
        val text = raw.trim()
        if (text.isEmpty()) return 0L
        val digits = StringBuilder()
        for (ch in text) {
            val digit = digitValue(ch) ?: return null
            digits.append('0' + digit)
        }
        if (digits.toString().trimStart('0').length > 7) return null
        return digits.toString().toLongOrNull()?.takeIf { it <= MAX_CARD_COUNT }
    }

    private fun digitValue(ch: Char): Int? = when (ch) {
        in '0'..'9' -> ch - '0'
        in '٠'..'٩' -> ch - '٠'
        in '۰'..'۹' -> ch - '۰'
        else -> null
    }

    // ---- Search / filter / statement / export ----

    /** Ledger filter: free text + entry type + balance direction. */
    data class LedgerFilter(
        val query: String = "",
        /** EntryType name, or null for all (reversals match their base). */
        val typeName: String? = null,
        /** "OWED" (عليهم), "CREDIT" (لهم), "ZERO", or null for all. */
        val balance: String? = null,
    )

    fun matchesQuery(
        distributorName: String,
        phone: String,
        entry: LedgerEntryEntity?,
        query: String,
    ): Boolean {
        val q = query.trim()
        if (q.isEmpty()) return true
        if (distributorName.contains(q, ignoreCase = true)) return true
        if (phone.contains(q)) return true
        if (entry == null) return false
        return entry.note.contains(q, ignoreCase = true) ||
            entry.batchId.contains(q, ignoreCase = true) ||
            entry.profileName.contains(q, ignoreCase = true) ||
            labelAr(entry.type).contains(q)
    }

    /** Summary from SQL-aggregated buckets; owed uses the same
     *  formula as [summarize] so both paths agree exactly. */
    fun summarizeRow(
        row: com.example.data.local.LedgerSummaryRow,
    ): Summary {
        val owed = Math.subtractExact(
            Math.addExact(row.opening, row.custodyAmount),
            Math.addExact(
                Math.addExact(row.openingCredit, row.collected),
                Math.addExact(row.expenses, row.incentives),
            ),
        )
        return Summary(
            opening = row.opening,
            openingCredit = row.openingCredit,
            custodyAmount = row.custodyAmount,
            custodyCards = row.custodyCards,
            collected = row.collected,
            expenses = row.expenses,
            incentives = row.incentives,
            owed = owed,
            unknownEntries = row.unknownEntries,
        )
    }

    /** Filter match when entry-level matching was resolved in SQL:
     *  [typeMatch]/[queryMatch] say an entry of this distributor
     *  matches that part; name/phone/balance are judged here. Same
     *  semantics as the entries-list overload. */
    fun matchesFilter(
        distributorName: String,
        phone: String,
        owedMinor: Long,
        typeMatch: Boolean,
        queryMatch: Boolean,
        filter: LedgerFilter,
    ): Boolean {
        when (filter.balance) {
            "OWED" -> if (owedMinor <= 0) return false
            "CREDIT" -> if (owedMinor >= 0) return false
            "ZERO" -> if (owedMinor != 0L) return false
        }
        if (filter.typeName != null && !typeMatch) return false
        if (filter.query.isBlank()) return true
        if (matchesQuery(distributorName, phone, null, filter.query)) {
            return true
        }
        return queryMatch
    }

    fun matchesFilter(
        distributorName: String,
        phone: String,
        owedMinor: Long,
        entries: List<LedgerEntryEntity>,
        filter: LedgerFilter,
    ): Boolean {
        when (filter.balance) {
            "OWED" -> if (owedMinor <= 0) return false
            "CREDIT" -> if (owedMinor >= 0) return false
            "ZERO" -> if (owedMinor != 0L) return false
        }
        val typeMatches = filter.typeName == null || entries.any { entry ->
            baseTypeOf(entry.type)?.name == filter.typeName
        }
        if (!typeMatches) return false
        if (filter.query.isBlank()) return true
        if (matchesQuery(distributorName, phone, null, filter.query)) {
            return true
        }
        return entries.any { entry ->
            matchesQuery(distributorName, phone, entry, filter.query)
        }
    }

    /** Entries visible under [filter] (type + query), newest first kept. */
    fun filterEntries(
        distributorName: String,
        phone: String,
        entries: List<LedgerEntryEntity>,
        filter: LedgerFilter,
    ): List<LedgerEntryEntity> = entries.filter { entry ->
        (filter.typeName == null ||
            baseTypeOf(entry.type)?.name == filter.typeName) &&
            matchesQuery(distributorName, phone, entry, filter.query)
    }

    /** Signed effect of one entry on owed-by-distributor, minor units. */
    fun signedAmountMinor(entry: LedgerEntryEntity): Long {
        val base = baseTypeOf(entry.type) ?: return 0L
        val factor = if (isReversalType(entry.type)) -1L else 1L
        return Math.multiplyExact(factor * base.sign, entry.amount)
    }

    /** One statement line with the running balance after it. */
    data class StatementLine(
        val entry: LedgerEntryEntity,
        val signedMinor: Long,
        val balanceAfterMinor: Long,
    )

    /**
     * Chronological statement (oldest first) with running balance.
     * Unknown-type entries are kept visible with zero effect, matching
     * [summarize] which excludes them from the balance but counts them.
     */
    fun statement(entries: List<LedgerEntryEntity>): List<StatementLine> {
        var balance = 0L
        return entries
            .sortedWith(
                compareBy({ it.createdAtEpochMs }, { it.id })
            )
            .map { entry ->
                val signed = signedAmountMinor(entry)
                balance = Math.addExact(balance, signed)
                StatementLine(entry, signed, balance)
            }
    }

    /**
     * Spreadsheet rows for a statement export (all distributors or one):
     * header + one row per entry in statement order, amounts formatted
     * as plain decimals via [formatMinor]. No credentials are involved.
     */
    fun exportRows(
        distributors: List<com.example.data.local.DistributorEntity>,
        entries: List<LedgerEntryEntity>,
        dateText: (Long) -> String,
    ): List<List<String>> {
        val byId = distributors.associateBy { it.id }
        val rows = mutableListOf(
            listOf(
                "الموزع", "الهاتف", "التاريخ", "النوع", "المبلغ",
                "الأثر على الرصيد", "الرصيد بعد القيد", "عدد الكروت",
                "الباقة", "الدفعة", "ملاحظة",
            )
        )
        val grouped = entries.groupBy { it.distributorId }
        for (distributor in distributors) {
            val lines = statement(grouped[distributor.id].orEmpty())
            for (line in lines) {
                val entry = line.entry
                rows += listOf(
                    distributor.name,
                    distributor.phone,
                    dateText(entry.createdAtEpochMs),
                    labelAr(entry.type),
                    formatMinor(entry.amount),
                    formatMinor(line.signedMinor),
                    formatMinor(line.balanceAfterMinor),
                    if (entry.cardCount > 0) entry.cardCount.toString() else "",
                    entry.profileName,
                    entry.batchId,
                    entry.note,
                )
            }
        }
        // Entries whose distributor row is gone stay visible, unnamed,
        // instead of silently dropping money from the export.
        val orphanIds = grouped.keys - byId.keys
        for (distributorId in orphanIds.sorted()) {
            for (line in statement(grouped[distributorId].orEmpty())) {
                val entry = line.entry
                rows += listOf(
                    "(موزع محذوف $distributorId)", "",
                    dateText(entry.createdAtEpochMs),
                    labelAr(entry.type),
                    formatMinor(entry.amount),
                    formatMinor(line.signedMinor),
                    formatMinor(line.balanceAfterMinor),
                    if (entry.cardCount > 0) entry.cardCount.toString() else "",
                    entry.profileName, entry.batchId, entry.note,
                )
            }
        }
        return rows
    }

    // ---- Per-profile distributor pricing ----

    /** Price validation; null means valid. */
    fun validateProfilePrice(
        mode: String,
        profileName: String,
        priceMinor: Long,
    ): String? = when {
        mode != "USER_MANAGER" && mode != "HOTSPOT" ->
            "نوع الباقة غير معروف"
        profileName.isBlank() -> "اختر الباقة أولاً"
        priceMinor <= 0 -> "سعر الكرت للموزع أكبر من صفر"
        priceMinor > MAX_ENTRY_MINOR -> "سعر الكرت أكبر من الحد المسموح"
        else -> null
    }

    /**
     * Custody value for [cardCount] cards at [priceMinorPerCard], exact
     * arithmetic; null when out of the single-entry bounds.
     */
    fun custodyAmountMinor(cardCount: Long, priceMinorPerCard: Long): Long? {
        if (cardCount <= 0 || priceMinorPerCard <= 0) return null
        val total = try {
            Math.multiplyExact(cardCount, priceMinorPerCard)
        } catch (e: ArithmeticException) {
            return null
        }
        return total.takeIf { it in 1..MAX_ENTRY_MINOR }
    }

    /**
     * Formats minor units for display: 1050 -> "10.5", 1000 -> "10",
     * 5 -> "0.05", -5000 -> "-50". Western digits with '.' so amounts read
     * the same in RTL text and match what [parseAmountMinor] accepts back.
     */
    /**
     * Phone comparison form: Arabic-Indic digits to ASCII, separators
     * dropped, Yemen country prefix (+967 / 00967) dropped when what
     * remains is a 9-digit mobile starting with 7. Comparison only —
     * the stored phone is never rewritten.
     */
    fun normalizePhone(raw: String): String {
        var digits = buildString(raw.length) {
            for (ch in raw) {
                append(
                    when (ch) {
                        in '٠'..'٩' -> '0' + (ch - '٠')
                        in '۰'..'۹' -> '0' + (ch - '۰')
                        else -> ch
                    }
                )
            }
        }.filter { it.isDigit() || it == '+' }
        if (digits.startsWith("+967")) digits = digits.removePrefix("+967")
        else if (digits.startsWith("00967")) digits = digits.removePrefix("00967")
        else digits = digits.removePrefix("+")
        return digits.filter { it.isDigit() }
    }

    /** Name comparison form: trimmed, whitespace folded, lowercased.
     *  Arabic letter variants (ة/ه, ى/ي) are NOT folded: they can be
     *  genuinely different names, and a missed warning is safer than
     *  a false duplicate claim. */
    fun normalizeName(raw: String): String =
        raw.trim().replace(Regex("\\s+"), " ").lowercase()

    enum class DuplicateMatch { PHONE, NAME }

    /**
     * Duplicate warning for adding a distributor/shop: same kind and
     * same normalized phone (strong), else same kind and same
     * normalized name. Warning, never a block — branches and shared
     * phones are legitimate; the operator confirms explicitly.
     * [existing] entries are (kind, name, phone, archived).
     */
    fun findDuplicate(
        existing: List<ExistingParty>,
        kind: String,
        name: String,
        phone: String,
    ): Pair<ExistingParty, DuplicateMatch>? {
        val normalizedPhone = normalizePhone(phone)
        val normalizedName = normalizeName(name)
        if (normalizedPhone.isNotEmpty()) {
            existing.firstOrNull {
                it.kind == kind && normalizePhone(it.phone) == normalizedPhone
            }?.let { return it to DuplicateMatch.PHONE }
        }
        if (normalizedName.isNotEmpty()) {
            existing.firstOrNull {
                it.kind == kind && normalizeName(it.name) == normalizedName
            }?.let { return it to DuplicateMatch.NAME }
        }
        return null
    }

    data class ExistingParty(
        val kind: String,
        val name: String,
        val phone: String,
        val archived: Boolean,
    )

    fun formatMinor(minor: Long): String {
        val sign = if (minor < 0) "-" else ""
        // Divide first: abs(Long.MIN_VALUE) stays negative and would
        // corrupt the output; the quotient always fits.
        val whole = kotlin.math.abs(minor / MINOR_PER_UNIT)
        val fraction = kotlin.math.abs((minor % MINOR_PER_UNIT).toInt())
        return when {
            fraction == 0 -> "$sign$whole"
            fraction % 10 == 0 -> "$sign$whole.${fraction / 10}"
            else -> "$sign$whole.${fraction.toString().padStart(2, '0')}"
        }
    }
}
