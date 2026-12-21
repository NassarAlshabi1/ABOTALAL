package com.example.domain.cards

/**
 * Pure validation + warning logic for Hotspot user profiles
 * (/ip/hotspot/user/profile). The repository re-checks existence and
 * linked users against a fresh router read; this object only decides
 * shape validity and the honest Arabic warnings the UI must show.
 */
object HotspotProfilePolicy {

    /** RouterOS ships a built-in `default` profile that cannot be removed. */
    const val DEFAULT_PROFILE_NAME: String = "default"

    private val RATE_LIMIT = Regex(
        "^\\d+(\\.\\d+)?[kKmMgG]?(/\\d+(\\.\\d+)?[kKmMgG]?)?$"
    )
    private val DURATION = Regex("^(\\d+[smhdw])+$", RegexOption.IGNORE_CASE)

    /** Arabic validation error, or null when the shape is acceptable. */
    fun validate(
        name: String,
        sharedUsers: String,
        rateLimit: String,
        keepaliveTimeout: String,
    ): String? {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return "أدخل اسم الباقة"
        if (cleanName.any { it.isWhitespace() || it.isISOControl() }) {
            return "اسم الباقة لا يقبل مسافة أو حرف تحكم"
        }
        val shared = sharedUsers.trim().toIntOrNull()
        if (shared == null || shared < 1 || shared > 10_000) {
            return "عدد الأجهزة المتزامنة رقم صحيح بين 1 و10000"
        }
        val rate = rateLimit.trim()
        if (rate.isNotEmpty() && rate != "unlimited" &&
            !RATE_LIMIT.matches(rate)
        ) {
            return "تحديد السرعة بصيغة مثل 1M/1M أو 512k/2M أو unlimited"
        }
        val keepalive = keepaliveTimeout.trim()
        if (keepalive.isNotEmpty() && keepalive != "none" &&
            !DURATION.matches(keepalive)
        ) {
            return "زمن خمول الجلسة بصيغة RouterOS مثل 2m أو 1h30m"
        }
        return null
    }

    fun isDefaultProfile(name: String): Boolean =
        name.trim().equals(DEFAULT_PROFILE_NAME, ignoreCase = true)

    /** Delete confirmation text naming the linked-user count. */
    fun deleteWarningAr(name: String, linkedUsers: Int): String = when {
        isDefaultProfile(name) ->
            "الباقة «$name» افتراضية في RouterOS ولا يمكن حذفها."
        linkedUsers > 0 ->
            "سيتم حذف باقة Hotspot «$name» نهائياً، ويرتبط بها حالياً " +
                "$linkedUsers مستخدم. قد يرفض الراوتر الحذف لوجود " +
                "مستخدمين مرتبطين، أو يفقد هؤلاء باقتهم؛ انقلهم لباقة " +
                "أخرى أولاً إن أردت الحفاظ على خدمتهم."
        else ->
            "سيتم حذف باقة Hotspot «$name» نهائياً من الراوتر. " +
                "لا مستخدمين مرتبطين بها في القائمة الحالية."
    }

    /** Edit/rename warning when users are linked to the profile. */
    fun editWarningAr(oldName: String, newName: String, linkedUsers: Int): String? {
        if (linkedUsers <= 0) return null
        return if (oldName != newName) {
            "يرتبط بهذه الباقة $linkedUsers مستخدم؛ إعادة تسميتها قد " +
                "تؤثر في ارتباطهم. بعد الحفظ حدّث البيانات وتحقق من " +
                "باقة المستخدمين على الراوتر."
        } else {
            "يرتبط بهذه الباقة $linkedUsers مستخدم؛ تغيير السرعة أو " +
                "الأجهزة المتزامنة يسري عليهم."
        }
    }
}
