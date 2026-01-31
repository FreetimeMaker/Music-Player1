package com.freetime.mp.domain.repository

import com.freetime.mp.domain.model.AuthState
import com.freetime.mp.domain.model.User
import com.freetime.mp.domain.model.AuthToken
import com.freetime.mp.domain.model.LoginRequest
import com.freetime.mp.domain.model.LoginResult
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observeAuthState(): Flow<AuthState>
    suspend fun login(request: LoginRequest): Result<LoginResult>
    suspend fun logout(): Result<Unit>
    suspend fun refreshToken(): Result<AuthToken>
    suspend fun getCurrentUser(): Result<User?>
    suspend fun isTokenValid(): Boolean
    suspend fun revokeToken(): Result<Unit>
}
