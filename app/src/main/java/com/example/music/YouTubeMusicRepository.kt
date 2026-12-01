package com.example.music

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

data class YouTubePlaylist(
    val id: String,
    val title: String,
    val description: String,
    val thumbnailUrl: String,
    val itemCount: Int,
    val isMine: Boolean = true
)

data class YouTubeTrack(
    val videoId: String,
    val playlistItemId: String = "",
    val title: String,
    val artist: String,
    val thumbnailUrl: String,
    val playlistId: String = "",
    val playlistTitle: String = "YouTube Music"
)

class YouTubeMusicRepository {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    private val api: YouTubeDataApi = Retrofit.Builder()
        .baseUrl("https://www.googleapis.com/youtube/v3/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(YouTubeDataApi::class.java)

    private val userInfoApi: GoogleUserInfoApi = Retrofit.Builder()
        .baseUrl("https://www.googleapis.com/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(GoogleUserInfoApi::class.java)

    suspend fun fetchUserProfile(accessToken: String): Result<GoogleUserInfoResponse> = runCatching {
        userInfoApi.getUserInfo("Bearer $accessToken")
    }

    suspend fun fetchMyPlaylists(accessToken: String): Result<List<YouTubePlaylist>> = runCatching {
        val response = api.getMyPlaylists(bearerToken = "Bearer $accessToken")
        response.items.map { item ->
            YouTubePlaylist(
                id = item.id,
                title = item.snippet?.title?.ifBlank { "Untitled Playlist" } ?: "Untitled Playlist",
                description = item.snippet?.description.orEmpty(),
                thumbnailUrl = item.snippet?.thumbnails?.bestUrl().orEmpty(),
                itemCount = item.contentDetails?.itemCount ?: 0,
                isMine = true
            )
        }
    }.recoverCatching { err ->
        throw IllegalStateException(friendlyApiError(err), err)
    }

    suspend fun fetchPlaylistTracks(
        playlistId: String,
        playlistTitle: String,
        accessToken: String?,
        apiKey: String
    ): Result<List<YouTubeTrack>> = runCatching {
        val bearer = accessToken?.takeIf { it.isNotBlank() }?.let { "Bearer $it" }
        val keyParam = if (bearer == null) apiKey.takeIf { it.isNotBlank() } else null
        require(bearer != null || keyParam != null) {
            "Connect your Google account to view YouTube Music playlists."
        }
        val response = api.getPlaylistItems(
            bearerToken = bearer,
            apiKey = keyParam,
            playlistId = playlistId
        )
        response.items.mapNotNull { item ->
            val videoId = item.contentDetails?.videoId
                ?: item.snippet?.resourceId?.videoId
                ?: return@mapNotNull null
            val rawTitle = item.snippet?.title.orEmpty()
            if (rawTitle == "Private video" || rawTitle == "Deleted video") return@mapNotNull null
            val artist = item.snippet?.videoOwnerChannelTitle
                ?.removeSuffix(" - Topic")
                ?.ifBlank { null }
                ?: item.snippet?.channelTitle.orEmpty().ifBlank { "YouTube Music" }
            YouTubeTrack(
                videoId = videoId,
                playlistItemId = item.id,
                title = rawTitle.ifBlank { "Untitled Track" },
                artist = artist,
                thumbnailUrl = item.snippet?.thumbnails?.bestUrl().orEmpty(),
                playlistId = playlistId,
                playlistTitle = playlistTitle
            )
        }
    }.recoverCatching { err ->
        throw IllegalStateException(friendlyApiError(err), err)
    }

    suspend fun importPlaylistByUrlOrId(
        urlOrId: String,
        accessToken: String?,
        apiKey: String
    ): Result<Pair<YouTubePlaylist, List<YouTubeTrack>>> = runCatching {
        val playlistId = YouTubeUrlParser.extractPlaylistId(urlOrId)
            ?: throw IllegalArgumentException("Paste a valid YouTube or YouTube Music playlist link.")
        val bearer = accessToken?.takeIf { it.isNotBlank() }?.let { "Bearer $it" }
        val keyParam = if (bearer == null) apiKey.takeIf { it.isNotBlank() } else null
        require(bearer != null || keyParam != null) {
            "Connect Google or ensure YouTube API key is configured."
        }
        val meta = api.getPlaylistById(bearerToken = bearer, apiKey = keyParam, id = playlistId)
            .items.firstOrNull()
            ?: throw IllegalStateException("Playlist not found or private.")
        val playlist = YouTubePlaylist(
            id = meta.id,
            title = meta.snippet?.title.orEmpty().ifBlank { "Imported YouTube Playlist" },
            description = meta.snippet?.description.orEmpty(),
            thumbnailUrl = meta.snippet?.thumbnails?.bestUrl().orEmpty(),
            itemCount = meta.contentDetails?.itemCount ?: 0,
            isMine = false
        )
        val tracks = fetchPlaylistTracks(playlist.id, playlist.title, accessToken, apiKey).getOrThrow()
        playlist to tracks
    }.recoverCatching { err ->
        throw IllegalStateException(friendlyApiError(err), err)
    }

    suspend fun searchMusicTracks(
        query: String,
        accessToken: String?,
        apiKey: String
    ): Result<List<YouTubeTrack>> = runCatching {
        val cleaned = query.trim()
        require(cleaned.isNotEmpty()) { "Enter a song, artist, or vibe to search." }
        val bearer = accessToken?.takeIf { it.isNotBlank() }?.let { "Bearer $it" }
        val keyParam = if (bearer == null) apiKey.takeIf { it.isNotBlank() } else null
        require(bearer != null || keyParam != null) {
            "Connect your Google account to search YouTube Music."
        }
        val response = api.searchMusicVideos(
            bearerToken = bearer,
            apiKey = keyParam,
            query = cleaned
        )
        response.items.mapNotNull { item ->
            val videoId = item.id?.videoId ?: return@mapNotNull null
            YouTubeTrack(
                videoId = videoId,
                title = decodeHtmlEntities(item.snippet?.title.orEmpty()).ifBlank { "YouTube Track" },
                artist = decodeHtmlEntities(item.snippet?.channelTitle.orEmpty())
                    .removeSuffix(" - Topic")
                    .ifBlank { "YouTube Music" },
                thumbnailUrl = item.snippet?.thumbnails?.bestUrl().orEmpty(),
                playlistTitle = "Search Results"
            )
        }
    }.recoverCatching { err ->
        throw IllegalStateException(friendlyApiError(err), err)
    }

    suspend fun createPlaylist(
        accessToken: String,
        title: String,
        description: String,
        privacyStatus: String
    ): Result<YouTubePlaylist> = runCatching {
        val cleanedTitle = title.trim()
        require(cleanedTitle.isNotEmpty()) { "Playlist title cannot be empty." }
        val created = api.createPlaylist(
            bearerToken = "Bearer $accessToken",
            body = CreatePlaylistRequest(
                snippet = CreatePlaylistSnippet(title = cleanedTitle, description = description.trim()),
                status = CreatePlaylistStatus(privacyStatus = privacyStatus.lowercase())
            )
        )
        YouTubePlaylist(
            id = created.id,
            title = created.snippet?.title.orEmpty().ifBlank { cleanedTitle },
            description = created.snippet?.description.orEmpty(),
            thumbnailUrl = created.snippet?.thumbnails?.bestUrl().orEmpty(),
            itemCount = 0,
            isMine = true
        )
    }.recoverCatching { err ->
        throw IllegalStateException(friendlyApiError(err), err)
    }

    suspend fun addTrackToPlaylist(
        accessToken: String,
        playlistId: String,
        videoId: String
    ): Result<Unit> = runCatching {
        api.addPlaylistItem(
            bearerToken = "Bearer $accessToken",
            body = AddPlaylistItemRequest(
                snippet = AddPlaylistItemSnippet(
                    playlistId = playlistId,
                    resourceId = AddPlaylistResourceId(videoId = videoId)
                )
            )
        )
        Unit
    }.recoverCatching { err ->
        throw IllegalStateException(friendlyApiError(err), err)
    }

    suspend fun removeTrackFromPlaylist(
        accessToken: String,
        playlistItemId: String
    ): Result<Unit> = runCatching {
        val resp = api.deletePlaylistItem(
            bearerToken = "Bearer $accessToken",
            playlistItemId = playlistItemId
        )
        if (!resp.isSuccessful) {
            throw HttpException(resp)
        }
    }.recoverCatching { err ->
        throw IllegalStateException(friendlyApiError(err), err)
    }

    private fun friendlyApiError(err: Throwable): String {
        if (err is HttpException) {
            return when (err.code()) {
                401 -> "Google YouTube session expired. Tap Sync to reconnect."
                403 -> "YouTube Data API v3 permission or quota not enabled yet on this project."
                404 -> "Playlist or track not found."
                else -> "YouTube request failed (HTTP ${err.code()})."
            }
        }
        return err.localizedMessage ?: "YouTube connection error"
    }

    private fun decodeHtmlEntities(input: String): String =
        input.replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
}
