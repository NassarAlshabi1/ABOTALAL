package com.example.data.outbox

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.data.local.AppDatabase
import com.example.domain.cards.CardOutboxPolicy
import com.example.domain.cards.CardOutboxState

/**
 * Background wake-up for a pending card batch.
 *
 * Honest limit: this worker NEVER authenticates to the router. The outbox
 * stores no router password, and silently logging in with a saved password
 * in the background would bypass the plaintext/TLS-trust warnings the user
 * confirmed interactively. So the worker only verifies the operation is
 * still pending and marks it WAITING_SESSION (visible in the UI); the actual
 * resume runs when the user next connects to the same router, through the
 * existing verify-before-create resume path. That is the safe adaptation of
 * the HTTP outbox pattern to a RouterOS v6 peer.
 */
class CardOutboxWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val operationId = inputData.getString(KEY_OPERATION_ID)
            ?: return Result.failure()
        val dao = AppDatabase.getDatabase(applicationContext).cardOutboxDao()
        val op = try {
            dao.byOperationId(operationId)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            // Transient DB failure is not "already reconciled": retry
            // instead of silently dropping the wake-up.
            return Result.retry()
        } ?: return Result.success() // already reconciled/deleted
        when (op.state) {
            CardOutboxState.DONE.name,
            CardOutboxState.CANCELLED.name,
            CardOutboxState.FAILED_NEEDS_USER.name -> return Result.success()
        }
        if (!CardOutboxPolicy.shouldRetry(op.attempts)) {
            dao.updateStateIfIn(
                operationId,
                listOf(
                    CardOutboxState.PENDING.name,
                    CardOutboxState.WAITING_SESSION.name,
                ),
                CardOutboxState.FAILED_NEEDS_USER.name, op.attempts,
                "استُنفدت محاولات الاستئناف التلقائي؛ افتح التطبيق واتصل بالراوتر " +
                    "لاستئناف الدفعة يدوياً دون تكرار",
                System.currentTimeMillis()
            )
            return Result.success()
        }
        dao.updateStateIfIn(
            operationId,
            listOf(
                CardOutboxState.PENDING.name,
                CardOutboxState.WAITING_SESSION.name,
            ),
            CardOutboxState.WAITING_SESSION.name, op.attempts,
            "بانتظار اتصالك بالراوتر نفسه لإكمال الدفعة دون تكرار",
            System.currentTimeMillis()
        )
        return Result.success()
    }

    companion object {
        const val KEY_OPERATION_ID = "operationId"
    }
}

object CardOutboxScheduler {
    /**
     * enqueueUniqueWork with KEEP: repeated enqueue calls for the same
     * operation (batch finish, app relaunch, reconnect) collapse into one
     * pending worker instead of stacking retries against a weak router.
     */
    // No timed backoff here on purpose: the worker cannot authenticate, so
    // waking it again minutes later would retry nothing. Spacing is real
    // where it matters — at most one auto-resume attempt per app session,
    // bounded by CardOutboxPolicy.MAX_ATTEMPTS across sessions.
    fun enqueue(context: Context, operationId: String) {
        val request = OneTimeWorkRequestBuilder<CardOutboxWorker>()
            .setInputData(workDataOf(CardOutboxWorker.KEY_OPERATION_ID to operationId))
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()
        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            CardOutboxPolicy.uniqueWorkName(operationId),
            ExistingWorkPolicy.KEEP,
            request
        )
    }

    /** User disconnect/cancel: stop background wake-ups for this operation. */
    fun cancel(context: Context, operationId: String) {
        WorkManager.getInstance(context.applicationContext)
            .cancelUniqueWork(CardOutboxPolicy.uniqueWorkName(operationId))
    }
}
