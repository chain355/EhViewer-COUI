package com.hippo.ehviewer.ui.settings

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.unit.dp
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.component.BlurredBar
import com.ehviewer.core.ui.component.UiIcon
import com.ehviewer.core.ui.component.blurBackdropSource
import com.ehviewer.core.ui.component.rememberBlurBackdrop
import com.ehviewer.core.ui.util.readableWidth
import com.ehviewer.core.util.launch
import com.hippo.ehviewer.BuildConfig
import com.hippo.ehviewer.ui.Screen
import com.hippo.ehviewer.ui.destinations.LicenseScreenDestination
import com.hippo.ehviewer.ui.main.NavigationIcon
import com.hippo.ehviewer.ui.tools.awaitConfirmationOrCancel
import com.hippo.ehviewer.util.AppConfig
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
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.basic.collapsingContentPadding
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Contacts
import io.github.suqi8.coui.kmp.icon.extended.Info
import io.github.suqi8.coui.kmp.icon.extended.Link
import io.github.suqi8.coui.kmp.icon.extended.Notes
import io.github.suqi8.coui.kmp.icon.extended.Update
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.theme.COUITheme
import moe.tarsin.navigate

private const val REPO_URL = "https://github.com/${BuildConfig.REPO_NAME}"
private const val RELEASE_URL = "$REPO_URL/releases"

@Composable
@Stable
private fun versionCode() = "${BuildConfig.VERSION_NAME} (${BuildConfig.COMMIT_SHA})\n" + stringResource(R.string.settings_about_commit_time, AppConfig.commitTime)

@Composable
@Stable
private fun author() = AnnotatedString.fromHtml(stringResource(R.string.settings_about_author_summary).replace('$', '@'))

@Destination<RootGraph>
@Composable
fun AnimatedVisibilityScope.AboutScreen(navigator: DestinationsNavigator) = Screen(navigator) {
    val scrollBehavior = COUIScrollBehavior()
    val colorScheme = COUITheme.colorScheme
    fun showDisclaimer() = launch {
        awaitConfirmationOrCancel(
            title = R.string.settings_about_disclaimer,
            showCancelButton = false,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(text = stringResource(id = R.string.settings_about_disclaimer_content))
            }
        }
    }

    val backdrop = rememberBlurBackdrop()

    val pageBackground = CouiPageDefaults.themeColors().background
    Scaffold(
        containerColor = pageBackground,
        modifier = Modifier.fillMaxSize(),
        topBar = {
            BlurredBar(
                backdrop = backdrop,
                scrollBehavior = scrollBehavior,
            ) {
                TopAppBar(
                    title = stringResource(id = R.string.settings_about),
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
                    .fillMaxHeight()
                    .readableWidth()
                    .fillMaxWidth()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .verticalScroll(rememberScrollState())
                    .padding(scrollBehavior.collapsingContentPadding(paddingValues))
                    .padding(bottom = 32.dp),
            ) {
                Group(title = stringResource(id = R.string.settings_about)){
                    Preference(
                        title = stringResource(id = R.string.settings_about_disclaimer),
                        icon = UiIcon.Symbol(COUIIcons.Info),
                        summary = stringResource(id = R.string.settings_about_declaration_summary),
                        onClick = ::showDisclaimer,
                    )
                    Divider()
                    HtmlPreference(
                        title = stringResource(id = R.string.settings_about_author),
                        icon = UiIcon.Symbol(COUIIcons.Contacts),
                        summary = author(),
                    )
                    Divider()
                    UrlPreference(
                        title = stringResource(id = R.string.settings_about_latest_release),
                        icon = UiIcon.Symbol(COUIIcons.Update),
                        url = RELEASE_URL,
                    )
                    Divider()
                    UrlPreference(
                        title = stringResource(id = R.string.settings_about_source),
                        icon = UiIcon.Symbol(COUIIcons.Link),
                        url = REPO_URL,
                    )
                    Divider()
                    ArrowPreference(
                        title = stringResource(id = R.string.license),
                        startAction = { SettingIcon(UiIcon.Symbol(COUIIcons.Notes)) },
                        onClick = { navigate(LicenseScreenDestination) },
                    )
                    Divider()
                    Preference(
                        title = stringResource(id = R.string.settings_about_version),
                        icon = UiIcon.Symbol(COUIIcons.Info),
                        summary = versionCode(),
                    )
                }

            }
        }
    }
}
