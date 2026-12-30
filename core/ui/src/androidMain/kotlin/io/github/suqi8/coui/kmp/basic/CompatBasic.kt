package io.github.suqi8.coui.kmp.basic

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.MutableWindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.onConsumedWindowInsetsChanged
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator as M3LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarDuration as M3SnackbarDuration
import androidx.compose.material3.SnackbarHost as M3SnackbarHost
import androidx.compose.material3.SnackbarHostState as M3SnackbarHostState
import androidx.compose.material3.SnackbarResult as M3SnackbarResult
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ehviewer.core.ui.component.CouiMaterialEffects
import com.ehviewer.core.ui.component.LocalCompatCouiBackdrop
import com.ehviewer.core.ui.component.LocalGlassButtonBackdrop
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.backdrop.ProvideCouiBackdrop
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import com.itos.coui.button.Button as CouiButton
import com.itos.coui.button.CouiButtonColors
import com.itos.coui.button.CouiButtonDefaults
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.floatingactionbutton.CouiFabDefaults
import com.itos.coui.floatingactionbutton.Fab as CouiFab
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Item as CouiItem
import com.itos.coui.menu.rememberCouiWindowBackdrop
import com.itos.coui.search.SearchBar as CouiSearchBar
import com.itos.coui.search.rememberCouiSearchBarState
import com.itos.coui.segmentbutton.SegmentedControl
import com.itos.coui.slider.Slider as CouiSlider
import com.itos.coui.switch.Switch as CouiSwitch
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as CouiNativeText
import com.itos.coui.textfield.CouiTextFieldDefaults
import com.itos.coui.textfield.CouiUnderlinedTextFieldColors
import com.itos.coui.textfield.UnderlinedTextField as CouiUnderlinedTextField
import com.itos.coui.theme.CouiTheme as NativeCouiTheme
import com.itos.coui.theme.LocalCouiContentColor
import com.itos.coui.theme.LocalCouiTextStyle
import com.itos.coui.topappbar.CouiCollapsingAppBarDefaults
import com.itos.coui.topappbar.CouiTopAppBarDefaults
import com.itos.coui.topappbar.CouiTopAppBarScrollBehavior
import com.itos.coui.topappbar.LargeTopAppBar as CouiLargeTopAppBar
import com.itos.coui.topappbar.TopAppBar as CouiTopAppBar
import com.itos.coui.topappbar.TopAppBarButton as CouiTopAppBarButton
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.blur.rememberLayerBackdrop
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.LocalContentColor
import io.github.suqi8.coui.kmp.theme.LocalTextStyles
import io.github.suqi8.coui.kmp.theme.TextStyles

enum class CardListPosition { None, Head, Middle, Tail, HeadOrTail, Single }
val LocalCardListPosition = compositionLocalOf { CardListPosition.None }

data class BasicComponentColors(val color: Color, val disabledColor: Color) {
    fun color(enabled: Boolean) = if (enabled) color else disabledColor
}

object BasicComponentDefaults {
    val InsideMargin = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
    @Composable fun titleColor(color: Color = COUITheme.colorScheme.labelPrimary, disabledColor: Color = COUITheme.colorScheme.disabledNeutral) = BasicComponentColors(color, disabledColor)
    @Composable fun summaryColor(color: Color = COUITheme.colorScheme.labelSecondary, disabledColor: Color = COUITheme.colorScheme.disabledNeutral) = BasicComponentColors(color, disabledColor)
}

@Composable
fun BasicComponent(
    modifier: Modifier = Modifier,
    title: String? = null,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: (@Composable () -> Unit)? = null,
    endActions: (@Composable RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    cardListPosition: CardListPosition = LocalCardListPosition.current,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    role: Role? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    selected: Boolean = false,
    startBadge: Boolean = false,
    endBadgeCount: Int? = null,
    minHeight: Dp = Dp.Unspecified,
    endIcon: (@Composable () -> Unit)? = null,
) {
    // 委托 COUI-Kit 原生 Item：原生行高、点击反馈、图标槽与文字层级；minHeight 可由宿主按条目类型放宽。
    val itemModifier = if (minHeight != Dp.Unspecified) modifier.defaultMinSize(minHeight = minHeight) else modifier
    CouiItem(
        modifier = itemModifier,
        icon = startAction,
        summary = summary?.let {
            {
                CouiNativeText(text = it, kind = CouiTextKind.ItemSummary, color = summaryColor.color(enabled))
            }
        },
        trailing = {
            if (endIcon != null) endIcon()
            if (endActions != null) {
                Row(verticalAlignment = Alignment.CenterVertically, content = endActions)
            }
        },
        onClick = onClick,
        enabled = enabled,
        contentPadding = insideMargin,
        title = {
            if (title != null) CouiNativeText(text = title, kind = CouiTextKind.ItemTitle, color = titleColor.color(enabled))
        },
    )
    if (bottomAction != null) bottomAction()
}

// ---------------- Buttons ----------------
enum class ButtonMaterial { Auto, None, Material }

data class ButtonColors(val color: Color, val disabledColor: Color, val contentColor: Color, val disabledContentColor: Color)
data class TextButtonColors(val color: Color, val disabledColor: Color, val textColor: Color, val disabledTextColor: Color)

object ButtonDefaults {
    val MinWidth = 132.dp
    val MinHeight = 44.dp
    val CornerRadius: Dp = Dp.Unspecified
    val InsideMargin = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    val MinWidthSmall = 52.dp
    val MinHeightSmall = 28.dp
    val MinWidthDesc = 0.dp
    val InsideMarginDesc = PaddingValues(horizontal = 12.dp, vertical = 4.dp)

    @Composable fun buttonColors(): ButtonColors = ButtonColors(
        COUITheme.colorScheme.secondaryButton, COUITheme.colorScheme.disabledSecondaryButton,
        COUITheme.colorScheme.labelPrimary, COUITheme.colorScheme.disabledOnSecondaryButton,
    )
    @Composable fun buttonColorsPrimary(): ButtonColors = ButtonColors(
        COUITheme.colorScheme.primary, COUITheme.colorScheme.disable,
        COUITheme.colorScheme.onPrimary, COUITheme.colorScheme.disabledOnPrimaryButton,
    )
    @Composable fun buttonColors(
        color: Color = COUITheme.colorScheme.secondaryButton,
        disabledColor: Color = COUITheme.colorScheme.disabledSecondaryButton,
        contentColor: Color = COUITheme.colorScheme.labelPrimary,
        disabledContentColor: Color = COUITheme.colorScheme.disabledOnSecondaryButton,
    ) = ButtonColors(color, disabledColor, contentColor, disabledContentColor)
    @Composable fun buttonColorsPrimary(
        color: Color = COUITheme.colorScheme.primary,
        disabledColor: Color = COUITheme.colorScheme.disable,
        contentColor: Color = COUITheme.colorScheme.onPrimary,
        disabledContentColor: Color = COUITheme.colorScheme.disabledOnPrimaryButton,
    ) = ButtonColors(color, disabledColor, contentColor, disabledContentColor)
    @Composable fun textButtonColors(): TextButtonColors = TextButtonColors(
        Color.Transparent, Color.Transparent, COUITheme.colorScheme.primaryText, COUITheme.colorScheme.disabledNeutral,
    )
    @Composable fun textButtonColorsPrimary(): TextButtonColors = TextButtonColors(
        COUITheme.colorScheme.primary, COUITheme.colorScheme.disable,
        COUITheme.colorScheme.onPrimary, COUITheme.colorScheme.disabledOnPrimaryButton,
    )
    fun textStyleSmall(): TextStyle = TextStyle(fontSize = 14.sp)
}

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    pressScaleEnabled: Boolean = true,
    cornerRadius: Dp = ButtonDefaults.CornerRadius,
    minWidth: Dp = ButtonDefaults.MinWidth,
    minHeight: Dp = ButtonDefaults.MinHeight,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    insideMargin: PaddingValues = ButtonDefaults.InsideMargin,
    material: ButtonMaterial = ButtonMaterial.Auto,
    materialBackdrop: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    indication: Any? = null,
    content: @Composable RowScope.() -> Unit,
) {
    // 主/次按钮统一委托 COUI 标准 Button 样式，不再自绘配色。
    val isPrimary = colors == ButtonDefaults.buttonColorsPrimary()
    val dark = NativeCouiTheme.isDark
    val style = if (isPrimary) CouiButtonStyle.Primary else CouiButtonStyle.Secondary
    // 主按钮使用 COUI 原生主按钮配色（强调色底 + 固定白色文字），次按钮使用原生次按钮配色。
    val nativeColors = if (isPrimary) {
        CouiButtonDefaults.primaryColors(COUITheme.colorScheme.primary)
    } else {
        CouiButtonDefaults.secondaryColors(dark)
    }
    // 优先使用页面底色采样源，不再给主/次按钮铺实色底；API 34+ 走 COUI 原生背景模糊材质。
    val hostBackdrop = LocalGlassButtonBackdrop.current ?: LocalCompatCouiBackdrop.current
    val activeBackdrop = if (
        material != ButtonMaterial.None && materialBackdrop && Build.VERSION.SDK_INT >= 34
    ) {
        hostBackdrop
    } else {
        null
    }
    CouiButton(
        modifier = modifier.defaultMinSize(minWidth = minWidth, minHeight = minHeight),
        onClick = onClick,
        enabled = enabled,
        backdrop = activeBackdrop,
        dark = dark,
        style = style,
        colors = nativeColors,
        contentPadding = PaddingValues(0.dp),
    ) {
        // 将 COUI 按钮内容槽提供的原生内容色/按钮排版同步给兼容层 Text，
        // 避免深色主题读取 Material onPrimary 导致主按钮文字变暗。
        val contentColor = LocalCouiContentColor.current.takeOrElse {
            if (enabled) nativeColors.content else nativeColors.disabledContent
        }
        val buttonStyle = LocalCouiTextStyle.current
        val baseStyles = LocalTextStyles.current
        CompositionLocalProvider(
            LocalContentColor provides contentColor,
            LocalTextStyles provides baseStyles.copy(
                bodyXL = buttonStyle,
                bodyL = buttonStyle,
                buttonL = buttonStyle,
                buttonM = buttonStyle,
                buttonS = buttonStyle,
            ),
        ) {
            Row(
                modifier = Modifier.padding(insideMargin),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content,
            )
        }
    }
}

