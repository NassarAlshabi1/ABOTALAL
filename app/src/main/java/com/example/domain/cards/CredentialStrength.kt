package com.example.domain.cards

import java.util.Locale
import kotlin.math.log2

/**
 * Pure credential-strength policy for generated card batches (audit G01/G02).
 *
 * Entropy model: the secret an attacker must guess to hit one valid card.
 * A random username contributes `coreLength * log2(poolSize)` bits; an
 * independent random password adds its own bits; an empty password or a
 * password equal to the username adds nothing. A sequential username is
 * predictable from any one card, so it contributes zero bits and only an
 * independent password counts.
 *
 * Defaults are strong (>= [MIN_RECOMMENDED_BITS] bits). Weaker operator
 * choices stay available for compatibility with existing card formats, but
 * [Assessment.requiresConfirmation] forces an explicit confirmation dialog
 * naming the risk before anything is created on the router.
 */
object CredentialStrength {

    /** Below this many bits, creation requires explicit confirmation. */
    const val MIN_RECOMMENDED_BITS: Double = 40.0

    /**
     * Hard floor for the random core of a generated voucher username.
     * User Manager batches use the wider operator spec below instead.
     */
    const val MIN_CORE_LENGTH: Int = 6

    // User Manager batch name spec: total length 4..30, and after the
    // operator's prefix/suffix at least 2 random characters must remain.
    // Short names stay possible for legacy card formats; the weak-credential
    // confirmation (not a hard block) is what guards them.
    const val UM_MIN_NAME_LENGTH: Int = 4
    const val UM_MAX_NAME_LENGTH: Int = 30
    const val UM_MIN_CORE_LENGTH: Int = 2

    /** Look-alike characters the one-tap exclusion removes: 0 O 1 I l. */
    const val SIMILAR_CHARS: String = "0O1Il"

    /** Display text for a card whose password is intentionally empty. */
    const val EMPTY_PASSWORD_DISPLAY: String = "بدون كلمة مرور"

    /** Readable alphanumeric pool (no 0/O/1/I), shared by both generators. */
    const val ALPHANUMERIC_POOL: String = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ"

    // User Manager batch dialog defaults: alphanumeric 9 (= 45 bits) plus an
    // independent combined password, instead of the old 9 digits with an
    // empty password (~29.9 bits).
    const val UM_DEFAULT_NAME_PATTERN: String = "احرف وارقام"
    const val UM_DEFAULT_CARD_TYPE: String = "أرقام وحروف مدمجة"
    const val UM_DEFAULT_NAME_LENGTH: Int = 9

    // Voucher default: prefix + 9 alphanumeric (= 45 bits) instead of the
    // old prefix + 6 (= 30 bits). Sequential naming is never the default.
    const val VOUCHER_DEFAULT_USERNAME_LENGTH: Int = 9

    /** Independent "separate" password: 6 alphanumeric = 30 bits. */
    const val SEPARATE_PASSWORD_LENGTH: Int = 6

    /** Independent "combined" password: 8 alphanumeric = 40 bits. */
    const val COMBINED_PASSWORD_LENGTH: Int = 8

    /**
     * Independent 4-digit password: 4 * log2(10) ≈ 13.3 bits. Leading zeros
     * are part of the space (0000..9999), so generation must not trim them.
     */
    const val FOUR_DIGIT_PASSWORD_LENGTH: Int = 4
    const val FOUR_DIGIT_PASSWORD_POOL: String = "0123456789"

    // Card-type option labels (stored in saved UI state; keep stable).
    const val UM_CARD_TYPE_EMPTY: String = "كلمة سر فارغة"
    const val UM_CARD_TYPE_SAME_AS_USERNAME: String = "اسم المستخدم = كلمة السر"
    const val UM_CARD_TYPE_SEPARATE: String = "كلمة سر عشوائية منفصلة"
    const val UM_CARD_TYPE_COMBINED: String = "أرقام وحروف مدمجة"
    const val UM_CARD_TYPE_FOUR_DIGIT: String = "رقم عشوائي من 4 أرقام"

    enum class Level { CRITICAL, WEAK, OK }

