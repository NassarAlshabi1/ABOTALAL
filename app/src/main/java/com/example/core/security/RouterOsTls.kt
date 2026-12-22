package com.example.core.security

import android.content.Context
import android.util.Base64
import java.net.Socket
import java.security.KeyStore
import java.security.MessageDigest
import java.security.cert.CertificateException
import java.security.cert.CertificateExpiredException
import java.security.cert.CertificateNotYetValidException
import java.security.cert.X509Certificate
import java.util.Date
import javax.net.ssl.SSLEngine
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509ExtendedTrustManager

/**
 * TLS for RouterOS API-SSL (port 8729) with explicit trust-on-first-use.
 *
 * RouterOS usually presents a self-signed certificate, so the platform trust
 * store rejects it. Nothing is trusted silently:
 *
 *  * A certificate chaining to a system CA is accepted only when its SAN
 *    matches the connected host (hostname verification), and only when no
 *    different pin is stored for that `host:port` — a CA chain never bypasses
 *    an existing pin.
 *  * First use of a non-CA certificate, a changed certificate, and a legacy
 *    pin stored silently by pre-P1 builds all require explicit user
 *    confirmation of the SHA-256 fingerprint (see [TlsPinConfirmer] /
 *    [TlsTrustConfirmationRequired]). Rejection fails the handshake.
 *  * Confirmed pins are stored per `host:port` with a `v2:` marker so legacy
 *    silent pins can be told apart and re-confirmed once.
 *  * Leaf validity (expiry / not-yet-valid) is checked on every path,
 *    including the pinned path; an expired certificate is always rejected.
 *
 * UI wiring: pass a [TlsPinConfirmer] to [socketFactory] that blocks the
 * handshake (IO) thread until the user answers a dialog showing
 * [TlsTrustRequest.fingerprintDisplay], or catch
 * [TlsTrustConfirmationRequired], show the same dialog, and on approval call
 * [trustPin] then retry the connection once. Without either, first use /
 * change fails closed with the fingerprint in the error message.
 */
object RouterOsTls {

    private const val PREFS = "router_tls_pins"
    private const val CONFIRMED_PREFIX = "v2:"

    /** What the user is being asked to trust. Safe to display in full. */
    data class TlsTrustRequest(
        val host: String,
        val port: Int,
        val reason: RouterOsTlsPolicy.ConfirmationReason,
        /** Stored-format fingerprint (`sha256/<base64>`) of the presented leaf. */
        val fingerprint: String,
        /** Colon-separated hex SHA-256 for visual comparison with WinBox/router. */
        val fingerprintDisplay: String,
        /** Previously stored fingerprint, when the certificate changed. */
        val previousFingerprint: String?,
        val subject: String,
        val issuer: String,
        val notBefore: Date,
        val notAfter: Date,
        val sanDnsNames: List<String>,
        val sanIpAddresses: List<String>,
        /** Whether SAN/CN matches [host]; false is common for RouterOS defaults. */
        val hostnameMatches: Boolean,
        val caChainValid: Boolean,
    )

    /**
     * Called on the handshake thread; must block until the user decides.
     * Return true only on explicit approval of [TlsTrustRequest.fingerprint].
     */
    fun interface TlsPinConfirmer {
        fun confirm(request: TlsTrustRequest): Boolean
    }

    /** Thrown when confirmation is required but no confirmer was supplied. */
    class TlsTrustConfirmationRequired(val request: TlsTrustRequest) : CertificateException(
        buildString {
            append(
                when (request.reason) {
                    RouterOsTlsPolicy.ConfirmationReason.FIRST_USE ->
                        "شهادة SSL للراوتر ${request.host}:${request.port} تُرى لأول مرة وتحتاج تأكيدك الصريح قبل الوثوق بها."
                    RouterOsTlsPolicy.ConfirmationReason.CHANGED ->
                        "تغيّرت شهادة SSL للراوتر ${request.host}:${request.port} عن الشهادة المؤكدة سابقًا؛ رُفض الاتصال حتى تؤكد البصمة الجديدة صراحة."
                    RouterOsTlsPolicy.ConfirmationReason.LEGACY_UNCONFIRMED ->
                        "شهادة SSL للراوتر ${request.host}:${request.port} حُفظت تلقائيًا في إصدار سابق دون تأكيد؛ أكّد بصمتها مرة واحدة للمتابعة."
                }
            )
            append("\nبصمة SHA-256: ").append(request.fingerprintDisplay)
            if (!request.hostnameMatches) {
                append("\nتنبيه: اسم الشهادة لا يطابق عنوان الاتصال (شائع في شهادات RouterOS الافتراضية)؛ قارن البصمة مع الراوتر نفسه قبل التأكيد.")
            }
        }
    )

