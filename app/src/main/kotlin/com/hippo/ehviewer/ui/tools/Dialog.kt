package com.hippo.ehviewer.ui.tools

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.foundation.MutatorMutex
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import arrow.core.Either
import arrow.core.raise.Raise
import arrow.core.raise.either
import arrow.core.right
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.component.FastScrollLazyColumn
import com.ehviewer.core.ui.component.LabeledCheckbox
import com.ehviewer.core.ui.component.CouiIcon
import com.ehviewer.core.ui.component.SquircleShape
import com.ehviewer.core.ui.component.UiIcon
import com.ehviewer.core.ui.component.UiIconRenderer
import com.ehviewer.core.ui.util.LocalWindowLayout
import com.ehviewer.core.ui.util.ifNotNullThen
import com.ehviewer.core.ui.util.ifTrueThen
import com.hippo.ehviewer.client.EhTagDatabase
import com.hippo.ehviewer.client.EhTagDatabase.suggestion
import eu.kanade.tachiyomi.util.view.setSecureScreen
import kotlin.coroutines.resume
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import io.github.suqi8.coui.kmp.basic.Checkbox as MiuixCheckbox
import io.github.suqi8.coui.kmp.basic.Icon as MiuixIcon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.RadioButton as MiuixRadioButton
import io.github.suqi8.coui.kmp.basic.Text as MiuixText
import io.github.suqi8.coui.kmp.basic.TextButton as MiuixTextButton
import io.github.suqi8.coui.kmp.basic.TextField as MiuixTextField
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Add
import io.github.suqi8.coui.kmp.icon.extended.Close
import io.github.suqi8.coui.kmp.icon.extended.Create
import io.github.suqi8.coui.kmp.icon.extended.Ok
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.layout.DialogDefaults as MiuixDialogDefaults
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.layout.WindowDialog
import com.itos.coui.dialog.Dialog as CouiDialog
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogActionStyle
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.dialog.SingleChoiceDialog as CouiSingleChoiceDialog
import com.itos.coui.dialog.CouiSingleChoiceItem
import com.itos.coui.menu.rememberCouiWindowBackdrop
import com.itos.coui.theme.CouiTheme

/**
 * 安全恢复协程：弹层可能在点击回调执行前被外部取消（如返回键、导航切换），
 * 未判活的 resume 会抛 IllegalStateException 并让调用链崩溃。
 */
internal fun <T> CancellableContinuation<T>.safeResume(value: T) {
    if (isActive) resume(value)
}

fun interface ActionScope {
    fun onSelect(action: String, that: suspend () -> Unit)
}

/**
 * 弹层是否必须走紧凑形态。
 *
 * Miuix 的弹层只在「宽 ≥840dp 且高 ≥480dp」时限制内容高度，横屏手机（如 800x412dp）
 * 下不受限，过高的内容会被窗口直接裁切。
 */
@Composable
private fun isCompactDialogLayout(): Boolean = LocalWindowLayout.current.isShortLandscape

interface DialogScope<R> {
    var expectedValue: R
}

typealias MutableComposable = MutableState<(@Composable BoxScope.() -> Unit)?>

class DialogState(val mutex: MutatorMutex = MutatorMutex()) : MutableComposable by mutableStateOf(null) {
    @Composable
    fun rememberLocal() = remember { DialogState(mutex) }

    @Composable
    context(scope: BoxScope)
    fun Place() = value?.let { it(scope) }

    fun dismiss() {
        value = null
    }
}

context(state: DialogState)
suspend inline fun <R> dialog(crossinline block: @Composable BoxScope.(CancellableContinuation<R>) -> Unit) = state.mutex.mutate {
    try {
        suspendCancellableCoroutine { cont -> state.value = { block(cont) } }
    } finally {
        state.dismiss()
    }
}

