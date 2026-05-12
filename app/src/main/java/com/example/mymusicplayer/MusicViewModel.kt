package com.example.mymusicplayer

import android.content.Context
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.example.mymusicplayer.model.Song
import com.example.mymusicplayer.player.MyMusicPlayer

class MusicViewModel(context: Context) : ViewModel() {
    // 全局唯一的播放器实例
    val musicPlayer = MyMusicPlayer(context)

    // 当前正在播放的歌
    var currentSong by mutableStateOf<Song?>(null)

    // 是否显示详情页
    var showDetail by mutableStateOf(false)

    fun play(song: Song) {
        if (currentSong?.id == song.id) {
            // 如果点的是同一首歌，直接打开详情页，不重头播放
            showDetail = true
            return
        }
        currentSong = song
        musicPlayer.playSong(song.audioUrl)
        showDetail = true
    }
}