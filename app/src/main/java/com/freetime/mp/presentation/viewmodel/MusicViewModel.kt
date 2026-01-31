package com.freetime.mp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.freetime.mp.domain.model.Song
import com.freetime.mp.domain.model.Album
import com.freetime.mp.domain.model.Artist
import com.freetime.mp.domain.model.Playlist
import com.freetime.mp.domain.model.SearchResult
import com.freetime.mp.domain.model.QueueItem
import com.freetime.mp.domain.model.PlaybackState
import com.freetime.mp.domain.model.RepeatMode
import com.freetime.mp.domain.repository.MusicRepository
import com.freetime.mp.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MusicViewModel @Inject constructor(
    private val musicRepository: MusicRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    
    // Search state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    private val _searchResults = MutableStateFlow<SearchResult?>(null)
    val searchResults: StateFlow<SearchResult?> = _searchResults.asStateFlow()
    
    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()
    
    private val _searchError = MutableStateFlow<String?>(null)
    val searchError: StateFlow<String?> = _searchError.asStateFlow()
    
    // Current provider
    private val _currentProvider = MutableStateFlow("local")
    val currentProvider: StateFlow<String> = _currentProvider.asStateFlow()
    
    // Local music
    private val _localSongs = MutableStateFlow<List<Song>>(emptyList())
    val localSongs: StateFlow<List<Song>> = _localSongs.asStateFlow()
    
    private val _localAlbums = MutableStateFlow<List<Album>>(emptyList())
    val localAlbums: StateFlow<List<Album>> = _localAlbums.asStateFlow()
    
    private val _localArtists = MutableStateFlow<List<Artist>>(emptyList())
    val localArtists: StateFlow<List<Artist>> = _localArtists.asStateFlow()
    
    private val _localPlaylists = MutableStateFlow<List<Playlist>>(emptyList())
    val localPlaylists: StateFlow<List<Playlist>> = _localPlaylists.asStateFlow()
    
    // Playback state
    private val _playbackState = MutableStateFlow<PlaybackState?>(null)
    val playbackState: StateFlow<PlaybackState?> = _playbackState.asStateFlow()
    
    init {
        observePlaybackState()
        loadLocalMusic()
        loadPreferredProvider()
    }
    
    private fun observePlaybackState() {
        viewModelScope.launch {
            musicRepository.observePlaybackState().collect { state ->
                _playbackState.value = state
            }
        }
    }
    
    private fun loadLocalMusic() {
        viewModelScope.launch {
            musicRepository.getLocalSongs()
                .onSuccess { songs ->
                    _localSongs.value = songs
                }
                .onFailure { error ->
                    _searchError.value = error.message
                }
            
            musicRepository.getLocalAlbums()
                .onSuccess { albums ->
                    _localAlbums.value = albums
                }
            
            musicRepository.getLocalArtists()
                .onSuccess { artists ->
                    _localArtists.value = artists
                }
            
            musicRepository.getLocalPlaylists()
                .onSuccess { playlists ->
                    _localPlaylists.value = playlists
                }
        }
    }
    
    private fun loadPreferredProvider() {
        viewModelScope.launch {
            settingsRepository.getSettings()
                .onSuccess { settings ->
                    _currentProvider.value = settings.preferredProvider
                }
        }
    }
    
    fun searchSongs(query: String) {
        if (query.isBlank()) {
            _searchResults.value = null
            return
        }
        
        viewModelScope.launch {
            _isSearching.value = true
            _searchError.value = null
            
            musicRepository.search(query, _currentProvider.value)
                .onSuccess { results ->
                    _searchResults.value = results
                }
                .onFailure { error ->
                    _searchError.value = error.message
                }
            
            _isSearching.value = false
        }
    }
    
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }
    
    fun setProvider(provider: String) {
        _currentProvider.value = provider
        viewModelScope.launch {
            settingsRepository.setPreferredProvider(provider)
        }
        // Clear search results when provider changes
        _searchResults.value = null
    }
    
    fun playSong(song: Song) {
        viewModelScope.launch {
            musicRepository.playSong(song)
        }
    }
    
    fun pausePlayback() {
        viewModelScope.launch {
            musicRepository.pausePlayback()
        }
    }
    
    fun resumePlayback() {
        viewModelScope.launch {
            musicRepository.resumePlayback()
        }
    }
    
    fun skipToNext() {
        viewModelScope.launch {
            musicRepository.skipToNext()
        }
    }
    
    fun skipToPrevious() {
        viewModelScope.launch {
            musicRepository.skipToPrevious()
        }
    }
    
    fun seekTo(position: Long) {
        viewModelScope.launch {
            musicRepository.seekTo(position)
        }
    }
    
    fun setRepeatMode(mode: RepeatMode) {
        viewModelScope.launch {
            musicRepository.setRepeatMode(mode)
        }
    }
    
    fun setShuffleMode(enabled: Boolean) {
        viewModelScope.launch {
            musicRepository.setShuffleMode(enabled)
        }
    }
    
    fun addToQueue(song: Song) {
        viewModelScope.launch {
            musicRepository.addToQueue(song)
        }
    }
    
    fun removeFromQueue(queueItem: QueueItem) {
        viewModelScope.launch {
            musicRepository.removeFromQueue(queueItem)
        }
    }
    
    fun reorderQueue(fromIndex: Int, toIndex: Int) {
        viewModelScope.launch {
            musicRepository.reorderQueue(fromIndex, toIndex)
        }
    }
    
    fun clearQueue() {
        viewModelScope.launch {
            musicRepository.clearQueue()
        }
    }
    
    fun getStreamUrl(song: Song, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            musicRepository.getStreamUrl(song)
                .onSuccess { url ->
                    onSuccess(url)
                }
                .onFailure { error ->
                    _searchError.value = error.message
                }
        }
    }
    
    fun getLyrics(song: Song, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            musicRepository.getLyrics(song)
                .onSuccess { lyrics ->
                    onSuccess(lyrics)
                }
                .onFailure { error ->
                    _searchError.value = error.message
                }
        }
    }
    
    fun downloadSong(song: Song) {
        viewModelScope.launch {
            musicRepository.downloadSong(song)
                .onSuccess {
                    // Update song in local list to show it's downloaded
                    val updatedSongs = _localSongs.value.map {
                        if (it.id == song.id) it.copy(isDownloaded = true) else it
                    }
                    _localSongs.value = updatedSongs
                }
                .onFailure { error ->
                    _searchError.value = error.message
                }
        }
    }
    
    fun removeDownload(song: Song) {
        viewModelScope.launch {
            musicRepository.removeDownload(song)
                .onSuccess {
                    // Update song in local list to show it's not downloaded
                    val updatedSongs = _localSongs.value.map {
                        if (it.id == song.id) it.copy(isDownloaded = false) else it
                    }
                    _localSongs.value = updatedSongs
                }
                .onFailure { error ->
                    _searchError.value = error.message
                }
        }
    }
    
    fun clearError() {
        _searchError.value = null
    }
}
