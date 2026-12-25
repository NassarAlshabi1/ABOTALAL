package com.example.core.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import com.example.core.telemetry.OperationTelemetry

/** Thrown when a stored card secret cannot be encrypted/decrypted. Callers on
 *  card-secret paths must surface this (fail closed): never fall back to
 *  storing or returning plaintext/ciphertext as if it were the secret.
 *  The message never contains the secret value. */
class CardSecretCryptoException(message: String, cause: Throwable? = null) :
    Exception(message, cause)

/** Base64 seam so the AES-GCM codec is unit-testable on the JVM (android.util
 *  .Base64 is unavailable there, and java.util.Base64 needs API 26 > minSdk). */
interface SecretBase64Codec {
    fun encode(bytes: ByteArray): String
    fun decode(text: String): ByteArray
}

private object AndroidBase64Codec : SecretBase64Codec {
    override fun encode(bytes: ByteArray): String =
        Base64.encodeToString(bytes, Base64.NO_WRAP)
    override fun decode(text: String): ByteArray =
        Base64.decode(text, Base64.NO_WRAP)
}

/**
 * AES-256-GCM field codec with a versioned, self-describing storage format:
 *
 *  - `enc:v2:<b64 iv>:<b64 ciphertext>` — current. The caller-supplied AAD
 *    (e.g. "cached_usermanager_users.password") is authenticated, so a value
 *    copied into another column/table fails decryption instead of silently
 *    opening in the wrong place.
 *  - `enc:v1:<b64 iv>:<b64 ciphertext>` — legacy (router passwords, tokens);
 *    decrypt-only here, no AAD.
 *  - anything else — legacy plaintext written before encryption existed. It
 *    is returned as-is on read so pre-migration data still opens; the v8→v9
 *    Room migration (and [com.example.data.local.LegacyCardSecretReencryptor])
 *    re-encrypts it. A value that *claims* to be encrypted (v1/v2 prefix)
 *    but fails to decrypt throws [CardSecretCryptoException] — it is never
 *    returned as plaintext and never silently blanked on card-secret paths.
 */
class AesGcmSecretCodec(
    private val keyProvider: () -> SecretKey?,
    private val base64: SecretBase64Codec
) {
    /**
     * Encrypts [plain] for storage. Always encrypts (even if [plain] happens
     * to start with "enc:v2:" — on card paths the in-memory value is known
     * plaintext, so idempotence checks would corrupt such a password).
     * Empty stays empty (a blank card password is not a secret).
     * @throws CardSecretCryptoException if no key / encryption fails.
     */
    fun encryptForStorage(plain: String, aad: String): String {
        if (plain.isEmpty()) return ""
        val key = keyProvider()
            ?: throw CardSecretCryptoException("Secure key unavailable; refusing to store plaintext")
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key)
            cipher.updateAAD(aad.toByteArray(Charsets.UTF_8))
            val ct = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
            PREFIX_V2 + base64.encode(cipher.iv) + ":" + base64.encode(ct)
        } catch (e: Exception) {
            throw CardSecretCryptoException("Encryption failed; refusing to store plaintext", e)
        }
    }

    /**
     * Decrypts a stored value. Legacy plaintext (no prefix) passes through
     * for migration compatibility; a prefixed value that cannot be decrypted
     * (wrong key, wrong AAD, tampered, malformed) throws — fail closed.
     */
    fun decryptFromStorage(stored: String, aad: String): String {
        if (stored.isEmpty()) return ""
        val isV2 = stored.startsWith(PREFIX_V2)
        val isV1 = stored.startsWith(PREFIX_V1)
        if (!isV2 && !isV1) return stored // legacy plaintext, pre-encryption row
        val key = keyProvider()
            ?: throw CardSecretCryptoException("Secure key unavailable; cannot decrypt stored secret")
        return try {
            val body = stored.removePrefix(if (isV2) PREFIX_V2 else PREFIX_V1)
            val parts = body.split(":", limit = 2)
            require(parts.size == 2) { "malformed" }
            val iv = base64.decode(parts[0])
            val ct = base64.decode(parts[1])
            require(iv.size == IV_LENGTH) { "bad iv" }
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
            if (isV2) cipher.updateAAD(aad.toByteArray(Charsets.UTF_8))
            String(cipher.doFinal(ct), Charsets.UTF_8)
        } catch (e: Exception) {
            throw CardSecretCryptoException("Stored secret could not be decrypted", e)
        }
    }

    fun isEncrypted(stored: String): Boolean =
        stored.startsWith(PREFIX_V2) || stored.startsWith(PREFIX_V1)

    /**
     * Strict variant of the legacy (v1/no-AAD) decrypt for saved router
     * passwords and bot tokens: a value that claims to be encrypted but
     * cannot be decrypted is an explicit [Result.failure] ("corrupt stored
     * secret"), never an empty string indistinguishable from "no password
     * saved". Blank and legacy plaintext still succeed. Callers must show
     * the corrupt state and must not overwrite the stored value with a
     * blank derived from the failure — only an explicitly typed new secret
     * (or explicit deletion) may replace it.
     */
    fun decryptLegacyStrict(stored: String?): Result<String> {
        if (stored.isNullOrBlank()) return Result.success(stored ?: "")
        if (!isEncrypted(stored)) return Result.success(stored) // legacy plaintext
        return try {
            Result.success(decryptFromStorage(stored, aad = ""))
        } catch (e: CardSecretCryptoException) {
            Result.failure(e)
        }
    }

    companion object {
        const val PREFIX_V1 = "enc:v1:"
        const val PREFIX_V2 = "enc:v2:"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val IV_LENGTH = 12
        private const val TAG_BITS = 128
    }
}

