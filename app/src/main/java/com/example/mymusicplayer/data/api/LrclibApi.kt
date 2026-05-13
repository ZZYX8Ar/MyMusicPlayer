package com.example.mymusicplayer.data.api

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * LRCLIB — 免费开源歌词 API，支持中文
 * 官网：https://lrclib.net
 * 无需 API Key
 */
interface LrclibApi {

    /**
     * 搜索歌词
     * @param trackName 歌曲名
     * @param artistName 歌手名
     */
    @GET("search")
    suspend fun getLyrics(
        @Query("track_name") trackName: String,
        @Query("artist_name") artistName: String
    ): String  // 直接返回纯文本 LRC 歌词
}
