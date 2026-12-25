package com.ehviewer.core.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.theme.LocalContentColor

/** 统一走 COUI-Kit 原生图标组件，替代旧 CouiIcon。 */
@Composable
fun CouiIcon(
    symbol: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    weight: Float = 1f,
) {
    com.itos.coui.icon.Icon(
        modifier = modifier,
        imageVector = symbol,
        contentDescription = contentDescription,
        tint = tint,
    )
}
