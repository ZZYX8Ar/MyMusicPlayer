package com.example.mymusicplayer

import android.content.Context
import androidx.compose.runtime.*
import com.example.mymusicplayer.data.DownloadManager
import com.example.mymusicplayer.data.FavoriteManager
import com.example.mymusicplayer.data.MusicRepository
import com.example.mymusicplayer.data.PlaylistInfo
import com.example.mymusicplayer.data.ProfileManager
import com.example.mymusicplayer.model.AudioQuality
import com.example.mymusicplayer.model.DownloadStatus
import com.example.mymusicplayer.model.Song
import com.example.mymusicplayer.model.mockSongList
import com.example.mymusicplayer.model.extraSongPool
import com.example.mymusicplayer.player.MyMusicPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MusicViewModel(context: Context) {
    val musicPlayer = MyMusicPlayer(context)
    val favoriteManager = FavoriteManager(context)
    val profileManager = ProfileManager.getInstance(context)
    val repository = MusicRepository()
    val downloadManager = DownloadManager(context)

    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)

    var currentSong by mutableStateOf<Song?>(null)
    var showDetail by mutableStateOf(false)

    // 当前使用的歌单
    var songList by mutableStateOf<List<Song>>(emptyList())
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

    // 当前音质
    var currentQuality by mutableStateOf(AudioQuality.HIGH)
        private set

    // 当前歌曲的完整音频 URL（从网络获取后缓存）
    private var currentAudioUrl: String = ""

    val favoriteSongs: List<Song>
        get() = favoriteManager.getFavoriteSongs()

    init {
        playlists = repository.getPlaylists()
        loadRecommendSongs()
    }

    private fun loadRecommendSongs() {
        scope.launch {
            isLoading = true
            try {
                val songs = repository.getRecommendSongs()
                songList = songs.ifEmpty { mockSongList }
            } catch (e: Exception) {
                songList = mockSongList
            }
            isLoading = false
        }
    }

    // ==================== 搜索 ====================

    fun searchSongs(keyword: String) {
        if (keyword.isBlank()) {
            searchResults = emptyList()
            showSearch = false
            return
        }
        showSearch = true
        isSearching = true
        scope.launch {
            try {
                val results = repository.searchSongs(keyword)
                searchResults = results
            } catch (e: Exception) {
                searchResults = emptyList()
            }
            isSearching = false
        }
    }

    // ==================== 分类加载 ====================

    fun loadCategorySongs(categoryType: CategoryType) {
        isLoading = true
        scope.launch {
            try {
                val songs = when (categoryType) {
                    CategoryType.DAILY_RECOMMEND -> repository.getDailyRecommend()
                    CategoryType.RANKING -> repository.getRankSongs()
                    CategoryType.RADIO -> repository.getRadioSongs()
                    CategoryType.PLAYLIST -> repository.getRecommendSongs()
                    CategoryType.LIVE -> repository.getRankSongs()
                }
                songList = songs.ifEmpty { mockSongList }
            } catch (e: Exception) {
                songList = mockSongList
            }
            isLoading = false
        }
    }

    fun loadPlaylistSongs(playlistId: Int) {
        isLoading = true
        scope.launch {
            try {
                val songs = repository.getPlaylistSongs(playlistId)
                songList = songs.ifEmpty { mockSongList + extraSongPool }
            } catch (e: Exception) {
                songList = mockSongList + extraSongPool
            }
            isLoading = false
        }
    }

    // ==================== 播放（完整音频流）====================

    fun play(song: Song) {
        if (currentSong?.id == song.id) {
            if (!musicPlayer.exoPlayer.isPlaying) {
                musicPlayer.exoPlayer.play()
            }
            showDetail = true
            return
        }
        currentSong = song
        showDetail = true

        // 如果有本地下载，优先使用本地文件
        val localPath = downloadManager.getLocalPath(song.id)
        if (localPath != null) {
            currentAudioUrl = localPath
            musicPlayer.playSong(localPath)
            return
        }

        // 否则从网络获取完整音频流
        scope.launch {
            try {
                val url = repository.getAudioUrl(song.sourceId, currentQuality)
                if (url.isNotBlank()) {
                    currentAudioUrl = url
                    musicPlayer.playSong(url)
                } else {
                    // 回退到 song 自带的 audioUrl
                    musicPlayer.playSong(song.audioUrl)
                }
            } catch (e: Exception) {
                musicPlayer.playSong(song.audioUrl)
            }
        }
    }

    fun playFromPlaylist(song: Song, playlist: List<Song>) {
        songList = playlist
        play(song)
    }

    fun playNext() {
        val list = songList
        if (list.isEmpty()) return
        val currentIndex = list.indexOfFirst { it.id == currentSong?.id }
        val nextIndex = if (currentIndex < 0) 0 else (currentIndex + 1) % list.size
        play(list[nextIndex])
    }

    fun playPrevious() {
        val list = songList
        if (list.isEmpty()) return
        val currentIndex = list.indexOfFirst { it.id == currentSong?.id }
        val prevIndex = if (currentIndex <= 0) list.size - 1 else currentIndex - 1
        play(list[prevIndex])
    }

    // ==================== 音质 ====================

    fun setQuality(quality: AudioQuality) {
        currentQuality = quality
        // 如果当前有歌曲正在播放，重新获取 URL
        val song = currentSong ?: return
        if (currentAudioUrl.isNotBlank() && !downloadManager.isDownloaded(song.id)) {
            scope.launch {
                try {
                    val url = repository.getAudioUrl(song.sourceId, quality)
                    if (url.isNotBlank()) {
                        val pos = musicPlayer.getCurrentPosition()
                        currentAudioUrl = url
                        musicPlayer.playSong(url)
                        musicPlayer.seekTo(pos)
                    }
                } catch (_: Exception) {}
            }
        }
    }

    // ==================== 下载 ====================

    fun downloadSong(song: Song, quality: AudioQuality = currentQuality) {
        scope.launch {
            try {
                val url = repository.getAudioUrl(song.sourceId, quality)
                if (url.isNotBlank()) {
                    downloadManager.downloadSong(song, quality, url)
                }
            } catch (e: Exception) {
                // 下载失败
            }
        }
    }

    fun isDownloaded(songId: Int): Boolean = downloadManager.isDownloaded(songId)
    fun getDownloadStatus(songId: Int): DownloadStatus = downloadManager.getDownloadStatus(songId)
    fun deleteDownload(songId: Int) = downloadManager.deleteDownload(songId)

    // ==================== 收藏 ====================

    fun isFavorite(song: Song): Boolean = favoriteIds.contains(song.id)

    fun toggleFavorite(song: Song): Boolean {
        val newState = favoriteManager.toggleFavorite(song)
        favoriteIds = favoriteManager.getFavoriteIds()
        return newState
    }
}

enum class CategoryType {
    DAILY_RECOMMEND,
    PLAYLIST,
    RANKING,
    RADIO,
    LIVE
}
