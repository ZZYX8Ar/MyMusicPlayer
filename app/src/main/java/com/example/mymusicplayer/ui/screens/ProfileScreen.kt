package com.example.mymusicplayer.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mymusicplayer.data.ProfileManager
import com.example.mymusicplayer.ui.theme.*

// ============================================================
// 账号平台
// ============================================================
enum class MusicPlatform(
    val displayName: String,
    val color: Long,
    val icon: String
) {
    NETEASE("网易云音乐", 0xFFD33A31, "🎵"),
    QQ("QQ音乐", 0xFF31C27C, "🎧"),
    KUGOU("酷狗音乐", 0xFF2CA2F9, "🐶"),
    KUWO("酷我音乐", 0xFFFF6B9D, "🎤")
}

// ============================================================
// 个人中心页面
// ============================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profileManager: ProfileManager,
    favoriteCount: Int,
    onBack: () -> Unit
) {
    var editingNickname by remember { mutableStateOf(false) }
    var editingSignature by remember { mutableStateOf(false) }
    var tempNickname by remember { mutableStateOf(profileManager.nickname) }
    var tempSignature by remember { mutableStateOf(profileManager.signature) }
    var selectedPlatform by remember { mutableStateOf(MusicPlatform.NETEASE) }
    var showPlatformDialog by remember { mutableStateOf(false) }
    var showSnackbar by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(showSnackbar) {
        showSnackbar?.let {
            snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short)
            showSnackbar = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DarkBackground, Color(0xFF120A1E), DarkBackground)
                )
            )
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 40.dp)
        ) {
            // ===== 顶部个人信息卡片 =====
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    SakuraPink.copy(alpha = 0.3f),
                                    LavenderPurple.copy(alpha = 0.2f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(top = 48.dp, bottom = 24.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // 头像
                        Box(
                            modifier = Modifier
                                .size(88.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(SakuraPink, LavenderPurple)
                                    )
                                )
                                .border(3.dp, SakuraPink.copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = "头像",
                                tint = Color.White,
                                modifier = Modifier.size(44.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // 昵称（可点击编辑）
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable {
                                    tempNickname = profileManager.nickname
                                    editingNickname = true
                                }
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = profileManager.nickname,
                                color = TextPrimary,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "编辑昵称",
                                tint = SakuraPink,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // 个性签名（可点击编辑）
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable {
                                    tempSignature = profileManager.signature
                                    editingSignature = true
                                }
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = profileManager.signature,
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "编辑签名",
                                tint = TextTertiary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }

            // ===== 已连接平台 =====
            item {
                ProfileSection(title = "已连接的音乐平台") {
                    PlatformItem(
                        platform = selectedPlatform,
                        isConnected = true,
                        onClick = { showPlatformDialog = true }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }

            // ===== 统计卡片 =====
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        icon = Icons.Default.Favorite,
                        label = "收藏",
                        value = "${favoriteCount}首",
                        color = SakuraPink,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        icon = Icons.Default.Headphones,
                        label = "播放",
                        value = "${profileManager.listenCount}次",
                        color = LavenderPurple,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        icon = Icons.Default.Schedule,
                        label = "时长",
                        value = profileManager.getFormattedDuration(),
                        color = Color(0xFF26C6DA),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }

            // ===== 功能列表 =====
            item {
                ProfileSection(title = "音乐服务") {
                    ProfileMenuItem(
                        icon = Icons.Default.History,
                        title = "最近播放",
                        subtitle = "${profileManager.listenCount}首歌曲",
                        onClick = { showSnackbar = "最近播放功能开发中 🎵" }
                    )
                    ProfileMenuItem(
                        icon = Icons.Default.Download,
                        title = "本地下载",
                        subtitle = "已下载 0 首",
                        onClick = { showSnackbar = "下载功能暂未开放 📥" }
                    )
                    ProfileMenuItem(
                        icon = Icons.Default.QueueMusic,
                        title = "我的歌单",
                        subtitle = "共 1 个歌单",
                        onClick = { showSnackbar = "歌单同步中... 📋" }
                    )
                }
            }

            item {
                ProfileSection(title = "设置") {
                    var darkMode by remember { mutableStateOf(true) }
                    ProfileToggleItem(
                        icon = Icons.Default.DarkMode,
                        title = "夜间模式",
                        checked = darkMode,
                        onToggle = { darkMode = it }
                    )
                    ProfileMenuItem(
                        icon = Icons.Default.HighQuality,
                        title = "音质设置",
                        subtitle = "高品质 (320kbps)",
                        onClick = { showSnackbar = "音质设置已保存 ✨" }
                    )
                    var notifyEnabled by remember { mutableStateOf(true) }
                    ProfileToggleItem(
                        icon = Icons.Default.Notifications,
                        title = "消息通知",
                        checked = notifyEnabled,
                        onToggle = { notifyEnabled = it }
                    )
                }
            }

            item {
                ProfileSection(title = "其他") {
                    ProfileMenuItem(
                        icon = Icons.Default.Star,
                        title = "给我们评分",
                        subtitle = "你的支持是我们的动力 ❤",
                        onClick = { showSnackbar = "感谢你的支持！⭐" }
                    )
                    ProfileMenuItem(
                        icon = Icons.Default.Info,
                        title = "关于",
                        subtitle = "MyMusicPlayer v1.0 · 二次元音乐播放器",
                        onClick = { showSnackbar = "Made with ❤ by MyMusicPlayer Team" }
                    )
                }
            }
        }

        // 返回按钮
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .padding(top = 40.dp, start = 8.dp)
                .align(Alignment.TopStart)
        ) {
            Icon(
                Icons.Default.ArrowBack,
                contentDescription = "返回",
                tint = TextPrimary,
                modifier = Modifier.size(28.dp)
            )
        }

        // Snackbar 提示
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = DarkCard,
                contentColor = TextPrimary,
                shape = RoundedCornerShape(12.dp)
            )
        }
    }

    // ===== 编辑昵称弹窗 =====
    if (editingNickname) {
        AlertDialog(
            onDismissRequest = { editingNickname = false },
            containerColor = DarkSurface,
            title = { Text("修改昵称", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = tempNickname,
                    onValueChange = { tempNickname = it },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SakuraPink,
                        unfocusedBorderColor = Divider,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = SakuraPink
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (tempNickname.isNotBlank()) {
                        profileManager.nickname = tempNickname.trim()
                    }
                    editingNickname = false
                }) { Text("确定", color = SakuraPink) }
            },
            dismissButton = {
                TextButton(onClick = { editingNickname = false }) {
                    Text("取消", color = TextSecondary)
                }
            }
        )
    }

    // ===== 编辑签名弹窗 =====
    if (editingSignature) {
        AlertDialog(
            onDismissRequest = { editingSignature = false },
            containerColor = DarkSurface,
            title = { Text("修改个性签名", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = tempSignature,
                    onValueChange = { tempSignature = it },
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SakuraPink,
                        unfocusedBorderColor = Divider,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = SakuraPink
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    profileManager.signature = tempSignature.trim()
                    editingSignature = false
                }) { Text("确定", color = SakuraPink) }
            },
            dismissButton = {
                TextButton(onClick = { editingSignature = false }) {
                    Text("取消", color = TextSecondary)
                }
            }
        )
    }

    // ===== 切换平台弹窗 =====
    if (showPlatformDialog) {
        AlertDialog(
            onDismissRequest = { showPlatformDialog = false },
            containerColor = DarkSurface,
            title = { Text("切换音乐平台", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    MusicPlatform.values().forEach { platform ->
                        val isSelected = platform == selectedPlatform
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) SakuraPink.copy(alpha = 0.15f)
                                    else Color.Transparent
                                )
                                .clickable {
                                    selectedPlatform = platform
                                    showPlatformDialog = false
                                    showSnackbar = "已切换到${platform.displayName}"
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = platform.icon,
                                fontSize = 24.sp,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = platform.displayName,
                                    color = if (isSelected) SakuraPink else TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                                Text(
                                    text = if (isSelected) "当前使用中" else "点击切换",
                                    color = TextTertiary,
                                    fontSize = 12.sp
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = SakuraPink,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPlatformDialog = false }) {
                    Text("关闭", color = TextSecondary)
                }
            }
        )
    }
}

