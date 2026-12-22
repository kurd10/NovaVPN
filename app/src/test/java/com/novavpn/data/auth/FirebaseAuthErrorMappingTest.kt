package com.novavpn.data.auth

import com.novavpn.core.common.AppError
import org.junit.Assert.assertEquals
import org.junit.Test

class FirebaseAuthErrorMappingTest {

    @Test
    fun `invalid credential variants map to invalid credentials`() {
        listOf(
            "ERROR_INVALID_EMAIL",
            "ERROR_WRONG_PASSWORD",
            "ERROR_USER_NOT_FOUND",
            "ERROR_INVALID_CREDENTIAL",
            "ERROR_INVALID_USER_TOKEN",
        ).forEach { code ->
            assertEquals(code, AppError.AUTH_INVALID_CREDENTIALS, firebaseAuthErrorCodeToAppError(code))
        }
    }

    @Test
    fun `specific account errors keep their meaning`() {
        assertEquals(AppError.AUTH_EMAIL_ALREADY_IN_USE, firebaseAuthErrorCodeToAppError("ERROR_EMAIL_ALREADY_IN_USE"))
        assertEquals(AppError.AUTH_WEAK_PASSWORD, firebaseAuthErrorCodeToAppError("ERROR_WEAK_PASSWORD"))
        assertEquals(AppError.NETWORK, firebaseAuthErrorCodeToAppError("ERROR_NETWORK_REQUEST_FAILED"))
        assertEquals(AppError.BACKEND_UNAVAILABLE, firebaseAuthErrorCodeToAppError("ERROR_OPERATION_NOT_ALLOWED"))
    }

    @Test
    fun `unknown codes do not leak details`() {
        assertEquals(AppError.UNKNOWN, firebaseAuthErrorCodeToAppError("ERROR_SOMETHING_NEW"))
    }
}