context(_: DialogState)
suspend fun <R> awaitResult(
    initial: R,
    @StringRes title: Int? = null,
    invalidator: (suspend Raise<String>.(R) -> Unit)? = null,
    block: @Composable DialogScope<R>.(String?) -> Unit,
): R = dialog { cont ->
    val state = remember(cont) { mutableStateOf(initial) }
    var errorMsg by remember(cont) { mutableStateOf<String?>(null) }
    val impl = remember(cont) {
        object : DialogScope<R> {
            override var expectedValue by state
        }
    }
    if (invalidator != null) {
        LaunchedEffect(state) {
            snapshotFlow { state.value }.collectLatest {
                errorMsg = either { invalidator(it) }.leftOrNull()
            }
        }
    }
    WindowDialog(
        show = true,
        onDismissRequest = { cont.cancel() },
        title = title?.let { stringResource(id = it) },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
        ) {
            block(impl, errorMsg)
        }
        DialogButtonBar(
            negative = DialogButtonBarAction(
                text = stringResource(id = android.R.string.cancel),
                onClick = { cont.cancel() },
            ),
            positive = DialogButtonBarAction(
                text = stringResource(id = android.R.string.ok),
                enabled = invalidator == null || errorMsg == null,
                recommended = true,
                onClick = {
                    if (invalidator == null || errorMsg == null) {
                        cont.safeResume(state.value)
                    }
                },
            ),
        )
    }
}

