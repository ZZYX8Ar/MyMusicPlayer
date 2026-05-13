package com.example.mymusicplayer.model

data class Song(
    val id: Int,
    val title: String,
    val artist: String,
    val coverUrl: String = "",
    val audioUrl: String,
    val lyrics: String = "",
    val sourceId: String = "",   // 原始平台 ID（如网易云 songId），用于精确获取歌词/音频
    val albumName: String = "",
    val durationMs: Long = 0L
)

/** 音质等级 */
enum class AudioQuality(val label: String, val br: Int) {
    STANDARD("标准", 128000),
    HIGH("高品质", 320000),
    LOSSLESS("无损", 999000),
    HI_RES("Hi-Res", 1999000)
}

/** 下载状态 */
enum class DownloadStatus {
    NONE,        // 未下载
    DOWNLOADING, // 下载中
    COMPLETED,   // 已完成
    FAILED       // 失败
}

data class DownloadTask(
    val song: Song,
    val quality: AudioQuality,
    val status: DownloadStatus = DownloadStatus.NONE,
    val progress: Float = 0f,
    val localPath: String = "",
    val errorMessage: String = ""
)

// ============================================================
// 主歌单 — 轻快流行风（SoundHelix 1-8）
// ============================================================
val mainPlaylist = listOf(
    Song(
        id = 1,
        title = "星空下的约定",
        artist = "夏日微风",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
        lyrics = "[00:00.00]星空下的约定\n[00:05.00]演唱：夏日微风\n[00:12.00]夜空中最亮的星\n[00:16.00]能否听清\n[00:20.00]那仰望的人\n[00:24.00]心底的孤独和叹息\n[00:30.00]夜空中最亮的星\n[00:34.00]能否记起\n[00:38.00]曾与我同行\n[00:42.00]消失在风里的身影\n[00:48.00]我祈祷拥有一颗透明的心灵\n[00:52.00]和会流泪的眼睛\n[00:56.00]给我再去相信的勇气\n[01:00.00]越过谎言去拥抱你"
    ),
    Song(
        id = 2,
        title = "樱花树下的邂逅",
        artist = "春日和风",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
        lyrics = "[00:00.00]樱花树下的邂逅\n[00:05.00]演唱：春日和风\n[00:12.00]三月的风吹过\n[00:16.00]樱花纷飞\n[00:20.00)转角遇见你\n[00:24.00)微笑如阳光\n[00:30.00)那一刻心跳加速\n[00:34.00)时间仿佛静止\n[00:38.00)想对你说的话\n[00:42.00)藏在风里\n[00:48.00)如果能重来\n[00:52.00)还会选择遇见你\n[00:56.00)在人海里\n[01:00.00)你是我的唯一"
    ),
    Song(
        id = 3,
        title = "夏日气泡水",
        artist = "柠檬汽水",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
        lyrics = "[00:00.00]夏日气泡水\n[00:05.00]演唱：柠檬汽水\n[00:12.00]阳光洒在窗台\n[00:16.00]冰块叮当响\n[00:20.00]气泡升起来\n[00:24.00]像我们的心情\n[00:30.00]甜甜酸酸的味道\n[00:34.00]就像初恋\n[00:38.00]一口喝下去\n[00:42.00]满满幸福感\n[00:48.00]夏天要来了\n[00:52.00]和我一起\n[00:56.00]喝下这杯\n[01:00.00]属于我们的气泡水"
    ),
    Song(
        id = 4,
        title = "月光奏鸣曲",
        artist = "夜色钢琴",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
        lyrics = "[00:00.00]月光奏鸣曲\n[00:05.00]演奏：夜色钢琴\n[00:12.00]月光洒落窗前\n[00:20.00]琴声轻轻流淌\n[00:28.00]思念漫过心房\n[00:36.00]回忆如此漫长\n[00:44.00]那些旧时光\n[00:52.00]温柔又闪亮\n[01:00.00]在梦里回响"
    ),
    Song(
        id = 5,
        title = "银河列车",
        artist = "星际旅人",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3",
        lyrics = "[00:00.00]银河列车\n[00:05.00]演唱：星际旅人\n[00:12.00]登上银河列车\n[00:16.00]穿越星海\n[00:20.00]每一颗星星\n[00:24.00]都是一个故事\n[00:30.00]宇宙的尽头\n[00:34.00]是什么颜色\n[00:38.00]也许是你\n[00:42.00]微笑的眼睛\n[00:48.00]不管多远\n[00:52.00]我都会找到你\n[00:56.00]在银河的彼端\n[01:00.00]等你"
    ),
    Song(
        id = 6,
        title = "彩虹糖的告白",
        artist = "糖果工厂",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-6.mp3",
        lyrics = "[00:00.00]彩虹糖的告白\n[00:05.00]演唱：糖果工厂\n[00:12.00]红色是心跳\n[00:16.00]橙色是害羞\n[00:20.00]黄色是期待\n[00:24.00]绿色是勇气\n[00:30.00]蓝色是温柔\n[00:34.00]紫色是浪漫\n[00:38.00]把所有颜色\n[00:42.00]混在一起\n[00:48.00]就是我喜欢你\n[00:52.00]这颗彩虹糖\n[00:56.00]是我小小的心意\n[01:00.00]请你收下"
    ),
    Song(
        id = 7,
        title = "午后红茶",
        artist = "慵懒猫",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3",
        lyrics = "[00:00.00]午后红茶\n[00:05.00]演唱：慵懒猫\n[00:12.00]阳光斜斜照进来\n[00:16.00]茶香飘满屋\n[00:20.00]猫咪蜷在腿上\n[00:24.00]世界好安静\n[00:30.00]不需要说什么\n[00:34.00]就这样就好\n[00:38.00]时间慢下来\n[00:42.00]幸福很简单\n[00:48.00]一杯茶一本书\n[00:52.00]一个你\n[00:56.00]就是完美下午"
    ),
    Song(
        id = 8,
        title = "流星许愿",
        artist = "夜空守望者",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
        lyrics = "[00:00.00]流星许愿\n[00:05.00]演唱：夜空守望者\n[00:12.00]抬头看天空\n[00:16.00]流星划过去\n[00:20.00]赶紧闭上眼睛\n[00:24.00]许下一个心愿\n[00:30.00]希望你在我身边\n[00:34.00]不止今天\n[00:38.00]还有明天\n[00:42.00]和每一个明天\n[00:48.00]如果流星听得见\n[00:52.00]请记得\n[00:56.00]帮我实现"
    )
)

