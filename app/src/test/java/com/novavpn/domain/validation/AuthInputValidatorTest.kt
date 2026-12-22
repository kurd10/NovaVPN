package com.novavpn.domain.validation

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthInputValidatorTest {

    @Test
    fun `valid email passes`() {
        assertTrue(AuthInputValidator.isValidEmail("user@example.com"))
    }

    @Test
    fun `invalid emails fail`() {
        assertFalse(AuthInputValidator.isValidEmail("user"))
        assertFalse(AuthInputValidator.isValidEmail("user@"))
        assertFalse(AuthInputValidator.isValidEmail("@example.com"))
        assertFalse(AuthInputValidator.isValidEmail("user @example.com"))
    }

    @Test
    fun `password needs the minimum length`() {
        assertFalse(AuthInputValidator.isValidPassword("short"))
        assertTrue(AuthInputValidator.isValidPassword("longenough"))
    }

    @Test
    fun `display name length is bounded`() {
        assertFalse(AuthInputValidator.isValidDisplayName(" "))
        assertTrue(AuthInputValidator.isValidDisplayName("Sarhat"))
    }
}
