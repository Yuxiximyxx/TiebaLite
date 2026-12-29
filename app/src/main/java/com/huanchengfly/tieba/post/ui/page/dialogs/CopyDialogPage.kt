package com.huanchengfly.tieba.post.ui.page.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.miuix.BlurTopBarScaffold
import com.huanchengfly.tieba.post.ui.miuix.DesignTokens
import com.huanchengfly.tieba.post.ui.miuix.GlassActionButton
import com.huanchengfly.tieba.post.ui.miuix.SubpageTopBar
import com.huanchengfly.tieba.post.ui.miuix.statusBarTopInset
import com.huanchengfly.tieba.post.ui.miuix.topBarGlassBackdrop
import com.huanchengfly.tieba.post.ui.widgets.compose.Button
import com.huanchengfly.tieba.post.utils.TiebaUtil
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import com.ramcosta.composedestinations.spec.DestinationStyle
import top.yukonga.miuix.kmp.theme.MiuixTheme

object CopyTextDialogStyle : DestinationStyle.Dialog {
    override val properties: DialogProperties
        get() = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
}

@Destination(
    style = CopyTextDialogStyle::class
)
@Composable
fun CopyTextDialogPage(
    text: String,
    navigator: DestinationsNavigator,
) {
    val context = LocalContext.current

    CopyTextPageContent(
        text = text,
        onCopy = {
            TiebaUtil.copyText(context, it)
        },
        onCancel = {
            navigator.navigateUp()
        }
    )
}

@Composable
private fun CopyTextPageContent(
    text: String,
    onCopy: (String) -> Unit,
    onCancel: () -> Unit,
) {
    BlurTopBarScaffold(
        initialTopBarHeight = statusBarTopInset() + DesignTokens.TopBarHeight,
        topBar = {
            SubpageTopBar(
                titleContent = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        top.yukonga.miuix.kmp.basic.Text(
                            text = stringResource(id = R.string.title_copy),
                            style = MiuixTheme.textStyles.title3,
                            fontWeight = FontWeight.SemiBold,
                            color = MiuixTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        top.yukonga.miuix.kmp.basic.Text(
                            text = stringResource(id = R.string.tip_copy_text),
                            fontSize = 11.sp,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationButton = {
                    GlassActionButton(
                        backdrop = topBarGlassBackdrop(),
                        onClick = onCancel,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(id = R.string.btn_close),
                            tint = MiuixTheme.colorScheme.onSurface,
                            modifier = Modifier.size(DesignTokens.TopBarIconSize),
                        )
                    }
                },
            )
        },
    ) { topPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = DesignTokens.ContentPadding)
                .padding(bottom = DesignTokens.ContentPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DesignTokens.CardGap),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = topPadding + DesignTokens.ContentPadding, bottom = 8.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SelectionContainer {
                    Text(
                        text = text,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.body1,
                        color = ExtendedTheme.colors.text,
                    )
                }
            }
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onCopy(text)
                    onCancel()
                }
            ) {
                Text(text = stringResource(id = R.string.btn_copy_all))
            }
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onCancel()
                },
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = ExtendedTheme.colors.text.copy(alpha = 0.1f),
                    contentColor = ExtendedTheme.colors.text
                )
            ) {
                Text(text = stringResource(id = R.string.btn_close))
            }
        }
    }
}