package com.huanchengfly.tieba.post.ui.page.settings.oksign

import android.os.Build
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.ui.miuix.GlassToast
import com.huanchengfly.tieba.post.ui.miuix.SubpageScaffold
import com.huanchengfly.tieba.post.ui.page.settings.DataStoreSwitchRow
import com.huanchengfly.tieba.post.ui.page.settings.SettingsDivider
import com.huanchengfly.tieba.post.ui.page.settings.SettingsGroup
import com.huanchengfly.tieba.post.ui.page.settings.SettingsNavRow
import com.huanchengfly.tieba.post.ui.page.settings.SettingsScrollColumn
import com.huanchengfly.tieba.post.ui.page.settings.SettingsTimePickerDialog
import com.huanchengfly.tieba.post.ui.page.settings.SettingsTipCard
import com.huanchengfly.tieba.post.ui.page.settings.rememberPreferencesState
import com.huanchengfly.tieba.post.utils.isIgnoringBatteryOptimizations
import com.huanchengfly.tieba.post.utils.powerManager
import com.huanchengfly.tieba.post.utils.requestIgnoreBatteryOptimizations
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.launch

@Destination
@Composable
fun OKSignSettingsPage(
    navigator: DestinationsNavigator,
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val prefs = rememberPreferencesState()

    val autoSignKey = remember { booleanPreferencesKey("auto_sign") }
    val autoSignTimeKey = remember { stringPreferencesKey("auto_sign_time") }
    val autoSign = prefs?.get(autoSignKey) ?: false
    val autoSignTime = prefs?.get(autoSignTimeKey) ?: "09:00"
    var showTimePickerDialog by remember { mutableStateOf(false) }

    val ignoringBatteryOptimization = context.isIgnoringBatteryOptimizations()
    val canRequestBatteryOptimization =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !ignoringBatteryOptimization

    SubpageScaffold(
        title = stringResource(id = R.string.title_oksign),
        onBack = { navigator.navigateUp() },
    ) { topPadding ->
        SettingsScrollColumn(topPadding = topPadding) {
            // ── 签到策略 ────────────────────────────────────────────────────────
            SettingsGroup(title = "签到策略") {
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "oksign_slow_mode",
                    title = stringResource(id = R.string.title_oksign_slow_mode),
                    defaultChecked = true,
                    summaryOn = stringResource(id = R.string.summary_oksign_slow_mode_on),
                    summaryOff = stringResource(id = R.string.summary_oksign_slow_mode),
                )
                SettingsDivider()
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "oksign_use_official_oksign",
                    title = stringResource(id = R.string.title_oksign_use_official_oksign),
                    summary = stringResource(id = R.string.summary_oksign_use_official_oksign),
                    defaultChecked = true,
                )
                SettingsDivider()
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "oksign_fail_auto_stop",
                    title = stringResource(id = R.string.title_oksign_fail_auto_stop),
                    summary = stringResource(id = R.string.summary_oksign_fail_auto_stop),
                    defaultChecked = true,
                )
            }

            // ── 定时自动签到 ────────────────────────────────────────────────────
            SettingsGroup(title = "定时自动签到") {
                DataStoreSwitchRow(
                    prefs = prefs,
                    key = "auto_sign",
                    title = stringResource(id = R.string.title_auto_sign),
                    defaultChecked = false,
                    summaryOn = stringResource(id = R.string.summary_auto_sign_on),
                    summaryOff = stringResource(id = R.string.summary_auto_sign),
                )
                SettingsDivider()
                SettingsNavRow(
                    title = stringResource(id = R.string.title_auto_sign_time),
                    summary = stringResource(id = R.string.summary_auto_sign_time, autoSignTime),
                    enabled = autoSign,
                    onClick = { showTimePickerDialog = true },
                )
                SettingsDivider()
                SettingsNavRow(
                    title = stringResource(id = R.string.title_ignore_battery_optimization),
                    enabled = canRequestBatteryOptimization,
                    summary = when {
                        Build.VERSION.SDK_INT < Build.VERSION_CODES.M ->
                            stringResource(id = R.string.summary_battery_optimization_old_android_version)
                        ignoringBatteryOptimization ->
                            stringResource(id = R.string.summary_battery_optimization_ignored)
                        else ->
                            stringResource(id = R.string.summary_ignore_battery_optimization)
                    },
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            if (!context.powerManager.isIgnoringBatteryOptimizations(context.packageName)) {
                                context.requestIgnoreBatteryOptimizations()
                            } else {
                                GlassToast.show(
                                    context.getString(R.string.toast_ignore_battery_optimization_already),
                                    fallback = context,
                                )
                            }
                        }
                    },
                )
            }

            // ── 后台保活提示 ────────────────────────────────────────────────────
            SettingsTipCard(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(stringResource(id = R.string.tip_start))
                    }
                    append(stringResource(id = R.string.tip_auto_sign))
                },
            )
        }
    }

    SettingsTimePickerDialog(
        show = showTimePickerDialog,
        title = stringResource(id = R.string.title_auto_sign_time),
        currentTime = autoSignTime,
        onDismiss = { showTimePickerDialog = false },
        onConfirm = { newTime ->
            coroutineScope.launch {
                runCatching {
                    context.dataStore.edit { it[autoSignTimeKey] = newTime }
                }.onFailure {
                    Log.e("OKSignSettingsPage", "Failed to save auto_sign_time", it)
                }
            }
        },
    )
}