    class TlsTrustRejected(val request: TlsTrustRequest) : CertificateException(
        "رفضتَ الوثوق بشهادة SSL للراوتر ${request.host}:${request.port}؛ أُلغي الاتصال."
    )

    fun socketFactory(
        context: Context,
        host: String,
        port: Int,
        confirmer: TlsPinConfirmer? = null,
    ): SSLSocketFactory {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val manager = PinningTrustManager(host.trim(), port, prefs, confirmer)
        return SSLContext.getInstance("TLS").apply {
            init(null, arrayOf<TrustManager>(manager), null)
        }.socketFactory
    }

    /** Stored pin in `sha256/<base64>` form (without the v2 marker), if any. */
    fun storedPin(context: Context, host: String, port: Int): String? =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(pinKey(host, port), null)
            ?.removePrefix(CONFIRMED_PREFIX)

    /**
     * Records [fingerprint] (`sha256/<base64>` from a [TlsTrustRequest]) as the
     * user-confirmed pin for `host:port`. Call only after explicit approval.
     */
    fun trustPin(context: Context, host: String, port: Int, fingerprint: String) {
        require(fingerprint.startsWith("sha256/")) { "بصمة شهادة غير صالحة" }
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(pinKey(host, port), CONFIRMED_PREFIX + fingerprint)
            // commit(): a confirmed pin must survive an immediate kill.
            .commit()
    }

