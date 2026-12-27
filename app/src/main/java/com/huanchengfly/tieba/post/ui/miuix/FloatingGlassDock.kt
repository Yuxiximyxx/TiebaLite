package com.huanchengfly.tieba.post.ui.miuix

import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastFirstOrNull
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sign

data class DockTabItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val badgeCount: Int = 0,
)

/**
 * TiebaLite floating liquid glass bottom bar (§2.1 & §4.3 exact recipe):
 * - Bar body: frosted glass base (saturation 1.5 + blur 8dp, no lens)
 * - Pill indicator: dark-tinted liquid glass (permanent lens 24/24 + chromatic aberration,
 *   light tint #17171C α0.45 / dark tint #000000 α0.30, press tint ×(1-0.3p) + black α0.03p)
 * - Text & icon ALWAYS rendered ABOVE the pill lens, light foreground on selected pill.
 * - 4 tabs: 320dp wide, 68dp tall, 16dp bottom gap above navigationBars inset.
 */
@Composable
fun FloatingGlassDock(
    backdrop: LayerBackdrop?,
    items: List<DockTabItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onReselect: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val glass = GlassPrefs.glassEnabled && backdrop != null
    val shape = RoundedCornerShape(percent = 50)
    val dark = isDarkSurface()
    val glassTint = DesignTokens.glassTint(dark)
    val pillColor = DesignTokens.pillTint(dark)
    val pillFallbackColor = DesignTokens.pillFallback(dark)
    val idleContent = if (dark) Color(0xFFD1D1D6) else Color(0xFF3A3A3C)
    val activeContent = Color.White

    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val targetWidth = when (items.size) {
        2 -> 224.dp
        3 -> 288.dp
        4 -> DesignTokens.DockBarWidth4
        else -> (screenWidth - 32.dp).coerceAtLeast(0.dp)
    }
    val dockWidth = minOf(
        targetWidth,
        DesignTokens.DockBarWidthMax,
        (screenWidth - 32.dp).coerceAtLeast(0.dp),
    )
    val slotWidth = (dockWidth - DesignTokens.DockInnerPadding * 2) / items.size.coerceAtLeast(1)
    val density = LocalDensity.current
    val slotWidthPx = with(density) { slotWidth.toPx() }
    val dockWidthPx = with(density) { dockWidth.toPx() }
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr

    val animationScope = rememberCoroutineScope()
    var currentIndex by remember { mutableIntStateOf(selectedIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))) }
    val offsetAnimation = remember { androidx.compose.animation.core.Animatable(0f) }
    val panelOffset by remember(density, dockWidthPx) {
        derivedStateOf {
            if (GlassDegrade.reduceMotion) 0f
            else {
                val fraction = (offsetAnimation.value / dockWidthPx.coerceAtLeast(1f)).coerceIn(-1f, 1f)
                with(density) { 4.dp.toPx() * fraction.sign * EaseOut.transform(abs(fraction)) }
            }
        }
    }
    val onSelectState = rememberUpdatedState(onSelect)
    val onReselectState = rememberUpdatedState(onReselect)
    val dampedDragAnimation = remember(animationScope, items.size) {
        DampedDragAnimation(
            animationScope = animationScope,
            initialValue = selectedIndex.toFloat().coerceIn(0f, (items.size - 1).coerceAtLeast(0).toFloat()),
            valueRange = 0f..(items.size - 1).coerceAtLeast(0).toFloat(),
            visibilityThreshold = 0.001f,
            initialScale = 1f,
            pressedScale = 78f / 56f,
        )
    }
    val gestureMachine = remember(slotWidthPx, items.size, isLtr) {
        DockGestureMachine(
            slotWidthPx = slotWidthPx,
            tabCount = items.size,
            isLtr = isLtr,
        )
    }

    fun executeIntent(intent: DockGestureIntent) {
        when (intent) {
            is DockGestureIntent.PressStarted -> {
                if (intent.index != dampedDragAnimation.targetValue.roundToInt()) {
                    dampedDragAnimation.updateValue(intent.index.toFloat())
                }
                dampedDragAnimation.press()
            }
            is DockGestureIntent.DragTo -> {
                dampedDragAnimation.updateValue(intent.value)
                animationScope.launch {
                    offsetAnimation.snapTo(offsetAnimation.value + intent.deltaPx)
                }
            }
            is DockGestureIntent.ReleaseSelect -> {
                val wasCurrent = intent.index == currentIndex
                currentIndex = intent.index
                animationScope.launch {
                    offsetAnimation.animateTo(0f, spring(1f, 300f, 0.5f))
                }
                if (wasCurrent) {
                    dampedDragAnimation.animateToValue(intent.index.toFloat())
                    onReselectState.value(intent.index)
                }
            }
            DockGestureIntent.ReleaseCancel -> {
                dampedDragAnimation.animateToValue(currentIndex.toFloat())
                animationScope.launch {
                    offsetAnimation.animateTo(0f, spring(1f, 300f, 0.5f))
                }
                dampedDragAnimation.release()
            }
        }
    }

    LaunchedEffect(selectedIndex) {
        if (currentIndex != selectedIndex) {
            currentIndex = selectedIndex
            dampedDragAnimation.animateToValue(selectedIndex.toFloat())
        }
    }
    LaunchedEffect(dampedDragAnimation) {
        snapshotFlow { currentIndex }
            .drop(1)
            .collectLatest { index ->
                dampedDragAnimation.animateToValue(index.toFloat())
                onSelectState.value(index)
            }
    }

    val shadowColor = Color.Black.copy(alpha = if (dark) 0.35f else 0.14f)
    val rimBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (dark) 0.25f else DesignTokens.RimLightAlpha),
            Color.White.copy(alpha = if (dark) 0.06f else DesignTokens.RimSoftAlpha),
        ),
    )

    Box(
        modifier = modifier
            .navigationBarsPadding()
            .padding(bottom = DesignTokens.DockBottomGap),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(dockWidth)
                .height(DesignTokens.DockHeight)
                .graphicsLayer {
                    translationX = panelOffset
                    if (!GlassDegrade.reduceMotion) {
                        val bloom = 1f + 0.05f * dampedDragAnimation.pressProgress
                        scaleX = bloom
                        scaleY = bloom
                    }
                },
        ) {
            // Outer shell: frosted glass base (no lens) or solid fallback card
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(
                        elevation = 10.dp,
                        shape = shape,
                        clip = false,
                        ambientColor = shadowColor,
                        spotColor = shadowColor,
                    )
                    .then(
                        if (glass && backdrop != null) {
                            Modifier.drawBackdrop(
                                backdrop = backdrop,
                                shape = { shape },
                                effects = {
                                    colorControls(saturation = 1.5f)
                                    blur(8.dp.toPx())
                                },
                                highlight = { Highlight(alpha = 0.35f) },
                                shadow = { null },
                                onDrawSurface = { drawRect(glassTint) },
                            )
                        } else {
                            Modifier.background(DesignTokens.cardSurface(dark), shape)
                        },
                    )
                    .clip(shape)
                    .border(
                        width = if (glass) 1.dp else 1.dp,
                        brush = if (glass) rimBrush else Brush.linearGradient(
                            listOf(DesignTokens.cardBorder(dark), DesignTokens.cardBorder(dark)),
                        ),
                        shape = shape,
                    ),
            )

            // Inner strip: pill lens + always-visible icons/labels + gesture layer
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(DesignTokens.DockInnerPadding),
            ) {
                val powerSave = GlassDegrade.powerSave
                val reduceMotion = GlassDegrade.reduceMotion
                val pillModifier = if (glass && backdrop != null) {
                    Modifier.drawBackdrop(
                        backdrop = backdrop,
                        shape = { shape },
                        effects = {
                            val p = if (powerSave) 0f else dampedDragAnimation.pressProgress
                            lens(
                                refractionHeight = min(
                                    24.dp.toPx() + 10.dp.toPx() * p,
                                    size.minDimension / 2f,
                                ),
                                refractionAmount = min(
                                    24.dp.toPx() + 14.dp.toPx() * p,
                                    size.minDimension,
                                ),
                                chromaticAberration = !powerSave,
                            )
                        },
                        highlight = { Highlight(alpha = if (powerSave) 0.45f else 0.85f) },
                        shadow = {
                            Shadow(alpha = 0.25f + 0.75f * dampedDragAnimation.pressProgress)
                        },
                        innerShadow = {
                            val p = dampedDragAnimation.pressProgress
                            InnerShadow(
                                radius = 8.dp * (0.5f + 0.5f * p),
                                alpha = 0.5f + 0.5f * p,
                            )
                        },
                        layerBlock = {
                            if (!reduceMotion) {
                                scaleX = dampedDragAnimation.scaleX
                                scaleY = dampedDragAnimation.scaleY
                                val velocity = dampedDragAnimation.velocity / 10f
                                scaleX /= 1f - (velocity * 0.75f).coerceIn(-0.2f, 0.2f)
                                scaleY *= 1f - (velocity * 0.25f).coerceIn(-0.2f, 0.2f)
                            }
                        },
                        onDrawSurface = {
                            val p = dampedDragAnimation.pressProgress
                            drawRect(pillColor, alpha = 1f - 0.3f * p)
                            drawRect(Color.Black.copy(alpha = 0.03f * p))
                        },
                    )
                } else {
                    Modifier.background(pillFallbackColor, shape)
                }

                Box(
                    modifier = Modifier
                        .width(slotWidth)
                        .fillMaxHeight()
                        .graphicsLayer {
                            translationX = if (isLtr) {
                                dampedDragAnimation.value * slotWidthPx
                            } else {
                                -dampedDragAnimation.value * slotWidthPx
                            }
                            if (!glass && !reduceMotion) {
                                scaleX = dampedDragAnimation.scaleX
                                scaleY = dampedDragAnimation.scaleY
                            }
                        }
                        .then(pillModifier),
                )

                // Visible labels & icons drawn ABOVE the pill lens (never distorted)
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(gestureMachine) {
                            awaitEachGesture {
                                awaitFirstDown(false, PointerEventPass.Initial)
                                val down = awaitFirstDown(false)
                                gestureMachine.onEvent(
                                    DockGestureEvent.Down(down.position.x, currentIndex),
                                ).forEach(::executeIntent)
                                val pointerId = down.id
                                var finished = false
                                while (!finished) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.fastFirstOrNull { it.id == pointerId }
                                    when {
                                        change == null -> {
                                            gestureMachine.onEvent(DockGestureEvent.Cancel)
                                                .forEach(::executeIntent)
                                            finished = true
                                        }
                                        change.changedToUpIgnoreConsumed() -> {
                                            gestureMachine.onEvent(DockGestureEvent.Up)
                                                .forEach(::executeIntent)
                                            finished = true
                                        }
                                        change.position != change.previousPosition -> {
                                            gestureMachine.onEvent(
                                                DockGestureEvent.Move(change.position.x),
                                            ).forEach(::executeIntent)
                                        }
                                    }
                                }
                            }
                        },
                ) {
                    items.forEachIndexed { index, item ->
                        val progress = (1f - abs(index.toFloat() - dampedDragAnimation.value))
                            .coerceIn(0f, 1f)
                        val contentColor = lerp(idleContent, activeContent, progress)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(shape)
                                .semantics(mergeDescendants = true) {
                                    role = Role.Tab
                                    selected = selectedIndex == index
                                    onClick {
                                        if (currentIndex == index) onReselectState.value(index)
                                        else currentIndex = index
                                        true
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label,
                                        tint = contentColor,
                                        modifier = Modifier.size(DesignTokens.DockIconSize),
                                    )
                                    if (item.badgeCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(MiuixTheme.colorScheme.primary),
                                        )
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = item.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (progress > 0.5f) FontWeight.SemiBold else FontWeight.Normal,
                                    color = contentColor,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
