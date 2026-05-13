package com.example.mymusicplayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mymusicplayer.data.PlaylistInfo
import com.example.mymusicplayer.model.Song
import com.example.mymusicplayer.ui.screens.*
import com.example.mymusicplayer.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val viewModel = MusicViewModel(this)

        setContent {
            MyMusicPlayerTheme(darkTheme = true) {
                // 导航状态
                var currentScreen by remember { mutableStateOf(Screen.HOME) }
                // 分类详情页参数
                var categoryParam by remember { mutableStateOf<CategoryType?>(null) }
                // 歌单详情页参数
                var playlistParam by remember { mutableStateOf<PlaylistInfo?>(null) }

                Box(modifier = Modifier.fillMaxSize()) {
                    when (currentScreen) {
                        Screen.HOME -> {
                            HomeScreen(
                                viewModel = viewModel,
                                onSongClick = { song ->
                                    viewModel.playFromPlaylist(song, viewModel.songList)
                                },
                                onFavoriteClick = { song -> viewModel.toggleFavorite(song) },
                                onShowFavorites = { currentScreen = Screen.FAVORITES },
                                onShowProfile = { currentScreen = Screen.PROFILE },
                                onCategoryClick = { type ->
                                    categoryParam = type
                                    currentScreen = Screen.CATEGORY_DETAIL
                                },
                                onPlaylistClick = { playlistId ->
                                    val playlist = viewModel.playlists.find { it.id == playlistId }
                                    if (playlist != null) {
                                        playlistParam = playlist
                                        currentScreen = Screen.PLAYLIST_DETAIL
                                    }
                                }
                            )
                        }
                        Screen.FAVORITES -> {
                            FavoriteScreen(
                                favoriteSongs = viewModel.favoriteSongs,
                                onSongClick = { song ->
                                    viewModel.playFromPlaylist(song, viewModel.favoriteSongs)
                                },
                                onRemoveFavorite = { song -> viewModel.toggleFavorite(song) },
                                onBack = { currentScreen = Screen.HOME }
                            )
                            BackHandler { currentScreen = Screen.HOME }
                        }
                        Screen.PROFILE -> {
                            ProfileScreen(
                                profileManager = viewModel.profileManager,
                                favoriteCount = viewModel.favoriteIds.size,
                                onBack = { currentScreen = Screen.HOME }
                            )
                            BackHandler { currentScreen = Screen.HOME }
                        }
                        Screen.CATEGORY_DETAIL -> {
                            categoryParam?.let { type ->
                                CategoryDetailScreen(
                                    categoryType = type,
                                    viewModel = viewModel,
                                    onSongClick = { song ->
                                        viewModel.playFromPlaylist(song, viewModel.songList)
                                    },
                                    onBack = {
                                        currentScreen = Screen.HOME
                                        categoryParam = null
                                    }
                                )
                            }
                            BackHandler {
                                currentScreen = Screen.HOME
                                categoryParam = null
                            }
                        }
                        Screen.PLAYLIST_DETAIL -> {
                            playlistParam?.let { playlist ->
                                PlaylistDetailScreen(
                                    playlist = playlist,
                                    viewModel = viewModel,
                                    onSongClick = { song ->
                                        viewModel.playFromPlaylist(song, viewModel.songList)
                                    },
                                    onBack = {
                                        currentScreen = Screen.HOME
                                        playlistParam = null
                                    }
                                )
                            }
                            BackHandler {
                                currentScreen = Screen.HOME
                                playlistParam = null
                            }
                        }
                    }

                    // 底部播放控制条 — 全屏页隐藏
                    val showMiniPlayer = currentScreen == Screen.HOME ||
                            currentScreen == Screen.CATEGORY_DETAIL ||
                            currentScreen == Screen.PLAYLIST_DETAIL

                    if (showMiniPlayer && viewModel.currentSong != null) {
                        viewModel.currentSong?.let { song ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .navigationBarsPadding(),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                AnimeMiniPlayer(
                                    song = song,
                                    isPlaying = viewModel.musicPlayer.isPlayingState,
                                    onToggle = { viewModel.musicPlayer.togglePlay() },
                                    onClick = { viewModel.showDetail = true }
                                )
                            }
                        }
                    }

                    // 全屏详情页
                    if (viewModel.showDetail && viewModel.currentSong != null) {
                        PlayerDetailScreen(
                            song = viewModel.currentSong!!,
                            player = viewModel.musicPlayer,
                            viewModel = viewModel,
                            onBack = { viewModel.showDetail = false },
                            onNext = { viewModel.playNext() },
                            onPrevious = { viewModel.playPrevious() },
                            isFavorite = viewModel.isFavorite(viewModel.currentSong!!),
                            onToggleFavorite = { viewModel.toggleFavorite(viewModel.currentSong!!) },
                            onSeekToSong = { clickedSong ->
                                viewModel.playFromPlaylist(clickedSong, viewModel.songList)
                            }
                        )
                        BackHandler {
                            viewModel.showDetail = false
                        }
                    }
                }
            }
        }
    }
}

enum class Screen {
    HOME, FAVORITES, PROFILE, CATEGORY_DETAIL, PLAYLIST_DETAIL
}

// ============================================================
// 二次元风格 MiniPlayer
// ============================================================
@Composable
fun AnimeMiniPlayer(
    song: Song,
    isPlaying: Boolean,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .padding(horizontal = 10.dp, vertical = 12.dp)
            .fillMaxWidth()
            .height(62.dp)
            .clip(RoundedCornerShape(31.dp))
            .clickable { onClick() },
        color = DarkCard,
        tonalElevation = 8.dp,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 10.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            DarkCard,
                            SakuraPink.copy(alpha = 0.08f),
                            DarkCard
                        )
                    )
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 封面图标
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                SakuraPink.copy(alpha = 0.3f),
                                LavenderPurple.copy(alpha = 0.3f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = SakuraPinkLight,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 10.dp)
            ) {
                Text(
                    text = song.title,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = song.artist,
                    color = TextTertiary,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }

            IconButton(onClick = onToggle) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = SakuraPink,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}
