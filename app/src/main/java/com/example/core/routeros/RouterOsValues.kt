package com.example.core.routeros

/** Pure RouterOS value parsing shared by repository reads. */
object RouterOsValues {
    /**
     * RouterOS prints booleans as yes/no (older fields true/false). Anything
     * else — including a missing field — is unknown (null), never a guessed
     * true. The previous `equals("true") ?: equals("yes")` chain returned
     * false for "yes" because false is not null (B29).
     */
    fun parseBoolean(value: String?): Boolean? = when (value?.trim()?.lowercase()) {
        "yes", "true" -> true
        "no", "false" -> false
        else -> null
    }
}
