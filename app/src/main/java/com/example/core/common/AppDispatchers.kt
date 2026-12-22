package com.example.core.common

import kotlinx.coroutines.CoroutineDispatcher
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
