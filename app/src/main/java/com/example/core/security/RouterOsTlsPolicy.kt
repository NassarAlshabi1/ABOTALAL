package com.example.core.security


/**
 * Pure trust decision for RouterOS API-SSL, separated from Android/Keystore so
 * it is unit-testable.
 *
 * Rules (P1):
 *  - An expired / not-yet-valid leaf is always rejected, pinned or not.
 *  - A stored pin is never bypassed: a different certificate always needs
 *    explicit user confirmation, even if it chains to a system CA.
 *  - A CA-valid chain is accepted only with hostname verification (SAN match).
 *  - First use of a non-CA (typically self-signed RouterOS) certificate, a
 *    changed certificate, and a legacy pin stored silently by pre-P1 builds
 *    all require explicit confirmation of the SHA-256 fingerprint. Nothing is
 *    ever trusted silently.
 *  - For a pinned self-signed certificate the fingerprint is the identity the
 *    user confirmed for that host:port; a SAN/CN name mismatch is surfaced in
 *    the confirmation request instead of silently accepted, because RouterOS
 *    default certificates rarely carry a SAN for the LAN IP used to connect.
 */
object RouterOsTlsPolicy {

    enum class PinState { NONE, CONFIRMED_MATCH, LEGACY_MATCH, MISMATCH }
    enum class Validity { VALID, EXPIRED, NOT_YET_VALID }
    enum class ConfirmationReason { FIRST_USE, CHANGED, LEGACY_UNCONFIRMED }

    sealed interface Decision {
        data object AcceptCaVerified : Decision
        data object AcceptPinned : Decision
        data class RequireConfirmation(val reason: ConfirmationReason) : Decision
        data class Reject(val reason: String) : Decision
    }

    fun decide(
        pinState: PinState,
        caChainValid: Boolean,
        hostnameMatches: Boolean,
        validity: Validity,
    ): Decision {
        when (validity) {
            Validity.EXPIRED -> return Decision.Reject(
                "شهادة SSL الخاصة بالراوتر منتهية الصلاحية. جدّد الشهادة على الراوتر ثم أعد المحاولة."
            )
            Validity.NOT_YET_VALID -> return Decision.Reject(
                "شهادة SSL الخاصة بالراوتر غير سارية بعد (تحقق من تاريخ/وقت الراوتر والهاتف)."
            )
            Validity.VALID -> Unit
        }
        return when (pinState) {
            // A previous pin wins over any CA chain: no silent bypass.
            PinState.MISMATCH -> Decision.RequireConfirmation(ConfirmationReason.CHANGED)
            PinState.CONFIRMED_MATCH -> Decision.AcceptPinned
            PinState.LEGACY_MATCH -> Decision.RequireConfirmation(ConfirmationReason.LEGACY_UNCONFIRMED)
            PinState.NONE -> when {
                caChainValid && hostnameMatches -> Decision.AcceptCaVerified
                caChainValid && !hostnameMatches -> Decision.Reject(
                    "شهادة SSL صالحة السلسلة لكنها صادرة لاسم مختلف عن عنوان الراوتر؛ رُفض الاتصال."
                )
                else -> Decision.RequireConfirmation(ConfirmationReason.FIRST_USE)
            }
        }
    }

    /**
     * Hostname verification against SAN dNSName / iPAddress entries.
     * Supports a single left-most wildcard label (`*.example.com`).
     * [commonName] is consulted only when the certificate has no SANs at all,
     * for old RouterOS certificates; CA-path callers pass null to require SAN.
     */
    fun hostnameMatches(
        host: String,
        sanDnsNames: List<String>,
        sanIpAddresses: List<String>,
        commonName: String? = null,
    ): Boolean {
        val target = host.trim().trimEnd('.').lowercase()
        if (target.isEmpty()) return false
        if (sanIpAddresses.any { it.trim().lowercase() == target }) return true
        if (sanDnsNames.any { dnsNameMatches(it, target) }) return true
        if (sanDnsNames.isEmpty() && sanIpAddresses.isEmpty() && !commonName.isNullOrBlank()) {
            return dnsNameMatches(commonName, target)
        }
        return false
    }

    private fun dnsNameMatches(pattern: String, host: String): Boolean {
        val p = pattern.trim().trimEnd('.').lowercase()
        if (p.isEmpty()) return false
        if (!p.startsWith("*.")) return p == host
        val suffix = p.removePrefix("*") // ".example.com"
        if (!host.endsWith(suffix)) return false
        val leftmost = host.removeSuffix(suffix)
        return leftmost.isNotEmpty() && !leftmost.contains('.')
    }
}