context(_: Context, _: DialogState)
suspend fun awaitSelectTags(): List<String> = dialog { cont ->
    val selected = remember { mutableStateListOf<String>() }
    val state = rememberTextFieldState()
    var suggestionTranslate by rememberMutableStateInDataStore("SuggestionTranslate") { false }
    PausableAlertDialog(
        confirmButton = {
            MiuixTextButton(
                text = stringResource(id = android.R.string.ok),
                onClick = { cont.safeResume(selected.toList()) },
            )
        },
        dismissButton = {
            MiuixTextButton(
                text = stringResource(id = android.R.string.cancel),
                onClick = { cont.cancel() },
            )
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MiuixText(text = stringResource(id = R.string.action_add_tag))
                if (EhTagDatabase.translatable) {
                    Spacer(modifier = Modifier.weight(1f))
                    MiuixText(
                        text = stringResource(id = R.string.translate_tag_for_tagger),
                        style = COUITheme.textStyles.bodyL,
                    )
                    MiuixCheckbox(
                        state = ToggleableState(suggestionTranslate),
                        onClick = { suggestionTranslate = !suggestionTranslate },
                    )
                }
            }
        },
        text = {
            Column {
                if (selected.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 8.dp),
                    ) {
                        selected.forEach { text ->
                            Row(
                                modifier = Modifier
                                    .clip(SquircleShape(8.dp))
                                    .background(COUITheme.colorScheme.containerTheme)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                MiuixText(
                                    text = text,
                                    overflow = TextOverflow.Ellipsis,
                                    maxLines = 1,
                                    style = COUITheme.textStyles.bodyS,
                                    color = COUITheme.colorScheme.primaryText,
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                CouiIcon(
                                    symbol = COUIIcons.Close,
                                    contentDescription = null,
                                    tint = COUITheme.colorScheme.primaryText,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable { selected -= text },
                                )
                            }
                        }
                    }
                }
                MiuixTextField(
                    state = state,
                    label = stringResource(id = R.string.action_add_tag_tip),
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                val text = state.text.toString().trim()
                                if (text.isNotEmpty()) {
                                    selected += text
                                    state.clearText()
                                }
                            },
                        ) {
                            CouiIcon(
                                symbol = COUIIcons.Add,
                                contentDescription = stringResource(id = R.string.action_add_tag),
                            )
                        }
                    },
                )
                val query = state.text.toString().trim().takeIf { s -> s.isNotEmpty() }
                var items by remember { mutableStateOf(emptyList<EhTagDatabase.Tag>()) }
                LaunchedEffect(suggestionTranslate, query) {
                    items = query?.let { suggestion(query, suggestionTranslate).take(15) }.orEmpty()
                }
                if (items.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 180.dp)
                            .clip(SquircleShape(8.dp))
                            .background(COUITheme.colorScheme.cardBackground),
                    ) {
                        items(items.size) { i ->
                            val (tag, hint) = items[i]
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (tag.endsWith(':')) {
                                            state.setTextAndPlaceCursorAtEnd(tag)
                                        } else {
                                            selected += tag
                                            state.clearText()
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                            ) {
                                MiuixText(
                                    text = tag,
                                    overflow = TextOverflow.Ellipsis,
                                    maxLines = 2,
                                    style = COUITheme.textStyles.bodyL,
                                )
                                if (hint != null) {
                                    MiuixText(
                                        text = hint,
                                        overflow = TextOverflow.Ellipsis,
                                        maxLines = 1,
                                        color = COUITheme.colorScheme.labelSecondary,
                                        style = COUITheme.textStyles.bodyS,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        idleIcon = UiIcon.Symbol(COUIIcons.Create),
    )
}

context(_: DialogState)
suspend fun awaitInputText(
    initial: String = "",
    title: String? = null,
    hint: String? = null,
    isNumber: Boolean = false,
    @StringRes confirmText: Int = android.R.string.ok,
    onUserDismiss: (() -> Unit)? = null,
    invalidator: (suspend Raise<String>.(String) -> Unit)? = null,
) = dialog { cont ->
    val coroutineScope = rememberCoroutineScope()
    var text by remember(cont) { mutableStateOf(initial) }
    var error by remember(cont) { mutableStateOf<String?>(null) }
    var validating by remember(cont) { mutableStateOf(false) }
    WindowDialog(
        show = true,
        onDismissRequest = {
            cont.cancel()
            onUserDismiss?.invoke()
        },
        title = title,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
        ) {
            Column {
                MiuixTextField(
                    value = text,
                    onValueChange = {
                        text = it
                        error = null
                    },
                    label = hint.orEmpty(),
                    singleLine = true,
                    keyboardOptions = if (isNumber) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (error != null) {
                    MiuixText(
                        text = error!!,
                        color = COUITheme.colorScheme.error,
                        style = COUITheme.textStyles.bodyL,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp),
                    )
                }
            }
        }
        DialogButtonBar(
            negative = DialogButtonBarAction(
                text = stringResource(id = android.R.string.cancel),
                onClick = {
                    cont.cancel()
                    onUserDismiss?.invoke()
                },
            ),
            positive = DialogButtonBarAction(
                text = stringResource(id = confirmText),
                enabled = !validating,
                recommended = true,
                onClick = {
                    if (invalidator == null) {
                        cont.safeResume(text)
                    } else if (!validating) {
                        validating = true
                        coroutineScope.launch {
                            try {
                                error = either { invalidator(text) }.leftOrNull()
                                if (error == null) cont.safeResume(text)
                            } finally {
                                validating = false
                            }
                        }
                    }
                },
            ),
        )
    }
}

context(_: DialogState)
suspend fun awaitInputTextWithCheckBox(
    initial: String = "",
    @StringRes title: Int? = null,
    @StringRes hint: Int? = null,
    checked: Boolean,
    @StringRes checkBoxText: Int,
    isNumber: Boolean = false,
    invalidator: (suspend Raise<String>.(String, Boolean) -> Unit)? = null,
): Pair<String, Boolean> = dialog { cont ->
    val coroutineScope = rememberCoroutineScope()
    var text by remember(cont) { mutableStateOf(initial) }
    var error by remember(cont) { mutableStateOf<String?>(null) }
    var validating by remember(cont) { mutableStateOf(false) }
    var checkedState by remember { mutableStateOf(checked) }
    WindowDialog(
        show = true,
        onDismissRequest = { cont.cancel() },
        title = title?.let { stringResource(id = it) },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
        ) {
            Column {
                MiuixTextField(
                    value = text,
                    onValueChange = {
                        text = it
                        error = null
                    },
                    label = hint?.let { stringResource(id = it) }.orEmpty(),
                    singleLine = true,
                    keyboardOptions = if (isNumber) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (error != null) {
                    MiuixText(
                        text = error!!,
                        color = COUITheme.colorScheme.error,
                        style = COUITheme.textStyles.bodyL,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp),
                    )
                }
            }
            LabeledCheckbox(
                modifier = Modifier.fillMaxWidth(),
                checked = checkedState,
                onCheckedChange = { checkedState = !checkedState },
                label = stringResource(checkBoxText),
            )
        }
        DialogButtonBar(
            negative = DialogButtonBarAction(
                text = stringResource(id = android.R.string.cancel),
                onClick = { cont.cancel() },
            ),
            positive = DialogButtonBarAction(
                text = stringResource(id = android.R.string.ok),
                enabled = !validating,
                recommended = true,
                onClick = {
                    if (invalidator == null) {
                        cont.safeResume(text to checkedState)
                    } else if (!validating) {
                        validating = true
                        coroutineScope.launch {
                            try {
                                error = either { invalidator(text, checkedState) }.leftOrNull()
                                if (error == null) cont.safeResume(text to checkedState)
                            } finally {
                                validating = false
                            }
                        }
                    }
                },
            ),
        )
    }
}

context(_: DialogState)
suspend fun awaitConfirmationOrCancel(
    @StringRes confirmText: Int = android.R.string.ok,
    @StringRes dismissText: Int = android.R.string.cancel,
    @StringRes title: Int? = null,
    showConfirmButton: Boolean = true,
    showCancelButton: Boolean = true,
    onCancelButtonClick: () -> Unit = {},
    secure: Boolean = false,
    text: @Composable (() -> Unit)? = null,
) = dialog<Unit> { cont ->
    // 原生 COUI 确认弹窗：主/次按钮由 CouiDialogAction 统一绘制并带材质模糊。
    val windowBackdrop = rememberCouiWindowBackdrop()
    val dialogMaterial = if (CouiDialogDefaults.isMaterialSupported() && windowBackdrop != null) {
        CouiDialogDefaults.material(CouiTheme.isDark)
    } else {
        null
    }
    CouiDialog(
        onDismissRequest = { cont.cancel() },
        confirmAction = CouiDialogAction(
            text = stringResource(id = confirmText),
            enabled = showConfirmButton,
            style = CouiDialogActionStyle.Primary,
            onClick = { cont.safeResume(Unit) },
        ),
        dismissAction = if (showCancelButton) {
            CouiDialogAction(
                text = stringResource(id = dismissText),
                style = CouiDialogActionStyle.Secondary,
                onClick = {
                    onCancelButtonClick()
                    cont.cancel()
                },
            )
        } else {
            null
        },
        title = title?.let { stringResource(id = it) },
        material = dialogMaterial,
        backdrop = windowBackdrop,
    ) {
        if (secure) {
            SecureDialogWindow()
        }
        if (text != null) {
            // 原生 Dialog 的 contentSlot 本身不带内容边距：统一按原生 24dp 内容边距留白，
            // 无标题（如设置-Eh-账号凭据弹窗）时补足顶部 24dp，避免内容贴住弹窗上沿。
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CouiDialogDefaults.contentPadding)
                    .padding(top = if (title == null) CouiDialogDefaults.titleTop else 8.dp, bottom = 16.dp),
            ) {
                text()
            }
        }
    }
}

