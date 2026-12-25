package com.ehviewer.core.ui.component

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.itos.coui.shape.CouiShape

/**
 * 兼容旧调用点的 COUI 连续圆角 Shape：内部完全委托 COUI-Kit 的 CouiShape，不再使用 Miuix 超椭圆实现。
 */
class SquircleShape(
    val cornerRadius: Dp = 12.dp,
    val squircleEnabled: Boolean = true,
) : Shape {
    private val delegate = CouiShape(radius = cornerRadius)

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        delegate.createOutline(size, layoutDirection, density)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SquircleShape) return false
        return cornerRadius == other.cornerRadius && squircleEnabled == other.squircleEnabled
    }

    override fun hashCode(): Int = 31 * cornerRadius.hashCode() + squircleEnabled.hashCode()
}