@Composable
fun TextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    pressScaleEnabled: Boolean = true,
    cornerRadius: Dp = ButtonDefaults.CornerRadius,
    minWidth: Dp = ButtonDefaults.MinWidth,
    minHeight: Dp = ButtonDefaults.MinHeight,
    colors: TextButtonColors = ButtonDefaults.textButtonColors(),
    insideMargin: PaddingValues = ButtonDefaults.InsideMargin,
    textStyle: TextStyle = COUITheme.textStyles.buttonL,
    maxLines: Int = 1,
    material: ButtonMaterial = ButtonMaterial.Auto,
    materialBackdrop: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    indication: Any? = null,
) {
    val isPrimary = colors == ButtonDefaults.textButtonColorsPrimary()
    val isTransparent = colors.color == Color.Transparent
    val dark = NativeCouiTheme.isDark
    val style = when {
        isPrimary -> CouiButtonStyle.Primary
        isTransparent -> CouiButtonStyle.Transparent
        else -> CouiButtonStyle.Secondary
    }
    val nativeColors = when (style) {
        CouiButtonStyle.Primary -> CouiButtonDefaults.primaryColors(COUITheme.colorScheme.primary)
        CouiButtonStyle.Transparent -> CouiButtonDefaults.transparentColors(dark)
        else -> CouiButtonDefaults.secondaryColors(dark)
    }
    CouiButton(
        modifier = modifier.defaultMinSize(minWidth = minWidth, minHeight = minHeight),
        onClick = onClick,
        enabled = enabled,
        dark = dark,
        style = style,
        colors = nativeColors,
        contentPadding = PaddingValues(0.dp),
    ) {
        val contentColor = LocalCouiContentColor.current.takeOrElse {
            if (enabled) nativeColors.content else nativeColors.disabledContent
        }
        val buttonStyle = LocalCouiTextStyle.current
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Box(Modifier.padding(insideMargin)) {
                Text(
                    text,
                    style = textStyle.copy(color = contentColor, fontWeight = buttonStyle.fontWeight),
                    color = contentColor,
                    maxLines = maxLines,
                )
            }
        }
    }
}

@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    holdDownState: Boolean = false,
    material: Boolean = true,
    backgroundColor: Color = Color.Unspecified,
    cornerRadius: Dp = 20.dp,
    minHeight: Dp = 40.dp,
    minWidth: Dp = 40.dp,
    redDot: Int? = null,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier.defaultMinSize(minWidth, minHeight)
            .then(if (backgroundColor != Color.Unspecified) Modifier.background(backgroundColor, RoundedCornerShape(cornerRadius)) else Modifier)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) { content() }
}

// ---------------- Card / Layout ----------------
data class CardColors(val color: Color, val contentColor: Color, val pressedColor: Color)
data class CardShadow(val size: Dp = 8.dp, val color: Color = Color.Black, val offset: Dp = 2.dp, val angle: Int = 90, val hideLeft: Boolean = false, val hideTop: Boolean = false, val hideRight: Boolean = false, val hideBottom: Boolean = false)

object CardDefaults {
    val CornerRadius = 20.dp
    val InsideMargin = PaddingValues(0.dp)
    @Composable fun defaultColors(): CardColors {
        val page = CouiPageDefaults.themeColors()
        return CardColors(page.card, page.title, page.summary.copy(alpha = .12f))
    }
}

@Composable
fun Card(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = CardDefaults.CornerRadius,
    insideMargin: PaddingValues = CardDefaults.InsideMargin,
    colors: CardColors = CardDefaults.defaultColors(),
    shadow: CardShadow? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.clip(if (cornerRadius == CardDefaults.CornerRadius) CouiPageDefaults.shape else RoundedCornerShape(cornerRadius))
            .background(colors.color).padding(insideMargin),
        content = content,
    )
}

@Composable
fun Card(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = CardDefaults.CornerRadius,
    insideMargin: PaddingValues = CardDefaults.InsideMargin,
    colors: CardColors = CardDefaults.defaultColors(),
    shadow: CardShadow? = null,
    pressFeedbackType: Any? = null,
    showIndication: Boolean = false,
    holdDownState: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.clip(if (cornerRadius == CardDefaults.CornerRadius) CouiPageDefaults.shape else RoundedCornerShape(cornerRadius))
            .background(colors.color)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(insideMargin),
        content = content,
    )
}

