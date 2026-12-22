package com.example

import com.example.domain.distributor.DistributorLedger
import com.example.domain.operations.LocalSyncHeadline
import com.example.domain.operations.LocalSyncOverview
import com.example.domain.operations.OperationQueue
import com.example.domain.operations.OperationRecord
import com.example.domain.operations.SyncOutcome
import com.example.domain.operations.SyncRetryPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Local sync gaps: banner counters/headline, pending queue paging and
 * cancel eligibility, one-shot sync follow-up, and the distributor
 * movement indicator. All derived from local records only — no server
 * state is invented anywhere in these rules.
 */
class SyncQueueOverviewTest {

    private fun record(
        batchId: String,
        outboxState: String? = null,
        journalState: String? = null,
        createdAt: Long = 0L,
        operationId: String? = null,
    ) = OperationRecord(
        batchId = batchId,
        outboxState = outboxState,
        journalState = journalState,
        createdAtEpochMs = createdAt,
        updatedAtEpochMs = createdAt,
        operationId = operationId,
    )

    @Test
    fun `overview counts local pending failed done and cancelled separately`() {
        val overview = LocalSyncOverview.of(
            records = listOf(
                record("a", outboxState = "PENDING"),
                record("b", journalState = "IN_PROGRESS"),
                record("c", outboxState = "FAILED_NEEDS_USER"),
                record("d", outboxState = "DONE"),
                record("e", outboxState = "CANCELLED"),
            ),
            localLedgerEntries = 7,
        )
        assertEquals(7, overview.localEntries)
        // Interrupted journal counts as pending unfinished work.
        assertEquals(2, overview.pending)
        assertEquals(1, overview.failed)
        assertEquals(1, overview.done)
        assertEquals(1, overview.cancelled)
        assertEquals(LocalSyncHeadline.FAILED, overview.headline)
    }

    @Test
    fun `headline priority is failed then pending then done then local only`() {
        assertEquals(
            LocalSyncHeadline.PENDING,
            LocalSyncOverview(pending = 1, done = 3).headline,
        )
        assertEquals(
            LocalSyncHeadline.DONE,
            LocalSyncOverview(localEntries = 2, done = 1).headline,
        )
        assertEquals(
            LocalSyncHeadline.LOCAL_ONLY,
            LocalSyncOverview(localEntries = 2).headline,
        )
        assertEquals(
            LocalSyncHeadline.LOCAL_ONLY,
            LocalSyncOverview().headline,
        )
    }

    @Test
    fun `queue is oldest first and excludes done and cancelled`() {
        val queue = OperationQueue.queued(
            listOf(
                record("newer", outboxState = "PENDING", createdAt = 300),
                record("done", outboxState = "DONE", createdAt = 100),
                record("oldest", outboxState = "WAITING_SESSION", createdAt = 100),
                record("cancelled", outboxState = "CANCELLED", createdAt = 50),
                record("failed", outboxState = "FAILED_NEEDS_USER", createdAt = 200),
                record("cut", journalState = "IN_PROGRESS", createdAt = 150),
            ),
        )
        assertEquals(listOf("oldest", "cut", "failed", "newer"), queue.map { it.batchId })
    }

    @Test
    fun `queue paging clamps and reports positions`() {
        val records = (1..20).map {
            record("b$it", outboxState = "PENDING", createdAt = it.toLong())
        }
        val first = OperationQueue.page(records, 0)
        assertEquals(OperationQueue.PAGE_SIZE, first.rows.size)
        assertEquals(3, first.pageCount)
        assertEquals(1, first.firstPosition)
        assertEquals(OperationQueue.PAGE_SIZE, first.lastPosition)

        val last = OperationQueue.page(records, 99)
        assertEquals(2, last.pageIndex)
        assertEquals(4, last.rows.size)
        assertEquals(17, last.firstPosition)
        assertEquals(20, last.lastPosition)

        val negative = OperationQueue.page(records, -5)
        assertEquals(0, negative.pageIndex)

        val empty = OperationQueue.page(emptyList(), 3)
        assertEquals(1, empty.pageCount)
        assertEquals(0, empty.pageIndex)
        assertEquals(0, empty.firstPosition)
        assertEquals(0, empty.total)
    }

