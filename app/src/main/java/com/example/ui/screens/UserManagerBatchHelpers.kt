package com.example.ui.screens

import com.example.core.routeros.toAsciiDigits
import com.example.domain.cards.CardCreationOptions
import com.example.domain.cards.CredentialStrength

// -------------------------------------------------------------
// Generator Helpers — card codes use a cryptographically secure
// SecureRandom so voucher credentials cannot be predicted.
// -------------------------------------------------------------
internal val secureRandom = java.security.SecureRandom()

internal fun cardCodeCharacterPool(pattern: String, excludedChars: Set<Char>): String =
    if (pattern == CardCreationOptions.UM_NAME_PATTERN_MIXED) {
        CardCreationOptions.pool(
            CardCreationOptions.CharSetKind.MIXED, excludedChars
        )
    } else {
        CredentialStrength.umUsernamePool(pattern, excludedChars)
    }

internal fun generateCardCode(
    prefix: String,
    suffix: String,
    length: Int,
    pattern: String,
    excludedChars: Set<Char>
): String {
    val cleanPrefix = prefix.toAsciiDigits()
    val cleanSuffix = suffix.toAsciiDigits()
    val allowedLength = (length - cleanPrefix.length - cleanSuffix.length)
        .coerceAtLeast(CredentialStrength.UM_MIN_CORE_LENGTH)
    val pool = cardCodeCharacterPool(pattern, excludedChars)
    require(pool.isNotEmpty()) { "No available username characters" }
    val core = (1..allowedLength).map { pool[secureRandom.nextInt(pool.length)] }.joinToString("")
    return "$cleanPrefix$core$cleanSuffix"
}

internal fun generateRandomAlphaNumeric(length: Int, excludedChars: Set<Char>): String =
    generateRandomFromPool(
        CredentialStrength.ALPHANUMERIC_POOL.filter { it !in excludedChars },
        length
    )

/** Uniform SecureRandom string over [pool]; leading zeros are kept. */
internal fun generateRandomFromPool(pool: String, length: Int): String {
    require(pool.isNotEmpty()) { "No available password characters" }
    require(length > 0) { "Password length must be positive" }
    return (1..length).map { pool[secureRandom.nextInt(pool.length)] }.joinToString("")
}

/** Detailed result of parsing pasted import rows. */
internal data class ImportedBatchParse(
    val users: List<Pair<String, String>>,
    /** Lines with a username but no password field: imported as EMPTY
     *  password only after explicit confirmation, never user=password. */
    val bareUsernames: List<String>,
    val duplicateUsernames: List<String>,
    /** Named invalid lines (username + reason), never silently dropped. */
    val invalidLines: List<String>,
)

/**
 * Parses imported batch rows (`username,password`).
 *
 * RouterOS v6 exports User Manager rows as username,password. Accept
 * comma/semicolon/tab separators, tolerate a UTF-8 BOM and quoted values,
 * and split only once so passwords may contain spaces.
 *
 * Empty-password contract: an explicit separator with a blank password
 * field (`username,`), our own export marker «بدون كلمة مرور», AND a bare
 * username with no separator all mean an intentionally empty password.
 * The bare form used to silently become user=password; it is now reported
 * in [ImportedBatchParse.bareUsernames] so the UI confirms it explicitly.
 * Duplicates and invalid lines are named, never silently dropped.
 */
internal fun parseImportedBatchUsersDetailed(rawText: String): ImportedBatchParse {
    val users = mutableListOf<Pair<String, String>>()
    val bare = mutableListOf<String>()
    val duplicates = mutableListOf<String>()
    val invalid = mutableListOf<String>()
    val seen = mutableSetOf<String>()
    rawText.lineSequence().forEach { rawLine ->
        val line = rawLine.trim().removePrefix("\uFEFF")
        if (line.isBlank() || line.startsWith("#")) return@forEach
        val hasSeparator = line.any { it == ',' || it == ';' || it == '\t' }
        val fields = if (hasSeparator) {
            line.split(Regex("[,;\\t]"), limit = 2)
        } else {
            line.split(Regex("\\s+"), limit = 2)
        }
        val username = fields.getOrNull(0)?.trim()?.trim('"', '\'').orEmpty()
        if (username.isBlank() || username.equals("username", ignoreCase = true)) {
            return@forEach
        }
        val rawPassword = fields.getOrNull(1)?.trim()?.trim('"', '\'')
        val isBare = !hasSeparator && rawPassword.isNullOrEmpty()
        val password = when {
            rawPassword == CredentialStrength.EMPTY_PASSWORD_DISPLAY ||
                rawPassword == "بدون كلمة سر" -> ""
            rawPassword.isNullOrEmpty() -> ""
            else -> rawPassword
        }
        when {
            username.any { it.isWhitespace() || it.isISOControl() } ->
                invalid += "$username: اسم المستخدم يحتوي مسافة أو حرف تحكم"
            username.length > 64 ->
                invalid += "$username: اسم المستخدم أطول من 64 حرفاً"
            password.length > 64 ->
                invalid += "$username: كلمة المرور أطول من 64 حرفاً"
            password.any { it.isISOControl() } ->
                invalid += "$username: كلمة المرور تحتوي حرف تحكم"
            password.isNotEmpty() && password.isBlank() ->
                invalid += "$username: كلمة المرور مسافات فقط"
            !seen.add(username) -> duplicates += username
            else -> {
                users += username to password
                if (isBare) bare += username
            }
        }
    }
    return ImportedBatchParse(users, bare, duplicates, invalid)
}

internal fun parseImportedBatchUsers(rawText: String): List<Pair<String, String>> =
    parseImportedBatchUsersDetailed(rawText).users