    data class Assessment(
        val usernameBits: Double,
        val passwordBits: Double,
        val totalBits: Double,
        val sequential: Boolean,
        val passwordEqualsUsername: Boolean,
        val coreLength: Int,
        /** Password is intentionally empty: it contributes 0 bits and the
         *  username alone is the secret, so creation always confirms. */
        val emptyPassword: Boolean = false
    ) {
        val level: Level
            get() = when {
                totalBits <= 0.0 -> Level.CRITICAL
                totalBits < MIN_RECOMMENDED_BITS -> Level.WEAK
                else -> Level.OK
            }

        val requiresConfirmation: Boolean
            get() = emptyPassword || totalBits < MIN_RECOMMENDED_BITS

        /**
         * Arabic warning naming the concrete risk, or null when the
         * configuration is at/above the recommended strength.
         */
        fun warningAr(): String? {
            if (!requiresConfirmation) return null
            val bits = String.format(Locale.US, "%.1f", totalBits)
            val recommended = String.format(Locale.US, "%.0f", MIN_RECOMMENDED_BITS)
            return when {
                emptyPassword ->
                    "كلمة المرور فارغة (0 بت من كلمة المرور): اسم المستخدم وحده هو " +
                        "السر (~$bits بت، والموصى به $recommended بت على الأقل)، " +
                        "وسيُطبع الكرت باسم المستخدم فقط مع «$EMPTY_PASSWORD_DISPLAY». " +
                        "من يعرف أو يخمّن اسم المستخدم يدخل بلا كلمة مرور."
                sequential && passwordEqualsUsername ->
                    "الأسماء تسلسلية وكلمة السر تساوي اسم المستخدم: الإنتروبيا صفر. " +
                        "أي شخص يعرف كرتاً واحداً (أو الافتراضيات) يستطيع تخمين كل كروت " +
                        "الدفعة والدخول بها قبل بيعها. لا تُنشئ بهذا الإعداد إلا إن كنت " +
                        "تقصد كروتاً مكشوفة الاعتماد."
                sequential ->
                    "الأسماء تسلسلية ومتوقعة من أي كرت واحد؛ السر الوحيد هو كلمة " +
                        "المرور المنفصلة (~$bits بت، والموصى به $recommended بت على " +
                        "الأقل). التخمين الشبكي المتكرر قد يصيب كروتاً نشطة."
                else ->
                    "قوة الاعتماد ضعيفة (~$bits بت، والموصى به $recommended بت على " +
                        "الأقل): مع دفعة نشطة كبيرة يصبح تخمين كرت صالح مجدياً إن لم " +
                        "يحدّ الراوتر معدل محاولات الدخول. زد الطول أو اختر أحرفاً " +
                        "وأرقاماً مع كلمة سر مستقلة لرفع القوة."
            }
        }
    }

    /** Bits of a uniformly random string of [length] over [poolSize] symbols. */
    fun entropyBits(poolSize: Int, length: Int): Double =
        if (poolSize <= 1 || length <= 0) 0.0 else length * log2(poolSize.toDouble())

    /** Username character pool for a User Manager name pattern. */
    fun umUsernamePool(pattern: String, excludedChars: Set<Char> = emptySet()): String =
        when (pattern) {
            "احرف وارقام" -> ALPHANUMERIC_POOL
            "احرف صغيرة فقط" -> "abcdefghijkmnopqrstuvwxyz"
            "احرف كبيرة فقط" -> "ABCDEFGHJKLMNPQRSTUVWXYZ"
            else -> "0123456789"
        }.filter { it !in excludedChars }

    /** Independent-password pool for a card type; empty when there is none. */
    fun umPasswordPool(cardType: String, excludedChars: Set<Char> = emptySet()): String =
        when (cardType) {
            UM_CARD_TYPE_SEPARATE, UM_CARD_TYPE_COMBINED ->
                ALPHANUMERIC_POOL.filter { it !in excludedChars }
            UM_CARD_TYPE_FOUR_DIGIT ->
                FOUR_DIGIT_PASSWORD_POOL.filter { it !in excludedChars }
            else -> ""
        }

    /** Independent-password length for a card type; 0 when there is none. */
    fun umPasswordLength(cardType: String): Int = when (cardType) {
        UM_CARD_TYPE_SEPARATE -> SEPARATE_PASSWORD_LENGTH
        UM_CARD_TYPE_COMBINED -> COMBINED_PASSWORD_LENGTH
        UM_CARD_TYPE_FOUR_DIGIT -> FOUR_DIGIT_PASSWORD_LENGTH
        else -> 0
    }

    /** Exclusion set after the one-tap "exclude look-alikes" action. */
    fun withSimilarExcluded(current: Set<Char>): Set<Char> =
        current + SIMILAR_CHARS.toSet()

