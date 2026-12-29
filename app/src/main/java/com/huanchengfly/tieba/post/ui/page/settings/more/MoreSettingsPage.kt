package com.huanchengfly.tieba.post.ui.page.settings.more

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.huanchengfly.tieba.post.BuildConfig
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.miuix.GlassToast
import com.huanchengfly.tieba.post.ui.miuix.SubpageScaffold
import com.huanchengfly.tieba.post.ui.page.destinations.AboutPageDestination
import com.huanchengfly.tieba.post.ui.page.settings.DataStoreSwitchRow
import com.huanchengfly.tieba.post.ui.page.settings.SettingsDivider
import com.huanchengfly.tieba.post.ui.page.settings.SettingsGroup
import com.huanchengfly.tieba.post.ui.page.settings.SettingsNavRow
import com.huanchengfly.tieba.post.ui.page.settings.SettingsScrollColumn
import com.huanchengfly.tieba.post.ui.page.settings.rememberPreferencesState
import com.huanchengfly.tieba.post.utils.ImageCacheUtil
import com.huanchengfly.tieba.post.utils.appPreferences
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Destination
@Composable
fun MoreSettingsPage(
    navigator: DestinationsNavigator,
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val prefs = rememberPreferencesState()
    val useWebViewKey = remember { booleanPreferencesKey("use_webview") }
    val useWebView = prefs?.get(useWebViewKey) ?: true
    var cacheSize by remember { mutableStateOf("0.0B") }

    LaunchedEffect(Unit) {
        cacheSize = withContext(Dispatchers.IO) {
            ImageCacheUtil.getCacheSize(context)
        }
    }

    SubpageScaffold(
        title = stringResource(id = R.string.title_settings_more),
        onBack = { navigator.navigateUp() },
    ) { topPadding ->
        SettingsScrollColumn(topPadding = topPadding) {
            // ── 链接与浏览器 ────────────────────────────────────────────────────
            SettingsGroup(title = "链接与浏览器") {
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "use_webview",
                    title = stringResource(id = R.string.title_use_webview),
                    defaultChecked = true,
                    summaryOn = stringResource(id = R.string.tip_use_webview_on),
                    summaryOff = stringResource(id = R.string.tip_use_webview),
                )
                SettingsDivider()
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "use_custom_tabs",
                    title = stringResource(id = R.string.title_use_custom_tabs),
                    defaultChecked = true,
                    enabled = !useWebView,
                    summaryOn = stringResource(id = R.string.tip_use_custom_tab_on),
                    summaryOff = stringResource(id = R.string.tip_use_custom_tab),
                )
                SettingsDivider()
                SettingsNavRow(
                    title = stringResource(id = R.string.title_open_by_default),
                    summary = stringResource(id = R.string.tip_open_by_default),
                    onClick = {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS,
                                Uri.parse("package:${context.packageName}"),
                            ).addFlags(
                                Intent.FLAG_ACTIVITY_NO_HISTORY or Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS,
                            ),
                        )
                    },
                )
            }

            // ── 存储与缓存 ──────────────────────────────────────────────────────
            SettingsGroup(title = "存储与缓存") {
                SettingsNavRow(
                    title = stringResource(id = R.string.title_clear_picture_cache),
                    summary = stringResource(id = R.string.tip_cache, cacheSize),
                    onClick = {
                        coroutineScope.launch {
                            ImageCacheUtil.clearImageAllCache(context)
                            cacheSize = "0.0B"
                            GlassToast.show(
                                context.getString(R.string.toast_clear_picture_cache_success),
                                fallback = context,
                            )
                        }
                    },
                )
            }

            // ── 实验性功能（仅当 showExperimentalFeatures 开启时展示） ───────────
            if (context.appPreferences.showExperimentalFeatures) {
                SettingsGroup(title = "实验性功能") {
                    DataStoreSwitchRow(
                        prefs = prefs,
                        key = "checkCIUpdate",
                        title = stringResource(id = R.string.title_check_ci_update),
                        summary = stringResource(id = R.string.tip_check_ci_update),
                        defaultChecked = false,
                    )
                }
            }

            // ── 关于（收尾） ────────────────────────────────────────────────────
            SettingsGroup(title = "关于") {
                SettingsNavRow(
                    title = stringResource(id = R.string.title_about),
                    summary = stringResource(id = R.string.tip_about, BuildConfig.VERSION_NAME),
                    onClick = { navigator.navigate(AboutPageDestination) },
                )
            }
        }
    }
}
