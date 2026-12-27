package com.huanchengfly.tieba.post.ui.page.main

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.LocalNotificationCountFlow
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.emitGlobalEvent
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.ui.miuix.DesignTokens
import com.huanchengfly.tieba.post.ui.miuix.DockTabItem
import com.huanchengfly.tieba.post.ui.miuix.FloatingGlassDock
import com.huanchengfly.tieba.post.ui.miuix.GlassActionButton
import com.huanchengfly.tieba.post.ui.miuix.GlassDegrade
import com.huanchengfly.tieba.post.ui.miuix.GlassDialogRegistry
import com.huanchengfly.tieba.post.ui.miuix.GlassHelp
import com.huanchengfly.tieba.post.ui.miuix.GlassPrefs
import com.huanchengfly.tieba.post.ui.miuix.LocalContentBackdrop
import com.huanchengfly.tieba.post.ui.miuix.LocalPageBackdrop
import com.huanchengfly.tieba.post.ui.miuix.statusBarTopInset
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.LoginPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.SearchPageDestination
import com.huanchengfly.tieba.post.ui.page.main.explore.ExplorePage
import com.huanchengfly.tieba.post.ui.page.main.home.HomePage
import com.huanchengfly.tieba.post.ui.page.main.home.HomeUiIntent
import com.huanchengfly.tieba.post.ui.page.main.home.HomeViewModel
import com.huanchengfly.tieba.post.ui.page.main.notifications.NotificationsPage
import com.huanchengfly.tieba.post.ui.page.main.user.UserPage
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.huanchengfly.tieba.post.utils.TiebaUtil
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootNavGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarDisplayMode
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.All
import top.yukonga.miuix.kmp.icon.extended.Contacts
import top.yukonga.miuix.kmp.icon.extended.GridView
import top.yukonga.miuix.kmp.icon.extended.Info
import top.yukonga.miuix.kmp.icon.extended.Search
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Main 4-tab container (§2.1 & §4.3):
 * Fixed tabs: 首页 / 动态 / 消息 / 我的.
 * Zero-nesting sampling architecture:
 *  - Layer 0: [pageBackdrop] (flat solid surface for top bar glass buttons & filter chips).
 *  - Layer 1: [contentBackdrop] recording `HorizontalPager` scrollable content ONLY (NO top bar inside).
 *  - Layer 2A (Top sibling): real 24dp Kyant progressive blur band sampling [contentBackdrop] + vertical fade.
 *  - Layer 2B (Top sibling, above blur band): crisp active tab title & glass action buttons.
 *  - Layer 2C (Bottom sibling): FloatingGlassDock sampling [contentBackdrop].
 */