    fun clearPin(context: Context, host: String, port: Int) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .remove(pinKey(host, port))
            .apply()
    }

    private fun pinKey(host: String, port: Int): String = "${host.trim().lowercase()}:$port"

    private fun fingerprint(certificate: X509Certificate): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(certificate.encoded)
        return "sha256/" + Base64.encodeToString(digest, Base64.NO_WRAP)
    }

    private fun fingerprintDisplay(certificate: X509Certificate): String =
        MessageDigest.getInstance("SHA-256").digest(certificate.encoded)
            .joinToString(":") { "%02X".format(it) }

    private class PinningTrustManager(
        private val host: String,
        private val port: Int,
        private val prefs: android.content.SharedPreferences,
        private val confirmer: TlsPinConfirmer?,
    ) : X509ExtendedTrustManager() {

        private val systemTrust: X509ExtendedTrustManager? = runCatching {
            TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm()).apply {
                init(null as KeyStore?)
            }.trustManagers.filterIsInstance<X509ExtendedTrustManager>().firstOrNull()
        }.getOrNull()

        override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) =
            checkServer(chain, authType)

        override fun checkServerTrusted(
            chain: Array<out X509Certificate>?,
            authType: String?,
            socket: Socket?,
        ) = checkServer(chain, authType)

        override fun checkServerTrusted(
            chain: Array<out X509Certificate>?,
            authType: String?,
            engine: SSLEngine?,
        ) = checkServer(chain, authType)

        private fun checkServer(chain: Array<out X509Certificate>?, authType: String?) {
            val certificates = chain?.takeIf { it.isNotEmpty() }
                ?: throw CertificateException("الخادم لم يرسل شهادة SSL.")
            val leaf = certificates[0]

            val validity = try {
                leaf.checkValidity()
                RouterOsTlsPolicy.Validity.VALID
            } catch (e: CertificateExpiredException) {
                RouterOsTlsPolicy.Validity.EXPIRED
            } catch (e: CertificateNotYetValidException) {
                RouterOsTlsPolicy.Validity.NOT_YET_VALID
            }

            val sanDns = mutableListOf<String>()
            val sanIps = mutableListOf<String>()
            runCatching { leaf.subjectAlternativeNames }.getOrNull()?.forEach { entry ->
                val type = entry.getOrNull(0) as? Int
                val value = entry.getOrNull(1) as? String
                if (value != null) {
                    when (type) {
                        2 -> sanDns += value // dNSName
                        7 -> sanIps += value // iPAddress
                    }
                }
            }
            val commonName = Regex("""CN=([^,]+)""")
                .find(leaf.subjectX500Principal.name)?.groupValues?.get(1)?.trim()
            // The factory is created for one host:port; verify against that
            // configured host, not merely the socket's resolved address.
            val hostnameMatches = RouterOsTlsPolicy.hostnameMatches(host, sanDns, sanIps, commonName)
            val caHostnameMatches = RouterOsTlsPolicy.hostnameMatches(host, sanDns, sanIps, commonName = null)

            val system = systemTrust
            val caChainValid = system != null &&
                runCatching { system.checkServerTrusted(certificates, authType) }.isSuccess

            val actual = fingerprint(leaf)
            val stored = prefs.getString(pinKey(host, port), null)
            val storedFingerprint = stored?.removePrefix(CONFIRMED_PREFIX)
            val pinState = when {
                stored == null -> RouterOsTlsPolicy.PinState.NONE
                !storedFingerprint.equals(actual, ignoreCase = true) ->
                    RouterOsTlsPolicy.PinState.MISMATCH
                stored.startsWith(CONFIRMED_PREFIX) -> RouterOsTlsPolicy.PinState.CONFIRMED_MATCH
                else -> RouterOsTlsPolicy.PinState.LEGACY_MATCH
            }

            // CA acceptance requires SAN hostname verification; the pinned
            // path surfaces a name mismatch in the confirmation request.
            val decision = RouterOsTlsPolicy.decide(
                pinState = pinState,
                caChainValid = caChainValid,
                hostnameMatches = if (caChainValid) caHostnameMatches else hostnameMatches,
                validity = validity,
            )
            when (decision) {
                RouterOsTlsPolicy.Decision.AcceptCaVerified,
                RouterOsTlsPolicy.Decision.AcceptPinned -> return
                is RouterOsTlsPolicy.Decision.Reject ->
                    throw CertificateException(decision.reason)
                is RouterOsTlsPolicy.Decision.RequireConfirmation -> {
                    val request = TlsTrustRequest(
                        host = host,
                        port = port,
                        reason = decision.reason,
                        fingerprint = actual,
                        fingerprintDisplay = fingerprintDisplay(leaf),
                        previousFingerprint = storedFingerprint?.takeIf {
                            decision.reason == RouterOsTlsPolicy.ConfirmationReason.CHANGED
                        },
                        subject = leaf.subjectX500Principal.name,
                        issuer = leaf.issuerX500Principal.name,
                        notBefore = leaf.notBefore,
                        notAfter = leaf.notAfter,
                        sanDnsNames = sanDns,
                        sanIpAddresses = sanIps,
                        hostnameMatches = hostnameMatches,
                        caChainValid = caChainValid,
                    )
                    val confirmer = confirmer ?: throw TlsTrustConfirmationRequired(request)
                    if (!confirmer.confirm(request)) throw TlsTrustRejected(request)
                    prefs.edit()
                        .putString(pinKey(host, port), CONFIRMED_PREFIX + actual)
                        .commit()
                }
            }
        }

        override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {
            throw CertificateException("لا يستخدم هذا التطبيق شهادات عميل.")
        }

        override fun checkClientTrusted(
            chain: Array<out X509Certificate>?,
            authType: String?,
            socket: Socket?,
        ) = checkClientTrusted(chain, authType)

        override fun checkClientTrusted(
            chain: Array<out X509Certificate>?,
            authType: String?,
            engine: SSLEngine?,
        ) = checkClientTrusted(chain, authType)

        override fun getAcceptedIssuers(): Array<X509Certificate> =
            systemTrust?.acceptedIssuers ?: emptyArray()
    }
}
