package com.ehviewer.core.ui.component

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.blur.layerBackdrop

/** 兼容旧调用点的页面背景层引用；实际模糊材质由 COUI-Kit 原生 backdrop 负责。 */
val LocalBackdrop = compositionLocalOf<LayerBackdrop?> { null }

fun Modifier.blurBackdropSource(backdrop: LayerBackdrop?): Modifier =
    if (backdrop != null) this.layerBackdrop(backdrop) else this
