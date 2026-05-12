package com.example.mymusicplayer

import android.content.Context
import androidx.compose.runtime.*
import com.example.mymusicplayer.data.FavoriteManager
import com.example.mymusicplayer.data.MusicRepository
import com.example.mymusicplayer.data.PlaylistInfo
import com.example.mymusicplayer.model.Song
import com.example.mymusicplayer.model.mockSongList
import com.example.mymusicplayer.player.MyMusicPlayer

class MusicViewModel(context: Context) {
    val musicPlayer = MyMusicPlayer(context)
    val favoriteManager = FavoriteManager(context)
    val repository = MusicRepository()

    var currentSong by mutableStateOf<Song?>(null)
    var showDetail by mutableStateOf(false)

    // 当前使用的歌单
    var songList by mutableStateOf(mockSongList)
        private set

    // 加载状态
    var isLoading by mutableStateOf(false)
        private set

    // 搜索状态
    var searchResults by mutableStateOf<List<Song>>(emptyList())
        private set
    var isSearching by mutableStateOf(false)
        private set
    var showSearch by mutableStateOf(false)
        private set

    // 歌单列表
    var playlists by mutableStateOf<List<PlaylistInfo>>(emptyList())
        private set

    // 收藏状态
    var favoriteIds by mutableStateOf(favoriteManager.getFavoriteIds())
        private set

    val favoriteSongs: List<Song>
        get() = favoriteManager.getFavoriteSongs()

    init {
        playlists = repository.getPlaylists()
    }

    /**
     * 搜索歌曲 - 本地即时搜索
     */
    fun searchSongs(keyword: String) {
        if (keyword.isBlank()) {
            searchResults = emptyList()
            showSearch = false
            return
        }
        showSearch = true
        searchResults = repository.searchSongs(keyword)
    }

    /**
     * 加载分类歌曲 - 每日推荐、排行榜、电台等
     */
    fun loadCategorySongs(categoryType: CategoryType) {
        isLoading = true
        // 模拟一点加载时间让UI有反馈
        songList = when (categoryType) {
            CategoryType.DAILY_RECOMMEND -> repository.getDailyRecommend()
            CategoryType.RANKING -> repository.getRankSongs()
            CategoryType.RADIO -> repository.getRadioSongs()
            CategoryType.PLAYLIST -> repository.getRecommendSongs()
            CategoryType.LIVE -> repository.getRankSongs()
        }
        isLoading = false
    }

    fun isFavorite(song: Song): Boolean {
        return favoriteIds.contains(song.id)
    }

    fun toggleFavorite(song: Song): Boolean {
        val newState = favoriteManager.toggleFavorite(song)
        favoriteIds = favoriteManager.getFavoriteIds()
        return newState
    }

    fun play(song: Song) {
        if (currentSong?.id == song.id) {
            if (!musicPlayer.exoPlayer.isPlaying) {
                musicPlayer.exoPlayer.play()
            }
            showDetail = true
            return
        }
        currentSong = song
        musicPlayer.playSong(song.audioUrl)
        showDetail = true
    }

    /**
     * 从播放列表中切歌
     */
    fun playFromPlaylist(song: Song, playlist: List<Song>) {
        songList = playlist
        play(song)
    }
}

enum class CategoryType {
    DAILY_RECOMMEND,
    PLAYLIST,
    RANKING,
    RADIO,
    LIVE
}
