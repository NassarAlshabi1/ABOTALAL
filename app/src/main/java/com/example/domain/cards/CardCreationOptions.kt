package com.example.domain.cards

import java.util.Locale

/**
 * Pure creation-option logic shared by the Hotspot voucher screen and the
 * User Manager batch dialog: character sets and letter case, password
 * patterns (same as username / random / one fixed password), excluded
 * characters, sequential ranges with Arabic-digit normalisation, the
 * two-way pages<->cards relation, searchable option lists, point-of-sale
 * labelling, batch registration comments, and recent-batch pagination.
 *
 * Everything here is deterministic and unit-tested; the screens own only
 * Compose state and router calls. A fixed password is weak by definition
 * (one secret for the whole batch, 0 extra bits) and always requires the
 * explicit weak-credential confirmation, however strong the usernames are.
 */
object CardCreationOptions {

    /** Character set (with letter case) a random username/password draws from. */
    enum class CharSetKind(val labelAr: String) {
        READABLE_UPPER_DIGITS("كبيرة وأرقام مقروءة"),
        DIGITS("أرقام فقط"),
        LOWER("حروف صغيرة"),
        UPPER("حروف كبيرة"),
        LOWER_DIGITS("صغيرة وأرقام"),
        UPPER_DIGITS("كبيرة وأرقام"),
        MIXED("مختلطة وأرقام"),
    }

    /** How a created card's password is chosen. */
    enum class PasswordPattern {
        SAME_AS_USERNAME,
        RANDOM,
        FIXED,
        EMPTY,
    }

    /** Whether created cards open a new batch record or join an existing one. */
    enum class BatchRegistration {
        NEW,
        EXISTING,
    }

    /** Sentinel option meaning "no point of sale chosen". */
    const val NO_POS_LABEL: String = "بدون نقطة بيع"

    /** Longest operator note kept in a card comment. */
    const val MAX_NOTE_LENGTH: Int = 120

    /** Longest fixed password accepted (RouterOS credential sanity cap). */
    const val MAX_FIXED_PASSWORD_LENGTH: Int = 64

    /** User Manager name-pattern label for mixed-case alphanumeric names. */
    const val UM_NAME_PATTERN_MIXED: String = "احرف مختلطة وأرقام"

