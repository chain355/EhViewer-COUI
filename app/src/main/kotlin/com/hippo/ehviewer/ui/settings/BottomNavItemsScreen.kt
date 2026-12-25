package com.hippo.ehviewer.ui.settings

import com.itos.coui.layout.Group
import com.itos.coui.layout.Divider
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.component.BlurredBar
import com.ehviewer.core.ui.component.SquircleShape
import com.ehviewer.core.ui.component.UiIcon
import com.ehviewer.core.ui.component.UiIconRenderer
import com.ehviewer.core.ui.component.blurBackdropSource
import com.ehviewer.core.ui.component.rememberBlurBackdrop
import com.ehviewer.core.ui.icons.EhIcons
import com.ehviewer.core.ui.icons.filled.FormatListNumbered
import com.ehviewer.core.ui.icons.filled.Home
import com.ehviewer.core.ui.icons.filled.Subscriptions
import com.ehviewer.core.ui.icons.filled.Whatshot
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.collectAsState
import com.hippo.ehviewer.ui.MainNavConfig
import com.hippo.ehviewer.ui.MainNavItem
import com.hippo.ehviewer.ui.MainNavItems
import com.hippo.ehviewer.ui.Screen
import com.hippo.ehviewer.ui.main.NavigationIcon
import com.hippo.ehviewer.ui.titleRes
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlin.math.roundToInt
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.collapsingContentPadding
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.Switch
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Download
import io.github.suqi8.coui.kmp.icon.extended.Favorites
import io.github.suqi8.coui.kmp.icon.extended.Recent
import io.github.suqi8.coui.kmp.icon.extended.Settings
import io.github.suqi8.coui.kmp.theme.COUITheme
import com.itos.coui.layout.CouiPageDefaults

internal fun MainNavItem.icon(): UiIcon = when (this) {
    MainNavItem.Home -> UiIcon.Vector(EhIcons.Default.Home)
    MainNavItem.Subscription -> UiIcon.Vector(EhIcons.Default.Subscriptions)
    MainNavItem.Whatshot -> UiIcon.Vector(EhIcons.Default.Whatshot)
    MainNavItem.Toplist -> UiIcon.Vector(EhIcons.Default.FormatListNumbered)
    MainNavItem.Favorites -> UiIcon.Symbol(COUIIcons.Favorites)
    MainNavItem.History -> UiIcon.Symbol(COUIIcons.Recent)
    MainNavItem.Downloads -> UiIcon.Symbol(COUIIcons.Download)
    MainNavItem.Settings -> UiIcon.Symbol(COUIIcons.Settings)
}

