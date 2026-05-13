package com.example.mymusicplayer.data.api

import com.google.gson.annotations.SerializedName

/**
 * iTunes Search API 响应
 */
data class ItunesSearchResponse(
    @SerializedName("resultCount") val resultCount: Int = 0,
    @SerializedName("results") val results: List<ItunesTrack> = emptyList()
)

data class ItunesTrack(
    @SerializedName("trackId") val trackId: Long = 0,
    @SerializedName("trackName") val trackName: String = "",
    @SerializedName("artistName") val artistName: String = "",
    @SerializedName("collectionName") val collectionName: String = "",
    @SerializedName("previewUrl") val previewUrl: String = "",       // 30秒预览音频 URL
    @SerializedName("artworkUrl100") val artworkUrl100: String = "", // 专辑封面（100x100）
    @SerializedName("artworkUrl60") val artworkUrl60: String = "",
    @SerializedName("trackTimeMillis") val trackTimeMillis: Long = 0,
    @SerializedName("primaryGenreName") val primaryGenreName: String = "",
    @SerializedName("trackViewUrl") val trackViewUrl: String = ""
)
