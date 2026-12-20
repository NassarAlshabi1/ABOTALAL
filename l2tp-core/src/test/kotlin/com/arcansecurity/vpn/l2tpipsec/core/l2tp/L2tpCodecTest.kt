package com.arcansecurity.vpn.l2tpipsec.core.l2tp

import com.arcansecurity.vpn.l2tpipsec.core.util.Bytes
import com.arcansecurity.vpn.l2tpipsec.core.util.ProtocolException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** RFC 2661 sections 3.1 and 4.1: L2TPv2 headers and AVPs. */
class L2tpCodecTest {

    @Test
    fun controlMessageRoundTrip() {
        val avps = listOf(
            L2tpAvp.u16(L2tpAvpType.MessageType, L2tpMessageType.SCCRQ.code),
            L2tpAvp.u16(L2tpAvpType.AssignedTunnelId, 0x1234),
            L2tpAvp.u32(L2tpAvpType.FramingCapabilities, 3),
        )
        val message = L2tpCodec.encodeControl(
            tunnelId = 0, sessionId = 0, ns = 5, nr = 9, avps = avps,
        )
        val (header, payloadOffset) = L2tpCodec.parseHeader(message)
        assertTrue(header.isControl)
        assertTrue(header.hasLength)
        assertTrue(header.hasSequence)
        assertEquals(2, header.version)
        assertEquals(message.size, header.length)
        assertEquals(5, header.ns)
        assertEquals(9, header.nr)
        assertEquals(header.headerSize, payloadOffset)

        val parsed = L2tpCodec.parseAvps(message, payloadOffset, header.payloadLength)
        assertEquals(avps.size, parsed.size)
        for (i in avps.indices) assertEquals(avps[i], parsed[i])
        assertEquals(L2tpMessageType.SCCRQ.code, parsed[0].asU16())
        assertEquals(0x1234, parsed[1].asU16())
        assertEquals(3L, parsed[2].asU32())
    }

    @Test
    fun zlbIsControlMessageWithNoAvps() {
        // RFC 2661 section 5.8: a zero-length body control message is a pure acknowledgement.
        val message = L2tpCodec.encodeControl(tunnelId = 7, sessionId = 0, ns = 1, nr = 2, avps = emptyList())
        val (header, payloadOffset) = L2tpCodec.parseHeader(message)
        assertEquals(0, header.payloadLength)
        assertTrue(L2tpCodec.parseAvps(message, payloadOffset, 0).isEmpty())
    }

    @Test
    fun dataMessageRoundTripWithAndWithoutLength() {
        val payload = Bytes.fromHex("ff03c02101010004")
        for (includeLength in booleanArrayOf(true, false)) {
            val message = L2tpCodec.encodeData(0x00aa, 0x00bb, payload, includeLength = includeLength)
            val (header, payloadOffset) = L2tpCodec.parseHeader(message)
            assertFalse(header.isControl)
            assertEquals(includeLength, header.hasLength)
            assertFalse(header.hasSequence)
            assertEquals(0x00aa, header.tunnelId)
            assertEquals(0x00bb, header.sessionId)
            assertEquals(payload.size, header.payloadLength)
            assertArrayEquals(payload, message.copyOfRange(payloadOffset, payloadOffset + payload.size))
        }
    }

    @Test
    fun encodeDataIntoMatchesEncodeData() {
        val payload = Bytes.fromHex("00214500001c")
        val direct = L2tpCodec.encodeData(3, 4, payload)
        val buffer = ByteArray(64)
        val written = L2tpCodec.encodeDataInto(buffer, 10, 3, 4, payload, 0, payload.size, true)
        assertEquals(direct.size, written)
        assertArrayEquals(direct, buffer.copyOfRange(10, 10 + written))
    }

    @Test
    fun wrongVersionIsRejected() {
        val message = L2tpCodec.encodeData(1, 1, byteArrayOf(1, 2, 3))
        message[1] = 3 // version field: L2TPv3 is a different protocol (RFC 3931)
        assertThrows(ProtocolException::class.java) { L2tpCodec.parseHeader(message) }
    }

    @Test
    fun controlMessageWithoutLengthOrSequenceIsRejected() {
        // T bit set, L and S clear, version 2; then tunnel/session ids.
        val message = byteArrayOf(0x80.toByte(), 0x02, 0, 1, 0, 0)
        assertThrows(ProtocolException::class.java) { L2tpCodec.parseHeader(message) }
    }

    @Test
    fun truncatedPacketsAreRejected() {
        val message = L2tpCodec.encodeControl(
            1, 1, 0, 0,
            listOf(L2tpAvp.u16(L2tpAvpType.MessageType, L2tpMessageType.HELLO.code)),
        )
        assertThrows(ProtocolException::class.java) {
            L2tpCodec.parseHeader(message.copyOf(message.size - 3))
        }
        assertThrows(ProtocolException::class.java) { L2tpCodec.parseHeader(byteArrayOf(0x40)) }
        assertThrows(ProtocolException::class.java) { L2tpCodec.parseHeader(ByteArray(0)) }
    }

    @Test
    fun declaredLengthShorterThanHeaderIsRejected() {
        val message = L2tpCodec.encodeData(1, 1, byteArrayOf(9, 9, 9))
        message[2] = 0
        message[3] = 4 // declares 4 bytes, header alone is 8
        assertThrows(ProtocolException::class.java) { L2tpCodec.parseHeader(message) }
    }

    @Test
    fun avpLengthBelowHeaderIsRejected() {
        // M bit + length 5, below the 6-byte AVP header.
        val avps = byteArrayOf(0x80.toByte(), 0x05, 0, 0, 0)
        assertThrows(ProtocolException::class.java) { L2tpCodec.parseAvps(avps, 0, avps.size) }
    }

    @Test
    fun avpLengthOverrunningMessageIsRejected() {
        val encoded = L2tpCodec.encodeAvps(
            listOf(L2tpAvp.u16(L2tpAvpType.AssignedSessionId, 42)),
        )
        assertThrows(ProtocolException::class.java) {
            L2tpCodec.parseAvps(encoded, 0, encoded.size - 1)
        }
    }

    @Test
    fun oversizedAvpCannotBeEncoded() {
        val huge = L2tpAvp(
            mandatory = true,
            hidden = false,
            vendorId = 0,
            type = L2tpAvpType.HostName.code,
            value = ByteArray(L2tpAvp.MAX_ENCODED_SIZE),
        )
        assertThrows(IllegalArgumentException::class.java) { L2tpCodec.encodeAvps(listOf(huge)) }
    }

    @Test
    fun tunnelAuthChallengeResponseIsMd5OfTypeSecretChallenge() {
        // RFC 2661 section 5.1.1, checked against an independently computed MD5 in the test.
        val challenge = Bytes.fromHex("00112233445566778899aabbccddeeff")
        val expected = java.security.MessageDigest.getInstance("MD5").apply {
            update(byteArrayOf(L2tpMessageType.SCCCN.code.toByte()))
            update("secret".toByteArray(Charsets.UTF_8))
            update(challenge)
        }.digest()
        assertArrayEquals(
            expected,
            L2tpAuth.challengeResponse(L2tpMessageType.SCCCN, "secret", challenge),
        )
    }
}
