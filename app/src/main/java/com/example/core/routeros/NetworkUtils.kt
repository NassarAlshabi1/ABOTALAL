package com.example.core.routeros

import android.content.Context
import android.net.ConnectivityManager
import android.net.wifi.WifiManager
import java.io.BufferedReader
import java.io.FileReader
import java.util.Locale

object NetworkUtils {

    /**
     * Accurately detects the default Gateway IP of the connected router.
     * This is the IP used by the network admin to manage the MikroTik router
     * (e.g., 192.168.88.1 or 172.16.0.1 or 10.0.0.1), NOT the IP of the client phone.
     */
    fun getRouterGatewayIp(context: Context): String {
        // Method 1: Modern ConnectivityManager LinkProperties default route gateway
        try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val activeNetwork = cm?.activeNetwork
            if (activeNetwork != null) {
                val linkProperties = cm.getLinkProperties(activeNetwork)
                val routes = linkProperties?.routes
                val defaultRouteGateway = routes?.firstOrNull { it.isDefaultRoute && it.gateway != null }?.gateway?.hostAddress
                    ?: routes?.firstOrNull { it.gateway != null && !it.gateway?.hostAddress.isNullOrEmpty() }?.gateway?.hostAddress

                if (!defaultRouteGateway.isNullOrBlank() && isValidIpv4(defaultRouteGateway) && defaultRouteGateway != "0.0.0.0") {
                    return defaultRouteGateway
                }
            }
        } catch (_: Exception) { }

