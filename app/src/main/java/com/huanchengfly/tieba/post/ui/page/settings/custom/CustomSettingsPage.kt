package com.huanchengfly.tieba.post.ui.page.settings.custom

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.activities.AppFontSizeActivity
import com.huanchengfly.tieba.post.goToActivity
import com.huanchengfly.tieba.post.ui.miuix.SubpageScaffold
import com.huanchengfly.tieba.post.ui.page.settings.DataStoreStringChoiceRow
import com.huanchengfly.tieba.post.ui.page.settings.DataStoreSwitchRow
import com.huanchengfly.tieba.post.ui.page.settings.SettingsDivider
import com.huanchengfly.tieba.post.ui.page.settings.SettingsGroup
import com.huanchengfly.tieba.post.ui.page.settings.SettingsNavRow
import com.huanchengfly.tieba.post.ui.page.settings.SettingsScrollColumn
import com.huanchengfly.tieba.post.ui.page.settings.rememberPreferencesState
import com.huanchengfly.tieba.post.utils.ThemeUtil
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator

@Destination
@Composable
fun CustomSettingsPage(
    navigator: DestinationsNavigator,
) {
    val context = LocalContext.current
    val prefs = rememberPreferencesState()
    val darkThemeValues = stringArrayResource(id = R.array.dark_theme_values)
    val darkThemeNames = stringArrayResource(id = R.array.dark_theme_names)
    val darkThemeEntries = darkThemeValues.indices.map { index ->
        darkThemeValues[index] to darkThemeNames[index]
    }

    SubpageScaffold(
        title = stringResource(id = R.string.title_settings_custom),
        onBack = { navigator.navigateUp() },
    ) { topPadding ->
        SettingsScrollColumn(topPadding = topPadding) {
            // ── 显示与布局 ──────────────────────────────────────────────────────
            SettingsGroup(title = "显示与布局") {
                SettingsNavRow(
                    title = stringResource(id = R.string.title_custom_font_size),
                    onClick = { context.goToActivity<AppFontSizeActivity>() },
                )
                SettingsDivider()
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "listSingle",
                    title = stringResource(id = R.string.settings_forum_single),
                    defaultChecked = false,
                )
                SettingsDivider()
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "hideExplore",
                    title = stringResource(id = R.string.title_hide_explore),
                    defaultChecked = false,
                )
                SettingsDivider()
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "liftUpBottomBar",
                    title = stringResource(id = R.string.title_lift_up_bottom_bar),
                    summary = stringResource(id = R.string.summary_lift_up_bottom_bar),
                    defaultChecked = true,
                )
            }

            // ── 夜间与顶栏（按批次 C 红线保留既有偏好项与键语义，仅换 MIUIX 样式） ──
            SettingsGroup(title = "夜间与顶栏") {
                DataStoreStringChoiceRow(
                    prefs = prefs,
                    key = "dark_theme",
                    title = stringResource(id = R.string.settings_night_mode),
                    defaultValue = ThemeUtil.THEME_AMOLED_DARK,
                    entries = darkThemeEntries,
                )
                SettingsDivider()
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "follow_system_night",
                    title = stringResource(id = R.string.title_settings_follow_system_night),
                    defaultChecked = true,
                )
                SettingsDivider()
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "status_bar_darker",
                    title = stringResource(id = R.string.title_settings_status_bar_darker),
                    summary = stringResource(id = R.string.summary_settings_status_bar_darker),
                    defaultChecked = true,
                )
                SettingsDivider()
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "custom_toolbar_primary_color",
                    title = stringResource(id = R.string.tip_toolbar_primary_color),
                    summary = stringResource(id = R.string.tip_toolbar_primary_color_summary),
                    defaultChecked = false,
                )
            }
        }
    }
}
