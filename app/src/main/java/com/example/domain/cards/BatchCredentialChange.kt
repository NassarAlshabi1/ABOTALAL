package com.example.domain.cards

import java.security.SecureRandom
import java.util.Locale
import kotlin.math.log2

/**
 * Pure planners + outcome logic for bulk credential edits on existing
 * User Manager cards: changing a batch's passwords and editing username
 * edges (prefix/suffix).
 *
 * Planning is separate from writing on purpose: the whole plan is validated
 * (collisions, lengths, weak choices) before a single `user/set` reaches a
 * weak router, so a bad plan changes nothing instead of half a batch.
 * Execution (repository) re-validates the plan against a FRESH router read,
 * journals every item (new credential included, encrypted at rest) before
 * the first write, executes sequentially on one session in the safe order
 * computed here, stops at the first ambiguous (non-!trap) failure or
 * session change, and reports partial results naming every card that did
 * not apply. Renaming a card that is currently logged in can drop its
 * session, which the UI warning must say.
 */
object BatchCredentialChange {

    enum class PasswordMode { EMPTY, SAME_AS_USERNAME, FIXED, RANDOM_FOUR_DIGIT, RANDOM_ALPHANUMERIC }

    data class PasswordChange(val username: String, val newPassword: String) {
        // Never let a planned password reach a log via toString().
        override fun toString(): String =
            "PasswordChange(username=$username, newPassword=***)"
    }

    data class PasswordPlan(
        val changes: List<PasswordChange>,
        val weakWarningAr: String?,
        val errorAr: String? = null,
    )

    /** Strength estimate for one operator-chosen (fixed) password. */
    data class FixedPasswordStrength(
        val bits: Double,
        val weak: Boolean,
        val warningAr: String,
    )

    private val COMMON_PASSWORDS = setOf(
        "123456", "12345678", "123456789", "12345", "1234", "111111",
        "password", "admin", "letmein", "qwerty", "abc123", "000000",
        "123123", "654321", "7777777", "1234567", "1234567890",
    )

    /**
     * Honest entropy estimate for a human-chosen password: character-pool
     * size from the classes actually present, capped hard for common,
     * repeated, or sequential choices (a human picking "abcd1234" did not
     * sample uniformly from the pool). This is an upper-bound estimate,
     * labelled as such in the warning.
     */
    fun assessFixedPassword(password: String): FixedPasswordStrength {
        var pool = 0
        if (password.any { it.isLowerCase() }) pool += 26
        if (password.any { it.isUpperCase() }) pool += 26
        if (password.any { it.isDigit() }) pool += 10
        if (password.any { !it.isLetterOrDigit() && !it.isWhitespace() }) pool += 33
        if (password.any { it.isWhitespace() }) pool += 1
        var bits = if (pool <= 1 || password.isEmpty()) 0.0
            else password.length * log2(pool.toDouble())
        val lower = password.lowercase(Locale.ROOT)
        val repeated = password.isNotEmpty() && password.all { it == password[0] }
        val sequential = password.length >= 3 && (
            password.zipWithNext().all { (a, b) -> b - a == 1 } ||
                password.zipWithNext().all { (a, b) -> a - b == 1 }
            )
        when {
            lower in COMMON_PASSWORDS -> bits = minOf(bits, 8.0)
            repeated -> bits = minOf(bits, log2(pool.coerceAtLeast(2).toDouble()))
            sequential -> bits = minOf(bits, 12.0)
        }
        val weak = bits < CredentialStrength.MIN_RECOMMENDED_BITS
        val bitsText = String.format(Locale.US, "%.1f", bits)
        val recommended = String.format(
            Locale.US, "%.0f", CredentialStrength.MIN_RECOMMENDED_BITS
        )
        val warning = buildString {
            append(
                "كلمة مرور واحدة لكل الكروت المختارة: تسريب كرت واحد يكشف " +
                    "كلمة مرور الباقي كلها. قوتها التقديرية ~$bitsText بت " +
                    "(الموصى به $recommended بت على الأقل)، والتقدير حد أعلى " +
                    "لكلمة يختارها إنسان."
            )
            if (weak) {
                append(
                    " هذه الكلمة ضعيفة: من يعرف اسم كرت واحد يستطيع تخمينها " +
                        "بمحاولات متكررة إن لم يحدّ الراوتر معدل الدخول."
                )
            }
        }
        return FixedPasswordStrength(bits = bits, weak = weak, warningAr = warning)
    }

