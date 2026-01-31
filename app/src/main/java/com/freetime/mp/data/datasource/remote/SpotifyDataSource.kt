package com.freetime.mp.data.datasource.remote

import com.freetime.mp.domain.model.Song
import com.freetime.mp.domain.model.Album
import com.freetime.mp.domain.model.Artist
import com.freetime.mp.domain.model.Playlist
import com.freetime.mp.domain.model.SearchResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpotifyDataSource @Inject constructor() {
    
    suspend fun search(query: String): Result<SearchResult> = withContext(Dispatchers.IO) {
        try {
            val mockSongs = listOf(
                Song(
                    id = "spotify_track_1",
                    title = "Mock Spotify Song 1",
                    artists = listOf("Mock Artist 1"),
                    album = "Mock Album 1",
                    duration = 180000L,
                    artworkUrl = "https://example.com/spotify_artwork1.jpg",
                    streamUrl = "https://example.com/spotify_stream1.mp3",
                    provider = "spotify"
                ),
                Song(
                    id = "spotify_track_2",
                    title = "Mock Spotify Song 2",
                    artists = listOf("Mock Artist 2"),
                    album = "Mock Album 2",
                    duration = 210000L,
                    artworkUrl = "https://example.com/spotify_artwork2.jpg",
                    streamUrl = "https://example.com/spotify_stream2.mp3",
                    provider = "spotify"
                )
            )
            
            val mockAlbums = listOf(
                Album(
                    id = "spotify_album_1",
                    name = "Mock Album 1",
                    artist = "Mock Artist 1",
                    tracks = mockSongs,
                    artworkUrl = "https://example.com/spotify_album1.jpg",
                    releaseDate = "2023-01-01",
                    totalTracks = 10,
                    provider = "spotify"
                )
            )
            
            val mockArtists = listOf(
                Artist(
                    id = "spotify_artist_1",
                    name = "Mock Artist 1",
                    albums = mockAlbums,
                    topTracks = mockSongs,
                    artworkUrl = "https://example.com/spotify_artist1.jpg",
                    subscriberCount = 1000000L,
                    provider = "spotify"
                )
            )
            
            val mockPlaylists = listOf(
                Playlist(
                    id = "spotify_playlist_1",
                    name = "My Favorites",
                    description = "My favorite Spotify tracks",
                    tracks = mockSongs,
                    artworkUrl = "https://example.com/spotify_playlist1.jpg",
                    isEditable = false,
                    trackCount = mockSongs.size,
                    duration = mockSongs.sumOf { it.duration },
                    provider = "spotify"
                )
            )
            
            Result.success(
                SearchResult(
                    songs = mockSongs.filter { 
                        query.isBlank() || 
                        it.title.contains(query, ignoreCase = true) || 
                        it.artists.any { artist -> artist.contains(query, ignoreCase = true) }
                    },
                    albums = mockAlbums,
                    artists = mockArtists,
                    playlists = mockPlaylists
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getSong(id: String): Result<Song> = withContext(Dispatchers.IO) {
        try {
            val mockSong = Song(
                id = id,
                title = "Mock Spotify Song $id",
                artists = listOf("Mock Artist"),
                album = "Mock Album",
                duration = 200000L,
                artworkUrl = "https://example.com/spotify_artwork.jpg",
                streamUrl = "https://example.com/spotify_stream.mp3",
                provider = "spotify"
            )
            Result.success(mockSong)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getStreamUrl(song: Song): Result<String> = withContext(Dispatchers.IO) {
        try {
            Result.success("https://example.com/spotify/stream/${song.id}")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getLyrics(song: Song): Result<String> = withContext(Dispatchers.IO) {
        try {
            val mockLyrics = """
                [Verse 1]
                Mock lyrics for ${song.title}
                This is a placeholder for actual lyrics
                
                [Chorus]
                Mock chorus lyrics
                Repeat this part
                
                [Bridge]
                Mock bridge lyrics
                Different section here
                
                [Outro]
                Mock outro lyrics
                Song ends here
            """.trimIndent()
            Result.success(mockLyrics)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
