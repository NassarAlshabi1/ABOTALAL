package com.example

import android.app.Application
import android.content.Context
import android.util.Log
import com.example.util.OperationTelemetry
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NetCraftApp : Application() {
    override fun onCreate() {
        super.onCreate()

        OperationTelemetry.record(
            event = OperationTelemetry.Event.APP_STARTED,
            operation = OperationTelemetry.Operation.APP_STARTUP,
            outcome = OperationTelemetry.Outcome.SUCCESS
        )

        runCatching { installAppCheck(this) }
            .onFailure {
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.APP_CHECK_RESULT,
                    operation = OperationTelemetry.Operation.APP_CHECK_INIT,
                    outcome = OperationTelemetry.Outcome.FAILURE,
                    errorClass = OperationTelemetry.classify(it)
                )
            }

        // Record a telemetry category AND persist the full stack trace to last_crash.txt
        // so users can view/share startup or runtime crashes without adb/logcat.
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            OperationTelemetry.record(
                event = OperationTelemetry.Event.APP_CRASH,
                operation = OperationTelemetry.Operation.APP_STARTUP,
                outcome = OperationTelemetry.Outcome.FAILURE,
                errorClass = OperationTelemetry.classify(throwable)
            )
            saveLastCrashReport(this, thread.name, throwable)
            if (defaultHandler != null) defaultHandler.uncaughtException(thread, throwable)
            else throw throwable
        }
    }

    companion object {
        private const val CRASH_FILE_NAME = "last_crash.txt"

        fun crashFile(context: Context): File {
            val dir = context.getExternalFilesDir(null) ?: context.filesDir
            return File(dir, CRASH_FILE_NAME)
        }

        fun saveLastCrashReport(context: Context, threadName: String, error: Throwable) {
            try {
                val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
                val sb = StringBuilder()
                sb.append("app: NetCraft ").append(BuildConfig.VERSION_NAME)
                    .append(" (").append(BuildConfig.VERSION_CODE).append(")\n")
                sb.append("time: ").append(stamp).append('\n')
                sb.append("thread: ").append(threadName).append('\n')
                sb.append(Log.getStackTraceString(error)).append('\n')
                var cause = error.cause
                var depth = 1
                while (cause != null && depth < 8) {
                    sb.append("---- cause #").append(depth).append(" ----\n")
                    sb.append(Log.getStackTraceString(cause)).append('\n')
                    cause = cause.cause
                    depth++
                }
                crashFile(context).writeText(sb.toString())
            } catch (_: Throwable) {
                // Never interfere with the platform crash path
            }
        }

        fun readLastCrashReport(context: Context): String? = try {
            val f = crashFile(context)
            if (f.exists() && f.length() > 0L) f.readText().take(4000) else null
        } catch (_: Throwable) {
            null
        }

        fun clearLastCrashReport(context: Context) {
            try {
                crashFile(context).delete()
            } catch (_: Throwable) {
            }
        }
    }
}
