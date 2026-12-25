package com.hippo.ehviewer.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.ehviewer.core.ui.component.RollingNumber
import com.ehviewer.core.ui.component.SquircleShape
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun FundsItem(
    type: String,
    amount: Int,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = COUITheme.textStyles.bodyL,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .clip(SquircleShape(4.dp))
                .background(COUITheme.colorScheme.primary.copy(alpha = 0.15f))
                .padding(horizontal = 6.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = type,
                style = COUITheme.textStyles.bodyXS,
                color = COUITheme.colorScheme.primary,
            )
        }
        RollingNumber(number = amount, style = textStyle, separator = true)
        if (type == "GP") {
            Text(text = "k", style = textStyle)
        }
    }
}
