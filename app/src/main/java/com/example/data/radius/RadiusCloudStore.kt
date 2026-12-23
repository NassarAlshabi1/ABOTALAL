package com.example.data.radius

import android.content.Context
import androidx.core.content.edit
import com.example.core.security.CryptoManager

/**
 * Persisted RADIUS-cloud settings. The admin token is stored only encrypted
 * with the same Keystore codec as router passwords / bot tokens, and is
 * never logged or printed. A corrupt stored token surfaces explicitly
 * instead of being silently treated as absent.
 */
class RadiusCloudStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var baseUrl: String
        get() = prefs.getString(KEY_URL, "") ?: ""
        set(value) = prefs.edit { putString(KEY_URL, value.trim()) }

    var operatorId: Long
        get() = prefs.getLong(KEY_OPERATOR, 0L)
        set(value) = prefs.edit { putLong(KEY_OPERATOR, value) }

    var planId: Long
        get() = prefs.getLong(KEY_PLAN, 0L)
        set(value) = prefs.edit { putLong(KEY_PLAN, value) }

    val hasToken: Boolean get() = !prefs.getString(KEY_TOKEN, null).isNullOrEmpty()

    /** @return false when secure encryption is unavailable; nothing is saved then. */
    fun saveToken(plain: String): Boolean {
        if (plain.isBlank()) {
            prefs.edit { remove(KEY_TOKEN) }
            return true
        }
        val encrypted = CryptoManager.encrypt(plain) ?: return false
        prefs.edit { putString(KEY_TOKEN, encrypted) }
        return true
    }

    /** Decrypted token, "" when none saved. Throws on a corrupt stored value. */
    fun token(): String {
        val stored = prefs.getString(KEY_TOKEN, null) ?: return ""
        return CryptoManager.decryptStrict(stored).getOrElse {
            throw RadiusCloudException("التوكن المحفوظ تالف ولا يمكن فكّه، أعد إدخاله")
        }
    }

    fun clear() = prefs.edit { clear() }

    private companion object {
        const val PREFS = "radius_cloud_prefs"
        const val KEY_URL = "worker_url"
        const val KEY_TOKEN = "admin_token_enc"
        const val KEY_OPERATOR = "operator_id"
        const val KEY_PLAN = "plan_id"
    }
}
