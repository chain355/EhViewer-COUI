package com.hippo.ehviewer.ui.settings

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContract
import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.integerArrayResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.ehviewer.core.ui.component.UiIcon
import com.ehviewer.core.ui.component.UiIconRenderer
import com.ehviewer.core.util.logcat
import com.hippo.ehviewer.ui.openBrowser
import com.hippo.ehviewer.ui.tools.safeResume
import com.hippo.ehviewer.util.AppLog
import com.hippo.ehviewer.util.ProgressDialog
import com.itos.coui.layout.CouiPageDefaults
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import com.ramcosta.composedestinations.spec.DirectionDestinationSpec
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.preference.OverlayDropdownPreference
import io.github.suqi8.coui.kmp.preference.SliderPreference
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import kotlin.concurrent.atomics.AtomicReference
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** 设置条目左侧图标统一 20dp、跟随正文黑白（深浅色自动反转）。 */
@Composable
fun SettingIcon(icon: UiIcon, modifier: Modifier = Modifier) {
    UiIconRenderer(
        icon = icon,
        contentDescription = null,
        modifier = modifier.size(20.dp),
        tint = CouiPageDefaults.themeColors().title,
    )
}

@Composable
private fun SettingIconSlot(icon: UiIcon?): (@Composable () -> Unit)? = icon?.let { { SettingIcon(it) } }

@Composable
fun PreferenceHeader(
    icon: UiIcon,
    @StringRes title: Int,
    childRoute: DirectionDestinationSpec,
    navigator: DestinationsNavigator,
) {
    ArrowPreference(
        title = stringResource(title),
        startAction = { SettingIcon(icon) },
        onClick = { navigator.navigate(childRoute) },
    )
}

@Composable
fun Preference(
    title: String,
    summary: String? = null,
    icon: UiIcon? = null,
    onClick: () -> Unit = {},
) {
    BasicComponent(
        title = title,
        summary = summary,
        startAction = SettingIconSlot(icon),
        onClick = onClick,
    )
}

@Composable
fun SwitchPreference(
    title: String,
    summary: String? = null,
    state: MutableState<Boolean>,
    enabled: Boolean = true,
    icon: UiIcon? = null,
) {
    SwitchPreference(
        checked = state.value,
        onCheckedChange = {
            state.value = it
            AppLog.log("Settings", "开关 $title = $it")
        },
        title = title,
        summary = summary,
        startAction = SettingIconSlot(icon),
        enabled = enabled,
    )
}

@Composable
fun IntSliderPreference(
    maxValue: Int,
    minValue: Int = 0,
    step: Int = maxValue - minValue - 1,
    title: String,
    summary: String? = null,
    state: MutableState<Int>,
    enabled: Boolean = true,
    continuous: Boolean = false,
    display: (Int) -> Int = { it },
    icon: UiIcon? = null,
) {
    // 拖动过程中只更新本地状态，松手时才写回偏好设置，避免每帧写一次 DataStore
    var sliderValue by remember { mutableFloatStateOf(state.value.toFloat()) }
    LaunchedEffect(state.value) { sliderValue = state.value.toFloat() }
    SliderPreference(
        value = sliderValue,
        onValueChange = { sliderValue = it },
        onValueChangeFinished = {
            val newValue = sliderValue.toInt()
            state.value = newValue
            AppLog.log("Settings", "滑块 $title = $newValue")
        },
        title = title,
        summary = summary,
        startAction = SettingIconSlot(icon),
        valueRange = minValue.toFloat()..maxValue.toFloat(),
        steps = if (continuous) 0 else step,
        showKeyPoints = !continuous,
        valueText = "${display(sliderValue.toInt())}",
        enabled = enabled,
    )
}

@Composable
fun UrlPreference(title: String, url: String, icon: UiIcon? = null) = with(LocalContext.current) {
    ArrowPreference(
        title = title,
        summary = url,
        startAction = SettingIconSlot(icon),
        onClick = { openBrowser(url) },
    )
}

