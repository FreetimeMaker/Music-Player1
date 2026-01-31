package com.freetime.mp.domain.model

data class User(
    val id: String,
    val email: String,
    val name: String,
    val avatarUrl: String?,
    val provider: AuthProvider,
    val isPremium: Boolean = false
)

enum class AuthProvider {
    SPOTIFY,
    YOUTUBE_MUSIC,
    LOCAL,
    NONE
}

data class AuthToken(
    val accessToken: String,
    val refreshToken: String?,
    val expiresAt: Long,
    val tokenType: String = "Bearer",
    val scope: String? = null
)

data class AuthState(
    val isAuthenticated: Boolean = false,
    val user: User? = null,
    val token: AuthToken? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

data class LoginRequest(
    val provider: AuthProvider,
    val email: String? = null,
    val password: String? = null,
    val code: String? = null
)

data class LoginResult(
    val success: Boolean,
    val user: User? = null,
    val token: AuthToken? = null,
    val error: String? = null
)
