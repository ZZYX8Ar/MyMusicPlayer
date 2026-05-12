package com.example.mymusicplayer.player

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

class MyMusicPlayer(context: Context) {
    val exoPlayer = ExoPlayer.Builder(context).build()

    // 新增：让 UI 能观察到的播放状态
    var isPlayingState by mutableStateOf(false)

    init {
        exoPlayer.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                isPlayingState = isPlaying // 状态变化时自动通知 UI
            }
        })
    }

    fun playSong(url: String) {
        exoPlayer.stop()
        exoPlayer.clearMediaItems()
        val mediaItem = androidx.media3.common.MediaItem.fromUri(url)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
        exoPlayer.play()
    }

    fun togglePlay() {
        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
    }

    fun getCurrentPosition(): Long = exoPlayer.currentPosition
    fun getDuration(): Long = if (exoPlayer.duration > 0) exoPlayer.duration else 1L
    fun seekTo(pos: Long) = exoPlayer.seekTo(pos)
    fun release() = exoPlayer.release()
}