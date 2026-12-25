package com.hippo.ehviewer.ui.main

import androidx.compose.foundation.MarqueeSpacing
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ehviewer.core.i18n.R
import com.hippo.ehviewer.client.parser.Torrent
import com.hippo.ehviewer.client.parser.format
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun TorrentList(
    items: List<Torrent>,
    onItemClick: (Torrent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(R.string.torrents)
    Column(
        modifier = modifier.padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = title, style = COUITheme.textStyles.headlineM)
        val labelStyle = COUITheme.textStyles.bodyS
        LazyColumn(
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(items) {
                BasicComponent(
                    onClick = { onItemClick(it) },
                    role = Role.Button,
                ) {
                    Text(
                        text = it.name,
                        modifier = Modifier.basicMarquee(
                            spacing = MarqueeSpacing(16.dp),
                            velocity = 60.dp,
                        ),
                        color = COUITheme.colorScheme.primary,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = it.posted,
                            modifier = Modifier.weight(2.5f),
                            color = if (it.outdated) COUITheme.colorScheme.error else COUITheme.colorScheme.labelSecondary,
                            style = labelStyle,
                        )
                        Text(
                            text = it.uploader,
                            modifier = Modifier.weight(2.5f),
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1,
                            style = labelStyle,
                        )
                        Text(
                            text = it.size,
                            modifier = Modifier.weight(2f),
                            style = labelStyle,
                            textAlign = TextAlign.End,
                        )
                        Text(
                            text = it.format(),
                            modifier = Modifier.weight(3f),
                            style = labelStyle,
                            textAlign = TextAlign.End,
                        )
                    }
                }
            }
        }
    }
}
