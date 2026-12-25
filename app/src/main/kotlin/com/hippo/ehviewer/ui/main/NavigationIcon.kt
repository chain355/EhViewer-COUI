package com.hippo.ehviewer.ui.main

import io.github.suqi8.coui.kmp.basic.TopBarIconButton

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.component.CouiIcon
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back

@Composable
context(navigator: DestinationsNavigator)
fun NavigationIcon() = TopBarIconButton(onClick = { navigator.popBackStack() }) {
    CouiIcon(
        symbol = COUIIcons.Back,
        contentDescription = stringResource(id = R.string.desktop_a11y_back),
    )
}
