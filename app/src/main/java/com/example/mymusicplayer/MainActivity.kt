package com.example.mymusicplayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape // 刚才报错就是缺这一行
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import coil.compose.AsyncImage
import com.example.mymusicplayer.model.mockSongList
import com.example.mymusicplayer.ui.screens.PlayerDetailScreen
import com.example.mymusicplayer.ui.screens.SongListScreen
import com.example.mymusicplayer.ui.theme.MyMusicPlayerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 初始化全局大脑 (ViewModel)
        val viewModel = MusicViewModel(this)

        setContent {
            MyMusicPlayerTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    // 1. 底层：歌单列表
                    SongListScreen(onSongClick = { song ->
                        viewModel.play(song)
                    })

                    // 2. 中层：底部播放控制条 (只有在有歌曲播放时才显示)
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

                    // 3. 顶层：全屏详情页
                    if (viewModel.showDetail && viewModel.currentSong != null) {
                        // 找到当前歌曲在列表中的索引，方便切歌
                        val currentIndex = mockSongList.indexOf(viewModel.currentSong)

                        PlayerDetailScreen(
                            song = viewModel.currentSong!!,
                            player = viewModel.musicPlayer,
                            onBack = { viewModel.showDetail = false },
                            onNext = {
                                val nextIndex = (currentIndex + 1) % mockSongList.size
                                viewModel.play(mockSongList[nextIndex])
                            },
                            onPrevious = {
                                val prevIndex = if (currentIndex > 0) currentIndex - 1 else mockSongList.size - 1
                                viewModel.play(mockSongList[prevIndex])
                            }
                        )
                        // 处理物理返回键，关闭详情页而不是退出 App
                        BackHandler {
                            viewModel.showDetail = false
                        }
                    }
                }
            }
        }
    }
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
            // 迷你封面
            AsyncImage(
                model = song.coverUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            // 歌名和歌手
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

            // 播放/暂停按钮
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