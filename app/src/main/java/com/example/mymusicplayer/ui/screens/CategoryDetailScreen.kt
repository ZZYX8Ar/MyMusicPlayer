package com.example.mymusicplayer.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mymusicplayer.CategoryType
import com.example.mymusicplayer.MusicViewModel
import com.example.mymusicplayer.model.Song
import com.example.mymusicplayer.ui.theme.*

/**
 * 分类详情页 — 每日推荐、排行榜、电台等
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDetailScreen(
    categoryType: CategoryType,
    viewModel: MusicViewModel,
    onSongClick: (Song) -> Unit,
    onBack: () -> Unit
) {
    val title = when (categoryType) {
        CategoryType.DAILY_RECOMMEND -> "每日推荐"
        CategoryType.RANKING -> "排行榜"
        CategoryType.RADIO -> "私人电台"
        CategoryType.PLAYLIST -> "歌单广场"
        CategoryType.LIVE -> "直播"
    }

    val gradientColors = when (categoryType) {
        CategoryType.DAILY_RECOMMEND -> listOf(Color(0xFFFF6B9D), Color(0xFFFF8FC5))
        CategoryType.RANKING -> listOf(Color(0xFFB388FF), Color(0xFF7C4DFF))
        CategoryType.RADIO -> listOf(Color(0xFFFF8A65), Color(0xFFFF6B9D))
        CategoryType.PLAYLIST -> listOf(Color(0xFF26C6DA), Color(0xFFB388FF))
        CategoryType.LIVE -> listOf(Color(0xFF66BB6A), Color(0xFF26C6DA))
    }

    // 进入页面时加载歌曲
    LaunchedEffect(categoryType) {
        viewModel.loadCategorySongs(categoryType)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "返回",
                            tint = TextPrimary
                        )
                    }
                },
                title = {
                    Text(
                        text = title,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.loadCategorySongs(categoryType) }) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "刷新",
                            tint = TextSecondary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBackground
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DarkBackground,
                            Color(0xFF120A1E),
                            DarkBackground
                        )
                    )
                )
        ) {
            val songs: List<Song> = viewModel.songList

            when {
                viewModel.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = SakuraPink)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("加载中...", color = TextTertiary)
                        }
                    }
                }
                songs.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.MusicOff,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = TextTertiary.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("暂无歌曲", color = TextTertiary, fontSize = 16.sp)
                            Text(
                                "点击右上角刷新重试",
                                color = TextTertiary.copy(alpha = 0.6f),
                                fontSize = 13.sp
                            )
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 90.dp)
                    ) {
                        // 顶部横幅
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Brush.horizontalGradient(gradientColors))
                                    .padding(20.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Column {
                                    Text(
                                        text = "♪ $title",
                                        color = Color.White,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${songs.size} 首歌曲 · 在线高音质",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }

                        // 全量播放按钮
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = {
                                        if (songs.isNotEmpty()) {
                                            onSongClick(songs.first())
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                    shape = RoundedCornerShape(22.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SakuraPink
                                    )
                                ) {
                                    Icon(
                                        Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("播放全部", fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                OutlinedButton(
                                    onClick = {
                                        val shuffled = songs.shuffled()
                                        if (shuffled.isNotEmpty()) {
                                            onSongClick(shuffled.first())
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                    shape = RoundedCornerShape(22.dp),
                                    border = BorderStroke(1.dp, SakuraPink.copy(alpha = 0.5f))
                                ) {
                                    Icon(
                                        Icons.Default.Shuffle,
                                        contentDescription = null,
                                        tint = SakuraPink,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("随机播放", color = SakuraPink, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // 歌曲列表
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
