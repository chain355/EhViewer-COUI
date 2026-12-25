// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.basic

import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import com.itos.coui.checkbox.Checkbox as CouiNativeCheckbox

/** 兼容旧签名，绘制统一委托 COUI-Kit 原生 Checkbox；点击语义由宿主行或本组件提供。 */
@Composable
fun Checkbox(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    colors: Any? = null,
    enabled: Boolean = true,
    style: Any? = null,
) {
    val m = if (onClick != null) {
        modifier.triStateToggleable(
            state = state,
            onClick = onClick,
            enabled = enabled,
            role = Role.Checkbox,
        )
    } else modifier
    CouiNativeCheckbox(modifier = m, checked = state == ToggleableState.On, enabled = enabled)
}