    /**
     * Pool for [kind] minus [excludedChars]. The readable kind reuses the
     * shared look-alike-free pool; the plain kinds are the full alphabets,
     * so case choice is exact and exclusion is the operator's tool.
     */
    fun pool(kind: CharSetKind, excludedChars: Set<Char> = emptySet()): String {
        val base = when (kind) {
            CharSetKind.READABLE_UPPER_DIGITS -> CredentialStrength.ALPHANUMERIC_POOL
            CharSetKind.DIGITS -> "0123456789"
            CharSetKind.LOWER -> "abcdefghijklmnopqrstuvwxyz"
            CharSetKind.UPPER -> "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
            CharSetKind.LOWER_DIGITS -> "abcdefghijklmnopqrstuvwxyz0123456789"
            CharSetKind.UPPER_DIGITS -> "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
            CharSetKind.MIXED ->
                "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        }
        return base.filter { it !in excludedChars }
    }

    /**
     * Creation inputs for one batch. Pools are passed as resolved strings so
     * legacy pattern pools (User Manager lower/upper) keep their exact
     * membership while new kinds resolve through [pool].
     */
    data class Spec(
        val sequential: Boolean,
        /** Random characters in the username (prefix/suffix excluded). */
        val usernameCoreLength: Int,
        val usernamePool: String,
        val passwordPattern: PasswordPattern,
        val passwordLength: Int = 0,
        val passwordPool: String = "",
    )

    data class Assessment(
        val usernameBits: Double,
        val passwordBits: Double,
        val totalBits: Double,
        val sequential: Boolean,
        val passwordPattern: PasswordPattern,
    ) {
        val fixedPassword: Boolean
            get() = passwordPattern == PasswordPattern.FIXED

        /**
         * True when creation must stop for an explicit confirmation naming
         * the risk. [passwordFloorBits] adds the User Manager rule that a
         * short random password stays weak even under a long printed
         * username; pass 0 to judge by the total only.
         */
        fun requiresConfirmation(passwordFloorBits: Double = 0.0): Boolean =
            fixedPassword ||
                passwordPattern == PasswordPattern.EMPTY ||
                totalBits < CredentialStrength.MIN_RECOMMENDED_BITS ||
                (passwordPattern == PasswordPattern.RANDOM &&
                    passwordBits < passwordFloorBits)

        /** Arabic warning naming the concrete risk, or null when strong. */
        fun warningAr(passwordFloorBits: Double = 0.0): String? {
            if (!requiresConfirmation(passwordFloorBits)) return null
            val bits = String.format(Locale.US, "%.1f", totalBits)
            val passwordBitsText = String.format(Locale.US, "%.1f", passwordBits)
            val recommended =
                String.format(Locale.US, "%.0f", CredentialStrength.MIN_RECOMMENDED_BITS)
            return when {
                fixedPassword ->
                    "كلمة السر ثابتة واحدة لكل كروت الدفعة، وهي ضعيفة صراحة " +
                        "(0 بت إضافية من كلمة المرور): من يعرف كلمة كرت واحد، " +
                        "أو تتسرب له، يستطيع تجربتها على كل أسماء الدفعة " +
                        "والدخول بأي كرت لم يُبع بعد" +
                        (if (sequential) {
                            "، والأسماء التسلسلية تجعل تعدادها أسهل"
                        } else {
                            ""
                        }) +
                        ". لا تستخدمها إلا إن كنت تقصد كلمة موحدة معروفة للمشغّل."
                passwordPattern == PasswordPattern.EMPTY ->
                    "كلمة المرور فارغة (0 بت من كلمة المرور): اسم المستخدم وحده " +
                        "هو السر (~$bits بت، والموصى به $recommended بت على الأقل)، " +
                        "ومن يعرفه أو يخمّنه يدخل بلا كلمة مرور."
                sequential && passwordPattern == PasswordPattern.SAME_AS_USERNAME ->
                    "الأسماء تسلسلية وكلمة السر تساوي اسم المستخدم: الإنتروبيا " +
                        "صفر، وأي شخص يعرف كرتاً واحداً يستطيع تخمين كل كروت الدفعة."
                sequential ->
                    "الأسماء تسلسلية ومتوقعة من أي كرت واحد؛ السر الوحيد هو " +
                        "كلمة المرور المنفصلة (~$bits بت، والموصى به " +
                        "$recommended بت على الأقل)."
                totalBits < CredentialStrength.MIN_RECOMMENDED_BITS ->
                    "قوة الاعتماد ضعيفة (~$bits بت، والموصى به $recommended بت " +
                        "على الأقل): زد الطول أو وسّع مجموعة المحارف أو اختر " +
                        "كلمة سر عشوائية أطول لرفع القوة."
                else ->
                    "كلمة المرور وحدها ضعيفة (~$passwordBitsText بت، والموصى به " +
                        "$recommended بت على الأقل) حتى لو كان اسم المستخدم " +
                        "طويلاً؛ الاسم مطبوع ومعروف فلا يحمي كلمة قصيرة."
            }
        }
    }

    /** Entropy of one creation [spec]; sequential names contribute 0 bits. */
    fun assess(spec: Spec): Assessment {
        val usernameBits = if (spec.sequential) {
            0.0
        } else {
            CredentialStrength.entropyBits(
                spec.usernamePool.length, spec.usernameCoreLength
            )
        }
        val passwordBits = if (spec.passwordPattern == PasswordPattern.RANDOM) {
            CredentialStrength.entropyBits(spec.passwordPool.length, spec.passwordLength)
        } else {
            0.0
        }
        return Assessment(
            usernameBits = usernameBits,
            passwordBits = passwordBits,
            totalBits = usernameBits + passwordBits,
            sequential = spec.sequential,
            passwordPattern = spec.passwordPattern,
        )
    }

    /** Error for an unusable fixed password, or null when it may be used. */
    fun validateFixedPassword(password: String): String? = when {
        password.isEmpty() -> "أدخل كلمة السر الثابتة أولاً"
        password.length > MAX_FIXED_PASSWORD_LENGTH ->
            "كلمة السر الثابتة أطول من $MAX_FIXED_PASSWORD_LENGTH حرفاً"
        password.any { it.isWhitespace() || it.isISOControl() } ->
            "كلمة السر الثابتة يجب ألا تحتوي مسافات أو محارف تحكم"
        else -> null
    }

    /** Arabic-Indic (٠-٩) and Eastern Arabic (۰-۹) digits become ASCII. */
    fun normalizeDigits(input: String): String = buildString(input.length) {
        for (ch in input) {
            append(
                when (ch) {
                    in '٠'..'٩' -> '0' + (ch - '٠')
                    in '۰'..'۹' -> '0' + (ch - '۰')
                    else -> ch
                }
            )
        }
    }

    /**
     * Non-negative integer typed with Arabic or ASCII digits, or null when
     * the field is blank or holds anything but digits.
     */
    fun parseNonNegativeInt(input: String): Int? {
        val clean = normalizeDigits(input).trim()
        if (clean.isEmpty() || !clean.all { it.isDigit() }) return null
        val value = clean.toLongOrNull() ?: return null
        return if (value <= Int.MAX_VALUE) value.toInt() else null
    }

    /** Nominal last sequence number, or null for an empty/invalid range. */
    fun sequenceEnd(start: Long, count: Long): Long? =
        if (start < 1L || count < 1L || start > Long.MAX_VALUE - count + 1L) null
        else start + count - 1L

    /** Card count of an inclusive start..end range, or null when invalid. */
    fun sequenceCount(start: Long, end: Long): Long? =
        if (start < 1L || end < start || end - start == Long.MAX_VALUE) null
        else end - start + 1L

    /** Whole print pages needed for [cards] at [cardsPerPage] per page. */
    fun pagesForCards(cards: Int, cardsPerPage: Int): Int =
        if (cards <= 0 || cardsPerPage <= 0) {
            0
        } else {
            ((cards.toLong() + cardsPerPage - 1L) / cardsPerPage)
                .coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        }

    /** Cards filling [pages] whole pages at [cardsPerPage] per page. */
    fun cardsForPages(pages: Int, cardsPerPage: Int): Int =
        if (pages <= 0 || cardsPerPage <= 0) {
            0
        } else {
            (pages.toLong() * cardsPerPage).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        }

    /** Search normalisation: digits, case, Arabic letter variants, marks. */
    fun normalizeSearchText(input: String): String =
        normalizeDigits(input).lowercase(Locale.ROOT)
            .replace(Regex("[\\u064B-\\u0652\\u0670\\u0640]"), "")
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .replace('إ', 'ا')
            .replace('أ', 'ا')
            .replace('آ', 'ا')
            .trim()

    /** Options containing [query] after normalisation; blank query = all. */
    fun filterByQuery(options: List<String>, query: String): List<String> {
        val needle = normalizeSearchText(query)
        if (needle.isEmpty()) return options
        return options.filter { normalizeSearchText(it).contains(needle) }
    }

    /** Point-of-sale name to print on the card, or null to print nothing. */
    fun posDisplayName(posName: String, showOnCard: Boolean): String? =
        posName.trim().takeIf { showOnCard && it.isNotEmpty() && it != NO_POS_LABEL }

    /**
     * Profile segment of the printed details line, carrying the point of
     * sale when it must show. The router profile itself is never altered;
     * only this display string gains the suffix.
     */
    fun profileDetailsText(profile: String, posName: String, showOnCard: Boolean): String {
        val pos = posDisplayName(posName, showOnCard) ?: return profile
        return "$profile | نقطة البيع: $pos"
    }

    /** Stored point-of-sale options (sentinel excluded), one per line. */
    fun encodePosOptions(options: List<String>): String =
        options.map { it.trim() }
            .filter { it.isNotEmpty() && it != NO_POS_LABEL }
            .distinct()
            .joinToString("\n")

    /** Options decoded from [encodePosOptions] storage. */
    fun decodePosOptions(stored: String?): List<String> =
        stored.orEmpty().lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && it != NO_POS_LABEL }
            .distinct()
            .toList()

