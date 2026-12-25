package com.ehviewer.core.ui.component

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.itos.coui.navigation.CouiNavigationItem
import com.itos.coui.navigation.NavigationBar as CouiNavigationBar
import com.itos.coui.shape.CouiCapsuleShape
import io.github.suqi8.coui.kmp.blur.Backdrop
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.theme.COUITheme

data class NavigationBarItemSpec(
    val label: String,
    val icon: UiIcon,
)

private fun UiIcon.toImageVector(): ImageVector = when (this) {
    is UiIcon.Vector -> imageVector
    is UiIcon.Symbol -> symbol
}

/**
 * COUI 底部导航胶囊：直接委托 ItosEO COUI-Kit 17.0.2 原生 NavigationBar（材质模糊、跟手触摸、拖动选页、系统触感）。
 * 仅显示图标（showLabels=false），不显示选中滑块（showSelectionIndicator=false）。
 */
@Composable
fun IosLiquidGlassNavigationBarWithUiIcons(
    items: List<NavigationBarItemSpec>,
    selectedIndex: Int,
    onItemClick: (Int) -> Unit,
    backdrop: Backdrop? = null,
    modifier: Modifier = Modifier,
) {
    val couiBackdrop = (backdrop as? LayerBackdrop)?.coui
    if (Build.VERSION.SDK_INT >= 34 && couiBackdrop != null && items.isNotEmpty()) {
        val navItems = remember(items) {
            items.map { CouiNavigationItem(title = it.label, icon = it.icon.toImageVector()) }
        }
        val safeSelectedIndex = selectedIndex.coerceIn(0, items.lastIndex)
        val dark = COUITheme.colorScheme.backgroundWithCard.luminance() < 0.5f
        val base = if (dark) Color.White else Color.Black
        // 原生 NavigationBar 固定为左右附件各预留 68dp（共 136dp），外层还有 16dp 水平边距（共 32dp）。
        // 不改 COUI 胶囊样式/内部间距：按原生公式（24 + 70*n + 8*(n-1)）算出该数量按钮的理想宽度，
        // 再以「理想宽度 / 可用宽度（屏幕宽 - 32dp）」中的较小值作为胶囊宽度；宿主量测宽度补回
        // 原生固定占用（136dp + 32dp），避免把胶囊宽度写死成整屏宽，按钮少时自动收窄。
        BoxWithConstraints(
            modifier = modifier,
            contentAlignment = Alignment.BottomCenter,
        ) {
            val nativeAccessoryReserve = 136.dp
            val nativeHorizontalMargin = 32.dp
            val idealMenuWidth = 24.dp + 70.dp * items.size + 8.dp * (items.size - 1)
            val availableMenuWidth = (maxWidth - nativeHorizontalMargin).coerceAtLeast(0.dp)
            val targetMenuWidth = minOf(availableMenuWidth, idealMenuWidth)
            val nativeModifier = if (maxWidth.value.isFinite()) {
                Modifier.requiredWidth(targetMenuWidth + nativeHorizontalMargin + nativeAccessoryReserve)
            } else {
                Modifier
            }
            CouiNavigationBar(
                modifier = nativeModifier,
                backdrop = couiBackdrop,
                items = navItems,
                selectedIndex = safeSelectedIndex,
                selectedColor = base.copy(alpha = 230f / 255f),
                // 未选中图标压低亮度，和选中项拉开层次（遵循 COUI 指南 45% 未选中浓度）。
                unselectedColor = base.copy(alpha = 115f / 255f),
                showLabels = false,
                showSelectionIndicator = false,
                onSelection = onItemClick,
            )
        }
        return
    }

    // API 33 或缺少页面采样源时的兜底（正式目标一加 15 / Android 17 始终走上面的原生 NavigationBar）。
    val hapticFeedback = LocalHapticFeedback.current
    val onItemClickUpdated by rememberUpdatedState(onItemClick)
    val safeSelectedIndex = selectedIndex.coerceIn(0, (items.lastIndex).coerceAtLeast(0))
    val dark = COUITheme.colorScheme.backgroundWithCard.luminance() < 0.5f
    val selectedColor = if (dark) Color.White.copy(alpha = 230f / 255f) else Color.Black.copy(alpha = 230f / 255f)
    val unselectedColor = if (dark) Color.White.copy(alpha = 115f / 255f) else Color.Black.copy(alpha = 110f / 255f)
    val navBarBottomPadding = WindowInsets.navigationBars.only(WindowInsetsSides.Bottom).asPaddingValues().calculateBottomPadding()
    val bottomPaddingValue = if (navBarBottomPadding != 0.dp) 8.dp + navBarBottomPadding else 20.dp
    Box(
        modifier = modifier.fillMaxWidth().padding(bottom = bottomPaddingValue, start = 16.dp, end = 16.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        BoxWithConstraints(contentAlignment = Alignment.Center) {
            val barWidth = minOf(68.dp * items.size + 8.dp, maxWidth)
            Row(
                modifier = Modifier.width(barWidth).height(64.dp).clip(CouiCapsuleShape)
                    .background(COUITheme.colorScheme.cardBackground.copy(alpha = 0.94f))
                    .border(1.dp, COUITheme.colorScheme.divider, CouiCapsuleShape).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                items.forEachIndexed { index, item ->
                    val isSelected = index == safeSelectedIndex
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight().clickable(role = Role.Tab) {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                            onItemClickUpdated(index)
                        }.semantics { this.selected = isSelected },
                        contentAlignment = Alignment.Center,
                    ) {
                        UiIconRenderer(
                            icon = item.icon,
                            contentDescription = item.label,
                            modifier = Modifier.size(24.dp),
                            tint = if (isSelected) selectedColor else unselectedColor,
                        )
                    }
                }
            }
        }
    }
}
