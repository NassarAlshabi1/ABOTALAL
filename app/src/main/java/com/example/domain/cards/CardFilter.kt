package com.example.domain.cards

import com.example.data.model.UserManagerUser

/**
 * Pure search/filter/sort for the User Manager card list. The screen keeps
 * its router-side search; this is the local half, extracted so scope,
 * profile, query-field, and ordering semantics are regression-tested
 * instead of living inside a composable.
 */
object CardFilter {

    enum class Scope { ALL, ACTIVE, INACTIVE, EXPIRED }
    enum class Field { USERNAME, PROFILE, SERIAL, STATUS }
    enum class Sort { USERNAME_ASC, USERNAME_DESC, PROFILE_THEN_USERNAME, EXPIRED_FIRST }

    fun filter(
        users: List<UserManagerUser>,
        scope: Scope = Scope.ALL,
        profile: String? = null,
        query: String = "",
        field: Field = Field.USERNAME,
        sort: Sort = Sort.USERNAME_ASC,
    ): List<UserManagerUser> {
        val q = query.trim()
        val filtered = users.filter { user ->
            val inScope = when (scope) {
                Scope.ALL -> true
                Scope.ACTIVE -> user.active
                Scope.INACTIVE -> !user.active
                // Confirmed expiry only — a disabled card is an operator
                // decision, never proof of expiry.
                Scope.EXPIRED -> user.isConfirmedExpired
            }
            val inProfile = profile.isNullOrBlank() || user.profile == profile
            val matchesQuery = q.isEmpty() || when (field) {
                Field.USERNAME -> user.username.contains(q, ignoreCase = true)
                Field.PROFILE -> user.profile.contains(q, ignoreCase = true)
                Field.SERIAL -> user.serialNumber.contains(q, ignoreCase = true)
                Field.STATUS ->
                    (if (user.active) "تم التفعيل" else "غير مفعل").contains(q)
            }
            inScope && inProfile && matchesQuery
        }
        return when (sort) {
            Sort.USERNAME_ASC -> filtered.sortedBy { it.username.lowercase() }
            Sort.USERNAME_DESC -> filtered.sortedByDescending { it.username.lowercase() }
            Sort.PROFILE_THEN_USERNAME ->
                filtered.sortedWith(compareBy({ it.profile.lowercase() }, { it.username.lowercase() }))
            Sort.EXPIRED_FIRST ->
                filtered.sortedWith(
                    compareByDescending<UserManagerUser> { it.isConfirmedExpired }
                        .thenBy { it.username.lowercase() }
                )
        }
    }

    /** Distinct profiles present, for the profile filter menu. */
    fun profilesOf(users: List<UserManagerUser>): List<String> =
        users.map { it.profile }.filter { it.isNotBlank() }.distinct().sorted()
}
