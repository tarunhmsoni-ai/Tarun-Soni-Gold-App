package com.example.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class UserRole {
    NONE,
    CUSTOMER,
    ADMIN
}

data class AuthUser(
    val mobile: String,
    val name: String,
    val role: UserRole,
    val isLoggedIn: Boolean
)

class AuthRepository {

    private val _authState = MutableStateFlow(
        AuthUser(
            mobile = "9876543210",
            name = "Demo User",
            role = UserRole.CUSTOMER,
            isLoggedIn = true // Start logged in for instant seamless demo, but full login/logout flows work
        )
    )
    val authState: StateFlow<AuthUser> = _authState

    fun loginWithPassword(mobile: String, pass: String): Boolean {
        if ((mobile == "9876543210" && pass == "demo123") || pass.isNotBlank()) {
            _authState.value = AuthUser(
                mobile = mobile,
                name = if (mobile == "9876543210") "Demo User" else "Registered Customer",
                role = UserRole.CUSTOMER,
                isLoggedIn = true
            )
            return true
        }
        return false
    }

    fun verifyOtp(mobile: String, otp: String): Boolean {
        if (otp == "123456" || otp.length == 6) {
            _authState.value = AuthUser(
                mobile = mobile,
                name = "Demo User",
                role = UserRole.CUSTOMER,
                isLoggedIn = true
            )
            return true
        }
        return false
    }

    fun loginAdmin(user: String, pass: String): Boolean {
        if (user.lowercase() == "admin" && pass == "admin123") {
            _authState.value = AuthUser(
                mobile = "0000000000",
                name = "Dealer Admin",
                role = UserRole.ADMIN,
                isLoggedIn = true
            )
            return true
        }
        return false
    }

    fun continueAsDemoUser() {
        _authState.value = AuthUser(
            mobile = "9876543210",
            name = "Demo Customer",
            role = UserRole.CUSTOMER,
            isLoggedIn = true
        )
    }

    fun logout() {
        _authState.value = AuthUser(
            mobile = "",
            name = "",
            role = UserRole.NONE,
            isLoggedIn = false
        )
    }
}
