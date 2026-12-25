package eu.kanade.tachiyomi.ui.reader

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.ehviewer.core.ui.component.CouiGlassSurface
import com.ehviewer.core.ui.component.LocalCompatCouiBackdrop
import com.ehviewer.core.ui.component.Slider
import com.ehviewer.core.ui.component.defaultMaxTickCount
import com.ehviewer.core.ui.util.HapticFeedbackType
import com.ehviewer.core.ui.util.rememberHapticFeedback
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.effect.CouiFloatingRenderer
import com.itos.coui.effect.couiGlassPanel
import com.itos.coui.shape.CouiShape
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.theme.COUITheme

private val NavigatorCapsuleShape = CouiShape(28.dp, 2f)

@Composable
fun ChapterNavigator(
    isRtl: Boolean,
    currentPage: Int,
    totalPages: Int,
    onSliderValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdrop: CouiBackdrop? = null,
    containerColor: Color = COUITheme.colorScheme.cardBackground,
) {
    val resolvedBackdrop = backdrop ?: LocalCompatCouiBackdrop.current
    val renderer = remember {
        if (Build.VERSION.SDK_INT >= 34) runCatching { CouiFloatingRenderer.standalone() }.getOrNull() else null
    }
    CompositionLocalProvider(LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        if (Build.VERSION.SDK_INT >= 34 && resolvedBackdrop != null && renderer != null) {
            NavigatorGlassPanel(
                modifier = modifier.fillMaxWidth(),
                backdrop = resolvedBackdrop,
                renderer = renderer,
            ) {
                NavigatorContent(
                    currentPage = currentPage,
                    totalPages = totalPages,
                    onSliderValueChange = onSliderValueChange,
                )
            }
        } else {
            CouiGlassSurface(
                modifier = modifier.fillMaxWidth(),
                shape = CircleShape,
                elevation = 6.dp,
                containerColor = containerColor,
            ) {
                NavigatorContent(
                    currentPage = currentPage,
                    totalPages = totalPages,
                    onSliderValueChange = onSliderValueChange,
                )
            }
        }
    }
}

@RequiresApi(34)
@Composable
private fun NavigatorGlassPanel(
    modifier: Modifier,
    backdrop: CouiBackdrop,
    renderer: CouiFloatingRenderer,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier.couiGlassPanel(
            backdrop = backdrop,
            renderer = renderer,
            shape = NavigatorCapsuleShape,
        ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun NavigatorContent(
    currentPage: Int,
    totalPages: Int,
    onSliderValueChange: (Int) -> Unit,
) {
    val steps = totalPages - 2
    val maxTickCount = defaultMaxTickCount()
    val interactionSource = remember { MutableInteractionSource() }
    val sliderDragged by interactionSource.collectIsDraggedAsState()
    val hapticFeedback = rememberHapticFeedback()
    LaunchedEffect(currentPage) {
        if (sliderDragged) {
            hapticFeedback.performHapticFeedback(HapticFeedbackType.MOVE)
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = "$currentPage", style = COUITheme.textStyles.bodyS)
        Slider(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
            value = currentPage,
            valueRange = 1..totalPages,
            steps = steps,
            onValueChange = onSliderValueChange,
            maxTickCount = maxTickCount,
            interactionSource = interactionSource,
        )
        Text(text = "$totalPages", style = COUITheme.textStyles.bodyS)
    }
}
