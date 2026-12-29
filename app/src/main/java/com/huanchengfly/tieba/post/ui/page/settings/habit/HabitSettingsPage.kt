package com.huanchengfly.tieba.post.ui.page.settings.habit

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.miuix.SubpageScaffold
import com.huanchengfly.tieba.post.ui.page.settings.DataStoreIntChoiceRow
import com.huanchengfly.tieba.post.ui.page.settings.DataStoreStringChoiceRow
import com.huanchengfly.tieba.post.ui.page.settings.DataStoreSwitchRow
import com.huanchengfly.tieba.post.ui.page.settings.SettingsDivider
import com.huanchengfly.tieba.post.ui.page.settings.SettingsGroup
import com.huanchengfly.tieba.post.ui.page.settings.SettingsScrollColumn
import com.huanchengfly.tieba.post.ui.page.settings.rememberPreferencesState
import com.huanchengfly.tieba.post.utils.isPhotoPickerAvailable
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator

@Destination
@Composable
fun HabitSettingsPage(
    navigator: DestinationsNavigator,
) {
    val context = LocalContext.current
    val prefs = rememberPreferencesState()
    val photoPickerAvailable = isPhotoPickerAvailable()

    val imageLoadEntries = listOf(
        "0" to stringResource(id = R.string.title_image_load_type_smart_origin),
        "1" to stringResource(id = R.string.title_image_load_type_smart_load),
        "2" to stringResource(id = R.string.title_image_load_type_all_origin),
        "3" to stringResource(id = R.string.title_image_load_type_all_no),
    )
    val watermarkEntries = listOf(
        "0" to stringResource(id = R.string.title_image_watermark_none),
        "1" to stringResource(id = R.string.title_image_watermark_user_name),
        "2" to stringResource(id = R.string.title_image_watermark_forum_name),
    )
    val defaultSortEntries = listOf(
        "0" to stringResource(id = R.string.title_sort_by_reply),
        "1" to stringResource(id = R.string.title_sort_by_send),
    )
    val forumFabEntries = listOf(
        "post" to stringResource(id = R.string.btn_post),
        "refresh" to stringResource(id = R.string.btn_refresh),
        "back_to_top" to stringResource(id = R.string.btn_back_to_top),
        "hide" to stringResource(id = R.string.btn_hide),
    )
    val defaultStartEntries = listOf(
        0 to stringResource(id = R.string.title_main),
        1 to stringResource(id = R.string.title_explore),
        2 to stringResource(id = R.string.title_notifications),
    )

    SubpageScaffold(
        title = stringResource(id = R.string.title_settings_read_habit),
        onBack = { navigator.navigateUp() },
    ) { topPadding ->
        SettingsScrollColumn(topPadding = topPadding) {
            // ── 图片与媒体 ──────────────────────────────────────────────────────
            SettingsGroup(title = "图片与媒体") {
                DataStoreStringChoiceRow(
                    prefs = prefs,
                    key = "image_load_type",
                    title = stringResource(id = R.string.title_settings_image_load_type),
                    defaultValue = "0",
                    entries = imageLoadEntries,
                )
                SettingsDivider()
                DataStoreStringChoiceRow(
                    prefs = prefs,
                    key = "pic_watermark_type",
                    title = stringResource(id = R.string.title_settings_image_watermark),
                    defaultValue = "2",
                    entries = watermarkEntries,
                )
                SettingsDivider()
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "imageDarkenWhenNightMode",
                    title = stringResource(id = R.string.settings_image_darken_when_night_mode),
                    defaultChecked = true,
                )
                SettingsDivider()
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "hideMedia",
                    title = stringResource(id = R.string.title_hide_media),
                    defaultChecked = false,
                )
            }

            // ── 浏览与排序 ──────────────────────────────────────────────────────
            SettingsGroup(title = "浏览与排序") {
                DataStoreIntChoiceRow(
                    prefs = prefs,
                    key = "defaultStart",
                    title = stringResource(id = R.string.settings_default_start),
                    defaultValue = 0,
                    entries = defaultStartEntries,
                )
                SettingsDivider()
                DataStoreStringChoiceRow(
                    prefs = prefs,
                    key = "default_sort_type",
                    title = stringResource(id = R.string.title_settings_default_sort_type),
                    defaultValue = "0",
                    entries = defaultSortEntries,
                )
                SettingsDivider()
                DataStoreStringChoiceRow(
                    prefs = prefs,
                    key = "forumFabFunction",
                    title = stringResource(id = R.string.settings_forum_fab_function),
                    defaultValue = "post",
                    entries = forumFabEntries,
                )
                SettingsDivider()
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "homePageShowHistoryForum",
                    title = stringResource(id = R.string.settings_home_page_show_history_forum),
                    defaultChecked = true,
                )
                SettingsDivider()
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "show_both_username_and_nickname",
                    title = stringResource(id = R.string.title_show_both_username_and_nickname),
                    defaultChecked = false,
                )
            }

            // ── 收藏与隐私 ──────────────────────────────────────────────────────
            SettingsGroup(title = "收藏与隐私") {
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "collect_thread_see_lz",
                    title = stringResource(id = R.string.settings_collect_thread_see_lz),
                    defaultChecked = true,
                    summaryOn = stringResource(id = R.string.tip_collect_thread_see_lz_on),
                    summaryOff = stringResource(id = R.string.tip_collect_thread_see_lz),
                )
                SettingsDivider()
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "collect_thread_desc_sort",
                    title = stringResource(id = R.string.settings_collect_thread_desc_sort),
                    defaultChecked = false,
                    summaryOn = stringResource(id = R.string.tip_collect_thread_desc_sort_on),
                    summaryOff = stringResource(id = R.string.tip_collect_thread_desc_sort),
                )
                SettingsDivider()
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "incognitoMode",
                    title = stringResource(id = R.string.settings_incognito_mode),
                    defaultChecked = false,
                )
            }

            // ── 发帖与选图 ──────────────────────────────────────────────────────
            SettingsGroup(title = "发帖与选图") {
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "postOrReplyWarning",
                    title = stringResource(id = R.string.title_post_or_reply_warning),
                    defaultChecked = true,
                )
                SettingsDivider()
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "hideReply",
                    title = stringResource(id = R.string.title_hide_reply),
                    defaultChecked = false,
                )
                SettingsDivider()
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "doNotUsePhotoPicker",
                    title = stringResource(id = R.string.title_do_not_use_photo_picker),
                    defaultChecked = false,
                    enabled = photoPickerAvailable,
                    summaryProvider = { checked ->
                        if (!photoPickerAvailable) {
                            context.getString(R.string.summary_photo_picker_not_supported)
                        } else if (checked) {
                            context.getString(R.string.summary_do_not_use_photo_picker)
                        } else {
                            context.getString(R.string.summary_use_photo_picker)
                        }
                    },
                )
            }
        }
    }
}
