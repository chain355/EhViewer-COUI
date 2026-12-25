package com.hippo.ehviewer.ui.main

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ehviewer.core.i18n.R
import com.ehviewer.core.model.GalleryDetail
import com.ehviewer.core.model.GalleryInfo
import com.ehviewer.core.ui.component.CouiIcon
import com.ehviewer.core.ui.component.SquircleShape
import com.ehviewer.core.ui.icons.EhIcons
import com.ehviewer.core.ui.icons.big.SadAndroid
import com.ehviewer.core.ui.util.LocalWindowLayout
import com.ehviewer.core.ui.util.TransitionsVisibilityScope
import com.ehviewer.core.ui.util.detailThumbGenerator
import com.ehviewer.core.ui.util.thenIf
import com.hippo.ehviewer.client.EhUtils
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Blocklist
import io.github.suqi8.coui.kmp.icon.extended.Favorites
import io.github.suqi8.coui.kmp.icon.extended.Folder
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun GalleryDetailHeaderInfoCard(
    detail: GalleryDetail,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) = detail.run {
    Column(
        modifier = modifier
            .clip(SquircleShape(12.dp))
            .background(COUITheme.colorScheme.cardBackground.copy(alpha = 0.65f))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = language.orEmpty(),
                style = COUITheme.textStyles.bodyS,
                color = COUITheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
            Text(
                text = size.orEmpty(),
                style = COUITheme.textStyles.bodyS,
                color = COUITheme.colorScheme.labelSecondary,
                maxLines = 1,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = pluralStringResource(id = R.plurals.page_count, pages, pages),
                style = COUITheme.textStyles.bodyS,
                color = COUITheme.colorScheme.labelPrimary,
                maxLines = 1,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                CouiIcon(
                    symbol = COUIIcons.Favorites,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = COUITheme.colorScheme.labelSecondary,
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = favoriteCount.toString(),
                    style = COUITheme.textStyles.bodyS,
                    color = COUITheme.colorScheme.labelSecondary,
                    maxLines = 1,
                )
            }
        }
        if (!posted.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = posted.orEmpty(),
                modifier = Modifier.align(Alignment.End),
                style = COUITheme.textStyles.bodyXS,
                color = COUITheme.colorScheme.labelSecondary,
                maxLines = 1,
            )
        }
    }
}

@Composable
context(_: SharedTransitionScope, _: TransitionsVisibilityScope)
fun GalleryDetailHeaderCard(
    info: GalleryInfo,
    onInfoCardClick: () -> Unit,
    onUploaderChipClick: () -> Unit,
    onBlockUploaderIconClick: () -> Unit,
    onCategoryChipClick: () -> Unit,
    modifier: Modifier = Modifier,
    onCoverClick: (() -> Unit)? = null,
) = Card(modifier = modifier) {
    Row(
        modifier = Modifier.fillMaxWidth(),
    ) {
        with(detailThumbGenerator) {
            EhThumbCard(
                key = remember(info.gid) { info },
                modifier = Modifier.size(
                    dimensionResource(id = com.hippo.ehviewer.R.dimen.gallery_detail_thumb_width),
                    dimensionResource(id = com.hippo.ehviewer.R.dimen.gallery_detail_thumb_height),
                ).thenIf(onCoverClick != null) {
                    clickable(role = Role.Button, onClick = onCoverClick!!)
                },
            )
        }
        val isWide = LocalWindowLayout.current.isWideContent
        Spacer(modifier = Modifier.width(if (isWide) dimensionResource(id = com.hippo.ehviewer.R.dimen.keyline_margin) else 12.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .height(dimensionResource(id = com.hippo.ehviewer.R.dimen.gallery_detail_thumb_height))
                .padding(end = 8.dp, top = 6.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            (info as? GalleryDetail)?.let {
                GalleryDetailHeaderInfoCard(
                    detail = it,
                    onClick = onInfoCardClick,
                    modifier = Modifier.fillMaxWidth(),
                )
            } ?: Spacer(modifier = Modifier.weight(1f))

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.End,
                modifier = Modifier.fillMaxWidth(),
            ) {
                val categoryText = EhUtils.getCategory(info.category).uppercase()
                Row(
                    modifier = Modifier
                        .clip(SquircleShape(8.dp))
                        .background(COUITheme.colorScheme.cardBackground)
                        .clickable(role = Role.Button, onClick = onCategoryChipClick)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CouiIcon(
                        symbol = COUIIcons.Folder,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = COUITheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = categoryText,
                        overflow = TextOverflow.Visible,
                        softWrap = false,
                        maxLines = 1,
                        style = COUITheme.textStyles.bodyS,
                        color = COUITheme.colorScheme.primary,
                    )
                }
                info.uploader?.takeIf { it.isNotEmpty() }?.let { uploaderText ->
                    val canBlock = uploaderText != "(Disowned)"
                    Row(
                        modifier = Modifier
                            .clip(SquircleShape(8.dp))
                            .background(COUITheme.colorScheme.cardBackground),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (canBlock) {
                            IconButton(
                                onClick = onBlockUploaderIconClick,
                                modifier = Modifier.size(28.dp),
                                cornerRadius = 8.dp,
                                minHeight = 28.dp,
                                minWidth = 28.dp,
                            ) {
                                CouiIcon(
                                    symbol = COUIIcons.Blocklist,
                                    contentDescription = stringResource(id = R.string.block_uploader),
                                    modifier = Modifier.size(15.dp),
                                    tint = COUITheme.colorScheme.labelSecondary,
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 28.dp)
                                .clickable(role = Role.Button, onClick = onUploaderChipClick)
                                .padding(
                                    start = if (canBlock) 2.dp else 10.dp,
                                    end = 10.dp,
                                    top = 5.dp,
                                    bottom = 5.dp,
                                ),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(
                                text = uploaderText,
                                overflow = TextOverflow.Ellipsis,
                                softWrap = false,
                                maxLines = 1,
                                style = COUITheme.textStyles.bodyS,
                                color = COUITheme.colorScheme.labelPrimary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GalleryDetailErrorTip(error: String, onClick: () -> Unit) = Column(
    modifier = Modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
) {
    Icon(
        imageVector = EhIcons.Big.Default.SadAndroid,
        contentDescription = stringResource(id = R.string.action_retry),
        modifier = Modifier.clickable(role = Role.Button, onClick = onClick),
        tint = COUITheme.colorScheme.labelPrimary,
    )
    Spacer(modifier = Modifier.size(8.dp))
    Text(
        text = error,
        modifier = Modifier.widthIn(max = 228.dp),
        style = COUITheme.textStyles.bodyL,
        color = COUITheme.colorScheme.labelSecondary,
    )
}