@Composable
fun Scaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: Any? = null,
    floatingToolbar: @Composable () -> Unit = {},
    floatingToolbarPosition: Any? = null,
    snackbarHost: @Composable () -> Unit = {},
    popupHost: @Composable () -> Unit = {},
    containerColor: Color = COUITheme.colorScheme.backgroundWithCard,
    contentWindowInsets: WindowInsets = WindowInsets.systemBars,
    content: @Composable (PaddingValues) -> Unit,
) {
    // COUI-Kit Scaffold 同构实现：正文统一录制为页面背景源，并桥接给顶栏/底栏/浮层使用，
    // 这样兼容层与原生组件共享同一份已挂载采样源，避免未挂载 backdrop 产生灰块/方块底色。
    val layerBackdrop = rememberLayerBackdrop()
    // 页面正文里的主/次按钮专用底色采样源：只录制容器底色，避免按钮内自采样。
    val buttonBackdrop = if (Build.VERSION.SDK_INT >= 34) rememberCouiBackdrop() else null
    val remainingInsets = remember(contentWindowInsets) { MutableWindowInsets(contentWindowInsets) }
    val contentPadding = remember { ScaffoldPadding() }
    val body: @Composable () -> Unit = remember(content, layerBackdrop, buttonBackdrop, containerColor) { {
        Box(Modifier.fillMaxSize().layerBackdrop(layerBackdrop)) {
            Box(
                Modifier
                    .matchParentSize()
                    .then(if (buttonBackdrop != null) Modifier.couiBackdrop(buttonBackdrop) else Modifier)
                    .background(containerColor),
            )
            CompositionLocalProvider(LocalGlassButtonBackdrop provides buttonBackdrop) {
                content(contentPadding)
            }
        }
    } }
    SubcomposeLayout(
        modifier = modifier
            .fillMaxSize()
            .onConsumedWindowInsetsChanged { remainingInsets.insets = contentWindowInsets.exclude(it) }
            .drawBehind {
                val left = remainingInsets.getLeft(this, layoutDirection).toFloat().coerceAtMost(size.width)
                val right = remainingInsets.getRight(this, layoutDirection).toFloat().coerceAtMost(size.width - left)
                drawRect(containerColor, size = Size(left, size.height))
                drawRect(containerColor, topLeft = Offset(size.width - right, 0f), size = Size(right, size.height))
            }
            .windowInsetsPadding(contentWindowInsets.only(WindowInsetsSides.Horizontal)),
    ) { constraints ->
        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val top = subcompose(ScaffoldSlot.TopBar) {
            CouiMaterialEffects(layerBackdrop) { topBar() }
        }.map { it.measure(looseConstraints) }
        val bottom = subcompose(ScaffoldSlot.BottomBar) {
            CouiMaterialEffects(layerBackdrop) {
                Column(Modifier.fillMaxWidth()) {
                    bottomBar()
                    Box(Modifier.fillMaxWidth()) { snackbarHost() }
                }
            }
        }.map { it.measure(looseConstraints) }
        val topHeight = top.maxOfOrNull { it.height } ?: 0
        val bottomHeight = bottom.maxOfOrNull { it.height } ?: 0
        contentPadding.value = PaddingValues(
            top = (if (topHeight > 0) topHeight else remainingInsets.getTop(this)).toDp(),
            bottom = (if (bottomHeight > 0) bottomHeight else remainingInsets.getBottom(this)).toDp(),
        )
        val bodyPlaceables = subcompose(ScaffoldSlot.Content, body).map { it.measure(looseConstraints) }
        val floatingEnabled = floatingActionButtonPosition == null && floatingToolbarPosition == null
        val floating = subcompose(ScaffoldSlot.FloatingAction) {
            if (floatingEnabled) CouiMaterialEffects(layerBackdrop) {
                Box(
                    Modifier.fillMaxSize().padding(contentPadding).consumeWindowInsets(contentPadding),
                    contentAlignment = Alignment.BottomEnd,
                ) {
                    Box(Modifier.padding(16.dp)) { floatingActionButton() }
                }
            }
        }.map { it.measure(looseConstraints) }
        layout(constraints.maxWidth, constraints.maxHeight) {
            bodyPlaceables.forEach { it.placeRelative(0, 0) }
            top.forEach { it.placeRelative(0, 0) }
            bottom.forEach { it.placeRelative(0, constraints.maxHeight - bottomHeight) }
            floating.forEach { it.placeRelative(0, 0) }
        }
    }
    if (!(floatingActionButtonPosition == null && floatingToolbarPosition == null)) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Box(Modifier.padding(bottom = 96.dp)) { floatingActionButton() }
        }
    }
}

private enum class ScaffoldSlot { TopBar, BottomBar, Content, FloatingAction }

private class ScaffoldPadding : PaddingValues {
    var value by mutableStateOf(PaddingValues())
    override fun calculateLeftPadding(layoutDirection: androidx.compose.ui.unit.LayoutDirection) = value.calculateLeftPadding(layoutDirection)
    override fun calculateTopPadding() = value.calculateTopPadding()
    override fun calculateRightPadding(layoutDirection: androidx.compose.ui.unit.LayoutDirection) = value.calculateRightPadding(layoutDirection)
    override fun calculateBottomPadding() = value.calculateBottomPadding()
}

/**
 * 大标题顶栏滚动时，使用原生 CouiCollapsingAppBarState.contentPadding 补偿正文顶部留白，
 * 保证标题从大标题连续收缩成小标题时正文不会跳动或被遮挡。
 */
@Composable
fun ScrollBehavior.collapsingContentPadding(padding: PaddingValues): PaddingValues {
    val native = (this as? NativeScrollBehaviorHolder)?.native ?: return padding
    val density = LocalDensity.current
    return native.state.contentPadding(padding, density)
}

/** 在页面内容底部追加额外留白，适配大 R 角手机与手势导航条。 */
@Composable
fun PaddingValues.withExtraBottomPadding(extra: Dp): PaddingValues {
    val direction = LocalLayoutDirection.current
    return PaddingValues(
        start = calculateStartPadding(direction),
        top = calculateTopPadding(),
        end = calculateEndPadding(direction),
        bottom = calculateBottomPadding() + extra,
    )
}

private class NativeScrollBehaviorHolder(
    override val state: TopAppBarState,
    val native: CouiTopAppBarScrollBehavior,
) : ScrollBehavior {
    override val isPinned: Boolean = false
    override val snapAnimationSpec: AnimationSpec<Float>? = null
    override val flingAnimationSpec: DecayAnimationSpec<Float>? = null
    override val nestedScrollConnection: NestedScrollConnection get() = native.nestedScrollConnection
}

