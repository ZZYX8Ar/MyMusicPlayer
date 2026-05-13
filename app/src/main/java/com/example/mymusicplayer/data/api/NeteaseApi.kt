package com.example.mymusicplayer.data.api

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * 网易云音乐第三方 API — gdstudio.xyz
 * 免费，无需注册，支持完整音频流
 * 搜索: types=search
 * 音频: types=url&id={songId}
 * 封面: types=pic&id={picId}
 * 歌词: types=lyric&id={songId}
 */

// ========== 搜索 ==========

data class NeteaseSearchResult(
    @SerializedName("id") val id: String = "",
    @SerializedName("name") val name: String = "",
    @SerializedName("artist") val artist: List<String> = emptyList(),
    @SerializedName("album") val album: String = "",
    @SerializedName("pic_id") val picId: String = "",
    @SerializedName("url_id") val urlId: String = "",
    @SerializedName("lyric_id") val lyricId: String = "",
    @SerializedName("source") val source: String = "",
    @SerializedName("from") val from: String = ""
)

// ========== 音频 URL ==========

data class NeteaseUrlResult(
    @SerializedName("url") val url: String = "",
    @SerializedName("br") val bitrate: Int = 0,
    @SerializedName("size") val size: Long = 0,
    @SerializedName("from") val from: String = ""
)

// ========== 封面 ==========

data class NeteasePicResult(
    @SerializedName("url") val url: String = "",
    @SerializedName("from") val from: String = ""
)

// ========== 歌词 ==========

data class NeteaseLyricResult(
    @SerializedName("lyric") val lyric: String = "",
    @SerializedName("tlyric") val tlyric: String = "",  // 中文翻译
    @SerializedName("from") val from: String = ""
)

interface NeteaseApi {
    @GET("api.php")
    suspend fun search(
        @Query("types") types: String = "search",
        @Query("count") count: Int = 30,
        @Query("source") source: String = "netease",
        @Query("name") name: String
    ): List<NeteaseSearchResult>

    @GET("api.php")
    suspend fun search(
        @Query("types") types: String = "search",
        @Query("source") source: String = "netease",
        @Query("name") name: String
    ): List<NeteaseSearchResult>

    @GET("api.php")
    suspend fun getUrl(
        @Query("types") types: String = "url",
        @Query("id") id: String,
        @Query("source") source: String = "netease",
        @Query("br") br: Int = 320000
    ): NeteaseUrlResult

    @GET("api.php")
    suspend fun getPic(
        @Query("types") types: String = "pic",
        @Query("id") id: String,
        @Query("source") source: String = "netease"
    ): NeteasePicResult

    @GET("api.php")
    suspend fun getLyric(
        @Query("types") types: String = "lyric",
        @Query("id") id: String,
        @Query("source") source: String = "netease"
    ): NeteaseLyricResult
}
