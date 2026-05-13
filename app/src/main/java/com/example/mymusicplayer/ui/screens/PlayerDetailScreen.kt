package com.example.mymusicplayer.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mymusicplayer.MusicViewModel
import com.example.mymusicplayer.data.PlaylistInfo
import com.example.mymusicplayer.model.AudioQuality
import com.example.mymusicplayer.model.DownloadStatus
import com.example.mymusicplayer.model.Song
import com.example.mymusicplayer.player.MyMusicPlayer
import com.example.mymusicplayer.ui.components.DownloadDialog
import com.example.mymusicplayer.ui.components.QualitySelectorDialog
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
    viewModel: MusicViewModel,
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
    var showQualityDialog by remember { mutableStateOf(false) }
    var showDownloadDialog by remember { mutableStateOf(false) }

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
            PlayerTopBar(
                song = song,
                onBack = onBack,
                qualityLabel = viewModel.currentQuality.label,
                onQualityClick = { showQualityDialog = true },
                onDownloadClick = { showDownloadDialog = true }
            )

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
                    AlbumCoverView(
                        song = song,
                        isPlaying = isPlaying,
                        currentPos = currentPos
                    )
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
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                // 美化进度条
                BeautifulProgressBar(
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

                Spacer(modifier = Modifier.height(20.dp))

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
                    playlist = viewModel.songList,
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

    // 音质选择对话框
    if (showQualityDialog) {
        QualitySelectorDialog(
            currentQuality = viewModel.currentQuality,
            onQualitySelected = { viewModel.setQuality(it) },
            onDismiss = { showQualityDialog = false }
        )
    }

    // 下载对话框
    if (showDownloadDialog) {
        DownloadDialog(
            songTitle = song.title,
            onDownload = { quality ->
                showDownloadDialog = false
                viewModel.downloadSong(song, quality)
            },
            onDismiss = { showDownloadDialog = false }
        )
    }
}

// --- 顶部导航栏 ---
@Composable
fun PlayerTopBar(
    song: Song,
    onBack: () -> Unit,
    qualityLabel: String = "",
    onQualityClick: () -> Unit = {},
    onDownloadClick: () -> Unit = {}
) {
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

        // 音质按钮
        TextButton(onClick = onQualityClick) {
            Text(
                text = qualityLabel,
                color = NetEaseRed.copy(alpha = 0.8f),
                fontSize = 12.sp
            )
        }

        // 下载按钮
        IconButton(onClick = onDownloadClick) {
            Icon(
                Icons.Default.Download,
                contentDescription = "下载",
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// --- 唱片封面视图（带歌词预览）---
@Composable
fun AlbumCoverView(song: Song, isPlaying: Boolean, currentPos: Long = 0L) {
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

    val lyricLines = remember(song.lyrics) { parseLyrics(song.lyrics) }
    val activeLyricIndex = if (lyricLines.isNotEmpty()) lyricLines.indexOfLast { currentPos >= it.timeMs } else -1

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 40.dp)
    ) {
        Box(
            modifier = Modifier.size(240.dp),
            contentAlignment = Alignment.Center
        ) {
            // 唱片外圈光晕
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                NetEaseRed.copy(alpha = 0.1f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // 唱片背景
            Box(
                modifier = Modifier
                    .size(240.dp)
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
                        .size(150.dp)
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
                        modifier = Modifier.size(50.dp)
                    )
                }
            }

            // 中心点
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0F0F23))
                    .border(2.dp, Color.White.copy(alpha = 0.1f), CircleShape)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = song.title,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = song.artist,
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            maxLines = 1
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 歌词预览
        if (lyricLines.isNotEmpty()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                verticalArrangement = Arrangement.Center
            ) {
                for (offset in -1..1) {
                    val idx = activeLyricIndex + offset
                    val line = if (idx in lyricLines.indices) lyricLines[idx] else null
                    val isCurrent = offset == 0
                    Text(
                        text = line?.content ?: "",
                        color = if (isCurrent) Color.White.copy(alpha = 0.95f)
                        else Color.White.copy(alpha = 0.3f),
                        fontSize = if (isCurrent) 15.sp else 13.sp,
                        fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "暂无歌词",
                    color = Color.White.copy(alpha = 0.2f),
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "点击切换全屏歌词",
            color = Color.White.copy(alpha = 0.2f),
            fontSize = 11.sp
        )
    }
}

// ============================================================
// 美化进度条
// ============================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeautifulProgressBar(
    currentPos: Long,
    totalDuration: Long,
    isDragging: Boolean,
    dragPosition: Float,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit
) {
    val progress = if (totalDuration > 0) {
        (if (isDragging) dragPosition else currentPos.toFloat()) / totalDuration.toFloat()
    } else 0f

    Column(modifier = Modifier.fillMaxWidth()) {
        // 自定义绘制进度条
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { /* 让 Slider 处理点击 */ }
        ) {
            // 使用 Slider 但完全自定义样式
            Slider(
                value = progress.coerceIn(0f, 1f),
                onValueChange = { onDrag(it * totalDuration.toFloat()) },
                onValueChangeFinished = { onDragEnd() },
                valueRange = 0f..1f,
                modifier = Modifier.fillMaxWidth(),
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = NetEaseRed,
                    inactiveTrackColor = Color.White.copy(alpha = 0.12f)
                ),
                thumb = {
                    Box(
                        modifier = Modifier
                            .size(if (isDragging) 18.dp else 14.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(
                                width = 3.dp,
                                color = NetEaseRed,
                                shape = CircleShape
                            )
                    )
                }
            )
        }

        // 时间标签
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatTime(if (isDragging) dragPosition.toLong() else currentPos),
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = formatTime(totalDuration),
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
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
                modifier = Modifier.size(40.dp)
            )
        }

        // 播放/暂停
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            NetEaseRed,
                            NetEaseRed.copy(alpha = 0.8f)
                        )
                    )
                )
                .clickable { onTogglePlay() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isPlaying) "暂停" else "播放",
                tint = Color.White,
                modifier = Modifier.size(34.dp)
            )
        }

        // 下一首
        IconButton(onClick = onNext) {
            Icon(
                Icons.Default.SkipNext,
                contentDescription = "下一首",
                tint = Color.White,
                modifier = Modifier.size(40.dp)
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

    var isUserScrolling by remember { mutableStateOf(false) }

    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) {
            isUserScrolling = true
        }
    }

    LaunchedEffect(activeIndex) {
        if (activeIndex >= 0 && !isUserScrolling) {
            listState.animateScrollToItem(
                index = activeIndex.coerceAtMost(lyricLines.size - 1),
                scrollOffset = -300
            )
        }
    }

    LaunchedEffect(isUserScrolling) {
        if (isUserScrolling) {
            delay(3000)
            isUserScrolling = false
        }
    }

    var userClicked by remember { mutableStateOf(false) }
    LaunchedEffect(userClicked) {
        if (userClicked) {
            isUserScrolling = false
            userClicked = false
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
                    .clickable {
                        onSeek(line.timeMs)
                        userClicked = true
                    },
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
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
