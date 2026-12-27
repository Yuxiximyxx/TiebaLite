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
import com.kyant.backdrop.backdrops.layerBackdrop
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
 * Progressive top bar blur host (§4.6) powered purely by Kyant `backdrop` (zero haze dependency).
 * Layers:
 *  - Content layer recorded into [contentLayerBackdrop] (opaque background + scrolling content).
 *  - Progressive blur band sampling [contentLayerBackdrop] with blur(24dp) + surface tint,
 *    masked vertically (1f -> 0f) via Offscreen DstIn so blur fades cleanly to zero at band bottom.
 *  - Blur band output recorded into [bandBackdrop] and provided via [LocalTopBarBackdrop] so
 *    top bar glass circle buttons blend seamlessly without self-referencing any glass layer.
 */
@Composable
fun TopBarBlurHost(
    backgroundColor: Color,
    initialTopBarHeight: Dp,
    topBar: @Composable () -> Unit,
    content: @Composable (topPadding: Dp) -> Unit,
) {
    val contentLayerBackdrop = rememberLayerBackdrop()
    val bandBackdrop = rememberLayerBackdrop()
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
    val glassOn = GlassPrefs.glassEnabled
    val tintColor = backgroundColor.copy(alpha = DesignTokens.TopBarBlurTintAlpha)

    CompositionLocalProvider(LocalTopBarBackdrop provides bandBackdrop) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Content layer (opaque surface + page content) recorded as the sole blur source
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(contentLayerBackdrop),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(backgroundColor),
                )
                content(contentTopPadding)
            }

            // Progressive blur band: Kyant backdrop blur(24dp) + surface tint + vertical fade mask
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight)
                    .layerBackdrop(bandBackdrop)
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.verticalGradient(
                                0f to Color.Black,
                                0.55f to Color.Black.copy(alpha = 0.72f),
                                1f to Color.Transparent,
                            ),
                            blendMode = BlendMode.DstIn,
                        )
                    }
                    .then(
                        if (glassOn) {
                            Modifier.drawBackdrop(
                                backdrop = contentLayerBackdrop,
                                shape = { RectangleShape },
                                effects = {
                                    blur(DesignTokens.TopBarBlurRadius.toPx())
                                },
                                highlight = { null },
                                shadow = { null },
                                onDrawSurface = { drawRect(tintColor) },
                            )
                        } else {
                            Modifier.background(backgroundColor.copy(alpha = 0.92f))
                        },
                    ),
            )

            // Top bar overlay (independent glass buttons & title, never recorded into blur source)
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
