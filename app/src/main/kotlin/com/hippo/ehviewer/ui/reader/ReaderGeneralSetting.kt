package com.hippo.ehviewer.ui.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.integerArrayResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import com.ehviewer.core.i18n.R
import com.ehviewer.core.util.isAtLeastP
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.asMutableState

@Composable
fun ReaderGeneralSetting() = Column(
    // 只消费底部 inset：横向 inset 与顶部留白由外层 sheet 统一处理
    modifier = Modifier.verticalScroll(rememberScrollState()).windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)),
) {
    ReaderSettingGroup {
        SpinnerChoice(
            title = stringResource(id = R.string.pref_reader_theme),
            entries = stringArrayResource(id = com.hippo.ehviewer.R.array.reader_themes),
            values = integerArrayResource(id = com.hippo.ehviewer.R.array.reader_themes_values).toList(),
            field = Settings.readerTheme.asMutableState(),
        )
        SettingDivider()
        SwitchChoice(
            title = stringResource(id = R.string.pref_show_page_number),
            field = Settings.showPageNumber.asMutableState(),
        )
        SettingDivider()
        SwitchChoice(
            title = stringResource(id = R.string.pref_show_reader_seekbar),
            field = Settings.showReaderSeekbar.asMutableState(),
        )
        SettingDivider()
        SwitchChoice(
            title = stringResource(id = R.string.pref_double_tap_to_zoom),
            field = Settings.doubleTapToZoom.asMutableState(),
        )
    }
    ReaderSettingGroup {
        val fullscreen = Settings.fullscreen.asMutableState()
        SwitchChoice(
            title = stringResource(id = R.string.pref_fullscreen),
            field = fullscreen,
        )
        val view = LocalView.current
        val hasDisplayCutout = remember(view) { isAtLeastP && view.rootWindowInsets.displayCutout != null }
        if (hasDisplayCutout) {
            AnimatedVisibility(visible = fullscreen.value) {
                Column {
                    SettingDivider()
                    SwitchChoice(
                        title = stringResource(id = R.string.pref_cutout_short),
                        field = Settings.cutoutShort.asMutableState(),
                    )
                }
            }
        }
        SettingDivider()
        SwitchChoice(
            title = stringResource(id = R.string.pref_keep_screen_on),
            field = Settings.keepScreenOn.asMutableState(),
        )
        SettingDivider()
        SwitchChoice(
            title = stringResource(id = R.string.pref_read_with_long_tap),
            field = Settings.readerLongTapAction.asMutableState(),
        )
        SettingDivider()
        SwitchChoice(
            title = stringResource(id = R.string.pref_page_transitions),
            field = Settings.pageTransitions.asMutableState(),
        )
        SettingDivider()
        val volume = Settings.readWithVolumeKeys.asMutableState()
        SwitchChoice(
            title = stringResource(id = R.string.settings_read_volume_page),
            field = volume,
        )
        AnimatedVisibility(visible = volume.value) {
            Column {
                SettingDivider()
                SwitchChoice(
                    title = stringResource(id = R.string.settings_read_reverse_volume),
                    field = Settings.readWithVolumeKeysInverted.asMutableState(),
                )
            }
        }
    }
}
