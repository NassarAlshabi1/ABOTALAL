package com.example

import com.example.feature.print.VoucherBackgroundPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Background-image import rules: type/size/dimension validation, bounded
 * decode sampling, centre crop to the card aspect, stored-size caps and
 * collision-free export names.
 */
class VoucherBackgroundPolicyTest {

    @Test
    fun `validate accepts normal photos and rejects hostile inputs`() {
        assertNull(VoucherBackgroundPolicy.validate("image/jpeg", 3_000_000, 4032, 3024))
        assertNull(VoucherBackgroundPolicy.validate("image/png", null, 800, 600))
        assertNull(VoucherBackgroundPolicy.validate(null, null, 1024, 683))

        assertEquals(
            VoucherBackgroundPolicy.Rejection.UNSUPPORTED_TYPE,
            VoucherBackgroundPolicy.validate("image/gif", 1000, 100, 100)
        )
        assertEquals(
            VoucherBackgroundPolicy.Rejection.UNSUPPORTED_TYPE,
            VoucherBackgroundPolicy.validate("application/pdf", 1000, 100, 100)
        )
        assertEquals(
            VoucherBackgroundPolicy.Rejection.TOO_LARGE_BYTES,
            VoucherBackgroundPolicy.validate(
                "image/jpeg", VoucherBackgroundPolicy.MAX_INPUT_BYTES + 1, 100, 100
            )
        )
        assertEquals(
            VoucherBackgroundPolicy.Rejection.TOO_LARGE_DIMENSIONS,
            VoucherBackgroundPolicy.validate("image/jpeg", 1000, 8001, 100)
        )
        // 7000x7000 is within each dimension but beyond the pixel cap.
        assertEquals(
            VoucherBackgroundPolicy.Rejection.TOO_LARGE_DIMENSIONS,
            VoucherBackgroundPolicy.validate("image/jpeg", 1000, 7000, 7000)
        )
        assertEquals(
            VoucherBackgroundPolicy.Rejection.CORRUPT,
            VoucherBackgroundPolicy.validate("image/jpeg", 1000, 0, 0)
        )
        assertEquals(
            VoucherBackgroundPolicy.Rejection.CORRUPT,
            VoucherBackgroundPolicy.validate("image/jpeg", 1000, -1, 100)
        )
    }

    @Test
    fun `sampleSize is a power of two that keeps the target covered`() {
        assertEquals(1, VoucherBackgroundPolicy.sampleSize(1024, 683, 1024, 683))
        assertEquals(1, VoucherBackgroundPolicy.sampleSize(800, 600, 1024, 683))
        assertEquals(2, VoucherBackgroundPolicy.sampleSize(4032, 3024, 1024, 683))
        assertEquals(4, VoucherBackgroundPolicy.sampleSize(8000, 6000, 1024, 683))
        // Sampled dimensions never drop below the target.
        val sample = VoucherBackgroundPolicy.sampleSize(6000, 4000, 1024, 683)
        assertTrue(6000 / sample >= 1024)
        assertTrue(4000 / sample >= 683)
    }

    @Test
    fun `cropRect centres the card aspect for any orientation`() {
        // Landscape wider than 1.5: crop width, full height.
        val wide = VoucherBackgroundPolicy.cropRect(4000, 2000)
        assertEquals(3000, wide.width)
        assertEquals(2000, wide.height)
        assertEquals(500, wide.left)
        assertEquals(0, wide.top)
        // Portrait: crop height, full width.
        val tall = VoucherBackgroundPolicy.cropRect(2000, 4000)
        assertEquals(2000, tall.width)
        assertEquals(1333, tall.height)
        assertEquals(0, tall.left)
        assertEquals(1333, tall.top)
        // Already card-shaped: unchanged.
        val exact = VoucherBackgroundPolicy.cropRect(1500, 1000)
        assertEquals(VoucherBackgroundPolicy.CropRect(0, 0, 1500, 1000), exact)
    }

    @Test
    fun `targetSize caps at print resolution and never upscales`() {
        assertEquals(1024 to 683, VoucherBackgroundPolicy.targetSize(3000, 2000))
        assertEquals(1024 to 683, VoucherBackgroundPolicy.targetSize(1024, 683))
        assertEquals(600 to 400, VoucherBackgroundPolicy.targetSize(600, 400))
        val (w, h) = VoucherBackgroundPolicy.targetSize(2048, 1365)
        assertTrue(w <= VoucherBackgroundPolicy.TARGET_WIDTH_PX)
        assertTrue(h <= VoucherBackgroundPolicy.TARGET_HEIGHT_PX)
    }

    @Test
    fun `stored byte cap fits the data uri contract`() {
        assertTrue(VoucherBackgroundPolicy.fitsDataUriCap(220_000))
        assertTrue(VoucherBackgroundPolicy.fitsDataUriCap(50_000))
        assertFalse(VoucherBackgroundPolicy.fitsDataUriCap(220_001))
        assertFalse(VoucherBackgroundPolicy.fitsDataUriCap(0))
        assertEquals(4, VoucherBackgroundPolicy.base64Length(3))
        assertEquals(8, VoucherBackgroundPolicy.base64Length(4))
        // Quality ladder descends so the first fit is the best quality.
        assertEquals(
            VoucherBackgroundPolicy.QUALITY_STEPS.sortedDescending(),
            VoucherBackgroundPolicy.QUALITY_STEPS
        )
    }

    @Test
    fun `overlay clamp and unique export names`() {
        assertEquals(0f, VoucherBackgroundPolicy.clampOverlay(-1f), 0.001f)
        assertEquals(0.85f, VoucherBackgroundPolicy.clampOverlay(2f), 0.001f)
        assertEquals(0.35f, VoucherBackgroundPolicy.clampOverlay(0.35f), 0.001f)

        assertEquals(
            "NetCraft_Vouchers.pdf",
            VoucherBackgroundPolicy.uniqueFileName("NetCraft_Vouchers.pdf", emptySet())
        )
        assertEquals(
            "NetCraft_Vouchers_2.pdf",
            VoucherBackgroundPolicy.uniqueFileName(
                "NetCraft_Vouchers.pdf", setOf("NetCraft_Vouchers.pdf")
            )
        )
        assertEquals(
            "NetCraft_Vouchers_3.pdf",
            VoucherBackgroundPolicy.uniqueFileName(
                "NetCraft_Vouchers.pdf",
                setOf("NetCraft_Vouchers.pdf", "NetCraft_Vouchers_2.pdf")
            )
        )
    }
}
