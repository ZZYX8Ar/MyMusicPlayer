package com.example.mymusicplayer.data

import com.example.mymusicplayer.model.Song
import com.example.mymusicplayer.model.mockSongList
import com.example.mymusicplayer.model.extraSongPool

/**
 * 音乐数据仓库
 * 直接使用本地确定的音频数据，不依赖任何可能失效的第三方 API
 */
class MusicRepository {

    /**
     * 获取推荐歌曲列表
     */
    fun getRecommendSongs(): List<Song> = mockSongList

    /**
     * 搜索歌曲 - 在本地歌曲池中搜索
     */
    fun searchSongs(keyword: String): List<Song> {
        if (keyword.isBlank()) return emptyList()
        val allSongs = mockSongList + extraSongPool
        return allSongs.filter {
            it.title.contains(keyword, ignoreCase = true) ||
            it.artist.contains(keyword, ignoreCase = true)
        }.ifEmpty {
            // 搜不到时返回全部歌曲让用户自己选
            allSongs
        }
    }

    /**
     * 获取每日推荐歌曲
     */
    fun getDailyRecommend(): List<Song> = mockSongList

    /**
     * 获取歌单列表
     */
    fun getPlaylists(): List<PlaylistInfo> = listOf(
        PlaylistInfo(1, "华语流行精选", "最热门的华语流行歌曲", 0xFFD33A31, "328万"),
        PlaylistInfo(2, "深夜emo电台", "深夜一个人的时候听", 0xFF5B8FF9, "186万"),
        PlaylistInfo(3, "纯音乐学习", "专注学习的纯音乐", 0xFF7C4DFF, "95万"),
        PlaylistInfo(4, "运动健身", "燃脂必备动感音乐", 0xFFFF8A65, "210万"),
        PlaylistInfo(5, "经典老歌", "回味经典，岁月如歌", 0xFF26C6DA, "450万"),
        PlaylistInfo(6, "欧美热单", "Billboard热门单曲", 0xFFE84A42, "178万")
    )

    /**
     * 获取排行榜歌曲 - 使用额外歌曲池
     */
    fun getRankSongs(): List<Song> = extraSongPool.take(8)

    /**
     * 获取电台歌曲 - 使用额外歌曲池的另一部分
     */
    fun getRadioSongs(): List<Song> = extraSongPool.drop(4).take(8)

    /**
     * 获取每日推荐的另一批歌曲
     */
    fun getDailyRecommendAlt(): List<Song> = (mockSongList + extraSongPool).shuffled().take(8)
}

data class PlaylistInfo(
    val id: Int,
    val name: String,
    val description: String,
    val coverColor: Long,
    val playCount: String
)
