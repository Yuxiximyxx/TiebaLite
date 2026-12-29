package com.huanchengfly.tieba.post.ui.page.forum

import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.MaterialTheme
import androidx.compose.material.SnackbarHost
import androidx.compose.material.SnackbarHostState
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEach
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.eygraber.compose.placeholder.PlaceholderHighlight
import com.eygraber.compose.placeholder.material.fade
import com.eygraber.compose.placeholder.material.placeholder
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.protos.frsPage.ForumInfo
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.ImmutableHolder
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.emitGlobalEvent
import com.huanchengfly.tieba.post.arch.emitGlobalEventSuspend
import com.huanchengfly.tieba.post.arch.onEvent
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.getInt
import com.huanchengfly.tieba.post.models.ForumHistoryExtra
import com.huanchengfly.tieba.post.models.database.History
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.ForumDetailPageDestination
import com.huanchengfly.tieba.post.ui.miuix.DesignTokens
import com.huanchengfly.tieba.post.ui.miuix.FloatingFilterChips
import com.huanchengfly.tieba.post.ui.miuix.GlassActionButton
import com.huanchengfly.tieba.post.ui.miuix.GlassDialogRegistry
import com.huanchengfly.tieba.post.ui.miuix.GlassHelp
import com.huanchengfly.tieba.post.ui.miuix.GlassPrefs
import com.huanchengfly.tieba.post.ui.miuix.LocalPageBackdrop
import com.huanchengfly.tieba.post.ui.miuix.LocalTopBarBackdrop
import com.huanchengfly.tieba.post.ui.miuix.SiblingTopBarBlurBand
import com.huanchengfly.tieba.post.ui.miuix.SubpageTopBar
import com.huanchengfly.tieba.post.ui.miuix.statusBarTopInset
import com.huanchengfly.tieba.post.ui.miuix.topBarGlassBackdrop
import com.huanchengfly.tieba.post.ui.page.reply.FloatingGlassReplyOverlay
import com.huanchengfly.tieba.post.ui.page.reply.ReplyArgs
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.huanchengfly.tieba.post.ui.page.destinations.ForumSearchPostPageDestination
import com.huanchengfly.tieba.post.ui.page.forum.generaltablist.GeneralTabListPage
import com.huanchengfly.tieba.post.ui.page.forum.generaltablist.GeneralTabListUiEvent
import com.huanchengfly.tieba.post.ui.page.forum.threadlist.ForumThreadListPage
import com.huanchengfly.tieba.post.ui.page.forum.threadlist.ForumThreadListUiEvent
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.AvatarPlaceholder
import com.huanchengfly.tieba.post.ui.widgets.compose.Button
import com.huanchengfly.tieba.post.ui.widgets.compose.ConfirmDialog
import com.huanchengfly.tieba.post.ui.widgets.compose.FeedCardPlaceholder
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoad
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoadHorizontalPager
import com.huanchengfly.tieba.post.ui.widgets.compose.LocalSnackbarHostState
import com.huanchengfly.tieba.post.ui.widgets.compose.ProvideContentColor
import com.huanchengfly.tieba.post.ui.widgets.compose.PullToRefreshLayout
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.debounceClickable
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.huanchengfly.tieba.post.utils.HistoryUtil
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import com.huanchengfly.tieba.post.utils.TiebaUtil
import com.huanchengfly.tieba.post.utils.appPreferences
import com.huanchengfly.tieba.post.utils.requestPinShortcut
import com.ramcosta.composedestinations.annotation.DeepLink
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.absoluteValue
import kotlin.math.max
import kotlin.math.min


private val LoadDistance = 70.dp

fun getSortType(
    context: Context,
    forumName: String,
): Int {
    val defaultSortType = context.appPreferences.defaultSortType?.toIntOrNull() ?: 0
    return context.dataStore.getInt("${forumName}_sort_type", defaultSortType)
}

suspend fun setSortType(
    context: Context,
    forumName: String,
    sortType: Int,
) {
    context.dataStore.edit {
        it[intPreferencesKey("${forumName}_sort_type")] = sortType
    }
}