// ============================================================
// 额外歌单 — 治愈纯音风（SoundHelix 9-16 + FMA）
// ============================================================
val extraPlaylist = listOf(
    Song(
        id = 10,
        title = "森林漫步",
        artist = "绿野仙踪",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-9.mp3",
        lyrics = "[00:00.00]森林漫步 - 绿野仙踪\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 11,
        title = "海边日记",
        artist = "蓝色潮汐",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-10.mp3",
        lyrics = "[00:00.00]海边日记 - 蓝色潮汐\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 12,
        title = "午后阳光",
        artist = "温暖音符",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-11.mp3",
        lyrics = "[00:00.00]午后阳光 - 温暖音符\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 13,
        title = "梦中花园",
        artist = "花语精灵",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-12.mp3",
        lyrics = "[00:00.00]梦中花园 - 花语精灵\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 14,
        title = "城市夜雨",
        artist = "霓虹灯下",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-13.mp3",
        lyrics = "[00:00.00]城市夜雨 - 霓虹灯下\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 15,
        title = "云端飞行",
        artist = "天空之城",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-14.mp3",
        lyrics = "[00:00.00]云端飞行 - 天空之城\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 16,
        title = "萤火虫之舞",
        artist = "夏夜精灵",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-15.mp3",
        lyrics = "[00:00.00]萤火虫之舞 - 夏夜精灵\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 17,
        title = "北极光",
        artist = "冰雪女王",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-16.mp3",
        lyrics = "[00:00.00]北极光 - 冰雪女王\n[00:30.00]纯音乐 请欣赏"
    ),
    // FreeMusicArchive 的 3 首
    Song(
        id = 20,
        title = "哨兵",
        artist = "凯·恩格尔",
        audioUrl = "https://files.freemusicarchive.org/storage-freemusicarchive-org/music/ccCommunity/Kai_Engel/Satin/Kai_Engel_-_04_-_Sentinel.mp3",
        lyrics = "[00:00.00]哨兵 - 凯·恩格尔\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 21,
        title = "夜枭",
        artist = "破晓自由",
        audioUrl = "https://files.freemusicarchive.org/storage-freemusicarchive-org/music/WFMU/Broke_For_Free/Directionless_EP/Broke_For_Free_-_01_-_Night_Owl.mp3",
        lyrics = "[00:00.00]夜枭 - 破晓自由\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 22,
        title = "热忱",
        artist = "旅途乐队",
        audioUrl = "https://files.freemusicarchive.org/storage-freemusicarchive-org/music/no_curator/Tours/Enthusiast/Tours_-_01_-_Enthusiast.mp3",
        lyrics = "[00:00.00]热忱 - 旅途乐队\n[00:30.00]纯音乐 请欣赏"
    )
)

// 默认歌单（主歌单）
val mockSongList = mainPlaylist

// 额外歌单
val extraSongPool = extraPlaylist

// 所有歌曲
val allSongs = mainPlaylist + extraPlaylist
