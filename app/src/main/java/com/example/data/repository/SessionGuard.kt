package com.example.data.repository
import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import com.example.data.local.ActivityLog
import com.example.data.local.ActivityLogDao
import com.example.data.local.RouterConnection
import com.example.data.local.*
import com.example.data.model.*
import com.example.core.security.CardSecretCryptoException
import com.example.core.telemetry.OperationTelemetry
import com.example.core.security.RouterOsTls
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.launch
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import com.example.core.routeros.MikroTikNativeApi
import com.example.core.routeros.RouterOsSupport
import com.example.core.routeros.RouterOsVoucherSession
import com.example.data.ai.AiDoctorDiagnostics
import com.example.data.ai.AiFix
import com.example.data.ai.AiFixGuard
import com.example.data.ai.RouterDiagnosticRedactor
import com.example.domain.cards.ExistingVoucherUser
import com.example.domain.cards.ParallelBatchConfig
import com.example.domain.cards.ParallelBatchPhase
import com.example.domain.cards.ParallelBatchProgress
import com.example.domain.cards.ParallelCard
import com.example.domain.cards.ParallelCardStatus
import com.example.domain.cards.ParallelVoucherEngine

/**
 * Single-flight connect guard + session generation.
 *
 * One connect attempt may be in flight at a time; publishing it makes its
 * generation the active session. Cancelling or disconnecting invalidates the
 * generation, so a late login result, callback, ticker tick or logout that
 * captured an older generation can be recognised and dropped instead of
 * acting on (or closing) a newer session. Pure logic, unit-tested directly.
 */
internal class SessionGuard {
    private val lock = Any()
    private var nextGeneration = 0L
    private var connectingGeneration: Long? = null
    private var activeGeneration: Long? = null

    /** Starts a connect attempt, or returns null if one is already running. */
    fun tryBeginConnect(): Long? = synchronized(lock) {
        if (connectingGeneration != null) {
            null
        } else {
            val generation = ++nextGeneration
            connectingGeneration = generation
            generation
        }
    }

    fun isConnecting(generation: Long): Boolean = synchronized(lock) {
        connectingGeneration == generation
    }

    fun hasConnectInFlight(): Boolean = synchronized(lock) { connectingGeneration != null }

    /** Publishes a finished login as the active session. False if the attempt
     *  was cancelled/superseded meanwhile — the caller must close its socket
     *  and must not publish any state. */
    fun publish(generation: Long): Boolean = synchronized(lock) {
        if (connectingGeneration != generation) {
            false
        } else {
            connectingGeneration = null
            activeGeneration = generation
            true
        }
    }

    /** Clears a failed attempt. False if it was already cancelled, in which
     *  case its error must not be delivered to the UI. */
    fun finishConnect(generation: Long): Boolean = synchronized(lock) {
        if (connectingGeneration != generation) {
            false
        } else {
            connectingGeneration = null
            true
        }
    }

    /** Invalidates the in-flight attempt (if any) and returns its generation. */
    fun cancelConnect(): Long? = synchronized(lock) {
        val generation = connectingGeneration
        if (generation != null) {
            connectingGeneration = null
            nextGeneration++
        }
        generation
    }

    fun activeGeneration(): Long? = synchronized(lock) { activeGeneration }

    fun isActive(generation: Long?): Boolean = generation != null && synchronized(lock) {
        activeGeneration == generation
    }

    /** True while [generation] is still the newest thing that happened: no
     *  newer attempt, cancel or disconnect has superseded it. Used to decide
     *  whether a queued failure callback may still be shown. */
    fun isLatestGeneration(generation: Long): Boolean = synchronized(lock) {
        generation == nextGeneration
    }

    /**
     * Invalidates the active session and any in-flight attempt. When
     * [expectedGeneration] is given, only invalidates if it still matches —
     * a logout captured for an older session must never close a newer one.
     * Returns the invalidated generation, or null if nothing matched.
     */
    fun invalidate(expectedGeneration: Long? = null): Long? = synchronized(lock) {
        if (expectedGeneration != null &&
            expectedGeneration != activeGeneration &&
            expectedGeneration != connectingGeneration
        ) {
            return null
        }
        val invalidated = activeGeneration ?: connectingGeneration
        activeGeneration = null
        connectingGeneration = null
        nextGeneration++
        invalidated
    }
}

/** Pure input validation for hotspot IP bindings (unit-tested). */
internal object RouterInputValidation {
    private val macRegex = Regex("^([0-9A-Fa-f]{2}[:-]){5}[0-9A-Fa-f]{2}$")

    fun isValidMacAddress(value: String): Boolean = macRegex.matches(value.trim())

    fun normalizeMacAddress(value: String): String =
        value.trim().uppercase(Locale.ROOT).replace('-', ':')

    fun isValidIpv4Address(value: String): Boolean {
        val parts = value.trim().split('.')
        if (parts.size != 4) return false
        return parts.all { part ->
            part.isNotEmpty() && part.length <= 3 && part.all { it.isDigit() } &&
                (part.toIntOrNull() ?: -1) in 0..255
        }
    }
}
