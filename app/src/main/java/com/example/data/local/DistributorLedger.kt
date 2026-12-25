package com.example.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import com.example.domain.distributor.DistributorLedger
import kotlinx.coroutines.flow.Flow

/**
 * Local distributor ledger (v13). This is the safe, testable core only:
 * distributors and money/card movements recorded on this device. There is
 * deliberately no portal account, sync protocol, or external server here —
 * those need a product decision and a backend, and inventing a protocol
 * would strand real money records in a format nothing else can read.
 *
 * Amounts are [Long] MINOR units (100 per whole currency unit — see
 * [DistributorLedger]); the column stays SQLite INTEGER, so the v13 table
 * shape is unchanged. Every entry carries a unique
 * [LedgerEntryEntity.idempotencyKey]: a double tap, a retried save, or a
 * re-imported movement inserts once (IGNORE), never twice.
 *
 * Since v18 entries/prices carry a foreign key to distributors and
 * CHECK constraints (kind/archived/amount/cardCount/priceMinor), added
 * by MIGRATION_17_18 table rebuilds. Referential safety is still also
 * enforced procedurally: [DistributorDao.addEntry] inserts through a
 * guarded INSERT … SELECT that only writes when the distributor
 * exists and is not archived, and every multi-row write runs in a
 * single [Transaction]. batchId deliberately has no FK: deleting a
 * batch record must not erase a money entry.
 */
/** Who holds the custody: a distributor, or a grocery point of sale.
 *  Both share the same ledger engine (custody, collection, balance);
 *  kind only separates the lists, totals and labels. */
object DistributorKind {
    const val DISTRIBUTOR = "DISTRIBUTOR"
    const val GROCERY = "GROCERY"
}

@Entity(tableName = "distributors")
data class DistributorEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String = "",
    val note: String = "",
    val createdAtEpochMs: Long,
    val archived: Boolean = false,
    /** v17: DISTRIBUTOR (legacy rows) or GROCERY point of sale. */
    val kind: String = DistributorKind.DISTRIBUTOR,
    /** v17: shop location/area for grocery points; "" otherwise. */
    val location: String = "",
)

@Entity(
    tableName = "distributor_ledger_entries",
    foreignKeys = [
        ForeignKey(
            entity = DistributorEntity::class,
            parentColumns = ["id"],
            childColumns = ["distributorId"],
            onDelete = ForeignKey.NO_ACTION,
        )
    ],
    indices = [
        Index(value = ["idempotencyKey"], unique = true),
        Index(value = ["distributorId", "createdAtEpochMs"]),
    ]
)
data class LedgerEntryEntity(
    @PrimaryKey val id: String,
    val distributorId: String,
    /**
     * OPENING, OPENING_CREDIT, CUSTODY, COLLECTION, EXPENSE, INCENTIVE, or
     * REVERSAL_<one of those> — see DistributorLedger.
     */
    val type: String,
    /** Minor units (100 = 1.00), always positive; direction from [type]. */
    val amount: Long,
    /** Cards handed over (CUSTODY) when known; 0 otherwise. */
    val cardCount: Long = 0,
    val note: String = "",
    val idempotencyKey: String,
    val createdAtEpochMs: Long,
    /** Generated batch this custody came from (v16); "" = unlinked. */
    val batchId: String = "",
    /** Profile of the linked batch / priced custody (v16). */
    val profileName: String = "",
    /** CardBatchMode name of the linked batch (v16); "" = unlinked. */
    val mode: String = "",
)

/**
 * Per-distributor price for one profile (v16), minor units per card.
 * Keyed by distributor + mode + profile so UM and Hotspot profiles with
 * the same name price independently. No FK, matching the ledger style:
 * writes are guarded by distributor existence in the DAO.
 */
@Entity(
    tableName = "distributor_profile_prices",
    primaryKeys = ["distributorId", "mode", "profileName"],
    foreignKeys = [
        ForeignKey(
            entity = DistributorEntity::class,
            parentColumns = ["id"],
            childColumns = ["distributorId"],
            onDelete = ForeignKey.NO_ACTION,
        )
    ],
    indices = [Index(value = ["distributorId"])],
)
data class DistributorProfilePriceEntity(
    val distributorId: String,
    /** CardBatchMode name: USER_MANAGER or HOTSPOT. */
    val mode: String,
    val profileName: String,
    /** Minor units per card, always positive. */
    val priceMinor: Long,
    val updatedAtEpochMs: Long,
)

/** Outcome of a ledger write; the ViewModel maps these to Arabic messages. */
enum class LedgerWriteResult {
    CREATED,
    /** Same idempotency key (or distributor id) already recorded. */
    DUPLICATE,
    /** Distributor does not exist, or is archived for a normal entry. */
    DISTRIBUTOR_MISSING_OR_ARCHIVED,
    ENTRY_NOT_FOUND,
    ALREADY_REVERSED,
    NOT_REVERSIBLE,
}

