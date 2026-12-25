package com.hippo.ehviewer.ui.reader

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ehviewer.core.ui.component.Slider
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import io.github.suqi8.coui.kmp.basic.DropdownEntry
import io.github.suqi8.coui.kmp.basic.DropdownItem
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import io.github.suqi8.coui.kmp.preference.WindowDropdownPreference

/** 阅读器设置 Sheet 内的分组：沿用 APP 设置页的 COUI 原生分组排版，卡片底色改为半透明以透出 Sheet 材质。 */
@Composable
fun ReaderSettingGroup(
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CouiPageDefaults.themeColors()
    Group(
        title = title,
        colors = colors.copy(card = colors.card.copy(alpha = 0.55f)),
        content = content,
    )
}

@Composable
fun SettingDivider() = Divider()

@Composable
fun SpinnerChoice(title: String, entries: Array<String>, values: List<Int>, field: MutableState<Int>) {
    var value by field
    val data = remember(entries, values) { entries zip values }
    val entry = remember(data, value) {
        DropdownEntry(
            items = data.map { (k, v) ->
                DropdownItem(
                    text = k,
                    selected = v == value,
                    onClick = { value = v },
                )
            },
        )
    }
    WindowDropdownPreference(
        title = title,
        entry = entry,
    )
}

@Composable
fun SwitchChoice(title: String, field: MutableState<Boolean>) {
    SwitchPreference(
        checked = field.value,
        onCheckedChange = { field.value = it },
        title = title,
    )
}

@Composable
fun SliderChoice(
    startSlot: @Composable () -> Unit,
    endSlot: @Composable () -> Unit,
    range: IntRange,
    field: MutableState<Int>,
) {
    var value by field
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        startSlot()
        Slider(
            value = value,
            onValueChange = { value = it },
            modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
            valueRange = range,
        )
        endSlot()
    }
}
