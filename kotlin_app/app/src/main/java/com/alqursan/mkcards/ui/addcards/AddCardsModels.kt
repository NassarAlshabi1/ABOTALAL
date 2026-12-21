package com.alqursan.mkcards.ui.addcards

// نموذج حالة شاشة إنشاء الكروت — مطابق للحقول في
// mkcards/ui_flet/views/hotspot_add_cards/print_box.py :: _PrintBox._build_create_request
//   username_alphabet, password_alphabet, username_length, password_length,
//   username_case, password_case, password_mode(random/fixed/empty/same), fixed_password,
//   exclude_char + exclude_char_enabled, code_length, code_starts_with, code_ends_with,
//   sequence_start, sequence_end, count / pages_count, plan_id, router_id, sale_point,
//   defer_provisioning

data class MkPlan(
    val id: String,
    val name: String,
    val price: Double? = null,
    val timeHours: Int? = null,
    val validityDays: Int? = null,
    val downloadGb: Double? = null,
    val rateLimit: String? = null,
    val sharedUsers: Int? = null,
    val serverProfile: String? = null,
    val billingMethod: String? = null,   // ثابت / نسبة (plan_billing_fixed / plan_billing_percent)
    val commission: Double? = null,
    val linkedCards: Int? = null,
    val linkedDesignName: String? = null,
    val cardsPerPage: Int? = null,
    val mode: PlanMode = PlanMode.HOTSPOT,
)

enum class PlanMode(val labelKey: String) {
    HOTSPOT("plan_mode_hotspot"),
    USERMANAGER("plan_mode_usermanager"),
    EXTERNAL("plan_mode_external"),
}

data class MkRouter(
    val id: String,
    val name: String,
    val serverProfile: String? = null,
)

data class MkSalePoint(
    val id: String,
    val name: String,
    val number: String? = null,
    val accountName: String? = null,
    val active: Boolean = true,
)

data class MkBatch(
    val id: String,
    val batchNumber: String? = null,
    val planName: String,
    val count: Int,
    val createdAt: String? = null,
    val status: String? = null,
    val isUrgent: Boolean = false,
)

/** أنماط كلمة المرور — مطابق _password_style_label (same/random/fixed/empty) */
enum class PasswordStyle(val label: String) {
    SAME_AS_USERNAME("pwd_same_as_username"),
    RANDOM("pwd_random"),
    FIXED("pwd_fixed"),
    EMPTY("hotspot_pwd_empty"),
}

/** مجموعات التوليد — مطابق constants.py :: build_generation_alphabet (alnum/letters/digits) */
enum class Charset(val alphabet: String) {
    ALNUM("alnum"),
    LETTERS("letters"),
    DIGITS("digits"),
}

/** حالة نموذج خيارات الباقة (_PlanOptionsForm.current_control_values) */
data class AddCardsFormState(
    val planId: String? = null,
    val routerId: String? = null,
    val salePoint: MkSalePoint? = null,
    val showSalePointOnCard: Boolean = false,
    val pagesCount: Int? = null,          // فارغ = اجعل عدد الكروت قابلاً للتغيير
    val cardsCount: Int = 0,
    val cardStart: Int = 1,
    val cardEnd: Int = 1,
    val usernameCharset: Charset = Charset.ALNUM,
    val usernameLength: Int = 6,
    val usernameUpperCase: Boolean = true, // hotspot_add_username_case (upper/lower/same)
    val passwordStyle: PasswordStyle = PasswordStyle.RANDOM,
    val passwordCharset: Charset = Charset.ALNUM,
    val passwordLength: Int = 6,
    val passwordUpperCase: Boolean = true,
    val fixedPassword: String = "",
    val excludeChar: String = "",
    val excludeCharEnabled: Boolean = false,
) {
    val needsSequenceFix: Boolean
        get() = cardEnd < cardStart
}

/** طلب إنشاء الدفعة — حرفياً حقول _build_create_request */
data class CreateBatchRequest(
    val planId: String,
    val routerId: String?,
    val usernameAlphabet: String,
    val passwordAlphabet: String,
    val usernameLength: Int,
    val passwordLength: Int,
    val usernameCase: String,      // upper / lower / same
    val passwordCase: String,
    val passwordMode: String,      // random / fixed / empty / same
    val fixedPassword: String?,
    val excludeChar: String?,
    val codeLength: Int,
    val codeStartsWith: String?,
    val codeEndsWith: String?,
    val sequenceStart: Int?,
    val sequenceEnd: Int?,
    val count: Int,
    val deferProvisioning: Boolean,
    val salePoint: MkSalePoint?,
)

/** صيغة عرض القيم مع الوحدات — مطابق _fmt_value_unit / _fmt_number */
object MkFormat {
    val units = mapOf(
        "plan_unit_days" to "أيام", "plan_unit_hours" to "ساعات",
        "plan_unit_weeks" to "أسابيع", "plan_unit_months" to "أشهر",
        "plan_unit_mb" to "ميجابايت", "plan_unit_gb" to "جيجابايت",
    )
    fun number(v: Double): String =
        if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()
    fun valueUnit(v: Double?, unitKey: String?): String? {
        if (v == null) return null
        val u = unitKey?.let { units[it] } ?: ""
        return number(v) + if (u.isEmpty()) "" else " $u"
    }
}
