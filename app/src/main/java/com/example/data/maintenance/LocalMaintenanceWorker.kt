package com.example.data.maintenance

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.local.AppDatabase
import com.example.data.repository.MikroTikRepository
import com.example.domain.operations.LocalMaintenanceSchedule
import java.util.concurrent.TimeUnit

/**
 * Scheduled LOCAL maintenance only: bounded logs, finished journals past
 * retention and temporary export/preview cache.
 *
 * It never authenticates to a router and never deletes an incomplete
 * journal/outbox operation. Router maintenance (expired cards, backups,
 * restore) stays an explicit, confirmed action in the UI because a
 * background login would bypass the interactive plaintext/TLS warnings.
 */
class LocalMaintenanceWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences(
            LocalMaintenanceScheduler.PREFS, Context.MODE_PRIVATE,
        )
        if (!prefs.getBoolean(LocalMaintenanceScheduler.KEY_ENABLED, false)) {
            return Result.success()
        }
        val intervalDays = LocalMaintenanceSchedule.normalizedIntervalDays(
            prefs.getInt(
                LocalMaintenanceScheduler.KEY_INTERVAL_DAYS,
                LocalMaintenanceSchedule.DEFAULT_INTERVAL_DAYS,
            ),
        )
        val lastRun = prefs.getLong(LocalMaintenanceScheduler.KEY_LAST_RUN, 0L)
        if (!LocalMaintenanceSchedule.isDue(
                enabled = true,
                lastRunAtEpochMs = lastRun,
                intervalDays = intervalDays,
                nowEpochMs = System.currentTimeMillis(),
            )
        ) {
            return Result.success()
        }
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = MikroTikRepository(
            applicationContext,
            database.activityLogDao(),
            database.cacheDao(),
            database.batchJournalDao(),
            database.generatedBatchDao(),
            database.cardOutboxDao(),
            database.credentialChangeJournalDao(),
        )
        return try {
            repository.runLocalMaintenance()
            Result.success()
        } catch (e: kotlinx.coroutines.CancellationException) {
            // WorkManager cancelled us: propagate, never retry-as-failure.
            throw e
        } catch (_: Exception) {
            // Local cleanup is idempotent; a later periodic run retries it.
            Result.retry()
        } finally {
            // Repository construction registers a lifecycle callback
            // and launches a scope; without shutdown every periodic
            // run leaked one for the process lifetime.
            repository.shutdown()
        }
    }
}

object LocalMaintenanceScheduler {
    const val PREFS = "operations_center"
    const val KEY_ENABLED = "local_maintenance_enabled"
    const val KEY_INTERVAL_DAYS = "local_maintenance_interval_days"
    const val KEY_LAST_RUN = "local_maintenance_last_run"
    private const val UNIQUE_WORK = "netcraft-local-maintenance"

    data class Settings(
        val enabled: Boolean,
        val intervalDays: Int,
        val lastRunAtEpochMs: Long,
    ) {
        val nextDueAtEpochMs: Long
            get() = LocalMaintenanceSchedule.nextDueAt(lastRunAtEpochMs, intervalDays)
    }

    fun settings(context: Context): Settings {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return Settings(
            enabled = prefs.getBoolean(KEY_ENABLED, false),
            intervalDays = LocalMaintenanceSchedule.normalizedIntervalDays(
                prefs.getInt(KEY_INTERVAL_DAYS, LocalMaintenanceSchedule.DEFAULT_INTERVAL_DAYS),
            ),
            lastRunAtEpochMs = prefs.getLong(KEY_LAST_RUN, 0L),
        )
    }

    /**
     * Applies the operator's choice. Periodic work is checked daily and
     * the worker itself enforces the chosen 1..30 day interval, so
     * changing the interval never stacks duplicate workers.
     */
    fun apply(context: Context, enabled: Boolean, intervalDays: Int): Settings {
        val normalized = LocalMaintenanceSchedule.normalizedIntervalDays(intervalDays)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_ENABLED, enabled)
            .putInt(KEY_INTERVAL_DAYS, normalized)
            .apply()
        val workManager = WorkManager.getInstance(context.applicationContext)
        if (!enabled) {
            workManager.cancelUniqueWork(UNIQUE_WORK)
        } else {
            val request = PeriodicWorkRequestBuilder<LocalMaintenanceWorker>(
                1, TimeUnit.DAYS,
            )
                .setConstraints(
                    Constraints.Builder()
                        .setRequiresBatteryNotLow(true)
                        .build(),
                )
                .build()
            workManager.enqueueUniquePeriodicWork(
                UNIQUE_WORK,
                ExistingPeriodicWorkPolicy.UPDATE,
                request,
            )
        }
        return settings(context)
    }
}
