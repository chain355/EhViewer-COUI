package com.hippo.ehviewer.util

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ehviewer.core.i18n.R
import com.hippo.ehviewer.ui.tools.DialogState
import kotlin.coroutines.intrinsics.COROUTINE_SUSPENDED
import kotlin.coroutines.intrinsics.startCoroutineUninterceptedOrReturn
import kotlin.coroutines.intrinsics.suspendCoroutineUninterceptedOrReturn
import com.itos.coui.dialog.LoadingDialog
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.menu.rememberCouiWindowBackdrop
import com.itos.coui.theme.CouiTheme

@Composable
fun ProgressDialog() {
    // 原生 COUI 加载弹窗：居中旋转指示器 + 提示文字，材质模糊与取消逻辑由库统一管理。
    val windowBackdrop = rememberCouiWindowBackdrop()
    val material = if (CouiDialogDefaults.isMaterialSupported() && windowBackdrop != null) {
        CouiDialogDefaults.material(CouiTheme.isDark)
    } else null
    LoadingDialog(
        visible = true,
        message = stringResource(id = R.string.please_wait),
        material = material,
        backdrop = windowBackdrop,
    )
}

context(state: DialogState)
suspend fun <R> bgWork(work: suspend () -> R) = state.mutex.mutate {
    try {
        suspendCoroutineUninterceptedOrReturn { cont ->
            work.startCoroutineUninterceptedOrReturn(cont).also { r ->
                if (r == COROUTINE_SUSPENDED) state.value = { ProgressDialog() }
            }
        }
    } finally {
        state.dismiss()
    }
}
