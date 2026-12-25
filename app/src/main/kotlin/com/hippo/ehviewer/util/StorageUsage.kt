package com.hippo.ehviewer.util

import android.content.Context
import com.ehviewer.core.util.withIOContext
import java.io.File
import java.util.Locale
import kotlin.math.roundToInt
import moe.tarsin.coroutines.runSuspendCatching

data class StorageStats(
    val thumbBytes: Long = 0L,
    val thumbCount: Int = 0,
    val imageBytes: Long = 0L,
    val imageCount: Int = 0,
    val tempBytes: Long = 0L,
    val tempCount: Int = 0,
    val databaseBytes: Long = 0L,
) {
    val totalBytes: Long get() = thumbBytes + imageBytes + tempBytes + databaseBytes
}

object StorageUsageManager {
    private val databaseFileNames = setOf(
        "eh.db", "eh.db-wal", "eh.db-shm",
        "search_database.db", "search_database.db-wal", "search_database.db-shm",
    )

    suspend fun load(context: Context): StorageStats = withIOContext {
        val (thumbBytes, thumbCount) = measureCacheDir(File(context.cacheDir, "thumb"))
        val (imageBytes, imageCount) = measureCacheDir(File(context.cacheDir, "image_cache"))

        val externalFiles = context.getExternalFilesDir(null)
        val tempDirs = listOfNotNull(
            File(context.cacheDir, "temp"),
            context.externalCacheDir?.let { File(it, "temp") },
            externalFiles?.let { File(it, "temp") },
            externalFiles?.let { File(it, "crash") },
            externalFiles?.let { File(it, "parse_error") },
        )
        var tempBytes = 0L
        var tempCount = 0
        tempDirs.forEach { dir ->
            val (bytes, count) = measureDir(dir)
            tempBytes += bytes
            tempCount += count
        }

        val dbDir = context.getDatabasePath("eh.db").parentFile
        var databaseBytes = 0L
        runSuspendCatching {
            dbDir?.listFiles()?.forEach { file ->
                if (file.isFile && file.name in databaseFileNames) {
                    databaseBytes += file.length()
                }
            }
        }

        StorageStats(
            thumbBytes = thumbBytes,
            thumbCount = thumbCount,
            imageBytes = imageBytes,
            imageCount = imageCount,
            tempBytes = tempBytes,
            tempCount = tempCount,
            databaseBytes = databaseBytes,
        )
    }

    private fun measureCacheDir(dir: File): Pair<Long, Int> {
        var bytes = 0L
        var count = 0
        runSuspendCatching {
            if (!dir.exists()) return@runSuspendCatching
            dir.walkTopDown().forEach { file ->
                // Coil/DiskCache 的 journal 与锁文件不算缓存内容，清理后不应残留非零统计
                if (file.isFile && file.name != "journal" && !file.name.endsWith(".lock")) {
                    bytes += file.length()
                    count++
                }
            }
        }
        return bytes to count
    }

    private fun measureDir(dir: File): Pair<Long, Int> {
        var bytes = 0L
        var count = 0
        runSuspendCatching {
            if (!dir.exists()) return@runSuspendCatching
            dir.walkTopDown().forEach { file ->
                if (file.isFile) {
                    bytes += file.length()
                    count++
                }
            }
        }
        return bytes to count
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        if (bytes < 1024L) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return "${kb.roundToInt()} KB"
        val mb = kb / 1024.0
        if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb)
        val gb = mb / 1024.0
        return String.format(Locale.US, "%.2f GB", gb)
    }
}
