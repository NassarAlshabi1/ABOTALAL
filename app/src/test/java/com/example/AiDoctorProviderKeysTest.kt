package com.example

import com.example.data.repository.AiDoctorProviderKeys
import com.example.data.repository.AiProvider
import com.example.data.repository.LegacyKeyMigration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiDoctorProviderKeysTest {

    @Test
    fun `legacy key with saved gemini provider goes to gemini only`() {
        assertEquals(
            LegacyKeyMigration.AssignTo(AiProvider.GEMINI),
            AiDoctorProviderKeys.legacyMigration(
                hasLegacyKey = true,
                providersWithKeys = emptySet(),
                savedProvider = "gemini",
                savedEndpoint = "https://kiyararouter.web.id/v1/chat/completions",
            )
        )
    }

    @Test
    fun `legacy key identified by endpoint when provider missing`() {
        assertEquals(
            LegacyKeyMigration.AssignTo(AiProvider.KIYARA),
            AiDoctorProviderKeys.legacyMigration(
                true, emptySet(), null,
                "https://kiyararouter.web.id/v1/chat/completions",
            )
        )
        assertEquals(
            LegacyKeyMigration.AssignTo(AiProvider.GEMINI),
            AiDoctorProviderKeys.legacyMigration(
                true, emptySet(), null,
                "https://generativelanguage.googleapis.com/v1beta",
            )
        )
    }

    @Test
    fun `ambiguous legacy key is quarantined never copied to both`() {
        assertEquals(
            LegacyKeyMigration.Ambiguous,
            AiDoctorProviderKeys.legacyMigration(
                true, emptySet(), null,
                "https://custom.example.com/v1/chat/completions",
            )
        )
        assertEquals(
            LegacyKeyMigration.Ambiguous,
            AiDoctorProviderKeys.legacyMigration(true, emptySet(), null, null)
        )
    }

    @Test
    fun `legacy key never overwrites an existing provider key`() {
        assertEquals(
            LegacyKeyMigration.Ambiguous,
            AiDoctorProviderKeys.legacyMigration(
                true, setOf(AiProvider.GEMINI), "gemini", null
            )
        )
    }

    @Test
    fun `no legacy key means no migration`() {
        assertEquals(
            LegacyKeyMigration.None,
            AiDoctorProviderKeys.legacyMigration(false, emptySet(), "gemini", null)
        )
    }

    @Test
    fun `provider storage slots are distinct`() {
        assertTrue(AiProvider.KIYARA.keyPref != AiProvider.GEMINI.keyPref)
        assertTrue(AiProvider.KIYARA.modelPref != AiProvider.GEMINI.modelPref)
        assertTrue(AiProvider.KIYARA.consentPref != AiProvider.GEMINI.consentPref)
        // Meta Muse has its own key/model/consent slots, shared with nobody.
        val keyPrefs = AiProvider.entries.map { it.keyPref }
        val modelPrefs = AiProvider.entries.map { it.modelPref }
        val consentPrefs = AiProvider.entries.map { it.consentPref }
        assertEquals(keyPrefs.size, keyPrefs.toSet().size)
        assertEquals(modelPrefs.size, modelPrefs.toSet().size)
        assertEquals(consentPrefs.size, consentPrefs.toSet().size)
        assertEquals("api_key_enc_meta", AiProvider.META.keyPref)
        assertEquals("model_name_meta", AiProvider.META.modelPref)
        assertEquals("key_send_consent_meta", AiProvider.META.consentPref)
        assertEquals(AiProvider.META, AiProvider.fromStorageId("meta"))
        assertEquals(AiProvider.META, AiProvider.fromStorageId(" Meta "))
    }

    @Test
    fun `legacy key identified as meta goes to meta only`() {
        assertEquals(
            LegacyKeyMigration.AssignTo(AiProvider.META),
            AiDoctorProviderKeys.legacyMigration(
                hasLegacyKey = true,
                providersWithKeys = emptySet(),
                savedProvider = "meta",
                savedEndpoint = "https://kiyararouter.web.id/v1/chat/completions",
            )
        )
        assertEquals(
            LegacyKeyMigration.AssignTo(AiProvider.META),
            AiDoctorProviderKeys.legacyMigration(
                true, emptySet(), null,
                "https://api.meta.ai/v1/chat/completions",
            )
        )
        // A Meta key already stored is never overwritten by the legacy key.
        assertEquals(
            LegacyKeyMigration.Ambiguous,
            AiDoctorProviderKeys.legacyMigration(
                true, setOf(AiProvider.META), "meta", null
            )
        )
        // An existing Meta key does not block assigning a provably-Kiyara
        // legacy key to Kiyara, and never receives it.
        assertEquals(
            LegacyKeyMigration.AssignTo(AiProvider.KIYARA),
            AiDoctorProviderKeys.legacyMigration(
                true, setOf(AiProvider.META), "kiyara", null
            )
        )
    }

    @Test
    fun `legacy model owner is identified or dropped`() {
        assertEquals(
            AiProvider.GEMINI,
            AiDoctorProviderKeys.legacyModelOwner("gemini-2.5-flash", null)
        )
        assertEquals(
            AiProvider.KIYARA,
            AiDoctorProviderKeys.legacyModelOwner("deepseek-ai/deepseek-v4.1-flash", null)
        )
        for (metaModel in listOf(
            "muse-spark-1.3", "muse-spark-1.2", "muse-spark-1.1",
            "muse-ember-1.1", "muse-wonder-1.0", "muse-future-2.0",
        )) {
            assertEquals(
                metaModel,
                AiProvider.META,
                AiDoctorProviderKeys.legacyModelOwner(metaModel, null)
            )
        }
        assertEquals(null, AiDoctorProviderKeys.legacyModelOwner("unknown-model", null))
    }

    @Test
    fun `meta send consent is isolated from kiyara and gemini`() {
        val destination = "https://api.meta.ai/v1/chat/completions"
        val token = AiDoctorProviderKeys.consentToken(AiProvider.META, "meta-key", destination)
        assertTrue(token != null)
        assertTrue(AiDoctorProviderKeys.hasSendConsent(AiProvider.META, "meta-key", destination, token))
        // Same key and destination under another provider: no consent.
        assertFalse(AiDoctorProviderKeys.hasSendConsent(AiProvider.KIYARA, "meta-key", destination, token))
        assertFalse(AiDoctorProviderKeys.hasSendConsent(AiProvider.GEMINI, "meta-key", destination, token))
        // A Kiyara/Gemini consent token never authorises sending to Meta.
        val kiyaraToken = AiDoctorProviderKeys.consentToken(
            AiProvider.KIYARA, "meta-key", "https://kiyararouter.web.id/v1/chat/completions"
        )
        assertFalse(AiDoctorProviderKeys.hasSendConsent(AiProvider.META, "meta-key", destination, kiyaraToken))
        // Different Meta key or a different Meta path: no consent.
        assertFalse(AiDoctorProviderKeys.hasSendConsent(AiProvider.META, "other-key", destination, token))
        assertFalse(
            AiDoctorProviderKeys.hasSendConsent(
                AiProvider.META, "meta-key", "https://api.meta.ai/v1/models", token
            )
        )
        assertFalse(AiDoctorProviderKeys.hasSendConsent(AiProvider.META, "meta-key", destination, null))
    }

    @Test
    fun `send consent is bound to provider exact key and exact destination`() {
        val endpoint = "https://kiyararouter.web.id/v1/chat/completions"
        val token = AiDoctorProviderKeys.consentToken(AiProvider.KIYARA, "key-one", endpoint)
        assertTrue(token != null)
        assertTrue(AiDoctorProviderKeys.hasSendConsent(AiProvider.KIYARA, "key-one", endpoint, token))
        assertTrue(AiDoctorProviderKeys.hasSendConsent(AiProvider.KIYARA, " key-one ", endpoint, token))
        // Different key, provider, or missing/legacy token: no consent.
        assertFalse(AiDoctorProviderKeys.hasSendConsent(AiProvider.KIYARA, "key-two", endpoint, token))
        assertFalse(AiDoctorProviderKeys.hasSendConsent(AiProvider.GEMINI, "key-one", endpoint, token))
        assertFalse(AiDoctorProviderKeys.hasSendConsent(AiProvider.KIYARA, "key-one", endpoint, null))
        assertFalse(AiDoctorProviderKeys.hasSendConsent(AiProvider.KIYARA, "", endpoint, token))
        // Legacy stored value (bare key fingerprint, no destination) never counts.
        assertFalse(
            AiDoctorProviderKeys.hasSendConsent(
                AiProvider.KIYARA, "key-one", endpoint,
                AiDoctorProviderKeys.keyFingerprint("key-one")
            )
        )
    }

    @Test
    fun `changing kiyara endpoint invalidates consent`() {
        val consented = "https://kiyararouter.web.id/v1/chat/completions"
        val token = AiDoctorProviderKeys.consentToken(AiProvider.KIYARA, "key-one", consented)
        // Host, scheme, port, path and query changes all require fresh consent
        // before test-API / fetch-models / analysis may send the key again.
        for (changed in listOf(
            "https://attacker.example.com/v1/chat/completions",
            "https://sub.kiyararouter.web.id/v1/chat/completions",
            "http://kiyararouter.web.id/v1/chat/completions",
            "https://kiyararouter.web.id:8443/v1/chat/completions",
            "https://kiyararouter.web.id/v2/chat/completions",
            "https://kiyararouter.web.id/v1/chat/completions?tenant=other",
        )) {
            assertFalse(
                "consent must not carry over to $changed",
                AiDoctorProviderKeys.hasSendConsent(AiProvider.KIYARA, "key-one", changed, token)
            )
        }
        // Same destination spelled equivalently (case, explicit default port)
        // is still the consented destination.
        assertTrue(
            AiDoctorProviderKeys.hasSendConsent(
                AiProvider.KIYARA, "key-one",
                "https://KIYARAROUTER.WEB.ID:443/v1/chat/completions", token
            )
        )
    }

    @Test
    fun `unparseable destination can never hold consent`() {
        for (bad in listOf("", "not a url", "ftp://example.com/v1", "https://user:pass@example.com/v1")) {
            assertEquals(null, AiDoctorProviderKeys.consentToken(AiProvider.KIYARA, "key-one", bad))
            assertFalse(AiDoctorProviderKeys.hasSendConsent(AiProvider.KIYARA, "key-one", bad, "v2:anything"))
        }
    }
}
