package com.huanchengfly.tieba.post.ui.page.settings

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.BuildConfig
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.miuix.GlassPrefs
import com.huanchengfly.tieba.post.ui.miuix.HelpSwitchRow
import com.huanchengfly.tieba.post.ui.miuix.SubpageScaffold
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
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator

/**
 * 设置页 (§2 / §4.1 / §6.6):
 * Group order:
 *  1. 界面 (玻璃质感开关 — real effect, solid fallback when off)
 *  2. 底栏 (悬浮底栏开关 — real effect, standard Miuix NavigationBar when off)
 *  3. 账号与屏蔽 (账号管理 / 屏蔽设置)
 *  4. 浏览与签到 (自定义设置 / 阅读习惯 / 一键签到 / 更多设置)
 *  5. 关于 (single navigation row at end)
 */
@Destination
@Composable
fun SettingsPage(
    navigator: DestinationsNavigator,
) {
    val context = LocalContext.current
    val account = LocalAccount.current

    ProvideNavigator(navigator = navigator) {
        SubpageScaffold(
            title = "设置",
            onBack = { navigator.navigateUp() },
        ) { topPadding ->
            SettingsScrollColumn(topPadding = topPadding) {
                // ── 界面组 ──────────────────────────────────────────────────
                SettingsGroup(title = "界面") {
                    HelpSwitchRow(
                        title = "玻璃质感",
                        summary = if (GlassPrefs.glassEnabled) "开启" else "实色降级",
                        help = "开启时悬浮控件与弹窗采用 Kyant 液态玻璃真采样；关闭后统一回退为高对比实色表面。省电模式与减弱动态会自动降级。",
                        checked = GlassPrefs.glassEnabled,
                        onCheckedChange = { GlassPrefs.setGlassEnabled(context, it) },
                    )
                }

                // ── 底栏组 ──────────────────────────────────────────────────
                SettingsGroup(title = "底栏") {
                    HelpSwitchRow(
                        title = "悬浮底栏",
                        summary = if (GlassPrefs.floatingDockEnabled) "悬浮液态玻璃" else "标准通栏",
                        help = "开启时主导航显示居中悬浮液态玻璃底栏与深色调药丸；关闭时切换为标准 MIUIX 通栏底栏。",
                        checked = GlassPrefs.floatingDockEnabled,
                        onCheckedChange = { GlassPrefs.setFloatingDockEnabled(context, it) },
                    )
                }

                // ── 账号与屏蔽组 ────────────────────────────────────────────
                SettingsGroup(title = "账号与屏蔽") {
                    SettingsNavRow(
                        title = "账号管理",
                        summary = account?.let { it.nameShow ?: it.name } ?: "未登录",
                        onClick = {
                            if (account != null) navigator.navigate(AccountManagePageDestination)
                            else navigator.navigate(LoginPageDestination)
                        },
                    )
                    SettingsDivider()
                    SettingsNavRow(
                        title = "屏蔽设置",
                        summary = "关键词、用户与黑名单",
                        onClick = { navigator.navigate(BlockSettingsPageDestination) },
                    )
                }

                // ── 浏览与签到组 ────────────────────────────────────────────
                SettingsGroup(title = "浏览与签到") {
                    SettingsNavRow(
                        title = "自定义设置",
                        summary = "列表与显示偏好",
                        onClick = { navigator.navigate(CustomSettingsPageDestination) },
                    )
                    SettingsDivider()
                    SettingsNavRow(
                        title = "阅读习惯",
                        summary = "排序、看图与发帖习惯",
                        onClick = { navigator.navigate(HabitSettingsPageDestination) },
                    )
                    SettingsDivider()
                    SettingsNavRow(
                        title = "一键签到",
                        summary = "自动签到与定时任务",
                        onClick = { navigator.navigate(OKSignSettingsPageDestination) },
                    )
                    SettingsDivider()
                    SettingsNavRow(
                        title = "更多设置",
                        summary = "缓存与其它选项",
                        onClick = { navigator.navigate(MoreSettingsPageDestination) },
                    )
                }

                // ── 关于组（收尾，仅一行导航） ──────────────────────────────
                SettingsGroup(title = "关于") {
                    SettingsNavRow(
                        title = "关于",
                        summary = "版本 ${BuildConfig.VERSION_NAME} · TiebaLite 定制版",
                        onClick = { navigator.navigate(AboutPageDestination) },
                    )
                }
            }
        }
    }
}

/** 保留供 UserProfilePage 等既有调用方复用。 */
@Composable
internal fun LeadingIcon(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides ExtendedTheme.colors.primary) {
        content()
        Spacer(modifier = Modifier.width(56.dp))
    }
}
