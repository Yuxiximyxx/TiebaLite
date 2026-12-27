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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.emitGlobalEvent
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.ui.miuix.DesignTokens
import com.huanchengfly.tieba.post.ui.miuix.FilterChip
import com.huanchengfly.tieba.post.ui.miuix.GlassPrefs
import com.huanchengfly.tieba.post.ui.miuix.TopBarBlurHost
import com.huanchengfly.tieba.post.ui.miuix.statusBarTopInset
import com.huanchengfly.tieba.post.ui.miuix.topBarGlassBackdrop
import com.huanchengfly.tieba.post.ui.page.main.explore.concern.ConcernPage
import com.huanchengfly.tieba.post.ui.page.main.explore.hot.HotPage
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
 * 动态 tab: restores all 3 original sub-tabs (关注 / 推荐 / 热门) with glass FilterChip selector.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExplorePage() {
    val account = LocalAccount.current
    val loggedIn = remember(account) { account != null }
    val concernLabel = stringResource(id = R.string.title_concern)
    val personalizedLabel = stringResource(id = R.string.title_personalized)
    val hotLabel = stringResource(id = R.string.title_hot)

    val pages = remember(loggedIn, concernLabel, personalizedLabel, hotLabel) {
        buildList {
            if (loggedIn) {
                add(ExploreTabItem("concern", concernLabel) { ConcernPage() })
            }
            add(ExploreTabItem("personalized", personalizedLabel) { PersonalizedPage() })
            add(ExploreTabItem("hot", hotLabel) { HotPage() })
        }
    }
    val pagerState = rememberPagerState(initialPage = if (loggedIn) 1 else 0) { pages.size }
    val coroutineScope = rememberCoroutineScope()

    onGlobalEvent<GlobalEvent.Refresh>(filter = { it.key == "explore" }) {
        val current = pages.getOrNull(pagerState.currentPage) ?: return@onGlobalEvent
        coroutineScope.emitGlobalEvent(GlobalEvent.Refresh(current.id))
    }

    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomPadding = navBottom + if (GlassPrefs.floatingDockEnabled) {
        DesignTokens.FloatingDockBottomPadding
    } else {
        DesignTokens.StandardNavBarBottomPadding
    }

    TopBarBlurHost(
        backgroundColor = MiuixTheme.colorScheme.surface,
        initialTopBarHeight = statusBarTopInset() + 68.dp,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = DesignTokens.ContentPadding, vertical = 10.dp),
            ) {
                Text(
                    text = "动态",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = MiuixTheme.colorScheme.onBackground,
                    modifier = Modifier.align(Alignment.CenterStart),
                )
            }
        },
    ) { topPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topPadding, bottom = bottomPadding),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = DesignTokens.ContentPadding, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                pages.forEachIndexed { index, item ->
                    val selected = pagerState.currentPage == index
                    FilterChip(
                        backdrop = topBarGlassBackdrop(),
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
