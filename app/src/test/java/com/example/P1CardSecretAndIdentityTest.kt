package com.example

import com.example.data.local.RouterIdentity
import com.example.ui.screens.LatestSearchGate
import com.example.core.security.AesGcmSecretCodec
import com.example.core.security.CardSecretCryptoException
import com.example.core.security.SecretBase64Codec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/**
 * P1: card-secret storage format (AES-GCM v2 + AAD, legacy passthrough,
 * fail-closed), router identity keys, and the card-search generation gate.
 * Pure JVM: the codec's key/Base64 seams avoid Android Keystore/Base64.
 */
class P1CardSecretAndIdentityTest {

    private val key: SecretKey =
        KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()

    private val jvmBase64 = object : SecretBase64Codec {
        override fun encode(bytes: ByteArray): String =
            Base64.getEncoder().encodeToString(bytes)
        override fun decode(text: String): ByteArray =
            Base64.getDecoder().decode(text)
    }

    private fun codec(k: SecretKey? = key) = AesGcmSecretCodec({ k }, jvmBase64)

    @Test
    fun `v2 round trip hides plaintext and is versioned`() {
        val stored = codec().encryptForStorage("4829-secret", aad = "col.a")
        assertTrue(stored.startsWith("enc:v2:"))
        assertFalse(stored.contains("4829-secret"))
        assertEquals("4829-secret", codec().decryptFromStorage(stored, aad = "col.a"))
        // Fresh IV per value: same plaintext encrypts differently.
        assertNotEquals(stored, codec().encryptForStorage("4829-secret", aad = "col.a"))
    }

    @Test
    fun `wrong AAD or wrong key fails closed instead of returning plaintext`() {
        val stored = codec().encryptForStorage("pw", aad = "generated_batches.cardsJson")
        assertThrows(CardSecretCryptoException::class.java) {
            codec().decryptFromStorage(stored, aad = "batch_journal.cardsJson")
        }
        val otherKey = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
        assertThrows(CardSecretCryptoException::class.java) {
            codec(otherKey).decryptFromStorage(stored, aad = "generated_batches.cardsJson")
        }
        assertThrows(CardSecretCryptoException::class.java) {
            codec(null).encryptForStorage("pw", aad = "col.a")
        }
    }

    @Test
    fun `tampered or malformed ciphertext throws, never blanks silently`() {
        val stored = codec().encryptForStorage("pw1234", aad = "col.a")
        val tampered = stored.dropLast(4) + "AAAA"
        assertThrows(CardSecretCryptoException::class.java) {
            codec().decryptFromStorage(tampered, aad = "col.a")
        }
        assertThrows(CardSecretCryptoException::class.java) {
            codec().decryptFromStorage("enc:v2:not-base64!!:x", aad = "col.a")
        }
        assertThrows(CardSecretCryptoException::class.java) {
            codec().decryptFromStorage("enc:v2:onlyonepart", aad = "col.a")
        }
    }

    @Test
    fun `legacy plaintext passes through for migration, v1 still decrypts`() {
        assertEquals("old-plain", codec().decryptFromStorage("old-plain", aad = "col.a"))
        assertEquals("", codec().decryptFromStorage("", aad = "col.a"))
        assertEquals("", codec().encryptForStorage("", aad = "col.a"))

        // Hand-build an enc:v1 value (no AAD) as the legacy API produced.
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val ct = cipher.doFinal("legacy-pw".toByteArray(Charsets.UTF_8))
        val v1 = "enc:v1:" + jvmBase64.encode(cipher.iv) + ":" + jvmBase64.encode(ct)
        assertEquals("legacy-pw", codec().decryptFromStorage(v1, aad = "any.column"))
    }

    @Test
    fun `plaintext that looks like ciphertext still round trips`() {
        val tricky = "enc:v2:AAAA:BBBB"
        val stored = codec().encryptForStorage(tricky, aad = "col.a")
        assertEquals(tricky, codec().decryptFromStorage(stored, aad = "col.a"))
    }

    @Test
    fun `router identity binds host port username without collisions`() {
        val a = RouterIdentity.key("192.168.88.1", 8729, "admin")
        assertEquals(a, RouterIdentity.key(" 192.168.88.1 ", 8729, " admin "))
        assertEquals(
            RouterIdentity.key("Router.LOCAL", 8729, "admin"),
            RouterIdentity.key("router.local", 8729, "admin")
        )
        assertNotEquals(a, RouterIdentity.key("192.168.88.1", 8728, "admin"))
        assertNotEquals(a, RouterIdentity.key("192.168.88.1", 8729, "other"))
        // Delimiter injection cannot forge another triple.
        assertNotEquals(
            RouterIdentity.key("h:8729:5:admin", 1, "x"),
            RouterIdentity.key("h", 8729, "admin")
        )
        assertThrows(IllegalArgumentException::class.java) {
            RouterIdentity.key("", 8729, "admin")
        }
        assertThrows(IllegalArgumentException::class.java) {
            RouterIdentity.key("h", 0, "admin")
        }
    }

    @Test
    fun `legacy keys are marked and never equal a real key`() {
        val legacy = RouterIdentity.legacyKey("192.168.88.1")
        assertTrue(RouterIdentity.isLegacy(legacy))
        assertTrue(RouterIdentity.isLegacy(RouterIdentity.legacyKey("")))
        assertFalse(RouterIdentity.isLegacy(RouterIdentity.key("192.168.88.1", 8729, "admin")))
        assertNotEquals(legacy, RouterIdentity.key("192.168.88.1", 8729, "admin"))
    }

    @Test
    fun `search gate rejects stale generations`() {
        val gate = LatestSearchGate()
        val first = gate.begin()
        val second = gate.begin()
        assertFalse(gate.isCurrent(first)) // slow older answer must be dropped
        assertTrue(gate.isCurrent(second))
        gate.invalidate()
        assertFalse(gate.isCurrent(second))
    }
}
