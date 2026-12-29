package com.huanchengfly.tieba.post.ui.miuix

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.LocalContentColor
import androidx.compose.material.SnackbarHost
import androidx.compose.material.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.widgets.compose.LocalSnackbarHostState
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** Status bar top inset used to calculate exact top bar height. */
@Composable
fun statusBarTopInset(): Dp =
    WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

/**
 * Progressive 24dp Kyant backdrop blur band for pages that already own a sibling
 * [contentBackdrop] recording layer (MainPage, ForumPage, ThreadPage, SubPostsPage).
 *
 * Sampling red line (§6.2 / §6.6):
 *  - Must be rendered as a SIBLING overlay OUTSIDE [contentBackdrop].
 *  - [contentBackdrop] must record opaque page content ONLY (no top bar glass buttons,
 *    no bottom floating capsule/dock, no reply overlay).
 *  - Falls back to a vertical surface fade when glass is disabled or [contentBackdrop] is null.
 */
@Composable
fun SiblingTopBarBlurBand(
    height: Dp,
    contentBackdrop: LayerBackdrop?,
    surfaceColor: Color = MiuixTheme.colorScheme.surface,
    modifier: Modifier = Modifier,
) {
    val activeBackdrop = if (GlassPrefs.glassEnabled) contentBackdrop else null
    val blurTint = surfaceColor.copy(alpha = DesignTokens.TopBarBlurTintAlpha)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.Black,
                        0.58f to Color.Black.copy(alpha = 0.78f),
                        1f to Color.Transparent,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            }
            .then(
                if (activeBackdrop != null) {
                    Modifier.drawBackdrop(
                        backdrop = activeBackdrop,
                        shape = { RectangleShape },
                        effects = { blur(DesignTokens.TopBarBlurRadius.toPx()) },
                        highlight = { null },
                        shadow = { null },
                        onDrawSurface = { drawRect(blurTint) },
                    )
                } else {
                    Modifier.background(surfaceColor.copy(alpha = 0.94f))
                },
            ),
    )
}

/**
 * Top bar overlay host with smooth progressive vertical fade (zero nested LayerBackdrop!).
 *
 * Crash & jank fix (verified via device logcat):
 *  - Nesting a Kyant `layerBackdrop` inside `MainPage`'s `layerBackdrop(contentBackdrop)` causes
 *    an infinite RenderNode DirtyStack recursion in `libhwui.so!computeTransformImpl` (SIGSEGV)
 *    on tab switch / navigation transitions, as well as severe frame jank.
 *  - Removing the inner `layerBackdrop` eliminates 100% of the RenderNode cycle while keeping
 *    content scrolling smoothly under the top bar with a vertical surface fade.
 *  - Top bar glass buttons sample the flat non-nested [LocalPageBackdrop].
 */
@Composable
fun TopBarBlurHost(
    backgroundColor: Color,
    initialTopBarHeight: Dp,
    topBar: @Composable () -> Unit,
    snackbarHostState: SnackbarHostState? = null,
    fadeColor: Color = backgroundColor,
    content: @Composable (topPadding: Dp) -> Unit,
) {
    val density = LocalDensity.current
    var barHeightPx by remember { mutableIntStateOf(0) }
    var maxBarHeightPx by remember { mutableIntStateOf(0) }
    val barHeight = if (barHeightPx > 0) {
        with(density) { barHeightPx.toDp() }
    } else {
        initialTopBarHeight
    }
    val contentTopPadding = if (maxBarHeightPx > 0) {
        with(density) { maxBarHeightPx.toDp() }
    } else {
        initialTopBarHeight
    }

    val pageBackdrop = LocalPageBackdrop.current
    CompositionLocalProvider(
        LocalTopBarBackdrop provides if (GlassPrefs.glassEnabled) pageBackdrop else null,
        LocalContentColor provides MiuixTheme.colorScheme.onSurface,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Content layer (opaque surface + scrolling content, no nested layerBackdrop)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(backgroundColor),
            ) {
                if (snackbarHostState != null) {
                    CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
                        content(contentTopPadding)
                    }
                } else {
                    content(contentTopPadding)
                }
            }

            // Smooth vertical surface fade band under the top bar (zero offscreen recursion)
            if (fadeColor != Color.Transparent) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(barHeight)
                        .background(
                            Brush.verticalGradient(
                                0f to fadeColor.copy(alpha = 0.96f),
                                0.65f to fadeColor.copy(alpha = 0.78f),
                                1f to fadeColor.copy(alpha = 0f),
                            ),
                        ),
                )
            }

            // Top bar overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { size ->
                        barHeightPx = size.height
                        if (size.height > maxBarHeightPx) {
                            maxBarHeightPx = size.height
                        }
                    },
            ) {
                topBar()
            }

            if (snackbarHostState != null) {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .imePadding(),
                )
            }
        }
    }
}

@Composable
fun BlurTopBarScaffold(
    topBar: @Composable () -> Unit,
    initialTopBarHeight: Dp,
    backgroundColor: Color = MiuixTheme.colorScheme.surface,
    snackbarHostState: SnackbarHostState? = null,
    fadeColor: Color = backgroundColor,
    content: @Composable (topPadding: Dp) -> Unit,
) {
    // Structural check only (GlassBackdropHost handles GlassPrefs.glassEnabled internally without
    // recreating the content subtree or dropping scroll state when the glass toggle changes).
    val needsPageBackdrop = LocalPageBackdrop.current == null &&
        backgroundColor != Color.Transparent
    val scaffoldBody: @Composable () -> Unit = {
        Scaffold(
            containerColor = backgroundColor,
            contentWindowInsets = WindowInsets(0.dp),
        ) { _ ->
            TopBarBlurHost(
                backgroundColor = backgroundColor,
                initialTopBarHeight = initialTopBarHeight,
                topBar = topBar,
                snackbarHostState = snackbarHostState,
                fadeColor = fadeColor,
                content = content,
            )
        }
    }
    if (needsPageBackdrop) {
        val pageBackdrop = rememberLayerBackdrop()
        GlassBackdropHost(
            backdrop = pageBackdrop,
            background = backgroundColor,
            content = scaffoldBody,
        )
    } else {
        scaffoldBody()
    }
}
