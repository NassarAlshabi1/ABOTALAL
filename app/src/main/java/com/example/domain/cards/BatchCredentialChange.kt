package com.example.domain.cards

import java.security.SecureRandom

/**
 * Pure planners for bulk credential edits on existing User Manager cards:
 * changing a batch's passwords and editing username edges (prefix/suffix).
 *
 * Planning is separate from writing on purpose: the whole plan is validated
 * (collisions, lengths, weak choices) before a single `user/set` reaches a
 * weak router, so a bad plan changes nothing instead of half a batch.
 * Execution (repository) is sequential on one session and reports partial
 * failure honestly; renaming a card that is currently logged in can drop
 * its session, which the UI warning must say.
 */
object BatchCredentialChange {

    enum class PasswordMode { EMPTY, SAME_AS_USERNAME, FIXED, RANDOM_FOUR_DIGIT, RANDOM_ALPHANUMERIC }

    data class PasswordChange(val username: String, val newPassword: String)

    data class PasswordPlan(
        val changes: List<PasswordChange>,
        val weakWarningAr: String?,
        val errorAr: String? = null,
    )

    fun planPasswords(
        usernames: List<String>,
        mode: PasswordMode,
        fixedPassword: String = "",
        random: SecureRandom = SecureRandom(),
    ): PasswordPlan {
        val targets = usernames.distinct()
        if (targets.isEmpty()) return PasswordPlan(emptyList(), null, "لم يُختر أي كرت")
        if (mode == PasswordMode.FIXED) {
            if (fixedPassword.isEmpty()) {
                return PasswordPlan(emptyList(), null, "أدخل كلمة المرور الموحدة أو اختر وضعاً آخر")
            }
            if (fixedPassword.any { it.isISOControl() }) {
                return PasswordPlan(emptyList(), null, "كلمة المرور تحتوي حرف تحكم")
            }
        }
        val changes = targets.map { name ->
            val pw = when (mode) {
                PasswordMode.EMPTY -> ""
                PasswordMode.SAME_AS_USERNAME -> name
                PasswordMode.FIXED -> fixedPassword
                PasswordMode.RANDOM_FOUR_DIGIT ->
                    (0 until CredentialStrength.FOUR_DIGIT_PASSWORD_LENGTH)
                        .joinToString("") { random.nextInt(10).toString() }
                PasswordMode.RANDOM_ALPHANUMERIC ->
                    (0 until CredentialStrength.COMBINED_PASSWORD_LENGTH)
                        .joinToString("") {
                            CredentialStrength.ALPHANUMERIC_POOL[
                                random.nextInt(CredentialStrength.ALPHANUMERIC_POOL.length)
                            ].toString()
                        }
            }
            PasswordChange(name, pw)
        }
        val warning = when (mode) {
            PasswordMode.EMPTY ->
                "ستصبح كلمات مرور ${targets.size} كرتاً فارغة: اسم المستخدم وحده هو السر، " +
                    "ومن يعرفه يدخل بلا كلمة مرور. الكروت المطبوعة سابقاً بكلمة مرور لن تطابق الراوتر."
            PasswordMode.SAME_AS_USERNAME ->
                "ستساوي كلمة مرور كل كرت اسمه المطبوع عليه، فلا تضيف أي حماية فوق الاسم."
            PasswordMode.FIXED ->
                "كلمة مرور واحدة لكل الكروت المختارة: تسريب كرت واحد يكشف كلمة مرور الباقي كلها."
            PasswordMode.RANDOM_FOUR_DIGIT ->
                "كلمة مرور من 4 أرقام فقط (~13 بت): قابلة للتخمين بمحاولات متكررة، " +
                    "وكل كرت مطبوع سابقاً سيحتاج إعادة طباعة بكلمته الجديدة."
            PasswordMode.RANDOM_ALPHANUMERIC -> null
        }
        return PasswordPlan(changes, warning)
    }

    enum class EdgeOperation { ADD_PREFIX, REMOVE_PREFIX, ADD_SUFFIX, REMOVE_SUFFIX }

    data class Rename(val oldName: String, val newName: String)

    data class RenamePlan(
        val renames: List<Rename>,
        val skippedUnchanged: List<String>,
        val errorsAr: List<String>,
    ) {
        val isExecutable: Boolean get() = errorsAr.isEmpty() && renames.isNotEmpty()
    }

    /**
     * @param allExistingNames every username currently on the router (not only
     * the selection) so a rename can never collide with an unselected card.
     */
    fun planEdgeRename(
        selected: List<String>,
        allExistingNames: Set<String>,
        operation: EdgeOperation,
        edge: String,
    ): RenamePlan {
        val cleanEdge = edge.trim()
        if (cleanEdge.isEmpty()) {
            return RenamePlan(emptyList(), emptyList(), listOf("أدخل البادئة أو اللاحقة أولاً"))
        }
        if (cleanEdge.any { it.isWhitespace() || it.isISOControl() }) {
            return RenamePlan(emptyList(), emptyList(), listOf("البادئة/اللاحقة لا تقبل مسافة أو حرف تحكم"))
        }
        val targets = selected.distinct()
        if (targets.isEmpty()) {
            return RenamePlan(emptyList(), emptyList(), listOf("لم يُختر أي كرت"))
        }
        val renames = mutableListOf<Rename>()
        val skipped = mutableListOf<String>()
        val errors = mutableListOf<String>()
        val plannedNew = mutableSetOf<String>()
        val stayingNames = allExistingNames - targets.toSet()
        for (name in targets) {
            val newName = when (operation) {
                EdgeOperation.ADD_PREFIX -> cleanEdge + name
                EdgeOperation.REMOVE_PREFIX ->
                    if (name.startsWith(cleanEdge)) name.removePrefix(cleanEdge) else name
                EdgeOperation.ADD_SUFFIX -> name + cleanEdge
                EdgeOperation.REMOVE_SUFFIX ->
                    if (name.endsWith(cleanEdge)) name.removeSuffix(cleanEdge) else name
            }
            when {
                newName == name -> skipped += name
                newName.isEmpty() -> errors += "$name: سيصبح الاسم فارغاً"
                newName.length > CredentialStrength.UM_MAX_NAME_LENGTH ->
                    errors += "$name: الاسم الجديد أطول من ${CredentialStrength.UM_MAX_NAME_LENGTH} حرفاً"
                newName in stayingNames ->
                    errors += "$name: الاسم الجديد $newName موجود أصلاً على الراوتر"
                newName in plannedNew ->
                    errors += "$name: الاسم الجديد $newName مكرر داخل الخطة"
                else -> { plannedNew += newName; renames += Rename(name, newName) }
            }
        }
        return RenamePlan(renames, skipped, errors)
    }
}
