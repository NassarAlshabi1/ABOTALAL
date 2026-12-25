package com.example.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query

/**
 * One expired/disabled User Manager card archived locally — on the device, never
 * sent to the router — before it is deleted from RouterOS. This is the "محلي"
 * (local-only) financial record of a card that was sold and later expired, used
 * by the "الحسابات المالية" (Financial Accounts) screen and by step 1 of the
 * expired-cards maintenance wizard ("ترحيل محلي للحسابات المالية").
 *
 * Keyed by routerHost+username so re-running the migration step updates the
 * same row instead of duplicating it (matches the wizard's own description:
 * "وإعادة التنفيذ تحدّث السجلات نفسها بلا تكرار").
 */
@Entity(
    tableName = "expired_card_archive",
    indices = [Index(value = ["routerKey", "archivedAt"])]
)
data class ExpiredCardArchiveEntry(
    @PrimaryKey val id: String,
    /** Stable router identity (host+port+username); legacy key for pre-v9 rows.
     *  New ids should be built from routerKey+username, not host+username. */
    val routerKey: String,
    val routerHost: String,
    val username: String,
    val profile: String,
    // Whole currency units — see UserManagerProfile.price for rationale. The
    // app owner confirmed fractional pricing isn't used in real deployments.
    val price: Int = 0,
    val archivedAt: Long
)

data class ExpiredArchiveSummary(
    val count: Int,
    val totalValue: Int,
)

@Dao
interface ExpiredCardArchiveDao {
    @Query(
        "SELECT COUNT(*) AS count, COALESCE(SUM(price), 0) AS totalValue " +
            "FROM expired_card_archive WHERE routerKey = :routerKey"
    )
    fun observeSummary(
        routerKey: String,
    ): kotlinx.coroutines.flow.Flow<ExpiredArchiveSummary>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entries: List<ExpiredCardArchiveEntry>)

    @Query("SELECT * FROM expired_card_archive WHERE routerKey = :routerKey ORDER BY archivedAt DESC")
    suspend fun getForRouter(routerKey: String): List<ExpiredCardArchiveEntry>

    @Query("SELECT COALESCE(SUM(price), 0) FROM expired_card_archive WHERE routerKey = :routerKey")
    suspend fun totalValueForRouter(routerKey: String): Int

    @Query("SELECT COUNT(*) FROM expired_card_archive WHERE routerKey = :routerKey")
    suspend fun countForRouter(routerKey: String): Int

    /** Pre-v9 archive rows (host-only identity), newest first. */
    @Query("SELECT * FROM expired_card_archive WHERE routerKey LIKE :legacyPattern ORDER BY archivedAt DESC")
    suspend fun getLegacy(legacyPattern: String): List<ExpiredCardArchiveEntry>
}
