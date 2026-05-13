package com.example.mymusicplayer.data.api

import retrofit2.http.GET
import retrofit2.http.Path

/**
 * lyrics.ovh API — 免费歌词接口，无需 Key
 * 支持英文歌词，中文歌曲可能无结果
 */
interface LyricsApi {

    @GET("v1/{artist}/{title}")
    suspend fun getLyrics(
        @Path("artist") artist: String,
        @Path("title") title: String
    ): LyricsResponse
}

data class LyricsResponse(
    val lyrics: String = "",
    val error: String = ""
)
