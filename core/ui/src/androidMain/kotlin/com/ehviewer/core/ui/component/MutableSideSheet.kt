package com.ehviewer.core.ui.component

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animate
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.AnchoredDraggableDefaults
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.anchoredHorizontalDraggable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.snapTo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.ehviewer.core.ui.util.AdaptiveBreakpoints
import com.ehviewer.core.ui.util.LocalWindowLayout
import com.ehviewer.core.ui.util.animateFloatMergeOneWayPredictiveBackAsState
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import io.github.suqi8.coui.kmp.theme.COUITheme
import com.itos.coui.sheet.BottomSheet as CouiBottomSheet
import android.util.Log as CoreLog
import com.itos.coui.menu.rememberCouiWindowBackdrop
private val SideSheetAnimationSpec = TweenSpec<Float>(durationMillis = 256)

enum class SideSheetValue {
    Closed,
    Open,
}

@Stable
class SideSheetState(
    initialValue: SideSheetValue = SideSheetValue.Closed,
) {
    internal val anchoredDraggableState = AnchoredDraggableState(
        initialValue = initialValue,
    )

    // 半屏 BottomSheet 模式下不再需要横向拖动锚点，仅保留稳定的 open/close 状态语义。
    private var openState by mutableStateOf(initialValue)

    val isOpen: Boolean
        get() = openState == SideSheetValue.Open

    val isClosed: Boolean
        get() = openState == SideSheetValue.Closed

    val currentValue: SideSheetValue
        get() = openState

    val isAnimationRunning: Boolean
        get() = false

    val targetValue: SideSheetValue
        get() = openState

    val currentOffset: Float
        get() = 0f

    internal var density: Density? by mutableStateOf(null)

    internal fun requireOffset(): Float = 0f

    suspend fun open() { openState = SideSheetValue.Open }

    suspend fun close() { openState = SideSheetValue.Closed }

    suspend fun animateTo(
        targetValue: SideSheetValue,
        animationSpec: AnimationSpec<Float> = SideSheetAnimationSpec,
        velocity: Float = anchoredDraggableState.lastVelocity,
    ) {
        anchoredDraggableState.anchoredDrag(targetValue = targetValue) { anchors, latestTarget ->
            val targetOffset = anchors.positionOf(latestTarget)
            if (!targetOffset.isNaN()) {
                var prev = if (currentOffset.isNaN()) 0f else currentOffset
                animate(prev, targetOffset, velocity, animationSpec) { value, vel ->
                    dragTo(value, vel)
                    prev = value
                }
            }
        }
    }

    suspend fun snapTo(targetValue: SideSheetValue) {
        openState = targetValue
    }

    companion object {
        // 侧板是瞬态层：restore 钳回 Closed，避免跨进程恢复 Open 导致启动即弹面板并残留全屏模糊
        val Saver = Saver<SideSheetState, SideSheetValue>(
            save = { it.currentValue },
            restore = { _ -> SideSheetState(SideSheetValue.Closed) },
        )
    }
}

typealias DrawerState2 = SideSheetState

@Composable
fun rememberSideSheetState(
    initialValue: SideSheetValue = SideSheetValue.Closed,
): SideSheetState = rememberSaveable(saver = SideSheetState.Saver) {
    SideSheetState(initialValue)
}

@Composable
fun rememberDrawerState2(
    initialValue: SideSheetValue = SideSheetValue.Closed,
): SideSheetState = rememberSideSheetState(initialValue)

private typealias Sheet = @Composable ColumnScope.(SideSheetState) -> Unit

val LocalSideSheetContainer = staticCompositionLocalOf<SnapshotStateList<Sheet>> { error("SideSheetContainer not present") }
val LocalSideSheetState = staticCompositionLocalOf<SideSheetState> { error("SideSheetState not present") }

@Composable
fun ProvideSideSheetContent(content: Sheet) {
    val container = LocalSideSheetContainer.current
    DisposableEffect(content) {
        container.add(0, content)
        onDispose { container.remove(content) }
    }
}

@Composable
fun MutableSideSheet(
    drawerState: SideSheetState,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val sheet = remember { mutableStateListOf<Sheet>() }
    val f = sheet.firstOrNull()
    // 宿主界面卸载侧板内容后必须复位：残留 Open 会让下一个无侧板界面继续套全屏模糊，
    // 也会让重新进入带侧板的界面时直接以打开态弹出快速搜索面板
    LaunchedEffect(f) {
        if (f == null && !drawerState.isClosed) {
            drawerState.snapTo(SideSheetValue.Closed)
        }
    }
    val scope = rememberCoroutineScope()
    // 在组合期读取 openState，保证 open()/close() 触发重组；SideEffect 只负责把结果同步给 BottomSheet。
    val sheetOpen = drawerState.currentValue == SideSheetValue.Open || drawerState.targetValue == SideSheetValue.Open
    val visible = remember { mutableStateOf(sheetOpen) }
    val backdrop = LocalCompatCouiBackdrop.current ?: rememberCouiWindowBackdrop()
    SideEffect { visible.value = sheetOpen }
    // 页面通过 ProvideSideSheetContent 注册半屏面板内容，必须提供容器与状态 Local；
    // 否则订阅/收藏/下载等页面首次组合会直接抛 SideSheetContainer not present。
    CompositionLocalProvider(
        LocalSideSheetContainer provides sheet,
        LocalSideSheetState provides drawerState,
    ) {
        BoxWithConstraints(modifier = modifier.fillMaxSize()) {
            // 先渲染宿主页面内容，BottomSheet 仅作为半屏浮层叠加，避免冷启动/切页时只剩浮层空壳黑屏。
            CoreLog.i("Startup", "MutableSideSheet before content")
            content()
            CoreLog.i("Startup", "MutableSideSheet after content")
            val targetHeight = minOf(maxHeight, maxOf(260.dp, minOf(maxHeight * 0.68f, 560.dp)))
            CoreLog.i("Startup", "MutableSideSheet before CouiBottomSheet")
            CouiBottomSheet(
                visible = visible,
                onDismissRequest = { scope.launch { drawerState.close() } },
                backdrop = backdrop,
                sheetHeight = targetHeight,
                draggable = enabled,
                dismissOnClickOutside = true,
                scrollableContent = false,
                showDragHandle = true,
            ) {
                if (f != null) {
                    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                        f(drawerState)
                    }
                }
            }
        }
    }
}

internal fun calculateSideSheetFraction(a: Float, b: Float, pos: Float): Float {
    val range = b - a
    if (!range.isFinite() || range == 0f || !pos.isFinite()) return 0f
    return ((pos - a) / range).coerceIn(0f, 1f)
}

@Composable
private fun Scrim(open: Boolean, onClose: () -> Unit, fraction: () -> Float, color: Color) {
    val dismiss = if (open) {
        Modifier.pointerInput(onClose) { detectTapGestures { onClose() } }
    } else {
        Modifier
    }
    Canvas(Modifier.fillMaxSize().then(dismiss)) {
        drawRect(color, alpha = fraction())
    }
}
