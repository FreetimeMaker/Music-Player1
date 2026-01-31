package com.freetime.mp.domain.model

data class Song(
    val id: String,
    val title: String,
    val artists: List<String>,
    val album: String?,
    val duration: Long,
    val artworkUrl: String?,
    val streamUrl: String?,
    val isLocal: Boolean = false,
    val filePath: String? = null,
    val lyrics: String? = null,
    val isExplicit: Boolean = false,
    val isDownloaded: Boolean = false,
    val downloadPath: String? = null,
    val provider: String,
    val metadata: Map<String, Any> = emptyMap()
)

data class Album(
    val id: String,
    val name: String,
    val artist: String,
    val tracks: List<Song>,
    val artworkUrl: String?,
    val releaseDate: String?,
    val totalTracks: Int,
    val provider: String
)

data class Artist(
    val id: String,
    val name: String,
    val albums: List<Album>,
    val topTracks: List<Song>,
    val artworkUrl: String?,
    val subscriberCount: Long?,
    val provider: String
)

data class Playlist(
    val id: String,
    val name: String,
    val description: String?,
    val tracks: List<Song>,
    val artworkUrl: String?,
    val isEditable: Boolean,
    val isLocal: Boolean = false,
    val trackCount: Int,
    val duration: Long,
    val provider: String
)

data class SearchResult(
    val songs: List<Song>,
    val albums: List<Album>,
    val artists: List<Artist>,
    val playlists: List<Playlist>
)

data class QueueItem(
    val song: Song,
    val addedAt: Long = System.currentTimeMillis(),
    val addedBy: String? = null
)

data class PlaybackState(
    val currentSong: Song?,
    val isPlaying: Boolean,
    val position: Long,
    val duration: Long,
    val repeatMode: RepeatMode,
    val shuffleMode: Boolean,
    val queue: List<QueueItem>,
    val currentQueueIndex: Int
)

enum class RepeatMode {
    NONE,
    ONE,
    ALL
}
