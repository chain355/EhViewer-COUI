package eu.kanade.tachiyomi.ui.reader

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.ehviewer.core.i18n.R
import com.itos.coui.menu.CouiMenuAnchor
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.menu.Menu

enum class ReaderPageAction {
    ShowAds,
    Retry,
    RetryOrigin,
    Share,
    Copy,
    Save,
    SaveTo,
    SearchByImage,
}

/** 阅读器中央长按弹出的页面操作菜单，使用 COUI 原生 Menu 与菜单材质。 */
@Composable
fun ReaderPageMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    anchor: CouiMenuAnchor,
    showAds: (() -> Unit)?,
    retry: () -> Unit,
    retryOrigin: () -> Unit,
    share: () -> Unit,
    copy: () -> Unit,
    save: () -> Unit,
    saveTo: () -> Unit,
    searchByImage: (() -> Unit)?,
) {
    val items = mutableListOf<CouiMenuItem<ReaderPageAction>>()
    if (showAds != null) items += CouiMenuItem(value = ReaderPageAction.ShowAds, text = stringResource(R.string.show_blocked_image))
    items += CouiMenuItem(value = ReaderPageAction.Retry, text = stringResource(R.string.refresh))
    items += CouiMenuItem(value = ReaderPageAction.RetryOrigin, text = stringResource(R.string.view_original))
    items += CouiMenuItem(value = ReaderPageAction.Share, text = stringResource(R.string.action_share))
    items += CouiMenuItem(value = ReaderPageAction.Copy, text = stringResource(R.string.action_copy))
    items += CouiMenuItem(value = ReaderPageAction.Save, text = stringResource(R.string.action_save))
    items += CouiMenuItem(value = ReaderPageAction.SaveTo, text = stringResource(R.string.action_save_to))
    if (searchByImage != null) items += CouiMenuItem(value = ReaderPageAction.SearchByImage, text = stringResource(R.string.image_search))
    Menu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        items = items,
        anchor = anchor,
        onItemClick = { item ->
            onDismissRequest()
            when (item.value) {
                ReaderPageAction.ShowAds -> showAds?.invoke()
                ReaderPageAction.Retry -> retry()
                ReaderPageAction.RetryOrigin -> retryOrigin()
                ReaderPageAction.Share -> share()
                ReaderPageAction.Copy -> copy()
                ReaderPageAction.Save -> save()
                ReaderPageAction.SaveTo -> saveTo()
                ReaderPageAction.SearchByImage -> searchByImage?.invoke()
            }
        },
    )
}
