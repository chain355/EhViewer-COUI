package com.hippo.ehviewer.ui

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.hippo.ehviewer.EhApplication
import com.hippo.ehviewer.util.StartupGuard

/**
 * 极简原生 View 启动门：不依赖 Compose/COUI/数据库/网络/native 库。
 * 若上次启动未正常完成，则只展示日志供复制，用户确认后才继续正常初始化。
 */
class StartupGateActivity : Activity() {
    private fun dp(value: Int): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics,
    ).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val crashLog = StartupGuard.pendingCrashLog(this)
        if (crashLog == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }
        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(16, 17, 20))
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }
        root.setOnApplyWindowInsetsListener { v, insets ->
            val bars = insets.getInsets(WindowInsets.Type.systemBars())
            v.setPadding(dp(16) + bars.left, dp(16) + bars.top, dp(16) + bars.right, dp(16) + bars.bottom)
            insets
        }

        val title = TextView(this).apply {
            text = "上次启动发生闪退"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
            setTypeface(typeface, Typeface.BOLD)
        }
        val desc = TextView(this).apply {
            text = "为避免问题反复出现，本次启动已暂停。请复制下方日志反馈；确认继续使用后才会继续启动 APP。"
            setTextColor(Color.rgb(184, 188, 198))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setPadding(0, dp(8), 0, dp(12))
        }
        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.rgb(27, 29, 34))
            isFillViewport = true
        }
        val logView = TextView(this).apply {
            text = crashLog.ifBlank { "未捕获到可用日志。" }
            setTextColor(Color.rgb(230, 232, 237))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.MONOSPACE
            setTextIsSelectable(true)
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        scroll.addView(logView, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val buttonRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(12), 0, 0)
        }
        val copyButton = Button(this).apply {
            text = "复制日志"
            setOnClickListener {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("EhViewer crash log", crashLog))
                Toast.makeText(this@StartupGateActivity, "日志已复制", Toast.LENGTH_SHORT).show()
            }
        }
        val continueButton = Button(this).apply {
            text = "确认并继续启动"
            setOnClickListener {
                StartupGuard.dismissGate(this@StartupGateActivity)
                com.hippo.ehviewer.util.AppLog.log("Startup", "用户确认继续启动，清除阻断标记")
                (application as? EhApplication)?.startNormalStartup()
                startActivity(Intent(this@StartupGateActivity, MainActivity::class.java))
                finish()
            }
        }
        buttonRow.addView(copyButton, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(6) })
        buttonRow.addView(continueButton, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(6) })

        root.addView(title, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(desc, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        root.addView(buttonRow, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        setContentView(root)
    }
}
