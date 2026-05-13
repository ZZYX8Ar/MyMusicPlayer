package com.example.mymusicplayer.data.api

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * iTunes Search API — 苹果官方免费接口，无需 API Key
 * 文档：https://developer.apple.com/library/archive/documentation/AudioVideo/Conceptual/iTuneSearchAPI/
 */
interface ItunesApi {

    /**
     * 搜索歌曲
     * @param term 搜索关键词（支持中文，如"周杰伦"、"love"）
     * @param media 媒体类型：music
     * @param limit 返回数量（最大50）
     * @param country 国家代码：CN=中国
     */
    @GET("search")
    suspend fun search(
        @Query("term") term: String,
        @Query("media") media: String = "music",
        @Query("limit") limit: Int = 30,
        @Query("country") country: String = "CN"
    ): ItunesSearchResponse
}
