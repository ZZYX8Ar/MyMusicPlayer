package com.example.mymusicplayer.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mymusicplayer.MusicViewModel
import com.example.mymusicplayer.data.PlaylistInfo
import com.example.mymusicplayer.model.Song
import com.example.mymusicplayer.ui.theme.*

/**
 * 歌单详情页
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetailScreen(
    playlist: PlaylistInfo,
    viewModel: MusicViewModel,
    onSongClick: (Song) -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(playlist.id) {
        viewModel.loadPlaylistSongs(playlist.id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回", tint = TextPrimary)
                    }
                },
                title = {
                    Text(
                        text = playlist.name,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.loadPlaylistSongs(playlist.id) }) {
                        Icon(Icons.Default.Refresh, contentDescription = "刷新", tint = TextSecondary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(DarkBackground, Color(0xFF120A1E), DarkBackground)
                    )
                )
        ) {
            val songs: List<Song> = viewModel.songList

            when {
                viewModel.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = SakuraPink)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("加载中...", color = TextTertiary)
                        }
                    }
                }
                songs.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.MusicOff, contentDescription = null, modifier = Modifier.size(64.dp), tint = TextTertiary.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("暂无歌曲", color = TextTertiary, fontSize = 16.sp)
                        }
                    }
                }
                else -> {
                    LazyColumn(contentPadding = PaddingValues(bottom = 90.dp)) {
                        // 歌单头部
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color(playlist.coverColor).copy(alpha = 0.4f),
                                                Color(playlist.coverColor).copy(alpha = 0.15f)
                                            )
                                        )
                                    )
                                    .padding(20.dp)
                            ) {
                                Column {
                                    Text(
                                        text = playlist.name,
                                        color = Color.White,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = playlist.description,
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "${songs.size} 首 · ${playlist.playCount} 播放",
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        // 播放全部 / 随机播放
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { if (songs.isNotEmpty()) onSongClick(songs.first()) },
                                    modifier = Modifier.weight(1f).height(44.dp),
                                    shape = RoundedCornerShape(22.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SakuraPink)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("播放全部", fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                OutlinedButton(
                                    onClick = {
                                        val shuffled = songs.shuffled()
                                        if (shuffled.isNotEmpty()) onSongClick(shuffled.first())
                                    },
                                    modifier = Modifier.weight(1f).height(44.dp),
                                    shape = RoundedCornerShape(22.dp),
                                    border = BorderStroke(1.dp, SakuraPink.copy(alpha = 0.5f))
                                ) {
                                    Icon(Icons.Default.Shuffle, contentDescription = null, tint = SakuraPink, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("随机播放", color = SakuraPink, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        itemsIndexed(songs) { index: Int, song: Song ->
                            AnimeSongListItem(
                                song = song,
                                index = index + 1,
                                isFavorite = viewModel.favoriteIds.contains(song.id),
                                onClick = { onSongClick(song) },
                                onFavoriteClick = { viewModel.toggleFavorite(song) }
                            )
                        }
                    }
                }
            }
        }
    }
}