/** SQL-aggregated ledger buckets for one distributor: balances and
 *  totals without loading every entry. Buckets are net of reversals,
 *  exactly as DistributorLedger.summarize computes them in memory. */
data class LedgerSummaryRow(
    val distributorId: String,
    val opening: Long,
    val openingCredit: Long,
    val custodyAmount: Long,
    val custodyCards: Long,
    val collected: Long,
    val collectionCount: Int,
    val expenses: Long,
    val incentives: Long,
    val unknownEntries: Int,
    val entryCount: Int,
)

@Dao
abstract class DistributorDao {
    @Query("SELECT * FROM distributors WHERE archived = 0 ORDER BY name")
    abstract fun observeDistributors(): Flow<List<DistributorEntity>>

    @Query("SELECT * FROM distributors WHERE archived = 1 ORDER BY name")
    abstract fun observeArchivedDistributors(): Flow<List<DistributorEntity>>

    @Query(
        "SELECT * FROM distributor_ledger_entries WHERE distributorId = :distributorId " +
            "ORDER BY createdAtEpochMs DESC"
    )
    abstract fun observeEntries(distributorId: String): Flow<List<LedgerEntryEntity>>

    /** Aggregated summaries: the ledger is never pruned, so list and
     *  dashboard state must not load/sort every entry on each write. */
    @Query(
        "SELECT distributorId, " +
            "COALESCE(SUM(CASE type WHEN 'OPENING' THEN amount " +
            "WHEN 'REVERSAL_OPENING' THEN -amount ELSE 0 END), 0) AS opening, " +
            "COALESCE(SUM(CASE type WHEN 'OPENING_CREDIT' THEN amount " +
            "WHEN 'REVERSAL_OPENING_CREDIT' THEN -amount ELSE 0 END), 0) AS openingCredit, " +
            "COALESCE(SUM(CASE type WHEN 'CUSTODY' THEN amount " +
            "WHEN 'REVERSAL_CUSTODY' THEN -amount ELSE 0 END), 0) AS custodyAmount, " +
            "COALESCE(SUM(CASE type WHEN 'CUSTODY' THEN cardCount " +
            "WHEN 'REVERSAL_CUSTODY' THEN -cardCount ELSE 0 END), 0) AS custodyCards, " +
            "COALESCE(SUM(CASE type WHEN 'COLLECTION' THEN amount " +
            "WHEN 'REVERSAL_COLLECTION' THEN -amount ELSE 0 END), 0) AS collected, " +
            "COALESCE(SUM(CASE WHEN type IN ('COLLECTION', 'REVERSAL_COLLECTION') " +
            "THEN 1 ELSE 0 END), 0) AS collectionCount, " +
            "COALESCE(SUM(CASE type WHEN 'EXPENSE' THEN amount " +
            "WHEN 'REVERSAL_EXPENSE' THEN -amount ELSE 0 END), 0) AS expenses, " +
            "COALESCE(SUM(CASE type WHEN 'INCENTIVE' THEN amount " +
            "WHEN 'REVERSAL_INCENTIVE' THEN -amount ELSE 0 END), 0) AS incentives, " +
            "COALESCE(SUM(CASE WHEN type IN ('OPENING', 'OPENING_CREDIT', 'CUSTODY', " +
            "'COLLECTION', 'EXPENSE', 'INCENTIVE', 'REVERSAL_OPENING', " +
            "'REVERSAL_OPENING_CREDIT', 'REVERSAL_CUSTODY', 'REVERSAL_COLLECTION', " +
            "'REVERSAL_EXPENSE', 'REVERSAL_INCENTIVE') THEN 0 ELSE 1 END), 0) " +
            "AS unknownEntries, " +
            "COUNT(*) AS entryCount " +
            "FROM distributor_ledger_entries GROUP BY distributorId"
    )
    abstract fun observeSummaries(): Flow<List<LedgerSummaryRow>>

    @Query("SELECT COUNT(*) FROM distributor_ledger_entries")
    abstract fun observeEntryCount(): Flow<Int>

    @Query(
        "SELECT * FROM distributor_ledger_entries " +
            "WHERE distributorId IN (:distributorIds) " +
            "ORDER BY createdAtEpochMs DESC"
    )
    abstract suspend fun entriesForDistributors(
        distributorIds: List<String>,
    ): List<LedgerEntryEntity>

