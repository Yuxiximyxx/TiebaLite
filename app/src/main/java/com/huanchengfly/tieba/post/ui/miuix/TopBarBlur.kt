package com.huanchengfly.tieba.post.ui.miuix

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** Status bar top inset used to calculate exact top bar height. */
@Composable
fun statusBarTopInset(): Dp =
    WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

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
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Content layer (opaque surface + scrolling content, no nested layerBackdrop)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(backgroundColor),
            ) {
                content(contentTopPadding)
            }

            // Smooth vertical surface fade band under the top bar (zero offscreen recursion)
            if (backgroundColor != Color.Transparent) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(barHeight)
                        .background(
                            Brush.verticalGradient(
                                0f to backgroundColor.copy(alpha = 0.96f),
                                0.65f to backgroundColor.copy(alpha = 0.78f),
                                1f to backgroundColor.copy(alpha = 0f),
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
        }
    }
}

@Composable
fun BlurTopBarScaffold(
    topBar: @Composable () -> Unit,
    initialTopBarHeight: Dp,
    backgroundColor: Color = MiuixTheme.colorScheme.surface,
    content: @Composable (topPadding: Dp) -> Unit,
) {
    Scaffold(
        containerColor = backgroundColor,
        contentWindowInsets = WindowInsets(0.dp),
    ) { _ ->
        TopBarBlurHost(
            backgroundColor = backgroundColor,
            initialTopBarHeight = initialTopBarHeight,
            topBar = topBar,
            content = content,
        )
    }
}
