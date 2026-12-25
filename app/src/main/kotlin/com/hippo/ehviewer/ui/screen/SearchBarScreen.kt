package com.hippo.ehviewer.ui.screen

import com.ehviewer.core.ui.component.CouiMaterialEffects
import io.github.suqi8.coui.kmp.basic.SearchBarType
import androidx.compose.foundation.layout.fillMaxHeight
import io.github.suqi8.coui.kmp.basic.CancelButton
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import com.ehviewer.core.database.dao.SearchDao
import com.ehviewer.core.database.model.Search
import com.ehviewer.core.i18n.R
import com.ehviewer.core.model.TagNamespace
import com.ehviewer.core.ui.component.CouiGlassSurface
import com.ehviewer.core.ui.component.LocalBackdrop
import com.ehviewer.core.ui.component.CouiIcon
import com.ehviewer.core.ui.component.SquircleShape
import com.ehviewer.core.ui.component.blurBackdropSource
import com.ehviewer.core.ui.component.rememberBlurBackdrop
import com.ehviewer.core.ui.icons.EhIcons
import com.ehviewer.core.ui.icons.filled.MenuBook
import com.ehviewer.core.ui.util.LocalBottomBarContentPadding
import com.ehviewer.core.ui.util.ifNotNullThen
import com.ehviewer.core.ui.util.ifTrueThen
import com.ehviewer.core.ui.util.thenIf
import com.ehviewer.core.util.withIOContext
import com.hippo.ehviewer.EhApplication.Companion.searchDatabase
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.client.EhTagDatabase
import com.hippo.ehviewer.collectAsState
import com.hippo.ehviewer.ui.destinations.ImageSearchScreenDestination
import com.hippo.ehviewer.ui.theme.scrim
import com.hippo.ehviewer.ui.tools.DialogState
import com.hippo.ehviewer.ui.tools.awaitConfirmationOrCancel
import com.hippo.ehviewer.ui.tools.rememberCompositionActiveState
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import moe.tarsin.navigate
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.InputField
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.SearchBar
import io.github.suqi8.coui.kmp.basic.TopBarIconButton
import io.github.suqi8.coui.kmp.basic.SearchBarDefaults
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.blur.BlendColorEntry
import io.github.suqi8.coui.kmp.blur.BlurDefaults
import io.github.suqi8.coui.kmp.blur.ProgressiveBlur
import io.github.suqi8.coui.kmp.blur.progressiveTextureBlur
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.icon.extended.Close
import io.github.suqi8.coui.kmp.icon.extended.Image
import io.github.suqi8.coui.kmp.icon.extended.More
import io.github.suqi8.coui.kmp.icon.extended.Search
import io.github.suqi8.coui.kmp.blur.isRuntimeShaderSupported
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.layout.WindowBottomSheet

fun interface SuggestionProvider {
    suspend fun providerSuggestions(text: String): List<Suggestion>
}

abstract class Suggestion {
    abstract val keyword: String
    open val hint: String? = null
    abstract fun onClick()
    open val canDelete: Boolean = false
    open val canOpenDirectly: Boolean = false
}

suspend fun SearchDao.suggestions(prefix: String, limit: Int) = (if (prefix.isBlank()) list(limit) else rawSuggestions(prefix, limit))

