package com.example.domain.cards

/**
 * Shape-only sample for the live generation preview. The sample is
 * deliberately not a plausible credential (repeating pattern characters and
 * masked password), so a screenshot can never be mistaken for — or sold as —
 * a real card. Real names/passwords exist only after router creation.
 */
object SampleCardPreview {

    data class Sample(val username: String, val passwordDisplay: String)

    fun sample(
        prefix: String,
        suffix: String,
        totalLength: Int,
        namePattern: String,
        cardType: String,
    ): Sample {
        val coreLength = (totalLength - prefix.length - suffix.length)
            .coerceAtLeast(CredentialStrength.UM_MIN_CORE_LENGTH)
        val unit = when (namePattern) {
            "ارقام فقط" -> "1234567890"
            "احرف صغيرة فقط" -> "abcdefghij"
            "احرف كبيرة فقط" -> "ABCDEFGHIJ"
            else -> "aB3xY7kM9p"
        }
        val core = buildString {
            while (length < coreLength) append(unit)
        }.take(coreLength)
        val username = prefix + core + suffix
        val password = when (cardType) {
            CredentialStrength.UM_CARD_TYPE_EMPTY -> ""
            CredentialStrength.UM_CARD_TYPE_SAME_AS_USERNAME -> username
            CredentialStrength.UM_CARD_TYPE_FOUR_DIGIT -> "••••"
            CredentialStrength.UM_CARD_TYPE_SEPARATE ->
                "•".repeat(CredentialStrength.SEPARATE_PASSWORD_LENGTH)
            else -> "•".repeat(CredentialStrength.COMBINED_PASSWORD_LENGTH)
        }
        return Sample(username, password)
    }
}
