package com.example.data.model

import java.util.UUID

data class HotspotUser(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val password: String = "",
    val profile: String = "default",
    val limitUptime: String = "unlimited",
    val comment: String = "",
    val disabled: Boolean = false,
    val bytesOut: Long = 0,
    val bytesIn: Long = 0
) {
    override fun toString(): String =
        "HotspotUser(id=$id, name=$name, password=***, profile=$profile, disabled=$disabled)"
}

data class HotspotActive(
    val id: String = UUID.randomUUID().toString(),
    val user: String,
    val address: String,
    val macAddress: String,
    val uptime: String,
    val bytesIn: Long,
    val bytesOut: Long,
    val keepaliveTimeout: String = ""
)

data class HotspotProfile(
    val name: String,
    val sharedUsers: String = "1",
    val rateLimit: String = "unlimited",
    val keepaliveTimeout: String = "2m"
)

data class UserManagerUser(
    val username: String,
    val password: String = "",
    val profile: String = "default",
    val active: Boolean = true,
    val uptimeUsed: String = "0s",
    val downloadLimit: String = "unlimited",
    val serialNumber: String = "-",
    val comment: String = "",
    // True when the router (RouterOS v6 /tool/user-manager) reports an assigned
    // "profile" but an empty "actual-profile" — the router's real signal that the
    // card's validity/limit has run out, even though it is still "active"
    // (disabled == false). Defaults to false: unknown routers/paths never flag it.
    val profileExpired: Boolean = false
) {
    /** Expiry confirmed by RouterOS after use; disabled cards are never swept automatically. */
    val isConfirmedExpired: Boolean
        get() = active && profileExpired && uptimeUsed.isNotBlank() && uptimeUsed != "0s"

    override fun toString(): String =
        "UserManagerUser(username=$username, password=***, profile=$profile, active=$active)"
}

/**
 * UM profile price from a router reply, in whole currency units.
 * Fractional prices created outside the app (WinBox 10.5) round the
 * same way the Room migration rounds them, never truncate; negative
 * or non-finite values become 0 and huge values saturate.
 */
internal fun parseUmProfilePrice(raw: String?): Int {
    val value = raw?.trim()?.toDoubleOrNull() ?: return 0
    if (!value.isFinite() || value <= 0.0) return 0
    // Half-up like the Room migration's SQL ROUND; kotlin.math.round is
    // banker's rounding (10.5 -> 10) and would disagree with migrated data.
    if (value >= Int.MAX_VALUE.toDouble()) return Int.MAX_VALUE
    return kotlin.math.floor(value + 0.5).toInt()
}

data class UserManagerProfile(
    val name: String,
    val validity: String = "30d",
    // Whole currency units (e.g. 10 = 10 ر.س) — matches GeneratedBatchEntity
    // .pricePerCard and avoids float rounding drift in financial totals.
    // Fractional pricing isn't used in this app's deployments.
    val price: Int = 0,
    val sharedUsers: Int = 1,
    val downloadLimit: String = "unlimited",
    val uptimeLimit: String = "unlimited",
    val templateName: String = ""
)

/** A live user-manager session read from `$umBase/session/print` (v6 and v7). */
data class UserManagerSession(
    val id: String,
    val user: String,
    val address: String = "",
    val uptime: String = "0s",
    val bytesIn: Long = 0L,
    val bytesOut: Long = 0L,
    val started: String = ""
)

/** One local system backup file sitting on the router (/system/backup/save output,
 *  read back via /file/print and filtered to names ending in ".backup"). */
data class RouterBackupFile(
    val name: String,
    val sizeBytes: Long = 0L,
    val time: String = ""
)

/** One row of the router's own log buffer (/log/print). */
data class RouterLogEntry(
    val id: String,
    val time: String = "",
    val topics: String = "",
    val message: String = ""
)

data class InterfaceStats(
    val name: String,
    val type: String,
    val rxByte: Long,
    val txByte: Long,
    val rxSpeedKbps: Double,
    val txSpeedKbps: Double,
    val running: Boolean = true,
    val disabled: Boolean = false
)

data class RouterStats(
    val cpuUsage: Int, // 0-100%
    val totalMemoryBytes: Long,
    val freeMemoryBytes: Long,
    val boardName: String,
    val version: String,
    val uptime: String,
    val activeHotspotUsers: Int,
    val activeUserManagerUsers: Int,
    val totalInterfaces: Int
)

