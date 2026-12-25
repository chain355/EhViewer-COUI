package io.github.suqi8.coui.kmp.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.ehviewer.core.ui.component.CouiMaterialEffects
import com.ehviewer.core.ui.component.LocalBackdrop
import io.github.suqi8.coui.kmp.theme.COUITheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OverlayDialog(
    show: Boolean,
    modifier: Modifier = Modifier,
    backgroundModifier: Modifier = Modifier,
    title: String? = null,
    titleColor: Color = COUITheme.colorScheme.labelPrimary,
    summary: String? = null,
    summaryColor: Color = COUITheme.colorScheme.labelSecondary,
    backgroundColor: Color = COUITheme.colorScheme.cardBackground,
    enableWindowDim: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = DpSize(16.dp, 16.dp),
    insideMargin: DpSize = DpSize(16.dp, 16.dp),
    defaultWindowInsetsPadding: Boolean = true,
    renderInRootScaffold: Boolean = true,
    maxWidth: Dp = 360.dp,
    largeScreen: Boolean? = null,
    cornerRadius: Dp? = null,
    materialStroke: Boolean = false,
    materialBlur: Boolean = true,
    customContent: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    if (!show) return
    val backdrop = LocalBackdrop.current
    BasicAlertDialog(
        onDismissRequest = { onDismissRequest?.invoke() },
        modifier = modifier,
    ) {
        CouiMaterialEffects(backdrop = backdrop) {
            Column(
                modifier = Modifier
                    .widthIn(max = maxWidth)
                    .background(
                        color = backgroundColor,
                        shape = RoundedCornerShape(cornerRadius ?: 24.dp),
                    )
                    .padding(horizontal = 16.dp)
                    .padding(top = if (title != null) 20.dp else 16.dp),
            ) {
                if (title != null) {
                    androidx.compose.material3.Text(
                        text = title,
                        color = titleColor,
                        style = COUITheme.textStyles.headlineS,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                    )
                }
                if (summary != null) {
                    androidx.compose.material3.Text(
                        text = summary,
                        color = summaryColor,
                        style = COUITheme.textStyles.bodyM,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                    )
                }
                content()
            }
        }
    }
}
