package com.arcansecurity.vpn.l2tpipsec.core.ppp

import com.arcansecurity.vpn.l2tpipsec.core.util.Bytes
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class MsChapV2Test {

    // Worked example from RFC 2759, section 9.2: user "User", password "clientPass".
    private val authenticatorChallenge = Bytes.fromHex("5b5d7c7d7b3f2f3e3c2c602132262628")
    private val peerChallenge = Bytes.fromHex("21402324255e262a28295f2b3a337c7e")
    private val userName = "User"
    private val password = "clientPass"

    @Test
    fun challengeHashMatchesRfc2759() {
        // RFC 2759 section 9.2, ChallengeHash output.
        assertEquals(
            "d02e4386bce91226",
            Bytes.toHex(MsChapV2.challengeHash(peerChallenge, authenticatorChallenge, userName)),
        )
    }

    @Test
    fun ntResponseMatchesRfc2759() {
        // RFC 2759 section 9.2, GenerateNTResponse output.
        assertEquals(
            "82309ecd8d708b5ea08faa3981cd83544233114a3d85d6df",
            Bytes.toHex(
                MsChapV2.generateNtResponse(authenticatorChallenge, peerChallenge, userName, password),
            ),
        )
    }

    @Test
    fun authenticatorResponseMatchesRfc2759() {
        // RFC 2759 section 9.2, GenerateAuthenticatorResponse output (the S= value).
        val ntResponse = Bytes.fromHex("82309ecd8d708b5ea08faa3981cd83544233114a3d85d6df")
        assertEquals(
            "S=407A5589115FD0D6209F510FE9C04566932CDA56",
            MsChapV2.generateAuthenticatorResponse(
                password, ntResponse, peerChallenge, authenticatorChallenge, userName,
            ),
        )
    }

    @Test
    fun emptyPasswordHashIsMd4OfEmptyString() {
        // RFC 2759 section 8.4 over zero UTF-16LE bytes is MD4("") from RFC 1320 Appendix A.5.
        assertEquals(
            "31d6cfe0d16ae931b73c59d7e0c089c0",
            Bytes.toHex(MsChapV2.ntPasswordHash("")),
        )
    }

    @Test
    fun desKeyExpansionSetsOddParity() {
        // RFC 2759 section 8.6: the low bit of every expanded key byte is the parity bit.
        val key = MsChapV2.expandDesKey(Bytes.fromHex("0123456789abcdef"), 0)
        assertEquals(8, key.size)
        for (b in key) {
            assertEquals(1, Integer.bitCount(b.toInt() and 0xFF) and 1)
        }
        // The seven significant bits of each input byte survive the expansion, in order.
        assertEquals(0x00, key[0].toInt() and 0xFE)
        assertTrue(key[7].toInt() and 0xFE != 0)
    }

    @Test
    fun wrongSizedInputsAreRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            MsChapV2.challengeHash(ByteArray(15), authenticatorChallenge, userName)
        }
        assertThrows(IllegalArgumentException::class.java) {
            MsChapV2.challengeHash(peerChallenge, ByteArray(17), userName)
        }
        assertThrows(IllegalArgumentException::class.java) {
            MsChapV2.challengeResponse(ByteArray(7), ByteArray(16))
        }
        assertThrows(IllegalArgumentException::class.java) {
            MsChapV2.challengeResponse(ByteArray(8), ByteArray(15))
        }
        assertThrows(IllegalArgumentException::class.java) {
            MsChapV2.generateAuthenticatorResponse(
                password, ByteArray(23), peerChallenge, authenticatorChallenge, userName,
            )
        }
    }

    @Test
    fun challengeResponseIsDeterministicAnd24Bytes() {
        val challenge = Bytes.fromHex("d02e4386bce91226")
        val hash = MsChapV2.ntPasswordHash(password)
        val first = MsChapV2.challengeResponse(challenge, hash)
        assertEquals(24, first.size)
        assertArrayEquals(first, MsChapV2.challengeResponse(challenge, hash))
    }
}