    /** Distributors with at least one entry matching the type set or
     *  the free-text pattern (note/batch/profile), for list filtering
     *  without loading the whole ledger. */
    @Query(
        "SELECT DISTINCT distributorId FROM distributor_ledger_entries " +
            "WHERE type IN (:types) OR note LIKE :pattern ESCAPE '\\' " +
            "OR batchId LIKE :pattern ESCAPE '\\' " +
            "OR profileName LIKE :pattern ESCAPE '\\'"
    )
    abstract suspend fun matchingDistributorIds(
        types: List<String>,
        pattern: String,
    ): List<String>

    @Query(
        "SELECT DISTINCT distributorId FROM distributor_ledger_entries " +
            "WHERE type IN (:types)"
    )
    abstract suspend fun matchingDistributorIdsByType(
        types: List<String>,
    ): List<String>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun insertDistributor(distributor: DistributorEntity)

    /** Returns -1 when [LedgerEntryEntity.idempotencyKey] already exists. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertEntry(entry: LedgerEntryEntity): Long

    @Query("UPDATE distributors SET archived = 1 WHERE id = :id")
    abstract suspend fun archiveDistributor(id: String): Int

    @Query("UPDATE distributors SET archived = 0 WHERE id = :id")
    abstract suspend fun unarchiveDistributor(id: String): Int

    @Query("SELECT COUNT(*) FROM distributors WHERE id = :id")
    abstract suspend fun distributorCount(id: String): Int

    @Query("SELECT COUNT(*) FROM distributor_ledger_entries WHERE idempotencyKey = :key")
    abstract suspend fun entryCountByKey(key: String): Int

    @Query("SELECT * FROM distributor_ledger_entries WHERE id = :id")
    abstract suspend fun entryById(id: String): LedgerEntryEntity?

    @Query(
        "SELECT * FROM distributor_ledger_entries WHERE distributorId = :distributorId"
    )
    abstract suspend fun entriesOf(distributorId: String): List<LedgerEntryEntity>

    /**
     * Guarded insert for a normal entry: writes only when the distributor
     * exists AND is not archived, so an orphan or archived-distributor
     * entry cannot be created even by a stale UI. Returns the new row id,
     * or -1 when the guard refused or the idempotency key already exists.
     */
    @Query(
        "INSERT OR IGNORE INTO distributor_ledger_entries " +
            "(id, distributorId, type, amount, cardCount, note, idempotencyKey, createdAtEpochMs, batchId, profileName, mode) " +
            "SELECT :id, :distributorId, :type, :amount, :cardCount, :note, :key, :createdAt, :batchId, :profileName, :mode " +
            "WHERE EXISTS (SELECT 1 FROM distributors " +
            "WHERE id = :distributorId AND archived = 0)"
    )
    abstract suspend fun insertEntryGuarded(
        id: String,
        distributorId: String,
        type: String,
        amount: Long,
        cardCount: Long,
        note: String,
        key: String,
        createdAt: Long,
        batchId: String = "",
        profileName: String = "",
        mode: String = "",
    ): Long

    /**
     * Creates a distributor and its opening entry atomically: either both
     * rows land or neither does, so a failure can never leave a distributor
     * without its opening balance (or the reverse). A repeated submission
     * with the same distributor id is reported as [LedgerWriteResult.DUPLICATE]
     * instead of creating a second distributor.
     */
    @Transaction
    open suspend fun createDistributor(
        distributor: DistributorEntity,
        openingEntry: LedgerEntryEntity?,
    ): LedgerWriteResult {
        if (distributorCount(distributor.id) > 0) return LedgerWriteResult.DUPLICATE
        insertDistributor(distributor)
        if (openingEntry != null) {
            check(openingEntry.distributorId == distributor.id) {
                "opening entry belongs to another distributor"
            }
            // A pre-existing entry with the opening key means corrupt/orphan
            // data; abort the whole transaction rather than adopt it.
            check(insertEntry(openingEntry) != -1L) {
                "opening entry idempotency key already exists"
            }
        }
        return LedgerWriteResult.CREATED
    }

    /** Adds one normal entry; duplicates and orphan/archived are refused. */
    @Transaction
    open suspend fun addEntry(entry: LedgerEntryEntity): LedgerWriteResult {
        if (entryCountByKey(entry.idempotencyKey) > 0) return LedgerWriteResult.DUPLICATE
        val rowId = insertEntryGuarded(
            id = entry.id,
            distributorId = entry.distributorId,
            type = entry.type,
            amount = entry.amount,
            cardCount = entry.cardCount,
            note = entry.note,
            key = entry.idempotencyKey,
            createdAt = entry.createdAtEpochMs,
            batchId = entry.batchId,
            profileName = entry.profileName,
            mode = entry.mode,
        )
        return if (rowId != -1L) LedgerWriteResult.CREATED
        else LedgerWriteResult.DISTRIBUTOR_MISSING_OR_ARCHIVED
    }

