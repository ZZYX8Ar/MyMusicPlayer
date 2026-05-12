package com.example.mymusicplayer.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mymusicplayer.CategoryType
import com.example.mymusicplayer.MusicViewModel
import com.example.mymusicplayer.model.Song
import com.example.mymusicplayer.ui.theme.NetEaseRed
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MusicViewModel,
    onSongClick: (Song) -> Unit,
    onFavoriteClick: (Song) -> Unit = {},
    onShowFavorites: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current
    var searchText by remember { mutableStateOf("") }
    var isSearchMode by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            if (isSearchMode) {
                // 搜索模式顶部栏
                SearchTopBar(
                    searchText = searchText,
                    onSearchTextChange = {
                        searchText = it
                        viewModel.searchSongs(it)
                    },
                    onBack = {
                        isSearchMode = false
                        searchText = ""
                        viewModel.searchSongs("")
                        focusManager.clearFocus()
                    }
                )
            } else {
                // 正常模式顶部栏
                HomeTopBar(
                    onSearchClick = { isSearchMode = true },
                    onShowFavorites = onShowFavorites
                )
            }
        }
    ) { paddingValues ->
        if (isSearchMode) {
            // 搜索结果页面
            SearchResultScreen(
                viewModel = viewModel,
                songs = viewModel.searchResults,
                isSearching = viewModel.isSearching,
                onSongClick = onSongClick,
                onFavoriteClick = onFavoriteClick,
                favoriteIds = viewModel.favoriteIds,
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            // 首页内容
            HomeContent(
                viewModel = viewModel,
                onSongClick = onSongClick,
                onFavoriteClick = onFavoriteClick,
                modifier = Modifier.padding(paddingValues)
            )
        }
    }
}

// --- 首页顶部栏 ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    onSearchClick: () -> Unit,
    onShowFavorites: () -> Unit
) {
    TopAppBar(
        title = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clickable { onSearchClick() },
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "搜索音乐、歌手、歌词",
                        color = MaterialTheme.colorScheme.outline,
                        fontSize = 14.sp
                    )
                }
            }
        },
        actions = {
            IconButton(onClick = onShowFavorites) {
                Icon(
                    Icons.Default.Favorite,
                    contentDescription = "收藏列表",
                    tint = NetEaseRed
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

// --- 搜索顶部栏 ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchTopBar(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    onBack: () -> Unit
) {
    TopAppBar(
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "返回"
                )
            }
        },
        title = {
            TextField(
                value = searchText,
                onValueChange = onSearchTextChange,
                placeholder = { Text("搜索歌曲、歌手") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { }),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    focusedIndicatorColor = NetEaseRed,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = NetEaseRed
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
    )
}

// --- 首页内容 ---
@Composable
fun HomeContent(
    viewModel: MusicViewModel,
    onSongClick: (Song) -> Unit,
    onFavoriteClick: (Song) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item { BannerSection() }
        item {
            CategorySection(
                onCategoryClick = { categoryType ->
                    viewModel.loadCategorySongs(categoryType)
                }
            )
        }
        item { RecommendPlaylistSection() }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "推荐歌曲",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                if (viewModel.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = NetEaseRed,
                        strokeWidth = 2.dp
                    )
                }
            }
        }

        val songs = viewModel.songList
        if (songs.isEmpty() && viewModel.isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = NetEaseRed)
                }
            }
        } else {
            itemsIndexed(songs) { index, song ->
                SongListItem(
                    song = song,
                    index = index + 1,
                    isFavorite = viewModel.favoriteIds.contains(song.id),
                    onClick = { onSongClick(song) },
                    onFavoriteClick = { onFavoriteClick(song) }
                )
            }
        }
    }
}

