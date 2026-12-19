package com.example.data

import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SecurityUtils {
    private val secureRandom = SecureRandom()

    fun hashPassword(password: String, salt: String = generateSalt()): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val combined = "$salt:$password".toByteArray(Charsets.UTF_8)
        val hashed = digest.digest(combined).joinToString("") { "%02x".format(it) }
        return "$salt$$hashed"
    }

    fun verifyPassword(password: String, storedHash: String): Boolean {
        val parts = storedHash.split("$")
        if (parts.size != 2) return false
        val salt = parts[0]
        val expected = hashPassword(password, salt)
        return MessageDigest.isEqual(
            expected.toByteArray(Charsets.UTF_8),
            storedHash.toByteArray(Charsets.UTF_8)
        )
    }

    private fun generateSalt(): String {
        val bytes = ByteArray(12)
        secureRandom.nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun generateReferralCode(name: String): String {
        val prefix = name.filter { it.isLetter() }.take(4).uppercase(Locale.US).padEnd(4, 'D')
        val digits = (1000..9999).random()
        return "$prefix$digits"
    }

    fun maskAccount(raw: String): String {
        val clean = raw.trim()
        if (clean.length <= 4) return "****"
        val visibleStart = clean.take(2)
        val visibleEnd = clean.takeLast(3)
        return "$visibleStart••••$visibleEnd"
    }

    fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun formatDateTime(timestamp: Long): String =
        SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(timestamp))

    fun formatShortDate(timestamp: Long): String =
        SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(timestamp))
}
