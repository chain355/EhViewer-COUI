package io.github.suqi8.coui.kmp.popup

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.menu.Menu as CouiMenu
import io.github.suqi8.coui.kmp.basic.DropdownColors
import io.github.suqi8.coui.kmp.basic.DropdownDefaults
import io.github.suqi8.coui.kmp.basic.DropdownEntry

/** 兼容旧入口：已统一委托 COUI 原生 Menu，不再使用 Material DropdownMenu。 */
@Composable
fun WindowDropdownPopup(
    entry: DropdownEntry,
    show: Boolean,
    onDismiss: () -> Unit,
    onDismissFinished: () -> Unit = {},
    maxHeight: Dp? = null,
    dropdownColors: DropdownColors = DropdownDefaults.dropdownColors(),
    content: (@Composable () -> Unit)? = null,
) {
    CouiMenu(
        expanded = show,
        onDismissRequest = {
            onDismiss()
            onDismissFinished()
        },
        items = entry.items.mapIndexed { index, item ->
            CouiMenuItem(value = index, text = item.text, enabled = item.enabled && entry.enabled, selected = item.selected)
        },
        onItemClick = { menuItem ->
            entry.items.getOrNull(menuItem.value)?.onClick?.invoke()
            onDismiss()
            onDismissFinished()
        },
        anchor = null,
    )
}
