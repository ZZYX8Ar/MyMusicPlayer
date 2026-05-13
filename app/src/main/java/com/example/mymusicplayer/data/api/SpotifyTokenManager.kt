package com.example.mymusicplayer.data.api

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Spotify Token 管理器 — 自动获取和缓存 access token
 * Token 有效期 1 小时，到期自动刷新
 */
object SpotifyTokenManager {

    private const val CLIENT_ID = "a353e5ffbaf94819902d54babb2ae2d0"
    private const val CLIENT_SECRET = "5da4f002f9a24bc186b1aea59995a2b1"

    private var cachedToken: String? = null
    private var tokenExpireTime: Long = 0
    private val mutex = Mutex()

    suspend fun getToken(): String = mutex.withLock {
        val now = System.currentTimeMillis()
        if (cachedToken != null && now < tokenExpireTime) {
            return cachedToken!!
        }

        try {
            val response = RetrofitClient.spotifyAuthApi.getToken(
                clientId = CLIENT_ID,
                clientSecret = CLIENT_SECRET
            )
            if (response.accessToken.isNotBlank()) {
                cachedToken = response.accessToken
                // 提前 5 分钟过期，避免边界问题
                tokenExpireTime = now + (response.expiresIn - 300) * 1000L
                return response.accessToken
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return ""
    }
}
