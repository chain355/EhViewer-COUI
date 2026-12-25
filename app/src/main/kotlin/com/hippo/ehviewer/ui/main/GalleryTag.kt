package com.hippo.ehviewer.ui.main

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ehviewer.core.model.GalleryTagGroup
import com.ehviewer.core.model.PowerStatus
import com.ehviewer.core.model.TagNamespace
import com.ehviewer.core.model.VoteStatus
import com.ehviewer.core.ui.component.SquircleShape
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.client.EhTagDatabase
import com.hippo.ehviewer.collectAsState
import com.hippo.ehviewer.ui.tools.includeFontPadding
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.menu.Menu as CouiMenu
import com.itos.coui.menu.couiMenuAnchor
import com.itos.coui.menu.rememberCouiMenuAnchor
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.theme.COUITheme

/** 长按标签弹出的 COUI 菜单条目。 */
data class TagMenuAction(
    val label: String,
    val onClick: () -> Unit,
)

@Composable
context(_: Context)
fun GalleryTags(
    tagGroups: List<GalleryTagGroup>,
    onTagClick: (String) -> Unit,
    tagMenuActions: (tag: String, translation: String, vote: VoteStatus) -> List<TagMenuAction>,
    modifier: Modifier = Modifier,
) {
    val canTranslate = Settings.showTagTranslations.value && EhTagDatabase.translatable && EhTagDatabase.initialized
    val ehTags = EhTagDatabase.takeIf { canTranslate }
    fun TagNamespace.translate() = ehTags?.getTranslation(tag = value) ?: value
    fun String.translate(ns: TagNamespace) = ehTags?.getTranslation(prefix = ns.prefix, tag = this) ?: this
    val showVote by Settings.showVoteStatus.collectAsState()
    Column(modifier) {
        tagGroups.forEach { (ns, tags) ->
            Row {
                BaseRoundText(
                    text = ns.translate(),
                    isGroup = true,
                )
                FlowRow {
                    tags.forEach { (text, power, vote) ->
                        val translation = text.translate(ns)
                        val tag = ns.value + ":" + text
                        val hapticFeedback = LocalHapticFeedback.current
                        val menuAnchor = rememberCouiMenuAnchor()
                        var menuExpanded by remember { mutableStateOf(false) }
                        val menuActions = tagMenuActions(tag, translation, vote)
                        Box(modifier = Modifier.couiMenuAnchor(menuAnchor)) {
                            BaseRoundText(
                                text = translation,
                                weak = power == PowerStatus.Weak,
                                solid = power == PowerStatus.Solid && showVote,
                                modifier = Modifier.combinedClickable(
                                    onClick = { onTagClick(tag) },
                                    onLongClick = {
                                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                        menuAnchor.open { menuExpanded = true }
                                    },
                                ),
                            )
                            if (vote != VoteStatus.None && showVote) {
                                Text(
                                    text = vote.display,
                                    modifier = Modifier.align(Alignment.TopEnd).padding(horizontal = 2.dp),
                                    color = COUITheme.colorScheme.error,
                                    style = COUITheme.textStyles.bodyXS.copy(fontSize = 10.sp),
                                )
                            }
                            CouiMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                                items = menuActions.mapIndexed { index, action ->
                                    CouiMenuItem(value = index, text = action.label)
                                },
                                onItemClick = { item ->
                                    menuExpanded = false
                                    menuActions.getOrNull(item.value)?.onClick?.invoke()
                                },
                                anchor = menuAnchor,
                                showSelectionCheckmark = false,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BaseRoundText(
    text: String,
    modifier: Modifier = Modifier,
    weak: Boolean = false,
    solid: Boolean = false,
    isGroup: Boolean = false,
) {
    val bgColor = if (isGroup) {
        COUITheme.colorScheme.containerTheme
    } else {
        COUITheme.colorScheme.cardPressed
    }
    val contentColor = if (isGroup) {
        COUITheme.colorScheme.primaryText
    } else {
        COUITheme.colorScheme.labelPrimary
    }
    Box(
        modifier = Modifier
            .padding(4.dp)
            .clip(GalleryTagCorner)
            .background(bgColor),
    ) {
        Text(
            text = text,
            modifier = modifier.padding(horizontal = 12.dp, vertical = 4.dp).width(IntrinsicSize.Max),
            color = if (weak) COUITheme.colorScheme.labelSecondaryVariant else contentColor,
            style = COUITheme.textStyles.bodyS.includeFontPadding,
            textDecoration = if (solid) TextDecoration.Underline else null,
        )
    }
}

private val GalleryTagCorner = SquircleShape(64.dp)
