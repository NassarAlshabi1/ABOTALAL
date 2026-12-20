package com.arcansecurity.vpn.l2tpipsec.core.ppp

import com.arcansecurity.vpn.l2tpipsec.core.util.Bytes
import com.arcansecurity.vpn.l2tpipsec.core.util.ProtocolException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/** RFC 1661 sections 5-6 and RFC 2661 section 5.4: PPP frames and control packets. */
class PppCodecTest {

    @Test
    fun frameRoundTripWithAddressControl() {
        val payload = Bytes.fromHex("01010010")
        val frame = PppFrame.encode(PppProtocol.LCP, payload)
        assertArrayEquals(Bytes.fromHex("ff03c02101010010"), frame)
        val parsed = PppFrame.parse(frame)
        assertEquals(PppProtocol.LCP, parsed.protocol)
        assertEquals(4, parsed.payloadOffset)
        assertArrayEquals(
            payload,
            frame.copyOfRange(parsed.payloadOffset, parsed.payloadOffset + parsed.payloadLength),
        )
    }

    @Test
    fun frameWithoutAddressControlParses() {
        val frame = PppFrame.encode(PppProtocol.IPV4, byteArrayOf(0x45), withAddressControl = false)
        assertArrayEquals(Bytes.fromHex("002145"), frame)
        val parsed = PppFrame.parse(frame)
        assertEquals(PppProtocol.IPV4, parsed.protocol)
        assertEquals(2, parsed.payloadOffset)
        assertEquals(1, parsed.payloadLength)
    }

    @Test
    fun compressedProtocolFieldParses() {
        // RFC 1661 section 6.5: PFC leaves the single odd low-order byte (0x21 for IPv4).
        val parsed = PppFrame.parse(Bytes.fromHex("214500001c"))
        assertEquals(PppProtocol.IPV4, parsed.protocol)
        assertEquals(1, parsed.payloadOffset)
    }

    @Test
    fun frameAtOffsetParses() {
        val buffer = Bytes.concat(byteArrayOf(9, 9, 9), PppFrame.encode(PppProtocol.IPCP, byteArrayOf(1)))
        val parsed = PppFrame.parse(buffer, offset = 3, length = buffer.size - 3)
        assertEquals(PppProtocol.IPCP, parsed.protocol)
        assertEquals(3 + 4, parsed.payloadOffset)
    }

    @Test
    fun malformedFramesAreRejected() {
        assertThrows(ProtocolException::class.java) { PppFrame.parse(ByteArray(0)) }
        assertThrows(ProtocolException::class.java) { PppFrame.parse(Bytes.fromHex("ff03")) }
        // Even first byte promises a second protocol byte that never arrives.
        assertThrows(ProtocolException::class.java) { PppFrame.parse(Bytes.fromHex("c0")) }
        assertThrows(ProtocolException::class.java) {
            PppFrame.parse(byteArrayOf(1, 2), offset = 1, length = 5)
        }
    }

    @Test
    fun controlPacketRoundTripWithOptions() {
        val options = listOf(
            PppOption(1, Bytes.fromHex("05dc")), // MRU 1500
            PppOption(5, Bytes.fromHex("01020304")), // magic number
        )
        val packet = PppControlPacket.ofOptions(PppCode.CONFIGURE_REQUEST, 0x2a, options)
        val parsed = PppControlPacket.parse(packet.encode())
        assertEquals(PppCode.CONFIGURE_REQUEST, parsed.code)
        assertEquals(0x2a, parsed.identifier)
        assertEquals(options, parsed.options())
    }

    @Test
    fun controlPacketIgnoresTrailingPadding() {
        // RFC 1661 section 5.1: bytes past the declared length are padding and are ignored.
        val packet = PppControlPacket(PppCode.ECHO_REQUEST, 3, Bytes.fromHex("aabb"))
        val padded = Bytes.concat(packet.encode(), byteArrayOf(0, 0, 0))
        val parsed = PppControlPacket.parse(padded)
        assertArrayEquals(Bytes.fromHex("aabb"), parsed.data)
    }

    @Test
    fun malformedControlPacketsAreRejected() {
        assertThrows(ProtocolException::class.java) {
            PppControlPacket.parse(Bytes.fromHex("0101"))
        }
        // Declared length below the 4-byte header.
        assertThrows(ProtocolException::class.java) {
            PppControlPacket.parse(Bytes.fromHex("01010003"))
        }
        // Declared length beyond the bytes present.
        assertThrows(ProtocolException::class.java) {
            PppControlPacket.parse(Bytes.fromHex("01010010aabb"))
        }
    }

    @Test
    fun malformedOptionsAreRejected() {
        // Option length 1 does not cover type+length themselves (RFC 1661 section 6).
        val badLength = PppControlPacket(PppCode.CONFIGURE_REQUEST, 1, Bytes.fromHex("0101"))
        assertThrows(ProtocolException::class.java) { badLength.options() }
        // Option announces 10 bytes, carries 2.
        val overrun = PppControlPacket(PppCode.CONFIGURE_REQUEST, 1, Bytes.fromHex("010aaabb"))
        assertThrows(ProtocolException::class.java) { overrun.options() }
        // Lone type byte with no length.
        val truncated = PppControlPacket(PppCode.CONFIGURE_REQUEST, 1, Bytes.fromHex("01"))
        assertThrows(ProtocolException::class.java) { truncated.options() }
    }
}
