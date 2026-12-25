package io.github.suqi8.coui.kmp.blur.sensor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

@Stable
data class DeviceTilt(
    val pitch: Float,
    val roll: Float,
    val gravityX: Float = 0f,
    val gravityY: Float = 0f,
) {
    companion object {
        val Zero = DeviceTilt(0f, 0f, 0f, -1f)
    }
}

@Composable
fun rememberDeviceTilt(smoothing: Float = 0.15f): State<DeviceTilt> =
    remember { mutableStateOf(DeviceTilt.Zero) }