    /**
     * Cancels [entryId] with a reversal entry. Allowed for archived
     * distributors too — fixing a wrong record must not require
     * unarchiving — but the distributor row must still exist. The unique
     * `reversal:<entryId>` key makes a second reversal impossible even if
     * two saves race.
     */
    @Transaction
    open suspend fun reverseEntry(
        entryId: String,
        reversalId: String,
        note: String,
        createdAtEpochMs: Long,
    ): LedgerWriteResult {
        val original = entryById(entryId) ?: return LedgerWriteResult.ENTRY_NOT_FOUND
        if (distributorCount(original.distributorId) == 0) {
            return LedgerWriteResult.DISTRIBUTOR_MISSING_OR_ARCHIVED
        }
        val siblings = entriesOf(original.distributorId)
        if (DistributorLedger.reversalError(original, siblings) != null) {
            return if (original.id in DistributorLedger.reversedEntryIds(siblings)) {
                LedgerWriteResult.ALREADY_REVERSED
            } else {
                LedgerWriteResult.NOT_REVERSIBLE
            }
        }
        val reversal = DistributorLedger.reversalEntryFor(
            original = original,
            newId = reversalId,
            createdAtEpochMs = createdAtEpochMs,
            note = note,
        )
        return if (insertEntry(reversal) == -1L) LedgerWriteResult.ALREADY_REVERSED
        else LedgerWriteResult.CREATED
    }

    @Query(
        "SELECT * FROM distributor_profile_prices " +
            "ORDER BY distributorId, mode, profileName"
    )
    abstract fun observeProfilePrices(): Flow<List<DistributorProfilePriceEntity>>

    /** Guarded price upsert: only for an existing, non-archived distributor. */
    @Query(
        "INSERT OR REPLACE INTO distributor_profile_prices " +
            "(distributorId, mode, profileName, priceMinor, updatedAtEpochMs) " +
            "SELECT :distributorId, :mode, :profileName, :priceMinor, :updatedAt " +
            "WHERE EXISTS (SELECT 1 FROM distributors " +
            "WHERE id = :distributorId AND archived = 0)"
    )
    abstract suspend fun upsertProfilePriceGuarded(
        distributorId: String,
        mode: String,
        profileName: String,
        priceMinor: Long,
        updatedAt: Long,
    ): Long

    @Query(
        "DELETE FROM distributor_profile_prices WHERE distributorId = :distributorId " +
            "AND mode = :mode AND profileName = :profileName"
    )
    abstract suspend fun deleteProfilePrice(
        distributorId: String,
        mode: String,
        profileName: String,
    ): Int

    /**
     * Corrects [entryId] atomically: reversal of the wrong entry plus a
     * fresh entry of the same type with the corrected amount/card count,
     * in one transaction. A corrected amount of 0 means "the entry should
     * not exist" and writes only the reversal.
     */
    @Transaction
    open suspend fun correctEntry(
        entryId: String,
        reversalId: String,
        correctedId: String,
        correctedAmountMinor: Long,
        correctedCardCount: Long,
        note: String,
        correctionKey: String,
        createdAtEpochMs: Long,
    ): LedgerWriteResult {
        val original = entryById(entryId) ?: return LedgerWriteResult.ENTRY_NOT_FOUND
        val baseType = DistributorLedger.baseTypeOf(original.type)
            ?: return LedgerWriteResult.NOT_REVERSIBLE
        if (correctedAmountMinor > 0 &&
            DistributorLedger.validateEntry(baseType, correctedAmountMinor, correctedCardCount) != null
        ) {
            return LedgerWriteResult.NOT_REVERSIBLE
        }
        if (correctedAmountMinor > 0 && entryCountByKey(correctionKey) > 0) {
            return LedgerWriteResult.DUPLICATE
        }
        val reversed = reverseEntry(
            entryId = entryId,
            reversalId = reversalId,
            note = note,
            createdAtEpochMs = createdAtEpochMs,
        )
        if (reversed != LedgerWriteResult.CREATED) return reversed
        if (correctedAmountMinor == 0L) return LedgerWriteResult.CREATED
        val corrected = LedgerEntryEntity(
            id = correctedId,
            distributorId = original.distributorId,
            type = baseType.name,
            amount = correctedAmountMinor,
            cardCount = correctedCardCount,
            note = note,
            idempotencyKey = correctionKey,
            createdAtEpochMs = createdAtEpochMs,
            batchId = original.batchId,
            profileName = original.profileName,
            mode = original.mode,
        )
        check(insertEntry(corrected) != -1L) { "correction idempotency key already exists" }
        return LedgerWriteResult.CREATED
    }
}
