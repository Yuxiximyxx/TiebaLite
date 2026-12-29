package com.huanchengfly.tieba.post.ui.page.history

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.Icon
import androidx.compose.material.SnackbarHostState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.emitGlobalEvent
import com.huanchengfly.tieba.post.ui.miuix.DesignTokens
import com.huanchengfly.tieba.post.ui.miuix.FilterChip
import com.huanchengfly.tieba.post.ui.miuix.GlassActionButton
import com.huanchengfly.tieba.post.ui.miuix.LocalPageBackdrop
import com.huanchengfly.tieba.post.ui.miuix.SubpageScaffold
import com.huanchengfly.tieba.post.ui.miuix.topBarGlassBackdrop
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.history.list.HistoryListPage
import com.huanchengfly.tieba.post.ui.page.history.list.HistoryListUiEvent
import com.huanchengfly.tieba.post.utils.HistoryUtil
import com.ramcosta.composedestinations.annotation.DeepLink
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@OptIn(ExperimentalFoundationApi::class)
@Destination(
    deepLinks = [
        DeepLink(uriPattern = "tblite://history")
    ]
)
@Composable
fun HistoryPage(
    navigator: DestinationsNavigator
) {
    val pagerState = rememberPagerState { 2 }
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomPadding = navBottom + DesignTokens.NoDockBottomPadding
    val indicatorBottomPadding = navBottom + DesignTokens.LoadMoreIndicatorGap
    val labels = listOf(
        stringResource(id = R.string.title_history_thread),
        stringResource(id = R.string.title_history_forum),
    )

    SubpageScaffold(
        title = stringResource(id = R.string.title_history),
        onBack = { navigator.navigateUp() },
        snackbarHostState = snackbarHostState,
        actions = {
            GlassActionButton(
                backdrop = topBarGlassBackdrop(),
                onClick = {
                    coroutineScope.launch {
                        HistoryUtil.deleteAll()
                        emitGlobalEvent(HistoryListUiEvent.DeleteAll)
                        launch {
                            snackbarHostState.showSnackbar(
                                context.getString(R.string.toast_clear_success)
                            )
                        }
                    }
                },
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = stringResource(id = R.string.title_history_delete),
                    tint = MiuixTheme.colorScheme.onSurface,
                    modifier = Modifier.size(DesignTokens.TopBarIconSize),
                )
            }
        },
    ) { topPadding ->
        val tabChipsHeader: @Composable () -> Unit = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = DesignTokens.ContentPadding,
                        end = DesignTokens.ContentPadding,
                        top = DesignTokens.TabChipsRowBottomGap,
                        bottom = DesignTokens.TabChipsRowBottomGap,
                    ),
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.ActionButtonGap),
            ) {
                labels.forEachIndexed { index, label ->
                    val selected = pagerState.currentPage == index
                    FilterChip(
                        backdrop = LocalPageBackdrop.current,
                        selected = selected,
                        onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                    ) {
                        Text(
                            text = label,
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                            color = if (selected) Color.White else MiuixTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
        ProvideNavigator(navigator = navigator) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                key = { it },
                verticalAlignment = Alignment.Top,
                userScrollEnabled = true,
            ) {
                if (it == 0) {
                    HistoryListPage(
                        type = HistoryUtil.TYPE_THREAD,
                        topPadding = topPadding,
                        bottomPadding = bottomPadding,
                        indicatorBottomPadding = indicatorBottomPadding,
                        header = tabChipsHeader,
                    )
                } else {
                    HistoryListPage(
                        type = HistoryUtil.TYPE_FORUM,
                        topPadding = topPadding,
                        bottomPadding = bottomPadding,
                        indicatorBottomPadding = indicatorBottomPadding,
                        header = tabChipsHeader,
                    )
                }
            }
        }
    }
}