    @Test
    fun `only a waiting outbox operation can be cancelled from the queue`() {
        assertTrue(
            OperationQueue.canCancel(
                record("a", outboxState = "PENDING", operationId = "op1"),
            ),
        )
        assertTrue(
            OperationQueue.canCancel(
                record("a", outboxState = "WAITING_SESSION", operationId = "op1"),
            ),
        )
        // Failed stays for review; done is history; journal-only may hold
        // router cards and is reconciled, never silently cancelled.
        assertFalse(
            OperationQueue.canCancel(
                record("a", outboxState = "FAILED_NEEDS_USER", operationId = "op1"),
            ),
        )
        assertFalse(
            OperationQueue.canCancel(
                record("a", outboxState = "DONE", operationId = "op1"),
            ),
        )
        assertFalse(
            OperationQueue.canCancel(record("a", journalState = "IN_PROGRESS")),
        )
        assertFalse(
            OperationQueue.canCancel(record("a", outboxState = "PENDING")),
        )
    }

    @Test
    fun `sync follow-up is offered once and only after an incomplete run`() {
        for (outcome in listOf(
            SyncOutcome.FAILED, SyncOutcome.PARTIAL, SyncOutcome.CANCELLED,
        )) {
            assertTrue(
                SyncRetryPolicy.canRetryOnce(outcome, running = false,
                    connected = true, alreadyRetried = false),
            )
            assertFalse(
                SyncRetryPolicy.canRetryOnce(outcome, running = false,
                    connected = true, alreadyRetried = true),
            )
            assertFalse(
                SyncRetryPolicy.canRetryOnce(outcome, running = true,
                    connected = true, alreadyRetried = false),
            )
            assertFalse(
                SyncRetryPolicy.canRetryOnce(outcome, running = false,
                    connected = false, alreadyRetried = false),
            )
        }
        assertFalse(
            SyncRetryPolicy.canRetryOnce(SyncOutcome.SUCCESS, running = false,
                connected = true, alreadyRetried = false),
        )
        assertFalse(
            SyncRetryPolicy.canRetryOnce(SyncOutcome.IDLE, running = false,
                connected = true, alreadyRetried = false),
        )
    }

    @Test
    fun `movement indicator is honest local truth`() {
        fun state(
            type: String = "COLLECTION",
            reversed: Boolean = false,
            batchId: String = "",
            outbox: String? = null,
        ) = DistributorLedger.movementState(type, reversed, batchId, outbox)

        assertEquals(
            DistributorLedger.MovementState.LOCAL_ONLY, state(),
        )
        assertEquals(
            DistributorLedger.MovementState.REVERSED, state(reversed = true),
        )
        assertEquals(
            DistributorLedger.MovementState.REVERSAL,
            state(type = "REVERSAL_COLLECTION"),
        )
        assertEquals(
            DistributorLedger.MovementState.BATCH_PENDING,
            state(type = "CUSTODY", batchId = "b1", outbox = "WAITING_SESSION"),
        )
        assertEquals(
            DistributorLedger.MovementState.BATCH_FAILED,
            state(type = "CUSTODY", batchId = "b1", outbox = "FAILED_NEEDS_USER"),
        )
        assertEquals(
            DistributorLedger.MovementState.BATCH_DONE,
            state(type = "CUSTODY", batchId = "b1", outbox = "DONE"),
        )
        assertEquals(
            DistributorLedger.MovementState.BATCH_CANCELLED,
            state(type = "CUSTODY", batchId = "b1", outbox = "CANCELLED"),
        )
        // Linked batch with no outbox row left is a local link, not a
        // confirmation nothing recorded.
        assertEquals(
            DistributorLedger.MovementState.LINKED_LOCAL_BATCH,
            state(type = "CUSTODY", batchId = "b1", outbox = null),
        )
        // Reversal truth outranks any batch link.
        assertEquals(
            DistributorLedger.MovementState.REVERSED,
            state(type = "CUSTODY", reversed = true, batchId = "b1", outbox = "DONE"),
        )
    }
}