@OptIn(ExperimentalFoundationApi::class)
@RootNavGraph(start = true)
@Destination
@Composable
fun MainPage(
    navigator: DestinationsNavigator,
    viewModel: MainViewModel = pageViewModel<MainUiIntent, MainViewModel>(emptyList()),
) {
    val context = LocalContext.current
    val account = LocalAccount.current
    val isLoggedIn = remember(account) { account != null }
    val messageCount by viewModel.uiState.collectPartialAsState(
        prop1 = MainUiState::messageCount,
        initial = 0,
    )
    val notificationCountFlow = LocalNotificationCountFlow.current
    LaunchedEffect(Unit) {
        notificationCountFlow.collect {
            viewModel.send(MainUiIntent.NewMessage.Receive(it))
        }
    }

    val homeViewModel = if (account != null) {
        pageViewModel<HomeUiIntent, HomeViewModel>(listOf(HomeUiIntent.Refresh))
    } else {
        pageViewModel()
    }

    val tabItems = remember(messageCount) {
        listOf(
            DockTabItem(id = "home", label = "首页", icon = MiuixIcons.All),
            DockTabItem(id = "explore", label = "动态", icon = MiuixIcons.GridView),
            DockTabItem(id = "notification", label = "消息", icon = MiuixIcons.Info, badgeCount = messageCount),
            DockTabItem(id = "user", label = "我的", icon = MiuixIcons.Contacts),
        )
    }

    val pagerState = rememberPagerState(initialPage = 0) { tabItems.size }
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    val imeVisible = WindowInsets.ime.getBottom(density) > 0
    val modalOpen = GlassHelp.current != null || GlassDialogRegistry.current != null

    val pageBackdrop = rememberLayerBackdrop()
    val contentBackdrop = rememberLayerBackdrop()
    val activePageBackdrop = if (GlassPrefs.glassEnabled) pageBackdrop else null
    val activeContentBackdrop = if (GlassPrefs.glassEnabled) contentBackdrop else null
    val topBarTotalHeight = statusBarTopInset() + 68.dp
    val surfaceColor = MiuixTheme.colorScheme.surface
    val blurTint = surfaceColor.copy(alpha = DesignTokens.TopBarBlurTintAlpha)

    ProvideNavigator(navigator = navigator) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(surfaceColor),
        ) {
            // Layer 0: pure solid page background recorded for nested glass buttons/chips
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (activePageBackdrop != null) Modifier.layerBackdrop(activePageBackdrop)
                        else Modifier,
                    )
                    .background(surfaceColor),
            )

            // Layer 1: main scrollable content recorded into contentBackdrop (NO dock / NO top bar inside!)
            CompositionLocalProvider(
                LocalPageBackdrop provides activePageBackdrop,
                LocalContentBackdrop provides activeContentBackdrop,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (activeContentBackdrop != null) Modifier.layerBackdrop(activeContentBackdrop)
                            else Modifier,
                        ),
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                        userScrollEnabled = false,
                        beyondViewportPageCount = 0,
                    ) { page ->
                        when (page) {
                            0 -> HomePage(viewModel = homeViewModel, topPadding = topBarTotalHeight)
                            1 -> ExplorePage(topPadding = topBarTotalHeight)
                            2 -> NotificationsPage(topPadding = topBarTotalHeight)
                            3 -> UserPage(topPadding = topBarTotalHeight)
                        }
                    }
                }
            }

            // Layer 2A: Sibling progressive 24dp Kyant backdrop blur band (zero nesting, zero haze!)
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(topBarTotalHeight)
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.verticalGradient(
                                0f to Color.Black,
                                0.58f to Color.Black.copy(alpha = 0.78f),
                                1f to Color.Transparent,
                            ),
                            blendMode = BlendMode.DstIn,
                        )
                    }
                    .then(
                        if (activeContentBackdrop != null) {
                            Modifier.drawBackdrop(
                                backdrop = activeContentBackdrop,
                                shape = { RectangleShape },
                                effects = { blur(DesignTokens.TopBarBlurRadius.toPx()) },
                                highlight = { null },
                                shadow = { null },
                                onDrawSurface = { drawRect(blurTint) },
                            )
                        } else {
                            Modifier.background(surfaceColor.copy(alpha = 0.94f))
                        },
                    ),
            )

            // Layer 2B: Crisp active tab header sitting ABOVE the progressive blur band
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = DesignTokens.ContentPadding, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val titleText = when (pagerState.currentPage) {
                    0 -> stringResource(id = R.string.app_name)
                    1 -> "动态"
                    2 -> "消息"
                    else -> "我的"
                }
                Text(
                    text = titleText,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = MiuixTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                )
                if (pagerState.currentPage == 0) {
                    GlassActionButton(
                        backdrop = activePageBackdrop,
                        onClick = {
                            if (isLoggedIn) TiebaUtil.startSign(context)
                            else navigator.navigate(LoginPageDestination)
                        },
                    ) {
                        Icon(
                            imageVector = ImageVector.vectorResource(id = R.drawable.ic_oksign),
                            contentDescription = stringResource(id = R.string.title_oksign),
                            tint = MiuixTheme.colorScheme.onSurface,
                            modifier = Modifier.size(DesignTokens.TopBarIconSize),
                        )
                    }
                    Spacer(Modifier.width(DesignTokens.ActionButtonGap))
                    GlassActionButton(
                        backdrop = activePageBackdrop,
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
            }

            // Layer 2C: Floating liquid glass dock OR standard Miuix NavigationBar
            val showBottomBar = !imeVisible && !modalOpen
            if (GlassPrefs.floatingDockEnabled) {
                AnimatedVisibility(
                    visible = showBottomBar,
                    enter = if (GlassDegrade.reduceMotion) fadeIn() else fadeIn() + slideInVertically { it / 2 },
                    exit = if (GlassDegrade.reduceMotion) fadeOut() else fadeOut() + slideOutVertically { it / 2 },
                    modifier = Modifier.align(Alignment.BottomCenter),
                ) {
                    FloatingGlassDock(
                        backdrop = activeContentBackdrop,
                        items = tabItems,
                        selectedIndex = pagerState.currentPage,
                        onSelect = { index ->
                            coroutineScope.launch {
                                pagerState.scrollToPage(index)
                            }
                            if (index == 2) viewModel.send(MainUiIntent.NewMessage.Clear)
                        },
                        onReselect = { index ->
                            coroutineScope.emitGlobalEvent(GlobalEvent.Refresh(key = tabItems[index].id))
                        },
                    )
                }
            } else if (!imeVisible) {
                Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                    NavigationBar(mode = NavigationBarDisplayMode.IconAndText) {
                        tabItems.forEachIndexed { index, item ->
                            NavigationBarItem(
                                selected = pagerState.currentPage == index,
                                onClick = {
                                    if (pagerState.currentPage == index) {
                                        coroutineScope.emitGlobalEvent(GlobalEvent.Refresh(key = item.id))
                                    } else {
                                        coroutineScope.launch { pagerState.scrollToPage(index) }
                                    }
                                    if (index == 2) viewModel.send(MainUiIntent.NewMessage.Clear)
                                },
                                icon = item.icon,
                                label = item.label,
                            )
                        }
                    }
                }
            }
        }
    }

    BackHandler(enabled = pagerState.currentPage != 0) {
        coroutineScope.launch { pagerState.scrollToPage(0) }
    }
}