// --- 搜索结果页 ---
@Composable
fun SearchResultScreen(
    viewModel: MusicViewModel,
    songs: List<Song>,
    isSearching: Boolean,
    onSongClick: (Song) -> Unit,
    onFavoriteClick: (Song) -> Unit,
    favoriteIds: Set<Int>,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        when {
            isSearching -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = NetEaseRed)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("搜索中...", color = MaterialTheme.colorScheme.outline)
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
                            Icons.Default.SearchOff,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "未找到相关歌曲",
                            color = MaterialTheme.colorScheme.outline,
                            fontSize = 16.sp
                        )
                        Text(
                            "换个关键词试试吧",
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                            fontSize = 13.sp
                        )
                    }
                }
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    itemsIndexed(songs) { index, song ->
                        SongListItem(
                            song = song,
                            index = index + 1,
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

// --- Banner 轮播 ---
@Composable
fun BannerSection() {
    val bannerColors = listOf(
        listOf(Color(0xFFD33A31), Color(0xFFB83028)),
        listOf(Color(0xFF5B8FF9), Color(0xFF3A6DD8)),
        listOf(Color(0xFFFF8A65), Color(0xFFE65100)),
        listOf(Color(0xFF7C4DFF), Color(0xFF4A148C))
    )

    val pagerState = rememberPagerState(pageCount = { bannerColors.size })

    LaunchedEffect(pagerState) {
        while (true) {
            delay(4000)
            val nextPage = (pagerState.currentPage + 1) % bannerColors.size
            pagerState.animateScrollToPage(nextPage)
        }
    }

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) { page ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.horizontalGradient(bannerColors[page])),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when (page) {
                            0 -> "每日推荐 · 为你精选"
                            1 -> "新歌首发 · 抢先听"
                            2 -> "热门榜单 · 实时更新"
                            else -> "私人电台 · 懂你所爱"
                        },
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(bannerColors.size) { index ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (index == pagerState.currentPage) 8.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (index == pagerState.currentPage) NetEaseRed
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        )
                )
            }
        }
    }
}

// --- 分类入口（可点击） ---
data class CategoryItem(val icon: ImageVector, val label: String, val color: Color, val type: CategoryType)

@Composable
fun CategorySection(onCategoryClick: (CategoryType) -> Unit) {
    val categories = listOf(
        CategoryItem(Icons.Default.DateRange, "每日推荐", Color(0xFFE84A42), CategoryType.DAILY_RECOMMEND),
        CategoryItem(Icons.Default.QueueMusic, "歌单", Color(0xFF5B8FF9), CategoryType.PLAYLIST),
        CategoryItem(Icons.Default.BarChart, "排行榜", Color(0xFFFF8A65), CategoryType.RANKING),
        CategoryItem(Icons.Default.Radio, "电台", Color(0xFF7C4DFF), CategoryType.RADIO),
        CategoryItem(Icons.Default.Videocam, "直播", Color(0xFF26C6DA), CategoryType.LIVE)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        categories.forEach { category ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onCategoryClick(category.type) }
                    .padding(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(category.color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        category.icon,
                        contentDescription = category.label,
                        tint = category.color,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = category.label,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
    )
}

// --- 推荐歌单 ---
@Composable
fun RecommendPlaylistSection() {
    val playlists = listOf(
        Triple("华语流行精选", Color(0xFFD33A31), "328万"),
        Triple("深夜emo电台", Color(0xFF5B8FF9), "186万"),
        Triple("纯音乐学习", Color(0xFF7C4DFF), "95万"),
        Triple("运动健身", Color(0xFFFF8A65), "210万"),
        Triple("经典老歌", Color(0xFF26C6DA), "450万"),
        Triple("欧美热单", Color(0xFFE84A42), "178万")
    )

    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "推荐歌单",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(playlists) { (name, color, playCount) ->
                PlaylistCard(name, color, playCount)
            }
        }
    }
}

@Composable
fun PlaylistCard(name: String, bgColor: Color, playCount: String) {
    Column(
        modifier = Modifier
            .width(120.dp)
            .clickable { }
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(bgColor.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.QueueMusic,
                contentDescription = null,
                tint = bgColor,
                modifier = Modifier.size(40.dp)
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .background(
                        Color.Black.copy(alpha = 0.4f),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(10.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = playCount,
                    color = Color.White,
                    fontSize = 10.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = name,
            fontSize = 13.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 18.sp
        )
    }
}

// --- 歌曲列表项 ---
@Composable
fun SongListItem(
    song: Song,
    index: Int,
    isFavorite: Boolean = false,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = index.toString(),
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier.width(32.dp),
            textAlign = TextAlign.Center
        )

        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(NetEaseRed.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.MusicNote,
                contentDescription = null,
                tint = NetEaseRed,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = song.artist,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.outline,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        IconButton(onClick = onFavoriteClick) {
            Icon(
                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "收藏",
                tint = if (isFavorite) NetEaseRed else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(22.dp)
            )
        }

        Icon(
            Icons.Default.MoreVert,
            contentDescription = "更多",
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(22.dp)
        )
    }
}