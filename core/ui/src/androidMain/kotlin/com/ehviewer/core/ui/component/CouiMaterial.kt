package com.ehviewer.core.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.itos.coui.backdrop.ProvideCouiBackdrop
import com.itos.coui.backdrop.CouiBackdrop
import androidx.compose.runtime.compositionLocalOf
import io.github.suqi8.coui.kmp.blur.Backdrop
import io.github.suqi8.coui.kmp.blur.LayerBackdrop

/** 兼容旧开关：新 COUI 的材质由各原生组件内置 Backdrop 承担。 */
val LocalCOUIMaterialEffectEnabled = staticCompositionLocalOf { true }

/** 兼容层读取当前页面正文采样源；COUI-Kit 原生的 LocalCouiBackdrop 为 internal。 */
val LocalCompatCouiBackdrop = compositionLocalOf<CouiBackdrop?> { null }

/**
 * 页面内容层按钮专用的背景采样源：只录制页面容器底色，不包含正文按钮自身。
 * Scaffold 在正文后层提供，避免把按钮放进它自己采样的录屏树造成自采样。
 */
val LocalGlassButtonBackdrop = compositionLocalOf<CouiBackdrop?> { null }

/**
 * 把页面正文的采样源桥接给 COUI-Kit 17 的 Backdrop 系统。
 * 新 COUI 的 TopAppBar / NavigationBar / Dialog / BottomSheet 通过 LocalCouiBackdrop 自动取用。
 */
@Composable
fun CouiMaterialEffects(
    backdrop: Backdrop?,
    content: @Composable () -> Unit,
) {
    val coui = (backdrop as? LayerBackdrop)?.coui
    CompositionLocalProvider(LocalCompatCouiBackdrop provides coui) {
        if (coui != null) {
            ProvideCouiBackdrop(backdrop = coui, content = content)
        } else {
            content()
        }
    }
}

/** 将旧 Backdrop 桥接为 COUI-Kit 窗口采样源，用于提供共享的菜单/弹窗材质源。 */
fun Backdrop?.toCouiBackdrop(): CouiBackdrop? = (this as? LayerBackdrop)?.coui