@Composable
private fun NativeTopBarFrame(
    title: String,
    largeTitle: String,
    modifier: Modifier,
    titleColor: Color,
    largeTitleColor: Color,
    navigationIcon: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit,
    scrollBehavior: ScrollBehavior?,
    bottomContent: @Composable () -> Unit,
    largeTitleMaxLines: Int,
    largeTitleFontSize: androidx.compose.ui.unit.TextUnit,
) {
    // 页面内顶栏只使用 Scaffold/调用方提供的正文采样源；不回退窗口源，避免在窗口源录制树内自采样。
    val provided = LocalCompatCouiBackdrop.current
    val fallback = if (provided == null) rememberCouiBackdrop() else null
    val nativeBehavior = (scrollBehavior as? NativeScrollBehaviorHolder)?.native
    val density = LocalDensity.current
    // 以标题文本为键记录展开态实测高度，避免 LaunchedEffect 在首次测量后把状态重置为 0，
    // 导致顶栏一直停留在默认 110dp、三行及以上标题被裁切。
    var largeTitleMeasure by remember { mutableStateOf<Pair<String, Int>?>(null) }
    val largeTitleHeightPx = largeTitleMeasure?.takeIf { it.first == largeTitle }?.second ?: 0
    val collapsed by remember(nativeBehavior) {
        derivedStateOf { nativeBehavior != null && nativeBehavior.state.collapsedFraction >= 1f }
    }
    // 原生大标题把标题顶边固定在 expandedHeight - 56dp，标题高度超过 56dp 后就会画出顶栏边界压住正文，
    // 单纯增大 expandedHeight 会连同标题一起下移，重叠量不变。多行标题改用“空标题 + 自绘展开标题”
    // 方案：展开标题固定在 54dp 处独立排布，顶栏高度按实测行数撑开，折叠时淡出并交还原生单行标题。
    val customMultiLine = nativeBehavior != null && largeTitleMaxLines > 2
    val compactTitleStyle = if (customMultiLine) CouiTopAppBarDefaults.titleTextStyle() else TextStyle.Default
    val customTitleStyle = (if (largeTitleFontSize != androidx.compose.ui.unit.TextUnit.Unspecified) {
        compactTitleStyle.copy(
            fontSize = largeTitleFontSize,
            lineHeight = largeTitleFontSize * 1.15f,
        )
    } else {
        compactTitleStyle
    }).let { if (customMultiLine) it.copy(color = largeTitleColor) else it }
    val measuredTitle = with(density) { largeTitleHeightPx.toDp() }
    val expandedHeight = when {
        // 自定义多行标题按“顶部安全距离 + 文本实测高度 + 底部安全距离 + 余量”撑开，
        // 不能依赖受父约束的 onSizeChanged 高度，否则三行及以上标题会被默认 110dp 截断。
        customMultiLine -> maxOf(
            110.dp,
            CouiCollapsingAppBarDefaults.titleOnlyTop + measuredTitle +
                CouiCollapsingAppBarDefaults.titleBottom + 6.dp,
        )
        // 自定义字号的单行/双行标题仍按实测高度撑开顶栏
        nativeBehavior != null && largeTitleFontSize != androidx.compose.ui.unit.TextUnit.Unspecified ->
            maxOf(110.dp, 56.dp + measuredTitle + 8.dp)
        else -> 110.dp
    }
    val expandedTitleStyle = when {
        customMultiLine -> customTitleStyle
        largeTitleFontSize != androidx.compose.ui.unit.TextUnit.Unspecified -> TextStyle(fontSize = largeTitleFontSize)
        else -> TextStyle.Default
    }
    val collapsedTitleStyle = if (customMultiLine) {
        customTitleStyle
    } else if (largeTitleFontSize != androidx.compose.ui.unit.TextUnit.Unspecified) {
        TextStyle(fontSize = largeTitleFontSize)
    } else {
        TextStyle.Default
    }
    val column: @Composable (CouiBackdrop) -> Unit = { backdrop ->
        Column(Modifier.fillMaxWidth()) {
            val slot: @Composable () -> Unit = {
                BasicText(
                    title,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    style = if (customMultiLine) LocalCouiTextStyle.current.copy(color = titleColor) else LocalCouiTextStyle.current,
                )
            }
            val largeSlot: @Composable () -> Unit = {
                if (customMultiLine) {
                    // 展开态由外层覆盖标题展示，原生槽只负责折叠后的单行标题并随折叠进度淡入
                    BasicText(
                        largeTitle,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        style = LocalCouiTextStyle.current.copy(color = largeTitleColor),
                        modifier = Modifier.graphicsLayer {
                            val fraction = nativeBehavior.state.collapsedFraction
                            alpha = ((fraction - 0.45f) / 0.4f).coerceIn(0f, 1f)
                        },
                    )
                } else {
                    BasicText(
                        largeTitle,
                        maxLines = if (collapsed) 1 else largeTitleMaxLines,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        style = LocalCouiTextStyle.current,
                        onTextLayout = { layout ->
                            if (nativeBehavior != null && largeTitleHeightPx != layout.size.height) {
                                // 折叠动画过程中标题被收缩约束重排，高度会随帧变化；若此时回写 expandedHeight，
                                // 原生 updateRange 会 cancelAnimations 并重算 range，导致滚动动画掉帧、不连贯。
                                // 只在展开静止态记录自然高度，滚动中保持 expandedHeight 稳定。
                                val fraction = nativeBehavior.state.collapsedFraction
                                if (fraction <= 0f && layout.size.height > 0) {
                                    largeTitleMeasure = largeTitle to layout.size.height
                                }
                            }
                        },
                    )
                }
            }
            if (nativeBehavior != null) {
                if (customMultiLine) {
                    Box(modifier.fillMaxWidth()) {
                        CouiLargeTopAppBar(
                            modifier = Modifier.fillMaxWidth(),
                            title = largeSlot,
                            navigationIcon = navigationIcon,
                            actions = actions,
                            scrollBehavior = nativeBehavior,
                            backdrop = backdrop,
                            expandedHeight = expandedHeight,
                            expandedTitleStyle = expandedTitleStyle,
                            collapsedTitleStyle = collapsedTitleStyle,
                        )
                        Box(
                            Modifier
                                .matchParentSize()
                                .clipToBounds(),
                        ) {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .windowInsetsPadding(CouiTopAppBarDefaults.windowInsets),
                            ) {
                                BasicText(
                                    largeTitle,
                                    maxLines = largeTitleMaxLines,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                    style = customTitleStyle,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        // 必须解除高度上限，否则初始 110dp 顶栏会把三行以上标题先截断再参与测量
                                        .wrapContentHeight(unbounded = true, align = Alignment.Top)
                                        .padding(
                                            start = 24.dp,
                                            top = CouiCollapsingAppBarDefaults.titleOnlyTop,
                                            end = 16.dp,
                                            bottom = CouiCollapsingAppBarDefaults.titleBottom,
                                        )
                                        .graphicsLayer {
                                            val fraction = nativeBehavior.state.collapsedFraction
                                            val progress = (fraction / 0.5f).coerceIn(0f, 1f)
                                            alpha = 1f - progress
                                            // 随折叠向上收拢，避免固定在 54dp 后被收缩中的顶栏裁切
                                            translationY = -progress * 36.dp.toPx()
                                        },
                                    onTextLayout = { layout ->
                                        // overlay 文本宽度与行数固定，滚动折叠期间高度不变；
                                        // 始终记录自然文本高度，展开高度再叠加 titleOnlyTop / titleBottom。
                                        val height = layout.size.height
                                        if (height > 0 && largeTitleHeightPx != height) {
                                            largeTitleMeasure = largeTitle to height
                                        }
                                    },
                                )
                            }
                        }
                    }
                } else {
                    CouiLargeTopAppBar(
                        modifier = modifier,
                        title = largeSlot,
                        navigationIcon = navigationIcon,
                        actions = actions,
                        scrollBehavior = nativeBehavior,
                        backdrop = backdrop,
                        expandedHeight = expandedHeight,
                        expandedTitleStyle = expandedTitleStyle,
                        collapsedTitleStyle = collapsedTitleStyle,
                    )
                }
            } else {
                CouiTopAppBar(
                    modifier = modifier,
                    title = slot,
                    navigationIcon = navigationIcon,
                    actions = actions,
                    backdrop = backdrop,
                )
            }
            bottomContent()
        }
    }
    if (provided != null) {
        column(provided)
    } else {
        val actual = fallback!!
        ProvideCouiBackdrop(actual) {
            CompositionLocalProvider(LocalCompatCouiBackdrop provides actual) {
                column(actual)
            }
        }
    }
}

