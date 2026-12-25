package io.github.suqi8.coui.kmp.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import com.itos.coui.menu.Menu as CouiMenu
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.menu.rememberCouiMenuAnchor
import com.itos.coui.menu.couiMenuAnchor
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as CouiText
import io.github.suqi8.coui.kmp.basic.*
import io.github.suqi8.coui.kmp.theme.COUITheme
import com.itos.coui.icons.CouiIcons

@Composable
fun OverlayDropdownMenu(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    dropdownColors: DropdownColors = DropdownDefaults.dropdownColors(),
    startAction: (@Composable () -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) = OverlayDropdownMenu(listOf(entry), title, modifier, titleColor, summary, summaryColor, dropdownColors, startAction, bottomAction, insideMargin, maxHeight, enabled, renderInRootScaffold, collapseOnSelection, onExpandedChange)

@Composable
fun OverlayDropdownMenu(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    dropdownColors: DropdownColors = DropdownDefaults.dropdownColors(),
    startAction: (@Composable () -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    val anchor = rememberCouiMenuAnchor()
    val flatItems = entries.flatMap { it.items }
    Box(modifier) {
        val current = entries.firstOrNull()?.items?.firstOrNull { it.selected }?.text ?: entries.firstOrNull()?.items?.firstOrNull()?.text
        BasicComponent(
            modifier = Modifier.couiMenuAnchor(anchor),
            title = title,
            titleColor = titleColor,
            summary = summary?.takeIf { it != current },
            summaryColor = summaryColor,
            startAction = startAction,
            insideMargin = insideMargin,
            enabled = enabled,
            endActions = {
                if (!current.isNullOrEmpty()) DropdownValueText(current)
                DropdownMenuArrowEndAction(actionColor = COUITheme.colorScheme.labelTertiary)
            },
            onClick = {
                if (enabled) {
                    anchor.open {
                        expanded = true
                        onExpandedChange?.invoke(true)
                    }
                }
            },
        )
        // COUI-Kit 原生菜单：自动使用窗口材质源与模糊阴影。
        CouiMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
                onExpandedChange?.invoke(false)
            },
            items = flatItems.mapIndexed { index, item ->
                CouiMenuItem(value = index, text = item.text, enabled = item.enabled, selected = item.selected)
            },
            onItemClick = { menuItem ->
                flatItems.getOrNull(menuItem.value)?.onClick?.invoke()
                expanded = false
                onExpandedChange?.invoke(false)
            },
            anchor = anchor,
            showSelectionCheckmark = false,
        )
    }
    if (bottomAction != null) bottomAction()
}

/** 普通可操作设置行的 COUI 原版右箭头（coui_btn_next）。 */
@Composable
fun RowScope.DropdownArrowEndAction(actionColor: Color = COUITheme.colorScheme.labelTertiary, modifier: Modifier = Modifier) {
    Icon(
        imageVector = CouiIcons.Filled.Next,
        contentDescription = null,
        tint = actionColor,
        modifier = modifier.padding(horizontal = 4.dp).size(width = 16.dp, height = 20.dp),
    )
}

/** 可拉出菜单的设置行使用 COUI 原生上下双箭头（coui_pop_up_next），颜色与普通箭头统一。 */
@Composable
fun RowScope.DropdownMenuArrowEndAction(actionColor: Color = COUITheme.colorScheme.labelTertiary, modifier: Modifier = Modifier) {
    Icon(
        imageVector = CouiIcons.Filled.Popup,
        contentDescription = null,
        tint = actionColor,
        modifier = modifier.padding(horizontal = 4.dp).size(width = 14.dp, height = 24.dp),
    )
}

/** 设置行右侧当前值：对齐 COUI 官方 demo，显示在 Popup 箭头左侧，超出两行省略。 */
@Composable
fun DropdownValueText(text: String, modifier: Modifier = Modifier) {
    CouiText(
        modifier = modifier.widthIn(max = 162.dp).padding(start = 16.dp),
        text = text,
        kind = CouiTextKind.ItemValue,
        color = COUITheme.colorScheme.labelSecondaryVariant,
        textAlign = TextAlign.End,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun WindowIconDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    dropdownColors: DropdownColors = DropdownDefaults.dropdownColors(),
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color = Color.Unspecified,
    cornerRadius: Dp = 20.dp,
    minHeight: Dp = 40.dp,
    minWidth: Dp = 40.dp,
    topBarButton: Boolean = false,
    content: @Composable () -> Unit,
) = WindowIconDropdownMenu(listOf(entry), modifier, enabled, maxHeight, dropdownColors, collapseOnSelection, onExpandedChange, backgroundColor, cornerRadius, minHeight, minWidth, topBarButton, content)

@Composable
fun WindowIconDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    dropdownColors: DropdownColors = DropdownDefaults.dropdownColors(),
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color = Color.Unspecified,
    cornerRadius: Dp = 20.dp,
    minHeight: Dp = 40.dp,
    minWidth: Dp = 40.dp,
    topBarButton: Boolean = false,
    content: @Composable () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val anchor = rememberCouiMenuAnchor()
    val flatItems = entries.flatMap { it.items }
    Box {
        if (topBarButton) {
            TopBarIconButton(
                onClick = { if (enabled) anchor.open { expanded = true; onExpandedChange?.invoke(true) } },
                modifier = modifier.couiMenuAnchor(anchor),
                enabled = enabled,
            ) { content() }
        } else {
            Box(
                modifier = modifier.defaultMinSize(minWidth, minHeight).couiMenuAnchor(anchor)
                    .then(if (backgroundColor != Color.Unspecified) Modifier.background(backgroundColor, RoundedCornerShape(cornerRadius)) else Modifier)
                    .clickable(enabled = enabled) { anchor.open { expanded = true; onExpandedChange?.invoke(true) } },
                contentAlignment = Alignment.Center,
            ) { content() }
        }
        CouiMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false; onExpandedChange?.invoke(false) },
            items = flatItems.mapIndexed { index, item ->
                CouiMenuItem(value = index, text = item.text, enabled = item.enabled, selected = item.selected)
            },
            onItemClick = { menuItem ->
                flatItems.getOrNull(menuItem.value)?.onClick?.invoke()
                expanded = false
                onExpandedChange?.invoke(false)
            },
            anchor = anchor,
            showSelectionCheckmark = false,
        )
    }
}
