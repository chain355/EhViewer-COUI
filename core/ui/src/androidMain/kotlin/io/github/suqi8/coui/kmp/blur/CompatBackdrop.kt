@file:Suppress("UNUSED_PARAMETER")

package io.github.suqi8.coui.kmp.blur

import android.graphics.RuntimeShader as AndroidRuntimeShader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.drawCouiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import io.github.suqi8.coui.kmp.blur.highlight.Highlight

/** 是否支持 RuntimeShader（Android 13+）。 */
fun isRuntimeShaderSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

/** 旧版 COUI 的 RuntimeShader 轻量封装，委托到 Android RuntimeShader。 */
class RuntimeShader(source: String) {
    private val delegate: AndroidRuntimeShader? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) AndroidRuntimeShader(source) else null

    fun setFloatUniform(name: String, value: Float) {
        delegate?.setFloatUniform(name, value)
    }

    fun setFloatUniform(name: String, value1: Float, value2: Float) {
        delegate?.setFloatUniform(name, value1, value2)
    }

    fun setFloatUniform(name: String, value1: Float, value2: Float, value3: Float) {
        delegate?.setFloatUniform(name, value1, value2, value3)
    }

    fun setFloatUniform(name: String, values: FloatArray) {
        delegate?.setFloatUniform(name, values)
    }

    fun setColorUniform(name: String, color: Color) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            delegate?.setColorUniform(name, color.value.toLong())
        }
    }

    internal fun toPlatformShader(): Shader? = delegate
}

fun RuntimeShader.asBrush(): ShaderBrush = ShaderBrush(requireNotNull(toPlatformShader()))

/** 旧版 Backdrop 接口，保留给项目中的组合/自定义绘制代码。 */
interface Backdrop {
    val isCoordinatesDependent: Boolean get() = false
    val offsetResidualX: Float get() = 0f
    val offsetResidualY: Float get() = 0f

    fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: Any?,
        layerBlock: (androidx.compose.ui.graphics.GraphicsLayerScope.() -> Unit)? = null,
        downscaleFactor: Float = 1f,
    ) = Unit
}

/** 承载新 COUI Backdrop 采样源的录制层。 */
@Immutable
class LayerBackdrop internal constructor(
    internal val coui: CouiBackdrop,
) : Backdrop

@Composable
fun rememberLayerBackdrop(
    backgroundColor: Color = Color.Transparent,
    graphicsLayer: Any? = null,
    onDraw: (DrawScope.() -> Unit)? = null,
    diagnosticName: String? = null,
): LayerBackdrop {
    val coui = rememberCouiBackdrop(diagnosticName = diagnosticName)
    return remember(coui) { LayerBackdrop(coui) }
}

/** 将页面正文挂到新 COUI 采样源，供 CouiBackdrop 读取下方内容。 */
fun Modifier.layerBackdrop(backdrop: LayerBackdrop): Modifier = this.couiBackdrop(backdrop.coui)

/** 旧版效果作用域：收集模糊半径并交给新 COUI Backdrop 渲染。 */
interface BackdropEffectScope : Density {
    val size: Size
    var padding: Float
    val shape: Shape
    val layoutDirection: LayoutDirection
    val downscaleFactor: Float
    var blurRadius: Float
}

private class CompatEffectScope(
    override var size: Size,
    density: Density,
) : BackdropEffectScope, Density by density {
    override var padding: Float = 0f
    override val shape: Shape = RectangleShape
    override val layoutDirection: LayoutDirection = LayoutDirection.Ltr
    override val downscaleFactor: Float = 1f
    override var blurRadius: Float = 0f
}

fun BackdropEffectScope.blur(
    radiusX: Float,
    radiusY: Float,
    tileMode: Any? = null,
    edgeTreatment: Any? = null,
) {
    blurRadius = maxOf(blurRadius, maxOf(radiusX, radiusY))
}

fun BackdropEffectScope.colorControls(
    brightness: Float = 0f,
    contrast: Float = 1f,
    saturation: Float = 1f,
) = Unit

fun BackdropEffectScope.runtimeShaderEffect(
    key: String,
    shaderString: String,
    uniformShaderName: String,
    configure: RuntimeShader.() -> Unit,
) {
    val shader = RuntimeShader(shaderString)
    shader.configure()
}

/**
 * 兼容旧 drawBackdrop：若 backdrop 是 LayerBackdrop，则用新 COUI Backdrop 引擎模糊；
 * 否则降级为半透明表面，保证旧组合 Backdrop 仍可运行。
 */
@Composable
fun Modifier.drawBackdrop(
    backdrop: Backdrop,
    shape: () -> Shape = { RectangleShape },
    effects: BackdropEffectScope.() -> Unit = {},
    highlight: (() -> Highlight?)? = null,
    layerBlock: (androidx.compose.ui.graphics.GraphicsLayerScope.() -> Unit)? = null,
    onDrawSurface: (DrawScope.() -> Unit)? = null,
    onDrawBehind: (DrawScope.() -> Unit)? = null,
    onDrawFront: (DrawScope.() -> Unit)? = null,
    isCoordinatesDependent: Boolean = false,
): Modifier {
    val layer = backdrop as? LayerBackdrop
    if (layer == null) {
        val sh = shape()
        return this
            .background(Color.White.copy(alpha = 0.55f), sh)
            .then(if (onDrawSurface != null) Modifier.drawBehind { onDrawSurface() } else Modifier)
    }
    return this.drawCouiBackdrop(
        backdrop = layer.coui,
        shape = shape,
        effects = {
            val legacy = CompatEffectScope(size = size, density = this)
            legacy.padding = 0f
            legacy.effects()
            padding = maxOf(padding, legacy.padding)
            if (legacy.blurRadius > 0f) {
                blur(legacy.blurRadius)
            }
        },
        onDrawSurface = { onDrawSurface?.invoke(this) },
    )
}
