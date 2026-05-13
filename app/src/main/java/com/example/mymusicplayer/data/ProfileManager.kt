package com.example.mymusicplayer.data

import android.content.Context
import android.content.SharedPreferences

/**
 * 用户资料管理 — 本地存储
 */
class ProfileManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("profile_prefs", Context.MODE_PRIVATE)

    var nickname: String
        get() = prefs.getString("nickname", "音乐旅人") ?: "音乐旅人"
        set(value) = prefs.edit().putString("nickname", value).apply()

    var signature: String
        get() = prefs.getString("signature", "用音乐记录生活 ♪") ?: "用音乐记录生活 ♪"
        set(value) = prefs.edit().putString("signature", value).apply()

    var avatarIndex: Int
        get() = prefs.getInt("avatar_index", 0)
        set(value) = prefs.edit().putInt("avatar_index", value).apply()

    var listenCount: Int
        get() = prefs.getInt("listen_count", 0)
        set(value) = prefs.edit().putInt("listen_count", value).apply()

    var listenDurationMs: Long
        get() = prefs.getLong("listen_duration_ms", 0L)
        set(value) = prefs.edit().putLong("listen_duration_ms", value).apply()

    /** 记录一次播放 */
    fun recordPlay(durationMs: Long = 0) {
        listenCount = listenCount + 1
        listenDurationMs = listenDurationMs + durationMs
    }

    /** 格式化听歌时长 */
    fun getFormattedDuration(): String {
        val totalSeconds = listenDurationMs / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        return when {
            hours > 0 -> "${hours}小时${minutes}分钟"
            minutes > 0 -> "${minutes}分钟"
            else -> "不到1分钟"
        }
    }

    companion object {
        @Volatile
        private var instance: ProfileManager? = null

        fun getInstance(context: Context): ProfileManager {
            return instance ?: synchronized(this) {
                instance ?: ProfileManager(context.applicationContext).also { instance = it }
            }
        }
    }
}
