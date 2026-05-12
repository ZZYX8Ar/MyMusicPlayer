package com.example.mymusicplayer.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mymusicplayer.model.Song
import com.example.mymusicplayer.player.MyMusicPlayer
import com.example.mymusicplayer.ui.theme.NetEaseRed
import kotlinx.coroutines.delay
import java.util.Locale

// --- 歌词解析 ---
data class LyricLine(val timeMs: Long, val content: String)

fun parseLyrics(lrc: String): List<LyricLine> {
    val lines = mutableListOf<LyricLine>()
    val regex = Regex("\\[(\\d{2}):(\\d{2})\\.(\\d{2})](.*)")
    lrc.lines().forEach { line ->
        val match = regex.find(line)
        if (match != null) {
            val min = match.groupValues[1].toLong()
            val sec = match.groupValues[2].toLong()
            val ms = match.groupValues[3].toLong()
            val time = (min * 60 + sec) * 1000 + ms * 10
            val content = match.groupValues[4].trim()
            if (content.isNotEmpty()) lines.add(LyricLine(time, content))
        }
    }
    return lines
}

fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    return String.format(Locale.getDefault(), "%02d:%02d", totalSeconds / 60, totalSeconds % 60)
}

// ============================================================
// 播放详情页
// ============================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerDetailScreen(
    song: Song,
    player: MyMusicPlayer,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    isFavorite: Boolean = false,
    onToggleFavorite: () -> Unit = {},
    onSeekToSong: (Song) -> Unit = {}
) {
    val isPlaying = player.isPlayingState
    var showLyrics by remember { mutableStateOf(false) }
    var showPlaylist by remember { mutableStateOf(false) }

    var currentPos by remember { mutableLongStateOf(0L) }
    var totalDuration by remember { mutableLongStateOf(0L) }
    var isDragging by remember { mutableStateOf(false) }
    var dragPosition by remember { mutableFloatStateOf(0f) }

    // 进度同步
    LaunchedEffect(isPlaying, isDragging) {
        while (true) {
            if (!isDragging) {
                currentPos = player.getCurrentPosition()
                totalDuration = player.getDuration()
            }
            delay(200)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A1A2E),
                        Color(0xFF16213E),
                        Color(0xFF0F0F23)
                    )
                )
            )
    ) {
        // 背景装饰光晕
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            NetEaseRed.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        radius = 600f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
        ) {
            // 顶部导航栏
            PlayerTopBar(song = song, onBack = onBack)

            // 中间内容区
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { showLyrics = !showLyrics },
                contentAlignment = Alignment.Center
            ) {
                if (!showLyrics) {
                    AlbumCoverView(song = song, isPlaying = isPlaying)
                } else {
                    LyricsView(
                        lyrics = song.lyrics,
                        currentPos = currentPos,
                        onSeek = { player.seekTo(it) }
                    )
                }
            }

            // 底部控制区
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            ) {
                // 进度条
                PlayerProgressBar(
                    currentPos = if (isDragging) dragPosition.toLong() else currentPos,
                    totalDuration = totalDuration,
                    isDragging = isDragging,
                    dragPosition = dragPosition,
                    onDragStart = { isDragging = true },
                    onDrag = { dragPosition = it },
                    onDragEnd = {
                        isDragging = false
                        player.seekTo(dragPosition.toLong())
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 播放控制按钮
                PlayerControls(
                    isPlaying = isPlaying,
                    isFavorite = isFavorite,
                    onTogglePlay = { player.togglePlay() },
                    onPrevious = onPrevious,
                    onNext = onNext,
                    onToggleFavorite = onToggleFavorite,
                    onShowPlaylist = { showPlaylist = true }
                )
            }
        }

        // 播放列表底部弹出
        if (showPlaylist) {
            ModalBottomSheet(
                onDismissRequest = { showPlaylist = false },
                containerColor = Color(0xFF1A1A2E)
            ) {
                PlaylistSheetContent(
                    currentSongId = song.id,
                    playlist = com.example.mymusicplayer.model.mockSongList + com.example.mymusicplayer.model.extraSongPool,
                    onSongClick = { clickedSong ->
                        showPlaylist = false
                        onSeekToSong(clickedSong)
                    }
                )
            }
        }

        // 播放错误提示
        player.errorMessage?.let { error ->
            Snackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                containerColor = Color(0xFFD32F2F),
                contentColor = Color.White
            ) {
                Text(text = error, fontSize = 14.sp)
            }
        }
    }
}

// --- 顶部导航栏 ---
@Composable
fun PlayerTopBar(song: Song, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                Icons.Default.KeyboardArrowDown,
                contentDescription = "返回",
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = song.title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = song.artist,
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 13.sp,
                maxLines = 1
            )
        }

        IconButton(onClick = { }) {
            Icon(
                Icons.Default.Share,
                contentDescription = "分享",
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// --- 唱片封面视图 ---
@Composable
fun AlbumCoverView(song: Song, isPlaying: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "rotation")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val displayRotation = if (isPlaying) rotation else 0f

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 40.dp)
    ) {
        Box(
            modifier = Modifier.size(280.dp),
            contentAlignment = Alignment.Center
        ) {
            // 唱片背景
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .rotate(displayRotation)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF2A2A3E),
                                Color(0xFF1A1A2E),
                                Color(0xFF0F0F23)
                            )
                        )
                    )
                    .border(
                        width = 3.dp,
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                NetEaseRed.copy(alpha = 0.3f),
                                Color.White.copy(alpha = 0.05f),
                                NetEaseRed.copy(alpha = 0.3f),
                                Color.White.copy(alpha = 0.05f)
                            )
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                // 封面图片区域
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    NetEaseRed.copy(alpha = 0.3f),
                                    NetEaseRed.copy(alpha = 0.1f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.5f),
                        modifier = Modifier.size(60.dp)
                    )
                }
            }

            // 中心点
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0F0F23))
                    .border(2.dp, Color.White.copy(alpha = 0.1f), CircleShape)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = song.title,
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = song.artist,
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
            maxLines = 1
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "点击切换歌词",
            color = Color.White.copy(alpha = 0.25f),
            fontSize = 12.sp
        )
    }
}

