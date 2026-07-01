package com.example.ui.screens

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.*
import com.example.viewmodel.VoiceChatViewModel
import kotlinx.coroutines.launch

// High-fidelity Cosmic Slate Visual Theme
private val CosmicDarkBg = Color(0xFF0F0B1E)
private val CosmicDarkSurface = Color(0xFF16112C)
private val CosmicDarkCard = Color(0xFF221B40)
private val PrimaryNeon = Color(0xFF00FFCC)
private val NeonBlue = Color(0xFF3366FF)
private val AccentGold = Color(0xFFFFD700)
private val AccentPink = Color(0xFFFF2A6D)
private val TextGray = Color(0xFF9EA3C0)

@Composable
fun FullMusicCenterScreen(
    viewModel: VoiceChatViewModel,
    room: VoiceRoom,
    userProfile: UserProfile,
    canUserControlBgm: Boolean,
    onDismiss: () -> Unit
) {
    var activeTab by remember { mutableStateOf("player") } // "player", "library", "playlist"
    var showSettingsDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        CosmicDarkBg,
                        CosmicDarkSurface,
                        Color.Black
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            "InFriend Music Center 🎵",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            if (canUserControlBgm) "Controller Mode (Host/Admin)" else "Listener Mode (Read-Only)",
                            color = if (canUserControlBgm) PrimaryNeon else TextGray,
                            fontSize = 11.sp
                        )
                    }
                }

                if (canUserControlBgm) {
                    IconButton(
                        onClick = { showSettingsDialog = true },
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.08f), CircleShape)
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Music Settings", tint = Color.White)
                    }
                }
            }

            // Tab Navigation Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CosmicDarkSurface)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    Triple("player", "Player", Icons.Default.PlayArrow),
                    Triple("library", "Library", Icons.Default.Search),
                    Triple("playlist", "Playlist", Icons.Default.List)
                ).forEach { (tabKey, label, icon) ->
                    val isSelected = activeTab == tabKey
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) PrimaryNeon else Color.Transparent)
                            .clickable { activeTab = tabKey }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isSelected) CosmicDarkBg else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                label,
                                color = if (isSelected) CosmicDarkBg else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Body content depending on selected tab
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (activeTab) {
                    "player" -> PlayerTabContent(viewModel, room, userProfile, canUserControlBgm)
                    "library" -> LibraryTabContent(viewModel, room, canUserControlBgm)
                    "playlist" -> PlaylistTabContent(viewModel, room, canUserControlBgm)
                }
            }
        }

        // Settings Dialog for Host/Admin
        if (showSettingsDialog) {
            MusicSettingsDialog(
                room = room,
                viewModel = viewModel,
                onDismiss = { showSettingsDialog = false }
            )
        }
    }
}