data class CardPrintTemplate(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Default_Design",
    val userManagerProfile: String = "",
    val hotspotProfile: String = "",
    val columns: Int = 3,
    val rows: Int = 17,
    val autoFitA4: Boolean = true,
    val horizontalMarginMm: Float = 0f,
    val verticalMarginMm: Float = 0f,
    // Page Note
    val pageNoteEnabled: Boolean = false,
    val pageNoteColorHex: String = "#000000",
    val pageNoteX: Float = 40f,
    val pageNoteY: Float = 6f,
    val pageNoteSize: Float = 10f,
    val pageNoteText: String = "",
    // Page Numbering
    val pageNumberingEnabled: Boolean = false,
    val pageNumberingColorHex: String = "#000000",
    val pageNumberingX: Float = 0f,
    val pageNumberingY: Float = 0f,
    val pageNumberingSize: Float = 10f,
    val pageNumberingText: String = "{page}",
    // Background & Border
    val backgroundEnabled: Boolean = true,
    val backgroundPreset: String = "bg_card_100", // "bg_card_100", "bg_card_200", "bg_card_500", "custom"
    val customBackgroundPath: String = "",
    val borderEnabled: Boolean = true,
    val borderSizeMm: Float = 0.35f,
    val borderColorHex: String = "#000000",
    // User element
    val usernameEnabled: Boolean = true,
    val usernameShowLabel: Boolean = false,
    val usernameLabel: String = "اسم المستخدم",
    val usernameX: Float = 50f, // percentage or dp offset
    val usernameY: Float = 50f,
    val usernameFontSize: Float = 13f,
    val usernameColorHex: String = "#000000",
    val usernameBold: Boolean = true,
    val usernameItalic: Boolean = false,
    // Barcode element
    val barcodeEnabled: Boolean = false,
    val barcodeSize: Float = 18f,
    val barcodeWidth: Float = 18f,
    val barcodeHeight: Float = 18f,
    // Logo element
    val logoEnabled: Boolean = false,
    val logoWidth: Float = 10f,
    val logoHeight: Float = 10f,
    val logoX: Float = 4f,
    val logoY: Float = 8f,
    // Point of Sale element
    val posEnabled: Boolean = false,
    val posText: String = "نقطة البيع: المركز الرئيسي",
    val posSize: Float = 10f,
    val posColorHex: String = "#000000",
    // Batch Number element
    val batchEnabled: Boolean = false,
    val batchText: String = "الدفعة: 1",
    val batchSize: Float = 10f,
    val batchColorHex: String = "#000000",
    // Serial Number element
    val serialEnabled: Boolean = false,
    val serialSize: Float = 10f,
    val serialColorHex: String = "#000000"
)

data class TelegramBotItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val token: String,
    val chatId: String,
    val isDefault: Boolean = false,
    val isConnected: Boolean = false,
    val botUsername: String = "",
    /** True when a saved token exists but could not be decrypted (corrupt /
     *  lost Keystore key). [token] is then blank, but the stored ciphertext
     *  must not be erased by a later save — only an explicitly entered new
     *  token replaces it. Not persisted as a field; re-derived on load. */
    val tokenDecryptFailed: Boolean = false
) {
    override fun toString(): String =
        "TelegramBotItem(id=$id, name=$name, token=***, chatId=$chatId, isDefault=$isDefault)"
}

data class TelegramNotificationSettings(
    val notifyNewCardSold: Boolean = false,
    val notifyServerReboot: Boolean = false,
    val notifyHighCpu: Boolean = false,
    val notifyNewActiveUser: Boolean = false,
    val notifyDailySummary: Boolean = false
)

/** One generic tool section read: retained rows plus the real total. */
data class GenericSectionResult(
    val items: List<RouterGenericItem>,
    val totalRows: Int,
    val truncated: Boolean,
    val rowLimit: Int
)

data class RouterGenericItem(
    val id: String = "",
    val title: String,
    val subtitle: String = "",
    val status: String = "",
    val extra: String = "",
    val isEnabled: Boolean = true,
    val rawProperties: Map<String, String> = emptyMap()
)

data class MikroTikCloudInfo(
    val ddnsEnabled: Boolean = false,
    val updateTime: Boolean = false,
    val publicAddress: String = "",
    val publicAddressIpv6: String = "",
    val dnsName: String = "",
    val status: String = "",
    val warning: String = "",
    val updateInterval: String = "none"
)

data class MikroTikCloudBackup(
    val id: String = "",
    val name: String = "",
    val size: String = "",
    val downloadStatus: String = "complete",
    val time: String = "",
    val encrypted: Boolean? = null
)
