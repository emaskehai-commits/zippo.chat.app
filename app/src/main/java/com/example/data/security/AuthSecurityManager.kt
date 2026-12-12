package com.example.data.security

import android.content.Context
import android.util.Base64
import androidx.core.content.edit
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Calendar
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class PasswordStrengthAssessment(
    val hasMinLength: Boolean,
    val hasUppercase: Boolean,
    val hasLowercase: Boolean,
    val hasDigit: Boolean,
    val hasSpecialChar: Boolean
) {
    val score: Int
        get() = listOf(
            hasMinLength,
            hasUppercase,
            hasLowercase,
            hasDigit,
            hasSpecialChar
        ).count { it }

    val label: String
        get() = when (score) {
            0, 1 -> "Weak"
            2 -> "Fair"
            3 -> "Good"
            4 -> "Strong"
            else -> "Fortress"
        }

    val isAcceptable: Boolean
        get() = hasMinLength && hasUppercase && hasLowercase && hasDigit && hasSpecialChar
}

data class SecurityChallenge(
    val prompt: String,
    val expectedAnswer: String,
    val sessionToken: String
)

data class AgeValidationResult(
    val isValidDate: Boolean,
    val ageYears: Int?,
    val isEligible14Plus: Boolean,
    val errorMessage: String?
)

