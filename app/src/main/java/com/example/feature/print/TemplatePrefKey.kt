package com.example.feature.print


/**
 * Collision-free SharedPreferences key prefix for a card-template name.
 *
 * The old sanitiser replaced every character outside `[A-Za-z0-9_-]` with
 * `_`, so every Arabic letter became an underscore: «تصميم أزرق» and
 * «تصميم أحمر» (same length) shared one key prefix and silently overwrote
 * each other's saved template (audit P-01).
 *
 * The new key is `tpl_v2_<hex>_<slug>` where `<hex>` is the full UTF-8
 * byte sequence of the trimmed name in hex — injective for every name,
 * Arabic included, and reversible — and `<slug>` is a short readable ASCII
 * hint for debugging (or `tpl` when the name has no ASCII letters). The hex
 * segment comes first and is `_`-terminated, so `encode(name) + "_"` can
 * never prefix-match another template's keys: a different name has a
 * different hex segment before the first `_` after the prefix, which makes
 * prefix deletion exact.
 *
 * Android-free so the encoding is unit testable on the JVM.
 */
object TemplatePrefKey {

    private const val PREFIX = "tpl_v2_"
    private const val MAX_SLUG_CHARS = 24

    /** New collision-free key prefix for [name] (without the `_suffix`). */
    fun encode(name: String): String {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return PREFIX + "empty"
        val hex = trimmed.toByteArray(Charsets.UTF_8)
            .joinToString("") { byte -> "%02x".format(byte.toInt() and 0xFF) }
        val slug = trimmed
            .map { ch -> if (ch.isAsciiSlugChar()) ch else '_' }
            .joinToString("")
            .trim('_')
            .take(MAX_SLUG_CHARS)
            .trimEnd('_')
            .ifEmpty { "tpl" }
        return PREFIX + hex + "_" + slug
    }

    /**
     * The pre-fix sanitised prefix, kept only so saved templates under the
     * old keys can be found and migrated instead of being lost. Never use
     * it for new writes: distinct Arabic names collide under it.
     */
    fun legacyKey(name: String): String =
        name.trim().replace(Regex("[^A-Za-z0-9_-]"), "_")

    /** True when [name] would have collided with [other] under the old key. */
    fun legacyCollides(name: String, other: String): Boolean =
        name.trim() != other.trim() && legacyKey(name) == legacyKey(other)

    private fun Char.isAsciiSlugChar(): Boolean =
        this in 'A'..'Z' || this in 'a'..'z' || this in '0'..'9' || this == '-'
}
