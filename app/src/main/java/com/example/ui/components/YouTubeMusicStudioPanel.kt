package com.example.ui.components

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.audio.MusicPlayerUiState
import com.example.audio.PlaybackSource
import com.example.music.YouTubePlaylist
import com.example.music.YouTubeSessionUiState
import com.example.music.YouTubeTrack
import com.example.ui.theme.LocalNeonPalette

@Composable
fun YouTubeMusicStudioPanel(
    youtubeState: YouTubeSessionUiState,
    musicState: MusicPlayerUiState,
    onConnectGoogle: (Activity) -> Unit,
    onRefreshPlaylists: () -> Unit,
    onSelectPlaylist: (YouTubePlaylist) -> Unit,
    onPlayYouTubeTrack: (YouTubeTrack, List<YouTubeTrack>) -> Unit,
    onSearchMusic: (String) -> Unit,
    onCreatePlaylist: (String, String, String) -> Unit,
    onAddTrackToPlaylist: (YouTubeTrack, YouTubePlaylist) -> Unit,
    onRemoveTrackFromPlaylist: (YouTubeTrack) -> Unit,
    onImportPlaylistUrl: (String) -> Unit
) {
    val palette = LocalNeonPalette.current
    val context = LocalContext.current
    val activity = context as? Activity

    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var showImportUrlDialog by remember { mutableStateOf(false) }
    var trackPendingPlaylistPick by remember { mutableStateOf<YouTubeTrack?>(null) }
    var searchInput by remember(youtubeState.searchQuery) { mutableStateOf(youtubeState.searchQuery) }
    var showSearchResults by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Google Account + YouTube Music Auto-Connect Status Banner
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.subtleFill,
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (youtubeState.hasYouTubeAccess) palette.successGlow.copy(alpha = 0.55f)
                else palette.neonPink.copy(alpha = 0.45f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (youtubeState.googlePhotoUrl.isNotBlank()) {
                    AsyncImage(
                        model = youtubeState.googlePhotoUrl,
                        contentDescription = "Google account avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.AccountCircle,
                        contentDescription = null,
                        tint = if (youtubeState.hasYouTubeAccess) palette.successGlow else palette.neonPink,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            youtubeState.hasYouTubeAccess ->
                                youtubeState.googleDisplayName.ifBlank { "YouTube Music Connected" }
                            youtubeState.isGoogleConnected ->
                                "Authorize YouTube Music for ${youtubeState.googleEmail.ifBlank { "Google" }}"
                            else -> "Connect Google & YouTube Music"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            youtubeState.hasYouTubeAccess ->
                                "${youtubeState.googleEmail.ifBlank { "Google Account" }} • Auto-synced"
                            else -> "Sign in once to load playlists & create new ones"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (youtubeState.hasYouTubeAccess) palette.successGlow else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (youtubeState.isConnecting || youtubeState.isLoadingPlaylists) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = palette.neonPink,
                        strokeWidth = 2.dp
                    )
                } else if (youtubeState.hasYouTubeAccess) {
                    IconButton(onClick = onRefreshPlaylists, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh YouTube playlists",
                            tint = palette.neonPink
                        )
                    }
                } else if (activity != null) {
                    Button(
                        onClick = { onConnectGoogle(activity) },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.neonPink),
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("music_connect_google_button")
                    ) {
                        Text("Connect", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        if (!youtubeState.errorMessage.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = youtubeState.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        // Search YouTube Music + Create Playlist + Import URL Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchInput,
                onValueChange = { searchInput = it },
                placeholder = { Text("Search songs on YouTube Music...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = {
                        showSearchResults = true
                        onSearchMusic(searchInput)
                    }) {
                        Icon(Icons.Rounded.Search, contentDescription = "Search YouTube Music", tint = palette.neonPink)
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        showSearchResults = true
                        onSearchMusic(searchInput)
                    }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.neonPrimary,
                    unfocusedBorderColor = palette.subtleBorder,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("youtube_search_input")
            )
            IconButton(
                onClick = { showImportUrlDialog = true },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.subtleFill)
            ) {
                Icon(Icons.Rounded.Link, contentDescription = "Import playlist URL", tint = palette.neonSecondary)
            }
            if (youtubeState.hasYouTubeAccess) {
                IconButton(
                    onClick = { showCreatePlaylistDialog = true },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.neonPrimary.copy(alpha = 0.22f))
                        .testTag("create_yt_playlist_button")
                ) {
                    Icon(Icons.Rounded.PlaylistAdd, contentDescription = "Create YouTube playlist", tint = palette.neonPrimary)
                }
            }
        }

        // Mode Chips: Your Playlists vs Search Results
        if (youtubeState.searchResults.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NeonFilterChip(
                    label = "Playlists (${youtubeState.playlists.size})",
                    selected = !showSearchResults,
                    accentColor = palette.neonPrimary,
                    onClick = { showSearchResults = false }
                )
                NeonFilterChip(
                    label = "Search (${youtubeState.searchResults.size})",
                    selected = showSearchResults,
                    accentColor = palette.neonPink,
                    onClick = { showSearchResults = true }
                )
            }
        }

        if (!showSearchResults) {
            if (youtubeState.playlists.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(youtubeState.playlists, key = { it.id }) { pl ->
                        NeonFilterChip(
                            label = "${pl.title} (${pl.itemCount})",
                            selected = youtubeState.selectedPlaylistId == pl.id,
                            accentColor = palette.neonPink,
                            onClick = { onSelectPlaylist(pl) }
                        )
                    }
                }
            } else if (youtubeState.hasYouTubeAccess && !youtubeState.isLoadingPlaylists) {
                OutlinedButton(
                    onClick = { showCreatePlaylistDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Create Your First YouTube Music Playlist")
                }
            }
        }

        // Embed Restriction Helper (opens directly in YouTube Music app if owner blocks embeds)
        if (musicState.playbackSource == PlaybackSource.YOUTUBE && musicState.youTubeEmbedRestricted) {
            val active = musicState.currentYouTubeTrack
            if (active != null) {
                OutlinedButton(
                    onClick = {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://music.youtube.com/watch?v=${active.videoId}")
                        )
                        context.startActivity(intent)
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Open Track in YouTube Music")
                }
            }
        }

        // Track List (Playlist Tracks or Search Results)
        val displayedTracks = if (showSearchResults) youtubeState.searchResults else youtubeState.playlistTracks
        val isBusy = if (showSearchResults) youtubeState.isSearching else youtubeState.isLoadingTracks

        if (isBusy) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = palette.neonPink)
            }
        } else if (displayedTracks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when {
                        showSearchResults -> "Search for any artist, anime OST, or study lo-fi track."
                        youtubeState.selectedPlaylist != null -> "This playlist is empty. Search tracks above and tap + to add them!"
                        youtubeState.hasYouTubeAccess -> "Select a playlist above or create a new one."
                        else -> "Connect your Google account above, search music, or paste a YouTube Music playlist link."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(displayedTracks, key = { "${it.playlistItemId}_${it.videoId}" }) { track ->
                    val isCurrent = musicState.playbackSource == PlaybackSource.YOUTUBE &&
                        musicState.currentYouTubeTrack?.videoId == track.videoId
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onPlayYouTubeTrack(track, displayedTracks) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isCurrent) palette.neonPrimary.copy(alpha = 0.24f) else palette.subtleFill,
                        border = if (isCurrent) androidx.compose.foundation.BorderStroke(1.dp, palette.neonPink) else null
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (track.thumbnailUrl.isNotBlank()) {
                                AsyncImage(
                                    model = track.thumbnailUrl,
                                    contentDescription = track.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(palette.neonPrimary.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isCurrent && musicState.isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                                        contentDescription = null,
                                        tint = palette.neonPink
                                    )
                                }
                            }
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
                                    text = track.artist,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (youtubeState.hasYouTubeAccess && youtubeState.playlists.any { it.isMine }) {
                                if (showSearchResults) {
                                    IconButton(
                                        onClick = { trackPendingPlaylistPick = track },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlaylistAdd,
                                            contentDescription = "Add track to YouTube playlist",
                                            tint = palette.neonPink
                                        )
                                    }
                                } else if (youtubeState.selectedPlaylist?.isMine == true && track.playlistItemId.isNotBlank()) {
                                    IconButton(
                                        onClick = { onRemoveTrackFromPlaylist(track) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Remove from playlist",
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

    // Dialog: Create New YouTube / YouTube Music Playlist
    if (showCreatePlaylistDialog) {
        var title by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("Created in My Life Dashboard") }
        var privacy by remember { mutableStateOf("private") }

        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurface,
            title = { Text("Create YouTube Playlist") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Playlist Name") },
                        placeholder = { Text("e.g., Late Night Anime Focus") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("private", "unlisted", "public").forEach { mode ->
                            NeonFilterChip(
                                label = mode.replaceFirstChar { it.uppercase() },
                                selected = privacy == mode,
                                accentColor = palette.neonPink,
                                onClick = { privacy = mode }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreatePlaylist(title, description, privacy)
                        showCreatePlaylistDialog = false
                    },
                    enabled = title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.neonPink)
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylistDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }

    // Dialog: Import YouTube / YouTube Music Playlist URL
    if (showImportUrlDialog) {
        var urlInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showImportUrlDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurface,
            title = { Text("Import Playlist Link") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Paste any YouTube or YouTube Music playlist URL (e.g., music.youtube.com/playlist?list=...)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("Playlist URL or ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onImportPlaylistUrl(urlInput)
                        showImportUrlDialog = false
                    },
                    enabled = urlInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.neonPrimary)
                ) {
                    Text("Load Playlist")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportUrlDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }

    // Dialog: Pick which YouTube Playlist to add a searched track into
    trackPendingPlaylistPick?.let { track ->
        val myPlaylists = youtubeState.playlists.filter { it.isMine }
        AlertDialog(
            onDismissRequest = { trackPendingPlaylistPick = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurface,
            title = { Text("Add to Playlist") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        track.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.neonPink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    myPlaylists.forEach { pl ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onAddTrackToPlaylist(track, pl)
                                    trackPendingPlaylistPick = null
                                },
                            color = palette.subtleFill
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.QueueMusic, contentDescription = null, tint = palette.neonPrimary)
                                Spacer(Modifier.width(10.dp))
                                Text(pl.title, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                                if (pl.id == youtubeState.selectedPlaylistId) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = palette.neonPink, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { trackPendingPlaylistPick = null }) {
                    Text("Close", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }
}
