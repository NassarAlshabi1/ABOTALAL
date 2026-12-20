package com.arcansecurity.vpn.l2tpipsec.core.crypto

import com.arcansecurity.vpn.l2tpipsec.core.util.Bytes
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PrfTest {

    @Test
    fun hmacSha1MatchesRfc2202() {
        val prf = Prf(IkeHash.SHA1)
        // RFC 2202 section 3, test case 1: key 0x0b x20, data "Hi There".
        assertEquals(
            "b617318655057264e28bc0b6fb378c8ef146be00",
            Bytes.toHex(prf.mac(ByteArray(20) { 0x0b }, "Hi There".toByteArray(Charsets.US_ASCII))),
        )
        // RFC 2202 section 3, test case 3: key 0xaa x20, data 0xdd x50.
        assertEquals(
            "125d7342b9ac11cd91a39af48aa17b4f63f175d3",
            Bytes.toHex(prf.mac(ByteArray(20) { 0xaa.toByte() }, ByteArray(50) { 0xdd.toByte() })),
        )
        // RFC 2202 section 3, test case 6: key 0xaa x80 (longer than the block size).
        assertEquals(
            "aa4ae5e15272d00e95705637ce8a3b55ed402112",
            Bytes.toHex(
                prf.mac(
                    ByteArray(80) { 0xaa.toByte() },
                    "Test Using Larger Than Block-Size Key - Hash Key First"
                        .toByteArray(Charsets.US_ASCII),
                ),
            ),
        )
    }

    @Test
    fun hmacMd5MatchesRfc2202() {
        val prf = Prf(IkeHash.MD5)
        // RFC 2202 section 2, test case 1: key 0x0b x16, data "Hi There".
        assertEquals(
            "9294727a3638bb1c13f48ef8158bfc9d",
            Bytes.toHex(prf.mac(ByteArray(16) { 0x0b }, "Hi There".toByteArray(Charsets.US_ASCII))),
        )
        // RFC 2202 section 2, test case 3: key 0xaa x16, data 0xdd x50.
        assertEquals(
            "56be34521d144c88dbb8c733f0e8b3f6",
            Bytes.toHex(prf.mac(ByteArray(16) { 0xaa.toByte() }, ByteArray(50) { 0xdd.toByte() })),
        )
    }

    @Test
    fun macConcatenatesPartsInOrder() {
        val prf = Prf(IkeHash.SHA2_256)
        val key = Bytes.fromHex("00112233445566778899aabbccddeeff")
        assertArrayEquals(
            prf.mac(key, "abcdef".toByteArray(Charsets.US_ASCII)),
            prf.mac(
                key,
                "abc".toByteArray(Charsets.US_ASCII),
                "def".toByteArray(Charsets.US_ASCII),
            ),
        )
    }

    @Test
    fun digestMatchesFips180Vector() {
        // FIPS 180-1 example: SHA-1("abc").
        assertEquals(
            "a9993e364706816aba3e25717850c26c9cd0d89d",
            Bytes.toHex(Prf(IkeHash.SHA1).digest("abc".toByteArray(Charsets.US_ASCII))),
        )
    }

    @Test
    fun expandFollowsRfc2409KeyExpansion() {
        // RFC 2409 section 5.5: K1 = prf(key, seed), K2 = prf(key, K1 | seed), and so on.
        val prf = Prf(IkeHash.SHA1)
        val key = Bytes.fromHex("0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b")
        val seed = "seed".toByteArray(Charsets.US_ASCII)
        val k1 = prf.mac(key, seed)
        val k2 = prf.mac(key, k1, seed)
        val k3 = prf.mac(key, k2, seed)
        assertArrayEquals(k1, prf.expand(key, seed, k1.size))
        assertArrayEquals(
            Bytes.concat(k1, k2, k3).copyOf(50),
            prf.expand(key, seed, 50),
        )
        assertEquals(0, prf.expand(key, seed, 0).size)
        assertEquals(7, prf.expand(key, seed, 7).size)
    }

    @Test
    fun emptyKeyAndNegativeLengthAreRejected() {
        val prf = Prf(IkeHash.SHA1)
        assertThrows(IllegalArgumentException::class.java) {
            prf.mac(ByteArray(0), byteArrayOf(1))
        }
        assertThrows(IllegalArgumentException::class.java) {
            prf.expand(byteArrayOf(1), byteArrayOf(2), -1)
        }
    }

    @Test
    fun outputBytesMatchHash() {
        assertEquals(16, Prf(IkeHash.MD5).outputBytes)
        assertEquals(20, Prf(IkeHash.SHA1).outputBytes)
        assertEquals(32, Prf(IkeHash.SHA2_256).outputBytes)
        assertEquals(64, Prf(IkeHash.SHA2_512).outputBytes)
    }
}
