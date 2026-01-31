package com.freetime.mp.domain.model

data class Settings(
    val theme: ThemeMode,
    val language: String,
    val audioQuality: AudioQuality,
    val downloadQuality: AudioQuality,
    val autoDownload: Boolean,
    val downloadOnlyOnWifi: Boolean,
    val skipSilence: Boolean,
    val normalizeAudio: Boolean,
    val showLyrics: Boolean,
    val sleepTimer: Long?, // in milliseconds
    val cacheSize: Long,
    val maxCacheSize: Long,
    val preferredProvider: String,
    val invidiousInstance: String,
    val youtubeMethod: YouTubeMethod
)

enum class ThemeMode {
    LIGHT,
    DARK,
    BLACK,
    SYSTEM
}

enum class AudioQuality {
    LOW,
    MEDIUM,
    HIGH,
    LOSSLESS
}

enum class YouTubeMethod {
    INVIDIOUS,
    SCRAPING,
    DISABLED
}

data class Download(
    val id: String,
    val song: Song,
    val progress: Float,
    val status: DownloadStatus,
    val filePath: String?,
    val fileSize: Long,
    val downloadedSize: Long,
    val startedAt: Long,
    val completedAt: Long?
)

enum class DownloadStatus {
    PENDING,
    DOWNLOADING,
    COMPLETED,
    FAILED,
    PAUSED,
    CANCELLED
}

data class Lyrics(
    val id: String,
    val songId: String,
    val lines: List<LyricsLine>,
    val isSynced: Boolean,
    val source: String,
    val language: String
)

data class LyricsLine(
    val text: String,
    val startTime: Long,
    val endTime: Long?
)
