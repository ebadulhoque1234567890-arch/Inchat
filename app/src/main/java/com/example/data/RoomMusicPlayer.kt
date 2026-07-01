package com.example.data

import android.content.Context
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

object RoomMusicPlayer {

    private const val TAG = "RoomMusicPlayer"
    private var mediaPlayer: MediaPlayer? = null
    
    // Scanned device songs + presets
    private val _allAvailableSongs = MutableStateFlow<List<LocalSong>>(emptyList())
    val allAvailableSongs: StateFlow<List<LocalSong>> = _allAvailableSongs

    // Active playlist in local room memory
    private val _currentPlaylist = MutableStateFlow<List<LocalSong>>(emptyList())
    val currentPlaylist: StateFlow<List<LocalSong>> = _currentPlaylist

    // Saved playlists map (Playlist name -> List of songs)
    private val _savedPlaylists = MutableStateFlow<Map<String, List<LocalSong>>>(
        mapOf(
            "My Favorite Lounge" to LocalMusicManager.getPreloadedSongs().take(3),
            "Party Beats 🎉" to LocalMusicManager.getPreloadedSongs().takeLast(2)
        )
    )
    val savedPlaylists: StateFlow<Map<String, List<LocalSong>>> = _savedPlaylists

    // Local listening volumes (independent per user - does not affect others)
    var localMusicVolume = MutableStateFlow(0.7f)
    var localVoiceChatVolume = MutableStateFlow(0.8f)
    var localMicrophoneVolume = MutableStateFlow(1.0f)
    var isMusicMuted = MutableStateFlow(false)

    // Current local playback state
    private val _currentPlayingSong = MutableStateFlow<LocalSong?>(null)
    val currentPlayingSong: StateFlow<LocalSong?> = _currentPlayingSong

    private val _playbackState = MutableStateFlow("STOPPED") // "PLAYING", "PAUSED", "STOPPED"
    val playbackState: StateFlow<String> = _playbackState

    private val _playbackPosition = MutableStateFlow(0L)
    val playbackPosition: StateFlow<Long> = _playbackPosition

    private var progressJob: Job? = null
    private val playerScope = CoroutineScope(Dispatchers.Main + Job())

    // Flag to temporarily disable syncing loop when dragging slider
    var isUserDraggingSlider = false

    // Initialize/scan available songs
    fun init(context: Context) {
        _allAvailableSongs.value = LocalMusicManager.scanDeviceSongs(context)
        // Set up initial active playlist
        _currentPlaylist.value = LocalMusicManager.getPreloadedSongs()
    }

