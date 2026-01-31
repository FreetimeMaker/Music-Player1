package com.freetime.mp.data.repository

import com.freetime.mp.domain.model.Song
import com.freetime.mp.domain.model.Album
import com.freetime.mp.domain.model.Artist
import com.freetime.mp.domain.model.Playlist
import com.freetime.mp.domain.model.SearchResult
import com.freetime.mp.domain.model.QueueItem
import com.freetime.mp.domain.model.PlaybackState
import com.freetime.mp.domain.model.RepeatMode
import com.freetime.mp.domain.repository.MusicRepository
import com.freetime.mp.data.datasource.local.LocalMusicDataSource
import com.freetime.mp.data.datasource.remote.SpotifyDataSource
import com.freetime.mp.data.datasource.remote.YouTubeMusicDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MusicRepositoryImpl @Inject constructor(
    private val localDataSource: LocalMusicDataSource,
    private val spotifyDataSource: SpotifyDataSource,
    private val youtubeDataSource: YouTubeMusicDataSource
) : MusicRepository {
    
    private val _playbackState = MutableStateFlow(
        PlaybackState(
            currentSong = null,
            isPlaying = false,
            position = 0L,
            duration = 0L,
            repeatMode = RepeatMode.NONE,
            shuffleMode = false,
            queue = emptyList(),
            currentQueueIndex = -1
        )
    )
    
    override suspend fun search(query: String, provider: String): Result<SearchResult> {
        return when (provider) {
            "local" -> {
                val songsResult = localDataSource.getAllSongs()
                songsResult.map { songs ->
                    SearchResult(
                        songs = songs.filter { 
                            query.isBlank() || 
                            it.title.contains(query, ignoreCase = true) || 
                            it.artists.any { artist -> artist.contains(query, ignoreCase = true) }
                        },
                        albums = emptyList(),
                        artists = emptyList(),
                        playlists = emptyList()
                    )
                }
            }
            "spotify" -> spotifyDataSource.search(query)
            "youtube_music_invidious", "youtube_music_scraping" -> youtubeDataSource.search(query)
            else -> Result.failure(Exception("Unknown provider: $provider"))
        }
    }
    
    override suspend fun getSong(id: String, provider: String): Result<Song> {
        return when (provider) {
            "spotify" -> spotifyDataSource.getSong(id)
            "youtube_music_invidious", "youtube_music_scraping" -> youtubeDataSource.getSong(id)
            "local" -> {
                val songsResult = localDataSource.getAllSongs()
                songsResult.map { songs ->
                    songs.find { it.id == id }
                        ?: throw Exception("Song not found: $id")
                }
            }
            else -> Result.failure(Exception("Unknown provider: $provider"))
        }
    }
    
    override suspend fun getAlbum(id: String, provider: String): Result<Album> {
        return when (provider) {
            "local" -> {
                val albumsResult = localDataSource.getAlbums()
                albumsResult.map { albums ->
                    albums.find { it.id == id }
                        ?: throw Exception("Album not found: $id")
                }
            }
            else -> Result.failure(Exception("Album retrieval not implemented for provider: $provider"))
        }
    }
    
    override suspend fun getArtist(id: String, provider: String): Result<Artist> {
        return when (provider) {
            "local" -> {
                val artistsResult = localDataSource.getArtists()
                artistsResult.map { artists ->
                    artists.find { it.id == id }
                        ?: throw Exception("Artist not found: $id")
                }
            }
            else -> Result.failure(Exception("Artist retrieval not implemented for provider: $provider"))
        }
    }
    
    override suspend fun getPlaylist(id: String, provider: String): Result<Playlist> {
        return when (provider) {
            "local" -> {
                val playlistsResult = localDataSource.getPlaylists()
                val songsResult = localDataSource.getAllSongs()
                
                if (playlistsResult.isSuccess && songsResult.isSuccess) {
                    val playlists = playlistsResult.getOrThrow()
                    val songs = songsResult.getOrThrow()
                    
                    val playlist = playlists.find { it.id == id }
                        ?: throw Exception("Playlist not found: $id")
                    
                    if (id == "all_songs") {
                        Result.success(playlist.copy(tracks = songs))
                    } else {
                        Result.success(playlist)
                    }
                } else {
                    Result.failure(Exception("Failed to load playlist"))
                }
            }
            else -> Result.failure(Exception("Playlist retrieval not implemented for provider: $provider"))
        }
    }
    
    override suspend fun getStreamUrl(song: Song): Result<String> {
        return when (song.provider) {
            "local" -> Result.success(song.streamUrl ?: "")
            "spotify" -> spotifyDataSource.getStreamUrl(song)
            "youtube_music_invidious", "youtube_music_scraping" -> youtubeDataSource.getStreamUrl(song)
            else -> Result.failure(Exception("Unknown provider: ${song.provider}"))
        }
    }
    
    override suspend fun getLyrics(song: Song): Result<String> {
        return when (song.provider) {
            "spotify" -> spotifyDataSource.getLyrics(song)
            "youtube_music_invidious", "youtube_music_scraping" -> youtubeDataSource.getLyrics(song)
            else -> Result.failure(Exception("Lyrics not available for provider: ${song.provider}"))
        }
    }
    
    override suspend fun getLocalSongs(): Result<List<Song>> {
        return localDataSource.getAllSongs()
    }
    
    override suspend fun getLocalAlbums(): Result<List<Album>> {
        return localDataSource.getAlbums()
    }
    
    override suspend fun getLocalArtists(): Result<List<Artist>> {
        return localDataSource.getArtists()
    }
    
    override suspend fun getLocalPlaylists(): Result<List<Playlist>> {
        return localDataSource.getPlaylists()
    }
    
    override suspend fun createPlaylist(name: String, description: String?): Result<Playlist> {
        return Result.failure(Exception("Playlist creation not implemented"))
    }
    
    override suspend fun updatePlaylist(playlist: Playlist): Result<Playlist> {
        return Result.failure(Exception("Playlist update not implemented"))
    }
    
    override suspend fun deletePlaylist(playlistId: String): Result<Unit> {
        return Result.failure(Exception("Playlist deletion not implemented"))
    }
    
    override suspend fun addToPlaylist(playlistId: String, song: Song): Result<Unit> {
        return Result.failure(Exception("Add to playlist not implemented"))
    }
    
    override suspend fun removeFromPlaylist(playlistId: String, songId: String): Result<Unit> {
        return Result.failure(Exception("Remove from playlist not implemented"))
    }
    
    override fun observePlaybackState(): Flow<PlaybackState> = _playbackState.asStateFlow()
    
    override suspend fun playSong(song: Song) {
        _playbackState.value = _playbackState.value.copy(
            currentSong = song,
            isPlaying = true,
            position = 0L,
            duration = song.duration
        )
    }
    
    override suspend fun pausePlayback() {
        _playbackState.value = _playbackState.value.copy(isPlaying = false)
    }
    
    override suspend fun resumePlayback() {
        _playbackState.value = _playbackState.value.copy(isPlaying = true)
    }
    
    override suspend fun skipToNext() {
        val currentState = _playbackState.value
        val queue = currentState.queue
        val currentIndex = currentState.currentQueueIndex
        
        if (currentIndex < queue.size - 1) {
            val nextItem = queue[currentIndex + 1]
            _playbackState.value = currentState.copy(
                currentSong = nextItem.song,
                isPlaying = true,
                position = 0L,
                duration = nextItem.song.duration,
                currentQueueIndex = currentIndex + 1
            )
        }
    }
    
    override suspend fun skipToPrevious() {
        val currentState = _playbackState.value
        val queue = currentState.queue
        val currentIndex = currentState.currentQueueIndex
        
        if (currentIndex > 0) {
            val previousItem = queue[currentIndex - 1]
            _playbackState.value = currentState.copy(
                currentSong = previousItem.song,
                isPlaying = true,
                position = 0L,
                duration = previousItem.song.duration,
                currentQueueIndex = currentIndex - 1
            )
        }
    }
    
    override suspend fun seekTo(position: Long) {
        _playbackState.value = _playbackState.value.copy(position = position)
    }
    
    override suspend fun setRepeatMode(mode: RepeatMode) {
        _playbackState.value = _playbackState.value.copy(repeatMode = mode)
    }
    
    override suspend fun setShuffleMode(enabled: Boolean) {
        _playbackState.value = _playbackState.value.copy(shuffleMode = enabled)
    }
    
    override suspend fun addToQueue(song: Song) {
        val currentState = _playbackState.value
        val newQueueItem = QueueItem(song = song)
        val newQueue = currentState.queue.toMutableList()
        newQueue.add(newQueueItem)
        
        _playbackState.value = currentState.copy(queue = newQueue)
    }
    
    override suspend fun removeFromQueue(queueItem: QueueItem) {
        val currentState = _playbackState.value
        val newQueue = currentState.queue.toMutableList()
        newQueue.remove(queueItem)
        
        _playbackState.value = currentState.copy(queue = newQueue)
    }
    
    override suspend fun reorderQueue(fromIndex: Int, toIndex: Int) {
        val currentState = _playbackState.value
        val newQueue = currentState.queue.toMutableList()
        val item = newQueue.removeAt(fromIndex)
        newQueue.add(toIndex, item)
        
        _playbackState.value = currentState.copy(queue = newQueue)
    }
    
    override suspend fun clearQueue() {
        _playbackState.value = _playbackState.value.copy(
            queue = emptyList(),
            currentQueueIndex = -1
        )
    }
    
    override suspend fun downloadSong(song: Song): Result<Unit> {
        return Result.failure(Exception("Download not implemented"))
    }
    
    override suspend fun removeDownload(song: Song): Result<Unit> {
        return Result.failure(Exception("Remove download not implemented"))
    }
    
    override suspend fun getDownloadedSongs(): Result<List<Song>> {
        return Result.success(emptyList())
    }
    
    override suspend fun isDownloaded(song: Song): Boolean {
        return false
    }
}
