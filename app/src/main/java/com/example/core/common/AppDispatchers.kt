package com.example.core.common

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers

/**
 * Single seam for coroutine dispatchers (lightweight DI, no framework).
 *
 * Production code reads [io]/[main]/[default] from [current]; tests may swap
 * [current] for a fake (e.g. Unconfined) and must restore it afterwards.
 * Constructors that need dispatchers accept a [Provider] parameter defaulting
 * to [current] so injection stays explicit where it matters.
 */
interface DispatcherProvider {
    val io: CoroutineDispatcher
    val main: CoroutineDispatcher
    val default: CoroutineDispatcher
}

object AppDispatchers {
    private object Real : DispatcherProvider {
        override val io: CoroutineDispatcher get() = Dispatchers.IO
        override val main: CoroutineDispatcher get() = Dispatchers.Main
        override val default: CoroutineDispatcher get() = Dispatchers.Default
    }

    @Volatile
    var current: DispatcherProvider = Real

    val io: CoroutineDispatcher get() = current.io
    val main: CoroutineDispatcher get() = current.main
    val default: CoroutineDispatcher get() = current.default

    /** Restores the real dispatchers (test teardown). */
    fun reset() {
        current = Real
    }
}

/**
 * runCatching for suspending work: CancellationException is rethrown,
 * never converted into a failure value. Plain runCatching around a
 * DAO call turns "the operator cancelled/disconnected" into "not
 * found / write failed", delivering errors for operations the user
 * themselves cancelled and swallowing bookkeeping writes.
 */
suspend inline fun <T> runCatchingCancellable(
    block: suspend () -> T,
): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Throwable) {
    Result.failure(e)
}
