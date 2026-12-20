package com.arcansecurity.vpn.l2tpipsec.core.crypto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The MODP primes in [DhGroup] are transcribed by hand from RFC 2409 (groups 2 and 5) and
 * RFC 3526 (group 14); a single dropped hex digit would silently break key agreement, so the
 * bit lengths and primality are checked here as [DhGroup] promises.
 */
class PrimeSanityTest {

    @Test
    fun modpPrimesHaveExpectedBitLengths() {
        assertEquals(1024, DhGroup.MODP_1024.prime.bitLength())
        assertEquals(1536, DhGroup.MODP_1536.prime.bitLength())
        assertEquals(2048, DhGroup.MODP_2048.prime.bitLength())
        assertEquals(128, DhGroup.MODP_1024.valueBytes)
        assertEquals(192, DhGroup.MODP_1536.valueBytes)
        assertEquals(256, DhGroup.MODP_2048.valueBytes)
    }

    @Test
    fun modpPrimesAreProbablePrimes() {
        for (group in DhGroup.entries) {
            assertTrue(group.name, group.prime.isProbablePrime(10))
            assertTrue(group.name, group.prime.testBit(0))
        }
    }

    @Test
    fun groupLookupById() {
        assertEquals(DhGroup.MODP_1024, DhGroup.find(2))
        assertEquals(DhGroup.MODP_1536, DhGroup.find(5))
        assertEquals(DhGroup.MODP_2048, DhGroup.find(14))
        assertEquals(null, DhGroup.find(1))
    }
}
