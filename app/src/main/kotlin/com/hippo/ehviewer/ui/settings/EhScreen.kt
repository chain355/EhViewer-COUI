package com.hippo.ehviewer.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.unit.dp
import com.ehviewer.core.i18n.R
import com.ehviewer.core.network.EhCookieStore
import com.ehviewer.core.ui.component.BlurredBar
import com.ehviewer.core.ui.component.CouiIcon
import com.ehviewer.core.ui.component.UiIcon
import com.ehviewer.core.ui.component.blurBackdropSource
import com.ehviewer.core.ui.component.rememberBlurBackdrop
import com.ehviewer.core.ui.util.AdaptiveBreakpoints
import com.ehviewer.core.ui.util.readableWidth
import com.ehviewer.core.util.isAtLeastT
import com.ehviewer.core.util.launch
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.asMutableState
import com.hippo.ehviewer.client.EhTagDatabase
import com.hippo.ehviewer.client.EhUtils
import com.hippo.ehviewer.collectAsState
import com.hippo.ehviewer.ui.Screen
import com.hippo.ehviewer.ui.destinations.FilterScreenDestination
import com.hippo.ehviewer.ui.destinations.MyTagsScreenDestination
import com.hippo.ehviewer.ui.destinations.UConfigScreenDestination
import com.hippo.ehviewer.ui.main.NavigationIcon
import com.hippo.ehviewer.ui.tools.awaitConfirmationOrCancel
import com.hippo.ehviewer.ui.tools.awaitSelectItem
import com.hippo.ehviewer.ui.tools.awaitSelectTime
import com.hippo.ehviewer.util.copyTextToClipboard
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.DropdownEntry
import io.github.suqi8.coui.kmp.basic.DropdownItem
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.SmallTitle
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.basic.collapsingContentPadding
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Alarm
import io.github.suqi8.coui.kmp.icon.extended.Background
import io.github.suqi8.coui.kmp.icon.extended.Contacts
import io.github.suqi8.coui.kmp.icon.extended.Copy
import io.github.suqi8.coui.kmp.icon.extended.Favorites
import io.github.suqi8.coui.kmp.icon.extended.Filter
import io.github.suqi8.coui.kmp.icon.extended.GridView
import io.github.suqi8.coui.kmp.icon.extended.Hide
import io.github.suqi8.coui.kmp.icon.extended.Home
import io.github.suqi8.coui.kmp.icon.extended.HorizontalSplit
import io.github.suqi8.coui.kmp.icon.extended.Info
import io.github.suqi8.coui.kmp.icon.extended.Link
import io.github.suqi8.coui.kmp.icon.extended.ListView
import io.github.suqi8.coui.kmp.icon.extended.Messages
import io.github.suqi8.coui.kmp.icon.extended.Notes
import io.github.suqi8.coui.kmp.icon.extended.Ok
import io.github.suqi8.coui.kmp.icon.extended.Settings
import io.github.suqi8.coui.kmp.icon.extended.Store
import io.github.suqi8.coui.kmp.icon.extended.Theme
import io.github.suqi8.coui.kmp.icon.extended.ThemeFill
import io.github.suqi8.coui.kmp.icon.extended.Timer
import io.github.suqi8.coui.kmp.icon.extended.Translate
import io.github.suqi8.coui.kmp.icon.extended.VerticalSplit
import io.github.suqi8.coui.kmp.menu.OverlayDropdownMenu
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlinx.datetime.LocalTime
import moe.tarsin.navigate
import moe.tarsin.snackbar

