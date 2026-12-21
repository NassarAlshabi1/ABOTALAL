package com.example.domain.cards

/**
 * Pure policy for pending-card outbox retries (unit-tested).
 *
 * The other side is a weak RouterOS v6 box, not an HTTP server: auto-resume
 * attempts are few (one per app session, bounded across sessions) and never
 * hammer it. The operationId
 * (UUID) is the local idempotency key; on the router, idempotency is proven
 * by re-reading existing users before any create (resume path), because
 * RouterOS has no Idempotency-Key concept.
 */
object CardOutboxPolicy {
    const val MAX_ATTEMPTS = 5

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