    /** Bits in the password ALONE for a generated-password mode. A known
     *  username contributes nothing once the attacker has the card name,
     *  so a 4-digit password is ~13.3 bits no matter how long the name is. */
    fun passwordOnlyBits(mode: PasswordMode): Double = when (mode) {
        PasswordMode.EMPTY, PasswordMode.SAME_AS_USERNAME -> 0.0
        PasswordMode.FIXED -> 0.0 // operator-chosen; see assessFixedPassword
        PasswordMode.RANDOM_FOUR_DIGIT -> CredentialStrength.entropyBits(
            CredentialStrength.FOUR_DIGIT_PASSWORD_POOL.length,
            CredentialStrength.FOUR_DIGIT_PASSWORD_LENGTH,
        )
        PasswordMode.RANDOM_ALPHANUMERIC -> CredentialStrength.entropyBits(
            CredentialStrength.ALPHANUMERIC_POOL.length,
            CredentialStrength.COMBINED_PASSWORD_LENGTH,
        )
    }

    /**
     * True when a User Manager generation card type's PASSWORD alone is
     * below the recommended floor and must be confirmed explicitly, even
     * when a long random username pushes the combined total above it.
     * The printed username is known to anyone holding/seeing the card, so
     * name length must not hide a 4-digit (or empty/same-as-name) password.
     */
    fun generationPasswordRequiresConfirmation(
        cardType: String,
        excludedChars: Set<Char> = emptySet(),
    ): Boolean {
        val passwordBits = CredentialStrength.entropyBits(
            CredentialStrength.umPasswordPool(cardType, excludedChars).length,
            CredentialStrength.umPasswordLength(cardType),
        )
        return passwordBits < CredentialStrength.MIN_RECOMMENDED_BITS
    }

    /** Arabic warning for the generation confirmation above, or null when
     *  the password alone meets the floor. */
    fun generationPasswordWarningAr(
        cardType: String,
        excludedChars: Set<Char> = emptySet(),
    ): String? {
        if (!generationPasswordRequiresConfirmation(cardType, excludedChars)) return null
        val passwordBits = CredentialStrength.entropyBits(
            CredentialStrength.umPasswordPool(cardType, excludedChars).length,
            CredentialStrength.umPasswordLength(cardType),
        )
        val bits = String.format(Locale.US, "%.1f", passwordBits)
        val recommended = String.format(
            Locale.US, "%.0f", CredentialStrength.MIN_RECOMMENDED_BITS
        )
        return when (cardType) {
            CredentialStrength.UM_CARD_TYPE_FOUR_DIGIT ->
                "كلمة المرور رقم من 4 أرقام فقط (~$bits بت، والموصى به " +
                    "$recommended بت على الأقل): طول اسم المستخدم لا يحميها، " +
                    "لأن الاسم مطبوع ومعروف، ومن يعرفه يحتاج تخمين 4 أرقام " +
                    "فقط (10000 احتمال) بمحاولات متكررة."
            CredentialStrength.UM_CARD_TYPE_EMPTY ->
                "كلمة المرور فارغة (0 بت): اسم المستخدم وحده هو السر، " +
                    "وطوله لا يضيف كلمة مرور."
            CredentialStrength.UM_CARD_TYPE_SAME_AS_USERNAME ->
                "كلمة المرور تساوي اسم المستخدم المطبوع (0 بت إضافية): " +
                    "لا حماية فوق الاسم نفسه."
            else ->
                "كلمة المرور وحدها ضعيفة (~$bits بت، والموصى به " +
                    "$recommended بت على الأقل) حتى لو كان اسم المستخدم طويلاً؛ " +
                    "الاسم مطبوع ومعروف فلا يحمي كلمة قصيرة."
        }
    }

