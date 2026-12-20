package com.arcansecurity.vpn.l2tpipsec.core.ike

import com.arcansecurity.vpn.l2tpipsec.core.util.Bytes
import com.arcansecurity.vpn.l2tpipsec.core.util.ProtocolException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** RFC 2408 section 3: the ISAKMP header and generic payload chain. */
class IsakmpCodecTest {

    private val initiator = Bytes.fromHex("0102030405060708")
    private val responder = Bytes.fromHex("1112131415161718")

    @Test
    fun headerRoundTrip() {
        val header = IsakmpHeader(
            initiatorCookie = initiator,
            responderCookie = responder,
            nextPayload = PayloadType.SA,
            exchangeType = ExchangeType.IDENTITY_PROTECTION,
            flags = IsakmpFlags.ENCRYPTION,
            messageId = 0x01020304,
            length = 100,
        )
        val encoded = header.encode()
        assertEquals(IsakmpCodec.HEADER_SIZE, encoded.size)
        val decoded = IsakmpHeader.decode(encoded)
        assertArrayEquals(initiator, decoded.initiatorCookie)
        assertArrayEquals(responder, decoded.responderCookie)
        assertEquals(PayloadType.SA, decoded.nextPayload)
        assertEquals(ExchangeType.IDENTITY_PROTECTION, decoded.exchangeType)
        assertTrue(decoded.isEncrypted)
        assertEquals(0x01020304, decoded.messageId)
        assertEquals(100, decoded.length)
        assertEquals(IsakmpCodec.VERSION, decoded.version)
    }

    @Test
    fun truncatedHeaderIsRejected() {
        assertThrows(ProtocolException::class.java) {
            IsakmpHeader.decode(ByteArray(IsakmpCodec.HEADER_SIZE - 1))
        }
        assertThrows(ProtocolException::class.java) { IsakmpHeader.decode(ByteArray(0)) }
    }

    @Test
    fun unsupportedMajorVersionIsRejected() {
        val message = IsakmpCodec.buildMessage(
            initiator, responder, ExchangeType.IDENTITY_PROTECTION, 0, 0, emptyList(),
        )
        message[17] = 0x20 // version byte: major 2
        assertThrows(ProtocolException::class.java) { IsakmpHeader.decode(message) }
    }

    @Test
    fun payloadChainRoundTrip() {
        val payloads = listOf(
            NoncePayload(Bytes.fromHex("aabbccdd")),
            HashPayload(Bytes.fromHex("00112233445566778899aabbccddeeff00112233")),
            VendorIdPayload(Bytes.fromHex("deadbeef")),
        )
        val message = IsakmpCodec.buildMessage(
            initiator, responder, ExchangeType.QUICK_MODE, IsakmpFlags.ENCRYPTION, 7, payloads,
        )
        val header = IsakmpHeader.decode(message)
        assertEquals(message.size, header.length)
        assertEquals(PayloadType.NONCE, header.nextPayload)

        val chain = IsakmpCodec.decodeMessage(message, header)
        assertEquals(3, chain.payloads.size)
        assertArrayEquals(
            Bytes.fromHex("aabbccdd"),
            (chain.payloads[0] as NoncePayload).data,
        )
        assertArrayEquals(
            Bytes.fromHex("00112233445566778899aabbccddeeff00112233"),
            chain.find<HashPayload>()!!.data,
        )
        assertEquals(1, chain.indexOfType(PayloadType.HASH))
        // bytesAfter returns the exact received bytes of the following payloads.
        assertTrue(chain.bytesAfter(1).isNotEmpty())
        assertEquals(0, chain.bytesAfter(2).size)
    }

