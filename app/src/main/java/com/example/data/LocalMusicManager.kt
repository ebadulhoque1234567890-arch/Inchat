package com.example.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import java.io.File
import java.util.UUID

data class LocalSong(
    val id: String = "",
    val name: String = "",
    val artist: String = "Unknown",
    val album: String = "Unknown",
    val durationMs: Long = 0L,
    val fileSize: Long = 0L,
    val filePath: String = "",
    val coverImage: String = "", // e.g. "cover_grad_1", "cover_grad_2", etc.
    val isFavorite: Boolean = false,
    val isRecentlyPlayed: Boolean = false,
    val addedAt: Long = System.currentTimeMillis()
)

object LocalMusicManager {

    private const val PREFS_NAME = "InFriendMusicPrefs"
    private const val FAVORITES_KEY = "favorite_songs"
    private const val RECENT_KEY = "recent_songs"

    // 5 Gorgeous Built-in Test/Preloaded Streams (using SoundHelix public tracks)
    private val PRELOADED_SONGS = listOf(
        LocalSong(
            id = "preset_cosmic_lullaby",
            name = "Cosmic Lullaby",
            artist = "Galactic Dreams",
            album = "Nebula Chill",
            durationMs = 372000L, // 6:12
            fileSize = 14300000L,
            filePath = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            coverImage = "gradient_purple",
            addedAt = 1000L
        ),
        LocalSong(
            id = "preset_neon_pulse",
            name = "Neon Pulse",
            artist = "Cyberwave Retro",
            album = "Retro Future",
            durationMs = 423000L, // 7:03
            fileSize = 16200000L,
            filePath = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
            coverImage = "gradient_neon",
            addedAt = 2000L
        ),
        LocalSong(
            id = "preset_acoustic_breeze",
            name = "Acoustic Breeze",
            artist = "Forest Whispers",
            album = "Organic Acoustic",
            durationMs = 302000L, // 5:02
            fileSize = 11600000L,
            filePath = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
            coverImage = "gradient_sunset",
            addedAt = 3000L
        ),
        LocalSong(
            id = "preset_lofi_cafe",
            name = "Lo-Fi Cafe",
            artist = "Midnight Coffee",
            album = "Rain & Chill",
            durationMs = 302000L,
            fileSize = 11600000L,
            filePath = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
            coverImage = "gradient_ocean",
            addedAt = 4000L
        ),
        LocalSong(
            id = "preset_ludo_arena",
            name = "Ludo Arena Theme",
            artist = "InFriend Beats",
            album = "Party Anthems",
            durationMs = 343000L, // 5:43
            fileSize = 13100000L,
            filePath = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3",
            coverImage = "gradient_neon",
            addedAt = 5000L
        )
    )

    fun getPreloadedSongs(): List<LocalSong> = PRELOADED_SONGS

    /**
     * Scans the local device storage for real audio files.
     * Merges them with the default preloaded songs so the app is always fully populated!
     */
    fun scanDeviceSongs(context: Context): List<LocalSong> {
        val songsList = mutableListOf<LocalSong>()
        
        // Add preloaded preset tracks
        songsList.addAll(PRELOADED_SONGS)

        // Check for read permission
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
            context,
            "android.permission.READ_MEDIA_AUDIO"
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            return markFavoritesAndRecents(context, songsList)
        }

        val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.DATA
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"

        try {
            context.contentResolver.query(uri, projection, selection, null, sortOrder)?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
                val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)

                var count = 0
                while (cursor.moveToNext() && count < 200) { // Safety limit
                    val id = cursor.getLong(idColumn).toString()
                    val title = cursor.getString(titleColumn) ?: "Unknown Track"
                    val artist = cursor.getString(artistColumn) ?: "Unknown Artist"
                    val album = cursor.getString(albumColumn) ?: "Unknown Album"
                    val duration = cursor.getLong(durationColumn)
                    val size = cursor.getLong(sizeColumn)
                    val data = cursor.getString(dataColumn) ?: ""

                    // Map cover covers randomly based on title hash for cool design
                    val randomCovers = listOf("gradient_purple", "gradient_sunset", "gradient_ocean", "gradient_neon")
                    val cover = randomCovers[Math.abs(title.hashCode()) % randomCovers.size]

                    songsList.add(
                        LocalSong(
                            id = id,
                            name = title,
                            artist = artist,
                            album = album,
                            durationMs = duration,
                            fileSize = size,
                            filePath = data,
                            coverImage = cover,
                            addedAt = System.currentTimeMillis() - (count * 60000L)
                        )
                    )
                    count++
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return markFavoritesAndRecents(context, songsList)
    }

    private fun markFavoritesAndRecents(context: Context, list: List<LocalSong>): List<LocalSong> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val favorites = prefs.getStringSet(FAVORITES_KEY, emptySet()) ?: emptySet()
        val recents = prefs.getStringSet(RECENT_KEY, emptySet()) ?: emptySet()

        return list.map { song ->
            song.copy(
                isFavorite = favorites.contains(song.id),
                isRecentlyPlayed = recents.contains(song.id)
            )
        }
    }

    fun toggleFavorite(context: Context, songId: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val favorites = prefs.getStringSet(FAVORITES_KEY, emptySet())?.toMutableSet() ?: mutableSetOf()
        if (favorites.contains(songId)) {
            favorites.remove(songId)
        } else {
            favorites.add(songId)
        }
        prefs.edit().putStringSet(FAVORITES_KEY, favorites).apply()
    }

    fun addToRecent(context: Context, songId: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val recents = prefs.getStringSet(RECENT_KEY, emptySet())?.toMutableSet() ?: mutableSetOf()
        recents.add(songId)
        prefs.edit().putStringSet(RECENT_KEY, recents).apply()
    }
}
