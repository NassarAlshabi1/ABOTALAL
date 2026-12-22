package com.example.data.repository

import com.example.data.local.CachedHotspotUser
import com.example.data.local.CachedUserManagerUser
import com.example.data.local.CardPassword
import com.example.data.local.RouterConnection
import com.example.data.local.RouterIdentity
import com.example.data.model.HotspotUser
import com.example.data.model.UserManagerUser
import java.util.UUID

/** Pure RouterOS-row mappers extracted from MikroTikRepository. */
internal fun isDisabledValue(value: String?): Boolean =
    value?.trim()?.lowercase() in setOf("true", "yes", "on", "1")

internal fun mapUserManagerRows(
    rows: List<Map<String, String>>,
    profileExpired: (String?, String?, String?) -> Boolean,
): List<UserManagerUser> = rows.map { mapUserManagerRow(it, profileExpired) }

internal fun mapUserManagerRow(
    it: Map<String, String>,
    profileExpired: (String?, String?, String?) -> Boolean,
): UserManagerUser {
    val uname = it["name"] ?: it["username"] ?: ""
    val assignedProfile = it["profile"]
    val actualProfile = it["actual-profile"]
    val uptime = it["uptime-used"] ?: it["uptime"]
    return UserManagerUser(
        username = uname,
        password = it["password"] ?: "", // absent = unknown, never invented from username
        profile = actualProfile?.takeIf { p -> p.isNotBlank() }
            ?: assignedProfile?.takeIf { p -> p.isNotBlank() } ?: "",
        active = !isDisabledValue(it["disabled"]),
        uptimeUsed = uptime ?: "0s",
        downloadLimit = it["download-limit"] ?: it["limit-bytes-total"] ?: "unlimited",
        serialNumber = it["comment"]?.takeIf { c -> c.startsWith("SN:") || c.all { ch -> ch.isDigit() } } ?: (it[".id"] ?: "-"),
        comment = it["comment"] ?: "",
        profileExpired = profileExpired(assignedProfile, actualProfile, uptime)
    )
}

internal fun mapHotspotRows(rows: List<Map<String, String>>): List<HotspotUser> = rows.map {
    HotspotUser(
        id = it[".id"] ?: UUID.randomUUID().toString(),
        name = it["name"] ?: "",
        password = it["password"] ?: "",
        profile = it["profile"]?.takeIf { p -> p.isNotBlank() } ?: "",
        limitUptime = it["limit-uptime"] ?: "unlimited",
        comment = it["comment"] ?: "",
        disabled = isDisabledValue(it["disabled"]),
        bytesOut = it["bytes-out"]?.toLongOrNull() ?: 0L,
        bytesIn = it["bytes-in"]?.toLongOrNull() ?: 0L
    )
}

internal fun toCachedUserManagerUser(user: UserManagerUser, connection: RouterConnection) =
    CachedUserManagerUser(
        routerKey = RouterIdentity.of(connection),
        username = user.username,
        routerHost = connection.host,
        password = CardPassword(user.password),
        profile = user.profile,
        active = user.active,
        uptimeUsed = user.uptimeUsed,
        downloadLimit = user.downloadLimit,
        profileExpired = user.profileExpired
    )

internal fun toCachedHotspotUser(user: HotspotUser, connection: RouterConnection) =
    CachedHotspotUser(
        routerKey = RouterIdentity.of(connection),
        id = user.id,
        routerHost = connection.host,
        name = user.name,
        password = CardPassword(user.password),
        profile = user.profile,
        limitUptime = user.limitUptime,
        comment = user.comment,
        disabled = user.disabled,
        bytesOut = user.bytesOut,
        bytesIn = user.bytesIn
    )

