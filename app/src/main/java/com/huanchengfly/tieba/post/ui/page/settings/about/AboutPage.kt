package com.huanchengfly.tieba.post.ui.page.settings.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import com.huanchengfly.tieba.post.BuildConfig
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.miuix.DesignTokens
import com.huanchengfly.tieba.post.ui.miuix.GlassBackdropHost
import com.huanchengfly.tieba.post.ui.miuix.GlassPrefs
import com.huanchengfly.tieba.post.ui.miuix.GlassToast
import com.huanchengfly.tieba.post.ui.miuix.MiuixGroupCard
import com.huanchengfly.tieba.post.ui.miuix.SectionTitle
import com.huanchengfly.tieba.post.ui.miuix.SubpageScaffold
import com.huanchengfly.tieba.post.ui.miuix.isDarkSurface
import com.huanchengfly.tieba.post.ui.miuix.liquidGlass
import com.huanchengfly.tieba.post.ui.miuix.liquidGlassTint
import com.huanchengfly.tieba.post.utils.launchUrl
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.net.HttpURLConnection
import java.net.URL

/**
 * 关于页 (§4.9):
 * - Header: square rounded glass icon panel (92dp) holding 58dp app icon,
 *   30sp Bold app name, "版本 x.y.z (versionCode)", 200dp × 48dp "检查更新" button.
 * - Update check goes DIRECTLY to Yuxiximyxx/TiebaLite GitHub Releases API (no mirrors).
 * - Cards: 版本 -> 简介与来源 (credits zzc10086/TiebaLite GPL-3.0 + HuanCheng65/TiebaLite) -> 项目.
 * - Footer: one-line summary + Copyright © 2026 Yuxiximyxx.
 * - No upstream chat groups / channels / feedback links.
 */
