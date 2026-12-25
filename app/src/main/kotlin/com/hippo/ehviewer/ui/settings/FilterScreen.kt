package com.hippo.ehviewer.ui.settings

import com.itos.coui.layout.Group
import com.itos.coui.layout.Divider
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.currentRecomposeScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.ehviewer.core.database.model.Filter
import com.ehviewer.core.database.model.FilterMode
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.component.BlurredBar
import com.ehviewer.core.ui.component.DropdownFilterChip
import com.ehviewer.core.ui.component.CouiIcon
import com.ehviewer.core.ui.component.blurBackdropSource
import com.ehviewer.core.ui.component.rememberBlurBackdrop
import com.ehviewer.core.ui.util.Await
import com.ehviewer.core.ui.util.readableWidth
import com.ehviewer.core.ui.util.thenIf
import com.ehviewer.core.util.async
import com.ehviewer.core.util.launch
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.client.EhFilter
import com.hippo.ehviewer.client.EhFilter.forget
import com.hippo.ehviewer.client.EhFilter.remember
import com.hippo.ehviewer.client.EhFilter.trigger
import com.hippo.ehviewer.collectAsState
import com.hippo.ehviewer.ui.Screen
import com.hippo.ehviewer.ui.main.NavigationIcon
import com.hippo.ehviewer.ui.tools.awaitConfirmationOrCancel
import com.hippo.ehviewer.ui.tools.dialog
import com.hippo.ehviewer.ui.tools.safeResume
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import moe.tarsin.coroutines.groupByToObserved
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Checkbox
import io.github.suqi8.coui.kmp.basic.FloatingActionButton
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.TopBarIconButton
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.collapsingContentPadding
import io.github.suqi8.coui.kmp.basic.withExtraBottomPadding
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.SmallTitle
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Add
import io.github.suqi8.coui.kmp.icon.extended.Delete
import io.github.suqi8.coui.kmp.icon.extended.Filter
import io.github.suqi8.coui.kmp.icon.extended.Help
import io.github.suqi8.coui.kmp.icon.extended.Info
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.layout.WindowDialog
import com.itos.coui.layout.CouiPageDefaults