@Composable
fun TopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    color: Color = COUITheme.colorScheme.backgroundWithCard,
    titleColor: Color = COUITheme.colorScheme.labelPrimary,
    largeTitle: String = title,
    largeTitleColor: Color = titleColor,
    subtitle: String = "",
    subtitleColor: Color = COUITheme.colorScheme.labelSecondaryVariant,
    dividerColor: Color = COUITheme.colorScheme.divider,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: ScrollBehavior? = null,
    defaultWindowInsetsPadding: Boolean = true,
    showDivider: Boolean = true,
    hideSubtitleOnCollapse: Boolean = true,
    titlePadding: Dp = Dp.Unspecified,
    navigationIconPadding: Dp = Dp.Unspecified,
    actionIconPadding: Dp = Dp.Unspecified,
    expandedHeight: Dp = 64.dp,
    largeTitleFontSize: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
    largeTitleMaxLines: Int = 2,
    largeTitleBottomMargin: Dp = Dp.Unspecified,
    fadeLargeTitleOnCollapse: Boolean = false,
    glow: (@Composable BoxScope.() -> Unit)? = null,
    searchState: Any? = null,
    bottomContent: @Composable () -> Unit = {},
) {
    NativeTopBarFrame(
        title, largeTitle, modifier, titleColor, largeTitleColor, navigationIcon, actions, scrollBehavior, bottomContent,
        largeTitleMaxLines, largeTitleFontSize,
    )
}

@Composable
fun SmallTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    color: Color = COUITheme.colorScheme.backgroundWithCard,
    titleColor: Color = COUITheme.colorScheme.labelPrimary,
    subtitle: String = "",
    subtitleColor: Color = COUITheme.colorScheme.labelSecondaryVariant,
    dividerColor: Color = COUITheme.colorScheme.divider,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: ScrollBehavior? = null,
    defaultWindowInsetsPadding: Boolean = true,
    showDivider: Boolean = true,
    centerTitle: Boolean = false,
    titlePadding: Dp = Dp.Unspecified,
    navigationIconPadding: Dp = Dp.Unspecified,
    actionIconPadding: Dp = Dp.Unspecified,
    glow: (@Composable BoxScope.() -> Unit)? = null,
    bottomContent: @Composable () -> Unit = {},
) {
    TopAppBar(title = title, modifier = modifier, color = color, titleColor = titleColor, subtitle = subtitle, subtitleColor = subtitleColor, dividerColor = dividerColor, navigationIcon = navigationIcon, actions = actions, scrollBehavior = scrollBehavior, defaultWindowInsetsPadding = defaultWindowInsetsPadding, showDivider = showDivider, bottomContent = bottomContent)
}

class TopAppBarState(var heightOffset: Float = 0f, var contentOffset: Float = 0f) : Any()
interface ScrollBehavior {
    val state: TopAppBarState
    val isPinned: Boolean
    val snapAnimationSpec: AnimationSpec<Float>?
    val flingAnimationSpec: DecayAnimationSpec<Float>?
    val nestedScrollConnection: NestedScrollConnection
}
@Composable
fun COUIScrollBehavior(
    state: TopAppBarState = remember { TopAppBarState() },
    canScroll: () -> Boolean = { true },
    snapAnimationSpec: AnimationSpec<Float>? = null,
    flingAnimationSpec: DecayAnimationSpec<Float>? = null,
    followScroll: Boolean = true,
): ScrollBehavior {
    val native = CouiTopAppBarDefaults.exitUntilCollapsedScrollBehavior(canScroll = canScroll)
    return remember(state, native) { NativeScrollBehaviorHolder(state, native) }
}
@Composable fun rememberTopAppBarState(): TopAppBarState = remember { TopAppBarState() }
fun ScrollBehavior.glowScrollOffsetPx(): Float = 0f


// ---------------- TextField ----------------
enum class TextFieldMode { Line, Filled }
data class TextFieldColors(
    val labelColor: Color = Color.Gray, val borderColor: Color = Color.Gray, val unfocusedBorderColor: Color = Color.Gray,
    val errorColor: Color = Color.Red, val counterColor: Color = Color.Gray, val counterErrorColor: Color = Color.Red,
    val iconColor: Color = Color.Gray, val disabledIconColor: Color = Color.Gray, val disabledTextColor: Color = Color.Gray, val disabledBorderColor: Color = Color.Gray,
)
object TextFieldDefaults {
    val CornerRadius = 12.dp
    fun insideMargin(mode: TextFieldMode) = DpSize(12.dp, 10.dp)
    fun minHeight(mode: TextFieldMode) = 48.dp
    fun textStyle(mode: TextFieldMode) = TextStyle(fontSize = 15.sp)
    @Composable fun textFieldColors() = TextFieldColors(
        COUITheme.colorScheme.labelSecondary, COUITheme.colorScheme.primary, COUITheme.colorScheme.divider,
        COUITheme.colorScheme.error, COUITheme.colorScheme.labelSecondary, COUITheme.colorScheme.error,
        COUITheme.colorScheme.labelSecondary, COUITheme.colorScheme.disabledNeutral, COUITheme.colorScheme.disabledNeutral, COUITheme.colorScheme.divider,
    )
}

@Composable
private fun underlinedFieldColors(isError: Boolean): CouiUnderlinedTextFieldColors {
    val base = CouiTextFieldDefaults.underlinedColors()
    return if (isError) {
        base.copy(
            indicator = COUITheme.colorScheme.error,
            focusedIndicator = COUITheme.colorScheme.error,
        )
    } else {
        base
    }
}

@Composable
fun TextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    backgroundMode: TextFieldMode = TextFieldMode.Line,
    insideMargin: DpSize = TextFieldDefaults.insideMargin(backgroundMode),
    colors: TextFieldColors = TextFieldDefaults.textFieldColors(),
    cornerRadius: Dp = TextFieldDefaults.CornerRadius,
    minHeight: Dp = TextFieldDefaults.minHeight(backgroundMode),
    label: String = "",
    useLabelAsPlaceholder: Boolean = true,
    justShowFocusLine: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    maxCount: Int? = null,
    showClearButton: Boolean = false,
    showPasswordToggle: Boolean = false,
    initialPasswordVisible: Boolean = false,
    textStyle: TextStyle = TextFieldDefaults.textStyle(backgroundMode),
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    onTextLayout: (Any) -> Unit = {},
    interactionSource: MutableInteractionSource? = null,
    cursorBrush: Brush = Brush.linearGradient(listOf(Color.Blue, Color.Blue)),
) {
    val resolvedMinLines = if (singleLine) 1 else minLines.coerceAtLeast(1)
    val resolvedMaxLines = if (singleLine) 1 else maxLines.coerceAtLeast(resolvedMinLines)
    val labelText = label.takeIf { it.isNotEmpty() }
    val asPlaceholder = useLabelAsPlaceholder && labelText != null
    CouiUnderlinedTextField(
        modifier = modifier,
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        readOnly = readOnly,
        clearable = showClearButton,
        minLines = resolvedMinLines,
        maxLines = resolvedMaxLines,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        interactionSource = interactionSource,
        colors = underlinedFieldColors(isError),
        textStyle = textStyle,
        title = if (asPlaceholder) null else labelText,
        placeholder = if (asPlaceholder) labelText else null,
        counter = maxCount?.let { "${value.length}/$it" },
        counterIsError = maxCount != null && value.length > maxCount,
        leading = leadingIcon,
        trailing = trailingIcon,
    )
}