    fun planPasswords(
        usernames: List<String>,
        mode: PasswordMode,
        fixedPassword: String = "",
        random: SecureRandom = SecureRandom(),
    ): PasswordPlan {
        val targets = usernames.distinct()
        if (targets.isEmpty()) return PasswordPlan(emptyList(), null, "لم يُختر أي كرت")
        if (targets.any { it.isBlank() }) {
            return PasswordPlan(emptyList(), null, "يوجد كرت بلا اسم مستخدم في الاختيار")
        }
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
            PasswordMode.FIXED -> assessFixedPassword(fixedPassword).warningAr
            PasswordMode.RANDOM_FOUR_DIGIT ->
                "كلمة مرور من 4 أرقام فقط (~13 بت): قابلة للتخمين بمحاولات متكررة، " +
                    "وكل كرت مطبوع سابقاً سيحتاج إعادة طباعة بكلمته الجديدة."
            PasswordMode.RANDOM_ALPHANUMERIC -> null
        }
        return PasswordPlan(changes, warning)
    }

    /**
     * Shape validation for a password-change list arriving at the
     * repository (the UI planner is not the only caller). Returns an
     * Arabic error or null. Existence on the router is checked separately
     * against the fresh read.
     */
    fun validatePasswordChanges(changes: List<PasswordChange>): String? = when {
        changes.isEmpty() -> "لم يُختر أي كرت لتغيير كلمة مروره"
        changes.any { it.username.isBlank() } -> "يوجد كرت بلا اسم مستخدم"
        changes.distinctBy { it.username }.size != changes.size ->
            "أسماء الكروت مكررة داخل خطة تغيير كلمات المرور"
        changes.any { c -> c.newPassword.any { it.isISOControl() } } ->
            "كلمة مرور جديدة تحتوي حرف تحكم"
        changes.any { it.newPassword.isNotEmpty() && it.newPassword.isBlank() } ->
            "كلمة مرور جديدة مسافات فقط ليست فارغة ولا صالحة"
        else -> null
    }

    enum class EdgeOperation { ADD_PREFIX, REMOVE_PREFIX, ADD_SUFFIX, REMOVE_SUFFIX }

    data class Rename(val oldName: String, val newName: String)

    data class RenamePlan(
        /** Renames in SAFE EXECUTION ORDER (chains resolved), not input order. */
        val renames: List<Rename>,
        val skippedUnchanged: List<String>,
        val errorsAr: List<String>,
    ) {
        val isExecutable: Boolean get() = errorsAr.isEmpty() && renames.isNotEmpty()
    }

    /**
     * Orders [renames] so a rename never targets a name still occupied by
     * a not-yet-renamed card (chains like `xB→B` after `B→C`, or adding a
     * prefix where `B→xB` must wait for `xB→xxB`). Names in
     * [allExistingNames] that are not rename sources stay occupied forever.
     * Returns the ordered list, or null when the plan is cyclic or a target
     * collides with a staying name / another target. Pure and total: the
     * repository runs this again against the FRESH router names.
     */
    fun orderRenamesSafely(
        renames: List<Rename>,
        allExistingNames: Set<String>,
    ): List<Rename>? {
        if (renames.distinctBy { it.oldName }.size != renames.size) return null
        if (renames.distinctBy { it.newName }.size != renames.size) return null
        if (renames.any { it.oldName == it.newName }) return null
        val sources = renames.map { it.oldName }.toSet()
        val staying = allExistingNames - sources
        if (renames.any { it.newName in staying }) return null
        val remaining = renames.toMutableList()
        val occupied = allExistingNames.toMutableSet()
        val ordered = mutableListOf<Rename>()
        while (remaining.isNotEmpty()) {
            val next = remaining.firstOrNull { it.newName !in occupied }
                ?: return null // cycle: every target is still occupied
            remaining.remove(next)
            occupied.remove(next.oldName)
            occupied.add(next.newName)
            ordered += next
        }
        return ordered
    }

    /**
     * @param allExistingNames every username currently on the router (not only
     * the selection) so a rename can never collide with an unselected card,
     * a selected-but-unchanged card, or a card earlier in a chain.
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
        val errors = mutableListOf<String>()
        val skipped = mutableListOf<String>()
        val candidates = mutableListOf<Rename>()
        for (name in targets) {
            if (name.isBlank()) {
                errors += "يوجد كرت بلا اسم مستخدم في الاختيار"
                continue
            }
            if (allExistingNames.isNotEmpty() && name !in allExistingNames) {
                errors += "$name: غير موجود في قائمة الراوتر الحالية؛ حدّث القائمة ثم أعد المحاولة"
                continue
            }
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
                newName.any { it.isWhitespace() || it.isISOControl() } ->
                    errors += "$name: الاسم الجديد يحتوي مسافة أو حرف تحكم"
                else -> candidates += Rename(name, newName)
            }
        }
        // Collision scope is EVERYTHING that will still exist after the
        // plan: unselected cards AND selected-but-unchanged (skipped)
        // cards AND targets of other renames. orderRenamesSafely treats
        // only rename sources as vacating; skipped names are not sources,
        // so `xB→B` with an unchanged `B` is refused, while a true chain
        // (`xxB→xB`, `xB→B`) is ordered `xB→B` first.
        val duplicateTargets = candidates.groupBy { it.newName }
            .filterValues { it.size > 1 }.keys
        duplicateTargets.forEach { dup ->
            errors += "الاسم الجديد $dup مكرر داخل الخطة"
        }
        val staying = allExistingNames - candidates.map { it.oldName }.toSet()
        candidates.filter { it.newName in staying }.forEach {
            errors += "${it.oldName}: الاسم الجديد ${it.newName} موجود أصلاً على الراوتر"
        }
        val ordered = if (errors.isEmpty()) {
            orderRenamesSafely(candidates, allExistingNames)
        } else {
            null
        }
        if (errors.isEmpty() && ordered == null) {
            errors += "خطة إعادة التسمية دورية أو متصادمة؛ لم يُكتب أي كرت"
        }
        return RenamePlan(ordered ?: emptyList(), skipped, errors)
    }

    /**
     * Shape validation for a rename list arriving at the repository.
     * Collision/order against fresh names is [orderRenamesSafely]'s job.
     */
    fun validateRenames(renames: List<Rename>): String? = when {
        renames.isEmpty() -> "لم يُختر أي كرت لإعادة تسميته"
        renames.any { it.oldName.isBlank() || it.newName.isBlank() } ->
            "يوجد اسم فارغ داخل خطة إعادة التسمية"
        renames.any { it.oldName == it.newName } ->
            "يوجد كرت اسمه الجديد يساوي اسمه الحالي داخل الخطة"
        renames.distinctBy { it.oldName }.size != renames.size ->
            "أسماء الكروت مكررة داخل خطة إعادة التسمية"
        renames.distinctBy { it.newName }.size != renames.size ->
            "الأسماء الجديدة مكررة داخل خطة إعادة التسمية"
        renames.any { it.newName.length > CredentialStrength.UM_MAX_NAME_LENGTH } ->
            "اسم جديد أطول من ${CredentialStrength.UM_MAX_NAME_LENGTH} حرفاً داخل الخطة"
        renames.any { r -> r.newName.any { it.isWhitespace() || it.isISOControl() } } ->
            "اسم جديد يحتوي مسافة أو حرف تحكم داخل الخطة"
        else -> null
    }

    // ---- Bulk delete / enable / disable (same journal + outcomes) ----

    /** Bulk UM card operation journaled exactly like a credential edit. */
    enum class BulkAction(val labelAr: String) {
        DELETE("حذف جماعي"),
        ENABLE("تفعيل جماعي"),
        DISABLE("تعطيل جماعي"),
    }

    /** Shape validation for a bulk delete/enable/disable selection. */
    fun validateBulkUsernames(usernames: List<String>): String? = when {
        usernames.isEmpty() -> "لم يُختر أي كرت"
        usernames.any { it.isBlank() } -> "يوجد كرت بلا اسم مستخدم في الاختيار"
        usernames.distinct().size != usernames.size ->
            "أسماء الكروت مكررة داخل الاختيار الجماعي"
        else -> null
    }

    /**
     * Reconciles journaled bulk items against a FRESH router read
     * ([freshDisabledByName]: username -> disabled flag; absent = the card
     * is not on the router). Pure and total:
     * - already APPLIED items are never rewritten;
     * - DELETE of a card absent on resume counts APPLIED (the lost reply
     *   evidently landed, or it was removed meanwhile — either way the
     *   goal state holds), while absent on a fresh plan is a named FAILED;
     * - ENABLE/DISABLE of a card already in the target state counts
     *   APPLIED without a write; absent is a named FAILED;
     * - everything else returns to PENDING for sequential execution.
     */
    fun reconcileBulkItems(
        action: BulkAction,
        items: List<ItemOutcome>,
        freshDisabledByName: Map<String, Boolean>,
        isResume: Boolean,
    ): List<ItemOutcome> = items.map { item ->
        if (item.status == ItemStatus.APPLIED) return@map item
        val disabled = freshDisabledByName[item.oldName]
        when (action) {
            BulkAction.DELETE -> when {
                disabled != null ->
                    item.copy(status = ItemStatus.PENDING, error = "")
                isResume ->
                    item.copy(status = ItemStatus.APPLIED, error = "")
                else -> item.copy(
                    status = ItemStatus.FAILED,
                    error = "غير موجود على الراوتر عند المزامنة الطازجة",
                )
            }
            BulkAction.ENABLE, BulkAction.DISABLE -> {
                val targetDisabled = action == BulkAction.DISABLE
                when {
                    disabled == null -> item.copy(
                        status = ItemStatus.FAILED,
                        error = "غير موجود على الراوتر عند المزامنة الطازجة",
                    )
                    disabled == targetDisabled ->
                        item.copy(status = ItemStatus.APPLIED, error = "")
                    else ->
                        item.copy(status = ItemStatus.PENDING, error = "")
                }
            }
        }
    }

    // ---- Execution outcomes (shared by repository + journal) ----

    enum class ItemStatus { PENDING, APPLIED, FAILED, UNKNOWN, NOT_ATTEMPTED }

    /**
     * One journaled item. For PASSWORD, [newName] is empty and
     * [newPassword] is the credential that must survive a crash; for
     * RENAME, [newPassword] is empty. toString never shows the password.
     */
    data class ItemOutcome(
        val oldName: String,
        val newName: String = "",
        val newPassword: String = "",
        val status: ItemStatus = ItemStatus.PENDING,
        val error: String = "",
    ) {
        override fun toString(): String =
            "ItemOutcome(oldName=$oldName, newName=$newName, " +
                "newPassword=***, status=$status, error=$error)"
        /** Display name for failure lists (never the password). */
        val displayName: String
            get() = if (newName.isNotEmpty()) "$oldName ← $newName" else oldName
    }

    /**
     * Classifies a failed router write. Only a !trap is a confirmed
     * refusal (FAILED, safe to continue with the next card). Everything
     * else — timeout, EOF, !fatal, socket reset, deadline — may already
     * have been applied by RouterOS while its reply was lost, so it is
     * UNKNOWN and execution must stop instead of pressing a weak router
     * and under-counting what actually changed.
     */
    fun classifyWriteFailure(wasTrap: Boolean): ItemStatus =
        if (wasTrap) ItemStatus.FAILED else ItemStatus.UNKNOWN

    /** True for messages the native API uses for ambiguous timeouts,
     *  including the current «انتهت المهلة أثناء تنفيذ» wording. */
    fun isAmbiguousTimeoutMessage(message: String?): Boolean {
        val msg = message?.lowercase(Locale.ROOT) ?: return false
        return msg.contains("انتهت المهلة") || msg.contains("انتهت مهلة") ||
            msg.contains("timeout") || msg.contains("timed out") ||
            msg.contains("غير مؤكدة") || msg.contains("قد يكون الراوتر نفّذ")
    }

    /** Items a resume must still reconcile (everything not confirmed). */
    fun remainingForResume(items: List<ItemOutcome>): List<ItemOutcome> =
        items.filter { it.status != ItemStatus.APPLIED }

    /**
     * Honest Arabic result naming every card that did not apply (capped),
     * distinguishing confirmed failures from unknown (possibly applied)
     * and not-attempted, with the resume path. Never includes passwords.
     */
    fun resultSummaryAr(
        kindLabelAr: String,
        items: List<ItemOutcome>,
        operationId: String,
        cap: Int = 20,
    ): String {
        val applied = items.count { it.status == ItemStatus.APPLIED }
        val failed = items.filter { it.status == ItemStatus.FAILED }
        val unknown = items.filter { it.status == ItemStatus.UNKNOWN }
        val notAttempted = items.filter {
            it.status == ItemStatus.NOT_ATTEMPTED || it.status == ItemStatus.PENDING
        }
        if (applied == items.size) {
            return "$kindLabelAr: اكتملت على $applied من ${items.size} كرتاً."
        }
        fun named(list: List<ItemOutcome>): String {
            val shown = list.take(cap).joinToString("؛ ") { item ->
                if (item.error.isBlank()) item.displayName
                else "${item.displayName}: ${item.error}"
            }
            val more = if (list.size > cap) "؛ و${list.size - cap} كرتاً آخر" else ""
            return shown + more
        }
        return buildString {
            append("$kindLabelAr: طُبّقت على $applied من ${items.size} كرتاً فقط.")
            if (failed.isNotEmpty()) {
                append(" فشل مؤكد (${failed.size}): ${named(failed)}.")
            }
            if (unknown.isNotEmpty()) {
                append(
                    " حالة غير مؤكدة (${unknown.size}) قد تكون طُبّقت على " +
                        "الراوتر رغم انقطاع الرد: ${named(unknown)}."
                )
            }
            if (notAttempted.isNotEmpty()) {
                append(" لم تُحاول (${notAttempted.size}): ${named(notAttempted)}.")
            }
            append(
                " العملية محفوظة بسجل مشفر ($operationId) ويمكن استئنافها " +
                    "على الراوتر نفسه دون إعادة توليد أو إعادة تطبيق الناجحين؛ " +
                    "لا تعيد إنشاء الخطة من الصفر."
            )
        }
    }
}