@Destination<RootGraph>
@Composable
fun AnimatedVisibilityScope.FilterScreen(navigator: DestinationsNavigator) = Screen(navigator) {
    val scrollBehavior = COUIScrollBehavior()
    val allFilterMap = remember { async { EhFilter.filters.await().groupByToObserved { it.mode } } }
    val textIsEmpty = stringResource(R.string.text_is_empty)
    val labelExist = stringResource(R.string.label_text_exist)
    val animateItems by Settings.animateItems.collectAsState()

    fun addFilter() {
        launch {
            dialog { cont ->
                val types = stringArrayResource(id = com.hippo.ehviewer.R.array.filter_entries)
                var selectedTypeIndex by remember { mutableIntStateOf(0) }
                val state = rememberTextFieldState()
                var error by remember { mutableStateOf<String?>(null) }
                fun invalidateAndSave() {
                    if (state.text.isBlank()) {
                        error = textIsEmpty
                        return
                    }
                    error = null
                    val mode = FilterMode.entries[selectedTypeIndex]
                    val filter = Filter(mode, state.text.toString())
                    filter.remember {
                        if (it) {
                            cont.safeResume(Unit)
                            requireNotNull(allFilterMap.getCompleted()[mode]).add(filter)
                        } else {
                            error = labelExist
                        }
                    }
                }
                WindowDialog(
                    show = true,
                    onDismissRequest = { cont.cancel() },
                    title = stringResource(id = R.string.add_filter),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
                    ) {
                        DropdownFilterChip(
                            label = stringResource(id = R.string.filter_label),
                            menuItems = types.toList(),
                            selectedItemIndex = selectedTypeIndex,
                            onSelectedItemIndexChange = { selectedTypeIndex = it },
                        )
                        Spacer(modifier = Modifier.size(16.dp))
                        TextField(
                            state = state,
                            label = stringResource(id = R.string.filter_text),
                            lineLimits = TextFieldLineLimits.SingleLine,
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Done,
                            ),
                            trailingIcon = {
                                if (error != null) {
                                    CouiIcon(
                                        symbol = COUIIcons.Info,
                                        contentDescription = null,
                                        tint = COUITheme.colorScheme.error,
                                    )
                                }
                            },
                        )
                        if (error != null) {
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                text = error!!,
                                color = COUITheme.colorScheme.error,
                                style = COUITheme.textStyles.bodyS,
                            )
                        }
                    }
                    DialogButtonBar(
                        negative = DialogButtonBarAction(
                            text = stringResource(id = android.R.string.cancel),
                            onClick = { cont.cancel() },
                        ),
                        positive = DialogButtonBarAction(
                            text = stringResource(id = R.string.add),
                            recommended = true,
                            onClick = ::invalidateAndSave,
                        ),
                    )
                }
            }
        }
    }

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
                    title = stringResource(id = R.string.filter),
                    navigationIcon = { NavigationIcon() },
                    actions = {
                        TopBarIconButton(
                            onClick = {
                                launch {
                                    awaitConfirmationOrCancel(
                                        title = R.string.filter,
                                        showCancelButton = false,
                                    ) {
                                        Text(text = stringResource(id = R.string.filter_tip))
                                    }
                                }
                            },
                        ) {
                            CouiIcon(symbol = COUIIcons.Help, contentDescription = null)
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    color = if (backdrop != null) Color.Transparent else pageBackground,
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = ::addFilter) {
                CouiIcon(symbol = COUIIcons.Add, contentDescription = null)
            }
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(pageBackground),
            contentAlignment = Alignment.TopCenter,
        ) {
            Await({ allFilterMap.await() }) { filters ->
                LazyColumn(
                    modifier = Modifier
                        .readableWidth()
                        .fillMaxHeight()
                        .nestedScroll(scrollBehavior.nestedScrollConnection),
                    contentPadding = scrollBehavior.collapsingContentPadding(paddingValues).withExtraBottomPadding(32.dp),
                ) {
                    var showTip = true
                    filters.forEach { (filterMode, filterList) ->
                        val title = when (filterMode) {
                            FilterMode.TITLE -> R.string.filter_title
                            FilterMode.UPLOADER -> R.string.filter_uploader
                            FilterMode.TAG -> R.string.filter_tag
                            FilterMode.TAG_NAMESPACE -> R.string.filter_tag_namespace
                            FilterMode.COMMENTER -> R.string.filter_commenter
                            FilterMode.COMMENT -> R.string.filter_comment
                        }
                        if (filterList.isNotEmpty()) {
                            item(key = "card_$filterMode") {
                                Group(title = stringResource(id = title)) {
                                    filterList.forEachIndexed { index, filter ->
                                        if (index > 0) Divider()
                                        val filterCheckBoxRecomposeScope = currentRecomposeScope
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .triStateToggleable(
                                                    state = ToggleableState(filter.enable),
                                                    onClick = { filter.trigger { filterCheckBoxRecomposeScope.invalidate() } },
                                                )
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Checkbox(
                                                state = ToggleableState(filter.enable),
                                                onClick = null,
                                            )
                                            Spacer(modifier = Modifier.size(12.dp))
                                            Text(text = filter.text, modifier = Modifier.weight(1F))
                                            IconButton(
                                                onClick = {
                                                    launch {
                                                        awaitConfirmationOrCancel(confirmText = R.string.delete) {
                                                            Text(text = stringResource(id = R.string.delete_filter, filter.text))
                                                        }
                                                        filter.forget {
                                                            filterList.remove(filter)
                                                        }
                                                    }
                                                },
                                            ) {
                                                CouiIcon(symbol = COUIIcons.Delete, contentDescription = stringResource(id = R.string.delete))
                                            }
                                        }
                                    }
                                }
                            }
                            showTip = false
                        }
                    }
                    if (showTip) {
                        item {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Spacer(modifier = Modifier.size(80.dp))
                                CouiIcon(
                                    symbol = COUIIcons.Filter,
                                    contentDescription = null,
                                    modifier = Modifier.padding(16.dp).size(120.dp),
                                    tint = COUITheme.colorScheme.primary,
                                )
                                Text(
                                    text = stringResource(id = R.string.filter),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