        // Fallback for devices/OEMs that omit the default gateway from LinkProperties.
        try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            @Suppress("DEPRECATION")
            val dhcpInfo = wifiManager?.dhcpInfo
            val gatewayInt = dhcpInfo?.gateway ?: 0
            if (gatewayInt != 0) {
                val gatewayIp = String.format(
                    Locale.US,
                    "%d.%d.%d.%d",
                    gatewayInt and 0xff,
                    gatewayInt shr 8 and 0xff,
                    gatewayInt shr 16 and 0xff,
                    gatewayInt shr 24 and 0xff
                )
                if (isValidIpv4(gatewayIp) && gatewayIp != "0.0.0.0") {
                    return gatewayIp
                }
            }
        } catch (_: Exception) { }

        // Method 3: Linux /proc/net/route table
        try {
            val reader = BufferedReader(FileReader("/proc/net/route"))
            reader.useLines { lines ->
                for (line in lines) {
                    val tokens = line.split("\\s+".toRegex())
                    if (tokens.size > 3 && tokens[1] == "00000000") { // Default route
                        val hexGateway = tokens[2]
                        if (hexGateway != "00000000" && hexGateway.length == 8) {
                            val b1 = hexGateway.substring(6, 8).toInt(16)
                            val b2 = hexGateway.substring(4, 6).toInt(16)
                            val b3 = hexGateway.substring(2, 4).toInt(16)
                            val b4 = hexGateway.substring(0, 2).toInt(16)
                            val ip = "$b1.$b2.$b3.$b4"
                            if (isValidIpv4(ip)) {
                                return ip
                            }
                        }
                    }
                }
            }
        } catch (_: Exception) { }

        // No gateway was detected; leave the field empty instead of guessing a router address.
        return ""
    }

    private fun isValidIpv4(ip: String): Boolean {
        val parts = ip.split(".")
        if (parts.size != 4) return false
        return parts.all {
            val num = it.toIntOrNull()
            num != null && num in 0..255
        }
    }

    /**
     * Cleans domain/host input (strips http://, https://, paths, extracts port if present).
     */
    fun cleanHost(raw: String): Pair<String, Int?> {
        // Arabic-Indic digits in an IP/host are a typing variant, not a
        // different host: normalize before any parsing or IDN step.
        var h = toAsciiDigits(raw.trim())
        var port: Int? = null
        h = h.removePrefix("http://").removePrefix("https://")
            .removePrefix("HTTP://").removePrefix("HTTPS://")
        // Drop any path/query/fragment and userinfo: identity and TLS pin
        // must key on the host alone, in one canonical form (B31).
        h = h.substringBefore("/").substringBefore("?").substringBefore("#")
        if (h.contains("@")) h = h.substringAfterLast("@")
        if (h.startsWith("[")) {
            // Bracketed IPv6, optionally :port after the bracket.
            val close = h.indexOf(']')
            if (close > 0) {
                val rest = h.substring(close + 1)
                if (rest.startsWith(":")) port = rest.substring(1).toIntOrNull()
                h = h.substring(1, close)
            }
        } else if (h.count { it == ':' } == 1) {
            val parts = h.split(":")
            h = parts[0]
            port = parts.getOrNull(1)?.toIntOrNull()
        }
        // Bare IPv6 (several colons) keeps the whole address, no port guess.
        h = h.trim().trimEnd('.').lowercase()
        if (h.isNotEmpty() && !h.contains(':')) {
            h = runCatching { java.net.IDN.toASCII(h) }.getOrDefault(h)
        }
        return Pair(h, port?.takeIf { it in 1..65535 })
    }

    /**
     * Shape validation for a [cleanHost] result; null when acceptable,
     * Arabic explanation otherwise. Without it a typo like 192.168..
     * or 192.168.1.999 went to DNS and surfaced as a raw English
     * resolver error hinting at the api service. Rules: digits-and-
     * dots input must be strict IPv4 (four 0-255 parts, no leading
     * zeros); otherwise a hostname of [a-z0-9-] labels (single LAN
     * label allowed, numeric TLD rejected); IPv6 kept permissive.
     */
    fun validateHost(host: String): String? {
        val h = host.trim()
        if (h.isEmpty()) return "أدخل عنوان الراوتر أولاً."
        if (h.contains(':')) {
            val validChars = h.all {
                it.isDigit() || it in 'a'..'f' || it in 'A'..'F' ||
                    it == ':' || it == '.'
            }
            val doubleColons = h.split("::").size - 1
            val valid = validChars && doubleColons <= 1 &&
                !h.contains(":::") &&
                (!h.startsWith(":") || h.startsWith("::")) &&
                (!h.endsWith(":") || h.endsWith("::"))
            return if (valid) null else "صيغة عنوان IPv6 غير صحيحة: $h"
        }
        if (h.all { it.isDigit() || it == '.' }) {
            val parts = h.split(".")
            val valid = parts.size == 4 && parts.all { part ->
                part.isNotEmpty() && part.length <= 3 &&
                    (part.length == 1 || !part.startsWith("0")) &&
                    (part.toIntOrNull() ?: -1) in 0..255
            }
            return if (valid) null
            else "صيغة عنوان IP غير صحيحة: $h — اكتبه أربعة أجزاء مثل 192.168.88.1، أو اسم مضيف كاملاً."
        }
        if (h.length > 253) return "اسم المضيف طويل جداً."
        val labels = h.split(".")
        val valid = labels.all { label ->
            label.length in 1..63 &&
                label.all { it in 'a'..'z' || it.isDigit() || it == '-' } &&
                !label.startsWith("-") && !label.endsWith("-")
        } && labels.last().any { it in 'a'..'z' || it == '-' }
        return if (valid) null
        else "صيغة اسم المضيف غير صحيحة: $h — حروف وأرقام وشرطات ونقاط فقط، بلا مسافات أو أجزاء فارغة."
    }

    /**
     * Converts any Arabic-Indic (٠-٩) or Persian (۰-۹) digits to standard ASCII digits (0-9).
     * Essential for network device compatibility, MikroTik RouterOS usernames, and voucher codes.
     */
    fun toAsciiDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '٠'..'٩' -> sb.append((ch - '٠' + '0'.code).toChar())
                in '۰'..'۹' -> sb.append((ch - '۰' + '0'.code).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }
}

fun String.toAsciiDigits(): String = NetworkUtils.toAsciiDigits(this)
