package eu.kanade.tachiyomi.ui.reader

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.component.CouiGlassSurface
import com.ehviewer.core.ui.component.SquircleShape
import com.ehviewer.core.ui.component.UiIcon
import com.ehviewer.core.ui.component.UiIconRenderer
import com.ehviewer.core.ui.icons.EhIcons
import com.ehviewer.core.ui.icons.filled.Crop
import com.ehviewer.core.ui.icons.filled.CropOff
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.asMutableState
import com.hippo.ehviewer.collectAsState
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import com.itos.coui.effect.CouiFloatingRenderer
import com.itos.coui.floatingtoolbar.CouiFloatingToolbarItem
import com.itos.coui.floatingtoolbar.FloatingToolbar
import com.itos.coui.icons.CouiIcons
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.menu.Menu
import com.itos.coui.menu.couiMenuAnchor
import com.itos.coui.menu.rememberCouiMenuAnchor
import eu.kanade.tachiyomi.ui.reader.setting.OrientationType
import eu.kanade.tachiyomi.ui.reader.setting.PreferenceType
import eu.kanade.tachiyomi.ui.reader.setting.ReadingModeType
import io.github.suqi8.coui.kmp.basic.DropdownEntry
import io.github.suqi8.coui.kmp.basic.DropdownItem
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Settings
import io.github.suqi8.coui.kmp.menu.WindowIconDropdownMenu
import io.github.suqi8.coui.kmp.theme.COUITheme

private enum class ReaderBarAction {
    ReadingMode,
    Orientation,
    CropBorder,
    Settings,
}

@Composable
fun BottomReaderBar(
    onClickSettings: () -> Unit,
    modifier: Modifier = Modifier,
    backdrop: CouiBackdrop? = null,
    containerColor: Color = COUITheme.colorScheme.cardBackground,
) {
    val renderer = remember {
        if (Build.VERSION.SDK_INT >= 34) runCatching { CouiFloatingRenderer.standalone() }.getOrNull() else null
    }
    val actualBackdrop = backdrop ?: rememberCouiBackdrop()
    if (Build.VERSION.SDK_INT >= 34 && renderer != null) {
        NativeBottomReaderBar(
            onClickSettings = onClickSettings,
            modifier = modifier,
            backdrop = actualBackdrop,
            renderer = renderer,
        )
    } else {
        LegacyBottomReaderBar(
            onClickSettings = onClickSettings,
            modifier = modifier,
            containerColor = containerColor,
        )
    }
}

@RequiresApi(34)
@Composable
private fun NativeBottomReaderBar(
    onClickSettings: () -> Unit,
    modifier: Modifier,
    backdrop: CouiBackdrop,
    renderer: CouiFloatingRenderer,
) {
    val readingMode by Settings.readingMode.collectAsState { ReadingModeType.fromPreference(it) }
    val orientationMode by Settings.orientationMode.collectAsState { OrientationType.fromPreference(it) }
    var cropBorder by Settings.cropBorder.asMutableState()
    val modeAnchor = rememberCouiMenuAnchor(horizontalMargin = 16.dp)
    val orientationAnchor = rememberCouiMenuAnchor(horizontalMargin = 16.dp)
    var modeExpanded by remember { mutableStateOf(false) }
    var orientationExpanded by remember { mutableStateOf(false) }
    val settingsIcon = CouiIcons.Filled.Setting
    val items = listOf(
        CouiFloatingToolbarItem(
            value = ReaderBarAction.ReadingMode,
            label = stringResource(R.string.viewer),
            icon = readingMode.icon,
        ),
        CouiFloatingToolbarItem(
            value = ReaderBarAction.Orientation,
            label = stringResource(R.string.pref_rotation_type),
            icon = orientationMode.icon,
        ),
        CouiFloatingToolbarItem(
            value = ReaderBarAction.CropBorder,
            label = stringResource(R.string.pref_crop_borders),
            icon = if (cropBorder) EhIcons.Default.Crop else EhIcons.Default.CropOff,
        ),
        CouiFloatingToolbarItem(
            value = ReaderBarAction.Settings,
            label = stringResource(R.string.action_settings),
            icon = settingsIcon,
        ),
    )
    val modeItems = ReadingModeType.entries.map { mode ->
        CouiMenuItem(
            value = mode,
            text = stringResource(mode.stringRes),
            selected = mode == readingMode,
        )
    }
    val orientationItems = OrientationType.entries.map { orientation ->
        CouiMenuItem(
            value = orientation,
            text = stringResource(orientation.stringRes),
            selected = orientation == orientationMode,
        )
    }
    Box(modifier = modifier.fillMaxWidth()) {
        FloatingToolbar(
            modifier = Modifier.fillMaxWidth(),
            items = items,
            onItemClick = { action ->
                when (action) {
                    ReaderBarAction.ReadingMode -> modeAnchor.open { modeExpanded = true }
                    ReaderBarAction.Orientation -> orientationAnchor.open { orientationExpanded = true }
                    ReaderBarAction.CropBorder -> cropBorder = !cropBorder
                    ReaderBarAction.Settings -> onClickSettings()
                }
            },
            backdrop = backdrop,
            renderer = renderer,
        )
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(1.dp)
                .couiMenuAnchor(modeAnchor),
        )
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(1.dp)
                .couiMenuAnchor(orientationAnchor),
        )
        Menu(
            expanded = modeExpanded,
            onDismissRequest = { modeExpanded = false },
            items = modeItems,
            anchor = modeAnchor,
            onItemClick = { item ->
                modeExpanded = false
                Settings.readingMode.value = item.value.prefValue
            },
        )
        Menu(
            expanded = orientationExpanded,
            onDismissRequest = { orientationExpanded = false },
            items = orientationItems,
            anchor = orientationAnchor,
            onItemClick = { item ->
                orientationExpanded = false
                Settings.orientationMode.value = item.value.prefValue
            },
        )
    }
}

