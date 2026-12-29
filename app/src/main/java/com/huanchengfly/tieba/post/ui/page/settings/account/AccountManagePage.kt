package com.huanchengfly.tieba.post.ui.page.settings.account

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
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.ui.miuix.SubpageScaffold
import com.huanchengfly.tieba.post.ui.page.destinations.LoginPageDestination
import com.huanchengfly.tieba.post.ui.page.settings.SettingsDangerButton
import com.huanchengfly.tieba.post.ui.page.settings.SettingsDivider
import com.huanchengfly.tieba.post.ui.page.settings.SettingsGroup
import com.huanchengfly.tieba.post.ui.page.settings.SettingsInputDialog
import com.huanchengfly.tieba.post.ui.page.settings.SettingsNavRow
import com.huanchengfly.tieba.post.ui.page.settings.SettingsScrollColumn
import com.huanchengfly.tieba.post.ui.page.settings.SettingsSingleChoiceDialogRow
import com.huanchengfly.tieba.post.ui.page.settings.SettingsTipCard
import com.huanchengfly.tieba.post.ui.page.settings.rememberPreferencesState
import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.utils.AccountUtil.AllAccounts
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.huanchengfly.tieba.post.utils.TiebaUtil
import com.huanchengfly.tieba.post.utils.launchUrl
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.launch

@Destination
@Composable
fun AccountManagePage(
    navigator: DestinationsNavigator,
) {
    val context = LocalContext.current
    val account = LocalAccount.current
    val allAccounts = AllAccounts.current
    val prefs = rememberPreferencesState()
    val scope = rememberCoroutineScope()

    val switchAccountKey = remember { stringPreferencesKey("switch_account") }
    val littleTailKey = remember { stringPreferencesKey("little_tail") }
    val littleTail = prefs?.get(littleTailKey)
    var showLittleTailDialog by remember { mutableStateOf(false) }

    SubpageScaffold(
        title = stringResource(id = R.string.title_account_manage),
        onBack = { navigator.navigateUp() },
    ) { topPadding ->
        SettingsScrollColumn(topPadding = topPadding) {
            // ── 当前账号 ────────────────────────────────────────────────────────
            SettingsGroup(title = "当前账号") {
                if (account != null) {
                    SettingsSingleChoiceDialogRow(
                        title = stringResource(id = R.string.title_switch_account),
                        selectedValue = account.id.toString(),
                        entries = allAccounts.map {
                            it.id.toString() to (it.nameShow ?: it.name)
                        },
                        summaryOverride = stringResource(
                            id = R.string.summary_now_account,
                            account.nameShow ?: account.name,
                        ),
                        onSelect = { selectedId ->
                            scope.launch {
                                runCatching {
                                    context.dataStore.edit { it[switchAccountKey] = selectedId }
                                }.onFailure {
                                    Log.e("AccountManagePage", "Failed to save switch_account", it)
                                }
                            }
                            selectedId.toIntOrNull()?.let { AccountUtil.switchAccount(context, it) }
                        },
                    )
                } else {
                    SettingsNavRow(
                        title = stringResource(id = R.string.title_switch_account),
                        summary = "未登录",
                        enabled = false,
                        onClick = {},
                    )
                }
                SettingsDivider()
                SettingsNavRow(
                    title = stringResource(id = R.string.title_new_account),
                    onClick = { navigator.navigate(LoginPageDestination) },
                )
            }

            // ── 账号信息 ────────────────────────────────────────────────────────
            SettingsGroup(title = "账号信息") {
                SettingsNavRow(
                    title = stringResource(id = R.string.title_modify_username),
                    enabled = account != null,
                    onClick = {
                        launchUrl(
                            context,
                            navigator,
                            "https://wappass.baidu.com/static/manage-chunk/change-username.html#/showUsername",
                        )
                    },
                )
                SettingsDivider()
                SettingsNavRow(
                    title = stringResource(id = R.string.title_copy_bduss),
                    summary = stringResource(id = R.string.summary_copy_bduss),
                    enabled = account != null,
                    onClick = { TiebaUtil.copyText(context, account?.bduss, isSensitive = true) },
                )
                SettingsDivider()
                SettingsNavRow(
                    title = stringResource(id = R.string.title_my_tail),
                    summary = if (littleTail.isNullOrEmpty()) {
                        stringResource(id = R.string.tip_no_little_tail)
                    } else {
                        littleTail
                    },
                    onClick = { showLittleTailDialog = true },
                )
            }

            // ── 登录异常提示 ────────────────────────────────────────────────────
            SettingsTipCard(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(stringResource(id = R.string.tip_start))
                    }
                    append(stringResource(id = R.string.tip_account_error))
                },
            )

            // ── 退出登录（危险操作走独立实色按钮，§4 / §6.1 / §7.3） ────────────
            SettingsDangerButton(
                text = stringResource(id = R.string.title_exit_account),
                enabled = account != null,
                onClick = { AccountUtil.exit(context) },
            )
        }
    }

    SettingsInputDialog(
        show = showLittleTailDialog,
        title = stringResource(id = R.string.title_dialog_modify_little_tail),
        initialValue = littleTail.orEmpty(),
        onDismiss = { showLittleTailDialog = false },
        onConfirm = { newTail ->
            scope.launch {
                runCatching {
                    context.dataStore.edit { it[littleTailKey] = newTail }
                }.onFailure {
                    Log.e("AccountManagePage", "Failed to save little_tail", it)
                }
            }
        },
    )
}
