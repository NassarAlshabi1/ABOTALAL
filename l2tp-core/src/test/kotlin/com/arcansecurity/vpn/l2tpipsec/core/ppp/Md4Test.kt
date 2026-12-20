package com.arcansecurity.vpn.l2tpipsec.core.ppp

import com.arcansecurity.vpn.l2tpipsec.core.util.Bytes
import org.junit.Assert.assertEquals
import org.junit.Test

class Md4Test {

    // Test suite from RFC 1320, Appendix A.5 ("MD4 test suite").
    @Test
    fun rfc1320TestSuite() {
        val vectors = listOf(
            "" to "31d6cfe0d16ae931b73c59d7e0c089c0",
            "a" to "bde52cb31de33e46245e05fbdbd6fb24",
            "abc" to "a448017aaf21d8525fc10ae87aa6729d",
            "message digest" to "d9130a8164549fe818874806e1c7014b",
            "abcdefghijklmnopqrstuvwxyz" to "d79e1c308aa5bbcdeea8ed63df412da9",
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789" to
                "043f8582f241db351ce627e153e7f0e4",
            // 80 digits: spans two blocks, so the padding/length path is exercised.
            "12345678901234567890123456789012345678901234567890123456789012345678901234567890" to
                "e33b4ddc9c38f2199c3e7b164fcc0536",
        )
        for ((input, expected) in vectors) {
            assertEquals(
                "MD4(\"$input\")",
                expected,
                Bytes.toHex(Md4.digest(input.toByteArray(Charsets.US_ASCII))),
            )
        }
    }

    @Test
    fun digestIsAlways16Bytes() {
        for (size in intArrayOf(0, 1, 55, 56, 57, 63, 64, 65, 119, 120, 128, 1000)) {
            assertEquals(16, Md4.digest(ByteArray(size) { it.toByte() }).size)
        }
    }
}
