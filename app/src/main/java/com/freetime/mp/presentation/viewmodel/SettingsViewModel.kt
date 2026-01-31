package com.freetime.mp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.freetime.mp.domain.model.Settings
import com.freetime.mp.domain.model.ThemeMode
import com.freetime.mp.domain.model.AudioQuality
import com.freetime.mp.domain.model.YouTubeMethod
import com.freetime.mp.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    
    private val _settings = MutableStateFlow<Settings?>(null)
    val settings: StateFlow<Settings?> = _settings.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    private val _isUpdated = MutableStateFlow(false)
    val isUpdated: StateFlow<Boolean> = _isUpdated.asStateFlow()
    
    init {
        observeSettings()
        loadSettings()
    }
    
    private fun observeSettings() {
        viewModelScope.launch {
            settingsRepository.observeSettings().collect { settings ->
                _settings.value = settings
            }
        }
    }
    
    private fun loadSettings() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            settingsRepository.getSettings()
                .onSuccess { settings ->
                    _settings.value = settings
                }
                .onFailure { error ->
                    _error.value = error.message
                }
            
            _isLoading.value = false
        }
    }
    
    fun updateThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            settingsRepository.setThemeMode(themeMode)
                .onSuccess {
                    _isUpdated.value = true
                }
                .onFailure { error ->
                    _error.value = error.message
                }
            
            _isLoading.value = false
        }
    }
    
    fun updateLanguage(language: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            settingsRepository.setLanguage(language)
                .onSuccess {
                    _isUpdated.value = true
                }
                .onFailure { error ->
                    _error.value = error.message
                }
            
            _isLoading.value = false
        }
    }
    
    fun updateAudioQuality(quality: AudioQuality) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            settingsRepository.setAudioQuality(quality)
                .onSuccess {
                    _isUpdated.value = true
                }
                .onFailure { error ->
                    _error.value = error.message
                }
            
            _isLoading.value = false
        }
    }
    
    fun updateDownloadQuality(quality: AudioQuality) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            settingsRepository.setDownloadQuality(quality)
                .onSuccess {
                    _isUpdated.value = true
                }
                .onFailure { error ->
                    _error.value = error.message
                }
            
            _isLoading.value = false
        }
    }
    
    fun updateAutoDownload(enabled: Boolean) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            settingsRepository.setAutoDownload(enabled)
                .onSuccess {
                    _isUpdated.value = true
                }
                .onFailure { error ->
                    _error.value = error.message
                }
            
            _isLoading.value = false
        }
    }
    
    fun updateDownloadOnlyOnWifi(enabled: Boolean) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            settingsRepository.setDownloadOnlyOnWifi(enabled)
                .onSuccess {
                    _isUpdated.value = true
                }
                .onFailure { error ->
                    _error.value = error.message
                }
            
            _isLoading.value = false
        }
    }
    
    fun updateSkipSilence(enabled: Boolean) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            settingsRepository.setSkipSilence(enabled)
                .onSuccess {
                    _isUpdated.value = true
                }
                .onFailure { error ->
                    _error.value = error.message
                }
            
            _isLoading.value = false
        }
    }
    
    fun updateNormalizeAudio(enabled: Boolean) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            settingsRepository.setNormalizeAudio(enabled)
                .onSuccess {
                    _isUpdated.value = true
                }
                .onFailure { error ->
                    _error.value = error.message
                }
            
            _isLoading.value = false
        }
    }
    
    fun updateShowLyrics(enabled: Boolean) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            settingsRepository.setShowLyrics(enabled)
                .onSuccess {
                    _isUpdated.value = true
                }
                .onFailure { error ->
                    _error.value = error.message
                }
            
            _isLoading.value = false
        }
    }
    
    fun updateSleepTimer(duration: Long?) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            settingsRepository.setSleepTimer(duration)
                .onSuccess {
                    _isUpdated.value = true
                }
                .onFailure { error ->
                    _error.value = error.message
                }
            
            _isLoading.value = false
        }
    }
    
    fun updatePreferredProvider(provider: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            settingsRepository.setPreferredProvider(provider)
                .onSuccess {
                    _isUpdated.value = true
                }
                .onFailure { error ->
                    _error.value = error.message
                }
            
            _isLoading.value = false
        }
    }
    
    fun updateInvidiousInstance(instance: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            settingsRepository.setInvidiousInstance(instance)
                .onSuccess {
                    _isUpdated.value = true
                }
                .onFailure { error ->
                    _error.value = error.message
                }
            
            _isLoading.value = false
        }
    }
    
    fun updateYouTubeMethod(method: YouTubeMethod) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            settingsRepository.setYouTubeMethod(method)
                .onSuccess {
                    _isUpdated.value = true
                }
                .onFailure { error ->
                    _error.value = error.message
                }
            
            _isLoading.value = false
        }
    }
    
    fun clearCache() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            settingsRepository.clearCache()
                .onSuccess {
                    _isUpdated.value = true
                }
                .onFailure { error ->
                    _error.value = error.message
                }
            
            _isLoading.value = false
        }
    }
    
    fun clearError() {
        _error.value = null
    }
    
    fun clearUpdateFlag() {
        _isUpdated.value = false
    }
}
