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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.KeyboardType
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
import androidx.activity.compose.BackHandler
import com.example.mymusicplayer.CategoryType
import com.example.mymusicplayer.MusicViewModel
import com.example.mymusicplayer.data.PlaylistInfo
import com.example.mymusicplayer.model.Song
import com.example.mymusicplayer.ui.theme.*
import kotlinx.coroutines.delay

// ============================================================
// 首页主入口
// ============================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MusicViewModel,
    onSongClick: (Song) -> Unit,
    onFavoriteClick: (Song) -> Unit = {},
    onShowFavorites: () -> Unit = {},
    onShowProfile: () -> Unit = {},
    onCategoryClick: (CategoryType) -> Unit = {},
    onPlaylistClick: (Int) -> Unit = {}
) {
    val focusManager = LocalFocusManager.current
    var searchText by remember { mutableStateOf("") }
    var isSearchMode by remember { mutableStateOf(false) }

    // 搜索模式下按返回键退出搜索，不退出应用
    BackHandler(enabled = isSearchMode) {
        isSearchMode = false
        searchText = ""
        viewModel.searchSongs("")
        focusManager.clearFocus()
    }

    Scaffold(
        topBar = {
            if (isSearchMode) {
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
                HomeTopBar(
                    onSearchClick = { isSearchMode = true },
                    onShowFavorites = onShowFavorites,
                    onShowProfile = onShowProfile
                )
            }
        }
    ) { paddingValues ->
        if (isSearchMode) {
            SearchResultScreen(
                songs = viewModel.searchResults,
                isSearching = viewModel.isSearching,
                onSongClick = onSongClick,
                onFavoriteClick = onFavoriteClick,
                favoriteIds = viewModel.favoriteIds,
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            HomeContent(
                viewModel = viewModel,
                onSongClick = onSongClick,
                onFavoriteClick = onFavoriteClick,
                onCategoryClick = onCategoryClick,
                onPlaylistClick = onPlaylistClick,
                modifier = Modifier.padding(paddingValues)
            )
        }
    }
}

// ============================================================
// 顶部栏
// ============================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    onSearchClick: () -> Unit,
    onShowFavorites: () -> Unit,
    onShowProfile: () -> Unit
) {
    TopAppBar(
        navigationIcon = {
            // 个人中心入口
            IconButton(onClick = onShowProfile) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(SakuraPink, LavenderPurple)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "个人中心",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        title = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clickable { onSearchClick() },
                shape = RoundedCornerShape(21.dp),
                color = DarkSurfaceVariant
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = TextTertiary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "搜索歌曲、歌手、歌词",
                        color = TextTertiary,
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
                    tint = SakuraPink
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = DarkBackground
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchTopBar(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    onBack: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }

    // 进入搜索模式时自动弹出键盘
    LaunchedEffect(Unit) {
        delay(300)
        focusRequester.requestFocus()
    }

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
            TextField(
                value = searchText,
                onValueChange = onSearchTextChange,
                placeholder = {
                    Text("搜索歌曲、歌手（支持中文）", color = TextTertiary, fontSize = 15.sp)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search,
                    keyboardType = KeyboardType.Text,  // 关键：指定文本输入类型，支持中文
                    autoCorrect = false
                ),
                keyboardActions = KeyboardActions(onSearch = { }),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = DarkSurfaceVariant,
                    unfocusedContainerColor = DarkSurfaceVariant.copy(alpha = 0.7f),
                    focusedIndicatorColor = SakuraPink,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = SakuraPink,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = DarkBackground
        )
    )
}

// ============================================================
// 首页内容
// ============================================================
@Composable
fun HomeContent(
    viewModel: MusicViewModel,
    onSongClick: (Song) -> Unit,
    onFavoriteClick: (Song) -> Unit,
    onCategoryClick: (CategoryType) -> Unit = {},
    onPlaylistClick: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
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
        LazyColumn(
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            item { BannerSection(onBannerClick = onCategoryClick) }
            item { CategorySection(onCategoryClick = onCategoryClick) }
            item {
                RecommendPlaylistSection(
                    playlists = viewModel.playlists,
                    onPlaylistClick = onPlaylistClick
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "♪ 推荐歌曲",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    if (viewModel.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = SakuraPink,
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
                        CircularProgressIndicator(color = SakuraPink)
                    }
                }
            } else {
                itemsIndexed(songs) { index: Int, song: Song ->
                    AnimeSongListItem(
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
}

// ============================================================
// Banner 轮播 — 可点击
// ============================================================
@Composable
fun BannerSection(onBannerClick: (CategoryType) -> Unit = {}) {
    val bannerItems = listOf(
        Triple("🌸 每日推荐", "为你精选的专属歌单", listOf(Color(0xFFFF6B9D), Color(0xFFFF8FC5))),
        Triple("🔥 排行榜", "全网热门实时更新", listOf(Color(0xFFB388FF), Color(0xFF7C4DFF))),
        Triple("📻 私人电台", "懂你所爱的AI推荐", listOf(Color(0xFFFF8A65), Color(0xFFFF6B9D))),
        Triple("🎵 新歌首发", "全球新歌抢先听", listOf(Color(0xFF26C6DA), Color(0xFFB388FF)))
    )
    val bannerTypes = listOf(
        CategoryType.DAILY_RECOMMEND,
        CategoryType.RANKING,
        CategoryType.RADIO,
        CategoryType.PLAYLIST
    )

    val pagerState = rememberPagerState(pageCount = { bannerItems.size })

    LaunchedEffect(pagerState) {
        while (true) {
            delay(4000)
            val nextPage = (pagerState.currentPage + 1) % bannerItems.size
            pagerState.animateScrollToPage(nextPage)
        }
    }

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) { page ->
            val (title, subtitle, colors) = bannerItems[page]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.horizontalGradient(colors))
                    .clickable { onBannerClick(bannerTypes[page]) }
                    .padding(20.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Column {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp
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
            repeat(bannerItems.size) { index ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (index == pagerState.currentPage) 8.dp else 5.dp)
                        .clip(CircleShape)
                        .background(
                            if (index == pagerState.currentPage) SakuraPink
                            else TextTertiary.copy(alpha = 0.4f)
                        )
                )
            }
        }
    }
}

// ============================================================
// 分类入口
// ============================================================
data class CategoryItem(
    val icon: ImageVector,
    val label: String,
    val color: Color,
    val type: CategoryType
)

@Composable
fun CategorySection(onCategoryClick: (CategoryType) -> Unit) {
    val categories = listOf(
        CategoryItem(Icons.Default.DateRange, "每日推荐", SakuraPink, CategoryType.DAILY_RECOMMEND),
        CategoryItem(Icons.Default.QueueMusic, "歌单", LavenderPurple, CategoryType.PLAYLIST),
        CategoryItem(Icons.Default.BarChart, "排行榜", Color(0xFFFF8A65), CategoryType.RANKING),
        CategoryItem(Icons.Default.Radio, "电台", Color(0xFF26C6DA), CategoryType.RADIO),
        CategoryItem(Icons.Default.Videocam, "直播", Color(0xFF66BB6A), CategoryType.LIVE)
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
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    category.color.copy(alpha = 0.25f),
                                    category.color.copy(alpha = 0.08f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        category.icon,
                        contentDescription = category.label,
                        tint = category.color,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = category.label,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = Divider
    )
}

// ============================================================
// 推荐歌单 — 可点击加载歌曲
// ============================================================
@Composable
fun RecommendPlaylistSection(
    playlists: List<PlaylistInfo>,
    onPlaylistClick: (Int) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🎧 推荐歌单",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.weight(1f))
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(playlists) { playlist ->
                AnimePlaylistCard(
                    name = playlist.name,
                    bgColor = Color(playlist.coverColor),
                    playCount = playlist.playCount,
                    onClick = { onPlaylistClick(playlist.id) }
                )
            }
        }
    }
}

@Composable
fun AnimePlaylistCard(
    name: String,
    bgColor: Color,
    playCount: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(130.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(130.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            bgColor.copy(alpha = 0.35f),
                            bgColor.copy(alpha = 0.15f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.QueueMusic,
                contentDescription = null,
                tint = bgColor,
                modifier = Modifier.size(36.dp)
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .background(
                        Color.Black.copy(alpha = 0.5f),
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
            fontSize = 12.sp,
            color = TextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 16.sp
        )
    }
}

// ============================================================
// 歌曲列表项 — 二次元风格
// ============================================================
@Composable
fun AnimeSongListItem(
    song: Song,
    index: Int,
    isFavorite: Boolean = false,
    onClick: () -> Unit,
    onFavoriteClick: (Song) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 序号
        Text(
            text = index.toString(),
            fontSize = 14.sp,
            color = TextTertiary,
            modifier = Modifier.width(28.dp),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium
        )

        // 封面
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            SakuraPink.copy(alpha = 0.2f),
                            LavenderPurple.copy(alpha = 0.2f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.MusicNote,
                contentDescription = null,
                tint = SakuraPinkLight,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // 歌名 + 歌手
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = song.artist,
                fontSize = 12.sp,
                color = TextTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // 收藏
        IconButton(onClick = { onFavoriteClick(song) }) {
            Icon(
                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "收藏",
                tint = if (isFavorite) SakuraPink else TextTertiary,
                modifier = Modifier.size(20.dp)
            )
        }

        Icon(
            Icons.Default.MoreVert,
            contentDescription = "更多",
            tint = TextTertiary,
            modifier = Modifier.size(20.dp)
        )
    }
}

// ============================================================
// 搜索结果页
// ============================================================
@Composable
fun SearchResultScreen(
    songs: List<Song>,
    isSearching: Boolean,
    onSongClick: (Song) -> Unit,
    onFavoriteClick: (Song) -> Unit,
    favoriteIds: Set<Int>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        when {
            isSearching -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = SakuraPink)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("搜索中...", color = TextTertiary)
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
                            tint = TextTertiary.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("未找到相关歌曲", color = TextTertiary, fontSize = 16.sp)
                        Text(
                            "换个关键词试试吧",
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
                    itemsIndexed(songs) { index, song ->
                        AnimeSongListItem(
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
