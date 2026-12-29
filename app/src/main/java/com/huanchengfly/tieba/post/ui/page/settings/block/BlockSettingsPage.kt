package com.huanchengfly.tieba.post.ui.page.settings.block

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.miuix.SubpageScaffold
import com.huanchengfly.tieba.post.ui.page.destinations.BlockListPageDestination
import com.huanchengfly.tieba.post.ui.page.settings.DataStoreSwitchRow
import com.huanchengfly.tieba.post.ui.page.settings.SettingsDivider
import com.huanchengfly.tieba.post.ui.page.settings.SettingsGroup
import com.huanchengfly.tieba.post.ui.page.settings.SettingsNavRow
import com.huanchengfly.tieba.post.ui.page.settings.SettingsScrollColumn
import com.huanchengfly.tieba.post.ui.page.settings.rememberPreferencesState
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator

@Destination
@Composable
fun BlockSettingsPage(
    navigator: DestinationsNavigator,
) {
    val prefs = rememberPreferencesState()

    SubpageScaffold(
        title = stringResource(id = R.string.title_block_settings),
        onBack = { navigator.navigateUp() },
    ) { topPadding ->
        SettingsScrollColumn(topPadding = topPadding) {
            // ── 屏蔽名单 ────────────────────────────────────────────────────────
            SettingsGroup(title = "屏蔽名单") {
                SettingsNavRow(
                    title = stringResource(id = R.string.title_block_list),
                    onClick = { navigator.navigate(BlockListPageDestination) },
                )
            }

            // ── 内容过滤 ────────────────────────────────────────────────────────
            SettingsGroup(title = "内容过滤") {
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "hideBlockedContent",
                    title = stringResource(id = R.string.settings_hide_blocked_content),
                    defaultChecked = false,
                )
                SettingsDivider()
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "blockVideo",
                    title = stringResource(id = R.string.settings_block_video),
                    summary = stringResource(id = R.string.settings_block_video_summary),
                    defaultChecked = false,
                )
                SettingsDivider()
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "showFollowedOnly",
                    title = stringResource(id = R.string.settings_show_followed_only),
                    summary = stringResource(id = R.string.settings_show_followed_only_summary),
                    defaultChecked = false,
                )
            }
        }
    }
}