@Composable
private fun LegacyBottomReaderBar(
    onClickSettings: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = COUITheme.colorScheme.cardBackground,
) = CouiGlassSurface(
    modifier = modifier
        .fillMaxWidth()
        .height(56.dp),
    shape = SquircleShape(20.dp),
    elevation = 8.dp,
    containerColor = containerColor,
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val readingMode by Settings.readingMode.collectAsState { ReadingModeType.fromPreference(it) }
        DropdownIconButton(
            label = stringResource(R.string.viewer),
            menuItems = ReadingModeType.entries,
            selectedItem = readingMode,
            onSelectedItemChange = {
                Settings.readingMode.value = it.prefValue
            },
        )
        val orientationMode by Settings.orientationMode.collectAsState { OrientationType.fromPreference(it) }
        DropdownIconButton(
            label = stringResource(R.string.pref_rotation_type),
            menuItems = OrientationType.entries,
            selectedItem = orientationMode,
            onSelectedItemChange = {
                Settings.orientationMode.value = it.prefValue
            },
        )
        var cropBorder by Settings.cropBorder.asMutableState()
        ActionButton(
            onClick = { cropBorder = !cropBorder },
            icon = UiIcon.Vector(if (cropBorder) EhIcons.Default.Crop else EhIcons.Default.CropOff),
            contentDescription = stringResource(R.string.pref_crop_borders),
        )
        ActionButton(
            onClick = onClickSettings,
            icon = UiIcon.Symbol(COUIIcons.Settings),
            contentDescription = stringResource(R.string.action_settings),
        )
    }
}

@Composable
private fun DropdownIconButton(
    label: String,
    menuItems: List<PreferenceType>,
    selectedItem: PreferenceType,
    onSelectedItemChange: (PreferenceType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val titles = menuItems.map { stringResource(it.stringRes) }
    val entry = remember(menuItems, titles, selectedItem, onSelectedItemChange) {
        DropdownEntry(
            items = menuItems.mapIndexed { index, item ->
                DropdownItem(
                    text = titles[index],
                    selected = item == selectedItem,
                    onClick = { onSelectedItemChange(item) },
                )
            },
        )
    }
    WindowIconDropdownMenu(
        entry = entry,
        modifier = modifier,
    ) {
        Icon(
            imageVector = selectedItem.icon,
            contentDescription = label,
        )
    }
}

@Composable
private fun ActionButton(
    onClick: () -> Unit,
    icon: UiIcon,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier,
    ) {
        UiIconRenderer(
            icon = icon,
            contentDescription = contentDescription,
        )
    }
}
