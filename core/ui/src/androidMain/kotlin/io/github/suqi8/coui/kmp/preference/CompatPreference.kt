package io.github.suqi8.coui.kmp.preference

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import com.itos.coui.menu.Menu as CouiMenu
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.menu.rememberCouiMenuAnchor
import com.itos.coui.menu.couiMenuAnchor
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.*
import io.github.suqi8.coui.kmp.menu.DropdownArrowEndAction
import io.github.suqi8.coui.kmp.menu.DropdownMenuArrowEndAction
import io.github.suqi8.coui.kmp.menu.DropdownValueText
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun ArrowPreference(
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: (@Composable () -> Unit)? = null,
    endActions: @Composable RowScope.() -> Unit = {},
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    cardListPosition: CardListPosition = LocalCardListPosition.current,
    onClick: (() -> Unit)? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    selected: Boolean = false,
    startBadge: Boolean = false,
    endBadgeCount: Int? = null,
    endIcon: (@Composable () -> Unit)? = null,
) {
    BasicComponent(
        modifier = modifier, title = title, titleColor = titleColor, summary = summary, summaryColor = summaryColor,
        startAction = startAction, endActions = {
            endActions()
            DropdownArrowEndAction(actionColor = COUITheme.colorScheme.labelTertiary)
        },
        bottomAction = bottomAction, insideMargin = insideMargin, cardListPosition = cardListPosition,
        onClick = onClick, holdDownState = holdDownState, enabled = enabled, selected = selected,
        startBadge = startBadge, endBadgeCount = endBadgeCount, endIcon = endIcon,
    )
}

@Composable
fun SwitchPreference(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: (@Composable () -> Unit)? = null,
    endActions: @Composable RowScope.() -> Unit = {},
    bottomAction: (@Composable () -> Unit)? = null,
    switchColors: Any? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    cardListPosition: CardListPosition = LocalCardListPosition.current,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
) {
    // 无说明文本的开关项按 COUI 标准走紧凑行高，与带说明/带箭头的设置行形成自然错落，不再强撑统一高度。
    val compact = summary.isNullOrBlank()
    val effectiveInsideMargin = if (compact && insideMargin == BasicComponentDefaults.InsideMargin) {
        PaddingValues(horizontal = 16.dp, vertical = 6.dp)
    } else insideMargin
    BasicComponent(
        modifier = modifier, title = title, titleColor = titleColor, summary = summary, summaryColor = summaryColor,
        startAction = startAction, endActions = {
            endActions()
            Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
        },
        bottomAction = bottomAction, insideMargin = effectiveInsideMargin, cardListPosition = cardListPosition,
        onClick = { if (enabled) onCheckedChange(!checked) },
        enabled = enabled, holdDownState = holdDownState,
        minHeight = if (compact) 40.dp else Dp.Unspecified,
    )
}

@Composable
fun SliderPreference(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: (@Composable () -> Unit)? = null,
    valueText: String? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    reverseDirection: Boolean = false,
    sliderHeight: Dp = 48.dp,
    sliderColors: Any? = null,
    hapticEffect: Any? = null,
    showKeyPoints: Boolean = true,
    keyPoints: List<Float>? = null,
    magnetThreshold: Float = 0.02f,
    material: Boolean = true,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    cardListPosition: CardListPosition = LocalCardListPosition.current,
) {
    Column(modifier.fillMaxWidth().padding(insideMargin)) {
        if (title != null || valueText != null) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (startAction != null) { startAction(); Spacer(Modifier.width(12.dp)) }
                if (title != null) Text(title, modifier = Modifier.weight(1f), style = COUITheme.textStyles.bodyXL, color = titleColor.color(enabled))
                if (valueText != null) Text(valueText, style = COUITheme.textStyles.bodyM, color = COUITheme.colorScheme.labelSecondary)
                endActions?.invoke(this)
            }
        }
        if (summary != null) Text(summary, style = COUITheme.textStyles.bodyS, color = summaryColor.color(enabled), modifier = Modifier.padding(top = 2.dp))
        Slider(value = value, onValueChange = onValueChange, modifier = Modifier.fillMaxWidth(), enabled = enabled, valueRange = valueRange, steps = steps, onValueChangeFinished = onValueChangeFinished, reverseDirection = reverseDirection, height = sliderHeight, showKeyPoints = showKeyPoints, keyPoints = keyPoints, material = material)
    }
    if (bottomAction != null) bottomAction()
}

@Composable
fun RangeSliderPreference(
    value: ClosedFloatingPointRange<Float>, onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier, title: String? = null, titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null, summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: (@Composable () -> Unit)? = null, valueText: String? = null, endActions: (@Composable (RowScope.() -> Unit))? = null,
    bottomAction: (@Composable () -> Unit)? = null, onClick: (() -> Unit)? = null, holdDownState: Boolean = false, enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f, steps: Int = 0, onValueChangeFinished: (() -> Unit)? = null,
    sliderHeight: Dp = 48.dp, sliderColors: Any? = null, hapticEffect: Any? = null, showKeyPoints: Boolean = false,
    keyPoints: List<Float>? = null, magnetThreshold: Float = 0.02f, insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    cardListPosition: CardListPosition = LocalCardListPosition.current,
) {
    if (title != null) Text(title, modifier = Modifier.padding(insideMargin), style = COUITheme.textStyles.bodyXL, color = titleColor.color(enabled))
    if (summary != null) Text(summary, style = COUITheme.textStyles.bodyS, color = summaryColor.color(enabled))
    if (bottomAction != null) bottomAction()
}

