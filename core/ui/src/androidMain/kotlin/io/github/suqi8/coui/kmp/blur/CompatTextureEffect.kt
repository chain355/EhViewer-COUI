package io.github.suqi8.coui.kmp.blur

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.itos.coui.backdrop.drawCouiBackdrop
import io.github.suqi8.coui.kmp.blur.highlight.Highlight

@Immutable
data class BlurColors(
    val blendColors: List<BlendColorEntry> = emptyList(),
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
)

@Immutable
data class BlendColorEntry(
    val color: Color,
    val mode: BlendMode = BlendMode.SrcOver,
)

object BlurDefaults {
    const val BlurRadius: Float = 20f
    const val ProgressiveNoiseCoefficient: Float = 0f
    const val MaxBlurRadius: Float = 150f

    @Composable
    fun blurColors(
        blendColors: List<BlendColorEntry> = emptyList(),
        brightness: Float = 0f,
        contrast: Float = 1f,
        saturation: Float = 1f,
    ): BlurColors = BlurColors(blendColors, brightness, contrast, saturation)
}

enum class ProgressiveBlur { Top, Bottom, Both }

@Composable
fun Modifier.progressiveTextureBlur(
    backdrop: Backdrop,
    shape: Shape,
    blurRadius: Float = BlurDefaults.BlurRadius,
    gradient: ProgressiveBlur = ProgressiveBlur.Top,
    noiseCoefficient: Float = BlurDefaults.ProgressiveNoiseCoefficient,
    colors: BlurColors = BlurColors(),
    highlight: Highlight? = null,
    contentBlendMode: BlendMode = BlendMode.SrcOver,
    enabled: Boolean = true,
): Modifier = progressiveTextureBlur(
    backdrop = backdrop,
    shape = shape,
    blurRadiusX = blurRadius,
    blurRadiusY = blurRadius,
    gradient = gradient,
    noiseCoefficient = noiseCoefficient,
    colors = colors,
    highlight = highlight,
    contentBlendMode = contentBlendMode,
    enabled = enabled,
)

@Composable
fun Modifier.progressiveTextureBlur(
    backdrop: Backdrop,
    shape: Shape,
    blurRadiusX: Float,
    blurRadiusY: Float,
    gradient: ProgressiveBlur = ProgressiveBlur.Top,
    noiseCoefficient: Float = BlurDefaults.ProgressiveNoiseCoefficient,
    colors: BlurColors = BlurColors(),
    highlight: Highlight? = null,
    contentBlendMode: BlendMode = BlendMode.SrcOver,
    enabled: Boolean = true,
): Modifier {
    if (!enabled) return this
    val layer = backdrop as? LayerBackdrop
    if (layer == null) {
        val tint = colors.blendColors.firstOrNull()?.color ?: Color.Transparent
        return this.clip(shape).background(tint)
    }
    val density = LocalDensity.current
    val radiusPx = with(density) { maxOf(blurRadiusX, blurRadiusY).coerceIn(0f, BlurDefaults.MaxBlurRadius).dp.toPx() }
    val tint = colors.blendColors.firstOrNull()?.color
    return this.drawCouiBackdrop(
        backdrop = layer.coui,
        shape = { shape },
        effects = { if (radiusPx > 0f) blur(radiusPx) },
        onDrawSurface = {
            if (tint != null) drawRect(tint)
        },
    )
}

