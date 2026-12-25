package com.ehviewer.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.blur.Backdrop
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * COUI 风格卡片/悬浮面板容器：使用 COUI 主题色、连续圆角与阴影，不再使用 Miuix 液态玻璃 Shader。
 */
@Composable
fun CouiGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = SquircleShape(24.dp),
    backdrop: Backdrop? = LocalBackdrop.current,
    containerColor: Color = COUITheme.colorScheme.cardBackground,
    elevation: Dp = 8.dp,
    refractionHeight: Dp = 16.dp,
    refractionAmount: Dp = 16.dp,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = COUITheme.colorScheme.backgroundWithCard.luminance() < 0.5f
    Box(
        // 不使用 RenderNode 自定义路径投影，避免 Android 17 HWUI 对 Generic Outline 的兼容性风险。
        modifier = modifier
            .clip(shape)
            .background(containerColor.copy(alpha = 0.96f), shape)
            .border(
                width = 1.dp,
                color = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.04f),
                shape = shape,
            ),
        contentAlignment = contentAlignment,
        content = content,
    )
}
