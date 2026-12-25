package com.huanchengfly.tieba.post.ui.page.main.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.ui.miuix.DesignTokens
import com.huanchengfly.tieba.post.ui.miuix.GlassActionButton
import com.huanchengfly.tieba.post.ui.miuix.GlassPrefs
import com.huanchengfly.tieba.post.ui.miuix.MiuixGroupCard
import com.huanchengfly.tieba.post.ui.miuix.SectionTitle
import com.huanchengfly.tieba.post.ui.miuix.TopBarBlurHost
import com.huanchengfly.tieba.post.ui.miuix.isDarkSurface
import com.huanchengfly.tieba.post.ui.miuix.statusBarTopInset
import com.huanchengfly.tieba.post.ui.miuix.topBarGlassBackdrop
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.ForumPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.LoginPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.SearchPageDestination
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import com.huanchengfly.tieba.post.utils.TiebaUtil
import kotlinx.collections.immutable.persistentListOf
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Search
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 首页 (§2.2 & §4.4):
 * - Top-left large title: app name 40sp Bold, NO English eyebrow.
 * - Top-right single glass circular button: Search (aligned decision).
 * - Exactly 3 grouped solid Miuix cards:
 *   1. 最近逛过的吧
 *   2. 关注的吧
 *   3. 一键签到
 * - No recommendation feed anywhere.
 */
