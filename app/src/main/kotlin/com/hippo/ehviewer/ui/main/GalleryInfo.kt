package com.hippo.ehviewer.ui.main

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.ehviewer.core.model.GalleryInfo
import com.ehviewer.core.model.GalleryInfo.Companion.NOT_FAVORITED
import com.ehviewer.core.ui.component.CrystalCard
import com.ehviewer.core.ui.component.GalleryListCardRating
import com.ehviewer.core.ui.component.CouiIcon
import com.ehviewer.core.ui.component.SquircleShape
import com.ehviewer.core.ui.util.SharedElementBox
import com.ehviewer.core.ui.util.TransitionsVisibilityScope
import com.ehviewer.core.ui.util.listThumbGenerator
import com.hippo.ehviewer.EhDB
import com.hippo.ehviewer.client.EhUtils
import com.hippo.ehviewer.download.DownloadManager
import com.hippo.ehviewer.util.FavouriteStatusRouter
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Download
import io.github.suqi8.coui.kmp.icon.extended.FavoritesFill
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
context(_: SharedTransitionScope, _: TransitionsVisibilityScope)
fun GalleryInfoListItem(
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    info: GalleryInfo,
    showPages: Boolean,
    showProgress: Boolean,
    modifier: Modifier = Modifier,
    isInFavScene: Boolean = false,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) = CrystalCard(
    modifier = modifier,
    onClick = onClick,
    onLongClick = onLongClick,
    interactionSource = interactionSource,
) {
    Row {
        with(listThumbGenerator) {
            EhThumbCard(
                key = info,
                modifier = Modifier.aspectRatio(DEFAULT_RATIO),
            )
        }
        Column(modifier = Modifier.padding(start = 8.dp, top = 2.dp, end = 4.dp, bottom = 4.dp)) {
            Text(
                text = EhUtils.getSuitableTitle(info),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = COUITheme.textStyles.bodyXL,
            )
            Spacer(modifier = Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = info.uploader.orEmpty(),
                    modifier = Modifier.alignByBaseline().alpha(if (info.disowned) 0.5f else 1f),
                    style = COUITheme.textStyles.bodyS,
                )
                Spacer(modifier = Modifier.weight(1f))
                if (isInFavScene) {
                    info.favoriteNote?.let {
                        Text(
                            text = it,
                            modifier = Modifier.alignByBaseline(),
                            fontStyle = FontStyle.Italic,
                            style = COUITheme.textStyles.bodyS,
                        )
                    }
                } else {
                    val showFav by FavouriteStatusRouter.collectAsState(info) { it != NOT_FAVORITED }
                    if (showFav) {
                        CouiIcon(
                            symbol = COUIIcons.FavoritesFill,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp).align(Alignment.CenterVertically),
                            tint = EhUtils.favoriteIconColor,
                        )
                        info.favoriteName?.let {
                            Text(
                                text = it,
                                modifier = Modifier.alignByBaseline(),
                                style = COUITheme.textStyles.bodyS,
                            )
                        }
                    }
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Place the rating near the uploader text as there's more visual space
                GalleryListCardRating(rating = info.rating, modifier = Modifier.padding(top = 1.dp, bottom = 3.dp))
                Spacer(modifier = Modifier.weight(1f))
                val downloaded by DownloadManager.collectContainDownloadInfo(info.gid)
                if (downloaded) {
                    CouiIcon(
                        symbol = COUIIcons.Download,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = COUITheme.colorScheme.primary,
                    )
                }
                info.simpleLanguage?.let {
                    Text(text = it, style = COUITheme.textStyles.bodyS)
                }
                if (info.pages != 0 && showPages) {
                    val readProgress = if (showProgress) {
                        remember(info.gid) { EhDB.getReadProgressFlow(info.gid) }.collectAsStateWithLifecycle(0).value
                    } else {
                        0
                    }
                    Text(
                        text = if (readProgress > 0) "${readProgress + 1}/${info.pages}P" else "${info.pages}P",
                        style = COUITheme.textStyles.bodyS,
                    )
                }
            }
            Row(
                modifier = Modifier.widthIn(max = 1000.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val categoryColor = EhUtils.getCategoryColor(info.category)
                val categoryText = EhUtils.getCategory(info.category).uppercase()
                Text(
                    text = categoryText,
                    modifier = Modifier
                        .clip(SquircleShape(6.dp))
                        .background(categoryColor)
                        .padding(vertical = 2.dp, horizontal = 6.dp),
                    color = EhUtils.getCategoryTextColor(categoryColor),
                    style = COUITheme.textStyles.bodyXS,
                )
                val displayTags = remember(info.simpleTags) {
                    info.simpleTags?.filterNot { it.startsWith("language:") }?.take(2)
                }
                if (!displayTags.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    displayTags.forEach { rawTag ->
                        val tagText = rawTag.substringAfter(':')
                        Text(
                            text = tagText,
                            modifier = Modifier
                                .clip(SquircleShape(4.dp))
                                .background(COUITheme.colorScheme.cardBackground.copy(alpha = 0.8f))
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                            style = COUITheme.textStyles.bodyXS,
                            color = COUITheme.colorScheme.labelSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = info.posted.orEmpty(),
                    style = COUITheme.textStyles.bodyXS,
                    color = COUITheme.colorScheme.labelSecondary,
                )
            }
        }
    }
}

@Composable
context(_: SharedTransitionScope, _: TransitionsVisibilityScope)
fun GalleryInfoGridItem(
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    info: GalleryInfo,
    modifier: Modifier = Modifier,
    onThumbClick: (() -> Unit)? = null,
    showLanguage: Boolean = true,
    showPages: Boolean = true,
    showProgress: Boolean = true,
    showFavoriteStatus: Boolean = true,
    showUpdateTime: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) = CrystalCard(
    modifier = modifier,
    onClick = onClick,
    onLongClick = onLongClick,
    interactionSource = interactionSource,
) {
    Box(
        modifier = if (onThumbClick != null) {
            Modifier.clickable(onClick = onThumbClick)
        } else {
            Modifier
        },
    ) {
        with(listThumbGenerator) {
            SharedElementBox(key = "${info.gid}", shape = SquircleShape(12.dp)) {
                var ratio by remember(info) {
                    val ratio = if (info.thumbHeight != 0) {
                        (info.thumbWidth.toFloat() / info.thumbHeight).coerceIn(MIN_RATIO, MAX_RATIO)
                    } else {
                        DEFAULT_RATIO
                    }
                    mutableFloatStateOf(ratio)
                }
                AsyncImage(
                    model = requestOf(info),
                    contentDescription = null,
                    modifier = Modifier.aspectRatio(ratio),
                    onSuccess = {
                        ratio = (it.result.image.width.toFloat() / it.result.image.height).coerceIn(MIN_RATIO, MAX_RATIO)
                    },
                )
            }
        }
        val categoryColor = EhUtils.getCategoryColor(info.category)
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .clip(SquircleShape(6.dp))
                .background(categoryColor)
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val shouldShowLanguage = showLanguage && info.simpleLanguage != null
            val textColor = EhUtils.getCategoryTextColor(categoryColor)
            if (showPages && info.pages > 0) {
                val readProgress = if (showProgress) {
                    remember(info.gid) { EhDB.getReadProgressFlow(info.gid) }.collectAsStateWithLifecycle(0).value
                } else {
                    0
                }
                Text(
                    text = if (readProgress > 0) "${readProgress + 1}/${info.pages}" else "${info.pages}",
                    style = COUITheme.textStyles.bodyXS,
                    color = textColor,
                )
                if (shouldShowLanguage) {
                    Spacer(modifier = Modifier.width(4.dp))
                }
            }
            if (shouldShowLanguage) {
                Text(
                    text = info.simpleLanguage.orEmpty(),
                    style = COUITheme.textStyles.bodyXS,
                    color = textColor,
                )
            }
        }
        // 缩略图右下角：收藏红心 + 图集更新时间
        val updateTime = info.posted.orEmpty().substringBefore(' ').takeIf { it.isNotBlank() }
        val isFavorited = if (showFavoriteStatus) {
            val favorite by FavouriteStatusRouter.collectAsState(info) { it != NOT_FAVORITED }
            favorite
        } else {
            false
        }
        if (isFavorited || (showUpdateTime && updateTime != null)) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isFavorited) {
                    CouiIcon(
                        symbol = COUIIcons.FavoritesFill,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = EhUtils.favoriteIconColor,
                    )
                }
                if (showUpdateTime && updateTime != null) {
                    Text(
                        text = updateTime,
                        modifier = Modifier
                            .clip(SquircleShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.55f))
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                        style = COUITheme.textStyles.bodyXS,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

private const val MIN_RATIO = 0.5F
private const val MAX_RATIO = 1.5F
const val DEFAULT_RATIO = 0.67F
