package com.hippo.ehviewer.util

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.hippo.ehviewer.BuildConfig
import java.io.File
import java.text.SimpleDateFormat
import java.util.ArrayDeque
import java.util.Date
import java.util.Locale

/**
 * APP 运行行为日志：常驻内存环形缓冲，记录关键页面切换、下载、设置、清理与异常，
 * 由「设置 - 高级」导出到用户指定的 /sdcard/000/Cache/。
 */
object AppLog {
    private const val MAX_ENTRIES = 4000
    private const val MAX_SESSION_FILE_CHARS = 200_000
    @Volatile private var appContext: Context? = null
    @Volatile private var sessionFile: File? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }
    private val entries = ArrayDeque<String>(MAX_ENTRIES)
    private val timeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)

    @Synchronized
    fun log(tag: String, message: String) {
        val line = "${timeFormat.format(Date())} [${Thread.currentThread().name}] $tag: $message"
        if (entries.size >= MAX_ENTRIES) entries.removeFirst()
        entries.addLast(line)
        try {
            com.ehviewer.core.util.logcat(tag) { message }
        } catch (_: Throwable) {
        }
        // 启动阶段实时落盘：即使原生崩溃/被系统杀死也能在下次启动展示最后阶段日志。
        try {
            sessionFile?.let { file ->
                if (file.length() > MAX_SESSION_FILE_CHARS) {
                    val tail = file.readText().takeLast(MAX_SESSION_FILE_CHARS / 2)
                    file.writeText(tail)
                }
                file.appendText(line + "\n")
            }
        } catch (_: Throwable) {
        }
    }

    @Synchronized
    fun startSessionFile(context: Context) {
        val file = File(context.filesDir, StartupGuard.SESSION_FILE)
        sessionFile = null
        runCatching {
            file.writeText(
                "EhViewer 启动阶段实时日志\nVersion: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})\n" +
                    "Time: ${timeFormat.format(Date())}\n------------------------------\n",
            )
        }
        sessionFile = file
    }

    @Synchronized
    fun stopSessionFile() {
        sessionFile = null
    }

    fun log(tag: String, throwable: Throwable) {
        log(tag, "ERROR ${throwable.stackTraceToString()}")
    }

    @Synchronized
    fun snapshot(): List<String> = entries.toList()

    fun exportToDefaultPath(context: Context): Result<File> = runCatching {
        val fileName = "EhViewer-log-${timeFormat.format(Date()).replace(Regex("[^0-9]"), "")}.txt"
        val candidates = listOf(
            File("/sdcard/000/Cache"),
            File("/storage/emulated/0/000/Cache"),
        )
        var lastError: Throwable? = null
        for (dir in candidates) {
            try {
                if (!dir.exists() && !dir.mkdirs() && !dir.isDirectory) {
                    lastError = IllegalStateException("无法创建目录: ${dir.absolutePath}")
                    continue
                }
                val out = File(dir, fileName)
                val header = buildString {
                    appendLine("EhViewer 运行日志")
                    appendLine("Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                    appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                    appendLine("Export time: ${timeFormat.format(Date())}")
                    appendLine("Path: ${out.absolutePath}")
                    appendLine("------------------------------")
                }
                out.writeText(header + snapshot().joinToString("\n") + "\n")
                log("AppLog", "导出日志成功: ${out.absolutePath} (${snapshot().size} 条)")
                return@runCatching out
            } catch (t: Throwable) {
                lastError = t
            }
        }
        throw lastError ?: IllegalStateException("无法写入 /sdcard/000/Cache/")
    }

    /**
     * 闪退时同步落盘到导出日志目录 /sdcard/000/Cache/，并包含设备信息与完整堆栈；
     * 若系统未授予“所有文件访问权限”，依次回退到应用外部/内部日志目录，确保日志不丢。
     */
    fun exportCrashLog(thread: Thread, throwable: Throwable) {
        try {
            val now = timeFormat.format(Date())
            val fileName = "EhViewer-crash-${now.replace(Regex("[^0-9]"), "")}.log"
            val extra = StringBuilder().apply {
                appendLine("EhViewer 崩溃日志")
                appendLine("Time: $now")
                appendLine("Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                appendLine("Thread: ${thread.name}")
                appendLine("------------------------------")
                appendLine("---------- Device / Package ----------")
                runCatching { append(java.io.StringWriter().also { CrashHandler.collectInfo(it) }.toString()) }
                appendLine("---------- CrashInfo ----------")
                appendLine(throwable.stackTraceToString())
                appendLine("---------- AppLog (${snapshot().size}) ----------")
                appendLine(snapshot().joinToString("\n"))
            }.toString()
            // 无存储权限也必须先把完整崩溃报告写到应用内部，供下次启动崩溃阻断页展示。
            appContext?.let { StartupGuard.writeLocalCrashReport(it, extra) }
            val candidates = buildList {
                add(File("/sdcard/000/Cache"))
                add(File("/storage/emulated/0/000/Cache"))
                appContext?.getExternalFilesDir("Cache")?.let { add(it) }
                appContext?.filesDir?.let { add(File(it, "Cache")) }
            }
            var written = false
            for (dir in candidates) {
                try {
                    if (!dir.exists() && !dir.mkdirs() && !dir.isDirectory) continue
                    val out = File(dir, fileName)
                    out.writeText(extra)
                    written = true
                    break
                } catch (_: Throwable) {
                }
            }
            // Android 11+ 未授予“所有文件访问权限”时，/sdcard/000/Cache 不可写：
            // 通过 MediaStore 落盘到可见的「下载/EhViewerLogs」目录，确保闪退日志一定拿得到。
            if (!written) exportCrashToMediaStore(fileName, extra)
        } catch (_: Throwable) {
        }
    }

    private fun exportCrashToMediaStore(fileName: String, content: String): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        val context = appContext ?: return false
        var uri: Uri? = null
        return try {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/EhViewerLogs")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return false
            context.contentResolver.openOutputStream(uri)?.use { it.write(content.toByteArray()) } ?: return false
            val done = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
            context.contentResolver.update(uri, done, null, null)
            true
        } catch (_: Throwable) {
            runCatching { uri?.let { context.contentResolver.delete(it, null, null) } }
            false
        }
    }
}
