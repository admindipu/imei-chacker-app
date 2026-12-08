package com.example

import com.example.model.IdentifierType
import com.example.model.ImeiValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImeiValidatorTest {

    @Test
    fun `valid 15 digit IMEI passes Luhn check and extracts TAC`() {
        val result = ImeiValidator.validate("490154203237518", IdentifierType.IMEI, isApple = false)
        assertTrue(result.isValidFormat)
        assertEquals(true, result.isLuhnValid)
        assertEquals("49015420", result.tacCode)
        assertEquals("323751", result.serialSegment)
        assertEquals("8", result.checkDigit)
    }

    @Test
    fun `invalid checksum 15 digit IMEI fails Luhn check`() {
        val result = ImeiValidator.validate("490154203237519", IdentifierType.IMEI, isApple = false)
        assertFalse(result.isValidFormat)
        assertEquals(false, result.isLuhnValid)
    }

    @Test
    fun `apple serial number validation accepts alphanumeric 10-12 chars`() {
        val result = ImeiValidator.validate("c02zn123md6r", IdentifierType.SERIAL_NUMBER, isApple = true)
        assertTrue(result.isValidFormat)
        assertEquals("C02ZN123MD6R", result.cleanedValue)
    }

    @Test
    fun `extractCandidatesFromText finds valid IMEI and Serial from box text`() {
        val sampleText = """
            IMEI1: 490154203237518
            S/N: C02ZN123MD6R
        """.trimIndent()
        val candidates = ImeiValidator.extractCandidatesFromText(sampleText)
        assertTrue(candidates.any { it.first == "490154203237518" && it.second == IdentifierType.IMEI })
        assertTrue(candidates.any { it.first == "C02ZN123MD6R" && it.second == IdentifierType.SERIAL_NUMBER })
    }
}
