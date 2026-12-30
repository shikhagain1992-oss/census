package com.example.data.security

import java.security.MessageDigest
import java.security.SecureRandom

object AuthCrypto {
    private val secureRandom = SecureRandom()
    private const val CAPTCHA_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789abcdefghjkmnpqrstuvwxyz"

    fun generateSaltHex(bytes: Int = 16): String {
        val buffer = ByteArray(bytes)
        secureRandom.nextBytes(buffer)
        return buffer.joinToString("") { "%02x".format(it) }
    }

    fun hashSecret(secret: String, saltHex: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$saltHex:$secret".toByteArray(Charsets.UTF_8)
        return digest.digest(input).joinToString("") { "%02x".format(it) }
    }

    fun verifySecret(secret: String, saltHex: String, expectedHash: String): Boolean {
        val computed = hashSecret(secret, saltHex)
        return MessageDigest.isEqual(
            computed.toByteArray(Charsets.UTF_8),
            expectedHash.toByteArray(Charsets.UTF_8)
        )
    }

    fun generateCaptcha(length: Int = 6): String =
        buildString(length) {
            repeat(length) {
                append(CAPTCHA_CHARS[secureRandom.nextInt(CAPTCHA_CHARS.length)])
            }
        }

    fun normalizeDigits(input: String): String {
        val bn = "০১২৩৪৫৬৭৮৯"
        return buildString(input.length) {
            input.forEach { ch ->
                val idx = bn.indexOf(ch)
                append(if (idx >= 0) ('0' + idx) else ch)
            }
        }
    }

    /** Training OTP rule: accepts ANY valid 6-digit numeric OTP (English or Bengali digits). */
    fun isValidTrainingOtp(raw: String): Boolean {
        val normalized = normalizeDigits(raw.trim())
        return normalized.length == 6 && normalized.all { it.isDigit() }
    }

    fun isValidPin(raw: String): Boolean {
        val normalized = normalizeDigits(raw.trim())
        return normalized.length == 4 && normalized.all { it.isDigit() }
    }

    fun isValidSeId(raw: String): Boolean {
        val trimmed = raw.trim().uppercase()
        return trimmed.length == 11 && trimmed.startsWith("P") && trimmed.drop(1).all { it.isLetterOrDigit() }
    }

    fun toBengaliDigits(value: String): String {
        val bn = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        return buildString(value.length) {
            value.forEach { ch ->
                if (ch in '0'..'9') append(bn[ch - '0']) else append(ch)
            }
        }
    }
}
