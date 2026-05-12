package com.example.mymusicplayer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mymusicplayer.model.Song
import com.example.mymusicplayer.ui.theme.NetEaseRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongListScreen(
    songs: List<Song> = emptyList(),
    onSongClick: (Song) -> Unit,
    onFavoriteClick: (Song) -> Unit = {},
    favoriteIds: Set<Int> = emptySet(),
    onShowFavorites: () -> Unit = {},
    isLoading: Boolean = false,
    loadError: String? = null,
    onRetry: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("发现音乐", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onShowFavorites) {
                        Icon(Icons.Default.Favorite, contentDescription = "收藏列表",
                            tint = NetEaseRed)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = NetEaseRed)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("正在加载音乐...", color = MaterialTheme.colorScheme.outline)
                        }
                    }
                }
                loadError != null && songs.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.CloudOff,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("网络连接失败", fontWeight = FontWeight.Medium)
                            Text(
                                text = loadError,
                                color = MaterialTheme.colorScheme.outline,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onRetry,
                                colors = ButtonDefaults.buttonColors(containerColor = NetEaseRed)
                            ) {
                                Text("重试")
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn {
                        items(songs) { song ->
                            SongItem(
                                song = song,
                                isFavorite = favoriteIds.contains(song.id),
                                onClick = { onSongClick(song) },
                                onFavoriteClick = { onFavoriteClick(song) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SongItem(
    song: Song,
    isFavorite: Boolean = false,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 封面占位
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(NetEaseRed.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.MusicNote,
                contentDescription = null,
                tint = NetEaseRed,
                modifier = Modifier.size(28.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = song.title, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(text = song.artist, fontSize = 14.sp, color = MaterialTheme.colorScheme.outline)
        }

        IconButton(onClick = onFavoriteClick) {
            Icon(
                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "收藏",
                tint = if (isFavorite) NetEaseRed else MaterialTheme.colorScheme.outline
            )
        }

        Text(text = "⋮", fontSize = 20.sp, color = MaterialTheme.colorScheme.outline)
    }
}