/**
 * Field-level encryption for secrets at rest (router passwords, Telegram bot
 * tokens, card passwords). Uses an AES-256-GCM key that never leaves the
 * Android Keystore; no Context is needed, which is what makes Room
 * TypeConverters and the v8→v9 migration able to use it.
 */
object CryptoManager {

    private const val KEY_ALIAS = "netcraft_master_key"

    @Volatile
    private var cachedKey: SecretKey? = null

    private val codec = AesGcmSecretCodec(
        keyProvider = { getOrCreateKey() },
        base64 = AndroidBase64Codec
    )

    /**
     * Test-only key injection. Android Keystore does not exist under
     * Robolectric, so integration tests that exercise Room card-secret
     * converters install a plain JVM AES key here instead of weakening the
     * fail-closed production path. Production code never calls this; on a
     * real device the key always comes from Android Keystore above.
     */
    internal fun installKeyForTests(key: SecretKey?) {
        synchronized(this) { cachedKey = key }
    }

    private fun getOrCreateKey(): SecretKey? {
        cachedKey?.let { return it }
        // Synchronized creation: two threads racing first use must not each
        // generate a key (the loser's values would be undecryptable).
        return synchronized(this) {
            cachedKey?.let { return it }
            try {
                val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
                val existing = ks.getKey(KEY_ALIAS, null) as? SecretKey
                if (existing != null) {
                    cachedKey = existing
                    return existing
                }
                val generator = KeyGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore"
                )
                generator.init(
                    KeyGenParameterSpec.Builder(
                        KEY_ALIAS,
                        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                    )
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .setKeySize(256)
                        .build()
                )
                generator.generateKey().also { cachedKey = it }
            } catch (e: Exception) {
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.CRYPTO_RESULT,
                    operation = OperationTelemetry.Operation.CRYPTO_ENCRYPT,
                    outcome = OperationTelemetry.Outcome.FAILURE,
                    errorClass = OperationTelemetry.ErrorClass.CRYPTO
                )
                null
            }
        }
    }

    // --- Card-secret API (strict, fail-closed) -------------------------------

    /** Encrypts a card secret for Room storage. Throws instead of ever
     *  returning plaintext. [aad] binds the value to its column. */
    fun encryptCardSecret(plain: String, aad: String): String =
        codec.encryptForStorage(plain, aad)

    /** Decrypts a stored card secret. Legacy plaintext passes through (to be
     *  re-encrypted by migration/re-encryptor); decrypt failure throws. */
    fun decryptCardSecret(stored: String, aad: String): String =
        codec.decryptFromStorage(stored, aad)

    fun isEncrypted(stored: String): Boolean = codec.isEncrypted(stored)

    // --- Legacy API (router passwords / tokens; unchanged contract) ----------

    /** Encrypts [plain] as enc:v1; returns blank unchanged and null when
     *  secure encryption is unavailable. Never falls back to plaintext.
     *  Always encrypts: a user-chosen secret that merely starts with
     *  "enc:v1:" is plaintext and must not be stored as-is. Callers
     *  preserving an existing ciphertext do so explicitly. */
    fun encrypt(plain: String): String? {
        if (plain.isBlank()) return plain
        val key = getOrCreateKey() ?: return null
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val ct = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
            AesGcmSecretCodec.PREFIX_V1 +
                Base64.encodeToString(cipher.iv, Base64.NO_WRAP) + ":" +
                Base64.encodeToString(ct, Base64.NO_WRAP)
        } catch (e: Exception) {
            OperationTelemetry.record(
                event = OperationTelemetry.Event.CRYPTO_RESULT,
                operation = OperationTelemetry.Operation.CRYPTO_ENCRYPT,
                outcome = OperationTelemetry.Outcome.FAILURE,
                errorClass = OperationTelemetry.ErrorClass.CRYPTO
            )
            null
        }
    }

    /**
     * Strict decrypt for saved router passwords / bot tokens. Failure means
     * the stored value is corrupt (wrong/lost Keystore key, tampered): the
     * caller must surface that state explicitly and must not persist a
     * blank over it. See [AesGcmSecretCodec.decryptLegacyStrict].
     */
    fun decryptStrict(stored: String?): Result<String> {
        val result = codec.decryptLegacyStrict(stored)
        if (result.isFailure) {
            OperationTelemetry.record(
                event = OperationTelemetry.Event.CRYPTO_RESULT,
                operation = OperationTelemetry.Operation.CRYPTO_DECRYPT,
                outcome = OperationTelemetry.Outcome.FAILURE,
                errorClass = OperationTelemetry.ErrorClass.CRYPTO
            )
        }
        return result
    }

    /** Decrypts a value produced by [encrypt]. Legacy plaintext (no prefix) is
     *  returned unchanged so pre-migration data still opens. Never throws;
     *  returns "" on decrypt failure (existing callers treat that as
     *  "re-enter the secret"). New code must use [decryptStrict] so a corrupt
     *  stored secret is never mistaken for an absent one; card-secret paths
     *  must use [decryptCardSecret], which fails loudly. */
    fun decrypt(stored: String?): String = decryptStrict(stored).getOrDefault("")
}

/**
 * Guard against destroying a corrupt-but-maybe-recoverable stored secret:
 * when decrypting the saved value failed, the UI only has a blank, and
 * persisting that blank would erase the ciphertext forever. A save may
 * replace it only with an explicitly entered new secret.
 */
object CorruptSecretGuard {
    fun refuseBlankOverwrite(storedDecryptFailed: Boolean, incomingPlain: String): Boolean =
        storedDecryptFailed && incomingPlain.isBlank()
}
