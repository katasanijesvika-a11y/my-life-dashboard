package com.example.ui.components

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.MusicPlayerUiState
import com.example.audio.PlaybackSource
import com.example.data.local.PlaylistTrackEntity
import com.example.music.YouTubePlaylist
import com.example.music.YouTubeSessionUiState
import com.example.music.YouTubeTrack
import com.example.ui.theme.LocalNeonPalette

@Composable
fun MiniMusicPlayerBar(
    musicState: MusicPlayerUiState,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onStop: () -> Unit,
    onOpenSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNeonPalette.current
    val activeTitle = musicState.activeTitle
    val activeSubtitle = musicState.activeSubtitle
    val showBar = activeTitle != null &&
        (musicState.isPlaying || musicState.positionMs > 0 || musicState.playbackSource == PlaybackSource.YOUTUBE)

    AnimatedVisibility(visible = showBar) {
        if (activeTitle != null) {
            Surface(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenSheet)
                    .testTag("mini_music_bar"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.95f),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(listOf(palette.neonPrimary, palette.neonPink))
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(palette.neonPrimary.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = "Now playing",
                            tint = palette.neonPink,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = activeSubtitle.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.neonPink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onTogglePlayPause,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (musicState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play or pause music",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = onNext,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next track",
                            tint = palette.neonPink
                        )
                    }
                    IconButton(
                        onClick = onStop,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Stop music player",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

private enum class MusicStudioTab(val label: String) {
    YOUTUBE_MUSIC("YouTube Music"),
    LOCAL_RADIO("Focus & Local")
}

@Composable
fun MusicPlaylistSheet(
    visible: Boolean,
    tracks: List<PlaylistTrackEntity>,
    musicState: MusicPlayerUiState,
    youtubeState: YouTubeSessionUiState,
    youTubeStageContent: @Composable (Modifier) -> Unit,
    onDismiss: () -> Unit,
    onPlayTrack: (PlaylistTrackEntity) -> Unit,
    onPlayYouTubeTrack: (YouTubeTrack, List<YouTubeTrack>) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onToggleLoop: () -> Unit,
    onSeekTo: (Int) -> Unit,
    onImportAudioUris: (List<Uri>, String) -> Unit,
    onCopyTrackToPlaylist: (PlaylistTrackEntity, String) -> Unit,
    onToggleFavorite: (PlaylistTrackEntity) -> Unit,
    onDeleteTrack: (Long) -> Unit,
    onConnectGoogle: (Activity) -> Unit,
    onRefreshYouTubePlaylists: () -> Unit,
    onSelectYouTubePlaylist: (YouTubePlaylist) -> Unit,
    onSearchYouTubeMusic: (String) -> Unit,
    onCreateYouTubePlaylist: (String, String, String) -> Unit,
    onAddTrackToYouTubePlaylist: (YouTubeTrack, YouTubePlaylist) -> Unit,
    onRemoveTrackFromYouTubePlaylist: (YouTubeTrack) -> Unit,
    onImportYouTubePlaylistUrl: (String) -> Unit
) {
    val palette = LocalNeonPalette.current
    var activeTab by remember { mutableStateOf(MusicStudioTab.YOUTUBE_MUSIC) }
    var selectedPlaylist by remember { mutableStateOf("All") }
    var customLocalPlaylists by remember { mutableStateOf<List<String>>(emptyList()) }
    var showCreateLocalPlaylistDialog by remember { mutableStateOf(false) }
    var localTrackPendingPlaylist by remember { mutableStateOf<PlaylistTrackEntity?>(null) }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            onImportAudioUris(
                uris,
                if (selectedPlaylist == "All" || selectedPlaylist == "Favorites") "My Playlist" else selectedPlaylist
            )
        }
    }

    val playlistNames = remember(tracks, customLocalPlaylists) {
        (listOf("All", "Favorites") + tracks.map { it.playlistName } + customLocalPlaylists).distinct()
    }

    val visibleTracks = remember(tracks, selectedPlaylist) {
        when (selectedPlaylist) {
            "All" -> tracks
            "Favorites" -> tracks.filter { it.isFavorite }
            else -> tracks.filter { it.playlistName == selectedPlaylist }
        }
    }

    if (visible) {
        BackHandler(onBack = onDismiss)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .heightIn(max = 720.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(listOf(palette.neonPrimary.copy(alpha = 0.5f), palette.neonPink.copy(alpha = 0.5f)))
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.LibraryMusic, contentDescription = null, tint = palette.neonPink)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "In-App Music Studio",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Close music studio",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Now Playing Console (shared for YouTube Music + Local Audio)
                    NeonGlassCard(glowAccent = palette.neonPink) {
                        if (visible && musicState.playbackSource == PlaybackSource.YOUTUBE && musicState.currentYouTubeTrack != null) {
                            youTubeStageContent(
                                Modifier
                                    .fillMaxWidth()
                                    .height(176.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.linearGradient(listOf(palette.neonPrimary, palette.neonPink))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = musicState.activeTitle ?: "Select a track or connect YouTube Music",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = musicState.activeSubtitle ?: "YouTube Music • Focus Radio • Local Audio",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.neonPink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (!musicState.errorMessage.isNullOrBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = musicState.errorMessage,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        if (musicState.durationMs > 0) {
                            Spacer(Modifier.height(6.dp))
                            Slider(
                                value = musicState.positionMs.toFloat().coerceIn(0f, musicState.durationMs.toFloat()),
                                onValueChange = { onSeekTo(it.toInt()) },
                                valueRange = 0f..musicState.durationMs.toFloat().coerceAtLeast(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = palette.neonPink,
                                    activeTrackColor = palette.neonPrimary
                                )
                            )
                        } else {
                            Spacer(Modifier.height(8.dp))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onToggleLoop, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Icon(
                                    imageVector = if (musicState.isLooping) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                    contentDescription = "Toggle loop",
                                    tint = if (musicState.isLooping) palette.neonPink else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = onPrevious, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = MaterialTheme.colorScheme.onSurface)
                            }
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(palette.neonPrimary, palette.neonPink)))
                                    .clickable(onClick = onTogglePlayPause)
                                    .testTag("music_sheet_play_pause"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (musicState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play or pause",
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            IconButton(onClick = onNext, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = MaterialTheme.colorScheme.onSurface)
                            }
                            Spacer(modifier = Modifier.size(48.dp))
                        }
                    }

                    // Source Switcher Tabs
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MusicStudioTab.entries.forEach { tab ->
                            NeonFilterChip(
                                label = tab.label,
                                selected = activeTab == tab,
                                accentColor = if (tab == MusicStudioTab.YOUTUBE_MUSIC) palette.neonPink else palette.neonPrimary,
                                onClick = { activeTab = tab }
                            )
                        }
                    }

                    if (activeTab == MusicStudioTab.YOUTUBE_MUSIC) {
                        YouTubeMusicStudioPanel(
                            youtubeState = youtubeState,
                            musicState = musicState,
                            onConnectGoogle = onConnectGoogle,
                            onRefreshPlaylists = onRefreshYouTubePlaylists,
                            onSelectPlaylist = onSelectYouTubePlaylist,
                            onPlayYouTubeTrack = onPlayYouTubeTrack,
                            onSearchMusic = onSearchYouTubeMusic,
                            onCreatePlaylist = onCreateYouTubePlaylist,
                            onAddTrackToPlaylist = onAddTrackToYouTubePlaylist,
                            onRemoveTrackFromPlaylist = onRemoveTrackFromYouTubePlaylist,
                            onImportPlaylistUrl = onImportYouTubePlaylistUrl
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LazyRow(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(playlistNames) { name ->
                                    NeonFilterChip(
                                        label = name,
                                        selected = selectedPlaylist == name,
                                        accentColor = palette.neonPink,
                                        onClick = { selectedPlaylist = name }
                                    )
                                }
                            }
                            Spacer(Modifier.width(6.dp))
                            OutlinedButton(
                                onClick = { showCreateLocalPlaylistDialog = true },
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("new_local_playlist_button")
                            ) {
                                Icon(Icons.Rounded.PlaylistAdd, contentDescription = "Create local playlist", modifier = Modifier.size(16.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Button(
                                onClick = { audioPicker.launch(arrayOf("audio/*")) },
                                colors = ButtonDefaults.buttonColors(containerColor = palette.neonPrimary),
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("import_music_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add", style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items(visibleTracks, key = { it.id }) { track ->
                                val isCurrent = musicState.playbackSource == PlaybackSource.LOCAL &&
                                    musicState.currentTrack?.id == track.id
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onPlayTrack(track) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isCurrent) palette.neonPrimary.copy(alpha = 0.22f)
                                    else palette.subtleFill,
                                    border = if (isCurrent) androidx.compose.foundation.BorderStroke(1.dp, palette.neonPink) else null
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (isCurrent && musicState.isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                                            contentDescription = null,
                                            tint = if (isCurrent) palette.neonPink else palette.neonPrimary
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = track.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${track.artist} • ${track.playlistName}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = { localTrackPendingPlaylist = track },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.PlaylistAdd,
                                                contentDescription = "Add to playlist",
                                                tint = palette.neonSecondary
                                            )
                                        }
                                        IconButton(
                                            onClick = { onToggleFavorite(track) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                imageVector = if (track.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                contentDescription = "Favorite track",
                                                tint = if (track.isFavorite) palette.neonPink else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (!track.uriString.startsWith("raw://")) {
                                            IconButton(
                                                onClick = { onDeleteTrack(track.id) },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Remove track",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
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
    }

    if (showCreateLocalPlaylistDialog) {
        var newPlaylistName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateLocalPlaylistDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurface,
            title = { Text("Create In-App Playlist") },
            text = {
                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    label = { Text("Playlist name") },
                    placeholder = { Text("e.g., Exam Night Mix") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clean = newPlaylistName.trim()
                        if (clean.isNotEmpty()) {
                            customLocalPlaylists = (customLocalPlaylists + clean).distinct()
                            selectedPlaylist = clean
                        }
                        showCreateLocalPlaylistDialog = false
                    },
                    enabled = newPlaylistName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.neonPink)
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateLocalPlaylistDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }

    localTrackPendingPlaylist?.let { pendingTrack ->
        var newName by remember { mutableStateOf("") }
        val targetPlaylists = playlistNames.filter { it != "All" && it != "Favorites" }
        AlertDialog(
            onDismissRequest = { localTrackPendingPlaylist = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurface,
            title = { Text("Add Track to Playlist") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = pendingTrack.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.neonPink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    targetPlaylists.forEach { plName ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onCopyTrackToPlaylist(pendingTrack, plName)
                                    selectedPlaylist = plName
                                    localTrackPendingPlaylist = null
                                },
                            color = palette.subtleFill
                        ) {
                            Text(
                                text = plName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Or new playlist name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clean = newName.trim()
                        if (clean.isNotEmpty()) {
                            customLocalPlaylists = (customLocalPlaylists + clean).distinct()
                            onCopyTrackToPlaylist(pendingTrack, clean)
                            selectedPlaylist = clean
                        }
                        localTrackPendingPlaylist = null
                    },
                    enabled = newName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.neonPrimary)
                ) {
                    Text("Save to New")
                }
            },
            dismissButton = {
                TextButton(onClick = { localTrackPendingPlaylist = null }) {
                    Text("Close", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }
}
