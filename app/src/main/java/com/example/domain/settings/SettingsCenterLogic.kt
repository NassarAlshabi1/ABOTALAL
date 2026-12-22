package com.example.domain.settings

/**
 * Pure labels/links for the unified settings center. The center only
 * aggregates settings that already exist in their current stores
 * (dark mode + parallel sessions in netcraft_ui_preferences, welcome
 * opt-out in netcraft_prefs, Telegram/AI/Cloud in their own screens);
 * no store is moved or renamed by gathering them in one place.
 */
object SettingsCenterLogic {

    /** Support number already shown across the app (dashboard/login). */
    const val SUPPORT_PHONE = "773114243"
    const val DEVELOPER_NAME = "شركة الهيثم للبرمجيات"

    fun versionLabel(versionName: String, versionCode: Long): String =
        "الإصدار v$versionName (رمز الإصدار $versionCode)"

    fun telLink(phone: String = SUPPORT_PHONE): String = "tel:$phone"

    /** Same normalisation the welcome dialog already uses. */
    fun whatsAppLink(phone: String = SUPPORT_PHONE): String {
        val clean = phone.filter { it.isDigit() }
        val international = if (clean.startsWith("7") && clean.length == 9) "967$clean" else clean
        return "https://wa.me/$international"
    }

    /**
     * Parallel card sessions each open an extra RouterOS API login;
     * above the default the weak-router cost is called out explicitly.
     */
    fun parallelSessionsWarning(sessions: Int): String? = when {
        sessions <= 2 -> null
        sessions <= 4 ->
            "تنبيه: $sessions جلسات متوازية تعني $sessions عمليات دخول API إضافية على الراوتر؛ على معالج ضعيف قد يبطئ ذلك بقية العمليات."
        else ->
            "تحذير: $sessions جلسات متوازية حمل ثقيل على راوتر ضعيف المعالج وقد يسبب مهلات وفشل دفعات؛ استخدمه فقط إن كان الراوتر قوياً."
    }
}