@Composable
fun HtmlPreference(
    title: String,
    summary: AnnotatedString? = null,
    icon: UiIcon? = null,
    onClick: () -> Unit = {},
) {
    BasicComponent(
        title = title,
        summary = summary?.text,
        startAction = SettingIconSlot(icon),
        onClick = onClick,
    )
}

@Composable
fun SimpleMenuPreferenceInt(
    title: String,
    summary: String? = null,
    @ArrayRes entry: Int,
    @ArrayRes entryValueRes: Int,
    state: MutableState<Int>,
    icon: UiIcon? = null,
) {
    val entryArray = stringArrayResource(id = entry)
    val valuesArray = integerArrayResource(id = entryValueRes)
    check(entryArray.size == valuesArray.size)
    val selectedIndex = valuesArray.indexOf(state.value).coerceAtLeast(0)
    OverlayDropdownPreference(
        title = title,
        summary = summary,
        items = entryArray.toList(),
        selectedIndex = selectedIndex,
        startAction = SettingIconSlot(icon),
        // 未显式给出说明时必须展示当前选中项，否则用户看不到自己选了什么
        showValue = true,
        onSelectedIndexChange = { index ->
            if (index in valuesArray.indices) {
                state.value = valuesArray[index]
            }
        },
    )
}

@Composable
fun WorkPreference(
    title: String,
    summary: String? = null,
    icon: UiIcon? = null,
    confirm: (suspend () -> Unit)? = null,
    work: suspend CoroutineScope.() -> Unit,
) {
    val coroutineScope = rememberCoroutineScope { Dispatchers.IO }
    var completed by remember { mutableStateOf(true) }
    if (!completed) {
        ProgressDialog()
    }
    BasicComponent(
        title = title,
        summary = summary,
        startAction = SettingIconSlot(icon),
        onClick = {
            if (completed) {
                coroutineScope.launch {
                    try {
                        confirm?.invoke()
                        withContext(Dispatchers.Main.immediate) { completed = false }
                        AppLog.log("Work", "开始执行: $title")
                        val finished = withTimeoutOrNull(120_000L) { work() }
                        if (finished == null) {
                            AppLog.log("Work", "执行超时: $title")
                        } else {
                            AppLog.log("Work", "执行完成: $title")
                        }
                    } finally {
                        // completed 是 Compose 状态，只能在主线程写，不能从 IO worker 直接改
                        withContext(NonCancellable + Dispatchers.Main.immediate) { completed = true }
                    }
                }
            }
        },
    )
}

@Composable
fun <I, O> LauncherPreference(
    title: String,
    summary: String? = null,
    contract: ActivityResultContract<I, O>,
    key: I,
    icon: UiIcon? = null,
    work: suspend CoroutineScope.(O) -> Unit,
) {
    val coroutineScope = rememberCoroutineScope { Dispatchers.IO }
    val callback = remember { AtomicReference<(O) -> Unit> {} }
    val launcher = rememberLauncherForActivityResult(contract = contract) { callback.exchange { }.invoke(it) }
    var completed by remember { mutableStateOf(true) }
    if (!completed) {
        ProgressDialog()
    }
    BasicComponent(
        title = title,
        summary = summary,
        startAction = SettingIconSlot(icon),
        onClick = {
            // 连点保护：上一次请求还没拿到结果时再点会覆盖 callback，并使前一个等待永久挂起
            if (completed) {
                completed = false
                coroutineScope.launch {
                    try {
                        val o = suspendCancellableCoroutine { cont ->
                            callback.store { cont.safeResume(it) }
                            // ActivityResultLauncher.launch 只能在主线程发起，IO worker 上会抛 IllegalStateException
                            coroutineScope.launch(Dispatchers.Main) {
                                try {
                                    launcher.launch(key)
                                } catch (e: ActivityNotFoundException) {
                                    // 没有 Activity 能处理该请求：撤掉等待，避免点击后永久转圈
                                    callback.exchange { }
                                    logcat(e)
                                    cont.cancel()
                                }
                            }
                        }
                        work(o)
                    } finally {
                        // completed 是 Compose 状态，只能在主线程写
                        withContext(NonCancellable + Dispatchers.Main.immediate) { completed = true }
                    }
                }
            }
        },
    )
}
