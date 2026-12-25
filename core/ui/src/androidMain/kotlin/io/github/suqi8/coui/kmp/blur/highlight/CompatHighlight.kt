package io.github.suqi8.coui.kmp.blur.highlight

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 旧版高光类型兼容定义（视觉高光由新 COUI Backdrop 渲染兜底）。 */
interface HighlightStyle

@Immutable
data class LightPosition(val x: Float, val y: Float, val z: Float)

@Immutable
data class LightSource(
    val position: LightPosition,
    val color: Color = Color.White,
    val intensity: Float = 1f,
)

@Immutable
data class BloomStroke(
    val color: Color = Color.White.copy(alpha = 0.05f),
    val blendMode: BlendMode = BlendMode.Plus,
    val innerBlurRadius: Dp = 2.8.dp,
    val primaryLight: LightSource = LightSource(LightPosition(0.5f, 0.5f, -0.5f), intensity = 0.4f),
    val secondaryLight: LightSource = LightSource(LightPosition(0.5f, 0.8f, -0.5f), intensity = 0.25f),
    val dualPeak: Boolean = false,
) : HighlightStyle

@Immutable
data class Highlight(
    val width: Dp = 0.8.dp,
    val alpha: Float = 1f,
    val style: HighlightStyle = BloomStroke(),
)