context(_: DialogState)
suspend fun awaitSelectDate(
    @StringRes title: Int,
    initialSelectedDateMillis: Long? = null,
    initialDisplayedMonthMillis: Long? = initialSelectedDateMillis,
    yearRange: IntRange = DatePickerDefaults.YearRange,
    initialDisplayMode: DisplayMode = DisplayMode.Picker,
    selectableDates: SelectableDates = DatePickerDefaults.AllDates,
    showModeToggle: Boolean = true,
): Long = dialog { cont ->
    // 横屏矮视口放不下 568dp 高的日历选择器，改用紧凑的输入模式避免被窗口裁切
    val displayMode = if (isCompactDialogLayout()) DisplayMode.Input else initialDisplayMode
    val state = rememberDatePickerState(
        initialSelectedDateMillis,
        initialDisplayedMonthMillis,
        yearRange,
        displayMode,
        selectableDates,
    )
    WindowDialog(
        show = true,
        onDismissRequest = { cont.cancel() },
        maxWidth = 560.dp,
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp)) {
            DatePicker(
                state = state,
                title = {
                    MiuixText(
                        text = stringResource(id = title),
                        modifier = Modifier.padding(DatePickerTitlePadding),
                        style = COUITheme.textStyles.headlineS,
                    )
                },
                showModeToggle = showModeToggle,
            )
        }
        DialogButtonBar(
            negative = DialogButtonBarAction(
                text = stringResource(id = android.R.string.cancel),
                onClick = { cont.cancel() },
            ),
            positive = DialogButtonBarAction(
                text = stringResource(id = android.R.string.ok),
                recommended = true,
                onClick = { state.selectedDateMillis?.let { cont.safeResume(it) } ?: cont.cancel() },
            ),
        )
    }
}

context(_: DialogState)
suspend fun <R> showNoButton(respectDefaultWidth: Boolean = true, block: @Composable CancellableContinuation<R>.() -> Unit): R = dialog { cont ->
    WindowDialog(
        show = true,
        onDismissRequest = { cont.cancel() },
        maxWidth = if (!respectDefaultWidth) 560.dp else MiuixDialogDefaults.MaxWidth,
    ) {
        block(cont)
    }
}

