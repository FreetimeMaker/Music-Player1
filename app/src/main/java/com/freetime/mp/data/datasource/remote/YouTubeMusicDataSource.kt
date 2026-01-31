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
class YouTubeMusicDataSource @Inject constructor() {
    
    suspend fun search(query: String): Result<SearchResult> = withContext(Dispatchers.IO) {
        try {
            val mockSongs = listOf(
                Song(
                    id = "youtube_video_1",
                    title = "Mock YouTube Song 1",
                    artists = listOf("YouTube Channel 1"),
                    album = "YouTube",
                    duration = 240000L,
                    artworkUrl = "https://example.com/youtube_thumb1.jpg",
                    streamUrl = "https://yewtu.be/latest_version?id=youtube_video_1&local=1",
                    provider = "youtube_music_invidious"
                ),
                Song(
                    id = "youtube_video_2",
                    title = "Mock YouTube Song 2",
                    artists = listOf("YouTube Channel 2"),
                    album = "YouTube",
                    duration = 180000L,
                    artworkUrl = "https://example.com/youtube_thumb2.jpg",
                    streamUrl = "https://yewtu.be/latest_version?id=youtube_video_2&local=1",
                    provider = "youtube_music_invidious"
                )
            )
            
            val mockAlbums = listOf(
                Album(
                    id = "youtube_album_1",
                    name = "YouTube Album 1",
                    artist = "YouTube Channel 1",
                    tracks = mockSongs,
                    artworkUrl = "https://example.com/youtube_album1.jpg",
                    releaseDate = "2023-01-01",
                    totalTracks = 12,
                    provider = "youtube_music_invidious"
                )
            )
            
            val mockArtists = listOf(
                Artist(
                    id = "youtube_artist_1",
                    name = "YouTube Channel 1",
                    albums = mockAlbums,
                    topTracks = mockSongs,
                    artworkUrl = "https://example.com/youtube_artist1.jpg",
                    subscriberCount = 500000L,
                    provider = "youtube_music_invidious"
                )
            )
            
            val mockPlaylists = listOf(
                Playlist(
                    id = "youtube_trending",
                    name = "Trending",
                    description = "Trending YouTube music",
                    tracks = mockSongs,
                    artworkUrl = "https://example.com/youtube_trending.jpg",
                    isEditable = false,
                    trackCount = mockSongs.size,
                    duration = mockSongs.sumOf { it.duration },
                    provider = "youtube_music_invidious"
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
                title = "Mock YouTube Song $id",
                artists = listOf("YouTube Channel"),
                album = "YouTube",
                duration = 220000L,
                artworkUrl = "https://example.com/youtube_artwork.jpg",
                streamUrl = "https://yewtu.be/latest_version?id=$id&local=1",
                provider = "youtube_music_invidious"
            )
            Result.success(mockSong)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getStreamUrl(song: Song): Result<String> = withContext(Dispatchers.IO) {
        try {
            when (song.provider) {
                "youtube_music_invidious" -> 
                    Result.success("https://yewtu.be/latest_version?id=${song.id}&local=1")
                "youtube_music_scraping" -> 
                    Result.success("https://music.youtube.com/watch?v=${song.id}")
                else -> Result.failure(Exception("Unknown YouTube provider: ${song.provider}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getLyrics(song: Song): Result<String> = withContext(Dispatchers.IO) {
        try {
            val mockLyrics = """
                [Intro]
                YouTube lyrics for ${song.title}
                This is placeholder content
                
                [Verse 1]
                Mock YouTube lyrics
                First verse content
                
                [Chorus]
                Mock YouTube chorus
                Repeat this section
                
                [Verse 2]
                Mock YouTube lyrics
                Second verse content
                
                [Bridge]
                Mock YouTube bridge
                Different lyrics here
                
                [Outro]
                Mock YouTube outro
                Song conclusion
            """.trimIndent()
            Result.success(mockLyrics)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
