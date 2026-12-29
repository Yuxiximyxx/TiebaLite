package com.huanchengfly.tieba.post.ui.page.main.notifications

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.miuix.DesignTokens
import com.huanchengfly.tieba.post.ui.miuix.FilterChip
import com.huanchengfly.tieba.post.ui.miuix.GlassPrefs
import com.huanchengfly.tieba.post.ui.miuix.LocalPageBackdrop
import com.huanchengfly.tieba.post.ui.miuix.SubpageScaffold
import com.huanchengfly.tieba.post.ui.miuix.statusBarTopInset
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.main.notifications.list.NotificationsListPage
import com.huanchengfly.tieba.post.ui.page.main.notifications.list.NotificationsType
import com.ramcosta.composedestinations.annotation.DeepLink
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@OptIn(ExperimentalFoundationApi::class)
@Destination(
    deepLinks = [
        DeepLink(uriPattern = "tblite://notifications/{initialTab}"),
    ],
)
@Composable
fun NotificationsPage(
    navigator: DestinationsNavigator,
    initialTab: Int = 0,
) {
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    ProvideNavigator(navigator = navigator) {
        SubpageScaffold(
            title = stringResource(id = R.string.title_notifications),
            onBack = { navigator.navigateUp() },
        ) { topPadding ->
            NotificationsContent(
                initialTab = initialTab,
                topPadding = topPadding,
                bottomPadding = navBottom + DesignTokens.NoDockBottomPadding,
                indicatorBottomPadding = navBottom + DesignTokens.LoadMoreIndicatorGap,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NotificationsPage(
    initialTab: Int = 0,
    topPadding: Dp = statusBarTopInset() + 68.dp,
) {
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomPadding = navBottom + if (GlassPrefs.floatingDockEnabled) {
        DesignTokens.FloatingDockBottomPadding
    } else {
        DesignTokens.StandardNavBarBottomPadding
    }
    val indicatorBottomPadding = navBottom + if (GlassPrefs.floatingDockEnabled) {
        DesignTokens.LoadMoreIndicatorBottomAboveFloatingDock
    } else {
        DesignTokens.LoadMoreIndicatorBottomAboveStandardNavBar
    }

    NotificationsContent(
        initialTab = initialTab,
        topPadding = topPadding,
        bottomPadding = bottomPadding,
        indicatorBottomPadding = indicatorBottomPadding,
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NotificationsContent(
    initialTab: Int,
    topPadding: Dp,
    bottomPadding: Dp,
    indicatorBottomPadding: Dp,
) {
    val pages = listOf<Pair<String, (@Composable () -> Unit)>>(
        stringResource(id = R.string.title_reply_me) to {
            NotificationsListPage(
                type = NotificationsType.ReplyMe,
                bottomPadding = bottomPadding,
                indicatorBottomPadding = indicatorBottomPadding,
            )
        },
        stringResource(id = R.string.title_at_me) to {
            NotificationsListPage(
                type = NotificationsType.AtMe,
                bottomPadding = bottomPadding,
                indicatorBottomPadding = indicatorBottomPadding,
            )
        },
    )
    val pagerState = rememberPagerState(initialPage = initialTab) { pages.size }
    val coroutineScope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topPadding, bottom = 8.dp)
                .padding(horizontal = DesignTokens.ContentPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            pages.forEachIndexed { index, (label, _) ->
                val selected = pagerState.currentPage == index
                FilterChip(
                    backdrop = LocalPageBackdrop.current,
                    selected = selected,
                    onClick = {
                        coroutineScope.launch { pagerState.animateScrollToPage(index) }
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
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            beyondViewportPageCount = 0,
        ) { index ->
            pages[index].second()
        }
    }
}
