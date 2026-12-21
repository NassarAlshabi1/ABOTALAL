package com.example.core.routeros

import com.example.data.local.CardBatchMode
import com.example.data.local.RouterConnection
import java.io.IOException
import java.util.concurrent.atomic.AtomicBoolean
import javax.net.ssl.SSLSocketFactory
import com.example.domain.cards.ExistingVoucherUser
import com.example.domain.cards.ParallelCard
import com.example.domain.cards.ParallelVoucherSession
import com.example.domain.cards.VoucherTransientException
import com.example.domain.cards.VoucherTrapException

/**
 * One pool session for parallel voucher creation: a dedicated
 * [MikroTikNativeApi] connection to the *same* router, with the *same*
 * transport the main session already uses.
 *
 * Transport rules inherited from the main session (P0/P1), never weakened:
 *  * Host/port/SSL come from the published [RouterConnection] exactly as
 *    entered — a plain session stays plain (the user already confirmed the
 *    plain warning at login; the batch never downgrades an SSL session and
 *    never silently upgrades one either).
 *  * For API-SSL the caller supplies a socket factory whose trust confirmer
 *    always refuses: the fingerprint was confirmed once for the main
 *    session and the pin is stored, so pool handshakes accept the pinned
 *    certificate silently, while a changed/unknown certificate fails the
 *    pool login closed instead of prompting once per session. The user
 *    reconnects the main session to re-confirm a changed certificate.
 *  * Login success requires the router's explicit `!done`
 *    ([MikroTikNativeApi.isConnected] means transport + authenticated);
 *    EOF is an error, never a success.
 *
 * Error mapping for the engine: router `!trap` refusals become
 * [VoucherTrapException] (final), everything transport-shaped becomes
 * [VoucherTransientException] with unknown execution (reconcile before
 * retry). The session also refuses to auto-reconnect: if the socket died,
 * commands fail transiently and the engine replaces the whole session with
 * a fresh login after reconciliation, instead of
 * [MikroTikNativeApi.ensureConnected] silently resurrecting this instance
 * mid-batch.
 *
 * RouterOS v6 only: User Manager lives under `/tool/user-manager`, hotspot
 * users under `/ip/hotspot/user`. No combined add+profile command is used —
 * v6 User Manager creation is `user/add` then
 * `user/create-and-activate-profile`, exactly as the serial path did.
 */