@Composable
context(_: DialogState, _: DestinationsNavigator)
fun SearchBarScreen(
    onApplySearch: (String) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    title: String?,
    searchFieldHint: String,
    searchFieldState: TextFieldState = rememberTextFieldState(),
    suggestionProvider: SuggestionProvider? = null,
    localSearch: Boolean = true,
    searchBarOffsetY: () -> Int = { 0 },
    trailingIcon: @Composable () -> Unit = {},
    subHeader: @Composable (() -> Unit)? = null,
    filter: @Composable (() -> Unit)? = null,
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    var mSuggestionList by remember { mutableStateOf(emptyList<Suggestion>()) }
    val mSearchDatabase = searchDatabase.searchDao()
    val scope = rememberCoroutineScope { Dispatchers.IO }
    val context = LocalContext.current
    val animateItems by Settings.animateItems.collectAsState()

    class TagSuggestion(
        override val hint: String?,
        override val keyword: String,
    ) : Suggestion() {
        override fun onClick() {
            val query = searchFieldState.text.toString()
            val (index, keyword) = if (localSearch) {
                query.lastIndexOf(' ') to
                    "${keyword.substringAfter(':')} "
            } else {
                query.lastIndexOfAny(TagTerminators) to
                    if (keyword.endsWith(':')) keyword else "${wrapTagKeyword(keyword)} "
            }
            val keywords = if (index == -1) {
                keyword
            } else {
                "${query.substring(0, index + 1).trimEnd()} $keyword"
            }
            searchFieldState.setTextAndPlaceCursorAtEnd(keywords)
        }
    }

    class KeywordSuggestion(
        override val keyword: String,
    ) : Suggestion() {
        override val canDelete = true
        override fun onClick() {
            searchFieldState.setTextAndPlaceCursorAtEnd(keyword)
        }
    }

    fun mergedSuggestionFlow(): Flow<Suggestion> = with(context) {
        flow {
            val query = searchFieldState.text.toString()
            suggestionProvider?.run { providerSuggestions(query).forEach { emit(it) } }
            mSearchDatabase.suggestions(query, 128).forEach { emit(KeywordSuggestion(it)) }
            val index = if (localSearch) query.lastIndexOf(' ') else query.lastIndexOfAny(TagTerminators)
            val keyword = query.substring(index + 1).trimStart()
            if (keyword.isNotEmpty()) {
                EhTagDatabase.suggestion(keyword, Settings.showTagTranslations.value).take(50)
                    .forEach { emit(TagSuggestion(it.hint, it.tag)) }
            }
        }
    }

    suspend fun updateSuggestions() {
        // 历史查询与标签库匹配都是阻塞调用，必须在 IO 上执行，否则展开搜索框时卡主线程
        // 同一 keyword 可能同时来自历史记录与标签建议，按 (keyword, 类型) 去重，避免 LazyColumn 重复 key
        mSuggestionList = withIOContext { mergedSuggestionFlow().toList() }
            .distinctBy { it.keyword to it.javaClass }
    }

    if (expanded) {
        LaunchedEffect(Unit) {
            snapshotFlow { searchFieldState.text }.collectLatest {
                updateSuggestions()
            }
        }
    }

    fun hideSearchView() {
        onExpandedChange(false)
    }

    fun onApplySearch() {
        // May have invalid whitespaces if pasted from clipboard, replace them with spaces
        val query = searchFieldState.text.trim().replace(WhitespaceRegex, " ")
        if (query.isNotEmpty()) {
            scope.launch {
                mSearchDatabase.deleteQuery(query)
                val search = Search(System.currentTimeMillis(), query)
                mSearchDatabase.insert(search)
            }
        }
        onApplySearch(query)
    }

    fun deleteKeyword(keyword: String) {
        scope.launch {
            awaitConfirmationOrCancel(confirmText = R.string.delete) {
                Text(text = stringResource(id = R.string.delete_search_history, keyword))
            }
            mSearchDatabase.deleteQuery(keyword)
            updateSuggestions()
        }
    }

    var showFilterSheet by rememberSaveable { mutableStateOf(false) }
    val backdrop = rememberBlurBackdrop()

    CompositionLocalProvider(LocalBackdrop provides backdrop) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val containerMaxWidth = maxWidth
            val density = LocalDensity.current
            val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            val subHeaderHeight = if (subHeader != null) 40.dp else 0.dp
            val compactBarHeight = 48.dp
            val fullBarHeight = SearchBarDefaults.InputFieldMinHeight + 16.dp + subHeaderHeight
            // 折叠阈值必须与顶栏完整高度同口径，否则带分类条时折叠进度永远到不了终态
            val collapseThresholdPx = with(density) { fullBarHeight.toPx() }
            // 折叠进度依赖滚动偏移（每像素变化），必须以 lambda 形式在 graphicsLayer 绘制阶段读取，
            // 否则每次滚动都会触发整棵搜索栏重组
            val collapseProgress: () -> Float = {
                if (expanded) 0f else (-searchBarOffsetY().toFloat() / collapseThresholdPx).coerceIn(0f, 1f)
            }
            // 只有跨越阈值的离散可见性才允许参与重组
            val collapsedActionVisible by remember(expanded, collapseThresholdPx) {
                derivedStateOf { collapseProgress() > 0.2f }
            }

            Scaffold(
                topBar = {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // 只对状态栏条带做渐进模糊：搜索胶囊自身已是玻璃材质，若整条顶栏再模糊一次，
                        // 胶囊与其周边会出现双层模糊和模糊强度断层。
                        if (!expanded) {
                            if (backdrop != null && isRuntimeShaderSupported()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(statusBarPadding)
                                        .progressiveTextureBlur(
                                            backdrop = backdrop,
                                            shape = RectangleShape,
                                            gradient = ProgressiveBlur.Top,
                                            blurRadius = 20f,
                                            colors = BlurDefaults.blurColors(
                                                blendColors = listOf(
                                                    BlendColorEntry(color = COUITheme.colorScheme.backgroundWithCard.copy(alpha = 0.3f)),
                                                ),
                                            ),
                                        ),
                                )
                            } else {
                                val scrim = COUITheme.colorScheme.background.scrim()
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(statusBarPadding)
                                        .background(scrim),
                                )
                            }
                        }
                        Column {
                            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                            // Placeholder, fill immutable SearchBar padding
                            Spacer(modifier = Modifier.height(fullBarHeight))
                        }
                    }
                },
                floatingActionButton = floatingActionButton,
                content = { paddingValues ->
                    val bottomBarPadding = LocalBottomBarContentPadding.current
                    val layoutDirection = LocalLayoutDirection.current
                    val effectivePaddingValues = remember(paddingValues, bottomBarPadding, layoutDirection) {
                        PaddingValues(
                            start = paddingValues.calculateStartPadding(layoutDirection),
                            top = paddingValues.calculateTopPadding(),
                            end = paddingValues.calculateEndPadding(layoutDirection),
                            bottom = maxOf(paddingValues.calculateBottomPadding(), bottomBarPadding),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .blurBackdropSource(backdrop),
                    ) {
                        content(effectivePaddingValues)
                    }
                },
            )
            // https://issuetracker.google.com/337191298
            // Workaround for can't exit SearchBar due to refocus in non-touch mode
            Box(Modifier.size(1.dp).focusable())
            val activeState = rememberCompositionActiveState()
            val query = searchFieldState.text.toString()
            val contentActive by activeState.state
            val placeholder = title.takeUnless { expanded || contentActive } ?: searchFieldHint
            val searchBg = COUITheme.colorScheme.background
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(140)),
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(searchBg),
                )
            }
            CouiMaterialEffects(backdrop = backdrop) {
            CompositionLocalProvider(LocalBackdrop provides null) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal))
                        .fillMaxSize()
                        .thenIf(!expanded) {
                            offset { IntOffset(0, searchBarOffsetY()) }
                                .graphicsLayer {
                                    // alpha 在 collapseProgress 2/3 时已归零，无需再用位移瞬移隐藏
                                    alpha = (1f - collapseProgress() * 1.5f).coerceIn(0f, 1f)
                                }
                        },
                    verticalAlignment = Alignment.Top,
                ) {
                    SearchBar(
                        modifier = Modifier
                            .weight(1f),
                        inputField = {
                            InputField(
                                query = query,
                                onQueryChange = { searchFieldState.setTextAndPlaceCursorAtEnd(it) },
                                onSearch = {
                                    hideSearchView()
                                    onApplySearch()
                                },
                                expanded = expanded,
                                onExpandedChange = onExpandedChange,
                                // 搜索胶囊自身负责展开/收起宽度动画，外部约束保持稳定，避免边界瞬变产生胶囊重影。
                                modifier = Modifier.fillMaxWidth(),
                                label = placeholder,
                            )
                        },
                        expanded = expanded,
                        onExpandedChange = onExpandedChange,
                        type = SearchBarType.NonInstant,
                    ) {
                        activeState.Anchor()
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom).asPaddingValues(),
                    ) {
                        if (filter != null) {
                            item(key = "search_filter_header") {
                                filter()
                            }
                        }
                        items(mSuggestionList, key = { it.keyword to it.javaClass }) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 2.dp)
                                    .clip(SquircleShape(12.dp))
                                    .thenIf(animateItems) { animateItem() },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(SquircleShape(12.dp))
                                        .clickable(role = Role.Button) { it.onClick() }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (it.canOpenDirectly) {
                                        Icon(
                                            imageVector = EhIcons.Default.MenuBook,
                                            contentDescription = null,
                                            modifier = Modifier.padding(end = 12.dp).size(20.dp),
                                            tint = COUITheme.colorScheme.primary,
                                        )
                                    }
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = it.keyword,
                                            color = COUITheme.colorScheme.labelPrimary,
                                            style = COUITheme.textStyles.bodyXL,
                                        )
                                        if (it.hint != null) {
                                            Text(
                                                text = it.hint!!,
                                                color = COUITheme.colorScheme.labelSecondaryVariant,
                                                style = COUITheme.textStyles.bodyL,
                                            )
                                        }
                                    }
                                }
                                if (it.canDelete) {
                                    IconButton(
                                        onClick = { deleteKeyword(it.keyword) },
                                        modifier = Modifier.padding(end = 8.dp),
                                    ) {
                                        CouiIcon(
                                            symbol = COUIIcons.Close,
                                            contentDescription = stringResource(id = R.string.delete),
                                            tint = COUITheme.colorScheme.labelTertiary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    }
                    // 右侧操作区用 animateContentSize 自动测量并弹簧过渡真实宽度：
                    // 收起态始终保留调用方全部按钮（收藏/头像/订阅书签等），不再依赖 onSizeChanged 反馈导致冷启动宽度归零。
                    Box(
                        modifier = Modifier
                            // 与搜索胶囊实际总高（52dp 胶囊 + 上下 4dp 内边距）严格同高，保证右侧按钮垂直中线对齐。
                            .height(SearchBarDefaults.InputFieldMinHeight + 12.dp)
                            .animateContentSize(
                                animationSpec = spring(dampingRatio = 0.78f, stiffness = 650f),
                            )
                            .padding(end = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (expanded) {
                            TopBarIconButton(onClick = { navigate(ImageSearchScreenDestination) }) {
                                CouiIcon(COUIIcons.Image, contentDescription = null)
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (filter != null) {
                                    TopBarIconButton(onClick = { showFilterSheet = true }) {
                                        CouiIcon(
                                            COUIIcons.More,
                                            contentDescription = stringResource(R.string.more_actions),
                                        )
                                    }
                                }
                                trailingIcon()
                            }
                        }
                    }
                }
            }
            }

            if (!expanded && subHeader != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        // 横屏时缺口/导航栏 insets 在左右，分类条必须与搜索栏用同一组水平 insets
                        .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal))
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                        .offset {
                            val inputFieldOffset = with(density) { (SearchBarDefaults.InputFieldMinHeight + 16.dp).roundToPx() }
                            IntOffset(0, searchBarOffsetY() + inputFieldOffset)
                        }
                        .graphicsLayer {
                            val progress = collapseProgress()
                            alpha = (1f - progress * 1.5f).coerceIn(0f, 1f)
                            if (progress >= 0.8f) {
                                translationY = -10000f
                            }
                        }
                        .fillMaxWidth(),
                ) {
                    subHeader()
                }
            }

            if (!expanded) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal))
                        .fillMaxWidth()
                        .height(compactBarHeight),
                ) {
                    if (title != null) {
                        Text(
                            text = title,
                            style = COUITheme.textStyles.displayXS,
                            color = COUITheme.colorScheme.labelPrimary,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 24.dp)
                                .graphicsLayer {
                                    alpha = ((collapseProgress() - 0.3f) / 0.7f).coerceIn(0f, 1f)
                                },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 12.dp)
                            .graphicsLayer {
                                val progress = collapseProgress()
                                alpha = ((progress - 0.2f) / 0.8f).coerceIn(0f, 1f)
                                scaleX = 0.85f + 0.15f * progress
                                scaleY = 0.85f + 0.15f * progress
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (collapsedActionVisible) {
                            TopBarIconButton(
                                onClick = { onExpandedChange(true) },
                            ) {
                                CouiIcon(
                                    symbol = COUIIcons.Search,
                                    contentDescription = null,
                                )
                            }
                            if (filter != null) {
                                TopBarIconButton(
                                    onClick = { showFilterSheet = true },
                                ) {
                                    CouiIcon(
                                        symbol = COUIIcons.More,
                                        contentDescription = stringResource(R.string.more_actions),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (filter != null) {
                WindowBottomSheet(
                    show = showFilterSheet,
                    onDismissRequest = { showFilterSheet = false },
                ) {
                    CompositionLocalProvider(LocalBackdrop provides null) {
                        Box(
                            modifier = Modifier
                                // 顶部 16dp 由 WindowBottomSheet 统一提供，这里只补底部留白
                                .padding(bottom = 16.dp)
                                // 滚动兜底只能加在弹层这一侧：同一个 filter() 也会作为 LazyColumn 的
                                // item 渲染，在 item 内嵌 verticalScroll 会因无限高度约束直接抛异常
                                .verticalScroll(rememberScrollState()),
                        ) {
                            filter()
                        }
                    }
                }
            }
        }
    }
}

fun wrapTagKeyword(keyword: String, translate: Boolean = false): String = run {
    // 无命名空间的裸关键词不能被包装：substringAfter(':') 会把整个关键词当成 tag，
    // 生成 “：xxx” 这类畸形查询
    if (':' !in keyword) return@run keyword
    val tag = keyword.substringAfter(':')
    val prefix = keyword.dropLast(tag.length + 1)
    if (translate) {
        val namespacePrefix = TagNamespace.from(prefix)?.prefix
        val newPrefix = EhTagDatabase.getTranslation(tag = prefix) ?: prefix
        val newTag = EhTagDatabase.getTranslation(namespacePrefix, tag) ?: tag
        "$newPrefix：$newTag"
    } else if (keyword.contains(' ')) {
        "$prefix:\"$tag$\""
    } else {
        "$keyword$"
    }
}

private val TagTerminators = charArrayOf('"', '$')
private val WhitespaceRegex = Regex("\\s+")
private val SearchBarHorizontalPadding = 16.dp
private val SearchBarMaxWidth = 720.dp
