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

    /** Hard floor for the random core of a generated username. */
    const val MIN_CORE_LENGTH: Int = 6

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

    // Card-type option labels (stored in saved UI state; keep stable).
    const val UM_CARD_TYPE_EMPTY: String = "كلمة سر فارغة"
    const val UM_CARD_TYPE_SAME_AS_USERNAME: String = "اسم المستخدم = كلمة السر"
    const val UM_CARD_TYPE_SEPARATE: String = "كلمة سر عشوائية منفصلة"
    const val UM_CARD_TYPE_COMBINED: String = "أرقام وحروف مدمجة"

    enum class Level { CRITICAL, WEAK, OK }

    data class Assessment(
        val usernameBits: Double,
        val passwordBits: Double,
        val totalBits: Double,
        val sequential: Boolean,
        val passwordEqualsUsername: Boolean,
        val coreLength: Int
    ) {
        val level: Level
            get() = when {
                totalBits <= 0.0 -> Level.CRITICAL
                totalBits < MIN_RECOMMENDED_BITS -> Level.WEAK
                else -> Level.OK
            }

        val requiresConfirmation: Boolean
            get() = totalBits < MIN_RECOMMENDED_BITS

        /**
         * Arabic warning naming the concrete risk, or null when the
         * configuration is at/above the recommended strength.
         */
        fun warningAr(): String? {
            if (!requiresConfirmation) return null
            val bits = String.format(Locale.US, "%.1f", totalBits)
            val recommended = String.format(Locale.US, "%.0f", MIN_RECOMMENDED_BITS)
            return when {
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
            else -> ""
        }

    /** Independent-password length for a card type; 0 when there is none. */
    fun umPasswordLength(cardType: String): Int = when (cardType) {
        UM_CARD_TYPE_SEPARATE -> SEPARATE_PASSWORD_LENGTH
        UM_CARD_TYPE_COMBINED -> COMBINED_PASSWORD_LENGTH
        else -> 0
    }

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
            coreLength = coreLength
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
