package com.ehviewer.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ehviewer.core.ui.util.LocalWindowLayout
import io.github.suqi8.coui.kmp.basic.DropdownDefaults
import io.github.suqi8.coui.kmp.basic.DropdownEntry
import io.github.suqi8.coui.kmp.basic.DropdownItem
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.icon.COUIIcons
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.menu.Menu as CouiMenu
import com.itos.coui.menu.couiMenuAnchor
import com.itos.coui.menu.rememberCouiMenuAnchor
import io.github.suqi8.coui.kmp.icon.extended.ChevronForward
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun DropdownFilterChip(
    label: String,
    menuItems: List<String>,
    selectedItemIndex: Int,
    onSelectedItemIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val onSelectedItemIndexChangeUpdated = rememberUpdatedState(onSelectedItemIndexChange)
    val isSelected = selectedItemIndex != 0
    val chipText = if (selectedItemIndex == 0) label else menuItems.getOrElse(selectedItemIndex) { label }

    val entry = remember(menuItems, selectedItemIndex) {
        DropdownEntry(
            items = menuItems.mapIndexed { index, item ->
                DropdownItem(
                    text = item,
                    selected = index == selectedItemIndex,
                    onClick = {
                        onSelectedItemIndexChangeUpdated.value(index)
                    },
                )
            },
        )
    }

    val backgroundColor = if (isSelected) {
        COUITheme.colorScheme.primary.copy(alpha = 0.2f)
    } else {
        COUITheme.colorScheme.cardBackground
    }
    val contentColor = if (isSelected) {
        COUITheme.colorScheme.primary
    } else {
        COUITheme.colorScheme.labelPrimary
    }

    val anchor = rememberCouiMenuAnchor()
    Box(modifier = modifier) {
        CouiGlassSurface(
            shape = CircleShape,
            containerColor = backgroundColor,
            elevation = if (isSelected) 2.dp else 1.dp,
            refractionHeight = 8.dp,
            refractionAmount = 8.dp,
            modifier = Modifier
                .couiMenuAnchor(anchor)
                .semantics { selected = isSelected }
                .clickable(role = Role.Button) {
                    if (entry.enabled) anchor.open { expanded = true }
                },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = chipText,
                    color = contentColor,
                    style = COUITheme.textStyles.bodyL,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                )
                Spacer(modifier = Modifier.width(4.dp))
                CouiIcon(
                    symbol = COUIIcons.ChevronForward,
                    contentDescription = null,
                    tint = contentColor.copy(alpha = 0.7f),
                    modifier = Modifier.size(12.dp),
                )
            }
        }

        CouiMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            items = entry.items.mapIndexed { index, item ->
                CouiMenuItem(
                    value = index,
                    text = item.text,
                    enabled = item.enabled && entry.enabled,
                    selected = item.selected,
                )
            },
            onItemClick = { menuItem ->
                entry.items.getOrNull(menuItem.value)?.onClick?.invoke()
                expanded = false
            },
            anchor = anchor,
            showSelectionCheckmark = false,
        )
    }
}
