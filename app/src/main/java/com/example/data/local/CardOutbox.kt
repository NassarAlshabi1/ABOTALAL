package com.example.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/**
 * Outbox row for one pending card batch, layered OVER [BatchJournalEntity]
 * (never a replacement): the journal holds the cards (encrypted), this row
 * holds only the retry bookkeeping. Deliberately NO router password, NO card
 * credentials here — background work must never authenticate on its own.
 *
 * [operationId] is a UUID minted once per batch and kept across retries: the
 * local idempotency key. Router-side idempotency comes from the resume path
 * re-reading existing users before creating (RouterOS v6 has no
 * Idempotency-Key), so a card created with a lost reply is adopted, never
 * duplicated.
 */
@Entity(
    tableName = "card_outbox",
    indices = [
        Index(value = ["batchId"], unique = true),
        Index(value = ["routerKey", "state", "createdAt"])
    ]
)
data class CardOutboxEntity(
    @PrimaryKey val operationId: String,
    val batchId: String,
    /** Stable router identity (host+port+username); resume only matches this. */
    val routerKey: String,
    /** [com.example.domain.cards.CardOutboxState] name. */
    val state: String = "PENDING",
    val attempts: Int = 0,
    val lastError: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
abstract class CardOutboxDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsertOutbox(outbox: CardOutboxEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsertJournal(journal: BatchJournalEntity)

    /**
     * The outbox pattern's core guarantee: journal (the change) and outbox
     * row (the pending operation) land in ONE Room transaction, so a crash
     * can never leave cards recorded without a retry row, or a retry row
     * pointing at a journal that was never written.
     */
    @Transaction
    open suspend fun upsertJournalAndOutbox(
        journal: BatchJournalEntity,
        outbox: CardOutboxEntity
    ) {
        upsertJournal(journal)
        upsertOutbox(outbox)
    }

    @Query("SELECT * FROM card_outbox WHERE operationId = :operationId")
    abstract suspend fun byOperationId(operationId: String): CardOutboxEntity?

    @Query("SELECT * FROM card_outbox WHERE batchId = :batchId")
    abstract suspend fun byBatchId(batchId: String): CardOutboxEntity?

    @Query(
        "SELECT * FROM card_outbox WHERE state IN ('PENDING', 'WAITING_SESSION') " +
            "ORDER BY createdAt ASC"
    )
    abstract fun pending(): Flow<List<CardOutboxEntity>>

    @Query("SELECT * FROM card_outbox ORDER BY createdAt DESC")
    abstract fun all(): Flow<List<CardOutboxEntity>>

    @Query(
        "UPDATE card_outbox SET state = :state, attempts = :attempts, " +
            "lastError = :lastError, updatedAt = :updatedAt WHERE operationId = :operationId"
    )
    abstract suspend fun updateState(
        operationId: String,
        state: String,
        attempts: Int,
        lastError: String,
        updatedAt: Long
    )

    /**
     * State transition compare-and-swap: writes only while the row is
     * still in one of [fromStates]; 0 rows means another writer moved
     * it first (cancelled/completed) and this stale write must not
     * resurrect it. All lifecycle writers use this, never updateState.
     */
    @Query(
        "UPDATE card_outbox SET state = :state, attempts = :attempts, " +
            "lastError = :lastError, updatedAt = :updatedAt " +
            "WHERE operationId = :operationId AND state IN (:fromStates)"
    )
    abstract suspend fun updateStateIfIn(
        operationId: String,
        fromStates: List<String>,
        state: String,
        attempts: Int,
        lastError: String,
        updatedAt: Long
    ): Int

    /**
     * Operator cancel of a not-yet-confirmed operation, compare-and-swap
     * on the waiting states only: 0 rows means the row already moved on
     * (completed, failed, or cancelled elsewhere) and must not be
     * overwritten. The journal row is deliberately untouched — cards may
     * already exist on the router and stay reconcilable/resumable by hand.
     */
    @Query(
        "UPDATE card_outbox SET state = 'CANCELLED', lastError = :note, " +
            "updatedAt = :updatedAt WHERE operationId = :operationId " +
            "AND state IN ('PENDING', 'WAITING_SESSION')"
    )
    abstract suspend fun cancelIfWaiting(
        operationId: String,
        note: String,
        updatedAt: Long,
    ): Int

    @Query("DELETE FROM card_outbox WHERE batchId = :batchId")
    abstract suspend fun deleteByBatchId(batchId: String)
}
