package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * Router-state cache, scoped by [RouterIdentity] key (`routerKey` =
 * host+port+username) since v9. Before v9 rows were keyed by host only and
 * primary keys collided across routers (same username/profile name on two
 * routers overwrote each other); composite keys below fix that. Pre-v9 rows
 * live under legacy keys — see RouterIdentity — and are only reachable via
 * the explicit `*Legacy*` DAO queries, never mixed into a real router.
 *
 * Card passwords are [CardPassword] in memory and AES-GCM ciphertext at
 * rest (see CardSecretConverters.kt). `routerHost` is kept for display and
 * legacy reconciliation only; never filter by it.
 */
@Entity(
    tableName = "cached_hotspot_users",
    primaryKeys = ["routerKey", "id"]
)
@TypeConverters(CachedHotspotPasswordConverter::class)
data class CachedHotspotUser(
    val routerKey: String,
    val id: String,
    val routerHost: String,
    val name: String,
    val password: CardPassword = CardPassword.EMPTY,
    val profile: String = "default",
    val limitUptime: String = "unlimited",
    val comment: String = "",
    val disabled: Boolean = false,
    val bytesOut: Long = 0,
    val bytesIn: Long = 0
)

@Entity(
    tableName = "cached_usermanager_users",
    primaryKeys = ["routerKey", "username"]
)
@TypeConverters(CachedUserManagerPasswordConverter::class)
data class CachedUserManagerUser(
    val routerKey: String,
    val username: String,
    val routerHost: String,
    val password: CardPassword = CardPassword.EMPTY,
    val profile: String = "default",
    val active: Boolean = true,
    val uptimeUsed: String = "0s",
    val downloadLimit: String = "unlimited",
    val profileExpired: Boolean = false
)

@Entity(tableName = "cached_router_stats")
data class CachedRouterStats(
    @PrimaryKey val routerKey: String,
    val routerHost: String,
    val cpuUsage: Int = 0,
    val totalMemoryBytes: Long = 128 * 1024 * 1024L,
    val freeMemoryBytes: Long = 48 * 1024 * 1024L,
    val boardName: String = "MikroTik",
    val version: String = "(stable) 6.49.19",
    val uptime: String = "1d18h59m52s",
    val activeHotspotUsers: Int = 0,
    val activeUserManagerUsers: Int = 0,
    val totalInterfaces: Int = 5,
    val totalSales: String = "-",
    val generatedVouchers: Int = 0,
    val soldVouchers: Int = 0,
    val remainingVouchers: Int = 0,
    val lastSyncTime: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "cached_usermanager_profiles",
    primaryKeys = ["routerKey", "name"]
)
data class CachedUserManagerProfile(
    val routerKey: String,
    val name: String,
    val routerHost: String,
    val validity: String = "30d",
    // Whole currency units — see UserManagerProfile.price for rationale.
    val price: Int = 0,
    val sharedUsers: Int = 1,
    val downloadLimit: String = "unlimited",
    val uptimeLimit: String = "unlimited",
    val templateName: String = ""
)

@Entity(
    tableName = "cached_hotspot_profiles",
    primaryKeys = ["routerKey", "name"]
)
data class CachedHotspotProfile(
    val routerKey: String,
    val name: String,
    val routerHost: String,
    val sharedUsers: String = "1",
    val rateLimit: String = "unlimited",
    val keepaliveTimeout: String = "2m"
)

@Dao
interface CacheDao {
    // --- Hotspot users (one router) ---
    @Query("SELECT * FROM cached_hotspot_users WHERE routerKey = :routerKey")
    suspend fun getHotspotUsers(routerKey: String): List<CachedHotspotUser>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHotspotUsers(users: List<CachedHotspotUser>)

    @Query("DELETE FROM cached_hotspot_users WHERE routerKey = :routerKey")
    suspend fun clearHotspotUsers(routerKey: String)

    @Query("DELETE FROM cached_hotspot_users WHERE routerKey = :routerKey AND id IN (:ids)")
    suspend fun deleteHotspotUsers(routerKey: String, ids: List<String>)

    // --- User Manager users (one router) ---
    @Query("SELECT * FROM cached_usermanager_users WHERE routerKey = :routerKey")
    suspend fun getUserManagerUsers(routerKey: String): List<CachedUserManagerUser>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserManagerUsers(users: List<CachedUserManagerUser>)

    @Query("DELETE FROM cached_usermanager_users WHERE routerKey = :routerKey AND username IN (:usernames)")
    suspend fun deleteUserManagerUsers(routerKey: String, usernames: List<String>)

    @Query("DELETE FROM cached_usermanager_users WHERE routerKey = :routerKey")
    suspend fun clearUserManagerUsers(routerKey: String)

