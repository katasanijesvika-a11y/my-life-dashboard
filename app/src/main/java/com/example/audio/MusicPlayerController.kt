package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import com.example.R
import com.example.data.local.PlaylistTrackEntity
import com.example.music.YouTubeTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PlaybackSource {
    LOCAL,
    YOUTUBE
}

sealed class YouTubePlayerCommand {
    data class LoadVideo(val videoId: String, val autoPlay: Boolean = true) : YouTubePlayerCommand()
    data object Play : YouTubePlayerCommand()
    data object Pause : YouTubePlayerCommand()
    data class SeekToSeconds(val seconds: Float) : YouTubePlayerCommand()
    data object Stop : YouTubePlayerCommand()
}

data class MusicPlayerUiState(
    val playbackSource: PlaybackSource = PlaybackSource.LOCAL,
    val currentTrack: PlaylistTrackEntity? = null,
    val currentYouTubeTrack: YouTubeTrack? = null,
    val isPlaying: Boolean = false,
    val isLooping: Boolean = true,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val errorMessage: String? = null,
    val youTubeEmbedRestricted: Boolean = false
) {
    val activeTitle: String?
        get() = when (playbackSource) {
            PlaybackSource.YOUTUBE -> currentYouTubeTrack?.title
            PlaybackSource.LOCAL -> currentTrack?.title
        }

    val activeSubtitle: String?
        get() = when (playbackSource) {
            PlaybackSource.YOUTUBE -> currentYouTubeTrack?.let { "${it.artist} • ${it.playlistTitle}" }
            PlaybackSource.LOCAL -> currentTrack?.let { "${it.artist} • ${it.playlistName}" }
        }

    val hasActiveItem: Boolean
        get() = activeTitle != null
}

