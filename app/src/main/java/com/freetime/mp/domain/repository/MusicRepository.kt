package com.freetime.mp.domain.repository

import com.freetime.mp.domain.model.Song
import com.freetime.mp.domain.model.Album
import com.freetime.mp.domain.model.Artist
import com.freetime.mp.domain.model.Playlist
import com.freetime.mp.domain.model.SearchResult
import com.freetime.mp.domain.model.QueueItem
import com.freetime.mp.domain.model.PlaybackState
import com.freetime.mp.domain.model.RepeatMode
import kotlinx.coroutines.flow.Flow

interface MusicRepository {
    suspend fun search(query: String, provider: String): Result<SearchResult>
    suspend fun getSong(id: String, provider: String): Result<Song>
    suspend fun getAlbum(id: String, provider: String): Result<Album>
    suspend fun getArtist(id: String, provider: String): Result<Artist>
    suspend fun getPlaylist(id: String, provider: String): Result<Playlist>
    suspend fun getStreamUrl(song: Song): Result<String>
    suspend fun getLyrics(song: Song): Result<String>
    
    suspend fun getLocalSongs(): Result<List<Song>>
    suspend fun getLocalAlbums(): Result<List<Album>>
    suspend fun getLocalArtists(): Result<List<Artist>>
    suspend fun getLocalPlaylists(): Result<List<Playlist>>
    
    suspend fun createPlaylist(name: String, description: String?): Result<Playlist>
    suspend fun updatePlaylist(playlist: Playlist): Result<Playlist>
    suspend fun deletePlaylist(playlistId: String): Result<Unit>
    suspend fun addToPlaylist(playlistId: String, song: Song): Result<Unit>
    suspend fun removeFromPlaylist(playlistId: String, songId: String): Result<Unit>
    
    fun observePlaybackState(): Flow<PlaybackState>
    suspend fun playSong(song: Song)
    suspend fun pausePlayback()
    suspend fun resumePlayback()
    suspend fun skipToNext()
    suspend fun skipToPrevious()
    suspend fun seekTo(position: Long)
    suspend fun setRepeatMode(mode: RepeatMode)
    suspend fun setShuffleMode(enabled: Boolean)
    suspend fun addToQueue(song: Song)
    suspend fun removeFromQueue(queueItem: QueueItem)
    suspend fun reorderQueue(fromIndex: Int, toIndex: Int)
    suspend fun clearQueue()
    
    suspend fun downloadSong(song: Song): Result<Unit>
    suspend fun removeDownload(song: Song): Result<Unit>
    suspend fun getDownloadedSongs(): Result<List<Song>>
    suspend fun isDownloaded(song: Song): Boolean
}