// 底栏导航项自定义页：点击行切换显隐、拖拽 ≡ 排序，配置驱动移动端底栏渲染。
// Settings 项不允许隐藏：移动端没有其他设置入口，藏掉会连本页一起锁死。
@Destination<RootGraph>
@Composable
fun AnimatedVisibilityScope.BottomNavItemsScreen(navigator: DestinationsNavigator) = Screen(navigator) {
    val scrollBehavior = COUIScrollBehavior()
    val backdrop = rememberBlurBackdrop()
    val raw by Settings.bottomNavItems.collectAsState()
    val config = remember(raw) { MainNavItems.decode(raw) }
    val rowHeight = 56.dp
    val rowHeightPx = with(LocalDensity.current) { rowHeight.toPx() }
    var draggingIndex by remember { mutableStateOf<Int?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }

    fun persist(next: MainNavConfig) {
        Settings.bottomNavItems.value = MainNavItems.encode(next)
    }

    val pageBackground = CouiPageDefaults.themeColors().background
    Scaffold(
        containerColor = pageBackground,
        modifier = Modifier.fillMaxSize(),
        topBar = {
            BlurredBar(
                backdrop = backdrop,
                scrollBehavior = scrollBehavior,
            ) {
                TopAppBar(
                    title = stringResource(id = R.string.desktop_nav_items_title),
                    navigationIcon = { NavigationIcon() },
                    scrollBehavior = scrollBehavior,
                    color = if (backdrop != null) Color.Transparent else pageBackground,
                )
            }
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                // padding 必须位于滚动修饰符之后：作为滚动内容的内边距，内容才能滚入顶栏下方供毛玻璃采样
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(rememberScrollState())
                .padding(scrollBehavior.collapsingContentPadding(paddingValues))
                .padding(bottom = 32.dp),
        ) {
            Group{
                config.order.forEachIndexed { index, item ->
                    if (index > 0) Divider()
                    val isDragging = draggingIndex == index
                    NavItemConfigRow(
                        item = item,
                        visible = item !in config.hidden,
                        dragging = isDragging,
                        rowHeight = rowHeight,
                        onToggle = {
                            if (item != MainNavItem.Settings) {
                                persist(MainNavItems.toggleHidden(config, item))
                            }
                        },
                        onDragStart = {
                            draggingIndex = index
                            dragOffset = 0f
                        },
                        onDrag = { dragOffset += it },
                        onDragEnd = {
                            val target = (index + (dragOffset / rowHeightPx).roundToInt())
                                .coerceIn(0, config.order.lastIndex)
                            persist(MainNavItems.move(config, item, target))
                            draggingIndex = null
                            dragOffset = 0f
                        },
                        onDragCancel = {
                            draggingIndex = null
                            dragOffset = 0f
                        },
                        modifier = Modifier
                            .zIndex(if (isDragging) 1f else 0f)
                            .graphicsLayer {
                                translationY = if (isDragging) dragOffset else 0f
                                scaleX = if (isDragging) 1.02f else 1f
                                scaleY = if (isDragging) 1.02f else 1f
                            },
                    )
                }
            }
            Text(
                text = stringResource(id = R.string.desktop_nav_items_hint),
                color = COUITheme.colorScheme.labelSecondaryVariant,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
            )
            Button(
                onClick = { persist(MainNavItems.defaultConfig()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    text = stringResource(id = R.string.desktop_nav_items_reset),
                    style = COUITheme.textStyles.buttonL,
                )
            }
        }
    }
}

// 单条导航项配置行：拖拽手柄（≡）+ 图标 + 标题 + 显隐标识（✓/○）。点击行切换显隐，手柄承载拖拽排序。
@Composable
private fun NavItemConfigRow(
    item: MainNavItem,
    visible: Boolean,
    dragging: Boolean,
    rowHeight: Dp,
    onToggle: () -> Unit,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    // pointerInput 只在 item 变化时重建，回调必须走 rememberUpdatedState 才能拿到当前 index/config/dragOffset，
    // 否则一次排序后继续拖动会按旧 index 计算落点。
    val currentOnToggle by rememberUpdatedState(onToggle)
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val currentOnDragCancel by rememberUpdatedState(onDragCancel)
    val background = if (dragging) {
        COUITheme.colorScheme.primary.copy(alpha = 0.16f)
    } else {
        Color.Transparent
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(rowHeight)
            .clip(SquircleShape(8.dp))
            .background(background)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Switch,
                onClick = { currentOnToggle() },
            )
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // 拖拽手柄：仅此处消费拖拽手势，避免与整行点击切换显隐冲突
        Box(
            modifier = Modifier
                .width(28.dp)
                .height(rowHeight)
                .pointerInput(item) {
                    detectDragGestures(
                        onDragStart = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                            currentOnDragStart()
                        },
                        onDragEnd = { currentOnDragEnd() },
                        onDragCancel = { currentOnDragCancel() },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            currentOnDrag(dragAmount.y)
                        },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "≡",
                color = COUITheme.colorScheme.labelSecondaryVariant,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        UiIconRenderer(
            icon = item.icon(),
            contentDescription = null,
            tint = if (visible) COUITheme.colorScheme.labelPrimary else COUITheme.colorScheme.labelSecondaryVariant,
            modifier = Modifier.width(24.dp),
        )
        Text(
            text = stringResource(id = item.titleRes),
            color = if (visible) COUITheme.colorScheme.labelPrimary else COUITheme.colorScheme.labelSecondaryVariant,
            fontSize = 15.sp,
            modifier = Modifier.weight(1f),
        )
        // 显隐状态交给 Miuix Switch，不再自绘 ✓/○ 徽标；行点击与开关点击都走同一个回调
        Switch(
            checked = visible,
            onCheckedChange = { onToggle() },
        )
    }
}
