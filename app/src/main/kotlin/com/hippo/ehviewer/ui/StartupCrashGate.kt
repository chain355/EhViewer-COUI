package com.hippo.ehviewer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 上次启动闪退后的阻断式日志页：只展示日志供复制，用户显式点击继续后才继续初始化与进入主界面。
 * 这里只使用基础 Material3 组件，不依赖 COUI/数据库/网络等尚未初始化的模块，避免阻断页本身崩溃。
 */
@Composable
fun StartupCrashGate(
    log: String,
    onContinue: () -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF101114),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "上次启动发生闪退",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "为避免问题反复出现，本次启动已暂停。请复制下方日志反馈；确认继续使用后才会继续启动 APP。",
                color = Color(0xFFB8BCC6),
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1D22)),
            ) {
                SelectionContainer {
                    Text(
                        text = log.ifBlank { "未捕获到可用日志。" },
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp),
                        color = Color(0xFFE6E8ED),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = { clipboard.setText(AnnotatedString(log)) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("复制日志")
                }
                Button(
                    onClick = onContinue,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("确认并继续启动")
                }
            }
            Spacer(Modifier.height(2.dp))
        }
    }
}