    // --- Profiles (one router) ---
    @Query("SELECT * FROM cached_usermanager_profiles WHERE routerKey = :routerKey")
    suspend fun getUserManagerProfiles(routerKey: String): List<CachedUserManagerProfile>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserManagerProfiles(profiles: List<CachedUserManagerProfile>)

    @Query("DELETE FROM cached_usermanager_profiles WHERE routerKey = :routerKey")
    suspend fun clearUserManagerProfiles(routerKey: String)

    /** Atomically replaces one router's cached UM profiles, so profiles
     *  deleted on the router (including all of them) disappear from cache. */
    @Transaction
    suspend fun replaceUserManagerProfiles(
        routerKey: String,
        profiles: List<CachedUserManagerProfile>
    ) {
        clearUserManagerProfiles(routerKey)
        if (profiles.isNotEmpty()) insertUserManagerProfiles(profiles)
    }

    @Query("SELECT * FROM cached_hotspot_profiles WHERE routerKey = :routerKey")
    suspend fun getHotspotProfiles(routerKey: String): List<CachedHotspotProfile>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHotspotProfiles(profiles: List<CachedHotspotProfile>)

    @Query("DELETE FROM cached_hotspot_profiles WHERE routerKey = :routerKey")
    suspend fun clearHotspotProfiles(routerKey: String)

    /** Atomically replaces one router's cached hotspot profiles. */
    @Transaction
    suspend fun replaceHotspotProfiles(
        routerKey: String,
        profiles: List<CachedHotspotProfile>
    ) {
        clearHotspotProfiles(routerKey)
        if (profiles.isNotEmpty()) insertHotspotProfiles(profiles)
    }

    // --- Stats (one router) ---
    @Query("SELECT * FROM cached_router_stats WHERE routerKey = :routerKey LIMIT 1")
    suspend fun getStats(routerKey: String): CachedRouterStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStats(stats: CachedRouterStats)

    // --- Legacy (pre-v9, host-only identity): explicit, never auto-merged ---
    @Query("SELECT * FROM cached_hotspot_users WHERE routerKey LIKE :legacyPattern")
    suspend fun getLegacyHotspotUsers(
        legacyPattern: String
    ): List<CachedHotspotUser>

    @Query("SELECT * FROM cached_usermanager_users WHERE routerKey LIKE :legacyPattern")
    suspend fun getLegacyUserManagerUsers(
        legacyPattern: String
    ): List<CachedUserManagerUser>

    @Query("SELECT COUNT(*) FROM cached_usermanager_users WHERE routerKey LIKE :legacyPattern")
    suspend fun countLegacyUserManagerUsers(
        legacyPattern: String
    ): Int

    /** Explicit user-confirmed cleanup of legacy cache rows only. */
    @Query("DELETE FROM cached_hotspot_users WHERE routerKey LIKE :legacyPattern")
    suspend fun deleteLegacyHotspotUsers(
        legacyPattern: String
    )

    @Query("DELETE FROM cached_usermanager_users WHERE routerKey LIKE :legacyPattern")
    suspend fun deleteLegacyUserManagerUsers(
        legacyPattern: String
    )

    // --- Re-encryption sweep (LegacyCardSecretReencryptor only) ---
    // Only legacy rows (plaintext or v1, i.e. not current enc:v2:) with a
    // non-blank secret are selected, as raw stored strings; updates are
    // compare-and-swap on the exact value read so a concurrent newer write
    // is never overwritten (0 rows updated = newer write won).
    @Query(
        "SELECT routerKey, id, password AS storedSecret FROM cached_hotspot_users " +
            "WHERE password != '' AND password NOT LIKE 'enc:v2:%'"
    )
    suspend fun getLegacyHotspotSecretsForReencryption(): List<LegacyHotspotSecretRow>

    @Query(
        "UPDATE cached_hotspot_users SET password = :newValue " +
            "WHERE routerKey = :routerKey AND id = :id AND password = :expectedOld"
    )
    suspend fun reencryptHotspotSecretCas(
        routerKey: String, id: String, expectedOld: String, newValue: String
    ): Int

    @Query(
        "SELECT routerKey, username, password AS storedSecret FROM cached_usermanager_users " +
            "WHERE password != '' AND password NOT LIKE 'enc:v2:%'"
    )
    suspend fun getLegacyUserManagerSecretsForReencryption(): List<LegacyUserManagerSecretRow>

    @Query(
        "UPDATE cached_usermanager_users SET password = :newValue " +
            "WHERE routerKey = :routerKey AND username = :username AND password = :expectedOld"
    )
    suspend fun reencryptUserManagerSecretCas(
        routerKey: String, username: String, expectedOld: String, newValue: String
    ): Int
}
