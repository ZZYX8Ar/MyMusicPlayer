package com.example.mymusicplayer.model

data class Song(
    val id: Int,
    val title: String,
    val artist: String,
    val coverUrl: String,
    val audioUrl: String,
    val lyrics: String
)

// 使用 SoundHelix 和 FreeMusicArchive 的免费可播放音频
// 所有链接均已验证可直接播放
val mockSongList = listOf(
    Song(
        id = 0,
        title = "Sentinel",
        artist = "Kai Engel",
        coverUrl = "",
        audioUrl = "https://files.freemusicarchive.org/storage-freemusicarchive-org/music/ccCommunity/Kai_Engel/Satin/Kai_Engel_-_04_-_Sentinel.mp3",
        lyrics = "[00:00.00]Sentinel - Kai Engel\n[00:05.00]CC BY-NC-SA 4.0\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 1,
        title = "Night Owl",
        artist = "Broke For Free",
        coverUrl = "",
        audioUrl = "https://files.freemusicarchive.org/storage-freemusicarchive-org/music/WFMU/Broke_For_Free/Directionless_EP/Broke_For_Free_-_01_-_Night_Owl.mp3",
        lyrics = "[00:00.00]Night Owl - Broke For Free\n[00:05.00]CC BY 3.0\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 2,
        title = "Enthusiast",
        artist = "Tours",
        coverUrl = "",
        audioUrl = "https://files.freemusicarchive.org/storage-freemusicarchive-org/music/no_curator/Tours/Enthusiast/Tours_-_01_-_Enthusiast.mp3",
        lyrics = "[00:00.00]Enthusiast - Tours\n[00:05.00]CC BY 3.0\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 3,
        title = "SoundHelix Song 1",
        artist = "SoundHelix",
        coverUrl = "",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
        lyrics = "[00:00.00]SoundHelix Song 1\n[00:05.00]Demo Track\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 4,
        title = "SoundHelix Song 2",
        artist = "SoundHelix",
        coverUrl = "",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
        lyrics = "[00:00.00]SoundHelix Song 2\n[00:05.00]Demo Track\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 5,
        title = "SoundHelix Song 3",
        artist = "SoundHelix",
        coverUrl = "",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
        lyrics = "[00:00.00]SoundHelix Song 3\n[00:05.00]Demo Track\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 6,
        title = "SoundHelix Song 4",
        artist = "SoundHelix",
        coverUrl = "",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
        lyrics = "[00:00.00]SoundHelix Song 4\n[00:05.00]Demo Track\n[00:30.00]纯音乐 请欣赏"
    )
)

// 用于分类加载的额外歌曲池
val extraSongPool = listOf(
    Song(
        id = 10,
        title = "SoundHelix Song 5",
        artist = "SoundHelix",
        coverUrl = "",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3",
        lyrics = "[00:00.00]SoundHelix Song 5\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 11,
        title = "SoundHelix Song 6",
        artist = "SoundHelix",
        coverUrl = "",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-6.mp3",
        lyrics = "[00:00.00]SoundHelix Song 6\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 12,
        title = "SoundHelix Song 7",
        artist = "SoundHelix",
        coverUrl = "",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3",
        lyrics = "[00:00.00]SoundHelix Song 7\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 13,
        title = "SoundHelix Song 8",
        artist = "SoundHelix",
        coverUrl = "",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
        lyrics = "[00:00.00]SoundHelix Song 8\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 14,
        title = "SoundHelix Song 9",
        artist = "SoundHelix",
        coverUrl = "",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-9.mp3",
        lyrics = "[00:00.00]SoundHelix Song 9\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 15,
        title = "SoundHelix Song 10",
        artist = "SoundHelix",
        coverUrl = "",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-10.mp3",
        lyrics = "[00:00.00]SoundHelix Song 10\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 16,
        title = "SoundHelix Song 11",
        artist = "SoundHelix",
        coverUrl = "",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-11.mp3",
        lyrics = "[00:00.00]SoundHelix Song 11\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 17,
        title = "SoundHelix Song 12",
        artist = "SoundHelix",
        coverUrl = "",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-12.mp3",
        lyrics = "[00:00.00]SoundHelix Song 12\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 18,
        title = "SoundHelix Song 13",
        artist = "SoundHelix",
        coverUrl = "",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-13.mp3",
        lyrics = "[00:00.00]SoundHelix Song 13\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 19,
        title = "SoundHelix Song 14",
        artist = "SoundHelix",
        coverUrl = "",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-14.mp3",
        lyrics = "[00:00.00]SoundHelix Song 14\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 20,
        title = "SoundHelix Song 15",
        artist = "SoundHelix",
        coverUrl = "",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-15.mp3",
        lyrics = "[00:00.00]SoundHelix Song 15\n[00:30.00]纯音乐 请欣赏"
    ),
    Song(
        id = 21,
        title = "SoundHelix Song 16",
        artist = "SoundHelix",
        coverUrl = "",
        audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-16.mp3",
        lyrics = "[00:00.00]SoundHelix Song 16\n[00:30.00]纯音乐 请欣赏"
    )
)
