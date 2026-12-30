package io.github.suqi8.coui.kmp.layout

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button as M3Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton as M3TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ehviewer.core.ui.component.LocalGlassButtonBackdrop
import com.itos.coui.button.Button as CouiButton
import com.itos.coui.button.CouiButtonColors
import com.itos.coui.button.CouiButtonDefaults
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.dialog.CouiDialogPlacement
import com.itos.coui.sheet.BottomSheet as CouiBottomSheet
import com.itos.coui.menu.rememberCouiWindowBackdrop
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.TextButtonColors

data class DialogButtonBarAction(
    val text: String,
    val enabled: Boolean = true,
    val recommended: Boolean = false,
    val onClick: () -> Unit,
)

@Composable
fun DialogButtonBar(
    negative: DialogButtonBarAction?,
    positive: DialogButtonBarAction?,
    modifier: Modifier = Modifier,
    neutral: DialogButtonBarAction? = null,
    dynamicLayout: Boolean = true,
    material: Boolean = true,
    colors: TextButtonColors = ButtonDefaults.textButtonColors(),
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.weight(1f))
        val dialogBackdrop = LocalGlassButtonBackdrop.current ?: rememberCouiWindowBackdrop()
        val activeBackdrop = if (material && Build.VERSION.SDK_INT >= 34) dialogBackdrop else null
        listOfNotNull(negative, neutral, positive).forEach { action ->
            val primary = action === positive && action.recommended
            CouiButton(
                onClick = action.onClick,
                enabled = action.enabled,
                backdrop = activeBackdrop,
                style = if (primary) CouiButtonStyle.Primary else CouiButtonStyle.Secondary,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            ) { Text(action.text) }
        }
    }
}

object DialogDefaults {
    @Composable fun titleColor(): Color = com.itos.coui.dialog.CouiDialogDefaults.themeColors(com.itos.coui.theme.CouiTheme.isDark).title
    @Composable fun summaryColor(): Color = com.itos.coui.dialog.CouiDialogDefaults.themeColors(com.itos.coui.theme.CouiTheme.isDark).message
    @Composable fun backgroundColor(): Color = com.itos.coui.dialog.CouiDialogDefaults.themeColors(com.itos.coui.theme.CouiTheme.isDark).surface
    val outsideMargin = DpSize(16.dp, 16.dp)
    val insideMargin = DpSize(16.dp, 16.dp)
    val MaxWidth: Dp = 560.dp
}

@Composable
fun WindowDialog(
    show: Boolean,
    modifier: Modifier = Modifier,
    backgroundModifier: Modifier = Modifier,
    title: String? = null,
    titleColor: Color = DialogDefaults.titleColor(),
    summary: String? = null,
    summaryColor: Color = DialogDefaults.summaryColor(),
    backgroundColor: Color = DialogDefaults.backgroundColor(),
    enableWindowDim: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = DialogDefaults.outsideMargin,
    insideMargin: DpSize = DialogDefaults.insideMargin,
    defaultWindowInsetsPadding: Boolean = true,
    maxWidth: Dp = DialogDefaults.MaxWidth,
    largeScreen: Boolean? = null,
    cornerRadius: Dp? = null,
    materialStroke: Boolean = false,
    customContent: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    if (!show) return
    val dialogButtonBackdrop = LocalGlassButtonBackdrop.current ?: rememberCouiWindowBackdrop()
    Dialog(
        onDismissRequest = { onDismissRequest?.invoke() ?: onDismissFinished?.invoke() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = defaultWindowInsetsPadding),
    ) {
        CompositionLocalProvider(LocalGlassButtonBackdrop provides dialogButtonBackdrop) {
            Box(Modifier.fillMaxSize().padding(start = outsideMargin.width, top = outsideMargin.height, end = outsideMargin.width, bottom = outsideMargin.height), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.widthIn(max = maxWidth).fillMaxWidth().clip(if (cornerRadius != null) RoundedCornerShape(cornerRadius) else com.itos.coui.dialog.CouiDialogDefaults.shape).background(backgroundColor).padding(horizontal = insideMargin.width, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (customContent != null) {
                        customContent()
                    } else {
                        if (title != null) Text(title, color = titleColor, style = androidx.compose.material3.MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
                        if (summary != null) Text(summary, color = summaryColor, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 8.dp))
                        content()
                    }
                }
            }
        }
    }
}

@Composable
fun WindowBottomSheet(
    show: Boolean,
    modifier: Modifier = Modifier,
    backgroundModifier: Modifier = Modifier,
    title: String? = null,
    startAction: (@Composable () -> Unit)? = null,
    endAction: (@Composable () -> Unit)? = null,
    backgroundColor: Color = DialogDefaults.backgroundColor(),
    enableWindowDim: Boolean = true,
    cornerRadius: Dp = 24.dp,
    sheetMaxWidth: Dp = 720.dp,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = DialogDefaults.outsideMargin,
    insideMargin: DpSize = DialogDefaults.insideMargin,
    defaultWindowInsetsPadding: Boolean = true,
    dragHandleColor: Color = Color.Gray,
    showDragHandle: Boolean = false,
    handlePanel: Boolean = false,
    showInMaxHeight: Boolean = false,
    allowDismiss: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    draggable: Boolean = true,
    enablePullUp: Boolean = true,
    enableNestedScroll: Boolean = true,
    materialStroke: Boolean = false,
    content: @Composable () -> Unit,
) {
    val visible = remember { mutableStateOf(show) }
    SideEffect { visible.value = show }
    val backdrop = com.ehviewer.core.ui.component.LocalCompatCouiBackdrop.current ?: rememberCouiWindowBackdrop()
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val targetHeight = minOf(
            maxHeight,
            maxOf(240.dp, minOf(maxHeight * 0.72f, 600.dp)),
        )
        // COUI 17.0.3 大屏居中面板：窗口宽度达到 600dp 时按原生居中模式展示，窄屏保持贴底。
        val sheetPlacement = if (maxWidth >= 600.dp) CouiDialogPlacement.Center else CouiDialogPlacement.Bottom
        CouiBottomSheet(
            visible = visible,
            placement = sheetPlacement,
            onDismissRequest = {
                if (allowDismiss) {
                    visible.value = false
                    onDismissRequest?.invoke() ?: onDismissFinished?.invoke()
                }
            },
            backdrop = backdrop,
            sheetHeight = targetHeight,
            draggable = draggable,
            dismissOnClickOutside = dismissOnClickOutside,
            scrollableContent = false,
            nestedScrollEnabled = false,
            showDragHandle = showDragHandle,
            titleContent = if (title != null) {
                { Text(title) }
            } else null,
        ) {
            // 统一 16dp 水平内边距与顶部留白，内容由宿主自行滚动；BottomSheet 负责圆角、模糊材质与手势。
            // 原生 BottomSheet 只有标题工具栏会自带顶部间距，无标题内容若不吃 top padding 会直接贴住圆角边缘。
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = insideMargin.width)
                    .padding(top = 16.dp, bottom = 16.dp),
            ) {
                if (startAction != null || endAction != null) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        startAction?.invoke()
                        Spacer(Modifier.weight(1f))
                        endAction?.invoke()
                    }
                }
                content()
            }
        }
    }
}
