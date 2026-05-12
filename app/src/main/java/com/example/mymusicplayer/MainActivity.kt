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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mymusicplayer.ui.screens.FavoriteScreen
import com.example.mymusicplayer.ui.screens.HomeScreen
import com.example.mymusicplayer.ui.screens.PlayerDetailScreen
import com.example.mymusicplayer.ui.theme.MyMusicPlayerTheme
import com.example.mymusicplayer.ui.theme.NetEaseRed

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val viewModel = MusicViewModel(this)

        setContent {
            MyMusicPlayerTheme(darkTheme = true) {
                var currentScreen by remember { mutableStateOf(Screen.HOME) }

                Box(modifier = Modifier.fillMaxSize()) {
                    when (currentScreen) {
                        Screen.HOME -> {
                            HomeScreen(
                                viewModel = viewModel,
                                onSongClick = { song -> viewModel.play(song) },
                                onFavoriteClick = { song -> viewModel.toggleFavorite(song) },
                                onShowFavorites = { currentScreen = Screen.FAVORITES }
                            )
                        }
                        Screen.FAVORITES -> {
                            FavoriteScreen(
                                favoriteSongs = viewModel.favoriteSongs,
                                onSongClick = { song -> viewModel.play(song) },
                                onRemoveFavorite = { song -> viewModel.toggleFavorite(song) },
                                onBack = { currentScreen = Screen.HOME }
                            )
                        }
                    }

                    // 底部播放控制条
                    viewModel.currentSong?.let { song ->
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            MiniPlayer(
                                song = song,
                                isPlaying = viewModel.musicPlayer.isPlayingState,
                                onToggle = { viewModel.musicPlayer.togglePlay() },
                                onClick = { viewModel.showDetail = true }
                            )
                        }
                    }

                    // 全屏详情页
                    if (viewModel.showDetail && viewModel.currentSong != null) {
                        val currentIndex = viewModel.songList.indexOf(viewModel.currentSong)
                        val listSize = viewModel.songList.size

                        PlayerDetailScreen(
                            song = viewModel.currentSong!!,
                            player = viewModel.musicPlayer,
                            onBack = { viewModel.showDetail = false },
                            onNext = {
                                if (listSize > 0) {
                                    val nextIndex = (currentIndex + 1) % listSize
                                    viewModel.play(viewModel.songList[nextIndex])
                                }
                            },
                            onPrevious = {
                                if (listSize > 0) {
                                    val prevIndex = if (currentIndex > 0) currentIndex - 1 else listSize - 1
                                    viewModel.play(viewModel.songList[prevIndex])
                                }
                            },
                            isFavorite = viewModel.isFavorite(viewModel.currentSong!!),
                            onToggleFavorite = { viewModel.toggleFavorite(viewModel.currentSong!!) },
                            onSeekToSong = { clickedSong ->
                                // 从播放列表点击歌曲：更新歌单并播放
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
    HOME, FAVORITES
}

@Composable
fun MiniPlayer(
    song: com.example.mymusicplayer.model.Song,
    isPlaying: Boolean,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .padding(horizontal = 8.dp, vertical = 12.dp)
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(32.dp))
            .clickable { onClick() },
        color = Color(0xFF222222),
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(NetEaseRed.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = NetEaseRed,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(
                    text = song.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = song.artist,
                    color = Color.Gray,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }

            IconButton(onClick = onToggle) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}