package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activity_logs")
data class ActivityLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val action: String,
    val details: String,
    val routerHost: String
)

/**
 * Retention policy for [ActivityLog] (B33): the table used to grow without
 * bound and every read loaded all of it. Rows older than [MAX_AGE_MS] or
 * beyond the newest [MAX_ROWS] are pruned on each insert (see
 * [ActivityLogDao.insertLog]); reads are capped at [QUERY_LIMIT] newest.
 */
object ActivityLogRetention {
    const val MAX_AGE_MS: Long = 90L * 24 * 60 * 60 * 1000
    const val MAX_ROWS: Int = 5_000
    const val QUERY_LIMIT: Int = 1_000

    fun cutoffMs(nowMs: Long): Long = nowMs - MAX_AGE_MS
}
