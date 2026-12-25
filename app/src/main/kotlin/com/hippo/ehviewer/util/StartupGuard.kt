package com.hippo.ehviewer.util

import android.content.Context
import android.os.Process
import android.os.SystemClock
import com.hippo.ehviewer.BuildConfig
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 启动守卫：
 * 1. 正常启动写入 pending 标记与本次启动实时日志；
 * 2. 主界面首帧稳定后才清除标记；
 * 3. 若上次进程在清除标记前结束（Java 崩溃、原生崩溃或系统强杀），
 *    下次启动只展示日志与复制/继续按钮，用户确认后才继续正常初始化与 UI。
 */
object StartupGuard {
    private const val PENDING_FILE = "startup_pending.marker"
    private const val CRASH_PENDING_FILE = "crash_gate_pending.marker"
    private const val CRASH_FILE = "last_startup_crash.log"
    const val SESSION_FILE = "last_startup_session.log"
    private const val MAX_SESSION_CHARS = 200_000
    private val timeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)

    private fun file(context: Context, name: String) = File(context.filesDir, name)

    fun hasPendingStartup(context: Context): Boolean =
        file(context.applicationContext, PENDING_FILE).isFile

    /** 非 null 表示上次启动未正常完成，需要展示阻断式日志页。 */
    fun pendingCrashLog(context: Context): String? {
        val appContext = context.applicationContext
        val pending = file(appContext, PENDING_FILE)
        val crashPending = file(appContext, CRASH_PENDING_FILE)
        if (!pending.isFile && !crashPending.isFile) return null
        // 当前进程正常启动时也会写 PENDING 标记用于捕获原生崩溃；
        // 通过 PID + 写入时间判定它属于“本次刚开始的会话”，不能当作上次闪退。
        val pendingIsCurrentSession = pending.isFile && runCatching {
            val text = pending.readText()
            val pid = Regex("pid=(\\d+)").find(text)?.groupValues?.get(1)?.toIntOrNull()
            val elapsed = Regex("elapsed=(\\d+)").find(text)?.groupValues?.get(1)?.toLongOrNull()
            pid == Process.myPid() && elapsed != null &&
                kotlin.math.abs(SystemClock.elapsedRealtime() - elapsed) < 30_000L
        }.getOrDefault(false)
        if (pendingIsCurrentSession && !crashPending.isFile) return null
        val crash = file(appContext, CRASH_FILE)
        val crashText = runCatching { if (crash.isFile && crash.length() > 0) crash.readText() else null }.getOrNull()
        if (!crashText.isNullOrBlank()) return crashText
        if (!pending.isFile && !crashPending.isFile) return null
        if (!pending.isFile && crashPending.isFile && crashText.isNullOrBlank()) {
            return "上次使用过程中发生闪退，但未找到详细崩溃报告。"
        }
        if (pendingIsCurrentSession) return null
        val session = file(appContext, SESSION_FILE)
        val tail = runCatching {
            if (session.isFile && session.length() > 0) session.readText().takeLast(120_000) else ""
        }.getOrDefault("")
        val nativeHint = runCatching {
            val builder = ProcessBuilder("logcat", "-b", "crash", "-d", "-t", "300").redirectErrorStream(true)
            val process = builder.start()
            val text = process.inputStream.bufferedReader().use { it.readText() }
            process.waitFor(800, java.util.concurrent.TimeUnit.MILLISECONDS)
            text.take(60_000)
        }.getOrElse { "logcat unavailable: ${it.message}" }
        return buildString {
            if (nativeHint.isNotBlank()) {
                append("---------- 系统 crash 缓冲区 ----------\n")
                appendLine(nativeHint)
                append("------------------------------\n")
            }
            appendLine("未捕获到 Java 异常，可能是原生崩溃或进程被系统终止。")
            appendLine("启动阶段: ${runCatching { pending.readText().trim() }.getOrDefault("unknown")}")
            appendLine("Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            appendLine("------------------------------")
            if (tail.isBlank()) {
                appendLine("没有可用的启动阶段日志。")
            } else {
                appendLine("---------- 最后启动阶段日志 ----------")
                append(tail)
            }
        }
    }

    fun beginStartup(context: Context) {
        val appContext = context.applicationContext
        runCatching {
            file(appContext, PENDING_FILE).writeText(
                buildString {
                    appendLine("pid=${Process.myPid()}")
                    appendLine("elapsed=${SystemClock.elapsedRealtime()}")
                    appendLine("start=${timeFormat.format(Date())}")
                    appendLine("version=${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                },
            )
            file(appContext, CRASH_FILE).delete()
            AppLog.startSessionFile(appContext)
            AppLog.log("Startup", "beginStartup version=${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
        }
    }

    /** 第一次真正渲染出主界面并稳定后调用。 */
    fun markStartupCompleted(context: Context) {
        val appContext = context.applicationContext
        runCatching {
            AppLog.log("Startup", "markStartupCompleted")
            file(appContext, PENDING_FILE).delete()
            AppLog.stopSessionFile()
        }
    }

    /** 用户在崩溃日志页点击“确认并继续启动”后调用。 */
    fun dismissGate(context: Context) {
        val appContext = context.applicationContext
        runCatching {
            file(appContext, PENDING_FILE).delete()
            file(appContext, CRASH_PENDING_FILE).delete()
            file(appContext, CRASH_FILE).delete()
            AppLog.stopSessionFile()
        }
    }

    fun writeLocalCrashReport(context: Context, report: String) {
        runCatching {
            val appContext = context.applicationContext
            file(appContext, CRASH_FILE).writeText(report.takeLast(MAX_SESSION_CHARS))
            file(appContext, CRASH_PENDING_FILE).writeText(timeFormat.format(Date()))
        }
    }
}
