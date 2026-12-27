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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.LocalNotificationCountFlow
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.emitGlobalEvent
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.ui.miuix.DesignTokens
import com.huanchengfly.tieba.post.ui.miuix.DockTabItem
import com.huanchengfly.tieba.post.ui.miuix.FloatingGlassDock
import com.huanchengfly.tieba.post.ui.miuix.GlassDegrade
import com.huanchengfly.tieba.post.ui.miuix.GlassDialogHost
import com.huanchengfly.tieba.post.ui.miuix.GlassDialogRegistry
import com.huanchengfly.tieba.post.ui.miuix.GlassHelp
import com.huanchengfly.tieba.post.ui.miuix.GlassHelpHost
import com.huanchengfly.tieba.post.ui.miuix.GlassPrefs
import com.huanchengfly.tieba.post.ui.miuix.GlassToastHost
import com.huanchengfly.tieba.post.ui.miuix.LocalContentBackdrop
import com.huanchengfly.tieba.post.ui.miuix.LocalPageBackdrop
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.main.explore.ExplorePage
import com.huanchengfly.tieba.post.ui.page.main.home.HomePage
import com.huanchengfly.tieba.post.ui.page.main.home.HomeUiIntent
import com.huanchengfly.tieba.post.ui.page.main.home.HomeViewModel
import com.huanchengfly.tieba.post.ui.page.main.notifications.NotificationsPage
import com.huanchengfly.tieba.post.ui.page.main.user.UserPage
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootNavGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarDisplayMode
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.All
import top.yukonga.miuix.kmp.icon.extended.Contacts
import top.yukonga.miuix.kmp.icon.extended.GridView
import top.yukonga.miuix.kmp.icon.extended.Info
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Main 4-tab container (§2.1 & §4.3):
 * Fixed tabs: 首页 / 动态 / 消息 / 我的 (no add/remove/reorder).
 * Sampling tree:
 *  - [pageBackdrop] records only solid page background (for nested glass buttons/chips).
 *  - [contentBackdrop] records page content (for sibling overlays: dock, toast, help, dialogs).
 *  - ZERO glass overlay lives inside its own sampling source (sampling red line §4.5).
 */
@OptIn(ExperimentalFoundationApi::class)
@RootNavGraph(start = true)
@Destination
@Composable
fun MainPage(
    navigator: DestinationsNavigator,
    viewModel: MainViewModel = pageViewModel<MainUiIntent, MainViewModel>(emptyList()),
) {
    val account = LocalAccount.current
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

    // Frozen 4 tabs (§2.1): 首页 / 动态 / 消息 / 我的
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

    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val toastBottom = navBottom + if (GlassPrefs.floatingDockEnabled) {
        DesignTokens.FloatingDockBottomPadding
    } else {
        DesignTokens.StandardNavBarBottomPadding
    }

    ProvideNavigator(navigator = navigator) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MiuixTheme.colorScheme.surface),
        ) {
            // Layer 0: pure solid page background recorded for nested glass items
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (activePageBackdrop != null) Modifier.layerBackdrop(activePageBackdrop)
                        else Modifier,
                    )
                    .background(MiuixTheme.colorScheme.surface),
            )

            // Layer 1: main page content recorded into contentBackdrop (NO dock/dialogs inside)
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
                            0 -> HomePage(viewModel = homeViewModel)
                            1 -> ExplorePage()
                            2 -> NotificationsPage()
                            3 -> UserPage()
                        }
                    }
                }
            }

            // Layer 2: Floating liquid glass dock OR standard Miuix NavigationBar (§4.3 dual-mode)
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

            // Layer 3: Sibling overlays (sample contentBackdrop, never dock)
            GlassToastHost(
                backdrop = activeContentBackdrop,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = toastBottom),
            )
            GlassHelpHost(backdrop = activeContentBackdrop)
            GlassDialogHost(backdrop = activeContentBackdrop)
        }
    }

    BackHandler(enabled = pagerState.currentPage != 0) {
        coroutineScope.launch { pagerState.scrollToPage(0) }
    }
}
