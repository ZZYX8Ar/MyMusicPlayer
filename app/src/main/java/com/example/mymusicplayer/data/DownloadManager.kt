package com.example.mymusicplayer.data

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Environment
import androidx.compose.runtime.mutableStateMapOf
import com.example.mymusicplayer.model.AudioQuality
import com.example.mymusicplayer.model.DownloadStatus
import com.example.mymusicplayer.model.DownloadTask
import com.example.mymusicplayer.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 歌曲下载管理器
 * 支持多音质下载、进度追踪、本地缓存
 */
class DownloadManager(private val context: Context) {

    private val downloadManager =
        context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    /** 下载任务状态（songId -> DownloadTask） */
    val downloadStates = mutableStateMapOf<Int, DownloadTask>()

    /** 已下载歌曲的本地路径（songId -> filePath） */
    private val downloadedSongs = mutableMapOf<Int, String>()

    /** 下载 ID 映射（android downloadId -> songId） */
    private val downloadIdMap = mutableMapOf<Long, Int>()

    /** 下载完成广播接收器 */
    private val downloadCompleteReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context, intent: Intent) {
            val downloadId = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1)
            val songId = downloadIdMap.remove(downloadId) ?: return

            val query = DownloadManager.Query().setFilterById(downloadId)
            val cursor = downloadManager.query(query)
            if (cursor.moveToFirst()) {
                val statusIndex = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                val localUriIndex = cursor.getColumnIndex(DownloadManager.COLUMN_LOCAL_URI)

                val status = cursor.getInt(statusIndex)
                if (status == DownloadManager.STATUS_SUCCESSFUL) {
                    val localUri = cursor.getString(localUriIndex)
                    val filePath = Uri.parse(localUri).path ?: ""
                    downloadedSongs[songId] = filePath

                    val task = downloadStates[songId]
                    if (task != null) {
                        downloadStates[songId] = task.copy(
                            status = DownloadStatus.COMPLETED,
                            progress = 1f,
                            localPath = filePath
                        )
                    }
                } else {
                    val task = downloadStates[songId]
                    if (task != null) {
                        downloadStates[songId] = task.copy(
                            status = DownloadStatus.FAILED,
                            errorMessage = "下载失败"
                        )
                    }
                }
            }
            cursor.close()
        }
    }

    /** 默认下载目录 */
    val downloadDir: File by lazy {
        File(context.getExternalFilesDir(Environment.DIRECTORY_MUSIC), "MyMusic").also {
            if (!it.exists()) it.mkdirs()
        }
    }

    init {
        // 注册下载完成广播
        context.registerReceiver(
            downloadCompleteReceiver,
            IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
            Context.RECEIVER_NOT_EXPORTED
        )
        // 扫描已有下载
        scanExistingDownloads()
    }

    /**
     * 检查歌曲是否已下载
     */
    fun isDownloaded(songId: Int): Boolean {
        return downloadedSongs.containsKey(songId) &&
                File(downloadedSongs[songId] ?: "").exists()
    }

    /**
     * 获取已下载歌曲的本地路径
     */
    fun getLocalPath(songId: Int): String? {
        val path = downloadedSongs[songId] ?: return null
        return if (File(path).exists()) path else null
    }

    /**
     * 获取下载状态
     */
    fun getDownloadStatus(songId: Int): DownloadStatus {
        return downloadStates[songId]?.status ?: DownloadStatus.NONE
    }

    /**
     * 开始下载歌曲
     * @param song 歌曲
     * @param quality 音质
     * @param audioUrl 音频 URL（完整流）
     */
    fun downloadSong(song: Song, quality: AudioQuality, audioUrl: String) {
        val songId = song.id

        // 已在下载中
        if (downloadStates[songId]?.status == DownloadStatus.DOWNLOADING) return

        // 已下载
        if (isDownloaded(songId)) {
            downloadStates[songId] = DownloadTask(
                song = song,
                quality = quality,
                status = DownloadStatus.COMPLETED,
                progress = 1f,
                localPath = downloadedSongs[songId] ?: ""
            )
            return
        }

        // 更新状态为下载中
        downloadStates[songId] = DownloadTask(
            song = song,
            quality = quality,
            status = DownloadStatus.DOWNLOADING,
            progress = 0f
        )

        // 构建文件名
        val safeTitle = song.title.replace(Regex("[/\\\\:*?\"<>|]"), "_")
        val safeArtist = song.artist.replace(Regex("[/\\\\:*?\"<>|]"), "_")
        val fileName = "${safeArtist} - ${safeTitle}_${quality.label}.mp3"
        val outputFile = File(downloadDir, fileName)

        val request = DownloadManager.Request(Uri.parse(audioUrl))
            .setTitle("下载: ${song.title}")
            .setDescription("${song.artist} - ${quality.label}")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
            .setDestinationUri(Uri.fromFile(outputFile))
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)

        val downloadId = downloadManager.enqueue(request)
        downloadIdMap[downloadId] = songId
    }

    /**
     * 删除已下载的歌曲
     */
    fun deleteDownload(songId: Int) {
        val path = downloadedSongs.remove(songId) ?: return
        val file = File(path)
        if (file.exists()) file.delete()
        downloadStates.remove(songId)
    }

    /**
     * 获取所有已下载歌曲
     */
    fun getAllDownloads(): List<Pair<Song, String>> {
        return downloadedSongs.mapNotNull { (songId, path) ->
            val task = downloadStates[songId] ?: return@mapNotNull null
            if (File(path).exists()) Pair(task.song, path) else null
        }
    }

    /**
     * 获取下载目录总大小
     */
    fun getTotalDownloadSize(): Long {
        return downloadDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    /**
     * 格式化文件大小
     */
    fun formatFileSize(bytes: Long): String {
        return when {
            bytes >= 1_073_741_824 -> String.format("%.1f GB", bytes / 1_073_741_824.0)
            bytes >= 1_048_576 -> String.format("%.1f MB", bytes / 1_048_576.0)
            bytes >= 1024 -> String.format("%.1f KB", bytes / 1024.0)
            else -> "$bytes B"
        }
    }

    /**
     * 扫描已有的下载文件
     */
    private fun scanExistingDownloads() {
        if (!downloadDir.exists()) return
        downloadDir.walkTopDown()
            .filter { it.isFile && it.extension == "mp3" }
            .forEach { file ->
                // 从文件名解析 songId（用 hashCode）
                val name = file.nameWithoutExtension
                // 无法精确匹配 songId，仅记录文件存在
            }
    }

    fun release() {
        try {
            context.unregisterReceiver(downloadCompleteReceiver)
        } catch (_: Exception) {}
    }
}