@Composable
fun PlayerTabContent(
    viewModel: VoiceChatViewModel,
    room: VoiceRoom,
    userProfile: UserProfile,
    canUserControlBgm: Boolean
) {
    val currentSong by viewModel.currentPlayingSong.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()
    val playbackPosition by viewModel.playbackPosition.collectAsState()

    // Listening Volumes
    val localMusicVol by viewModel.localMusicVolume.collectAsState()
    val localVoiceVol by viewModel.localVoiceChatVolume.collectAsState()
    val localMicVol by viewModel.localMicrophoneVolume.collectAsState()
    val isMuted by viewModel.isMusicMuted.collectAsState()

    val scope = rememberCoroutineScope()

    // Album cover spinning animation
    val infiniteTransition = rememberInfiniteTransition(label = "CD Spin")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "CD Spin Angle"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Large Spinning Cover Image with glowing neon pulse ring
        Box(
            modifier = Modifier
                .size(220.dp),
            contentAlignment = Alignment.Center
        ) {
            // Outer pulsing ring
            val pulseScale by rememberInfiniteTransition().animateFloat(
                initialValue = 0.98f,
                targetValue = 1.05f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1500, easing = EaseInOutSine),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "Pulse"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(scaleX = pulseScale, scaleY = pulseScale)
                    .border(
                        3.dp,
                        Brush.sweepGradient(listOf(PrimaryNeon, NeonBlue, AccentPink, PrimaryNeon)),
                        CircleShape
                    )
            )

            // Inner spinning album cover
            val coverGrad = when (room.bgmSongCover) {
                "gradient_sunset" -> Brush.sweepGradient(listOf(Color(0xFFE94E77), Color(0xFFF78A62)))
                "gradient_ocean" -> Brush.sweepGradient(listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)))
                "gradient_neon" -> Brush.sweepGradient(listOf(Color(0xFF10B981), Color(0xFF047857)))
                else -> Brush.sweepGradient(listOf(Color(0xFF8B5CF6), Color(0xFF4C1D95)))
            }

            Box(
                modifier = Modifier
                    .size(200.dp)
                    .clip(CircleShape)
                    .rotate(if (playbackState == "PLAYING") rotationAngle else 0f)
                    .background(coverGrad),
                contentAlignment = Alignment.Center
            ) {
                // Vinyl grooves
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(color = Color.Black.copy(alpha = 0.4f), radius = size.minDimension / 2.3f, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
                    drawCircle(color = Color.Black.copy(alpha = 0.4f), radius = size.minDimension / 3f, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
                    drawCircle(color = Color.Black.copy(alpha = 0.4f), radius = size.minDimension / 4.5f, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
                }

                // Center hole / label
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(CosmicDarkBg)
                        .border(1.dp, PrimaryNeon, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🎵",
                        fontSize = 18.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Song Information
        Text(
            text = if (room.bgmSongName.isNotEmpty()) room.bgmSongName else "No track selected",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = if (room.bgmSongArtist.isNotEmpty()) room.bgmSongArtist else "Enjoy the chill atmosphere",
            color = TextGray,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        // DJ / Controller Banner
        if (room.bgmControllerName.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(PrimaryNeon.copy(alpha = 0.1f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    "DJ: ${room.bgmControllerName} ⭐",
                    color = PrimaryNeon,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Seek Bar (Editable by Controller, Read-Only for listner)
        Column(modifier = Modifier.fillMaxWidth()) {
            val songDur = if (room.bgmSongDuration > 0) room.bgmSongDuration else 300000L
            val sliderPos = if (songDur > 0) (playbackPosition.toFloat() / songDur.toFloat()).coerceIn(0f, 1f) else 0f

            Slider(
                value = sliderPos,
                onValueChange = { percent ->
                    if (canUserControlBgm) {
                        RoomMusicPlayer.isUserDraggingSlider = true
                        val targetMs = (percent * songDur).toLong()
                        RoomMusicPlayer.seekTo(targetMs)
                    }
                },
                onValueChangeFinished = {
                    RoomMusicPlayer.isUserDraggingSlider = false
                },
                enabled = canUserControlBgm,
                colors = SliderDefaults.colors(
                    thumbColor = PrimaryNeon,
                    activeTrackColor = PrimaryNeon,
                    inactiveTrackColor = CosmicDarkCard
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatTime(playbackPosition), color = TextGray, fontSize = 11.sp)
                Text(formatTime(songDur), color = TextGray, fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Control Buttons Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Shuffle Button
            IconButton(
                onClick = {
                    if (canUserControlBgm) {
                        viewModel.updateRoomBgmSettings(
                            permissionMode = room.bgmPermissionMode,
                            shuffleEnabled = !room.bgmShuffleEnabled,
                            repeatMode = room.bgmRepeatMode
                        )
                    }
                },
                enabled = canUserControlBgm
            ) {
                Icon(
                    imageVector = Icons.Default.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (room.bgmShuffleEnabled) PrimaryNeon else Color.White.copy(alpha = 0.5f)
                )
            }

            // Previous Button
            IconButton(
                onClick = {
                    if (canUserControlBgm) {
                        val list = RoomMusicPlayer.currentPlaylist.value
                        val curIdx = list.indexOfFirst { it.id == room.bgmSongId }
                        if (list.isNotEmpty() && curIdx != -1) {
                            val prevIdx = if (curIdx > 0) curIdx - 1 else list.size - 1
                            RoomMusicPlayer.playSongDirectly(list[prevIdx])
                        }
                    }
                },
                enabled = canUserControlBgm
            ) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = "Previous",
                    tint = if (canUserControlBgm) Color.White else Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(28.dp)
                )
            }

            // Play / Pause Circle Button
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(PrimaryNeon)
                    .clickable(enabled = canUserControlBgm) {
                        if (playbackState == "PLAYING") {
                            RoomMusicPlayer.pause()
                        } else {
                            RoomMusicPlayer.resume()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (playbackState == "PLAYING") Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = CosmicDarkBg,
                    modifier = Modifier.size(36.dp)
                )
            }

            // Next Button
            IconButton(
                onClick = {
                    if (canUserControlBgm) {
                        val list = RoomMusicPlayer.currentPlaylist.value
                        val curIdx = list.indexOfFirst { it.id == room.bgmSongId }
                        if (list.isNotEmpty() && curIdx != -1) {
                            val nextIdx = if (curIdx < list.size - 1) curIdx + 1 else 0
                            RoomMusicPlayer.playSongDirectly(list[nextIdx])
                        }
                    }
                },
                enabled = canUserControlBgm
            ) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "Next",
                    tint = if (canUserControlBgm) Color.White else Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(28.dp)
                )
            }

            // Repeat Mode Button
            IconButton(
                onClick = {
                    if (canUserControlBgm) {
                        val nextMode = when (room.bgmRepeatMode) {
                            "NONE" -> "ALL"
                            "ALL" -> "ONE"
                            else -> "NONE"
                        }
                        viewModel.updateRoomBgmSettings(
                            permissionMode = room.bgmPermissionMode,
                            shuffleEnabled = room.bgmShuffleEnabled,
                            repeatMode = nextMode
                        )
                    }
                },
                enabled = canUserControlBgm
            ) {
                val tintColor = if (room.bgmRepeatMode != "NONE") PrimaryNeon else Color.White.copy(alpha = 0.5f)
                Icon(
                    imageVector = when (room.bgmRepeatMode) {
                        "ONE" -> Icons.Default.RepeatOne
                        else -> Icons.Default.Repeat
                    },
                    contentDescription = "Repeat Mode",
                    tint = tintColor
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // STOP & MUTE Buttons Row (CRITICAL FOR ROOM STOP REQUIREMENT)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    if (canUserControlBgm) {
                        RoomMusicPlayer.stop()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                shape = RoundedCornerShape(12.dp),
                enabled = canUserControlBgm,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Stop, contentDescription = "Stop", tint = Color.White)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Stop Stream", color = Color.White)
            }

            Button(
                onClick = { RoomMusicPlayer.toggleMute() },
                colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkCard),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.Default.VolumeMute else Icons.Default.VolumeUp,
                    contentDescription = "Mute Local",
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isMuted) "Unmute Local" else "Mute Local", color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // THREE INDEPENDENT VOLUME SLIDERS (BGM, Voice Chat, Mic)
        Card(
            colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Room Listening Volumes 🎚️", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Independent listening volumes. Changing does not affect other members.", color = TextGray, fontSize = 10.sp)

                Spacer(modifier = Modifier.height(16.dp))

                // 1. Local Music Volume
                VolumeControlRow(
                    label = "Background Music (BGM)",
                    value = localMusicVol,
                    onValueChange = { RoomMusicPlayer.setVolume(it) },
                    accentColor = PrimaryNeon
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 2. Voice Chat Volume
                VolumeControlRow(
                    label = "Voice Chat (Other seats)",
                    value = localVoiceVol,
                    onValueChange = { RoomMusicPlayer.localVoiceChatVolume.value = it },
                    accentColor = NeonBlue
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 3. Microphone Sensitivity
                VolumeControlRow(
                    label = "My Microphone",
                    value = localMicVol,
                    onValueChange = { RoomMusicPlayer.localMicrophoneVolume.value = it },
                    accentColor = AccentGold
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun VolumeControlRow(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    accentColor: Color
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Text("${(value * 100).toInt()}%", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = CosmicDarkCard
            )
        )
    }
}

@Composable
fun LibraryTabContent(
    viewModel: VoiceChatViewModel,
    room: VoiceRoom,
    canUserControlBgm: Boolean
) {
    val allSongs by viewModel.allAvailableSongs.collectAsState()
    val currentSong by viewModel.currentPlayingSong.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var sortBy by remember { mutableStateOf("Name") } // "Name", "Recently Added", "Duration", "Artist", "Album"
    var filterBy by remember { mutableStateOf("All Songs") } // "All Songs", "Favorites", "Recently Played"

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Android Storage Permission Launcher
    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.scanLocalSongs()
            Toast.makeText(context, "Storage scan completed successfully!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Scanning local storage requires Audio Permission.", Toast.LENGTH_LONG).show()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search & Scan Area
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search songs, artists...", color = TextGray, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = TextGray) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = PrimaryNeon,
                    unfocusedBorderColor = CosmicDarkCard,
                    focusedContainerColor = CosmicDarkSurface,
                    unfocusedContainerColor = CosmicDarkSurface
                ),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Proactive Scan Button
            Button(
                onClick = {
                    audioPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                },
                colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkCard),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Scan Storage", tint = PrimaryNeon)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Scan", color = Color.White, fontSize = 12.sp)
            }
        }

        // Sorting Option Chips Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Name", "Recently Added", "Duration", "Artist", "Album").forEach { option ->
                val isSelected = sortBy == option
                FilterChip(
                    selected = isSelected,
                    onClick = { sortBy = option },
                    label = { Text(option, fontSize = 11.sp, color = if (isSelected) CosmicDarkBg else Color.White) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryNeon,
                        containerColor = CosmicDarkCard
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = Color.Transparent,
                        selectedBorderColor = Color.Transparent
                    )
                )
            }
        }

        // Filter Options Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All Songs", "Favorites", "Recently Played").forEach { opt ->
                val isSelected = filterBy == opt
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) NeonBlue else CosmicDarkCard)
                        .clickable { filterBy = opt }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(opt, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        // Filter & Sort Application
        val filteredList = allSongs.filter { song ->
            // Search
            val matchesSearch = song.name.contains(searchQuery, ignoreCase = true) ||
                    song.artist.contains(searchQuery, ignoreCase = true) ||
                    song.album.contains(searchQuery, ignoreCase = true)
            // Filter
            val matchesFilter = when (filterBy) {
                "Favorites" -> song.isFavorite
                "Recently Played" -> song.isRecentlyPlayed
                else -> true
            }
            matchesSearch && matchesFilter
        }.sortedWith { a, b ->
            when (sortBy) {
                "Recently Added" -> b.addedAt.compareTo(a.addedAt)
                "Duration" -> b.durationMs.compareTo(a.durationMs)
                "Artist" -> a.artist.compareTo(b.artist)
                "Album" -> a.album.compareTo(b.album)
                else -> a.name.compareTo(b.name)
            }
        }

        // List Display
        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = "No Songs",
                        tint = TextGray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No Matching Songs Found", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Grant storage permission or search other criteria.", color = TextGray, fontSize = 11.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(filteredList) { index, song ->
                    val isPlaying = currentSong?.id == song.id
                    
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isPlaying) CosmicDarkCard else CosmicDarkSurface
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (isPlaying) PrimaryNeon.copy(alpha = 0.5f) else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Cover art thumbnail
                            val gradientBrush = when (song.coverImage) {
                                "gradient_sunset" -> Brush.verticalGradient(listOf(Color(0xFFE94E77), Color(0xFFF78A62)))
                                "gradient_ocean" -> Brush.verticalGradient(listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)))
                                "gradient_neon" -> Brush.verticalGradient(listOf(Color(0xFF10B981), Color(0xFF047857)))
                                else -> Brush.verticalGradient(listOf(Color(0xFF8B5CF6), Color(0xFF4C1D95)))
                            }
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(gradientBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🎵", fontSize = 16.sp)
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Details
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    song.name,
                                    color = if (isPlaying) PrimaryNeon else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${song.artist} • ${song.album}",
                                    color = TextGray,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "Duration: ${formatTime(song.durationMs)} • Size: ${formatSize(song.fileSize)}",
                                    color = TextGray.copy(alpha = 0.7f),
                                    fontSize = 10.sp
                                )
                            }

                            // Favorite heart persistent icon
                            IconButton(
                                onClick = {
                                    LocalMusicManager.toggleFavorite(context, song.id)
                                    viewModel.scanLocalSongs() // refresh
                                }
                            ) {
                                Icon(
                                    imageVector = if (song.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (song.isFavorite) AccentPink else TextGray
                                )
                            }

                            // Add or Play Controls depending on Permission
                            if (canUserControlBgm) {
                                Row {
                                    // Add to Playlist icon
                                    IconButton(
                                        onClick = {
                                            RoomMusicPlayer.addSongToPlaylist(song)
                                            Toast.makeText(context, "Added to playlist ⚡", Toast.LENGTH_SHORT).show()
                                        }
                                    ) {
                                        Icon(Icons.Default.AddCircle, contentDescription = "Add to Playlist", tint = PrimaryNeon)
                                    }

                                    // Direct Instant Play
                                    IconButton(
                                        onClick = {
                                            LocalMusicManager.addToRecent(context, song.id)
                                            RoomMusicPlayer.playSongDirectly(song)
                                            viewModel.scanLocalSongs() // refresh recents
                                        }
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = "Play Now", tint = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlaylistTabContent(
    viewModel: VoiceChatViewModel,
    room: VoiceRoom,
    canUserControlBgm: Boolean
) {
    val activePlaylist by viewModel.currentPlaylist.collectAsState()
    val savedPlaylists by viewModel.savedPlaylists.collectAsState()
    val currentSong by viewModel.currentPlayingSong.collectAsState()

    var showLoadPlaylistDialog by remember { mutableStateOf(false) }
    var showSavePlaylistDialog by remember { mutableStateOf(false) }
    var saveNameText by remember { mutableStateOf("") }

    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        // Controls Toolbar (Only for controllers)
        if (canUserControlBgm) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Clear Playlist
                Button(
                    onClick = {
                        RoomMusicPlayer.clearPlaylist()
                        Toast.makeText(context, "Playlist cleared.", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear", color = Color.White, fontSize = 11.sp)
                }

                // Load Playlist
                Button(
                    onClick = { showLoadPlaylistDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkCard),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = "Load", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Load", color = Color.White, fontSize = 11.sp)
                }

                // Save Playlist
                Button(
                    onClick = { showSavePlaylistDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkCard),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = "Save", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Save", color = Color.White, fontSize = 11.sp)
                }
            }
        }

        // List Display
        if (activePlaylist.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.QueueMusic,
                        contentDescription = "Empty Queue",
                        tint = TextGray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("The playlist is currently empty", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Add songs from the Library tab above.", color = TextGray, fontSize = 11.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(activePlaylist) { index, song ->
                    val isPlaying = currentSong?.id == song.id

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isPlaying) CosmicDarkCard else CosmicDarkSurface
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${index + 1}",
                                color = if (isPlaying) PrimaryNeon else TextGray,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.width(24.dp)
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    song.name,
                                    color = if (isPlaying) PrimaryNeon else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    song.artist,
                                    color = TextGray,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Reorder Arrows (Guaranteed 100% bug-free sorting representation)
                            if (canUserControlBgm) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Move Up
                                    IconButton(
                                        onClick = { RoomMusicPlayer.reorderPlaylist(index, index - 1) },
                                        enabled = index > 0,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.ArrowUpward,
                                            contentDescription = "Move Up",
                                            tint = if (index > 0) Color.White else Color.White.copy(alpha = 0.2f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    // Move Down
                                    IconButton(
                                        onClick = { RoomMusicPlayer.reorderPlaylist(index, index + 1) },
                                        enabled = index < activePlaylist.size - 1,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.ArrowDownward,
                                            contentDescription = "Move Down",
                                            tint = if (index < activePlaylist.size - 1) Color.White else Color.White.copy(alpha = 0.2f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(6.dp))

                                    // Delete / Remove Icon
                                    IconButton(
                                        onClick = { RoomMusicPlayer.removeSongFromPlaylist(song.id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Remove", tint = AccentPink, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            if (!isPlaying && canUserControlBgm) {
                                IconButton(
                                    onClick = { RoomMusicPlayer.playSongDirectly(song) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Play Now", tint = PrimaryNeon, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Save Playlist Dialog
    if (showSavePlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showSavePlaylistDialog = false },
            title = { Text("Save Active Playlist", color = Color.White) },
            text = {
                Column {
                    Text("Enter a distinctive name to save this session playlist for quick load later.", color = TextGray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = saveNameText,
                        onValueChange = { saveNameText = it },
                        placeholder = { Text("Lounge Sessions Vol.1", color = TextGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = PrimaryNeon,
                            unfocusedBorderColor = CosmicDarkCard
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (saveNameText.isNotBlank()) {
                            RoomMusicPlayer.savePlaylist(saveNameText)
                            Toast.makeText(context, "Playlist '$saveNameText' saved! ✨", Toast.LENGTH_SHORT).show()
                            showSavePlaylistDialog = false
                            saveNameText = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon)
                ) {
                    Text("Save", color = CosmicDarkBg)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSavePlaylistDialog = false }) {
                    Text("Cancel", color = Color.White)
                }
            },
            containerColor = CosmicDarkSurface
        )
    }

    // Load Playlist Dialog
    if (showLoadPlaylistDialog) {
        Dialog(onDismissRequest = { showLoadPlaylistDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Load Saved Playlist 📂", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(savedPlaylists.keys.toList()) { idx, playlistName ->
                            val playlistSongs = savedPlaylists[playlistName] ?: emptyList()
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CosmicDarkCard),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        RoomMusicPlayer.loadPlaylist(playlistName)
                                        Toast.makeText(context, "Loaded playlist '$playlistName'", Toast.LENGTH_SHORT).show()
                                        showLoadPlaylistDialog = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(playlistName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("${playlistSongs.size} Songs", color = TextGray, fontSize = 11.sp)
                                    }
                                    
                                    Row {
                                        // Duplicate Playlist Button
                                        IconButton(
                                            onClick = {
                                                RoomMusicPlayer.duplicatePlaylist(playlistName, "$playlistName (Copy)")
                                                Toast.makeText(context, "Duplicated successfully!", Toast.LENGTH_SHORT).show()
                                            }
                                        ) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate", tint = PrimaryNeon, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { showLoadPlaylistDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicDarkCard),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Close", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun MusicSettingsDialog(
    room: VoiceRoom,
    viewModel: VoiceChatViewModel,
    onDismiss: () -> Unit
) {
    var selectedPermissionMode by remember { mutableStateOf(room.bgmPermissionMode) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Music Permissions Settings 🛡️", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    "Configure who can search, play, pause, or skip songs in this voice room:",
                    color = TextGray,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(14.dp))

                listOf(
                    Pair("Host", "Only Host"),
                    Pair("CoHosts", "Co-Hosts Only"),
                    Pair("Admins", "Admins & Co-Hosts")
                ).forEach { (modeValue, modeLabel) ->
                    val isSelected = selectedPermissionMode == modeValue
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) PrimaryNeon.copy(alpha = 0.15f) else Color.Transparent)
                            .clickable { selectedPermissionMode = modeValue }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(modeLabel, color = if (isSelected) PrimaryNeon else Color.White, fontSize = 13.sp)
                        RadioButton(
                            selected = isSelected,
                            onClick = { selectedPermissionMode = modeValue },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = PrimaryNeon,
                                unselectedColor = CosmicDarkCard
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.updateRoomBgmSettings(
                        permissionMode = selectedPermissionMode,
                        shuffleEnabled = room.bgmShuffleEnabled,
                        repeatMode = room.bgmRepeatMode
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon)
            ) {
                Text("Save Settings", color = CosmicDarkBg)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.White)
            }
        },
        containerColor = CosmicDarkSurface
    )
}

/**
 * Slick horizontal retraction-friendly in-room Mini Player bar!
 */
@Composable
fun RoomBgmMiniPlayer(
    room: VoiceRoom,
    canUserControlBgm: Boolean,
    onExpandClick: () -> Unit
) {
    var isMiniPlayerCollapsed by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "CD Spin Mini")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "CD Spin Angle"
    )

    if (room.bgmSongId.isEmpty()) return

    AnimatedContent(
        targetState = isMiniPlayerCollapsed,
        transitionSpec = {
            slideInHorizontally { width -> width } + fadeIn() togetherWith
                    slideOutHorizontally { width -> width } + fadeOut()
        },
        label = "MiniPlayer Transition"
    ) { collapsed ->
        if (collapsed) {
            // Tiny glowing spinning CD badge at the side of screen
            Box(
                modifier = Modifier
                    .padding(8.dp)
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(CosmicDarkSurface)
                    .border(2.dp, PrimaryNeon, CircleShape)
                    .clickable { isMiniPlayerCollapsed = false },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .rotate(if (room.bgmPlaybackState == "PLAYING") rotationAngle else 0f)
                        .background(
                            Brush.sweepGradient(
                                listOf(
                                    Color(0xFF8B5CF6),
                                    Color(0xFFE94E77),
                                    Color(0xFF10B981),
                                    Color(0xFF8B5CF6)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🎵", fontSize = 16.sp)
                }
            }
        } else {
            // Full Expandable Horizontal Mini-player bar
            Card(
                colors = CardDefaults.cardColors(containerColor = CosmicDarkSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .border(1.dp, PrimaryNeon.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .clickable { onExpandClick() }
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Spinning Album Cover
                        val grad = when (room.bgmSongCover) {
                            "gradient_sunset" -> Brush.sweepGradient(listOf(Color(0xFFE94E77), Color(0xFFF78A62)))
                            "gradient_ocean" -> Brush.sweepGradient(listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)))
                            "gradient_neon" -> Brush.sweepGradient(listOf(Color(0xFF10B981), Color(0xFF047857)))
                            else -> Brush.sweepGradient(listOf(Color(0xFF8B5CF6), Color(0xFF4C1D95)))
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .rotate(if (room.bgmPlaybackState == "PLAYING") rotationAngle else 0f)
                                .background(grad),
                            contentAlignment = Alignment.Center
                        ) {
                            drawGroovesCanvas()
                            Text("🎵", fontSize = 12.sp)
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        // Details & DJ/Host started who
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                room.bgmSongName,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    room.bgmSongArtist,
                                    color = TextGray,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (room.bgmControllerName.isNotEmpty()) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(PrimaryNeon.copy(alpha = 0.15f))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            "DJ: ${room.bgmControllerName}",
                                            color = PrimaryNeon,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // Play/Pause, Next, Collapse Controls
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (canUserControlBgm) {
                                // Play/Pause
                                IconButton(
                                    onClick = {
                                        if (room.bgmPlaybackState == "PLAYING") {
                                            RoomMusicPlayer.pause()
                                        } else {
                                            RoomMusicPlayer.resume()
                                        }
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = if (room.bgmPlaybackState == "PLAYING") Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = "Play/Pause",
                                        tint = PrimaryNeon,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // Next
                                IconButton(
                                    onClick = {
                                        val list = RoomMusicPlayer.currentPlaylist.value
                                        val curIdx = list.indexOfFirst { it.id == room.bgmSongId }
                                        if (list.isNotEmpty() && curIdx != -1) {
                                            val nextIdx = if (curIdx < list.size - 1) curIdx + 1 else 0
                                            RoomMusicPlayer.playSongDirectly(list[nextIdx])
                                        }
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }

                            // Collapse Icon
                            IconButton(
                                onClick = { isMiniPlayerCollapsed = true },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.ChevronRight, contentDescription = "Collapse Player", tint = TextGray, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    // Progress micro-line at bottom
                    val pPercent = if (room.bgmSongDuration > 0) {
                        (room.bgmPlaybackPosition.toFloat() / room.bgmSongDuration.toFloat()).coerceIn(0f, 1f)
                    } else 0f

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(CosmicDarkCard)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(pPercent)
                                .background(PrimaryNeon)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun drawGroovesCanvas() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(color = Color.Black.copy(alpha = 0.4f), radius = size.minDimension / 2.3f, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
        drawCircle(color = Color.Black.copy(alpha = 0.4f), radius = size.minDimension / 3f, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
    }
}

// Format utilities
private fun formatTime(ms: Long): String {
    val sec = (ms / 1000) % 60
    val min = (ms / 60000) % 60
    return String.format("%02d:%02d", min, sec)
}

private fun formatSize(bytes: Long): String {
    if (bytes <= 0) return "0 KB"
    val kb = bytes / 1024f
    val mb = kb / 1024f
    return if (mb >= 1f) {
        String.format("%.1f MB", mb)
    } else {
        String.format("%.0f KB", kb)
    }
}