@OptIn(ExperimentalMaterialApi::class)
@Composable
fun HomePage(
    viewModel: HomeViewModel = pageViewModel(),
) {
    val account = LocalAccount.current
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val isLoading by viewModel.uiState.collectPartialAsState(
        prop1 = HomeUiState::isLoading,
        initial = false,
    )
    val forums by viewModel.uiState.collectPartialAsState(
        prop1 = HomeUiState::forums,
        initial = persistentListOf(),
    )
    val topForums by viewModel.uiState.collectPartialAsState(
        prop1 = HomeUiState::topForums,
        initial = persistentListOf(),
    )
    val historyForums by viewModel.uiState.collectPartialAsState(
        prop1 = HomeUiState::historyForums,
        initial = persistentListOf(),
    )
    val isLoggedIn = remember(account) { account != null }

    onGlobalEvent<GlobalEvent.Refresh>(filter = { it.key == "home" }) {
        if (isLoggedIn) viewModel.send(HomeUiIntent.Refresh)
    }

    LaunchedEffect(Unit) {
        if (isLoggedIn && !viewModel.initialized) {
            viewModel.send(HomeUiIntent.RefreshHistory)
            viewModel.send(HomeUiIntent.Refresh)
        }
    }

    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomPadding = navBottom + if (GlassPrefs.floatingDockEnabled) {
        DesignTokens.FloatingDockBottomPadding
    } else {
        DesignTokens.StandardNavBarBottomPadding
    }
    val pullRefreshState = rememberPullRefreshState(
        refreshing = isLoading,
        onRefresh = { if (isLoggedIn) viewModel.send(HomeUiIntent.Refresh) },
    )
    val allForums = remember(topForums, forums) { topForums + forums }
    val signedCount = remember(allForums) { allForums.count { it.isSign } }

    TopBarBlurHost(
        backgroundColor = MiuixTheme.colorScheme.surface,
        initialTopBarHeight = statusBarTopInset() + 68.dp,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = DesignTokens.ContentPadding, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(id = R.string.app_name),
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = MiuixTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                )
                GlassActionButton(
                    backdrop = topBarGlassBackdrop(),
                    onClick = { navigator.navigate(SearchPageDestination) },
                ) {
                    Icon(
                        imageVector = MiuixIcons.Search,
                        contentDescription = stringResource(id = R.string.title_search),
                        tint = MiuixTheme.colorScheme.onSurface,
                        modifier = Modifier.size(DesignTokens.TopBarIconSize),
                    )
                }
            }
        },
    ) { topPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pullRefresh(pullRefreshState),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(top = topPadding, bottom = bottomPadding)
                    .padding(horizontal = DesignTokens.ContentPadding),
                verticalArrangement = Arrangement.spacedBy(DesignTokens.CardGap),
            ) {
                // ── Card 1: 最近逛过的吧 ────────────────────────────────────────
                Column {
                    SectionTitle(
                        text = "最近逛过的吧",
                        insideMargin = PaddingValues(top = 4.dp, bottom = DesignTokens.GroupTitleBottomPadding),
                    )
                    MiuixGroupCard(innerPadding = PaddingValues(DesignTokens.CardInnerPadding)) {
                        if (historyForums.isEmpty()) {
                            Text(
                                text = "暂无最近逛过的吧",
                                fontSize = 14.sp,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        } else {
                            val chipBg = if (isDarkSurface()) Color(0xFF323234) else Color(0xFFF2F2F7)
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(historyForums, key = { it.data }) { item ->
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(percent = 50))
                                            .background(chipBg)
                                            .clickable {
                                                navigator.navigate(ForumPageDestination(item.data))
                                            }
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Avatar(
                                            data = item.avatar,
                                            contentDescription = null,
                                            size = 24.dp,
                                            shape = CircleShape,
                                        )
                                        Text(
                                            text = item.title,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MiuixTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Card 2: 关注的吧 ────────────────────────────────────────────
                Column {
                    SectionTitle(
                        text = "关注的吧",
                        insideMargin = PaddingValues(top = 8.dp, bottom = DesignTokens.GroupTitleBottomPadding),
                    )
                    MiuixGroupCard {
                        when {
                            !isLoggedIn -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { navigator.navigate(LoginPageDestination) }
                                        .padding(DesignTokens.CardInnerPadding),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "未登录",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MiuixTheme.colorScheme.onSurface,
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "点按登录以查看关注的吧",
                                            fontSize = 13.sp,
                                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                        )
                                    }
                                    Text(
                                        text = "›",
                                        fontSize = 18.sp,
                                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                    )
                                }
                            }
                            allForums.isEmpty() -> {
                                Box(modifier = Modifier.padding(DesignTokens.CardInnerPadding)) {
                                    Text(
                                        text = if (isLoading) "正在加载…" else "暂未关注任何贴吧",
                                        fontSize = 14.sp,
                                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                    )
                                }
                            }
                            else -> {
                                allForums.forEachIndexed { index, item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                navigator.navigate(ForumPageDestination(item.forumName))
                                            }
                                            .padding(horizontal = DesignTokens.CardInnerPadding, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Avatar(
                                            data = item.avatar,
                                            size = 40.dp,
                                            contentDescription = item.forumName,
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.forumName,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MiuixTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = stringResource(R.string.hot_num, item.hotNum.getShortNumString()),
                                                fontSize = 12.sp,
                                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                            )
                                        }
                                        val badgeBg = if (item.isSign) {
                                            MiuixTheme.colorScheme.primary.copy(alpha = 0.14f)
                                        } else if (isDarkSurface()) Color(0xFF323234) else Color(0xFFF2F2F7)
                                        val badgeColor = if (item.isSign) {
                                            MiuixTheme.colorScheme.primary
                                        } else {
                                            MiuixTheme.colorScheme.onSurfaceVariantSummary
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(DesignTokens.concentricRadius(DesignTokens.CardCornerRadius, 6.dp)))
                                                .background(badgeBg)
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                        ) {
                                            Text(
                                                text = if (item.isSign) "Lv.${item.levelId} ✓" else "Lv.${item.levelId}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = badgeColor,
                                            )
                                        }
                                    }
                                    if (index < allForums.lastIndex) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 68.dp)
                                                .height(0.5.dp)
                                                .background(
                                                    if (isDarkSurface()) Color.White.copy(alpha = 0.08f)
                                                    else Color.Black.copy(alpha = 0.06f),
                                                ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Card 3: 一键签到 ────────────────────────────────────────────
                Column {
                    SectionTitle(
                        text = "一键签到",
                        insideMargin = PaddingValues(top = 8.dp, bottom = DesignTokens.GroupTitleBottomPadding),
                    )
                    MiuixGroupCard(innerPadding = PaddingValues(DesignTokens.CardInnerPadding)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isLoggedIn) {
                                        "今日已签 $signedCount / ${allForums.size}"
                                    } else {
                                        "登录后可一键签到"
                                    },
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MiuixTheme.colorScheme.onSurface,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "批量签到全部关注的贴吧",
                                    fontSize = 13.sp,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            TextButton(
                                text = "签到",
                                onClick = {
                                    if (isLoggedIn) {
                                        TiebaUtil.startSign(context)
                                    } else {
                                        navigator.navigate(LoginPageDestination)
                                    }
                                },
                                colors = ButtonDefaults.textButtonColorsPrimary(),
                                cornerRadius = DesignTokens.DialogButtonCornerRadius,
                                minHeight = DesignTokens.PrimaryButtonHeight,
                            )
                        }
                    }
                }
            }

            PullRefreshIndicator(
                refreshing = isLoading,
                state = pullRefreshState,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = topPadding),
                backgroundColor = DesignTokens.cardSurface(isDarkSurface()),
                contentColor = MiuixTheme.colorScheme.primary,
            )
        }
    }
}