    private fun getOrCreatePlayer(): MediaPlayer {
        if (mediaPlayer == null) {
            mediaPlayer = MediaPlayer().apply {
                setOnCompletionListener {
                    handleSongCompletion()
                }
                setOnPreparedListener { mp ->
                    // Set current volume
                    val vol = if (isMusicMuted.value) 0f else localMusicVolume.value
                    mp.setVolume(vol, vol)
                    mp.start()
                    _playbackState.value = "PLAYING"
                    startProgressTracker()
                    
                    // Fire Firebase sync update if we are the current controller
                    triggerFirebaseStateSync()
                }
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "MediaPlayer Error: what=$what, extra=$extra")
                    _playbackState.value = "STOPPED"
                    true
                }
            }
        }
        return mediaPlayer!!
    }

    fun playSongDirectly(song: LocalSong, startPosMs: Long = 0L) {
        try {
            val player = getOrCreatePlayer()
            player.reset()
            
            _currentPlayingSong.value = song
            _playbackPosition.value = startPosMs

            // Set source
            player.setDataSource(song.filePath)
            _playbackState.value = "PREPARING"
            player.prepareAsync()
            
            // If prepared is delayed, we still set initial position
            if (startPosMs > 0) {
                player.setOnPreparedListener { mp ->
                    val vol = if (isMusicMuted.value) 0f else localMusicVolume.value
                    mp.setVolume(vol, vol)
                    mp.seekTo(startPosMs.toInt())
                    mp.start()
                    _playbackState.value = "PLAYING"
                    startProgressTracker()
                    triggerFirebaseStateSync()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error playing song: ${e.message}")
            _playbackState.value = "STOPPED"
        }
    }

    fun pause() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                _playbackState.value = "PAUSED"
                stopProgressTracker()
                triggerFirebaseStateSync()
            }
        }
    }

    fun resume() {
        mediaPlayer?.let {
            val vol = if (isMusicMuted.value) 0f else localMusicVolume.value
            it.setVolume(vol, vol)
            it.start()
            _playbackState.value = "PLAYING"
            startProgressTracker()
            triggerFirebaseStateSync()
        } ?: run {
            // If no song is loaded, play first in playlist
            val playlist = _currentPlaylist.value
            if (playlist.isNotEmpty()) {
                playSongDirectly(playlist.first())
            }
        }
    }

    fun stop() {
        mediaPlayer?.let {
            if (it.isPlaying || _playbackState.value == "PAUSED") {
                it.stop()
            }
            it.reset()
        }
        _playbackState.value = "STOPPED"
        _playbackPosition.value = 0L
        _currentPlayingSong.value = null
        stopProgressTracker()
        triggerFirebaseStateSync()
    }

    fun seekTo(positionMs: Long) {
        mediaPlayer?.let {
            it.seekTo(positionMs.toInt())
            _playbackPosition.value = positionMs
            if (_playbackState.value == "PLAYING" && !it.isPlaying) {
                it.start()
            }
            triggerFirebaseStateSync()
        }
    }

    fun setVolume(volume: Float) {
        localMusicVolume.value = volume
        if (!isMusicMuted.value) {
            mediaPlayer?.setVolume(volume, volume)
        }
    }

    fun toggleMute() {
        isMusicMuted.value = !isMusicMuted.value
        val vol = if (isMusicMuted.value) 0f else localMusicVolume.value
        mediaPlayer?.setVolume(vol, vol)
    }

    // Playlist Operations
    fun addSongToPlaylist(song: LocalSong) {
        if (!_currentPlaylist.value.any { it.id == song.id }) {
            _currentPlaylist.value = _currentPlaylist.value + song
            triggerPlaylistSync()
        }
    }

    fun removeSongFromPlaylist(songId: String) {
        _currentPlaylist.value = _currentPlaylist.value.filter { it.id != songId }
        if (_currentPlayingSong.value?.id == songId) {
            stop()
        }
        triggerPlaylistSync()
    }

    fun clearPlaylist() {
        _currentPlaylist.value = emptyList()
        stop()
        triggerPlaylistSync()
    }

    fun reorderPlaylist(from: Int, to: Int) {
        val list = _currentPlaylist.value.toMutableList()
        if (from in list.indices && to in list.indices) {
            val element = list.removeAt(from)
            list.add(to, element)
            _currentPlaylist.value = list
            triggerPlaylistSync()
        }
    }

    fun savePlaylist(name: String) {
        if (name.isNotBlank()) {
            val saved = _savedPlaylists.value.toMutableMap()
            saved[name] = _currentPlaylist.value
            _savedPlaylists.value = saved
        }
    }

    fun loadPlaylist(name: String) {
        _savedPlaylists.value[name]?.let { loadedList ->
            _currentPlaylist.value = loadedList
            stop()
            triggerPlaylistSync()
        }
    }

    fun duplicatePlaylist(name: String, newName: String) {
        _savedPlaylists.value[name]?.let { loadedList ->
            val saved = _savedPlaylists.value.toMutableMap()
            saved[newName] = loadedList
            _savedPlaylists.value = saved
        }
    }

    fun setPlaylistSilently(list: List<LocalSong>) {
        _currentPlaylist.value = list
    }

    // Private helpers
    private fun startProgressTracker() {
        stopProgressTracker()
        progressJob = playerScope.launch {
            while (true) {
                delay(1000L)
                mediaPlayer?.let {
                    if (it.isPlaying && !isUserDraggingSlider) {
                        _playbackPosition.value = it.currentPosition.toLong()
                        // Periodic soft sync update to firebase every 3 seconds to save bandwidth
                        if (it.currentPosition % 3000 < 1000) {
                            triggerFirebaseStateSync(isSoftProgressUpdate = true)
                        }
                    }
                }
            }
        }
    }

    private fun stopProgressTracker() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun handleSongCompletion() {
        val room = FirebaseManager.currentJoinedRoom.value ?: return
        val playlist = _currentPlaylist.value
        if (playlist.isEmpty()) {
            stop()
            return
        }

        val repeatMode = room.bgmRepeatMode
        val shuffleEnabled = room.bgmShuffleEnabled

        val currentSong = _currentPlayingSong.value
        val currentIndex = playlist.indexOfFirst { it.id == currentSong?.id }

        when {
            repeatMode == "ONE" && currentSong != null -> {
                // Replay current song
                playSongDirectly(currentSong, 0L)
            }
            shuffleEnabled -> {
                // Pick a random song that is not the current one (if possible)
                val filtered = playlist.filter { it.id != currentSong?.id }
                val nextSong = if (filtered.isNotEmpty()) filtered.random() else playlist.random()
                playSongDirectly(nextSong, 0L)
            }
            currentIndex != -1 && currentIndex < playlist.size - 1 -> {
                // Next song in order
                playSongDirectly(playlist[currentIndex + 1], 0L)
            }
            repeatMode == "ALL" -> {
                // Loop back to start
                playSongDirectly(playlist.first(), 0L)
            }
            else -> {
                stop()
            }
        }
    }

    /**
     * Propagates local player state to FirebaseManager's active joined room.
     */
    private fun triggerFirebaseStateSync(isSoftProgressUpdate: Boolean = false) {
        val currentRoom = FirebaseManager.currentJoinedRoom.value ?: return
        val currentUserId = FirebaseManager.currentUserProfile.value?.uid ?: return
        val currentUserName = FirebaseManager.currentUserProfile.value?.name ?: "Host"

        // Only the active controller can sync the states to Firebase
        val isController = currentRoom.bgmControllerId.isEmpty() || currentRoom.bgmControllerId == currentUserId
        if (!isController) return

        val song = _currentPlayingSong.value
        val state = _playbackState.value

        // Prevent redundant Firestore updates if nothing major changed
        if (isSoftProgressUpdate && state != "PLAYING") return

        FirebaseManager.updateRoomBgmState(
            songId = song?.id ?: "",
            songName = song?.name ?: "",
            songArtist = song?.artist ?: "",
            songCover = song?.coverImage ?: "",
            songDuration = song?.durationMs ?: 0L,
            position = _playbackPosition.value,
            state = state,
            controllerId = currentUserId,
            controllerName = currentUserName
        )
    }

    private fun triggerPlaylistSync() {
        val currentRoom = FirebaseManager.currentJoinedRoom.value ?: return
        val currentUserId = FirebaseManager.currentUserProfile.value?.uid ?: return
        
        // Sync playlist of ids
        val serializedPlaylist = _currentPlaylist.value.map { "${it.id}|${it.name}|${it.artist}|${it.album}|${it.durationMs}|${it.fileSize}|${it.filePath}|${it.coverImage}" }
        
        FirebaseManager.updateRoomBgmPlaylist(serializedPlaylist)
    }

    /**
     * Decodes serialized playlist back to local song objects
     */
    fun parseSerializedPlaylist(serialized: List<String>): List<LocalSong> {
        return serialized.mapNotNull { item ->
            try {
                val parts = item.split("|")
                if (parts.size >= 8) {
                    LocalSong(
                        id = parts[0],
                        name = parts[1],
                        artist = parts[2],
                        album = parts[3],
                        durationMs = parts[4].toLongOrNull() ?: 0L,
                        fileSize = parts[5].toLongOrNull() ?: 0L,
                        filePath = parts[6],
                        coverImage = parts[7]
                    )
                } else null
            } catch (e: Exception) {
                null
            }
        }
    }

    fun release() {
        stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
