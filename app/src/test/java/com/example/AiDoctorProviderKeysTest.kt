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
    fun `send consent is bound to the exact key`() {
        val fingerprint = AiDoctorProviderKeys.keyFingerprint("key-one")
        assertTrue(AiDoctorProviderKeys.hasSendConsent("key-one", fingerprint))
        assertTrue(AiDoctorProviderKeys.hasSendConsent(" key-one ", fingerprint))
        assertFalse(AiDoctorProviderKeys.hasSendConsent("key-two", fingerprint))
        assertFalse(AiDoctorProviderKeys.hasSendConsent("key-one", null))
        assertFalse(AiDoctorProviderKeys.hasSendConsent("", fingerprint))
    }
}
