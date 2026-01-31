package com.freetime.mp.data.datasource.local

import android.content.Context
import android.provider.MediaStore
import com.freetime.mp.domain.model.Song
import com.freetime.mp.domain.model.Album
import com.freetime.mp.domain.model.Artist
import com.freetime.mp.domain.model.Playlist
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalMusicDataSource @Inject constructor(
    private val context: Context
) {
    
    suspend fun getAllSongs(): Result<List<Song>> = withContext(Dispatchers.IO) {
        try {
            val songs = mutableListOf<Song>()
            val projection = arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.ALBUM,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.DATA,
                MediaStore.Audio.Media.ALBUM_ID
            )
            
            val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
            val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"
            
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                null,
                sortOrder
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
                val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn).toString()
                    val title = cursor.getString(titleColumn) ?: "Unknown"
                    val artist = cursor.getString(artistColumn) ?: "Unknown Artist"
                    val album = cursor.getString(albumColumn)
                    val duration = cursor.getLong(durationColumn)
                    val filePath = cursor.getString(dataColumn)
                    val albumId = cursor.getLong(albumIdColumn)
                    
                    val artworkUri = android.net.Uri.withAppendedPath(
                        MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI,
                        albumId.toString()
                    ).toString()
                    
                    songs.add(
                        Song(
                            id = id,
                            title = title,
                            artists = listOf(artist),
                            album = album,
                            duration = duration,
                            artworkUrl = artworkUri,
                            streamUrl = "file://$filePath",
                            isLocal = true,
                            filePath = filePath,
                            provider = "local"
                        )
                    )
                }
            }
            
            Result.success(songs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getAlbums(): Result<List<Album>> = withContext(Dispatchers.IO) {
        try {
            val albums = mutableListOf<Album>()
            val songsResult = getAllSongs()
            
            if (songsResult.isSuccess) {
                val songs = songsResult.getOrThrow()
                val albumMap = mutableMapOf<String, MutableList<Song>>()
                
                songs.forEach { song ->
                    song.album?.let { album ->
                        albumMap.getOrPut(album) { mutableListOf() }.add(song)
                    }
                }
                
                albumMap.forEach { (albumName, albumSongs) ->
                    albums.add(
                        Album(
                            id = albumName.hashCode().toString(),
                            name = albumName,
                            artist = albumSongs.firstOrNull()?.artists?.firstOrNull() ?: "Unknown",
                            tracks = albumSongs,
                            artworkUrl = albumSongs.firstOrNull()?.artworkUrl,
                            releaseDate = null,
                            totalTracks = albumSongs.size,
                            provider = "local"
                        )
                    )
                }
            }
            
            Result.success(albums)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getArtists(): Result<List<Artist>> = withContext(Dispatchers.IO) {
        try {
            val artists = mutableListOf<Artist>()
            val songsResult = getAllSongs()
            
            if (songsResult.isSuccess) {
                val songs = songsResult.getOrThrow()
                val artistMap = mutableMapOf<String, MutableList<Song>>()
                
                songs.forEach { song ->
                    song.artists.forEach { artist ->
                        artistMap.getOrPut(artist) { mutableListOf() }.add(song)
                    }
                }
                
                artistMap.forEach { (artistName, artistSongs) ->
                    artists.add(
                        Artist(
                            id = artistName.hashCode().toString(),
                            name = artistName,
                            albums = emptyList(), // Could be implemented by grouping by album
                            topTracks = artistSongs.take(10),
                            artworkUrl = artistSongs.firstOrNull()?.artworkUrl,
                            subscriberCount = null,
                            provider = "local"
                        )
                    )
                }
            }
            
            Result.success(artists)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getPlaylists(): Result<List<Playlist>> = withContext(Dispatchers.IO) {
        try {
            val playlists = listOf(
                Playlist(
                    id = "all_songs",
                    name = "All Songs",
                    description = "All local music files",
                    tracks = emptyList(), // Will be loaded separately
                    artworkUrl = null,
                    isEditable = false,
                    isLocal = true,
                    trackCount = 0,
                    duration = 0L,
                    provider = "local"
                )
            )
            
            Result.success(playlists)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
