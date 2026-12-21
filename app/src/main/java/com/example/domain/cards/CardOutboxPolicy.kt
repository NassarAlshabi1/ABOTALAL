package com.example.domain.cards

/**
 * Pure policy for pending-card outbox retries (unit-tested).
 *
 * The other side is a weak RouterOS v6 box, not an HTTP server: retries are
 * few, spaced minutes apart, and never hammer the router. The operationId
 * (UUID) is the local idempotency key; on the router, idempotency is proven
 * by re-reading existing users before any create (resume path), because
 * RouterOS has no Idempotency-Key concept.
 */
object CardOutboxPolicy {
    const val MAX_ATTEMPTS = 5

    /** Exponential backoff: 5, 10, 20, 40, 80 minutes (attempt is 1-based). */
    fun backoffMinutes(attempt: Int): Long {
        val a = attempt.coerceIn(1, MAX_ATTEMPTS)
        return 5L shl (a - 1)
    }

    fun shouldRetry(attemptsSoFar: Int): Boolean = attemptsSoFar < MAX_ATTEMPTS

    /** Unique-work name per operation; KEEP policy dedupes enqueue calls. */
    fun uniqueWorkName(operationId: String): String = "card-outbox-$operationId"

    /** Auto-resume only on the exact same router identity. */
    fun canResumeOn(operationRouterKey: String, currentRouterKey: String?): Boolean =
        currentRouterKey != null && operationRouterKey == currentRouterKey
}

enum class CardOutboxState {
    /** Journal written, batch not confirmed complete on the router. */
    PENDING,
    /** Background worker woke but has no user session to authenticate with. */
    WAITING_SESSION,
    /** Completed on the router (journal COMPLETED). */
    DONE,
    /** Retries exhausted or final partial failure; needs the user. */
    FAILED_NEEDS_USER,
    /** User disconnected/cancelled; journal stays for manual resume. */
    CANCELLED
}
