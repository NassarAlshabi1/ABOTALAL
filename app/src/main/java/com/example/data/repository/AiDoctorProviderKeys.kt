package com.example.data.repository

import java.security.MessageDigest

/**
 * Per-provider API-key ownership for AI Doctor.
 *
 * Security invariant: a key entered for one provider is only ever sent to that
 * provider. Keys, models and first-send consent (bound to provider + key +
 * exact destination, see consentToken) are therefore stored under
 * provider-specific preference names, never in one shared slot.
 *
 * Legacy migration (pre-P1 builds kept a single `api_key_enc`): the old key is
 * assigned to exactly one provider, and only when the saved settings identify
 * that provider unambiguously (explicit `provider` value, or an endpoint that
 * is recognisably Gemini's / Kiyara's / Meta's). When it is ambiguous (e.g. a custom
 * OpenAI-compatible endpoint with no saved provider) the key is NOT copied to
 * any provider and NOT sent anywhere; it stays quarantined in the legacy
 * slot until the user explicitly assigns it to one provider or discards it.
 */
internal enum class AiProvider(val storageId: String, val displayName: String) {
    KIYARA("kiyara", "Kiyara"),
    GEMINI("gemini", "Google Gemini"),
    META("meta", "Meta Muse");

    val keyPref: String get() = "api_key_enc_$storageId"
    val modelPref: String get() = "model_name_$storageId"
    val consentPref: String get() = "key_send_consent_$storageId"

    companion object {
        fun fromStorageId(value: String?): AiProvider? =
            entries.firstOrNull { it.storageId == value?.trim()?.lowercase() }
    }
}

internal sealed interface LegacyKeyMigration {
    /** No legacy key (or provider-specific keys already exist). */
    data object None : LegacyKeyMigration

    /** Legacy key provably belongs to [provider]; move it there only. */
    data class AssignTo(val provider: AiProvider) : LegacyKeyMigration

    /** Owner cannot be proven; quarantine until the user assigns/discards it. */
    data object Ambiguous : LegacyKeyMigration
}

internal object AiDoctorProviderKeys {

    /**
     * Decide what to do with the legacy shared key.
     *
     * @param hasLegacyKey a non-blank legacy `api_key_enc` exists
     * @param providersWithKeys providers that already have their own key stored;
     *        a legacy key is never assigned over an existing provider key
     * @param savedProvider raw saved `provider` preference, if any
     * @param savedEndpoint raw saved `api_endpoint` preference, if any
     */
    fun legacyMigration(
        hasLegacyKey: Boolean,
        providersWithKeys: Set<AiProvider>,
        savedProvider: String?,
        savedEndpoint: String?,
    ): LegacyKeyMigration {
        if (!hasLegacyKey) return LegacyKeyMigration.None
        val endpoint = savedEndpoint?.trim()?.lowercase().orEmpty()
        val identified = AiProvider.fromStorageId(savedProvider) ?: when {
            endpoint.contains("generativelanguage.googleapis.com") -> AiProvider.GEMINI
            endpoint.contains("kiyararouter.web.id") -> AiProvider.KIYARA
            endpoint.contains("api.meta.ai") -> AiProvider.META
            // No provider and no recognisable endpoint: never guess. Sending a
            // Kiyara key to Google or Meta (or vice versa) is exactly the
            // leak P1 fixes.
            else -> null
        }
        return if (identified != null && identified !in providersWithKeys) {
            LegacyKeyMigration.AssignTo(identified)
        } else {
            LegacyKeyMigration.Ambiguous
        }
    }

    /**
     * Which provider a legacy saved model belongs to. Model ids are not secret,
     * but showing a Gemini model as a Kiyara selection (or vice versa) is
     * misleading, so the same one-owner rule applies.
     */
    fun legacyModelOwner(savedModel: String?, savedProvider: String?): AiProvider? {
        val model = savedModel?.trim().orEmpty()
        if (model.isEmpty()) return null
        if (AiDoctorDefaults.modelPresets.any { it.id == model }) return AiProvider.KIYARA
        if (AiDoctorDefaults.metaModelPresets.any { it.id == model }) return AiProvider.META
        if (model.removePrefix("models/").startsWith("gemini", ignoreCase = true)) {
            return AiProvider.GEMINI
        }
        // Meta Muse model ids are muse-* (muse-spark-*, muse-ember-*,
        // muse-wonder-*); no other provider here uses that prefix.
        if (model.removePrefix("models/").startsWith("muse-", ignoreCase = true)) {
            return AiProvider.META
        }
        return AiProvider.fromStorageId(savedProvider)
    }

    /**
     * Non-secret fingerprint of a key. One ingredient of send consent; on its
     * own it is NOT consent (see [consentToken]).
     */
    fun keyFingerprint(apiKey: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(apiKey.trim().toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(32)
    }

    /**
     * Token stored to remember first-send consent, bound to the exact
     * provider, the exact key AND the exact destination
     * (scheme + host + effective port + path + query of [endpointUrl]).
     *
     * Changing the Kiyara endpoint after consenting therefore invalidates the
     * stored token: the key/report must not silently flow to a different
     * server (B07). Returns null when there is no key or the destination is
     * not a well-formed http(s) URL — such a state can never hold consent.
     * Tokens stored by older builds (bare key fingerprint, no destination)
     * never match this format, so upgrading asks once more with the
     * destination shown.
     */
    fun consentToken(provider: AiProvider, apiKey: String, endpointUrl: String): String? {
        if (apiKey.isBlank()) return null
        val destination = AiDoctorEndpointPolicy.canonicalDestination(endpointUrl) ?: return null
        val material = "v2|${provider.storageId}|$destination|${keyFingerprint(apiKey)}"
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(material.toByteArray(Charsets.UTF_8))
        return "v2:" + digest.joinToString("") { "%02x".format(it) }.take(48)
    }

    /**
     * True when [apiKey] may be sent to [endpointUrl] for [provider] without
     * asking again: only if the stored token was granted for this provider,
     * this key and this exact destination.
     */
    fun hasSendConsent(
        provider: AiProvider,
        apiKey: String,
        endpointUrl: String,
        storedConsentToken: String?,
    ): Boolean {
        val expected = consentToken(provider, apiKey, endpointUrl) ?: return false
        return storedConsentToken != null && storedConsentToken == expected
    }
}
