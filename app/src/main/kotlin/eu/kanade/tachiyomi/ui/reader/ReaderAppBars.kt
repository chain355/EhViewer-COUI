package eu.kanade.tachiyomi.ui.reader

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.ehviewer.core.ui.component.CouiMaterialEffects
import com.ehviewer.core.ui.component.LocalCompatCouiBackdrop
import com.ehviewer.core.ui.util.AdaptiveBreakpoints
import com.ehviewer.core.ui.util.LocalWindowLayout
import com.hippo.ehviewer.ui.main.NavigationIcon
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.blur.Backdrop
import io.github.suqi8.coui.kmp.theme.COUITheme

private val animationSpec = tween<IntOffset>(200)

@Composable
context(navigator: DestinationsNavigator)
fun BoxScope.ReaderAppBars(
    visible: Boolean,
    backdrop: Backdrop?,
    title: String,
    isRtl: Boolean,
    showSeekBar: Boolean,
    currentPage: Int,
    totalPages: Int,
    onSliderValueChange: (Int) -> Unit,
    onClickSettings: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.TopCenter),
        enter = slideInVertically(initialOffsetY = { -it }, animationSpec = animationSpec),
        exit = slideOutVertically(targetOffsetY = { -it }, animationSpec = animationSpec),
    ) {
        // 顶栏使用 COUI 原生 TopAppBar（自带渐变模糊）并采样阅读器正文源；
        // 整个顶栏随 AnimatedVisibility 退出组合，收起时渐变模糊一并移除。
        CouiMaterialEffects(backdrop = backdrop) {
            TopAppBar(
                title = title,
                color = if (backdrop != null) Color.Transparent else COUITheme.colorScheme.backgroundWithCard,
                navigationIcon = { NavigationIcon() },
                actions = {
                    if (totalPages > 1) {
                        Text(
                            text = "$currentPage/$totalPages",
                            style = COUITheme.textStyles.bodyXS,
                            color = COUITheme.colorScheme.labelSecondary,
                            modifier = Modifier.padding(end = 12.dp),
                        )
                    }
                },
            )
        }
    }

    AnimatedVisibility(
        visible = visible,
        modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.BottomCenter),
        enter = slideInVertically(initialOffsetY = { it }, animationSpec = animationSpec),
        exit = slideOutVertically(targetOffsetY = { it }, animationSpec = animationSpec),
    ) {
        CouiMaterialEffects(backdrop = backdrop) {
            val nativeBackdrop = LocalCompatCouiBackdrop.current
            val windowLayout = LocalWindowLayout.current
            val horizontalPadding = if (windowLayout.isWide) 32.dp else 16.dp
            if (Build.VERSION.SDK_INT >= 34) {
                // COUI 原生悬浮操作栏自带底部手势区避让与悬浮留白，滑块直接叠在其上方。
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (showSeekBar && totalPages > 1) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = horizontalPadding),
                            contentAlignment = Alignment.Center,
                        ) {
                            ChapterNavigator(
                                isRtl = isRtl,
                                currentPage = currentPage,
                                totalPages = totalPages,
                                onSliderValueChange = onSliderValueChange,
                                modifier = Modifier
                                    .widthIn(max = AdaptiveBreakpoints.READER_BAR_MAX_WIDTH_DP.dp)
                                    .fillMaxWidth(),
                                backdrop = nativeBackdrop,
                            )
                        }
                    }
                    BottomReaderBar(
                        onClickSettings = onClickSettings,
                        backdrop = nativeBackdrop,
                    )
                }
            } else {
                val verticalPadding = if (windowLayout.isShortLandscape) 6.dp else 12.dp
                Column(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = horizontalPadding, vertical = verticalPadding)
                        .widthIn(max = AdaptiveBreakpoints.READER_BAR_MAX_WIDTH_DP.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(if (windowLayout.isShortLandscape) 4.dp else 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (showSeekBar && totalPages > 1) {
                        ChapterNavigator(
                            isRtl = isRtl,
                            currentPage = currentPage,
                            totalPages = totalPages,
                            onSliderValueChange = onSliderValueChange,
                            backdrop = nativeBackdrop,
                        )
                    }
                    BottomReaderBar(
                        onClickSettings = onClickSettings,
                        backdrop = nativeBackdrop,
                    )
                }
            }
        }
    }
}
