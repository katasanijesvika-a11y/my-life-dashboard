package com.example.music

import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.audio.MusicPlayerController
import com.example.auth.GoogleYouTubeAuthManager
import com.example.auth.GoogleYouTubeConnectOutcome
import com.example.data.local.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class YouTubeSessionUiState(
    val isGoogleConnected: Boolean = false,
    val googleEmail: String = "",
    val googleDisplayName: String = "",
    val googlePhotoUrl: String = "",
    val hasYouTubeAccess: Boolean = false,
    val isConnecting: Boolean = false,
    val isLoadingPlaylists: Boolean = false,
    val isLoadingTracks: Boolean = false,
    val isSearching: Boolean = false,
    val isMutatingPlaylist: Boolean = false,
    val playlists: List<YouTubePlaylist> = emptyList(),
    val selectedPlaylistId: String? = null,
    val playlistTracks: List<YouTubeTrack> = emptyList(),
    val searchQuery: String = "",
    val searchResults: List<YouTubeTrack> = emptyList(),
    val pendingConsentIntent: PendingIntent? = null,
    val errorMessage: String? = null,
    val isOAuthConfigError: Boolean = false
) {
    val selectedPlaylist: YouTubePlaylist?
        get() = playlists.firstOrNull { it.id == selectedPlaylistId }
}

