package com.example.core.routeros

/** Pure input validation for RouterOS tool/search parameters (B37).
 *  Binary API prevents injecting separate sentences, but a value can still
 *  abuse its own argument semantics (query operators, path traversal). */
object RouterOsInputValidation {
    /** Returns an Arabic error, or null when [query] is a safe literal search. */
    fun searchQueryError(query: String): String? {
        val q = query.trim()
        if (q.isEmpty()) return "أدخل نص البحث أولاً"
        if (q.length > 64) return "نص البحث طويل جداً (الحد 64 محرفاً)"
        if (q.any { it in "?~=<>&|!\"'\\;`\$" || it.isISOControl() }) {
            return "نص البحث يحتوي محارف مشغلات استعلام RouterOS؛ ابحث بنص حرفي فقط"
        }
        return null
    }

    fun pingTargetError(target: String, count: Int): String? {
        val t = target.trim()
        if (t.isEmpty()) return "أدخل عنوان الهدف أولاً"
        if (count !in 1..20) return "عدد محاولات Ping يجب أن يكون بين 1 و20"
        val hostPattern = Regex("^[A-Za-z0-9]([A-Za-z0-9.-]*[A-Za-z0-9])?$")
        val ipv6Pattern = Regex("^[0-9A-Fa-f:]+$")
        if (!hostPattern.matches(t) && !(t.contains(':') && ipv6Pattern.matches(t))) {
            return "هدف Ping غير صالح؛ أدخل IP أو اسم مضيف فقط"
        }
        return null
    }

    fun htmlDirectoryError(dirName: String): String? {
        val d = dirName.trim()
        if (d.isEmpty()) return "أدخل اسم مجلد صفحة الهوتسبوت"
        if (d.length > 64 || d.contains("..") || d.startsWith("/") || d.startsWith("\\")) {
            return "اسم المجلد غير صالح"
        }
        if (!Regex("^[A-Za-z0-9][A-Za-z0-9._/-]*$").matches(d)) {
            return "اسم المجلد يقبل أحرفاً وأرقاماً و . _ - / فقط"
        }
        return null
    }
}
