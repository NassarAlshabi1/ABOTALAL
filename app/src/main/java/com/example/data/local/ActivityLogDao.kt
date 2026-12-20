package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityLogDao {
    /** Newest [ActivityLogRetention.QUERY_LIMIT] logs; never the whole table. */
    @Query(
        "SELECT * FROM activity_logs ORDER BY timestamp DESC, id DESC " +
            "LIMIT ${ActivityLogRetention.QUERY_LIMIT}"
    )
    fun getAllLogs(): Flow<List<ActivityLog>>

    @Query(
        "SELECT * FROM activity_logs WHERE routerHost = :routerHost " +
            "ORDER BY timestamp DESC, id DESC LIMIT ${ActivityLogRetention.QUERY_LIMIT}"
    )
    fun getLogsByRouter(routerHost: String): Flow<List<ActivityLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogRow(log: ActivityLog)

    @Query("DELETE FROM activity_logs WHERE timestamp < :cutoffMs")
    suspend fun pruneOlderThan(cutoffMs: Long): Int

    @Query(
        "DELETE FROM activity_logs WHERE id NOT IN " +
            "(SELECT id FROM activity_logs ORDER BY timestamp DESC, id DESC LIMIT :maxRows)"
    )
    suspend fun pruneBeyondNewest(maxRows: Int): Int

    /**
     * Inserts one log and enforces retention in the same transaction:
     * rows older than [ActivityLogRetention.MAX_AGE_MS] and rows beyond
     * the newest [ActivityLogRetention.MAX_ROWS] are deleted, so the table
     * is bounded no matter which caller writes.
     */
    @Transaction
    suspend fun insertLog(log: ActivityLog) {
        insertLogRow(log)
        pruneOlderThan(ActivityLogRetention.cutoffMs(System.currentTimeMillis()))
        pruneBeyondNewest(ActivityLogRetention.MAX_ROWS)
    }

    @Query("DELETE FROM activity_logs WHERE routerHost = :routerHost")
    suspend fun deleteLogsByRouter(routerHost: String)

    @Query("DELETE FROM activity_logs")
    suspend fun clearAllLogs()
}
