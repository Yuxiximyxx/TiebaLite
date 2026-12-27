package com.huanchengfly.tieba.post.ui.page.settings

import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme

import androidx.compose.runtime.CompositionLocalProvider

import androidx.compose.material.LocalContentColor

import androidx.compose.foundation.layout.width

import androidx.compose.foundation.layout.Spacer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.BuildConfig
import com.huanchengfly.tieba.post.ui.miuix.DesignTokens
import com.huanchengfly.tieba.post.ui.miuix.GlassBackdropHost
import com.huanchengfly.tieba.post.ui.miuix.GlassPrefs
import com.huanchengfly.tieba.post.ui.miuix.HelpRow
import com.huanchengfly.tieba.post.ui.miuix.HelpSwitchRow
import com.huanchengfly.tieba.post.ui.miuix.MiuixGroupCard
import com.huanchengfly.tieba.post.ui.miuix.SectionTitle
import com.huanchengfly.tieba.post.ui.miuix.SubpageScaffold
import com.huanchengfly.tieba.post.ui.miuix.isDarkSurface
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.AboutPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.AccountManagePageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.BlockSettingsPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.CustomSettingsPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.HabitSettingsPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.LoginPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.MoreSettingsPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.OKSignSettingsPageDestination
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 设置页 (§2.8 & §4.1):
 * Group order:
 *  1. 界面 (玻璃质感开关 — real effect, solid fallback when off)
 *  2. 底栏 (悬浮底栏开关 — real effect, standard Miuix NavigationBar when off)
 *  3. 账号与屏蔽 (账号管理 / 屏蔽设置)
 *  4. 浏览与签到 (自定义设置 / 阅读习惯 / 一键签到 / 更多设置)
 *  5. 关于 (single navigation row at end)
 * Theme / color / language / app icon settings are removed (follow system, default MIUIX blue).
 */
@Destination
@Composable
fun SettingsPage(
    navigator: DestinationsNavigator,
) {
    val context = LocalContext.current
    val account = LocalAccount.current
    val pageBackdrop = rememberLayerBackdrop()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    ProvideNavigator(navigator = navigator) {
        GlassBackdropHost(
            backdrop = pageBackdrop,
            background = MiuixTheme.colorScheme.surface,
        ) {
            SubpageScaffold(
                title = "设置",
                onBack = { navigator.navigateUp() },
            ) { topPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(top = topPadding, bottom = navBottom + DesignTokens.NoDockBottomPadding)
                        .padding(horizontal = DesignTokens.ContentPadding),
                    verticalArrangement = Arrangement.spacedBy(DesignTokens.CardGap),
                ) {
                    // ── 界面组 ──────────────────────────────────────────────────
                    Column {
                        SectionTitle(
                            text = "界面",
                            insideMargin = PaddingValues(top = 4.dp, bottom = DesignTokens.GroupTitleBottomPadding),
                        )
                        MiuixGroupCard {
                            HelpSwitchRow(
                                title = "玻璃质感",
                                summary = if (GlassPrefs.glassEnabled) "开启" else "实色降级",
                                help = "开启时悬浮控件与弹窗采用 Kyant 液态玻璃真采样；关闭后统一回退为高对比实色表面。省电模式与减弱动态会自动降级。",
                                checked = GlassPrefs.glassEnabled,
                                onCheckedChange = { GlassPrefs.setGlassEnabled(context, it) },
                            )
                        }
                    }

                    // ── 底栏组 ──────────────────────────────────────────────────
                    Column {
                        SectionTitle(
                            text = "底栏",
                            insideMargin = PaddingValues(top = 4.dp, bottom = DesignTokens.GroupTitleBottomPadding),
                        )
                        MiuixGroupCard {
                            HelpSwitchRow(
                                title = "悬浮底栏",
                                summary = if (GlassPrefs.floatingDockEnabled) "悬浮液态玻璃" else "标准通栏",
                                help = "开启时主导航显示居中悬浮液态玻璃底栏与深色调药丸；关闭时切换为标准 MIUIX 通栏底栏。",
                                checked = GlassPrefs.floatingDockEnabled,
                                onCheckedChange = { GlassPrefs.setFloatingDockEnabled(context, it) },
                            )
                        }
                    }

                    // ── 账号与屏蔽组 ────────────────────────────────────────────
                    Column {
                        SectionTitle(
                            text = "账号与屏蔽",
                            insideMargin = PaddingValues(top = 4.dp, bottom = DesignTokens.GroupTitleBottomPadding),
                        )
                        MiuixGroupCard {
                            HelpRow(
                                title = "账号管理",
                                summary = account?.let { it.nameShow ?: it.name } ?: "未登录",
                                onClick = {
                                    if (account != null) navigator.navigate(AccountManagePageDestination)
                                    else navigator.navigate(LoginPageDestination)
                                },
                                endContent = { Chevron() },
                            )
                            SettingsDivider()
                            HelpRow(
                                title = "屏蔽设置",
                                summary = "关键词、用户与黑名单",
                                onClick = { navigator.navigate(BlockSettingsPageDestination) },
                                endContent = { Chevron() },
                            )
                        }
                    }

                    // ── 浏览与签到组 ────────────────────────────────────────────
                    Column {
                        SectionTitle(
                            text = "浏览与签到",
                            insideMargin = PaddingValues(top = 4.dp, bottom = DesignTokens.GroupTitleBottomPadding),
                        )
                        MiuixGroupCard {
                            HelpRow(
                                title = "自定义设置",
                                summary = "列表与显示偏好",
                                onClick = { navigator.navigate(CustomSettingsPageDestination) },
                                endContent = { Chevron() },
                            )
                            SettingsDivider()
                            HelpRow(
                                title = "阅读习惯",
                                summary = "排序、看图与发帖习惯",
                                onClick = { navigator.navigate(HabitSettingsPageDestination) },
                                endContent = { Chevron() },
                            )
                            SettingsDivider()
                            HelpRow(
                                title = "一键签到",
                                summary = "自动签到与定时任务",
                                onClick = { navigator.navigate(OKSignSettingsPageDestination) },
                                endContent = { Chevron() },
                            )
                            SettingsDivider()
                            HelpRow(
                                title = "更多设置",
                                summary = "缓存与其它选项",
                                onClick = { navigator.navigate(MoreSettingsPageDestination) },
                                endContent = { Chevron() },
                            )
                        }
                    }

                    // ── 关于组（收尾，仅一行导航） ──────────────────────────────
                    Column {
                        SectionTitle(
                            text = "关于",
                            insideMargin = PaddingValues(top = 4.dp, bottom = DesignTokens.GroupTitleBottomPadding),
                        )
                        MiuixGroupCard {
                            HelpRow(
                                title = "关于",
                                summary = "版本 ${BuildConfig.VERSION_NAME} · TiebaLite 定制版",
                                onClick = { navigator.navigate(AboutPageDestination) },
                                endContent = { Chevron() },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Chevron() {
    Text(
        text = "›",
        fontSize = 18.sp,
        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
    )
}

@Composable
private fun SettingsDivider() {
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

/** 设置子页共用行首图标（原 SettingsPage 定义，MIUIX 重写时误删，恢复）。 */
@Composable
internal fun LeadingIcon(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalContentColor provides ExtendedTheme.colors.primary) {
        content()
        Spacer(modifier = Modifier.width(56.dp))
    }
}