@Composable
fun TextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    backgroundMode: TextFieldMode = TextFieldMode.Line,
    insideMargin: DpSize = TextFieldDefaults.insideMargin(backgroundMode),
    colors: TextFieldColors = TextFieldDefaults.textFieldColors(),
    cornerRadius: Dp = TextFieldDefaults.CornerRadius,
    minHeight: Dp = TextFieldDefaults.minHeight(backgroundMode),
    label: String = "",
    useLabelAsPlaceholder: Boolean = true,
    justShowFocusLine: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    maxCount: Int? = null,
    showClearButton: Boolean = false,
    showPasswordToggle: Boolean = false,
    initialPasswordVisible: Boolean = false,
    textStyle: TextStyle = TextFieldDefaults.textStyle(backgroundMode),
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    onTextLayout: (Any) -> Unit = {},
    interactionSource: MutableInteractionSource? = null,
    cursorBrush: Brush = Brush.linearGradient(listOf(Color.Blue, Color.Blue)),
) {
    TextField(
        value = value.text,
        onValueChange = { onValueChange(TextFieldValue(it)) },
        modifier = modifier,
        backgroundMode = backgroundMode,
        insideMargin = insideMargin,
        colors = colors,
        cornerRadius = cornerRadius,
        minHeight = minHeight,
        label = label,
        useLabelAsPlaceholder = useLabelAsPlaceholder,
        justShowFocusLine = justShowFocusLine,
        enabled = enabled,
        readOnly = readOnly,
        isError = isError,
        maxCount = maxCount,
        showClearButton = showClearButton,
        showPasswordToggle = showPasswordToggle,
        initialPasswordVisible = initialPasswordVisible,
        textStyle = textStyle,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        visualTransformation = visualTransformation,
        onTextLayout = onTextLayout,
        interactionSource = interactionSource,
        cursorBrush = cursorBrush,
    )
}

@Composable
fun TextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: String? = null,
    placeholder: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    textStyle: TextStyle = TextStyle(fontSize = 15.sp),
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.Default,
    outputTransformation: OutputTransformation? = null,
    isError: Boolean = false,
) {
    val (resolvedMinLines, resolvedMaxLines) = when (lineLimits) {
        TextFieldLineLimits.SingleLine -> 1 to 1
        is TextFieldLineLimits.MultiLine -> {
            val min = lineLimits.minHeightInLines.coerceAtLeast(1)
            min to lineLimits.maxHeightInLines.coerceAtLeast(min)
        }
        else -> 1 to Int.MAX_VALUE
    }
    CouiUnderlinedTextField(
        modifier = modifier,
        state = state,
        enabled = enabled,
        readOnly = readOnly,
        clearable = trailingIcon == null,
        minLines = resolvedMinLines,
        maxLines = resolvedMaxLines,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        outputTransformation = outputTransformation,
        colors = underlinedFieldColors(isError),
        textStyle = textStyle,
        title = label,
        placeholder = placeholder,
        leading = leadingIcon,
        trailing = trailingIcon,
    )
}

// ---------------- Progress ----------------
data class ProgressIndicatorColors(
    val foregroundColor: Color = Color.Blue, val disabledForegroundColor: Color = Color.Gray,
    val backgroundColor: Color = Color.LightGray, val disabledBackgroundColor: Color = Color.LightGray,
    val errorColor: Color = Color.Red, val pauseIconColor: Color = Color.Black, val shadowColor: Color = Color.Transparent,
)
object ProgressIndicatorDefaults {
    val DefaultLinearProgressIndicatorHeight = 4.dp
    val DefaultInfiniteProgressIndicatorSize = 24.dp
    val DefaultInfiniteProgressIndicatorStrokeWidth = 2.5.dp
    val DefaultRotatingProgressIndicatorSize = 24.dp
    val DefaultRotatingProgressIndicatorRingDiameter = 24.dp
    val DefaultRotatingProgressIndicatorStrokeWidth = 2.5.dp
    @Composable fun progressIndicatorColors() = ProgressIndicatorColors(
        COUITheme.colorScheme.primary, COUITheme.colorScheme.disabledNeutral,
        COUITheme.colorScheme.container12, COUITheme.colorScheme.container8,
    )
    @Composable fun rotatingProgressIndicatorColor() = COUITheme.colorScheme.primary
    @Composable fun infiniteProgressIndicatorColor() = COUITheme.colorScheme.primary
    @Composable fun circularProgressIndicatorColors() = progressIndicatorColors()
}

@Composable
fun LinearProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    enabled: Boolean = true,
    colors: ProgressIndicatorColors = ProgressIndicatorDefaults.progressIndicatorColors(),
    height: Dp = ProgressIndicatorDefaults.DefaultLinearProgressIndicatorHeight,
) {
    if (progress != null) M3LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = modifier.height(height), color = colors.foregroundColor, trackColor = colors.backgroundColor)
    else M3LinearProgressIndicator(modifier = modifier.height(height), color = colors.foregroundColor, trackColor = colors.backgroundColor)
}

@Composable
fun InfiniteProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = COUITheme.colorScheme.primary,
    size: Dp = ProgressIndicatorDefaults.DefaultInfiniteProgressIndicatorSize,
    strokeWidth: Dp = ProgressIndicatorDefaults.DefaultInfiniteProgressIndicatorStrokeWidth,
) { CircularProgressIndicator(modifier = modifier.size(size), color = color, strokeWidth = strokeWidth) }

// ---------------- Snackbar ----------------
enum class SnackbarResult { Dismissed, ActionPerformed }
enum class SnackbarDuration { Short, Long, Indefinite }
class SnackbarHostState {
    internal val delegate = M3SnackbarHostState()
    suspend fun showSnackbar(message: String, actionLabel: String? = null, withDismissAction: Boolean = false, duration: SnackbarDuration = SnackbarDuration.Short): SnackbarResult {
        val d = when (duration) { SnackbarDuration.Short -> M3SnackbarDuration.Short; SnackbarDuration.Long -> M3SnackbarDuration.Long; SnackbarDuration.Indefinite -> M3SnackbarDuration.Indefinite }
        val r = delegate.showSnackbar(message, actionLabel, withDismissAction, d)
        return if (r == M3SnackbarResult.ActionPerformed) SnackbarResult.ActionPerformed else SnackbarResult.Dismissed
    }
}
@Composable
fun SnackbarHost(state: SnackbarHostState, modifier: Modifier = Modifier, canSwipeToDismiss: Boolean = true, content: (@Composable (Any) -> Unit)? = null) {
    M3SnackbarHost(hostState = state.delegate, modifier = modifier)
}

// ---------------- Switch / Slider ----------------
@Composable
fun Switch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier = Modifier, colors: Any? = null, enabled: Boolean = true, isLoading: Boolean = false) {
    CouiSwitch(modifier = modifier, checked = checked, onCheckedChange = onCheckedChange, enabled = enabled && !isLoading, loading = isLoading)
}