@Composable
private fun DropdownPreferenceImpl(
    items: List<String>, selectedIndex: Int, title: String, modifier: Modifier,
    titleColor: BasicComponentColors, summary: String?, summaryColor: BasicComponentColors,
    startAction: (@Composable () -> Unit)?, bottomAction: (@Composable () -> Unit)?,
    insideMargin: PaddingValues, maxHeight: Dp?, enabled: Boolean, showValue: Boolean,
    onExpandedChange: ((Boolean) -> Unit)?, onSelectedIndexChange: ((Int) -> Unit)?,
) {
    var expanded by remember { mutableStateOf(false) }
    val anchor = rememberCouiMenuAnchor()
    Box(modifier) {
        val current = if (showValue) items.getOrNull(selectedIndex) else null
        BasicComponent(
            modifier = Modifier.couiMenuAnchor(anchor),
            title = title, titleColor = titleColor, summary = summary,
            summaryColor = summaryColor, startAction = startAction, insideMargin = insideMargin, enabled = enabled,
            endActions = {
                if (!current.isNullOrEmpty()) DropdownValueText(current)
                DropdownMenuArrowEndAction(actionColor = COUITheme.colorScheme.labelTertiary)
            },
            onClick = { if (enabled) { anchor.open { expanded = true; onExpandedChange?.invoke(true) } } },
        )
        // 原生 COUI 菜单：模糊材质由根部 ProvideCouiMenuBackdrop 的窗口采样源提供。
        CouiMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false; onExpandedChange?.invoke(false) },
            items = items.mapIndexed { index, item ->
                CouiMenuItem(value = index, text = item, selected = index == selectedIndex)
            },
            onItemClick = { menuItem ->
                onSelectedIndexChange?.invoke(menuItem.value)
                expanded = false
                onExpandedChange?.invoke(false)
            },
            anchor = anchor,
            showSelectionCheckmark = false,
        )
    }
    if (bottomAction != null) bottomAction()
}

@Composable
fun OverlayDropdownPreference(
    items: List<String>, selectedIndex: Int, title: String, modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(), summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(), dropdownColors: DropdownColors = DropdownDefaults.dropdownColors(),
    startAction: (@Composable () -> Unit)? = null, bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin, cardListPosition: CardListPosition = LocalCardListPosition.current,
    maxHeight: Dp? = null, enabled: Boolean = true, showValue: Boolean = true, renderInRootScaffold: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null, onSelectedIndexChange: ((Int) -> Unit)? = null,
) = DropdownPreferenceImpl(items, selectedIndex, title, modifier, titleColor, summary, summaryColor, startAction, bottomAction, insideMargin, maxHeight, enabled, showValue, onExpandedChange, onSelectedIndexChange)

@Composable
fun OverlayDropdownPreference(
    entry: DropdownEntry, title: String, modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(), summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(), dropdownColors: DropdownColors = DropdownDefaults.dropdownColors(),
    startAction: (@Composable () -> Unit)? = null, bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin, cardListPosition: CardListPosition = LocalCardListPosition.current,
    maxHeight: Dp? = null, enabled: Boolean = true, showValue: Boolean = true, renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true, onExpandedChange: ((Boolean) -> Unit)? = null,
) = DropdownPreferenceImpl(entry.items.map { it.text }, entry.items.indexOfFirst { it.selected }, title, modifier, titleColor, summary, summaryColor, startAction, bottomAction, insideMargin, maxHeight, enabled, showValue, onExpandedChange, { idx -> entry.items.getOrNull(idx)?.onClick?.invoke() })

@Composable
fun WindowDropdownPreference(
    items: List<String>, selectedIndex: Int, title: String, modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(), summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(), dropdownColors: DropdownColors = DropdownDefaults.dropdownColors(),
    startAction: (@Composable () -> Unit)? = null, bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin, cardListPosition: CardListPosition = LocalCardListPosition.current,
    maxHeight: Dp? = null, enabled: Boolean = true, showValue: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null, onSelectedIndexChange: ((Int) -> Unit)? = null,
) = DropdownPreferenceImpl(items, selectedIndex, title, modifier, titleColor, summary, summaryColor, startAction, bottomAction, insideMargin, maxHeight, enabled, showValue, onExpandedChange, onSelectedIndexChange)

@Composable
fun WindowDropdownPreference(
    entry: DropdownEntry, title: String, modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(), summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(), dropdownColors: DropdownColors = DropdownDefaults.dropdownColors(),
    startAction: (@Composable () -> Unit)? = null, bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin, cardListPosition: CardListPosition = LocalCardListPosition.current,
    maxHeight: Dp? = null, enabled: Boolean = true, showValue: Boolean = true,
    collapseOnSelection: Boolean = true, onExpandedChange: ((Boolean) -> Unit)? = null,
) = DropdownPreferenceImpl(entry.items.map { it.text }, entry.items.indexOfFirst { it.selected }, title, modifier, titleColor, summary, summaryColor, startAction, bottomAction, insideMargin, maxHeight, enabled, showValue, onExpandedChange, { idx -> entry.items.getOrNull(idx)?.onClick?.invoke() })
