package com.freetime.mp.domain.repository

import com.freetime.mp.domain.model.Settings
import com.freetime.mp.domain.model.ThemeMode
import com.freetime.mp.domain.model.AudioQuality
import com.freetime.mp.domain.model.YouTubeMethod
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<Settings>
    suspend fun getSettings(): Result<Settings>
    suspend fun updateSettings(settings: Settings): Result<Settings>
    
    suspend fun setThemeMode(theme: ThemeMode): Result<Unit>
    suspend fun setLanguage(language: String): Result<Unit>
    suspend fun setAudioQuality(quality: AudioQuality): Result<Unit>
    suspend fun setDownloadQuality(quality: AudioQuality): Result<Unit>
    suspend fun setAutoDownload(enabled: Boolean): Result<Unit>
    suspend fun setDownloadOnlyOnWifi(enabled: Boolean): Result<Unit>
    suspend fun setSkipSilence(enabled: Boolean): Result<Unit>
    suspend fun setNormalizeAudio(enabled: Boolean): Result<Unit>
    suspend fun setShowLyrics(enabled: Boolean): Result<Unit>
    suspend fun setSleepTimer(duration: Long?): Result<Unit>
    suspend fun setPreferredProvider(provider: String): Result<Unit>
    suspend fun setInvidiousInstance(instance: String): Result<Unit>
    suspend fun setYouTubeMethod(method: YouTubeMethod): Result<Unit>
    suspend fun clearCache(): Result<Unit>
}
