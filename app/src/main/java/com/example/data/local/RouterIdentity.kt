package com.example.data.local


/**
 * Stable identity of one router for scoping cached data and batch history.
 *
 * Host alone is not an identity: the same host/IP can be reused by a
 * different router, and one router can be reached with different
 * port/username pairs. The key therefore binds host + port + username
 * (length-prefixed so delimiter characters inside a field cannot collide
 * with another triple). A saved-profile id would be even more stable, but
 * manual connections have none, so the triple is the common denominator;
 * callers that have a [RouterConnection] should use [of].
 *
 * Rows written before v9 have no verified identity. They are migrated under
 * [legacyKey] (host-only, clearly marked) and are NEVER merged into a real
 * router's data or silently deleted: DAOs expose them through explicit
 * `*Legacy*` queries so the UI can surface them for manual reconciliation.
 */
object RouterIdentity {

    private const val PREFIX = "rk1:"
    private const val LEGACY_PREFIX = "legacy-host:"
    const val LEGACY_UNASSIGNED = "legacy:unassigned"

    fun key(host: String, port: Int, username: String): String {
        val h = normalizeHost(host)
        val u = username.trim()
        require(h.isNotEmpty()) { "router host must not be blank" }
        require(port in 1..65535) { "router port out of range" }
        require(u.isNotEmpty()) { "router username must not be blank" }
        return "$PREFIX${h.length}:$h:$port:${u.length}:$u"
    }

    fun of(connection: RouterConnection): String =
        key(connection.host, connection.port, connection.username)

    /** Identity for pre-v9 rows, derived from the only thing they recorded. */
    fun legacyKey(host: String): String {
        val h = normalizeHost(host)
        return if (h.isEmpty()) LEGACY_UNASSIGNED else LEGACY_PREFIX + h
    }

    fun isLegacy(routerKey: String): Boolean =
        routerKey.startsWith("legacy:") || routerKey.startsWith(LEGACY_PREFIX)

    /** SQL LIKE pattern matching every legacy key (for DAO legacy queries). */
    const val LEGACY_LIKE_PATTERN = "legacy%"

    private fun normalizeHost(host: String): String =
        host.trim().lowercase().removeSurrounding("[", "]")
}
