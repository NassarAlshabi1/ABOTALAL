package com.example.domain.cards

import com.example.data.model.UserManagerUser

/**
 * Drift between a frozen generated-batch record and the live router list,
 * shared by User Manager and Hotspot batches. Pure logic: the UI feeds it
 * the decrypted frozen cards and the currently synced live cards, and
 * gates reprint/export on the result so stale paper is never produced
 * silently. With no live list there is nothing to compare against, so no
 * drift is claimed (the frozen record is all we have).
 */
object BatchDrift {

    /** One live router card, mode-neutral. */
    data class LiveCard(
        val name: String,
        val password: String,
        val profile: String,
        val disabled: Boolean = false,
        /** User Manager card whose profile is exhausted/expired. Its
         *  live profile reads blank, so profile comparison alone
         *  cannot see it; Hotspot has no such state (always false). */
        val expired: Boolean = false,
    ) {
        override fun toString(): String =
            "LiveCard(name=$name, password=***, profile=$profile, " +
                "disabled=$disabled)"
    }

    data class Drift(
        /** Frozen cards no longer on the router (deleted/renamed). */
        val missing: List<String> = emptyList(),
        /** Frozen cards whose live password differs from the record. */
        val passwordChanged: List<String> = emptyList(),
        /** Frozen cards whose live profile differs from the record. */
        val profileChanged: List<String> = emptyList(),
        /** Frozen cards currently disabled on the router. */
        val disabled: List<String> = emptyList(),
        /** Frozen cards expired/exhausted on the router (UM). */
        val expired: List<String> = emptyList(),
        /** False when there was no live list to compare against. */
        val compared: Boolean = false,
    ) {
        val hasDrift: Boolean
            get() = missing.isNotEmpty() || passwordChanged.isNotEmpty() ||
                profileChanged.isNotEmpty() || disabled.isNotEmpty() ||
                expired.isNotEmpty()

        /** Honest Arabic summary naming every drifted card (capped). */
        fun summaryAr(cap: Int = 20): String {
            if (!compared) {
                return "لا قائمة حية من الراوتر للمقارنة؛ حدّث البيانات " +
                    "قبل إعادة الطباعة للتحقق من الانحراف."
            }
            if (!hasDrift) {
                return "لا انحراف: كروت السجل مطابقة لقائمة الراوتر الحالية."
            }
            fun named(list: List<String>): String {
                val shown = list.take(cap).joinToString("، ")
                val more = if (list.size > cap) "، و${list.size - cap} أخرى" else ""
                return shown + more
            }
            return buildString {
                if (missing.isNotEmpty()) {
                    append("غير موجودة على الراوتر (${missing.size}): ")
                    append(named(missing)).append(". ")
                }
                if (passwordChanged.isNotEmpty()) {
                    append("تغيّرت كلمة مرورها (${passwordChanged.size}): ")
                    append(named(passwordChanged)).append(". ")
                }
                if (profileChanged.isNotEmpty()) {
                    append("تغيّرت باقتها (${profileChanged.size}): ")
                    append(named(profileChanged)).append(". ")
                }
                if (disabled.isNotEmpty()) {
                    append("معطلة حالياً (${disabled.size}): ")
                    append(named(disabled)).append(". ")
                }
                if (expired.isNotEmpty()) {
                    append("منتهية/مستنفدة (${expired.size}): ")
                    append(named(expired)).append(".")
                }
            }.trim()
        }
    }

    fun compare(frozen: List<UserManagerUser>, live: List<LiveCard>): Drift =
        compare(frozen, live.associateBy { it.name })

    /** Map form for list UIs: build the live index once per router
     *  list, not once per batch per recomposition. */
    fun compare(
        frozen: List<UserManagerUser>,
        liveByName: Map<String, LiveCard>,
    ): Drift {
        if (frozen.isEmpty() || liveByName.isEmpty()) {
            return Drift(compared = false)
        }
        val missing = mutableListOf<String>()
        val passwordChanged = mutableListOf<String>()
        val profileChanged = mutableListOf<String>()
        val disabled = mutableListOf<String>()
        val expired = mutableListOf<String>()
        for (card in frozen) {
            val current = liveByName[card.username]
            if (current == null) {
                missing += card.username
                continue
            }
            if (current.password != card.password) {
                passwordChanged += card.username
            }
            if (current.profile.isNotBlank() && card.profile.isNotBlank() &&
                current.profile != card.profile
            ) {
                profileChanged += card.username
            }
            if (current.disabled) disabled += card.username
            if (current.expired) expired += card.username
        }
        return Drift(
            missing = missing,
            passwordChanged = passwordChanged,
            profileChanged = profileChanged,
            disabled = disabled,
            expired = expired,
            compared = true,
        )
    }

    /** Live User Manager users as mode-neutral cards: disabled is
     *  `!active`, expiry rides [UserManagerUser.profileExpired]. */
    fun fromUserManager(users: List<UserManagerUser>): List<LiveCard> =
        users.map { user ->
            LiveCard(
                name = user.username,
                password = user.password,
                profile = user.profile,
                disabled = !user.active,
                expired = user.profileExpired,
            )
        }

    /**
     * Cards safe to reprint: exactly the frozen batch members still on
     * the router, with the LIVE password/profile/active state. Missing
     * cards are excluded (printing them would sell a credential that
     * does not log in); [compare] names them for the warning gate. With
     * no live list the frozen record is returned unchanged.
     */
    fun printable(
        frozen: List<UserManagerUser>,
        live: List<LiveCard>,
    ): List<UserManagerUser> {
        if (frozen.isEmpty() || live.isEmpty()) return frozen
        val liveByName = live.associateBy { it.name }
        return frozen.mapNotNull { card ->
            val current = liveByName[card.username] ?: return@mapNotNull null
            card.copy(
                password = current.password,
                profile = current.profile.ifBlank { card.profile },
                active = !current.disabled,
            )
        }
    }
}
