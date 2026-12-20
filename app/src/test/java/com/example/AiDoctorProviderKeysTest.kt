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
        assertEquals(null, AiDoctorProviderKeys.legacyModelOwner("unknown-model", null))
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
