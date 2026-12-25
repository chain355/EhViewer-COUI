package com.ehviewer.core.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.theme.LocalContentColor

sealed interface UiIcon {
    data class Vector(val imageVector: ImageVector) : UiIcon

    data class Symbol(
        val symbol: ImageVector,
        val weight: Float = 1f,
    ) : UiIcon
}

@Composable
fun UiIconRenderer(
    icon: UiIcon,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    when (icon) {
        is UiIcon.Vector -> CouiIcon(
            symbol = icon.imageVector,
            contentDescription = contentDescription,
            modifier = modifier,
            tint = tint,
        )
        is UiIcon.Symbol -> CouiIcon(
            symbol = icon.symbol,
            contentDescription = contentDescription,
            modifier = modifier,
            tint = tint,
            weight = icon.weight,
        )
    }
}
