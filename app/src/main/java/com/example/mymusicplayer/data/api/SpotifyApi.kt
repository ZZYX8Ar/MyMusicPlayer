package com.example.mymusicplayer.data.api

import com.google.gson.annotations.SerializedName
import retrofit2.http.*

/**
 * Spotify Web API — 需要 Client ID + Client Secret
 * 用于搜索高质量歌曲元数据
 */

// ========== Token ==========

data class SpotifyTokenResponse(
    @SerializedName("access_token") val accessToken: String = "",
    @SerializedName("token_type") val tokenType: String = "",
    @SerializedName("expires_in") val expiresIn: Int = 0
)

interface SpotifyAuthApi {
    @FormUrlEncoded
    @POST("api/token")
    suspend fun getToken(
        @Field("grant_type") grantType: String = "client_credentials",
        @Field("client_id") clientId: String,
        @Field("client_secret") clientSecret: String
    ): SpotifyTokenResponse
}

// ========== Search ==========

data class SpotifySearchResponse(
    @SerializedName("tracks") val tracks: SpotifyTracks? = null
)

data class SpotifyTracks(
    @SerializedName("items") val items: List<SpotifyTrack> = emptyList(),
    @SerializedName("total") val total: Int = 0
)

data class SpotifyTrack(
    @SerializedName("id") val id: String = "",
    @SerializedName("name") val name: String = "",
    @SerializedName("artists") val artists: List<SpotifyArtist> = emptyList(),
    @SerializedName("album") val album: SpotifyAlbum? = null,
    @SerializedName("duration_ms") val durationMs: Long = 0,
    @SerializedName("preview_url") val previewUrl: String = "",  // 30秒预览
    @SerializedName("external_urls") val externalUrls: Map<String, String>? = null
)

data class SpotifyArtist(
    @SerializedName("name") val name: String = ""
)

data class SpotifyAlbum(
    @SerializedName("name") val name: String = "",
    @SerializedName("images") val images: List<SpotifyImage> = emptyList()
)

data class SpotifyImage(
    @SerializedName("url") val url: String = "",
    @SerializedName("width") val width: Int = 0,
    @SerializedName("height") val height: Int = 0
)

interface SpotifySearchApi {
    @GET("v1/search")
    suspend fun search(
        @Query("q") query: String,
        @Query("type") type: String = "track",
        @Query("limit") limit: Int = 30,
        @Query("market") market: String = "CN",
        @Header("Authorization") authorization: String
    ): SpotifySearchResponse
}
