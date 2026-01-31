package com.freetime.mp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.freetime.mp.domain.model.AuthState
import com.freetime.mp.domain.model.AuthProvider
import com.freetime.mp.domain.model.LoginRequest
import com.freetime.mp.domain.model.LoginResult
import com.freetime.mp.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _authState = MutableStateFlow<AuthState>(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    
    private val _loginResult = MutableStateFlow<LoginResult?>(null)
    val loginResult: StateFlow<LoginResult?> = _loginResult.asStateFlow()
    
    init {
        observeAuthState()
    }
    
    private fun observeAuthState() {
        viewModelScope.launch {
            authRepository.observeAuthState().collect { state ->
                _authState.value = state
            }
        }
    }
    
    fun loginWithSpotify() {
        viewModelScope.launch {
            val request = LoginRequest(provider = AuthProvider.SPOTIFY)
            val result = authRepository.login(request)
            
            result.onSuccess { loginResult ->
                _loginResult.value = loginResult
            }.onFailure { error ->
                _authState.value = _authState.value.copy(
                    isLoading = false,
                    error = error.message
                )
            }
        }
    }
    
    fun loginWithYouTube() {
        viewModelScope.launch {
            val request = LoginRequest(provider = AuthProvider.YOUTUBE_MUSIC)
            val result = authRepository.login(request)
            
            result.onSuccess { loginResult ->
                _loginResult.value = loginResult
            }.onFailure { error ->
                _authState.value = _authState.value.copy(
                    isLoading = false,
                    error = error.message
                )
            }
        }
    }
    
    fun loginWithLocal() {
        viewModelScope.launch {
            val request = LoginRequest(provider = AuthProvider.LOCAL)
            val result = authRepository.login(request)
            
            result.onSuccess { loginResult ->
                _loginResult.value = loginResult
            }.onFailure { error ->
                _authState.value = _authState.value.copy(
                    isLoading = false,
                    error = error.message
                )
            }
        }
    }
    
    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
                .onSuccess {
                    _authState.value = AuthState()
                    _loginResult.value = null
                }
                .onFailure { error ->
                    _authState.value = _authState.value.copy(
                        error = error.message
                    )
                }
        }
    }
    
    fun refreshToken() {
        viewModelScope.launch {
            authRepository.refreshToken()
                .onSuccess { token ->
                    _authState.value = _authState.value.copy(
                        token = token,
                        error = null
                    )
                }
                .onFailure { error ->
                    _authState.value = _authState.value.copy(
                        error = error.message
                    )
                }
        }
    }
    
    fun clearError() {
        _authState.value = _authState.value.copy(error = null)
        _loginResult.value = null
    }
    
    fun clearLoginResult() {
        _loginResult.value = null
    }
}
