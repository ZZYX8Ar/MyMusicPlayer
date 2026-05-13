package com.example.mymusicplayer.player

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

class MyMusicPlayer(context: Context) {
    val exoPlayer = ExoPlayer.Builder(context).build()

    var isPlayingState by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    /** 播放完成回调 — 用于自动下一首 */
    var onSongEnded: (() -> Unit)? = null

    init {
        exoPlayer.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                isPlayingState = isPlaying
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_READY -> {
                        errorMessage = null
                    }
                    Player.STATE_ENDED -> {
                        isPlayingState = false
                        // 歌曲播放完毕，自动触发下一首
                        onSongEnded?.invoke()
                    }
                    Player.STATE_BUFFERING -> {
                        // 缓冲中，不处理
                    }
                    Player.STATE_IDLE -> {
                        // 空闲状态
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                errorMessage = "播放失败: ${error.message}"
                isPlayingState = false
            }
        })
    }

    /**
     * 播放指定 URL 的音频
     */
    fun playSong(url: String) {
        if (url.isBlank()) {
            errorMessage = "音频地址为空"
            return
        }
        errorMessage = null
        try {
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
            val mediaItem = MediaItem.fromUri(url)
            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare()
            exoPlayer.play()
        } catch (e: Exception) {
            errorMessage = "播放失败: ${e.message}"
        }
    }

    /**
     * 播放/暂停切换
     */
    fun togglePlay() {
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
        } else {
            if (exoPlayer.playbackState == Player.STATE_IDLE) {
                exoPlayer.prepare()
            }
            exoPlayer.play()
        }
    }

    fun getCurrentPosition(): Long = exoPlayer.currentPosition.coerceAtLeast(0L)

    fun getDuration(): Long = exoPlayer.duration.coerceAtLeast(0L)

    fun seekTo(pos: Long) {
        exoPlayer.seekTo(pos)
    }

    fun release() {
        exoPlayer.release()
    }
}