@Destination
@Composable
fun AboutPage(
    navigator: DestinationsNavigator,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pageBackdrop = rememberLayerBackdrop()
    val dark = isDarkSurface()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var checkingUpdate by remember { mutableStateOf(false) }

    val pageBrush = Brush.verticalGradient(
        colors = listOf(
            MiuixTheme.colorScheme.primary.copy(alpha = if (dark) 0.16f else 0.08f),
            MiuixTheme.colorScheme.surface,
            MiuixTheme.colorScheme.surface,
        ),
    )

    GlassBackdropHost(
        backdrop = pageBackdrop,
        background = MiuixTheme.colorScheme.surface,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(pageBrush),
        ) {
            SubpageScaffold(
                title = "关于",
                onBack = { navigator.navigateUp() },
                backgroundColor = Color.Transparent,
            ) { topPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(top = topPadding, bottom = navBottom + DesignTokens.NoDockBottomPadding)
                        .padding(horizontal = DesignTokens.ContentPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.height(16.dp))

                    // Square glass icon panel (only large glass element on this page)
                    val iconPanelShape = RoundedCornerShape(22.dp)
                    Box(
                        modifier = Modifier
                            .size(DesignTokens.AboutIconPanelSize)
                            .shadow(
                                elevation = 12.dp,
                                shape = iconPanelShape,
                                clip = false,
                                ambientColor = Color.Black.copy(alpha = if (dark) 0.30f else 0.12f),
                                spotColor = Color.Black.copy(alpha = if (dark) 0.30f else 0.12f),
                            )
                            .then(
                                if (GlassPrefs.glassEnabled) {
                                    Modifier
                                        .liquidGlass(pageBackdrop, iconPanelShape, liquidGlassTint())
                                        .border(1.dp, DesignTokens.glassBorder(dark), iconPanelShape)
                                } else {
                                    Modifier
                                        .background(DesignTokens.cardSurface(dark), iconPanelShape)
                                        .border(1.dp, DesignTokens.cardBorder(dark), iconPanelShape)
                                },
                            )
                            .clip(iconPanelShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = rememberDrawablePainter(
                                drawable = context.getDrawable(R.mipmap.ic_launcher_new),
                            ),
                            contentDescription = stringResource(id = R.string.app_name),
                            modifier = Modifier.size(DesignTokens.AboutIconSize),
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = stringResource(id = R.string.app_name),
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = MiuixTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "版本 ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                        fontSize = 14.sp,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )

                    Spacer(Modifier.height(20.dp))

                    TextButton(
                        text = if (checkingUpdate) "检查中…" else "检查更新",
                        onClick = {
                            if (checkingUpdate) return@TextButton
                            checkingUpdate = true
                            scope.launch {
                                val result = checkLatestRelease()
                                checkingUpdate = false
                                when (result) {
                                    is UpdateCheckResult.Latest -> {
                                        GlassToast.show("已是最新版本 (${BuildConfig.VERSION_NAME})", fallback = context)
                                    }
                                    is UpdateCheckResult.Available -> {
                                        GlassToast.show("发现新版本：${result.tag}", long = true, fallback = context)
                                        launchUrl(context, navigator, result.htmlUrl)
                                    }
                                    is UpdateCheckResult.Error -> {
                                        GlassToast.show("检查更新失败：${result.message}", long = true, fallback = context)
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.textButtonColorsPrimary(),
                        cornerRadius = DesignTokens.DialogButtonCornerRadius,
                        minHeight = DesignTokens.PrimaryButtonHeight,
                        modifier = Modifier.width(DesignTokens.PrimaryActionWidth),
                    )

                    Spacer(Modifier.height(24.dp))

                    // ── 版本卡 ──────────────────────────────────────────────────
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionTitle(
                            text = "版本",
                            insideMargin = PaddingValues(top = 4.dp, bottom = DesignTokens.GroupTitleBottomPadding),
                        )
                        MiuixGroupCard(innerPadding = PaddingValues(DesignTokens.CardInnerPadding)) {
                            Text(
                                text = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = MiuixTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "包名 ${BuildConfig.APPLICATION_ID}",
                                fontSize = 13.sp,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }

                    // ── 简介与来源卡 ────────────────────────────────────────────
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionTitle(
                            text = "简介与来源",
                            insideMargin = PaddingValues(top = DesignTokens.GroupTitleTopPadding, bottom = DesignTokens.GroupTitleBottomPadding),
                        )
                        MiuixGroupCard(innerPadding = PaddingValues(DesignTokens.CardInnerPadding)) {
                            Text(
                                text = "基于 zzc10086/TiebaLite（GPL-3.0，原作 HuanCheng65/TiebaLite）定制的 MIUIX 与液态玻璃客户端分支。",
                                fontSize = 14.sp,
                                color = MiuixTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    // ── 项目卡 ──────────────────────────────────────────────────
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionTitle(
                            text = "项目",
                            insideMargin = PaddingValues(top = DesignTokens.GroupTitleTopPadding, bottom = DesignTokens.GroupTitleBottomPadding),
                        )
                        MiuixGroupCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        launchUrl(context, navigator, DesignTokens.ForkRepoUrl)
                                    }
                                    .padding(DesignTokens.CardInnerPadding),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "项目地址",
                                        fontSize = 16.sp,
                                        color = MiuixTheme.colorScheme.onSurface,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = DesignTokens.ForkRepoUrl,
                                        fontSize = 13.sp,
                                        color = MiuixTheme.colorScheme.primary,
                                    )
                                }
                                Text(
                                    text = "›",
                                    fontSize = 18.sp,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(28.dp))

                    Text(
                        text = "简洁轻量的百度贴吧第三方客户端\nCopyright © 2026 ${DesignTokens.AuthorName}",
                        fontSize = 12.sp,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

private sealed interface UpdateCheckResult {
    data object Latest : UpdateCheckResult
    data class Available(val tag: String, val htmlUrl: String) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

private suspend fun checkLatestRelease(): UpdateCheckResult = withContext(Dispatchers.IO) {
    runCatching {
        val conn = (URL(DesignTokens.ForkReleasesApiUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "TiebaLite-MIUIX")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                return@runCatching UpdateCheckResult.Error("HTTP $code")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name").removePrefix("v")
            val htmlUrl = json.optString("html_url", DesignTokens.ForkRepoUrl)
            if (tag.isNotBlank() && tag != BuildConfig.VERSION_NAME) {
                UpdateCheckResult.Available(tag, htmlUrl)
            } else {
                UpdateCheckResult.Latest
            }
        } finally {
            conn.disconnect()
        }
    }.getOrElse { UpdateCheckResult.Error(it.message ?: "网络错误") }
}