internal class RouterOsVoucherSession(
    private val connection: RouterConnection,
    private val mode: CardBatchMode,
    private val customer: String,
    private val sslSocketFactory: SSLSocketFactory?
) : ParallelVoucherSession {

    private val api = MikroTikNativeApi(
        host = connection.host,
        port = connection.port,
        connectTimeoutMs = 12000,
        commandTimeoutMs = 25000,
        useSsl = connection.useSsl,
        sslSocketFactory = if (connection.useSsl) sslSocketFactory else null
    )
    private val aborted = AtomicBoolean(false)
    private val closed = AtomicBoolean(false)

    override fun open() {
        val (ok, message) = api.login(connection.username, connection.password)
        if (!ok || !api.isConnected()) {
            runCatching { api.close() }
            // A refused login is not retryable per card; the engine treats
            // it as a degraded/failed pool and reports it once.
            throw VoucherTransientException(
                message.ifBlank { "فشل تسجيل دخول جلسة إنشاء الكروت" },
                unknownExecution = false
            )
        }
    }

    override fun add(card: ParallelCard): String? {
        val result = when (mode) {
            CardBatchMode.USER_MANAGER -> executeStrictMapped(
                "/tool/user-manager/user/add",
                linkedMapOf(
                    "customer" to customer,
                    "username" to card.username,
                    "password" to card.password
                )
            )
            CardBatchMode.HOTSPOT -> executeStrictMapped(
                "/ip/hotspot/user/add",
                linkedMapOf(
                    "name" to card.username,
                    "password" to card.password,
                    "profile" to card.profile,
                    "comment" to "توليد تلقائي بالجملة"
                )
            )
        }
        // RouterOS `add` replies usually carry =ret=<.id>; when present it
        // saves the bulk .id read between phases. Absence is fine — the
        // engine falls back to one bulk print, then to numbers=<username>.
        return result.firstOrNull()?.let { it["ret"] ?: it[".id"] }
            ?.takeIf { it.isNotBlank() }
    }

    override fun assignProfile(card: ParallelCard, routerId: String?) {
        if (mode == CardBatchMode.HOTSPOT) return // profile rides on add
        executeStrictMapped(
            "/tool/user-manager/user/create-and-activate-profile",
            mapOf(
                "customer" to customer,
                "numbers" to (routerId ?: card.username),
                "profile" to card.profile
            )
        )
    }

    override fun findUser(username: String): ExistingVoucherUser? {
        // Reconciliation is rare (only after a transient failure), so one
        // full print filtered locally is acceptable and avoids relying on
        // unverified v6 query syntax for a safety-critical check.
        val rows = executeStrictMapped(userPrintCommand(), emptyMap())
        return rows.firstNotNullOfOrNull { row ->
            val name = row["name"] ?: row["username"]
            if (name == username) row.toExistingVoucherUser() else null
        }
    }

    override fun fetchUserIds(): Map<String, String> {
        val rows = executeStrictMapped(userPrintCommand(), emptyMap())
        return rows.mapNotNull { row ->
            val name = row["name"] ?: row["username"]
            val id = row[".id"]
            if (name != null && id != null) name to id else null
        }.toMap()
    }

    override fun abort() {
        if (aborted.compareAndSet(false, true)) {
            runCatching { api.abort() }
        }
    }

    override fun close() {
        if (closed.compareAndSet(false, true)) {
            // close() wipes the saved credentials on the API instance.
            runCatching { api.close() }
        }
    }

    private fun userPrintCommand(): String = when (mode) {
        CardBatchMode.USER_MANAGER -> "/tool/user-manager/user/print"
        CardBatchMode.HOTSPOT -> "/ip/hotspot/user/print"
    }

    private fun Map<String, String>.toExistingVoucherUser(): ExistingVoucherUser =
        ExistingVoucherUser(
            routerId = this[".id"],
            profile = when (mode) {
                // v6 UM: actual-profile is the usable profile; it is
                // cleared when the card is exhausted.
                CardBatchMode.USER_MANAGER ->
                    this["actual-profile"]?.takeIf { it.isNotBlank() } ?: this["profile"]
                CardBatchMode.HOTSPOT -> this["profile"]
            },
            // Only trust a password the router actually reported; absence
            // must not be read as "empty password" during reconciliation.
            password = this["password"]
        )

    private fun executeStrictMapped(
        command: String,
        params: Map<String, String>
    ): List<Map<String, String>> {
        if (aborted.get() || !api.isConnected()) {
            throw VoucherTransientException(
                "جلسة إنشاء الكروت غير متصلة أو أُلغيت",
                unknownExecution = false
            )
        }
        return try {
            api.executeStrict(command, params)
        } catch (e: IOException) {
            // executeStrict is synchronised per session and this session is
            // owned by one worker, so lastErrorWasTrap() describes exactly
            // this command's reply.
            if (api.lastErrorWasTrap()) {
                throw VoucherTrapException(e.message ?: "رفض الراوتر الأمر $command")
            }
            throw VoucherTransientException(
                e.message ?: "انقطع الاتصال أثناء تنفيذ $command",
                unknownExecution = true
            )
        }
    }
}

/** Prefetch row → engine existing-user, shared by the repository prefetch. */
internal fun Map<String, String>.toExistingVoucherUser(mode: CardBatchMode): ExistingVoucherUser =
    ExistingVoucherUser(
        routerId = this[".id"],
        profile = when (mode) {
            CardBatchMode.USER_MANAGER ->
                this["actual-profile"]?.takeIf { it.isNotBlank() } ?: this["profile"]
            CardBatchMode.HOTSPOT -> this["profile"]
        },
        password = this["password"]
    )