// ============================================================
// 平台连接项
// ============================================================
@Composable
fun PlatformItem(
    platform: MusicPlatform,
    isConnected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = platform.icon,
            fontSize = 28.sp,
            modifier = Modifier.padding(end = 12.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = platform.displayName,
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = if (isConnected) "已连接 ✓" else "未连接",
                color = if (isConnected) SakuraPink else TextTertiary,
                fontSize = 12.sp
            )
        }
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (isConnected) SakuraPink.copy(alpha = 0.15f) else DarkSurfaceVariant
        ) {
            Text(
                text = if (isConnected) "切换" else "连接",
                color = if (isConnected) SakuraPink else TextSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

// ============================================================
// 统计卡片
// ============================================================
@Composable
fun StatCard(
    icon: ImageVector,
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(text = label, color = TextTertiary, fontSize = 11.sp)
        }
    }
}

// ============================================================
// 功能分组
// ============================================================
@Composable
fun ProfileSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Text(
            text = title,
            color = TextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
        )
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkCard)
        ) {
            Column(content = content)
        }
    }
}

// ============================================================
// 功能菜单项
// ============================================================
@Composable
fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(SakuraPink.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = SakuraPink, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = TextTertiary, fontSize = 12.sp)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextTertiary, modifier = Modifier.size(20.dp))
    }
}

// ============================================================
// 开关菜单项
// ============================================================
@Composable
fun ProfileToggleItem(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(SakuraPink.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = SakuraPink, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            color = TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = { onToggle(it) },
            colors = SwitchDefaults.colors(
                checkedThumbColor = SakuraPink,
                checkedTrackColor = SakuraPink.copy(alpha = 0.3f),
                uncheckedThumbColor = TextTertiary,
                uncheckedTrackColor = DarkSurfaceVariant
            )
        )
    }
}
