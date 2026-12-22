package com.example.ui.components

/**
 * Central length caps for raw text fields. Caps stop a pasted megabyte from
 * reaching state, the router, or a printed card, while staying far above any
 * legitimate value for each field kind.
 */
object FieldLimits {
    const val SEARCH = 128
    const val NAME = 128
    const val HOST = 253
    const val USERNAME = 64
    const val SECRET = 512
    const val NOTE = 500
    const val PREFIX = 32
    const val NUMERIC = 12
    const val IMPORT_TEXT = 200_000
}

/** Returns at most [max] characters; negative caps are treated as zero. */
fun String.capped(max: Int): String = if (length <= max) this else take(max.coerceAtLeast(0))