// --- 进度条 ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerProgressBar(
    currentPos: Long,
    totalDuration: Long,
    isDragging: Boolean,
    dragPosition: Float,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit
) {
    Column {
        Slider(
            value = if (isDragging) dragPosition else currentPos.toFloat().coerceAtLeast(0f),
            onValueChange = { onDrag(it) },
            onValueChangeFinished = { onDragEnd() },
            valueRange = 0f..totalDuration.toFloat().coerceAtLeast(1f),
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp),
            colors = SliderDefaults.colors(
                thumbColor = NetEaseRed,
                activeTrackColor = NetEaseRed,
                inactiveTrackColor = Color.White.copy(alpha = 0.15f)
            ),
            thumb = {
                Box(
                    modifier = Modifier
                        .size(if (isDragging) 16.dp else 12.dp)
                        .clip(CircleShape)
                        .background(NetEaseRed)
                        .border(2.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                )
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatTime(currentPos),
                color = Color.White.copy(alpha = 0.4f),
                fontSize = 11.sp
            )
            Text(
                text = formatTime(totalDuration),
                color = Color.White.copy(alpha = 0.4f),
                fontSize = 11.sp
            )
        }
    }
}

// --- 播放控制按钮 ---
@Composable
fun PlayerControls(
    isPlaying: Boolean,
    isFavorite: Boolean,
    onTogglePlay: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShowPlaylist: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 收藏
        IconButton(onClick = onToggleFavorite) {
            Icon(
                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "收藏",
                tint = if (isFavorite) NetEaseRed else Color.White.copy(alpha = 0.6f),
                modifier = Modifier.size(26.dp)
            )
        }

        // 上一首
        IconButton(onClick = onPrevious) {
            Icon(
                Icons.Default.SkipPrevious,
                contentDescription = "上一首",
                tint = Color.White,
                modifier = Modifier.size(36.dp)
            )
        }

        // 播放/暂停
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(NetEaseRed)
                .clickable { onTogglePlay() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isPlaying) "暂停" else "播放",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }

        // 下一首
        IconButton(onClick = onNext) {
            Icon(
                Icons.Default.SkipNext,
                contentDescription = "下一首",
                tint = Color.White,
                modifier = Modifier.size(36.dp)
            )
        }

        // 播放列表
        IconButton(onClick = onShowPlaylist) {
            Icon(
                Icons.AutoMirrored.Filled.List,
                contentDescription = "播放列表",
                tint = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

// --- 歌词视图 ---
@Composable
fun LyricsView(
    lyrics: String,
    currentPos: Long,
    onSeek: (Long) -> Unit = {}
) {
    val lyricLines = remember(lyrics) { parseLyrics(lyrics) }
    val listState = rememberLazyListState()

    if (lyricLines.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "暂无歌词",
                    color = Color.White.copy(alpha = 0.3f),
                    fontSize = 16.sp
                )
            }
        }
        return
    }

    val activeIndex = lyricLines.indexOfLast { currentPos >= it.timeMs }

    LaunchedEffect(activeIndex) {
        if (activeIndex >= 0) {
            listState.animateScrollToItem(
                index = activeIndex.coerceAtMost(lyricLines.size - 1),
                scrollOffset = -300
            )
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(vertical = 200.dp)
    ) {
        itemsIndexed(lyricLines) { index, line ->
            val isActive = index == activeIndex
            val alpha = when {
                isActive -> 1f
                kotlin.math.abs(index - activeIndex) <= 2 -> 0.5f
                else -> 0.25f
            }
            val fontSize = if (isActive) 20.sp else 16.sp
            val fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal

            Text(
                text = line.content,
                color = Color.White.copy(alpha = alpha),
                fontSize = fontSize,
                fontWeight = fontWeight,
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .clickable { onSeek(line.timeMs) },
                textAlign = TextAlign.Center,
                lineHeight = 28.sp
            )
        }
    }
}

// --- 播放列表底部弹出 ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistSheetContent(
    currentSongId: Int,
    playlist: List<Song>,
    onSongClick: (Song) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .heightIn(max = 450.dp)
    ) {
        Text(
            text = "当前播放队列 (${playlist.size}首)",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn {
            itemsIndexed(playlist) { index, song ->
                val isCurrentSong = song.id == currentSongId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSongClick(song) }
                        .background(
                            if (isCurrentSong) NetEaseRed.copy(alpha = 0.08f)
                            else Color.Transparent,
                            androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 序号或播放指示器
                    if (isCurrentSong) {
                        Icon(
                            Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = NetEaseRed,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Text(
                            text = "${index + 1}",
                            color = Color.White.copy(alpha = 0.3f),
                            fontSize = 14.sp,
                            modifier = Modifier.width(18.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = song.title,
                            color = if (isCurrentSong) NetEaseRed else Color.White,
                            fontSize = 15.sp,
                            fontWeight = if (isCurrentSong) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = song.artist,
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }

                    if (isCurrentSong) {
                        Text(
                            text = "播放中",
                            color = NetEaseRed.copy(alpha = 0.7f),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(40.dp))
    }
}

