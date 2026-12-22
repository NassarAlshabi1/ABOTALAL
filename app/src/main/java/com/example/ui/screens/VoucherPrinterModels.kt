package com.example.ui.screens

import androidx.compose.runtime.saveable.Saver
import com.example.domain.cards.CardCreationOptions
import com.example.feature.print.VoucherHtmlTemplate
import com.example.feature.print.VoucherRenderer

// Prevent accidental multi-thousand-card generations that would freeze the UI
// and saturate the router. The preview is additionally capped below.
internal const val MAX_VOUCHERS_PER_BATCH = 500
internal const val MAX_PREVIEW_VOUCHERS = 120

enum class VoucherMode {
    HOTSPOT,
    USER_MANAGER
}

/** Enum state survives rotation/process death by name, never by ordinal. */
internal inline fun <reified T : Enum<T>> enumSaver(): Saver<T, String> =
    Saver(save = { it.name }, restore = { name -> enumValues<T>().firstOrNull { it.name == name } })

enum class CardDesignTheme {
    CLASSIC_BLUE,
    ROYAL_GOLD,
    SHINY_PURPLE,
    MINIMAL_WHITE,
    CUSTOM_IMAGE
}

// Model representing cards to be generated and printed
data class TempVoucher(
    val username: String,
    val password: String,
    val profile: String,
    val securityCode: String,
    val bindOnFirstLogin: Boolean
)

/** Generation inputs the on-screen preview list was built from. */
internal data class VoucherPreviewParams(
    val mode: VoucherMode,
    val profile: String,
    val quantity: Int,
    val prefix: String,
    val suffix: String,
    val sequential: Boolean,
    val usernameLength: Int,
    val usernameKind: CardCreationOptions.CharSetKind,
    val excludedChars: Set<Char>,
    val startSeqNum: Int,
    val passwordPattern: CardCreationOptions.PasswordPattern,
    val passwordLength: Int,
    val passwordKind: CardCreationOptions.CharSetKind,
    val fixedPassword: String
)

/**
 * Immutable snapshot of one voucher batch, frozen when the operator presses
 * send: mode/profile/price/quantity/prefix/naming, the exact previewed
 * credentials, and the print template (styles, layout, renderer). Sync and
 * sending read only this snapshot, controls stay locked while it exists,
 * and print/export of the batch use its profile/price/template — changing
 * controls afterwards cannot relabel or reprice the sent batch (audit
 * G03/H3). Starting a new batch is the explicit way to unlock.
 */
internal data class VoucherBatchSnapshot(
    val mode: VoucherMode,
    val profile: String,
    val price: Int,
    val quantity: Int,
    val prefix: String,
    val suffix: String = "",
    val sequential: Boolean,
    val usernameLength: Int,
    val startSeqNum: Int,
    val passwordPattern: CardCreationOptions.PasswordPattern =
        CardCreationOptions.PasswordPattern.SAME_AS_USERNAME,
    val vouchers: List<TempVoucher>,
    val posName: String = "",
    val showPosOnCard: Boolean = false,
    val registration: CardCreationOptions.BatchRegistration =
        CardCreationOptions.BatchRegistration.NEW,
    val existingBatchId: String? = null,
    val existingBatchLabel: String = "",
    val note: String = "",
    val comment: String = "",
    val htmlStyle: VoucherHtmlTemplate.Style,
    val voucherStyle: VoucherCardStyle,
    val columns: Int,
    val limitPerPage: Int,
    val renderer: VoucherRenderer
)

