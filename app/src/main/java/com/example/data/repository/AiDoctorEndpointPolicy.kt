package com.example.data.repository

import java.net.URI

/**
 * Pure destination policy for AI Doctor (B07).
 *
 * Two invariants live here so they can be unit-tested without Android/OkHttp:
 * 1. A send-consent is bound to the *actual* destination identity
 *    (scheme + host + effective port + path + query), not just to the key.
 * 2. "Private host" (the only hosts plain HTTP may talk to) is decided by
 *    parsing an IP literal, never by a textual prefix on a DNS name:
 *    `fc.example.com` is a public DNS name, not IPv6 ULA.
 */
internal object AiDoctorEndpointPolicy {

    /**
     * Canonical identity of [endpointUrl] for consent binding, or null when the
     * URL is not a well-formed http(s) destination (no host, embedded
     * credentials, fragment, …). A null identity can never hold consent, so an
     * unparseable destination always requires fresh explicit approval and then
     * fails endpoint validation before anything is sent.
     *
     * Scheme/host are lower-cased and an absent port is replaced by the scheme
     * default, so `https://EXAMPLE.com/v1` and `https://example.com:443/v1`
     * are the same destination. Any other change — provider is bound by the
     * caller, scheme, host, port, path or query — yields a different identity
     * and therefore invalidates prior consent. Textually different spellings
     * of the same IPv6 address also differ; that only ever asks again, which
     * is the safe direction.
     */
    fun canonicalDestination(endpointUrl: String): String? {
        val uri = runCatching { URI(endpointUrl.trim()) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase() ?: return null
        if (scheme != "https" && scheme != "http") return null
        if (uri.userInfo != null || uri.fragment != null) return null
        val host = uri.host?.lowercase()?.removePrefix("[")?.removeSuffix("]")
            ?.takeIf { it.isNotBlank() } ?: return null
        val port = when {
            uri.port >= 0 -> uri.port
            scheme == "https" -> 443
            else -> 80
        }
        if (port !in 1..65535) return null
        val path = uri.rawPath?.takeIf { it.isNotEmpty() } ?: "/"
        val query = uri.rawQuery?.let { "?$it" }.orEmpty()
        // Bracket IPv6 literals so host/port stay unambiguous in the identity.
        val hostPart = if (':' in host) "[$host]" else host
        return "$scheme://$hostPart:$port$path$query"
    }

    /**
     * True only for loopback / private / link-local IP literals (and the exact
     * name `localhost`). DNS names are rejected outright — including public
     * names that merely start with `fc`/`fd`, and `.local`/`*.localhost`
     * names whose resolution is not guaranteed to stay on this device/LAN.
     * Plain HTTP to such a host could otherwise carry the router report (and,
     * before the credential check, headers) to a public server in clear text.
     */
    fun isLoopbackOrPrivateHost(rawHost: String): Boolean {
        val host = rawHost.trim().lowercase().removePrefix("[").removeSuffix("]")
        if (host == "localhost") return true
        if (':' in host) {
            val groups = parseIpv6Literal(host) ?: return false
            return isPrivateIpv6(groups)
        }
        val octets = parseIpv4Literal(host) ?: return false
        return isPrivateIpv4(octets)
    }

    /** Strict dotted-quad: 4 decimal octets, no leading zeros (octal ambiguity). */
    internal fun parseIpv4Literal(host: String): List<Int>? {
        val parts = host.split('.')
        if (parts.size != 4) return null
        val octets = ArrayList<Int>(4)
        for (part in parts) {
            if (part.isEmpty() || part.length > 3) return null
            if (!part.all { it in '0'..'9' }) return null
            if (part.length > 1 && part[0] == '0') return null
            val value = part.toInt()
            if (value > 255) return null
            octets += value
        }
        return octets
    }

    private fun isPrivateIpv4(o: List<Int>): Boolean =
        o[0] == 10 ||                                  // 10.0.0.0/8 private
            o[0] == 127 ||                             // 127.0.0.0/8 loopback
            (o[0] == 172 && o[1] in 16..31) ||         // 172.16.0.0/12 private
            (o[0] == 192 && o[1] == 168) ||            // 192.168.0.0/16 private
            (o[0] == 169 && o[1] == 254) ||            // 169.254.0.0/16 link-local
            o.all { it == 0 }                          // 0.0.0.0 unspecified/local

    /**
     * Parses an IPv6 literal into its 8 16-bit groups, or null if [host] is
     * not a syntactically valid IPv6 address. Manual parsing (instead of
     * InetAddress) so a malformed literal can never fall back to a DNS lookup.
     * Zone ids (`fe80::1%eth0`) are rejected: URI hosts should not carry them
     * and their meaning is device-specific.
     */
    internal fun parseIpv6Literal(host: String): List<Int>? {
        if (host.isEmpty() || '%' in host) return null
        val halves = host.split("::")
        if (halves.size > 2) return null

        fun parseSide(side: String): List<Int>? {
            if (side.isEmpty()) return emptyList()
            val pieces = side.split(':')
            val groups = ArrayList<Int>(pieces.size + 1)
            for ((index, piece) in pieces.withIndex()) {
                if ('.' in piece) {
                    // Embedded IPv4 tail counts as two groups, last piece only.
                    if (index != pieces.lastIndex) return null
                    val octets = parseIpv4Literal(piece) ?: return null
                    groups += (octets[0] shl 8) or octets[1]
                    groups += (octets[2] shl 8) or octets[3]
                } else {
                    if (piece.isEmpty() || piece.length > 4) return null
                    if (!piece.all { it in '0'..'9' || it in 'a'..'f' }) return null
                    groups += piece.toInt(16)
                }
            }
            return groups
        }

        return if (halves.size == 2) {
            val left = parseSide(halves[0]) ?: return null
            val right = parseSide(halves[1]) ?: return null
            // "::" must compress at least one all-zero group.
            if (left.size + right.size > 7) return null
            left + List(8 - left.size - right.size) { 0 } + right
        } else {
            val groups = parseSide(halves[0]) ?: return null
            if (groups.size != 8) return null
            groups
        }
    }

    private fun isPrivateIpv6(g: List<Int>): Boolean {
        // ::1 loopback
        if (g.dropLast(1).all { it == 0 } && g[7] == 1) return true
        // fc00::/7 unique-local (ULA): first byte 1111110x
        if ((g[0] shr 8) and 0xFE == 0xFC) return true
        // fe80::/10 link-local: first 10 bits 1111111010
        if ((g[0] shr 8) == 0xFE && (g[0] and 0xC0) == 0x80) return true
        // ::ffff:a.b.c.d IPv4-mapped: judge by the embedded IPv4 address.
        if (g.subList(0, 5).all { it == 0 } && g[5] == 0xFFFF) {
            return isPrivateIpv4(
                listOf(g[6] shr 8, g[6] and 0xFF, g[7] shr 8, g[7] and 0xFF)
            )
        }
        return false
    }
}
