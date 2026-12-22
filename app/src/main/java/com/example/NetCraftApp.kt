package com.example

import android.app.Application
import com.example.core.telemetry.CrashReport
import com.example.core.telemetry.CrashReportStore
import com.example.core.telemetry.OperationTelemetry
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

        // Record a fixed error category and a sanitized last-crash report in
        // internal storage (shown to the user next launch, shared only by
        // their tap), then preserve Android's normal crash path.
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            OperationTelemetry.record(
                event = OperationTelemetry.Event.APP_CRASH,
                operation = OperationTelemetry.Operation.APP_STARTUP,
                outcome = OperationTelemetry.Outcome.FAILURE,
                errorClass = OperationTelemetry.classify(throwable)
            )
            runCatching {
                CrashReportStore(filesDir).save(
                    CrashReport.build(
                        appVersion = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                        timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()),
                        threadName = thread.name,
                        error = throwable
                    )
                )
            }
            if (defaultHandler != null) defaultHandler.uncaughtException(thread, throwable)
            else throw throwable
        }
    }
}
