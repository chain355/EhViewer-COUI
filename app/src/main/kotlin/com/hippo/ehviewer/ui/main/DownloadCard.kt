package com.hippo.ehviewer.ui.main

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ehviewer.core.database.model.DownloadInfo
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.component.CrystalCard
import com.ehviewer.core.ui.component.GalleryListCardRating
import com.ehviewer.core.ui.component.CouiIcon
import com.ehviewer.core.ui.component.SquircleShape
import com.ehviewer.core.ui.util.TransitionsVisibilityScope
import com.ehviewer.core.ui.util.listThumbGenerator
import com.hippo.ehviewer.EhDB
import com.hippo.ehviewer.client.EhUtils
import com.hippo.ehviewer.download.DownloadManager
import com.hippo.ehviewer.util.FileUtils
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.LinearProgressIndicator
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Ok
import io.github.suqi8.coui.kmp.icon.extended.Pause
import io.github.suqi8.coui.kmp.icon.extended.Play
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
context(_: SharedTransitionScope, _: TransitionsVisibilityScope)
fun DownloadCard(
    onClick: () -> Unit,
    onThumbClick: () -> Unit,
    onLongClick: () -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
    info: DownloadInfo,
    selectMode: Boolean,
    showProgress: Boolean,
    minHeight: Dp,
    modifier: Modifier = Modifier,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
): Unit = CrystalCard(
    modifier = modifier.heightIn(min = minHeight),
    onClick = onClick,
    onLongClick = onLongClick,
    interactionSource = interactionSource,
) {
    val thumb = remember {
        movableContentOf<DownloadInfo> {
            with(listThumbGenerator) {
                EhAsyncCropThumb(
                    key = it,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
    val stateFailed = stringResource(R.string.download_state_failed)
    val stateFailed2 = stringResource(R.string.download_state_failed_2, info.legacy)
    val downloadState by DownloadManager.collectDownloadState(info.gid)
    val density = LocalDensity.current
    val minHeightPx = with(density) { minHeight.roundToPx() }
    val thumbWidthPx = with(density) { (minHeight * DEFAULT_RATIO).roundToPx() }
    val horizontalPaddingPx = with(density) { 12.dp.roundToPx() }

    // 两段测量：先按缩略图占位宽度量出标题（最多两行）和底部信息区的真实高度，
    // 再让卡片高度取“配置高度”和“内容高度”的较大值，避免两行标题把评分/分类标签裁掉。
    Layout(
        modifier = Modifier.fillMaxWidth().heightIn(min = minHeight),
        content = {
            if (selectMode) {
                Card { thumb(info) }
            } else {
                Card(onClick = onThumbClick) { thumb(info) }
            }
            Text(
                text = EhUtils.getSuitableTitle(info),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = COUITheme.textStyles.headlineS,
                modifier = Modifier.fillMaxWidth(),
            )
            Column(modifier = Modifier.fillMaxWidth()) {
                if (downloadState != DownloadInfo.STATE_DOWNLOAD) {
                    val stateText = when (downloadState) {
                        DownloadInfo.STATE_NONE -> stringResource(R.string.download_state_none)
                        DownloadInfo.STATE_WAIT -> stringResource(R.string.download_state_wait)
                        DownloadInfo.STATE_FAILED -> if (info.legacy <= 0) stateFailed else stateFailed2
                        DownloadInfo.STATE_FINISH -> {
                            if (showProgress) {
                                val readProgress by remember(info.gid) { EhDB.getReadProgressFlow(info.gid) }.collectAsState(0)
                                if (readProgress > 0) "${readProgress + 1}/${info.pages}P" else "${info.pages}P"
                            } else {
                                "${info.pages}P"
                            }
                        }
                        else -> null // The item has been removed and this will be disposed soon
                    }
                    Row {
                        Text(
                            text = info.uploader.orEmpty(),
                            // 单独占满剩余宽度；不要再叠加 Spacer(weight(1f))，否则上传者名会被提前挤成省略号。
                            modifier = Modifier.alignByBaseline().weight(1f).alpha(if (info.disowned) 0.5f else 1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = COUITheme.textStyles.bodyL,
                            color = COUITheme.colorScheme.labelSecondaryVariant,
                        )
                        Text(
                            text = stateText.orEmpty(),
                            modifier = Modifier.alignByBaseline(),
                            style = COUITheme.textStyles.bodyL,
                            color = COUITheme.colorScheme.labelSecondaryVariant,
                        )
                    }
                } else {
                    var total by remember { mutableIntStateOf(info.total) }
                    var finished by remember { mutableIntStateOf(info.finished) }
                    var speed by remember { mutableLongStateOf(info.speed) }
                    DownloadManager.updatedDownloadInfo(info) {
                        total = this.total
                        finished = this.finished
                        speed = this.speed
                    }
                    if (total <= 0 || finished < 0) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    } else {
                        Row {
                            Text(text = "$finished/${total}P", style = COUITheme.textStyles.bodyS)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(text = FileUtils.humanReadableByteCount(speed.coerceAtLeast(0)) + "/s", style = COUITheme.textStyles.bodyS)
                        }
                        LinearProgressIndicator(
                            progress = (finished.toFloat() / total.toFloat()).coerceIn(0f, 1f),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                Row {
                    Column {
                        // Place the rating near the uploader text as there's more visual space
                        GalleryListCardRating(rating = info.rating, modifier = Modifier.padding(vertical = 2.dp))
                        val categoryColor = EhUtils.getCategoryColor(info.category)
                        val categoryText = EhUtils.getCategory(info.category).uppercase()
                        Text(
                            text = categoryText,
                            modifier = Modifier.clip(SquircleShape(4.dp)).background(categoryColor).padding(vertical = 2.dp, horizontal = 8.dp),
                            color = EhUtils.getCategoryTextColor(categoryColor),
                            style = COUITheme.textStyles.bodyL,
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    val running = downloadState == DownloadInfo.STATE_WAIT || downloadState == DownloadInfo.STATE_DOWNLOAD
                    val icon = when (downloadState) {
                        DownloadInfo.STATE_WAIT, DownloadInfo.STATE_DOWNLOAD -> COUIIcons.Pause
                        DownloadInfo.STATE_FINISH -> COUIIcons.Ok
                        else -> COUIIcons.Play
                    }
                    val actionDesc = when (downloadState) {
                        DownloadInfo.STATE_WAIT, DownloadInfo.STATE_DOWNLOAD -> stringResource(id = R.string.download_pause)
                        DownloadInfo.STATE_FINISH -> stringResource(id = R.string.download_state_finish)
                        else -> stringResource(id = R.string.download_start)
                    }
                    IconButton(
                        onClick = if (running) onStop else onStart,
                        modifier = Modifier.offset(4.dp),
                        enabled = !selectMode,
                    ) {
                        CouiIcon(symbol = icon, contentDescription = actionDesc)
                    }
                }
            }
        },
    ) { measurables, constraints ->
        val cardWidth = constraints.maxWidth
        val thumbWidth = thumbWidthPx.coerceIn(0, cardWidth)
        val contentWidth = (cardWidth - thumbWidth - horizontalPaddingPx * 2).coerceAtLeast(0)
        val infoConstraints = Constraints(
            minWidth = contentWidth,
            maxWidth = contentWidth,
            minHeight = 0,
            maxHeight = Constraints.Infinity,
        )
        val title = measurables[1].measure(infoConstraints)
        val bottom = measurables[2].measure(infoConstraints)
        val contentHeight = horizontalPaddingPx * 2 + title.height + bottom.height
        val rowHeight = maxOf(constraints.minHeight, minHeightPx, contentHeight)
        val thumb = measurables[0].measure(Constraints.fixed(thumbWidth, rowHeight))
        layout(cardWidth, rowHeight) {
            thumb.placeRelative(0, 0)
            title.placeRelative(thumbWidth + horizontalPaddingPx, horizontalPaddingPx)
            bottom.placeRelative(thumbWidth + horizontalPaddingPx, rowHeight - horizontalPaddingPx - bottom.height)
        }
    }
}