    @Test
    fun saProposalTransformRoundTrip() {
        val transform = TransformPayload(
            number = 1,
            transformId = TransformId.KEY_IKE,
            attributes = listOf(
                SaAttribute.tv(1, 7), // encryption algorithm: AES-CBC (RFC 2409 appendix A)
                SaAttribute.tv(2, 2), // hash algorithm: SHA-1
                SaAttribute.tv(14, 256), // key length
            ),
        )
        val sa = SaPayload(
            proposals = listOf(
                ProposalPayload(
                    number = 1,
                    protocolId = ProtocolId.ISAKMP,
                    spi = ByteArray(0),
                    transforms = listOf(transform),
                ),
            ),
        )
        val message = IsakmpCodec.buildMessage(
            initiator, responder, ExchangeType.IDENTITY_PROTECTION, 0, 0, listOf(sa),
        )
        val decoded = IsakmpCodec.decodeMessage(message).find<SaPayload>()!!
        assertEquals(Doi.IPSEC, decoded.doi)
        assertEquals(1, decoded.proposals.size)
        val decodedTransform = decoded.proposals[0].transforms.single()
        assertEquals(7, decodedTransform.intAttribute(1))
        assertEquals(2, decodedTransform.intAttribute(2))
        assertEquals(256, decodedTransform.intAttribute(14))
    }

    @Test
    fun emptyChainDecodes() {
        val message = IsakmpCodec.buildMessage(
            initiator, responder, ExchangeType.INFORMATIONAL, 0, 0, emptyList(),
        )
        val chain = IsakmpCodec.decodeMessage(message)
        assertTrue(chain.isEmpty)
        assertEquals(-1, chain.indexOfType(PayloadType.HASH))
    }

    @Test
    fun payloadLengthBelowHeaderIsRejected() {
        // One payload announcing a total length of 3, below its 4-byte generic header.
        val block = byteArrayOf(0, 0, 0, 3)
        assertThrows(ProtocolException::class.java) {
            IsakmpCodec.decodeBlock(block, PayloadType.NONCE)
        }
    }

    @Test
    fun payloadLengthOverrunningBlockIsRejected() {
        // Announces 100 bytes, carries 4.
        val block = byteArrayOf(0, 0, 0, 100, 1, 2, 3, 4)
        assertThrows(ProtocolException::class.java) {
            IsakmpCodec.decodeBlock(block, PayloadType.NONCE)
        }
    }

    @Test
    fun truncatedPayloadHeaderIsRejected() {
        assertThrows(ProtocolException::class.java) {
            IsakmpCodec.decodeBlock(byteArrayOf(0, 0), PayloadType.NONCE)
        }
    }

    @Test
    fun deletePayloadRejectsZeroWidthSpis() {
        // DOI(4) + protocol(1) + spi size 0(1) + count 65535(2): must not allocate from nothing.
        val body = Bytes.fromHex("00000001" + "03" + "00" + "ffff")
        assertThrows(ProtocolException::class.java) { DeletePayload.decode(body) }
    }

    @Test
    fun deletePayloadRoundTrip() {
        val delete = DeletePayload(
            protocolId = ProtocolId.ESP,
            spis = listOf(Bytes.fromHex("01020304"), Bytes.fromHex("a0b0c0d0")),
        )
        val decoded = DeletePayload.decode(delete.encodeBody())
        assertEquals(ProtocolId.ESP, decoded.protocolId)
        assertEquals(2, decoded.spis.size)
        assertArrayEquals(Bytes.fromHex("a0b0c0d0"), decoded.spis[1])
    }

    @Test
    fun proposalTransformCountMismatchIsRejected() {
        val proposal = ProposalPayload(
            number = 1,
            protocolId = ProtocolId.ESP,
            spi = Bytes.fromHex("01020304"),
            transforms = listOf(TransformPayload(1, 12, emptyList())),
        )
        val body = proposal.encodeBody()
        body[3] = 2 // announce two transforms, carry one
        assertThrows(ProtocolException::class.java) { ProposalPayload.decode(body) }
    }

    @Test
    fun unknownPayloadIsKeptVerbatim() {
        val payload = IsakmpCodec.decodePayload(99, Bytes.fromHex("cafe"))
        assertTrue(payload is UnknownPayload)
        assertArrayEquals(Bytes.fromHex("cafe"), payload.encodeBody())
    }
}
