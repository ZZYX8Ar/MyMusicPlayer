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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mymusicplayer.model.Song
import com.example.mymusicplayer.model.mockSongList
import com.example.mymusicplayer.player.MyMusicPlayer
import kotlinx.coroutines.delay
import java.util.Locale

// --- 数据模型与解析 ---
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerDetailScreen(
    song: Song,
    player: MyMusicPlayer,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    val isPlaying = player.isPlayingState
    var showLyrics by remember { mutableStateOf(false) }
    var showPlaylist by remember { mutableStateOf(false) }

    // 进度条相关状态
    var currentPos by remember { mutableLongStateOf(player.getCurrentPosition()) }
    var totalDuration by remember { mutableLongStateOf(player.getDuration()) }
    var isDragging by remember { mutableStateOf(false) }
    var dragPosition by remember { mutableFloatStateOf(0f) }

    // 1. 唱片旋转动画
    val rotationAnim = remember { Animatable(0f) }
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (true) {
                rotationAnim.snapTo((rotationAnim.value + 0.4f) % 360f)
                delay(16)
            }
        }
    }

    // 2. 唱针位置动画
    val needleRotation by animateFloatAsState(
        targetValue = if (isPlaying) 0f else -30f,
        animationSpec = tween(500), label = ""
    )

    // 3. 进度同步：拖动时不更新，播放时每300ms更新一次
    LaunchedEffect(isPlaying, isDragging) {
        while (true) {
            if (!isDragging) {
                currentPos = player.getCurrentPosition()
                totalDuration = player.getDuration()
            }
            delay(300)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // 背景毛玻璃
        AsyncImage(
            model = song.coverUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().blur(80.dp).graphicsLayer(alpha = 0.5f)
        )
        Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black))))

        Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
            // 顶部
            TopBar(song, onBack)

            // 中间内容：点击切换唱片/歌词
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { showLyrics = !showLyrics },
                contentAlignment = Alignment.Center
            ) {
                if (!showLyrics) {
                    DiscView(song.coverUrl, rotationAnim.value, needleRotation)
                } else {
                    LyricsDisplay(song.lyrics, currentPos)
                }
            }

            // 底部控制
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 40.dp)) {
                // 时间显示
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 25.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(formatTime(if(isDragging) dragPosition.toLong() else currentPos), color = Color.White.copy(0.6f), fontSize = 12.sp)
                    Text(formatTime(totalDuration), color = Color.White.copy(0.6f), fontSize = 12.sp)
                }

                // 进度条修复：增加拖动逻辑
                Slider(
                    value = if (isDragging) dragPosition else currentPos.toFloat(),
                    onValueChange = {
                        isDragging = true
                        dragPosition = it
                    },
                    onValueChangeFinished = {
                        isDragging = false
                        player.seekTo(dragPosition.toLong())
                    },
                    valueRange = 0f..totalDuration.toFloat().coerceAtLeast(1f),
                    modifier = Modifier.padding(horizontal = 20.dp),
                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color.White)
                )

                // 控制按钮
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.FavoriteBorder, null, tint = Color.White)
                    IconButton(onClick = onPrevious) { Icon(Icons.Default.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(45.dp)) }

                    IconButton(
                        onClick = { player.togglePlay() },
                        modifier = Modifier.size(70.dp).background(Color.White.copy(0.1f), CircleShape).border(1.dp, Color.White.copy(0.3f), CircleShape)
                    ) {
                        Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint = Color.White, modifier = Modifier.size(40.dp))
                    }

                    IconButton(onClick = onNext) { Icon(Icons.Default.SkipNext, null, tint = Color.White, modifier = Modifier.size(45.dp)) }
                    IconButton(onClick = { showPlaylist = true }) {
                        Icon(Icons.AutoMirrored.Filled.List, null, tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                }
            }
        }

        // 播放列表
        if (showPlaylist) {
            ModalBottomSheet(
                onDismissRequest = { showPlaylist = false },
                containerColor = Color(0xFF1A1A1A)
            ) {
                PlaylistSheetContent(currentSongId = song.id)
            }
        }
    }
}

@Composable
fun DiscView(coverUrl: String, rotation: Float, needleRotation: Float) {
    Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxHeight()) {
        // 胶片
        Box(
            modifier = Modifier
                .padding(top = 100.dp)
                .size(320.dp)
                .rotate(rotation)
                .background(Color(0xFF111111), CircleShape)
                .border(10.dp, Color(0xFF222222), CircleShape)
        ) {
            AsyncImage(
                model = coverUrl,
                contentDescription = null,
                modifier = Modifier.size(210.dp).clip(CircleShape).align(Alignment.Center),
                contentScale = ContentScale.Crop
            )
        }
        // 唱针
        Canvas(modifier = Modifier.size(100.dp, 180.dp).offset(x = 50.dp).rotate(needleRotation)) {
            drawLine(Color.White, Offset(50f, 0f), Offset(50f, 220f), strokeWidth = 8f)
            drawCircle(Color.Gray, radius = 22f, center = Offset(50f, 0f))
            drawCircle(Color.White, radius = 12f, center = Offset(50f, 240f))
        }
    }
}

@Composable
fun LyricsDisplay(lyrics: String, currentPos: Long) {
    val lyricLines = remember(lyrics) { parseLyrics(lyrics) }
    val listState = rememberLazyListState()
    val activeIndex = lyricLines.indexOfLast { currentPos >= it.timeMs }

    LaunchedEffect(activeIndex) {
        if (activeIndex >= 0) {
            listState.animateScrollToItem(activeIndex, scrollOffset = -400)
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(vertical = 300.dp)
    ) {
        itemsIndexed(lyricLines) { index, line ->
            val isActive = index == activeIndex
            Text(
                text = line.content,
                color = if (isActive) Color.White else Color.White.copy(alpha = 0.4f),
                fontSize = if (isActive) 22.sp else 18.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.padding(vertical = 14.dp, horizontal = 40.dp),
                textAlign = TextAlign.Center,
                lineHeight = 30.sp
            )
        }
    }
}

@Composable
fun TopBar(song: Song, onBack: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.Default.KeyboardArrowDown, null, tint = Color.White, modifier = Modifier.size(32.dp)) }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
            Text(song.title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(song.artist, color = Color.White.copy(0.7f), fontSize = 14.sp)
        }
        Icon(Icons.Default.MoreVert, null, tint = Color.White)
    }
}

@Composable
fun PlaylistSheetContent(currentSongId: Int) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp).heightIn(max = 450.dp)) {
        Text("当前播放队列", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn {
            itemsIndexed(mockSongList) { _, song ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                    Text(
                        text = song.title,
                        color = if (song.id == currentSongId) Color(0xFF00E676) else Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    Text(text = song.artist, color = Color.Gray, fontSize = 12.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(40.dp))
    }
}

fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    return String.format(Locale.getDefault(), "%02d:%02d", totalSeconds / 60, totalSeconds % 60)
}