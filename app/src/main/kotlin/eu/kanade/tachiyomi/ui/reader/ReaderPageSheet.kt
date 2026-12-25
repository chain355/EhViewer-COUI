package eu.kanade.tachiyomi.ui.reader

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.component.CouiIcon
import com.ehviewer.core.ui.component.UiIcon
import com.ehviewer.core.ui.component.UiIconRenderer
import moe.tarsin.kt.andThen
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Copy
import io.github.suqi8.coui.kmp.icon.extended.Download
import io.github.suqi8.coui.kmp.icon.extended.FileDownloads
import io.github.suqi8.coui.kmp.icon.extended.Refresh
import io.github.suqi8.coui.kmp.icon.extended.Search
import io.github.suqi8.coui.kmp.icon.extended.Share
import io.github.suqi8.coui.kmp.icon.extended.Show
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun ReaderPageSheetMeta(
    retry: () -> Unit,
    retryOrigin: () -> Unit,
    share: () -> Unit,
    copy: () -> Unit,
    save: () -> Unit,
    saveTo: () -> Unit,
    searchByImage: (() -> Unit)? = null,
    showAds: (() -> Unit)?,
    dismiss: () -> Unit,
) {
    @Composable
    fun Item(icon: UiIcon, @StringRes text: Int, onClick: () -> Unit) = Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable(role = Role.Button, onClick = onClick andThen dismiss)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        UiIconRenderer(icon = icon, contentDescription = null, tint = COUITheme.colorScheme.labelPrimary)
        Spacer(modifier = Modifier.size(32.dp))
        Text(text = stringResource(id = text), style = COUITheme.textStyles.bodyXL)
    }
    Column(modifier = Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding()) {
        showAds?.let { Item(icon = UiIcon.Symbol(COUIIcons.Show), text = R.string.show_blocked_image, onClick = it) }
        Item(icon = UiIcon.Symbol(COUIIcons.Refresh), text = R.string.refresh, onClick = retry)
        Item(icon = UiIcon.Symbol(COUIIcons.Show), text = R.string.view_original, onClick = retryOrigin)
        Item(icon = UiIcon.Symbol(COUIIcons.Share), text = R.string.action_share, onClick = share)
        Item(icon = UiIcon.Symbol(COUIIcons.Copy), text = R.string.action_copy, onClick = copy)
        Item(icon = UiIcon.Symbol(COUIIcons.Download), text = R.string.action_save, onClick = save)
        Item(icon = UiIcon.Symbol(COUIIcons.FileDownloads), text = R.string.action_save_to, onClick = saveTo)
        searchByImage?.let {
            Item(icon = UiIcon.Symbol(COUIIcons.Search), text = R.string.image_search, onClick = it)
        }
    }
}
