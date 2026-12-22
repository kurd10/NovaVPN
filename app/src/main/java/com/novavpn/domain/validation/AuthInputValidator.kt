package com.novavpn.domain.validation

/**
 * Pure input validation shared by repository implementations and view models.
 * It never logs or stores the submitted values.
 */
object AuthInputValidator {
    private val emailPattern = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    fun isValidEmail(email: String): Boolean = emailPattern.matches(email.trim())

    fun isValidPassword(password: String): Boolean = password.length >= MIN_PASSWORD_LENGTH

    fun isValidDisplayName(name: String): Boolean = name.trim().length in 2..40

    const val MIN_PASSWORD_LENGTH = 8
}