@Composable
private fun ForumHeaderPlaceholder(
    forumName: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarPlaceholder(size = Sizes.Large)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.title_forum, forumName),
                    style = MaterialTheme.typography.h6,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (LocalAccount.current != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100))
                        .placeholder(
                            visible = true,
                            color = MaterialTheme.colors.surface,
                            highlight = PlaceholderHighlight.fade(),
                        )
                        .padding(horizontal = 18.dp, vertical = 6.dp)
                ) {
                    Text(text = stringResource(id = R.string.button_sign_in), fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun ForumHeader(
    forumInfoImmutableHolder: ImmutableHolder<ForumInfo>,
    onOpenForumInfo: () -> Unit,
    onBtnClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (forum) = forumInfoImmutableHolder
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Avatar(
                data = forum.avatar,
                size = Sizes.Large,
                contentDescription = null
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.debounceClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onOpenForumInfo
                    )
                ) {
                    Text(
                        text = stringResource(id = R.string.title_forum, forum.name),
                        style = MaterialTheme.typography.h6,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                // Required forum header subtitle (§2.3): "关注 X · 帖子 Y"
                Text(
                    text = "关注 ${forum.member_num.getShortNumString()} · 帖子 ${forum.thread_num.getShortNumString()}",
                    style = MaterialTheme.typography.caption,
                    color = ExtendedTheme.colors.textSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                AnimatedVisibility(visible = forum.is_like == 1) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        LinearProgressIndicator(
                            progress = max(
                                0F,
                                min(
                                    1F,
                                    forum.cur_score * 1.0F / (max(1.0F, forum.levelup_score * 1.0F))
                                )
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(100))
                                .height(8.dp),
                            color = ExtendedTheme.colors.primary,
                            backgroundColor = ExtendedTheme.colors.primary.copy(alpha = 0.25f)
                        )
                        Text(
                            text = stringResource(
                                id = R.string.tip_forum_header_liked,
                                forum.user_level.toString(),
                                forum.level_name
                            ),
                            style = MaterialTheme.typography.caption,
                            color = ExtendedTheme.colors.textSecondary,
                            fontSize = 10.sp,
                        )
                    }
                }
            }
            val btnEnabled =
                (forum.is_like != 1) || (forum.sign_in_info?.user_info?.is_sign_in != 1)
            if (LocalAccount.current != null) {
                Button(
                    onClick = onBtnClick,
                    elevation = null,
                    shape = RoundedCornerShape(100),
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = ExtendedTheme.colors.primary,
                        contentColor = ExtendedTheme.colors.onAccent
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                    enabled = btnEnabled
                ) {
                    val text = when {
                        forum.is_like != 1 -> stringResource(id = R.string.button_follow)
                        forum.sign_in_info?.user_info?.is_sign_in == 1 -> stringResource(
                            id = R.string.button_signed_in,
                            forum.sign_in_info.user_info.cont_sign_num
                        )

                        else -> stringResource(id = R.string.button_sign_in)
                    }
                    Text(text = text, fontSize = 13.sp)
                }
            }
        }
//        Row(
//            modifier = Modifier
//                .clip(RoundedCornerShape(8.dp))
//                .background(color = ExtendedTheme.colors.chip)
//                .padding(vertical = 20.dp),
//            verticalAlignment = Alignment.CenterVertically,
//        ) {
//            StatCardItem(
//                statNum = forum.member_num,
//                statText = stringResource(id = R.string.text_stat_follow)
//            )
//            HorizontalDivider(color = Color(if (ExtendedTheme.colors.isNightMode) 0xFF808080 else 0xFFDEDEDE))
//            StatCardItem(
//                statNum = forum.thread_num,
//                statText = stringResource(id = R.string.text_stat_threads)
//            )
//            HorizontalDivider(color = Color(if (ExtendedTheme.colors.isNightMode) 0xFF808080 else 0xFFDEDEDE))
//            StatCardItem(
//                statNum = forum.post_num,
//                statText = stringResource(id = R.string.title_stat_posts_num)
//            )
//        }
    }
}

private fun shareForum(context: Context, forumName: String) {
    TiebaUtil.shareText(
        context,
        "https://tieba.baidu.com/f?kw=$forumName",
        context.getString(R.string.title_forum, forumName)
    )
}

