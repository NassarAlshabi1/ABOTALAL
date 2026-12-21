package com.example.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Local distributor ledger (v13). This is the safe, testable core only:
 * distributors and money/card movements recorded on this device. There is
 * deliberately no portal account, sync protocol, or external server here —
 * those need a product decision and a backend, and inventing a protocol
 * would strand real money records in a format nothing else can read.
 *
 * Amounts are whole currency units (Int), matching profile/batch pricing.
 * Every entry carries a unique [LedgerEntryEntity.idempotencyKey]: a double
 * tap, a retried save, or a re-imported movement inserts once (IGNORE),
 * never twice.
 */
@Entity(tableName = "distributors")
data class DistributorEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String = "",
    val note: String = "",
    val createdAtEpochMs: Long,
    val archived: Boolean = false,
)

@Entity(
    tableName = "distributor_ledger_entries",
    indices = [
        Index(value = ["idempotencyKey"], unique = true),
        Index(value = ["distributorId", "createdAtEpochMs"]),
    ]
)
data class LedgerEntryEntity(
    @PrimaryKey val id: String,
    val distributorId: String,
    /** OPENING, CUSTODY, COLLECTION, EXPENSE, INCENTIVE — see DistributorLedger. */
    val type: String,
    /** Whole currency units, always positive; direction comes from [type]. */
    val amount: Int,
    /** Cards handed over (CUSTODY) when known; 0 otherwise. */
    val cardCount: Int = 0,
    val note: String = "",
    val idempotencyKey: String,
    val createdAtEpochMs: Long,
)

@Dao
interface DistributorDao {
    @Query("SELECT * FROM distributors WHERE archived = 0 ORDER BY name")
    fun observeDistributors(): Flow<List<DistributorEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDistributor(distributor: DistributorEntity)

    @Query("UPDATE distributors SET archived = 1 WHERE id = :id")
    suspend fun archiveDistributor(id: String)

    @Query(
        "SELECT * FROM distributor_ledger_entries WHERE distributorId = :distributorId " +
            "ORDER BY createdAtEpochMs DESC"
    )
    fun observeEntries(distributorId: String): Flow<List<LedgerEntryEntity>>

    @Query("SELECT * FROM distributor_ledger_entries ORDER BY createdAtEpochMs DESC")
    fun observeAllEntries(): Flow<List<LedgerEntryEntity>>

    /** Returns -1 when [LedgerEntryEntity.idempotencyKey] already exists. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertEntry(entry: LedgerEntryEntity): Long
}