@Destination<RootGraph>
@Composable
fun AnimatedVisibilityScope.EhScreen(navigator: DestinationsNavigator) = Screen(navigator) {
    val scrollBehavior = COUIScrollBehavior()
    fun launchSnackBar(content: String) = launch { snackbar(content) }
    val hasSignedIn by Settings.hasSignedIn.collectAsState()
    val backdrop = rememberBlurBackdrop()
    val pageBackground = CouiPageDefaults.themeColors().background
    Scaffold(
        containerColor = pageBackground,
        topBar = {
            BlurredBar(
                backdrop = backdrop,
                scrollBehavior = scrollBehavior,
            ) {
                TopAppBar(
                    title = stringResource(id = R.string.settings_eh),
                    navigationIcon = { NavigationIcon() },
                    scrollBehavior = scrollBehavior,
                    color = if (backdrop != null) Color.Transparent else pageBackground,
                )
            }
        },
    ) { paddingValues ->
        val copiedToClipboard = stringResource(id = R.string.copied_to_clipboard)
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
                if (hasSignedIn) {
                    val displayName by Settings.displayName.collectAsState()
                    Group(title = stringResource(id = R.string.account_name)){
                        Preference(
                            title = stringResource(id = R.string.account_name),
                            icon = UiIcon.Symbol(COUIIcons.Contacts),
                            summary = displayName,
                        ) {
                            launch {
                                val cookies = EhCookieStore.getIdentityCookies()
                                awaitConfirmationOrCancel(
                                    confirmText = R.string.settings_eh_sign_out,
                                    dismissText = R.string.settings_eh_clear_igneous,
                                    showCancelButton = cookies.last().second != null,
                                    onCancelButtonClick = { EhCookieStore.clearIgneous() },
                                    secure = true,
                                ) {
                                    Column {
                                        val warning = stringResource(id = R.string.settings_eh_identity_cookies_signed)
                                        val state = rememberTextFieldState(cookies.joinToString("\n") { (k, v) -> "$k: $v" })
                                        Text(text = AnnotatedString.fromHtml(warning))
                                        Spacer(modifier = Modifier.size(dimensionResource(id = com.hippo.ehviewer.R.dimen.keyline_margin)))
                                        TextField(
                                            state = state,
                                            readOnly = true,
                                            trailingIcon = {
                                                IconButton(
                                                    onClick = {
                                                        copyTextToClipboard(state.text, true)
                                                        // Avoid double notify user since system have done that on Tiramisu above
                                                        if (!isAtLeastT) launchSnackBar(copiedToClipboard)
                                                    },
                                                ) {
                                                    CouiIcon(symbol = COUIIcons.Copy, contentDescription = null)
                                                }
                                            },
                                        )
                                    }
                                }
                                EhUtils.signOut()
                            }
                        }
                        Divider()
                        val gallerySite = Settings.gallerySite.asMutableState()
                        SimpleMenuPreferenceInt(
                            title = stringResource(id = R.string.settings_eh_gallery_site),
                            icon = UiIcon.Symbol(COUIIcons.Store),
                            entry = com.hippo.ehviewer.R.array.gallery_site_entries,
                            entryValueRes = com.hippo.ehviewer.R.array.gallery_site_entry_values,
                            state = gallerySite,
                        )
                        Divider()
                        Preference(
                            title = stringResource(id = R.string.settings_u_config),
                            icon = UiIcon.Symbol(COUIIcons.Settings),
                            summary = stringResource(id = R.string.settings_u_config_summary),
                        ) { navigate(UConfigScreenDestination) }
                        Divider()
                        Preference(
                            title = stringResource(id = R.string.settings_my_tags),
                            icon = UiIcon.Symbol(COUIIcons.Notes),
                            summary = stringResource(id = R.string.settings_my_tags_summary),
                        ) { navigate(MyTagsScreenDestination) }
                    }
                }

                Group(title = stringResource(id = R.string.settings_eh_list_mode)){
                    var defaultFavSlot by Settings.defaultFavSlot.asMutableState()
                    val disabled = stringResource(id = R.string.disabled_nav)
                    val localFav = stringResource(id = R.string.local_favorites)
                    val summary = when (defaultFavSlot) {
                        -1 -> localFav
                        in 0..9 -> Settings.favCat[defaultFavSlot]
                        else -> stringResource(id = R.string.default_favorites_warning)
                    }
                    val items = buildList {
                        add(disabled)
                        add(localFav)
                        if (hasSignedIn) {
                            addAll(Settings.favCat)
                        }
                    }
                    val selectedIndex = (defaultFavSlot + 2).coerceIn(0, items.lastIndex)
                    OverlayDropdownMenu(
                        entries = listOf(
                            DropdownEntry(
                                items = items.mapIndexed { index, text ->
                                    DropdownItem(
                                        text = text,
                                        selected = index == selectedIndex,
                                        onClick = { defaultFavSlot = index - 2 },
                                    )
                                },
                            ),
                        ),
                        title = stringResource(id = R.string.default_favorites_collection),
                        startAction = { SettingIcon(UiIcon.Symbol(COUIIcons.Favorites)) },
                        summary = summary,
                    )
                    Divider()
                    SimpleMenuPreferenceInt(
                        title = stringResource(id = R.string.settings_eh_launch_page),
                        icon = UiIcon.Symbol(COUIIcons.Home),
                        entry = com.hippo.ehviewer.R.array.launch_page_entries,
                        entryValueRes = com.hippo.ehviewer.R.array.launch_page_entry_values,
                        state = Settings.launchPage.asMutableState(),
                    )
                    Divider()
                    val listMode = Settings.listMode.asMutableState()
                    SimpleMenuPreferenceInt(
                        title = stringResource(id = R.string.settings_eh_list_mode),
                        icon = UiIcon.Symbol(COUIIcons.ListView),
                        entry = com.hippo.ehviewer.R.array.list_mode_entries,
                        entryValueRes = com.hippo.ehviewer.R.array.list_mode_entry_values,
                        state = listMode,
                    )
                    if (listMode.value == 0) {
                        Divider()
                        IntSliderPreference(
                            maxValue = 60,
                            minValue = 20,
                            step = 7,
                            title = stringResource(id = R.string.list_tile_thumb_size),
                            icon = UiIcon.Symbol(COUIIcons.GridView),
                            state = Settings.listThumbSize.asMutableState(),
                        )
                        Divider()
                        SimpleMenuPreferenceInt(
                            title = stringResource(id = R.string.settings_eh_detail_size),
                            icon = UiIcon.Symbol(COUIIcons.ListView),
                            summary = stringResource(id = R.string.settings_eh_detail_size_summary),
                            entry = com.hippo.ehviewer.R.array.detail_size_entries,
                            entryValueRes = com.hippo.ehviewer.R.array.detail_size_entry_values,
                            state = Settings.detailSize.asMutableState(),
                        )
                    }
                    Divider()
                    IntSliderPreference(
                        maxValue = AdaptiveBreakpoints.THUMB_COLUMNS_MAX,
                        minValue = 1,
                        title = stringResource(id = R.string.settings_eh_thumb_columns),
                        icon = UiIcon.Symbol(COUIIcons.GridView),
                        state = Settings.thumbColumns.asMutableState(),
                    )
                    Divider()
                    IntSliderPreference(
                        maxValue = AdaptiveBreakpoints.THUMB_COLUMNS_MAX,
                        minValue = 0,
                        title = stringResource(id = R.string.settings_eh_thumb_columns_land),
                        icon = UiIcon.Symbol(COUIIcons.HorizontalSplit),
                        summary = stringResource(id = R.string.settings_eh_thumb_columns_land_summary),
                        state = Settings.thumbColumnsLand.asMutableState(),
                    )
                    Divider()
                    SimpleMenuPreferenceInt(
                        title = stringResource(id = R.string.settings_eh_detail_layout),
                        icon = UiIcon.Symbol(COUIIcons.VerticalSplit),
                        entry = com.hippo.ehviewer.R.array.gallery_detail_layout_entries,
                        entryValueRes = com.hippo.ehviewer.R.array.gallery_detail_layout_entry_values,
                        state = Settings.galleryDetailLayout.asMutableState(),
                    )
                    Divider()
                    SwitchPreference(
                        title = stringResource(id = R.string.settings_eh_show_gallery_pages),
                        icon = UiIcon.Symbol(COUIIcons.GridView),
                        summary = stringResource(id = R.string.settings_eh_show_gallery_pages_summary),
                        state = Settings.showGalleryPages.asMutableState(),
                    )
                    Divider()
                    SwitchPreference(
                        title = stringResource(id = R.string.settings_eh_show_reading_progress),
                        icon = UiIcon.Symbol(COUIIcons.Timer),
                        summary = stringResource(id = R.string.settings_eh_show_reading_progress_summary),
                        state = Settings.showReadingProgress.asMutableState(),
                    )
                    Divider()
                    SwitchPreference(
                        title = stringResource(id = R.string.settings_eh_show_vote_status),
                        icon = UiIcon.Symbol(COUIIcons.Ok),
                        state = Settings.showVoteStatus.asMutableState(),
                    )
                }

                Group(title = stringResource(id = R.string.dark_theme)){
                    SimpleMenuPreferenceInt(
                        title = stringResource(id = R.string.dark_theme),
                        icon = UiIcon.Symbol(COUIIcons.Theme),
                        entry = com.hippo.ehviewer.R.array.night_mode_entries,
                        entryValueRes = com.hippo.ehviewer.R.array.night_mode_values,
                        state = Settings.theme.asMutableState(),
                    )
                    Divider()
                    SwitchPreference(
                        title = stringResource(id = R.string.black_dark_theme),
                        icon = UiIcon.Symbol(COUIIcons.ThemeFill),
                        state = Settings.blackDarkTheme.asMutableState(),
                    )
                    Divider()
                    SwitchPreference(
                        title = stringResource(id = R.string.harmonize_category_color),
                        icon = UiIcon.Symbol(COUIIcons.Background),
                        state = Settings.harmonizeCategoryColor.asMutableState(),
                    )
                }

                Group(title = stringResource(id = R.string.settings_eh_show_gallery_comments)){
                    val showComments = Settings.showComments.asMutableState()
                    SwitchPreference(
                        title = stringResource(id = R.string.settings_eh_show_gallery_comments),
                        icon = UiIcon.Symbol(COUIIcons.Messages),
                        summary = stringResource(id = R.string.settings_eh_show_gallery_comments_summary),
                        state = showComments,
                    )
                    if (showComments.value) {
                        Divider()
                        IntSliderPreference(
                            maxValue = 100,
                            minValue = -101,
                            title = stringResource(id = R.string.settings_eh_show_gallery_comment_threshold),
                            icon = UiIcon.Symbol(COUIIcons.Filter),
                            summary = stringResource(id = R.string.settings_eh_show_gallery_comment_threshold_summary),
                            state = Settings.commentThreshold.asMutableState(),
                            continuous = true,
                        )
                    }
                    if (hasSignedIn) {
                        Divider()
                        SwitchPreference(
                            title = stringResource(id = R.string.settings_eh_show_jpn_title),
                            icon = UiIcon.Symbol(COUIIcons.Translate),
                            summary = stringResource(id = R.string.settings_eh_show_jpn_title_summary),
                            state = Settings.showJpnTitle.asMutableState(),
                        )
                        Divider()
                        val reqNews = Settings.requestNews.asMutableState()
                        SwitchPreference(
                            title = stringResource(id = R.string.settings_eh_request_news),
                            icon = UiIcon.Symbol(COUIIcons.Alarm),
                            state = reqNews,
                        )
                        if (reqNews.value) {
                            Divider()
                            val pickerTitle = stringResource(id = R.string.settings_eh_request_news_timepicker)
                            Preference(title = pickerTitle, icon = UiIcon.Symbol(COUIIcons.Timer)) {
                                launch {
                                    val time = LocalTime.fromSecondOfDay(Settings.requestNewsTime)
                                    val (hour, minute) = awaitSelectTime(pickerTitle, time.hour, time.minute)
                                    Settings.requestNewsTime = LocalTime(hour, minute).toSecondOfDay()
                                }
                            }
                        }
                        Divider()
                        SwitchPreference(
                            title = stringResource(id = R.string.settings_eh_hide_hv_events),
                            icon = UiIcon.Symbol(COUIIcons.Hide),
                            state = Settings.hideHvEvents.asMutableState(),
                        )
                    }
                }

                Group(title = stringResource(id = R.string.settings_eh_filter)){
                    if (EhTagDatabase.translatable) {
                        SwitchPreference(
                            title = stringResource(id = R.string.settings_eh_show_tag_translations),
                            icon = UiIcon.Symbol(COUIIcons.Translate),
                            summary = stringResource(id = R.string.settings_eh_show_tag_translations_summary),
                            state = Settings.showTagTranslations.asMutableState(),
                        )
                        Divider()
                        UrlPreference(
                            title = stringResource(id = R.string.settings_eh_tag_translations_source),
                            icon = UiIcon.Symbol(COUIIcons.Link),
                            url = stringResource(id = R.string.settings_eh_tag_translations_source_url),
                        )
                        Divider()
                    }
                    Preference(
                        title = stringResource(id = R.string.settings_eh_filter),
                        icon = UiIcon.Symbol(COUIIcons.Filter),
                        summary = stringResource(id = R.string.settings_eh_filter_summary),
                    ) { navigate(FilterScreenDestination) }
                    Divider()
                    SwitchPreference(
                        title = stringResource(id = R.string.settings_eh_metered_network_warning),
                        icon = UiIcon.Symbol(COUIIcons.Info),
                        state = Settings.meteredNetworkWarning.asMutableState(),
                    )
                }
            }
        }
    }
}
