package com.example.mymusicplayer.data

import android.content.Context
import android.content.SharedPreferences
import com.example.mymusicplayer.model.Song

class FavoriteManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("favorites", Context.MODE_PRIVATE)

    fun isFavorite(songId: Int): Boolean {
        return prefs.getBoolean(songId.toString(), false)
    }

    fun toggleFavorite(song: Song): Boolean {
        val key = song.id.toString()
        val newState = !isFavorite(song.id)
        prefs.edit().putBoolean(key, newState).apply()
        // 同时保存歌曲信息
        if (newState) {
            prefs.edit()
                .putString("${key}_title", song.title)
                .putString("${key}_artist", song.artist)
                .putString("${key}_coverUrl", song.coverUrl)
                .putString("${key}_audioUrl", song.audioUrl)
                .putString("${key}_lyrics", song.lyrics)
                .apply()
        }
        return newState
    }

    fun getFavoriteIds(): Set<Int> {
        return prefs.all.keys
            .filterNot { it.contains("_") }
            .mapNotNull { it.toIntOrNull() }
            .filter { isFavorite(it) }
            .toSet()
    }

    fun getFavoriteSongs(): List<Song> {
        return getFavoriteIds().mapNotNull { id ->
            val key = id.toString()
            val title = prefs.getString("${key}_title", null) ?: return@mapNotNull null
            val artist = prefs.getString("${key}_artist", null) ?: return@mapNotNull null
            val coverUrl = prefs.getString("${key}_coverUrl", null) ?: ""
            val audioUrl = prefs.getString("${key}_audioUrl", null) ?: ""
            val lyrics = prefs.getString("${key}_lyrics", null) ?: ""
            Song(id, title, artist, coverUrl, audioUrl, lyrics)
        }
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}