class AuthSecurityManager(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "zippo_security_vault",
        Context.MODE_PRIVATE
    )
    private val secureRandom = SecureRandom()

    fun validateName(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.length < 2 -> "Enter your full name (at least 2 characters)."
            trimmed.length > 80 -> "Name must be 80 characters or fewer."
            trimmed.count { it.isLetter() } < 2 -> "Name must include at least 2 letters."
            else -> null
        }
    }

    fun validateBirthDate(
        year: Int?,
        monthOneBased: Int?,
        dayOfMonth: Int?,
        referenceNow: Calendar = Calendar.getInstance()
    ): AgeValidationResult {
        if (year == null || monthOneBased == null || dayOfMonth == null) {
            return AgeValidationResult(
                isValidDate = false,
                ageYears = null,
                isEligible14Plus = false,
                errorMessage = "Enter your complete date of birth (month, day, and 4-digit year)."
            )
        }
        val currentYear = referenceNow.get(Calendar.YEAR)
        if (year !in 1900..currentYear || monthOneBased !in 1..12 || dayOfMonth !in 1..31) {
            return AgeValidationResult(
                isValidDate = false,
                ageYears = null,
                isEligible14Plus = false,
                errorMessage = "Enter a valid date of birth."
            )
        }

        val dobCal = Calendar.getInstance().apply {
            isLenient = false
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthOneBased - 1)
            set(Calendar.DAY_OF_MONTH, dayOfMonth)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val isStrictValid = runCatching {
            dobCal.timeInMillis
        }.isSuccess

        if (!isStrictValid || dobCal.after(referenceNow)) {
            return AgeValidationResult(
                isValidDate = false,
                ageYears = null,
                isEligible14Plus = false,
                errorMessage = "Enter a valid past date of birth."
            )
        }

        var age = referenceNow.get(Calendar.YEAR) - year
        val nowMonth = referenceNow.get(Calendar.MONTH) + 1
        val nowDay = referenceNow.get(Calendar.DAY_OF_MONTH)
        if (nowMonth < monthOneBased || (nowMonth == monthOneBased && nowDay < dayOfMonth)) {
            age--
        }

        return if (age < MINIMUM_AGE_YEARS) {
            AgeValidationResult(
                isValidDate = true,
                ageYears = age,
                isEligible14Plus = false,
                errorMessage = "Zippo is only available to users aged $MINIMUM_AGE_YEARS and above."
            )
        } else {
            AgeValidationResult(
                isValidDate = true,
                ageYears = age,
                isEligible14Plus = true,
                errorMessage = null
            )
        }
    }

    fun isUserAgeConfirmedLocally(uid: String): Boolean {
        return prefs.getBoolean("age14_confirmed_$uid", false)
    }

    fun saveUserAgeConfirmedLocally(uid: String, birthYear: Int) {
        prefs.edit {
            putBoolean("age14_confirmed_$uid", true)
            putInt("birth_year_$uid", birthYear)
        }
    }

    fun getSavedBirthYearLocally(uid: String): Int? {
        return if (prefs.contains("birth_year_$uid")) {
            prefs.getInt("birth_year_$uid", 2000)
        } else {
            null
        }
    }

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "Email address is required."
            trimmed.length > 160 -> "Email address is too long."
            !EMAIL_REGEX.matches(trimmed) -> "Enter a valid email address (e.g. name@domain.com)."
            else -> null
        }
    }

    fun assessPassword(password: String): PasswordStrengthAssessment {
        return PasswordStrengthAssessment(
            hasMinLength = password.length >= 10,
            hasUppercase = password.any { it.isUpperCase() },
            hasLowercase = password.any { it.isLowerCase() },
            hasDigit = password.any { it.isDigit() },
            hasSpecialChar = password.any { !it.isLetterOrDigit() && !it.isWhitespace() }
        )
    }

    fun hasStoredPassphrase(email: String): Boolean {
        val key = vaultKeyForEmail(email)
        return prefs.contains("${key}_hash") && prefs.contains("${key}_salt")
    }

    fun savePassphraseVerifier(email: String, password: CharArray) {
        val salt = ByteArray(16).also { secureRandom.nextBytes(it) }
        val hash = pbkdf2(password, salt)
        password.fill('\u0000')

        val key = vaultKeyForEmail(email)
        prefs.edit {
            putString("${key}_salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            putString("${key}_hash", Base64.encodeToString(hash, Base64.NO_WRAP))
        }
    }

    fun verifyPassphrase(email: String, password: CharArray): Boolean {
        val key = vaultKeyForEmail(email)
        val saltB64 = prefs.getString("${key}_salt", null) ?: run {
            password.fill('\u0000')
            return false
        }
        val hashB64 = prefs.getString("${key}_hash", null) ?: run {
            password.fill('\u0000')
            return false
        }

        val salt = Base64.decode(saltB64, Base64.NO_WRAP)
        val expectedHash = Base64.decode(hashB64, Base64.NO_WRAP)
        val candidateHash = pbkdf2(password, salt)
        password.fill('\u0000')
        return MessageDigest.isEqual(expectedHash, candidateHash)
    }

    fun generateSecurityChallenge(): SecurityChallenge {
        val left = 11 + secureRandom.nextInt(19)
        val right = 3 + secureRandom.nextInt(9)
        val useMultiply = secureRandom.nextBoolean() && left <= 15
        val prompt: String
        val expected: Int
        if (useMultiply) {
            prompt = "Human Security Check: What is $left × $right?"
            expected = left * right
        } else {
            prompt = "Human Security Check: What is $left + $right?"
            expected = left + right
        }

        val tokenBytes = ByteArray(4).also { secureRandom.nextBytes(it) }
        val token = tokenBytes.joinToString("") { "%02X".format(it) }

        return SecurityChallenge(
            prompt = prompt,
            expectedAnswer = expected.toString(),
            sessionToken = "ZPP-$token"
        )
    }

    fun generateNonce(): String {
        val bytes = ByteArray(16).also { secureRandom.nextBytes(it) }
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    private fun vaultKeyForEmail(email: String): String {
        val normalized = email.trim().lowercase().toByteArray(Charsets.UTF_8)
        val digest = MessageDigest.getInstance("SHA-256").digest(normalized)
        return Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    private fun pbkdf2(password: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password, salt, PBKDF2_ITERATIONS, PBKDF2_KEY_BITS)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded
        } finally {
            spec.clearPassword()
        }
    }

    companion object {
        const val MINIMUM_AGE_YEARS = 14
        private const val PBKDF2_ITERATIONS = 120_000
        private const val PBKDF2_KEY_BITS = 256
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
