package com.freetime.mp.data.repository

import com.freetime.mp.domain.model.Settings
import com.freetime.mp.domain.model.ThemeMode
import com.freetime.mp.domain.model.AudioQuality
import com.freetime.mp.domain.model.YouTubeMethod
import com.freetime.mp.domain.repository.SettingsRepository
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {
    
    companion object {
        private val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
        private val LANGUAGE_KEY = stringPreferencesKey("language")
        private val AUDIO_QUALITY_KEY = stringPreferencesKey("audio_quality")
        private val DOWNLOAD_QUALITY_KEY = stringPreferencesKey("download_quality")
        private val AUTO_DOWNLOAD_KEY = booleanPreferencesKey("auto_download")
        private val DOWNLOAD_ONLY_ON_WIFI_KEY = booleanPreferencesKey("download_only_on_wifi")
        private val SKIP_SILENCE_KEY = booleanPreferencesKey("skip_silence")
        private val NORMALIZE_AUDIO_KEY = booleanPreferencesKey("normalize_audio")
        private val SHOW_LYRICS_KEY = booleanPreferencesKey("show_lyrics")
        private val SLEEP_TIMER_KEY = longPreferencesKey("sleep_timer")
        private val CACHE_SIZE_KEY = longPreferencesKey("cache_size")
        private val MAX_CACHE_SIZE_KEY = longPreferencesKey("max_cache_size")
        private val PREFERRED_PROVIDER_KEY = stringPreferencesKey("preferred_provider")
        private val INVIDIOUS_INSTANCE_KEY = stringPreferencesKey("invidious_instance")
        private val YOUTUBE_METHOD_KEY = stringPreferencesKey("youtube_method")
    }
    
    override fun observeSettings(): Flow<Settings> {
        return dataStore.data.map { preferences ->
            Settings(
                themeMode = preferences[THEME_MODE_KEY]?.let { ThemeMode.valueOf(it) } ?: ThemeMode.SYSTEM,
                language = preferences[LANGUAGE_KEY] ?: "en",
                audioQuality = preferences[AUDIO_QUALITY_KEY]?.let { AudioQuality.valueOf(it) } ?: AudioQuality.HIGH,
                downloadQuality = preferences[DOWNLOAD_QUALITY_KEY]?.let { AudioQuality.valueOf(it) } ?: AudioQuality.MEDIUM,
                autoDownload = preferences[AUTO_DOWNLOAD_KEY] ?: false,
                downloadOnlyOnWifi = preferences[DOWNLOAD_ONLY_ON_WIFI_KEY] ?: true,
                skipSilence = preferences[SKIP_SILENCE_KEY] ?: false,
                normalizeAudio = preferences[NORMALIZE_AUDIO_KEY] ?: false,
                showLyrics = preferences[SHOW_LYRICS_KEY] ?: true,
                sleepTimer = preferences[SLEEP_TIMER_KEY]?.takeIf { it > 0 },
                cacheSize = preferences[CACHE_SIZE_KEY] ?: 0L,
                maxCacheSize = preferences[MAX_CACHE_SIZE_KEY] ?: 1024 * 1024 * 1024L,
                preferredProvider = preferences[PREFERRED_PROVIDER_KEY] ?: "local",
                invidiousInstance = preferences[INVIDIOUS_INSTANCE_KEY] ?: "https://yewtu.be",
                youtubeMethod = preferences[YOUTUBE_METHOD_KEY]?.let { YouTubeMethod.valueOf(it) } ?: YouTubeMethod.INVIDIOUS
            )
        }
    }
    
    override suspend fun getSettings(): Result<Settings> {
        return try {
            val settings = observeSettings().first()
            Result.success(settings)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun updateSettings(settings: Settings): Result<Settings> {
        return try {
            dataStore.edit { preferences ->
                preferences[THEME_MODE_KEY] = settings.themeMode.name
                preferences[LANGUAGE_KEY] = settings.language
                preferences[AUDIO_QUALITY_KEY] = settings.audioQuality.name
                preferences[DOWNLOAD_QUALITY_KEY] = settings.downloadQuality.name
                preferences[AUTO_DOWNLOAD_KEY] = settings.autoDownload
                preferences[DOWNLOAD_ONLY_ON_WIFI_KEY] = settings.downloadOnlyOnWifi
                preferences[SKIP_SILENCE_KEY] = settings.skipSilence
                preferences[NORMALIZE_AUDIO_KEY] = settings.normalizeAudio
                preferences[SHOW_LYRICS_KEY] = settings.showLyrics
                preferences[SLEEP_TIMER_KEY] = settings.sleepTimer ?: 0L
                preferences[CACHE_SIZE_KEY] = settings.cacheSize
                preferences[MAX_CACHE_SIZE_KEY] = settings.maxCacheSize
                preferences[PREFERRED_PROVIDER_KEY] = settings.preferredProvider
                preferences[INVIDIOUS_INSTANCE_KEY] = settings.invidiousInstance
                preferences[YOUTUBE_METHOD_KEY] = settings.youtubeMethod.name
            }
            Result.success(settings)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun setThemeMode(theme: ThemeMode): Result<Unit> {
        return try {
            dataStore.edit { preferences ->
                preferences[THEME_MODE_KEY] = theme.name
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun setLanguage(language: String): Result<Unit> {
        return try {
            dataStore.edit { preferences ->
                preferences[LANGUAGE_KEY] = language
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun setAudioQuality(quality: AudioQuality): Result<Unit> {
        return try {
            dataStore.edit { preferences ->
                preferences[AUDIO_QUALITY_KEY] = quality.name
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun setDownloadQuality(quality: AudioQuality): Result<Unit> {
        return try {
            dataStore.edit { preferences ->
                preferences[DOWNLOAD_QUALITY_KEY] = quality.name
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun setAutoDownload(enabled: Boolean): Result<Unit> {
        return try {
            dataStore.edit { preferences ->
                preferences[AUTO_DOWNLOAD_KEY] = enabled
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun setDownloadOnlyOnWifi(enabled: Boolean): Result<Unit> {
        return try {
            dataStore.edit { preferences ->
                preferences[DOWNLOAD_ONLY_ON_WIFI_KEY] = enabled
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun setSkipSilence(enabled: Boolean): Result<Unit> {
        return try {
            dataStore.edit { preferences ->
                preferences[SKIP_SILENCE_KEY] = enabled
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun setNormalizeAudio(enabled: Boolean): Result<Unit> {
        return try {
            dataStore.edit { preferences ->
                preferences[NORMALIZE_AUDIO_KEY] = enabled
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun setShowLyrics(enabled: Boolean): Result<Unit> {
        return try {
            dataStore.edit { preferences ->
                preferences[SHOW_LYRICS_KEY] = enabled
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun setSleepTimer(duration: Long?): Result<Unit> {
        return try {
            dataStore.edit { preferences ->
                preferences[SLEEP_TIMER_KEY] = duration ?: 0L
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun setPreferredProvider(provider: String): Result<Unit> {
        return try {
            dataStore.edit { preferences ->
                preferences[PREFERRED_PROVIDER_KEY] = provider
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun setInvidiousInstance(instance: String): Result<Unit> {
        return try {
            dataStore.edit { preferences ->
                preferences[INVIDIOUS_INSTANCE_KEY] = instance
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun setYouTubeMethod(method: YouTubeMethod): Result<Unit> {
        return try {
            dataStore.edit { preferences ->
                preferences[YOUTUBE_METHOD_KEY] = method.name
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun clearCache(): Result<Unit> {
        return try {
            dataStore.edit { preferences ->
                preferences[CACHE_SIZE_KEY] = 0L
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
