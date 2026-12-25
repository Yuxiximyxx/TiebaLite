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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** Status bar top inset used to calculate exact top bar height. */
@Composable
fun statusBarTopInset(): Dp =
    WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

private fun topBarBlurStyle(surface: Color): HazeBlurStyle = HazeBlurStyle {
    blurRadius(DesignTokens.TopBarBlurRadius)
    backgroundColor(surface)
    colorEffects(
        listOf(HazeColorEffect.tint(surface.copy(alpha = DesignTokens.TopBarBlurTintAlpha))),
    )
}

/**
 * Progressive top bar blur host (§4.6, Haze 2.0.1, MagicCube reference).
 * Layers: content (hazeSource) -> progressive blur band (bandBackdrop) -> topBar overlay.
 * Blur band is NOT a glass layer and does not count toward the 2-layer glass cap.
 * Top bar glass buttons sample [bandBackdrop] via [LocalTopBarBackdrop] so they blend
 * seamlessly with the progressive blur without self-referencing any glass layer.
 */
@Composable
fun TopBarBlurHost(
    backgroundColor: Color,
    initialTopBarHeight: Dp,
    topBar: @Composable () -> Unit,
    content: @Composable (topPadding: Dp) -> Unit,
) {
    val hazeState = remember { HazeState() }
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
    CompositionLocalProvider(LocalTopBarBackdrop provides bandBackdrop) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(hazeState),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(backgroundColor),
                )
                content(contentTopPadding)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight)
                    .layerBackdrop(bandBackdrop)
                    .hazeBlur(
                        input = HazeInput.Sources(hazeState),
                        style = topBarBlurStyle(backgroundColor).then {
                            progressive(
                                HazeProgressive.verticalGradient(
                                    startIntensity = 1f,
                                    endIntensity = 0f,
                                ),
                            )
                        },
                    ),
            )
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