@Composable
fun Slider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    reverseDirection: Boolean = false,
    startFromMiddle: Boolean = false,
    height: Dp = 48.dp,
    colors: Any? = null,
    hapticEffect: Any? = null,
    showKeyPoints: Boolean = true,
    keyPoints: List<Float>? = null,
    magnetThreshold: Float = 0.02f,
    material: Boolean = true,
) {
    CouiSlider(modifier = modifier.heightIn(min = height), value = value, onValueChange = onValueChange, valueRange = valueRange, steps = steps, showTickMarks = showKeyPoints, enabled = enabled, onValueChangeFinished = { onValueChangeFinished?.invoke() })
}

// ---------------- PullToRefresh ----------------
class PullToRefreshState
@Composable fun rememberPullToRefreshState(): PullToRefreshState = remember { PullToRefreshState() }
@Composable
fun PullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    pullToRefreshState: PullToRefreshState = rememberPullToRefreshState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    topAppBarScrollBehavior: ScrollBehavior? = null,
    color: Color = COUITheme.colorScheme.primary,
    circleSize: Dp = 24.dp,
    refreshTexts: List<String> = emptyList(),
    refreshTextStyle: TextStyle = TextStyle.Default,
    content: @Composable () -> Unit,
) {
    Box(modifier.fillMaxSize().pointerInput(isRefreshing) {
        var total = 0f
        detectVerticalDragGestures(onDragEnd = { if (total > 120f && !isRefreshing) onRefresh(); total = 0f }, onVerticalDrag = { _, dragAmount -> total += dragAmount })
    }) {
        content()
        if (isRefreshing) CircularProgressIndicator(Modifier.align(Alignment.TopCenter).padding(top = 24.dp).size(circleSize), color = color)
    }
}

// ---------------- Dropdown types ----------------
data class DropdownColors(
    val contentColor: Color, val summaryColor: Color, val containerColor: Color, val selectedContentColor: Color,
    val selectedSummaryColor: Color, val selectedContainerColor: Color, val selectedIndicatorColor: Color,
    val disabledContentColor: Color = contentColor, val alertContentColor: Color = contentColor,
    val headerColor: Color = summaryColor, val submenuIndicatorColor: Color = disabledContentColor,
)
data class DropdownEntry(val items: List<DropdownItem>, val enabled: Boolean = true, val title: String? = null, val horizontal: Boolean = false)
data class DropdownItem(
    val text: String,
    val enabled: Boolean = true,
    val selected: Boolean = false,
    val onClick: (() -> Unit)? = null,
    val icon: (@Composable (Modifier) -> Unit)? = null,
    val summary: String? = null,
    val children: List<DropdownItem>? = null,
    val hint: (@Composable () -> Unit)? = null,
    val alert: Boolean = false,
    val stateIcon: ImageVector? = null,
    val dismissOnClick: Boolean? = null,
    val leadingContent: (@Composable () -> Unit)? = null,
    val trailingContent: (@Composable () -> Unit)? = null,
)
object DropdownDefaults {
    val PopupGroupDividerColor = Color(0x1F000000)
    @Composable fun dropdownColors() = DropdownColors(
        COUITheme.colorScheme.labelPrimary, COUITheme.colorScheme.labelSecondary, COUITheme.colorScheme.surface,
        COUITheme.colorScheme.primaryText, COUITheme.colorScheme.labelSecondary, COUITheme.colorScheme.container12,
        COUITheme.colorScheme.primary,
    )
}

// ---------------- Navigation / Badge / Search stubs ----------------
@Composable
fun BadgeBox(badge: @Composable () -> Unit, modifier: Modifier = Modifier, overhang: Dp = 4.dp, content: @Composable () -> Unit) {
    Box(modifier) { content(); Box(Modifier.align(Alignment.TopEnd)) { badge() } }
}

@Composable
fun FloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    visible: Boolean = true,
    material: Boolean = true,
    hapticFeedbackEnabled: Boolean = true,
    shape: Shape = CircleShape,
    containerColor: Color = COUITheme.colorScheme.primary,
    disabledContainerColor: Color = COUITheme.colorScheme.disabledNeutral,
    contentColor: Color = COUITheme.colorScheme.onPrimary,
    shadowElevation: Dp = 4.dp,
    shadowColor: Color = Color.Black.copy(alpha = .2f),
    minWidth: Dp = 56.dp,
    minHeight: Dp = 56.dp,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    if (!visible) return
    val provided = LocalCompatCouiBackdrop.current
    if (android.os.Build.VERSION.SDK_INT >= 34 && provided != null) {
        val dark = NativeCouiTheme.isDark
        // 显式使用 COUI 原生 FAB 模糊材质（blurRadius=10f + 主题强调色叠层 + 轮廓光/投影）。
        val fabMaterial = CouiFabDefaults.material(
            color = containerColor.copy(alpha = if (dark) 230f / 255f else 229f / 255f),
            dark = dark,
        )
        CouiFab(
            modifier = modifier.size(56.dp),
            backdrop = provided,
            onClick = onClick,
            dark = dark,
            material = fabMaterial,
            contentColor = contentColor,
        ) { Box(contentAlignment = Alignment.Center) { content() } }
    } else {
        // 无独立页面采样源时退回 COUI 原生胶囊按钮：等宽高自动成正圆，避免未挂载背景源产生方形材质底。
        CouiButton(
            modifier = modifier.defaultMinSize(minWidth, minHeight),
            onClick = onClick, enabled = enabled,
            colors = CouiButtonColors(containerColor, contentColor, disabledContainerColor, contentColor.copy(alpha = .5f)),
            contentPadding = PaddingValues(0.dp),
        ) { Box(contentAlignment = Alignment.Center) { content() } }
    }
}

data class FloatingNavigationBarColors(
    val selectedColor: Color,
    val unselectedColor: Color,
    val disabledColor: Color,
)

object FloatingNavigationBarDefaults {
    val CornerRadius: Dp = 24.dp
    val HorizontalOutSidePadding: Dp = 16.dp
    val ShadowElevation: Dp = 4.dp

    @Composable
    fun color(): Color = COUITheme.colorScheme.backgroundWithCard

    @Composable
    fun itemColors(): FloatingNavigationBarColors = FloatingNavigationBarColors(
        selectedColor = COUITheme.colorScheme.labelPrimary,
        unselectedColor = COUITheme.colorScheme.labelSecondary,
        disabledColor = COUITheme.colorScheme.disabledNeutral,
    )
}

