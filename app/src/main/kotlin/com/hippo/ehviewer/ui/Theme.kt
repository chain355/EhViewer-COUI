package com.hippo.ehviewer.ui

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import com.ehviewer.core.ui.util.ProvideVectorPainterCache
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.collectAsState
import com.hippo.ehviewer.ui.theme.EhTheme
import com.hippo.ehviewer.ui.theme.SyncSystemBarAppearance
import com.hippo.ehviewer.ui.theme.resolveUseDarkTheme
import com.hippo.ehviewer.ui.tools.DialogState
import com.hippo.ehviewer.ui.tools.LocalGlobalDialogState
import com.hippo.ehviewer.util.AppLog
import com.ramcosta.composedestinations.animations.NavHostAnimatedDestinationStyle
import com.itos.coui.topappbar.ProvideCouiTopAppBarBlur
import com.itos.coui.menu.ProvideCouiMenuBackdrop
import soup.compose.material.motion.animation.materialSharedAxisXIn
import soup.compose.material.motion.animation.materialSharedAxisXOut
import soup.compose.material.motion.animation.rememberSlideDistance

inline fun ComponentActivity.setCouiContent(crossinline content: @Composable DialogState.() -> Unit) {
    AppLog.log("Startup", "setCouiContent call setContent")
    setContent {
    AppLog.log("Startup", "root composition start")
    LaunchedEffect(Unit) {
        AppLog.log("Startup", "root composition entered")
    }
    // 应用内深色设置（theme_2：-1 跟随系统 / 1 浅色 / 2 深色）实时驱动主题，
    // Android 12+ 不经 AppCompatDelegate，必须在此显式解析
    val theme by Settings.theme.collectAsState()
    val useDarkTheme = resolveUseDarkTheme(theme, isSystemInDarkTheme())
    // 系统栏图标亮度必须跟随应用内深浅色，否则浅色主题下仍是白图标
    SyncSystemBarAppearance(useDarkTheme)
    AppLog.log("Startup", "root before EhTheme dark=$useDarkTheme")
    EhTheme(useDarkTheme = useDarkTheme) {
        AppLog.log("Startup", "root inside EhTheme")
        // 一加 Android 17 上 COUI 顶栏自带的 AGSL 高斯卷积会在首次绘制时触发原生崩溃，
        // 改用 COUI 官方提供的 Compose 模糊后端。
        ProvideCouiTopAppBarBlur(useComposeBlur = true) {
        ProvideVectorPainterCache {
            AppLog.log("Startup", "root inside VectorPainterCache")
            val dialogState = remember { DialogState() }
            // COUI 17 窗口级背景源：菜单/弹窗/BottomSheet 的模糊材质统一采样这里录制的当前窗口内容。
            // isolateContent=false 适用于不透明主根，空闲时走 Auto 降低离屏开销。
            ProvideCouiMenuBackdrop(isolateContent = false) { windowSource ->
                CompositionLocalProvider(LocalGlobalDialogState provides dialogState) {
                    Box(modifier = Modifier.fillMaxSize().then(windowSource)) {
                        AppLog.log("Startup", "root calling content")
                        content(dialogState)
                        AppLog.log("Startup", "root content returned")
                        dialogState.Place()
                    }
                }
            }
        }
        }
    }
    SideEffect { AppLog.log("Startup", "root side effect applied") }
    AppLog.log("Startup", "root composition finished")
    }
}

private typealias Ty = AnimatedContentTransitionScope<NavBackStackEntry>

@Composable
fun rememberEhNavAnim(): NavHostAnimatedDestinationStyle {
    val slideDistance = rememberSlideDistance()
    return remember(slideDistance) {
        object : NavHostAnimatedDestinationStyle() {
            override val enterTransition: Ty.() -> EnterTransition = { materialSharedAxisXIn(true, slideDistance) }
            override val exitTransition: Ty.() -> ExitTransition = { materialSharedAxisXOut(true, slideDistance) }
            override val popEnterTransition: Ty.() -> EnterTransition = { materialSharedAxisXIn(false, slideDistance) }
            override val popExitTransition: Ty.() -> ExitTransition = { materialSharedAxisXOut(false, slideDistance) }
        }
    }
}
