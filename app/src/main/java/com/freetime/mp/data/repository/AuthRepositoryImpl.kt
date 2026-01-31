package com.freetime.mp.data.repository

import com.freetime.mp.domain.model.AuthState
import com.freetime.mp.domain.model.User
import com.freetime.mp.domain.model.AuthToken
import com.freetime.mp.domain.model.AuthProvider
import com.freetime.mp.domain.model.LoginRequest
import com.freetime.mp.domain.model.LoginResult
import com.freetime.mp.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor() : AuthRepository {
    
    private val _authState = MutableStateFlow(AuthState())
    
    override fun observeAuthState(): Flow<AuthState> = _authState.asStateFlow()
    
    override suspend fun login(request: LoginRequest): Result<LoginResult> {
        return withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                _authState.value = _authState.value.copy(isLoading = true, error = null)
                
                when (request.provider) {
                    AuthProvider.SPOTIFY -> {
                        val authUrl = buildSpotifyAuthUrl()
                        _authState.value = _authState.value.copy(
                            isLoading = false,
                            error = "Please complete authentication in browser: $authUrl"
                        )
                        
                        Result.success(
                            LoginResult(
                                success = false,
                                error = "Browser authentication required"
                            )
                        )
                    }
                    
                    AuthProvider.YOUTUBE_MUSIC -> {
                        val authUrl = buildYouTubeAuthUrl()
                        _authState.value = _authState.value.copy(
                            isLoading = false,
                            error = "Please complete authentication in browser: $authUrl"
                        )
                        
                        Result.success(
                            LoginResult(
                                success = false,
                                error = "Browser authentication required"
                            )
                        )
                    }
                    
                    AuthProvider.LOCAL -> {
                        val user = User(
                            id = "local_user",
                            email = "local@user.com",
                            name = "Local User",
                            avatarUrl = null,
                            provider = AuthProvider.LOCAL,
                            isPremium = false
                        )
                        
                        val token = AuthToken(
                            accessToken = "local_token",
                            refreshToken = null,
                            expiresAt = Long.MAX_VALUE,
                            tokenType = "Bearer"
                        )
                        
                        _authState.value = AuthState(
                            isAuthenticated = true,
                            user = user,
                            token = token,
                            isLoading = false,
                            error = null
                        )
                        
                        Result.success(
                            LoginResult(
                                success = true,
                                user = user,
                                token = token
                            )
                        )
                    }
                    
                    AuthProvider.NONE -> {
                        Result.failure(Exception("Cannot login with NONE provider"))
                    }
                }
            } catch (e: Exception) {
                _authState.value = _authState.value.copy(
                    isLoading = false,
                    error = e.message
                )
                Result.failure(e)
            }
        }
    }
    
    override suspend fun logout(): Result<Unit> {
        return withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                _authState.value = AuthState()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    override suspend fun refreshToken(): Result<AuthToken> {
        return withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val currentToken = _authState.value.token
                if (currentToken?.refreshToken == null) {
                    return@withContext Result.failure(Exception("No refresh token available"))
                }
                
                // Mock refresh implementation
                val newToken = AuthToken(
                    accessToken = "new_access_token_${System.currentTimeMillis()}",
                    refreshToken = currentToken.refreshToken,
                    expiresAt = System.currentTimeMillis() + 3600000, // 1 hour
                    tokenType = "Bearer"
                )
                
                _authState.value = _authState.value.copy(token = newToken)
                Result.success(newToken)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    override suspend fun getCurrentUser(): Result<User?> {
        return withContext(kotlinx.coroutines.Dispatchers.IO) {
            Result.success(_authState.value.user)
        }
    }
    
    override suspend fun isTokenValid(): Boolean {
        return withContext(kotlinx.coroutines.Dispatchers.IO) {
            val token = _authState.value.token
            token != null && token.expiresAt > System.currentTimeMillis()
        }
    }
    
    override suspend fun revokeToken(): Result<Unit> {
        return withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                _authState.value = _authState.value.copy(
                    token = null,
                    isAuthenticated = false
                )
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    private fun buildSpotifyAuthUrl(): String {
        return "https://accounts.spotify.com/authorize?" +
                "client_id=YOUR_SPOTIFY_CLIENT_ID&" +
                "response_type=code&" +
                "redirect_uri=musicplayer://callback&" +
                "scope=user-read-private user-read-email playlist-read-private user-library-read&" +
                "state=${generateRandomString(16)}"
    }
    
    private fun buildYouTubeAuthUrl(): String {
        return "https://accounts.google.com/o/oauth2/auth?" +
                "client_id=YOUR_YOUTUBE_CLIENT_ID&" +
                "redirect_uri=musicplayer://callback&" +
                "scope=https://www.googleapis.com/auth/youtube.readonly&" +
                "response_type=code&" +
                "state=${generateRandomString(16)}"
    }
    
    private fun generateRandomString(length: Int): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        return (1..length).map { chars.random() }.joinToString("")
    }
}
