package com.example.l2tp

import android.util.Log
import com.arcansecurity.vpn.l2tpipsec.core.util.LogLevel
import com.arcansecurity.vpn.l2tpipsec.core.util.VpnLogger
import com.example.BuildConfig

/**
 * Forwards the protocol stack's diagnostics to logcat. [log] itself
 * enforces [isEnabled]: DEBUG is dropped in release builds, INFO and
 * above are kept. Callers do not need to pre-check.
 */
object L2tpLogger : VpnLogger {

    private const val TAG_PREFIX = "L2TP."
    private const val MAX_TAG = 23

    override fun log(level: LogLevel, tag: String, message: String, error: Throwable?) {
        if (!isEnabled(level)) return
        val logTag = (TAG_PREFIX + tag).take(MAX_TAG)
        when (level) {
            LogLevel.DEBUG -> Log.d(logTag, message, error)
            LogLevel.INFO -> Log.i(logTag, message, error)
            LogLevel.WARN -> Log.w(logTag, message, error)
            LogLevel.ERROR -> Log.e(logTag, message, error)
        }
    }

    override fun isEnabled(level: LogLevel): Boolean = BuildConfig.DEBUG || level >= LogLevel.INFO
}
