package com.example.data.repository

import java.security.MessageDigest

/**
 * Per-provider API-key ownership for AI Doctor.
 *
 * Security invariant: a key entered for one provider is only ever sent to that
 * provider. Keys, models and first-send consent are therefore stored under
 * provider-specific preference names, never in one shared slot.
 *
 * Legacy migration (pre-P1 builds kept a single `api_key_enc`): the old key is
 * assigned to exactly one provider, and only when the saved settings identify
 * that provider unambiguously (explicit `provider` value, or an endpoint that
 * is recognisably Gemini's / Kiyara's). When it is ambiguous (e.g. a custom
 * OpenAI-compatible endpoint with no saved provider) the key is NOT copied to
 * either provider and NOT sent anywhere; it stays quarantined in the legacy
 * slot until the user explicitly assigns it to one provider or discards it.
 */
internal enum class AiProvider(val storageId: String, val displayName: String) {
    KIYARA("kiyara", "Kiyara"),
    GEMINI("gemini", "Google Gemini");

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
            // No provider and no recognisable endpoint: never guess. Sending a
            // Kiyara key to Google (or vice versa) is exactly the leak P1 fixes.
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
        if (model.removePrefix("models/").startsWith("gemini", ignoreCase = true)) {
            return AiProvider.GEMINI
        }
        return AiProvider.fromStorageId(savedProvider)
    }

    /**
     * Non-secret fingerprint of a key, stored to remember first-send consent.
     * Consent is bound to the exact key: replacing the key requires fresh
     * consent before it is sent anywhere.
     */
    fun keyFingerprint(apiKey: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(apiKey.trim().toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(32)
    }

    /** True when [apiKey] may be sent to its provider without asking again. */
    fun hasSendConsent(apiKey: String, storedConsentFingerprint: String?): Boolean =
        apiKey.isNotBlank() &&
            storedConsentFingerprint != null &&
            storedConsentFingerprint == keyFingerprint(apiKey)
}