    /** [options] plus [name] when it is a real new option. */
    fun withPosOption(options: List<String>, name: String): List<String> {
        val clean = name.trim()
        return if (clean.isEmpty() || clean == NO_POS_LABEL || clean in options) {
            options
        } else {
            options + clean
        }
    }

    /** Note as stored: single line, no segment separator, capped. */
    fun sanitizeNote(note: String): String =
        note.replace('|', ' ')
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(MAX_NOTE_LENGTH)

    /**
     * Card comment recording how the batch was registered: new vs existing
     * batch, point of sale (and whether it prints on the card), and the
     * operator note. It travels to the router and into the local batch
     * record's stored cards, so later print/export can recover it.
     */
    fun batchComment(
        registration: BatchRegistration,
        existingBatchRef: String = "",
        posName: String = "",
        showPosOnCard: Boolean = false,
        note: String = "",
    ): String {
        val segments = mutableListOf<String>()
        segments += when (registration) {
            BatchRegistration.NEW -> "تسجيل: دفعة جديدة"
            BatchRegistration.EXISTING -> {
                val ref = existingBatchRef.trim()
                if (ref.isEmpty()) "تسجيل: دفعة موجودة" else "تسجيل: دفعة موجودة ($ref)"
            }
        }
        val pos = posName.trim().takeIf { it.isNotEmpty() && it != NO_POS_LABEL }
        if (pos != null) {
            segments += "نقطة البيع: $pos " +
                if (showPosOnCard) "(تظهر على الكرت)" else "(لا تظهر على الكرت)"
        }
        val cleanNote = sanitizeNote(note)
        if (cleanNote.isNotEmpty()) segments += "ملاحظة: $cleanNote"
        return segments.joinToString(" | ")
    }