private suspend fun sendToDesktop(
    context: Context,
    forum: ForumInfo,
    onSuccess: () -> Unit = {},
    onFailure: (String) -> Unit = {}
) {
    requestPinShortcut(
        context,
        "forum_${forum.id}",
        forum.avatar,
        context.getString(R.string.title_forum, forum.name),
        Intent(Intent.ACTION_VIEW).setData(Uri.parse("tblite://forum/${forum.name}")),
        onSuccess = onSuccess,
        onFailure = onFailure
    )
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterialApi::class)
@Destination(
    deepLinks = [
        DeepLink(uriPattern = "tblite://forum/{forumName}")
    ]
)
@Composable
fun ForumPage(
    forumName: String,
    viewModel: ForumViewModel = pageViewModel(),
    navigator: DestinationsNavigator
) {
    val context = LocalContext.current
    LazyLoad(loaded = viewModel.initialized) {
        viewModel.send(ForumUiIntent.Load(forumName, getSortType(context, forumName)))
        viewModel.initialized = true
    }

    val snackbarHostState = remember { SnackbarHostState() }
    viewModel.onEvent<ForumUiEvent.SignIn.Success> {
        snackbarHostState.showSnackbar(
            message = context.getString(
                R.string.toast_sign_success,
                "${it.signBonusPoint}",
                "${it.userSignRank}"
            )
        )
    }
    viewModel.onEvent<ForumUiEvent.SignIn.Failure> {
        snackbarHostState.showSnackbar(
            message = context.getString(
                R.string.toast_sign_failed,
                it.errorMsg
            )
        )
    }
    viewModel.onEvent<ForumUiEvent.Like.Success> {
        snackbarHostState.showSnackbar(
            message = context.getString(
                R.string.toast_like_success,
                it.memberSum,
            )
        )
    }
    viewModel.onEvent<ForumUiEvent.Like.Failure> {
        snackbarHostState.showSnackbar(
            message = context.getString(
                R.string.toast_like_failed,
                it.errorMsg
            )
        )
    }
    viewModel.onEvent<ForumUiEvent.Unlike.Success> {
        snackbarHostState.showSnackbar(
            message = context.getString(
                R.string.toast_unlike_success
            )
        )
    }
    viewModel.onEvent<ForumUiEvent.Unlike.Failure> {
        snackbarHostState.showSnackbar(
            message = context.getString(
                R.string.toast_unlike_failed,
                it.errorMsg
            )
        )
    }

    val isLoading by viewModel.uiState.collectPartialAsState(
        prop1 = ForumUiState::isLoading,
        initial = false
    )
    val isError by viewModel.uiState.collectPartialAsState(
        prop1 = ForumUiState::isError,
        initial = false
    )
    val forumInfo by viewModel.uiState.collectPartialAsState(
        prop1 = ForumUiState::forum,
        initial = null
    )
    val tbs by viewModel.uiState.collectPartialAsState(prop1 = ForumUiState::tbs, initial = null)
    val navTabInfo by viewModel.uiState.collectPartialAsState(
        prop1 = ForumUiState::navTabInfo,
        initial = null
    )
    val generalTabs by remember {
        derivedStateOf {
            navTabInfo?.tab?.filter { it.isGeneralTab == 1 }?.filter { it.tabType == 15 } ?: emptyList()
        }
    }

    val account = LocalAccount.current
    val pagerState = rememberPagerState(pageCount = { 2 + generalTabs.size })
    val latestListState = rememberLazyListState()
    val goodListState = rememberLazyListState()

    val currentPage by remember {
        derivedStateOf {
            pagerState.currentPage
        }
    }

    val currentListState = if (currentPage == 0) latestListState else goodListState

    val coroutineScope = rememberCoroutineScope()

    val density = LocalDensity.current
    val topBarTotalHeight = statusBarTopInset() + DesignTokens.TopBarHeight
    val topBarTotalHeightPx = with(density) { topBarTotalHeight.toPx() }
    val surfaceColor = ExtendedTheme.colors.background

    var heightOffset by rememberSaveable { mutableFloatStateOf(0f) }
    var headerHeight by rememberSaveable {
        mutableFloatStateOf(
            with(density) {
                (topBarTotalHeight + Sizes.Large + 16.dp * 2).toPx()
            }
        )
    }

    val isListAtTop by remember {
        derivedStateOf {
            currentListState.firstVisibleItemIndex == 0 && currentListState.firstVisibleItemScrollOffset == 0
        }
    }

    val isHeaderExpanded by remember {
        derivedStateOf { heightOffset == 0f }
    }

    val enablePullToRefresh by remember {
        derivedStateOf { currentPage < 2 && isListAtTop && isHeaderExpanded }
    }

    val isShowTopBarArea by remember {
        derivedStateOf {
            heightOffset.absoluteValue < (headerHeight - topBarTotalHeightPx).coerceAtLeast(1f)
        }
    }

    val unlikeDialogState = rememberDialogState()

    LaunchedEffect(forumInfo) {
        if (forumInfo != null && !context.appPreferences.incognitoMode) {
            val (forum) = forumInfo as ImmutableHolder<ForumInfo>
            HistoryUtil.saveHistory(
                History(
                    title = context.getString(R.string.title_forum, forum.name),
                    timestamp = System.currentTimeMillis(),
                    avatar = forum.avatar,
                    type = HistoryUtil.TYPE_FORUM,
                    data = forum.name,
                    extras = Json.encodeToString(ForumHistoryExtra(forum.id))
                )
            )
        }
    }

    if (account != null && forumInfo != null) {
        ConfirmDialog(
            dialogState = unlikeDialogState,
            onConfirm = {
                viewModel.send(
                    ForumUiIntent.Unlike(forumInfo!!.get { id }, forumName, tbs ?: account.tbs)
                )
            },
            title = {
                Text(
                    text = stringResource(
                        id = R.string.title_dialog_unfollow_forum,
                        forumName
                    )
                )
            }
        )
    }

    onGlobalEvent<GlobalEvent.AddThreadSuccess>() {
        coroutineScope.launch {
            if (currentPage >= 2) {
                emitGlobalEvent(GeneralTabListUiEvent.BackToTop)
                emitGlobalEvent(GeneralTabListUiEvent.Refresh())
            } else {
                emitGlobalEventSuspend(
                    ForumThreadListUiEvent.BackToTop(
                        currentPage == 1
                    )
                )
                emitGlobalEventSuspend(
                    ForumThreadListUiEvent.Refresh(
                        currentPage == 1,
                        getSortType(
                            context,
                            forumName
                        )
                    )
                )
            }
        }
    }

    var replyOverlayArgs by remember { mutableStateOf<ReplyArgs?>(null) }
    val forumPageBackdrop = rememberLayerBackdrop()
    val forumContentBackdrop = rememberLayerBackdrop()
    val activeForumPageBackdrop = if (GlassPrefs.glassEnabled) forumPageBackdrop else null
    val activeForumBackdrop = if (GlassPrefs.glassEnabled) forumContentBackdrop else null
    val imeVisible = WindowInsets.ime.getBottom(density) > 0
    val showFilterCapsuleRow = forumInfo != null &&
        replyOverlayArgs == null &&
        !imeVisible &&
        GlassHelp.current == null &&
        GlassDialogRegistry.current == null

    onGlobalEvent<ForumThreadListUiEvent.AddThread>(
        filter = { it.forumName == forumName },
    ) {
        if (account == null) {
            context.toastShort(R.string.title_not_logged_in)
        } else if (forumInfo != null) {
            replyOverlayArgs = ReplyArgs(
                forumId = forumInfo!!.get { id },
                forumName = forumName,
                threadId = 0L,
            )
        } else context.toastShort(R.string.toast_add_thread_failed)
    }

    ProvideNavigator(navigator = navigator) {
        CompositionLocalProvider(
            LocalPageBackdrop provides activeForumPageBackdrop,
            LocalTopBarBackdrop provides activeForumPageBackdrop,
            LocalSnackbarHostState provides snackbarHostState,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(surfaceColor),
            ) {
                // Layer 0: Flat page background backdrop for top bar glass buttons (zero self-ref!)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (activeForumPageBackdrop != null) Modifier.layerBackdrop(activeForumPageBackdrop)
                            else Modifier,
                        )
                        .background(surfaceColor),
                )

                // Layer 1: Scrollable content recording layer ONLY (NO top bar, NO blur band, NO bottom capsule/FAB/overlay)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (activeForumBackdrop != null) Modifier.layerBackdrop(activeForumBackdrop)
                            else Modifier,
                        )
                        .background(surfaceColor),
                ) {
                    StateScreen(
                        modifier = Modifier.fillMaxSize(),
                        isEmpty = forumInfo == null,
                        isError = isError,
                        isLoading = isLoading,
                        onReload = {
                            viewModel.send(
                                ForumUiIntent.Load(
                                    forumName,
                                    getSortType(context, forumName)
                                )
                            )
                        },
                        loadingScreen = {
                            LoadingPlaceholder(
                                forumName = forumName,
                                topPadding = topBarTotalHeight,
                            )
                        }
                    ) {
                        var isFakeLoading by remember { mutableStateOf(false) }
                        LaunchedEffect(isFakeLoading) {
                            if (isFakeLoading) {
                                delay(1000)
                                isFakeLoading = false
                            }
                        }

                        PullToRefreshLayout(
                            refreshing = isFakeLoading,
                            enabled = enablePullToRefresh,
                            indicator = { isRefreshing, willLoad ->
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = topBarTotalHeight + 8.dp),
                                ) {
                                    Text(
                                        text = if (isRefreshing || willLoad)
                                            stringResource(id = R.string.release_to_refresh)
                                        else stringResource(id = R.string.pull_down_to_refresh),
                                        modifier = Modifier.align(Alignment.Center),
                                        style = MaterialTheme.typography.caption,
                                    )
                                }
                            },
                            onRefresh = {
                                coroutineScope.emitGlobalEvent(
                                    ForumThreadListUiEvent.Refresh(
                                        currentPage == 1,
                                        getSortType(
                                            context,
                                            forumName
                                        )
                                    )
                                )
                                isFakeLoading = true
                            }
                        ) {
                            val headerNestedScrollConnection = remember {
                                object : NestedScrollConnection {
                                    override fun onPreScroll(
                                        available: Offset,
                                        source: NestedScrollSource,
                                    ): Offset {
                                        if (available.y < 0) {
                                            val prevHeightOffset = heightOffset
                                            heightOffset = max(heightOffset + available.y, -headerHeight)
                                            if (prevHeightOffset != heightOffset) {
                                                return available.copy(x = 0f)
                                            }
                                        }

                                        return Offset.Zero
                                    }

                                    override fun onPostScroll(
                                        consumed: Offset,
                                        available: Offset,
                                        source: NestedScrollSource,
                                    ): Offset {
                                        if (available.y > 0f) {
                                            // Adjust the height offset in case the consumed delta Y is less than what was
                                            // recorded as available delta Y in the pre-scroll.
                                            val prevHeightOffset = heightOffset
                                            heightOffset = min(heightOffset + available.y, 0f)
                                            if (prevHeightOffset != heightOffset) {
                                                return available.copy(x = 0f)
                                            }
                                        }

                                        return Offset.Zero
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .nestedScroll(headerNestedScrollConnection)
                            ) {
                                Column {
                                    val containerHeight by remember {
                                        derivedStateOf {
                                            with(density) {
                                                (headerHeight + heightOffset).toDp()
                                            }
                                        }
                                    }
                                    val childRefreshTopPadding = (topBarTotalHeight - containerHeight).coerceAtLeast(0.dp)
                                    Box(
                                        modifier = Modifier
                                            .height(containerHeight)
                                            .clipToBounds()
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .wrapContentHeight(
                                                    align = Alignment.Bottom,
                                                    unbounded = true
                                                )
                                                .onSizeChanged {
                                                    headerHeight = it.height.toFloat()
                                                }
                                        ) {
                                            forumInfo?.let { holder ->
                                                ForumHeader(
                                                    forumInfoImmutableHolder = holder,
                                                    onOpenForumInfo = {
                                                        navigator.navigate(
                                                            ForumDetailPageDestination(
                                                                forumId = holder.get { this.id })
                                                        )
                                                    },
                                                    onBtnClick = {
                                                        val (forum) = holder
                                                        when {
                                                            forum.is_like != 1 -> viewModel.send(
                                                                ForumUiIntent.Like(
                                                                    forum.id,
                                                                    forum.name,
                                                                    tbs ?: account!!.tbs
                                                                )
                                                            )

                                                            forum.sign_in_info?.user_info?.is_sign_in != 1 -> {
                                                                viewModel.send(
                                                                    ForumUiIntent.SignIn(
                                                                        forum.id,
                                                                        forum.name,
                                                                        tbs ?: account!!.tbs
                                                                    )
                                                                )
                                                            }
                                                        }
                                                    },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(
                                                            top = topBarTotalHeight + 16.dp,
                                                            start = 16.dp,
                                                            end = 16.dp,
                                                            bottom = 16.dp,
                                                        )
                                                )
                                            }
                                        }
                                    }

                                    // Floating glass filter capsules replace the legacy ScrollableTabRow (§2.3, 整改清单 #1).
                                    if (forumInfo != null) {
                                        LazyLoadHorizontalPager(
                                            state = pagerState,
                                            modifier = Modifier.fillMaxSize(),
                                            key = { it },
                                            verticalAlignment = Alignment.Top,
                                            userScrollEnabled = true,
                                        ) { pageIndex ->
                                            when (pageIndex) {
                                                0, 1 -> ForumThreadListPage(
                                                    forumId = forumInfo!!.get { id },
                                                    forumName = forumInfo!!.get { name },
                                                    isGood = pageIndex == 1,
                                                    lazyListState = if (pageIndex == 0) latestListState else goodListState,
                                                    refreshIndicatorTopPadding = childRefreshTopPadding,
                                                )
                                                else -> {
                                                    val tabIndex = pageIndex - 2
                                                    if (tabIndex < generalTabs.size) {
                                                        GeneralTabListPage(
                                                            forumId = forumInfo!!.get { id },
                                                            forumName = forumInfo!!.get { name },
                                                            navTabInfo = generalTabs[tabIndex],
                                                            viewModel = pageViewModel(key = "general_tab_$tabIndex"),
                                                            refreshIndicatorTopPadding = childRefreshTopPadding,
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } // end Box(layerBackdrop(activeForumBackdrop)) so sibling overlays NEVER self-reference

                // Layer 2A: Sibling progressive 24dp Kyant top bar blur band sampling forumContentBackdrop (§6.6)
                SiblingTopBarBlurBand(
                    height = topBarTotalHeight,
                    contentBackdrop = activeForumBackdrop,
                    surfaceColor = surfaceColor,
                    modifier = Modifier.align(Alignment.TopCenter),
                )

                // Layer 2B: Crisp unified ForumToolbar sitting ABOVE blur band; glass buttons sample Layer 0
                Box(modifier = Modifier.align(Alignment.TopCenter)) {
                    ForumToolbar(
                        forumName = forumName,
                        showTitle = forumInfo != null && !isShowTopBarArea,
                        forumId = forumInfo?.get { id },
                        onShare = { shareForum(context, forumName) },
                        onSendToDesktop = if (forumInfo != null) {
                            {
                                val (forum) = forumInfo!!
                                coroutineScope.launch {
                                    sendToDesktop(
                                        context,
                                        forum,
                                        onSuccess = {
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar(
                                                    message = context.getString(
                                                        R.string.toast_send_to_desktop_success
                                                    )
                                                )
                                            }
                                        },
                                        onFailure = {
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar(
                                                    message = context.getString(
                                                        R.string.toast_send_to_desktop_failed,
                                                        it
                                                    )
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        } else null,
                        onUnlike = if (forumInfo != null) {
                            { unlikeDialogState.show() }
                        } else null,
                    )
                }

                // Layer 2C-1: floating liquid glass filter capsule row (samples forumContentBackdrop, never self-refs)
                if (showFilterCapsuleRow) {
                    val latestLabel = stringResource(id = R.string.tab_forum_latest)
                    val goodLabel = stringResource(id = R.string.tab_forum_good)
                    val filterLabels = remember(generalTabs, latestLabel, goodLabel) {
                        buildList {
                            add(latestLabel)
                            add(goodLabel)
                            generalTabs.forEach { add(it.tabName) }
                        }
                    }
                    val safeIndex = currentPage.coerceIn(0, (filterLabels.size - 1).coerceAtLeast(0))
                    val selectedFilterLabel = filterLabels[safeIndex]
                    FloatingFilterChips(
                        backdrop = activeForumBackdrop,
                        labels = filterLabels,
                        selectedLabel = selectedFilterLabel,
                        onSelect = { label ->
                            val targetIndex = filterLabels.indexOf(label)
                            if (targetIndex in 0 until pagerState.pageCount) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(targetIndex)
                                }
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = DesignTokens.CapsuleRowGap),
                    )
                }

                // Layer 2C-2: Forum FAB (detached liquid glass circle above floating filter capsule row; samples activeForumBackdrop as sibling)
                if (forumInfo != null &&
                    replyOverlayArgs == null &&
                    !imeVisible &&
                    (context.appPreferences.forumFabFunction != "hide" || (context.appPreferences.hideReply == true && context.appPreferences.forumFabFunction == "post"))
                ) {
                    GlassActionButton(
                        backdrop = activeForumBackdrop,
                        size = DesignTokens.FabSize,
                        onClick = {
                            when (context.appPreferences.forumFabFunction) {
                                "refresh" -> {
                                    coroutineScope.launch {
                                        if (currentPage >= 2) {
                                            emitGlobalEvent(GeneralTabListUiEvent.BackToTop)
                                            emitGlobalEvent(GeneralTabListUiEvent.Refresh())
                                        } else {
                                            emitGlobalEventSuspend(
                                                ForumThreadListUiEvent.BackToTop(
                                                    currentPage == 1
                                                )
                                            )
                                            emitGlobalEventSuspend(
                                                ForumThreadListUiEvent.Refresh(
                                                    currentPage == 1,
                                                    getSortType(
                                                        context,
                                                        forumName
                                                    )
                                                )
                                            )
                                        }
                                    }
                                }

                                "back_to_top" -> {
                                    coroutineScope.launch {
                                        if (currentPage >= 2) {
                                            emitGlobalEvent(GeneralTabListUiEvent.BackToTop)
                                        } else {
                                            emitGlobalEvent(
                                                ForumThreadListUiEvent.BackToTop(
                                                    currentPage == 1
                                                )
                                            )
                                        }
                                    }
                                }

                                else -> {
                                    coroutineScope.launch {
                                        emitGlobalEvent(
                                            ForumThreadListUiEvent.AddThread(forumName)
                                        )
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .navigationBarsPadding()
                            .padding(
                                end = DesignTokens.ContentPadding,
                                bottom = if (showFilterCapsuleRow) DesignTokens.ForumFabBottomAboveCapsuleRow
                                else DesignTokens.ForumFabBottomPlain,
                            ),
                    ) {
                        Icon(
                            imageVector = when (context.appPreferences.forumFabFunction) {
                                "refresh" -> Icons.Rounded.Refresh
                                "back_to_top" -> Icons.Rounded.VerticalAlignTop
                                else -> Icons.Rounded.Add
                            },
                            contentDescription = null,
                            tint = ExtendedTheme.colors.primary,
                        )
                    }
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(
                            bottom = if (showFilterCapsuleRow) DesignTokens.LoadMoreIndicatorBottomAboveCapsuleRow
                            else DesignTokens.NoDockBottomPadding,
                        ),
                )

                // Layer 2C-3: in-page floating liquid glass post editor (§2.5, 整改清单 #4)
                FloatingGlassReplyOverlay(
                    show = replyOverlayArgs != null,
                    args = replyOverlayArgs,
                    backdrop = activeForumBackdrop,
                    onDismiss = { replyOverlayArgs = null },
                )
            }
        }
    }
}

@Composable
fun LoadingPlaceholder(
    forumName: String,
    topPadding: Dp = 0.dp,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topPadding),
    ) {
        ForumHeaderPlaceholder(
            forumName = forumName,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
        Row(modifier = Modifier.height(48.dp)) {
            persistentListOf(
                stringResource(id = R.string.tab_forum_latest),
                stringResource(id = R.string.tab_forum_good),
            ).fastForEach {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = it,
                        modifier = Modifier.placeholder(
                            visible = true,
                            color = MaterialTheme.colors.surface,
                            highlight = PlaceholderHighlight.fade(),
                        ),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.sp,
                        style = MaterialTheme.typography.button,
                    )
                }
            }
        }
        repeat(4) {
            FeedCardPlaceholder()
        }
    }
}

@Composable
private fun ForumToolbar(
    forumName: String,
    showTitle: Boolean,
    forumId: Long? = null,
    onShare: () -> Unit,
    onSendToDesktop: (() -> Unit)? = null,
    onUnlike: (() -> Unit)? = null,
) {
    val navigator = LocalNavigator.current
    var menuExpanded by remember { mutableStateOf(false) }
    val titleClearance = if (forumId != null) {
        DesignTokens.ContentPadding +
            DesignTokens.TopBarCircleButtonSize * 2 +
            DesignTokens.ActionButtonGap * 2
    } else {
        DesignTokens.TopBarTitleHorizontalPadding
    }
    SubpageTopBar(
        titleContent = {
            AnimatedVisibility(
                visible = showTitle,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                top.yukonga.miuix.kmp.basic.Text(
                    text = stringResource(id = R.string.title_forum, forumName),
                    style = MiuixTheme.textStyles.title3,
                    fontWeight = FontWeight.SemiBold,
                    color = MiuixTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        onBack = { navigator.navigateUp() },
        titleHorizontalPadding = titleClearance,
        actions = {
            if (forumId != null) {
                var lastClickTime by remember { mutableLongStateOf(0L) }
                GlassActionButton(
                    backdrop = topBarGlassBackdrop(),
                    onClick = {
                        val currentTime = System.currentTimeMillis()
                        val delayMillis = 500L
                        if (currentTime - lastClickTime >= delayMillis) {
                            navigator.navigate(ForumSearchPostPageDestination(forumName, forumId))
                        }
                        lastClickTime = currentTime
                    },
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = stringResource(id = R.string.btn_search_in_forum),
                        tint = MiuixTheme.colorScheme.onSurface,
                        modifier = Modifier.size(DesignTokens.TopBarIconSize),
                    )
                }
            }
            Box {
                GlassActionButton(
                    backdrop = topBarGlassBackdrop(),
                    onClick = { menuExpanded = true },
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(id = R.string.btn_more),
                        tint = MiuixTheme.colorScheme.onSurface,
                        modifier = Modifier.size(DesignTokens.TopBarIconSize),
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(color = MaterialTheme.colors.surface),
                ) {
                    ProvideContentColor(color = ExtendedTheme.colors.text) {
                        DropdownMenuItem(
                            onClick = {
                                menuExpanded = false
                                onShare()
                            }
                        ) {
                            Text(text = stringResource(id = R.string.title_share))
                        }
                        if (onSendToDesktop != null) {
                            DropdownMenuItem(
                                onClick = {
                                    menuExpanded = false
                                    onSendToDesktop()
                                }
                            ) {
                                Text(text = stringResource(id = R.string.title_send_to_desktop))
                            }
                        }
                        if (onUnlike != null) {
                            DropdownMenuItem(
                                onClick = {
                                    menuExpanded = false
                                    onUnlike()
                                }
                            ) {
                                Text(text = stringResource(id = R.string.title_unfollow))
                            }
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun RowScope.StatCardItem(
    statNum: Int,
    statText: String
) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = statNum.getShortNumString(),
            fontSize = 20.sp,
            fontFamily = FontFamily(
                Typeface.createFromAsset(
                    LocalContext.current.assets,
                    "bebas.ttf"
                )
            ),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = statText,
            fontSize = 12.sp,
            color = ExtendedTheme.colors.textSecondary
        )
    }
}