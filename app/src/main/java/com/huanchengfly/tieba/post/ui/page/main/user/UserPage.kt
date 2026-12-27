package com.huanchengfly.tieba.post.ui.page.main.user

import androidx.compose.material.ExperimentalMaterialApi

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.api.ClientVersion
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.ui.miuix.DesignTokens
import com.huanchengfly.tieba.post.ui.miuix.GlassConfirmDialog
import com.huanchengfly.tieba.post.ui.miuix.GlassPrefs
import com.huanchengfly.tieba.post.ui.miuix.LocalContentBackdrop
import com.huanchengfly.tieba.post.ui.miuix.MiuixGroupCard
import com.huanchengfly.tieba.post.ui.miuix.SectionTitle
import com.huanchengfly.tieba.post.ui.miuix.TopBarBlurHost
import com.huanchengfly.tieba.post.ui.miuix.isDarkSurface
import com.huanchengfly.tieba.post.ui.miuix.statusBarTopInset
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.AboutPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.FollowListPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.HistoryPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.LoginPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.SettingsPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.ThreadStorePageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.UserProfilePageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.WebViewPageDestination
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.utils.CuidUtils
import com.huanchengfly.tieba.post.utils.StringUtil
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 我的页 (§2.7 & §4.2):
 * - Large title "我的" on page surface.
 * - Top account card (solid Miuix card, 64dp circular avatar, Bold nickname + subtitle + arrow).
 *   Logged-out state: gray circle + "未登录" + "点按登录" -> LoginPageDestination.
 * - Grouped quick actions card (收藏 / 历史 / 关注 / 服务中心).
 * - Grouped "设置" & "关于" navigation rows (no settings scattered here).
 * - Danger action "退出登录" at bottom (solid card, red text, opens GlassConfirmDialog).
 */
@OptIn(ExperimentalMaterialApi::class)
@Composable
fun UserPage(
    viewModel: UserViewModel = pageViewModel<UserUiIntent, UserViewModel>(
        listOf(UserUiIntent.Refresh),
    ),
) {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val account by viewModel.uiState.collectPartialAsState(
        prop1 = UserUiState::account,
        initial = null,
    )
    var showLogoutDialog by remember { mutableStateOf(false) }

    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomPadding = navBottom + if (GlassPrefs.floatingDockEnabled) {
        DesignTokens.FloatingDockBottomPadding
    } else {
        DesignTokens.StandardNavBarBottomPadding
    }

    Box(modifier = Modifier.fillMaxSize()) {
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
                        text = "我的",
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
                    .verticalScroll(rememberScrollState())
                    .padding(top = topPadding, bottom = bottomPadding)
                    .padding(horizontal = DesignTokens.ContentPadding),
                verticalArrangement = Arrangement.spacedBy(DesignTokens.CardGap),
            ) {
                // ── Account Card ────────────────────────────────────────────────
                MiuixGroupCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (account != null) {
                                    navigator.navigate(UserProfilePageDestination(account!!.uid.toLong()))
                                } else {
                                    navigator.navigate(LoginPageDestination)
                                }
                            }
                            .padding(DesignTokens.CardInnerPadding),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (account != null) {
                            Avatar(
                                data = StringUtil.getAvatarUrl(account!!.portrait),
                                size = 64.dp,
                                contentDescription = account!!.nameShow ?: account!!.name,
                            )
                            Spacer(Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = account!!.nameShow ?: account!!.name,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MiuixTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = account!!.intro?.takeIf { it.isNotBlank() }
                                        ?: "关注 ${account!!.concernNum ?: "0"} · 粉丝 ${account!!.fansNum ?: "0"} · 帖子 ${account!!.postNum ?: "0"}",
                                    fontSize = 13.sp,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isDarkSurface()) Color(0xFF3A3A3C) else Color(0xFFE5E5EA),
                                    ),
                            )
                            Spacer(Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "未登录",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MiuixTheme.colorScheme.onSurface,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "点按登录",
                                    fontSize = 13.sp,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                )
                            }
                        }
                        Text(
                            text = "›",
                            fontSize = 20.sp,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                    }
                }

                // ── Quick Actions Card ──────────────────────────────────────────
                Column {
                    SectionTitle(
                        text = "快捷功能",
                        insideMargin = PaddingValues(top = 8.dp, bottom = DesignTokens.GroupTitleBottomPadding),
                    )
                    MiuixGroupCard {
                        if (account != null) {
                            UserNavRow(
                                title = "我的收藏",
                                onClick = { navigator.navigate(ThreadStorePageDestination) },
                            )
                            RowDivider()
                            UserNavRow(
                                title = "我的关注",
                                onClick = { navigator.navigate(FollowListPageDestination()) },
                            )
                            RowDivider()
                        }
                        UserNavRow(
                            title = "浏览历史",
                            onClick = { navigator.navigate(HistoryPageDestination) },
                        )
                        if (account != null) {
                            RowDivider()
                            UserNavRow(
                                title = "服务中心",
                                onClick = {
                                    navigator.navigate(
                                        WebViewPageDestination(
                                            initialUrl = "https://tieba.baidu.com/mo/q/hybrid-main-service/uegServiceCenter?cuid=${CuidUtils.getNewCuid()}&cuid_galaxy2=${CuidUtils.getNewCuid()}&cuid_gid=&timestamp=${System.currentTimeMillis()}&_client_version=${ClientVersion.TIEBA_V12.version}&nohead=1",
                                        ),
                                    )
                                },
                            )
                        }
                    }
                }

                // ── Settings & About Card ───────────────────────────────────────
                Column {
                    SectionTitle(
                        text = "应用",
                        insideMargin = PaddingValues(top = 8.dp, bottom = DesignTokens.GroupTitleBottomPadding),
                    )
                    MiuixGroupCard {
                        UserNavRow(
                            title = "设置",
                            onClick = { navigator.navigate(SettingsPageDestination) },
                        )
                        RowDivider()
                        UserNavRow(
                            title = "关于",
                            onClick = { navigator.navigate(AboutPageDestination) },
                        )
                    }
                }

                // ── Danger Action: 退出登录 (§2.7 aligned decision) ──────────────
                if (account != null) {
                    Spacer(Modifier.height(4.dp))
                    MiuixGroupCard {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(DesignTokens.PrimaryButtonHeight)
                                .clickable { showLogoutDialog = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "退出登录",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFFFF3B30),
                            )
                        }
                    }
                }
            }
        }

        GlassConfirmDialog(
            show = showLogoutDialog,
            backdrop = LocalContentBackdrop.current,
            title = "退出登录",
            summary = "确定退出当前账号吗？",
            cancelText = "取消",
            confirmText = "退出",
            onDismiss = { showLogoutDialog = false },
            onConfirm = {
                showLogoutDialog = false
                AccountUtil.exit(context)
            },
        )
    }
}

@Composable
private fun UserNavRow(
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(DesignTokens.SettingsRowMinHeight)
            .clickable(onClick = onClick)
            .padding(horizontal = DesignTokens.CardInnerPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                color = MiuixTheme.colorScheme.onSurface,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }
        Text(
            text = "›",
            fontSize = 18.sp,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        )
    }
}

@Composable
private fun RowDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DesignTokens.CardInnerPadding)
            .height(0.5.dp)
            .background(
                if (isDarkSurface()) Color.White.copy(alpha = 0.08f)
                else Color.Black.copy(alpha = 0.06f),
            ),
    )
}