context(_: DialogState)
suspend fun awaitSelectTime(
    title: String,
    initialHour: Int,
    initialMinute: Int,
) = dialog { cont ->
    val state = rememberTimePickerState(initialHour, initialMinute)
    WindowDialog(
        show = true,
        onDismissRequest = { cont.cancel() },
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MiuixText(
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                text = title,
                style = COUITheme.textStyles.headlineS,
            )
            // 横屏矮视口放不下表盘时钟，改用紧凑的输入模式
            if (isCompactDialogLayout()) {
                TimeInput(state = state)
            } else {
                TimePicker(state = state)
            }
        }
        DialogButtonBar(
            negative = DialogButtonBarAction(
                text = stringResource(id = android.R.string.cancel),
                onClick = { cont.cancel() },
            ),
            positive = DialogButtonBarAction(
                text = stringResource(id = android.R.string.ok),
                recommended = true,
                onClick = { cont.safeResume(state.hour to state.minute) },
            ),
        )
    }
}

context(_: DialogState)
suspend fun awaitSingleChoice(
    items: List<String>,
    selected: Int,
    @StringRes title: Int? = null,
): Int = showNoButton {
    Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
        title?.let {
            MiuixText(
                text = stringResource(id = it),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                style = COUITheme.textStyles.headlineS,
            )
        }
        items.forEachIndexed { index, text ->
            BasicComponent(
                startAction = {
                    MiuixRadioButton(selected = index == selected, onClick = null)
                },
                onClick = { safeResume(index) },
                role = Role.RadioButton,
                holdDownState = index == selected,
            ) {
                MiuixText(text = text, style = COUITheme.textStyles.bodyXL)
            }
        }
    }
}

context(_: DialogState)
suspend fun awaitSelectItem(
    items: List<String>,
    @StringRes title: Int? = null,
    selected: Int = -1,
    respectDefaultWidth: Boolean = true,
) = awaitSelectItem(items, title?.right(), selected, respectDefaultWidth)

context(_: DialogState)
suspend fun awaitSelectItem(
    items: List<String>,
    title: Either<String, Int>?,
    selected: Int = -1,
    @Suppress("UNUSED_PARAMETER") respectDefaultWidth: Boolean = true,
): Int = dialog { cont ->
    val dialogTitle = title?.fold({ it }, { stringResource(id = it) })
        ?.takeIf { it.isNotBlank() } ?: stringResource(id = R.string.let_me_select)
    val entries = items.mapIndexed { index, text ->
        CouiSingleChoiceItem(value = index, text = text.ifBlank { "—" })
    }
    CouiSingleChoiceDialog(
        visible = true,
        title = dialogTitle,
        items = entries,
        selectedValue = selected.takeIf { it in items.indices },
        onItemSelected = { cont.safeResume(it) },
        onDismissRequest = { cont.cancel() },
        placement = com.itos.coui.dialog.CouiDialogPlacement.Center,
    )
}

context(_: DialogState)
suspend inline fun awaitSelectAction(
    @StringRes title: Int? = null,
    selected: Int = -1,
    builder: ActionScope.() -> Unit,
): suspend () -> Unit {
    val (items, actions) = buildList { builder { action, that -> add(action to that) } }.unzip()
    val index = awaitSelectItem(items, title, selected)
    return actions[index]
}