@Composable
fun FloatingNavigationBar(
    modifier: Modifier = Modifier,
    backgroundModifier: Modifier = Modifier,
    visible: Boolean = true,
    expansionVisible: Boolean = true,
    materialEffect: Boolean = true,
    showDivider: Boolean = false,
    defaultWindowInsetsPadding: Boolean = true,
    color: Color = FloatingNavigationBarDefaults.color(),
    cornerRadius: Dp = FloatingNavigationBarDefaults.CornerRadius,
    horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    horizontalOutSidePadding: Dp = FloatingNavigationBarDefaults.HorizontalOutSidePadding,
    shadowElevation: Dp = FloatingNavigationBarDefaults.ShadowElevation,
    expansion: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    if (visible) Row(
        modifier = modifier.padding(horizontal = horizontalOutSidePadding).clip(RoundedCornerShape(cornerRadius)).background(color).padding(horizontal = 8.dp, vertical = 6.dp).then(if (defaultWindowInsetsPadding) Modifier.navigationBarsPadding() else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) { expansion?.invoke(); content() }
}
@Composable
fun FloatingNavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    selectedIcon: ImageVector = icon,
    enabled: Boolean = true,
    largeIcon: Boolean = false,
    badge: Int? = null,
    colors: FloatingNavigationBarColors = FloatingNavigationBarDefaults.itemColors(),
) {
    val tint = if (!enabled) colors.disabledColor else if (selected) colors.selectedColor else colors.unselectedColor
    Column(modifier.clickable(enabled = enabled, role = Role.Tab, onClick = onClick).padding(horizontal = 14.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(if (selected) selectedIcon else icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
        if (label.isNotEmpty()) Text(label, style = COUITheme.textStyles.caption, color = tint, maxLines = 1)
    }
}

@Composable
fun NavigationRail(modifier: Modifier = Modifier, header: (@Composable ColumnScope.() -> Unit)? = null, color: Color = COUITheme.colorScheme.backgroundWithCard, showDivider: Boolean = true, defaultWindowInsetsPadding: Boolean = true, minWidth: Dp = 80.dp, mode: Any? = null, content: @Composable () -> Unit) {
    Column(modifier.widthIn(min = minWidth).background(color).padding(8.dp)) { header?.invoke(this); content() }
}

// ---------------- SearchBar compatible wrappers ----------------
enum class SearchBarType { Instant, NonInstant }
data class SearchBarColors(
    val backgroundColor: Color, val labelColor: Color, val disabledLabelColor: Color, val iconColor: Color,
    val disabledIconColor: Color, val clearIconColor: Color, val cancelTextColor: Color, val disabledCancelTextColor: Color,
)
object SearchBarDefaults {
    val InputFieldMinHeight: Dp = 48.dp
    val InsideMargin = DpSize(12.dp, 8.dp)
    @Composable fun searchBarColors() = SearchBarColors(
        COUITheme.colorScheme.surface, COUITheme.colorScheme.labelSecondary, COUITheme.colorScheme.disabledNeutral,
        COUITheme.colorScheme.labelSecondary, COUITheme.colorScheme.disabledNeutral, COUITheme.colorScheme.labelSecondary,
        COUITheme.colorScheme.primaryText, COUITheme.colorScheme.disabledNeutral,
    )
}
@Composable
fun SearchBar(
    inputField: @Composable () -> Unit,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    insideMargin: DpSize = SearchBarDefaults.InsideMargin,
    expanded: Boolean = false,
    type: SearchBarType = SearchBarType.Instant,
    navigationButton: (@Composable () -> Unit)? = null,
    outerPrimaryButton: (@Composable () -> Unit)? = null,
    outerSecondaryButton: (@Composable () -> Unit)? = null,
    outsideEndAction: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
            navigationButton?.invoke()
            Box(Modifier.weight(1f)) { inputField() }
            outerPrimaryButton?.invoke()
            outerSecondaryButton?.invoke()
            outsideEndAction?.invoke()
        }
        // 折叠态不挂载建议/标签结果层，避免挡住页面正文；展开/收起用淡入与轻微下滑过渡，
        // 与原生搜索胶囊自身的宽度/取消按钮弹簧动画同步，避免整层瞬切造成跳变。
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(180, delayMillis = 80)) + slideInVertically(tween(200, delayMillis = 80)) { -it / 14 },
            exit = fadeOut(tween(110)),
        ) {
            Column(Modifier.fillMaxWidth().fillMaxSize()) { content() }
        }
    }
}
@Composable
fun InputField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "",
    enabled: Boolean = true,
    material: Boolean = true,
    textStyle: TextStyle? = null,
    colors: SearchBarColors = SearchBarDefaults.searchBarColors(),
    collapsePercent: Float = 1f,
    leadingIcon: (@Composable () -> Unit)? = null,
    innerPrimaryButton: (@Composable () -> Unit)? = null,
    innerSecondaryButton: (@Composable () -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
    hints: List<String> = emptyList(),
    hintRepeatCount: Int = Int.MAX_VALUE,
    onHintChange: ((Int) -> Unit)? = null,
) {
    // 使用 COUI-Kit 原生搜索胶囊：折叠态为玻璃搜索栏，展开态含取消胶囊与清除按钮。
    val state = rememberCouiSearchBarState(expanded)
    val provided = LocalCompatCouiBackdrop.current
    val backdrop = provided ?: rememberCouiBackdrop()
    Box(modifier.fillMaxWidth()) {
        if (provided == null) {
            Box(Modifier.matchParentSize().background(COUITheme.colorScheme.cardBackground).couiBackdrop(backdrop))
        }
        CouiSearchBar(
            modifier = Modifier.fillMaxWidth(),
            state = state,
            query = query,
            onQueryChange = onQueryChange,
            onExpandedChange = onExpandedChange,
            placeholder = label,
            cancelText = stringResource(android.R.string.cancel),
            clearDescription = "清除",
            backdrop = backdrop,
            enabled = enabled,
            onSearch = {
                onSearch(query)
                onExpandedChange(false)
            },
        )
    }
}

@Composable
fun CancelButton(onClick: () -> Unit, modifier: Modifier = Modifier, text: String = "Cancel", enabled: Boolean = true, material: Boolean = true, colors: SearchBarColors = SearchBarDefaults.searchBarColors()) {
    TextButton(text = text, onClick = onClick, modifier = modifier, enabled = enabled, minWidth = 60.dp, minHeight = 40.dp, insideMargin = PaddingValues(horizontal = 8.dp, vertical = 4.dp), colors = TextButtonColors(Color.Transparent, Color.Transparent, colors.cancelTextColor, colors.disabledCancelTextColor))
}
@Composable
fun TabRowWithContour(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    SegmentedControl(
        modifier = modifier.fillMaxWidth(),
        labels = tabs,
        selectedIndex = selectedTabIndex.coerceIn(0, (tabs.lastIndex).coerceAtLeast(0)),
        onSelected = onTabSelected,
    )
}


/** 搜索栏右侧、顶栏操作等独立图标按钮：统一委托 COUI 原生 TopAppBarButton 玻璃圆形材质。 */
@Composable
fun TopBarIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val provided = LocalCompatCouiBackdrop.current
    if (android.os.Build.VERSION.SDK_INT >= 34) {
        if (provided != null) {
            CouiTopAppBarButton(
                modifier = modifier,
                onClick = onClick,
                enabled = enabled,
                backdrop = provided,
            ) { content() }
        } else {
            // 独立于 Scaffold/顶栏作用域时（侧边面板、弹窗、查看器菜单等），原生无参重载会要求
            // LocalCouiToolbarBackdrop/LocalCouiBackdrop，缺失即抛 IllegalStateException。
            // 与 NativeTopBarFrame 保持一致：页面未提供采样源时自建兜底源并显式传入。
            val fallback = rememberCouiBackdrop()
            ProvideCouiBackdrop(fallback) {
                CouiTopAppBarButton(
                    modifier = modifier,
                    onClick = onClick,
                    enabled = enabled,
                    backdrop = fallback,
                ) { content() }
            }
        }
    } else {
        IconButton(onClick = onClick, modifier = modifier, enabled = enabled) { content() }
    }
}