class YouTubeSessionManager(
    private val appContext: Context,
    private val scope: CoroutineScope,
    private val prefsRepo: UserPreferencesRepository,
    private val musicController: MusicPlayerController,
    private val onStatusMessage: (String) -> Unit
) {
    private val authManager = GoogleYouTubeAuthManager(appContext)
    private val ytRepo = YouTubeMusicRepository()

    private val _state = MutableStateFlow(YouTubeSessionUiState())
    val state: StateFlow<YouTubeSessionUiState> = _state.asStateFlow()

    private var accessToken: String? = null
    private var pendingEmail: String = ""
    private var pendingDisplayName: String = ""
    private var pendingPhotoUrl: String = ""

    init {
        scope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                _state.update {
                    it.copy(
                        isGoogleConnected = prefs.isGoogleConnected,
                        googleEmail = prefs.googleEmail,
                        googleDisplayName = prefs.googleDisplayName,
                        googlePhotoUrl = prefs.googlePhotoUrl
                    )
                }
            }
        }
        scope.launch {
            val initialPrefs = prefsRepo.preferencesFlow.first()
            if (initialPrefs.isGoogleConnected) {
                attemptSilentReconnect()
            }
        }
    }

    suspend fun attemptSilentReconnect() {
        val token = authManager.attemptSilentYouTubeToken()
        if (!token.isNullOrBlank()) {
            accessToken = token
            _state.update { it.copy(hasYouTubeAccess = true, errorMessage = null, isOAuthConfigError = false) }
            hydrateProfileIfMissing(token)
            refreshMyPlaylists(autoSelectFirst = true)
        }
    }

    fun connectGoogleAndYouTube(activity: Activity) {
        scope.launch {
            _state.update { it.copy(isConnecting = true, errorMessage = null, isOAuthConfigError = false) }
            val outcome = if (_state.value.isGoogleConnected && _state.value.googleEmail.isNotBlank()) {
                // Already signed in; request/refresh YouTube scope directly
                authManager.authorizeYouTubeScopes(
                    activity = activity,
                    email = _state.value.googleEmail,
                    displayName = _state.value.googleDisplayName,
                    photoUrl = _state.value.googlePhotoUrl
                )
            } else {
                authManager.signInAndAuthorizeYouTube(activity)
            }
            handleConnectOutcome(outcome)
        }
    }

    fun consumePendingConsentIntent() {
        _state.update { it.copy(pendingConsentIntent = null) }
    }

    fun onConsentIntentResult(data: Intent?) {
        scope.launch {
            val outcome = authManager.parseAuthorizationIntentResult(
                context = appContext,
                intent = data,
                pendingEmail = pendingEmail,
                pendingDisplayName = pendingDisplayName,
                pendingPhotoUrl = pendingPhotoUrl
            )
            handleConnectOutcome(outcome)
        }
    }

    private suspend fun handleConnectOutcome(outcome: GoogleYouTubeConnectOutcome) {
        when (outcome) {
            is GoogleYouTubeConnectOutcome.Connected -> {
                accessToken = outcome.accessToken
                var email = outcome.email
                var name = outcome.displayName
                var photo = outcome.photoUrl
                if (email.isBlank() || name.isBlank()) {
                    ytRepo.fetchUserProfile(outcome.accessToken).onSuccess { info ->
                        if (email.isBlank()) email = info.email.orEmpty()
                        if (name.isBlank()) name = info.name.orEmpty()
                        if (photo.isBlank()) photo = info.picture.orEmpty()
                    }
                }
                prefsRepo.updateGoogleAccount(email, name, photo)
                _state.update {
                    it.copy(
                        isConnecting = false,
                        isGoogleConnected = true,
                        hasYouTubeAccess = true,
                        googleEmail = email,
                        googleDisplayName = name,
                        googlePhotoUrl = photo,
                        errorMessage = null,
                        isOAuthConfigError = false
                    )
                }
                onStatusMessage("Google & YouTube Music connected")
                refreshMyPlaylists(autoSelectFirst = true)
            }
            is GoogleYouTubeConnectOutcome.NeedsConsentResolution -> {
                pendingEmail = outcome.email
                pendingDisplayName = outcome.displayName
                pendingPhotoUrl = outcome.photoUrl
                _state.update {
                    it.copy(
                        isConnecting = false,
                        pendingConsentIntent = outcome.pendingIntent
                    )
                }
            }
            GoogleYouTubeConnectOutcome.Cancelled -> {
                _state.update { it.copy(isConnecting = false) }
            }
            is GoogleYouTubeConnectOutcome.Error -> {
                _state.update {
                    it.copy(
                        isConnecting = false,
                        errorMessage = outcome.message,
                        isOAuthConfigError = outcome.isOAuthConfigError
                    )
                }
                onStatusMessage(outcome.message)
            }
        }
    }

    private suspend fun hydrateProfileIfMissing(token: String) {
        val current = _state.value
        if (current.googleEmail.isBlank() || current.googleDisplayName.isBlank()) {
            ytRepo.fetchUserProfile(token).onSuccess { info ->
                prefsRepo.updateGoogleAccount(
                    email = current.googleEmail.ifBlank { info.email.orEmpty() },
                    displayName = current.googleDisplayName.ifBlank { info.name.orEmpty() },
                    photoUrl = current.googlePhotoUrl.ifBlank { info.picture.orEmpty() }
                )
            }
        }
    }

    fun refreshMyPlaylists(autoSelectFirst: Boolean = false) {
        val token = accessToken
        if (token.isNullOrBlank()) {
            scope.launch { attemptSilentReconnect() }
            return
        }
        scope.launch {
            _state.update { it.copy(isLoadingPlaylists = true, errorMessage = null) }
            ytRepo.fetchMyPlaylists(token)
                .onSuccess { fetched ->
                    val existingImported = _state.value.playlists.filter { !it.isMine }
                    val combined = (fetched + existingImported).distinctBy { it.id }
                    val nextSelectedId = when {
                        _state.value.selectedPlaylistId != null &&
                            combined.any { it.id == _state.value.selectedPlaylistId } -> _state.value.selectedPlaylistId
                        autoSelectFirst -> combined.firstOrNull()?.id
                        else -> _state.value.selectedPlaylistId
                    }
                    _state.update {
                        it.copy(
                            isLoadingPlaylists = false,
                            playlists = combined,
                            selectedPlaylistId = nextSelectedId
                        )
                    }
                    if (nextSelectedId != null) {
                        val title = combined.firstOrNull { it.id == nextSelectedId }?.title ?: "YouTube Music"
                        loadPlaylistTracks(nextSelectedId, title)
                    }
                }
                .onFailure { err ->
                    val expired = err.message?.contains("expired", ignoreCase = true) == true ||
                        err.message?.contains("401", ignoreCase = true) == true
                    if (expired) {
                        accessToken = null
                    }
                    _state.update {
                        it.copy(
                            isLoadingPlaylists = false,
                            hasYouTubeAccess = if (expired) false else it.hasYouTubeAccess,
                            errorMessage = err.localizedMessage ?: "Failed to load playlists"
                        )
                    }
                }
        }
    }

    fun selectPlaylist(playlist: YouTubePlaylist) {
        _state.update { it.copy(selectedPlaylistId = playlist.id) }
        loadPlaylistTracks(playlist.id, playlist.title)
    }

    private fun loadPlaylistTracks(playlistId: String, playlistTitle: String) {
        scope.launch {
            _state.update { it.copy(isLoadingTracks = true, errorMessage = null) }
            ytRepo.fetchPlaylistTracks(
                playlistId = playlistId,
                playlistTitle = playlistTitle,
                accessToken = accessToken,
                apiKey = authManager.readCloudApiKey()
            ).onSuccess { tracks ->
                musicController.updateYouTubeQueue(tracks)
                _state.update { it.copy(isLoadingTracks = false, playlistTracks = tracks) }
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isLoadingTracks = false,
                        errorMessage = err.localizedMessage ?: "Could not load playlist tracks"
                    )
                }
            }
        }
    }

    fun searchYouTubeMusic(query: String) {
        _state.update { it.copy(searchQuery = query) }
        if (query.isBlank()) {
            _state.update { it.copy(searchResults = emptyList()) }
            return
        }
        scope.launch {
            _state.update { it.copy(isSearching = true, errorMessage = null) }
            ytRepo.searchMusicTracks(
                query = query,
                accessToken = accessToken,
                apiKey = authManager.readCloudApiKey()
            ).onSuccess { results ->
                _state.update { it.copy(isSearching = false, searchResults = results) }
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isSearching = false,
                        errorMessage = err.localizedMessage ?: "Search failed"
                    )
                }
            }
        }
    }

    fun createPlaylist(title: String, description: String, privacyStatus: String) {
        val token = accessToken
        if (token.isNullOrBlank()) {
            onStatusMessage("Connect your Google account first to create playlists.")
            return
        }
        scope.launch {
            _state.update { it.copy(isMutatingPlaylist = true, errorMessage = null) }
            ytRepo.createPlaylist(token, title, description, privacyStatus)
                .onSuccess { created ->
                    _state.update { current ->
                        current.copy(
                            isMutatingPlaylist = false,
                            playlists = listOf(created) + current.playlists,
                            selectedPlaylistId = created.id,
                            playlistTracks = emptyList()
                        )
                    }
                    musicController.updateYouTubeQueue(emptyList())
                    onStatusMessage("Created playlist '${created.title}' in YouTube Music!")
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            isMutatingPlaylist = false,
                            errorMessage = err.localizedMessage ?: "Could not create playlist"
                        )
                    }
                    onStatusMessage(err.localizedMessage ?: "Could not create playlist")
                }
        }
    }

    fun addTrackToPlaylist(track: YouTubeTrack, targetPlaylist: YouTubePlaylist) {
        val token = accessToken
        if (token.isNullOrBlank() || !targetPlaylist.isMine) {
            onStatusMessage("Select one of your Google YouTube playlists to add tracks.")
            return
        }
        scope.launch {
            _state.update { it.copy(isMutatingPlaylist = true) }
            ytRepo.addTrackToPlaylist(token, targetPlaylist.id, track.videoId)
                .onSuccess {
                    _state.update { current ->
                        current.copy(
                            isMutatingPlaylist = false,
                            playlists = current.playlists.map { pl ->
                                if (pl.id == targetPlaylist.id) pl.copy(itemCount = pl.itemCount + 1) else pl
                            }
                        )
                    }
                    onStatusMessage("Added '${track.title}' to ${targetPlaylist.title}")
                    if (_state.value.selectedPlaylistId == targetPlaylist.id) {
                        loadPlaylistTracks(targetPlaylist.id, targetPlaylist.title)
                    }
                }
                .onFailure { err ->
                    _state.update { it.copy(isMutatingPlaylist = false) }
                    onStatusMessage(err.localizedMessage ?: "Could not add track")
                }
        }
    }

    fun removeTrackFromSelectedPlaylist(track: YouTubeTrack) {
        val token = accessToken
        val selected = _state.value.selectedPlaylist
        if (token.isNullOrBlank() || track.playlistItemId.isBlank() || selected == null || !selected.isMine) {
            return
        }
        scope.launch {
            _state.update { it.copy(isMutatingPlaylist = true) }
            ytRepo.removeTrackFromPlaylist(token, track.playlistItemId)
                .onSuccess {
                    _state.update { current ->
                        val updatedTracks = current.playlistTracks.filterNot { it.playlistItemId == track.playlistItemId }
                        musicController.updateYouTubeQueue(updatedTracks)
                        current.copy(
                            isMutatingPlaylist = false,
                            playlistTracks = updatedTracks,
                            playlists = current.playlists.map { pl ->
                                if (pl.id == selected.id) pl.copy(itemCount = (pl.itemCount - 1).coerceAtLeast(0)) else pl
                            }
                        )
                    }
                    onStatusMessage("Removed from ${selected.title}")
                }
                .onFailure { err ->
                    _state.update { it.copy(isMutatingPlaylist = false) }
                    onStatusMessage(err.localizedMessage ?: "Could not remove track")
                }
        }
    }

    fun importPlaylistUrl(urlOrId: String) {
        scope.launch {
            _state.update { it.copy(isLoadingTracks = true, errorMessage = null) }
            ytRepo.importPlaylistByUrlOrId(
                urlOrId = urlOrId,
                accessToken = accessToken,
                apiKey = authManager.readCloudApiKey()
            ).onSuccess { (playlist, tracks) ->
                musicController.updateYouTubeQueue(tracks)
                _state.update { current ->
                    val merged = (listOf(playlist) + current.playlists).distinctBy { it.id }
                    current.copy(
                        isLoadingTracks = false,
                        playlists = merged,
                        selectedPlaylistId = playlist.id,
                        playlistTracks = tracks
                    )
                }
                onStatusMessage("Loaded '${playlist.title}' (${tracks.size} tracks)")
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isLoadingTracks = false,
                        errorMessage = err.localizedMessage ?: "Failed to import playlist"
                    )
                }
            }
        }
    }

    fun disconnectGoogle() {
        scope.launch {
            authManager.signOut()
            prefsRepo.clearGoogleAccount()
            accessToken = null
            _state.value = YouTubeSessionUiState()
            onStatusMessage("Google account disconnected")
        }
    }

    fun cloudProjectId(): String = authManager.readCloudProjectId()
}