context(_: DialogState)
suspend fun awaitSelectItemWithCheckBox(
    items: List<String>,
    @StringRes title: Int,
    @StringRes checkBoxText: Int,
    selected: Int = -1,
    initialChecked: Boolean = false,
): Pair<Int, Boolean> = showNoButton {
    var checked by remember { mutableStateOf(initialChecked) }
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        MiuixText(
            text = stringResource(id = title),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            style = COUITheme.textStyles.headlineS,
        )
        FastScrollLazyColumn {
            itemsIndexed(items) { index, text ->
                BasicComponent(
                    onClick = { safeResume(index to checked) },
                    role = Role.RadioButton,
                    holdDownState = index == selected,
                ) {
                    CheckableItem(
                        text = text,
                        checked = index == selected,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        LabeledCheckbox(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            checked = checked,
            onCheckedChange = { checked = !checked },
            label = stringResource(checkBoxText),
        )
    }
}

context(_: DialogState)
suspend fun awaitSelectItemWithIcon(
    items: List<Pair<UiIcon, Int>>,
    title: String,
): Int = showNoButton {
    LazyColumn {
        stickyHeader {
            MiuixText(
                text = title,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                style = COUITheme.textStyles.headlineS,
            )
        }
        itemsIndexed(items) { index, (icon, text) ->
            BasicComponent(
                startAction = {
                    UiIconRenderer(
                        icon = icon,
                        contentDescription = null,
                        tint = COUITheme.colorScheme.labelPrimary,
                    )
                },
                onClick = { safeResume(index) },
                role = Role.Button,
                holdDownState = false,
            ) {
                MiuixText(
                    text = stringResource(id = text),
                    style = COUITheme.textStyles.bodyXL,
                )
            }
        }
    }
}

context(_: DialogState)
suspend fun awaitSelectItemWithIconAndTextField(
    items: List<Pair<UiIcon, String>>,
    @StringRes title: Int,
    @StringRes hint: Int,
    initialNote: String,
    maxChar: Int,
): Pair<Int, String> = showNoButton(false) {
    val note = rememberTextFieldState(initialNote)
    Column {
        MiuixText(
            text = stringResource(id = title),
            modifier = Modifier.padding(horizontal = 16.dp).padding(top = 16.dp),
            style = COUITheme.textStyles.headlineS,
        )
        // 圆形布局是正方形，横屏矮视口下按窗口高度收缩，避免超出窗口被裁切
        CircularLayout(
            modifier = Modifier
                .fillMaxWidth(if (isCompactDialogLayout()) 0.5F else 1F)
                .aspectRatio(1F),
            placeFirstItemInCenter = true,
        ) {
            MiuixTextField(
                state = note,
                modifier = Modifier.fillMaxWidth(0.45F).aspectRatio(1F),
                label = stringResource(id = hint),
                trailingIcon = {
                    if (note.text.isNotEmpty()) {
                        IconButton(onClick = { note.clearText() }) {
                            CouiIcon(
                                symbol = COUIIcons.Close,
                                contentDescription = stringResource(id = R.string.clear_all),
                            )
                        }
                    }
                },
            )
            items.forEachIndexed { index, (icon, text) ->
                Column(
                    modifier = Modifier
                        .clip(IconWithTextCorner)
                        .clickable(role = Role.Button) { safeResume(index to note.text.toString()) }
                        .fillMaxWidth(0.2F),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    UiIconRenderer(icon = icon, contentDescription = null, tint = COUITheme.colorScheme.labelPrimary)
                    MiuixText(
                        text = text,
                        textAlign = TextAlign.Center,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 2,
                        style = COUITheme.textStyles.bodyS,
                    )
                }
            }
        }
        // 收藏备注有长度上限，必须显示已用字节数，否则超限时用户不知道原因
        MiuixText(
            text = "${note.text.toString().toByteArray().size} / $maxChar",
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            textAlign = TextAlign.End,
            style = COUITheme.textStyles.bodyS,
        )
    }
}

@Composable
private fun CheckableItem(text: String, checked: Boolean, modifier: Modifier = Modifier) {
    val textStyle = COUITheme.textStyles.bodyXL
    val checkedColor = COUITheme.colorScheme.primary
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MiuixText(
            text = text,
            style = if (checked) textStyle.copy(color = checkedColor) else textStyle,
            modifier = Modifier.weight(1f),
        )
        if (checked) {
            CouiIcon(
                symbol = COUIIcons.Ok,
                contentDescription = null,
                tint = checkedColor,
            )
        }
    }
}

private val IconWithTextCorner = SquircleShape(8.dp)

/**
 * 给当前弹窗所在的窗口加上 FLAG_SECURE，禁止截图与录屏。
 *
 * Miuix 的 WindowDialog 不接受 DialogProperties，只能在内容里拿到弹窗自己的窗口。
 * 用于展示身份 Cookie 的弹窗，避免凭据通过截图泄露。
 */
@Composable
private fun SecureDialogWindow() {
    val view = LocalView.current
    DisposableEffect(view) {
        val window = (view.parent as? DialogWindowProvider)?.window
        window?.setSecureScreen(true)
        onDispose { window?.setSecureScreen(false) }
    }
} private val DatePickerTitlePadding = PaddingValues(start = 24.dp, end = 12.dp, top = 16.dp)

val LocalGlobalDialogState = compositionLocalOf<DialogState> { error("CompositionLocal LocalDialogState not present!") }
