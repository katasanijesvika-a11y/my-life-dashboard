package com.example.music

import android.net.Uri
import androidx.annotation.Keep
import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

@Keep
@JsonClass(generateAdapter = true)
data class YouTubeThumbnail(
    val url: String? = null
)

@Keep
@JsonClass(generateAdapter = true)
data class YouTubeThumbnails(
    val medium: YouTubeThumbnail? = null,
    val high: YouTubeThumbnail? = null,
    val default: YouTubeThumbnail? = null
) {
    fun bestUrl(): String = high?.url ?: medium?.url ?: default?.url.orEmpty()
}

@Keep
@JsonClass(generateAdapter = true)
data class YouTubePlaylistSnippet(
    val title: String = "",
    val description: String = "",
    val channelTitle: String? = null,
    val thumbnails: YouTubeThumbnails? = null
)

@Keep
@JsonClass(generateAdapter = true)
data class YouTubePlaylistContentDetails(
    val itemCount: Int = 0
)

@Keep
@JsonClass(generateAdapter = true)
data class YouTubePlaylistResource(
    val id: String = "",
    val snippet: YouTubePlaylistSnippet? = null,
    val contentDetails: YouTubePlaylistContentDetails? = null
)

@Keep
@JsonClass(generateAdapter = true)
data class YouTubePlaylistListResponse(
    val items: List<YouTubePlaylistResource> = emptyList()
)

@Keep
@JsonClass(generateAdapter = true)
data class YouTubeResourceId(
    val kind: String? = null,
    val videoId: String? = null,
    val playlistId: String? = null
)

@Keep
@JsonClass(generateAdapter = true)
data class YouTubePlaylistItemSnippet(
    val title: String = "",
    val playlistId: String = "",
    val videoOwnerChannelTitle: String? = null,
    val channelTitle: String? = null,
    val thumbnails: YouTubeThumbnails? = null,
    val resourceId: YouTubeResourceId? = null
)

@Keep
@JsonClass(generateAdapter = true)
data class YouTubePlaylistItemContentDetails(
    val videoId: String? = null
)

@Keep
@JsonClass(generateAdapter = true)
data class YouTubePlaylistItemResource(
    val id: String = "",
    val snippet: YouTubePlaylistItemSnippet? = null,
    val contentDetails: YouTubePlaylistItemContentDetails? = null
)

@Keep
@JsonClass(generateAdapter = true)
data class YouTubePlaylistItemsResponse(
    val items: List<YouTubePlaylistItemResource> = emptyList()
)

@Keep
@JsonClass(generateAdapter = true)
data class YouTubeSearchSnippet(
    val title: String = "",
    val channelTitle: String = "",
    val thumbnails: YouTubeThumbnails? = null
)

@Keep
@JsonClass(generateAdapter = true)
data class YouTubeSearchItem(
    val id: YouTubeResourceId? = null,
    val snippet: YouTubeSearchSnippet? = null
)

@Keep
@JsonClass(generateAdapter = true)
data class YouTubeSearchResponse(
    val items: List<YouTubeSearchItem> = emptyList()
)

@Keep
@JsonClass(generateAdapter = true)
data class CreatePlaylistSnippet(
    val title: String,
    val description: String = ""
)

@Keep
@JsonClass(generateAdapter = true)
data class CreatePlaylistStatus(
    val privacyStatus: String = "private"
)

@Keep
@JsonClass(generateAdapter = true)
data class CreatePlaylistRequest(
    val snippet: CreatePlaylistSnippet,
    val status: CreatePlaylistStatus = CreatePlaylistStatus()
)

@Keep
@JsonClass(generateAdapter = true)
data class AddPlaylistItemSnippet(
    val playlistId: String,
    val resourceId: AddPlaylistResourceId
)

@Keep
@JsonClass(generateAdapter = true)
data class AddPlaylistResourceId(
    val kind: String = "youtube#video",
    val videoId: String
)

@Keep
@JsonClass(generateAdapter = true)
data class AddPlaylistItemRequest(
    val snippet: AddPlaylistItemSnippet
)

@Keep
@JsonClass(generateAdapter = true)
data class GoogleUserInfoResponse(
    val email: String? = null,
    val name: String? = null,
    val picture: String? = null
)

interface YouTubeDataApi {
    @GET("playlists")
    suspend fun getMyPlaylists(
        @Header("Authorization") bearerToken: String,
        @Query("part") part: String = "snippet,contentDetails",
        @Query("mine") mine: Boolean = true,
        @Query("maxResults") maxResults: Int = 50
    ): YouTubePlaylistListResponse

    @GET("playlists")
    suspend fun getPlaylistById(
        @Header("Authorization") bearerToken: String? = null,
        @Query("key") apiKey: String? = null,
        @Query("part") part: String = "snippet,contentDetails",
        @Query("id") id: String
    ): YouTubePlaylistListResponse

    @GET("playlistItems")
    suspend fun getPlaylistItems(
        @Header("Authorization") bearerToken: String? = null,
        @Query("key") apiKey: String? = null,
        @Query("part") part: String = "snippet,contentDetails",
        @Query("playlistId") playlistId: String,
        @Query("maxResults") maxResults: Int = 50
    ): YouTubePlaylistItemsResponse

    @GET("search")
    suspend fun searchMusicVideos(
        @Header("Authorization") bearerToken: String? = null,
        @Query("key") apiKey: String? = null,
        @Query("part") part: String = "snippet",
        @Query("type") type: String = "video",
        @Query("videoCategoryId") videoCategoryId: String = "10",
        @Query("videoEmbeddable") videoEmbeddable: String = "true",
        @Query("maxResults") maxResults: Int = 20,
        @Query("q") query: String
    ): YouTubeSearchResponse

    @POST("playlists")
    suspend fun createPlaylist(
        @Header("Authorization") bearerToken: String,
        @Query("part") part: String = "snippet,status",
        @Body body: CreatePlaylistRequest
    ): YouTubePlaylistResource

    @POST("playlistItems")
    suspend fun addPlaylistItem(
        @Header("Authorization") bearerToken: String,
        @Query("part") part: String = "snippet",
        @Body body: AddPlaylistItemRequest
    ): YouTubePlaylistItemResource

    @DELETE("playlistItems")
    suspend fun deletePlaylistItem(
        @Header("Authorization") bearerToken: String,
        @Query("id") playlistItemId: String
    ): Response<Unit>
}

interface GoogleUserInfoApi {
    @GET("oauth2/v3/userinfo")
    suspend fun getUserInfo(
        @Header("Authorization") bearerToken: String
    ): GoogleUserInfoResponse
}

object YouTubeUrlParser {
    private val playlistParamRegex = Regex("[?&]list=([A-Za-z0-9_-]+)")
    private val videoParamRegex = Regex("[?&]v=([A-Za-z0-9_-]{6,})")
    private val youtuBePathRegex = Regex("https?://(?:www\\.)?youtu\\.be/([A-Za-z0-9_-]{6,})")

    fun extractPlaylistId(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        if (!trimmed.contains("/") && !trimmed.contains("?") && trimmed.length >= 10) {
            return trimmed
        }
        return playlistParamRegex.find(trimmed)?.groupValues?.getOrNull(1)
    }

    fun extractVideoId(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        return videoParamRegex.find(trimmed)?.groupValues?.getOrNull(1)
            ?: youtuBePathRegex.find(trimmed)?.groupValues?.getOrNull(1)
    }
}
