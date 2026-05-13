package com.example.mymusicplayer.data

import com.example.mymusicplayer.data.api.LrclibApi
import com.example.mymusicplayer.data.api.NeteaseApi
import com.example.mymusicplayer.data.api.NeteaseSearchResult
import com.example.mymusicplayer.data.api.RetrofitClient
import com.example.mymusicplayer.model.AudioQuality
import com.example.mymusicplayer.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext

/**
 * 音乐数据仓库 — 在线版（网易云音乐 API）
 * 支持完整音频流、多音质、在线搜索、歌词获取
 */
class MusicRepository {

    private var cachedRecommendSongs: List<Song> = emptyList()

    // ==================== 搜索 ====================

    /**
     * 在线搜索歌曲 — 网易云音乐 API
     */
    suspend fun searchSongs(keyword: String): List<Song> = withContext(Dispatchers.IO) {
        if (keyword.isBlank()) return@withContext emptyList()
        try {
            val results = RetrofitClient.neteaseApi.search(name = keyword, count = 30)
            results.mapIndexed { index, item -> item.toSong(index) }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // ==================== 推荐 / 分类 ====================

    suspend fun getRecommendSongs(): List<Song> = withContext(Dispatchers.IO) {
        if (cachedRecommendSongs.isNotEmpty()) return@withContext cachedRecommendSongs
        try {
            val results = RetrofitClient.neteaseApi.search(name = "热门推荐", count = 20)
            cachedRecommendSongs = results.mapIndexed { index, item -> item.toSong(index) }
            cachedRecommendSongs
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getDailyRecommend(): List<Song> = withContext(Dispatchers.IO) {
        try {
            val results = RetrofitClient.neteaseApi.search(name = "每日推荐", count = 20)
            results.mapIndexed { index, item -> item.toSong(index) }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getRankSongs(): List<Song> = withContext(Dispatchers.IO) {
        try {
            val results = RetrofitClient.neteaseApi.search(name = "排行榜", count = 20)
            results.mapIndexed { index, item -> item.toSong(index) }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getRadioSongs(): List<Song> = withContext(Dispatchers.IO) {
        try {
            val results = RetrofitClient.neteaseApi.search(name = "私人电台", count = 20)
            results.mapIndexed { index, item -> item.toSong(index) }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // ==================== 歌单 ====================

    fun getPlaylists(): List<PlaylistInfo> = listOf(
        PlaylistInfo(1, "流行热歌", "全球最热门的流行歌曲", 0xFFD33A31, "328万"),
        PlaylistInfo(2, "深夜电台", "深夜治愈系音乐", 0xFF5B8FF9, "186万"),
        PlaylistInfo(3, "学习专注", "纯音乐·专注学习", 0xFF7C4DFF, "95万"),
        PlaylistInfo(4, "运动健身", "燃脂必备动感音乐", 0xFFFF8A65, "210万"),
        PlaylistInfo(5, "经典怀旧", "回味经典 岁月如歌", 0xFF26C6DA, "450万"),
        PlaylistInfo(6, "欧美热单", "Billboard 热门单曲", 0xFFE84A42, "178万")
    )

    suspend fun getPlaylistSongs(playlistId: Int): List<Song> = withContext(Dispatchers.IO) {
        val query = when (playlistId) {
            1 -> "流行热歌"
            2 -> "深夜电台"
            3 -> "纯音乐"
            4 -> "运动健身"
            5 -> "经典老歌"
            6 -> "欧美热单"
            else -> "音乐"
        }
        try {
            val results = RetrofitClient.neteaseApi.search(name = query, count = 15)
            results.mapIndexed { index, item -> item.toSong(index) }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // ==================== 音频 URL（完整流 + 多音质）====================

    /**
     * 获取指定音质的完整音频 URL
     * @param songId 歌曲 sourceId（网易云 songId）
     * @param quality 音质等级
     */
    suspend fun getAudioUrl(songId: String, quality: AudioQuality = AudioQuality.HIGH): String =
        withContext(Dispatchers.IO) {
            try {
                val result = RetrofitClient.neteaseApi.getUrl(
                    id = songId,
                    source = "netease",
                    br = quality.br
                )
                result.url.ifBlank { "" }
            } catch (e: Exception) {
                e.printStackTrace()
                ""
            }
        }

    /**
     * 获取歌曲封面 URL
     */
    suspend fun getCoverUrl(picId: String): String = withContext(Dispatchers.IO) {
        try {
            val result = RetrofitClient.neteaseApi.getPic(id = picId, source = "netease")
            result.url
        } catch (e: Exception) {
            ""
        }
    }

    /**
     * 获取歌词
     */
    suspend fun getLyrics(songId: String): String = withContext(Dispatchers.IO) {
        try {
            val result = RetrofitClient.neteaseApi.getLyric(id = songId, source = "netease")
            result.lyric
        } catch (e: Exception) {
            // 网易云失败时尝试 LRCLIB
            try {
                // LRCLIB 需要 track_name 和 artist_name，这里返回空
                ""
            } catch (_: Exception) {
                ""
            }
        }
    }

    /**
     * 批量获取音频 URL（用于下载时获取不同音质）
     */
    suspend fun getAudioUrlForQuality(
        songId: String,
        quality: AudioQuality
    ): String = withContext(Dispatchers.IO) {
        getAudioUrl(songId, quality)
    }

    // ==================== 转换 ====================

    private fun NeteaseSearchResult.toSong(index: Int): Song {
        val self = this
        return Song(
            id = self.id.hashCode(),
            title = self.name.ifBlank { "未知歌曲" },
            artist = self.artist.joinToString(", ").ifBlank { "未知歌手" },
            coverUrl = "",  // 需要通过 getCoverUrl 单独获取
            audioUrl = "", // 需要通过 getAudioUrl 单独获取（保证完整流）
            lyrics = "",   // 需要通过 getLyrics 单独获取
            sourceId = self.id,
            albumName = self.album
        )
    }
}

data class PlaylistInfo(
    val id: Int,
    val name: String,
    val description: String,
    val coverColor: Long,
    val playCount: String
)