    /** True when [excludedChars] already covers every look-alike. */
    fun similarExcluded(excludedChars: Set<Char>): Boolean =
        SIMILAR_CHARS.all { it in excludedChars }

    /**
     * User Manager name-shape rule: total length in
     * [UM_MIN_NAME_LENGTH]..[UM_MAX_NAME_LENGTH] with a random core of at
     * least [UM_MIN_CORE_LENGTH] after prefix/suffix.
     */
    fun isValidUmNameShape(totalLength: Int, prefixLength: Int, suffixLength: Int): Boolean =
        totalLength in UM_MIN_NAME_LENGTH..UM_MAX_NAME_LENGTH &&
            prefixLength >= 0 && suffixLength >= 0 &&
            totalLength - prefixLength - suffixLength >= UM_MIN_CORE_LENGTH

    /**
     * True when [poolSize]^coreLength minus the already-used codes in the
     * same shape still leaves room for [count] new unique usernames.
     */
    fun hasEnoughUmCombinations(
        poolSize: Int,
        coreLength: Int,
        alreadyUsed: Int,
        count: Int
    ): Boolean {
        if (poolSize <= 0 || coreLength <= 0 || count <= 0) return false
        var combinations = 1.0
        repeat(coreLength) { combinations *= poolSize }
        return combinations - alreadyUsed >= count.toDouble()
    }

    /**
     * What print/export shows in the password slot: the real password, or
     * [EMPTY_PASSWORD_DISPLAY] — never the username, which would hand the
     * customer a credential that does not log in.
     */
    fun displayPassword(password: String): String =
        password.ifEmpty { EMPTY_PASSWORD_DISPLAY }

    /**
     * Strength of a User Manager batch configuration. [totalLength] includes
     * prefix/suffix; only the remaining random core carries entropy.
     */
    fun assessUm(
        pattern: String,
        totalLength: Int,
        prefixLength: Int,
        suffixLength: Int,
        cardType: String,
        excludedChars: Set<Char> = emptySet()
    ): Assessment {
        val coreLength = (totalLength - prefixLength - suffixLength).coerceAtLeast(0)
        val usernameBits = entropyBits(umUsernamePool(pattern, excludedChars).length, coreLength)
        val passwordBits = entropyBits(
            umPasswordPool(cardType, excludedChars).length,
            umPasswordLength(cardType)
        )
        return Assessment(
            usernameBits = usernameBits,
            passwordBits = passwordBits,
            totalBits = usernameBits + passwordBits,
            sequential = false,
            passwordEqualsUsername = cardType == UM_CARD_TYPE_SAME_AS_USERNAME,
            coreLength = coreLength,
            emptyPassword = cardType == UM_CARD_TYPE_EMPTY
        )
    }

    /** Strength of a voucher configuration (prefix adds no entropy). */
    fun assessVoucher(
        sequential: Boolean,
        usernameLength: Int,
        matchPasswordWithUsername: Boolean
    ): Assessment {
        val usernameBits =
            if (sequential) 0.0 else entropyBits(ALPHANUMERIC_POOL.length, usernameLength)
        val passwordBits =
            if (matchPasswordWithUsername) 0.0
            else entropyBits(ALPHANUMERIC_POOL.length, SEPARATE_PASSWORD_LENGTH)
        return Assessment(
            usernameBits = usernameBits,
            passwordBits = passwordBits,
            totalBits = usernameBits + passwordBits,
            sequential = sequential,
            passwordEqualsUsername = matchPasswordWithUsername,
            coreLength = if (sequential) 0 else usernameLength
        )
    }

    /**
     * True when a profile has no linked print template, so creating a batch
     * for it must be explicitly confirmed ("create without printing").
     */
    fun requiresTemplateConfirmation(linkedTemplateName: String?): Boolean {
        val name = linkedTemplateName?.trim().orEmpty()
        return name.isEmpty() || name == "-"
    }

    /**
     * Template a newly created batch must print with: the template frozen in
     * the submission snapshot; if the batch was created without one, the
     * template linked to the batch's own profile (never the currently
     * selected profile's, never a silent default). Empty means "no template
     * yet — do not print".
     */
    fun resolveBatchPrintTemplate(
        frozenTemplateName: String?,
        batchProfileTemplateName: String?
    ): String {
        fun usable(name: String?): String? =
            name?.trim()?.takeIf { it.isNotEmpty() && it != "-" }
        return usable(frozenTemplateName) ?: usable(batchProfileTemplateName) ?: ""
    }
}
