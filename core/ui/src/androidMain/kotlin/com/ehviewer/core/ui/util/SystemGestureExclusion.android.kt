package com.ehviewer.core.ui.util

import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.ui.Modifier

fun Modifier.excludeSystemGesture(): Modifier = systemGestureExclusion()
