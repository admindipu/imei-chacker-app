package com.example.model

enum class IdentifierType(val label: String, val shortLabel: String) {
    IMEI("IMEI Number (15 Digits)", "IMEI"),
    SERIAL_NUMBER("Serial Number (SN)", "Serial")
}

data class IdentifierValidation(
    val cleanedValue: String,
    val isValidFormat: Boolean,
    val isLuhnValid: Boolean?,
    val tacCode: String?,
    val serialSegment: String?,
    val checkDigit: String?,
    val statusMessage: String
)

object ImeiValidator {

    fun cleanInput(raw: String, type: IdentifierType): String {
        return when (type) {
            IdentifierType.IMEI -> raw.filter { it.isDigit() }.take(15)
            IdentifierType.SERIAL_NUMBER -> raw.uppercase().filter { it.isLetterOrDigit() }.take(20)
        }
    }

    fun validate(raw: String, type: IdentifierType, isApple: Boolean): IdentifierValidation {
        val cleaned = cleanInput(raw, type)
        if (cleaned.isEmpty()) {
            return IdentifierValidation(
                cleanedValue = "",
                isValidFormat = false,
                isLuhnValid = null,
                tacCode = null,
                serialSegment = null,
                checkDigit = null,
                statusMessage = if (type == IdentifierType.IMEI) {
                    "Enter 15-digit IMEI or scan box / *#06#"
                } else {
                    "Enter device Serial Number (e.g., 10–12 chars on iPhone)"
                }
            )
        }

        return when (type) {
            IdentifierType.IMEI -> {
                if (cleaned.length < 15) {
                    IdentifierValidation(
                        cleanedValue = cleaned,
                        isValidFormat = false,
                        isLuhnValid = null,
                        tacCode = if (cleaned.length >= 8) cleaned.substring(0, 8) else null,
                        serialSegment = null,
                        checkDigit = null,
                        statusMessage = "${cleaned.length}/15 digits entered"
                    )
                } else {
                    val luhn = passesLuhn(cleaned)
                    val tac = cleaned.substring(0, 8)
                    val serial = cleaned.substring(8, 14)
                    val check = cleaned.substring(14, 15)
                    IdentifierValidation(
                        cleanedValue = cleaned,
                        isValidFormat = luhn,
                        isLuhnValid = luhn,
                        tacCode = tac,
                        serialSegment = serial,
                        checkDigit = check,
                        statusMessage = if (luhn) {
                            "Valid 15-digit IMEI (Luhn Checksum Passed)"
                        } else {
                            "15 digits entered — Luhn checksum mismatch, double-check digits"
                        }
                    )
                }
            }

            IdentifierType.SERIAL_NUMBER -> {
                val validApple = isApple && cleaned.length in 10..12 && cleaned.any { it.isLetter() }
                val validGeneric = !isApple && cleaned.length in 8..20
                val isValid = validApple || validGeneric
                val msg = when {
                    isApple && cleaned.length < 10 -> "${cleaned.length} chars — Apple Serial Numbers are 10–12 chars"
                    isApple && validApple -> "Valid Apple Serial Format (${cleaned.length} chars)"
                    isApple -> "Apple Serial Numbers usually include letters & digits (10–12 chars)"
                    validGeneric -> "Valid Serial Format (${cleaned.length} chars)"
                    else -> "Enter at least 8 alphanumeric characters"
                }
                IdentifierValidation(
                    cleanedValue = cleaned,
                    isValidFormat = isValid,
                    isLuhnValid = null,
                    tacCode = null,
                    serialSegment = cleaned,
                    checkDigit = null,
                    statusMessage = msg
                )
            }
        }
    }

    fun passesLuhn(imei: String): Boolean {
        if (imei.length != 15 || imei.any { !it.isDigit() }) return false
        var sum = 0
        for (i in 0 until 15) {
            var digit = imei[i] - '0'
            if (i % 2 == 1) {
                digit *= 2
                if (digit > 9) digit -= 9
            }
            sum += digit
        }
        return sum % 10 == 0
    }

    /**
     * Extracts candidate 15-digit Luhn-valid IMEIs and Apple/device Serial Numbers from scanned text.
     */
    fun extractCandidatesFromText(text: String): List<Pair<String, IdentifierType>> {
        val results = linkedMapOf<String, IdentifierType>()

        // Match 15-digit IMEI sequences (allowing optional spaces or hyphens in printed labels)
        val imeiPattern = Regex("""(?<!\d)(?:\d[\s-]?){14}\d(?!\d)""")
        imeiPattern.findAll(text).forEach { match ->
            val digits = match.value.filter { it.isDigit() }
            if (digits.length == 15 && passesLuhn(digits)) {
                results[digits] = IdentifierType.IMEI
            }
        }

        // Match Apple / OEM alphanumeric serial numbers (10-14 uppercase alphanumeric with both letters & digits)
        val serialPattern = Regex("""\b[A-Z0-9]{10,14}\b""")
        serialPattern.findAll(text.uppercase()).forEach { match ->
            val token = match.value
            val hasLetter = token.any { it in 'A'..'Z' }
            val hasDigit = token.any { it in '0'..'9' }
            if (hasLetter && hasDigit && !results.containsKey(token)) {
                results[token] = IdentifierType.SERIAL_NUMBER
            }
        }

        return results.entries.map { it.key to it.value }
    }
}
