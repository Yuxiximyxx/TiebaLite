package com.huanchengfly.tieba.post.ui.page.main.explore

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.emitGlobalEvent
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.ui.miuix.DesignTokens
import com.huanchengfly.tieba.post.ui.miuix.FilterChip
import com.huanchengfly.tieba.post.ui.miuix.GlassPrefs
import com.huanchengfly.tieba.post.ui.miuix.LocalPageBackdrop
import com.huanchengfly.tieba.post.ui.miuix.statusBarTopInset
import com.huanchengfly.tieba.post.ui.page.main.explore.concern.ConcernPage
import com.huanchengfly.tieba.post.ui.page.main.explore.hot.HotPageContent
import com.huanchengfly.tieba.post.ui.page.main.explore.personalized.PersonalizedPage
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

private data class ExploreTabItem(
    val id: String,
    val label: String,
    val content: @Composable () -> Unit,
)

/**
 * 动态 tab: restores all 3 original sub-tabs (关注 / 推荐 / 热门).
 * Content sits inside MainPage's contentBackdrop so scrolling passes cleanly underneath
 * MainPage's sibling 24dp progressive top bar blur band!
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExplorePage(
    topPadding: Dp = statusBarTopInset() + 68.dp,
) {
    val account = LocalAccount.current
    val loggedIn = remember(account) { account != null }
    val concernLabel = stringResource(id = R.string.title_concern)
    val personalizedLabel = stringResource(id = R.string.title_personalized)
    val hotLabel = stringResource(id = R.string.title_hot)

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

    val pages = remember(loggedIn, concernLabel, personalizedLabel, hotLabel, bottomPadding, indicatorBottomPadding) {
        buildList {
            if (loggedIn) {
                add(
                    ExploreTabItem("concern", concernLabel) {
                        ConcernPage(
                            bottomPadding = bottomPadding,
                            indicatorBottomPadding = indicatorBottomPadding,
                        )
                    }
                )
            }
            add(
                ExploreTabItem("personalized", personalizedLabel) {
                    PersonalizedPage(
                        bottomPadding = bottomPadding,
                        indicatorBottomPadding = indicatorBottomPadding,
                    )
                }
            )
            add(
                ExploreTabItem("hot", hotLabel) {
                    HotPageContent(bottomPadding = bottomPadding)
                }
            )
        }
    }
    val pagerState = rememberPagerState(initialPage = if (loggedIn) 1 else 0) { pages.size }
    val coroutineScope = rememberCoroutineScope()

    onGlobalEvent<GlobalEvent.Refresh>(filter = { it.key == "explore" }) {
        val current = pages.getOrNull(pagerState.currentPage) ?: return@onGlobalEvent
        coroutineScope.emitGlobalEvent(GlobalEvent.Refresh(current.id))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed pager so feed items scroll right under MainPage's progressive blur band
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = topPadding, bottom = 8.dp)
                    .padding(horizontal = DesignTokens.ContentPadding),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                pages.forEachIndexed { index, item ->
                    val selected = pagerState.currentPage == index
                    FilterChip(
                        backdrop = LocalPageBackdrop.current,
                        selected = selected,
                        onClick = {
                            coroutineScope.launch {
                                if (pagerState.currentPage == index) {
                                    emitGlobalEvent(GlobalEvent.Refresh(item.id))
                                } else {
                                    pagerState.animateScrollToPage(index)
                                }
                            }
                        },
                    ) {
                        Text(
                            text = item.label,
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
                pages[index].content()
            }
        }
    }
}
