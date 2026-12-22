package com.example.domain.cloud

/**
 * Pure policy for MikroTik cloud backups. A cloud backup without a
 * password is NOT encrypted by that password, so the app requires one:
 * uploading an unencrypted full router configuration to a cloud slot
 * must never happen by leaving a field blank. The password is sent to
 * the router for this upload only and is never stored by the app;
 * losing it means the backup cannot be restored.
 */
object CloudBackupPolicy {

    const val MIN_PASSWORD_LENGTH = 8
    const val MAX_NAME_LENGTH = 64

    const val HONEST_DESCRIPTION =
        "تُرفع النسخة إلى خانة MikroTik Cloud المرتبطة بهذا الراوتر. " +
            "التشفير بكلمة المرور إلزامي هنا: دونها لا تكون النسخة محمية بكلمة مرور. " +
            "لا يحفظ التطبيق كلمة المرور، وفقدانها يعني تعذّر استعادة النسخة. " +
            "الاستعادة من النسخة السحابية غير متاحة داخل التطبيق حالياً وتتم من الراوتر نفسه."

    const val PASSWORD_WARNING =
        "⚠️ احفظ كلمة مرور النسخة في مكان آمن خارج الهاتف والراوتر. " +
            "لن يعرضها التطبيق مجدداً ولن يستطيع استعادتها لك، وبدونها لا يمكن استعادة هذه النسخة."

    /** Arabic error for the backup name, or null when acceptable. */
    fun nameError(name: String): String? {
        val clean = name.trim()
        if (clean.isEmpty()) return "أدخل اسماً للنسخة السحابية"
        if (clean.length > MAX_NAME_LENGTH) {
            return "اسم النسخة طويل جداً (الحد $MAX_NAME_LENGTH محرفاً)"
        }
        if (clean.any { it.isISOControl() || it in "/\\" }) {
            return "اسم النسخة لا يقبل محارف تحكم أو شرطات مائلة"
        }
        return null
    }

    /** Arabic error for password + confirmation, or null when acceptable. */
    fun passwordError(password: String, confirmation: String): String? = when {
        password.isEmpty() ->
            "كلمة مرور تشفير النسخة إلزامية؛ لن تُرفع نسخة غير محمية بكلمة مرور إلى السحابة"
        password.length < MIN_PASSWORD_LENGTH ->
            "كلمة مرور النسخة قصيرة؛ استخدم $MIN_PASSWORD_LENGTH محارف على الأقل"
        password != confirmation ->
            "تأكيد كلمة المرور لا يطابق كلمة المرور"
        else -> null
    }

    /** Repository-side guard (confirmation already checked in the UI). */
    fun uploadError(name: String, password: String): String? =
        nameError(name) ?: when {
            password.isEmpty() ->
                "كلمة مرور تشفير النسخة إلزامية؛ لم تُرفع أي نسخة"
            password.length < MIN_PASSWORD_LENGTH ->
                "كلمة مرور النسخة قصيرة؛ لم تُرفع أي نسخة"
            else -> null
        }

    /** Honest per-backup encryption label from the router-reported flag. */
    fun encryptionLabel(encrypted: Boolean?): String = when (encrypted) {
        true -> "مشفرة بكلمة مرور (حسب الراوتر)"
        false -> "غير مشفرة بكلمة مرور (حسب الراوتر)"
        null -> "حالة التشفير غير معروفة (لم يبلغها الراوتر)"
    }
}