    /** Registration facts recovered from a [batchComment] comment. */
    data class ParsedBatchComment(
        val existingBatchRef: String? = null,
        val posName: String? = null,
        val showPosOnCard: Boolean = false,
        val note: String? = null,
    )

    /** Inverse of [batchComment]; unknown segments are ignored. */
    fun parseBatchComment(comment: String): ParsedBatchComment {
        var existingRef: String? = null
        var posName: String? = null
        var showPos = false
        var note: String? = null
        for (segment in comment.split(" | ")) {
            val clean = segment.trim()
            when {
                clean.startsWith("تسجيل: دفعة موجودة") -> {
                    existingRef = clean.substringAfter('(', "")
                        .substringBefore(')')
                        .trim()
                        .ifEmpty { "" }
                }
                clean.startsWith("نقطة البيع:") -> {
                    val rest = clean.removePrefix("نقطة البيع:").trim()
                    showPos = rest.endsWith("(تظهر على الكرت)")
                    posName = rest
                        .removeSuffix("(تظهر على الكرت)")
                        .removeSuffix("(لا تظهر على الكرت)")
                        .trim()
                        .ifEmpty { null }
                }
                clean.startsWith("ملاحظة:") ->
                    note = clean.removePrefix("ملاحظة:").trim().ifEmpty { null }
            }
        }
        return ParsedBatchComment(existingRef, posName, showPos, note)
    }

    /**
     * Existing-batch merge: [existing] order is kept, a created card whose
     * key already exists replaces that entry in place, new keys append.
     * Registering into an existing batch therefore never duplicates a card.
     */
    fun <T> mergeByKey(
        existing: List<T>,
        created: List<T>,
        key: (T) -> String,
    ): List<T> {
        val merged = existing.toMutableList()
        val indexByKey = HashMap<String, Int>()
        merged.forEachIndexed { index, item -> indexByKey[key(item)] = index }
        for (item in created) {
            val itemKey = key(item)
            val index = indexByKey[itemKey]
            if (index == null) {
                indexByKey[itemKey] = merged.size
                merged += item
            } else {
                merged[index] = item
            }
        }
        return merged
    }

    /** One page of a paginated table, with the page clamped into range. */
    data class PageInfo(
        val page: Int,
        val pageCount: Int,
        val fromIndex: Int,
        val toIndexExclusive: Int,
    )

    /** Pagination math for [total] rows at [pageSize] rows per page. */
    fun paginate(total: Int, page: Int, pageSize: Int): PageInfo {
        val size = pageSize.coerceAtLeast(1)
        val pageCount = if (total <= 0) 1 else (total + size - 1) / size
        val safePage = page.coerceIn(1, pageCount)
        val from = (safePage - 1) * size
        return PageInfo(
            page = safePage,
            pageCount = pageCount,
            fromIndex = from.coerceAtMost(total.coerceAtLeast(0)),
            toIndexExclusive = minOf(total.coerceAtLeast(0), from + size),
        )
    }

    /** The rows of [items] on [page] (clamped) at [pageSize] per page. */
    fun <T> pageSlice(items: List<T>, page: Int, pageSize: Int): List<T> {
        val info = paginate(items.size, page, pageSize)
        return items.subList(info.fromIndex, info.toIndexExclusive)
    }
}
