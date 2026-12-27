package com.hippo.ehviewer.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.component.BlurredBar
import com.ehviewer.core.ui.component.UiIcon
import com.ehviewer.core.ui.component.blurBackdropSource
import com.ehviewer.core.ui.component.rememberBlurBackdrop
import com.ehviewer.core.ui.util.readableWidth
import com.ehviewer.core.util.launch
import com.hippo.ehviewer.EhApplication.Companion.searchDatabase
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.asMutableState
import com.hippo.ehviewer.ui.Screen
import com.hippo.ehviewer.ui.isAuthenticationSupported
import com.hippo.ehviewer.ui.main.NavigationIcon
import com.hippo.ehviewer.ui.tools.awaitConfirmationOrCancel
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.SmallTitle
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.basic.collapsingContentPadding
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Delete
import io.github.suqi8.coui.kmp.icon.extended.Lock
import io.github.suqi8.coui.kmp.icon.extended.ScreenCapture
import io.github.suqi8.coui.kmp.icon.extended.Timer
import io.github.suqi8.coui.kmp.theme.COUITheme
import moe.tarsin.snackbar

@Destination<RootGraph>
@Composable
fun AnimatedVisibilityScope.PrivacyScreen(navigator: DestinationsNavigator) = Screen(navigator) {
    val scrollBehavior = COUIScrollBehavior()
    val backdrop = rememberBlurBackdrop()
    // 生物识别能力在整个进程内不会变化，避免每次重组都查询一次 BiometricManager
    val authenticationSupported = remember { isAuthenticationSupported() }
    fun launchSnackbar(message: String) = launch { snackbar(message) }
    val pageBackground = CouiPageDefaults.themeColors().background
    Scaffold(
        containerColor = pageBackground,
        topBar = {
            BlurredBar(
                backdrop = backdrop,
                scrollBehavior = scrollBehavior,
            ) {
                TopAppBar(
                    title = stringResource(id = R.string.settings_privacy),
                    navigationIcon = { NavigationIcon() },
                    scrollBehavior = scrollBehavior,
                    color = if (backdrop != null) Color.Transparent else pageBackground,
                )
            }
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(pageBackground),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .readableWidth()
                    .fillMaxHeight()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .verticalScroll(rememberScrollState())
                    .padding(scrollBehavior.collapsingContentPadding(paddingValues))
                    .padding(bottom = 32.dp),
            ) {
                Group(title = stringResource(id = R.string.settings_privacy)){
                    val security = Settings.security.asMutableState()
                    SwitchPreference(
                        title = stringResource(id = R.string.settings_privacy_require_unlock),
                        icon = UiIcon.Symbol(COUIIcons.Lock),
                        state = security,
                        enabled = authenticationSupported,
                    )
                    if (security.value) {
                        val securityDelay = Settings.securityDelay.asMutableState()
                        val summary = if (securityDelay.value == 0) {
                            stringResource(id = R.string.settings_privacy_require_unlock_delay_summary_immediately)
                        } else {
                            stringResource(id = R.string.settings_privacy_require_unlock_delay_summary, securityDelay.value)
                        }
                        Divider()
                        IntSliderPreference(
                            maxValue = 30,
                            title = stringResource(id = R.string.settings_privacy_require_unlock_delay),
                            icon = UiIcon.Symbol(COUIIcons.Timer),
                            summary = summary,
                            state = securityDelay,
                            enabled = authenticationSupported,
                        )
                    }
                    Divider()
                    SwitchPreference(
                        title = stringResource(id = R.string.settings_privacy_secure),
                        icon = UiIcon.Symbol(COUIIcons.ScreenCapture),
                        summary = stringResource(id = R.string.settings_privacy_secure_summary),
                        state = Settings.enabledSecurity.asMutableState(),
                    )
                }

                Group(title = stringResource(id = R.string.clear_search_history)){
                    val searchHistoryCleared = stringResource(id = R.string.search_history_cleared)
                    Preference(
                        title = stringResource(id = R.string.clear_search_history),
                        icon = UiIcon.Symbol(COUIIcons.Delete),
                        summary = stringResource(id = R.string.clear_search_history_summary),
                    ) {
                        launch {
                            awaitConfirmationOrCancel(
                                confirmText = R.string.clear_all,
                                title = R.string.clear_search_history_confirm,
                            )
                            searchDatabase.searchDao().clear()
                            launchSnackbar(searchHistoryCleared)
                        }
                    }
                }
            }
        }
    }
}