class MusicPlayerController(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var localQueue: List<PlaylistTrackEntity> = emptyList()
    private var youTubeQueue: List<YouTubeTrack> = emptyList()

    private val _state = MutableStateFlow(MusicPlayerUiState())
    val state: StateFlow<MusicPlayerUiState> = _state.asStateFlow()

    private val _youtubeCommands = MutableSharedFlow<YouTubePlayerCommand>(
        replay = 1,
        extraBufferCapacity = 16
    )
    val youtubeCommands: SharedFlow<YouTubePlayerCommand> = _youtubeCommands.asSharedFlow()

    fun updateQueue(tracks: List<PlaylistTrackEntity>) {
        localQueue = tracks
        val current = _state.value.currentTrack
        if (current == null && tracks.isNotEmpty() && _state.value.playbackSource == PlaybackSource.LOCAL) {
            _state.update { it.copy(currentTrack = tracks.first()) }
        } else if (current != null && tracks.none { it.id == current.id }) {
            if (_state.value.playbackSource == PlaybackSource.LOCAL) {
                stopLocalMediaPlayer()
                _state.update {
                    it.copy(
                        currentTrack = tracks.firstOrNull(),
                        isPlaying = false,
                        positionMs = 0,
                        durationMs = 0
                    )
                }
            }
        }
    }

    fun updateYouTubeQueue(tracks: List<YouTubeTrack>) {
        youTubeQueue = tracks
    }

    fun playYouTubeTrack(track: YouTubeTrack, queueOverride: List<YouTubeTrack>? = null) {
        if (queueOverride != null) {
            youTubeQueue = queueOverride
        }
        stopLocalMediaPlayer()
        _state.update {
            it.copy(
                playbackSource = PlaybackSource.YOUTUBE,
                currentYouTubeTrack = track,
                isPlaying = true,
                positionMs = 0,
                durationMs = 0,
                errorMessage = null,
                youTubeEmbedRestricted = false
            )
        }
        _youtubeCommands.tryEmit(YouTubePlayerCommand.LoadVideo(track.videoId, autoPlay = true))
    }

    fun playTrack(track: PlaylistTrackEntity) {
        _youtubeCommands.tryEmit(YouTubePlayerCommand.Stop)
        stopLocalMediaPlayer()
        _state.update {
            it.copy(
                playbackSource = PlaybackSource.LOCAL,
                currentTrack = track,
                errorMessage = null,
                youTubeEmbedRestricted = false,
                positionMs = 0
            )
        }

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                isLooping = _state.value.isLooping

                when (track.uriString) {
                    "raw://track_midnight_butterfly" -> {
                        val afd = context.resources.openRawResourceFd(R.raw.track_midnight_butterfly)
                        setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        afd.close()
                    }
                    "raw://track_violet_focus" -> {
                        val afd = context.resources.openRawResourceFd(R.raw.track_violet_focus)
                        setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        afd.close()
                    }
                    "raw://track_neon_gym_pulse" -> {
                        val afd = context.resources.openRawResourceFd(R.raw.track_neon_gym_pulse)
                        setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        afd.close()
                    }
                    else -> {
                        setDataSource(context, Uri.parse(track.uriString))
                    }
                }

                setOnPreparedListener { mp ->
                    mp.start()
                    _state.update {
                        it.copy(
                            isPlaying = true,
                            durationMs = mp.duration.coerceAtLeast(1)
                        )
                    }
                    startLocalProgressTicker()
                }

                setOnCompletionListener {
                    if (!_state.value.isLooping) {
                        playNext()
                    }
                }

                setOnErrorListener { _, _, _ ->
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            errorMessage = "Unable to play this audio file"
                        )
                    }
                    true
                }

                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isPlaying = false,
                    errorMessage = "Cannot open track: ${e.localizedMessage ?: "Unsupported file"}"
                )
            }
        }
    }

    fun togglePlayPause() {
        if (_state.value.playbackSource == PlaybackSource.YOUTUBE) {
            val activeYt = _state.value.currentYouTubeTrack ?: youTubeQueue.firstOrNull()
            if (activeYt == null) return
            if (_state.value.currentYouTubeTrack == null) {
                playYouTubeTrack(activeYt)
                return
            }
            val nextPlaying = !_state.value.isPlaying
            _state.update { it.copy(isPlaying = nextPlaying, errorMessage = null) }
            _youtubeCommands.tryEmit(if (nextPlaying) YouTubePlayerCommand.Play else YouTubePlayerCommand.Pause)
            return
        }

        val player = mediaPlayer
        val current = _state.value.currentTrack
        if (player == null) {
            if (current != null) playTrack(current)
            else if (localQueue.isNotEmpty()) playTrack(localQueue.first())
            return
        }
        try {
            if (player.isPlaying) {
                player.pause()
                progressJob?.cancel()
                _state.update { it.copy(isPlaying = false) }
            } else {
                player.start()
                _state.update { it.copy(isPlaying = true) }
                startLocalProgressTicker()
            }
        } catch (_: Exception) {
            if (current != null) playTrack(current)
        }
    }

    fun playNext() {
        if (_state.value.playbackSource == PlaybackSource.YOUTUBE) {
            if (youTubeQueue.isEmpty()) return
            val idx = youTubeQueue.indexOfFirst { it.videoId == _state.value.currentYouTubeTrack?.videoId }
            val nextIdx = if (idx < 0) 0 else (idx + 1) % youTubeQueue.size
            playYouTubeTrack(youTubeQueue[nextIdx])
            return
        }

        if (localQueue.isEmpty()) return
        val currentIdx = localQueue.indexOfFirst { it.id == _state.value.currentTrack?.id }
        val nextIdx = if (currentIdx < 0) 0 else (currentIdx + 1) % localQueue.size
        playTrack(localQueue[nextIdx])
    }

    fun playPrevious() {
        if (_state.value.playbackSource == PlaybackSource.YOUTUBE) {
            if (youTubeQueue.isEmpty()) return
            val idx = youTubeQueue.indexOfFirst { it.videoId == _state.value.currentYouTubeTrack?.videoId }
            val prevIdx = if (idx <= 0) youTubeQueue.lastIndex else idx - 1
            playYouTubeTrack(youTubeQueue[prevIdx])
            return
        }

        if (localQueue.isEmpty()) return
        val currentIdx = localQueue.indexOfFirst { it.id == _state.value.currentTrack?.id }
        val prevIdx = if (currentIdx <= 0) localQueue.lastIndex else currentIdx - 1
        playTrack(localQueue[prevIdx])
    }

    fun toggleLoop() {
        val next = !_state.value.isLooping
        mediaPlayer?.isLooping = next
        _state.update { it.copy(isLooping = next) }
    }

    fun seekTo(positionMs: Int) {
        if (_state.value.playbackSource == PlaybackSource.YOUTUBE) {
            _state.update { it.copy(positionMs = positionMs) }
            _youtubeCommands.tryEmit(YouTubePlayerCommand.SeekToSeconds(positionMs / 1000f))
            return
        }
        try {
            mediaPlayer?.seekTo(positionMs)
            _state.update { it.copy(positionMs = positionMs) }
        } catch (_: Exception) {
        }
    }

    // Callbacks invoked by YouTubePlayerStage WebView bridge
    fun onYouTubePlaybackStateChanged(isPlaying: Boolean, ended: Boolean) {
        if (_state.value.playbackSource != PlaybackSource.YOUTUBE) return
        if (ended) {
            val current = _state.value.currentYouTubeTrack
            if (_state.value.isLooping && current != null && youTubeQueue.size <= 1) {
                _youtubeCommands.tryEmit(YouTubePlayerCommand.SeekToSeconds(0f))
                _youtubeCommands.tryEmit(YouTubePlayerCommand.Play)
            } else {
                playNext()
            }
        } else {
            _state.update { it.copy(isPlaying = isPlaying) }
        }
    }

    fun onYouTubeProgressUpdated(positionMs: Int, durationMs: Int) {
        if (_state.value.playbackSource != PlaybackSource.YOUTUBE) return
        _state.update {
            it.copy(
                positionMs = positionMs.coerceAtLeast(0),
                durationMs = durationMs.coerceAtLeast(0)
            )
        }
    }

    fun onYouTubePlayerError(errorCode: Int) {
        if (_state.value.playbackSource != PlaybackSource.YOUTUBE) return
        val restricted = errorCode == 101 || errorCode == 150
        val message = when (errorCode) {
            101, 150 -> "This track's rights holder blocks embedded playback. Open in YouTube Music or skip to next."
            2 -> "Invalid YouTube track ID."
            else -> "YouTube player unavailable right now (code $errorCode)."
        }
        _state.update {
            it.copy(
                isPlaying = false,
                errorMessage = message,
                youTubeEmbedRestricted = restricted
            )
        }
    }

    private fun startLocalProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                val mp = mediaPlayer
                if (mp != null && _state.value.isPlaying && _state.value.playbackSource == PlaybackSource.LOCAL) {
                    try {
                        _state.update {
                            it.copy(
                                positionMs = mp.currentPosition,
                                durationMs = mp.duration.coerceAtLeast(1)
                            )
                        }
                    } catch (_: Exception) {
                    }
                }
                delay(400L)
            }
        }
    }

    private fun stopLocalMediaPlayer() {
        progressJob?.cancel()
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    fun stopPlayback() {
        _youtubeCommands.tryEmit(YouTubePlayerCommand.Stop)
        stopLocalMediaPlayer()
        _state.update {
            it.copy(
                playbackSource = PlaybackSource.LOCAL,
                currentYouTubeTrack = null,
                isPlaying = false,
                positionMs = 0,
                durationMs = 0,
                errorMessage = null,
                youTubeEmbedRestricted = false
            )
        }
    }

    fun stopAndRelease() {
        _youtubeCommands.tryEmit(YouTubePlayerCommand.Stop)
        stopLocalMediaPlayer()
    }
}
